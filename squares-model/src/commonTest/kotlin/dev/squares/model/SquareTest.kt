package dev.squares.model

import kotlin.test.Test
import kotlin.test.assertEquals

class SquareTest {
    @Test fun toStringUsesAlgebraicName() = assertEquals("h8", Square(7, 7).toString())
    @Test fun parseRoundTrip() = assertEquals(Square(4, 3), Square.parse("e4"))
}
