private typealias Position = Pair<Int, Int>

fun main() = task(6) {
    parseInput { lines().map(Connection::parse) }

    part1 { input ->
        val grid = Grid.build(input)
        var center: Int?
        do {
            grid.dropOuterCircle()
            center = grid.singleOrNull()
        } while (center == null)

        center
    }

    part2 { input ->
        val grid = Grid.build(input)
        val target = 2026
        val positions = mutableMapOf(
            1 to Position(47, 30),
            2 to Position(29, 59),
            3 to Position(56, 35),
        )

        // Trim the grid a bit. Because why not?
        while ((positions.keys + target).none(grid::isOuterCircle)) {
            grid.dropOuterCircle()
        }
        check(grid.isOuterCircle(1) && grid.isOuterCircle(3)) {
            "Points 1 and 3 are expected to show bottom-right corner"
        }

        // Find top and right side points
        val corners = grid.corners()
        val (topRight, topLeft, bottomRight) = corners.sortedBy { grid.path(it, 1).size }
        val topSide = grid.path(topLeft, topRight)
        val rightSide = grid.path(topRight, bottomRight)

        // Now we can calculate relative position of the target
        val diffTop = grid.path(target) { it in topSide }.size
        val diffRight = grid.path(target) { it in rightSide }.size

        val x = positions.getValue(3).first - diffRight
        val y = positions.getValue(1).second + diffTop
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

private class Grid {
    private val connections: MutableMap<Int, MutableList<Int>> = mutableMapOf()
    private val outerCircle: MutableSet<Int> = mutableSetOf()

    fun isOuterCircle(light: Int) = light in outerCircle
    fun corners() = outerCircle.filter { connections[it]?.size == 2 }

    fun path(from: Int, to: Int) = path(from, reached = { it == to })

    fun path(from: Int, reached: (Int) -> Boolean): Set<Int> {
        val seen = mutableSetOf<Int>()
        val queue = ArrayDeque<Pair<Int, Set<Int>>>()

        fun addNext(next: Int, distance: Set<Int>) {
            if (seen.add(next)) queue.add(next to distance)
        }

        addNext(from, emptySet())
        while (queue.isNotEmpty()) {
            val (current, path) = queue.removeFirst()
            if (reached(current)) return path
            connections[current]?.forEach { addNext(it, path + it) }
        }
        error("No path found")
    }

    fun singleOrNull(): Int? = connections.keys.singleOrNull()

    fun addConnection(connection: Connection) {
        update(connection.from) { addAll(connection.to) }
        connection.to.forEach { update(it) { add(connection.from) } }
    }

    fun dropOuterCircle() {
        for (light in outerCircle.toList()) {
            val connected = connections[light] ?: continue
            connected.forEach { update(it) { remove(light) } }
            remove(light)
        }
    }

    private fun update(from: Int, block: MutableList<Int>.() -> Unit) {
        val list = connections.getOrPut(from) { mutableListOf() }
        block(list)
        when {
            list.size == 4 -> outerCircle.remove(from)
            else -> outerCircle.add(from)
        }
    }

    private fun remove(light: Int) {
        connections.remove(light)
        outerCircle.remove(light)
    }

    companion object {
        fun build(connections: List<Connection>): Grid {
            val grid = Grid()
            for (connection in connections) grid.addConnection(connection)
            return grid
        }
    }
}

private class Connection(val from: Int, val to: List<Int>) {

    companion object {
        fun parse(input: String): Connection {
            val (from, to) = input.split("-")
            return Connection(from.toInt(), to.split(",").map(String::toInt))
        }
    }
}