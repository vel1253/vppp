package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class TvNavSection(val title: String) {
    HOME("Home"),
    MOVIES("Movies"),
    LIVE_TV("Live TV"),
    WATCHLIST("Watchlist"),
    SEARCH("Search"),
    SETTINGS("TV Settings")
}

data class TvMediaItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val category: String,
    val year: Int,
    val duration: String,
    val rating: String,
    val imdbScore: String,
    val videoQualityBadge: String,
    val audioBadge: String,
    @DrawableRes val artworkRes: Int,
    val accentColor: Color,
    val streamUrl: String,
    val director: String,
    val cast: List<String>,
    val isFeatured: Boolean = false
)

data class LiveTvChannel(
    val id: String,
    val channelNumber: String,
    val channelName: String,
    val currentProgramTitle: String,
    val nextProgramTitle: String,
    val timeSlot: String,
    val progressFraction: Float,
    val category: String,
    @DrawableRes val artworkRes: Int,
    val accentColor: Color,
    val streamUrl: String,
    val viewersCount: String
)

object TvCatalogRepository {

    // Public Google/Blender Open Movie high-reliability MP4 streams for real ExoPlayer playback
    private const val STREAM_TEARS_OF_STEEL = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
    private const val STREAM_SINTEL = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
    private const val STREAM_BIG_BUCK_BUNNY = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
    private const val STREAM_ELEPHANTS_DREAM = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
    private const val STREAM_FOR_BIGGER_BLAZES = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
    private const val STREAM_FOR_BIGGER_ESCAPES = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"

    val allMediaItems: List<TvMediaItem> = listOf(
        TvMediaItem(
            id = "cyber_odyssey",
            title = "Cyber Odyssey: 2099",
            subtitle = "Beyond the Orbital Horizon",
            description = "On a rain-drenched orbital citadel above Neo-Veridia, a lone telemetry engineer uncovers an ancient quantum signal broadcasting from the violet nebula.",
            category = "Sci-Fi & Cyberpunk",
            year = 2026,
            duration = "2h 18m",
            rating = "PG-13",
            imdbScore = "9.1",
            videoQualityBadge = "4K HDR10+",
            audioBadge = "DOLBY ATMOS",
            artworkRes = R.drawable.img_hero_cyber_odyssey_1796573688249,
            accentColor = Color(0xFF00E5FF),
            streamUrl = STREAM_TEARS_OF_STEEL,
            director = "Elena Vance",
            cast = listOf("Marcus Sterling", "Kira Sato", "Devon Locke"),
            isFeatured = true
        ),
        TvMediaItem(
            id = "solaris_prime",
            title = "Solaris Prime: The Golden Ring",
            subtitle = "Architects of the Star",
            description = "When the Dyson megastructure encircling Helios begins to resonate at harmonic frequencies, an expedition fleet races through crystalline asteroid fields to stabilize the core.",
            category = "Sci-Fi & Cyberpunk",
            year = 2026,
            duration = "2h 34m",
            rating = "PG-13",
            imdbScore = "8.9",
            videoQualityBadge = "IMAX 4K",
            audioBadge = "DTS:X",
            artworkRes = R.drawable.img_hero_solaris_prime_1796573689136,
            accentColor = Color(0xFFFFC400),
            streamUrl = STREAM_SINTEL,
            director = "Julian Thorne",
            cast = listOf("Aria Chen", "Soren Lindqvist", "Malik Al-Mansoor"),
            isFeatured = true
        ),
        TvMediaItem(
            id = "neon_horizon",
            title = "Apex Velocity: Neon Coast",
            subtitle = "Midnight Pacific Circuit",
            description = "Under twilight skies where bioluminescent tides meet high-voltage coastal highways, underground prototype drivers compete in a trans-continental zero-emission grand prix.",
            category = "Action & Thrillers",
            year = 2025,
            duration = "1h 56m",
            rating = "PG-13",
            imdbScore = "8.6",
            videoQualityBadge = "4K UHD",
            audioBadge = "DOLBY ATMOS",
            artworkRes = R.drawable.img_hero_neon_horizon_1796573691642,
            accentColor = Color(0xFFFF4081),
            streamUrl = STREAM_FOR_BIGGER_BLAZES,
            director = "Kenji Takahashi",
            cast = listOf("Lucas Vega", "Naomi Cross", "Zane Wilder"),
            isFeatured = true
        ),
        TvMediaItem(
            id = "emerald_wilds",
            title = "Bioluminescent Planet",
            subtitle = "Secret Forests of the Night",
            description = "Captured with ultra-low-light 8K cinema sensors, journey deep into untouched nocturnal canopies where crystalline waterfalls and glowing flora illuminate the dark.",
            category = "4K Nature & Docs",
            year = 2026,
            duration = "1h 42m",
            rating = "G",
            imdbScore = "9.4",
            videoQualityBadge = "8K MASTER",
            audioBadge = "SPATIAL AUDIO",
            artworkRes = R.drawable.img_hero_emerald_wilds_1796573691543,
            accentColor = Color(0xFF00E676),
            streamUrl = STREAM_FOR_BIGGER_ESCAPES,
            director = "Dr. Clara Ainsworth",
            cast = listOf("Narrated by Arthur Pendelton", "National Earth Expedition"),
            isFeatured = true
        ),
        TvMediaItem(
            id = "chronos_protocol",
            title = "The Chronos Protocol",
            subtitle = "Time Is a Closed Loop",
            description = "A quantum cryptographer discovers that her own encrypted messages from 72 hours in the future are guiding her past every orbital security checkpoint.",
            category = "Action & Thrillers",
            year = 2025,
            duration = "2h 05m",
            rating = "PG-13",
            imdbScore = "8.5",
            videoQualityBadge = "4K HDR",
            audioBadge = "5.1 SURROUND",
            artworkRes = R.drawable.img_hero_cyber_odyssey_1796573688249,
            accentColor = Color(0xFF7C4DFF),
            streamUrl = STREAM_ELEPHANTS_DREAM,
            director = "Viktor Volkov",
            cast = listOf("Hannah Reed", "Damon Royce", "Mei Lin"),
            isFeatured = false
        ),
        TvMediaItem(
            id = "starlight_symphony",
            title = "Echoes of Andromeda",
            subtitle = "Voyage of the Arkship",
            description = "Generations after leaving Earth, the crew of the starship Hyperion encounters an artificial ringworld humming with forgotten melodies.",
            category = "Sci-Fi & Cyberpunk",
            year = 2024,
            duration = "2h 12m",
            rating = "PG",
            imdbScore = "8.7",
            videoQualityBadge = "4K HDR10+",
            audioBadge = "DOLBY ATMOS",
            artworkRes = R.drawable.img_hero_solaris_prime_1796573689136,
            accentColor = Color(0xFF448AFF),
            streamUrl = STREAM_BIG_BUCK_BUNNY,
            director = "Sophie Laurent",
            cast = listOf("Gabriel Moreno", "Talia Vance", "Owen Park"),
            isFeatured = false
        ),
        TvMediaItem(
            id = "overdrive_tokyo",
            title = "Slipstream Drift",
            subtitle = "Turbines Over the Bay",
            description = "An aerodynamic engineer teams up with a retired test pilot to build an electric ground-effect hypercar capable of breaking the 400 mph coastal barrier.",
            category = "Action & Thrillers",
            year = 2026,
            duration = "1h 51m",
            rating = "PG-13",
            imdbScore = "8.3",
            videoQualityBadge = "4K 60FPS",
            audioBadge = "DTS:X",
            artworkRes = R.drawable.img_hero_neon_horizon_1796573691642,
            accentColor = Color(0xFF00E5FF),
            streamUrl = STREAM_TEARS_OF_STEEL,
            director = "Renjiro Mori",
            cast = listOf("Ren Sato", "Chloe Mercer", "Dante Silva"),
            isFeatured = false
        ),
        TvMediaItem(
            id = "aurora_peaks",
            title = "Aurora: Crown of the Arctic",
            subtitle = "Light Above the Ice",
            description = "Follow atmospheric physicists and alpine mountaineers across sub-zero fjords as solar storms paint the polar stratosphere in emerald and violet.",
            category = "4K Nature & Docs",
            year = 2025,
            duration = "1h 28m",
            rating = "G",
            imdbScore = "9.2",
            videoQualityBadge = "4K DOLBY VISION",
            audioBadge = "DOLBY ATMOS",
            artworkRes = R.drawable.img_hero_emerald_wilds_1796573691543,
            accentColor = Color(0xFF1DE9B6),
            streamUrl = STREAM_SINTEL,
            director = "Henrik Lindholm",
            cast = listOf("Nordic Science Collective", "Astrid Holm"),
            isFeatured = false
        )
    )

    val liveChannels: List<LiveTvChannel> = listOf(
        LiveTvChannel(
            id = "ch_nova_cinema",
            channelNumber = "CH 101",
            channelName = "NOVA IMAX 4K",
            currentProgramTitle = "Cyber Odyssey: Director's Cut Live Q&A",
            nextProgramTitle = "Up Next: Solaris Prime Behind the VFX",
            timeSlot = "20:00 - 22:30",
            progressFraction = 0.62f,
            category = "Sci-Fi & Cinema",
            artworkRes = R.drawable.img_hero_cyber_odyssey_1796573688249,
            accentColor = Color(0xFF00E5FF),
            streamUrl = STREAM_TEARS_OF_STEEL,
            viewersCount = "42.8K watching"
        ),
        LiveTvChannel(
            id = "ch_cosmos_live",
            channelNumber = "CH 104",
            channelName = "ORBITAL SPACE TV",
            currentProgramTitle = "Dyson Megastructures & Deep Space Propulsion",
            nextProgramTitle = "Up Next: Telescope Telemetry Live",
            timeSlot = "21:00 - 22:00",
            progressFraction = 0.45f,
            category = "Science & Space",
            artworkRes = R.drawable.img_hero_solaris_prime_1796573689136,
            accentColor = Color(0xFFFFC400),
            streamUrl = STREAM_SINTEL,
            viewersCount = "19.4K watching"
        ),
        LiveTvChannel(
            id = "ch_apex_motors",
            channelNumber = "CH 208",
            channelName = "APEX MOTORSPORT",
            currentProgramTitle = "Pacific Coast Twilight GT Championship",
            nextProgramTitle = "Up Next: Hypercar Telemetry Breakdown",
            timeSlot = "20:30 - 23:00",
            progressFraction = 0.78f,
            category = "Live Sports",
            artworkRes = R.drawable.img_hero_neon_horizon_1796573691642,
            accentColor = Color(0xFFFF4081),
            streamUrl = STREAM_FOR_BIGGER_BLAZES,
            viewersCount = "64.1K watching"
        ),
        LiveTvChannel(
            id = "ch_terra_8k",
            channelNumber = "CH 302",
            channelName = "TERRA EARTH HDR",
            currentProgramTitle = "Nocturnal Rainforests of the Equator",
            nextProgramTitle = "Up Next: Aurora Borealis Live Feed",
            timeSlot = "21:15 - 22:45",
            progressFraction = 0.31f,
            category = "Nature & Documentary",
            artworkRes = R.drawable.img_hero_emerald_wilds_1796573691543,
            accentColor = Color(0xFF00E676),
            streamUrl = STREAM_FOR_BIGGER_ESCAPES,
            viewersCount = "28.9K watching"
        )
    )

    val featuredItems: List<TvMediaItem>
        get() = allMediaItems.filter { it.isFeatured }

    fun getItemsByCategory(): Map<String, List<TvMediaItem>> {
        return allMediaItems.groupBy { it.category }
    }

    fun getItemById(id: String): TvMediaItem? {
        return allMediaItems.find { it.id == id }
    }
}
