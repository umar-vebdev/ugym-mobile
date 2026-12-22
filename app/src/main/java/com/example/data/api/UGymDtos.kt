package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// ---------------------------------------------------------------------------
// Generic envelopes & error models
// ---------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class ApiEnvelope<T>(
  val data: T,
)

@JsonClass(generateAdapter = true)
data class NullableApiEnvelope<T>(
  val data: T? = null,
)

@JsonClass(generateAdapter = true)
data class PaginatedEnvelope<T>(
  val data: List<T>,
  val meta: PaginationMetaDto,
)

@JsonClass(generateAdapter = true)
data class PaginationMetaDto(
  val page: Int,
  @Json(name = "per_page") val perPage: Int,
  val total: Int,
)

@JsonClass(generateAdapter = true)
data class ScheduleEnvelope<T>(
  val data: List<T>,
  val meta: SchedulePeriodMetaDto,
)

@JsonClass(generateAdapter = true)
data class SchedulePeriodMetaDto(
  @Json(name = "from_date") val fromDate: String,
  @Json(name = "to_date") val toDate: String,
)

@JsonClass(generateAdapter = true)
data class MessageDataDto(
  val message: String,
)

@JsonClass(generateAdapter = true)
data class MessageEnvelopeDto(
  val data: MessageDataDto? = null,
  val message: String? = null,
)

@JsonClass(generateAdapter = true)
data class ApiErrorEnvelope(
  val error: ApiErrorBodyDto? = null,
)

@JsonClass(generateAdapter = true)
data class ApiErrorBodyDto(
  val code: String,
  val message: String,
  val details: Map<String, List<String>>? = null,
)

// ---------------------------------------------------------------------------
// Health
// ---------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class HealthStatusDto(
  val app: String,
  val database: String,
  val redis: String,
)

// ---------------------------------------------------------------------------
// Auth & Identity
// ---------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class RegisterUserRequestDto(
  val email: String? = null,
  val phone: String? = null,
  val password: String,
)

@JsonClass(generateAdapter = true)
data class RegisterUserResponseDto(
  val id: Int,
  val message: String,
)

@JsonClass(generateAdapter = true)
data class LoginRequestDto(
  val email: String? = null,
  val phone: String? = null,
  val password: String,
  val device: String = "android",
)

@JsonClass(generateAdapter = true)
data class LoginResponseDto(
  val token: String,
)

@JsonClass(generateAdapter = true)
data class SendOtpRequestDto(
  val email: String,
)

@JsonClass(generateAdapter = true)
data class VerifyEmailRequestDto(
  val email: String,
  val code: String,
)

@JsonClass(generateAdapter = true)
data class ResetPasswordRequestDto(
  val email: String,
  val code: String,
  val password: String,
)

@JsonClass(generateAdapter = true)
data class LogoutResponseDto(
  @Json(name = "logged_out") val loggedOut: Boolean,
)

@JsonClass(generateAdapter = true)
data class AuthUserDto(
  val id: Int,
  val name: String? = null,
  val email: String? = null,
  @Json(name = "email_verified_at") val emailVerifiedAt: String? = null,
  val phone: String? = null,
  @Json(name = "is_phone_verified") val isPhoneVerified: Boolean = false,
  @Json(name = "is_platform_admin") val isPlatformAdmin: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class RegisterClientRequestDto(
  val email: String,
  val phone: String? = null,
  val name: String,
  val password: String,
  @Json(name = "birth_date") val birthDate: String,
  val consent: Boolean,
)

@JsonClass(generateAdapter = true)
data class RegisteredClientDto(
  val id: Int,
  val email: String,
  val phone: String? = null,
  val name: String,
  @Json(name = "birth_date") val birthDate: String,
  @Json(name = "is_email_verified") val isEmailVerified: Boolean,
)

@JsonClass(generateAdapter = true)
data class ClientProfileDto(
  val id: Int,
  val email: String? = null,
  val phone: String? = null,
  val name: String? = null,
  @Json(name = "birth_date") val birthDate: String? = null,
  @Json(name = "is_email_verified") val isEmailVerified: Boolean = false,
  @Json(name = "personal_data_consented_at") val personalDataConsentedAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class DeleteAccountResponseDto(
  val status: String,
)

// ---------------------------------------------------------------------------
// Public Catalog & Reviews
// ---------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class PublicGymDto(
  val id: String,
  val name: String,
  val description: String? = null,
  val address: String? = null,
  val district: String? = null,
  val latitude: Double? = null,
  val longitude: Double? = null,
  val phone: String? = null,
  // PHP may serialize empty associative array as `[]`, so keep Any?
  @Json(name = "working_hours") val workingHours: Any? = null,
  val amenities: List<String> = emptyList(),
  val photos: List<String> = emptyList(),
  @Json(name = "rating_avg") val ratingAvg: Double? = null,
  @Json(name = "reviews_count") val reviewsCount: Int = 0,
  @Json(name = "min_price_minor") val minPriceMinor: Int? = null,
)

@JsonClass(generateAdapter = true)
data class PublicGymCardDto(
  val id: String,
  val name: String,
  val description: String? = null,
  val address: String? = null,
  val district: String? = null,
  val latitude: Double? = null,
  val longitude: Double? = null,
  val phone: String? = null,
  @Json(name = "working_hours") val workingHours: Any? = null,
  val amenities: List<String> = emptyList(),
  val photos: List<String> = emptyList(),
  @Json(name = "rating_avg") val ratingAvg: Double? = null,
  @Json(name = "reviews_count") val reviewsCount: Int = 0,
  @Json(name = "min_price_minor") val minPriceMinor: Int? = null,
  @Json(name = "membership_types") val membershipTypes: List<PublicMembershipTypeDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class PublicMembershipTypeDto(
  val id: String,
  val name: String,
  val kind: String,
  @Json(name = "start_mode") val startMode: String,
  @Json(name = "price_minor") val priceMinor: Int,
  val currency: String,
  @Json(name = "visits_count") val visitsCount: Int? = null,
  @Json(name = "duration_days") val durationDays: Int? = null,
  @Json(name = "validity_days") val validityDays: Int? = null,
  @Json(name = "daily_limit") val dailyLimit: Int = 1,
  @Json(name = "time_from_minute") val timeFromMinute: Int? = null,
  @Json(name = "time_to_minute") val timeToMinute: Int? = null,
  @Json(name = "freeze_max_days") val freezeMaxDays: Int = 0,
  @Json(name = "freeze_max_times") val freezeMaxTimes: Int = 0,
)

@JsonClass(generateAdapter = true)
data class PublicScheduleTrainerDto(
  val id: String,
  val name: String,
)

@JsonClass(generateAdapter = true)
data class PublicClassSessionDto(
  val id: String,
  val title: String,
  @Json(name = "starts_at") val startsAt: String,
  @Json(name = "ends_at") val endsAt: String,
  val capacity: Int,
  @Json(name = "available_seats") val availableSeats: Int,
  val trainer: PublicScheduleTrainerDto? = null,
)

@JsonClass(generateAdapter = true)
data class PublicGymReviewDto(
  val id: String,
  val rating: Int,
  val comment: String? = null,
  @Json(name = "author_name") val authorName: String,
  @Json(name = "created_at") val createdAt: String,
  @Json(name = "updated_at") val updatedAt: String,
)

@JsonClass(generateAdapter = true)
data class UpsertGymReviewRequestDto(
  val rating: Int,
  val comment: String? = null,
)

// ---------------------------------------------------------------------------
// Memberships, Membership Requests & Purchases (Sales)
// ---------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class ClientMembershipDto(
  val id: Int,
  @Json(name = "company_id") val companyId: Int,
  @Json(name = "client_id") val clientId: Int,
  @Json(name = "type_id") val typeId: Int,
  @Json(name = "type_name") val typeName: String,
  val kind: String,
  val status: String,
  @Json(name = "remaining_visits") val remainingVisits: Int? = null,
  @Json(name = "starts_at") val startsAt: String? = null,
  @Json(name = "ends_at") val endsAt: String? = null,
  @Json(name = "frozen_at") val frozenAt: String? = null,
  @Json(name = "freeze_days_used") val freezeDaysUsed: Int = 0,
  @Json(name = "freeze_times_used") val freezeTimesUsed: Int = 0,
  @Json(name = "is_usable") val isUsable: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class CreateMembershipRequestDto(
  @Json(name = "gym_id") val gymId: String,
  @Json(name = "membership_type_id") val membershipTypeId: String,
)

@JsonClass(generateAdapter = true)
data class MembershipRequestDto(
  val id: Int,
  @Json(name = "company_id") val companyId: Int,
  @Json(name = "gym_id") val gymId: Int,
  @Json(name = "user_id") val userId: Int,
  @Json(name = "client_id") val clientId: Int? = null,
  @Json(name = "membership_type_id") val membershipTypeId: Int,
  val status: String,
  @Json(name = "expires_at") val expiresAt: String,
  @Json(name = "created_at") val createdAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class SaleItemDto(
  val name: String,
  @Json(name = "unit_price_minor") val unitPriceMinor: Int,
  val currency: String,
  val quantity: Int,
  @Json(name = "line_total_minor") val lineTotalMinor: Int,
  @Json(name = "product_id") val productId: Int? = null,
  @Json(name = "membership_type_id") val membershipTypeId: Int? = null,
  @Json(name = "issued_membership_id") val issuedMembershipId: Int? = null,
)

@JsonClass(generateAdapter = true)
data class SaleDto(
  val id: Int,
  @Json(name = "company_id") val companyId: Int,
  @Json(name = "client_id") val clientId: Int? = null,
  val status: String,
  @Json(name = "payment_method") val paymentMethod: String,
  @Json(name = "total_minor") val totalMinor: Int,
  val currency: String,
  @Json(name = "accepted_by_user_id") val acceptedByUserId: Int,
  @Json(name = "paid_at") val paidAt: String,
  @Json(name = "refund_reason") val refundReason: String? = null,
  @Json(name = "refunded_by_user_id") val refundedByUserId: Int? = null,
  @Json(name = "refunded_at") val refundedAt: String? = null,
  val items: List<SaleItemDto> = emptyList(),
)

// ---------------------------------------------------------------------------
// Schedule & Bookings
// ---------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class ClassSessionDto(
  val id: Int,
  @Json(name = "public_id") val publicId: String,
  @Json(name = "gym_id") val gymId: Int,
  @Json(name = "template_id") val templateId: Int,
  @Json(name = "trainer_id") val trainerId: Int,
  val title: String,
  val capacity: Int,
  @Json(name = "booked_count") val bookedCount: Int,
  @Json(name = "available_seats") val availableSeats: Int,
  @Json(name = "starts_at") val startsAt: String,
  @Json(name = "ends_at") val endsAt: String,
  val status: String,
)

@JsonClass(generateAdapter = true)
data class ClassBookingDto(
  val id: Int,
  @Json(name = "public_id") val publicId: String,
  @Json(name = "company_id") val companyId: Int,
  @Json(name = "gym_id") val gymId: Int,
  @Json(name = "session_id") val sessionId: Int,
  @Json(name = "client_id") val clientId: Int,
  @Json(name = "membership_id") val membershipId: Int? = null,
  val status: String,
  @Json(name = "booked_at") val bookedAt: String,
  @Json(name = "cancelled_at") val cancelledAt: String? = null,
)

// ---------------------------------------------------------------------------
// Visits & QR Check-In
// ---------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class ClientQrPayloadDto(
  val slot: Int,
  val token: String,
  @Json(name = "ttl_seconds") val ttlSeconds: Int,
  @Json(name = "expires_at") val expiresAt: String,
)

@JsonClass(generateAdapter = true)
data class CheckInByQrRequestDto(
  val token: String,
  val device: String? = "android",
  val latitude: Double? = null,
  val longitude: Double? = null,
)

@JsonClass(generateAdapter = true)
data class CheckInResultDto(
  val id: Int,
  @Json(name = "company_id") val companyId: Int,
  @Json(name = "gym_id") val gymId: Int,
  @Json(name = "client_id") val clientId: Int,
  @Json(name = "membership_id") val membershipId: Int,
  val method: String,
  val status: String,
  @Json(name = "visited_at") val visitedAt: String,
  @Json(name = "visit_date") val visitDate: String,
  @Json(name = "remaining_visits") val remainingVisits: Int? = null,
)

@JsonClass(generateAdapter = true)
data class ClientVisitDto(
  val id: Int,
  @Json(name = "company_id") val companyId: Int,
  @Json(name = "gym_id") val gymId: Int,
  @Json(name = "client_id") val clientId: Int,
  @Json(name = "membership_id") val membershipId: Int,
  val method: String,
  val status: String,
  @Json(name = "visited_at") val visitedAt: String,
  @Json(name = "cancel_reason") val cancelReason: String? = null,
  @Json(name = "cancelled_at") val cancelledAt: String? = null,
)

// ---------------------------------------------------------------------------
// Device Tokens (Push Notifications)
// ---------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class RegisterDeviceTokenRequestDto(
  val token: String,
  val platform: String = "android",
)

@JsonClass(generateAdapter = true)
data class DeviceTokenRegisterResponseDto(
  val registered: Boolean,
)

@JsonClass(generateAdapter = true)
data class UnregisterDeviceTokenRequestDto(
  val token: String,
)

@JsonClass(generateAdapter = true)
data class DeviceTokenUnregisterResponseDto(
  val unregistered: Boolean,
)

// ---------------------------------------------------------------------------
// Workouts (Exercises, Library, Plans, Sessions, Progress)
// ---------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class ExerciseDto(
  val id: Int,
  @Json(name = "public_id") val publicId: String,
  @Json(name = "is_platform") val isPlatform: Boolean = false,
  val name: String,
  @Json(name = "muscle_group") val muscleGroup: String,
  val equipment: String? = null,
  @Json(name = "image_url") val imageUrl: String? = null,
  @Json(name = "default_sets") val defaultSets: Int? = null,
  @Json(name = "default_reps") val defaultReps: Int? = null,
  val description: String? = null,
  @Json(name = "is_active") val isActive: Boolean = true,
)

@JsonClass(generateAdapter = true)
data class SaveExerciseRequestDto(
  val name: String,
  @Json(name = "muscle_group") val muscleGroup: String,
  val equipment: String? = null,
  val description: String? = null,
)

@JsonClass(generateAdapter = true)
data class UpdateExerciseRequestDto(
  val name: String,
  @Json(name = "muscle_group") val muscleGroup: String,
  val equipment: String? = null,
  val description: String? = null,
  @Json(name = "is_active") val isActive: Boolean? = null,
)

@JsonClass(generateAdapter = true)
data class ExerciseRefDto(
  val id: Int,
  @Json(name = "public_id") val publicId: String,
  val name: String,
  @Json(name = "muscle_group") val muscleGroup: String,
  val equipment: String? = null,
  @Json(name = "image_url") val imageUrl: String? = null,
  @Json(name = "is_active") val isActive: Boolean = true,
)

@JsonClass(generateAdapter = true)
data class PlanItemInputDto(
  @Json(name = "exercise_id") val exerciseId: Int,
  @Json(name = "sort_order") val sortOrder: Int? = null,
  @Json(name = "target_sets") val targetSets: Int,
  @Json(name = "target_reps") val targetReps: Int,
  @Json(name = "target_weight_grams") val targetWeightGrams: Int? = null,
  @Json(name = "rest_seconds") val restSeconds: Int? = null,
)

@JsonClass(generateAdapter = true)
data class WorkoutPlanItemDto(
  val id: Int,
  @Json(name = "exercise_id") val exerciseId: Int,
  val exercise: ExerciseRefDto? = null,
  @Json(name = "sort_order") val sortOrder: Int = 0,
  @Json(name = "target_sets") val targetSets: Int,
  @Json(name = "target_reps") val targetReps: Int,
  @Json(name = "target_weight_grams") val targetWeightGrams: Int? = null,
  @Json(name = "rest_seconds") val restSeconds: Int? = null,
)

@JsonClass(generateAdapter = true)
data class WorkoutPlanDto(
  val id: Int,
  @Json(name = "public_id") val publicId: String,
  @Json(name = "is_platform") val isPlatform: Boolean = false,
  @Json(name = "source_plan_id") val sourcePlanId: Int? = null,
  val title: String,
  val description: String? = null,
  val level: String,
  @Json(name = "is_published") val isPublished: Boolean = false,
  @Json(name = "is_active") val isActive: Boolean = true,
  @Json(name = "schedule_days") val scheduleDays: List<String> = emptyList(),
  @Json(name = "is_primary") val isPrimary: Boolean = false,
  val items: List<WorkoutPlanItemDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class SaveClientPlanRequestDto(
  val title: String,
  val description: String? = null,
  val level: String = "beginner",
  val items: List<PlanItemInputDto> = emptyList(),
  @Json(name = "schedule_days") val scheduleDays: List<String>? = null,
  @Json(name = "is_primary") val isPrimary: Boolean? = null,
)

@JsonClass(generateAdapter = true)
data class QuickLogEntryDto(
  @Json(name = "exercise_id") val exerciseId: Int,
  val sets: Int,
  val reps: Int,
  @Json(name = "weight_grams") val weightGrams: Int = 0,
)

@JsonClass(generateAdapter = true)
data class QuickLogWorkoutRequestDto(
  @Json(name = "plan_id") val planId: Int? = null,
  val title: String? = null,
  val notes: String? = null,
  val entries: List<QuickLogEntryDto>,
)

@JsonClass(generateAdapter = true)
data class WorkoutCalendarDayDto(
  val date: String,
  @Json(name = "sessions_count") val sessionsCount: Int = 0,
  @Json(name = "total_sets") val totalSets: Int = 0,
  @Json(name = "visits_count") val visitsCount: Int = 0,
)

@JsonClass(generateAdapter = true)
data class WorkoutCalendarSessionDto(
  val id: Int,
  @Json(name = "public_id") val publicId: String,
  @Json(name = "plan_id") val planId: Int? = null,
  val title: String,
  val date: String,
  @Json(name = "sets_count") val setsCount: Int = 0,
  @Json(name = "volume_grams") val volumeGrams: Int = 0,
)

@JsonClass(generateAdapter = true)
data class WorkoutCalendarDto(
  val month: String,
  @Json(name = "completed_days_count") val completedDaysCount: Int = 0,
  val days: List<WorkoutCalendarDayDto> = emptyList(),
  val sessions: List<WorkoutCalendarSessionDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class CopyLibraryPlanRequestDto(
  val title: String? = null,
)

@JsonClass(generateAdapter = true)
data class WorkoutSetDto(
  val id: Int,
  @Json(name = "exercise_id") val exerciseId: Int,
  val exercise: ExerciseRefDto? = null,
  @Json(name = "set_number") val setNumber: Int,
  @Json(name = "weight_grams") val weightGrams: Int,
  val reps: Int,
  @Json(name = "volume_grams") val volumeGrams: Int,
  @Json(name = "performed_at") val performedAt: String,
)

@JsonClass(generateAdapter = true)
data class WorkoutSessionDto(
  val id: Int,
  @Json(name = "public_id") val publicId: String,
  @Json(name = "plan_id") val planId: Int? = null,
  val title: String,
  val status: String,
  @Json(name = "started_at") val startedAt: String,
  @Json(name = "finished_at") val finishedAt: String? = null,
  val notes: String? = null,
  val sets: List<WorkoutSetDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class StartWorkoutSessionRequestDto(
  @Json(name = "plan_id") val planId: Int? = null,
  val title: String? = null,
)

@JsonClass(generateAdapter = true)
data class LogWorkoutSetRequestDto(
  @Json(name = "exercise_id") val exerciseId: Int,
  @Json(name = "weight_grams") val weightGrams: Int,
  val reps: Int,
)

@JsonClass(generateAdapter = true)
data class CompleteWorkoutSessionRequestDto(
  val cancel: Boolean = false,
  val notes: String? = null,
)

@JsonClass(generateAdapter = true)
data class ProgressSetEntryDto(
  val id: Int,
  @Json(name = "set_number") val setNumber: Int,
  @Json(name = "weight_grams") val weightGrams: Int,
  val reps: Int,
  @Json(name = "volume_grams") val volumeGrams: Int,
  @Json(name = "performed_at") val performedAt: String,
)

@JsonClass(generateAdapter = true)
data class ExerciseProgressEntryDto(
  @Json(name = "session_id") val sessionId: Int,
  @Json(name = "session_public_id") val sessionPublicId: String,
  @Json(name = "session_title") val sessionTitle: String,
  @Json(name = "session_status") val sessionStatus: String,
  @Json(name = "started_at") val startedAt: String,
  @Json(name = "sets_count") val setsCount: Int,
  @Json(name = "total_reps") val totalReps: Int,
  @Json(name = "max_weight_grams") val maxWeightGrams: Int,
  @Json(name = "total_volume_grams") val totalVolumeGrams: Int,
  val sets: List<ProgressSetEntryDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ExerciseProgressDto(
  val exercise: ExerciseDto,
  @Json(name = "sessions_count") val sessionsCount: Int,
  @Json(name = "best_weight_grams") val bestWeightGrams: Int,
  @Json(name = "total_sets") val totalSets: Int,
  @Json(name = "total_volume_grams") val totalVolumeGrams: Int,
  val entries: List<ExerciseProgressEntryDto> = emptyList(),
)
