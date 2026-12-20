package com.example.data.repository

import com.example.data.api.ApiConfig
import com.example.data.api.AuthUserDto
import com.example.data.api.CheckInByQrRequestDto
import com.example.data.api.CheckInResultDto
import com.example.data.api.ClassBookingDto
import com.example.data.api.ClassSessionDto
import com.example.data.api.ClientMembershipDto
import com.example.data.api.ClientQrPayloadDto
import com.example.data.api.CompleteWorkoutSessionRequestDto
import com.example.data.api.CopyLibraryPlanRequestDto
import com.example.data.api.CreateMembershipRequestDto
import com.example.data.api.ExerciseDto
import com.example.data.api.ExerciseProgressDto
import com.example.data.api.HealthStatusDto
import com.example.data.api.LogWorkoutSetRequestDto
import com.example.data.api.LoginRequestDto
import com.example.data.api.MembershipRequestDto
import com.example.data.api.PlanItemInputDto
import com.example.data.api.PublicGymReviewDto
import com.example.data.api.QuickLogEntryDto
import com.example.data.api.QuickLogWorkoutRequestDto
import com.example.data.api.RegisterClientRequestDto
import com.example.data.api.RegisterDeviceTokenRequestDto
import com.example.data.api.RegisterUserRequestDto
import com.example.data.api.RegisteredClientDto
import com.example.data.api.ResetPasswordRequestDto
import com.example.data.api.SaveClientPlanRequestDto
import com.example.data.api.SaveExerciseRequestDto
import com.example.data.api.SendOtpRequestDto
import com.example.data.api.StartWorkoutSessionRequestDto
import com.example.data.api.UGymApiService
import com.example.data.api.UnregisterDeviceTokenRequestDto
import com.example.data.api.UpdateExerciseRequestDto
import com.example.data.api.UpsertGymReviewRequestDto
import com.example.data.api.VerifyEmailRequestDto
import com.example.data.api.WorkoutCalendarDto
import com.example.data.api.WorkoutPlanDto
import com.example.data.api.WorkoutSessionDto
import com.example.domain.model.AppNotification
import com.example.domain.model.GroupClassBooking
import com.example.domain.model.Gym
import com.example.domain.model.GymReview
import com.example.domain.model.GymScheduleItem
import com.example.domain.model.MembershipPass
import com.example.domain.model.MembershipRequest
import com.example.domain.model.OneRmPoint
import com.example.domain.model.ReceiptRecord
import com.example.domain.model.UserProfile
import com.example.domain.model.VisitRecord
import com.example.domain.model.WorkoutPlan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Repository contract covering every public, auth, health, and client endpoint
 * exposed by the GymTrack backend.
 */
interface UGymRepository {
  val isLiveApiConnected: Boolean

  // Health
  suspend fun checkHealth(): Result<HealthStatusDto>

  // Auth & Identity
  suspend fun registerUser(email: String?, phone: String?, password: String): Result<Int>
  suspend fun login(identity: String, password: String): Result<String>
  suspend fun registerClient(
    fullName: String,
    email: String,
    password: String,
    birthDate: String,
    phone: String? = null,
    consent: Boolean = true,
  ): Result<RegisteredClientDto>
  suspend fun sendOtp(email: String): Result<String>
  suspend fun verifyOtp(email: String, code: String): Result<Boolean>
  suspend fun resetPassword(email: String, code: String, newPassword: String): Result<String>
  suspend fun logout(): Result<Unit>
  suspend fun getAuthUser(): Result<AuthUserDto>
  suspend fun getProfile(): UserProfile
  suspend fun deleteAccount(): Result<Unit>

  // Public Catalog & Reviews
  suspend fun getGyms(
    query: String? = null,
    district: String? = null,
    amenities: List<String>? = null,
    priceMin: Int? = null,
    priceMax: Int? = null,
    currency: String? = null,
    page: Int? = null,
    perPage: Int? = null,
    lat: Double? = null,
    lng: Double? = null,
    radiusKm: Double? = null,
    swLat: Double? = null,
    swLng: Double? = null,
    neLat: Double? = null,
    neLng: Double? = null,
  ): List<Gym>
  suspend fun getGymDetail(publicId: String, existing: Gym? = null): Result<Gym>
  suspend fun getPublicGymSchedule(
    publicId: String,
    fromDate: String? = null,
    toDate: String? = null,
  ): Result<List<GymScheduleItem>>
  suspend fun getPublicGymReviews(
    publicId: String,
    page: Int? = null,
    perPage: Int? = null,
  ): Result<List<GymReview>>
  suspend fun upsertGymReview(publicId: String, rating: Int, comment: String?): Result<PublicGymReviewDto>

  // Memberships, Requests & Purchases
  suspend fun getMembershipPasses(status: String? = null, companyId: Int? = null): List<MembershipPass>
  suspend fun getRawMemberships(status: String? = null, companyId: Int? = null): Result<List<ClientMembershipDto>>
  suspend fun getPendingRequest(): MembershipRequest?
  suspend fun getMembershipRequests(): Result<List<MembershipRequestDto>>
  suspend fun submitMembershipRequest(
    gymId: String,
    tariffId: String,
    idempotencyKey: String = UUID.randomUUID().toString(),
  ): Result<MembershipRequestDto?>
  suspend fun getReceipts(
    page: Int? = null,
    perPage: Int? = null,
    companyId: Int? = null,
    status: String? = null,
  ): List<ReceiptRecord>

  // Schedule & Bookings
  suspend fun getClientGymSchedule(
    gymIdOrPublicId: String,
    fromDate: String,
    toDate: String,
  ): Result<List<ClassSessionDto>>
  suspend fun bookGroupClass(
    classIdOrPublicId: String,
    idempotencyKey: String = UUID.randomUUID().toString(),
  ): Result<ClassBookingDto?>
  suspend fun cancelGroupClassBooking(bookingId: Int): Result<ClassBookingDto>
  suspend fun getClientBookings(
    page: Int? = null,
    perPage: Int? = null,
    companyId: Int? = null,
    status: String? = null,
  ): Result<List<ClassBookingDto>>
  suspend fun getUpcomingBooking(): GroupClassBooking?

  // Visits & Dynamic QR
  suspend fun getClientQr(): Result<ClientQrPayloadDto>
  suspend fun checkInWithGymQr(
    payload: String,
    latitude: Double? = null,
    longitude: Double? = null,
    idempotencyKey: String = UUID.randomUUID().toString(),
  ): Result<CheckInResultDto?>
  suspend fun getVisits(
    page: Int? = null,
    perPage: Int? = null,
    companyId: Int? = null,
    status: String? = null,
  ): List<VisitRecord>

  // Push Device Tokens
  suspend fun registerDeviceToken(token: String, platform: String = "android"): Result<Boolean>
  suspend fun unregisterDeviceToken(token: String): Result<Boolean>

  // Workouts: Exercises & Progress
  suspend fun getWorkoutExercises(muscleGroup: String? = null, query: String? = null): Result<List<ExerciseDto>>
  suspend fun createWorkoutExercise(name: String, muscleGroup: String, description: String? = null): Result<ExerciseDto>
  suspend fun updateWorkoutExercise(
    exerciseId: Int,
    name: String,
    muscleGroup: String,
    description: String? = null,
    isActive: Boolean? = null,
  ): Result<ExerciseDto>
  suspend fun getExerciseProgress(exerciseId: Int): Result<ExerciseProgressDto>

  // Workouts: Library
  suspend fun getWorkoutLibrary(level: String? = null, query: String? = null): Result<List<WorkoutPlanDto>>
  suspend fun getWorkoutLibraryPlan(planId: Int): Result<WorkoutPlanDto>
  suspend fun copyLibraryPlan(planId: Int, title: String? = null): Result<WorkoutPlanDto>

  // Workouts: Client Plans
  suspend fun getWorkoutPlans(): Result<List<WorkoutPlanDto>>
  suspend fun createWorkoutPlan(
    title: String,
    level: String = "beginner",
    description: String? = null,
    items: List<PlanItemInputDto> = emptyList(),
    scheduleDays: List<String>? = null,
    isPrimary: Boolean? = null,
  ): Result<WorkoutPlanDto>
  suspend fun getWorkoutPlanDetail(planId: Int): Result<WorkoutPlanDto>
  suspend fun updateWorkoutPlan(
    planId: Int,
    title: String,
    level: String = "beginner",
    description: String? = null,
    items: List<PlanItemInputDto> = emptyList(),
    scheduleDays: List<String>? = null,
    isPrimary: Boolean? = null,
  ): Result<WorkoutPlanDto>
  suspend fun deleteWorkoutPlan(planId: Int): Result<Unit>
  suspend fun activateWorkoutPlan(planId: Int): Result<WorkoutPlanDto>
  suspend fun deactivateWorkoutPlan(planId: Int): Result<WorkoutPlanDto>
  suspend fun getWorkoutCalendar(
    month: String? = null,
    fromDate: String? = null,
    toDate: String? = null,
  ): Result<WorkoutCalendarDto>

  // Workouts: Sessions & Sets
  suspend fun getWorkoutSessions(status: String? = null): Result<List<WorkoutSessionDto>>
  suspend fun startWorkoutSession(
    planId: Int? = null,
    title: String? = null,
    idempotencyKey: String = UUID.randomUUID().toString(),
  ): Result<WorkoutSessionDto>
  suspend fun quickLogWorkoutSession(
    planId: Int?,
    title: String?,
    entries: List<QuickLogEntryDto>,
    notes: String? = null,
    idempotencyKey: String = UUID.randomUUID().toString(),
  ): Result<WorkoutSessionDto>
  suspend fun getWorkoutSessionDetail(sessionId: Int): Result<WorkoutSessionDto>
  suspend fun logWorkoutSet(
    sessionId: Int,
    exerciseId: Int,
    weightKg: Int,
    reps: Int,
    idempotencyKey: String = UUID.randomUUID().toString(),
  ): Result<WorkoutSessionDto>
  suspend fun completeWorkoutSession(
    sessionId: Int,
    cancel: Boolean = false,
    notes: String? = null,
  ): Result<WorkoutSessionDto>

  // Convenience UI loaders
  suspend fun getWorkoutPlan(): WorkoutPlan
  suspend fun getOneRmHistory(): List<OneRmPoint>
  suspend fun getNotifications(): List<AppNotification>
}

class DefaultUGymRepository(
  tokenProvider: () -> String?,
  languageProvider: () -> String = { "ru" },
  baseUrl: String = ApiConfig.BASE_URL,
) : UGymRepository {
  private val api: UGymApiService? =
    ApiConfig.createApiService(
      tokenProvider = tokenProvider,
      languageProvider = languageProvider,
      baseUrl = baseUrl,
    )

  override val isLiveApiConnected: Boolean
    get() = api != null

  private suspend fun <T> apiCall(block: suspend (UGymApiService) -> T): Result<T> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext Result.failure(
        IllegalStateException("API base URL is not configured"),
      )
      try {
        Result.success(block(remote))
      } catch (t: Throwable) {
        Result.failure(ApiConfig.parseApiError(t))
      }
    }

  // -------------------------------------------------------------------------
  // Health
  // -------------------------------------------------------------------------

  override suspend fun checkHealth(): Result<HealthStatusDto> =
    apiCall { it.health() }

  // -------------------------------------------------------------------------
  // Auth & Identity
  // -------------------------------------------------------------------------

  override suspend fun registerUser(
    email: String?,
    phone: String?,
    password: String,
  ): Result<Int> =
    apiCall {
      it.registerUser(
        RegisterUserRequestDto(
          email = email?.trim()?.takeIf { s -> s.isNotEmpty() },
          phone = phone?.trim()?.takeIf { s -> s.isNotEmpty() },
          password = password,
        ),
      ).data.id
    }

  override suspend fun login(identity: String, password: String): Result<String> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext Result.success("preview_session_token")
      try {
        val trimmed = identity.trim()
        val isEmail = trimmed.contains("@")
        val body = LoginRequestDto(
          email = if (isEmail) trimmed else null,
          phone = if (!isEmail) trimmed else null,
          password = password,
          device = "android",
        )
        Result.success(remote.login(body).data.token)
      } catch (t: Throwable) {
        Result.failure(ApiConfig.parseApiError(t))
      }
    }

  override suspend fun registerClient(
    fullName: String,
    email: String,
    password: String,
    birthDate: String,
    phone: String?,
    consent: Boolean,
  ): Result<RegisteredClientDto> =
    apiCall {
      it.registerClient(
        RegisterClientRequestDto(
          email = email.trim(),
          phone = phone?.trim()?.takeIf { s -> s.isNotEmpty() },
          name = fullName.trim(),
          password = password,
          birthDate = birthDate.trim(),
          consent = consent,
        ),
      ).data
    }

  override suspend fun sendOtp(email: String): Result<String> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext Result.success("Код отправлен (preview)")
      try {
        val res = remote.sendOtp(SendOtpRequestDto(email.trim()))
        Result.success(res.data?.message ?: res.message ?: "Код отправлен")
      } catch (t: Throwable) {
        Result.failure(ApiConfig.parseApiError(t))
      }
    }

  override suspend fun verifyOtp(email: String, code: String): Result<Boolean> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext Result.success(code.length == 6)
      try {
        remote.verifyEmail(VerifyEmailRequestDto(email = email.trim(), code = code.trim()))
        Result.success(true)
      } catch (t: Throwable) {
        Result.failure(ApiConfig.parseApiError(t))
      }
    }

  override suspend fun resetPassword(
    email: String,
    code: String,
    newPassword: String,
  ): Result<String> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext Result.success("Пароль изменён (preview)")
      try {
        val res = remote.resetPassword(
          ResetPasswordRequestDto(
            email = email.trim(),
            code = code.trim(),
            password = newPassword,
          ),
        )
        Result.success(res.data?.message ?: res.message ?: "Пароль изменён")
      } catch (t: Throwable) {
        Result.failure(ApiConfig.parseApiError(t))
      }
    }

  override suspend fun logout(): Result<Unit> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext Result.success(Unit)
      try {
        remote.logout()
        Result.success(Unit)
      } catch (t: Throwable) {
        Result.failure(ApiConfig.parseApiError(t))
      }
    }

  override suspend fun getAuthUser(): Result<AuthUserDto> =
    apiCall { it.getAuthUser() }

  override suspend fun getProfile(): UserProfile =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext UGymPreviewData.userProfile
      val profile = remote.getClientProfile().data
      val membershipsCount = runCatching {
        remote.getClientMemberships(status = "active").data.size
      }.getOrDefault(0)
      val visitsCount = runCatching {
        remote.getClientVisits(page = 1, perPage = 1).meta.total
      }.getOrDefault(0)
      val receiptsCount = runCatching {
        remote.getClientPurchases(page = 1, perPage = 1).meta.total
      }.getOrDefault(0)
      profile.toDomain(
        activeMembershipsCount = membershipsCount,
        totalVisitsCount = visitsCount,
        totalReceiptsCount = receiptsCount,
      )
    }

  override suspend fun deleteAccount(): Result<Unit> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext Result.success(Unit)
      try {
        remote.deleteClientAccount()
        Result.success(Unit)
      } catch (t: Throwable) {
        Result.failure(ApiConfig.parseApiError(t))
      }
    }

  // -------------------------------------------------------------------------
  // Public Catalog & Reviews
  // -------------------------------------------------------------------------

  override suspend fun getGyms(
    query: String?,
    district: String?,
    amenities: List<String>?,
    priceMin: Int?,
    priceMax: Int?,
    currency: String?,
    page: Int?,
    perPage: Int?,
    lat: Double?,
    lng: Double?,
    radiusKm: Double?,
    swLat: Double?,
    swLng: Double?,
    neLat: Double?,
    neLng: Double?,
  ): List<Gym> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext UGymPreviewData.gyms
      val list = remote.getPublicGyms(
        q = query?.takeIf { it.isNotBlank() },
        district = district?.takeIf { it.isNotBlank() },
        amenities = amenities?.takeIf { it.isNotEmpty() },
        priceMin = priceMin,
        priceMax = priceMax,
        currency = currency,
        page = page,
        perPage = perPage ?: 50,
        lat = lat,
        lng = lng,
        radiusKm = radiusKm,
        swLat = swLat,
        swLng = swLng,
        neLat = neLat,
        neLng = neLng,
      ).data
      list.mapIndexed { idx, dto -> dto.toDomain(idx) }
    }

  override suspend fun getGymDetail(publicId: String, existing: Gym?): Result<Gym> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext Result.success(
        existing ?: UGymPreviewData.gyms.first(),
      )
      try {
        val card = remote.getPublicGymDetail(publicId).data
        val schedule = runCatching {
          remote.getPublicGymSchedule(publicId).data.map { it.toDomain() }
        }.getOrDefault(emptyList())
        val reviews = runCatching {
          remote.getPublicGymReviews(publicId).data.map { it.toDomain() }
        }.getOrDefault(emptyList())
        Result.success(card.toDomain(schedule = schedule, reviews = reviews, existing = existing))
      } catch (t: Throwable) {
        Result.failure(ApiConfig.parseApiError(t))
      }
    }

  override suspend fun getPublicGymSchedule(
    publicId: String,
    fromDate: String?,
    toDate: String?,
  ): Result<List<GymScheduleItem>> =
    apiCall {
      it.getPublicGymSchedule(publicId, fromDate, toDate).data.map { s -> s.toDomain() }
    }

  override suspend fun getPublicGymReviews(
    publicId: String,
    page: Int?,
    perPage: Int?,
  ): Result<List<GymReview>> =
    apiCall {
      it.getPublicGymReviews(publicId, page, perPage).data.map { r -> r.toDomain() }
    }

  override suspend fun upsertGymReview(
    publicId: String,
    rating: Int,
    comment: String?,
  ): Result<PublicGymReviewDto> =
    apiCall {
      it.upsertGymReview(
        publicId = publicId,
        body = UpsertGymReviewRequestDto(
          rating = rating.coerceIn(1, 5),
          comment = comment?.trim()?.takeIf { s -> s.isNotEmpty() },
        ),
      ).data
    }

  // -------------------------------------------------------------------------
  // Memberships, Membership Requests & Purchases
  // -------------------------------------------------------------------------

  override suspend fun getMembershipPasses(
    status: String?,
    companyId: Int?,
  ): List<MembershipPass> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext UGymPreviewData.membershipPasses
      remote.getClientMemberships(status = status, companyId = companyId)
        .data
        .mapIndexed { idx, dto -> dto.toDomain(idx) }
    }

  override suspend fun getRawMemberships(
    status: String?,
    companyId: Int?,
  ): Result<List<ClientMembershipDto>> =
    apiCall { it.getClientMemberships(status = status, companyId = companyId).data }

  override suspend fun getPendingRequest(): MembershipRequest? =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext UGymPreviewData.pendingRequest
      remote.getClientMembershipRequests()
        .data
        .firstOrNull { it.status.equals("pending", ignoreCase = true) }
        ?.toDomain()
    }

  override suspend fun getMembershipRequests(): Result<List<MembershipRequestDto>> =
    apiCall { it.getClientMembershipRequests().data }

  override suspend fun submitMembershipRequest(
    gymId: String,
    tariffId: String,
    idempotencyKey: String,
  ): Result<MembershipRequestDto?> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext Result.success(null)
      try {
        val created = remote.createMembershipRequest(
          body = CreateMembershipRequestDto(gymId = gymId, membershipTypeId = tariffId),
          idempotencyKey = idempotencyKey,
        ).data
        Result.success(created)
      } catch (t: Throwable) {
        Result.failure(ApiConfig.parseApiError(t))
      }
    }

  override suspend fun getReceipts(
    page: Int?,
    perPage: Int?,
    companyId: Int?,
    status: String?,
  ): List<ReceiptRecord> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext UGymPreviewData.receipts
      val requests = runCatching {
        remote.getClientMembershipRequests().data
          .filter { it.status.equals("pending", ignoreCase = true) }
          .map { it.toReceiptRecord() }
      }.getOrDefault(emptyList())
      val purchases = remote.getClientPurchases(
        page = page ?: 1,
        perPage = perPage ?: 50,
        companyId = companyId,
        status = status,
      ).data.map { it.toReceiptRecord() }
      requests + purchases
    }

  // -------------------------------------------------------------------------
  // Schedule & Group Class Bookings
  // -------------------------------------------------------------------------

  override suspend fun getClientGymSchedule(
    gymIdOrPublicId: String,
    fromDate: String,
    toDate: String,
  ): Result<List<ClassSessionDto>> =
    apiCall {
      it.getClientGymSchedule(gymIdOrPublicId, fromDate, toDate).data
    }

  override suspend fun bookGroupClass(
    classIdOrPublicId: String,
    idempotencyKey: String,
  ): Result<ClassBookingDto?> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext Result.success(null)
      try {
        val booking = remote.bookClassSession(
          sessionIdOrPublicId = classIdOrPublicId,
          idempotencyKey = idempotencyKey,
        ).data
        Result.success(booking)
      } catch (t: Throwable) {
        Result.failure(ApiConfig.parseApiError(t))
      }
    }

  override suspend fun cancelGroupClassBooking(bookingId: Int): Result<ClassBookingDto> =
    apiCall { it.cancelClassBooking(bookingId).data }

  override suspend fun getClientBookings(
    page: Int?,
    perPage: Int?,
    companyId: Int?,
    status: String?,
  ): Result<List<ClassBookingDto>> =
    apiCall {
      it.getClientBookings(page = page, perPage = perPage, companyId = companyId, status = status).data
    }

  override suspend fun getUpcomingBooking(): GroupClassBooking? =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext UGymPreviewData.upcomingBooking
      remote.getClientBookings(page = 1, perPage = 10, status = "booked")
        .data
        .firstOrNull()
        ?.toDomain()
    }

  // -------------------------------------------------------------------------
  // Visits & Dynamic QR
  // -------------------------------------------------------------------------

  override suspend fun getClientQr(): Result<ClientQrPayloadDto> =
    apiCall { it.getClientQr().data }

  override suspend fun checkInWithGymQr(
    payload: String,
    latitude: Double?,
    longitude: Double?,
    idempotencyKey: String,
  ): Result<CheckInResultDto?> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext Result.success(null)
      try {
        val result = remote.checkInByQr(
          body = CheckInByQrRequestDto(
            token = payload,
            device = "android",
            latitude = latitude,
            longitude = longitude,
          ),
          idempotencyKey = idempotencyKey,
        ).data
        Result.success(result)
      } catch (t: Throwable) {
        Result.failure(ApiConfig.parseApiError(t))
      }
    }

  override suspend fun getVisits(
    page: Int?,
    perPage: Int?,
    companyId: Int?,
    status: String?,
  ): List<VisitRecord> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext UGymPreviewData.visits
      remote.getClientVisits(
        page = page ?: 1,
        perPage = perPage ?: 50,
        companyId = companyId,
        status = status,
      ).data.map { it.toDomain() }
    }

  // -------------------------------------------------------------------------
  // Push Device Tokens
  // -------------------------------------------------------------------------

  override suspend fun registerDeviceToken(token: String, platform: String): Result<Boolean> =
    apiCall {
      it.registerDeviceToken(RegisterDeviceTokenRequestDto(token = token, platform = platform)).data.registered
    }

  override suspend fun unregisterDeviceToken(token: String): Result<Boolean> =
    apiCall {
      it.unregisterDeviceToken(UnregisterDeviceTokenRequestDto(token = token)).data.unregistered
    }

  // -------------------------------------------------------------------------
  // Workouts: Exercises & Progress
  // -------------------------------------------------------------------------

  override suspend fun getWorkoutExercises(
    muscleGroup: String?,
    query: String?,
  ): Result<List<ExerciseDto>> =
    apiCall {
      it.getWorkoutExercises(
        muscleGroup = muscleGroup?.takeIf { s -> s.isNotBlank() },
        q = query?.takeIf { s -> s.isNotBlank() },
      ).data
    }

  override suspend fun createWorkoutExercise(
    name: String,
    muscleGroup: String,
    description: String?,
  ): Result<ExerciseDto> =
    apiCall {
      it.createWorkoutExercise(
        SaveExerciseRequestDto(name = name.trim(), muscleGroup = muscleGroup, description = description),
      ).data
    }

  override suspend fun updateWorkoutExercise(
    exerciseId: Int,
    name: String,
    muscleGroup: String,
    description: String?,
    isActive: Boolean?,
  ): Result<ExerciseDto> =
    apiCall {
      it.updateWorkoutExercise(
        exerciseId = exerciseId,
        body = UpdateExerciseRequestDto(
          name = name.trim(),
          muscleGroup = muscleGroup,
          description = description,
          isActive = isActive,
        ),
      ).data
    }

  override suspend fun getExerciseProgress(exerciseId: Int): Result<ExerciseProgressDto> =
    apiCall { it.getExerciseProgress(exerciseId).data }

  // -------------------------------------------------------------------------
  // Workouts: Library
  // -------------------------------------------------------------------------

  override suspend fun getWorkoutLibrary(
    level: String?,
    query: String?,
  ): Result<List<WorkoutPlanDto>> =
    apiCall {
      it.getWorkoutLibrary(
        level = level?.takeIf { s -> s.isNotBlank() },
        q = query?.takeIf { s -> s.isNotBlank() },
      ).data
    }

  override suspend fun getWorkoutLibraryPlan(planId: Int): Result<WorkoutPlanDto> =
    apiCall { it.getWorkoutLibraryPlan(planId).data }

  override suspend fun copyLibraryPlan(planId: Int, title: String?): Result<WorkoutPlanDto> =
    apiCall {
      it.copyLibraryPlan(planId = planId, body = CopyLibraryPlanRequestDto(title = title)).data
    }

  // -------------------------------------------------------------------------
  // Workouts: Client Plans
  // -------------------------------------------------------------------------

  override suspend fun getWorkoutPlans(): Result<List<WorkoutPlanDto>> =
    apiCall { it.getWorkoutPlans().data }

  override suspend fun createWorkoutPlan(
    title: String,
    level: String,
    description: String?,
    items: List<PlanItemInputDto>,
    scheduleDays: List<String>?,
    isPrimary: Boolean?,
  ): Result<WorkoutPlanDto> =
    apiCall {
      it.createWorkoutPlan(
        SaveClientPlanRequestDto(
          title = title.trim(),
          description = description,
          level = level,
          items = items,
          scheduleDays = scheduleDays,
          isPrimary = isPrimary,
        ),
      ).data
    }

  override suspend fun getWorkoutPlanDetail(planId: Int): Result<WorkoutPlanDto> =
    apiCall { it.getWorkoutPlanDetail(planId).data }

  override suspend fun updateWorkoutPlan(
    planId: Int,
    title: String,
    level: String,
    description: String?,
    items: List<PlanItemInputDto>,
    scheduleDays: List<String>?,
    isPrimary: Boolean?,
  ): Result<WorkoutPlanDto> =
    apiCall {
      it.updateWorkoutPlan(
        planId = planId,
        body = SaveClientPlanRequestDto(
          title = title.trim(),
          description = description,
          level = level,
          items = items,
          scheduleDays = scheduleDays,
          isPrimary = isPrimary,
        ),
      ).data
    }

  override suspend fun deleteWorkoutPlan(planId: Int): Result<Unit> =
    apiCall { it.deleteWorkoutPlan(planId) }.map { }

  override suspend fun activateWorkoutPlan(planId: Int): Result<WorkoutPlanDto> =
    apiCall { it.activateWorkoutPlan(planId).data }

  override suspend fun deactivateWorkoutPlan(planId: Int): Result<WorkoutPlanDto> =
    apiCall { it.deactivateWorkoutPlan(planId).data }

  override suspend fun getWorkoutCalendar(
    month: String?,
    fromDate: String?,
    toDate: String?,
  ): Result<WorkoutCalendarDto> =
    apiCall { it.getWorkoutCalendar(month, fromDate, toDate).data }

  // -------------------------------------------------------------------------
  // Workouts: Sessions & Sets
  // -------------------------------------------------------------------------

  override suspend fun getWorkoutSessions(status: String?): Result<List<WorkoutSessionDto>> =
    apiCall { it.getWorkoutSessions(status = status).data }

  override suspend fun startWorkoutSession(
    planId: Int?,
    title: String?,
    idempotencyKey: String,
  ): Result<WorkoutSessionDto> =
    apiCall {
      it.startWorkoutSession(
        body = StartWorkoutSessionRequestDto(planId = planId, title = title),
        idempotencyKey = idempotencyKey,
      ).data
    }

  override suspend fun quickLogWorkoutSession(
    planId: Int?,
    title: String?,
    entries: List<QuickLogEntryDto>,
    notes: String?,
    idempotencyKey: String,
  ): Result<WorkoutSessionDto> =
    apiCall {
      it.quickLogWorkoutSession(
        body = QuickLogWorkoutRequestDto(
          planId = planId,
          title = title,
          notes = notes,
          entries = entries,
        ),
        idempotencyKey = idempotencyKey,
      ).data
    }

  override suspend fun getWorkoutSessionDetail(sessionId: Int): Result<WorkoutSessionDto> =
    apiCall { it.getWorkoutSessionDetail(sessionId).data }

  override suspend fun logWorkoutSet(
    sessionId: Int,
    exerciseId: Int,
    weightKg: Int,
    reps: Int,
    idempotencyKey: String,
  ): Result<WorkoutSessionDto> =
    apiCall {
      it.logWorkoutSet(
        sessionId = sessionId,
        body = LogWorkoutSetRequestDto(
          exerciseId = exerciseId,
          weightGrams = weightKg * 1000,
          reps = reps,
        ),
        idempotencyKey = idempotencyKey,
      ).data
    }

  override suspend fun completeWorkoutSession(
    sessionId: Int,
    cancel: Boolean,
    notes: String?,
  ): Result<WorkoutSessionDto> =
    apiCall {
      it.completeWorkoutSession(
        sessionId = sessionId,
        body = CompleteWorkoutSessionRequestDto(cancel = cancel, notes = notes),
      ).data
    }

  // -------------------------------------------------------------------------
  // Convenience UI loaders
  // -------------------------------------------------------------------------

  override suspend fun getWorkoutPlan(): WorkoutPlan =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext UGymPreviewData.workoutPlan
      val plans = remote.getWorkoutPlans().data
      val activeSessions = runCatching {
        remote.getWorkoutSessions(status = "in_progress").data
      }.getOrDefault(emptyList())
      val firstPlan = plans.firstOrNull()
        ?: remote.getWorkoutLibrary().data.firstOrNull()
        ?: return@withContext UGymPreviewData.workoutPlan
      val matchingSession = activeSessions.firstOrNull { it.planId == firstPlan.id }
      firstPlan.toDomain(activeSession = matchingSession)
    }

  override suspend fun getOneRmHistory(): List<OneRmPoint> =
    withContext(Dispatchers.IO) {
      val remote = api ?: return@withContext UGymPreviewData.oneRmHistory
      val plans = runCatching { remote.getWorkoutPlans().data }.getOrDefault(emptyList())
      val firstExerciseId = plans.firstOrNull()?.items?.firstOrNull()?.exerciseId
        ?: runCatching { remote.getWorkoutExercises().data.firstOrNull()?.id }.getOrNull()
        ?: return@withContext UGymPreviewData.oneRmHistory
      val progress = runCatching { remote.getExerciseProgress(firstExerciseId).data }.getOrNull()
        ?: return@withContext UGymPreviewData.oneRmHistory
      val points = progress.toOneRmPoints()
      if (points.isEmpty()) UGymPreviewData.oneRmHistory else points
    }

  override suspend fun getNotifications(): List<AppNotification> =
    withContext(Dispatchers.IO) {
      if (api == null) return@withContext UGymPreviewData.notifications
      // Synthesize notifications from pending requests and upcoming bookings (backend has push announcements only)
      val notifications = mutableListOf<AppNotification>()
      runCatching {
        api.getClientBookings(page = 1, perPage = 3, status = "booked").data.forEach { booking ->
          notifications += AppNotification(
            id = "book_${booking.id}",
            title = "Запись на занятие #${booking.sessionId}",
            body = "Вы записаны в зал #${booking.gymId}.",
            timeLabel = formatIsoDateTime(booking.bookedAt),
            isUnread = true,
          )
        }
      }
      runCatching {
        api.getClientMembershipRequests().data
          .filter { it.status.equals("pending", ignoreCase = true) }
          .take(3)
          .forEach { req ->
            notifications += AppNotification(
              id = "req_${req.id}",
              title = "Заявка #${req.id} ожидает оплаты",
              body = "Зал #${req.gymId} · оплатите на кассе до ${formatIsoDateTime(req.expiresAt)}.",
              timeLabel = formatIsoShortDate(req.createdAt),
              isUnread = false,
            )
          }
      }
      notifications
    }
}
