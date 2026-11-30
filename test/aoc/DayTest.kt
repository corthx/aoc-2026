package aoc

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DayTest {
  @Test
  fun `days are registered under their own number`() {
    (1..Day.LAST).forEach { number -> Day.find(number)?.let { assertEquals(number, it.number) } }
  }

  @Test
  fun `an unknown day is not found`() {
    assertNull(Day.find(99))
  }
}
