package dev.kruz.aniclock.widget

/** Pure sizing math for the home-screen widget, kept free of Android types so it is unit-testable. */
object WidgetMetrics {
    /** Width / height of every digit artwork (45×100 for mini/chibi, 68×150 for midi). */
    const val DIGIT_ASPECT = 0.45f

    /** Width / height of the colon artwork (23×100 and 33×150). */
    const val COLON_ASPECT = 0.23f

    /** Use a little less than the full cell so rounded corners never get clipped. */
    const val FILL = 0.98f

    const val DEFAULT_MIN_WIDTH_DP = 250f
    const val DEFAULT_MIN_HEIGHT_DP = 110f

    /** Horizontal padding inside the glass card, in dp. */
    const val CARD_PADDING_H_DP = 12f

    /** Vertical padding inside the glass card, in dp. */
    const val CARD_PADDING_V_DP = 9f

    /** Border allowance (1dp on each side). */
    const val BORDER_DP = 1f

    /** Artwork width measured in "digit heights" for a four-digit clock with one colon. */
    fun artworkWidthUnits(): Float = 4 * DIGIT_ASPECT + COLON_ASPECT

    /**
     * Digit height in dp for a widget cell. The result always fits both [availableWidthDp] and
     * [availableHeightDp]; the widget therefore adapts to whatever size the user stretches it to.
     */
    fun digitHeightDp(
        availableWidthDp: Float,
        availableHeightDp: Float,
    ): Float {
        if (availableWidthDp <= 0f || availableHeightDp <= 0f) return 1f
        val fitHeight = minOf(availableHeightDp, availableWidthDp / artworkWidthUnits())
        return (fitHeight * FILL).coerceAtLeast(1f)
    }

    /** Content width in dp for a four-digit clock with one colon. */
    fun contentWidthDp(digitHeightDp: Float): Float =
        digitHeightDp * artworkWidthUnits()
}
