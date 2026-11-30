(function () {
    'use strict';

    const DEFAULT_SPEED_PX_PER_SECOND = 20;
    const USER_PAUSE_MS = 1200;
    const PROXY_WHEEL_OMEGA = 32;
    const RUNWAY_LEAD_LINES = -3;
    const AUTOSCROLL_SESSION_KEY = 'obscure-nexus:home-poem-autoscroll';
    const LANGUAGES = new Set(['de', 'en']);
    const reducedMotionQuery = window.matchMedia
        ? window.matchMedia('(prefers-reduced-motion: reduce)')
        : null;
    let active = null;

    function prefersReducedMotion() {
        return Boolean(reducedMotionQuery && reducedMotionQuery.matches);
    }

    function normalizeLanguage(value) {
        const code = String(value || '')
            .trim()
            .toLowerCase()
            .split(/[-_]/)[0];
        return LANGUAGES.has(code) ? code : '';
    }

    function destroyActive() {
        if (!active) return;
        active.destroy();
        active = null;
    }

    function setup() {
        const shell = document.querySelector('[data-home-poem-shell]');
        if (active && active.shell === shell) {
            active.resume();
            return;
        }
        destroyActive();
        const rail = shell && shell.querySelector('[data-home-poem-loop]');
        const autoScrollToggle = shell && shell.querySelector('[data-home-poem-autoscroll-toggle]');
        const stage = shell && shell.closest('.home-lens-stage');
        if (!shell || !rail || !stage) return;

        const runway = rail.querySelector('[data-home-poem-runway]');
        const cycles = Array.from(
            rail.querySelectorAll('[data-home-poem-cycle]')
        );
        const textLayers = Array.from(
            shell.querySelectorAll('[data-home-poem-text]')
        );
        const languageLinks = Array.from(
            shell.querySelectorAll('a[data-home-poem-language]')
        );
        if (cycles.length < 2 || textLayers.length < 4) return;

        const speed = Number.parseFloat(rail.dataset.homePoemSpeed || '');
        const pxPerSecond = Number.isFinite(speed) && speed > 0
            ? speed
            : DEFAULT_SPEED_PX_PER_SECOND;

        let destroyed = false;
        let frameId = 0;
        let lastFrame = 0;
        let pausedUntil = 0;
        let pageVisible = !document.hidden;
        let inView = true;
        let observer = null;
        let heightObserver = null;
        let cachedCycleHeight = 0;
        let cachedRunway = 0;
        let wakeTimer = 0;
        let navigationLoading = false;
        let paneVisible = isViewVisible();
        let autoPosition = rail.scrollTop;
        let proxyWheelPosition = rail.scrollTop;
        let proxyWheelTarget = rail.scrollTop;
        let proxyWheelVelocity = 0;
        let proxyWheelFrameTime = 0;
        let proxyWheelActive = false;
        let proxyTouchId = null;
        let proxyTouchY = 0;
        let activeLanguage = normalizeLanguage(shell.dataset.homePoemDefaultLang) ||
            normalizeLanguage(document.documentElement.lang) ||
            'en';
        let autoScrollEnabled = true;

        try {
            autoScrollEnabled = window.sessionStorage.getItem(AUTOSCROLL_SESSION_KEY) !== 'paused';
        } catch (error) {
            /* Storage is optional; the component remains fully functional when
               browser privacy settings make sessionStorage unavailable. */
        }

        function applyLanguage() {
            shell.dataset.homePoemActiveLang = activeLanguage;
            textLayers.forEach(function (layer) {
                const isActive = layer.dataset.homePoemText === activeLanguage;
                const duplicateCycle = layer.closest('[data-home-poem-cycle]')
                    ?.getAttribute('aria-hidden') === 'true';
                layer.classList.toggle('is-active', isActive);
                layer.setAttribute(
                    'aria-hidden',
                    duplicateCycle || !isActive ? 'true' : 'false'
                );
            });
            languageLinks.forEach(function (link) {
                const current = link.dataset.homePoemLanguage === activeLanguage;
                link.classList.toggle('is-active', current);
                link.setAttribute('aria-pressed', current ? 'true' : 'false');
                if (current) link.setAttribute('aria-current', 'page');
                else link.removeAttribute('aria-current');
            });
        }

        /* DE and EN are overlaid on one geometry, so the language switch is a
           state change of this component: the Lens, the rail position and the
           running autoscroll stay untouched instead of being rebuilt by an
           article swap. The global preference was already stored by
           language-preference.js in the capture phase. */
        function onLanguageClick(event) {
            const link = event.target instanceof Element
                ? event.target.closest('a[data-home-poem-language]')
                : null;
            if (!link || event.defaultPrevented || event.button !== 0 ||
                event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return;

            event.preventDefault();
            event.stopPropagation();

            const language = normalizeLanguage(link.dataset.homePoemLanguage);
            if (!language || language === activeLanguage) return;

            activeLanguage = language;
            document.documentElement.setAttribute('lang', language);
            applyLanguage();
            updateAutoScrollToggle();
            window.history.pushState({ millerArticleOnly: true }, document.title, link.href);
        }

        function updateAutoScrollToggle() {
            if (!autoScrollToggle) return;

            const pageLanguage = normalizeLanguage(document.documentElement.lang) || activeLanguage;
            const paused = !autoScrollEnabled;
            const label = pageLanguage === 'de'
                ? (paused ? 'Autoscroll starten' : 'Autoscroll pausieren')
                : (paused ? 'Start auto-scroll' : 'Pause auto-scroll');

            autoScrollToggle.textContent = paused ? '[▶]' : '[Ⅱ]';
            autoScrollToggle.setAttribute('aria-label', label);
            autoScrollToggle.setAttribute('title', label);
            autoScrollToggle.setAttribute('aria-pressed', paused ? 'true' : 'false');
            autoScrollToggle.classList.toggle('is-active', paused);
        }

        function setAutoScrollEnabled(enabled) {
            autoScrollEnabled = Boolean(enabled);
            autoPosition = rail.scrollTop;
            lastFrame = 0;

            if (autoScrollEnabled) {
                pausedUntil = 0;
            }

            try {
                window.sessionStorage.setItem(
                    AUTOSCROLL_SESSION_KEY,
                    autoScrollEnabled ? 'playing' : 'paused'
                );
            } catch (error) {
                /* See setup storage note above. */
            }

            updateAutoScrollToggle();
            schedule();
        }

        function onAutoScrollToggle() {
            setAutoScrollEnabled(!autoScrollEnabled);
        }

        function cycleHeight() {
            return cachedCycleHeight;
        }

        function measureCycle() {
            cachedCycleHeight = Math.max(0, cycles[1].offsetTop - cycles[0].offsetTop);
            if (runway) {
                /* The first lines enter from the bottom of the rail's content
                   box; RUNWAY_LEAD_LINES is how many lines are visible above
                   it (negative: the poem starts below the box, in the padding
                   zone). Measured here because a percentage height does not
                   resolve inside the max-height-bound rail. */
                const style = window.getComputedStyle(rail);
                const inner = rail.clientHeight -
                    (parseFloat(style.paddingTop) || 0) -
                    (parseFloat(style.paddingBottom) || 0);
                const lineStyle = window.getComputedStyle(textLayers[0]);
                const lineHeight = parseFloat(lineStyle.lineHeight) ||
                    (1.5 * (parseFloat(lineStyle.fontSize) || 13));
                const lead = RUNWAY_LEAD_LINES * lineHeight;
                runway.style.height = Math.max(0, inner - lead) + 'px';
            }
            cachedRunway = runway ? runway.offsetHeight : 0;
            schedule();
        }

        function isViewVisible() {
            return window.innerWidth > 900 || !document.documentElement.matches(
                '.tui-mobile-panel-nav, .tui-mobile-panel-index'
            );
        }

        function canRun() {
            return !destroyed && rail.isConnected && pageVisible && inView &&
                paneVisible && !navigationLoading;
        }

        function schedule() {
            window.clearTimeout(wakeTimer);
            wakeTimer = 0;
            const now = performance.now();
            const autoReady = autoScrollEnabled && !prefersReducedMotion() && cachedCycleHeight > 0;
            if (canRun() && (proxyWheelActive || (autoReady && now >= pausedUntil))) {
                if (!frameId) frameId = window.requestAnimationFrame(tick);
                return;
            }
            if (frameId) window.cancelAnimationFrame(frameId);
            frameId = 0;
            lastFrame = 0;
            if (canRun() && autoReady && pausedUntil > now) {
                wakeTimer = window.setTimeout(schedule, pausedUntil - now);
            }
        }

        function onPaneChange() {
            paneVisible = isViewVisible();
            if (!paneVisible) resetProxyWheel(rail.scrollTop);
            schedule();
        }

        function onResize() {
            onPaneChange();
            if (!heightObserver) measureCycle();
        }

        /* The optional runway (stacked HOME) lets the first cycle enter from the
           bottom once; the seamless loop domain is [runway, runway + height). */
        function normalizePosition(position, height) {
            if (!height) return Math.max(0, position);
            let next = position;
            if (next >= cachedRunway + height) {
                next = cachedRunway + ((next - cachedRunway) % height);
            } else if (next < 0) {
                next = ((next % height) + height) % height;
            }
            return next;
        }

        function normalizeManualScroll() {
            const height = cycleHeight();
            if (!height) return;

            const normalized = normalizePosition(rail.scrollTop, height);
            if (Math.abs(normalized - rail.scrollTop) > 0.5) {
                rail.scrollTop = normalized;
            }
            autoPosition = normalized;
        }

        function resetProxyWheel(position) {
            const next = Number.isFinite(position) ? position : rail.scrollTop;
            proxyWheelPosition = next;
            proxyWheelTarget = next;
            proxyWheelVelocity = 0;
            proxyWheelFrameTime = 0;
            proxyWheelActive = false;
        }

        function pauseForInteraction(cancelProxyWheel) {
            pausedUntil = performance.now() + USER_PAUSE_MS;
            lastFrame = 0;

            if (cancelProxyWheel) {
                autoPosition = rail.scrollTop;
                resetProxyWheel(autoPosition);
                schedule();
                return;
            }

            /* Do not rebase an already moving proxy gesture on every wheel
               packet. Keeping one continuous high-resolution trajectory avoids
               the tiny catch-up steps that otherwise make trackpad input feel
               sticky over the Lens. */
            if (!proxyWheelActive) {
                autoPosition = rail.scrollTop;
                resetProxyWheel(autoPosition);
            }
            schedule();
        }

        function wheelDeltaPixels(event) {
            let delta = event.deltaY;

            if (event.deltaMode === WheelEvent.DOM_DELTA_LINE) {
                const lineHeight = Number.parseFloat(
                    window.getComputedStyle(rail).lineHeight
                );
                delta *= Number.isFinite(lineHeight) ? lineHeight : 16;
            } else if (event.deltaMode === WheelEvent.DOM_DELTA_PAGE) {
                delta *= Math.max(1, rail.clientHeight);
            }

            return delta;
        }

        function onStageWheel(event) {
            /* Keep the poem rail's native wheel/trackpad scrolling whenever the
               gesture actually starts on the rail. Native scrolling preserves
               device momentum and therefore feels substantially smoother than
               replacing every wheel event with an immediate scrollTop write.

               Gestures over the Lens still drive the poem. Those have no native
               scroll target, so their delta is accumulated and eased in the RAF
               loop below. The same cyclic position model is used in both cases. */
            if (event.ctrlKey || event.metaKey) return;

            const delta = wheelDeltaPixels(event);
            if (!Number.isFinite(delta) || Math.abs(delta) < 0.01) return;

            const height = cycleHeight();
            if (!height) return;

            const target = event.target;
            const startedOnRail = target instanceof Node && rail.contains(target);

            if (startedOnRail) {
                pauseForInteraction(true);

                /* Rebase just before a native wheel action would hit either
                   cyclic boundary. The duplicate poem cycle makes this visual
                   position equivalent, while preserving the full wheel delta. */
                const projected = rail.scrollTop + delta;
                if (projected < 0) {
                    rail.scrollTop += height;
                } else if (projected >= height) {
                    rail.scrollTop -= height;
                }

                autoPosition = normalizePosition(rail.scrollTop, height);
                return;
            }

            event.preventDefault();
            pauseForInteraction(false);
            proxyWheelTarget += delta;
            proxyWheelActive = true;
            schedule();
        }

        function onKeydown(event) {
            if (
                event.key === 'ArrowDown' ||
                event.key === 'ArrowUp' ||
                event.key === 'PageDown' ||
                event.key === 'PageUp' ||
                event.key === 'Home' ||
                event.key === 'End' ||
                event.key === ' '
            ) {
                pauseForInteraction(true);
            }
        }

        function onScroll() {
            /* RAF-driven Lens gestures intentionally own autoPosition while
               their critically damped trajectory is active. Feeding the
               resulting scroll event back into normalizeManualScroll() would
               quantize that trajectory to the browser's exposed scrollTop and
               reintroduce visible micro-steps. Native rail/touch scrolling
               still follows the normal path below. */
            if (proxyWheelActive) return;

            if (performance.now() < pausedUntil) {
                normalizeManualScroll();
            }
        }

        function onVisibilityChange() {
            pageVisible = !document.hidden;
            autoPosition = rail.scrollTop;
            resetProxyWheel(autoPosition);
            lastFrame = 0;
            schedule();
        }

        function onReducedMotionChange() {
            autoPosition = rail.scrollTop;
            resetProxyWheel(autoPosition);
            lastFrame = 0;
            schedule();
        }

        function touchById(touches, identifier) {
            for (let index = 0; index < touches.length; index += 1) {
                if (touches[index].identifier === identifier) return touches[index];
            }
            return null;
        }

        function onStageTouchStart(event) {
            if (event.touches.length !== 1) return;

            const target = event.target;
            if (target instanceof Node && rail.contains(target)) return;

            const touch = event.touches[0];
            proxyTouchId = touch.identifier;
            proxyTouchY = touch.clientY;
            pauseForInteraction(false);
        }

        function onStageTouchMove(event) {
            if (proxyTouchId === null) return;

            const touch = touchById(event.touches, proxyTouchId);
            if (!touch) return;

            const delta = proxyTouchY - touch.clientY;
            proxyTouchY = touch.clientY;
            if (!Number.isFinite(delta) || Math.abs(delta) < 0.01) return;

            const height = cycleHeight();
            if (!height) return;

            event.preventDefault();
            pauseForInteraction(false);
            proxyWheelTarget += delta;
            proxyWheelActive = true;
            schedule();
        }

        function onStageTouchEnd(event) {
            if (proxyTouchId === null) return;
            if (touchById(event.touches, proxyTouchId)) return;
            proxyTouchId = null;
            proxyTouchY = 0;
            pausedUntil = performance.now() + USER_PAUSE_MS;
            schedule();
        }

        function advanceProxyWheel(now) {
            if (!proxyWheelActive) return false;

            const height = cycleHeight();
            if (!height) {
                resetProxyWheel(rail.scrollTop);
                return false;
            }

            const deltaMs = proxyWheelFrameTime
                ? Math.min(34, Math.max(0, now - proxyWheelFrameTime))
                : 16.667;
            proxyWheelFrameTime = now;

            const deltaSeconds = deltaMs / 1000;
            const displacement = proxyWheelPosition - proxyWheelTarget;
            const decay = Math.exp(-PROXY_WHEEL_OMEGA * deltaSeconds);
            const coupledVelocity = proxyWheelVelocity +
                PROXY_WHEEL_OMEGA * displacement;
            const integrated = coupledVelocity * deltaSeconds;

            /* Critically damped second-order motion: repeated wheel packets move
               the target, while position and velocity remain continuous. This
               preserves the directness of a trackpad and gives discrete mouse
               wheels a short natural glide without overshoot or queued smooth-
               scroll animations. */
            proxyWheelPosition = proxyWheelTarget +
                (displacement + integrated) * decay;
            proxyWheelVelocity = (
                proxyWheelVelocity - PROXY_WHEEL_OMEGA * integrated
            ) * decay;

            const distance = proxyWheelTarget - proxyWheelPosition;
            if (Math.abs(distance) < 0.08 && Math.abs(proxyWheelVelocity) < 2) {
                proxyWheelPosition = proxyWheelTarget;
                proxyWheelVelocity = 0;
                proxyWheelFrameTime = 0;
                proxyWheelActive = false;
            }

            autoPosition = normalizePosition(proxyWheelPosition, height);
            rail.scrollTop = autoPosition;
            return true;
        }

        function tick(now) {
            frameId = 0;
            if (destroyed) return;

            if (!rail.isConnected) {
                destroyActive();
                return;
            }

            if (!canRun()) {
                schedule();
                return;
            }

            const proxyWheelActive = advanceProxyWheel(now);

            if (proxyWheelActive) {
                lastFrame = 0;
            } else if (
                autoScrollEnabled &&
                pageVisible &&
                inView &&
                !prefersReducedMotion() &&
                now >= pausedUntil
            ) {
                if (lastFrame) {
                    const deltaMs = Math.min(50, Math.max(0, now - lastFrame));
                    const height = cycleHeight();
                    if (height) {
                        autoPosition = normalizePosition(
                            autoPosition + (pxPerSecond * deltaMs / 1000),
                            height
                        );
                        rail.scrollTop = autoPosition;
                    }
                } else {
                    autoPosition = rail.scrollTop;
                }
                lastFrame = now;
            } else {
                autoPosition = rail.scrollTop;
                lastFrame = 0;
            }

            schedule();
        }

        if (autoScrollToggle) {
            autoScrollToggle.addEventListener('click', onAutoScrollToggle);
        }
        shell.addEventListener('click', onLanguageClick, true);
        stage.addEventListener('wheel', onStageWheel, { passive: false });
        stage.addEventListener('touchstart', onStageTouchStart, { passive: true });
        stage.addEventListener('touchmove', onStageTouchMove, { passive: false });
        stage.addEventListener('touchend', onStageTouchEnd, { passive: true });
        stage.addEventListener('touchcancel', onStageTouchEnd, { passive: true });
        rail.addEventListener('touchstart', pauseForInteraction, { passive: true });
        rail.addEventListener('pointerdown', pauseForInteraction, { passive: true });
        rail.addEventListener('keydown', onKeydown);
        rail.addEventListener('scroll', onScroll, { passive: true });
        document.addEventListener('visibilitychange', onVisibilityChange);
        window.addEventListener('tui:mobile-panel-changed', onPaneChange);
        window.addEventListener('resize', onResize, { passive: true });
        if ('ResizeObserver' in window) {
            heightObserver = new ResizeObserver(measureCycle);
            heightObserver.observe(cycles[0]);
            heightObserver.observe(rail);
        }

        if (reducedMotionQuery) {
            reducedMotionQuery.addEventListener('change', onReducedMotionChange);
        }

        if ('IntersectionObserver' in window) {
            observer = new IntersectionObserver(function (entries) {
                const entry = entries[0];
                inView = Boolean(entry && entry.isIntersecting);
                autoPosition = rail.scrollTop;
                resetProxyWheel(autoPosition);
                lastFrame = 0;
                schedule();
            }, { threshold: 0.01 });
            observer.observe(rail);
        }

        active = {
            shell,
            suspend() {
                navigationLoading = true;
                resetProxyWheel(rail.scrollTop);
                schedule();
            },
            resume() {
                navigationLoading = false;
                onPaneChange();
            },
            destroy: function () {
                if (destroyed) return;
                destroyed = true;

                if (frameId) {
                    window.cancelAnimationFrame(frameId);
                }

                if (autoScrollToggle) {
                    autoScrollToggle.removeEventListener('click', onAutoScrollToggle);
                }
                shell.removeEventListener('click', onLanguageClick, true);
                stage.removeEventListener('wheel', onStageWheel);
                stage.removeEventListener('touchstart', onStageTouchStart);
                stage.removeEventListener('touchmove', onStageTouchMove);
                stage.removeEventListener('touchend', onStageTouchEnd);
                stage.removeEventListener('touchcancel', onStageTouchEnd);
                rail.removeEventListener('touchstart', pauseForInteraction);
                rail.removeEventListener('pointerdown', pauseForInteraction);
                rail.removeEventListener('keydown', onKeydown);
                rail.removeEventListener('scroll', onScroll);
                document.removeEventListener('visibilitychange', onVisibilityChange);
                window.clearTimeout(wakeTimer);
                window.removeEventListener('tui:mobile-panel-changed', onPaneChange);
                window.removeEventListener('resize', onResize);

                if (reducedMotionQuery) {
                    reducedMotionQuery.removeEventListener('change', onReducedMotionChange);
                }

                if (observer) observer.disconnect();
                if (heightObserver) heightObserver.disconnect();
            }
        };

        applyLanguage();
        measureCycle();
        normalizeManualScroll();
        updateAutoScrollToggle();
        schedule();
    }

    window.addEventListener('miller:article-loading', function () {
        if (active) active.suspend();
    });
    window.addEventListener('miller:article-error', setup);
    window.addEventListener('miller:article-loaded', setup);

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', setup, { once: true });
    } else {
        setup();
    }
})();
