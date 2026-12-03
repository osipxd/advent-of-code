private const val DAY = "Day02"

private const val PATTERN = "roygbv"

fun main() {
    fun input() = readInput(DAY)

    "Part 1" {
        part1("obbvb") shouldBe 16
        part1("vvvvvv") shouldBe 35
        measureAnswer { part1(input()) }
    }

    //"Part 2" {
    //    part2(testInput()) shouldBe 0
    //    measureAnswer { part2(input()) }
    //}
}

private fun part1(program: String): Int {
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

private fun part2(input: String): Int = TODO()

private fun readInput(name: String) = readText(name)