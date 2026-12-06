#!/usr/bin/env python3
"""Generate CarbonIconData.kt from the IBM Carbon icon set (Apache-2.0).

Usage: python3 scripts/generate_carbon_icons.py <path to @carbon/icons svg/32 directory>

The directory comes from the npm package @carbon/icons (pinned in docs/THIRD_PARTY_ICONS.md). Every
entry of MAPPING names the Material symbol used by the app and the Carbon icon that replaces it.
"""

from __future__ import annotations

import math
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "shared/src/commonMain/kotlin/com/metrolist/shared/ui/icons/CarbonIconData.kt"
NS = "{http://www.w3.org/2000/svg}"

MAPPING = {
    "AutoMirrored.Filled.ArrowBack": "arrow--left",
    "AutoMirrored.Filled.ArrowForward": "arrow--right",
    "AutoMirrored.Filled.KeyboardArrowLeft": "chevron--left",
    "AutoMirrored.Filled.KeyboardArrowRight": "chevron--right",
    "AutoMirrored.Filled.List": "list",
    "AutoMirrored.Outlined.List": "list",
    "AutoMirrored.Outlined.FormatListBulleted": "list--bulleted",
    "AutoMirrored.Filled.Login": "login",
    "AutoMirrored.Outlined.Login": "login",
    "AutoMirrored.Filled.Logout": "logout",
    "AutoMirrored.Outlined.Logout": "logout",
    "AutoMirrored.Filled.MenuOpen": "menu",
    "AutoMirrored.Filled.OpenInNew": "launch",
    "AutoMirrored.Filled.PlaylistAdd": "music--add",
    "AutoMirrored.Outlined.PlaylistAdd": "music--add",
    "AutoMirrored.Filled.PlaylistPlay": "playlist",
    "AutoMirrored.Filled.QueueMusic": "list--bulleted",
    "AutoMirrored.Outlined.QueueMusic": "list--bulleted",
    "AutoMirrored.Rounded.QueueMusic": "list--bulleted",
    "AutoMirrored.Filled.VolumeDown": "volume--down--filled",
    "AutoMirrored.Outlined.VolumeDown": "volume--down",
    "AutoMirrored.Filled.VolumeMute": "volume--mute--filled",
    "AutoMirrored.Outlined.VolumeMute": "volume--mute",
    "AutoMirrored.Filled.VolumeOff": "volume--mute--filled",
    "AutoMirrored.Outlined.VolumeOff": "volume--mute",
    "AutoMirrored.Filled.VolumeUp": "volume--up--filled",
    "AutoMirrored.Outlined.VolumeUp": "volume--up",
    "AutoMirrored.Outlined.NavigateNext": "chevron--right",
    "AutoMirrored.Outlined.TrendingUp": "arrow--up-right",
    "Filled.AccountCircle": "user--avatar--filled",
    "Outlined.AccountCircle": "user--avatar",
    "Filled.Add": "add",
    "Filled.BarChart": "chart--bar",
    "Outlined.BarChart": "chart--bar",
    "Outlined.InsertChart": "chart--bar",
    "Filled.Bedtime": "moon",
    "Outlined.Bedtime": "moon",
    "Filled.Cast": "airplay--filled",
    "Outlined.Cast": "airplay",
    "Rounded.Cast": "airplay",
    "Filled.Check": "checkmark",
    "Filled.ChevronLeft": "chevron--left",
    "Filled.ChevronRight": "chevron--right",
    "Outlined.ChevronRight": "chevron--right",
    "Filled.Clear": "close",
    "Filled.Close": "close",
    "Outlined.Close": "close",
    "Filled.ClosedCaption": "closed-caption",
    "Filled.ContentCopy": "copy",
    "Outlined.ContentCopy": "copy",
    "Filled.Delete": "trash-can",
    "Outlined.Delete": "trash-can",
    "Filled.Devices": "devices",
    "Outlined.Devices": "devices",
    "Filled.DragHandle": "draggable",
    "Filled.DragIndicator": "draggable",
    "Outlined.DragHandle": "draggable",
    "Outlined.DragIndicator": "draggable",
    "Filled.Download": "download",
    "Outlined.Download": "download",
    "Filled.Edit": "edit",
    "Outlined.Edit": "edit",
    "Filled.Error": "error--filled",
    "Filled.Favorite": "favorite--filled",
    "Rounded.Favorite": "favorite--filled",
    "Filled.FavoriteBorder": "favorite",
    "Outlined.FavoriteBorder": "favorite",
    "Rounded.FavoriteBorder": "favorite",
    "Filled.Fullscreen": "maximize",
    "Outlined.Fullscreen": "maximize",
    "Filled.FullscreenExit": "minimize",
    "Outlined.FullscreenExit": "minimize",
    "Filled.GridView": "grid",
    "Outlined.GridView": "grid",
    "Filled.Groups": "group",
    "Outlined.Group": "group",
    "Outlined.PeopleOutline": "user--multiple",
    "Filled.Headphones": "headphones",
    "Outlined.Headphones": "headphones",
    "Filled.History": "recently-viewed",
    "Outlined.History": "recently-viewed",
    "Filled.MusicHistory": "recently-viewed",
    "Outlined.MusicHistory": "recently-viewed",
    "Filled.Home": "home",
    "Outlined.Home": "home",
    "Filled.HorizontalRule": "subtract",
    "Filled.Remove": "subtract",
    "Filled.HourglassBottom": "hourglass",
    "Filled.Info": "information--filled",
    "Outlined.Info": "information",
    "Filled.LibraryMusic": "catalog",
    "Outlined.LibraryMusic": "catalog",
    "Filled.Link": "link",
    "Outlined.Link": "link",
    "Filled.Menu": "menu",
    "Filled.MoreHoriz": "overflow-menu--horizontal",
    "Filled.MoreVert": "overflow-menu--vertical",
    "Outlined.MoreVert": "overflow-menu--vertical",
    "Rounded.MoreVert": "overflow-menu--vertical",
    "Filled.Movie": "video",
    "Filled.MusicNote": "music",
    "Outlined.MusicNote": "music",
    "Rounded.MusicNote": "music",
    "Filled.Pause": "pause--filled",
    "Rounded.Pause": "pause--filled",
    "Filled.Person": "user",
    "Outlined.Person": "user",
    "Filled.PersonAdd": "user--follow",
    "Filled.PlayArrow": "play--filled--alt",
    "Outlined.PlayArrow": "play--outline",
    "Rounded.PlayArrow": "play--filled--alt",
    "Filled.PushPin": "pin--filled",
    "Filled.QuestionMark": "help",
    "Filled.Radio": "radio",
    "Outlined.Radio": "radio",
    "Filled.Refresh": "renew",
    "Outlined.Refresh": "renew",
    "Filled.Sync": "renew",
    "Outlined.Sync": "renew",
    "Outlined.Cached": "renew",
    "Outlined.Replay": "reset",
    "Filled.Repeat": "repeat",
    "Outlined.Repeat": "repeat",
    "Rounded.Repeat": "repeat",
    "Filled.RepeatOne": "repeat--one",
    "Outlined.RepeatOne": "repeat--one",
    "Rounded.RepeatOne": "repeat--one",
    "Filled.Search": "search",
    "Outlined.Search": "search",
    "Filled.Settings": "settings",
    "Outlined.Settings": "settings",
    "Filled.Share": "share",
    "Outlined.Share": "share",
    "Filled.Shuffle": "shuffle",
    "Outlined.Shuffle": "shuffle",
    "Rounded.Shuffle": "shuffle",
    "Filled.SkipNext": "skip--forward--filled",
    "Rounded.SkipNext": "skip--forward--filled",
    "Rounded.SkipPrevious": "skip--back--filled",
    "Filled.Speed": "meter",
    "Filled.Star": "star--filled",
    "Outlined.Star": "star",
    "Filled.ThumbDown": "thumbs-down--filled",
    "Outlined.ThumbDown": "thumbs-down",
    "Filled.Tv": "screen",
    "Filled.Verified": "checkmark--filled",
    "Filled.Visibility": "view",
    "Filled.VisibilityOff": "view--off",
    "Filled.Warning": "warning--filled",
    "Outlined.Warning": "warning",
    "Outlined.AddAlert": "notification--new",
    "Outlined.NotificationsNone": "notification",
    "Outlined.Api": "api",
    "Outlined.AutoAwesome": "magic-wand",
    "Outlined.Backup": "cloud--upload",
    "Outlined.CloudUpload": "cloud--upload",
    "Outlined.Computer": "screen",
    "Outlined.DarkMode": "moon",
    "Outlined.LightMode": "light",
    "Outlined.Description": "document--blank",
    "Outlined.DirectionsCar": "car",
    "Outlined.Equalizer": "equalizer",
    "Outlined.Image": "image",
    "Outlined.Language": "language",
    "Outlined.OfflinePin": "checkmark--outline",
    "Outlined.Palette": "color-palette",
    "Outlined.PhoneAndroid": "mobile",
    "Outlined.PhoneIphone": "mobile",
    "Outlined.Security": "security",
    "Outlined.Shield": "security",
    "Outlined.Translate": "translate",
    "Outlined.Tune": "settings--adjust",
    "Outlined.Update": "renew",
    "Outlined.Upgrade": "upgrade",
    "Outlined.Watch": "watch",
    "Rounded.Lock": "locked",
    "Rounded.LockOpen": "unlocked",
    "Rounded.Mic": "microphone",
    "Rounded.KeyboardArrowDown": "chevron--down",
    "Filled.KeyboardArrowDown": "chevron--down",
    "Outlined.KeyboardArrowDown": "chevron--down",
    "Outlined.KeyboardArrowUp": "chevron--up",
    "Filled.Delete": "trash-can",
    "Outlined.SmartDisplay": "video-player",
    "Filled.SmartDisplay": "video-player",
    "Filled.Lyrics": "text--align--left",
    "Outlined.Lyrics": "text--align--left",
    "Outlined.FormatAlignCenter": "text--align--center",
}


# Symbols without a Carbon counterpart that are drawn here in the same 32 px style (filled, no rounded corners).
CUSTOM = {
    "Outlined.FastForward": [("M4 7l12 9-12 9zM16 7l12 9-12 9z", False)],
    # Three list rows with a plus, for "add to queue" (the plain list icon stands for the queue itself).
    "Outlined.AddToQueue": [
        ("M4 7H28V9H4z", False),
        ("M4 15H28V17H4z", False),
        ("M4 23H16V25H4z", False),
        ("M21 23H29V25H21z", False),
        ("M24 20H26V28H24z", False),
    ],
}


def num(value: str | None, default: float = 0.0) -> float:
    return float(value) if value not in (None, "") else default


def fmt(value: float) -> str:
    return f"{value:.4f}".rstrip("0").rstrip(".")


def is_hidden(node: ET.Element) -> bool:
    return node.get("fill") == "none" or "fill:none" in (node.get("style") or "").replace(" ", "")


def shapes(svg: ET.Element) -> list[tuple[str, bool]]:
    result: list[tuple[str, bool]] = []
    for node in svg.iter():
        tag = node.tag.removeprefix(NS)
        if tag in ("svg", "title", "defs", "style", "g", "clipPath", "mask") or is_hidden(node):
            continue
        even = node.get("fill-rule") == "evenodd" or node.get("clip-rule") == "evenodd"
        if tag == "path":
            result.append((node.get("d", ""), even))
        elif tag == "rect":
            x, y, w, h = (num(node.get(k)) for k in ("x", "y", "width", "height"))
            result.append((f"M{fmt(x)} {fmt(y)}h{fmt(w)}v{fmt(h)}h{fmt(-w)}z", even))
        elif tag == "circle":
            cx, cy, r = num(node.get("cx")), num(node.get("cy")), num(node.get("r"))
            result.append((f"M{fmt(cx - r)} {fmt(cy)}a{fmt(r)} {fmt(r)} 0 1 0 {fmt(2 * r)} 0a{fmt(r)} {fmt(r)} 0 1 0 {fmt(-2 * r)} 0z", even))
        elif tag == "ellipse":
            cx, cy, rx, ry = (num(node.get(k)) for k in ("cx", "cy", "rx", "ry"))
            result.append((f"M{fmt(cx - rx)} {fmt(cy)}a{fmt(rx)} {fmt(ry)} 0 1 0 {fmt(2 * rx)} 0a{fmt(rx)} {fmt(ry)} 0 1 0 {fmt(-2 * rx)} 0z", even))
        elif tag in ("polygon", "polyline"):
            points = (node.get("points") or "").replace(",", " ").split()
            pairs = list(zip(points[0::2], points[1::2]))
            if pairs:
                result.append(("M" + "L".join(f"{x} {y}" for x, y in pairs) + "z", even))
        else:
            raise SystemExit(f"unsupported element <{tag}>")
    return [(d, e) for d, e in result if d]


def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit(__doc__)
    source = Path(sys.argv[1])
    lines = [
        "@file:Suppress(\"ktlint:standard:max-line-length\")",
        "",
        "package com.metrolist.shared.ui.icons",
        "",
        "// Generated by scripts/generate_carbon_icons.py from the IBM Carbon icons (Apache-2.0), see docs/THIRD_PARTY_ICONS.md.",
        "internal val carbonIconShapes: Map<String, List<CarbonShape>> =",
        "    mapOf(",
    ]
    missing = []
    for material, carbon in sorted(MAPPING.items()):
        file = source / f"{carbon}.svg"
        if not file.exists():
            missing.append(carbon)
            continue
        found = shapes(ET.parse(file).getroot())
        entries = ", ".join(f'CarbonShape("{d}", {str(e).lower()})' for d, e in found)
        lines.append(f'        "{material}" to listOf({entries}),')
    for material, found in sorted(CUSTOM.items()):
        entries = ", ".join(f'CarbonShape("{d}", {str(e).lower()})' for d, e in found)
        lines.append(f'        "{material}" to listOf({entries}),')
    lines.append("    )")
    lines.append("")
    OUT.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(f"{len(MAPPING) - len(missing)} icons written to {OUT.relative_to(ROOT)}")
    if missing:
        print("missing in the Carbon set:", ", ".join(sorted(set(missing))))


if __name__ == "__main__":
    main()
