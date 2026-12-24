package dev.kruz.aniclock.data

/**
 * Blur strength for the Frosted Glass background.
 *
 * In the app preview the value is used directly as a Gaussian blur radius in dp. Home-screen
 * widgets cannot blur live wallpaper through RemoteViews, so the widget maps the same value to the
 * opacity of a uniform matte veil: more blur means a denser, milkier frosted layer.
 */
object FrostBlur {
    const val MIN = 0
    const val MAX = 25
    const val DEFAULT = 12

    /** Opacity of the uniform frosted veil: 0.24 at blur 0 up to 0.84 at blur 25. */
    fun veilAlpha(blur: Int): Float {
        val fraction = blur.coerceIn(MIN, MAX).toFloat() / MAX.toFloat()
        return 0.24f + 0.60f * fraction
    }
}
