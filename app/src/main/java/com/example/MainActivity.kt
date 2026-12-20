package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.UGymBottomBar
import com.example.ui.components.UGymToastHost
import com.example.ui.i18n.stringsFor
import com.example.ui.navigation.BottomNavTab
import com.example.ui.navigation.UGymRoutes
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DiaryScreen
import com.example.ui.screens.GymDetailScreen
import com.example.ui.screens.GymsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveWorkoutScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QrCheckInScreen
import com.example.ui.screens.VisitsScreen
import com.example.ui.theme.UGymTheme
import com.example.ui.viewmodel.UGymViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      UGymApp()
    }
  }
}

@Composable
private fun UGymApp(
  viewModel: UGymViewModel = viewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val view = LocalView.current
  SideEffect {
    val window = (view.context as? ComponentActivity)?.window ?: return@SideEffect
    val controller = WindowCompat.getInsetsController(window, view)
    controller.isAppearanceLightStatusBars = !state.isDarkTheme
    controller.isAppearanceLightNavigationBars = !state.isDarkTheme
  }

  UGymTheme(darkTheme = state.isDarkTheme) {
    UGymAppContent(state = state, viewModel = viewModel)
  }
}

@Composable
private fun UGymAppContent(
  state: com.example.ui.viewmodel.UGymUiState,
  viewModel: UGymViewModel,
) {
  val strings = stringsFor(state.language)
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: UGymRoutes.HOME

  var qrInitialTab by remember { mutableIntStateOf(0) }
  var gymDetailInitialTab by remember { mutableIntStateOf(0) }
  var visitsInitialTab by remember { mutableIntStateOf(0) }

  val showBottomBar =
    currentRoute != UGymRoutes.AUTH && currentRoute != UGymRoutes.LIVE_WORKOUT

  val selectedTab =
    when {
      currentRoute.startsWith(UGymRoutes.GYMS) ||
        currentRoute.startsWith("gym_detail") -> BottomNavTab.GYMS
      currentRoute.startsWith(UGymRoutes.CHECK_IN) -> BottomNavTab.CHECK_IN
      currentRoute.startsWith(UGymRoutes.DIARY) -> BottomNavTab.DIARY
      currentRoute.startsWith(UGymRoutes.PROFILE) ||
        currentRoute.startsWith(UGymRoutes.VISITS) -> BottomNavTab.PROFILE
      else -> BottomNavTab.HOME
    }

  Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets.statusBars,
      bottomBar = {
      if (showBottomBar) {
        UGymBottomBar(
          selectedTab = selectedTab,
          strings = strings,
          onSelectTab = { tab ->
            if (tab == BottomNavTab.CHECK_IN) {
              qrInitialTab = 0
            }
            if (currentRoute != tab.route) {
              navController.navigate(tab.route) {
                launchSingleTop = true
              }
            }
          },
        )
      }
    },
  ) { innerPadding: PaddingValues ->
    NavHost(
      navController = navController,
      startDestination = UGymRoutes.HOME,
      enterTransition = {
        slideInHorizontally(
          animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
          initialOffsetX = { fullWidth -> fullWidth },
        )
      },
      exitTransition = {
        slideOutHorizontally(
          animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
          targetOffsetX = { fullWidth -> -fullWidth / 6 },
        ) + fadeOut(
          animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
          targetAlpha = 0.85f,
        )
      },
      popEnterTransition = {
        slideInHorizontally(
          animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
          initialOffsetX = { fullWidth -> -fullWidth / 6 },
        ) + fadeIn(
          animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
          initialAlpha = 0.85f,
        )
      },
      popExitTransition = {
        slideOutHorizontally(
          animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
          targetOffsetX = { fullWidth -> fullWidth },
        )
      },
    ) {
      composable(UGymRoutes.AUTH) {
        AuthScreen(
          state = state,
          strings = strings,
          onToggleLanguage = viewModel::toggleLanguage,
          onGuestCatalog = {
            navController.navigate(UGymRoutes.GYMS) {
              popUpTo(UGymRoutes.AUTH) { inclusive = true }
            }
          },
          onSignIn = { identity, password ->
            viewModel.signIn(identity, password) {
              navController.navigate(UGymRoutes.HOME) {
                popUpTo(UGymRoutes.AUTH) { inclusive = true }
              }
            }
          },
          onRegister = { fullName, email, birthDate, password, phone ->
            viewModel.register(fullName, email, birthDate, password, phone) {}
          },
          onVerifyOtp = { code ->
            viewModel.verifyOtp(code) {
              navController.navigate(UGymRoutes.HOME) {
                popUpTo(UGymRoutes.AUTH) { inclusive = true }
              }
            }
          },
          onResendOtp = { email -> viewModel.resendOtp(email) },
          onConfirmLater = {
            navController.navigate(UGymRoutes.HOME) {
              popUpTo(UGymRoutes.AUTH) { inclusive = true }
            }
          },
          onResetPassword = { email, code, newPassword ->
            viewModel.resetPassword(email, code, newPassword) {}
          },
        )
      }

      composable(UGymRoutes.HOME) {
        HomeScreen(
          state = state,
          strings = strings,
          contentPadding = innerPadding,
          onToggleDarkTheme = viewModel::toggleDarkTheme,
          onMarkNotificationsRead = viewModel::markNotificationsRead,
          onSwitchPass = viewModel::switchActivePass,
          onSelectPass = viewModel::selectPass,
          onOpenScanner = {
            qrInitialTab = 1
            navController.navigate(UGymRoutes.CHECK_IN) { launchSingleTop = true }
          },
          onOpenMyQr = {
            qrInitialTab = 0
            navController.navigate(UGymRoutes.CHECK_IN) { launchSingleTop = true }
          },
          onOpenSchedule = { gymId ->
            gymDetailInitialTab = 1
            navController.navigate(UGymRoutes.gymDetail(gymId))
          },
          onOpenReceipts = {
            visitsInitialTab = 1
            navController.navigate(UGymRoutes.VISITS)
          },
          onOpenProfile = {
            navController.navigate(UGymRoutes.PROFILE) { launchSingleTop = true }
          },
          onOpenGyms = {
            navController.navigate(UGymRoutes.GYMS) { launchSingleTop = true }
          },
        )
      }

      composable(UGymRoutes.GYMS) {
        GymsScreen(
          state = state,
          strings = strings,
          contentPadding = innerPadding,
          onQueryChange = viewModel::updateSearchQuery,
          onToggleFilter = viewModel::toggleGymFilter,
          onClearFilters = viewModel::clearGymFilters,
          onToggleMap = viewModel::toggleGymsMapView,
          onSelectGym = { gymId ->
            gymDetailInitialTab = 0
            navController.navigate(UGymRoutes.gymDetail(gymId))
          },
        )
      }

      composable(
        route = UGymRoutes.GYM_DETAIL,
        arguments = listOf(navArgument("gymId") { type = NavType.StringType }),
      ) { entry ->
        val gymId = entry.arguments?.getString("gymId") ?: "gym_titan"
        LaunchedEffect(gymId) {
          viewModel.loadGymDetail(gymId)
        }
        val gym = viewModel.getGymById(gymId) ?: state.gyms.firstOrNull()
        if (gym != null) {
          GymDetailScreen(
            gym = gym,
            strings = strings,
            contentPadding = innerPadding,
            initialTab = gymDetailInitialTab,
            onBack = { navController.popBackStack() },
            onSubmitTariffRequest = { tariffId ->
              viewModel.submitTariffRequest(gym.id, tariffId)
            },
            onBookClass = { scheduleId ->
              viewModel.bookGroupClass(gym.id, scheduleId)
            },
          )
        }
      }

      composable(UGymRoutes.CHECK_IN) {
        LaunchedEffect(Unit) {
          viewModel.refreshClientQr()
        }
        QrCheckInScreen(
          state = state,
          strings = strings,
          contentPadding = innerPadding,
          initialTab = qrInitialTab,
          onOpenHistory = {
            visitsInitialTab = 0
            navController.navigate(UGymRoutes.VISITS)
          },
          onSimulateScanCheckIn = viewModel::simulateGymQrCheckIn,
          onDismissCheckInBanner = viewModel::dismissCheckInBanner,
        )
      }

      composable(UGymRoutes.DIARY) {
        DiaryScreen(
          state = state,
          strings = strings,
          contentPadding = innerPadding,
          onCreatePlan = { title, days -> viewModel.createWorkoutPlan(title, days) },
          onEditPlan = viewModel::updateWorkoutPlanDetails,
          onActivatePlan = viewModel::activateWorkoutPlan,
          onDeletePlan = viewModel::deleteWorkoutPlan,
          onAdjustSets = viewModel::adjustDiarySets,
          onAdjustReps = viewModel::adjustDiaryReps,
          onSaveTodayWorkout = viewModel::saveDiaryTodayWorkout,
          onLoadCalendar = viewModel::refreshWorkoutCalendar,
        )
      }

      composable(
        route = UGymRoutes.LIVE_WORKOUT,
        enterTransition = {
          slideInVertically(
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
            initialOffsetY = { fullHeight -> fullHeight },
          )
        },
        popExitTransition = {
          slideOutVertically(
            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
            targetOffsetY = { fullHeight -> fullHeight },
          )
        },
      ) {
        LiveWorkoutScreen(
          state = state,
          strings = strings,
          onBack = {
            viewModel.pauseLiveWorkout()
            navController.popBackStack()
          },
          onToggleExercise = viewModel::toggleExpandedExercise,
          onLogSet = viewModel::logWorkoutSet,
          onFinishWorkout = {
            viewModel.finishLiveWorkout()
            navController.popBackStack()
          },
        )
      }

      composable(UGymRoutes.PROFILE) {
        ProfileScreen(
          state = state,
          strings = strings,
          contentPadding = innerPadding,
          onToggleLanguage = viewModel::toggleLanguage,
          onToggleDarkTheme = viewModel::toggleDarkTheme,
          onTogglePush = viewModel::setPushEnabled,
          onOpenVisits = {
            visitsInitialTab = 0
            navController.navigate(UGymRoutes.VISITS)
          },
          onUpdateProfile = viewModel::updateProfile,
          onUpdatePhoto = viewModel::updateProfilePhoto,
          onRemovePhoto = viewModel::removeProfilePhoto,
          onLogout = {
            viewModel.logout()
            navController.navigate(UGymRoutes.AUTH) {
              popUpTo(0) { inclusive = true }
            }
          },
          onDeleteAccount = {
            viewModel.deleteAccount()
            navController.navigate(UGymRoutes.AUTH) {
              popUpTo(0) { inclusive = true }
            }
          },
        )
      }

      composable(UGymRoutes.VISITS) {
        VisitsScreen(
          state = state,
          strings = strings,
          contentPadding = innerPadding,
          initialTab = visitsInitialTab,
          onBack = { navController.popBackStack() },
        )
      }
    }
  }

    UGymToastHost(
      feedback = state.feedback,
      onDismiss = viewModel::clearSnackbar,
      modifier = Modifier.align(Alignment.TopCenter),
    )
  }
}
