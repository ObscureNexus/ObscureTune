(function () {
    "use strict";

    let current = null;

    /*
     * Home can be rebuilt repeatedly by Miller navigation and pane resizes.
     * Font metrics and deterministic edge hashes are invariant for a given
     * typography/raster geometry, so retain a very small LRU across instances.
     */
    const CELL_METRIC_CACHE = new Map();
    const STATIC_HASH_CACHE = new Map();
    const CELL_METRIC_CACHE_LIMIT = 4;
    const STATIC_HASH_CACHE_LIMIT = 4;

    function cacheLRU(map, key, value, limit) {
        if (map.has(key)) map.delete(key);
        map.set(key, value);
        while (map.size > limit) {
            map.delete(map.keys().next().value);
        }
        return value;
    }

    function touchLRU(map, key) {
        const value = map.get(key);
        if (value !== undefined) {
            map.delete(key);
            map.set(key, value);
        }
        return value;
    }


    function createLens(root) {
        const pre = root.querySelector("[data-home-lens-field]");
        const camera = root.querySelector("[data-home-lens-camera]");
        const stage = root.closest("[data-home-lens-stage]");
        const composition = stage && stage.closest(".home-lens-stage");
        const poemShell = composition && composition.querySelector("[data-home-poem-shell]");
        if (!pre || !camera || !stage || !composition) {
            return null;
        }

        /*
         * One hidden metric probe resolves the component's CSS-owned lengths
         * (ch/rem/vw/clamp) into real pixels. It is reused only during layout
         * rebuilds and removed with the component; no viewport breakpoint is
         * duplicated in JavaScript.
         */
        const layoutMetricProbe = document.createElement("span");
        layoutMetricProbe.setAttribute("aria-hidden", "true");
        layoutMetricProbe.style.setProperty("position", "absolute", "important");
        layoutMetricProbe.style.setProperty("left", "0", "important");
        layoutMetricProbe.style.setProperty("top", "0", "important");
        layoutMetricProbe.style.setProperty("display", "block", "important");
        layoutMetricProbe.style.setProperty("height", "0", "important");
        layoutMetricProbe.style.setProperty("margin", "0", "important");
        layoutMetricProbe.style.setProperty("padding", "0", "important");
        layoutMetricProbe.style.setProperty("border", "0", "important");
        layoutMetricProbe.style.setProperty("overflow", "hidden", "important");
        layoutMetricProbe.style.setProperty("visibility", "hidden", "important");
        layoutMetricProbe.style.setProperty("pointer-events", "none", "important");
        layoutMetricProbe.style.setProperty("font-family", "var(--home-lens-mono)", "important");
        layoutMetricProbe.style.setProperty("font-size", "var(--home-poem-base-font-size)", "important");
        layoutMetricProbe.style.setProperty("font-variant-ligatures", "none", "important");
        layoutMetricProbe.style.setProperty("font-feature-settings", "\"liga\" 0, \"calt\" 0", "important");
        composition.appendChild(layoutMetricProbe);

        const media = window.matchMedia
            ? window.matchMedia("(prefers-reduced-motion: reduce)")
            : null;
        const reduced = Boolean(media && media.matches);

        /*
         * VIEW_W is the number of columns actually visible in [3: VIEW].
         * W is deliberately wider: left/right overscan is simulated and then
         * hard-clipped by the VIEW. This makes the horizontal field read as a
         * local window into something that continues beyond both edges.
         */
        const DESIGN_W = 120;
        const REFERENCE_W = 90;
        const REFERENCE_H = 30;

        /*
         * Responsive render composition. The raster itself is deliberately
         * taller than the old 4:3-ish field so rotation has more rows to work
         * with. The visible Nexus is separately normalised to a round 1:1
         * physical envelope below.
         */
        /*
         * Render buffer and visible Nexus are deliberately decoupled. The
         * buffer is taller so rotation has real vertical headroom; the Nexus
         * itself starts from a physically circular 1:1 outer envelope.
         */
        const DESKTOP_RENDER_PHYSICAL_ASPECT = 1.08;
        const PORTRAIT_RENDER_PHYSICAL_ASPECT = 1.16;
        const BASE_APERTURE_PHYSICAL_ASPECT = 1.00;
        const BASE_APERTURE_USAGE = 0.992;
        const PORTRAIT_WIDTH_USAGE = 0.998;
        const PORTRAIT_HEIGHT_USAGE = 0.965;
        const DESKTOP_MIN_VIEW_W = 36;
        const PORTRAIT_MIN_VIEW_W = 28;
        /*
         * The local lens physics keeps its 90×30 reference calibration, but
         * the visible instrument may grow to 100 columns. Its row count is
         * derived from measured terminal-cell dimensions so the final camera
         * is square in PIXELS, not merely in character cells. Rasterization
         * remains doubled on every viewport, including mobile.
         */
        const HIRES_SCALE = 2;

        /*
         * The physical aperture uses one continuous rotation clock. The
         * terminal glyphs are never CSS-stretched; only the simulated X/Y
         * radii respond to the real clearance toward [3: VIEW].
         */
        const SPIN_PERIOD = 240;

        /*
         * The internal field starts from a later phase, while the visible
         * camera rotation always starts at 0deg. Keep these clocks separate.
         */
        const BASE_ANIMATION_START_SECONDS = 80;

        /*
         * The actual fractal coast can reach about 1.17 nominal radii once
         * low/mid/high edge noise, cell grain and the outer fade are combined.
         * 1.20 therefore represents the visible lens including fringe.
         */
        const APERTURE_VISIBLE_ENVELOPE = 1.20;
        const APERTURE_ENVELOPE_SAMPLE_COUNT = 128;
        const APERTURE_ENVELOPE_PADDING = 0.010;
        const APERTURE_ENVELOPE_MIN = 1.045;
        const APERTURE_ENVELOPE_MAX = 1.175;
        const VIEW_EDGE_SAFETY_PX = 2;
        const SPIN_MAX_AXIS_SCALE_X = 1.06;
        const SPIN_MAX_AXIS_SCALE_Y = 1.06;
        const SPIN_AXIS_GROW_SMOOTHING = 0.052;
        const SPIN_AXIS_SHRINK_SMOOTHING = 0.052;
        const SPIN_SHRINK_LOOKAHEAD_SECONDS = 6.0;
        const SPIN_SHRINK_LOOKAHEAD_SAMPLES = 8;
        const SPIN_FORECAST_REFRESH_MS = 300;
        /*
         * Keep the expensive terminal raster on its own low-rate clock. The
         * camera rotation is handled independently by the CSS compositor, so a
         * slow trace/draw/innerHTML pass cannot stall the 240 s rotation.
         */
        const FIELD_FRAME_INTERVAL_MS = 55;
        /*
         * Under sustained main-thread load a frame can cost more than its
         * slot. The raster then steps down through these intervals so the
         * field advances evenly instead of stuttering, and returns to 55 ms
         * once the measured cost has stayed comfortably low.
         */
        const FIELD_INTERVAL_STEPS_MS = [FIELD_FRAME_INTERVAL_MS, 80, 110, 160];
        const FIELD_COST_EMA = 0.2;
        const FIELD_STEP_UP_LOAD = 0.7;
        const FIELD_STEP_DOWN_LOAD = 0.5;
        const FIELD_STEP_COOLDOWN_FRAMES = 8;
        const EDGE_LUT_INTERVAL_MS = 100;
        const CONE_TAPER_CHANGE_EPSILON = 0.0005;
        const ADAPTIVE_LUT_STEP_DEG = 2;
        const ANGULAR_RENDER_LUT_SIZE = 2048;
        const CONE_TAPER_LUT_SIZE = 1024;
        const SPRINKLE_POWER_LUT_SIZE = 1024;
        const SIN_LUT_SIZE = 2048;
        const HASH_U16_INV = 1 / 65535;
        const DEBUG_DIAGNOSTICS = false;
        const SPIN_FORECAST_GUARD = 0.996;
        const SPIN_CURRENT_SAFETY_EPSILON = 0.004;
        const SPIN_SCALE_RATIO_MIN = 0.90;
        const SPIN_SCALE_RATIO_MAX = 1.11;
        const SPIN_ROUNDNESS_BIAS = 1.80;

        /*
         * Black-hole-like side light cones. The round Nexus remains the base
         * object; only spare room along the camera-local horizontal axis grows
         * two tapered wings. As that axis rotates toward a tighter diagonal,
         * the wings collapse before the circular body has to shrink.
         */
        const CONE_MAX_EXTENSION = 0.72;
        /*
         * Portrait at 90° has substantially more screen-space along the
         * camera-local horizontal axis (which becomes vertical after rotation).
         * Let the wings use that space without changing the successful 0°
         * horizontal state. The limit interpolates continuously with |sin θ|.
         */
        const CONE_PORTRAIT_VERTICAL_MAX_EXTENSION = 1.35;
        const CONE_PORTRAIT_VERTICAL_RAMP_POWER = 1.55;
        const PORTRAIT_VERTICAL_WING_LOCK_START = 0.86;
        const PORTRAIT_VERTICAL_WING_LOCK_END = 0.985;
        const PORTRAIT_VERTICAL_CORE_RESERVE = 0.955;
        const PORTRAIT_CONE_OVERSCAN_RATIO = 0.46;
        const PORTRAIT_CONE_OVERSCAN_MAX = 52;
        const CONE_TAPER_POWER = 0.62;
        const CONE_PORTRAIT_VERTICAL_TAPER_POWER = 0.44;
        const CONE_EDGE_GUARD = 0.992;
        const CONE_GROW_SMOOTHING = 0.040;
        const CONE_FIT_SAMPLES = 42;
        const SPIN_FIT_COARSE_STEPS = 32;
        const SPIN_FIT_REFINE_STEPS = 18;
        const SPIN_FIT_BISECT_STEPS = 14;

        const BASE_GM = 110;
        const BASE_RX = 4.35;
        const BASE_RY = 2.55;
        const SOFTENING = 34;
        const ACCEL_CAP = 7;
        const CAUSTIC_TIE_RATIO = 0.72;
        const CAUSTIC_MIN_SCORE = 1.05;
        const CAUSTIC_BRIDGE_FACTOR = 0.74;

        /*
         * The renderer no longer guesses shallow directions from per-cell
         * thresholds. Diagonals are emitted only where a traced streamline
         * actually crosses into another raster row.
         */
        const VERTICAL_GLYPH_RATIO = 3.6;

        /*
         * Downstream wake recovery. The field may bend around the hidden mass,
         * but it must relax back toward the original right-to-left flow so a
         * straight reference remains visible elsewhere in the instrument.
         */
        /*
         * Gentle downstream wake recovery. The free trajectory is never pulled
         * back to its original Y lane and no visual envelope reshapes it. Only
         * excess velocity is allowed to decay after the lens has been passed.
         * Starting later and relaxing over a longer distance avoids a visible
         * correction seam while restoring a calm horizontal reference.
         */
        const RECOVERY_START = 8;
        const RECOVERY_SPAN = 30;
        const RECOVERY_Y_RATE = 0.60;
        const RECOVERY_X_RATE = 0.22;

        /*
         * The visible absence is deliberately smaller than the force field:
         * effect exceeds the amount of missing material.
         */
        const CORE_MASK_SCALE = 0.78;
        const EDGE_BASE_RADIUS = 0.992;
        const EDGE_FADE_WIDTH = 0.175;
        const EDGE_FRACTAL_LOW = 0.050;
        const EDGE_FRACTAL_MID = 0.027;
        const EDGE_FRACTAL_HIGH = 0.014;
        const EDGE_CELL_GRAIN = 0.085;

        /*
         * The aperture does not end as a line. Its last radial band becomes
         * increasingly porous: almost intact on the inside, visibly broken in
         * the middle, and strongly thinned at the outer fractal coast.
         *
         * These are deterministic omissions of EXISTING streamline cells.
         * Nothing is spawned outside the field and nothing flickers in time.
         */
        const EDGE_SPRINKLE_START = 0.08;
        const EDGE_SPRINKLE_MAX = 0.78;
        const EDGE_SPRINKLE_POWER = 1.72;
        const EDGE_RESIDUE_START = 0.70;
        const EDGE_RESIDUE_MAX = 0.08;

        /*
         * Edge motion is scale-dependent:
         *   broad coast  -> nearly static
         *   medium dents -> very slow drift
         *   fine coast   -> somewhat more alive
         *
         * Periods are intentionally long and incommensurate. The result is a
         * changing perimeter, not a repeated breathing loop.
         */
        const EDGE_LOW_DRIFT_PERIOD = 181;
        const EDGE_MID_DRIFT_PERIOD = 83;
        const EDGE_HIGH_DRIFT_PERIOD = 47;
        const EDGE_LOW_DRIFT_ANGLE = 0.010;
        const EDGE_MID_DRIFT_ANGLE = 0.025;
        const EDGE_HIGH_DRIFT_ANGLE = 0.050;

        /*
         * Sprinkle itself also moves, but as a coherent angular field. Existing
         * streamline cells slowly become more/less likely to survive together;
         * there is no per-frame random source and therefore no television-noise
         * flicker.
         */
        const EDGE_SPRINKLE_DRIFT_PERIOD = 41;
        const EDGE_SPRINKLE_DRIFT_STRENGTH = 0.18;

        let VIEW_W = DESIGN_W;
        let OVERSCAN = 8;
        let W = VIEW_W + OVERSCAN * 2;
        let H = 60;

        let renderScale = HIRES_SCALE;
        let RW = W * renderScale;
        let RH = H * renderScale;
        const ASP = 1.9;
        let NS = 68;
        const BV = 7.9;

        let cellWidth = 8;
        let cellHeight = 13;
        let useAsciiGlyphFallback = false;
        let gravityScale = 1;
        let baseApertureRadiusXCells = 1;
        let baseApertureRadiusYCells = 1;

        let seedY;
        let seedS;
        let seedStartX;
        let seedEndX;
        let density;
        let phase;
        let stepSlash;
        let stepBackslash;
        let stepVertical;
        let edgeCellHash;
        let edgeGranularHash;
        let edgeLocalGrainHash;
        let edgeDropRollHash;
        let edgeResidueRollHash;
        let glyphCode;
        let causticStrength;
        let activeMinX;
        let activeMaxX;
        let adaptiveAngleLUTX;
        let adaptiveAngleLUTY;
        let edgeRadiusLUT = new Float32Array(ANGULAR_RENDER_LUT_SIZE);
        let sprinkleLUT = new Float32Array(ANGULAR_RENDER_LUT_SIZE);
        let coneTaperLUT = new Float32Array(CONE_TAPER_LUT_SIZE + 1);
        const sprinklePowerLUT = new Float32Array(SPRINKLE_POWER_LUT_SIZE + 1);
        const sinLUT = new Float32Array(SIN_LUT_SIZE);
        let apertureVisibilityScratch = 0;
        let apertureProgressScratch = 0;
        let apertureAngleScratch = 0;

        /* One semantic center, deliberately not a circular visible object. */
        const MASS = {
            gm: BASE_GM,
            rx: BASE_RX,
            ry: BASE_RY,
            angle: 0,
            x: 0,
            y: 0
        };


        let t = 0;
        let timeOrigin = window.performance.now();
        let visible = true;
        let pageVisible = !document.hidden;
        let pausedAt = null;
        let navigationLoading = false;
        let paneVisible = isViewVisible();
        let layoutDirtyWhilePaused = false;
        let fieldTimer = 0;
        let nextFieldAt = 0;
        let fieldStep = 0;
        let fieldCostEma = 0;
        let fieldFramesSinceStep = 0;
        let resizeTimer = 0;
        let observer = null;
        let resizeObserver = null;
        let millerLayoutChanging = false;

        let spinClockOrigin = window.performance.now();
        let adaptiveAxisScaleX = 1;
        let adaptiveAxisScaleY = 1;

        /* Dynamic conical light-wing state. Must be explicit in strict mode. */
        let coneExtension = 0;
        let coneTargetExtension = 0;
        let coneForecastExtension = 0;
        let coneTaperPowerNow = CONE_TAPER_POWER;
        let portraitLayout = false;
        let compactViewportLayout = false;
        let adaptiveForecastScaleX = 1;
        let adaptiveForecastScaleY = 1;
        let adaptiveForecastNextClock = 0;
        let cachedAdaptiveTargets = null;
        let apertureVisibleEnvelopeNow = APERTURE_VISIBLE_ENVELOPE;
        let cachedStageGeometry = null;
        let massCos = 1;
        let massSin = 0;
        let lastEdgeLUTAt = -Infinity;
        let lastConeTaperPower = NaN;
        const fieldRows = [];
        const lastRowHTML = [];
        let layoutSignature = "";

        const performanceStats = {
            samples: 0,
            fieldHz: Math.round(1000 / FIELD_FRAME_INTERVAL_MS),
            adaptiveMs: 0,
            traceMs: 0,
            drawMs: 0,
            domMs: 0,
            domWrites: 0,
            rowWrites: 0,
            domSkips: 0,
            frameMs: 0,
            maxFrameMs: 0
        };

        function recordPerformance(key, value) {
            const previous = performanceStats[key] || 0;
            performanceStats[key] = previous
                ? previous * 0.90 + value * 0.10
                : value;
        }

        window.__obscureLensPerformance = performanceStats;

        let destroyed = false;

        (function buildStaticLUTs() {
            for (let i = 0; i <= SPRINKLE_POWER_LUT_SIZE; i += 1) {
                sprinklePowerLUT[i] = Math.pow(
                    i / SPRINKLE_POWER_LUT_SIZE,
                    EDGE_SPRINKLE_POWER
                );
            }
            for (let i = 0; i < SIN_LUT_SIZE; i += 1) {
                sinLUT[i] = Math.sin(Math.PI * 2 * i / SIN_LUT_SIZE);
            }
        })();

        function lookupUnitLUT(buffer, size, q) {
            const u = Math.max(0, Math.min(size, q * size));
            const i0 = Math.floor(u);
            const i1 = Math.min(size, i0 + 1);
            const f = u - i0;
            return buffer[i0] + (buffer[i1] - buffer[i0]) * f;
        }

        function fastSin(angle) {
            const TAU = Math.PI * 2;
            let phase = angle / TAU;
            phase -= Math.floor(phase);
            const u = phase * SIN_LUT_SIZE;
            const i0 = Math.floor(u) % SIN_LUT_SIZE;
            const i1 = (i0 + 1) % SIN_LUT_SIZE;
            const f = u - Math.floor(u);
            return sinLUT[i0] + (sinLUT[i1] - sinLUT[i0]) * f;
        }

        function measureCell() {
            const style = window.getComputedStyle(pre);
            const fontSize = Math.max(1, parseFloat(style.fontSize) || 13);
            const lineHeight = parseFloat(style.lineHeight);
            const metricKey = [
                style.fontFamily,
                style.fontStyle,
                style.fontWeight,
                style.fontStretch,
                style.fontSize,
                style.lineHeight,
                style.letterSpacing,
                style.wordSpacing,
                style.fontVariantLigatures,
                style.fontFeatureSettings
            ].join("\u0001");
            const cachedMetrics = touchLRU(CELL_METRIC_CACHE, metricKey);

            if (cachedMetrics) {
                cellWidth = cachedMetrics.cellWidth;
                cellHeight = cachedMetrics.cellHeight;
                useAsciiGlyphFallback = cachedMetrics.useAsciiGlyphFallback;
                return;
            }

            /*
             * Canvas text metrics are not a reliable proxy for DOM monospace
             * fallback on Android Chromium. In particular, Canvas may resolve
             * a different fallback face than <pre>; a sub-pixel error per
             * glyph then accumulates over the full high-resolution row and
             * makes only its far (right) edge overflow. Measure a real DOM run
             * once per computed typography signature and cache the result.
             */
            const sampleLength = 256;
            const probe = document.createElement("span");
            probe.setAttribute("aria-hidden", "true");
            probe.style.setProperty("position", "fixed", "important");
            probe.style.setProperty("left", "0", "important");
            probe.style.setProperty("top", "0", "important");
            probe.style.setProperty("display", "inline-block", "important");
            probe.style.setProperty("width", "max-content", "important");
            probe.style.setProperty("height", "auto", "important");
            probe.style.setProperty("margin", "0", "important");
            probe.style.setProperty("padding", "0", "important");
            probe.style.setProperty("border", "0", "important");
            probe.style.setProperty("visibility", "hidden", "important");
            probe.style.setProperty("white-space", "pre", "important");
            probe.style.setProperty("font-family", style.fontFamily, "important");
            probe.style.setProperty("font-size", fontSize + "px", "important");
            probe.style.setProperty("font-style", style.fontStyle, "important");
            probe.style.setProperty("font-weight", style.fontWeight, "important");
            probe.style.setProperty("font-variant-ligatures", "none", "important");
            probe.style.setProperty("font-feature-settings", "\"liga\" 0, \"calt\" 0", "important");
            probe.style.setProperty("line-height", style.lineHeight, "important");
            probe.style.setProperty("letter-spacing", style.letterSpacing, "important");
            probe.style.setProperty("word-spacing", style.wordSpacing, "important");
            document.body.appendChild(probe);

            /* Box-drawing glyphs may come from a different Android fallback
             * face than ordinary monospace text. A wider measurement cannot
             * repair that: it merely moves the variably spaced raster away
             * from the camera centre. Detect the mismatch and use metrically
             * stable ASCII strokes on that browser instead. */
            const unicodeGlyphs = ["0", " ", "─", "│", "╱", "╲", "·"];
            const asciiGlyphs = ["0", " ", "_", "|", "/", "\\", "."];
            const widths = new Map();
            let measuredCellHeight = 0;
            const glyphsToMeasure = unicodeGlyphs.concat(asciiGlyphs);
            for (let i = 0; i < glyphsToMeasure.length; i += 1) {
                const glyph = glyphsToMeasure[i];
                probe.textContent = glyph.repeat(sampleLength);
                const glyphRect = probe.getBoundingClientRect();
                if (glyphRect.width > 0 && Number.isFinite(glyphRect.width)) {
                    widths.set(glyph, glyphRect.width / sampleLength);
                }
                if (glyphRect.height > 0 && Number.isFinite(glyphRect.height)) {
                    measuredCellHeight = Math.max(measuredCellHeight, glyphRect.height);
                }
            }
            probe.remove();

            const referenceWidth = widths.get("0") || 0;
            const metricTolerance = Math.max(0.02, referenceWidth * 0.005);
            useAsciiGlyphFallback = Boolean(
                referenceWidth > 0 &&
                unicodeGlyphs.some((glyph) => (
                    !widths.has(glyph) ||
                    Math.abs(widths.get(glyph) - referenceWidth) > metricTolerance
                ))
            );

            if (referenceWidth > 0) {
                const activeGlyphs = useAsciiGlyphFallback
                    ? asciiGlyphs
                    : unicodeGlyphs;
                const activeWidths = activeGlyphs
                    .map((glyph) => widths.get(glyph))
                    .filter((width) => Number.isFinite(width) && width > 0);
                cellWidth = Math.max(1, ...activeWidths);
            } else {
                const canvas = document.createElement("canvas");
                const context = canvas.getContext("2d");
                if (context) {
                    context.font = [
                        style.fontStyle,
                        style.fontWeight,
                        fontSize + "px",
                        style.fontFamily
                    ].join(" ");
                    cellWidth = Math.max(1, context.measureText("0").width);
                } else {
                    cellWidth = fontSize * 0.601;
                }
            }

            cellHeight = measuredCellHeight > 0
                ? measuredCellHeight
                : (Number.isFinite(lineHeight) ? Math.max(1, lineHeight) : fontSize);

            cacheLRU(
                CELL_METRIC_CACHE,
                metricKey,
                { cellWidth, cellHeight, useAsciiGlyphFallback },
                CELL_METRIC_CACHE_LIMIT
            );
        }

        function innerStageSize() {
            const style = window.getComputedStyle(stage);
            const px = (value) => Math.max(0, parseFloat(value) || 0);
            return {
                width: Math.max(
                    1,
                    stage.clientWidth - px(style.paddingLeft) - px(style.paddingRight)
                ),
                height: Math.max(
                    1,
                    stage.clientHeight - px(style.paddingTop) - px(style.paddingBottom)
                )
            };
        }

        function innerCompositionSize() {
            const style = window.getComputedStyle(composition);
            const px = (value) => Math.max(0, parseFloat(value) || 0);
            return {
                width: Math.max(
                    1,
                    composition.clientWidth - px(style.paddingLeft) - px(style.paddingRight)
                ),
                height: Math.max(
                    1,
                    composition.clientHeight - px(style.paddingTop) - px(style.paddingBottom)
                )
            };
        }

        function resolvedComponentLength(customProperty) {
            layoutMetricProbe.style.setProperty(
                "width",
                `var(${customProperty})`,
                "important"
            );
            const width = layoutMetricProbe.getBoundingClientRect().width;
            return Number.isFinite(width) ? Math.max(0, width) : 0;
        }

        function sideBySideRequiredWidth() {
            if (!poemShell) return 0;

            const style = window.getComputedStyle(composition);
            const usefulColumns = Math.max(1, parseFloat(
                style.getPropertyValue("--home-lens-useful-min-columns")
            ) || 80);
            const poemWidth = resolvedComponentLength("--home-poem-measure");
            const poemReserve = resolvedComponentLength("--home-poem-side-reserve");
            const sideGap = resolvedComponentLength("--home-lens-side-gap");
            const sidePadding = resolvedComponentLength("--home-lens-side-padding");

            return poemWidth + poemReserve + sideGap +
                (sidePadding * 2) + (usefulColumns * cellWidth);
        }

        function updateCompositionMode() {
            const available = innerCompositionSize();
            const required = sideBySideRequiredWidth();
            const compact = Boolean(
                poemShell && required > 0 && available.width + 0.5 < required
            );
            const orientationPortrait = Boolean(
                window.matchMedia &&
                window.matchMedia("(orientation: portrait)").matches
            );
            const geometricPortrait = available.height > available.width * 1.12;
            const stacked = compact || orientationPortrait || geometricPortrait;

            composition.classList.toggle("is-compact-composition", compact);
            composition.classList.toggle("is-stacked-composition", stacked);

            if (DEBUG_DIAGNOSTICS) {
                composition.dataset.sideBySideRequiredWidth = required.toFixed(1);
                composition.dataset.compositionWidth = available.width.toFixed(1);
                composition.dataset.compactComposition = compact ? "1" : "0";
            }

            return { compact, portrait: stacked };
        }

        function refreshStageGeometry() {
            const stageRect = stage.getBoundingClientRect();
            const rootRect = root.getBoundingClientRect();
            /*
             * The real clip boundary is the stage border box, not its padding
             * box. Portrait padding is intentional breathing room and may be
             * used by the rotating fringe. This geometry changes only on
             * layout/viewport changes, so keep it out of the animation loop.
             */
            const contentLeft = stageRect.left;
            const contentRight = stageRect.right;
            const contentTop = stageRect.top;
            const contentBottom = stageRect.bottom;
            const centerX = rootRect.left + rootRect.width * 0.5;
            const centerY = rootRect.top + rootRect.height * 0.5;

            const left = Math.max(1, centerX - contentLeft - VIEW_EDGE_SAFETY_PX);
            const right = Math.max(1, contentRight - centerX - VIEW_EDGE_SAFETY_PX);
            const top = Math.max(1, centerY - contentTop - VIEW_EDGE_SAFETY_PX);
            const bottom = Math.max(1, contentBottom - centerY - VIEW_EDGE_SAFETY_PX);

            cachedStageGeometry = {
                left,
                right,
                top,
                bottom,
                verticalAsymmetry: bottom - top,
                horizontalAsymmetry: right - left
            };

            return cachedStageGeometry;
        }

        function stageContentGeometry() {
            return cachedStageGeometry || refreshStageGeometry();
        }

        function rotatedEllipseExtents(rx, ry, cs, sn) {
            return {
                x: Math.sqrt(
                    (rx * cs) * (rx * cs) +
                    (ry * sn) * (ry * sn)
                ),
                y: Math.sqrt(
                    (rx * sn) * (rx * sn) +
                    (ry * cs) * (ry * cs)
                )
            };
        }


        function currentApertureEnvelope(now) {
            let maxOuter = APERTURE_ENVELOPE_MIN;
            const grainMax = EDGE_CELL_GRAIN * 0.5;
            const fadeOuter = EDGE_FADE_WIDTH * 0.24;
            const drifts = edgeDriftState(now);

            for (let i = 0; i < APERTURE_ENVELOPE_SAMPLE_COUNT; i += 1) {
                const angle = Math.PI * 2 * i / APERTURE_ENVELOPE_SAMPLE_COUNT;
                const lowAngle = angle + drifts.low;
                const midAngle = angle + drifts.mid;
                const highAngle = angle + drifts.high;

                const boundary = (
                    EDGE_BASE_RADIUS +
                    angularNoise(lowAngle, 11, EDGE_NOISE_LOW) * EDGE_FRACTAL_LOW +
                    angularNoise(midAngle, 29, EDGE_NOISE_MID) * EDGE_FRACTAL_MID +
                    angularNoise(highAngle, 71, EDGE_NOISE_HIGH) * EDGE_FRACTAL_HIGH +
                    grainMax
                );

                maxOuter = Math.max(
                    maxOuter,
                    boundary + fadeOuter + APERTURE_ENVELOPE_PADDING
                );
            }

            return Math.max(
                APERTURE_ENVELOPE_MIN,
                Math.min(APERTURE_ENVELOPE_MAX, maxOuter)
            );
        }

        function visibleExtentsForScales(
            sx,
            sy,
            cs,
            sn,
            baseRx,
            baseRy,
            envelope
        ) {
            /*
             * Only the actual visible Nexus constrains its size. The former
             * debugging outline no longer participates in layout or rendering.
             */
            return rotatedEllipseExtents(
                baseRx * sx * envelope,
                baseRy * sy * envelope,
                cs,
                sn
            );
        }


        function smoothstep01(value) {
            const x = Math.max(0, Math.min(1, value));
            return x * x * (3 - 2 * x);
        }

        function portraitVerticalWingPriority(radians) {
            /*
             * Portrait layouts progressively lengthen and soften the wings as
             * their local horizontal axis turns vertical. The fitted hull,
             * rather than the device class, limits the available extension.
             */
            if (!portraitLayout) return 0;
            const alignment = Math.abs(Math.sin(radians));
            return smoothstep01(
                (alignment - PORTRAIT_VERTICAL_WING_LOCK_START) /
                Math.max(
                    0.001,
                    PORTRAIT_VERTICAL_WING_LOCK_END -
                    PORTRAIT_VERTICAL_WING_LOCK_START
                )
            );
        }

        function coneTaperPowerForState(radians) {
            const priority = portraitVerticalWingPriority(radians);
            return CONE_TAPER_POWER + (
                CONE_PORTRAIT_VERTICAL_TAPER_POWER - CONE_TAPER_POWER
            ) * priority;
        }

        function coneExtensionLimitForState(radians) {
            /*
             * Non-portrait layouts keep the base extension. Portrait layouts
             * may grow the wings toward 90 degrees if their fitted hull allows
             * it. Compact handsets take part as well: they keep the uniform
             * core scale, but the wings are the only vertical growth.
             */
            if (!portraitLayout) return CONE_MAX_EXTENSION;

            const verticalAlignment = Math.pow(
                Math.abs(Math.sin(radians)),
                CONE_PORTRAIT_VERTICAL_RAMP_POWER
            );

            return CONE_MAX_EXTENSION + (
                CONE_PORTRAIT_VERTICAL_MAX_EXTENSION -
                CONE_MAX_EXTENSION
            ) * verticalAlignment;
        }

        function maxConeExtensionForState(radians, sx, sy, envelope) {
            const geometry = stageContentGeometry();
            const availableX = Math.min(geometry.left, geometry.right) * CONE_EDGE_GUARD;
            const availableY = Math.min(geometry.top, geometry.bottom) * CONE_EDGE_GUARD;
            const cs = Math.cos(radians);
            const sn = Math.sin(radians);
            const taperPower = coneTaperPowerForState(radians);
            const extensionLimit = coneExtensionLimitForState(radians);
            const nominalRx = Math.max(
                1,
                baseApertureRadiusXCells * cellWidth * sx / envelope
            );
            const nominalRy = Math.max(
                1,
                baseApertureRadiusYCells * cellHeight * sy / envelope
            );

            let safeExtension = extensionLimit;

            function constrain(base, coefficient, available) {
                if (Math.abs(base) > available + 0.001) return -1;
                if (Math.abs(coefficient) < 1e-9) return safeExtension;
                const upper = coefficient > 0
                    ? (available - base) / coefficient
                    : (-available - base) / coefficient;
                return upper;
            }

            /*
             * For every sampled hull point, screen-space x/y are affine in
             * coneExtension. Solve the admissible extension directly instead
             * of re-rendering the whole hull through 15 bisection passes.
             * This preserves the exact same sampled fit geometry.
             */
            for (let i = 0; i <= CONE_FIT_SAMPLES; i += 1) {
                const v = -envelope + envelope * 2 * i / CONE_FIT_SAMPLES;
                const y = nominalRy * v;
                const circleTerm = Math.sqrt(
                    Math.max(0, envelope * envelope - v * v)
                );
                const normalizedY = Math.min(
                    1,
                    Math.abs(v) / Math.max(0.001, envelope)
                );
                const taper = Math.pow(
                    Math.max(0, 1 - normalizedY),
                    taperPower
                );
                const baseHalfWidth = nominalRx * circleTerm;
                /*
                 * Rendering applies the cone extension to the complete local
                 * ellipse width at this Y position. The fit must use the same
                 * circle term; omitting it underestimated the wide middle of
                 * each cone and let the rotating hull cross the VIEW edges.
                 */
                const extensionHalfWidth = nominalRx * circleTerm * taper;

                for (let sign = -1; sign <= 1; sign += 2) {
                    const baseX = sign * baseHalfWidth * cs - y * sn;
                    const baseY = sign * baseHalfWidth * sn + y * cs;
                    const coeffX = sign * extensionHalfWidth * cs;
                    const coeffY = sign * extensionHalfWidth * sn;
                    const limitX = constrain(baseX, coeffX, availableX);
                    const limitY = constrain(baseY, coeffY, availableY);
                    if (limitX < 0 || limitY < 0) return 0;
                    safeExtension = Math.min(
                        safeExtension,
                        limitX,
                        limitY
                    );
                    if (safeExtension <= 0) return 0;
                }
            }

            return Math.max(0, Math.min(extensionLimit, safeExtension));
        }

        function computeAdaptiveTargets(radians, envelope) {
            const geometry = stageContentGeometry();
            const cs = Math.cos(radians);
            const sn = Math.sin(radians);

            /*
             * VIEW_W/H describe the complete visible instrument footprint.
             * The nominal ellipse is smaller by the known fringe envelope, so
             * scale=1 means the OUTERMOST frayed coast reaches that footprint,
             * rather than the smooth ellipse itself already touching it.
             */
            const baseRx = Math.max(
                1,
                baseApertureRadiusXCells * cellWidth / envelope
            );
            const baseRy = Math.max(
                1,
                baseApertureRadiusYCells * cellHeight / envelope
            );

            const availableX = Math.min(geometry.left, geometry.right);
            const availableY = Math.min(geometry.top, geometry.bottom);
            const minScale = 0.20;

            function fits(sx, sy) {
                if (
                    sx <= 0 ||
                    sy <= 0 ||
                    sx / sy < SPIN_SCALE_RATIO_MIN ||
                    sx / sy > SPIN_SCALE_RATIO_MAX
                ) {
                    return false;
                }

                const extents = visibleExtentsForScales(
                    sx,
                    sy,
                    cs,
                    sn,
                    baseRx,
                    baseRy,
                    envelope
                );

                return (
                    extents.x <= availableX + 0.001 &&
                    extents.y <= availableY + 0.001
                );
            }

            function maxSafeYForX(sx) {
                let low = Math.max(
                    minScale,
                    sx / SPIN_SCALE_RATIO_MAX
                );
                let high = Math.min(
                    SPIN_MAX_AXIS_SCALE_Y,
                    sx / SPIN_SCALE_RATIO_MIN
                );

                if (low > high || !fits(sx, low)) {
                    return 0;
                }

                for (let i = 0; i < SPIN_FIT_BISECT_STEPS; i += 1) {
                    const mid = (low + high) * 0.5;
                    if (fits(sx, mid)) {
                        low = mid;
                    } else {
                        high = mid;
                    }
                }

                return low;
            }

            /*
             * Maximise visible area inside the current parent distances. Width
             * and height are free variables, so a 45° turn no longer causes a
             * uniform √2 shrink. A mild ratio bound prevents pathological
             * needle-like shapes while still allowing real portrait adaptation.
             */
            let bestX = minScale;
            let bestY = minScale;
            let bestScore = 0;
            let bestIndex = 0;

            function consider(sx, index) {
                const sy = maxSafeYForX(sx);
                if (!sy) return;
                const ratio = sx / Math.max(0.0001, sy);
                const roundnessPenalty = Math.max(
                    0.55,
                    1 - Math.abs(Math.log(ratio)) * SPIN_ROUNDNESS_BIAS
                );
                const score = sx * sy * roundnessPenalty;
                if (score > bestScore) {
                    bestScore = score;
                    bestX = sx;
                    bestY = sy;
                    bestIndex = index;
                }
            }

            for (let i = 0; i <= SPIN_FIT_COARSE_STEPS; i += 1) {
                const sx = minScale + (
                    SPIN_MAX_AXIS_SCALE_X - minScale
                ) * i / SPIN_FIT_COARSE_STEPS;
                consider(sx, i);
            }

            const coarseStep = (
                SPIN_MAX_AXIS_SCALE_X - minScale
            ) / SPIN_FIT_COARSE_STEPS;
            const refineLow = Math.max(
                minScale,
                minScale + (bestIndex - 1) * coarseStep
            );
            const refineHigh = Math.min(
                SPIN_MAX_AXIS_SCALE_X,
                minScale + (bestIndex + 1) * coarseStep
            );

            for (let i = 0; i <= SPIN_FIT_REFINE_STEPS; i += 1) {
                const sx = refineLow + (
                    refineHigh - refineLow
                ) * i / SPIN_FIT_REFINE_STEPS;
                consider(sx, bestIndex);
            }

            /* Very small emergency fallback for pathological resize moments. */
            if (!bestScore) {
                const tiny = Math.max(
                    0.08,
                    Math.min(
                        0.30,
                        availableX /
                            Math.max(1, baseRx * envelope),
                        availableY /
                            Math.max(1, baseRy * envelope)
                    )
                );
                bestX = tiny;
                bestY = tiny;
            }

            /*
             * Portrait near 90° needs a different allocation order. The local
             * X axis is the wing axis and maps almost vertically on screen.
             * If the generic area maximiser is allowed to enlarge that axis
             * first, it consumes the very vertical surplus the light wings are
             * supposed to reveal. Progressively lock the core back to a true
             * round scale based on the tighter axis and reserve a small amount
             * of additional headroom for the cone. At 0° this weight is zero,
             * so the successful horizontal composition is untouched.
             */
            if (compactViewportLayout) {
                /*
                 * Phones may scale the complete Lens down to fit, but may not
                 * stretch its local axes independently. This preserves the
                 * same physical proportions throughout rotation and prevents
                 * the former tall/narrow portrait deformation.
                 */
                const uniformScale = Math.min(bestX, bestY);
                bestX = uniformScale;
                bestY = uniformScale;
            } else {
                const verticalWingPriority = portraitVerticalWingPriority(radians);
                if (verticalWingPriority > 0) {
                    const roundScale = Math.min(bestX, bestY);
                    const reservedRoundScale = roundScale * (
                        1 - (1 - PORTRAIT_VERTICAL_CORE_RESERVE) *
                        verticalWingPriority
                    );
                    bestX += (reservedRoundScale - bestX) * verticalWingPriority;
                    bestY += (reservedRoundScale - bestY) * verticalWingPriority;
                }
            }

            return {
                x: bestX,
                y: bestY,
                availableX,
                availableY,
                topClearance: geometry.top,
                bottomClearance: geometry.bottom,
                verticalAsymmetry: geometry.verticalAsymmetry
            };
        }

        function rebuildAdaptiveAngleLUT() {
            const slots = Math.ceil(360 / ADAPTIVE_LUT_STEP_DEG);
            adaptiveAngleLUTX = new Float32Array(slots + 1);
            adaptiveAngleLUTY = new Float32Array(slots + 1);

            for (let i = 0; i <= slots; i += 1) {
                const degrees = Math.min(360, i * ADAPTIVE_LUT_STEP_DEG);
                const radians = degrees * Math.PI / 180;
                /* Envelope cancels algebraically in the core ellipse fit. */
                const targets = computeAdaptiveTargets(radians, 1);
                adaptiveAngleLUTX[i] = targets.x;
                adaptiveAngleLUTY[i] = targets.y;
            }
        }

        function adaptiveTargetsFromLUT(radians) {
            if (!adaptiveAngleLUTX || !adaptiveAngleLUTY) {
                return computeAdaptiveTargets(radians, 1);
            }

            const geometry = stageContentGeometry();
            let degrees = radians * 180 / Math.PI;
            degrees %= 360;
            if (degrees < 0) degrees += 360;

            const u = degrees / ADAPTIVE_LUT_STEP_DEG;
            const i0 = Math.floor(u);
            const maxIndex = adaptiveAngleLUTX.length - 1;
            const i1 = Math.min(maxIndex, i0 + 1);
            const f = u - i0;
            const x = adaptiveAngleLUTX[i0] + (adaptiveAngleLUTX[i1] - adaptiveAngleLUTX[i0]) * f;
            const y = adaptiveAngleLUTY[i0] + (adaptiveAngleLUTY[i1] - adaptiveAngleLUTY[i0]) * f;

            return {
                x,
                y,
                availableX: Math.min(geometry.left, geometry.right),
                availableY: Math.min(geometry.top, geometry.bottom),
                topClearance: geometry.top,
                bottomClearance: geometry.bottom,
                verticalAsymmetry: geometry.verticalAsymmetry
            };
        }

        function updateAdaptiveRotation(clockNow, immediate, simulationNow) {
            let forecastRefreshed = false;
            const elapsed = Math.max(0, (clockNow - spinClockOrigin) / 1000);
            const angle = reduced
                ? 0
                : (elapsed * 360 / SPIN_PERIOD) % 360;
            const radians = angle * Math.PI / 180;
            /*
             * The angle here is only the geometry clock used by the adaptive
             * fit. The visible camera rotation belongs to the CSS compositor.
             * Keeping those responsibilities separate prevents trace/draw DOM
             * work from making the slow 240 s rotation visibly stutter.
             */
            const edgeNow = Number.isFinite(simulationNow) ? simulationNow : t;
            coneTaperPowerNow = coneTaperPowerForState(radians);

            /*
             * Forecast geometry is intentionally refreshed below display FPS.
             * Rotation is extremely slow (240 s/rev), so recalculating the
             * expensive multi-angle fit every 160 ms is visually continuous
             * while avoiding a large mobile CPU cost. The actual scale still
             * interpolates on every animation frame.
             */
            if (
                immediate ||
                !cachedAdaptiveTargets ||
                clockNow >= adaptiveForecastNextClock
            ) {
                forecastRefreshed = true;
                apertureVisibleEnvelopeNow = currentApertureEnvelope(edgeNow);
                const refreshedTargets = adaptiveTargetsFromLUT(radians);
                let refreshedForecastX = refreshedTargets.x;
                let refreshedForecastY = refreshedTargets.y;

                coneTargetExtension = maxConeExtensionForState(
                    radians,
                    refreshedTargets.x,
                    refreshedTargets.y,
                    apertureVisibleEnvelopeNow
                );
                let refreshedConeForecast = coneTargetExtension;

                /*
                 * Axis and cone forecasts share the same future geometry. The
                 * previous implementation recomputed every future envelope and
                 * fit twice; this keeps the exact same samples/weights but only
                 * evaluates each future state once.
                 */
                if (!reduced) {
                    for (let i = 1; i <= SPIN_SHRINK_LOOKAHEAD_SAMPLES; i += 1) {
                        const futureSeconds = (
                            SPIN_SHRINK_LOOKAHEAD_SECONDS *
                            i / SPIN_SHRINK_LOOKAHEAD_SAMPLES
                        );
                        const futureElapsed = elapsed + futureSeconds;
                        const futureAngle = (
                            futureElapsed * 360 / SPIN_PERIOD
                        ) % 360;
                        const futureRadians = futureAngle * Math.PI / 180;
                        const futureEnvelope = currentApertureEnvelope(
                            edgeNow + futureSeconds
                        );
                        const futureTargets = adaptiveTargetsFromLUT(
                            futureRadians
                        );

                        const proximity = i / SPIN_SHRINK_LOOKAHEAD_SAMPLES;
                        const axisWarningWeight = 0.28 + proximity * 0.72;
                        const warnedX = refreshedTargets.x + (
                            futureTargets.x - refreshedTargets.x
                        ) * axisWarningWeight;
                        const warnedY = refreshedTargets.y + (
                            futureTargets.y - refreshedTargets.y
                        ) * axisWarningWeight;

                        refreshedForecastX = Math.min(
                            refreshedForecastX,
                            warnedX
                        );
                        refreshedForecastY = Math.min(
                            refreshedForecastY,
                            warnedY
                        );

                        const futureCone = maxConeExtensionForState(
                            futureRadians,
                            futureTargets.x,
                            futureTargets.y,
                            futureEnvelope
                        );
                        const coneWarningWeight = 0.22 + proximity * 0.78;
                        const warnedCone = coneTargetExtension + (
                            futureCone - coneTargetExtension
                        ) * coneWarningWeight;
                        refreshedConeForecast = Math.min(
                            refreshedConeForecast,
                            warnedCone
                        );
                    }
                }

                adaptiveForecastScaleX = (
                    refreshedForecastX * SPIN_FORECAST_GUARD
                );
                adaptiveForecastScaleY = (
                    refreshedForecastY * SPIN_FORECAST_GUARD
                );
                coneForecastExtension = refreshedConeForecast;
                cachedAdaptiveTargets = refreshedTargets;
                adaptiveForecastNextClock = (
                    clockNow + SPIN_FORECAST_REFRESH_MS
                );
            }

            const targets = cachedAdaptiveTargets;
            const forecastX = adaptiveForecastScaleX;
            const forecastY = adaptiveForecastScaleY;

            if (immediate) {
                adaptiveAxisScaleX = Math.min(targets.x, forecastX);
                adaptiveAxisScaleY = Math.min(targets.y, forecastY);
            } else {
                function settleAxis(current, currentLimit, forecastLimit) {
                    const desired = forecastLimit < current
                        ? current + (
                            forecastLimit - current
                        ) * SPIN_AXIS_SHRINK_SMOOTHING
                        : current + (
                            currentLimit - current
                        ) * SPIN_AXIS_GROW_SMOOTHING;

                    /*
                     * Normal rotation should already be below this limit due
                     * to the forecast. This guard is only for real viewport
                     * changes / browser chrome jumps where clipping safety must
                     * win over continuity.
                     */
                    if (desired > currentLimit * (1 + SPIN_CURRENT_SAFETY_EPSILON)) {
                        return currentLimit;
                    }

                    return desired;
                }

                adaptiveAxisScaleX = settleAxis(
                    adaptiveAxisScaleX,
                    targets.x,
                    forecastX
                );
                adaptiveAxisScaleY = settleAxis(
                    adaptiveAxisScaleY,
                    targets.y,
                    forecastY
                );
            }

            const coneDesired = Math.min(
                coneTargetExtension,
                coneForecastExtension
            );
            if (immediate) {
                coneExtension = coneDesired;
            } else {
                /* Forecasting starts the contraction before the tighter angle
                 * arrives, so both shortening and extension can use the same
                 * continuous easing without a one-frame safety snap. */
                coneExtension += (
                    coneDesired - coneExtension
                ) * CONE_GROW_SMOOTHING;
            }


            if (DEBUG_DIAGNOSTICS) {
                pre.dataset.spinAngle = angle.toFixed(2);
                pre.dataset.adaptiveAxisScaleX = adaptiveAxisScaleX.toFixed(3);
                pre.dataset.adaptiveAxisScaleY = adaptiveAxisScaleY.toFixed(3);
                pre.dataset.forecastAxisScaleX = forecastX.toFixed(3);
                pre.dataset.forecastAxisScaleY = forecastY.toFixed(3);
                pre.dataset.availableRadiusX = targets.availableX.toFixed(2);
                pre.dataset.availableRadiusY = targets.availableY.toFixed(2);
                pre.dataset.topClearance = targets.topClearance.toFixed(2);
                pre.dataset.bottomClearance = targets.bottomClearance.toFixed(2);
                pre.dataset.verticalAsymmetry = targets.verticalAsymmetry.toFixed(2);
                pre.dataset.apertureEnvelopeNow = apertureVisibleEnvelopeNow.toFixed(3);
                pre.dataset.coneExtension = coneExtension.toFixed(3);
                pre.dataset.coneTargetExtension = coneTargetExtension.toFixed(3);
                pre.dataset.coneForecastExtension = coneForecastExtension.toFixed(3);
            }

            return forecastRefreshed;
        }

        function noise(index, salt) {
            const value = Math.sin((index + 1) * 12.9898 + salt * 78.233) * 43758.5453;
            return value - Math.floor(value);
        }

        function layout() {
            measureCell();
            const compositionMode = updateCompositionMode();
            const available = innerStageSize();
            const portrait = compositionMode.portrait;
            portraitLayout = portrait;
            compactViewportLayout = compositionMode.compact;
            /*
             * In portrait the RENDER BUFFER is intentionally taller, giving
             * the rotating circular Nexus extra rows above/below. Width is
             * still capped below the stage width so the frayed coast keeps
             * lateral breathing room.
             */
            const targetAspect = portrait
                ? PORTRAIT_RENDER_PHYSICAL_ASPECT
                : DESKTOP_RENDER_PHYSICAL_ASPECT;
            const minViewW = portrait
                ? PORTRAIT_MIN_VIEW_W
                : DESKTOP_MIN_VIEW_W;

            const widthBudget = available.width * (
                portrait ? PORTRAIT_WIDTH_USAGE : 1
            );
            const heightBudget = available.height * (
                portrait ? PORTRAIT_HEIGHT_USAGE : 1
            );

            const maxByWidth = Math.floor(
                widthBudget / cellWidth
            );
            const maxByHeight = Math.floor(
                heightBudget /
                Math.max(0.001, cellWidth * targetAspect)
            );

            let chosen = Math.min(
                DESIGN_W,
                maxByWidth,
                maxByHeight
            );

            /*
             * Do not force a desktop-sized minimum onto narrow phones. The
             * previous 36-column floor could exceed the real mobile budget and
             * was one source of the visibly cut-off composition.
             */
            VIEW_W = Math.max(
                Math.min(minViewW, maxByWidth, maxByHeight),
                chosen
            );
            VIEW_W = Math.max(20, VIEW_W);

            H = Math.max(
                portrait ? 24 : 20,
                Math.round(
                    VIEW_W *
                    cellWidth *
                    targetAspect /
                    cellHeight
                )
            );

            /*
             * Final defensive fit against browser chrome / dynamic viewport
             * changes. Both dimensions are checked in physical pixels.
             */
            while (
                VIEW_W > 20 &&
                (
                    VIEW_W * cellWidth > widthBudget ||
                    H * cellHeight > heightBudget
                )
            ) {
                VIEW_W -= 1;
                H = Math.max(
                    portrait ? 24 : 20,
                    Math.round(
                        VIEW_W *
                        cellWidth *
                        targetAspect /
                        cellHeight
                    )
                );
            }

            OVERSCAN = portrait
                ? Math.max(
                    10,
                    Math.min(
                        PORTRAIT_CONE_OVERSCAN_MAX,
                        Math.round(VIEW_W * PORTRAIT_CONE_OVERSCAN_RATIO)
                    )
                )
                : Math.max(
                    8,
                    Math.min(34, Math.round(VIEW_W * 0.30))
                );
            W = VIEW_W + OVERSCAN * 2;

            /* Preserve the detailed 2× terminal raster on mobile as well. */
            renderScale = HIRES_SCALE;
            RW = W * renderScale;
            RH = H * renderScale;

            /*
             * Physical streamline population stays tied to the calibrated
             * simulation, not to render resolution.
             */
            NS = Math.max(
                34,
                Math.round(H * 2.25)
            );

            const widthRatio = VIEW_W / REFERENCE_W;
            gravityScale = Math.pow(REFERENCE_W / VIEW_W, 0.34);
            MASS.gm = BASE_GM * gravityScale;
            MASS.rx = BASE_RX * Math.pow(widthRatio, 0.46);
            MASS.ry = BASE_RY * Math.pow(widthRatio, 0.46);

            seedY = new Float32Array(NS);
            seedS = new Float32Array(NS);
            seedStartX = new Float32Array(NS);
            seedEndX = new Float32Array(NS);

            const cameraLeft = OVERSCAN;
            const cameraRight = OVERSCAN + VIEW_W - 1;

            for (let k = 0; k < NS; k += 1) {
                seedY[k] = (k + 0.5) * H / NS;
                seedS[k] = 1 + (0.5 - k / NS) * 0.075;

                const leftSpill = Math.max(
                    2,
                    Math.min(OVERSCAN, Math.round(OVERSCAN * (0.48 + noise(k, 1) * 0.52)))
                );
                const rightSpill = Math.max(
                    2,
                    Math.min(OVERSCAN, Math.round(OVERSCAN * (0.48 + noise(k, 2) * 0.52)))
                );

                seedEndX[k] = cameraLeft - leftSpill;
                seedStartX[k] = cameraRight + rightSpill;
            }

            density = new Float32Array(RW * RH);
            phase = new Float32Array(RW * RH);
            stepSlash = new Uint8Array(RW * RH);
            stepBackslash = new Uint8Array(RW * RH);
            stepVertical = new Uint8Array(RW * RH);

            const rasterCells = RW * RH;
            const hashKey = RW + "x" + RH;
            let staticHashes = touchLRU(STATIC_HASH_CACHE, hashKey);

            if (!staticHashes) {
                staticHashes = {
                    edgeCellHash: new Uint16Array(rasterCells),
                    edgeGranularHash: new Uint16Array(rasterCells),
                    edgeLocalGrainHash: new Uint16Array(rasterCells),
                    edgeDropRollHash: new Uint16Array(rasterCells),
                    edgeResidueRollHash: new Uint16Array(rasterCells)
                };

                for (let y = 0; y < RH; y += 1) {
                    for (let x = 0; x < RW; x += 1) {
                        const offset = y * RW + x;
                        staticHashes.edgeCellHash[offset] = Math.round(ellipseEdgeHash(x, y) * 65535);
                        staticHashes.edgeGranularHash[offset] = Math.round(ellipseEdgeHash(x + 313, y + 571) * 65535);
                        staticHashes.edgeLocalGrainHash[offset] = Math.round(ellipseEdgeHash(x + 149, y + 227) * 65535);
                        staticHashes.edgeDropRollHash[offset] = Math.round(ellipseEdgeHash(x + 71, y + 113) * 65535);
                        staticHashes.edgeResidueRollHash[offset] = Math.round(ellipseEdgeHash(x + 503, y + 887) * 65535);
                    }
                }

                cacheLRU(
                    STATIC_HASH_CACHE,
                    hashKey,
                    staticHashes,
                    STATIC_HASH_CACHE_LIMIT
                );
            }

            edgeCellHash = staticHashes.edgeCellHash;
            edgeGranularHash = staticHashes.edgeGranularHash;
            edgeLocalGrainHash = staticHashes.edgeLocalGrainHash;
            edgeDropRollHash = staticHashes.edgeDropRollHash;
            edgeResidueRollHash = staticHashes.edgeResidueRollHash;
            glyphCode = new Uint8Array(rasterCells);
            causticStrength = new Float32Array(rasterCells);
            activeMinX = new Int32Array(RH);
            activeMaxX = new Int32Array(RH);

            const cameraPixelWidth = VIEW_W * cellWidth;
            const cameraPixelHeight = H * cellHeight;
            const fieldPixelWidth = RW * cellWidth;
            const fieldPixelHeight = RH * cellHeight;

            /*
             * More raster rows now create rotation headroom rather than a
             * taller ellipse. The base visible coast is physically circular:
             * identical pixel radii are converted back into X/Y terminal-cell
             * radii. Adaptive rotation may subsequently use the spare axes.
             */
            const baseApertureRadiusPixels = Math.max(
                1,
                Math.min(cameraPixelWidth, cameraPixelHeight) *
                    0.5 * BASE_APERTURE_USAGE
            );
            baseApertureRadiusXCells = Math.max(
                1,
                baseApertureRadiusPixels / cellWidth
            );
            baseApertureRadiusYCells = Math.max(
                1,
                baseApertureRadiusPixels *
                    BASE_APERTURE_PHYSICAL_ASPECT / cellHeight
            );

            root.style.setProperty("width", cameraPixelWidth + "px", "important");
            root.style.setProperty("height", cameraPixelHeight + "px", "important");
            root.style.setProperty("--lens-spin-period", SPIN_PERIOD + "s");
            camera.style.setProperty("width", cameraPixelWidth + "px", "important");
            camera.style.setProperty("height", cameraPixelHeight + "px", "important");
            pre.style.setProperty("width", fieldPixelWidth + "px", "important");
            pre.style.setProperty("height", fieldPixelHeight + "px", "important");
            pre.style.setProperty(
                "left",
                (-OVERSCAN * cellWidth) + "px",
                "important"
            );
            pre.style.setProperty("top", "0px", "important");
            pre.style.setProperty("--lens-render-scale", String(renderScale));
            pre.style.setProperty(
                "--lens-render-inverse",
                String(1 / renderScale)
            );

            /* Required by the CSS quality selector; not diagnostic. */
            pre.dataset.renderScale = String(renderScale);

            if (DEBUG_DIAGNOSTICS) {
                pre.dataset.visibleCols = String(VIEW_W);
                pre.dataset.visibleRows = String(H);
                pre.dataset.renderCols = String(RW);
                pre.dataset.renderRows = String(RH);
                pre.dataset.overscanCols = String(OVERSCAN);
                pre.dataset.simulationCols = String(W);
                pre.dataset.cellWidth = cellWidth.toFixed(2);
                pre.dataset.cellHeight = cellHeight.toFixed(2);
                pre.dataset.gravityScale = gravityScale.toFixed(3);
                pre.dataset.rotatingCamera = "true";
                pre.dataset.cameraRotationPeriod = "240s";
                pre.dataset.gravitySoftening = String(SOFTENING);
                pre.dataset.gravityAccelCap = String(ACCEL_CAP);
                pre.dataset.causticTieRatio = String(CAUSTIC_TIE_RATIO);
                pre.dataset.causticMinScore = String(CAUSTIC_MIN_SCORE);
                pre.dataset.causticBridgeFactor = String(CAUSTIC_BRIDGE_FACTOR);
                pre.dataset.verticalGlyphRatio = String(VERTICAL_GLYPH_RATIO);
                pre.dataset.recoveryStart = String(RECOVERY_START);
                pre.dataset.recoverySpan = String(RECOVERY_SPAN);
                pre.dataset.recoveryYRate = String(RECOVERY_Y_RATE);
                pre.dataset.recoveryXRate = String(RECOVERY_X_RATE);
                pre.dataset.coreMaskScale = String(CORE_MASK_SCALE);
                pre.dataset.edgeBaseRadius = String(EDGE_BASE_RADIUS);
                pre.dataset.edgeFadeWidth = String(EDGE_FADE_WIDTH);
                pre.dataset.edgeFractalLow = String(EDGE_FRACTAL_LOW);
                pre.dataset.edgeFractalMid = String(EDGE_FRACTAL_MID);
                pre.dataset.edgeFractalHigh = String(EDGE_FRACTAL_HIGH);
                pre.dataset.edgeSprinkleStart = String(EDGE_SPRINKLE_START);
                pre.dataset.edgeSprinkleMax = String(EDGE_SPRINKLE_MAX);
                pre.dataset.edgeSprinklePower = String(EDGE_SPRINKLE_POWER);
                pre.dataset.edgeResidueStart = String(EDGE_RESIDUE_START);
                pre.dataset.edgeResidueMax = String(EDGE_RESIDUE_MAX);
                pre.dataset.edgeLowDriftPeriod = String(EDGE_LOW_DRIFT_PERIOD);
                pre.dataset.edgeMidDriftPeriod = String(EDGE_MID_DRIFT_PERIOD);
                pre.dataset.edgeHighDriftPeriod = String(EDGE_HIGH_DRIFT_PERIOD);
                pre.dataset.edgeSprinkleDriftPeriod = String(EDGE_SPRINKLE_DRIFT_PERIOD);
                pre.dataset.edgeSprinkleDriftStrength = String(EDGE_SPRINKLE_DRIFT_STRENGTH);
                pre.dataset.orientation = portrait ? "portrait" : "landscape";
                pre.dataset.physicalAspect = targetAspect.toFixed(3);
                pre.dataset.renderPhysicalAspect = targetAspect.toFixed(3);
                pre.dataset.baseAperturePhysicalAspect = BASE_APERTURE_PHYSICAL_ASPECT.toFixed(3);
                pre.dataset.baseApertureRadiusXCells = baseApertureRadiusXCells.toFixed(3);
                pre.dataset.baseApertureRadiusYCells = baseApertureRadiusYCells.toFixed(3);
                pre.dataset.widthBudget = widthBudget.toFixed(1);
                pre.dataset.heightBudget = heightBudget.toFixed(1);
                pre.dataset.adaptiveRotatingAperture = "true";
                pre.dataset.spinPeriod = String(SPIN_PERIOD);
                pre.dataset.apertureVisibleEnvelope = String(APERTURE_VISIBLE_ENVELOPE);
                pre.dataset.spinMaxAxisScaleX = String(SPIN_MAX_AXIS_SCALE_X);
                pre.dataset.spinMaxAxisScaleY = String(SPIN_MAX_AXIS_SCALE_Y);
                pre.dataset.spinScaleRatioMin = String(SPIN_SCALE_RATIO_MIN);
                pre.dataset.spinScaleRatioMax = String(SPIN_SCALE_RATIO_MAX);
                pre.dataset.spinRoundnessBias = String(SPIN_ROUNDNESS_BIAS);
                pre.dataset.coneMaxExtension = String(CONE_MAX_EXTENSION);
                pre.dataset.conePortraitVerticalMaxExtension = String(CONE_PORTRAIT_VERTICAL_MAX_EXTENSION);
                pre.dataset.portraitVerticalCoreReserve = String(PORTRAIT_VERTICAL_CORE_RESERVE);
                pre.dataset.portraitConeOverscanRatio = String(PORTRAIT_CONE_OVERSCAN_RATIO);
                pre.dataset.coneTaperPower = String(CONE_TAPER_POWER);
                pre.dataset.conePortraitVerticalTaperPower = String(CONE_PORTRAIT_VERTICAL_TAPER_POWER);
                pre.dataset.spinShrinkSmoothing = String(SPIN_AXIS_SHRINK_SMOOTHING);
                pre.dataset.spinGrowSmoothing = String(SPIN_AXIS_GROW_SMOOTHING);
                pre.dataset.spinShrinkLookaheadSeconds = String(SPIN_SHRINK_LOOKAHEAD_SECONDS);
                pre.dataset.spinShrinkLookaheadSamples = String(SPIN_SHRINK_LOOKAHEAD_SAMPLES);
                pre.dataset.spinForecastRefreshMs = String(SPIN_FORECAST_REFRESH_MS);

            }

            refreshStageGeometry();
            rebuildAdaptiveAngleLUT();
            cachedAdaptiveTargets = null;
            adaptiveForecastNextClock = 0;
            updateAdaptiveRotation(window.performance.now(), true, t);
            layoutSignature = readLayoutSignature();
        }

        function place(now) {
            /*
             * Gravity is a condition of the field, not a fast moving actor.
             * Two weakly incommensurate components prevent an obvious pendulum
             * loop while upper, middle and lower regions become affected during
             * a normal minute of viewing.
             */
            const TAU = Math.PI * 2;

            const apertureCenterX = OVERSCAN + VIEW_W * 0.5;
            const apertureCenterY = H * 0.5;
            const rawMassX = (
                apertureCenterX +
                baseApertureRadiusXCells * (
                    Math.sin(now * TAU / 110) * 0.36 +
                    Math.sin(now * TAU / 173) * 0.060
                )
            );

            const motionH = Math.min(
                REFERENCE_H,
                baseApertureRadiusYCells * 2
            );
            const rawMassY = (
                apertureCenterY +
                motionH * (
                    Math.cos(now * TAU / 85) * 0.30 +
                    Math.sin(now * TAU / 137) * 0.04
                )
            );

            MASS.x = apertureCenterX + (
                rawMassX - apertureCenterX
            ) * adaptiveAxisScaleX;
            MASS.y = apertureCenterY + (
                rawMassY - apertureCenterY
            ) * adaptiveAxisScaleY;

            /* Nearly fixed anisotropy: no visibly rotating hidden object. */
            MASS.angle = Math.sin(now * TAU / 240) * 0.035;
            massCos = Math.cos(MASS.angle);
            massSin = Math.sin(MASS.angle);
        }

        function coreMetric(x, y) {
            const dx = x - MASS.x;
            const dy = (y - MASS.y) * ASP;
            const qx = dx * massCos + dy * massSin;
            const qy = -dx * massSin + dy * massCos;
            const rx = MASS.rx * CORE_MASK_SCALE * adaptiveAxisScaleX;
            const ry = MASS.ry * CORE_MASK_SCALE * adaptiveAxisScaleY;
            return (qx * qx) / (rx * rx) + (qy * qy) / (ry * ry);
        }

        function inCore(x, y) {
            return coreMetric(x, y) < 1;
        }

        function addVote(buffer, offset) {
            if (offset >= 0 && offset < buffer.length && buffer[offset] < 255) {
                buffer[offset] += 1;
            }
        }

        function recordRasterStep(offset, direction, vertical) {
            if (vertical) {
                addVote(stepVertical, offset);
                return;
            }

            if (direction > 0) {
                addVote(stepBackslash, offset);
            } else {
                addVote(stepSlash, offset);
            }
        }

        function trace(now) {
            place(now);
            density.fill(0);
            phase.fill(0);
            stepSlash.fill(0);
            stepBackslash.fill(0);
            stepVertical.fill(0);
            glyphCode.fill(0);
            causticStrength.fill(0);
            activeMinX.fill(RW);
            activeMaxX.fill(-1);

            const dt = 0.06;
            const invRecoverySpan = 1 / RECOVERY_SPAN;
            const massX = MASS.x;
            const massY = MASS.y;
            const gm = MASS.gm;
            const cosA = massCos;
            const sinA = massSin;

            for (let k = 0; k < NS; k += 1) {
                /* Start exactly at the calculated right boundary.  An extra
                 * upstream offset makes the populated field wider only on the
                 * right and defeats the otherwise symmetric fit geometry. */
                let X = seedStartX[k];
                let Y = seedY[k];
                const baseUx = -BV * seedS[k];
                let ux = baseUx;
                let uy = 0.025;
                let arc = 0;
                let lastCell = -1;
                let lastIy = -1;
                let stepDirection = 0;
                let pendingDirection = 0;
                let pendingCount = 0;

                const maxSteps = Math.ceil(
                    (seedStartX[k] - seedEndX[k] + 10) / (BV * dt)
                ) + 36;

                for (let step = 0; step < maxSteps; step += 1) {
                    /* Scalar mass integration: no per-step object allocation. */
                    const dx = X - massX;
                    const dy = (Y - massY) * ASP;
                    const qx = dx * cosA + dy * sinA;
                    const qy = -dx * sinA + dy * cosA;
                    const r2 = dx * dx + dy * dy;
                    const r = Math.sqrt(r2) + 0.001;
                    const localR2 = qx * qx + qy * qy;
                    const cosDoubleTheta = localR2 > 1e-14
                        ? (qx * qx - qy * qy) / localR2
                        : 1;
                    const anisotropy = 1 + 0.07 * cosDoubleTheta;
                    const acceleration = Math.min(
                        ACCEL_CAP,
                        gm * anisotropy / (r2 + SOFTENING)
                    );
                    ux += (-dx / r) * acceleration * dt;
                    uy += (-dy / r) * acceleration / ASP * dt;

                    const downstream = massX - X;
                    if (downstream > RECOVERY_START) {
                        let rq = (downstream - RECOVERY_START) * invRecoverySpan;
                        rq = rq <= 0 ? 0 : (rq >= 1 ? 1 : rq);
                        rq = rq * rq * (3 - 2 * rq);
                        const xz = RECOVERY_X_RATE * rq * dt;
                        const yz = RECOVERY_Y_RATE * rq * dt;
                        /*
                         * z <= 0.036 here. Third-order 1-exp(-z) is accurate
                         * well below raster visibility and avoids two exp()
                         * calls (or two LUT/interpolation calls) per step.
                         */
                        const xBlend = xz - xz * xz * 0.5 + xz * xz * xz / 6;
                        const yBlend = yz - yz * yz * 0.5 + yz * yz * yz / 6;
                        ux += (baseUx - ux) * xBlend;
                        uy *= (1 - yBlend);
                    }

                    const speed = Math.sqrt(ux * ux + uy * uy);
                    if (speed > 14) {
                        const speedScale = 14 / speed;
                        ux *= speedScale;
                        uy *= speedScale;
                    }

                    X += ux * dt;
                    Y += uy * dt;
                    arc += speed * dt;

                    if (X < seedEndX[k] || Y < -1 || Y > H + 1) break;

                    const ix = Math.floor(X * renderScale);
                    const iy = Math.floor(Y * renderScale);
                    if (ix < 0 || ix >= RW || iy < 0 || iy >= RH) continue;

                    const offset = iy * RW + ix;
                    if (offset !== lastCell) {
                        density[offset] += 1;
                        if (ix < activeMinX[iy]) activeMinX[iy] = ix;
                        if (ix > activeMaxX[iy]) activeMaxX[iy] = ix;

                        if (lastCell >= 0 && iy !== lastIy) {
                            const rowDelta = iy - lastIy;
                            const rawDirection = rowDelta > 0 ? 1 : -1;
                            const ax = Math.abs(ux);
                            const ay = Math.abs(uy * ASP);
                            const ratio = ay / Math.max(0.0001, ax);
                            const strong = Math.abs(rowDelta) > 1 || ratio >= 0.48;

                            if (stepDirection === 0) stepDirection = rawDirection;

                            if (rawDirection !== stepDirection && !strong) {
                                if (pendingDirection === rawDirection) {
                                    pendingCount += 1;
                                } else {
                                    pendingDirection = rawDirection;
                                    pendingCount = 1;
                                }

                                if (pendingCount >= 2) {
                                    stepDirection = rawDirection;
                                    pendingDirection = 0;
                                    pendingCount = 0;
                                } else {
                                    lastCell = offset;
                                    lastIy = iy;
                                    phase[offset] = arc;
                                    continue;
                                }
                            } else {
                                if (rawDirection !== stepDirection) stepDirection = rawDirection;
                                pendingDirection = 0;
                                pendingCount = 0;
                            }

                            recordRasterStep(
                                offset,
                                stepDirection,
                                Math.abs(rowDelta) > 1 || ratio >= VERTICAL_GLYPH_RATIO
                            );
                        }

                        lastCell = offset;
                        lastIy = iy;
                    }

                    phase[offset] = arc;
                }
            }

            prepareGlyphClassification();
        }


        function prepareGlyphClassification() {
            /*
             * Compute all three directional neighbourhood scores in one pass.
             * The former classifier walked the same five neighbours separately
             * for vertical/slash/backslash and then revisited them for caustics.
             */
            for (let y = 0; y < RH; y += 1) {
                const minX = activeMinX[y];
                const maxX = activeMaxX[y];
                if (maxX < minX) continue;
                const row = y * RW;
                const rowUp = row - RW;
                const rowDown = row + RW;

                for (let x = minX; x <= maxX; x += 1) {
                    const offset = row + x;
                    if (density[offset] === 0) continue;

                    let vertical = stepVertical[offset] * 3;
                    let slash = stepSlash[offset] * 3;
                    let backslash = stepBackslash[offset] * 3;

                    if (x > 0) {
                        const n = offset - 1;
                        vertical += stepVertical[n] * 0.35;
                        slash += stepSlash[n] * 0.35;
                        backslash += stepBackslash[n] * 0.35;
                    }
                    if (x + 1 < RW) {
                        const n = offset + 1;
                        vertical += stepVertical[n] * 0.35;
                        slash += stepSlash[n] * 0.35;
                        backslash += stepBackslash[n] * 0.35;
                    }
                    if (y > 0) {
                        const n = rowUp + x;
                        vertical += stepVertical[n] * 0.20;
                        slash += stepSlash[n] * 0.20;
                        backslash += stepBackslash[n] * 0.20;
                    }
                    if (y + 1 < RH) {
                        const n = rowDown + x;
                        vertical += stepVertical[n] * 0.20;
                        slash += stepSlash[n] * 0.20;
                        backslash += stepBackslash[n] * 0.20;
                    }

                    const bestDiagonal = Math.max(slash, backslash);
                    const weakerDiagonal = Math.min(slash, backslash);
                    let caustic = 0;
                    if (
                        bestDiagonal > CAUSTIC_MIN_SCORE &&
                        weakerDiagonal > bestDiagonal * CAUSTIC_TIE_RATIO
                    ) {
                        caustic = weakerDiagonal +
                            (bestDiagonal + weakerDiagonal) * 0.18;
                    }
                    causticStrength[offset] = caustic;

                    if (caustic > 0 || (!vertical && !bestDiagonal)) {
                        glyphCode[offset] = 1; /* ─ */
                    } else if (vertical > bestDiagonal * 1.35) {
                        glyphCode[offset] = 2; /* │ */
                    } else {
                        glyphCode[offset] = slash > backslash ? 3 : 4; /* ╱ / ╲ */
                    }
                }
            }

            for (let y = 0; y < RH; y += 1) {
                const minX = activeMinX[y];
                const maxX = activeMaxX[y];
                if (maxX < minX) continue;
                const row = y * RW;

                for (let x = minX; x <= maxX; x += 1) {
                    const offset = row + x;
                    if (density[offset] === 0 || causticStrength[offset] > 0) continue;
                    const left = x > 0 ? causticStrength[offset - 1] : 0;
                    const right = x + 1 < RW ? causticStrength[offset + 1] : 0;
                    const neighbour = Math.max(left, right);
                    if (neighbour > 0 && (stepSlash[offset] || stepBackslash[offset])) {
                        causticStrength[offset] = neighbour * CAUSTIC_BRIDGE_FACTOR;
                        glyphCode[offset] = 1;
                    }
                }
            }
        }


        function ellipseEdgeHash(x, y) {
            let h = (
                Math.imul(x + 17, 374761393) ^
                Math.imul(y + 29, 668265263)
            ) >>> 0;
            h = Math.imul(h ^ (h >>> 13), 1274126177) >>> 0;
            h = (h ^ (h >>> 16)) >>> 0;
            return h / 4294967295;
        }

        function buildAngularNoiseTable(frequency, salt) {
            const table = new Float64Array(frequency);
            for (let i = 0; i < frequency; i += 1) {
                table[i] = ellipseEdgeHash(
                    i + salt * 131,
                    frequency + salt * 17
                );
            }
            return table;
        }

        const EDGE_NOISE_LOW = buildAngularNoiseTable(11, 3);
        const EDGE_NOISE_MID = buildAngularNoiseTable(29, 7);
        const EDGE_NOISE_HIGH = buildAngularNoiseTable(71, 13);

        function angularNoise(angle, frequency, table) {
            const TAU = Math.PI * 2;
            let angularPhase = angle / TAU;
            angularPhase -= Math.floor(angularPhase);

            const u = angularPhase * frequency;
            const i0 = Math.floor(u);
            const f = u - i0;
            const i1 = (i0 + 1) % frequency;
            const a = table[i0];
            const b = table[i1];
            const smooth = f * f * (3 - 2 * f);

            return (a + (b - a) * smooth) * 2 - 1;
        }

        function edgeAngularDrift(now, period, amplitude, phase) {
            const TAU = Math.PI * 2;
            return Math.sin(now * TAU / period + phase) * amplitude;
        }

        function edgeDriftState(now) {
            return {
                low: edgeAngularDrift(
                    now, EDGE_LOW_DRIFT_PERIOD, EDGE_LOW_DRIFT_ANGLE, 0.2
                ),
                mid: edgeAngularDrift(
                    now, EDGE_MID_DRIFT_PERIOD, EDGE_MID_DRIFT_ANGLE, 1.7
                ),
                high: edgeAngularDrift(
                    now, EDGE_HIGH_DRIFT_PERIOD, EDGE_HIGH_DRIFT_ANGLE, 3.1
                ),
                sprinkle: now * Math.PI * 2 / EDGE_SPRINKLE_DRIFT_PERIOD
            };
        }

        function normalizedAngleIndex(angle, size) {
            const TAU = Math.PI * 2;
            let phase = angle / TAU;
            phase -= Math.floor(phase);
            return phase * size;
        }

        function sampleCircularLUT(buffer, angle) {
            const u = normalizedAngleIndex(angle, buffer.length);
            const i0 = Math.floor(u) % buffer.length;
            const i1 = (i0 + 1) % buffer.length;
            const f = u - Math.floor(u);
            return buffer[i0] + (buffer[i1] - buffer[i0]) * f;
        }

        function rebuildEdgeLUTs(drifts) {
            const TAU = Math.PI * 2;
            for (let i = 0; i < ANGULAR_RENDER_LUT_SIZE; i += 1) {
                const angle = TAU * i / ANGULAR_RENDER_LUT_SIZE;
                edgeRadiusLUT[i] = (
                    EDGE_BASE_RADIUS +
                    angularNoise(angle + drifts.low, 11, EDGE_NOISE_LOW) * EDGE_FRACTAL_LOW +
                    angularNoise(angle + drifts.mid, 29, EDGE_NOISE_MID) * EDGE_FRACTAL_MID +
                    angularNoise(angle + drifts.high, 71, EDGE_NOISE_HIGH) * EDGE_FRACTAL_HIGH
                );
                sprinkleLUT[i] = sprinkleDrift(angle, drifts.sprinkle);
            }
        }

        function rebuildConeTaperLUT() {
            for (let i = 0; i <= CONE_TAPER_LUT_SIZE; i += 1) {
                const normalizedY = i / CONE_TAPER_LUT_SIZE;
                coneTaperLUT[i] = Math.pow(
                    Math.max(0, 1 - normalizedY),
                    coneTaperPowerNow
                );
            }
            lastConeTaperPower = coneTaperPowerNow;
        }

        function refreshRenderLUTs(now) {
            const clockMs = now * 1000;
            if (clockMs - lastEdgeLUTAt >= EDGE_LUT_INTERVAL_MS) {
                rebuildEdgeLUTs(edgeDriftState(now));
                lastEdgeLUTAt = clockMs;
            }

            if (
                !Number.isFinite(lastConeTaperPower) ||
                Math.abs(coneTaperPowerNow - lastConeTaperPower) >=
                    CONE_TAPER_CHANGE_EPSILON
            ) {
                rebuildConeTaperLUT();
            }
        }

        function sampleConeTaper(normalizedY) {
            const u = Math.max(0, Math.min(CONE_TAPER_LUT_SIZE, normalizedY * CONE_TAPER_LUT_SIZE));
            const i0 = Math.floor(u);
            const i1 = Math.min(CONE_TAPER_LUT_SIZE, i0 + 1);
            const f = u - i0;
            return coneTaperLUT[i0] + (coneTaperLUT[i1] - coneTaperLUT[i0]) * f;
        }

        function fractalEdgeRadius(angle, offset) {
            const base = sampleCircularLUT(edgeRadiusLUT, angle);
            const cell = (edgeCellHash[offset] * HASH_U16_INV - 0.5) * EDGE_CELL_GRAIN;
            return base + cell;
        }

        function sprinkleDrift(angle, drift) {
            /*
             * Two smooth angular waves create coherent erosion patches. Because
             * they are continuous in angle and time, neighboring cells tend to
             * disappear/reappear together instead of sparkling independently.
             */
            const a = Math.sin(angle * 7 + drift);
            const b = Math.sin(angle * 13 - drift * 0.63 + 1.9);
            return (a * 0.64 + b * 0.36);
        }

        function computeEllipseAperture(physicalX, physicalY, offset) {
            const centerX = OVERSCAN + VIEW_W * 0.5;
            const centerY = H * 0.5;
            const rx = (
                baseApertureRadiusXCells /
                apertureVisibleEnvelopeNow *
                adaptiveAxisScaleX
            );
            const ry = (
                baseApertureRadiusYCells /
                apertureVisibleEnvelopeNow *
                adaptiveAxisScaleY
            );

            const rawNx = (physicalX - centerX) / Math.max(0.001, rx);
            const ny = (physicalY - centerY) / Math.max(0.001, ry);
            const baseAngle = Math.atan2(ny, rawNx);
            const boundary = fractalEdgeRadius(baseAngle, offset);
            const normalizedY = Math.min(
                1,
                Math.abs(ny) / Math.max(0.001, boundary)
            );
            const coneTaper = sampleConeTaper(normalizedY);
            const effectiveRx = rx * (1 + coneExtension * coneTaper);
            const nx = (physicalX - centerX) / Math.max(0.001, effectiveRx);
            const radius = Math.sqrt(nx * nx + ny * ny);

            const inner = boundary - EDGE_FADE_WIDTH;
            const outer = boundary + EDGE_FADE_WIDTH * 0.24;

            if (radius <= inner) {
                apertureVisibilityScratch = 1;
                apertureProgressScratch = 0;
                apertureAngleScratch = baseAngle;
                return;
            }

            if (radius >= outer) {
                apertureVisibilityScratch = 0;
                apertureProgressScratch = 1;
                apertureAngleScratch = baseAngle;
                return;
            }

            const edgeT = Math.max(
                0,
                Math.min(1, (radius - inner) / (outer - inner))
            );
            const smooth = 1 - edgeT * edgeT * (3 - 2 * edgeT);
            const grainStrength = 0.05 + edgeT * 0.17;
            const granular = (
                edgeGranularHash[offset] * HASH_U16_INV - 0.5
            ) * grainStrength;

            apertureVisibilityScratch = Math.max(
                0,
                Math.min(1, smooth + granular)
            );
            apertureProgressScratch = edgeT;
            /*
             * Preserve the original post-cone sprinkle angle, but pay for its
             * second atan2 only in the porous outer band where it is actually
             * consumed. Inner occupied cells no longer perform this work.
             */
            apertureAngleScratch = edgeT > EDGE_SPRINKLE_START
                ? Math.atan2(ny, nx)
                : baseAngle;
        }

        function draw(now) {
            let html = "";
            let currentClass = null;
            let run = "";
            refreshRenderLUTs(now);
            let rowWrites = 0;
            let domMs = 0;

            // Keep unchanged rows mounted; glyphs, colors and line breaks stay identical.
            if (fieldRows.length !== RH) {
                fieldRows.length = 0;
                lastRowHTML.length = 0;
                const rows = document.createDocumentFragment();
                for (let y = 0; y < RH; y += 1) {
                    const row = document.createElement("span");
                    fieldRows.push(row);
                    rows.appendChild(row);
                }
                pre.replaceChildren(rows);
            }

            function finishRow(y) {
                if (run) html += '<span class="' + currentClass + '">' + run + "</span>";
                if (html !== lastRowHTML[y]) {
                    const startedAt = window.performance.now();
                    fieldRows[y].innerHTML = html;
                    domMs += window.performance.now() - startedAt;
                    lastRowHTML[y] = html;
                    rowWrites += 1;
                }
                html = "";
                run = "";
                currentClass = null;
            }

            function changeClass(nextClass) {
                if (nextClass === currentClass) return;
                if (run) {
                    html += '<span class="' + currentClass + '">' +
                        run + "</span>";
                }
                run = "";
                currentClass = nextClass;
            }

            for (let y = 0; y < RH; y += 1) {
                const minX = activeMinX[y];
                const maxX = activeMaxX[y];

                if (maxX < minX) {
                    changeClass("a");
                    run += " ".repeat(RW) + "\n";
                    finishRow(y);
                    continue;
                }

                if (minX > 0) {
                    changeClass("a");
                    run += " ".repeat(minX);
                }

                for (let x = minX; x <= maxX; x += 1) {
                    const offset = y * RW + x;
                    const d = density[offset];
                    let ch = " ";
                    let cls = "a";

                    if (d !== 0) {
                        const physicalX = (x + 0.5) / renderScale;
                        const physicalY = (y + 0.5) / renderScale;
                        computeEllipseAperture(physicalX, physicalY, offset);

                        if (
                            apertureVisibilityScratch > 0 &&
                            !inCore(physicalX, physicalY)
                        ) {
                            const code = glyphCode[offset];
                            ch = code === 2
                                ? (useAsciiGlyphFallback ? "|" : "│")
                                : (code === 3
                                    ? (useAsciiGlyphFallback ? "/" : "╱")
                                    : (code === 4
                                        ? (useAsciiGlyphFallback ? "\\" : "╲")
                                        : (useAsciiGlyphFallback ? "_" : "─")));
                            const caustic = causticStrength[offset];
                            const lum = d * (
                                0.88 + 0.14 * fastSin(phase[offset] * 0.78)
                            );

                            cls = lum < 1.05
                                ? "b"
                                : (lum < 1.80
                                    ? "c"
                                    : (lum < 2.80 ? "d" : "e"));

                            if (caustic > 0) {
                                if (caustic > 2.35) cls = "h";
                                else if (cls === "b") cls = "c";
                                else if (cls === "c") cls = "d";
                                else if (cls === "d") cls = "e";
                            }

                            if (apertureProgressScratch > EDGE_SPRINKLE_START) {
                                const q = smoothstep01(
                                    (apertureProgressScratch - EDGE_SPRINKLE_START) /
                                    (1 - EDGE_SPRINKLE_START)
                                );
                                const localGrain = (
                                    0.88 +
                                    edgeLocalGrainHash[offset] * HASH_U16_INV * 0.24
                                );
                                const motionQ = q * q;
                                const drift = sampleCircularLUT(
                                    sprinkleLUT,
                                    apertureAngleScratch
                                );
                                const driftScale = (
                                    1 +
                                    drift * EDGE_SPRINKLE_DRIFT_STRENGTH * motionQ
                                );
                                const qPower = lookupUnitLUT(
                                    sprinklePowerLUT,
                                    SPRINKLE_POWER_LUT_SIZE,
                                    q
                                );
                                const dropChance = Math.min(
                                    0.94,
                                    (0.012 * q + EDGE_SPRINKLE_MAX * qPower) *
                                        localGrain * driftScale
                                );
                                const edgeRoll = edgeDropRollHash[offset] * HASH_U16_INV;

                                if (edgeRoll < dropChance) {
                                    ch = " ";
                                    cls = "a";
                                } else {
                                    const residueQ = smoothstep01(
                                        (apertureProgressScratch - EDGE_RESIDUE_START) /
                                        (1 - EDGE_RESIDUE_START)
                                    );
                                    const residueRoll = (
                                        edgeResidueRollHash[offset] * HASH_U16_INV
                                    );

                                    if (
                                        residueQ > 0 &&
                                        residueRoll < EDGE_RESIDUE_MAX * residueQ
                                    ) {
                                        ch = useAsciiGlyphFallback ? "." : "·";
                                        cls = "b";
                                    } else if (apertureProgressScratch > 0.80) {
                                        cls = "b";
                                    } else if (apertureProgressScratch > 0.56) {
                                        if (cls === "h" || cls === "e") cls = "d";
                                        else if (cls === "d") cls = "c";
                                    }
                                }
                            }
                        }
                    }

                    changeClass(cls);
                    run += ch;
                }

                if (maxX + 1 < RW) {
                    changeClass("a");
                    run += " ".repeat(RW - maxX - 1);
                }
                run += "\n";
                finishRow(y);
            }

            if (rowWrites) {
                performanceStats.domWrites += 1;
                performanceStats.rowWrites += rowWrites;
            } else {
                performanceStats.domSkips += 1;
            }
            recordPerformance("domMs", domMs);
        }


        function readLayoutSignature() {
            return [stage.clientWidth, stage.clientHeight,
                composition.clientWidth, composition.clientHeight,
                window.innerWidth, window.innerHeight, window.devicePixelRatio].join(":");
        }

        function isViewVisible() {
            return window.innerWidth > 900 || !document.documentElement.matches(
                ".tui-mobile-panel-nav, .tui-mobile-panel-index"
            );
        }

        function canRun() {
            return !destroyed && visible && pageVisible && paneVisible &&
                !navigationLoading && !millerLayoutChanging;
        }

        function syncPlayback() {
            if (destroyed) return;
            const now = window.performance.now();
            if (!canRun()) {
                if (pausedAt === null) pausedAt = now;
                if (fieldTimer) window.clearTimeout(fieldTimer);
                fieldTimer = 0;
                window.clearTimeout(resizeTimer);
                if (readLayoutSignature() !== layoutSignature) layoutDirtyWhilePaused = true;
                camera.style.setProperty("animation-play-state", "paused", "important");
                return;
            }

            if (pausedAt !== null) {
                const elapsed = now - pausedAt;
                spinClockOrigin += elapsed;
                timeOrigin += elapsed;
                adaptiveForecastNextClock += elapsed;
                pausedAt = null;
                nextFieldAt = now + fieldIntervalMs();
            }
            camera.style.removeProperty("animation-play-state");
            if (layoutDirtyWhilePaused) {
                layoutDirtyWhilePaused = false;
                rebuildLayout();
            }
            if (!reduced) requestFieldFrame();
        }

        function handlePaneChange() {
            paneVisible = isViewVisible();
            syncPlayback();
        }

        function rebuildLayout() {
            if (destroyed || readLayoutSignature() === layoutSignature) return;
            layout();
            trace(t + 22);
            draw(t);
            nextFieldAt = window.performance.now() + fieldIntervalMs();
        }

        function handleResize() {
            handlePaneChange();
            if (millerLayoutChanging || readLayoutSignature() === layoutSignature) return;
            if (!canRun()) {
                layoutDirtyWhilePaused = true;
                return;
            }
            window.clearTimeout(resizeTimer);
            resizeTimer = window.setTimeout(rebuildLayout, 160);
        }

        function handleMillerLayoutChanging() {
            millerLayoutChanging = true;
            layoutDirtyWhilePaused = true;
            syncPlayback();
        }

        function handleMillerLayoutChanged() {
            if (!millerLayoutChanging) return;
            millerLayoutChanging = false;
            syncPlayback();
        }

        function handleVisibilityChange() {
            pageVisible = !document.hidden;
            syncPlayback();
        }

        function fieldIntervalMs() {
            return FIELD_INTERVAL_STEPS_MS[fieldStep];
        }

        function adaptFieldInterval(frameCost) {
            fieldCostEma = fieldCostEma
                ? fieldCostEma + (frameCost - fieldCostEma) * FIELD_COST_EMA
                : frameCost;
            fieldFramesSinceStep += 1;
            if (fieldFramesSinceStep < FIELD_STEP_COOLDOWN_FRAMES) return;

            if (
                fieldStep < FIELD_INTERVAL_STEPS_MS.length - 1 &&
                fieldCostEma > fieldIntervalMs() * FIELD_STEP_UP_LOAD
            ) {
                fieldStep += 1;
                fieldFramesSinceStep = 0;
            } else if (
                fieldStep > 0 &&
                fieldCostEma < FIELD_INTERVAL_STEPS_MS[fieldStep - 1] * FIELD_STEP_DOWN_LOAD
            ) {
                fieldStep -= 1;
                fieldFramesSinceStep = 0;
            }
        }

        function renderFieldFrame() {
            fieldTimer = 0;
            if (!canRun()) return;

            const frameStartedAt = window.performance.now();
            const now = frameStartedAt;
            const simulationNow = (now - timeOrigin) / 1000;
            t = simulationNow;

            /*
             * Adaptive geometry only needs the terminal-field cadence. The
             * rotation itself remains smooth on the compositor between these
             * updates, and the six-second look-ahead keeps shrink decisions
             * safely ahead of the current angle.
             */
            const adaptiveStartedAt = window.performance.now();
            updateAdaptiveRotation(now, false, simulationNow);
            recordPerformance(
                "adaptiveMs",
                window.performance.now() - adaptiveStartedAt
            );

            const traceStartedAt = window.performance.now();
            trace(t + 22);
            recordPerformance(
                "traceMs",
                window.performance.now() - traceStartedAt
            );

            const drawStartedAt = window.performance.now();
            draw(t);
            recordPerformance(
                "drawMs",
                window.performance.now() - drawStartedAt
            );

            const finishedAt = window.performance.now();
            const frameCost = finishedAt - frameStartedAt;
            recordPerformance("frameMs", frameCost);
            performanceStats.maxFrameMs = Math.max(
                performanceStats.maxFrameMs,
                frameCost
            );
            performanceStats.samples += 1;
            adaptFieldInterval(frameCost);

            /*
             * Absolute deadlines avoid cumulative timer drift. If a single
             * expensive frame overruns the 55 ms budget, skip the missed slot
             * instead of bursting catch-up renders; simulation time still
             * comes from performance.now(), so motion speed remains correct.
             */
            nextFieldAt += fieldIntervalMs();
            if (nextFieldAt <= finishedAt) {
                nextFieldAt = finishedAt + fieldIntervalMs();
            }
            requestFieldFrame();
        }

        function requestFieldFrame() {
            if (reduced || !canRun() || fieldTimer) return;
            const now = window.performance.now();
            if (!nextFieldAt) {
                nextFieldAt = now + fieldIntervalMs();
            }
            const delay = Math.max(0, nextFieldAt - now);
            fieldTimer = window.setTimeout(renderFieldFrame, delay);
        }

        layout();
        window.addEventListener("resize", handleResize, { passive: true });
        window.addEventListener("orientationchange", handleResize, { passive: true });
        window.addEventListener("miller:layout-changing", handleMillerLayoutChanging);
        window.addEventListener("miller:layout-changed", handleMillerLayoutChanged);
        window.addEventListener("tui:mobile-panel-changed", handlePaneChange);
        document.addEventListener("visibilitychange", handleVisibilityChange);
        if (window.visualViewport) {
            window.visualViewport.addEventListener("resize", handleResize, { passive: true });
        }

        if ("ResizeObserver" in window) {
            resizeObserver = new ResizeObserver(function () {
                handleResize();
            });
            resizeObserver.observe(stage);
            resizeObserver.observe(composition);
        }

        if (reduced) {
            t = 30;
            updateAdaptiveRotation(window.performance.now(), true, t);
            trace(30);
            draw(30);
        } else {
            if ("IntersectionObserver" in window) {
                observer = new IntersectionObserver(function (entries) {
                    visible = Boolean(entries[0] && entries[0].isIntersecting);
                    syncPlayback();
                });
                observer.observe(pre);
            }

            t = BASE_ANIMATION_START_SECONDS;
            spinClockOrigin = window.performance.now();
            updateAdaptiveRotation(spinClockOrigin, true, t);
            trace(t);
            draw(t);
            timeOrigin = window.performance.now() - t * 1000;
            camera.classList.add("is-spinning");
            nextFieldAt = window.performance.now() + fieldIntervalMs();
        }
        syncPlayback();

        /* Browser-side diagnostic: core must remain empty in all sampled states. */
        window.__obscureLensSelfTest = function (frames) {
            const count = Math.max(1, Number(frames) || 200);
            let bad = 0;
            const savedT = t;

            for (let frame = 0; frame < count; frame += 1) {
                const sample = 20 + frame * 1.7;
                trace(sample);

                for (let y = 0; y < H; y += 1) {
                    for (let x = 0; x < W; x += 1) {
                        if (inCore(x, y) && density[y * W + x] > 0) {
                            /* Density may physically traverse the core; rendering may not. */
                            continue;
                        }
                    }
                }

                draw(sample);
                const text = pre.textContent.split("\n");
                for (let y = 0; y < RH; y += 1) {
                    for (let x = 0; x < RW; x += 1) {
                        const physicalX = (x + 0.5) / renderScale;
                        const physicalY = (y + 0.5) / renderScale;

                        if (
                            inCore(physicalX, physicalY) &&
                            text[y] &&
                            text[y].charAt(x) !== " "
                        ) {
                            bad += 1;
                        }
                    }
                }
            }

            t = savedT;
            trace(t + 22);
            draw(t);
            return bad;
        };

        function destroy() {
            destroyed = true;
            if (fieldTimer) window.clearTimeout(fieldTimer);
            window.clearTimeout(resizeTimer);
            camera.classList.remove("is-spinning");
            camera.style.removeProperty("transform");
            camera.style.removeProperty("animation-play-state");
            if (observer) observer.disconnect();
            if (resizeObserver) resizeObserver.disconnect();

            window.removeEventListener("resize", handleResize);
            window.removeEventListener("orientationchange", handleResize);
            window.removeEventListener("miller:layout-changing", handleMillerLayoutChanging);
            window.removeEventListener("miller:layout-changed", handleMillerLayoutChanged);
            window.removeEventListener("tui:mobile-panel-changed", handlePaneChange);
            document.removeEventListener("visibilitychange", handleVisibilityChange);
            if (window.visualViewport) {
                window.visualViewport.removeEventListener("resize", handleResize);
            }
            pre.classList.remove("hot");
            composition.classList.remove("is-compact-composition", "is-stacked-composition");
            delete composition.dataset.sideBySideRequiredWidth;
            delete composition.dataset.compositionWidth;
            delete composition.dataset.compactComposition;
            layoutMetricProbe.remove();

            if (window.__obscureLensSelfTest) {
                delete window.__obscureLensSelfTest;
            }
            if (window.__obscureLensPerformance === performanceStats) {
                delete window.__obscureLensPerformance;
            }
        }

        return {
            root,
            destroy,
            suspend() {
                navigationLoading = true;
                syncPlayback();
            },
            resume() {
                navigationLoading = false;
                handlePaneChange();
            }
        };
    }

    function setup() {
        const root = document.querySelector("[data-home-gravity-lens]");
        if (current && current.root === root) {
            current.resume();
            return;
        }
        if (current) current.destroy();
        current = root ? createLens(root) : null;
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", setup, { once: true });
    } else {
        setup();
    }

    window.addEventListener("miller:article-loaded", setup);
    window.addEventListener("miller:article-loading", function () {
        if (current) current.suspend();
    });
    window.addEventListener("miller:article-error", setup);
    window.addEventListener("pageshow", setup);
})();
