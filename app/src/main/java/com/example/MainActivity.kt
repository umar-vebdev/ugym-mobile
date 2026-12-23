package com.example

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.UGymBottomBar
import com.example.ui.components.UGymCircleIconButton
import com.example.ui.components.UGymNotificationsSheet
import com.example.ui.components.UGymToastHost
import com.example.ui.components.UGymTopBar
import com.example.ui.components.initialsFor
import com.example.ui.i18n.stringsFor
import com.example.ui.navigation.BottomNavTab
import com.example.ui.navigation.TabSlideDirection
import com.example.ui.navigation.UGymRoutes
import com.example.ui.navigation.tabSlideDirectionForTransition
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DiaryScreen
import com.example.ui.screens.ExerciseCatalogScreen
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
  val context = LocalContext.current
  val strings = stringsFor(state.language)
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: UGymRoutes.HOME

  var qrInitialTab by remember { mutableIntStateOf(0) }
  var gymDetailInitialTab by remember { mutableIntStateOf(0) }
  var visitsInitialTab by remember { mutableIntStateOf(0) }
  var visitsGymFilterIndex by remember { mutableIntStateOf(0) }
  var showNotificationsSheet by remember { mutableStateOf(false) }

  val showBars =
    currentRoute != UGymRoutes.AUTH &&
      currentRoute != UGymRoutes.LIVE_WORKOUT &&
      currentRoute != UGymRoutes.EXERCISE_CATALOG

  if (showNotificationsSheet) {
    UGymNotificationsSheet(
      title = strings.notificationsTitle,
      notifications = state.notifications,
      onDismiss = { showNotificationsSheet = false },
    )
  }

  val selectedTab = BottomNavTab.fromRoute(currentRoute) ?: BottomNavTab.HOME

  val visitFilterOptions =
    remember(state.gyms) {
      listOf<String?>(null) + state.gyms.map { it.name }
    }
  val activeVisitGymFilter = visitFilterOptions.getOrNull(visitsGymFilterIndex % visitFilterOptions.size)

  val openVisitsHistory = {
    visitsInitialTab = 0
    navController.navigate(UGymRoutes.VISITS) { launchSingleTop = true }
  }

  @Composable
  fun PrimaryTabTopBar(
    title: String,
    showAvatar: Boolean = true,
    showHistoryAction: Boolean = false,
  ) {
    UGymTopBar(
      title = title,
      leading =
        if (showAvatar) {
          {
            AsyncOrLocalImage(
              localRes = state.user.avatarRes,
              remoteUrl = state.user.avatarUrl,
              contentDescription = state.user.fullName,
              fallbackInitials = initialsFor(state.user.fullName),
              modifier =
                Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                  .clickable {
                    navController.navigate(UGymRoutes.PROFILE) { launchSingleTop = true }
                  }
                  .testTag("home_avatar_button"),
            )
          }
        } else {
          null
        },
      actions = {
        if (showHistoryAction) {
          UGymCircleIconButton(
            icon = Icons.Outlined.History,
            contentDescription = strings.historyButton,
            onClick = openVisitsHistory,
            modifier = Modifier.testTag("topbar_history_button"),
          )
        }
        UGymCircleIconButton(
          icon = Icons.Outlined.Notifications,
          contentDescription = strings.notificationsTitle,
          badgeCount = state.unreadNotificationsCount,
          onClick = {
            viewModel.markNotificationsRead()
            showNotificationsSheet = true
          },
          modifier = Modifier.testTag("home_notifications_button"),
        )
      },
    )
  }

  Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      topBar = {
        if (showBars) {
          when {
            currentRoute == UGymRoutes.HOME -> PrimaryTabTopBar(title = strings.navHome)
            currentRoute == UGymRoutes.GYMS -> PrimaryTabTopBar(title = strings.gymsCatalogTitle)
            currentRoute == UGymRoutes.CHECK_IN -> PrimaryTabTopBar(title = strings.checkInTitle, showHistoryAction = true)
            currentRoute == UGymRoutes.DIARY -> PrimaryTabTopBar(title = strings.diaryTitle)
            currentRoute == UGymRoutes.PROFILE -> PrimaryTabTopBar(title = strings.profileTitle, showAvatar = false)
            currentRoute.startsWith("gym_detail") -> {
              val gymId = backStackEntry?.arguments?.getString("gymId") ?: "gym_titan"
              val gym = viewModel.getGymById(gymId) ?: state.gyms.firstOrNull()
              UGymTopBar(
                title = gym?.name ?: strings.gymsCatalogTitle,
                subtitle = gym?.let { "Район ${it.branch} · ${it.address}" },
                leading = {
                  UGymCircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.testTag("gym_detail_back_button"),
                  )
                },
                actions = {
                  if (gym != null && gym.phone.isNotBlank()) {
                    UGymCircleIconButton(
                      icon = Icons.Outlined.Call,
                      contentDescription = "Позвонить в зал",
                      tint = MaterialTheme.colorScheme.primary,
                      onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${gym.phone}"))
                        runCatching { context.startActivity(intent) }
                      },
                    )
                  }
                },
              )
            }
            currentRoute == UGymRoutes.VISITS -> {
              UGymTopBar(
                title = strings.visitsTitle,
                subtitle = strings.visitsMonth,
                leading = {
                  UGymCircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.testTag("visits_back_button"),
                  )
                },
                actions = {
                  Surface(
                    modifier =
                      Modifier
                        .clip(CircleShape)
                        .clickable {
                          visitsGymFilterIndex = (visitsGymFilterIndex + 1) % visitFilterOptions.size
                        },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  ) {
                    Text(
                      text = activeVisitGymFilter ?: strings.allGymsChip,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                  }
                },
              )
            }
          }
        }
      },
      bottomBar = {
        if (showBars) {
          UGymBottomBar(
            selectedTab = selectedTab,
            strings = strings,
            onSelectTab = { tab ->
              if (tab == BottomNavTab.CHECK_IN) {
                qrInitialTab = 0
              }
              if (currentRoute != tab.route) {
                if (tab == BottomNavTab.HOME) {
                  navController.navigate(UGymRoutes.HOME) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                  }
                } else {
                  navController.navigate(tab.route) {
                    launchSingleTop = true
                  }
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
          val direction =
            tabSlideDirectionForTransition(
              fromRoute = initialState.destination.route,
              toRoute = targetState.destination.route,
            )
          val enterFromLeft = direction == TabSlideDirection.FROM_LEFT
          slideInHorizontally(
            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
            initialOffsetX = { fullWidth -> if (enterFromLeft) -fullWidth else fullWidth },
          )
        },
        exitTransition = {
          val direction =
            tabSlideDirectionForTransition(
              fromRoute = initialState.destination.route,
              toRoute = targetState.destination.route,
            )
          when (direction) {
            TabSlideDirection.FROM_LEFT ->
              slideOutHorizontally(
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                targetOffsetX = { fullWidth -> fullWidth },
              )
            TabSlideDirection.FROM_RIGHT ->
              slideOutHorizontally(
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                targetOffsetX = { fullWidth -> -fullWidth },
              )
            null ->
              slideOutHorizontally(
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                targetOffsetX = { fullWidth -> -fullWidth / 6 },
              ) + fadeOut(
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                targetAlpha = 0.85f,
              )
          }
        },
        popEnterTransition = {
          when (
            tabSlideDirectionForTransition(
              fromRoute = initialState.destination.route,
              toRoute = targetState.destination.route,
              requireBothPrimary = true,
            )
          ) {
            TabSlideDirection.FROM_LEFT ->
              slideInHorizontally(
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                initialOffsetX = { fullWidth -> -fullWidth },
              )
            TabSlideDirection.FROM_RIGHT ->
              slideInHorizontally(
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                initialOffsetX = { fullWidth -> fullWidth },
              )
            null ->
              slideInHorizontally(
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                initialOffsetX = { fullWidth -> -fullWidth / 6 },
              ) + fadeIn(
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                initialAlpha = 0.85f,
              )
          }
        },
        popExitTransition = {
          when (
            tabSlideDirectionForTransition(
              fromRoute = initialState.destination.route,
              toRoute = targetState.destination.route,
              requireBothPrimary = true,
            )
          ) {
            TabSlideDirection.FROM_LEFT ->
              slideOutHorizontally(
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                targetOffsetX = { fullWidth -> fullWidth },
              )
            TabSlideDirection.FROM_RIGHT ->
              slideOutHorizontally(
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                targetOffsetX = { fullWidth -> -fullWidth },
              )
            null ->
              slideOutHorizontally(
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                targetOffsetX = { fullWidth -> fullWidth },
              )
          }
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
            onOpenVisits = openVisitsHistory,
            onOpenDiary = {
              navController.navigate(UGymRoutes.DIARY) { launchSingleTop = true }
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
            onSelectPass = viewModel::selectPass,
            onRefreshQr = viewModel::refreshQrNow,
            onOpenHistory = openVisitsHistory,
            onSimulateScanCheckIn = viewModel::simulateGymQrCheckIn,
            onDismissCheckInBanner = viewModel::dismissCheckInBanner,
          )
        }

        composable(UGymRoutes.DIARY) {
          DiaryScreen(
            state = state,
            strings = strings,
            contentPadding = innerPadding,
            onStartLiveWorkout = {
              viewModel.startLiveWorkout()
              navController.navigate(UGymRoutes.LIVE_WORKOUT) { launchSingleTop = true }
            },
            onOpenExerciseCatalog = {
              navController.navigate(UGymRoutes.EXERCISE_CATALOG) { launchSingleTop = true }
            },
            onCreatePlan = { title, days, items -> viewModel.createWorkoutPlan(title, days, items) },
            onEditPlan = viewModel::updateWorkoutPlanDetails,
            onCreateCustomExercise = { name, group, onCreated ->
              viewModel.createCustomExercise(name = name, muscleGroup = group, onCreated = onCreated)
            },
            onActivatePlan = viewModel::activateWorkoutPlan,
            onDeactivatePlan = viewModel::deactivateWorkoutPlan,
            onDeletePlan = viewModel::deleteWorkoutPlan,
            onUpsertDiarySet = viewModel::upsertDiarySet,
            onRemoveDiarySet = viewModel::removeDiarySet,
            onToggleExerciseDone = viewModel::toggleExerciseCompletedInDiary,
            onAddExtraSet = viewModel::addExtraSetToExercise,
            onRemoveExtraSet = viewModel::removeExtraSetFromExercise,
            onAdjustSets = viewModel::adjustDiarySets,
            onAdjustReps = viewModel::adjustDiaryReps,
            onSaveTodayWorkout = viewModel::saveDiaryTodayWorkout,
            onLoadCalendar = viewModel::refreshWorkoutCalendar,
            onOpenSessionDetail = viewModel::loadWorkoutSessionDetail,
            onDismissSessionDetail = viewModel::clearSelectedSessionDetail,
            onLoadLastResults = viewModel::loadLastResultsForActivePlan,
          )
        }

        composable(
          route = UGymRoutes.EXERCISE_CATALOG,
          enterTransition = {
            slideInVertically(
              animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
              initialOffsetY = { fullHeight -> fullHeight },
            )
          },
          popExitTransition = {
            slideOutVertically(
              animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
              targetOffsetY = { fullHeight -> fullHeight },
            )
          },
        ) {
          ExerciseCatalogScreen(
            state = state,
            strings = strings,
            onBack = { navController.popBackStack() },
            onCreateCustomExercise = { name, muscleGroup, equipment ->
              viewModel.createCustomExercise(
                name = name,
                muscleGroup = muscleGroup,
                equipment = equipment,
              )
            },
            onAddSelectedToPlan = viewModel::addExercisesToActivePlan,
          )
        }

        composable(
          route = UGymRoutes.LIVE_WORKOUT,
          enterTransition = {
            slideInVertically(
              animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
              initialOffsetY = { fullHeight -> fullHeight },
            )
          },
          popExitTransition = {
            slideOutVertically(
              animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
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
            onLogSet = { exId, w, r ->
              viewModel.logWorkoutSet(exId, w, r)
              viewModel.resetRestTimer(90, autoStart = true)
            },
            onAddExtraSet = viewModel::addExtraSetToExercise,
            onToggleRestTimer = viewModel::toggleRestTimer,
            onAdjustRestTimer = viewModel::adjustRestTimer,
            onOpenExerciseCatalog = {
              navController.navigate(UGymRoutes.EXERCISE_CATALOG) { launchSingleTop = true }
            },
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
            onOpenVisits = openVisitsHistory,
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
            gymFilterName = activeVisitGymFilter,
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
