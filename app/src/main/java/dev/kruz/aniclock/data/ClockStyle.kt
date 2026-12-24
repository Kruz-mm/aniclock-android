package dev.kruz.aniclock.data

/** The three pixel-art sets that ship with the original aniclock project. */
enum class ClockStyle(val key: String) {
    /** s-static — compact digits, 45×100 artwork. */
    MINI("mini"),

    /** m-static — larger, more detailed digits, 68×150 artwork. */
    MIDI("midi"),

    /** First frame of s-animated — the darker chibi set, 45×100 artwork. */
    CHIBI("chibi");

    companion object {
        fun fromKey(key: String?): ClockStyle = entries.firstOrNull { it.key == key } ?: MIDI
    }
}
