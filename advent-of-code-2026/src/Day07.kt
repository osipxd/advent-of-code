fun main() = task(7) {
    parseInput { lines().map(Expression::parse).associateBy(Expression::label) }

    part1 { mapping ->
        val target = "SHOVEL"
        val locations = mutableMapOf<String, Location>()
        val stack = ArrayDeque<Expression>()
        stack.add(mapping.getValue(target))

        while (stack.isNotEmpty()) {
            val expression = stack.removeFirst()
            if (expression.args.all { it in locations }) {
                val args = expression.args.map(locations::getValue)
                locations[expression.label] = expression.evaluate(args)
            } else {
                stack.add(expression)
                stack.addAll(expression.args.map(mapping::getValue))
            }
        }
        locations.getValue(target)
    }

    part2 { input-> TODO() }

    example(part1 = "10185,13797") {
        """
        A is at 10606,13707
        B is +17,-161 from A
        C is -91,+60 from D
        E is at 10379,13888
        G is +0,-0 from H
        SHOVEL is between F and C
        F is at 9960,13817
        D is between E and B
        """
    }
}

private data class Location(val x: Int, val y: Int) {
    override fun toString(): String = "$x,$y"
}

private class Expression(
    val label: String,
    val args: List<String>,
    val evaluate: (args: List<Location>) -> Location,
) {
    companion object {
        fun exact(label: String, x: Int, y: Int) =
            Expression(label, args = listOf()) {
                Location(x, y)
            }

        fun relative(label: String, point: String, dx: Int, dy: Int) =
            Expression(label, args = listOf(point)) { args ->
                val (x, y) = args.single()
                Location(x + dx, y + dy)
            }

        fun between(label: String, point1: String, point2: String) =
            Expression(label, args = listOf(point1, point2)) { args ->
                val (x1, y1) = args[0]
                val (x2, y2) = args[1]
                Location((x1 + x2) / 2, (y1 + y2) / 2)
            }

        fun parse(line: String): Expression {
            val (label, expression) = line.split(" is ", limit = 2)

            return when {
                expression.startsWith("at") -> {
                    val (x, y) = expression.removePrefix("at ").splitInts()
                    exact(label, x, y)
                }

                expression.startsWith("between") -> {
                    val (point1, point2) = expression.removePrefix("between ").split(" and ")
                    between(label, point1, point2)
                }

                else -> {
                    val (dff, point) = expression.split(" from ")
                    val (dx, dy) = dff.splitInts()
                    relative(label, point, dx, dy)
                }
            }
        }
    }
}
