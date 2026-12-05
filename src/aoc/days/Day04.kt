package aoc.days

import aoc.Day
import aoc.allInstanceOf
import aoc.days.Instruction.Companion.toInstruction
import aoc.with

private sealed class Instruction(private val symbol: Char) {
  sealed class Known(symbol: Char) : Instruction(symbol)

  data object Red : Known('r')
  data object Orange : Known('o')
  data object Yellow : Known('y')
  data object Green : Known('g')
  data object Blue : Known('b')
  data object Violet : Known('v')
  data object Unknown : Instruction('?')

  fun asString() = "$symbol"

  fun canBe(other: Instruction): Boolean =
    when (this) {
      Blue, Green, Orange, Red, Violet, Yellow -> this == other
      Unknown -> true
    }

  companion object {
    fun Char.toInstruction() = when (this) {
      'r' -> Red
      'o' -> Orange
      'y' -> Yellow
      'g' -> Green
      'b' -> Blue
      'v' -> Violet
      else -> Unknown
    }

    val allKnown = listOf(Red, Orange, Yellow, Green, Blue, Violet)
  }
}

private typealias Pattern = List<Instruction.Known>
private typealias BarCode = List<Instruction>

private fun BarCode.asString() = joinToString(separator = "") { it.asString() }

private fun String.toBarCode(): BarCode =
  map { it.toInstruction() }

private fun String.toBarCodes(): List<BarCode> =
  split('\n')
    .map { it.toBarCode() }

private fun List<Instruction>.asKnownPatterns(): List<Pattern> =
  allInstanceOf<Instruction.Known>()
    .fold(
      ifRight = { listOf(it) },
      ifLeft = { unknownIndex ->
        Instruction.allKnown.flatMap { knownInstruction ->
          this.with(unknownIndex, knownInstruction).asKnownPatterns()
        }
      }
    )

private fun BarCode.isValidAgainst(pattern: Pattern): Boolean =
  this.mapIndexed { i, instruction ->
    instruction.canBe(pattern[i % pattern.size])
  }.all { it }

private fun BarCode.allPatterns(): List<Pattern> =
  (1..size)
    .map { this.take(it) }
    .flatMap { pattern -> pattern.asKnownPatterns() }

private fun BarCode.smallestPattern(): Pattern =
  allPatterns()
    .first { pattern -> this.isValidAgainst(pattern) }

object Day04 : Day(4) {
  override fun part1(input: String) =
    input
      .toBarCodes()
      .sumOf { it.smallestPattern().size }

  override fun part2(input: String) =
    input
      .replace("\n", "")
      .toBarCode()
      .smallestPattern()
      .size
}
