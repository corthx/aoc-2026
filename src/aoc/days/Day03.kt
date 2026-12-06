package aoc.days

import aoc.Day
import aoc.days.Map.Companion.toMap
import arrow.core.Either
import arrow.core.getOrElse
import arrow.core.raise.either
import arrow.core.raise.ensure

private class Map(
  private val map: List<List<Case>>
) {
  val size = Size(map.size, map[0].size)

  override fun toString() =
    map.joinToString(separator = "\n") { row ->
      row.joinToString(separator = "") { it.symbol.toString() }
    }

  data class Pos(
    val x: Int,
    val y: Int,
  ) {
    override fun toString() = "$x, $y"
  }

  data class Size(
    val x: Int,
    val y: Int,
  )

  data class Vector(
    val x: Int,
    val y: Int,
  ) {
    override fun toString() = "($x, $y)"

    fun rotate90Clockwise() =
      Vector(-y, x)
  }

  sealed class Case(
    open val pos: Pos,
  ) {
    abstract val symbol: Char

    override fun toString() = "$symbol ($pos)"

    data class Tree(
      override val pos: Pos,
    ) : Case(pos) {
      companion object {
        const val SYMBOL = '#'
      }

      override val symbol get() = SYMBOL
    }

    data class Empty(
      override val pos: Pos,
    ) : Case(pos) {
      companion object {
        const val SYMBOL = '.'
      }

      override val symbol get() = SYMBOL
    }
  }

  data class Square(
    val point1: Case,
    val point2: Case,
    val point3: Case,
    val point4: Case,
  )

  data object OutOfBounds

  fun get(pos: Pos) = either {
    map
      .getOrElse(pos.x) { raise(OutOfBounds) }
      .getOrElse(pos.y) { raise(OutOfBounds) }
  }

  fun getOrThrow(pos: Pos) =
    get(pos).getOrElse { throw RuntimeException("Tried to get an out of bounds case") }

  fun getOrNull(pos: Pos) =
    get(pos).getOrNull()

  fun <T> map(block: (Case) -> T) =
    map.flatMap { row ->
      row.map(block)
    }

  fun Case.vectorFrom(other: Case) =
    Vector(
      x = pos.x - other.pos.x,
      y = pos.y - other.pos.y,
    )

  fun Pos.apply(vector: Vector) =
    Pos(
      x = x + vector.x,
      y = y + vector.y,
    )

  fun Case.apply(vector: Vector) =
    get(pos.apply(vector))

  fun Case.treesBelow(): List<Case.Tree> =
    (pos.x + 1..<size.x)
      .map { x -> getOrThrow(Pos(x, pos.y)) }
      .filterIsInstance<Case.Tree>()

  fun Case.treesBottomLeft(): List<Case.Tree> =
    (pos.x + 1..<size.x)
      .flatMap { x ->
        (pos.y..<size.y)
          .map { y -> getOrThrow(Pos(x, y)) }
      }
      .filterIsInstance<Case.Tree>()

  fun Case.Tree.squareWith(otherTree: Case.Tree): Square? = either {
    val currentTree = this@squareWith

    val vector = otherTree.vectorFrom(currentTree)
    val rotatedVector = vector.rotate90Clockwise()

    val point3 = currentTree.apply(rotatedVector).bind()
    val point4 = otherTree.apply(rotatedVector).bind()

    ensure(point3 is Case.Tree && point4 is Case.Tree) {}

    Square(
      point1 = currentTree,
      point2 = otherTree,
      point3 = point3,
      point4 = point4,
    )
  }.getOrNull()

  fun Case.Tree.getStraightSquares(): List<Square> =
    this.treesBelow().mapNotNull { tree ->
      this.squareWith(tree)
    }

  fun Case.getStraightSquares(): List<Square> =
    if (this is Case.Tree) this.getStraightSquares() else emptyList()

  fun getStraightSquares(): List<Square> =
    map { it.getStraightSquares() }.flatten()

  fun Case.Tree.getRotatedSquares(): List<Square> =
    this.treesBottomLeft().mapNotNull { tree ->
      this.squareWith(tree)
    }

  fun Case.getRotatedSquares(): List<Square> =
    if (this is Case.Tree) this.getRotatedSquares() else emptyList()

  fun getRotatedSquares(): List<Square> =
    map { it.getRotatedSquares() }.flatten()

  companion object {
    fun String.toMap() =
      split('\n')
        .mapIndexed { x, row ->
          row.mapIndexed { y, char ->
            val pos = Pos(x, y)
            when (char) {
              Case.Tree.SYMBOL -> Case.Tree(pos)
              Case.Empty.SYMBOL -> Case.Empty(pos)
              else -> throw RuntimeException("Invalid char in map: $char")
            }
          }
        }
        .let { Map(it) }
  }
}

object Day03 : Day(3) {
  override fun part1(input: String) =
    input.toMap().getStraightSquares().size

  override fun part2(input: String) =
    input.toMap().getRotatedSquares().size
}
