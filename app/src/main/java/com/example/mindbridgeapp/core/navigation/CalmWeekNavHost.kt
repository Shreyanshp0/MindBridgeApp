package com.example.mindbridgeapp.core.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mindbridgeapp.feature.assessment.presentation.history.AssessmentHistoryRoute
import com.example.mindbridgeapp.feature.assessment.presentation.introduction.AssessmentIntroductionRoute
import com.example.mindbridgeapp.feature.assessment.presentation.questionnaire.AssessmentQuestionnaireRoute
import com.example.mindbridgeapp.feature.assessment.presentation.questionnaire.AssessmentReviewRoute
import com.example.mindbridgeapp.feature.assessment.presentation.result.AssessmentResultRoute
import com.example.mindbridgeapp.feature.auth.presentation.AuthViewModel
import com.example.mindbridgeapp.feature.auth.presentation.forgotpassword.ForgotPasswordRoute
import com.example.mindbridgeapp.feature.auth.presentation.login.LoginRoute
import com.example.mindbridgeapp.feature.auth.presentation.onboarding.OnboardingScreen
import com.example.mindbridgeapp.feature.auth.presentation.register.RegisterRoute
import com.example.mindbridgeapp.feature.auth.presentation.splash.SplashRoute
import com.example.mindbridgeapp.feature.chatbot.presentation.chat.ChatRoute
import com.example.mindbridgeapp.feature.home.HomeRoute
import com.example.mindbridgeapp.feature.insights.InsightsRoute
import com.example.mindbridgeapp.feature.journal.ExamJournalScreen
import com.example.mindbridgeapp.feature.learningprofile.presentation.LearningProfileRoute
import com.example.mindbridgeapp.feature.mood.presentation.history.MoodHistoryRoute
import com.example.mindbridgeapp.feature.notifications.NotificationsRoute
import com.example.mindbridgeapp.feature.planner.presentation.aiplanner.AIStudyPlannerRoute
import com.example.mindbridgeapp.feature.planner.presentation.dashboard.PlannerDashboardRoute
import com.example.mindbridgeapp.feature.planner.presentation.history.StudyHistoryRoute
import com.example.mindbridgeapp.feature.planner.presentation.session.StudySessionRoute
import com.example.mindbridgeapp.feature.profile.ProfileRoute
import com.example.mindbridgeapp.feature.relaxation.CalmCornerScreen

private data class PrimaryNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val primaryNavItems = listOf(
    PrimaryNavItem(ScreenRoute.Home.route, "Home", Icons.Default.Home),
    PrimaryNavItem(ScreenRoute.PlannerDashboard.route, "Planner", Icons.Default.CalendarToday),
    PrimaryNavItem(ScreenRoute.AISupport.route, "AI", Icons.Default.AutoAwesome),
    PrimaryNavItem(ScreenRoute.Insights.route, "Insights", Icons.Default.Insights)
)

// Bottom bar is hidden on active conversation (AI Chat) to give full height to chat
private val bottomBarVisibleRoutes = setOf(
    ScreenRoute.Home.route,
    ScreenRoute.PlannerDashboard.route,
    ScreenRoute.Insights.route
)

@Composable
fun CalmWeekNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ScreenRoute.Splash.route
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomBarVisibleRoutes

    val navigateToPrimaryTab: (String) -> Unit = { targetRoute ->
        navController.navigate(targetRoute) {
            popUpTo(ScreenRoute.Home.route) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    tonalElevation = 0.dp,
                    modifier = Modifier.height(72.dp)
                ) {
                    primaryNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToPrimaryTab(item.route) },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = {
                slideInHorizontally(animationSpec = tween(220)) { it / 12 } +
                    fadeIn(animationSpec = tween(180))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(140))
            },
            popEnterTransition = {
                slideInHorizontally(animationSpec = tween(220)) { -it / 12 } +
                    fadeIn(animationSpec = tween(180))
            },
            popExitTransition = {
                slideOutHorizontally(animationSpec = tween(180)) { it / 12 } +
                    fadeOut(animationSpec = tween(140))
            },
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(ScreenRoute.Splash.route) {
                SplashRoute(
                    onNavigateNext = { targetRoute ->
                        navController.navigate(targetRoute) {
                            popUpTo(ScreenRoute.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(ScreenRoute.Onboarding.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
                OnboardingScreen(
                    onOnboardingFinished = {
                        authViewModel.completeOnboarding {
                            navController.navigate(ScreenRoute.Login.route) {
                                popUpTo(ScreenRoute.Onboarding.route) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(ScreenRoute.Login.route) {
                LoginRoute(
                    onLoginSuccess = {
                        navController.navigate(ScreenRoute.Home.route) {
                            popUpTo(ScreenRoute.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(ScreenRoute.Register.route)
                    },
                    onNavigateToForgotPassword = {
                        navController.navigate(ScreenRoute.ForgotPassword.route)
                    }
                )
            }

            composable(ScreenRoute.Register.route) {
                RegisterRoute(
                    onRegisterSuccess = {
                        navController.navigate(ScreenRoute.Home.route) {
                            popUpTo(ScreenRoute.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(ScreenRoute.ForgotPassword.route) {
                ForgotPasswordRoute(
                    onNavigateBackToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            // Primary Tab 1: Home
            composable(ScreenRoute.Home.route) {
                HomeRoute(
                    onNavigateToRoute = { route ->
                        navController.navigate(route)
                    },
                    onNavigateToPrimaryTab = navigateToPrimaryTab,
                    onStartStudySession = { taskId, title ->
                        navController.navigate(ScreenRoute.StudySession.createRoute(taskId, title))
                    }
                )
            }

            // Primary Tab 2: Study Planner
            composable(ScreenRoute.PlannerDashboard.route) {
                PlannerDashboardRoute(
                    onStartSessionForTask = { taskId, title ->
                        navController.navigate(ScreenRoute.StudySession.createRoute(taskId, title))
                    },
                    onNavigateToAIPlanner = {
                        navController.navigate(ScreenRoute.AIStudyPlanner.route)
                    },
                    onNavigateToHistory = {
                        navController.navigate(ScreenRoute.StudyHistory.route)
                    },
                    onBackClick = {
                        navigateToPrimaryTab(ScreenRoute.Home.route)
                    },
                    showBackButton = false
                )
            }

            // AI Companion (Dedicated Conversation Interface - Bottom Nav Hidden)
            composable(ScreenRoute.AISupport.route) {
                ChatRoute(
                    onBackClick = {
                        navigateToPrimaryTab(ScreenRoute.Home.route)
                    },
                    onOpenCalmCorner = {
                        navController.navigate(ScreenRoute.CalmCorner.route)
                    },
                    onOpenPlanner = {
                        navigateToPrimaryTab(ScreenRoute.PlannerDashboard.route)
                    },
                    showBackButton = true
                )
            }

            // Primary Tab 4: Insights
            composable(ScreenRoute.Insights.route) {
                InsightsRoute(
                    onNavigateToMoodHistory = {
                        navController.navigate(ScreenRoute.MoodHistory.route)
                    },
                    onNavigateToAssessmentIntro = {
                        navController.navigate(ScreenRoute.AssessmentIntro.route)
                    },
                    onNavigateToAssessmentHistory = {
                        navController.navigate(ScreenRoute.AssessmentHistory.route)
                    },
                    onNavigateToStudyHistory = {
                        navController.navigate(ScreenRoute.StudyHistory.route)
                    },
                    onNavigateToCalmCorner = {
                        navController.navigate(ScreenRoute.CalmCorner.route)
                    },
                    onNavigateToExamJournal = {
                        navController.navigate(ScreenRoute.ExamJournal.route)
                    }
                )
            }

            composable(ScreenRoute.CalmCorner.route) {
                CalmCornerScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(ScreenRoute.AIStudyPlanner.route) {
                AIStudyPlannerRoute(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(ScreenRoute.ExamJournal.route) {
                ExamJournalScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(ScreenRoute.Notifications.route) {
                NotificationsRoute(
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Profile & Settings
            composable(ScreenRoute.Profile.route) {
                ProfileRoute(
                    onBackClick = { navController.popBackStack() },
                    onNavigateToAssessment = {
                        navController.navigate(ScreenRoute.AssessmentIntro.route)
                    },
                    onNavigateToLearningProfile = {
                        navController.navigate(ScreenRoute.LearningProfile.route)
                    },
                    onNavigateToAICompanion = {
                        navController.navigate(ScreenRoute.AISupport.route)
                    },
                    onLogoutSuccess = {
                        navController.navigate(ScreenRoute.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(ScreenRoute.MoodHistory.route) {
                MoodHistoryRoute(
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Assessment Routes
            composable(ScreenRoute.AssessmentIntro.route) {
                AssessmentIntroductionRoute(
                    onStartAssessmentClick = {
                        navController.navigate(ScreenRoute.AssessmentQuestionnaire.route)
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(ScreenRoute.AssessmentQuestionnaire.route) {
                AssessmentQuestionnaireRoute(
                    onNavigateToReview = {
                        navController.navigate(ScreenRoute.AssessmentReview.route)
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(ScreenRoute.AssessmentReview.route) {
                AssessmentReviewRoute(
                    onSubmitSuccess = { assessmentId ->
                        navController.navigate(ScreenRoute.AssessmentResult.createRoute(assessmentId)) {
                            popUpTo(ScreenRoute.AssessmentIntro.route) { inclusive = true }
                        }
                    },
                    onEditQuestionClick = { _ ->
                        navController.popBackStack()
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = "${ScreenRoute.AssessmentResult.route}?assessmentId={assessmentId}",
                arguments = listOf(
                    navArgument("assessmentId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val assessmentId = backStackEntry.arguments?.getString("assessmentId")
                AssessmentResultRoute(
                    assessmentId = assessmentId,
                    onRetakeClick = {
                        navController.navigate(ScreenRoute.AssessmentQuestionnaire.route) {
                            popUpTo(ScreenRoute.Home.route)
                        }
                    },
                    onHistoryClick = {
                        navController.navigate(ScreenRoute.AssessmentHistory.route)
                    },
                    onHomeClick = {
                        navController.popBackStack(ScreenRoute.Home.route, inclusive = false)
                    },
                    onOpenCalmCorner = {
                        navController.navigate(ScreenRoute.CalmCorner.route)
                    },
                    onOpenPlanner = {
                        navigateToPrimaryTab(ScreenRoute.PlannerDashboard.route)
                    }
                )
            }

            composable(ScreenRoute.AssessmentHistory.route) {
                AssessmentHistoryRoute(
                    onSelectAssessment = { assessmentId ->
                        navController.navigate(ScreenRoute.AssessmentResult.createRoute(assessmentId))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(ScreenRoute.LearningProfile.route) {
                LearningProfileRoute(
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Planner Nested Routes (Bottom bar hidden)
            composable(
                route = "${ScreenRoute.StudySession.route}?taskId={taskId}&taskTitle={taskTitle}",
                arguments = listOf(
                    navArgument("taskId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("taskTitle") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val taskId = backStackEntry.arguments?.getString("taskId")
                val taskTitle = backStackEntry.arguments?.getString("taskTitle")
                StudySessionRoute(
                    taskId = taskId,
                    taskTitle = taskTitle,
                    onFinishSession = { navController.popBackStack() },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(ScreenRoute.StudyHistory.route) {
                StudyHistoryRoute(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
