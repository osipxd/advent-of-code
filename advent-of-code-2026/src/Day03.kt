import lib.matrix.Matrix
import lib.matrix.readMatrix
import kotlin.collections.filter

private const val DAY = "Day03"

private typealias Map = Matrix<Char>

fun main() {
    fun testInput() = readInput("${DAY}_test")
    fun input() = readInput(DAY)

    "Part 1" {
        part1(testInput()) shouldBe 5
        measureAnswer { part1(input()) }
    }

    //"Part 2" {
    //    part2(testInput()) shouldBe 0
    //    measureAnswer { part2(input()) }
    //}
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

private fun part2(input: Map): Int = TODO()

private fun readInput(name: String) = readMatrix(name)