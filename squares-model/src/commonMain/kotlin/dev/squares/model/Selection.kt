package dev.squares.model

/** A picked square and where its piece may go. The caller fills [targets] in: the board knows no rules. */
public data class Selection(val square: Square, val targets: Set<Square> = emptySet())
