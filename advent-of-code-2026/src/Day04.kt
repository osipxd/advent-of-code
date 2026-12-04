fun main() = task(4) {
    parseInput { lines() }

    part1 { input -> input.sumOf(::minimalCost) }
    part2 { input -> minimalCost(input.joinToString(separator = "")) }

    example(part1 = 16) {
        """
        rgbrgbrgbr
        ?rv
        o??v???y
        ??bg?v??
        ??b?????
        ???
        """
    }

    example(part2 = 16) {
        """
        rro??
        ?g
        ?g???
        ??r?????
        ??g?
        ??
        yy?v?o
        ???v
        b?g??
        ?y??v?or
        ????r?o
        ??
        ?????
        ?r??v?r
        """
    }
}

private fun minimalCost(barcode: String): Int {
    for (length in 1..barcode.length) {
        val instructions = barcode.take(length).toCharArray()
        if (areValidInstructions(barcode, instructions)) return length
    }
    error("No valid instruction found")
}

private fun areValidInstructions(barcode: String, instructions: CharArray): Boolean {
    var instructionIndex = 0
    for (i in instructions.size..barcode.lastIndex) {
        val instruction = instructions[instructionIndex]
        val color = barcode[i]
        if (instruction == '?') instructions[instructionIndex] = color
        else if (color != '?' && color != instruction) return false
        instructionIndex = (instructionIndex + 1) % instructions.size
    }
    return true
}
