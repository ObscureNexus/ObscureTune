/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import com.metrolist.shared.ui.theme.MetrolistTypography

/** The Material type scale in the system font; the flat themes bring their own (`carbonTypography`). */
@Composable
fun getAppTypography(): Typography = MetrolistTypography()
