package dev.squares.ui

/**
 * How long each animation of the board takes, in milliseconds. 0 turns that animation off.
 * Tweak with `BoardAnimations(move = 300, check = 0)`, or use [None].
 *
 * @property move a piece sliding to its new square.
 * @property capture a captured piece shrinking and fading away.
 * @property snapBack a dragged piece returning after a drop on a square it cannot go to.
 * @property lift a piece growing when picked up and settling when put down.
 * @property highlight selection, move targets, last move and highlight annotations fading in.
 * @property arrow an arrow growing from its source square.
 * @property badge a badge popping in and its label sliding out.
 * @property check the king in check shaking while its square pulses.
 * @property promotion the promotion choices unfolding.
 * @property liftScale how much bigger a dragged piece is (1 = same size).
 */
public data class BoardAnimations(
    val move: Int = 180,
    val capture: Int = 100,
    val snapBack: Int = 180,
    val lift: Int = 120,
    val highlight: Int = 140,
    val arrow: Int = 280,
    val badge: Int = 320,
    val check: Int = 700,
    val promotion: Int = 200,
    val liftScale: Float = 1.15f,
) {
    public companion object {
        /** Everything changes at once. */
        public val None: BoardAnimations = BoardAnimations(0, 0, 0, 0, 0, 0, 0, 0, 0)
    }
}
