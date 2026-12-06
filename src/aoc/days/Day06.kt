package aoc.days

import aoc.Day
import aoc.days.AirField.Companion.toManual
import aoc.days.Coordinates.Known.Companion.to
import kotlin.math.roundToInt
import kotlin.math.sqrt

private typealias LightId = Int
private typealias Distance = Int

sealed interface Coordinates {
  object Unknown : Coordinates
  data class Known(
    val x: Int,
    val y: Int,
  ) : Coordinates {
    operator fun plus(other: Known) = Known(x + other.x, y + other.y)
    operator fun minus(other: Known) = Known(x - other.x, y - other.y)
    operator fun times(n: Int) = Known(x * n, y * n)
    operator fun div(n: Int) = Known(x / n, y / n)

    override fun toString() = "$x,$y"

    companion object {
      infix fun Int.to(other: Int) = Coordinates.Known(this, other)
    }
  }
}

private class Light(val id: LightId) {
  val neighbors: Set<Light>
    field = mutableSetOf<Light>()

  var coordinates: Coordinates = Coordinates.Unknown
    private set

  fun addNeighbor(light: Light) {
    neighbors += light
  }

  fun addNeighbors(lights: List<Light>) {
    neighbors += lights
  }

  fun setCoordinatesTo(coordinates: Coordinates.Known) {
    this.coordinates = coordinates
  }

  val knownCoordinates: Coordinates.Known
    get() = coordinates as? Coordinates.Known ?: error("Light $id has no coordinates yet")

  override fun toString() = id.toString()
}

private class LightManual(source: String) {
  val instructions: Map<LightId, List<LightId>> =
    source.split('\n').associate { row ->
      row.split('-').let { [source, neighbors] ->
        source.toInt() to neighbors.split(',').map { it.toInt() }
      }
    }

  val lightIds: Set<LightId> = instructions.keys + instructions.values.flatten()
}

private class AirField(manual: LightManual) {
  private val lights: Map<LightId, Light> = manual.lightIds.associateWith { Light(it) }

  val numberOfLights = lights.size
  val width = sqrt(numberOfLights.toDouble()).roundToInt()
  val corners: List<Light>

  init {
    manual.instructions.forEach { [id, neighborsId] ->
      val neighbors = neighborsId.map { lights.getValue(it) }
      val source = lights.getValue(id)

      source.addNeighbors(neighbors)
      neighbors.forEach { it.addNeighbor(source) }
    }
    corners = lights.values.filter { it.neighbors.size == 2 }
  }

  fun getLightsMinDistanceFrom(light: Light): Map<Light, Distance> {
    val distances = mutableMapOf(light to 0)

    var current = listOf(light)
    var distance = 0

    while (current.isNotEmpty()) {
      current = current
        .flatMap { it.neighbors }
        .filter { it !in distances }
        .distinct()

      distance++
      current.forEach { distances[it] = distance }
    }

    val unreached = lights.values.filter { it !in distances }
    check(unreached.isEmpty()) { "Lights $unreached can't be reached from light $light" }

    return distances
  }

  fun getCenter(): Light =
    corners
      .map { getLightsMinDistanceFrom(it) }
      .let { distancesFromCorners ->
        lights.values.associateWith { light -> distancesFromCorners.maxOf { it.getValue(light) } }
      }
      .minBy { it.value }
      .key

  /**
   * Position of each light in the grid as we read it, from 0 to [width] - 1 on both axes.
   *
   * origin ──────── edgeCorner     x = (d0 - d1 + width - 1) / 2
   *   │    d0 ╲   ╱ d1             y = d0 - x
   *   │        light
   */
  private fun gridPositions(): Map<Light, Coordinates.Known> {
    val origin = corners.first()
    val distancesFromOrigin = getLightsMinDistanceFrom(origin)
    val edgeCorner = corners.first { distancesFromOrigin.getValue(it) == width - 1 }
    val distancesFromEdgeCorner = getLightsMinDistanceFrom(edgeCorner)

    return lights.values.associateWith { light ->
      val d0 = distancesFromOrigin.getValue(light)
      val d1 = distancesFromEdgeCorner.getValue(light)
      val x = (d0 - d1 + width - 1) / 2
      Coordinates.Known(x, d0 - x)
    }
  }

  fun setBaseCoordinates(base: Map<LightId, Coordinates.Known>) = also {
    val positions = gridPositions()
    fun positionOf(id: LightId) = positions.getValue(lights.getValue(id))

    val [anchorId, anchorTarget] = base.entries.first()

    val transform = ORIENTATIONS.firstNotNullOfOrNull { orient ->
      val shift = anchorTarget - orient(positionOf(anchorId))
      val transform = { position: Coordinates.Known -> orient(position) + shift }
      transform.takeIf { base.all { [id, target] -> transform(positionOf(id)) == target } }
    } ?: error("No rotation or flip of the grid puts the lights at $base")

    positions.forEach { [light, position] -> light.setCoordinatesTo(transform(position)) }
  }

  fun getCoordinatesOf(light: LightId): Coordinates.Known =
    lights.getValue(light).knownCoordinates

  companion object {
    fun String.toManual() = LightManual(this)

    private val ORIENTATIONS: List<(Coordinates.Known) -> Coordinates.Known> =
      listOf(
        { Coordinates.Known(it.x, it.y) },
        { Coordinates.Known(-it.y, it.x) },
        { Coordinates.Known(-it.x, -it.y) },
        { Coordinates.Known(it.y, -it.x) },
        { Coordinates.Known(-it.x, it.y) },
        { Coordinates.Known(it.x, -it.y) },
        { Coordinates.Known(it.y, it.x) },
        { Coordinates.Known(-it.y, -it.x) },
      )
  }
}

object Day06 : Day(6) {
  override fun part1(input: String) =
    AirField(input.toManual()).getCenter().id

  override fun part2(input: String) =
    AirField(input.toManual())
      .setBaseCoordinates(
        mapOf(
          1 to (47 to 30),
          2 to (29 to 59),
          3 to (56 to 35),
        ),
      )
      .getCoordinatesOf(2026)
}
