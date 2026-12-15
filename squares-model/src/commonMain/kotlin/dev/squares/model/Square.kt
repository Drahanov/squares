package dev.squares.model

/** A board square. [file] 0..7 = a..h, [rank] 0..7 = 1..8. */
public data class Square(val file: Int, val rank: Int) {
    init { require(file in 0..7 && rank in 0..7) { "Square out of range: $file,$rank" } }

    override fun toString(): String = "${'a' + file}${rank + 1}"

    public companion object {
        public fun parse(name: String): Square {
            require(name.length == 2) { "Bad square: $name" }
            return Square(name[0] - 'a', name[1] - '1')
        }
    }
}
