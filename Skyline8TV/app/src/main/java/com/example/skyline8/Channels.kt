package com.example.skyline8

/**
 * Channel lineup for the fictional station "Skyline 8".
 *
 * The stream URLs below are public HLS test streams used as placeholders.
 * Replace each `url` with your own live .m3u8 endpoint.
 */
data class Channel(
    val number: Int,
    val name: String,
    val tagline: String,
    val url: String,
    val schedule: List<String>,
)

private const val SLOT_MILLIS = 30 * 60 * 1000L

/** Returns (now, next) from a repeating 30-minute programme rotation. */
fun Channel.nowAndNext(nowMillis: Long): Pair<String, String> {
    val slot = (nowMillis / SLOT_MILLIS).toInt()
    return schedule[slot % schedule.size] to schedule[(slot + 1) % schedule.size]
}

val Channels = listOf(
    Channel(
        number = 8,
        name = "Skyline 8",
        tagline = "Your city. Your screen.",
        url = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
        schedule = listOf(
            "Good Morning Skyline",
            "Harbour Lights",
            "The Midday Table",
            "Detective Marlow",
            "City Limits",
            "Evening Edition",
        ),
    ),
    Channel(
        number = 9,
        name = "Skyline News",
        tagline = "24-hour headlines",
        url = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
        schedule = listOf(
            "News at the Hour",
            "Market Watch",
            "The Briefing",
            "World Tonight",
            "Weather Front",
            "Late Edition",
        ),
    ),
    Channel(
        number = 10,
        name = "Skyline Sports",
        tagline = "Every game. Every goal.",
        url = "https://test-streams.mux.dev/test_001/stream.m3u8",
        schedule = listOf(
            "Matchday Live",
            "Pitch Report",
            "Highlights Reel",
            "Courtside",
            "Race Weekend",
            "Sports Tonight",
        ),
    ),
    Channel(
        number = 11,
        name = "Skyline Kids",
        tagline = "Play. Laugh. Learn.",
        url = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8",
        schedule = listOf(
            "Captain Pebble",
            "Mini Chefs",
            "Robo Rangers",
            "Storytime Sky",
            "Little Explorers",
            "Bedtime Tunes",
        ),
    ),
)
