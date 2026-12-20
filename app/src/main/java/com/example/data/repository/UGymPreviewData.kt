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
import com.example.domain.model.WorkoutExercise
import com.example.domain.model.WorkoutPlan
import com.example.domain.model.WorkoutSet

/**
 * Isolated design fixture dataset matching the Stitch HTML artifacts verbatim.
 * Used when [com.example.data.api.ApiConfig.BASE_URL] is empty so every screen
 * renders faithfully out-of-the-box before live API wiring.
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
      totalVisitsCount = 19,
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
      paymentNote = "Оплата на кассе зала до 19:40",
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
        hours = "07:00–23:00",
        openUntil = "Открыто до 23:00",
        distanceKm = 0.8,
        rating = 4.9,
        reviewsCount = 64,
        minPriceTjs = 350,
        amenitiesShort = "Силовая зона, душ, парковка, групповые",
        amenities = listOf("Сауна", "Душевые", "Парковка", "Кондиционер"),
        filterTags = setOf(GymFilterTag.NEARBY, GymFilterTag.SHOWER, GymFilterTag.PARKING, GymFilterTag.GROUP),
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
              description = "Оплата наличными или терминалом на кассе зала в течение 24 часов после заявки.",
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
        hours = "06:30–22:30",
        openUntil = "Открыто до 22:30",
        distanceKm = 2.1,
        rating = 4.8,
        reviewsCount = 48,
        minPriceTjs = 240,
        amenitiesShort = "Кардио-зал, сауна, пилатес, душ",
        amenities = listOf("Кардио-зал", "Сауна", "Пилатес", "Душевые"),
        filterTags = setOf(GymFilterTag.SHOWER, GymFilterTag.GROUP),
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
              description = "Оплата наличными или терминалом на кассе зала в течение 24 часов после заявки.",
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

  val workoutPlan =
    WorkoutPlan(
      id = "plan_strength",
      planHeader = "Силовая база 3×/нед",
      sessionTitle = "День А · Грудь и спина",
      dateLabel = "18 дек",
      durationEstimate = "5 упражнений · ~55 минут",
      exercises =
        listOf(
          WorkoutExercise(
            id = "ex_bench",
            name = "Жим штанги лёжа",
            targetSummary = "4 × 8 · 80 кг",
            previousOneRmKg = 95,
            targetSets = 4,
            defaultWeightKg = 80,
            defaultReps = 8,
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
            targetSummary = "4 × 10 · 65 кг",
            previousOneRmKg = null,
            targetSets = 4,
            defaultWeightKg = 65,
            defaultReps = 10,
            completedSets = emptyList(),
          ),
          WorkoutExercise(
            id = "ex_db_press",
            name = "Жим гантелей сидя",
            targetSummary = "3 × 12 · 20 кг",
            previousOneRmKg = null,
            targetSets = 3,
            defaultWeightKg = 20,
            defaultReps = 12,
            completedSets = emptyList(),
          ),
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
