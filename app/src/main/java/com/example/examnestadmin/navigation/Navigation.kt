package com.example.examnestadmin.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bottombar.AnimatedBottomBar
import com.example.bottombar.components.BottomBarItem
import com.example.bottombar.model.IndicatorStyle
import com.example.examnestadmin.screens.PdfScreen
import com.example.examnestadmin.screens.SubjectScreen

@Composable
fun Navigation(modifier: Modifier = Modifier) {


    val navController = rememberNavController()

    val navigationItems = listOf(
        BottomNav("Subject", Icons.Default.Home),
        BottomNav("Pdfs", Icons.Default.Favorite),

        )


    val navBackStackEntry by navController.currentBackStackEntryAsState()

    var selectedItem by remember { mutableIntStateOf(0) }
    val currentRoute = navBackStackEntry?.destination?.route
    var shoeBottomBar = remember { mutableStateOf(true) }

    var startScreen = Routes.SubjectRoute

    Scaffold(
        bottomBar = {
            if (shoeBottomBar.value == true) {


                AnimatedBottomBar(
                    selectedItem = selectedItem,
                    itemSize = navigationItems.size,
                    containerColor = Color(0xFFF4F3F3),
                    indicatorStyle = IndicatorStyle.DOT,
                    modifier = Modifier
                        .height(70.dp)
                        .fillMaxWidth()
                        .padding(bottom = 13.dp, top = 5.dp)


                ) {

                    navigationItems.forEachIndexed { index, navigationItem ->
                        BottomBarItem(
                            selected = selectedItem == index,
                            onClick = {

                                selectedItem = index

                                when (index) {
                                    0 -> {
                                        navController.navigate(Routes.SubjectRoute) {
                                            popUpTo<Routes.SubjectRoute> {
                                                inclusive = true
                                            }
                                        }
                                    }

                                    1 -> {
                                        navController.navigate(Routes.PdfRoutes) {
                                            popUpTo<Routes.PdfRoutes> {
                                                inclusive = true
                                            }
                                        }
                                    }


                                }


                            },
                            imageVector = navigationItem.icon,
                            label = navigationItem.title,
                            containerColor = Color.Transparent

                        )
                    }

                }
            }

        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(navController = navController, startDestination = Routes.SubjectRoute) {


                composable<Routes.SubjectRoute>() {
                    shoeBottomBar.value = true
                    SubjectScreen()
                }

                composable<Routes.PdfRoutes>() {
                    shoeBottomBar.value = true
                    PdfScreen()
                }


            }
        }

    }


}

data class BottomNav(
    val title: String,
    val icon: ImageVector,

    )