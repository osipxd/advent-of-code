fun main() = task(6) {
    parseInput { lines().map(Connection::parse) }

    part1 { input ->
        val grid = Grid(input)
        var center: Int?
        do {
            grid.dropOuterCircle()
            center = grid.singleOrNull()
        } while (center == null)

        center
    }

    part2 { input ->
        val grid = Grid(input)
        val target = 2026

        val point1 = Point(47, 30)
        val point3 = Point(56, 35)
        val anchorPoints = listOf(1, 3)

        // Trim the grid a bit, so points 1 and 3 are on the sides of the grid
        while (anchorPoints.none(grid::isOuterCircle)) grid.dropOuterCircle()
        check(anchorPoints.all(grid::isOuterCircle)) { "Points 1 and 3 are expected to show top-right corner" }

        // Find top and right sides
        val corners = grid.corners()
        val (topRight, topLeft, bottomRight) = corners.sortedBy { grid.path(it, 1).size }
        val topSide = grid.path(topLeft, topRight)
        val rightSide = grid.path(topRight, bottomRight)

        // Now we can calculate relative position of the target
        val diffTop = grid.path(target) { it in topSide }.size
        val diffRight = grid.path(target) { it in rightSide }.size

        val x = point3.x - diffRight
        val y = point1.y + diffTop
        "$x,$y"
    }

    example(part1 = 6) {
        """
        7-8
        6-9,8
        1-4,6
        5-7,6,2
        9-2,4
        3-1
        8-3
        """
    }
}

private class Grid(initialConnections: List<Connection>) {
    private val connections: MutableMap<Int, MutableSet<Int>> = mutableMapOf()
    private val outerCircle: MutableSet<Int> = mutableSetOf()

    init {
        for (connection in initialConnections) addConnection(connection)
    }

    fun isOuterCircle(light: Int) = light in outerCircle
    fun corners() = outerCircle.filter { connections[it]?.size == 2 }

    fun path(from: Int, to: Int) = path(from, reached = { it == to })

    fun path(from: Int, reached: (Int) -> Boolean): Set<Int> {
        val parents = mutableMapOf<Int, Int?>(from to null)
        val queue = ArrayDeque<Int>()
        queue.add(from)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (reached(current)) {
                return generateSequence(current) { parents[it] }.takeWhile { it != from }.toSet()
            }
            connections[current]?.forEach { next ->
                if (next !in parents) {
                    parents[next] = current
                    queue.add(next)
                }
            }
        }
        error("No path found")
    }

    fun singleOrNull(): Int? = connections.keys.singleOrNull()

    private fun addConnection(connection: Connection) {
        update(connection.from) { addAll(connection.to) }
        connection.to.forEach { update(it) { add(connection.from) } }
    }

    fun dropOuterCircle() {
        check(outerCircle.isNotEmpty()) { "Outer circle is empty" }
        for (light in outerCircle.toList()) {
            val connected = connections.getValue(light)
            connected.forEach { update(it) { remove(light) } }
            remove(light)
        }
    }

    private fun update(from: Int, block: MutableSet<Int>.() -> Unit) {
        val neighbors = connections.getOrPut(from) { mutableSetOf() }
        block(neighbors)
        if (neighbors.size < 4) outerCircle.add(from) else outerCircle.remove(from)
    }

    private fun remove(light: Int) {
        connections.remove(light)
        outerCircle.remove(light)
    }
}

private class Point(val x: Int, val y: Int)

private class Connection(val from: Int, val to: List<Int>) {

    companion object {
        fun parse(input: String): Connection {
            val (from, to) = input.split("-")
            return Connection(from.toInt(), to.split(",").map(String::toInt))
        }
    }
}