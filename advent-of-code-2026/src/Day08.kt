import lib.rangeOfSize
import kotlin.math.ceil
import kotlin.math.sqrt

private const val START_SHIFT = 100_000_000_000_000

fun main() = task(8) {
    parseInput { PasswordSpec.parse(lines()) }

    part1 { spec ->
        var step = 1
        val pattern = StringBuilder(spec.seed)
        while (pattern.length < (spec.start + spec.length)) {
            pattern.append(pattern.substring(step - 1, step - 1 + step).reversed())
            step++
        }

        pattern.substring(spec.start - 1, spec.start - 1 + spec.length)
    }

    part2 { spec ->
        val seedLength = spec.seed.length

        // Sum of an arithmetic progression: seedLength + step(step + 1) / 2
        fun lengthAfter(step: Int): Long = seedLength + step.toLong() * (step + 1) / 2

        fun findStep(index: Long): Step {
            // Solve the progression:
            //   0 = step^2 + step - 2(length - seedLength)
            // Quadratic formula: (-b + sqrt(b^2 - 4ac)) / 2a, with a = 1, b = 1, c = -2(length - seedLength):
            //   (sqrt(1 + 8(length - seedLength)) - 1) / 2
            val minimalLength = index + 1
            val step = ceil((sqrt(1 + 8.0 * (minimalLength - seedLength)) - 1) / 2).toInt()
            return Step(step, lengthAfter(step))
        }

        tailrec fun trackBack(index: Long): Char {
            if (index < seedLength) return spec.seed[index.toInt()]

            val step = findStep(index)
            return trackBack(step.sourceIndex(index))
        }

        // Track back every password character
        val passwordRange = (START_SHIFT + spec.start - 1L) rangeOfSize spec.length
        passwordRange.map(::trackBack).joinToString("")
    }

    example(part1 = "dceacbed", "edebcaac") {
        """
        Seed: abcde
        Password start: 60
        Password length: 8
        """
    }
}

private class Step(val step: Int, length: Long) {
    val range: LongRange = (length - step) rangeOfSize step

    fun sourceIndex(index: Long): Long {
        val localIndex = index - range.first
        val sourceStart = step - 1
        return sourceStart + sourceStart - localIndex
    }
}

private class PasswordSpec(
    val seed: String,
    val start: Int,
    val length: Int,
) {
    companion object {
        fun parse(input: List<String>): PasswordSpec {
            val seed = input[0].substringAfter("Seed: ")
            val start = input[1].substringAfter("Password start: ").toInt()
            val length = input[2].substringAfter("Password length: ").toInt()
            return PasswordSpec(seed, start, length)
        }
    }
}
