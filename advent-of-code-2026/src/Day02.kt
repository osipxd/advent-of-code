private const val DAY = "Day02"

private const val PATTERN = "roygbv"

fun main() {
    fun input() = readInput(DAY)

    "Part 1" {
        part1("obbvb") shouldBe 16
        part1("vvvvvv") shouldBe 35
        measureAnswer { part1(input()) }
    }

    "Part 2" {
        part2("rybryb") shouldBe 32
        part2("roygbvroygbvroygbv") shouldBe 103
        measureAnswer { part2(input()) }
    }
}

private fun part1(program: String): Int = calculateDistance(program)

private fun part2(program: String): Int {
    val counts = program.groupingBy { it }.eachCount()
    val rearranged = buildString {
        for (color in "r" + PATTERN.drop(1).reversed()) {
            repeat(counts.getOrDefault(color, 0)) { append(color) }
        }
    }
    return calculateDistance(rearranged)
}

private fun calculateDistance(program: String): Int {
    var distance = 0
    var patternIndex = 0
    for (color in program) {
        val targetIndex = PATTERN.indexOf(color)
        var delta = targetIndex - patternIndex
        if (delta <= 0) delta += PATTERN.length
        distance += delta
        patternIndex = targetIndex
    }

    return distance
}

private fun readInput(name: String) = readText(name)