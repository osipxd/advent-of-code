fun main() = task(1) {
    parseInput { lines().map(String::toLong) }

    part1 { input ->
        sortedByFrequency(input).takeLast(3).reduce(Long::times)
    }

    part2 { input ->
        sortedByFrequency(input).take(3).reduce(Long::times)
    }

    example(part1 = 186276, part2 = 193050) {
        """
        57
        57
        55
        57
        76
        78
        57
        45
        43
        78
        43
        76
        43
        78
        57
        45
        57
        76
        43
        43
        76
        """
    }
}

private fun sortedByFrequency(input: List<Long>) =
    input.groupingBy { it }.eachCount().entries.sortedBy { it.value }.map { it.key }
