private const val DAY = "Day01"

fun main() {
    fun testInput() = readInput("${DAY}_test")
    fun input() = readInput(DAY)

    "Part 1" {
        part1(testInput()) shouldBe 186276
        measureAnswer { part1(input()) }
    }

    "Part 2" {
        part2(testInput()) shouldBe 193050
        measureAnswer { part2(input()) }
    }
}

private fun part1(input: List<Long>): Long = sortedByFrequency(input).takeLast(3).reduce(Long::times)
private fun part2(input: List<Long>): Long = sortedByFrequency(input).take(3).reduce(Long::times)

private fun sortedByFrequency(input: List<Long>) =
    input.groupingBy { it }.eachCount().entries.sortedBy { it.value }.map { it.key }

private fun readInput(name: String) = readLines(name, String::toLong)