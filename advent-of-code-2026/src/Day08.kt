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

    part2 { input ->
        TODO()
    }

    example(part1 = "dceacbed") {
        """
        Seed: abcde
        Password start: 60
        Password length: 8
        """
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
