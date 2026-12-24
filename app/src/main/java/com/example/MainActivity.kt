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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.AsyncOrLocalImage
import com.example.ui.components.FeedbackCategory
import com.example.ui.components.UGymBottomBar
import com.example.ui.components.UGymCircleIconButton
import com.example.ui.components.UGymFeedbackBanner
import com.example.ui.components.UGymNotificationsSheet
import com.example.ui.components.UGymPrimaryButton
import com.example.ui.components.UGymToastHost
import com.example.ui.components.UGymTopBar
import com.example.ui.components.initialsFor
import com.example.ui.i18n.formatCurrentMonthYear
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
import com.example.ui.viewmodel.AuthStatus
import com.example.ui.viewmodel.UGymUiState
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

  UGymTheme(darkTheme = state.isDarkTheme, language = state.language) {
    if (state.authStatus == AuthStatus.CHECKING) {
      Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
      }
    } else {
      UGymAppContent(state = state, viewModel = viewModel)
    }
  }
}

@Composable
private fun UGymAppContent(
  state: UGymUiState,
  viewModel: UGymViewModel,
) {
  val context = LocalContext.current
  val strings = stringsFor(state.language)
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: if (state.isAuthenticated) UGymRoutes.HOME else UGymRoutes.AUTH

  var qrInitialTab by rememberSaveable { mutableIntStateOf(0) }
  var gymDetailInitialTab by rememberSaveable { mutableIntStateOf(0) }
  var visitsInitialTab by rememberSaveable { mutableIntStateOf(0) }
  var visitsGymFilterId by rememberSaveable { mutableStateOf<String?>(null) }
  var showVisitsFilterMenu by remember { mutableStateOf(false) }
  var showNotificationsSheet by remember { mutableStateOf(false) }
  var catalogOpenCustomInitially by rememberSaveable { mutableStateOf(false) }

  // Redirect unauthenticated users away from protected routes (unless browsing guest gyms catalog)
  LaunchedEffect(state.authStatus, state.isAuthenticated, state.isGuestMode, currentRoute) {
    val isPublicRoute =
      currentRoute == UGymRoutes.AUTH ||
        currentRoute == UGymRoutes.GYMS ||
        currentRoute.startsWith("gym_detail")
    if (state.authStatus == AuthStatus.UNAUTHENTICATED && !state.isAuthenticated) {
      if (!isPublicRoute || (!state.isGuestMode && currentRoute != UGymRoutes.AUTH)) {
        navController.navigate(UGymRoutes.AUTH) {
          popUpTo(0) { inclusive = true }
          launchSingleTop = true
        }
      }
    }
  }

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

  val selectedTab = BottomNavTab.fromRoute(currentRoute) ?: if (state.isGuestMode) BottomNavTab.GYMS else BottomNavTab.HOME
  val activeVisitGymFilterName = remember(visitsGymFilterId, state.gyms) {
    visitsGymFilterId?.let { id -> state.gyms.find { it.id == id }?.name }
  }
  val currentMonthLabel = remember(state.language) { formatCurrentMonthYear(state.language) }

  val openVisitsHistory = {
    visitsInitialTab = 0
    navController.navigate(UGymRoutes.VISITS) { launchSingleTop = true }
  }

  val navigateToAuth = {
    viewModel.exitGuestMode()
    navController.navigate(UGymRoutes.AUTH) {
      popUpTo(0) { inclusive = true }
      launchSingleTop = true
    }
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
        if (showAvatar && state.isAuthenticated) {
          {
            Box(
              modifier =
                Modifier
                  .size(48.dp)
                  .clip(CircleShape)
                  .clickable(role = Role.Button) {
                    navController.navigate(UGymRoutes.PROFILE) { launchSingleTop = true }
                  }
                  .testTag("home_avatar_button"),
              contentAlignment = Alignment.Center,
            ) {
              AsyncOrLocalImage(
                localRes = state.user.avatarRes,
                remoteUrl = state.user.avatarUrl,
                contentDescription = state.user.fullName,
                fallbackInitials = initialsFor(state.user.fullName),
                modifier =
                  Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
              )
            }
          }
        } else {
          null
        },
      actions = {
        if (state.isGuestMode && !state.isAuthenticated) {
          Surface(
            modifier =
              Modifier
                .heightIn(min = 48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = navigateToAuth),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
              Text(
                text = strings.tabLogin,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        } else {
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
        }
      },
    )
  }

  val startDest =
    if (state.isAuthenticated) UGymRoutes.HOME
    else if (state.isGuestMode) UGymRoutes.GYMS
    else UGymRoutes.AUTH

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
              val gymId = backStackEntry?.arguments?.getString("gymId").orEmpty()
              val gym = viewModel.getGymById(gymId)
              val subtitleText =
                gym?.let {
                  listOfNotNull(
                    it.branch.takeIf { b -> b.isNotBlank() }?.let { b -> "${strings.districtPrefix} $b" },
                    it.address.takeIf { a -> a.isNotBlank() },
                  ).joinToString(" · ")
                }
              UGymTopBar(
                title = gym?.name ?: strings.gymsCatalogTitle,
                subtitle = subtitleText?.takeIf { it.isNotBlank() },
                leading = {
                  UGymCircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.backContentDescription,
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.testTag("gym_detail_back_button"),
                  )
                },
                actions = {
                  if (gym != null && gym.phone.isNotBlank()) {
                    UGymCircleIconButton(
                      icon = Icons.Outlined.Call,
                      contentDescription = strings.callGymDesc,
                      tint = MaterialTheme.colorScheme.primary,
                      onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${gym.phone}"))
                        runCatching { context.startActivity(intent) }
                          .onFailure {
                            android.widget.Toast.makeText(context, strings.openDialerError, android.widget.Toast.LENGTH_SHORT).show()
                          }
                      },
                    )
                  }
                },
              )
            }
            currentRoute == UGymRoutes.VISITS -> {
              UGymTopBar(
                title = strings.visitsTitle,
                subtitle = currentMonthLabel,
                leading = {
                  UGymCircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.backContentDescription,
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.testTag("visits_back_button"),
                  )
                },
                actions = {
                  Box {
                    Box(
                      modifier =
                        Modifier
                          .heightIn(min = 48.dp)
                          .clip(CircleShape)
                          .clickable(role = Role.Button) { showVisitsFilterMenu = true },
                      contentAlignment = Alignment.Center,
                    ) {
                      Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                      ) {
                        Row(
                          modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                          Text(
                            text = activeVisitGymFilterName ?: strings.allGymsChip,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 124.dp),
                          )
                          Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = strings.filterByGymDesc,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                          )
                        }
                      }
                    }

                    DropdownMenu(
                      expanded = showVisitsFilterMenu,
                      onDismissRequest = { showVisitsFilterMenu = false },
                    ) {
                      DropdownMenuItem(
                        text = { Text(strings.allGymsChip) },
                        trailingIcon = if (visitsGymFilterId == null) {
                          { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        } else null,
                        onClick = {
                          visitsGymFilterId = null
                          showVisitsFilterMenu = false
                        },
                      )
                      state.gyms.forEach { gym ->
                        DropdownMenuItem(
                          text = { Text(gym.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                          trailingIcon = if (visitsGymFilterId == gym.id) {
                            { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                          } else null,
                          onClick = {
                            visitsGymFilterId = gym.id
                            showVisitsFilterMenu = false
                          },
                        )
                      }
                    }
                  }
                },
              )
            }
          }
        }
      },
      bottomBar = {
        if (showBars && state.isAuthenticated) {
          UGymBottomBar(
            selectedTab = selectedTab,
            strings = strings,
            onSelectTab = { tab ->
              if (tab == BottomNavTab.CHECK_IN) {
                qrInitialTab = 0
              }
              if (currentRoute != tab.route) {
                navController.navigate(tab.route) {
                  popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                  }
                  launchSingleTop = true
                  restoreState = true
                }
              }
            },
          )
        }
      },
    ) { innerPadding: PaddingValues ->
      NavHost(
        navController = navController,
        startDestination = startDest,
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
            onClearError = viewModel::clearAuthError,
            onGuestCatalog = {
              viewModel.enterGuestMode()
              navController.navigate(UGymRoutes.GYMS) {
                popUpTo(UGymRoutes.AUTH) { inclusive = true }
              }
            },
            onSignIn = { identity, password ->
              viewModel.signIn(identity, password) {
                navController.navigate(UGymRoutes.HOME) {
                  popUpTo(0) { inclusive = true }
                }
              }
            },
            onRegister = { fullName, email, birthDate, password, phone, onRegistered ->
              viewModel.register(fullName, email, birthDate, password, phone, onRegistered)
            },
            onVerifyOtp = { code ->
              viewModel.verifyOtp(code) {
                navController.navigate(UGymRoutes.HOME) {
                  popUpTo(0) { inclusive = true }
                }
              }
            },
            onResendOtp = { email -> viewModel.resendOtp(email) },
            onConfirmLater = {
              if (state.isAuthenticated) {
                navController.navigate(UGymRoutes.HOME) {
                  popUpTo(0) { inclusive = true }
                }
              } else {
                viewModel.enterGuestMode()
                navController.navigate(UGymRoutes.GYMS) {
                  popUpTo(UGymRoutes.AUTH) { inclusive = true }
                }
              }
            },
            onResetPassword = { email, code, newPassword, onReset ->
              viewModel.resetPassword(email, code, newPassword, onReset)
            },
          )
        }

        composable(UGymRoutes.HOME) {
          HomeScreen(
            state = state,
            strings = strings,
            contentPadding = innerPadding,
            onRefresh = viewModel::refreshAllClientData,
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
            onSubmitSearch = viewModel::refreshPublicGyms,
            onRefresh = { viewModel.refreshPublicGyms(state.searchQuery) },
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
          val gymId = entry.arguments?.getString("gymId").orEmpty()
          LaunchedEffect(gymId) {
            if (gymId.isNotBlank()) viewModel.loadGymDetail(gymId)
          }
          val gym = viewModel.getGymById(gymId)
          if (gym != null) {
            GymDetailScreen(
              gym = gym,
              strings = strings,
              contentPadding = innerPadding,
              initialTab = gymDetailInitialTab,
              isAuthenticated = state.isAuthenticated,
              onRequireAuth = navigateToAuth,
              onOpenRequests = {
                visitsInitialTab = 1
                navController.navigate(UGymRoutes.VISITS)
              },
              onSubmitTariffRequest = { tariffId ->
                viewModel.submitTariffRequest(gym.id, tariffId)
              },
              onBookClass = { scheduleId ->
                viewModel.bookGroupClass(gym.id, scheduleId)
              },
              onCancelBooking = { bookingId ->
                viewModel.cancelGroupClassBooking(gym.id, bookingId)
              },
              onSubmitReview = { rating, comment ->
                viewModel.submitGymReview(gym.id, rating, comment)
              },
            )
          } else {
            Box(
              modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
              contentAlignment = Alignment.Center,
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                UGymFeedbackBanner(
                  message = strings.noGymsFound,
                  category = FeedbackCategory.WARNING,
                )
                UGymPrimaryButton(
                  text = strings.backContentDescription,
                  onClick = { navController.popBackStack() },
                )
              }
            }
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
            onOpenGyms = {
              navController.navigate(UGymRoutes.GYMS) { launchSingleTop = true }
            },
            onScanGymQr = { payload -> viewModel.checkInWithGymQr(payload) },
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
            onResumeLiveWorkout = {
              navController.navigate(UGymRoutes.LIVE_WORKOUT) { launchSingleTop = true }
            },
            onOpenExerciseCatalog = {
              catalogOpenCustomInitially = false
              navController.navigate(UGymRoutes.EXERCISE_CATALOG) { launchSingleTop = true }
            },
            onCreatePlan = { title, days, items -> viewModel.createWorkoutPlan(title, days, items) },
            onEditPlan = viewModel::updateWorkoutPlanDetails,
            onCreateCustomExercise = { name, group, equipment, onCreated ->
              viewModel.createCustomExercise(
                name = name,
                muscleGroup = group,
                equipment = equipment,
                onCreated = onCreated,
              )
            },
            onActivatePlan = viewModel::activateWorkoutPlan,
            onDeactivatePlan = viewModel::deactivateWorkoutPlan,
            onDeletePlan = viewModel::deleteWorkoutPlan,
            onDeleteLocalPlan = viewModel::deleteLocalWorkoutPlan,
            onUpsertDiarySet = viewModel::upsertDiarySet,
            onRemoveDiarySet = viewModel::removeDiarySet,
            onToggleExerciseDone = viewModel::toggleExerciseCompletedInDiary,
            onAddExtraSet = viewModel::addExtraSetToExercise,
            onRemoveExtraSet = viewModel::removeExtraSetFromExercise,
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
            openCustomInitially = catalogOpenCustomInitially,
            onBack = { navController.popBackStack() },
            onCreateCustomExercise = { name, muscleGroup, equipment, onCreated ->
              viewModel.createCustomExercise(
                name = name,
                muscleGroup = muscleGroup,
                equipment = equipment,
                onCreated = onCreated,
              )
            },
            onAddSelectedToPlan = { selected ->
              viewModel.addExercisesToActivePlan(selected)
              selected.firstOrNull()?.let { viewModel.selectLiveExercise(it.id) }
            },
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
            onSelectExercise = viewModel::selectLiveExercise,
            onLogSet = { exId, weightGrams, reps ->
              viewModel.logWorkoutSet(exId, weightGrams / 1000, reps, weightGrams = weightGrams)
            },
            onEditSet = viewModel::upsertDiarySet,
            onDeleteSet = viewModel::removeDiarySet,
            onAddExtraSet = viewModel::addExtraSetToExercise,
            onRemoveExtraSet = viewModel::removeExtraSetFromExercise,
            onToggleRestTimer = viewModel::toggleRestTimer,
            onAdjustRestTimer = viewModel::adjustRestTimer,
            onOpenExerciseCatalog = { openCustom ->
              catalogOpenCustomInitially = openCustom
              navController.navigate(UGymRoutes.EXERCISE_CATALOG) { launchSingleTop = true }
            },
            onFinishWorkout = { cancel ->
              viewModel.finishLiveWorkout(cancel = cancel)
              navController.popBackStack()
            },
          )
        }

        composable(UGymRoutes.PROFILE) {
          ProfileScreen(
            state = state,
            strings = strings,
            contentPadding = innerPadding,
            onRefresh = viewModel::refreshAllClientData,
            onToggleLanguage = viewModel::toggleLanguage,
            onToggleDarkTheme = viewModel::toggleDarkTheme,
            onTogglePush = viewModel::setPushEnabled,
            onOpenVisits = openVisitsHistory,
            onOpenMemberships = {
              navController.navigate(UGymRoutes.HOME) { launchSingleTop = true }
            },
            onOpenReceipts = {
              visitsInitialTab = 1
              navController.navigate(UGymRoutes.VISITS) { launchSingleTop = true }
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
              viewModel.deleteAccount {
                navController.navigate(UGymRoutes.AUTH) {
                  popUpTo(0) { inclusive = true }
                }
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
            gymFilterId = visitsGymFilterId,
            onClearGymFilter = { visitsGymFilterId = null },
            onRefresh = viewModel::refreshAllClientData,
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
