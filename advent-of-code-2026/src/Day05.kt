fun main() = task(5) {
    parseInput { text.split(" ").map { it.trim('[', ']') }.map(Operation::parse) }

    part1 { operations -> countNumbers(operations, pressesLimit = 3) }
    part2 { operations -> countNumbers(operations, isValid = { it <= 9999 }) }

    example(part1 = 4268, part2 = 35332647) { "[9] [*9] [/2] [1->9] [oct] [bksp]" }
}

private fun countNumbers(
    operations: List<Operation>,
    pressesLimit: Int = -1,
    isValid: (Int) -> Boolean = { true },
): Int {
    val seen = mutableMapOf<Int, Int>()
    val queue = ArrayDeque<Pair<Int, Int>>()

    fun addNext(value: Int, presses: Int) {
        val seenPresses = seen[value]
        if (seenPresses == null || presses < seenPresses) {
            seen[value] = presses
            if (pressesLimit == -1 || presses < pressesLimit) queue.add(value to presses)
        }
    }

    addNext(value = 0, presses = 0)
    while (queue.isNotEmpty()) {
        val (value, presses) = queue.removeFirst()
        for (operation in operations) {
            val nextValue = operation.execute(value)
            if (isValid(nextValue)) addNext(nextValue, presses + 1)
        }
    }

    return seen.keys.sum()
}

private fun interface Operation {
    fun execute(current: Int): Int

    companion object {
        val Oct = Operation { it.toString(radix = 8).toInt() }
        val Bksp = Operation { it / 10 }
        fun Append(digit: Int) = Operation { it * 10 + digit }
        fun Multiply(digit: Int) = Operation { it * digit }
        fun Divide(digit: Int) = Operation { it / digit }
        fun Replace(from: Char, to: Char) = Operation { it.toString().replace(from, to).toInt() }

        fun parse(notation: String): Operation = when {
            notation == "oct" -> Oct
            notation == "bksp" -> Bksp
            notation.startsWith("/") -> Divide(notation[1].digitToInt())
            notation.startsWith("*") -> Multiply(notation[1].digitToInt())
            notation.contains("->") -> Replace(notation[0], notation[3])
            else -> Append(notation.toInt())
        }
    }
}
