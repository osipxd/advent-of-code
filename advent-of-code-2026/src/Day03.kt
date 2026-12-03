import lib.matrix.Matrix
import lib.matrix.Position
import lib.matrix.positionsOf
import lib.matrix.readMatrix
import kotlin.collections.filter

private const val DAY = "Day03"

private typealias Map = Matrix<Char>

fun main() {
    fun testInput(i: Int) = readInput("${DAY}_test$i")
    fun input() = readInput(DAY)

    "Part 1" {
        part1(testInput(1)) shouldBe 5
        measureAnswer { part1(input()) }
    }

    "Part 2" {
        part2(testInput(2)) shouldBe 196
        measureAnswer { part2(input()) }
    }
}

private fun part1(map: Map): Int {
    var count = 0
    for (row in map.rowIndices) {
        for (col1 in map.treeColumns(row, 0)) {
            for (col2 in map.treeColumns(row, col1 + 1)) {
                val delta = col2 - col1
                if (map.getOrNull(row + delta, col1) == '#' && map.getOrNull(row + delta, col2) == '#') {
                    count++
                }
            }
        }
    }
    return count
}

private fun Map.treeColumns(row: Int, startCol: Int = 0) = (startCol..lastColumnIndex).filter { getOrNull(row, it) == '#' }

private fun part2(map: Map): Int {
    var count = 0
    val trees = map.positionsOf('#').toList()

    for (i in trees.indices) {
        val pos1 = trees[i]
        for (j in i..trees.lastIndex) {
            val pos2 = trees[j]
            if (pos2.column > pos1.column && map.isSquare(pos1, pos2)) count++
        }
    }

    return count
}

private fun Map.isSquare(pos1: Position, pos2: Position): Boolean {
    val (row1, col1) = pos1
    val (row2, col2) = pos2
    val deltaRow = row2 - row1
    val deltaCol = col2 - col1

    return getOrNull(row1 + deltaCol, col1 - deltaRow) == '#' && getOrNull(row2 + deltaCol, col2 - deltaRow) == '#'
}

private fun readInput(name: String) = readMatrix(name)