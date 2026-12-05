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

/**
 * @return the pattern of size [size] matching the bar code. null if no pattern of [size] is working
 */
private fun BarCode.patternOf(size: Int): Pattern? {
  val reference = take(size).toMutableList()

  chunked(size).forEach { chunk ->
    chunk.forEachIndexed { i, instruction ->
      when (val referenceInstruction = reference[i]) {
        is Instruction.Known -> when (instruction) {
          is Instruction.Known -> if (instruction != referenceInstruction) return null
          is Instruction.Unknown -> {}
        }

        is Instruction.Unknown -> when (instruction) {
          is Instruction.Known -> reference[i] = instruction
          is Instruction.Unknown -> {}
        }
      }
    }
  }

  return reference.map { instruction ->
    when (instruction) {
      is Instruction.Known -> instruction
      is Instruction.Unknown -> Instruction.Red
    }
  }
}

private fun BarCode.smallestPattern(): Pattern =
  (1..size).firstNotNullOf { patternOf(it) }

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
