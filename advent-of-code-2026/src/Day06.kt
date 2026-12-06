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
        TODO()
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