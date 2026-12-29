package com.neocaptainnemo.cv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.neocaptainnemo.cv.core.analytics.AnalyticsService
import com.neocaptainnemo.cv.ui.Tab
import com.neocaptainnemo.cv.ui.common.compose.CommonScreen
import com.neocaptainnemo.cv.ui.compose.CvTheme
import com.neocaptainnemo.cv.ui.contacts.compose.ContactsScreen
import com.neocaptainnemo.cv.ui.navigation.CvRoute
import com.neocaptainnemo.cv.ui.projects.compose.ProjectDetailsScreen
import com.neocaptainnemo.cv.ui.projects.compose.ProjectsScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var analyticsService: AnalyticsService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CvTheme {
                CvApp(analyticsService = analyticsService)
            }
        }
    }
}

@Composable
private fun CvApp(analyticsService: AnalyticsService) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = Tab.entries.any { tab ->
        currentDestination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true
    } ||
        currentDestination == null

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.hasRoute(tab.route::class)
                        } == true

                        NavigationBarItem(
                            icon = {
                                Icon(
                                    painter = painterResource(id = tab.icon),
                                    contentDescription = stringResource(tab.title)
                                )
                            },
                            label = { Text(stringResource(tab.title)) },
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                                analyticsService.log(tab.analyticsEvent)
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = CvRoute.Contacts,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<CvRoute.Contacts> {
                ContactsScreen()
            }
            composable<CvRoute.Projects> {
                ProjectsScreen(
                    onProjectClicked = { project ->
                        navController.navigate(CvRoute.ProjectDetails(projectId = project.id))
                    }
                )
            }
            composable<CvRoute.Common> {
                CommonScreen()
            }
            composable<CvRoute.ProjectDetails> {
                ProjectDetailsScreen(
                    onBackClicked = { navController.navigateUp() }
                )
            }
        }
    }
}
