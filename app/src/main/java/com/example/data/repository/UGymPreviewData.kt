package com.example.data.repository

import com.example.R
import com.example.domain.model.AppNotification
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
import com.example.domain.model.WorkoutSet

/**
 * Preview & offline fixture dataset matching the uGym Figma screens verbatim.
 */
object UGymPreviewData {
  val userProfile =
    UserProfile(
      id = "user_rustam",
      fullName = "Рустам Саидов",
      firstName = "Рустам",
      email = "rustam.saidov@mail.tj",
      phone = "+992 90 112 45 67",
      emailVerified = true,
      avatarRes = R.drawable.img_avatar_client,
      activeMembershipsCount = 2,
      totalVisitsCount = 9,
      totalReceiptsCount = 3,
    )

  val membershipPasses =
    listOf(
      MembershipPass(
        id = "pass_titan",
        gymId = "gym_titan",
        gymName = "Titan Fitness",
        branch = "Центр",
        tariffName = "Безлимит 30 дней",
        statusLabel = "Активен",
        validUntilLabel = "до 18 янв",
        remainingPrimaryValue = "14 дней",
        remainingLabelType = PassLimitType.DAYS,
        isHeroDark = true,
        progressFraction = 0.52f,
        shortLabel = "Titan",
        imageRes = R.drawable.img_gym_titan,
      ),
      MembershipPass(
        id = "pass_olimp",
        gymId = "gym_olimp",
        gymName = "Олимп Парк",
        branch = "Сино",
        tariffName = "Пакет 12 занятий",
        statusLabel = "Активен",
        validUntilLabel = "до 02 фев",
        remainingPrimaryValue = "5 из 12",
        remainingLabelType = PassLimitType.VISITS,
        isHeroDark = false,
        progressFraction = 0.42f,
        shortLabel = "Олимп",
        imageRes = R.drawable.img_gym_olimp,
      ),
    )

  val pendingRequest =
    MembershipRequest(
      id = "req_408",
      numberLabel = "Заявка #408",
      gymName = "Атлет · Рудаки 42",
      tariffSummary = "12 посещений · срок 45 дней",
      statusText = "Ждёт оплаты",
      paymentNote = "На кассе зала до 19:40",
      priceTjs = 280,
    )

  val upcomingBooking =
    GroupClassBooking(
      id = "book_1",
      gymId = "gym_titan",
      title = "Функциональный тренинг",
      timeLabel = "Сегодня · 19:00",
      trainerName = "Зарина Рахимова",
      roomLabel = "Зал №2",
      statusText = "Записан",
      trainerAvatarRes = R.drawable.img_trainer_zarina,
    )

  val gyms =
    listOf(
      Gym(
        id = "gym_titan",
        name = "Titan Fitness",
        branch = "Центр",
        address = "ул. Бухоро 18",
        hours = "06:30 – 23:00",
        openUntil = "Открыт до 23:00",
        distanceKm = 0.8,
        rating = 4.9,
        reviewsCount = 64,
        minPriceTjs = 350,
        amenitiesShort = "Силовая зона, групповые",
        amenities = listOf("Сауна", "Душевые", "Парковка", "Кондиционер"),
        filterTags = setOf(GymFilterTag.NEARBY, GymFilterTag.SHOWER, GymFilterTag.PARKING, GymFilterTag.GROUP, GymFilterTag.SAUNA),
        phone = "+992 90 400 18 18",
        mapXFraction = 0.42f,
        mapYFraction = 0.36f,
        imageRes = R.drawable.img_gym_titan,
        tariffs =
          listOf(
            GymTariff(
              id = "tar_t1",
              name = "Безлимит · 1 месяц",
              subtitle = "Старт при первом визите · заморозка 7 дн",
              priceTjs = 350,
              description = "Оплата на кассе зала в течение 24 часов после заявки.",
              isPrimary = true,
            ),
            GymTariff(
              id = "tar_t2",
              name = "Дневной · 12 визитов",
              subtitle = "Вход 07:00 – 16:00 · срок 45 дней",
              priceTjs = 240,
              description = null,
              isPrimary = false,
            ),
          ),
        schedule =
          listOf(
            GymScheduleItem(
              id = "sch_1",
              title = "Функциональный тренинг",
              subtitle = "Сегодня, 18:30 · Зарина К.",
              spotsLeft = 4,
              trainerAvatarRes = R.drawable.img_trainer_zarina,
            ),
            GymScheduleItem(
              id = "sch_2",
              title = "Силовая выносливость",
              subtitle = "Завтра, 09:00 · Фарход М.",
              spotsLeft = 7,
              trainerAvatarRes = R.drawable.img_avatar_client,
            ),
          ),
        reviews =
          listOf(
            GymReview(
              id = "rev_1",
              author = "Фарход М.",
              rating = 5.0,
              dateLabel = "14 дек",
              comment = "Чистые раздевалки, новые тренажёры Hammer Strength и быстрый вход по QR-коду.",
            ),
            GymReview(
              id = "rev_2",
              author = "Дилноза С.",
              rating = 4.8,
              dateLabel = "09 дек",
              comment = "Удобное расположение в центре и отличные групповые занятия по вечерам.",
            ),
          ),
      ),
      Gym(
        id = "gym_olimp",
        name = "Олимп Парк",
        branch = "Сино",
        address = "пр. И. Сомони 92",
        hours = "06:30 – 22:30",
        openUntil = "Открыт до 22:30",
        distanceKm = 2.1,
        rating = 4.8,
        reviewsCount = 48,
        minPriceTjs = 240,
        amenitiesShort = "Кардио-зал, пилатес",
        amenities = listOf("Душ", "Сауна", "Групповые"),
        filterTags = setOf(GymFilterTag.NEARBY, GymFilterTag.SHOWER, GymFilterTag.GROUP, GymFilterTag.SAUNA),
        phone = "+992 93 550 92 92",
        mapXFraction = 0.68f,
        mapYFraction = 0.58f,
        imageRes = R.drawable.img_gym_olimp,
        tariffs =
          listOf(
            GymTariff(
              id = "tar_o1",
              name = "Пакет · 12 занятий",
              subtitle = "Любое время · срок 45 дней",
              priceTjs = 240,
              description = "Оплата на кассе зала в течение 24 часов после заявки.",
              isPrimary = true,
            ),
            GymTariff(
              id = "tar_o2",
              name = "Безлимит + Сауна",
              subtitle = "30 дней · без ограничений по времени",
              priceTjs = 390,
              description = null,
              isPrimary = false,
            ),
          ),
        schedule =
          listOf(
            GymScheduleItem(
              id = "sch_o1",
              title = "Пилатес и мобильность",
              subtitle = "Сегодня, 19:30 · Зарина К.",
              spotsLeft = 5,
              trainerAvatarRes = R.drawable.img_trainer_zarina,
            ),
          ),
        reviews =
          listOf(
            GymReview(
              id = "rev_o1",
              author = "Сомон Р.",
              rating = 4.8,
              dateLabel = "11 дек",
              comment = "Много света, просторная кардио-зона и свежий воздух.",
            ),
          ),
      ),
    )

  val visits =
    listOf(
      VisitRecord(
        id = "vis_1",
        gymName = "Titan Fitness · Центр",
        timestampLabel = "17 дек, 19:05",
        methodLabel = "QR зала",
      ),
      VisitRecord(
        id = "vis_2",
        gymName = "Олимп Парк · Сино",
        timestampLabel = "14 дек, 08:40",
        methodLabel = "Мой QR",
      ),
      VisitRecord(
        id = "vis_3",
        gymName = "Titan Fitness · Центр",
        timestampLabel = "10 дек, 18:12",
        methodLabel = "QR зала",
        note = "Ошибка списания — визит возвращён администратором",
        isCancelled = true,
      ),
    )

  val receipts =
    listOf(
      ReceiptRecord(
        id = "rec_408",
        title = "Заявка #408 · Олимп Парк",
        badgeText = "Ожидает 18 ч",
        amountTjs = null,
        subtitle = "Дневной · 12 визитов — оплатите 240 TJS на кассе зала",
        isPendingRequest = true,
      ),
      ReceiptRecord(
        id = "rec_1042",
        title = "Чек #1042 · Titan Fitness",
        badgeText = null,
        amountTjs = 350,
        subtitle = "12 дек · Наличные · Безлимит 1 месяц",
        isPendingRequest = false,
      ),
    )

  val catalogExercises: List<WorkoutExercise> =
    listOf(
      WorkoutExercise(
        id = "ex_bench",
        name = "Жим штанги лёжа",
        targetSummary = "4×8 · 80 кг",
        previousOneRmKg = 95,
        targetSets = 4,
        defaultWeightKg = 80,
        defaultReps = 8,
        completedSets = emptyList(),
        backendExerciseId = 1,
        muscleGroup = "chest",
        equipment = "Штанга",
        isPlatform = true,
        restSeconds = 90,
        imageRes = R.drawable.img_ex_chest,
      ),
      WorkoutExercise(
        id = "ex_dips",
        name = "Отжимания на брусьях",
        targetSummary = "3×12",
        previousOneRmKg = null,
        targetSets = 3,
        defaultWeightKg = 0,
        defaultReps = 12,
        completedSets = emptyList(),
        backendExerciseId = 2,
        muscleGroup = "chest",
        equipment = "Свой вес",
        isPlatform = true,
        restSeconds = 60,
        imageRes = R.drawable.img_ex_chest,
      ),
      WorkoutExercise(
        id = "ex_pulldown",
        name = "Тяга верхнего блока",
        targetSummary = "4×10 · 60 кг",
        previousOneRmKg = null,
        targetSets = 4,
        defaultWeightKg = 60,
        defaultReps = 10,
        completedSets = emptyList(),
        backendExerciseId = 3,
        muscleGroup = "back",
        equipment = "Тренажёр",
        isPlatform = true,
        restSeconds = 75,
        imageRes = R.drawable.img_ex_back,
      ),
      WorkoutExercise(
        id = "ex_barbell_row",
        name = "Тяга штанги в наклоне",
        targetSummary = "4×8 · 65 кг",
        previousOneRmKg = null,
        targetSets = 4,
        defaultWeightKg = 65,
        defaultReps = 8,
        completedSets = emptyList(),
        backendExerciseId = 4,
        muscleGroup = "back",
        equipment = "Штанга",
        isPlatform = true,
        restSeconds = 90,
        imageRes = R.drawable.img_ex_back,
      ),
      WorkoutExercise(
        id = "ex_squat",
        name = "Приседания со штангой",
        targetSummary = "4×8 · 90 кг",
        previousOneRmKg = null,
        targetSets = 4,
        defaultWeightKg = 90,
        defaultReps = 8,
        completedSets = emptyList(),
        backendExerciseId = 5,
        muscleGroup = "legs",
        equipment = "Штанга",
        isPlatform = true,
        restSeconds = 120,
        imageRes = R.drawable.img_ex_legs,
      ),
      WorkoutExercise(
        id = "ex_rdl",
        name = "Румынская тяга",
        targetSummary = "3×10 · 70 кг",
        previousOneRmKg = null,
        targetSets = 3,
        defaultWeightKg = 70,
        defaultReps = 10,
        completedSets = emptyList(),
        backendExerciseId = 6,
        muscleGroup = "legs",
        equipment = "Штанга",
        isPlatform = true,
        restSeconds = 90,
        imageRes = R.drawable.img_ex_legs,
      ),
      WorkoutExercise(
        id = "ex_db_press",
        name = "Жим гантелей сидя",
        targetSummary = "3×12 · 20 кг",
        previousOneRmKg = null,
        targetSets = 3,
        defaultWeightKg = 20,
        defaultReps = 12,
        completedSets = emptyList(),
        backendExerciseId = 7,
        muscleGroup = "shoulders",
        equipment = "Гантели",
        isPlatform = true,
        restSeconds = 75,
        imageRes = R.drawable.img_ex_shoulders,
      ),
      WorkoutExercise(
        id = "ex_lateral_raise",
        name = "Махи гантелями в стороны",
        targetSummary = "4×15 · 10 кг",
        previousOneRmKg = null,
        targetSets = 4,
        defaultWeightKg = 10,
        defaultReps = 15,
        completedSets = emptyList(),
        backendExerciseId = 8,
        muscleGroup = "shoulders",
        equipment = "Гантели",
        isPlatform = true,
        restSeconds = 60,
        imageRes = R.drawable.img_ex_shoulders,
      ),
      WorkoutExercise(
        id = "ex_bicep_curl",
        name = "Подъём гантелей на бицепс",
        targetSummary = "3×12 · 14 кг",
        previousOneRmKg = null,
        targetSets = 3,
        defaultWeightKg = 14,
        defaultReps = 12,
        completedSets = emptyList(),
        backendExerciseId = 9,
        muscleGroup = "arms",
        equipment = "Гантели",
        isPlatform = true,
        restSeconds = 60,
        imageRes = R.drawable.img_ex_arms,
      ),
      WorkoutExercise(
        id = "ex_french_press",
        name = "Французский жим с гантелями",
        targetSummary = "3×12 · 12 кг",
        previousOneRmKg = null,
        targetSets = 3,
        defaultWeightKg = 12,
        defaultReps = 12,
        completedSets = emptyList(),
        backendExerciseId = 10,
        muscleGroup = "arms",
        equipment = "Гантели",
        isPlatform = true,
        restSeconds = 60,
        imageRes = R.drawable.img_ex_arms,
      ),
      WorkoutExercise(
        id = "ex_plank",
        name = "Планка на предплечьях",
        targetSummary = "3×60с",
        previousOneRmKg = null,
        targetSets = 3,
        defaultWeightKg = 0,
        defaultReps = 60,
        completedSets = emptyList(),
        backendExerciseId = 11,
        muscleGroup = "core",
        equipment = "Свой вес",
        isPlatform = true,
        restSeconds = 45,
        repsLabel = "60с",
        imageRes = R.drawable.img_ex_core,
      ),
      WorkoutExercise(
        id = "ex_cable_crunch",
        name = "Скручивания на верхнем блоке",
        targetSummary = "3×15 · 25 кг",
        previousOneRmKg = null,
        targetSets = 3,
        defaultWeightKg = 25,
        defaultReps = 15,
        completedSets = emptyList(),
        backendExerciseId = 12,
        muscleGroup = "core",
        equipment = "Тренажёр",
        isPlatform = true,
        restSeconds = 45,
        imageRes = R.drawable.img_ex_core,
      ),
    )

  val workoutPlan =
    WorkoutPlan(
      id = "plan_strength",
      planHeader = "Силовая база",
      sessionTitle = "Силовая база",
      dateLabel = "19 дек",
      durationEstimate = "3 упр. · 11 подх.",
      scheduleDays = listOf("Пн", "Ср", "Пт"),
      isPrimary = true,
      exercises =
        listOf(
          WorkoutExercise(
            id = "ex_bench",
            name = "Жим штанги лёжа",
            targetSummary = "4×8 · 75 кг",
            previousOneRmKg = 95,
            targetSets = 4,
            defaultWeightKg = 80,
            defaultReps = 8,
            backendExerciseId = 1,
            muscleGroup = "chest",
            equipment = "Штанга",
            restSeconds = 90,
            imageRes = R.drawable.img_ex_chest,
            completedSets =
              listOf(
                WorkoutSet(number = 1, weightKg = 75, reps = 10),
                WorkoutSet(number = 2, weightKg = 80, reps = 8),
                WorkoutSet(number = 3, weightKg = 80, reps = 8),
              ),
          ),
          WorkoutExercise(
            id = "ex_pulldown",
            name = "Тяга верхнего блока",
            targetSummary = "4×10 · 60 кг",
            previousOneRmKg = null,
            targetSets = 4,
            defaultWeightKg = 60,
            defaultReps = 10,
            backendExerciseId = 3,
            muscleGroup = "back",
            equipment = "Тренажёр",
            restSeconds = 75,
            imageRes = R.drawable.img_ex_back,
            completedSets = emptyList(),
          ),
          WorkoutExercise(
            id = "ex_db_press",
            name = "Жим гантелей сидя",
            targetSummary = "3×12 · 20 кг",
            previousOneRmKg = null,
            targetSets = 3,
            defaultWeightKg = 20,
            defaultReps = 12,
            backendExerciseId = 7,
            muscleGroup = "shoulders",
            equipment = "Гантели",
            restSeconds = 75,
            imageRes = R.drawable.img_ex_shoulders,
            completedSets = emptyList(),
          ),
        ),
    )

  val workoutPlans: List<WorkoutPlan> =
    listOf(
      workoutPlan,
      WorkoutPlan(
        id = "plan_upper_core",
        planHeader = "Верх тела и кор",
        sessionTitle = "Верх тела и кор",
        dateLabel = "Вт, Чт",
        durationEstimate = "4 упр. · 14 подх.",
        scheduleDays = listOf("Вт", "Чт"),
        isPrimary = false,
        exercises =
          listOf(
            catalogExercises[1],
            catalogExercises[3],
            catalogExercises[8],
            catalogExercises[10],
          ),
      ),
      WorkoutPlan(
        id = "plan_cardio",
        planHeader = "Кардио и выносливость",
        sessionTitle = "Кардио и выносливость",
        dateLabel = "Сб",
        durationEstimate = "3 упр. · 9 подх.",
        scheduleDays = listOf("Сб"),
        isPrimary = false,
        exercises =
          listOf(
            catalogExercises[4].copy(targetSets = 3),
            catalogExercises[10],
            catalogExercises[11],
          ),
      ),
    )

  val workoutCalendar =
    WorkoutCalendarState(
      month = "2026-12",
      completedDaysCount = 9,
      days =
        listOf(
          WorkoutCalendarDay("2026-12-02", 1, 11, 1),
          WorkoutCalendarDay("2026-12-04", 1, 12, 1),
          WorkoutCalendarDay("2026-12-07", 1, 11, 1),
          WorkoutCalendarDay("2026-12-09", 1, 14, 1),
          WorkoutCalendarDay("2026-12-11", 1, 11, 1),
          WorkoutCalendarDay("2026-12-14", 1, 12, 1),
          WorkoutCalendarDay("2026-12-16", 1, 11, 1),
          WorkoutCalendarDay("2026-12-17", 1, 14, 1),
          WorkoutCalendarDay("2026-12-19", 1, 11, 1),
        ),
      sessions =
        listOf(
          WorkoutCalendarSession(101, "Силовая база", "2026-12-17", 11, 5840),
          WorkoutCalendarSession(102, "Верх тела и кор", "2026-12-16", 14, 4320),
          WorkoutCalendarSession(103, "Силовая база", "2026-12-14", 11, 5610),
        ),
    )

  val oneRmHistory =
    listOf(
      OneRmPoint(82),
      OneRmPoint(85),
      OneRmPoint(88),
      OneRmPoint(90),
      OneRmPoint(92),
      OneRmPoint(95, isLatest = true),
    )

  val notifications =
    listOf(
      AppNotification(
        id = "not_1",
        title = "Запись подтверждена",
        body = "Функциональный тренинг сегодня в 19:00 · Зал №2 с Зариной Рахимовой.",
        timeLabel = "15 мин назад",
        isUnread = true,
      ),
      AppNotification(
        id = "not_2",
        title = "Заявка #408 ожидает оплаты",
        body = "Атлет · Рудаки 42 — оплатите 280 TJS на кассе зала до 19:40.",
        timeLabel = "Вчера",
        isUnread = false,
      ),
    )
}
