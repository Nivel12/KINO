package com.example.data.model

import com.example.data.model.novels.BaobabCourtNovel
import com.example.data.model.novels.DaughtersOfMonsoonNovel
import com.example.data.model.novels.LamuLanternNovel
import com.example.data.model.novels.RiftProtocolNovel

object NovelCatalog {
    val novels: List<Novel> = listOf(
        LamuLanternNovel.novel,
        DaughtersOfMonsoonNovel.novel,
        RiftProtocolNovel.novel,
        BaobabCourtNovel.novel,
        Novel(
            id = "red_dust_nakuru",
            title = "Red Dust over Nakuru",
            author = "David Mwangi",
            synopsis = "A geothermal acoustic engineer stationed in the Great Rift Valley picks up a rhythmic harmonic deep inside an ancient caldera—too regular to be steam, and older than any map on record.",
            genres = listOf(NovelGenre.SCI_FI, NovelGenre.AFRICAN_FICTION),
            year = 2026,
            rating = 4.8,
            isTrending = true,
            coverPalette = CoverPalette(
                topHex = 0xFF3E1D19,
                bottomHex = 0xFF140B0C,
                accentHex = 0xFFF28B66,
            ),
            coverMotif = CoverMotif.CALDERA,
            chapters = listOf(
                NovelChapter(
                    id = "nakuru_ch1",
                    number = 1,
                    title = "Listening to the Floor",
                    estimatedMinutes = 3,
                    paragraphs = listOf(
                        "Station Four smelled perpetually of rain-soaked acacia, warm coffee, and sulfur. From the tin porch, Wambui could watch pink ribbons of flamingos sweep across Lake Nakuru while red dust spiraled behind matatus on the ridge highway.",
                        "Her job was quiet math: track pressure shifts inside the borehole array and flag anything sharp enough to rattle the turbines. Normally the bedrock hummed in lazy, low-frequency sighs.",
                        "On Tuesday at 04:12, the needle drew a clean rising fifth, rested for six seconds, and repeated it to the millisecond. Wambui set down her thermos and reached for the backup recorder.",
                    ),
                ),
                NovelChapter(
                    id = "nakuru_ch2",
                    number = 2,
                    title = "Echoes Beneath Obsidian",
                    estimatedMinutes = 4,
                    paragraphs = listOf(
                        "Her colleague Joseph laughed at first, blaming heavy haul trucks descending the escarpment. Then they checked the night log: the highway had been closed for fog since midnight.",
                        "They lowered a spare geophone two hundred meters further along the basalt wall. The signal doubled in clarity. It was not vibration from rock shifting—it was resonance rebounding inside a vast vaulted chamber nobody had surveyed.",
                        "When they ran the waveform through a basic spectrograph, the repeating pauses mapped cleanly onto prime numbers.",
                    ),
                ),
                NovelChapter(
                    id = "nakuru_ch3",
                    number = 3,
                    title = "Dawn on the Rim",
                    estimatedMinutes = 3,
                    paragraphs = listOf(
                        "Before filing anything with headquarters in Nairobi, Wambui hiked the southern rim trail at first light. Mist clung to the yellow fever trees, and the valley stretched wide and ancient below her boots.",
                        "She keyed the tiny calibration speaker strapped to her pack and sent three gentle pulses into the stone beneath the lookout cairn. For a heartbeat, the wind went silent.",
                        "Then the ground answered softly through the soles of her shoes—a warm, patient note welcoming someone who finally knew how to listen.",
                    ),
                ),
            ),
        ),
        Novel(
            id = "glass_caravan",
            title = "Chronicles of the Glass Caravan",
            author = "Samuel Ochieng",
            synopsis = "Across the gleaming white salt flats of the Chalbi, apprentice prism-maker Baraka joins a nocturnal caravan carrying singing glass lenses to the mountain observatories of Marsabit.",
            genres = listOf(NovelGenre.FANTASY, NovelGenre.AFRICAN_FICTION),
            year = 2024,
            rating = 4.7,
            isTrending = true,
            coverPalette = CoverPalette(
                topHex = 0xFF1F223A,
                bottomHex = 0xFF0B0C17,
                accentHex = 0xFF8ECAE6,
            ),
            coverMotif = CoverMotif.PRISM,
            chapters = listOf(
                NovelChapter(
                    id = "glass_ch1",
                    number = 1,
                    title = "Kilns of the Dusk Wind",
                    estimatedMinutes = 3,
                    paragraphs = listOf(
                        "Good glass remembers the weather of the night it cooled. Master Nyakundi taught Baraka to listen before he ever reached for the polishing cloth: a thin ring meant clear skies ahead; a dull sigh meant grit still hid inside the quartz.",
                        "Once a year, when the plains cooled after the short rains, the Caravan gathered six pack camels draped in indigo wool and strapped padded cedar crates between their saddles.",
                        "Inside lay the sky-lenses destined for Marsabit's misted towers, where astronomers waited to catch starlight sharp enough to chart the next decade's rains.",
                    ),
                ),
                NovelChapter(
                    id = "glass_ch2",
                    number = 2,
                    title = "Walking by Starlight",
                    estimatedMinutes = 4,
                    paragraphs = listOf(
                        "By day the salt desert mirrored the glare so fiercely that shadows seemed to vanish under your ankles. So the Caravan traveled under Scorpio and Orion, hooves crunching lightly across silver crust.",
                        "Baraka walked beside the lead crate, checking leather straps whenever the wind shifted. Around midnight, a stray gust brushed an open shutter on the spare lens—and painted a crescent rainbow across the dark dunes.",
                        "Even the oldest guides stopped singing to watch the starlight split into blue, amber, and soft crimson over the empty floor of the world.",
                    ),
                ),
                NovelChapter(
                    id = "glass_ch3",
                    number = 3,
                    title = "The Green Crest",
                    estimatedMinutes = 3,
                    paragraphs = listOf(
                        "On the fifth morning, the desert floor gave way to black volcanic boulders and cool cloud-soaked air. Marsabit rose out of the haze like an emerald island suspended above dust.",
                        "When the lens finally locked inside its brass cradle atop the watchtower, Baraka peered through the eyepiece and saw far beyond the horizon: distant cooking fires winking along the northern hills, steady and bright.",
                    ),
                ),
            ),
        ),
        Novel(
            id = "last_train_mombasa",
            title = "The Last Train to Mombasa",
            author = "Grace Wanjiku",
            synopsis = "Four strangers share a quiet sleeper cabin on an overnight rail journey from Nairobi to the coast. By dawn in Voi, an unmarked brass key has changed hands twice.",
            genres = listOf(NovelGenre.MYSTERY, NovelGenre.ESSAYS),
            year = 2025,
            rating = 4.6,
            isTrending = false,
            coverPalette = CoverPalette(
                topHex = 0xFF2B241E,
                bottomHex = 0xFF100E0C,
                accentHex = 0xFFDDA15E,
            ),
            coverMotif = CoverMotif.HORIZON,
            chapters = listOf(
                NovelChapter(
                    id = "train_ch1",
                    number = 1,
                    title = "Platform Two in the Rain",
                    estimatedMinutes = 3,
                    paragraphs = listOf(
                        "Evening departures have a gentler honesty than morning flights. Nobody pretends they aren't tired; everyone clings to paper cups of spiced chai and watches rain bead across the carriage glass.",
                        "Cabin 7 held a retired botanist, a violinist heading to a coastal wedding, a quiet accountant with a leather satchel, and Njeri—a journalist carrying one unanswered postcard sent twelve years too late.",
                    ),
                ),
                NovelChapter(
                    id = "train_ch2",
                    number = 2,
                    title = "Lanterns Past Tsavo",
                    estimatedMinutes = 4,
                    paragraphs = listOf(
                        "Beyond Kibwezi the phone bars dropped away, and conversation softened to fit the rhythm of steel joints. The accountant spoke of old port warehouses; the violinist tuned an open string beneath the yellow reading lamp.",
                        "When Njeri returned from the dining car, a small brass key rested directly atop her closed notebook. No one admitted seeing who slipped it there, yet the corridor door latch still swung gently with the curve.",
                    ),
                ),
                NovelChapter(
                    id = "train_ch3",
                    number = 3,
                    title = "Humid Air at Dawn",
                    estimatedMinutes = 3,
                    paragraphs = listOf(
                        "Palm silhouettes sliced through peach-colored clouds as the brakes sighed into Mombasa station. Stepping down onto the warm platform felt like entering another season entirely.",
                        "Njeri tucked the brass key beside the postcard in her coat pocket. Some mysteries are solved by rushing; others reveal themselves only when you arrive.",
                    ),
                ),
            ),
        ),
        Novel(
            id = "cloud_forest_notes",
            title = "Notes from the Cloud Forest",
            author = "Dr. Peter Kariuki",
            synopsis = "A calm collection of literary reflections written from a cedar cabin on the slopes of Mount Kenya—about mist, tea harvests, memory, and the quiet discipline of paying attention.",
            genres = listOf(NovelGenre.ESSAYS, NovelGenre.CLASSICS),
            year = 2023,
            rating = 4.8,
            isTrending = false,
            coverPalette = CoverPalette(
                topHex = 0xFF172E26,
                bottomHex = 0xFF0A1411,
                accentHex = 0xFF95D5B2,
            ),
            coverMotif = CoverMotif.MOUNTAIN,
            chapters = listOf(
                NovelChapter(
                    id = "forest_ch1",
                    number = 1,
                    title = "The Hour Before Steam",
                    estimatedMinutes = 3,
                    paragraphs = listOf(
                        "At six thousand feet, morning arrives as texture before color. First comes the chill against the window frame, then the faint tap of bamboo leaves shedding dew onto corrugated iron.",
                        "Before opening a book or answering a letter, I put the kettle on the brazier and count three breaths while watching mist fold neatly over the upper ridges. Most worries shrink once measured against a mountain that keeps its patience for millennia.",
                    ),
                ),
                NovelChapter(
                    id = "forest_ch2",
                    number = 2,
                    title = "Borrowed Books and Rain",
                    estimatedMinutes = 3,
                    paragraphs = listOf(
                        "The best chapters I have ever read bore soft pencil lines in the margins left by someone else. A shared novel becomes a quiet correspondence across years—proof that a sentence stopped two strangers in the very same spot.",
                    ),
                ),
                NovelChapter(
                    id = "forest_ch3",
                    number = 3,
                    title = "Walking Down to Market",
                    estimatedMinutes = 3,
                    paragraphs = listOf(
                        "On Saturdays the red murram road carries baskets of avocados, fresh coriander, and laughter rolling downhill faster than any bicycle. Solitude is only sweet when it leads cleanly back to neighbors.",
                    ),
                ),
            ),
        ),
        Novel(
            id = "orbiting_kilimanjaro",
            title = "Orbiting Kilimanjaro",
            author = "Nadia Benali",
            synopsis = "Aboard a low-orbit equatorial relay station, cartographer Halima tracks East Africa's shifting glaciers and nightlights—learning how close home can feel from four hundred kilometers above.",
            genres = listOf(NovelGenre.SCI_FI, NovelGenre.CLASSICS),
            year = 2026,
            rating = 4.9,
            isTrending = false,
            coverPalette = CoverPalette(
                topHex = 0xFF151C2C,
                bottomHex = 0xFF070A10,
                accentHex = 0xFF9FB8FF,
            ),
            coverMotif = CoverMotif.ORBIT,
            chapters = listOf(
                NovelChapter(
                    id = "orbit_ch1",
                    number = 1,
                    title = "The Golden Line",
                    estimatedMinutes = 3,
                    paragraphs = listOf(
                        "Every ninety-two minutes, the Indian Ocean ignited into hammered bronze beneath Cupola Three. From that altitude, borders vanished completely—leaving only watersheds, highland shadows, and the warm amber lace of city roads.",
                        "Halima timed her morning tea for the equatorial pass. As the station tilted south, the pale snow crown of Kilimanjaro always caught the sun seconds before the surrounding plains woke.",
                    ),
                ),
                NovelChapter(
                    id = "orbit_ch2",
                    number = 2,
                    title = "Voices Over Nairobi",
                    estimatedMinutes = 4,
                    paragraphs = listOf(
                        "During clear passes, ground volunteers could relay short audio postcards through the amateur transponder. Static peeled back, and suddenly a classroom in Eldoret asked whether stars twinkle above the atmosphere.",
                        "Halima smiled into her headset and steadied herself against the handrail. 'No,' she told them. 'Up here they hold completely still—so all the wonder stays right there with you.'",
                    ),
                ),
                NovelChapter(
                    id = "orbit_ch3",
                    number = 3,
                    title = "Blue Horizon",
                    estimatedMinutes = 3,
                    paragraphs = listOf(
                        "When the solar arrays folded for maintenance, the cabin grew hushed save for the gentle hum of cooling fans. Outside, thunderheads pulsed quietly over Lake Victoria like distant paper lanterns glowing in deep blue ink.",
                    ),
                ),
            ),
        ),
    )

    fun findById(id: String): Novel? = novels.firstOrNull { it.id == id }
}
