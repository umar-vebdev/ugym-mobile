package com.example.ui.navigation

object UGymRoutes {
  const val AUTH = "auth"
  const val HOME = "home"
  const val GYMS = "gyms"
  const val GYM_DETAIL = "gym_detail/{gymId}"
  const val CHECK_IN = "check_in"
  const val DIARY = "diary"
  const val LIVE_WORKOUT = "live_workout"
  const val EXERCISE_CATALOG = "exercise_catalog"
  const val PROFILE = "profile"
  const val VISITS = "visits"

  fun gymDetail(gymId: String): String = "gym_detail/$gymId"
}

enum class BottomNavTab(val route: String) {
  HOME(UGymRoutes.HOME),
  GYMS(UGymRoutes.GYMS),
  CHECK_IN(UGymRoutes.CHECK_IN),
  DIARY(UGymRoutes.DIARY),
  PROFILE(UGymRoutes.PROFILE),
}
