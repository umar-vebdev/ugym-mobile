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

enum class BottomNavTab(val route: String, val index: Int) {
  HOME(UGymRoutes.HOME, 0),
  GYMS(UGymRoutes.GYMS, 1),
  CHECK_IN(UGymRoutes.CHECK_IN, 2),
  DIARY(UGymRoutes.DIARY, 3),
  PROFILE(UGymRoutes.PROFILE, 4);

  companion object {
    fun fromPrimaryRoute(route: String?): BottomNavTab? =
      entries.firstOrNull { it.route == route }

    fun fromRoute(route: String?): BottomNavTab? =
      when {
        route == null -> null
        route == UGymRoutes.HOME -> HOME
        route.startsWith(UGymRoutes.GYMS) || route.startsWith("gym_detail") -> GYMS
        route.startsWith(UGymRoutes.CHECK_IN) -> CHECK_IN
        route.startsWith(UGymRoutes.DIARY) -> DIARY
        route.startsWith(UGymRoutes.PROFILE) || route.startsWith(UGymRoutes.VISITS) -> PROFILE
        else -> null
      }
  }
}

enum class TabSlideDirection {
  FROM_LEFT,
  FROM_RIGHT,
}

fun tabSlideDirectionForTransition(
  fromRoute: String?,
  toRoute: String?,
  requireBothPrimary: Boolean = false,
): TabSlideDirection? {
  val toTab = BottomNavTab.fromPrimaryRoute(toRoute) ?: return null
  val fromTab =
    if (requireBothPrimary) {
      BottomNavTab.fromPrimaryRoute(fromRoute)
    } else {
      BottomNavTab.fromRoute(fromRoute)
    } ?: return null

  return when {
    toTab.index > fromTab.index -> TabSlideDirection.FROM_LEFT
    toTab.index < fromTab.index -> TabSlideDirection.FROM_RIGHT
    else -> null
  }
}
