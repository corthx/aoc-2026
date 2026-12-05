package aoc

import arrow.core.Either
import arrow.core.raise.either

/**
 * @return List<T> if all items are of type [T]. The index of the first not item not being an instance of [T]
 */
inline fun <reified T> Iterable<*>.allInstanceOf(): Either<Int, List<T>> = either {
  mapIndexed { i, it ->
    if (it is T) it else raise(i)
  }
}

/**
 * @return a new list with the item at [index] replaced by [value]
 */
fun <T> List<T>.with(index: Int, value: T): List<T> =
  toMutableList().apply { this[index] = value }
