fun main() = task(4) {
    parseInput { lines() }

    part1 { input -> input.sumOf(::minimalCost) }

    part2 { input ->
        TODO()
    }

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
}

private fun minimalCost(barcode: String): Int {
    for (length in 1..barcode.length) {
        val instruction = barcode.take(length).toCharArray()
        if (isValidInstruction(barcode, instruction)) return length
    }
    error("No valid instruction found")
}

private fun isValidInstruction(barcode: String, instructions: CharArray): Boolean {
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
