package com.example.evently.presentation.timeline.data

/**
 * "Waktu sekarang" dikunci ke Rabu, 4 November 2026 pukul 09:30 WIB sehingga:
 *  - 1 Nov  -> Selesai (abu-abu)
 *  - 4 Nov  -> Sedang Berlangsung (Registrasi 09:00 - 10:00)
 *  - 26 Nov -> Akan Datang (2 sesi)
 */
object DataDummy {

    val event = EventInfo(
        title = "Festival Seni Kampus 2026",
        tagline = "KABAR DARI EVENT KAMU",
    )

    /** Waktu terkini versi desain (header "RABU, 4 NOVEMBER"). Ganti ke jam asli bila backend sudah ada. */
    val nowMillis: Long = TimelineTime.wallMillis(2026, 11, 4, hour = 9, minute = 30)

    val timelineItems: List<TimelineItem> = listOf(
        TimelineItem(
            id = 1L,
            name = "Crafting products people love",
            label = "Workshop",
            dateMillis = TimelineTime.wallMillis(2026, 11, 1),
            startMinutes = 13 * 60 + 30,
            endMinutes = 14 * 60 + 30,
            location = "Studio 03",
        ),
        TimelineItem(
            id = 2L,
            name = "Registrasi & Morning Coffee",
            label = "Networking",
            dateMillis = TimelineTime.wallMillis(2026, 11, 4),
            startMinutes = 9 * 60,
            endMinutes = 10 * 60,
            location = "Main Lobby",
        ),
        TimelineItem(
            id = 3L,
            name = "Crafting products people love",
            label = "Workshop",
            dateMillis = TimelineTime.wallMillis(2026, 11, 26),
            startMinutes = 13 * 60 + 30,
            endMinutes = 14 * 60 + 30,
            location = "Studio 03",
        ),
        TimelineItem(
            id = 4L,
            name = "Building creative communities",
            label = "Awarding",
            dateMillis = TimelineTime.wallMillis(2026, 11, 26),
            startMinutes = 15 * 60,
            endMinutes = 16 * 60,
            location = "Merapi Room",
        ),
    )
}
