package aoc.days

import aoc.Day

private typealias Instructions = MutableMap<Char, Int>

object Day02 : Day(2) {
  private val colors = listOf('r', 'o', 'y', 'g', 'b', 'v')
  private val colorsTwice = colors + colors
  private const val START_INSTRUCTION = 'r'

  override fun part1(input: String) =
    totalOfProgram("$START_INSTRUCTION$input")

  private fun totalOfProgram(sequence: String): Int {
    var total = 0
    sequence.forEachIndexed { index, it ->
      if (index < sequence.length - 1) {
        val next = sequence[index + 1]
        total += it.distanceTo(next)
      }
    }
    return total
  }

  private fun Char.distanceTo(nextColor: Char): Int {
    val currentIndex = colors.indexOf(this)
    return colorsTwice.drop(currentIndex + 1).indexOf(nextColor) + 1
  }

  override fun part2(input: String): Int {
    val instructions = colors.associateWith { input.count { c -> c == it } }.filter { it.value > 0 }.toMutableMap()
    val newProgram = getWorstProgram(instructions, START_INSTRUCTION)
    return part1(newProgram)
  }

  private fun getWorstProgram(remainingInstructions: Instructions, currentInstruction: Char): String {
    if (remainingInstructions.isEmpty()) return ""

    val instruction = remainingInstructions.getFarthestInstructionFor(currentInstruction)
    return remainingInstructions.useInstructionAndContinue(instruction)
  }

  private fun Instructions.getFarthestInstructionFor(currentInstruction: Char) =
    keys
      .associateWith { currentInstruction.distanceTo(it) }
      .maxBy { it.value }
      .key

  private fun Instructions.useInstructionAndContinue(instruction: Char) =
    "$instruction${getWorstProgram(this.drop(instruction), instruction)}"

  private fun Instructions.drop(instruction: Char) = apply {
    val remaining = getOrDefault(instruction, 0)
    if (remaining <= 1) {
      remove(instruction)
    } else {
      put(instruction, remaining - 1)
    }
  }
}
