import lib.rangeOfSize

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
        val cachedSteps = mutableListOf<Step>()

        fun findStep(index: Long): Step {
            val cached = cachedSteps.find { index in it.range }
            if (cached != null) return cached

            var step = 0
            var length = spec.seed.length.toLong()
            while (length <= index) {
                step++
                length += step
            }

            return Step(step, length).also { cachedSteps.add(it) }
        }

        tailrec fun trackBack(index: Long): Char {
            if (index < spec.seed.length) return spec.seed[index.toInt()]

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
