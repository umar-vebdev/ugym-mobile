package com.example

import com.example.ui.components.QrCodeEncoder
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.formatExercisesCount
import com.example.ui.i18n.formatVisitsShortPill
import com.example.ui.viewmodel.formatTimerHhMmSs
import com.example.ui.viewmodel.formatTimerMmSs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UxFixesUnitTest {
  @Test
  fun qrEncoderProducesValidMatrixSizesAndFinderPatterns() {
    val short = QrCodeEncoder.encode("ugym-123")
    assertEquals(21, short.size)
    // Top-left finder corners
    assertTrue(short[0, 0])
    assertTrue(short[0, 6])
    assertTrue(short[6, 0])
    assertTrue(short[6, 6])
    assertFalse(short[1, 1])
    assertTrue(short[3, 3])
    // Dark module for version 1: (4*1+9, 8) = (13, 8)
    assertTrue(short[13, 8])

    val medium = QrCodeEncoder.encode("ugym://client/token/0123456789abcdef-0123456789abcdef")
    assertTrue("Expected version >= 3 matrix", medium.size >= 29)
    // Timing pattern alternates
    for (i in 8 until medium.size - 8) {
      assertEquals(i % 2 == 0, medium[6, i])
      assertEquals(i % 2 == 0, medium[i, 6])
    }
  }

  @Test
  fun pluralizationAndFormattingWorkForRuAndTj() {
    assertEquals("1 упражнение", formatExercisesCount(1, AppLanguage.RU))
    assertEquals("2 упражнения", formatExercisesCount(2, AppLanguage.RU))
    assertEquals("5 упражнений", formatExercisesCount(5, AppLanguage.RU))
    assertEquals("11 упражнений", formatExercisesCount(11, AppLanguage.RU))
    assertEquals("21 упражнение", formatExercisesCount(21, AppLanguage.RU))
    assertEquals("3 машқ", formatExercisesCount(3, AppLanguage.TJ))

    assertTrue(formatVisitsShortPill(1, AppLanguage.RU).startsWith("1 визит в "))
    assertTrue(formatVisitsShortPill(3, AppLanguage.RU).startsWith("3 визита в "))
    assertTrue(formatVisitsShortPill(5, AppLanguage.RU).startsWith("5 визитов в "))
    assertEquals("01:30", formatTimerMmSs(90))
    assertEquals("01:02:03", formatTimerHhMmSs(3723))
  }
}

