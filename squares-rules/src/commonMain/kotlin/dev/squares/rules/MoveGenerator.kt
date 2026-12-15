package dev.squares.rules

import dev.squares.model.Color
import dev.squares.model.Move
import dev.squares.model.Piece
import dev.squares.model.PieceType
import dev.squares.model.Position
import dev.squares.model.Promotion
import dev.squares.model.Square
import kotlin.math.abs

private val knightSteps = listOf(1 to 2, 2 to 1, 2 to -1, 1 to -2, -1 to -2, -2 to -1, -2 to 1, -1 to 2)
private val kingSteps = listOf(1 to 0, 1 to 1, 0 to 1, -1 to 1, -1 to 0, -1 to -1, 0 to -1, 1 to -1)
private val orthogonal = listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)
private val diagonal = listOf(1 to 1, 1 to -1, -1 to 1, -1 to -1)
private val promotions = listOf(PieceType.Queen, PieceType.Rook, PieceType.Bishop, PieceType.Knight)

internal fun Color.opposite(): Color = if (this == Color.White) Color.Black else Color.White

private fun onBoard(file: Int, rank: Int) = file in 0..7 && rank in 0..7

internal fun findKing(position: Position, color: Color): Square? =
    position.pieces.entries.firstOrNull { it.value.type == PieceType.King && it.value.color == color }?.key

/** Is [target] attacked by any piece of colour [by]? Pins and turn are ignored: this is raw attack geometry. */
internal fun isAttacked(position: Position, target: Square, by: Color): Boolean {
    val pawnRank = target.rank - if (by == Color.White) 1 else -1
    for (df in intArrayOf(-1, 1)) {
        val f = target.file + df
        if (onBoard(f, pawnRank) && position[Square(f, pawnRank)] == Piece(PieceType.Pawn, by)) return true
    }
    for ((df, dr) in knightSteps) {
        val f = target.file + df; val r = target.rank + dr
        if (onBoard(f, r) && position[Square(f, r)] == Piece(PieceType.Knight, by)) return true
    }
    for ((df, dr) in kingSteps) {
        val f = target.file + df; val r = target.rank + dr
        if (onBoard(f, r) && position[Square(f, r)] == Piece(PieceType.King, by)) return true
    }
    fun ray(dirs: List<Pair<Int, Int>>, slider: PieceType): Boolean {
        for ((df, dr) in dirs) {
            var f = target.file + df; var r = target.rank + dr
            while (onBoard(f, r)) {
                val p = position[Square(f, r)]
                if (p != null) {
                    if (p.color == by && (p.type == slider || p.type == PieceType.Queen)) return true
                    break
                }
                f += df; r += dr
            }
        }
        return false
    }
    return ray(orthogonal, PieceType.Rook) || ray(diagonal, PieceType.Bishop)
}

internal fun inCheck(position: Position, color: Color): Boolean {
    val king = findKing(position, color) ?: return false
    return isAttacked(position, king, color.opposite())
}

/** The pieces after [move], including en passant capture, castling rook and promotion. Legality is not checked. */
internal fun applyToPosition(state: GameState, move: Move): Position {
    val piece = requireNotNull(state.position[move.from]) { "No piece on ${move.from}" }
    val next = state.position.pieces.toMutableMap()
    next.remove(move.from)
    if (piece.type == PieceType.Pawn && move.to == state.enPassant &&
        move.from.file != move.to.file && state.position[move.to] == null
    ) {
        next.remove(Square(move.to.file, move.from.rank))
    }
    if (piece.type == PieceType.King && abs(move.to.file - move.from.file) == 2) {
        val kingSide = move.to.file > move.from.file
        val rank = move.from.rank
        next.remove(Square(if (kingSide) 7 else 0, rank))?.let { next[Square(if (kingSide) 5 else 3, rank)] = it }
    }
    next[move.to] = when (val p = move.promotion) {
        Promotion.None -> piece
        is Promotion.Promote -> piece.copy(type = p.pieceType)
    }
    return Position(next)
}

private fun pseudoLegalMoves(state: GameState): List<Move> {
    val us = state.turn
    val position = state.position
    val out = ArrayList<Move>(48)

    fun addSteps(from: Square, steps: List<Pair<Int, Int>>) {
        for ((df, dr) in steps) {
            val f = from.file + df; val r = from.rank + dr
            if (!onBoard(f, r)) continue
            val to = Square(f, r)
            if (position[to]?.color != us) out += Move(from, to)
        }
    }

    fun addSlides(from: Square, dirs: List<Pair<Int, Int>>) {
        for ((df, dr) in dirs) {
            var f = from.file + df; var r = from.rank + dr
            while (onBoard(f, r)) {
                val to = Square(f, r)
                val p = position[to]
                if (p == null) out += Move(from, to)
                else { if (p.color != us) out += Move(from, to); break }
                f += df; r += dr
            }
        }
    }

    fun addPawn(from: Square, to: Square) {
        if (to.rank == (if (us == Color.White) 7 else 0)) {
            for (t in promotions) out += Move(from, to, Promotion.Promote(t))
        } else out += Move(from, to)
    }

    for ((from, piece) in position.pieces) {
        if (piece.color != us) continue
        when (piece.type) {
            PieceType.Knight -> addSteps(from, knightSteps)
            PieceType.Bishop -> addSlides(from, diagonal)
            PieceType.Rook -> addSlides(from, orthogonal)
            PieceType.Queen -> addSlides(from, orthogonal + diagonal)
            PieceType.King -> {
                addSteps(from, kingSteps)
                addCastling(state, from, out)
            }
            PieceType.Pawn -> {
                val dir = if (us == Color.White) 1 else -1
                val startRank = if (us == Color.White) 1 else 6
                val oneRank = from.rank + dir
                if (onBoard(from.file, oneRank) && position[Square(from.file, oneRank)] == null) {
                    addPawn(from, Square(from.file, oneRank))
                    if (from.rank == startRank) {
                        val two = Square(from.file, from.rank + 2 * dir)
                        if (position[two] == null) out += Move(from, two)
                    }
                }
                for (df in intArrayOf(-1, 1)) {
                    val f = from.file + df
                    if (!onBoard(f, oneRank)) continue
                    val to = Square(f, oneRank)
                    val target = position[to]
                    if ((target != null && target.color != us) || (target == null && to == state.enPassant)) addPawn(from, to)
                }
            }
        }
    }
    return out
}

private fun addCastling(state: GameState, from: Square, out: MutableList<Move>) {
    val us = state.turn
    val rank = if (us == Color.White) 0 else 7
    if (from != Square(4, rank)) return
    val position = state.position
    val them = us.opposite()
    if (isAttacked(position, from, them)) return
    val rook = Piece(PieceType.Rook, us)
    fun empty(vararg files: Int) = files.all { position[Square(it, rank)] == null }
    fun safe(vararg files: Int) = files.none { isAttacked(position, Square(it, rank), them) }
    if (state.castling.kingSide(us) && position[Square(7, rank)] == rook && empty(5, 6) && safe(5, 6)) {
        out += Move(from, Square(6, rank))
    }
    if (state.castling.queenSide(us) && position[Square(0, rank)] == rook && empty(1, 2, 3) && safe(2, 3)) {
        out += Move(from, Square(2, rank))
    }
}

internal fun legalMoves(state: GameState): List<Move> =
    pseudoLegalMoves(state).filter { !inCheck(applyToPosition(state, it), state.turn) }

/** The next state after [move], assuming it is legal. */
internal fun applyUnchecked(state: GameState, move: Move): GameState {
    val piece = requireNotNull(state.position[move.from]) { "No piece on ${move.from}" }
    val isCapture = state.position[move.to] != null ||
        (piece.type == PieceType.Pawn && move.to == state.enPassant && move.from.file != move.to.file)

    var c = state.castling
    for (sq in listOf(move.from, move.to)) {
        c = when (sq) {
            Square(0, 0) -> c.copy(whiteQueenSide = false)
            Square(7, 0) -> c.copy(whiteKingSide = false)
            Square(4, 0) -> c.copy(whiteKingSide = false, whiteQueenSide = false)
            Square(0, 7) -> c.copy(blackQueenSide = false)
            Square(7, 7) -> c.copy(blackKingSide = false)
            Square(4, 7) -> c.copy(blackKingSide = false, blackQueenSide = false)
            else -> c
        }
    }
    val doubleStep = piece.type == PieceType.Pawn && abs(move.to.rank - move.from.rank) == 2
    return GameState(
        position = applyToPosition(state, move),
        turn = state.turn.opposite(),
        castling = c,
        enPassant = if (doubleStep) Square(move.from.file, (move.from.rank + move.to.rank) / 2) else null,
        halfmoveClock = if (isCapture || piece.type == PieceType.Pawn) 0 else state.halfmoveClock + 1,
        fullmoveNumber = state.fullmoveNumber + if (state.turn == Color.Black) 1 else 0,
    )
}

internal fun insufficientMaterial(position: Position): Boolean {
    val others = position.pieces.entries.filter { it.value.type != PieceType.King }
    if (others.isEmpty()) return true
    if (others.size == 1) return others[0].value.type.let { it == PieceType.Bishop || it == PieceType.Knight }
    return others.all { it.value.type == PieceType.Bishop } &&
        others.map { (it.key.file + it.key.rank) % 2 }.distinct().size == 1
}
