private const val PATTERN = "roygbv"

fun main() = task(2) {
    parseInput { text }

    part1(::calculateDistance)

    part2 { program ->
        val counts = program.groupingBy { it }.eachCount()
        val rearranged = buildString {
            for (color in "r" + PATTERN.drop(1).reversed()) {
                repeat(counts.getOrDefault(color, 0)) { append(color) }
            }
        }
        calculateDistance(rearranged)
    }

    example(part1 = 16) { "obbvb" }
    example(part1 = 35) { "vvvvvv" }
    example(part2 = 32) { "rybryb" }
    example(part2 = 103) { "roygbvroygbvroygbv" }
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
