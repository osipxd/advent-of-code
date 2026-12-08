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

        pattern.printValue()
        pattern.substring(spec.start - 1, spec.start - 1 + spec.length)
    }

    part2 { spec ->
        val cache = mutableListOf<LongRange>()

        fun findStep(index: Long): LongRange {
            val cached = cache.find { index in it }
            if (cached != null) return cached

            var step = 0L
            var length = spec.seed.length.toLong()
            while (length <= index) {
                step++
                length += step
            }

            return ((length - step)..<length).also { cache.add(it) }
        }

        tailrec fun trackBack(index: Long): Char {
            if (index < spec.seed.length) return spec.seed[index.toInt()]

            val stepRange = findStep(index)
            return trackBack(stepRange.nextIndex(index))
        }

        val start = START_SHIFT + spec.start - 1L
        val password = StringBuilder()
        for (i in 0..<spec.length) {
            password.append(trackBack(start + i))
        }

        password.toString()
    }

    example(part1 = "dceacbed", "edebcaac") {
        """
        Seed: abcde
        Password start: 60
        Password length: 8
        """
    }
}

private fun LongRange.nextIndex(index: Long): Long {
    val localIndex = index - first
    val sourceStart = last - first
    return sourceStart + sourceStart - localIndex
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
