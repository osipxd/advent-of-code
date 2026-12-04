import lib.PairOf
import kotlin.time.Duration
import kotlin.time.measureTimedValue

/**
 * Declares and runs a puzzle of the day. The day name is taken from the calling file, e.g. `Day03.kt` -> `Day03`.
 *
 * Usage:
 * ```
 * fun main() = task(1) {
 *     parseInput { lines.toMatrix() }
 *
 *     part1 { map -> ... }
 *     part2("naive") { map -> ... }
 *     part2("fast") { map -> ... }
 *
 *     example(part1 = 0) { "#.#" }
 *     answers(part1 = 400)
 * }
 * ```
 */
fun <T> task(number: Int, body: DayScope<T>.() -> Unit) {
    val name = "Day${number.toString().padStart(2, '0')}"
    DayScope<T>(name).apply(body).run()
}

private typealias Solution<T> = (T) -> Any

class DayScope<T>(private val name: String) {
    private var parse: Input.() -> T = {
        @Suppress("UNCHECKED_CAST")
        this as T
    }

    private var part1Solutions = mutableListOf<Solution<T>>()
    private var part2Solutions = mutableListOf<Solution<T>>()
    private val examples = mutableListOf<Example>()
    private var answers: Answers? = null

    fun parseInput(block: Input.() -> T) {
        parse = block
    }

    fun part1(solution: Solution<T>) {
        part1Solutions += solution
    }

    fun part2(solution: Solution<T>) {
        part2Solutions += solution
    }

    fun example(part1: Any? = null, part2: Any? = null, text: () -> String) {
        examples += Example(
            input = Input(text().trimIndent()),
            expected = Answers(part1, part2),
        )
    }

    fun answers(part1: Any? = null, part2: Any? = null) {
        answers = Answers(part1, part2)
    }

    internal fun run() {
        val dayInput = Input(readText(this.name))
        runSolutions(
            "Part 1",
            part1Solutions,
            examples.mapNotNull { it.part1Case() },
            TestCase(dayInput, answers?.part1)
        )
        runSolutions(
            "Part 2",
            part2Solutions,
            examples.mapNotNull { it.part2Case() },
            TestCase(dayInput, answers?.part2)
        )
    }

    private fun runSolutions(
        name: String,
        solutions: List<Solution<T>>,
        examples: List<TestCase>,
        realCase: TestCase,
    ) {
        if (solutions.isEmpty()) return

        println()
        println("=== $name ===")
        for (solution in solutions) {
            try {
                for ((i, example) in examples.withIndex()) {
                    solution.runTestCase("Example ${i + 1}", example)
                }

                val (parsing, solving) = solution.runTestCase("Answer", realCase)
                println("(parsed in $parsing, solved in $solving)")
            } catch (_: NotImplementedError) {
                println("Not implemented")
            }
        }
    }

    private fun Solution<T>.runTestCase(name: String, case: TestCase): PairOf<Duration> {
        val (parsed, parsingDuration) = measureTimedValue { parse.invoke(case.input) }
        val (answer, solvingDuration) = measureTimedValue { invoke(parsed) }
        val status = when (case.expected?.toString()) {
            answer.toString() -> "✅"
            null -> ""
            else -> "❌ (${case.expected} != $answer)"
        }
        println("${"$name:".padStart(10)} $answer $status")
        return parsingDuration to solvingDuration
    }

    private class Example(val input: Input, val expected: Answers) {
        fun part1Case() = expected.part1?.let { TestCase(input, it) }
        fun part2Case() = expected.part2?.let { TestCase(input, it) }
    }

    private class TestCase(val input: Input, val expected: Any?)

    private class Answers(val part1: Any?, val part2: Any?) {
        init {
            check(part1 != null || part2 != null) { "At least one of part1 or part2 must be specified" }
        }
    }
}

class Input(text: String) {
    val text: String = text.removeSuffix("\n")
    fun lines(): List<String> = text.lines()
}
