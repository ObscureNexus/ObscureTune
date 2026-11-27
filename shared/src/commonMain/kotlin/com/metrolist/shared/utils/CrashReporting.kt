package com.metrolist.shared.utils

/** This fork never sends crash or performance reports; the reporters are no-ops in every build variant. */
@Suppress("UNUSED_PARAMETER")
fun isCrashReportingAvailable(appVersion: String = ""): Boolean = false
