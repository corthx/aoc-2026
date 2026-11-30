package aoc

import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.fileSize
import kotlin.io.path.readText
import kotlin.system.exitProcess
import kotlin.time.measureTimedValue

fun main(args: Array<String>) {
  val days =
    if (args.isEmpty()) {
      (1..Day.LAST).mapNotNull(Day::find)
    } else {
      args.map { arg ->
        val number = arg.toIntOrNull() ?: fail("Not a day number: $arg")
        Day.find(number) ?: fail("Day $number is not implemented, run: mise run new $number")
      }
    }

  if (days.isEmpty()) fail("No day is implemented yet, run: mise run new 1")
  days.forEach(::solve)
}

private fun solve(day: Day) {
  val path = Path.of("inputs", "day${day.number}.txt")
  if (!path.exists() || path.fileSize() == 0L) {
    fail("$path is missing or empty, its content is at https://adventofcode.com/2026/day/${day.number}/input")
  }
  val input = path.readText().trimEnd('\n')

  println("Day ${day.number}")
  solvePart(1) { day.part1(input) }
  solvePart(2) { day.part2(input) }
}

private fun solvePart(part: Int, block: () -> Any) {
  try {
    val (answer, duration) = measureTimedValue(block)
    println("  Part $part: $answer ($duration)")
  } catch (_: NotImplementedError) {
    println("  Part $part: not implemented")
  }
}

private fun fail(message: String): Nothing {
  System.err.println(message)
  exitProcess(1)
}
