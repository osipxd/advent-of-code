import lib.matrix.Matrix
import lib.matrix.Position
import lib.matrix.positionsOf
import lib.matrix.toMatrix

private typealias Map = Matrix<Char>

fun main() = task(3) {
    parseInput { lines().toMatrix() }

    part1 { map ->
        map.rows().sumOf { row -> row.positionsOf('#').countPairs(map::isSquare) }
    }

    part2 { map ->
        val trees = map.positionsOf('#').toList()
        trees.countPairs { pos1, pos2 -> pos2.column > pos1.column && map.isSquare(pos1, pos2) }
    }

    example(part1 = 5) {
        """
        #.#.#
        .....
        #.#.#
        .....
        #.#.#
        """
    }

    example(part2 = 196) {
        """
        #######
        #######
        #######
        #######
        #######
        #######
        #######
        """
    }
}

private fun Map.isSquare(pos1: Position, pos2: Position): Boolean {
    val (row1, col1) = pos1
    val (row2, col2) = pos2
    val deltaRow = row2 - row1
    val deltaCol = col2 - col1

    return getOrNull(row1 + deltaCol, col1 - deltaRow) == '#' && getOrNull(row2 + deltaCol, col2 - deltaRow) == '#'
}

// Utils

inline fun <T> List<T>.countPairs(predicate: (T, T) -> Boolean): Int {
    var count = 0
    for (i in indices) for (j in (i + 1)..lastIndex) if (predicate(get(i), get(j))) count++
    return count
}
