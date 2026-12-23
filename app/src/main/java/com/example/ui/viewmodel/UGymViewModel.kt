package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import com.example.data.api.ApiConfig
import com.example.data.api.PlanItemInputDto
import com.example.data.api.QuickLogEntryDto
import com.example.data.repository.DefaultUGymRepository
import com.example.data.repository.PreferencesStore
import com.example.data.repository.UGymPreviewData
import com.example.data.repository.defaultExerciseDrawable
import com.example.data.repository.toDomain
import com.example.data.repository.toReceiptRecord
import com.example.data.repository.toSessionDetail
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
import com.example.domain.model.WorkoutCalendarSession
import com.example.domain.model.WorkoutCalendarState
import com.example.domain.model.WorkoutPlan
import com.example.domain.model.WorkoutSessionDetail
import com.example.domain.model.WorkoutSessionExerciseGroup
import com.example.domain.model.WorkoutSet
import com.example.domain.model.formatWeightKg
import kotlin.math.roundToInt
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
  val isDarkTheme: Boolean = true,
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
  val activeWorkoutPlan: WorkoutPlan? = UGymPreviewData.workoutPlan,
  val workoutPlans: List<WorkoutPlan> = UGymPreviewData.workoutPlans,
  val libraryPlans: List<WorkoutPlan> = emptyList(),
  val availableExercises: List<com.example.domain.model.WorkoutExercise> = UGymPreviewData.catalogExercises,
  val workoutCalendar: WorkoutCalendarState = UGymPreviewData.workoutCalendar,
  val selectedSessionDetail: WorkoutSessionDetail? = null,
  val isLoadingSessionDetail: Boolean = false,
  val exerciseLastResults: Map<Int, String> = emptyMap(),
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
  // Live workout & rest timer state
  val liveElapsedSeconds: Int = 34 * 60 + 18,
  val isLiveWorkoutActive: Boolean = false,
  val restTimerSecondsLeft: Int = 90,
  val restTimerTotalSeconds: Int = 90,
  val isRestTimerRunning: Boolean = false,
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

  val sessionCompletedSetsCount: Int
    get() = workoutPlan.exercises.sumOf { it.completedSets.size }

  val sessionTotalTargetSetsCount: Int
    get() = workoutPlan.exercises.sumOf { it.targetSets }
}

class UGymViewModel(application: Application) : AndroidViewModel(application) {
  private val prefs = PreferencesStore(application)
  private var currentToken: String? = null
  private var currentDeviceToken: String? = null
  private var savedAvatarUri: String? = null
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
      savedAvatarUri = prefs.avatarUriFlow.first()
      currentDeviceToken = prefs.deviceTokenFlow.first()
      currentToken = savedToken
      val hasToken = !savedToken.isNullOrBlank()
      _uiState.update {
        it.copy(
          language = lang,
          pushEnabled = push,
          isDarkTheme = dark,
          user =
            if (!savedAvatarUri.isNullOrBlank()) {
              it.user.copy(avatarUrl = savedAvatarUri, avatarRes = null)
            } else {
              it.user
            },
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
          val nextElapsed =
            if (state.isLiveWorkoutActive) state.liveElapsedSeconds + 1 else state.liveElapsedSeconds
          val nextRest =
            when {
              !state.isRestTimerRunning -> state.restTimerSecondsLeft
              state.restTimerSecondsLeft <= 1 -> 0
              else -> state.restTimerSecondsLeft - 1
            }
          val nextRestRunning = state.isRestTimerRunning && nextRest > 0
          state.copy(
            liveElapsedSeconds = nextElapsed,
            restTimerSecondsLeft = nextRest,
            isRestTimerRunning = nextRestRunning,
          )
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
      val exercisesDef = async { repository.getWorkoutExercises().getOrNull() }
      val calendarDef = async { repository.getWorkoutCalendar().getOrNull() }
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
      val exercises = exercisesDef.await()?.map { it.toDomain() }
      val calendar = calendarDef.await()?.toDomain()
      val oneRm = oneRmDef.await()
      val qr = qrDef.await()

      _uiState.update { state ->
        val resolvedUser =
          (profile ?: state.user).let { u ->
            if (!savedAvatarUri.isNullOrBlank() && u.avatarUrl.isNullOrBlank()) {
              u.copy(avatarUrl = savedAvatarUri, avatarRes = null)
            } else {
              u
            }
          }
        val activeFromPlans = clientPlans?.firstOrNull { it.isPrimary }
        state.copy(
          isLoading = false,
          user = resolvedUser,
          passes = passes ?: state.passes,
          pendingRequest = if (isLiveApiConnected) pending else state.pendingRequest,
          clientBookings = bookings ?: state.clientBookings,
          upcomingBooking = bookings?.firstOrNull() ?: if (isLiveApiConnected) null else state.upcomingBooking,
          visits = visits ?: state.visits,
          receipts = receipts ?: state.receipts,
          notifications = notifications ?: state.notifications,
          workoutPlan = activeFromPlans ?: workoutPlan ?: state.workoutPlan,
          activeWorkoutPlan = activeFromPlans,
          expandedExerciseId = (activeFromPlans ?: workoutPlan)?.exercises?.firstOrNull()?.id ?: state.expandedExerciseId,
          workoutPlans = clientPlans ?: state.workoutPlans,
          libraryPlans = libraryPlans ?: state.libraryPlans,
          availableExercises = exercises ?: state.availableExercises,
          workoutCalendar = calendar ?: state.workoutCalendar,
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

  fun refreshQrNow() {
    _uiState.update { state ->
      state.copy(
        qrSecondsLeft = 60,
        qrCycleSeed = state.qrCycleSeed + 1,
      )
    }
    refreshClientQr()
    showFeedback("QR-код обновлён", FeedbackCategory.INFO, title = "QR-чекин")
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

  fun updateProfile(fullName: String, phone: String) {
    val cleanName = fullName.trim()
    val cleanPhone = phone.trim()
    if (cleanName.isEmpty()) return
    _uiState.update { state ->
      state.copy(
        user =
          state.user.copy(
            fullName = cleanName,
            firstName = cleanName.substringBefore(" "),
            phone = cleanPhone.ifEmpty { state.user.phone },
          ),
        feedback =
          AppFeedbackMessage(
            title = "Профиль обновлён",
            message = "Изменения сохранены",
            category = FeedbackCategory.SUCCESS,
          ),
      )
    }
  }

  fun updateProfilePhoto(sourceUri: Uri) {
    viewModelScope.launch {
      val app = getApplication<Application>()
      val savedUri =
        withContext(Dispatchers.IO) {
          runCatching {
            val dir = File(app.filesDir, "avatars").apply { mkdirs() }
            dir.listFiles()?.forEach { it.delete() }
            val outFile = File(dir, "avatar_${System.currentTimeMillis()}.jpg")
            app.contentResolver.openInputStream(sourceUri)?.use { input ->
              outFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return@runCatching null
            Uri.fromFile(outFile).toString()
          }.getOrNull()
        }

      if (savedUri != null) {
        savedAvatarUri = savedUri
        prefs.setAvatarUri(savedUri)
        _uiState.update { state ->
          state.copy(
            user = state.user.copy(avatarUrl = savedUri, avatarRes = null),
            feedback =
              AppFeedbackMessage(
                title = "Фото обновлено",
                message = "Новый аватар сохранён в профиле",
                category = FeedbackCategory.SUCCESS,
              ),
          )
        }
      } else {
        showFeedback("Не удалось загрузить выбранное фото", FeedbackCategory.ERROR)
      }
    }
  }

  fun removeProfilePhoto() {
    viewModelScope.launch {
      val app = getApplication<Application>()
      withContext(Dispatchers.IO) {
        File(app.filesDir, "avatars").listFiles()?.forEach { it.delete() }
      }
      savedAvatarUri = null
      prefs.setAvatarUri(null)
      _uiState.update { state ->
        state.copy(
          user = state.user.copy(avatarUrl = null, avatarRes = null),
          feedback =
            AppFeedbackMessage(
              title = "Фото удалено",
              message = "Отображаются инициалы профиля",
              category = FeedbackCategory.INFO,
            ),
        )
      }
    }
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

  fun createCustomExercise(
    name: String,
    muscleGroup: String = "chest",
    equipment: String = "Своё",
    targetSets: Int = 3,
    targetReps: Int = 10,
    onCreated: (com.example.domain.model.WorkoutExercise) -> Unit = {},
  ) {
    val clean = name.trim()
    if (clean.isEmpty()) return
    viewModelScope.launch {
      if (isLiveApiConnected && !currentToken.isNullOrBlank()) {
        repository.createWorkoutExercise(name = clean, muscleGroup = muscleGroup)
          .onSuccess { dto ->
            val mapped =
              dto.toDomain().copy(
                equipment = equipment,
                targetSets = targetSets,
                defaultReps = targetReps,
                targetSummary = "${targetSets}×${targetReps}",
              )
            _uiState.update { state ->
              state.copy(
                availableExercises = listOf(mapped) + state.availableExercises,
                feedback = AppFeedbackMessage(message = "Упражнение добавлено: $clean", title = "Справочник", category = FeedbackCategory.SUCCESS),
              )
            }
            onCreated(mapped)
          }
          .onFailure { err ->
            showFeedback(err.message ?: "Не удалось создать упражнение", FeedbackCategory.ERROR)
          }
      } else {
        val localEx =
          com.example.domain.model.WorkoutExercise(
            id = "ex_custom_${System.currentTimeMillis()}",
            name = clean,
            targetSummary = "${targetSets}×${targetReps}",
            previousOneRmKg = null,
            targetSets = targetSets,
            defaultWeightKg = 20,
            defaultReps = targetReps,
            completedSets = emptyList(),
            backendExerciseId = (1000 + _uiState.value.availableExercises.size),
            muscleGroup = muscleGroup,
            equipment = equipment,
            isPlatform = false,
            imageRes = defaultExerciseDrawable(muscleGroup),
          )
        _uiState.update { state ->
          state.copy(
            availableExercises = listOf(localEx) + state.availableExercises,
            feedback = AppFeedbackMessage(message = "Упражнение добавлено: $clean", title = "Справочник", category = FeedbackCategory.SUCCESS),
          )
        }
        onCreated(localEx)
      }
    }
  }

  fun addExercisesToActivePlan(exercisesToAdd: List<com.example.domain.model.WorkoutExercise>) {
    if (exercisesToAdd.isEmpty()) return
    val stateSnapshot = _uiState.value
    val current = stateSnapshot.activeWorkoutPlan ?: stateSnapshot.workoutPlan
    val existingIds = current.exercises.map { it.id }.toSet()
    val newOnes = exercisesToAdd.filterNot { it.id in existingIds }
    if (newOnes.isEmpty()) {
      showFeedback("Выбранные упражнения уже в плане", FeedbackCategory.INFO, title = "Дневник")
      return
    }
    val merged = current.exercises + newOnes
    val updatedPlan = current.copy(exercises = merged)

    _uiState.update { state ->
      state.copy(
        workoutPlan = updatedPlan,
        activeWorkoutPlan = updatedPlan,
        workoutPlans = state.workoutPlans.map { if (it.id == updatedPlan.id) updatedPlan else it },
        feedback =
          AppFeedbackMessage(
            title = "Добавлено в план",
            message = "${updatedPlan.planHeader} · +${newOnes.size} упр.",
            category = FeedbackCategory.SUCCESS,
          ),
      )
    }

    val backendId = updatedPlan.backendPlanId
    if (isLiveApiConnected && !currentToken.isNullOrBlank() && backendId != null) {
      val itemsInput =
        merged.mapIndexedNotNull { idx, ex ->
          val exId = ex.backendExerciseId ?: return@mapIndexedNotNull null
          PlanItemInputDto(
            exerciseId = exId,
            sortOrder = idx,
            targetSets = ex.targetSets.coerceIn(1, 20),
            targetReps = ex.defaultReps.coerceIn(1, 200),
            targetWeightGrams = ex.defaultWeightKg * 1000,
            restSeconds = ex.restSeconds,
          )
        }
      updateWorkoutPlanDetails(
        plan = updatedPlan,
        newTitle = updatedPlan.planHeader,
        newScheduleDays = updatedPlan.scheduleDays,
        items = itemsInput,
      )
    }
  }

  fun upsertDiarySet(exerciseId: String, setNumber: Int, weightGrams: Int, reps: Int) {
    if (reps <= 0) return
    val safeGrams = weightGrams.coerceAtLeast(0)
    val safeKg = (safeGrams / 1000.0).roundToInt()
    _uiState.update { state ->
      val current = state.activeWorkoutPlan ?: state.workoutPlan
      val updatedExercises =
        current.exercises.map { ex ->
          if (ex.id != exerciseId) {
            ex
          } else {
            val filtered = ex.completedSets.filterNot { it.number == setNumber }
            val updatedSets =
              (filtered + WorkoutSet(number = setNumber, weightKg = safeKg, reps = reps, weightGrams = safeGrams))
                .sortedBy { it.number }
            ex.copy(
              completedSets = updatedSets,
              todaySets = updatedSets.size,
              todayReps = reps,
              defaultWeightKg = safeKg,
              defaultWeightGrams = safeGrams,
            )
          }
        }
      val updatedActive = current.copy(exercises = updatedExercises)
      state.copy(
        workoutPlan = updatedActive,
        activeWorkoutPlan = updatedActive,
        workoutPlans = state.workoutPlans.map { if (it.id == updatedActive.id) updatedActive else it },
      )
    }
  }

  fun removeDiarySet(exerciseId: String, setNumber: Int) {
    _uiState.update { state ->
      val current = state.activeWorkoutPlan ?: state.workoutPlan
      val updatedExercises =
        current.exercises.map { ex ->
          if (ex.id != exerciseId) {
            ex
          } else {
            val updatedSets = ex.completedSets.filterNot { it.number == setNumber }
            ex.copy(
              completedSets = updatedSets,
              todaySets = updatedSets.size,
            )
          }
        }
      val updatedActive = current.copy(exercises = updatedExercises)
      state.copy(
        workoutPlan = updatedActive,
        activeWorkoutPlan = updatedActive,
        workoutPlans = state.workoutPlans.map { if (it.id == updatedActive.id) updatedActive else it },
      )
    }
  }

  fun toggleExerciseCompletedInDiary(exerciseId: String) {
    _uiState.update { state ->
      val current = state.activeWorkoutPlan ?: state.workoutPlan
      val updatedExercises =
        current.exercises.map { ex ->
          if (ex.id != exerciseId) {
            ex
          } else {
            val target = ex.targetSets.coerceAtLeast(1)
            val alreadyDone = ex.completedSets.size >= target
            val nextSets =
              if (alreadyDone) {
                emptyList()
              } else {
                (1..target).map { num ->
                  ex.completedSets.firstOrNull { it.number == num }
                    ?: WorkoutSet(
                      number = num,
                      weightKg = ex.defaultWeightKg,
                      reps = ex.defaultReps.coerceAtLeast(1),
                      weightGrams = ex.defaultWeightGrams,
                    )
                }
              }
            ex.copy(
              completedSets = nextSets,
              todaySets = nextSets.size,
            )
          }
        }
      val updatedActive = current.copy(exercises = updatedExercises)
      state.copy(
        workoutPlan = updatedActive,
        activeWorkoutPlan = updatedActive,
        workoutPlans = state.workoutPlans.map { if (it.id == updatedActive.id) updatedActive else it },
      )
    }
  }

  fun addExtraSetToExercise(exerciseId: String) {
    _uiState.update { state ->
      val current = state.activeWorkoutPlan ?: state.workoutPlan
      val updatedExercises =
        current.exercises.map { ex ->
          if (ex.id == exerciseId) ex.copy(targetSets = (ex.targetSets + 1).coerceAtMost(20)) else ex
        }
      val updatedPlan = current.copy(exercises = updatedExercises)
      state.copy(
        workoutPlan = updatedPlan,
        activeWorkoutPlan = if (state.activeWorkoutPlan?.id == updatedPlan.id) updatedPlan else state.activeWorkoutPlan,
        workoutPlans = state.workoutPlans.map { if (it.id == updatedPlan.id) updatedPlan else it },
      )
    }
  }

  fun removeExtraSetFromExercise(exerciseId: String) {
    _uiState.update { state ->
      val current = state.activeWorkoutPlan ?: state.workoutPlan
      val updatedExercises =
        current.exercises.map { ex ->
          if (ex.id != exerciseId || ex.targetSets <= 1) {
            ex
          } else {
            val nextTarget = (ex.targetSets - 1).coerceAtLeast(1)
            val trimmedSets = ex.completedSets.filter { it.number <= nextTarget }
            ex.copy(
              targetSets = nextTarget,
              completedSets = trimmedSets,
              todaySets = trimmedSets.size,
            )
          }
        }
      val updatedPlan = current.copy(exercises = updatedExercises)
      state.copy(
        workoutPlan = updatedPlan,
        activeWorkoutPlan = if (state.activeWorkoutPlan?.id == updatedPlan.id) updatedPlan else state.activeWorkoutPlan,
        workoutPlans = state.workoutPlans.map { if (it.id == updatedPlan.id) updatedPlan else it },
      )
    }
  }

  fun loadWorkoutSessionDetail(session: WorkoutCalendarSession) {
    if (!isLiveApiConnected || currentToken.isNullOrBlank()) {
      _uiState.update { state ->
        state.copy(
          isLoadingSessionDetail = false,
          selectedSessionDetail =
            WorkoutSessionDetail(
              id = session.id,
              title = session.title,
              dateLabel = session.date,
              notes = null,
              totalSets = session.setsCount,
              totalVolumeKg = session.volumeKg,
              exercises = emptyList(),
            ),
        )
      }
      return
    }
    _uiState.update { it.copy(isLoadingSessionDetail = true) }
    viewModelScope.launch {
      repository.getWorkoutSessionDetail(session.id)
        .onSuccess { dto ->
          _uiState.update {
            it.copy(
              isLoadingSessionDetail = false,
              selectedSessionDetail = dto.toSessionDetail(),
            )
          }
        }
        .onFailure { err ->
          _uiState.update { it.copy(isLoadingSessionDetail = false) }
          showFeedback(err.message ?: "Не удалось загрузить детали тренировки", FeedbackCategory.ERROR)
        }
    }
  }

  fun clearSelectedSessionDetail() {
    _uiState.update { it.copy(selectedSessionDetail = null, isLoadingSessionDetail = false) }
  }

  fun loadLastResultsForActivePlan() {
    if (!isLiveApiConnected || currentToken.isNullOrBlank()) return
    val plan = _uiState.value.activeWorkoutPlan ?: return
    val exerciseIds = plan.exercises.mapNotNull { it.backendExerciseId }.distinct()
    if (exerciseIds.isEmpty()) return
    viewModelScope.launch {
      val results = mutableMapOf<Int, String>()
      val deferreds =
        exerciseIds.map { exId ->
          async {
            val progress = repository.getExerciseProgress(exId).getOrNull() ?: return@async null
            val latestEntry = progress.entries.firstOrNull() ?: return@async null
            val bestSet =
              latestEntry.sets.maxByOrNull { it.weightGrams * 1000L + it.reps }
                ?: return@async null
            val label =
              if (bestSet.weightGrams > 0) {
                "${formatWeightKg(bestSet.weightGrams)} кг × ${bestSet.reps}"
              } else {
                "${bestSet.reps} повт."
              }
            exId to label
          }
        }
      deferreds.forEach { d ->
        d.await()?.let { (id, label) -> results[id] = label }
      }
      if (results.isNotEmpty()) {
        _uiState.update { state ->
          state.copy(exerciseLastResults = state.exerciseLastResults + results)
        }
      }
    }
  }

  fun toggleRestTimer() {
    _uiState.update { state ->
      if (state.isRestTimerRunning) {
        state.copy(isRestTimerRunning = false)
      } else {
        val nextSec = if (state.restTimerSecondsLeft <= 0) state.restTimerTotalSeconds else state.restTimerSecondsLeft
        state.copy(restTimerSecondsLeft = nextSec, isRestTimerRunning = true)
      }
    }
  }

  fun adjustRestTimer(deltaSeconds: Int) {
    _uiState.update { state ->
      val next = (state.restTimerSecondsLeft + deltaSeconds).coerceIn(15, 600)
      val nextTotal = maxOf(state.restTimerTotalSeconds, next)
      state.copy(restTimerSecondsLeft = next, restTimerTotalSeconds = nextTotal)
    }
  }

  fun resetRestTimer(seconds: Int = 90, autoStart: Boolean = true) {
    val clamped = seconds.coerceIn(15, 600)
    _uiState.update {
      it.copy(
        restTimerSecondsLeft = clamped,
        restTimerTotalSeconds = clamped,
        isRestTimerRunning = autoStart,
      )
    }
  }

  fun createWorkoutPlan(
    name: String,
    scheduleDays: List<String> = listOf("Пн", "Ср", "Пт"),
    items: List<PlanItemInputDto> = emptyList(),
    level: String = "beginner",
  ) {
    val clean = name.trim()
    if (clean.isEmpty()) return
    viewModelScope.launch {
      if (isLiveApiConnected && !currentToken.isNullOrBlank()) {
        repository.createWorkoutPlan(
          title = clean,
          level = level,
          items = items,
          scheduleDays = scheduleDays,
          isPrimary = false,
        ).onSuccess { dto ->
          val mapped = dto.toDomain()
          _uiState.update { state ->
            val updatedList = listOf(mapped) + state.workoutPlans
            state.copy(
              workoutPlans = updatedList,
              feedback = AppFeedbackMessage(message = "План создан: $clean", title = "Дневник", category = FeedbackCategory.SUCCESS),
              snackbarMessage = "План создан: $clean",
            )
          }
        }.onFailure { err ->
          showFeedback(err.message ?: "Не удалось создать план", FeedbackCategory.ERROR)
        }
      } else {
        _uiState.update { state ->
          state.copy(
            workoutPlan = state.workoutPlan.copy(planHeader = clean, scheduleDays = scheduleDays),
            feedback = AppFeedbackMessage(message = "План обновлён: $clean", title = "Дневник", category = FeedbackCategory.SUCCESS),
            snackbarMessage = "План обновлён: $clean",
          )
        }
      }
    }
  }

  fun updateWorkoutPlanDetails(
    plan: WorkoutPlan,
    newTitle: String,
    newScheduleDays: List<String>,
    items: List<PlanItemInputDto>? = null,
  ) {
    val clean = newTitle.trim()
    if (clean.isEmpty()) return
    val backendId = plan.backendPlanId
    viewModelScope.launch {
      if (isLiveApiConnected && !currentToken.isNullOrBlank() && backendId != null) {
        val itemsInput =
          items
            ?: plan.exercises.mapIndexedNotNull { idx, ex ->
              val exId = ex.backendExerciseId ?: return@mapIndexedNotNull null
              PlanItemInputDto(
                exerciseId = exId,
                sortOrder = idx,
                targetSets = ex.targetSets.coerceIn(1, 20),
                targetReps = ex.defaultReps.coerceIn(1, 200),
                targetWeightGrams = ex.defaultWeightKg * 1000,
              )
            }
        repository.updateWorkoutPlan(
          planId = backendId,
          title = clean,
          level = plan.level,
          description = plan.description,
          items = itemsInput,
          scheduleDays = newScheduleDays,
          isPrimary = plan.isPrimary,
        ).onSuccess { dto ->
          val mapped = dto.toDomain()
          _uiState.update { state ->
            state.copy(
              workoutPlan = if (state.workoutPlan.id == plan.id) mapped else state.workoutPlan,
              activeWorkoutPlan = if (state.activeWorkoutPlan?.id == plan.id) mapped else state.activeWorkoutPlan,
              workoutPlans = state.workoutPlans.map { if (it.id == plan.id) mapped else it },
              feedback = AppFeedbackMessage(message = "План обновлён", title = "Дневник", category = FeedbackCategory.SUCCESS),
            )
          }
        }.onFailure { err ->
          showFeedback(err.message ?: "Не удалось обновить план", FeedbackCategory.ERROR)
        }
      } else {
        _uiState.update { state ->
          val updated = plan.copy(planHeader = clean, sessionTitle = clean, scheduleDays = newScheduleDays)
          state.copy(
            workoutPlan = if (state.workoutPlan.id == plan.id) updated else state.workoutPlan,
            activeWorkoutPlan = if (state.activeWorkoutPlan?.id == plan.id) updated else state.activeWorkoutPlan,
            workoutPlans = state.workoutPlans.map { if (it.id == plan.id) updated else it },
            feedback = AppFeedbackMessage(message = "План обновлён", title = "Дневник", category = FeedbackCategory.SUCCESS),
          )
        }
      }
    }
  }

  fun activateWorkoutPlan(plan: WorkoutPlan) {
    val backendId = plan.backendPlanId
    viewModelScope.launch {
      if (isLiveApiConnected && !currentToken.isNullOrBlank() && backendId != null) {
        repository.activateWorkoutPlan(backendId)
          .onSuccess { dto ->
            val activated = dto.toDomain()
            _uiState.update { state ->
              val updatedList =
                state.workoutPlans.map { p ->
                  if (p.backendPlanId == backendId) activated else p.copy(isPrimary = false)
                }
              state.copy(
                workoutPlan = activated,
                activeWorkoutPlan = activated,
                workoutPlans = updatedList,
                feedback = AppFeedbackMessage(message = "Активный план: ${activated.planHeader}", title = "Дневник", category = FeedbackCategory.INFO),
              )
            }
          }
          .onFailure { err ->
            showFeedback(err.message ?: "Не удалось переключить план", FeedbackCategory.ERROR)
          }
      } else {
        _uiState.update { state ->
          val activated = plan.copy(isPrimary = true)
          val updatedList = state.workoutPlans.map { it.copy(isPrimary = it.id == plan.id) }
          state.copy(
            workoutPlan = activated,
            activeWorkoutPlan = activated,
            workoutPlans = updatedList,
          )
        }
      }
    }
  }

  fun deactivateWorkoutPlan(plan: WorkoutPlan) {
    val backendId = plan.backendPlanId
    viewModelScope.launch {
      if (isLiveApiConnected && !currentToken.isNullOrBlank() && backendId != null) {
        repository.deactivateWorkoutPlan(backendId)
          .onSuccess { dto ->
            val updated = dto.toDomain()
            _uiState.update { state ->
              state.copy(
                activeWorkoutPlan = null,
                workoutPlans = state.workoutPlans.map { if (it.backendPlanId == backendId) updated else it },
                feedback = AppFeedbackMessage(message = "План снят с активных", title = "Дневник", category = FeedbackCategory.INFO),
              )
            }
          }
          .onFailure { err ->
            showFeedback(err.message ?: "Не удалось снять активный план", FeedbackCategory.ERROR)
          }
      } else {
        _uiState.update { state ->
          state.copy(
            activeWorkoutPlan = null,
            workoutPlans = state.workoutPlans.map { it.copy(isPrimary = false) },
          )
        }
      }
    }
  }

  fun adjustDiarySets(exerciseId: String, delta: Int) {
    _uiState.update { state ->
      val current = state.activeWorkoutPlan ?: return@update state
      val updatedExercises =
        current.exercises.map { ex ->
          if (ex.id == exerciseId) {
            ex.copy(todaySets = (ex.todaySets + delta).coerceIn(0, 20))
          } else {
            ex
          }
        }
      val updatedActive = current.copy(exercises = updatedExercises)
      state.copy(
        workoutPlan = updatedActive,
        activeWorkoutPlan = updatedActive,
        workoutPlans = state.workoutPlans.map { if (it.id == updatedActive.id) updatedActive else it },
      )
    }
  }

  fun adjustDiaryReps(exerciseId: String, delta: Int) {
    _uiState.update { state ->
      val current = state.activeWorkoutPlan ?: return@update state
      val updatedExercises =
        current.exercises.map { ex ->
          if (ex.id == exerciseId) {
            ex.copy(todayReps = (ex.todayReps + delta).coerceIn(1, 200))
          } else {
            ex
          }
        }
      val updatedActive = current.copy(exercises = updatedExercises)
      state.copy(
        workoutPlan = updatedActive,
        activeWorkoutPlan = updatedActive,
        workoutPlans = state.workoutPlans.map { if (it.id == updatedActive.id) updatedActive else it },
      )
    }
  }

  fun saveDiaryTodayWorkout(notes: String? = null) {
    val activePlan = _uiState.value.activeWorkoutPlan
    if (activePlan == null) {
      showFeedback("Сначала выберите активный план", FeedbackCategory.WARNING, title = "Дневник")
      return
    }
    val loggedExercises = activePlan.exercises.filter { it.completedSets.isNotEmpty() || it.todaySets > 0 }
    if (loggedExercises.isEmpty()) {
      showFeedback("Отметьте хотя бы один подход", FeedbackCategory.WARNING, title = "Дневник")
      return
    }
    val totalSets = loggedExercises.sumOf { it.completedSets.size.coerceAtLeast(it.todaySets) }
    val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }

    viewModelScope.launch {
      if (isLiveApiConnected && !currentToken.isNullOrBlank()) {
        val entries =
          loggedExercises.mapNotNull { ex ->
            val exId = ex.backendExerciseId ?: return@mapNotNull null
            val lastLogged = ex.completedSets.lastOrNull()
            val setsCount = ex.completedSets.size.coerceAtLeast(ex.todaySets)
            val repsCount = lastLogged?.reps ?: ex.todayReps.coerceAtLeast(1)
            val weightGrams = lastLogged?.weightGrams ?: ex.defaultWeightGrams
            QuickLogEntryDto(
              exerciseId = exId,
              sets = setsCount,
              reps = repsCount,
              weightGrams = weightGrams,
            )
          }
        if (entries.isEmpty()) {
          showFeedback("В плане нет упражнений с ID бэкенда", FeedbackCategory.WARNING)
          return@launch
        }
        repository.quickLogWorkoutSession(
          planId = activePlan.backendPlanId,
          title = activePlan.planHeader,
          notes = cleanNotes,
          entries = entries,
        ).onSuccess {
          val resetPlan = activePlan.copy(
            exercises = activePlan.exercises.map { it.copy(completedSets = emptyList(), todaySets = 0) },
          )
          val updatedCalendar = repository.getWorkoutCalendar().getOrNull()?.toDomain()
          _uiState.update { state ->
            state.copy(
              workoutPlan = resetPlan,
              activeWorkoutPlan = resetPlan,
              workoutPlans = state.workoutPlans.map { if (it.id == resetPlan.id) resetPlan else it },
              workoutCalendar = updatedCalendar ?: state.workoutCalendar,
              feedback =
                AppFeedbackMessage(
                  title = "Тренировка сохранена",
                  message = "${activePlan.planHeader} · $totalSets подх. записано в дневник",
                  category = FeedbackCategory.SUCCESS,
                ),
            )
          }
          loadLastResultsForActivePlan()
        }.onFailure { err ->
          showFeedback(err.message ?: "Не удалось сохранить тренировку", FeedbackCategory.ERROR)
        }
      } else {
        val resetPlan = activePlan.copy(
          exercises = activePlan.exercises.map { it.copy(completedSets = emptyList(), todaySets = 0) },
        )
        _uiState.update { state ->
          state.copy(
            workoutPlan = resetPlan,
            activeWorkoutPlan = resetPlan,
            workoutCalendar = state.workoutCalendar.copy(
              completedDaysCount = state.workoutCalendar.completedDaysCount + 1,
            ),
            feedback =
              AppFeedbackMessage(
                title = "Тренировка сохранена",
                message = "${activePlan.planHeader} · $totalSets подх.",
                category = FeedbackCategory.SUCCESS,
              ),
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

  fun refreshWorkoutCalendar(
    month: String? = null,
    fromDate: String? = null,
    toDate: String? = null,
  ) {
    if (!isLiveApiConnected || currentToken.isNullOrBlank()) return
    viewModelScope.launch {
      repository.getWorkoutCalendar(month = month, fromDate = fromDate, toDate = toDate)
        .onSuccess { dto ->
          _uiState.update { it.copy(workoutCalendar = dto.toDomain()) }
        }
        .onFailure { err ->
          showFeedback(err.message ?: "Не удалось загрузить календарь", FeedbackCategory.ERROR)
        }
    }
  }

  fun deleteWorkoutPlan(planId: Int) {
    viewModelScope.launch {
      repository.deleteWorkoutPlan(planId)
        .onSuccess {
          _uiState.update { state ->
            val remaining = state.workoutPlans.filterNot { it.backendPlanId == planId }
            val nextActive =
              if (state.activeWorkoutPlan?.backendPlanId == planId) {
                null
              } else {
                state.activeWorkoutPlan
              }
            state.copy(
              activeWorkoutPlan = nextActive,
              workoutPlans = remaining,
              feedback = AppFeedbackMessage(message = "План удалён", title = "Дневник", category = FeedbackCategory.WARNING),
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
        activeWorkoutPlan =
          if (state.activeWorkoutPlan?.id == state.workoutPlan.id) {
            state.workoutPlan.copy(exercises = updatedExercises)
          } else {
            state.activeWorkoutPlan
          },
        workoutPlans =
          state.workoutPlans.map {
            if (it.id == state.workoutPlan.id) state.workoutPlan.copy(exercises = updatedExercises) else it
          },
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
