package com.example.domain.model

import androidx.annotation.DrawableRes

data class UserProfile(
  val id: String,
  val fullName: String,
  val firstName: String,
  val email: String,
  val phone: String,
  val emailVerified: Boolean,
  @DrawableRes val avatarRes: Int? = null,
  val avatarUrl: String? = null,
  val activeMembershipsCount: Int,
  val totalVisitsCount: Int,
  val totalReceiptsCount: Int,
)

data class MembershipPass(
  val id: String,
  val gymId: String,
  val gymName: String,
  val branch: String,
  val tariffName: String,
  val statusLabel: String,
  val validUntilLabel: String,
  val remainingPrimaryValue: String,
  val remainingLabelType: PassLimitType,
  val isHeroDark: Boolean,
  val progressFraction: Float = 0.55f,
  val shortLabel: String = gymName.substringBefore(" "),
  @DrawableRes val imageRes: Int? = null,
  val imageUrl: String? = null,
)

enum class PassLimitType {
  DAYS,
  VISITS,
}

data class MembershipRequest(
  val id: String,
  val numberLabel: String,
  val gymName: String,
  val tariffSummary: String,
  val statusText: String,
  val paymentNote: String,
  val priceTjs: Int,
)

data class GroupClassBooking(
  val id: String,
  val gymId: String,
  val title: String,
  val timeLabel: String,
  val trainerName: String,
  val roomLabel: String,
  val statusText: String,
  @DrawableRes val trainerAvatarRes: Int? = null,
  val trainerAvatarUrl: String? = null,
  val backendBookingId: Int? = null,
  val sessionId: Int? = null,
  val status: String = "booked",
)

data class Gym(
  val id: String,
  val name: String,
  val branch: String,
  val address: String,
  val hours: String,
  val openUntil: String,
  val distanceKm: Double,
  val rating: Double,
  val reviewsCount: Int,
  val minPriceTjs: Int,
  val amenitiesShort: String,
  val amenities: List<String>,
  val filterTags: Set<GymFilterTag>,
  val phone: String,
  val mapXFraction: Float,
  val mapYFraction: Float,
  @DrawableRes val imageRes: Int? = null,
  val imageUrl: String? = null,
  val tariffs: List<GymTariff>,
  val schedule: List<GymScheduleItem>,
  val reviews: List<GymReview>,
  val description: String? = null,
  val latitude: Double? = null,
  val longitude: Double? = null,
  val isDetailLoaded: Boolean = false,
)

enum class GymFilterTag {
  NEARBY,
  SHOWER,
  PARKING,
  GROUP,
  SAUNA,
}

data class GymTariff(
  val id: String,
  val name: String,
  val subtitle: String,
  val priceTjs: Int,
  val description: String?,
  val isPrimary: Boolean,
  val requested: Boolean = false,
)

data class GymScheduleItem(
  val id: String,
  val title: String,
  val subtitle: String,
  val spotsLeft: Int,
  val booked: Boolean = false,
  @DrawableRes val trainerAvatarRes: Int? = null,
  val trainerAvatarUrl: String? = null,
  val backendBookingId: Int? = null,
  val startsAtIso: String? = null,
)

data class GymReview(
  val id: String,
  val author: String,
  val rating: Double,
  val dateLabel: String,
  val comment: String,
)

data class VisitRecord(
  val id: String,
  val gymName: String,
  val timestampLabel: String,
  val methodLabel: String,
  val note: String? = null,
  val isCancelled: Boolean = false,
  val gymId: String? = null,
)

data class ReceiptRecord(
  val id: String,
  val title: String,
  val badgeText: String?,
  val amountTjs: Int?,
  val subtitle: String,
  val isPendingRequest: Boolean,
  val gymId: String? = null,
)

fun formatWeightKg(weightGrams: Int): String {
  if (weightGrams <= 0) return "0"
  val kg = weightGrams / 1000.0
  return if (weightGrams % 1000 == 0) {
    (weightGrams / 1000).toString()
  } else {
    String.format(java.util.Locale.US, "%.2f", kg).trimEnd('0').trimEnd('.')
  }
}

data class WorkoutExercise(
  val id: String,
  val name: String,
  val targetSummary: String,
  val previousOneRmKg: Int?,
  val targetSets: Int,
  val defaultWeightKg: Int,
  val defaultReps: Int,
  val completedSets: List<WorkoutSet>,
  val backendExerciseId: Int? = null,
  val muscleGroup: String = "chest",
  val equipment: String? = null,
  val description: String? = null,
  val isPlatform: Boolean = false,
  val restSeconds: Int = 90,
  val repsLabel: String? = null,
  @DrawableRes val imageRes: Int? = null,
  val imageUrl: String? = null,
  val todaySets: Int = completedSets.size,
  val todayReps: Int = defaultReps,
  val defaultWeightGrams: Int = defaultWeightKg * 1000,
)

data class WorkoutSet(
  val number: Int,
  val weightKg: Int,
  val reps: Int,
  val weightGrams: Int = weightKg * 1000,
) {
  val formattedWeight: String get() = formatWeightKg(weightGrams)
  val volume: Int get() = ((weightGrams / 1000.0) * reps).toInt()
  /** Epley 1RM formula: w * (1 + r / 30) */
  val estimatedOneRm: Int get() = ((weightGrams / 1000.0) * (1.0 + reps / 30.0)).toInt()
}

data class WorkoutPlan(
  val id: String,
  val planHeader: String,
  val sessionTitle: String,
  val dateLabel: String,
  val durationEstimate: String,
  val exercises: List<WorkoutExercise>,
  val backendPlanId: Int? = null,
  val level: String = "beginner",
  val description: String? = null,
  val isPlatform: Boolean = false,
  val scheduleDays: List<String> = emptyList(),
  val isPrimary: Boolean = false,
) {
  val totalTargetSets: Int get() = exercises.sumOf { it.targetSets }
  val totalLoggedSetsToday: Int get() = exercises.sumOf { it.completedSets.size.coerceAtLeast(it.todaySets) }
  val scheduleDaysLabel: String get() = scheduleDays.joinToString(", ")
}

data class WorkoutCalendarDay(
  val date: String,
  val sessionsCount: Int,
  val totalSets: Int,
  val visitsCount: Int,
)

data class WorkoutCalendarSession(
  val id: Int,
  val title: String,
  val date: String,
  val setsCount: Int,
  val volumeKg: Int,
)

data class WorkoutCalendarState(
  val month: String = "",
  val completedDaysCount: Int = 0,
  val days: List<WorkoutCalendarDay> = emptyList(),
  val sessions: List<WorkoutCalendarSession> = emptyList(),
)

data class WorkoutSessionExerciseGroup(
  val exerciseId: Int,
  val exerciseName: String,
  val muscleGroup: String,
  val sets: List<WorkoutSet>,
  val totalVolumeKg: Int,
)

data class WorkoutSessionDetail(
  val id: Int,
  val title: String,
  val dateLabel: String,
  val notes: String?,
  val totalSets: Int,
  val totalVolumeKg: Int,
  val exercises: List<WorkoutSessionExerciseGroup>,
)

data class OneRmPoint(
  val valueKg: Int,
  val isLatest: Boolean = false,
)

data class AppNotification(
  val id: String,
  val title: String,
  val body: String,
  val timeLabel: String,
  val isUnread: Boolean,
)
