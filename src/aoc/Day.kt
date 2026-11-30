package aoc

abstract class Day(val number: Int) {
  abstract fun part1(input: String): Any

  abstract fun part2(input: String): Any

  companion object {
    const val LAST = 25

    /** Finds the `aoc.days.DayNN` object by naming convention, or null when that day is not implemented yet. */
    fun find(number: Int): Day? = try {
      Class.forName("aoc.days.Day%02d".format(number)).getField("INSTANCE").get(null) as Day
    } catch (_: ClassNotFoundException) {
      null
    }
  }
}
