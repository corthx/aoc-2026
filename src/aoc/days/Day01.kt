package aoc.days

import aoc.Day

object Day01 : Day(1) {
  override fun part1(input: String) =
    input
      .split('\n')
      .map { it.toInt() }
      .groupingBy { it }
      .eachCount()
      .entries
      .sortedByDescending { it.value }
      .take(3)
      .map { it.key }
      .reduce { acc, n -> acc * n }

  override fun part2(input: String) =
    input
      .split('\n')
      .map { it.toInt() }
      .groupingBy { it }
      .eachCount()
      .entries
      .sortedBy { it.value }
      .take(3)
      .map { it.key }
      .reduce { acc, n -> acc * n }
}
