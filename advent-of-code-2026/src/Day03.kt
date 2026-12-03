import lib.matrix.Matrix
import lib.matrix.Position
import lib.matrix.positionsOf
import lib.matrix.readMatrix
import lib.pairCombinations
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
    val trees = map.positionsOf('#').toList()
    return trees.pairCombinations().count { (pos1, pos2) -> pos1.row == pos2.row && map.isSquare(pos1, pos2) }
}

private fun part2(map: Map): Int {
    val trees = map.positionsOf('#').toList()
    return trees.pairCombinations().count { (pos1, pos2) -> pos2.column > pos1.column && map.isSquare(pos1, pos2) }
}

private fun Map.isSquare(pos1: Position, pos2: Position): Boolean {
    val (row1, col1) = pos1
    val (row2, col2) = pos2
    val deltaRow = row2 - row1
    val deltaCol = col2 - col1

    return getOrNull(row1 + deltaCol, col1 - deltaRow) == '#' && getOrNull(row2 + deltaCol, col2 - deltaRow) == '#'
}

private fun readInput(name: String) = readMatrix(name)