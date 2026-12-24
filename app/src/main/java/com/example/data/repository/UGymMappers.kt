package com.example.data.repository

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.api.ClassBookingDto
import com.example.data.api.ClientMembershipDto
import com.example.data.api.ClientProfileDto
import com.example.data.api.ClientVisitDto
import com.example.data.api.ExerciseDto
import com.example.data.api.ExerciseProgressDto
import com.example.data.api.MembershipRequestDto
import com.example.data.api.PublicClassSessionDto
import com.example.data.api.PublicGymCardDto
import com.example.data.api.PublicGymDto
import com.example.data.api.PublicGymReviewDto
import com.example.data.api.PublicMembershipTypeDto
import com.example.data.api.SaleDto
import com.example.data.api.WorkoutCalendarDto
import com.example.data.api.WorkoutPlanDto
import com.example.data.api.WorkoutSessionDto
import com.example.domain.model.GroupClassBooking
import com.example.domain.model.Gym
import com.example.domain.model.GymFilterTag
import com.example.domain.model.GymReview
import com.example.domain.model.GymScheduleItem
import com.example.domain.model.GymTariff
import com.example.domain.model.MembershipPass
import com.example.domain.model.MembershipRequest
import com.example.domain.model.OneRmPoint
import com.example.domain.model.PassLimitType
import com.example.domain.model.ReceiptRecord
import com.example.domain.model.UserProfile
import com.example.domain.model.VisitRecord
import com.example.domain.model.WorkoutCalendarDay
import com.example.domain.model.WorkoutCalendarSession
import com.example.domain.model.WorkoutCalendarState
import com.example.domain.model.WorkoutExercise
import com.example.domain.model.WorkoutPlan
import com.example.domain.model.WorkoutSessionDetail
import com.example.domain.model.WorkoutSessionExerciseGroup
import com.example.domain.model.WorkoutSet
import com.example.domain.model.formatWeightKg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

private val ruLocale = Locale.forLanguageTag("ru")

@DrawableRes
internal fun defaultExerciseDrawable(muscleGroup: String): Int =
  when (muscleGroup.lowercase()) {
    "chest" -> R.drawable.img_ex_chest
    "back" -> R.drawable.img_ex_back
    "legs" -> R.drawable.img_ex_legs
    "shoulders" -> R.drawable.img_ex_shoulders
    "arms" -> R.drawable.img_ex_arms
    "core", "abs" -> R.drawable.img_ex_core
    else -> R.drawable.img_ex_chest
  }

private fun parseIsoToDate(iso: String?): Date? {
  if (iso.isNullOrBlank()) return null
  val normalized = iso.trim().replace("Z", "+00:00")
  val patterns = listOf(
    "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
    "yyyy-MM-dd'T'HH:mm:ssXXX",
    "yyyy-MM-dd'T'HH:mm:ss",
    "yyyy-MM-dd",
  )
  for (pattern in patterns) {
    val fmt = SimpleDateFormat(pattern, Locale.US).apply {
      if (!pattern.contains("XXX")) {
        timeZone = TimeZone.getTimeZone("UTC")
      }
    }
    val parsed = runCatching { fmt.parse(normalized) }.getOrNull()
    if (parsed != null) return parsed
  }
  return null
}

internal fun formatIsoShortDate(iso: String?): String {
  if (iso.isNullOrBlank()) return ""
  val date = parseIsoToDate(iso) ?: return iso.take(10)
  return SimpleDateFormat("d MMM", ruLocale).format(date)
}

internal fun formatIsoDateTime(iso: String?): String {
  if (iso.isNullOrBlank()) return ""
  val date = parseIsoToDate(iso) ?: return iso.take(16).replace("T", " ")
  return SimpleDateFormat("d MMM, HH:mm", ruLocale).format(date)
}

internal fun formatIsoTime(iso: String?): String {
  if (iso.isNullOrBlank()) return ""
  val date = parseIsoToDate(iso) ?: return iso.substringAfter("T", "").take(5)
  return SimpleDateFormat("HH:mm", ruLocale).format(date)
}

internal fun ClientProfileDto.toDomain(
  activeMembershipsCount: Int = 0,
  totalVisitsCount: Int = 0,
  totalReceiptsCount: Int = 0,
): UserProfile {
  val resolvedName = name?.takeIf { it.isNotBlank() }
    ?: email?.substringBefore("@")
    ?: phone
    ?: "Пользователь"
  return UserProfile(
    id = id.toString(),
    fullName = resolvedName,
    firstName = resolvedName.substringBefore(" "),
    email = email.orEmpty(),
    phone = phone.orEmpty(),
    emailVerified = isEmailVerified,
    avatarRes = null,
    avatarUrl = null,
    activeMembershipsCount = activeMembershipsCount,
    totalVisitsCount = totalVisitsCount,
    totalReceiptsCount = totalReceiptsCount,
  )
}

@DrawableRes
internal fun defaultGymDrawable(name: String, index: Int): Int {
  val lower = name.lowercase()
  return when {
    lower.contains("titan") || lower.contains("титан") -> R.drawable.img_gym_titan
    lower.contains("олимп") || lower.contains("olimp") -> R.drawable.img_gym_olimp
    index % 2 == 0 -> R.drawable.img_gym_titan
    else -> R.drawable.img_gym_olimp
  }
}

private fun formatOpenUntil(hoursText: String): String {
  val closing = Regex("""[–-]\s*(\d{1,2}:\d{2})""").find(hoursText)?.groupValues?.getOrNull(1)
  return if (!closing.isNullOrBlank()) "Открыт до $closing" else hoursText
}

private fun estimateDistanceKm(lat: Double?, lng: Double?, fallbackIndex: Int): Double {
  if (lat == null || lng == null) return 0.8 + fallbackIndex * 1.1
  // Approximate distance from central Dushanbe (Rudaki / Somoni)
  val refLat = 38.5731
  val refLng = 68.7864
  val dLat = Math.toRadians(lat - refLat)
  val dLng = Math.toRadians(lng - refLng)
  val a =
    kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
      kotlin.math.cos(Math.toRadians(refLat)) * kotlin.math.cos(Math.toRadians(lat)) *
      kotlin.math.sin(dLng / 2) * kotlin.math.sin(dLng / 2)
  val km = 6371.0 * 2.0 * kotlin.math.asin(kotlin.math.sqrt(a).coerceAtMost(1.0))
  val adjusted = if (km < 0.2) 0.8 + fallbackIndex * 0.6 else km
  return (adjusted * 10.0).roundToInt() / 10.0
}

internal fun ClientMembershipDto.toDomain(index: Int): MembershipPass {
  val isVisits = remainingVisits != null || kind == "visits" || kind == "visits_pack"
  val startMs = parseIsoToDate(startsAt)?.time
  val endMs = parseIsoToDate(endsAt)?.time
  val nowMs = System.currentTimeMillis()

  val primaryValue =
    when {
      isVisits -> "${remainingVisits ?: 0}"
      endMs != null -> {
        val daysLeft = ((endMs - nowMs) / 86_400_000L).coerceAtLeast(0L)
        "$daysLeft дн."
      }
      else -> "∞"
    }

  val progressFraction =
    when {
      isVisits -> ((remainingVisits ?: 0).toFloat() / 12f).coerceIn(0f, 1f)
      startMs != null && endMs != null && endMs > startMs -> {
        ((endMs - nowMs).toFloat() / (endMs - startMs).toFloat()).coerceIn(0f, 1f)
      }
      else -> 0.55f
    }

  val statusText =
    when (status.lowercase()) {
      "active" -> "Активен"
      "frozen" -> "Заморожен"
      "expired" -> "Истёк"
      "cancelled" -> "Отменён"
      else -> status
    }
  val validLabel = if (!endsAt.isNullOrBlank()) "до ${formatIsoShortDate(endsAt)}" else statusText

  return MembershipPass(
    id = id.toString(),
    gymId = companyId.toString(),
    gymName = "Клуб #$companyId",
    branch = typeName,
    tariffName = typeName,
    statusLabel = statusText,
    validUntilLabel = validLabel,
    remainingPrimaryValue = primaryValue,
    remainingLabelType = if (isVisits) PassLimitType.VISITS else PassLimitType.DAYS,
    isHeroDark = index == 0,
    progressFraction = progressFraction,
    shortLabel = "Клуб #$companyId",
    imageRes = defaultGymDrawable(typeName, index),
  )
}

internal fun MembershipRequestDto.toDomain(): MembershipRequest {
  val statusRu =
    when (status.lowercase()) {
      "pending" -> "Ждёт оплаты"
      "paid" -> "Оплачена"
      "cancelled" -> "Отменена"
      "expired" -> "Истекла"
      else -> status
    }
  return MembershipRequest(
    id = id.toString(),
    numberLabel = "Заявка #$id",
    gymName = "Зал #$gymId",
    tariffSummary = "Тариф #$membershipTypeId",
    statusText = statusRu,
    paymentNote = "На кассе зала до ${formatIsoTime(expiresAt)}",
    priceTjs = 0,
  )
}

internal fun MembershipRequestDto.toReceiptRecord(): ReceiptRecord {
  val isPending = status.equals("pending", ignoreCase = true)
  val statusRu =
    when (status.lowercase()) {
      "pending" -> "Ожидает до ${formatIsoTime(expiresAt)}"
      "paid" -> "Оплачена"
      "cancelled" -> "Отменена"
      "expired" -> "Истекла"
      else -> status
    }
  return ReceiptRecord(
    id = "req_$id",
    title = "Заявка #$id · Зал #$gymId",
    badgeText = statusRu,
    amountTjs = null,
    subtitle = "Тариф #$membershipTypeId · до ${formatIsoDateTime(expiresAt)}",
    isPendingRequest = isPending,
    gymId = gymId.toString(),
  )
}

internal fun SaleDto.toReceiptRecord(): ReceiptRecord {
  val methodLabel =
    when (paymentMethod.lowercase()) {
      "cash" -> "Наличные"
      "card_terminal" -> "Терминал"
      "transfer" -> "Перевод"
      else -> paymentMethod
    }
  val firstItemName = items.joinToString(", ") { it.name }.ifBlank { "Покупка" }
  val statusSuffix = if (status.equals("refunded", ignoreCase = true)) " · Возврат" else ""
  return ReceiptRecord(
    id = "sale_$id",
    title = "Чек #$id · $firstItemName",
    badgeText = if (status.equals("refunded", ignoreCase = true)) "Возврат" else null,
    amountTjs = (totalMinor / 100.0).roundToInt(),
    subtitle = "${formatIsoShortDate(paidAt)} · $methodLabel$statusSuffix",
    isPendingRequest = false,
    gymId = companyId.toString(),
  )
}

internal fun ClientVisitDto.toDomain(): VisitRecord {
  val methodRu =
    when (method.lowercase()) {
      "qr" -> "QR зала"
      "client_qr" -> "Мой QR"
      "manual" -> "Вручную"
      else -> method
    }
  return VisitRecord(
    id = id.toString(),
    gymName = "Зал #$gymId",
    timestampLabel = formatIsoDateTime(visitedAt),
    methodLabel = methodRu,
    note = cancelReason,
    isCancelled = status.equals("cancelled", ignoreCase = true),
    gymId = gymId.toString(),
  )
}

internal fun ClassBookingDto.toDomain(): GroupClassBooking {
  val statusRu =
    when (status.lowercase()) {
      "booked" -> "Записан"
      "cancelled" -> "Отменено"
      else -> status
    }
  return GroupClassBooking(
    id = publicId,
    gymId = gymId.toString(),
    title = "Занятие #$sessionId",
    timeLabel = formatIsoDateTime(bookedAt),
    trainerName = "Зал #$gymId",
    roomLabel = statusRu,
    statusText = statusRu,
    backendBookingId = id,
    sessionId = sessionId,
    status = status,
  )
}

@Suppress("UNCHECKED_CAST")
private fun formatWorkingHours(raw: Any?): String {
  if (raw == null) return "—"
  if (raw is Map<*, *>) {
    if (raw.isEmpty()) return "—"
    val first = raw.entries.firstOrNull()
    val value = first?.value?.toString()
    if (!value.isNullOrBlank()) return value
  }
  if (raw is String && raw.isNotBlank()) return raw
  return "—"
}

private fun deriveFilterTags(amenities: List<String>, hasCoords: Boolean): Set<GymFilterTag> {
  val tags = mutableSetOf<GymFilterTag>()
  if (hasCoords) tags += GymFilterTag.NEARBY
  val joined = amenities.joinToString(" ").lowercase()
  if (joined.contains("душ") || joined.contains("shower")) tags += GymFilterTag.SHOWER
  if (joined.contains("парков") || joined.contains("parking")) tags += GymFilterTag.PARKING
  if (joined.contains("групп") || joined.contains("group") || joined.contains("йог") || joined.contains("пилат")) {
    tags += GymFilterTag.GROUP
  }
  if (joined.contains("саун") || joined.contains("sauna")) tags += GymFilterTag.SAUNA
  return tags
}

internal fun PublicGymDto.toDomain(index: Int): Gym {
  val hoursText = formatWorkingHours(workingHours)
  val minPrice = minPriceMinor?.let { (it / 100.0).roundToInt() } ?: 0
  return Gym(
    id = id,
    name = name,
    branch = district ?: "",
    address = address ?: "",
    hours = hoursText,
    openUntil = formatOpenUntil(hoursText),
    distanceKm = estimateDistanceKm(latitude, longitude, index),
    rating = ratingAvg ?: 4.9,
    reviewsCount = reviewsCount,
    minPriceTjs = minPrice,
    amenitiesShort = amenities.joinToString(", "),
    amenities = amenities,
    filterTags = deriveFilterTags(amenities, latitude != null && longitude != null),
    phone = phone ?: "",
    mapXFraction = (0.25f + (index * 0.23f) % 0.55f),
    mapYFraction = (0.28f + (index * 0.19f) % 0.5f),
    imageRes = defaultGymDrawable(name, index),
    imageUrl = photos.firstOrNull(),
    tariffs = emptyList(),
    schedule = emptyList(),
    reviews = emptyList(),
    description = description,
    latitude = latitude,
    longitude = longitude,
    isDetailLoaded = false,
  )
}

internal fun PublicMembershipTypeDto.toDomain(isPrimary: Boolean): GymTariff {
  val parts = mutableListOf<String>()
  if (visitsCount != null) parts += "$visitsCount визитов"
  if (durationDays != null) parts += "$durationDays дн."
  if (validityDays != null) parts += "срок $validityDays дн."
  if (freezeMaxDays > 0) parts += "заморозка $freezeMaxDays дн."
  val startNote = if (startMode == "first_visit") "Старт при первом визите" else "Старт при оплате"
  return GymTariff(
    id = id,
    name = name,
    subtitle = parts.joinToString(" · ").ifBlank { startNote },
    priceTjs = (priceMinor / 100.0).roundToInt(),
    description = "Оплата на кассе зала в течение 24 часов после заявки.",
    isPrimary = isPrimary,
  )
}

internal fun PublicClassSessionDto.toDomain(): GymScheduleItem {
  val trainerLabel = trainer?.name?.let { " · $it" } ?: ""
  return GymScheduleItem(
    id = id,
    title = title,
    subtitle = "${formatIsoDateTime(startsAt)}$trainerLabel",
    spotsLeft = availableSeats,
    booked = false,
    startsAtIso = startsAt,
  )
}

internal fun PublicGymReviewDto.toDomain(): GymReview =
  GymReview(
    id = id,
    author = authorName,
    rating = rating.toDouble(),
    dateLabel = formatIsoShortDate(createdAt),
    comment = comment.orEmpty(),
  )

internal fun PublicGymCardDto.toDomain(
  schedule: List<GymScheduleItem> = emptyList(),
  reviews: List<GymReview> = emptyList(),
  existing: Gym? = null,
): Gym {
  val hoursText = formatWorkingHours(workingHours)
  val tariffsList = membershipTypes.mapIndexed { idx, dto -> dto.toDomain(isPrimary = idx == 0) }
  val minPrice = tariffsList.minOfOrNull { it.priceTjs }
    ?: minPriceMinor?.let { (it / 100.0).roundToInt() }
    ?: existing?.minPriceTjs
    ?: 0
  return Gym(
    id = id,
    name = name,
    branch = district ?: existing?.branch.orEmpty(),
    address = address ?: existing?.address.orEmpty(),
    hours = hoursText,
    openUntil = formatOpenUntil(hoursText),
    distanceKm = existing?.distanceKm ?: estimateDistanceKm(latitude, longitude, 0),
    rating = ratingAvg ?: existing?.rating ?: 4.9,
    reviewsCount = reviewsCount,
    minPriceTjs = minPrice,
    amenitiesShort = amenities.joinToString(", "),
    amenities = amenities,
    filterTags = deriveFilterTags(amenities, latitude != null && longitude != null),
    phone = phone ?: existing?.phone.orEmpty(),
    mapXFraction = existing?.mapXFraction ?: 0.5f,
    mapYFraction = existing?.mapYFraction ?: 0.5f,
    imageRes = existing?.imageRes ?: defaultGymDrawable(name, 0),
    imageUrl = photos.firstOrNull() ?: existing?.imageUrl,
    tariffs = tariffsList,
    schedule = schedule.ifEmpty { existing?.schedule.orEmpty() },
    reviews = reviews.ifEmpty { existing?.reviews.orEmpty() },
    description = description,
    latitude = latitude,
    longitude = longitude,
    isDetailLoaded = true,
  )
}

internal fun ExerciseDto.toDomain(): WorkoutExercise {
  val sets = defaultSets ?: 3
  val reps = defaultReps ?: 10
  return WorkoutExercise(
    id = publicId,
    name = name,
    targetSummary = "${sets}×${reps}",
    previousOneRmKg = null,
    targetSets = sets,
    defaultWeightKg = 0,
    defaultReps = reps,
    completedSets = emptyList(),
    backendExerciseId = id,
    muscleGroup = muscleGroup,
    equipment = equipment ?: "Базовое",
    description = description,
    isPlatform = isPlatform,
    imageRes = defaultExerciseDrawable(muscleGroup),
    imageUrl = imageUrl,
  )
}

internal fun WorkoutPlanDto.toDomain(activeSession: WorkoutSessionDto? = null): WorkoutPlan {
  val setsByExerciseId = activeSession?.sets?.groupBy { it.exerciseId }.orEmpty()
  val mappedExercises =
    items.sortedBy { it.sortOrder }.map { item ->
      val exSets = setsByExerciseId[item.exerciseId].orEmpty().map { s ->
        WorkoutSet(
          number = s.setNumber,
          weightKg = (s.weightGrams / 1000.0).roundToInt(),
          reps = s.reps,
          weightGrams = s.weightGrams,
        )
      }
      val weightGrams = item.targetWeightGrams ?: 0
      val weightKg = (weightGrams / 1000.0).roundToInt()
      val weightSuffix = if (weightGrams > 0) " · ${formatWeightKg(weightGrams)} кг" else ""
      val muscle = item.exercise?.muscleGroup ?: "full_body"
      WorkoutExercise(
        id = item.exercise?.publicId ?: "ex_${item.exerciseId}",
        name = item.exercise?.name ?: "Упражнение #${item.exerciseId}",
        targetSummary = "${item.targetSets}×${item.targetReps}$weightSuffix",
        previousOneRmKg = null,
        targetSets = item.targetSets,
        defaultWeightKg = weightKg,
        defaultReps = item.targetReps,
        completedSets = exSets,
        backendExerciseId = item.exerciseId,
        muscleGroup = muscle,
        equipment = item.exercise?.equipment,
        restSeconds = item.restSeconds ?: 90,
        imageRes = defaultExerciseDrawable(muscle),
        imageUrl = item.exercise?.imageUrl,
        todaySets = exSets.size,
        todayReps = item.targetReps,
        defaultWeightGrams = weightGrams,
      )
    }

  return WorkoutPlan(
    id = publicId,
    planHeader = title,
    sessionTitle = activeSession?.title ?: title,
    dateLabel = activeSession?.startedAt?.let { formatIsoShortDate(it) } ?: "Сегодня",
    durationEstimate = description ?: "${mappedExercises.size} упр. · ${mappedExercises.sumOf { it.targetSets }} подх.",
    exercises = mappedExercises,
    backendPlanId = id,
    level = level,
    description = description,
    isPlatform = isPlatform,
    scheduleDays = scheduleDays,
    isPrimary = isPrimary,
  )
}

internal fun WorkoutSessionDto.toSessionDetail(): WorkoutSessionDetail {
  val grouped =
    sets.groupBy { it.exerciseId }.map { (exId, exSets) ->
      val first = exSets.firstOrNull()
      val mappedSets =
        exSets.sortedBy { it.setNumber }.map { s ->
          WorkoutSet(
            number = s.setNumber,
            weightKg = (s.weightGrams / 1000.0).roundToInt(),
            reps = s.reps,
            weightGrams = s.weightGrams,
          )
        }
      WorkoutSessionExerciseGroup(
        exerciseId = exId,
        exerciseName = first?.exercise?.name ?: "Упражнение #$exId",
        muscleGroup = first?.exercise?.muscleGroup ?: "full_body",
        sets = mappedSets,
        totalVolumeKg = (exSets.sumOf { it.volumeGrams } / 1000.0).roundToInt(),
      )
    }
  val totalVol = (sets.sumOf { it.volumeGrams } / 1000.0).roundToInt()
  return WorkoutSessionDetail(
    id = id,
    title = title,
    dateLabel = formatIsoShortDate(startedAt),
    notes = notes,
    totalSets = sets.size,
    totalVolumeKg = totalVol,
    exercises = grouped,
  )
}

internal fun WorkoutCalendarDto.toDomain(): WorkoutCalendarState =
  WorkoutCalendarState(
    month = month,
    completedDaysCount = completedDaysCount,
    days = days.map { d ->
      WorkoutCalendarDay(
        date = d.date,
        sessionsCount = d.sessionsCount,
        totalSets = d.totalSets,
        visitsCount = d.visitsCount,
      )
    },
    sessions = sessions.map { s ->
      WorkoutCalendarSession(
        id = s.id,
        title = s.title,
        date = s.date,
        setsCount = s.setsCount,
        volumeKg = (s.volumeGrams / 1000.0).roundToInt(),
      )
    },
  )

internal fun ExerciseProgressDto.toOneRmPoints(): List<OneRmPoint> {
  val recent = entries.takeLast(6)
  return recent.mapIndexed { idx, entry ->
    val bestSetOneRm = entry.sets.maxOfOrNull { s ->
      val wKg = s.weightGrams / 1000.0
      (wKg * (1.0 + s.reps / 30.0)).roundToInt()
    } ?: (entry.maxWeightGrams / 1000.0).roundToInt()
    OneRmPoint(
      valueKg = bestSetOneRm,
      isLatest = idx == recent.lastIndex,
    )
  }
}
