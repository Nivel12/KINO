package com.example.data.model.novels

import com.example.data.model.CoverMotif
import com.example.data.model.CoverPalette
import com.example.data.model.Novel
import com.example.data.model.NovelChapter
import com.example.data.model.NovelGenre

internal object LamuLanternNovel {
    val novel = Novel(
        id = "lamu_lantern_keeper",
        title = "The Lamu Lantern Keeper",
        author = "Amina Hassan",
        synopsis = "In the coral alleys of old Lamu, young Salma inherits her grandfather's brass harbor lanterns—and uncovers a decades-old maritime code linking Manda, Pate Island, Siyu Fort, and Zanzibar. A twenty-chapter coastal mystery built for long evening reads.",
        genres = listOf(NovelGenre.AFRICAN_FICTION, NovelGenre.MYSTERY),
        year = 2025,
        rating = 4.9,
        isTrending = true,
        coverPalette = CoverPalette(
            topHex = 0xFF162A36,
            bottomHex = 0xFF0A1217,
            accentHex = 0xFFE5B567,
        ),
        coverMotif = CoverMotif.LANTERN,
        chapters = listOf(
            NovelChapter(
                id = "lamu_ch1",
                number = 1,
                title = "Salt on the Brass",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Before the morning call to prayer reached the seafront, Salma always wiped salt from the glass of the seventh lantern. Her grandfather had sworn it burned steadier than the others whenever the kusi winds rose from the south, as though the flame itself kept an older promise to the harbor.",
                    "Lamu woke slowly around her: coral walls warming from slate blue to honey gold, a donkey trotting softly past a carved cedar door, and the low creak of jahazi hulls shifting with the tide. Nobody here rushed what the ocean could rearrange in an hour.",
                    "When she lifted the wick holder to trim it, her fingers brushed a folded slip of waxed paper tucked beneath the base ring. On it were three coordinates, a crescent moon drawn in faded indigo ink, and a single Swahili word: subiri — wait.",
                    "She stood beside the parapet for a long while, watching the white sails slip between the green shoulders of Manda Island. Whatever her grandfather had guarded, he had trusted the salt air—and eventually her—to keep it dry.",
                ),
            ),
            NovelChapter(
                id = "lamu_ch2",
                number = 2,
                title = "The Logbook of Tides",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Behind the hanging fishing nets in the upper store room sat a cedar chest darkened by forty monsoons. Inside lay her grandfather's ledger, every page ruled neatly in pencil with wind direction, tide height, and the names of passing captains who owed or offered favors.",
                    "Most entries read like poetry written by a pragmatist: calm sea, mango crates to Mombasa, cardamom tea delayed by rain, a broken rudder mended by Hassan of Shela. Then came the pages marked with a small lantern emblem in the margin.",
                    "Every lantern entry fell on a moonless Friday. Every time, the harbor master had counted the boats returning at dawn—and found one more vessel anchored beyond the mangroves than had departed the day before, its sail neatly lashed before anyone could climb aboard.",
                    "At the very back, taped inside the leather flap, lay a torn brass rub-print showing a seven-pointed star and the initials M.K. Salma traced the grooves with her thumb and wondered how many secrets hid in plain sight along a single stone quay.",
                ),
            ),
            NovelChapter(
                id = "lamu_ch3",
                number = 3,
                title = "A Signal Across the Channel",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "At dusk, Salma climbed the narrow coral steps to the flat roof above the old jetty. She hung the seventh lantern behind a louvered timber shutter and waited until the channel between Lamu and Manda turned entirely silver-black.",
                    "Two slow flashes, pause, one long glow. Her grandfather had called it the fisherman's apology: the way neighbors promised they would still hold a dry mooring when storms stole your bearings.",
                    "Minutes drifted by with only the lap of water against stone and the distant laughter of boys playing football in the square behind the fort. Then, impossibly faint beneath the dark line of the mangrove shore, an amber spark answered twice, paused, and held steady in the night.",
                    "Salma's pulse quickened against the cool coral plaster. Someone on Manda knew the code—and had been waiting years for the seventh lantern to wake again.",
                ),
            ),
            NovelChapter(
                id = "lamu_ch4",
                number = 4,
                title = "The Boatbuilder of Shela",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Before dawn, Salma walked the sandy tide-track toward Shela where old boatbuilders shaped ribs of mangrove and teak by eye alone. She found Mzee Bakari shaving shavings thin as parchment off a curved keel while swallowing black coffee from a dented tin cup.",
                    "When she laid the waxed paper beside his adze, Bakari did not touch it. His eyes climbed slowly from the indigo crescent up to her face. 'Your grandfather taught me to trust two things,' he murmured. 'Fresh water and women who show up before the wind turns.'",
                    "Over a second cup poured thick with ginger, Bakari explained that decades ago the channel lanterns had guided not smugglers, but small rescue skiffs carrying island families, medicine, and lost letters when the government ferry stopped running during heavy monsoons.",
                    "He pointed south toward the ruined stone terraces of Takwa. 'If someone answered you last night,' he said, 'they weren't asking for cargo. They were telling you the archive box is still above the waterline.'",
                ),
            ),
            NovelChapter(
                id = "lamu_ch5",
                number = 5,
                title = "Crossing on the Slack Tide",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "They left after midday prayers in a low wooden mashua patched with lime and coconut oil. Bakari handled the lateen yard effortlessly while Salma coiled the wet sheet and scanned the turquoise shallows where sea grass bent in glassy ribbons.",
                    "Midway across the channel, the breeze died completely. The sail hung like a bleached sheet while the boat drifted over pale sand. From this distance, Lamu looked drawn by hand: a row of flat coral roofs pinned between sea and sky.",
                    "'Every captain thinks the reef belongs to maps,' Bakari remarked, letting his knuckles trail in the water. 'Then one squall moves a sandbar twenty yards and reminds us who really keeps the deeds.'",
                    "By the time they eased into the mangrove creek on Manda, shadows stretched long across the tangled roots. Tied to a weathered stump rested a fresh canoe, its floor still wet with rainwater and smelling faintly of cloves.",
                ),
            ),
            NovelChapter(
                id = "lamu_ch6",
                number = 6,
                title = "Shadows Among the Coral Ruins",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "The stone walls of Takwa rose from red earth like broken teeth wrapped in baobab roots. Cicadas sang loudly enough to swallow every footstep along the shell path leading past the sunken courtyard.",
                    "Salma carried the lantern wrapped in dark cloth. Near the northern archway, she found the brass star motif carved faintly into a fallen lintel—smaller than a palm, nearly swallowed by grey lichen. Beside it sat a dry enamel kettle filled with clean rainwater and a folded linen rag.",
                    "A branch snapped behind the cistern wall. Bakari stepped forward calmly with his walking stick, calling out a Swahili greeting loud enough for the entire grove to hear.",
                    "Out stepped a tall woman in a faded blue leso, a leather satchel slung across her chest. She smiled with relief that seemed ten years old. 'You finally trimmed the wick,' she said softly.",
                ),
            ),
            NovelChapter(
                id = "lamu_ch7",
                number = 7,
                title = "The Woman from Mombasa",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Her name was Mariam, and she was the granddaughter of the man signed M.K. in Salma's ledger. Once a teacher in Old Town Mombasa, she had spent three winters tracing maritime deeds, birth registries, and missing school letters locked away during an old harbor dispute.",
                    "Inside her leather satchel lay brass rubbing plates, waterproof cylinders, and carbon copies of petitions written by island fishermen fifty years earlier. 'Your grandfather hid the master folio where salt could not eat the ink,' she explained as gulls wheeled above the ruins.",
                    "She explained that a private coastal syndicate was quietly buying shoreline plots across the archipelago using incomplete surveys—claiming the mangrove landings belonged to no community at all. The original notarized charter proved the landing rights belonged jointly to five village councils.",
                    "The catch was simple and frightening: the wax-sealed deed sat split across two vaults. One half was buried here on Manda; the other rested inside the old brass binnacle aboard a retired dhow docked off Pate Island.",
                ),
            ),
            NovelChapter(
                id = "lamu_ch8",
                number = 8,
                title = "A Knock at the Carved Door",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "When Salma returned home after sunset, the brass knocker on her grandfather's door sounded three crisp times. She froze on the landing, checking that the lantern chest was latched beneath her bed before descending the steep coral staircase.",
                    "Outside stood a sharply dressed surveyor from Nairobi holding a laminated map tube and a polite smile that stopped just short of his eyes. 'Miss Salma,' he said warmly. 'We hear your family kept old harbor charts. The consortium is willing to compensate generously for historical material.'",
                    "Salma leaned lightly against the frame, keeping her voice as slow and flat as low tide. 'We have fishing twine, cracked teacups, and a roof that leaks when the rain leans east. You are welcome to inspect the leaks.'",
                    "The man laughed politely, slipped a glossy business card beneath the lintel, and walked back down the alley. Only after his leather shoes faded around the corner did Salma notice the shadow of a second man standing patiently beneath the bougainvillea arch.",
                ),
            ),
            NovelChapter(
                id = "lamu_ch9",
                number = 9,
                title = "Harbor Rumors",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "By morning, news traveled faster than the bakery carts. At the spice stall near the square, Auntie Halima lowered her voice while weighing black peppercorns. 'Strangers asked the night watchman who keeps a boat with green trim,' she whispered.",
                    "Bakari's mashua had green trim along the gunwale. That afternoon, Salma helped two cousins paint a cheerful stripe of ochre across the bow and borrow a patch of yellow canvas from the matatu mechanic in Mokowe.",
                    "Before turning in, she met Mariam beneath the arched gallery of the old museum courtyard. Together they sketched a plan across the back of a sugar sack: leave before the harbor inspector unlocked the gate, thread the narrow inner creek behind Pate, and reach Siyu before the afternoon squall.",
                    "'Once the village elders sign the witness book,' Mariam murmured, 'nobody can quietly vanish a page again.'",
                ),
            ),
            NovelChapter(
                id = "lamu_ch10",
                number = 10,
                title = "The Narrow Creek of Pate",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Green mangrove walls leaned inward until sunlight sliced down in pale emerald ribbons. Herons lifted lazily ahead of the bow, wings nearly brushing the knotted roots where crabs scattered like dry pebbles.",
                    "Salma stood forward with a sounding pole, calling depths in hushed half-notes. 'Five feet. Four. Soft mud.' Every turn revealed another hidden channel that appeared nowhere on the laminated map tube the surveyor had carried.",
                    "Twice they heard the deep mechanical thrum of an outboard skiff racing along the outer lagoon. Bakari eased their little vessel beneath an overhanging fig canopy and killed all motion until the wake rocked softly against the roots and faded.",
                    "When Pate's limestone ridge finally rose through the haze, Salma realized the archipelago wasn't fragile at all. It was patient, layered, and fiercely protective of those who learned its voice.",
                ),
            ),
            NovelChapter(
                id = "lamu_ch11",
                number = 11,
                title = "The Retired Dhow",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "At the edge of Pate's shallow basin sat the Nyota ya Pwani, her timbers gray from wind and sun, leaning gently into white sand at low tide. Children used her shaded hull as a stage for afternoon stories while goats wandered quietly nearby.",
                    "Her elderly captain, Mzee Yusuf, welcomed them with tamarind juice and roasted cassava. When Salma drew the seventh lantern's star emblem on the damp sand with a twig, his laughter vanished into quiet awe.",
                    "'Your grandfather swore nobody would ask for the binnacle unless the shore itself was threatened,' Yusuf said softly. He reached behind a loose cedar bulkhead and lifted a heavy brass compass housing corroded green around the rim.",
                    "With a drop of coconut oil and a bent knife blade, he turned four hidden screws beneath the plate. Inside rested a tightly rolled oilskin cylinder sealed in amber beeswax—completely untouched by forty seasons of sea air.",
                ),
            ),
            NovelChapter(
                id = "lamu_ch12",
                number = 12,
                title = "Voices in Siyu Fort",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "They broke the wax seal beneath the shaded arches of Siyu Fort as afternoon swallows darted between weathered ramparts. The parchment smelled faintly of cedar smoke and beeswax, yet every line of Arabic and Swahili script remained razor sharp.",
                    "Beside the charter lay hand-drawn soundings of every communal fishing ground, salt pan, and mooring stone from Kipungani to Kiunga—signed with thumbprints and ink seals of fourteen elders.",
                    "Mariam photographed every square inch twice on two separate phones stored inside sealed pouches, then handed Salma the backup card. 'Even if they corner us before Lamu,' she said, 'the truth now travels faster than wind.'",
                    "Outside the courtyard wall, a boy ran breathless through the archway. 'A white speedboat just tied up at the jetty!' he gasped. 'They are asking everyone about a young woman carrying a brass lantern.'",
                ),
            ),
            NovelChapter(
                id = "lamu_ch13",
                number = 13,
                title = "Squall Over the Shallows",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Evening thunder piled blue-black behind the mainland palms. Bakari refused to wait until morning: 'Outboards hate short chop and blind sandbars. In this wind, wood and sail win every time.'",
                    "They slipped out the eastern creek just as fat warm raindrops dimpled the dark sea. Wind snapped the lateen sail taut, lifting the bow across rolling silver crests that hissed along the hull.",
                    "Far behind them, a halogen beam swept wildly across the mangrove ridge, momentarily painting wet leaves brilliant white before being swallowed by a curtain of rain. Salma hugged the oilskin cylinder beneath her raincoat and called out the lighthouse cadence from memory.",
                    "By midnight the squall broke open into a vast canopy of clean stars. The air smelled of wet earth and distant smoke, and ahead shone the gentle yellow necklace of Shela's seafront.",
                ),
            ),
            NovelChapter(
                id = "lamu_ch14",
                number = 14,
                title = "The Secret Archive of Shela",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Rather than docking beside the town jetty, Bakari beached smoothly beneath the dunes north of Shela where soft white sand swallowed every splash. Two elders met them with dry blankets, hot spiced milk, and a folded bundle of plain canvas clothes.",
                    "Inside the back courtyard of a quiet mosque library, they laid both halves of the charter side by side on a woven reed mat. The jagged tear along the center locked together cleanly, joining two generations of careful writing into one unbroken promise.",
                    "Salma felt an unexpected tightness behind her eyes. All those mornings wiping salt from brass glass hadn't been a habit—it had been a rehearsal.",
                    "Mariam traced the restored seal. 'Now we need one thing more: the original harbor surveyor's ledger from Zanzibar to verify the coordinates against international maritime records.'",
                ),
            ),
            NovelChapter(
                id = "lamu_ch15",
                number = 15,
                title = "Southward with the Kaskazi",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Three days later, aboard a steady cargo coaster carrying cashews and timber south toward Pemba and Zanzibar, Salma watched the familiar outline of the archipelago dissolve into luminous haze.",
                    "Every port felt like a cousin wearing slightly different clothes: Malindi's wide golden surf, Mombasa's bustling steel cranes rising beside old coral walls, and finally the spice-heavy breeze sweeping out of Stone Town long before the anchor splashed down.",
                    "She kept her notebook open against the rail, writing descriptions of every headland and lighthouse beam so she could tell her younger cousins that the ocean didn't separate cities—it stitched them together.",
                    "At sunset, Mariam pointed toward a pale yellow warehouse beside the old customs quay. 'The archivist kept our grandfather's correspondence in tin boxes beside the clove manifests. Tomorrow morning we knock early.'",
                ),
            ),
            NovelChapter(
                id = "lamu_ch16",
                number = 16,
                title = "Stone Town Ledger",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "The archive smelled of cinnamon dust, cedar shelving, and ink thinned by humidity. Elderly archivist Khamis adjusted thick spectacles and smiled warmly when Mariam read aloud the serial number stamped inside the seventh lantern's rim.",
                    "After an hour among tall green folders tied with faded cotton ribbon, he lifted a slim calfskin volume onto the reading table. Inside lay verified coordinates matching Salma's waxed slip to the second decimal place—countersigned in 1967 by the coastal council and port surveyor.",
                    "'Paper lasts longest when nobody treats it like gold,' Khamis chuckled as he stamped certified copies with deep purple ink. 'Treat it like bread—keep it shared, keep it visible, and nobody can steal the loaf.'",
                    "Outside, rain swept lightly across the carved balconies of Stone Town, rinsing coral stone clean while Salma tucked the certified bundle into her canvas pack.",
                ),
            ),
            NovelChapter(
                id = "lamu_ch17",
                number = 17,
                title = "A Telegram Too Early",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Their return boat docked in Mombasa before dawn, only for Salma's phone to burst alive with anxious calls from Auntie Halima. The consortium had posted a public auction notice three weeks early, claiming no counter-deed had been filed at the district office.",
                    "No ferry left for Lamu until noon, and the morning bus along the coastal highway was packed with traders hauling mangoes and cloth. Salma squeezed beside the rear window next to a cheerful grandmother balancing two woven baskets of bananas.",
                    "While the road rose and dipped through Kilifi's red earth and Tana River's bright floodplains, Mariam emailed certified scans to three community lawyers, the maritime museum curator, and the county archive clerk.",
                    "By the time dust settled over Mokowe jetty, the county office had already logged a provisional freeze pending the morning council hearing.",
                ),
            ),
            NovelChapter(
                id = "lamu_ch18",
                number = 18,
                title = "The Council Hall",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Every bench in the whitewashed hall near the seafront filled before nine o'clock. Fishermen in neatly pressed kanzus sat beside young teachers, market women, and captains who had sailed in overnight from Kiwayu and Pate.",
                    "The Nairobi surveyor opened his silver briefcase briskly and unrolled glossy blueprints showing glass piers where wooden mashuas had moored for centuries. He spoke fluently of capital, employment, and efficiency—without once naming a single neighbor in the room.",
                    "When the chairwoman invited community filings, Salma carried the cedar box slowly to the wooden table. She placed the joined parchment charter beside Khamis's stamped Zanzibar volume and lifted out the seventh brass lantern.",
                    "'Before anyone redraws a harbor,' she said quietly into the humming room, 'they should read who built the steps leading down to it.'",
                ),
            ),
            NovelChapter(
                id = "lamu_ch19",
                number = 19,
                title = "Unbroken Lines",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Silence lingered long enough to hear pigeons shuffling across the wooden rafters. The county archivist held the joined charter up toward the tall shuttered window, checking watermark, wax seal, and matching thumbprints against the certified Zanzibar ledger.",
                    "Slowly, the surveyor rolled up his blueprints and capped his fountain pen. Even his legal assistant stopped taking notes. 'Our filing will be withdrawn for review,' the surveyor murmured, gathering his silver case.",
                    "Nobody shouted. Instead, the hall broke into soft, deep applause that rose gently like a high tide sliding over flat coral stone. Mzee Bakari winked from the doorway, tapping his wooden stick once against the threshold.",
                    "Outside on the waterfront, Auntie Halima pressed a warm spiced mandazi into Salma's hand before a dozen young girls crowded around to inspect the indigo crescent drawn on the waxed paper.",
                ),
            ),
            NovelChapter(
                id = "lamu_ch20",
                number = 20,
                title = "The Seventh Flame",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "On the next moonless Friday, Lamu's waterfront glowed softly with twenty brass lanterns strung along the stone sea wall—not hidden behind shutters now, but hanging openly where every returning crew could find their way home.",
                    "The joined charter rested safely inside the glass archive case at the community museum, paired with high-resolution digital copies stored across five libraries along the coast. Nobody would ever again hide a promise in a cedar chest beneath fishing nets.",
                    "After the evening music faded along the square, Salma climbed once more to the flat coral roof above the old jetty. She wiped fine salt from the glass of the seventh lantern, struck a single match, and shielded the warm gold flame until it settled steady in the breeze.",
                    "Across the silver-black channel toward Manda, a small amber spark blinked twice, paused, and held bright against the dark mangroves—a conversation between islands that would never go quiet again.",
                ),
            ),
        ),
    )
}
