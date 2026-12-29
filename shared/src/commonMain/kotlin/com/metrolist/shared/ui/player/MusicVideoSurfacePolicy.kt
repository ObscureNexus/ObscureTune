package com.metrolist.shared.ui.player

fun shouldShowMusicVideoSurface(
    isVideoModeActive: Boolean,
    isVideoViewerVisible: Boolean,
    hasVideo: Boolean,
    presentationAllowed: Boolean = true,
): Boolean = presentationAllowed && isVideoModeActive && isVideoViewerVisible && hasVideo
