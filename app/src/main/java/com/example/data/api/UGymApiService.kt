package com.example.data.api

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Complete Retrofit contract covering every public, auth, health, and client
 * endpoint exposed by the GymTrack backend (`/api/v1/`).
 *
 * Base URL is configured via `API_BASE_URL` in `.env` / `.env.example` and
 * injected into `BuildConfig.API_BASE_URL` (default `http://10.0.2.2:8000/api/v1/`).
 */
interface UGymApiService {

  // -------------------------------------------------------------------------
  // Health
  // -------------------------------------------------------------------------

  @GET("health")
  suspend fun health(): HealthStatusDto

  // -------------------------------------------------------------------------
  // Auth & Current User (`/api/v1/auth/*`, `/api/v1/user`)
  // -------------------------------------------------------------------------

  @POST("auth/register")
  suspend fun registerUser(
    @Body body: RegisterUserRequestDto,
  ): ApiEnvelope<RegisterUserResponseDto>

  @POST("auth/login")
  suspend fun login(
    @Body body: LoginRequestDto,
  ): ApiEnvelope<LoginResponseDto>

  @POST("auth/send-otp")
  suspend fun sendOtp(
    @Body body: SendOtpRequestDto,
  ): MessageEnvelopeDto

  @POST("auth/verify-email")
  suspend fun verifyEmail(
    @Body body: VerifyEmailRequestDto,
  ): MessageEnvelopeDto

  @POST("auth/reset-password")
  suspend fun resetPassword(
    @Body body: ResetPasswordRequestDto,
  ): MessageEnvelopeDto

  @POST("auth/logout")
  suspend fun logout(): ApiEnvelope<LogoutResponseDto>

  @GET("user")
  suspend fun getAuthUser(): AuthUserDto

  // -------------------------------------------------------------------------
  // Client Identity (`/api/v1/client/auth/*`, `/api/v1/client/profile`)
  // -------------------------------------------------------------------------

  @POST("client/auth/register")
  suspend fun registerClient(
    @Body body: RegisterClientRequestDto,
  ): ApiEnvelope<RegisteredClientDto>

  @GET("client/profile")
  suspend fun getClientProfile(): ApiEnvelope<ClientProfileDto>

  @DELETE("client/profile")
  suspend fun deleteClientAccount(): ApiEnvelope<DeleteAccountResponseDto>

  // -------------------------------------------------------------------------
  // Public Catalog & Reviews (`/api/v1/public/gyms*`, `/api/v1/client/gyms/*/review`)
  // -------------------------------------------------------------------------

  @GET("public/gyms")
  suspend fun getPublicGyms(
    @Query("q") q: String? = null,
    @Query("district") district: String? = null,
    @Query("amenities[]") amenities: List<String>? = null,
    @Query("price_min") priceMin: Int? = null,
    @Query("price_max") priceMax: Int? = null,
    @Query("currency") currency: String? = null,
    @Query("page") page: Int? = null,
    @Query("per_page") perPage: Int? = null,
    @Query("lat") lat: Double? = null,
    @Query("lng") lng: Double? = null,
    @Query("radius_km") radiusKm: Double? = null,
    @Query("sw_lat") swLat: Double? = null,
    @Query("sw_lng") swLng: Double? = null,
    @Query("ne_lat") neLat: Double? = null,
    @Query("ne_lng") neLng: Double? = null,
  ): PaginatedEnvelope<PublicGymDto>

  @GET("public/gyms/{publicId}")
  suspend fun getPublicGymDetail(
    @Path("publicId") publicId: String,
  ): ApiEnvelope<PublicGymCardDto>

  @GET("public/gyms/{publicId}/schedule")
  suspend fun getPublicGymSchedule(
    @Path("publicId") publicId: String,
    @Query("from_date") fromDate: String? = null,
    @Query("to_date") toDate: String? = null,
  ): ScheduleEnvelope<PublicClassSessionDto>

  @GET("public/gyms/{publicId}/reviews")
  suspend fun getPublicGymReviews(
    @Path("publicId") publicId: String,
    @Query("page") page: Int? = null,
    @Query("per_page") perPage: Int? = null,
  ): PaginatedEnvelope<PublicGymReviewDto>

  @PUT("client/gyms/{publicId}/review")
  suspend fun upsertGymReview(
    @Path("publicId") publicId: String,
    @Body body: UpsertGymReviewRequestDto,
  ): ApiEnvelope<PublicGymReviewDto>

  // -------------------------------------------------------------------------
  // Memberships, Membership Requests & Purchases
  // -------------------------------------------------------------------------

  @GET("client/memberships")
  suspend fun getClientMemberships(
    @Query("status") status: String? = null,
    @Query("company_id") companyId: Int? = null,
  ): ApiEnvelope<List<ClientMembershipDto>>

  @POST("client/membership-requests")
  suspend fun createMembershipRequest(
    @Body body: CreateMembershipRequestDto,
    @Header("Idempotency-Key") idempotencyKey: String? = null,
  ): ApiEnvelope<MembershipRequestDto>

  @GET("client/membership-requests")
  suspend fun getClientMembershipRequests(): ApiEnvelope<List<MembershipRequestDto>>

  @GET("client/purchases")
  suspend fun getClientPurchases(
    @Query("page") page: Int? = null,
    @Query("per_page") perPage: Int? = null,
    @Query("company_id") companyId: Int? = null,
    @Query("status") status: String? = null,
  ): PaginatedEnvelope<SaleDto>

  // -------------------------------------------------------------------------
  // Schedule & Group Class Bookings
  // -------------------------------------------------------------------------

  @GET("client/gyms/{gym}/schedule")
  suspend fun getClientGymSchedule(
    @Path("gym") gymIdOrPublicId: String,
    @Query("from_date") fromDate: String,
    @Query("to_date") toDate: String,
  ): ApiEnvelope<List<ClassSessionDto>>

  @POST("client/schedule/sessions/{session}/book")
  suspend fun bookClassSession(
    @Path("session") sessionIdOrPublicId: String,
    @Header("Idempotency-Key") idempotencyKey: String? = null,
  ): ApiEnvelope<ClassBookingDto>

  @POST("client/schedule/bookings/{booking}/cancel")
  suspend fun cancelClassBooking(
    @Path("booking") bookingId: Int,
  ): ApiEnvelope<ClassBookingDto>

  @GET("client/schedule/bookings")
  suspend fun getClientBookings(
    @Query("page") page: Int? = null,
    @Query("per_page") perPage: Int? = null,
    @Query("company_id") companyId: Int? = null,
    @Query("status") status: String? = null,
  ): PaginatedEnvelope<ClassBookingDto>

  // -------------------------------------------------------------------------
  // Visits & Dynamic QR Check-In
  // -------------------------------------------------------------------------

  @GET("client/visits/qr")
  suspend fun getClientQr(): ApiEnvelope<ClientQrPayloadDto>

  @POST("client/visits/check-in")
  suspend fun checkInByQr(
    @Body body: CheckInByQrRequestDto,
    @Header("Idempotency-Key") idempotencyKey: String? = null,
  ): ApiEnvelope<CheckInResultDto>

  @GET("client/visits")
  suspend fun getClientVisits(
    @Query("page") page: Int? = null,
    @Query("per_page") perPage: Int? = null,
    @Query("company_id") companyId: Int? = null,
    @Query("status") status: String? = null,
  ): PaginatedEnvelope<ClientVisitDto>

  // -------------------------------------------------------------------------
  // Push Device Tokens
  // -------------------------------------------------------------------------

  @POST("client/device-tokens")
  suspend fun registerDeviceToken(
    @Body body: RegisterDeviceTokenRequestDto,
  ): ApiEnvelope<DeviceTokenRegisterResponseDto>

  @HTTP(method = "DELETE", path = "client/device-tokens", hasBody = true)
  suspend fun unregisterDeviceToken(
    @Body body: UnregisterDeviceTokenRequestDto,
  ): ApiEnvelope<DeviceTokenUnregisterResponseDto>

  // -------------------------------------------------------------------------
  // Workouts: Exercises & Progress
  // -------------------------------------------------------------------------

  @GET("client/workouts/exercises")
  suspend fun getWorkoutExercises(
    @Query("muscle_group") muscleGroup: String? = null,
    @Query("q") q: String? = null,
  ): ApiEnvelope<List<ExerciseDto>>

  @POST("client/workouts/exercises")
  suspend fun createWorkoutExercise(
    @Body body: SaveExerciseRequestDto,
  ): ApiEnvelope<ExerciseDto>

  @PATCH("client/workouts/exercises/{exercise}")
  suspend fun updateWorkoutExercise(
    @Path("exercise") exerciseId: Int,
    @Body body: UpdateExerciseRequestDto,
  ): ApiEnvelope<ExerciseDto>

  @GET("client/workouts/exercises/{exercise}/progress")
  suspend fun getExerciseProgress(
    @Path("exercise") exerciseId: Int,
  ): ApiEnvelope<ExerciseProgressDto>

  // -------------------------------------------------------------------------
  // Workouts: Platform Library
  // -------------------------------------------------------------------------

  @GET("client/workouts/library")
  suspend fun getWorkoutLibrary(
    @Query("level") level: String? = null,
    @Query("q") q: String? = null,
  ): ApiEnvelope<List<WorkoutPlanDto>>

  @GET("client/workouts/library/{plan}")
  suspend fun getWorkoutLibraryPlan(
    @Path("plan") planId: Int,
  ): ApiEnvelope<WorkoutPlanDto>

  @POST("client/workouts/library/{plan}/copy")
  suspend fun copyLibraryPlan(
    @Path("plan") planId: Int,
    @Body body: CopyLibraryPlanRequestDto = CopyLibraryPlanRequestDto(),
  ): ApiEnvelope<WorkoutPlanDto>

  // -------------------------------------------------------------------------
  // Workouts: Client Plans
  // -------------------------------------------------------------------------

  @GET("client/workouts/plans")
  suspend fun getWorkoutPlans(): ApiEnvelope<List<WorkoutPlanDto>>

  @POST("client/workouts/plans")
  suspend fun createWorkoutPlan(
    @Body body: SaveClientPlanRequestDto,
  ): ApiEnvelope<WorkoutPlanDto>

  @GET("client/workouts/plans/{plan}")
  suspend fun getWorkoutPlanDetail(
    @Path("plan") planId: Int,
  ): ApiEnvelope<WorkoutPlanDto>

  @PATCH("client/workouts/plans/{plan}")
  suspend fun updateWorkoutPlan(
    @Path("plan") planId: Int,
    @Body body: SaveClientPlanRequestDto,
  ): ApiEnvelope<WorkoutPlanDto>

  @DELETE("client/workouts/plans/{plan}")
  suspend fun deleteWorkoutPlan(
    @Path("plan") planId: Int,
  ): NullableApiEnvelope<Any>

  @POST("client/workouts/plans/{plan}/activate")
  suspend fun activateWorkoutPlan(
    @Path("plan") planId: Int,
  ): ApiEnvelope<WorkoutPlanDto>

  @POST("client/workouts/plans/{plan}/deactivate")
  suspend fun deactivateWorkoutPlan(
    @Path("plan") planId: Int,
  ): ApiEnvelope<WorkoutPlanDto>

  @GET("client/workouts/calendar")
  suspend fun getWorkoutCalendar(
    @Query("month") month: String? = null,
    @Query("from_date") fromDate: String? = null,
    @Query("to_date") toDate: String? = null,
  ): ApiEnvelope<WorkoutCalendarDto>

  // -------------------------------------------------------------------------
  // Workouts: Sessions & Sets
  // -------------------------------------------------------------------------

  @GET("client/workouts/sessions")
  suspend fun getWorkoutSessions(
    @Query("status") status: String? = null,
  ): ApiEnvelope<List<WorkoutSessionDto>>

  @POST("client/workouts/sessions")
  suspend fun startWorkoutSession(
    @Body body: StartWorkoutSessionRequestDto,
    @Header("Idempotency-Key") idempotencyKey: String? = null,
  ): ApiEnvelope<WorkoutSessionDto>

  @POST("client/workouts/sessions/quick-log")
  suspend fun quickLogWorkoutSession(
    @Body body: QuickLogWorkoutRequestDto,
    @Header("Idempotency-Key") idempotencyKey: String? = null,
  ): ApiEnvelope<WorkoutSessionDto>

  @GET("client/workouts/sessions/{session}")
  suspend fun getWorkoutSessionDetail(
    @Path("session") sessionId: Int,
  ): ApiEnvelope<WorkoutSessionDto>

  @POST("client/workouts/sessions/{session}/sets")
  suspend fun logWorkoutSet(
    @Path("session") sessionId: Int,
    @Body body: LogWorkoutSetRequestDto,
    @Header("Idempotency-Key") idempotencyKey: String? = null,
  ): ApiEnvelope<WorkoutSessionDto>

  @POST("client/workouts/sessions/{session}/complete")
  suspend fun completeWorkoutSession(
    @Path("session") sessionId: Int,
    @Body body: CompleteWorkoutSessionRequestDto = CompleteWorkoutSessionRequestDto(),
  ): ApiEnvelope<WorkoutSessionDto>
}
