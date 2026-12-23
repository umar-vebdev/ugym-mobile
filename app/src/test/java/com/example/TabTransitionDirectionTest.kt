package com.example

import com.example.ui.navigation.BottomNavTab
import com.example.ui.navigation.TabSlideDirection
import com.example.ui.navigation.UGymRoutes
import com.example.ui.navigation.tabSlideDirectionForTransition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TabTransitionDirectionTest {
  @Test
  fun bottomBarIndicesMatchOrder() {
    assertEquals(0, BottomNavTab.HOME.index)
    assertEquals(1, BottomNavTab.GYMS.index)
    assertEquals(2, BottomNavTab.CHECK_IN.index)
    assertEquals(3, BottomNavTab.DIARY.index)
    assertEquals(4, BottomNavTab.PROFILE.index)
  }

  @Test
  fun increasingIndexSlidesInFromRight() {
    assertEquals(
      TabSlideDirection.FROM_RIGHT,
      tabSlideDirectionForTransition(UGymRoutes.HOME, UGymRoutes.GYMS),
    )
    assertEquals(
      TabSlideDirection.FROM_RIGHT,
      tabSlideDirectionForTransition(UGymRoutes.GYMS, UGymRoutes.CHECK_IN),
    )
    assertEquals(
      TabSlideDirection.FROM_RIGHT,
      tabSlideDirectionForTransition(UGymRoutes.HOME, UGymRoutes.PROFILE),
    )
  }

  @Test
  fun decreasingIndexSlidesInFromLeft() {
    assertEquals(
      TabSlideDirection.FROM_LEFT,
      tabSlideDirectionForTransition(UGymRoutes.CHECK_IN, UGymRoutes.GYMS),
    )
    assertEquals(
      TabSlideDirection.FROM_LEFT,
      tabSlideDirectionForTransition(UGymRoutes.GYMS, UGymRoutes.HOME),
    )
    assertEquals(
      TabSlideDirection.FROM_LEFT,
      tabSlideDirectionForTransition(UGymRoutes.PROFILE, UGymRoutes.DIARY),
    )
  }

  @Test
  fun childScreenTransitionsWorkProperly() {
    // Opening detail screen from tab uses default (non-tab) transition
    assertNull(tabSlideDirectionForTransition(UGymRoutes.GYMS, UGymRoutes.GYM_DETAIL))
    // Popping detail screen back to tab uses default pop transition
    assertNull(
      tabSlideDirectionForTransition(
        fromRoute = UGymRoutes.GYM_DETAIL,
        toRoute = UGymRoutes.GYMS,
        requireBothPrimary = true,
      ),
    )
    // Switching from detail screen inside GYMS (index 1) to CHECK_IN (index 2) slides from right
    assertEquals(
      TabSlideDirection.FROM_RIGHT,
      tabSlideDirectionForTransition(UGymRoutes.GYM_DETAIL, UGymRoutes.CHECK_IN),
    )
    // Switching from detail screen inside GYMS (index 1) to HOME (index 0) slides from left
    assertEquals(
      TabSlideDirection.FROM_LEFT,
      tabSlideDirectionForTransition(UGymRoutes.GYM_DETAIL, UGymRoutes.HOME),
    )
  }
}

