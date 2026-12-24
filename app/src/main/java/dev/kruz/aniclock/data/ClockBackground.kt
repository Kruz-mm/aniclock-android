package dev.kruz.aniclock.data

/** Background treatment behind the pixel digits. */
enum class ClockBackground(val key: String) {
    /** Fully transparent: the girls sit directly on the wallpaper. */
    NONE("none"),

    /** Soft milky card with a frosted, blurred look. */
    FROSTED_GLASS("frosted_glass");

    companion object {
        fun fromKey(key: String?): ClockBackground? = entries.firstOrNull { it.key == key }
    }
}
