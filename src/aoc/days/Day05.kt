package aoc.days

import aoc.Day
import aoc.days.Button.Companion.apply
import aoc.days.Button.Companion.toButton
import aoc.days.Microwave.Companion.toMicrowave

typealias Digits = List<Int>
typealias DisplayedValue = Digits

private fun Int.toDigits(): Digits =
  toString().map { it.digitToInt() }

private fun Digits.toInt() =
  fold(0) { acc, d -> acc * 10 + d }

private fun <T> Iterable<T>.sequencesUpTo(n: Int): List<List<T>> {
  val result = mutableListOf<List<T>>()
  var level = listOf(emptyList<T>())

  repeat(n) {
    level = level.flatMap { prefix -> map { item -> prefix + item } }
    result += level
  }

  return result
}

private sealed interface Button {
  val instruction: String

  fun applyTo(value: DisplayedValue): DisplayedValue

  class Appender(override val instruction: String) : Button {
    private val n: Int = instruction.first().digitToInt()

    override fun applyTo(value: DisplayedValue): DisplayedValue =
      if (value.size == 1 && value.first() == 0) listOf(n) else value + n
  }

  class Multiplier(override val instruction: String) : Button {
    private val n: Int = instruction[1].digitToInt()

    override fun applyTo(value: DisplayedValue): DisplayedValue =
      value.toInt().times(n).toDigits()
  }

  class Divider(override val instruction: String) : Button {
    private val n: Int = instruction[1].digitToInt()

    override fun applyTo(value: DisplayedValue): DisplayedValue =
      value.toInt().floorDiv(n).toDigits()
  }

  class Replacer(override val instruction: String) : Button {
    private val from: Int = instruction.first().digitToInt()
    private val to: Int = instruction.last().digitToInt()

    override fun applyTo(value: DisplayedValue): DisplayedValue =
      value.map { if (it == from) to else it }
  }

  class OctalRepresenter(override val instruction: String) : Button {
    override fun applyTo(value: DisplayedValue): DisplayedValue =
      value.toInt().toString(8).toInt().toDigits()
  }

  class Remover(override val instruction: String) : Button {
    override fun applyTo(value: DisplayedValue): DisplayedValue =
      if (value.size <= 1) listOf(0) else value.dropLast(1)
  }

  companion object {
    fun String.toButton(): Button =
      this.removeSurrounding("[", "]").let { instruction ->
        when {
          instruction.length == 1 -> Appender(instruction)
          instruction.first() == '*' -> Multiplier(instruction)
          instruction.first() == '/' -> Divider(instruction)
          instruction.slice(1..2) == "->" -> Replacer(instruction)
          instruction == "oct" -> OctalRepresenter(instruction)
          instruction == "bksp" -> Remover(instruction)
          else -> throw IllegalArgumentException("Got invalid button $this")
        }
      }

    fun DisplayedValue.apply(button: Button) =
      button.applyTo(this)
  }
}

private class Microwave private constructor(
  private val buttons: Set<Button>,
) {
  val defaultDisplayed: DisplayedValue = listOf(0)
  val maximumDigits = 4

  private fun DisplayedValue.isTooBig(): Boolean =
    size > maximumDigits

  fun allPossibleOutputsWith(buttonPressed: Int): List<Output> =
    buttons
      .sequencesUpTo(buttonPressed)
      .map { sequence ->
        val displayed = sequence.fold(defaultDisplayed) { acc, button ->
          acc.apply(button)
        }
        Output(
          displayed,
          sequence,
        )
      }

  fun allPossibleOutputs(): Set<DisplayedValue> {
    val seen = mutableSetOf(defaultDisplayed)
    var newValues = listOf(defaultDisplayed)

    while (newValues.isNotEmpty()) {
      newValues = newValues
        .flatMap { value -> buttons.map { value.apply(it) } }
        .filterNot { it.isTooBig() }
        .filter { seen.add(it) }
    }

    return seen
  }

  data class Output(
    val displayed: DisplayedValue,
    val sequence: List<Button>,
  ) {
    override fun toString() =
      "${displayed.toInt()}: ${sequence.joinToString(separator = "") { "[${it.instruction}]" }}"
  }

  companion object {
    fun String.toMicrowave(): Microwave =
      split(" ")
        .map { it.toButton() }
        .toSet()
        .let { buttons -> Microwave(buttons) }
  }
}

object Day05 : Day(5) {
  override fun part1(input: String) =
    input
      .toMicrowave()
      .allPossibleOutputsWith(3)
      .distinctBy { it.displayed }
      .sumOf { it.displayed.toInt() }

  override fun part2(input: String) =
    input
      .toMicrowave()
      .allPossibleOutputs()
      .sumOf { it.toInt() }
}
