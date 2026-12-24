package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Calendar
import java.util.Locale

enum class AppLanguage(val code: String, val displayLabel: String, val apiCode: String) {
  RU("RU", "Русский", "ru"),
  TJ("TJ", "Тоҷикӣ", "tg"),
}

interface UGymStrings {

  // Navigation
  val navHome: String
  val navGyms: String
  val navCheckIn: String
  val navDiary: String
  val navProfile: String
  // Auth
  val guestCatalog: String
  val authWelcome: String
  val authSubtitle: String
  val tabLogin: String
  val tabRegister: String
  val tabOtp: String
  val labelEmailOrPhone: String
  val labelPassword: String
  val forgotPassword: String
  val btnSignIn: String
  val labelFullName: String
  val labelEmailOtp: String
  val labelBirthDate: String
  val pdpaConsent: String
  val btnCreateAccount: String
  val otpTitle: String
  val otpSentPrefix: String
  val btnConfirmEmail: String
  val resendIn: String
  val confirmLater: String
  val authFooterCashNote: String
  val otpResendAction: String
  // Home
  val todayDate: String
  val greetingPrefix: String
  val visitsMonthPillSuffix: String
  val myMembershipTitle: String
  val pendingRequestTitle: String
  val upcomingClassTitle: String
  val scheduleLink: String
  val tariffLabel: String
  val remainingLabel: String
  val remainingVisitsLabel: String
  val btnGymScanner: String
  val btnMyQr: String
  val btnCheckInQr: String
  val findGymTitle: String
  val gymsNearbySuffix: String
  val statusActive: String
  val statusAwaitingPayment: String
  val statusBooked: String
  val notificationsTitle: String
  // Gyms
  val gymsCitySubtitle: String
  val gymsCatalogTitle: String
  val mapButton: String
  val listButton: String
  val searchHint: String
  val filterNearby: String
  val filterShower: String
  val filterParking: String
  val filterGroup: String
  val filterSauna: String
  val membershipPriceLabel: String
  val detailsButton: String
  val noGymsFound: String
  val clearFilters: String
  // Gym Detail
  val routeButton: String
  val shareButton: String
  val popularBadge: String
  val tabTariffs: String
  val tabSchedule: String
  val tabReviews: String
  val btnSubmitRequest: String
  val btnRequestCreated: String
  val btnBookClass: String
  val btnClassBooked: String
  val cashNoteDetail: String
  val reviewsSuffix: String
  val seatsLeftSuffix: String
  // QR Check-In
  val checkInSubtitle: String
  val checkInTitle: String
  val historyButton: String
  val tabMyQr: String
  val tabScanner: String
  val qrUpdatesLabel: String
  val qrRefreshButton: String
  val qrHelpText: String
  val scannerHint: String
  val scannerSimulateBtn: String
  val checkInSuccessTitle: String
  // Diary & Exercise Catalog
  val diaryPlanPrefix: String
  val diaryTitle: String
  val newPlanButton: String
  val nextByPlan: String
  val startWorkoutBtn: String
  val startLiveWorkoutBtn: String
  val saveMarksBtn: String
  val exerciseCatalogTitle: String
  val exerciseCatalogSubtitle: String
  val exerciseCatalogCardSubtitle: String
  val customExerciseBtn: String
  val searchExerciseHint: String
  val addToPlanBtn: String
  val selectedBtn: String
  val selectedForPlanLabel: String
  val confirmAddToPlanBtn: String
  val oneRmTitle: String
  val epleyFormula: String
  val bestSetPrefix: String
  val createPlanTitle: String
  val editPlanTitle: String
  val planNameLabel: String
  val saveButton: String
  val cancelButton: String
  val diaryTabToday: String
  val diaryTabPrograms: String
  val diaryTabHistory: String
  val diaryThisWeek: String
  val diaryWorkoutsComposition: String
  val diaryDoneWord: String
  val diaryStatExercises: String
  val diaryStatSets: String
  val diaryStatTime: String
  val diaryMinShort: String
  val diaryCatalogShortTitle: String
  val diaryCatalogShortSub: String
  val diaryCustomShortTitle: String
  val diaryCustomShortSub: String
  val diaryTabPlans: String
  val diaryTabCalendar: String
  val activePlanBadge: String
  val otherPlansTitle: String
  val todayProgressLabel: String
  val setsShort: String
  val exercisesShort: String
  val markSetBtn: String
  val resetSetBtn: String
  val setEditPrefix: String
  val lastTimePrefix: String
  val workoutNoteHint: String
  val unsavedMarksHint: String
  val makeActivePlanBtn: String
  val deactivatePlanAction: String
  val deletePlanAction: String
  val deletePlanConfirmTitle: String
  val calendarPeriodLabel: String
  val calendarWorkoutsTitle: String
  val calendarEmptyPeriod: String
  val calendarApplyBtn: String
  val sessionDetailTitle: String
  val sessionNoDetails: String
  val planExercisesHeader: String
  val addExerciseHeader: String
  val createCustomExerciseBtn: String
  val trainingDaysLabel: String
  val allMusclesChip: String
  // Live Workout
  val liveRunning: String
  val syncedLabel: String
  val restTimerLabel: String
  val addSetBtn: String
  val fromCatalogLink: String
  val targetPrefix: String
  val openButton: String
  val hideButton: String
  val tonnageLabel: String
  val finishWorkoutBtn: String
  val finishShortBtn: String
  val workoutFinishedTitle: String
  val weightKgLabel: String
  val repsLabel: String
  val kgUnit: String
  val repsShort: String
  // Profile
  val profileTitle: String
  val emailVerified: String
  val emailUnverified: String
  val statMemberships: String
  val statVisits: String
  val statReceipts: String
  val secMyMemberships: String
  val secRequestsPurchases: String
  val secMyBookings: String
  val secVisitHistory: String
  val prefLanguage: String
  val prefTheme: String
  val prefThemeDark: String
  val prefThemeLight: String
  val prefPush: String
  val prefPushDesc: String
  val btnLogout: String
  val btnDeleteAccount: String
  val deleteAccountTitle: String
  val deleteAccountDesc: String
  val logoutConfirmTitle: String
  // Visits
  val visitsTitle: String
  val visitsMonth: String
  val allGymsChip: String
  val paidLabel: String
  val tabVisits: String
  val tabReceipts: String
  val statusCredited: String
  val statusCancelled: String
  val closeButton: String
  // Common / shared additions
  val backContentDescription: String
  val clearSearchQuery: String
  val showPassword: String
  val hidePassword: String
  val retryButton: String
  val notificationsEmpty: String
  val feedbackSuccessTitle: String
  val feedbackErrorTitle: String
  val feedbackWarningTitle: String
  val feedbackInfoTitle: String
  val currencyTjs: String
  val kmUnit: String
  val fromPricePrefix: String
  val priceOnRequest: String
  val districtPrefix: String
  val distanceFromYouSuffix: String
  val callGymDesc: String
  val ratingDescPrefix: String
  val mapApproxBanner: String
  val clearSearchBtn: String
  val noExercisesFound: String
  val confirmActionBtn: String
  val discardChangesTitle: String
  val discardChangesDesc: String
  val leaveBtn: String
  val stayBtn: String
  // Auth additions
  val labelPhoneOptional: String
  val labelNewPassword: String
  val passwordMinHint: String
  val btnResetPassword: String
  val emailVerifyTitle: String
  val placeholderFullName: String
  val labelEmail: String
  val authErrorEmptyFields: String
  val authErrorInvalidEmail: String
  val authErrorShortPassword: String
  val authErrorPdpaRequired: String
  val authErrorInvalidDate: String
  // Home additions
  val noActivePassesTitle: String
  val noActivePassesDesc: String
  val openGymsCatalogBtn: String
  val chooseProgramTitle: String
  val chooseProgramSub: String
  val todayExercisesPrefix: String
  // QR additions
  val qrNoPassTitle: String
  val qrNoPassDesc: String
  val qrRemainingPrefix: String
  val qrErrorRefresh: String
  val qrCameraPermissionTitle: String
  val qrCameraPermissionDesc: String
  val qrGrantPermissionBtn: String
  val qrOpenSettingsBtn: String
  val qrFlashOn: String
  val qrFlashOff: String
  val qrCodeContentDesc: String
  // GymDetail additions
  val confirmRequestTitle: String
  val confirmRequestDesc: String
  val openInRequestsBtn: String
  val cancelBookingBtn: String
  val cancelBookingConfirmTitle: String
  val noSpotsLeftBtn: String
  val emptyTariffsText: String
  val emptyScheduleText: String
  val emptyReviewsText: String
  val leaveReviewBtn: String
  val reviewRatingLabel: String
  val reviewCommentLabel: String
  val reviewCommentHint: String
  val reviewSubmitBtn: String
  val openMapError: String
  val openDialerError: String
  val shareError: String
  val aboutGymTitle: String
  // Visits additions
  val emptyVisitsText: String
  val emptyReceiptsText: String
  val showAllGymsBtn: String
  val refundBadge: String
  val filterByGymDesc: String
  val visitDetailsTitle: String
  val receiptDetailsTitle: String
  // Diary additions
  val noActivePlanTitle: String
  val noActivePlanSubtitle: String
  val chooseProgramBtn: String
  val createFirstPlanBtn: String
  val weekWorkoutsOfSuffix: String
  val streakWeeksSuffix: String
  val noProgramsYetTitle: String
  val noProgramsYetDesc: String
  val selectPeriodTitle: String
  val createCustomExerciseTitle: String
  val customExerciseNameLabel: String
  val customExerciseNameHint: String
  val customExerciseEquipmentLabel: String
  val customExerciseEquipmentHint: String
  val customExerciseMuscleLabel: String
  val quickAddSubtitle: String
  val planNameRequiredError: String
  val alreadyInPlanBadge: String
  val foundCountPrefix: String
  val tapToSelectHint: String
  val createWithQueryPrefix: String
  val customBadge: String
  val collapseWorkoutDesc: String
  val finishWorkoutConfirmTitle: String
  val discardEmptyWorkoutBtn: String
  val continueWorkoutBtn: String
  val editSetTitle: String
  val deleteSetBtn: String
  val addPlanSetBtn: String
  val photoBtn: String
  val restPrefix: String
  val secShort: String
  val colSet: String
  val colPrev: String
  val colWeight: String
  val colReps: String
  val colDone: String
  val setCompletedDesc: String
  val currentSetSuffix: String
  val prevPrefix: String
  val logSetBtnPrefix: String
  val decreaseLabel: String
  val increaseLabel: String
  val pauseTimerDesc: String
  val startTimerDesc: String
  val offlineBadge: String
  val syncingBadge: String
  val returnToWorkoutLabel: String
  val liveEmptyExercises: String
  // Profile additions
  val editProfileTitle: String
  val editProfileDesc: String
  val profilePhotoSection: String
  val changePhotoBtn: String
  val removePhotoBtn: String
  val removePhotoConfirmTitle: String
  val viewPhotoBtn: String
  val editProfileAction: String
  val phoneFieldLabel: String
  val phoneFieldHint: String
  val invalidPhoneError: String
  val activityTitle: String
  val activitySubtitleSuffix: String
  val activityLess: String
  val activityMore: String
  val activityRest: String
  val activityNoDataHint: String
  val cropPhotoTitle: String
  val cropResetDesc: String
  val cropDecodeError: String
  val cropDoneBtn: String
  val confirmLogoutDesc: String
  val pickAnotherPhotoBtn: String
  val workoutHistoryTooltip: String
  val calendarPresetsWeek: String
  val calendarPresetsMonth: String
  val calendarPresetsQuarter: String
}

val StringsRu: UGymStrings = object : UGymStrings {

  override val navHome = "Главная"
  override val navGyms = "Залы"
  override val navCheckIn = "Чекин"
  override val navDiary = "Дневник"
  override val navProfile = "Профиль"
  override val guestCatalog = "Гостевой каталог"
  override val authWelcome = "Добро пожаловать"
  override val authSubtitle = "Единый вход для ваших абонементов, QR-чекина и дневника тренировок."
  override val tabLogin = "Вход"
  override val tabRegister = "Регистрация"
  override val tabOtp = "Email OTP"
  override val labelEmailOrPhone = "Email или телефон"
  override val labelPassword = "Пароль"
  override val forgotPassword = "Забыли пароль?"
  override val btnSignIn = "Войти в аккаунт"
  override val labelFullName = "Имя и фамилия"
  override val labelEmailOtp = "Email (для OTP-подтверждения)"
  override val labelBirthDate = "Дата рождения (18+)"
  override val pdpaConsent = "Я согласен на обработку персональных данных и подтверждаю возраст старше 18 лет"
  override val btnCreateAccount = "Создать аккаунт"
  override val otpTitle = "Подтверждение email"
  override val otpSentPrefix = "Отправили 6-значный код на"
  override val btnConfirmEmail = "Подтвердить email"
  override val resendIn = "Повтор через"
  override val confirmLater = "Подтвердить позже"
  override val authFooterCashNote = "Оплата абонементов — на кассе зала без привязки карт"
  override val otpResendAction = "Отправить код снова"
  override val todayDate = "Суббота, 19 дек"
  override val greetingPrefix = "Привет,"
  override val visitsMonthPillSuffix = "визитов в дек"
  override val myMembershipTitle = "Мой абонемент"
  override val pendingRequestTitle = "Заявка на абонемент"
  override val upcomingClassTitle = "Ближайшая запись"
  override val scheduleLink = "Расписание"
  override val tariffLabel = "Тариф"
  override val remainingLabel = "Осталось"
  override val remainingVisitsLabel = "Остаток визитов"
  override val btnGymScanner = "Сканер зала"
  override val btnMyQr = "Мой QR"
  override val btnCheckInQr = "Отметиться по QR"
  override val findGymTitle = "Найти зал"
  override val gymsNearbySuffix = "зала рядом"
  override val statusActive = "Активен"
  override val statusAwaitingPayment = "Ждёт оплаты"
  override val statusBooked = "Записан"
  override val notificationsTitle = "Уведомления"
  override val gymsCitySubtitle = "Душанбе · 12 клубов"
  override val gymsCatalogTitle = "Залы"
  override val mapButton = "Карта"
  override val listButton = "Список"
  override val searchHint = "Название зала или район..."
  override val filterNearby = "Рядом"
  override val filterShower = "Душ"
  override val filterParking = "Парковка"
  override val filterGroup = "Групповые"
  override val filterSauna = "Сауна"
  override val membershipPriceLabel = "Абонемент"
  override val detailsButton = "Подробнее"
  override val noGymsFound = "Залы по вашему запросу не найдены"
  override val clearFilters = "Сбросить фильтры"
  override val routeButton = "Маршрут"
  override val shareButton = "Поделиться"
  override val popularBadge = "Популярный"
  override val tabTariffs = "Тарифы"
  override val tabSchedule = "Расписание"
  override val tabReviews = "Отзывы"
  override val btnSubmitRequest = "Оформить заявку"
  override val btnRequestCreated = "Заявка создана · 24ч на оплату"
  override val btnBookClass = "Записаться"
  override val btnClassBooked = "Вы записаны"
  override val cashNoteDetail = "Оплата на кассе зала в течение 24 часов после заявки."
  override val reviewsSuffix = "отзыва"
  override val seatsLeftSuffix = "места"
  override val checkInSubtitle = "Вход в зал"
  override val checkInTitle = "QR-чекин"
  override val historyButton = "История"
  override val tabMyQr = "Мой QR-код"
  override val tabScanner = "Сканер зала"
  override val qrUpdatesLabel = "Код обновляется каждые 60 сек"
  override val qrRefreshButton = "Обновить код"
  override val qrHelpText = "Покажите этот код администратору на стойке или приложите к сканеру турникета."
  override val scannerHint = "Наведите камеру на экран QR-стойки на ресепшне зала"
  override val scannerSimulateBtn = "Выполнить тестовый чекин"
  override val checkInSuccessTitle = "Визит успешно отмечен"
  override val diaryPlanPrefix = "План:"
  override val diaryTitle = "Дневник"
  override val newPlanButton = "План"
  override val nextByPlan = "Далее по плану"
  override val startWorkoutBtn = "Начать тренировку"
  override val startLiveWorkoutBtn = "Начать живую тренировку"
  override val saveMarksBtn = "Сохранить отметки в дневник"
  override val exerciseCatalogTitle = "Справочник упражнений"
  override val exerciseCatalogSubtitle = "Базовые движения · все группы мышц"
  override val exerciseCatalogCardSubtitle = "Базовые с фото · все группы мышц и свои"
  override val customExerciseBtn = "Своё"
  override val searchExerciseHint = "Поиск упражнения или мышцы..."
  override val addToPlanBtn = "В план"
  override val selectedBtn = "Выбрано"
  override val selectedForPlanLabel = "Выбрано для плана"
  override val confirmAddToPlanBtn = "Добавить в план"
  override val oneRmTitle = "Расчётный 1RM · Жим лёжа"
  override val epleyFormula = "по формуле Эпли"
  override val bestSetPrefix = "Лучший:"
  override val createPlanTitle = "Новый план тренировок"
  override val editPlanTitle = "Редактировать план"
  override val planNameLabel = "Название плана"
  override val saveButton = "Сохранить"
  override val cancelButton = "Отмена"
  override val diaryTabToday = "Сегодня"
  override val diaryTabPrograms = "Программы"
  override val diaryTabHistory = "История"
  override val diaryThisWeek = "Эта неделя"
  override val diaryWorkoutsComposition = "Состав тренировки"
  override val diaryDoneWord = "готово"
  override val diaryStatExercises = "Упражнений"
  override val diaryStatSets = "Подходов"
  override val diaryStatTime = "Время"
  override val diaryMinShort = "мин"
  override val diaryCatalogShortTitle = "Справочник"
  override val diaryCatalogShortSub = "Базовые с фото"
  override val diaryCustomShortTitle = "Своё упражнение"
  override val diaryCustomShortSub = "Фото и добавление"
  override val diaryTabPlans = "Мои планы"
  override val diaryTabCalendar = "Календарь"
  override val activePlanBadge = "Активный план"
  override val otherPlansTitle = "Другие планы"
  override val todayProgressLabel = "Прогресс сегодня"
  override val setsShort = "подх."
  override val exercisesShort = "упр."
  override val markSetBtn = "Отметить"
  override val resetSetBtn = "Сбросить"
  override val setEditPrefix = "Подход"
  override val lastTimePrefix = "Прошлый раз:"
  override val workoutNoteHint = "Заметка к тренировке (необязательно)..."
  override val unsavedMarksHint = "Есть несохранённые отметки"
  override val makeActivePlanBtn = "Сделать активным планом"
  override val deactivatePlanAction = "Снять с активных"
  override val deletePlanAction = "Удалить"
  override val deletePlanConfirmTitle = "Удалить план?"
  override val calendarPeriodLabel = "Выбранный период"
  override val calendarWorkoutsTitle = "Тренировки за период"
  override val calendarEmptyPeriod = "За выбранный период тренировок нет"
  override val calendarApplyBtn = "Применить"
  override val sessionDetailTitle = "Детали тренировки"
  override val sessionNoDetails = "Подробные подходы для этой записи отсутствуют"
  override val planExercisesHeader = "Упражнения в плане"
  override val addExerciseHeader = "Добавить упражнение"
  override val createCustomExerciseBtn = "Создать своё"
  override val trainingDaysLabel = "Дни тренировок"
  override val allMusclesChip = "Все"
  override val liveRunning = "идёт"
  override val syncedLabel = "Синхр."
  override val restTimerLabel = "Отдых между подходами"
  override val addSetBtn = "Добавить подход"
  override val fromCatalogLink = "Из справочника"
  override val targetPrefix = "План:"
  override val openButton = "Открыть"
  override val hideButton = "Свернуть"
  override val tonnageLabel = "Выполнено · тоннаж"
  override val finishWorkoutBtn = "Завершить тренировку"
  override val finishShortBtn = "Завершить"
  override val workoutFinishedTitle = "Тренировка завершена"
  override val weightKgLabel = "Вес (кг)"
  override val repsLabel = "Повторы"
  override val kgUnit = "кг"
  override val repsShort = "повт."
  override val profileTitle = "Профиль"
  override val emailVerified = "Email подтверждён"
  override val emailUnverified = "Не подтверждён"
  override val statMemberships = "Абонемента"
  override val statVisits = "Визитов"
  override val statReceipts = "Чека"
  override val secMyMemberships = "Мои абонементы"
  override val secRequestsPurchases = "Заявки и покупки"
  override val secMyBookings = "Мои записи на занятия"
  override val secVisitHistory = "История посещений"
  override val prefLanguage = "Язык интерфейса"
  override val prefTheme = "Тема оформления"
  override val prefThemeDark = "Тёмная тема"
  override val prefThemeLight = "Светлая тема"
  override val prefPush = "Push-уведомления"
  override val prefPushDesc = "Занятия, заявки и окончание срока"
  override val btnLogout = "Выйти из аккаунта"
  override val btnDeleteAccount = "Удалить аккаунт"
  override val deleteAccountTitle = "Удалить аккаунт?"
  override val deleteAccountDesc = "Все локальные данные тренировок и активная сессия будут сброшены. Вы уверены?"
  override val logoutConfirmTitle = "Выйти из аккаунта?"
  override val visitsTitle = "Визиты и чеки"
  override val visitsMonth = "Декабрь 2026"
  override val allGymsChip = "Все залы"
  override val paidLabel = "оплачено"
  override val tabVisits = "Визиты"
  override val tabReceipts = "Чеки и заявки"
  override val statusCredited = "Зачтён"
  override val statusCancelled = "Отменён"
  override val closeButton = "Закрыть"
  override val backContentDescription = "Назад"
  override val clearSearchQuery = "Очистить поиск"
  override val showPassword = "Показать пароль"
  override val hidePassword = "Скрыть пароль"
  override val retryButton = "Повторить"
  override val notificationsEmpty = "Пока нет уведомлений"
  override val feedbackSuccessTitle = "Готово"
  override val feedbackErrorTitle = "Ошибка"
  override val feedbackWarningTitle = "Внимание"
  override val feedbackInfoTitle = "Уведомление"
  override val currencyTjs = "TJS"
  override val kmUnit = "км"
  override val fromPricePrefix = "от"
  override val priceOnRequest = "Уточняйте в зале"
  override val districtPrefix = "Район"
  override val distanceFromYouSuffix = "км от вас"
  override val callGymDesc = "Позвонить в зал"
  override val ratingDescPrefix = "Рейтинг"
  override val mapApproxBanner = "Примерное расположение залов"
  override val clearSearchBtn = "Очистить поиск"
  override val noExercisesFound = "Упражнения по вашему запросу не найдены"
  override val confirmActionBtn = "Подтвердить"
  override val discardChangesTitle = "Выйти без сохранения?"
  override val discardChangesDesc = "Несохранённые изменения будут потеряны."
  override val leaveBtn = "Выйти"
  override val stayBtn = "Остаться"
  override val labelPhoneOptional = "Телефон (необязательно)"
  override val labelNewPassword = "Новый пароль"
  override val passwordMinHint = "Минимум 8 символов"
  override val btnResetPassword = "Сбросить пароль"
  override val emailVerifyTitle = "Подтверждение email"
  override val placeholderFullName = "Введите имя и фамилию"
  override val labelEmail = "Email"
  override val authErrorEmptyFields = "Заполните все обязательные поля"
  override val authErrorInvalidEmail = "Введите корректный email"
  override val authErrorShortPassword = "Пароль должен быть не менее 8 символов"
  override val authErrorPdpaRequired = "Подтвердите согласие на обработку данных и возраст 18+"
  override val authErrorInvalidDate = "Укажите дату рождения в формате ГГГГ-ММ-ДД (18+)"
  override val noActivePassesTitle = "Нет активных абонементов"
  override val noActivePassesDesc = "Выберите зал в каталоге и оформите заявку — оплата на кассе зала"
  override val openGymsCatalogBtn = "Открыть каталог залов"
  override val chooseProgramTitle = "Выбрать программу"
  override val chooseProgramSub = "Создайте или выберите план"
  override val todayExercisesPrefix = "Сегодня"
  override val qrNoPassTitle = "Нет активного абонемента"
  override val qrNoPassDesc = "Оформите абонемент в каталоге залов, чтобы получить QR-пропуск для входа."
  override val qrRemainingPrefix = "осталось"
  override val qrErrorRefresh = "Не удалось обновить QR-код"
  override val qrCameraPermissionTitle = "Нужен доступ к камере"
  override val qrCameraPermissionDesc = "Разрешите доступ к камере, чтобы сканировать QR-код на стойке зала."
  override val qrGrantPermissionBtn = "Разрешить камеру"
  override val qrOpenSettingsBtn = "Открыть настройки"
  override val qrFlashOn = "Включить фонарик"
  override val qrFlashOff = "Выключить фонарик"
  override val qrCodeContentDesc = "QR-код для входа в зал"
  override val confirmRequestTitle = "Подтвердить заявку?"
  override val confirmRequestDesc = "Оплата на кассе зала в течение 24 часов после оформления."
  override val openInRequestsBtn = "Открыть в заявках"
  override val cancelBookingBtn = "Отменить запись"
  override val cancelBookingConfirmTitle = "Отменить запись на занятие?"
  override val noSpotsLeftBtn = "Мест нет"
  override val emptyTariffsText = "Пока нет доступных тарифов"
  override val emptyScheduleText = "На ближайшее время занятий нет"
  override val emptyReviewsText = "Пока нет отзывов — станьте первым"
  override val leaveReviewBtn = "Оставить отзыв"
  override val reviewRatingLabel = "Ваша оценка"
  override val reviewCommentLabel = "Комментарий"
  override val reviewCommentHint = "Расскажите о зале, оборудовании и тренерах..."
  override val reviewSubmitBtn = "Отправить отзыв"
  override val openMapError = "Не найдено приложение карт"
  override val openDialerError = "Не найдено приложение для звонков"
  override val shareError = "Не удалось открыть меню отправки"
  override val aboutGymTitle = "О зале"
  override val emptyVisitsText = "Посещений пока нет"
  override val emptyReceiptsText = "Чеков и заявок пока нет"
  override val showAllGymsBtn = "Показать все залы"
  override val refundBadge = "Возврат"
  override val filterByGymDesc = "Фильтр по залу"
  override val visitDetailsTitle = "Детали визита"
  override val receiptDetailsTitle = "Детали чека"
  override val noActivePlanTitle = "Нет активной программы"
  override val noActivePlanSubtitle = "Выберите готовую программу или соберите свой план тренировок."
  override val chooseProgramBtn = "Выбрать программу"
  override val createFirstPlanBtn = "Создать план"
  override val weekWorkoutsOfSuffix = "тренировок"
  override val streakWeeksSuffix = "нед. подряд"
  override val noProgramsYetTitle = "Программ пока нет"
  override val noProgramsYetDesc = "Создайте свой первый план и добавьте упражнения из справочника."
  override val selectPeriodTitle = "Выберите период"
  override val createCustomExerciseTitle = "Своё упражнение"
  override val customExerciseNameLabel = "Название упражнения"
  override val customExerciseNameHint = "Например: Разводка гантелей"
  override val customExerciseEquipmentLabel = "Оборудование"
  override val customExerciseEquipmentHint = "Штанга, гантели, тренажёр, свой вес..."
  override val customExerciseMuscleLabel = "Группа мышц"
  override val quickAddSubtitle = "Быстрое добавление в базу"
  override val planNameRequiredError = "Введите название плана"
  override val alreadyInPlanBadge = "В плане"
  override val foundCountPrefix = "Найдено:"
  override val tapToSelectHint = "Нажмите, чтобы выбрать"
  override val createWithQueryPrefix = "Создать"
  override val customBadge = "Своё"
  override val collapseWorkoutDesc = "Свернуть тренировку"
  override val finishWorkoutConfirmTitle = "Завершить тренировку?"
  override val discardEmptyWorkoutBtn = "Отменить пустую"
  override val continueWorkoutBtn = "Продолжить"
  override val editSetTitle = "Редактировать подход"
  override val deleteSetBtn = "Удалить подход"
  override val addPlanSetBtn = "+1 подход в план"
  override val photoBtn = "Фото"
  override val restPrefix = "отдых"
  override val secShort = "с"
  override val colSet = "Сет"
  override val colPrev = "Пред."
  override val colWeight = "Вес"
  override val colReps = "Повт."
  override val colDone = "Факт"
  override val setCompletedDesc = "Выполнено"
  override val currentSetSuffix = "сейчас"
  override val prevPrefix = "Пред:"
  override val logSetBtnPrefix = "Записать подход"
  override val decreaseLabel = "Уменьшить"
  override val increaseLabel = "Увеличить"
  override val pauseTimerDesc = "Пауза таймера"
  override val startTimerDesc = "Запустить таймер"
  override val offlineBadge = "Офлайн"
  override val syncingBadge = "Синхр..."
  override val returnToWorkoutLabel = "Тренировка идёт — вернуться"
  override val liveEmptyExercises = "В этом плане пока нет упражнений. Добавьте их из справочника."
  override val editProfileTitle = "Редактировать профиль"
  override val editProfileDesc = "Обновите имя, телефон и фото аккаунта"
  override val profilePhotoSection = "Фото профиля"
  override val changePhotoBtn = "Изменить фото"
  override val removePhotoBtn = "Удалить фото"
  override val removePhotoConfirmTitle = "Удалить фото профиля?"
  override val viewPhotoBtn = "Посмотреть фото"
  override val editProfileAction = "Редактировать"
  override val phoneFieldLabel = "Телефон"
  override val phoneFieldHint = "+992 90 123 45 67"
  override val invalidPhoneError = "Введите корректный номер телефона"
  override val activityTitle = "Активность"
  override val activitySubtitleSuffix = "активных дн. за 6 мес."
  override val activityLess = "Меньше"
  override val activityMore = "Больше"
  override val activityRest = "отдых"
  override val activityNoDataHint = "Отмечайте тренировки или посещайте зал, чтобы заполнить график."
  override val cropPhotoTitle = "Фото профиля"
  override val cropResetDesc = "Сбросить"
  override val cropDecodeError = "Не удалось открыть изображение"
  override val cropDoneBtn = "Готово"
  override val confirmLogoutDesc = "Вы сможете войти снова по email или телефону."
  override val pickAnotherPhotoBtn = "Выбрать другое"
  override val workoutHistoryTooltip = "История визитов"
  override val calendarPresetsWeek = "7 дней"
  override val calendarPresetsMonth = "Этот месяц"
  override val calendarPresetsQuarter = "3 месяца"
}

val StringsTj: UGymStrings = object : UGymStrings {

  override val navHome = "Асосӣ"
  override val navGyms = "Толорҳо"
  override val navCheckIn = "Чекин"
  override val navDiary = "Рӯзнома"
  override val navProfile = "Профил"
  override val guestCatalog = "Каталоги меҳмон"
  override val authWelcome = "Хуш омадед"
  override val authSubtitle = "Вуруди ягона барои абонементҳо, QR-чекин ва рӯзномаи машқҳо."
  override val tabLogin = "Вуруд"
  override val tabRegister = "Бақайдгирӣ"
  override val tabOtp = "Email OTP"
  override val labelEmailOrPhone = "Email ё телефон"
  override val labelPassword = "Рамз"
  override val forgotPassword = "Рамзро фаромӯш кардед?"
  override val btnSignIn = "Ворид шудан"
  override val labelFullName = "Ном ва насаб"
  override val labelEmailOtp = "Email (барои тасдиқи OTP)"
  override val labelBirthDate = "Санаи таваллуд (18+)"
  override val pdpaConsent = "Ман ба коркарди маълумоти шахсӣ розиям ва синни 18+ дорам"
  override val btnCreateAccount = "Сохтани ҳисоб"
  override val otpTitle = "Тасдиқи email"
  override val otpSentPrefix = "Рамзи 6-рақама фиристода шуд ба"
  override val btnConfirmEmail = "Тасдиқ кардан"
  override val resendIn = "Бозпас пас аз"
  override val confirmLater = "Баъдтар тасдиқ кунам"
  override val authFooterCashNote = "Пардохти абонементҳо дар хазинаи толор бе корт"
  override val otpResendAction = "Аз нав фиристодан"
  override val todayDate = "Шанбе, 19 дек"
  override val greetingPrefix = "Салом,"
  override val visitsMonthPillSuffix = "ворид дар дек"
  override val myMembershipTitle = "Абонементи ман"
  override val pendingRequestTitle = "Дархост барои абонемент"
  override val upcomingClassTitle = "Машғулияти наздик"
  override val scheduleLink = "Ҷадвал"
  override val tariffLabel = "Тариф"
  override val remainingLabel = "Боқӣ монд"
  override val remainingVisitsLabel = "Боқимондаи ворид"
  override val btnGymScanner = "Сканери толор"
  override val btnMyQr = "QR-и ман"
  override val btnCheckInQr = "Бақайдгирӣ бо QR"
  override val findGymTitle = "Ёфтани толор"
  override val gymsNearbySuffix = "толор наздик"
  override val statusActive = "Фаъол"
  override val statusAwaitingPayment = "Пардохтро интизор"
  override val statusBooked = "Қайд шудааст"
  override val notificationsTitle = "Огоҳиҳо"
  override val gymsCitySubtitle = "Душанбе · 12 клуб"
  override val gymsCatalogTitle = "Толорҳо"
  override val mapButton = "Харита"
  override val listButton = "Рӯйхат"
  override val searchHint = "Номи толор ё ноҳия..."
  override val filterNearby = "Наздик"
  override val filterShower = "Душ"
  override val filterParking = "Таваққуфгоҳ"
  override val filterGroup = "Гурӯҳӣ"
  override val filterSauna = "Сауна"
  override val membershipPriceLabel = "Абонемент"
  override val detailsButton = "Муфассал"
  override val noGymsFound = "Толорҳо ёфт нашуданд"
  override val clearFilters = "Тоза кардани филтрҳо"
  override val routeButton = "Масир"
  override val shareButton = "Мубодила"
  override val popularBadge = "Маъмул"
  override val tabTariffs = "Тарифҳо"
  override val tabSchedule = "Ҷадвал"
  override val tabReviews = "Фикрҳо"
  override val btnSubmitRequest = "Пешниҳоди дархост"
  override val btnRequestCreated = "Дархост сохта шуд · 24с"
  override val btnBookClass = "Қайд шудан"
  override val btnClassBooked = "Қайд шудаед"
  override val cashNoteDetail = "Пардохт дар хазинаи толор давоми 24 соат пас аз дархост."
  override val reviewsSuffix = "фикр"
  override val seatsLeftSuffix = "ҷой"
  override val checkInSubtitle = "Вуруд ба толор"
  override val checkInTitle = "QR-чекин"
  override val historyButton = "Таърих"
  override val tabMyQr = "QR-коди ман"
  override val tabScanner = "Сканери толор"
  override val qrUpdatesLabel = "Код ҳар 60 сония нав мешавад"
  override val qrRefreshButton = "Навсозии код"
  override val qrHelpText = "Ин кодро ба маъмури толор нишон диҳед ё ба турникет наздик кунед."
  override val scannerHint = "Камераро ба экрани QR-поя дар ресепшн равона кунед"
  override val scannerSimulateBtn = "Чекини санҷишӣ"
  override val checkInSuccessTitle = "Воридшавӣ сабт шуд"
  override val diaryPlanPrefix = "Нақша:"
  override val diaryTitle = "Рӯзнома"
  override val newPlanButton = "Нақша"
  override val nextByPlan = "Баъдӣ аз рӯи нақша"
  override val startWorkoutBtn = "Оғози машқ"
  override val startLiveWorkoutBtn = "Оғози машқи зинда"
  override val saveMarksBtn = "Захира дар рӯзнома"
  override val exerciseCatalogTitle = "Маълумотномаи машқҳо"
  override val exerciseCatalogSubtitle = "Ҳаракатҳои асосӣ · ҳамаи гурӯҳҳои мушак"
  override val exerciseCatalogCardSubtitle = "Асосӣ бо акс · ҳамаи мушакҳо ва худӣ"
  override val customExerciseBtn = "Худӣ"
  override val searchExerciseHint = "Ҷустуҷӯи машқ ё мушак..."
  override val addToPlanBtn = "Ба нақша"
  override val selectedBtn = "Интихоб"
  override val selectedForPlanLabel = "Интихоб барои нақша"
  override val confirmAddToPlanBtn = "Илова ба нақша"
  override val oneRmTitle = "Ҳисоби 1RM · Жим дар хоб"
  override val epleyFormula = "бо формулаи Эпли"
  override val bestSetPrefix = "Беҳтарин:"
  override val createPlanTitle = "Нақшаи нави машқҳо"
  override val editPlanTitle = "Таҳрири нақша"
  override val planNameLabel = "Номи нақша"
  override val saveButton = "Захира кардан"
  override val cancelButton = "Бекор"
  override val diaryTabToday = "Имрӯз"
  override val diaryTabPrograms = "Барномаҳо"
  override val diaryTabHistory = "Таърих"
  override val diaryThisWeek = "Ин ҳафта"
  override val diaryWorkoutsComposition = "Таркиби машқ"
  override val diaryDoneWord = "тайёр"
  override val diaryStatExercises = "Машқҳо"
  override val diaryStatSets = "Равишҳо"
  override val diaryStatTime = "Вақт"
  override val diaryMinShort = "дақ"
  override val diaryCatalogShortTitle = "Маълумотнома"
  override val diaryCatalogShortSub = "Асосӣ бо акс"
  override val diaryCustomShortTitle = "Машқи худӣ"
  override val diaryCustomShortSub = "Акс ва илова"
  override val diaryTabPlans = "Нақшаҳоям"
  override val diaryTabCalendar = "Тақвим"
  override val activePlanBadge = "Нақшаи фаъол"
  override val otherPlansTitle = "Нақшаҳои дигар"
  override val todayProgressLabel = "Пешрафти имрӯз"
  override val setsShort = "рав."
  override val exercisesShort = "машқ"
  override val markSetBtn = "Қайд кардан"
  override val resetSetBtn = "Пок кардан"
  override val setEditPrefix = "Равиш"
  override val lastTimePrefix = "Дафъаи гузашта:"
  override val workoutNoteHint = "Қайд барои машқ (ихтиёрӣ)..."
  override val unsavedMarksHint = "Қайдҳои захиранашуда ҳастанд"
  override val makeActivePlanBtn = "Нақшаи фаъол кардан"
  override val deactivatePlanAction = "Аз фаъол баровардан"
  override val deletePlanAction = "Нест кардан"
  override val deletePlanConfirmTitle = "Нақшаро нест кунед?"
  override val calendarPeriodLabel = "Давраи интихобшуда"
  override val calendarWorkoutsTitle = "Машқҳо дар ин давра"
  override val calendarEmptyPeriod = "Дар ин давра машқ нест"
  override val calendarApplyBtn = "Татбиқ кардан"
  override val sessionDetailTitle = "Тафсилоти машқ"
  override val sessionNoDetails = "Тафсилоти равишҳо барои ин сабт нест"
  override val planExercisesHeader = "Машқҳо дар нақша"
  override val addExerciseHeader = "Иловаи машқ"
  override val createCustomExerciseBtn = "Эҷоди худӣ"
  override val trainingDaysLabel = "Рӯзҳои машқ"
  override val allMusclesChip = "Ҳама"
  override val liveRunning = "идома дорад"
  override val syncedLabel = "Ҳамоҳанг"
  override val restTimerLabel = "Истироҳат байни равишҳо"
  override val addSetBtn = "Иловаи равиш"
  override val fromCatalogLink = "Аз маълумотнома"
  override val targetPrefix = "Нақша:"
  override val openButton = "Кушодан"
  override val hideButton = "Пӯшидан"
  override val tonnageLabel = "Иҷро шуд · тоннаж"
  override val finishWorkoutBtn = "Анҷоми машқ"
  override val finishShortBtn = "Анҷом"
  override val workoutFinishedTitle = "Машқ анҷом ёфт"
  override val weightKgLabel = "Вазн (кг)"
  override val repsLabel = "Такрор"
  override val kgUnit = "кг"
  override val repsShort = "так."
  override val profileTitle = "Профил"
  override val emailVerified = "Email тасдиқ шуд"
  override val emailUnverified = "Тасдиқ нашуд"
  override val statMemberships = "Абонемент"
  override val statVisits = "Воридҳо"
  override val statReceipts = "Чекҳо"
  override val secMyMemberships = "Абонементҳои ман"
  override val secRequestsPurchases = "Дархост ва харидҳо"
  override val secMyBookings = "Қайдҳои ман ба машғулият"
  override val secVisitHistory = "Таърихи воридҳо"
  override val prefLanguage = "Забони интерфейс"
  override val prefTheme = "Мавзӯи барнома"
  override val prefThemeDark = "Мавзӯи торик"
  override val prefThemeLight = "Мавзӯи равшан"
  override val prefPush = "Push-огоҳиҳо"
  override val prefPushDesc = "Машғулиятҳо, дархостҳо ва мӯҳлат"
  override val btnLogout = "Баромадан аз ҳисоб"
  override val btnDeleteAccount = "Нест кардани ҳисоб"
  override val deleteAccountTitle = "Ҳисобро нест кунед?"
  override val deleteAccountDesc = "Ҳама маълумоти машқҳо ва сессияи ҷорӣ пок мешаванд. Боварӣ доред?"
  override val logoutConfirmTitle = "Аз ҳисоб мебароед?"
  override val visitsTitle = "Воридҳо ва чекҳо"
  override val visitsMonth = "Декабр 2026"
  override val allGymsChip = "Ҳама толорҳо"
  override val paidLabel = "пардохт шуд"
  override val tabVisits = "Воридҳо"
  override val tabReceipts = "Чекҳо ва дархостҳо"
  override val statusCredited = "Қабул шуд"
  override val statusCancelled = "Бекор шуд"
  override val closeButton = "Пӯшидан"
  override val backContentDescription = "Бозгашт"
  override val clearSearchQuery = "Тоза кардани ҷустуҷӯ"
  override val showPassword = "Нишон додани рамз"
  override val hidePassword = "Пинҳон кардани рамз"
  override val retryButton = "Аз нав"
  override val notificationsEmpty = "Ҳанӯз огоҳӣ нест"
  override val feedbackSuccessTitle = "Тайёр"
  override val feedbackErrorTitle = "Хатогӣ"
  override val feedbackWarningTitle = "Диққат"
  override val feedbackInfoTitle = "Огоҳӣ"
  override val currencyTjs = "TJS"
  override val kmUnit = "км"
  override val fromPricePrefix = "аз"
  override val priceOnRequest = "Дар толор пурсед"
  override val districtPrefix = "Ноҳияи"
  override val distanceFromYouSuffix = "км аз шумо"
  override val callGymDesc = "Занг ба толор"
  override val ratingDescPrefix = "Рейтинг"
  override val mapApproxBanner = "Ҷойгиршавии тахминии толорҳо"
  override val clearSearchBtn = "Тоза кардани ҷустуҷӯ"
  override val noExercisesFound = "Машқҳо ёфт нашуданд"
  override val confirmActionBtn = "Тасдиқ кардан"
  override val discardChangesTitle = "Бе захира бароед?"
  override val discardChangesDesc = "Тағйироти захиранашуда нест мешаванд."
  override val leaveBtn = "Баромадан"
  override val stayBtn = "Мондан"
  override val labelPhoneOptional = "Телефон (ихтиёрӣ)"
  override val labelNewPassword = "Рамзи нав"
  override val passwordMinHint = "Ҳадди аққал 8 аломат"
  override val btnResetPassword = "Иваз кардани рамз"
  override val emailVerifyTitle = "Тасдиқи email"
  override val placeholderFullName = "Ном ва насабро ворид кунед"
  override val labelEmail = "Email"
  override val authErrorEmptyFields = "Ҳама майдонҳои ҳатмиро пур кунед"
  override val authErrorInvalidEmail = "Email-и дурустро ворид кунед"
  override val authErrorShortPassword = "Рамз бояд ҳадди аққал 8 аломат бошад"
  override val authErrorPdpaRequired = "Розигии коркарди маълумот ва синни 18+-ро тасдиқ кунед"
  override val authErrorInvalidDate = "Санаи таваллудро бо формати СССС-ММ-РР (18+) ворид кунед"
  override val noActivePassesTitle = "Абонементи фаъол нест"
  override val noActivePassesDesc = "Толорро интихоб кунед ва дархост гузоред — пардохт дар хазина"
  override val openGymsCatalogBtn = "Кушодани каталоги толорҳо"
  override val chooseProgramTitle = "Интихоби барнома"
  override val chooseProgramSub = "Нақша эҷод ё интихоб кунед"
  override val todayExercisesPrefix = "Имрӯз"
  override val qrNoPassTitle = "Абонементи фаъол нест"
  override val qrNoPassDesc = "Барои гирифтани QR-гузарнома дар каталоги толорҳо абонемент фармоиш диҳед."
  override val qrRemainingPrefix = "боқӣ монд"
  override val qrErrorRefresh = "QR-кодро нав карда нашуд"
  override val qrCameraPermissionTitle = "Дастрасӣ ба камера лозим аст"
  override val qrCameraPermissionDesc = "Барои скан кардани QR-код иҷозати камераро диҳед."
  override val qrGrantPermissionBtn = "Иҷозат додан"
  override val qrOpenSettingsBtn = "Кушодани танзимот"
  override val qrFlashOn = "Фурӯзон кардани чароғ"
  override val qrFlashOff = "Хомӯш кардани чароғ"
  override val qrCodeContentDesc = "QR-код барои вуруд ба толор"
  override val confirmRequestTitle = "Дархостро тасдиқ кунед?"
  override val confirmRequestDesc = "Пардохт дар хазинаи толор давоми 24 соат пас аз дархост."
  override val openInRequestsBtn = "Кушодан дар дархостҳо"
  override val cancelBookingBtn = "Бекор кардани қайд"
  override val cancelBookingConfirmTitle = "Қайдро бекор кунед?"
  override val noSpotsLeftBtn = "Ҷой нест"
  override val emptyTariffsText = "Ҳанӯз тарифҳо дастрас нестанд"
  override val emptyScheduleText = "Дар вақти наздик машғулият нест"
  override val emptyReviewsText = "Ҳанӯз фикрҳо нестанд — аввалин шавед"
  override val leaveReviewBtn = "Фикр гузоштан"
  override val reviewRatingLabel = "Баҳои шумо"
  override val reviewCommentLabel = "Шарҳ"
  override val reviewCommentHint = "Дар бораи толор, таҷҳизот ва мураббиён нависед..."
  override val reviewSubmitBtn = "Фиристодани фикр"
  override val openMapError = "Барномаи харита ёфт нашуд"
  override val openDialerError = "Барномаи занг ёфт нашуд"
  override val shareError = "Менюи мубодила кушода нашуд"
  override val aboutGymTitle = "Дар бораи толор"
  override val emptyVisitsText = "Ҳанӯз воридшавӣ нест"
  override val emptyReceiptsText = "Ҳанӯз чек ва дархост нест"
  override val showAllGymsBtn = "Ҳамаи толорҳо"
  override val refundBadge = "Бозгашт"
  override val filterByGymDesc = "Филтр аз рӯи толор"
  override val visitDetailsTitle = "Тафсилоти ворид"
  override val receiptDetailsTitle = "Тафсилоти чек"
  override val noActivePlanTitle = "Барномаи фаъол нест"
  override val noActivePlanSubtitle = "Барномаи тайёрро интихоб кунед ё нақшаи худро созед."
  override val chooseProgramBtn = "Интихоби барнома"
  override val createFirstPlanBtn = "Сохтани нақша"
  override val weekWorkoutsOfSuffix = "машқ"
  override val streakWeeksSuffix = "ҳафта пай дар пай"
  override val noProgramsYetTitle = "Ҳанӯз барнома нест"
  override val noProgramsYetDesc = "Нақшаи аввалини худро созед ва машқҳо илова кунед."
  override val selectPeriodTitle = "Давраро интихоб кунед"
  override val createCustomExerciseTitle = "Машқи худӣ"
  override val customExerciseNameLabel = "Номи машқ"
  override val customExerciseNameHint = "Масалан: Кушодани гантелҳо"
  override val customExerciseEquipmentLabel = "Таҷҳизот"
  override val customExerciseEquipmentHint = "Штанга, гантел, тренажёр, вазни худ..."
  override val customExerciseMuscleLabel = "Гурӯҳи мушак"
  override val quickAddSubtitle = "Иловаи зуд ба маълумотнома"
  override val planNameRequiredError = "Номи нақшаро ворид кунед"
  override val alreadyInPlanBadge = "Дар нақша"
  override val foundCountPrefix = "Ёфт шуд:"
  override val tapToSelectHint = "Барои интихоб пахш кунед"
  override val createWithQueryPrefix = "Эҷод кардан:"
  override val customBadge = "Худӣ"
  override val collapseWorkoutDesc = "Пӯшидани машқ"
  override val finishWorkoutConfirmTitle = "Машқро анҷом диҳед?"
  override val discardEmptyWorkoutBtn = "Бекор кардани холӣ"
  override val continueWorkoutBtn = "Идома додан"
  override val editSetTitle = "Таҳрири равиш"
  override val deleteSetBtn = "Нест кардани равиш"
  override val addPlanSetBtn = "+1 равиш ба нақша"
  override val photoBtn = "Акс"
  override val restPrefix = "истироҳат"
  override val secShort = "с"
  override val colSet = "Сет"
  override val colPrev = "Пеш."
  override val colWeight = "Вазн"
  override val colReps = "Так."
  override val colDone = "Иҷро"
  override val setCompletedDesc = "Иҷро шуд"
  override val currentSetSuffix = "ҳоло"
  override val prevPrefix = "Пеш:"
  override val logSetBtnPrefix = "Сабти равиш"
  override val decreaseLabel = "Кам кардан"
  override val increaseLabel = "Зиёд кардан"
  override val pauseTimerDesc = "Таваққуфи таймер"
  override val startTimerDesc = "Оғози таймер"
  override val offlineBadge = "Офлайн"
  override val syncingBadge = "Ҳамоҳанг..."
  override val returnToWorkoutLabel = "Машқ идома дорад — бозгашт"
  override val liveEmptyExercises = "Дар ин нақша ҳанӯз машқ нест. Аз маълумотнома илова кунед."
  override val editProfileTitle = "Таҳрири профил"
  override val editProfileDesc = "Ном, телефон ва акси ҳисобро нав кунед"
  override val profilePhotoSection = "Акси профил"
  override val changePhotoBtn = "Ивази акс"
  override val removePhotoBtn = "Нест кардани акс"
  override val removePhotoConfirmTitle = "Акси профилро нест кунед?"
  override val viewPhotoBtn = "Дидани акс"
  override val editProfileAction = "Таҳрир"
  override val phoneFieldLabel = "Телефон"
  override val phoneFieldHint = "+992 90 123 45 67"
  override val invalidPhoneError = "Рақами дурусти телефонро ворид кунед"
  override val activityTitle = "Фаъолият"
  override val activitySubtitleSuffix = "рӯзи фаъол дар 6 моҳ"
  override val activityLess = "Камтар"
  override val activityMore = "Бештар"
  override val activityRest = "истироҳат"
  override val activityNoDataHint = "Барои пур кардани график машқҳо ё воридҳоро қайд кунед."
  override val cropPhotoTitle = "Акси профил"
  override val cropResetDesc = "Аз нав"
  override val cropDecodeError = "Аксро кушода нашуд"
  override val cropDoneBtn = "Тайёр"
  override val confirmLogoutDesc = "Шумо метавонед бо email ё телефон дубора ворид шавед."
  override val pickAnotherPhotoBtn = "Дигарашро интихоб"
  override val workoutHistoryTooltip = "Таърихи воридҳо"
  override val calendarPresetsWeek = "7 рӯз"
  override val calendarPresetsMonth = "Ин моҳ"
  override val calendarPresetsQuarter = "3 моҳ"
}

val LocalUGymStrings = staticCompositionLocalOf { StringsRu }

fun stringsFor(language: AppLanguage): UGymStrings =
  if (language == AppLanguage.RU) StringsRu else StringsTj

fun pluralRu(count: Int, one: String, few: String, many: String): String {
  val abs = kotlin.math.abs(count) % 100
  val last = abs % 10
  return when {
    abs in 11..19 -> many
    last == 1 -> one
    last in 2..4 -> few
    else -> many
  }
}

private val MONTHS_RU_FULL =
  listOf("Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь")
private val MONTHS_TJ_FULL =
  listOf("Январ", "Феврал", "Март", "Апрел", "Май", "Июн", "Июл", "Август", "Сентябр", "Октябр", "Ноябр", "Декабр")
private val MONTHS_RU_GEN =
  listOf("янв", "фев", "мар", "апр", "мая", "июн", "июл", "авг", "сен", "окт", "ноя", "дек")
private val MONTHS_TJ_SHORT =
  listOf("янв", "фев", "мар", "апр", "май", "июн", "июл", "авг", "сен", "окт", "ноя", "дек")
private val WEEKDAYS_RU_FULL =
  listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
private val WEEKDAYS_TJ_FULL =
  listOf("Душанбе", "Сешанбе", "Чоршанбе", "Панҷшанбе", "Ҷумъа", "Шанбе", "Якшанбе")
val WEEKDAYS_RU_SHORT = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
val WEEKDAYS_TJ_SHORT = listOf("Дш", "Сш", "Чш", "Пш", "Ҷм", "Шб", "Яш")

fun monthFullName(month1Based: Int, language: AppLanguage): String {
  val list = if (language == AppLanguage.RU) MONTHS_RU_FULL else MONTHS_TJ_FULL
  return list.getOrElse((month1Based - 1).coerceIn(0, 11)) { list.first() }
}

fun monthShortName(month1Based: Int, language: AppLanguage): String {
  val list = if (language == AppLanguage.RU) MONTHS_RU_GEN else MONTHS_TJ_SHORT
  return list.getOrElse((month1Based - 1).coerceIn(0, 11)) { list.first() }
}

fun weekdayShortNames(language: AppLanguage): List<String> =
  if (language == AppLanguage.RU) WEEKDAYS_RU_SHORT else WEEKDAYS_TJ_SHORT

fun formatTodayDate(language: AppLanguage, now: Calendar = Calendar.getInstance()): String {
  val dayOfWeek = now.get(Calendar.DAY_OF_WEEK) // 1=Sun..7=Sat
  val isoIdx = (dayOfWeek + 5) % 7 // 0=Mon..6=Sun
  val dayName = (if (language == AppLanguage.RU) WEEKDAYS_RU_FULL else WEEKDAYS_TJ_FULL)[isoIdx]
  val dayOfMonth = now.get(Calendar.DAY_OF_MONTH)
  val monthShort = monthShortName(now.get(Calendar.MONTH) + 1, language)
  return "$dayName, $dayOfMonth $monthShort"
}

fun formatCurrentMonthYear(language: AppLanguage, now: Calendar = Calendar.getInstance()): String {
  val monthName = monthFullName(now.get(Calendar.MONTH) + 1, language)
  val year = now.get(Calendar.YEAR)
  return "$monthName $year"
}

fun formatVisitsShortPill(count: Int, language: AppLanguage, now: Calendar = Calendar.getInstance()): String {
  val monthShort = monthShortName(now.get(Calendar.MONTH) + 1, language)
  return if (language == AppLanguage.RU) {
    "$count ${pluralRu(count, "визит", "визита", "визитов")} в $monthShort"
  } else {
    "$count ворид дар $monthShort"
  }
}

fun formatVisitsLabel(count: Int, language: AppLanguage): String =
  if (language == AppLanguage.RU) pluralRu(count, "визит", "визита", "визитов") else "ворид"

fun formatMembershipsLabel(count: Int, language: AppLanguage): String =
  if (language == AppLanguage.RU) pluralRu(count, "абонемент", "абонемента", "абонементов") else "абонемент"

fun formatReceiptsLabel(count: Int, language: AppLanguage): String =
  if (language == AppLanguage.RU) pluralRu(count, "чек", "чека", "чеков") else "чек"

fun formatGymsNearby(count: Int, language: AppLanguage): String =
  if (language == AppLanguage.RU) {
    "$count ${pluralRu(count, "зал", "зала", "залов")} в каталоге"
  } else {
    "$count толор дар каталог"
  }

fun formatReviewsCount(count: Int, language: AppLanguage): String =
  if (language == AppLanguage.RU) {
    "$count ${pluralRu(count, "отзыв", "отзыва", "отзывов")}"
  } else {
    "$count фикр"
  }

fun formatSeatsLeft(count: Int, language: AppLanguage): String =
  if (language == AppLanguage.RU) {
    "$count ${pluralRu(count, "место", "места", "мест")}"
  } else {
    "$count ҷой"
  }

fun formatPlansCount(count: Int, language: AppLanguage): String =
  if (language == AppLanguage.RU) {
    "$count ${pluralRu(count, "план", "плана", "планов")}"
  } else {
    "$count нақша"
  }

fun formatExercisesCount(count: Int, language: AppLanguage): String =
  if (language == AppLanguage.RU) {
    "$count ${pluralRu(count, "упражнение", "упражнения", "упражнений")}"
  } else {
    "$count машқ"
  }

fun formatWorkoutsProgress(done: Int, total: Int, language: AppLanguage): String =
  if (language == AppLanguage.RU) {
    "$done из $total ${pluralRu(total, "тренировки", "тренировок", "тренировок")}"
  } else {
    "$done аз $total машқ"
  }

fun formatYmd(cal: Calendar): String =
  String.format(
    Locale.US,
    "%04d-%02d-%02d",
    cal.get(Calendar.YEAR),
    cal.get(Calendar.MONTH) + 1,
    cal.get(Calendar.DAY_OF_MONTH),
  )

fun muscleGroupLabel(key: String, language: AppLanguage): String =
  if (language == AppLanguage.RU) {
    when (key.lowercase(Locale.US)) {
      "all" -> "Все"
      "chest" -> "Грудь"
      "back" -> "Спина"
      "legs" -> "Ноги"
      "shoulders" -> "Плечи"
      "arms" -> "Руки"
      "core" -> "Пресс"
      "cardio" -> "Кардио"
      "full_body" -> "Всё тело"
      else -> key
    }
  } else {
    when (key.lowercase(Locale.US)) {
      "all" -> "Ҳама"
      "chest" -> "Сина"
      "back" -> "Пушт"
      "legs" -> "Пойҳо"
      "shoulders" -> "Китфҳо"
      "arms" -> "Дастҳо"
      "core" -> "Шикам"
      "cardio" -> "Кардио"
      "full_body" -> "Тамоми бадан"
      else -> key
    }
  }
