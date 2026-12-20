package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.ApiConfig
import com.example.data.repository.DefaultUGymRepository
import com.example.data.repository.PreferencesStore
import com.example.data.repository.UGymPreviewData
import com.example.data.repository.toDomain
import com.example.data.repository.toReceiptRecord
import com.example.domain.model.AppNotification
import com.example.domain.model.GroupClassBooking
import com.example.domain.model.Gym
import com.example.domain.model.GymFilterTag
import com.example.domain.model.MembershipPass
import com.example.domain.model.MembershipRequest
import com.example.domain.model.OneRmPoint
import com.example.domain.model.ReceiptRecord
import com.example.domain.model.UserProfile
import com.example.domain.model.VisitRecord
import com.example.domain.model.WorkoutPlan
import com.example.domain.model.WorkoutSet
import com.example.ui.components.AppFeedbackMessage
import com.example.ui.components.FeedbackCategory
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UGymUiState(
  val language: AppLanguage = AppLanguage.RU,
  val pushEnabled: Boolean = true,
  val isDarkTheme: Boolean = false,
  val isAuthenticated: Boolean = true,
  val isLoading: Boolean = false,
  val user: UserProfile = UGymPreviewData.userProfile,
  val passes: List<MembershipPass> = UGymPreviewData.membershipPasses,
  val selectedPassIndex: Int = 0,
  val pendingRequest: MembershipRequest? = UGymPreviewData.pendingRequest,
  val upcomingBooking: GroupClassBooking? = UGymPreviewData.upcomingBooking,
  val clientBookings: List<GroupClassBooking> = emptyList(),
  val gyms: List<Gym> = UGymPreviewData.gyms,
  val searchQuery: String = "",
  val activeFilters: Set<GymFilterTag> = setOf(GymFilterTag.NEARBY),
  val showGymsMap: Boolean = false,
  val visits: List<VisitRecord> = UGymPreviewData.visits,
  val receipts: List<ReceiptRecord> = UGymPreviewData.receipts,
  val notifications: List<AppNotification> = UGymPreviewData.notifications,
  val workoutPlan: WorkoutPlan = UGymPreviewData.workoutPlan,
  val workoutPlans: List<WorkoutPlan> = emptyList(),
  val libraryPlans: List<WorkoutPlan> = emptyList(),
  val activeWorkoutSessionId: Int? = null,
  val oneRmHistory: List<OneRmPoint> = UGymPreviewData.oneRmHistory,
  // QR Check-in state
  val qrSecondsLeft: Int = 47,
  val qrCycleSeed: Int = 1,
  val qrToken: String? = null,
  val qrExpiresAt: String? = null,
  val lastCheckInMessage: String? = null,
  // Auth / OTP state
  val otpSecondsLeft: Int = 48,
  val authErrorMessage: String? = null,
  val authEmailForOtp: String = "",
  // Live workout state
  val liveElapsedSeconds: Int = 34 * 60 + 18,
  val isLiveWorkoutActive: Boolean = false,
  val expandedExerciseId: String = "ex_bench",
  val lastWorkoutSummary: String? = null,
  // Unified floating notification / error toast
  val feedback: AppFeedbackMessage? = null,
  val snackbarMessage: String? = null,
) {
  val unreadNotificationsCount: Int
    get() = notifications.count { it.isUnread }

  val filteredGyms: List<Gym>
    get() {
      val q = searchQuery.trim().lowercase()
      return gyms.filter { gym ->
        val matchesQuery =
          q.isEmpty() ||
            gym.name.lowercase().contains(q) ||
            gym.branch.lowercase().contains(q) ||
            gym.address.lowercase().contains(q) ||
            gym.amenitiesShort.lowercase().contains(q)
        val matchesFilters =
          activeFilters.isEmpty() || activeFilters.all { tag -> gym.filterTags.contains(tag) }
        matchesQuery && matchesFilters
      }
    }

  val sessionTonnageKg: Int
    get() =
      workoutPlan.exercises.sumOf { ex ->
        ex.completedSets.sumOf { it.volume }
      }
}

class UGymViewModel(application: Application) : AndroidViewModel(application) {
  private val prefs = PreferencesStore(application)
  private var currentToken: String? = null
  private var currentDeviceToken: String? = null
  private val repository =
    DefaultUGymRepository(
      tokenProvider = { currentToken },
      languageProvider = { _uiState.value.language.apiCode },
    )

  private val _uiState = MutableStateFlow(UGymUiState())
  val uiState: StateFlow<UGymUiState> = _uiState.asStateFlow()

  val isLiveApiConnected: Boolean
    get() = repository.isLiveApiConnected

  init {
    viewModelScope.launch {
      val lang = prefs.languageFlow.first()
      val push = prefs.pushEnabledFlow.first()
      val dark = prefs.darkThemeFlow.first()
      val savedToken = prefs.authTokenFlow.first()
      currentDeviceToken = prefs.deviceTokenFlow.first()
      currentToken = savedToken
      val hasToken = !savedToken.isNullOrBlank()
      _uiState.update {
        it.copy(
          language = lang,
          pushEnabled = push,
          isDarkTheme = dark,
          isAuthenticated = if (isLiveApiConnected) hasToken else true,
          activeFilters = if (isLiveApiConnected) emptySet() else it.activeFilters,
        )
      }
      if (isLiveApiConnected) {
        refreshPublicGyms()
        if (hasToken) {
          refreshAllClientData()
        }
      }
    }
    startQrCountdownLoop()
    startLiveWorkoutTimerLoop()
    startOtpCountdownLoop()
  }

  private fun startQrCountdownLoop() {
    viewModelScope.launch {
      while (true) {
        delay(1_000L)
        var shouldRefreshQr = false
        _uiState.update { state ->
          if (state.qrSecondsLeft <= 1) {
            shouldRefreshQr = isLiveApiConnected && state.isAuthenticated
            state.copy(qrSecondsLeft = 60, qrCycleSeed = state.qrCycleSeed + 1)
          } else {
            state.copy(qrSecondsLeft = state.qrSecondsLeft - 1)
          }
        }
        if (shouldRefreshQr) {
          refreshClientQr()
        }
      }
    }
  }

  private fun startLiveWorkoutTimerLoop() {
    viewModelScope.launch {
      while (true) {
        delay(1_000L)
        _uiState.update { state ->
          if (state.isLiveWorkoutActive) {
            state.copy(liveElapsedSeconds = state.liveElapsedSeconds + 1)
          } else {
            state
          }
        }
      }
    }
  }

  private fun startOtpCountdownLoop() {
    viewModelScope.launch {
      while (true) {
        delay(1_000L)
        _uiState.update { state ->
          if (state.otpSecondsLeft > 0) {
            state.copy(otpSecondsLeft = state.otpSecondsLeft - 1)
          } else {
            state
          }
        }
      }
    }
  }

  private fun showFeedback(
    message: String,
    category: FeedbackCategory = FeedbackCategory.INFO,
    title: String? = null,
  ) {
    _uiState.update {
      it.copy(
        feedback = AppFeedbackMessage(message = message, title = title, category = category),
        snackbarMessage = message,
      )
    }
  }

  // -------------------------------------------------------------------------
  // Data refreshers
  // -------------------------------------------------------------------------

  fun checkBackendHealth() {
    viewModelScope.launch {
      repository.checkHealth()
        .onSuccess { status ->
          showFeedback(
            message = "API: ${status.app} · DB: ${status.database} · Redis: ${status.redis}",
            category = FeedbackCategory.SUCCESS,
            title = "Сервер доступен",
          )
        }
        .onFailure { err ->
          showFeedback(
            message = err.message ?: "Сервер недоступен",
            category = FeedbackCategory.ERROR,
            title = "Ошибка подключения",
          )
        }
    }
  }

  fun refreshAllClientData() {
    if (!isLiveApiConnected || currentToken.isNullOrBlank()) return
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true) }
      val profileDef = async { runCatching { repository.getProfile() }.getOrNull() }
      val passesDef = async { runCatching { repository.getMembershipPasses() }.getOrNull() }
      val pendingDef = async { runCatching { repository.getPendingRequest() }.getOrNull() }
      val bookingsDef = async { repository.getClientBookings(page = 1, perPage = 20, status = "booked").getOrNull() }
      val visitsDef = async { runCatching { repository.getVisits() }.getOrNull() }
      val receiptsDef = async { runCatching { repository.getReceipts() }.getOrNull() }
      val notificationsDef = async { runCatching { repository.getNotifications() }.getOrNull() }
      val workoutPlanDef = async { runCatching { repository.getWorkoutPlan() }.getOrNull() }
      val clientPlansDef = async { repository.getWorkoutPlans().getOrNull() }
      val libraryPlansDef = async { repository.getWorkoutLibrary().getOrNull() }
      val oneRmDef = async { runCatching { repository.getOneRmHistory() }.getOrNull() }
      val qrDef = async { repository.getClientQr().getOrNull() }

      val profile = profileDef.await()
      val passes = passesDef.await()
      val pending = pendingDef.await()
      val rawBookings = bookingsDef.await()
      val bookings = rawBookings?.map { it.toDomain() }
      val visits = visitsDef.await()
      val receipts = receiptsDef.await()
      val notifications = notificationsDef.await()
      val workoutPlan = workoutPlanDef.await()
      val clientPlans = clientPlansDef.await()?.map { it.toDomain() }
      val libraryPlans = libraryPlansDef.await()?.map { it.toDomain() }
      val oneRm = oneRmDef.await()
      val qr = qrDef.await()

      _uiState.update { state ->
        state.copy(
          isLoading = false,
          user = profile ?: state.user,
          passes = passes ?: state.passes,
          pendingRequest = if (isLiveApiConnected) pending else state.pendingRequest,
          clientBookings = bookings ?: state.clientBookings,
          upcomingBooking = bookings?.firstOrNull() ?: if (isLiveApiConnected) null else state.upcomingBooking,
          visits = visits ?: state.visits,
          receipts = receipts ?: state.receipts,
          notifications = notifications ?: state.notifications,
          workoutPlan = workoutPlan ?: state.workoutPlan,
          expandedExerciseId = workoutPlan?.exercises?.firstOrNull()?.id ?: state.expandedExerciseId,
          workoutPlans = clientPlans ?: state.workoutPlans,
          libraryPlans = libraryPlans ?: state.libraryPlans,
          oneRmHistory = oneRm ?: state.oneRmHistory,
          qrToken = qr?.token ?: state.qrToken,
          qrSecondsLeft = qr?.ttlSeconds ?: state.qrSecondsLeft,
          qrExpiresAt = qr?.expiresAt ?: state.qrExpiresAt,
          qrCycleSeed = qr?.slot ?: state.qrCycleSeed,
        )
      }
    }
  }

  fun refreshPublicGyms(query: String? = null) {
    if (!isLiveApiConnected) return
    viewModelScope.launch {
      runCatching { repository.getGyms(query = query) }
        .onSuccess { remoteGyms ->
          _uiState.update { it.copy(gyms = remoteGyms) }
        }
        .onFailure { err ->
          showFeedback(
            message = ApiConfig.parseApiError(err).message,
            category = FeedbackCategory.ERROR,
            title = "Каталог залов",
          )
        }
    }
  }

  fun loadGymDetail(gymId: String) {
    if (!isLiveApiConnected) return
    val existing = _uiState.value.gyms.find { it.id == gymId }
    viewModelScope.launch {
      repository.getGymDetail(gymId, existing)
        .onSuccess { detailed ->
          _uiState.update { state ->
            val updated = state.gyms.map { if (it.id == gymId) detailed else it }
            state.copy(gyms = updated)
          }
        }
        .onFailure { err ->
          showFeedback(
            message = err.message ?: "Не удалось загрузить зал",
            category = FeedbackCategory.ERROR,
            title = "Ошибка загрузки",
          )
        }
    }
  }

  fun submitGymReview(gymId: String, rating: Int, comment: String?) {
    viewModelScope.launch {
      repository.upsertGymReview(gymId, rating, comment)
        .onSuccess {
          loadGymDetail(gymId)
          showFeedback("Отзыв сохранён", FeedbackCategory.SUCCESS)
        }
        .onFailure { err ->
          showFeedback(err.message ?: "Не удалось отправить отзыв", FeedbackCategory.ERROR)
        }
    }
  }

  fun refreshClientQr() {
    if (!isLiveApiConnected || currentToken.isNullOrBlank()) return
    viewModelScope.launch {
      repository.getClientQr()
        .onSuccess { qr ->
          _uiState.update { state ->
            state.copy(
              qrToken = qr.token,
              qrSecondsLeft = qr.ttlSeconds.coerceAtLeast(1),
              qrCycleSeed = qr.slot,
              qrExpiresAt = qr.expiresAt,
            )
          }
        }
    }
  }

  // -------------------------------------------------------------------------
  // Preferences & UI toggles
  // -------------------------------------------------------------------------

  fun toggleLanguage() {
    val next = if (_uiState.value.language == AppLanguage.RU) AppLanguage.TJ else AppLanguage.RU
    _uiState.update { it.copy(language = next) }
    viewModelScope.launch { prefs.setLanguage(next) }
  }

  fun toggleDarkTheme() {
    val next = !_uiState.value.isDarkTheme
    _uiState.update { it.copy(isDarkTheme = next) }
    viewModelScope.launch { prefs.setDarkTheme(next) }
  }

  fun setPushEnabled(enabled: Boolean) {
    _uiState.update { it.copy(pushEnabled = enabled) }
    viewModelScope.launch {
      prefs.setPushEnabled(enabled)
      val deviceToken = currentDeviceToken
      if (isLiveApiConnected && !currentToken.isNullOrBlank() && !deviceToken.isNullOrBlank()) {
        if (enabled) {
          repository.registerDeviceToken(deviceToken)
        } else {
          repository.unregisterDeviceToken(deviceToken)
        }
      }
    }
  }

  fun registerPushDeviceToken(token: String) {
    currentDeviceToken = token
    viewModelScope.launch {
      prefs.setDeviceToken(token)
      if (isLiveApiConnected && !currentToken.isNullOrBlank() && _uiState.value.pushEnabled) {
        repository.registerDeviceToken(token)
      }
    }
  }

  fun switchActivePass() {
    _uiState.update { state ->
      if (state.passes.isEmpty()) state
      else state.copy(selectedPassIndex = (state.selectedPassIndex + 1) % state.passes.size)
    }
  }

  fun selectPass(index: Int) {
    _uiState.update { state ->
      if (index !in state.passes.indices || state.selectedPassIndex == index) state
      else state.copy(selectedPassIndex = index)
    }
  }

  fun markNotificationsRead() {
    _uiState.update { state ->
      state.copy(notifications = state.notifications.map { it.copy(isUnread = false) })
    }
  }

  fun updateSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun toggleGymFilter(tag: GymFilterTag) {
    _uiState.update { state ->
      val updated =
        if (state.activeFilters.contains(tag)) {
          state.activeFilters - tag
        } else {
          state.activeFilters + tag
        }
      state.copy(activeFilters = updated)
    }
  }

  fun clearGymFilters() {
    _uiState.update { it.copy(searchQuery = "", activeFilters = emptySet()) }
  }

  fun toggleGymsMapView() {
    _uiState.update { it.copy(showGymsMap = !it.showGymsMap) }
  }

  fun getGymById(gymId: String): Gym? = _uiState.value.gyms.find { it.id == gymId }

  // -------------------------------------------------------------------------
  // Memberships & Bookings
  // -------------------------------------------------------------------------

  fun submitTariffRequest(gymId: String, tariffId: String) {
    viewModelScope.launch {
      repository.submitMembershipRequest(gymId, tariffId)
        .onSuccess { created ->
          _uiState.update { state ->
            val updatedGyms =
              state.gyms.map { gym ->
                if (gym.id != gymId) {
                  gym
                } else {
                  gym.copy(
                    tariffs =
                      gym.tariffs.map { tariff ->
                        if (tariff.id == tariffId) tariff.copy(requested = true) else tariff
                      }
                  )
                }
              }
            val gym = state.gyms.find { it.id == gymId }
            val tariff = gym?.tariffs?.find { it.id == tariffId }
            val reqNumber = created?.id ?: (409 + state.receipts.size)
            val newReceipt =
              if (gym != null && tariff != null) {
                ReceiptRecord(
                  id = "req_$reqNumber",
                  title = "Заявка #$reqNumber · ${gym.name}",
                  badgeText = "Ожидает 24 ч",
                  amountTjs = null,
                  subtitle = "${tariff.name} — оплатите ${tariff.priceTjs} TJS на кассе зала",
                  isPendingRequest = true,
                )
              } else {
                created?.toReceiptRecord()
              }
            state.copy(
              gyms = updatedGyms,
              pendingRequest = created?.toDomain() ?: state.pendingRequest,
              receipts = if (newReceipt != null) listOf(newReceipt) + state.receipts else state.receipts,
              feedback =
                AppFeedbackMessage(
                  title = "Заявка создана",
                  message = "Оплатите абонемент на кассе зала в течение 24 часов",
                  category = FeedbackCategory.SUCCESS,
                ),
              snackbarMessage = "Заявка создана · 24ч на оплату на кассе",
            )
          }
        }
        .onFailure { err ->
          showFeedback(
            message = err.message ?: "Не удалось создать заявку",
            category = FeedbackCategory.ERROR,
            title = "Заявка не создана",
          )
        }
    }
  }

  fun bookGroupClass(gymId: String, scheduleId: String) {
    viewModelScope.launch {
      repository.bookGroupClass(scheduleId)
        .onSuccess { booking ->
          _uiState.update { state ->
            val updatedGyms =
              state.gyms.map { gym ->
                if (gym.id != gymId) {
                  gym
                } else {
                  gym.copy(
                    schedule =
                      gym.schedule.map { item ->
                        if (item.id == scheduleId && !item.booked) {
                          item.copy(
                            booked = true,
                            spotsLeft = (item.spotsLeft - 1).coerceAtLeast(0),
                            backendBookingId = booking?.id,
                          )
                        } else {
                          item
                        }
                      }
                  )
                }
              }
            val mappedBooking = booking?.toDomain()
            state.copy(
              gyms = updatedGyms,
              upcomingBooking = mappedBooking ?: state.upcomingBooking,
              clientBookings = if (mappedBooking != null) listOf(mappedBooking) + state.clientBookings else state.clientBookings,
              feedback =
                AppFeedbackMessage(
                  title = "Запись подтверждена",
                  message = "Вы записаны на групповое занятие",
                  category = FeedbackCategory.SUCCESS,
                ),
              snackbarMessage = "Вы записаны на занятие",
            )
          }
        }
        .onFailure { err ->
          showFeedback(
            message = err.message ?: "Не удалось записаться",
            category = FeedbackCategory.ERROR,
            title = "Ошибка записи",
          )
        }
    }
  }

  fun cancelGroupClassBooking(gymId: String, bookingId: Int) {
    viewModelScope.launch {
      repository.cancelGroupClassBooking(bookingId)
        .onSuccess {
          _uiState.update { state ->
            val updatedGyms =
              state.gyms.map { gym ->
                if (gym.id != gymId) gym
                else gym.copy(
                  schedule = gym.schedule.map { item ->
                    if (item.backendBookingId == bookingId) {
                      item.copy(booked = false, backendBookingId = null, spotsLeft = item.spotsLeft + 1)
                    } else {
                      item
                    }
                  },
                )
              }
            val remaining = state.clientBookings.filterNot { it.backendBookingId == bookingId }
            state.copy(
              gyms = updatedGyms,
              clientBookings = remaining,
              upcomingBooking = remaining.firstOrNull(),
              feedback =
                AppFeedbackMessage(
                  title = "Запись отменена",
                  message = "Место на занятии освобождено",
                  category = FeedbackCategory.WARNING,
                ),
              snackbarMessage = "Запись отменена",
            )
          }
        }
        .onFailure { err ->
          showFeedback(err.message ?: "Не удалось отменить запись", FeedbackCategory.ERROR)
        }
    }
  }

  // -------------------------------------------------------------------------
  // QR Check-In
  // -------------------------------------------------------------------------

  fun checkInWithGymQr(
    qrPayload: String,
    latitude: Double? = null,
    longitude: Double? = null,
  ) {
    viewModelScope.launch {
      repository.checkInWithGymQr(qrPayload, latitude, longitude)
        .onSuccess { res ->
          val gymLabel = res?.let { "Зал #${it.gymId}" } ?: "Titan Fitness · Центр"
          val newVisit =
            VisitRecord(
              id = res?.id?.toString() ?: "vis_${System.currentTimeMillis()}",
              gymName = gymLabel,
              timestampLabel = "Сегодня, сейчас",
              methodLabel = "QR зала",
            )
          _uiState.update { state ->
            state.copy(
              visits = listOf(newVisit) + state.visits,
              user = state.user.copy(totalVisitsCount = state.user.totalVisitsCount + 1),
              lastCheckInMessage = gymLabel,
            )
          }
          if (res != null) {
            runCatching { repository.getMembershipPasses() }
              .onSuccess { updated -> _uiState.update { it.copy(passes = updated) } }
          }
        }
        .onFailure { err ->
          showFeedback(
            message = err.message ?: "Ошибка чекина по QR",
            category = FeedbackCategory.ERROR,
            title = "Чекин не выполнен",
          )
        }
    }
  }

  fun simulateGymQrCheckIn() {
    val payload = _uiState.value.qrToken ?: "ugym://reception/titan_center"
    checkInWithGymQr(payload)
  }

  fun dismissCheckInBanner() {
    _uiState.update { it.copy(lastCheckInMessage = null) }
  }

  // -------------------------------------------------------------------------
  // Workouts (Plans, Library, Sessions, Sets)
  // -------------------------------------------------------------------------

  fun createWorkoutPlan(name: String, level: String = "beginner") {
    val clean = name.trim()
    if (clean.isEmpty()) return
    viewModelScope.launch {
      if (isLiveApiConnected && !currentToken.isNullOrBlank()) {
        repository.createWorkoutPlan(title = clean, level = level)
          .onSuccess { dto ->
            val mapped = dto.toDomain()
            _uiState.update { state ->
              state.copy(
                workoutPlan = mapped,
                workoutPlans = listOf(mapped) + state.workoutPlans,
                feedback = AppFeedbackMessage(message = "План создан: $clean", title = "Дневник", category = FeedbackCategory.SUCCESS),
                snackbarMessage = "План создан: $clean",
              )
            }
          }
          .onFailure { err ->
            showFeedback(err.message ?: "Не удалось создать план", FeedbackCategory.ERROR)
          }
      } else {
        _uiState.update { state ->
          state.copy(
            workoutPlan = state.workoutPlan.copy(planHeader = clean),
            feedback = AppFeedbackMessage(message = "План обновлён: $clean", title = "Дневник", category = FeedbackCategory.SUCCESS),
            snackbarMessage = "План обновлён: $clean",
          )
        }
      }
    }
  }

  fun copyLibraryWorkoutPlan(planId: Int, title: String? = null) {
    viewModelScope.launch {
      repository.copyLibraryPlan(planId, title)
        .onSuccess { dto ->
          val mapped = dto.toDomain()
          _uiState.update { state ->
            state.copy(
              workoutPlan = mapped,
              workoutPlans = listOf(mapped) + state.workoutPlans,
              feedback = AppFeedbackMessage(message = "План скопирован из библиотеки", title = "Дневник", category = FeedbackCategory.SUCCESS),
              snackbarMessage = "План скопирован из библиотеки",
            )
          }
        }
        .onFailure { err ->
          showFeedback(err.message ?: "Ошибка копирования плана", FeedbackCategory.ERROR)
        }
    }
  }

  fun deleteWorkoutPlan(planId: Int) {
    viewModelScope.launch {
      repository.deleteWorkoutPlan(planId)
        .onSuccess {
          _uiState.update { state ->
            val remaining = state.workoutPlans.filterNot { it.backendPlanId == planId }
            state.copy(
              workoutPlans = remaining,
              feedback = AppFeedbackMessage(message = "План архивирован", title = "Дневник", category = FeedbackCategory.WARNING),
              snackbarMessage = "План архивирован",
            )
          }
        }
        .onFailure { err ->
          showFeedback(err.message ?: "Ошибка удаления плана", FeedbackCategory.ERROR)
        }
    }
  }

  fun startLiveWorkout() {
    _uiState.update { it.copy(isLiveWorkoutActive = true, lastWorkoutSummary = null) }
    if (!isLiveApiConnected || currentToken.isNullOrBlank()) return
    val currentPlan = _uiState.value.workoutPlan
    viewModelScope.launch {
      repository.startWorkoutSession(
        planId = currentPlan.backendPlanId,
        title = currentPlan.sessionTitle,
      ).onSuccess { session ->
        _uiState.update { it.copy(activeWorkoutSessionId = session.id) }
      }
    }
  }

  fun pauseLiveWorkout() {
    _uiState.update { it.copy(isLiveWorkoutActive = false) }
  }

  fun toggleExpandedExercise(exerciseId: String) {
    _uiState.update { state ->
      state.copy(
        expandedExerciseId = if (state.expandedExerciseId == exerciseId) "" else exerciseId
      )
    }
  }

  fun logWorkoutSet(exerciseId: String, weightKg: Int, reps: Int) {
    if (weightKg <= 0 || reps <= 0) return
    val targetExercise = _uiState.value.workoutPlan.exercises.find { it.id == exerciseId }
    _uiState.update { state ->
      var newBestOneRm = state.oneRmHistory.lastOrNull()?.valueKg ?: 95
      val updatedExercises =
        state.workoutPlan.exercises.map { ex ->
          if (ex.id != exerciseId) {
            ex
          } else {
            val newSet =
              WorkoutSet(
                number = ex.completedSets.size + 1,
                weightKg = weightKg,
                reps = reps,
              )
            if (ex.id == "ex_bench" && newSet.estimatedOneRm > newBestOneRm) {
              newBestOneRm = newSet.estimatedOneRm
            }
            ex.copy(completedSets = ex.completedSets + newSet)
          }
        }
      val updatedOneRmHistory =
        if (newBestOneRm > (state.oneRmHistory.lastOrNull()?.valueKg ?: 0)) {
          state.oneRmHistory.drop(1).map { it.copy(isLatest = false) } +
            OneRmPoint(valueKg = newBestOneRm, isLatest = true)
        } else {
          state.oneRmHistory
        }
      state.copy(
        workoutPlan = state.workoutPlan.copy(exercises = updatedExercises),
        oneRmHistory = updatedOneRmHistory,
      )
    }

    val sessionId = _uiState.value.activeWorkoutSessionId
    val backendExId = targetExercise?.backendExerciseId
    if (isLiveApiConnected && sessionId != null && backendExId != null) {
      viewModelScope.launch {
        repository.logWorkoutSet(
          sessionId = sessionId,
          exerciseId = backendExId,
          weightKg = weightKg,
          reps = reps,
        ).onFailure { err ->
          showFeedback(err.message ?: "Не удалось сохранить подход", FeedbackCategory.ERROR)
        }
      }
    }
  }

  fun finishLiveWorkout(cancel: Boolean = false, notes: String? = null): Int {
    val tonnage = _uiState.value.sessionTonnageKg
    val sessionId = _uiState.value.activeWorkoutSessionId
    _uiState.update { state ->
      state.copy(
        isLiveWorkoutActive = false,
        activeWorkoutSessionId = null,
        lastWorkoutSummary = "Тоннаж: ${formatNumber(tonnage)} кг",
        feedback =
          AppFeedbackMessage(
            title = "Тренировка завершена",
            message = "Сохранено · тоннаж ${formatNumber(tonnage)} кг",
            category = FeedbackCategory.SUCCESS,
          ),
        snackbarMessage = "Тренировка сохранена (${formatNumber(tonnage)} кг)",
      )
    }
    if (isLiveApiConnected && sessionId != null) {
      viewModelScope.launch {
        repository.completeWorkoutSession(sessionId = sessionId, cancel = cancel, notes = notes)
          .onSuccess {
            runCatching { repository.getOneRmHistory() }
              .onSuccess { points -> _uiState.update { it.copy(oneRmHistory = points) } }
          }
          .onFailure { err ->
            showFeedback(err.message ?: "Ошибка завершения тренировки", FeedbackCategory.ERROR)
          }
      }
    }
    return tonnage
  }

  // -------------------------------------------------------------------------
  // Auth (Login, Register Client, OTP, Reset Password, Logout, Delete)
  // -------------------------------------------------------------------------

  fun signIn(identity: String, password: String, onSuccess: () -> Unit) {
    viewModelScope.launch {
      _uiState.update { it.copy(authErrorMessage = null) }
      repository.login(identity, password)
        .onSuccess { token ->
          currentToken = token
          prefs.setAuthToken(token)
          _uiState.update { it.copy(isAuthenticated = true, authErrorMessage = null) }
          if (isLiveApiConnected) {
            refreshAllClientData()
          }
          onSuccess()
        }
        .onFailure { err ->
          _uiState.update { it.copy(authErrorMessage = err.message ?: "Ошибка входа") }
        }
    }
  }

  fun register(
    fullName: String,
    email: String,
    birthDate: String,
    password: String = "password123",
    phone: String? = null,
    onSuccess: () -> Unit,
  ) {
    val cleanEmail = email.trim()
    val cleanName = fullName.trim().ifEmpty { "Рустам Саидов" }
    viewModelScope.launch {
      _uiState.update { it.copy(authErrorMessage = null) }
      if (!isLiveApiConnected) {
        currentToken = "preview_session_token"
        prefs.setAuthToken(currentToken)
        _uiState.update {
          it.copy(
            isAuthenticated = true,
            authEmailForOtp = cleanEmail,
            user =
              it.user.copy(
                fullName = cleanName,
                firstName = cleanName.substringBefore(" "),
                email = cleanEmail.ifEmpty { it.user.email },
                emailVerified = false,
              ),
          )
        }
        onSuccess()
        return@launch
      }

      repository.registerClient(
        fullName = cleanName,
        email = cleanEmail,
        password = password,
        birthDate = birthDate,
        phone = phone,
        consent = true,
      ).onSuccess { registered ->
        // Request OTP verification email
        repository.sendOtp(registered.email)
        // Obtain Sanctum token immediately so authenticated flows work
        repository.login(registered.email, password)
          .onSuccess { token ->
            currentToken = token
            prefs.setAuthToken(token)
          }
        _uiState.update {
          it.copy(
            isAuthenticated = !currentToken.isNullOrBlank(),
            authEmailForOtp = registered.email,
            otpSecondsLeft = 60,
            user =
              it.user.copy(
                id = registered.id.toString(),
                fullName = registered.name,
                firstName = registered.name.substringBefore(" "),
                email = registered.email,
                phone = registered.phone.orEmpty(),
                emailVerified = registered.isEmailVerified,
              ),
            feedback =
              AppFeedbackMessage(
                title = "Аккаунт создан",
                message = "Код подтверждения отправлен на ${registered.email}",
                category = FeedbackCategory.SUCCESS,
              ),
            snackbarMessage = "Аккаунт создан · код отправлен на ${registered.email}",
          )
        }
        onSuccess()
      }.onFailure { err ->
        _uiState.update { it.copy(authErrorMessage = err.message ?: "Ошибка регистрации") }
      }
    }
  }

  fun verifyOtp(code: String, onSuccess: () -> Unit) {
    val targetEmail = _uiState.value.authEmailForOtp.ifBlank { _uiState.value.user.email }
    viewModelScope.launch {
      _uiState.update { it.copy(authErrorMessage = null) }
      repository.verifyOtp(targetEmail, code)
        .onSuccess { verified ->
          if (verified) {
            _uiState.update {
              it.copy(
                isAuthenticated = !currentToken.isNullOrBlank() || !isLiveApiConnected,
                user = it.user.copy(emailVerified = true),
                feedback =
                  AppFeedbackMessage(
                    title = "Email подтверждён",
                    message = "Ваш аккаунт полностью активирован",
                    category = FeedbackCategory.SUCCESS,
                  ),
                snackbarMessage = "Email подтверждён",
              )
            }
            onSuccess()
          } else {
            _uiState.update { it.copy(authErrorMessage = "Введите 6 цифр кода") }
          }
        }
        .onFailure { err ->
          _uiState.update { it.copy(authErrorMessage = err.message ?: "Неверный код") }
        }
    }
  }

  fun resendOtp(email: String? = null) {
    val targetEmail = email?.takeIf { it.isNotBlank() }
      ?: _uiState.value.authEmailForOtp.ifBlank { _uiState.value.user.email }
    viewModelScope.launch {
      repository.sendOtp(targetEmail)
        .onSuccess { msg ->
          _uiState.update {
            it.copy(
              authEmailForOtp = targetEmail,
              otpSecondsLeft = 60,
              feedback =
                AppFeedbackMessage(
                  title = "Код отправлен",
                  message = msg,
                  category = FeedbackCategory.INFO,
                ),
              snackbarMessage = msg,
            )
          }
        }
        .onFailure { err ->
          _uiState.update { it.copy(authErrorMessage = err.message ?: "Не удалось отправить код") }
        }
    }
  }

  fun resetPassword(
    email: String,
    code: String,
    newPassword: String,
    onSuccess: () -> Unit,
  ) {
    viewModelScope.launch {
      _uiState.update { it.copy(authErrorMessage = null) }
      repository.resetPassword(email, code, newPassword)
        .onSuccess { msg ->
          showFeedback(msg, FeedbackCategory.SUCCESS, title = "Пароль обновлён")
          onSuccess()
        }
        .onFailure { err ->
          _uiState.update { it.copy(authErrorMessage = err.message ?: "Ошибка сброса пароля") }
        }
    }
  }

  fun logout() {
    viewModelScope.launch {
      if (isLiveApiConnected && !currentToken.isNullOrBlank()) {
        currentDeviceToken?.let { repository.unregisterDeviceToken(it) }
        repository.logout()
      }
      currentToken = null
      prefs.setAuthToken(null)
      _uiState.update {
        it.copy(
          isAuthenticated = false,
          feedback =
            AppFeedbackMessage(
              title = "Сессия завершена",
              message = "Вы вышли из аккаунта",
              category = FeedbackCategory.INFO,
            ),
        )
      }
    }
  }

  fun deleteAccount() {
    viewModelScope.launch {
      repository.deleteAccount()
      currentToken = null
      prefs.setAuthToken(null)
      _uiState.update {
        UGymUiState(
          language = it.language,
          isAuthenticated = false,
          feedback =
            AppFeedbackMessage(
              title = "Аккаунт удалён",
              message = "Ваши данные и активная сессия сброшены",
              category = FeedbackCategory.WARNING,
            ),
          snackbarMessage = "Аккаунт удалён",
        )
      }
    }
  }

  fun clearSnackbar() {
    _uiState.update { it.copy(feedback = null, snackbarMessage = null) }
  }
}

fun formatNumber(value: Int): String =
  value.toString().reversed().chunked(3).joinToString(" ").reversed()

fun formatTimerMmSs(seconds: Int): String {
  val m = seconds / 60
  val s = seconds % 60
  return "%02d:%02d".format(m, s)
}

fun formatTimerHhMmSs(seconds: Int): String {
  val h = seconds / 3600
  val m = (seconds % 3600) / 60
  val s = seconds % 60
  return "%02d:%02d:%02d".format(h, m, s)
}
