package com.carp2me.kipreon.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.carp2me.kipreon.ui.navigation.AppScreen

@Composable
fun KipreonBottomMenu(
    screens: List<AppScreen>,
    currentScreen: AppScreen,
    onScreenSelected: (AppScreen) -> Unit
) {
    NavigationBar {
        screens.forEach { screen ->
            NavigationBarItem(
                selected = currentScreen == screen,
                onClick = { onScreenSelected(screen) },
                icon = { Icon(imageVector = screen.icon, contentDescription = stringResource(screen.titleRes)) },
                label = { Text(text = stringResource(screen.titleRes)) }
            )
        }
    }
}