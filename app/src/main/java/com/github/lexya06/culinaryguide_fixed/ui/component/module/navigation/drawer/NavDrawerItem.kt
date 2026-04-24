package com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.drawer

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey

class NavDrawerItem(
    val route: NavKey,
    val titleResource: Int,
    val icon: ImageVector
)