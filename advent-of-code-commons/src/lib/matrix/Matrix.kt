package lib.matrix

import printValue
import readLines

/**
 * 2-dimensional matrix.
 * Assumes that the given [lines] are all equal by length.
 */
class Matrix<T>(
    val rowCount: Int,
    val columnCount: Int,
    value: (row: Int, column: Int) -> T,
): Iterable<T> {

    val lastRowIndex: Int = rowCount - 1
    val rowIndices: IntRange = 0..lastRowIndex

    val lastColumnIndex: Int = columnCount - 1
    val columnIndices: IntRange = 0..lastColumnIndex

    private val values: MutableList<T> = MutableList(rowCount * columnCount) { i ->
        value(i / columnCount, i % columnCount)
    }

    constructor(lines: List<List<T>>) : this(
        rowCount = lines.size,
        columnCount = lines.first().size,
        value = { row, column -> lines[row][column] }
    )

    fun rows(): List<MatrixRow<T>> = rowIndices.map(::row)

    fun row(row: Int): MatrixRow<T> = MatrixRow(this, row)

    fun column(column: Int): List<T> = buildList {
        for (row in rowIndices) add(this@Matrix[row, column])
    }

    operator fun get(row: Int, column: Int): T = values[index(row, column)]

    operator fun set(row: Int, column: Int, value: T) {
        values[index(row, column)] = value
    }

    fun getOrNull(row: Int, column: Int): T? =
        if (row in rowIndices && column in columnIndices) get(row, column) else null

    private fun index(row: Int, column: Int): Int = row * columnCount + column

    override fun iterator(): Iterator<T> = values.iterator()
}

/** Read-only view of the [rowIndex]-th row of the [matrix]. */
class MatrixRow<T>(private val matrix: Matrix<T>, val rowIndex: Int) : AbstractList<T>() {
    override val size: Int get() = matrix.columnCount
    override fun get(index: Int): T = matrix[rowIndex, index]
}

fun Matrix<*>.positions(): Sequence<Position> =
    sequence { for (row in rowIndices) for (column in columnIndices) yield(Position(row, column)) }

fun <T> Matrix<T>.firstPositionOf(value: T): Position = positionsOf(value).first()

fun <T> Matrix<T>.positionsOf(value: T): Sequence<Position> = valuePositions { it == value }

fun <T> MatrixRow<T>.positionsOf(value: T): List<Position> =
    indices.filter { this[it] == value }.map { Position(rowIndex, it) }

inline fun <T> Matrix<T>.valuePositions(crossinline predicate: (T) -> Boolean): Sequence<Position> =
    positions().filter { predicate(this[it]) }

fun <T> List<List<T>>.toMatrix(): Matrix<T> = Matrix(this)

@JvmName("toMatrixChar")
fun List<String>.toMatrix(): Matrix<Char> = this.map(String::toList).toMatrix()

/** Prints matrix row by row representing each element as a char. */
fun <T> Matrix<T>.debugPrint(transform: (position: Position, value: T) -> Char) {
    for (row in rowIndices) {
        columnIndices.joinToString(separator = "") { col -> transform(Position(row, col), this[row, col]).toString() }
            .printValue()
    }
}

@JvmName("debugPrintChar")
fun Matrix<Char>.debugPrint(transform: (position: Position, value: Char) -> Char = { _, c -> c }) {
    debugPrint<Char>(transform)
}

fun readMatrix(fileName: String): Matrix<Char> = readMatrix(fileName) { line -> line.map { it } }
fun <T> readMatrix(fileName: String, lineElements: (String) -> List<T>): Matrix<T> =
    readLines(fileName, lineElements).toMatrix()
