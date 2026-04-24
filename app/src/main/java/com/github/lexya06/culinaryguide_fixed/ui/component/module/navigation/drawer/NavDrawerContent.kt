package com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.drawer

import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.github.lexya06.culinaryguide_fixed.ui.component.approute.toproute.ITopRoute

@Composable
fun NavDrawerContent(
    navDrawerItems: Collection<NavDrawerItem>,
    route: ITopRoute,
    onItemClick: (NavDrawerItem) -> Unit,
    afterItemClick: () -> Unit,
    modifier: Modifier = Modifier
){
    ModalDrawerSheet(
        modifier = modifier
    ){
        navDrawerItems.forEach {
            drawerItem ->
            NavigationDrawerItem(
                label = { Text(stringResource(drawerItem.titleResource)) },
                selected = route == drawerItem.route,
                onClick = {onItemClick(drawerItem)
                          afterItemClick()},
                icon = {Icon(imageVector = drawerItem.icon,
                    contentDescription = stringResource(drawerItem.titleResource))}
            )
        }
    }
}