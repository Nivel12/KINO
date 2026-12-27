package com.example.data.model.novels

import com.example.data.model.CoverMotif
import com.example.data.model.CoverPalette
import com.example.data.model.Novel
import com.example.data.model.NovelChapter
import com.example.data.model.NovelGenre

internal object RiftProtocolNovel {
    val novel = Novel(
        id = "rift_protocol",
        title = "The Rift Protocol",
        author = "Dr. Samuel Mutua",
        synopsis = "When an automated seismic array across the Great Rift Valley transmits a clean mathematical sequence from three kilometers beneath Hell's Gate, acoustic engineer Wambui races from Nairobi's glass towers to Lake Turkana before a rival team shuts the stations dark. A 22-chapter sci-fi thriller.",
        genres = listOf(NovelGenre.SCI_FI, NovelGenre.MYSTERY),
        year = 2026,
        rating = 4.9,
        isTrending = true,
        coverPalette = CoverPalette(
            topHex = 0xFF2E1B24,
            bottomHex = 0xFF0E090D,
            accentHex = 0xFFFF8F70,
        ),
        coverMotif = CoverMotif.RIFT,
        chapters = listOf(
            NovelChapter(
                id = "rift_ch1",
                number = 1,
                title = "04:12 on Channel Nine",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Night shifts at the Rift Geothermal Monitoring Hub sounded like rain against corrugated iron mixed with the quiet breathing of cooling server racks. Outside, mist rolled silently off the escarpment while yellow security lights flickered above steaming turbine pipes.",
                    "Engineer Wambui Kariuki preferred the stillness before sunrise. She sipped strong Kericho tea, scanning baseline pressure waveforms across twelve boreholes drilled deep along the floor of Olkaria.",
                    "At 04:12 sharp, Channel Nine broke from drowsy white noise into five crisp descending pulses spaced by exact prime intervals: two seconds, three, five, seven, eleven.",
                    "Wambui blinked hard, tapped the recalibrate macro twice, and watched the exact sequence repeat untouched down to the microsecond.",
                ),
            ),
            NovelChapter(
                id = "rift_ch2",
                number = 2,
                title = "Baseline Ghosts",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Her night partner, Joseph, leaned over the console squinting through scratched glasses. 'Heavy drilling rig?' he asked drowsily. 'Or an air pocket rattling a relief valve?'",
                    "Wambui pulled up the satellite maintenance grid: every drilling crew had suspended operations overnight after heavy fog rolled across the gorge. Only passive hydrophones remained powered.",
                    "She isolated the echo delay across three distant sensors spanning four kilometers of basalt. The triangulation marker snapped onto a dark unmapped hollow three thousand meters beneath the canyon floor.",
                    "Joseph stopped yawning instantly. 'Rock fractures don't count prime numbers,' he murmured softly.",
                ),
            ),
            NovelChapter(
                id = "rift_ch3",
                number = 3,
                title = "The Backup Drive",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Before submitting the anomaly log upward to regional directors in Nairobi, Wambui copied sixty minutes of raw lossless audio onto two encrypted pocket drives—one locked inside her desk drawer, one tucked inside her jacket lining.",
                    "At seven sharp, the hub director telephoned unexpectedly from Upper Hill. His voice sounded polite yet unusually crisp. 'Please pause all external diagnostics on Borehole Nine,' he instructed. 'A contracted survey team from Zurich is flying in tomorrow to inspect calibration drift.'",
                    "When Wambui hung up, the remote telemetry window on her monitor flashed red: all archived logs from Channel Nine between midnight and 05:00 vanished cleanly from the central dashboard.",
                    "She exchanged a startled look with Joseph and clicked her jacket pocket quietly shut.",
                ),
            ),
            NovelChapter(
                id = "rift_ch4",
                number = 4,
                title = "Steam and Basalt",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "On her morning break, Wambui drove her rattling hatchback down the gravel trail winding into Hell's Gate National Park where sheer rust-red cliffs rose sharply above white plumes of geothermal steam.",
                    "Zebras stepped calmly across warm asphalt while eagles wheeled high inside cool canyon thermals. It felt absurd that something extraordinary might lie sleeping directly beneath such peaceful grass.",
                    "She knelt beside a remote solar-powered repeater box bolted quietly to an old rock cairn. The padlocked door hung half-ajar—fresh screwdriver marks shining silvery against dust.",
                    "Inside, someone had clipped an unfamiliar miniature relay chip directly across the acoustic output line, quietly redirecting every signal off-network.",
                ),
            ),
            NovelChapter(
                id = "rift_ch5",
                number = 5,
                title = "Message to Upper Hill",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "She photographed the rogue relay chip carefully from three angles before gently leaving the latch untouched so whoever planted it wouldn't realize it had been spotted.",
                    "Driving up the winding escarpment highway toward Nairobi, city traffic thickened steadily beneath purple jacarandas framing wide avenues. Every billboard glowed brightly while her mind raced through impossible explanations.",
                    "Her former university advisor, Professor Omolo, kept a cluttered electronics lab tucked on the fourth floor near Chiromo Road. When she played him ten seconds of raw Borehole Nine audio through studio headphones, his coffee mug hovered mid-air.",
                    "'This isn't a fault,' he whispered softly. 'It's a repeating carrier wave waiting for a matching key.'",
                ),
            ),
            NovelChapter(
                id = "rift_ch6",
                number = 6,
                title = "The Old Survey Maps",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Omolo unlocked a battered filing cabinet crammed with yellowing thermal prints from the 1978 East African Rift geological expedition. Most charts had never been digitized.",
                    "Flipping carefully past Lake Magadi and Bogoria, he smoothed out a wide hand-drawn contour map showing an unexplained magnetic anomaly curving silently northward—linking Olkaria straight through Elementaita all the way toward the volcanic islands of Lake Turkana.",
                    "'Twenty years ago,' Omolo recalled quietly, 'a young researcher noticed identical rhythmic harmonics near Turkana's southern shore. Two weeks later her funding vanished and the station was sealed under an ecology waiver.'",
                    "Her name sat cleanly printed in the bottom margin: Dr. Miriam Ouma—last listed teaching physics in Kisumu.",
                ),
            ),
            NovelChapter(
                id = "rift_ch7",
                number = 7,
                title = "The Morning Train West",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Wambui boarded the early commuter shuttle before dawn, keeping her spare drive tucked cleanly inside her thermos sleeve. Outside, sunlit banana plantations swept past misty valleys as Nairobi thinned into open farmland.",
                    "Dr. Ouma greeted her inside a modest bungalow shaded by tall mango trees near the lakeside breeze. Though silver streaked her braids, her eyes lit sharply the instant Wambui laid the rogue relay photograph on the table.",
                    "'They never stopped listening,' Ouma sighed softly. 'They just moved the wires behind private contracts so public universities stopped asking questions.'",
                    "She explained her working theory calmly: deep crystalline basalt chambers beneath the Rift Valley acted like a natural planetary tuning fork—amplifying ancient tectonic pressure rhythms, OR a buried passive beacon placed far deeper than any commercial drill had reached.",
                ),
            ),
            NovelChapter(
                id = "rift_ch8",
                number = 8,
                title = "Decoding the Carrier",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Using an offline Python spectrum script running on Ouma's battered laptop, they stripped away steam rumble, wind interference, and turbine hum from Wambui's lossless recording.",
                    "Beneath the prime-number pauses emerged a delicate secondary modulation—clean concentric frequency rings spiraling smoothly like rippled water frozen in sound.",
                    "Ouma tapped the glass screen excitedly. 'It's an open spatial ping! Whenever the southern Olkaria chamber resonates at peak steam pressure, it mirrors a matching note north at Turkana.'",
                    "If the Zurich contractors succeeded in flooding Borehole Nine with heavy dampening cement tomorrow morning, the clean window wouldn't reopen for another forty years.",
                ),
            ),
            NovelChapter(
                id = "rift_ch9",
                number = 9,
                title = "The Road to Elementaita",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "By noon they packed two portable battery hydrophones, coiled copper antenna wire, and Ouma's yellowed 1978 maps into a borrowed pickup truck bound back east toward the central valley.",
                    "At Lake Elementaita's pale soda shore, pelicans lifted effortlessly above mirror-flat water ringed by dark volcanic cones. Nobody seemed hurried along the quiet farm track skirting the eastern reed beds.",
                    "Wambui lowered the portable sensor gently into a narrow hot spring steaming softly beneath tangled acacia roots.",
                    "Within forty seconds, the laptop graph jumped cleanly—echoing the exact descending fifth she had first heard at Olkaria at 04:12.",
                ),
            ),
            NovelChapter(
                id = "rift_ch10",
                number = 10,
                title = "Uninvited Shadow",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "As they coiled the sensor wire back into the truck bed, a white unmarked SUV paused smoothly at the top of the ridge road eighty meters away. Binoculars flashed briefly against late-afternoon sun.",
                    "Ouma didn't blink. 'Drive casually past the flower farms and take the dirt loop toward Nakuru,' she murmured evenly. 'Never speed on murram roads when someone wants an excuse to stop you.'",
                    "They switched off mobile location services and swapped into a plain matatu headed toward Eldoret and north—leaving Joseph's older cousin to drive the pickup quietly back to Kisumu empty.",
                    "By evening, cool highland wind carried them north across vast cedar ridges far beyond anyone's easy reach.",
                ),
            ),
            NovelChapter(
                id = "rift_ch11",
                number = 11,
                title = "Stars Over the Jade Sea",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Lake Turkana broke over the lava horizon like a sheet of hammered turquoise surrounded by black volcanic stone and wind-carved sand. No city skyline glowed anywhere behind them—only wind turbines turning lazily beneath a dazzling silver ribbon of Milky Way.",
                    "At the tiny lakeside research post near Kalokol, young tech volunteer Barasa met them warmly with cold water and grilled tilapia.",
                    "When Ouma mentioned the 1978 acoustic array, Barasa laughed softly and led them behind the generator shed to a locked concrete bunker nearly half-buried in drifting sand.",
                    "'Nobody uses the main vault anymore,' he explained, sliding back the rusted bolt. 'But the old copper lines running down into the basalt fault still hum whenever storms roll south.'",
                ),
            ),
            NovelChapter(
                id = "rift_ch12",
                number = 12,
                title = "The Deep Array",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Inside the cool bunker, dust floated softly in bright beam circles from their headlamps. Brass patch bays lined the far wall untouched since the late seventies—surprisingly dry beneath the desert air.",
                    "Wambui clipped fresh alligator leads from Ouma's laptop directly onto Channels One through Four while Barasa fired up the portable solar battery bank.",
                    "For twenty tense seconds only soft static hissed across the speaker cone. Then a warm resonant harmonic swelled smoothly across the concrete floor—rich, layered, and unmistakable.",
                    "Joseph sent an encrypted SMS right on cue from Olkaria: 'Zurich crew arrived early. Cement truck parked at Borehole Nine.'",
                ),
            ),
            NovelChapter(
                id = "rift_ch13",
                number = 13,
                title = "Answering the Valley",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Ouma worked swiftly across the keyboard, synthesizing a mirror-image pulse sequence calculated cleanly from their Elementaita phase measurements.",
                    "'If we broadcast the clean harmonic down Turkana's fault line,' she explained tightly, 'both chambers lock into measurable resonance—loud enough for every public seismic station from Addis Ababa to Arusha to register independently.'",
                    "Once five national observatories recorded the verified signal simultaneously, no private contractor could quietly pour cement over a discovery and claim it was calibration noise.",
                    "Wambui checked battery charge—eighty-two percent—and nodded calmly. 'Send the first triad.'",
                ),
            ),
            NovelChapter(
                id = "rift_ch14",
                number = 14,
                title = "A Note Across Six Hundred Kilometers",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "A deep clean chord hummed into the copper trunk line and disappeared downward beneath dark volcanic bedrock. Outside the bunker, lake water barely rippled under warm evening wind.",
                    "Wambui counted seconds silently under her breath. One minute. Two minutes. Three.",
                    "At precisely four minutes and twelve seconds, the spectrum analyzer erupted with luminous emerald peaks—clean harmonic staircases climbing effortlessly far past anything their small transmitter had generated.",
                    "Her phone buzzed madly in her pocket: Joseph had caught the exact echoing crest on his emergency pocket geophone outside Olkaria!",
                ),
            ),
            NovelChapter(
                id = "rift_ch15",
                number = 15,
                title = "Open Science Broadcast",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Without wasting another heartbeat, Barasa aimed the small directional uplink dish across the dark desert horizon and uploaded the paired timestamped packets—Olkaria, Elementaita, and Turkana—straight to four public East African university servers and the international seismology bulletin.",
                    "Within twelve minutes, confirmation emails flickered softly across the laptop screen from labs in Nairobi, Kampala, Dar es Salaam, and Cape Town.",
                    "Whatever slept beneath the Rift Valley was no longer a secret trapped behind a single locked dashboard.",
                    "Then headlights swept violently across the sandy ridge outside the bunker door.",
                ),
            ),
            NovelChapter(
                id = "rift_ch16",
                number = 16,
                title = "Confrontation in the Sand",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Two dark-jacketed contractors stepped briskly out of a white SUV while the wind tugged sharply at their jackets. One held a sleek tablet blinking furiously with incoming alert banners.",
                    "'Dr. Ouma,' the lead man snapped stiffly, 'this array operates under suspended exploration rights. Shut down the transmitter and hand over your drive immediately.'",
                    "Wambui stepped calmly into the doorway cradling the glowing laptop open toward them so the public upload receipt shone plainly across the dark sand.",
                    "'Too late,' she said steadily. 'Six universities across Africa already mirrored the raw dataset. Shutting off one laptop only saves your battery.'",
                ),
            ),
            NovelChapter(
                id = "rift_ch17",
                number = 17,
                title = "The Dawn Call",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Before the contractor could compose an answer, his own satellite phone chimed sharply in the desert stillness. Listening tightly for half a minute, his shoulders slowly dropped.",
                    "Public outrage—and an urgent call from the Ministry of Energy science advisory desk—had already frozen every cement truck queued outside Olkaria pending a joint international review.",
                    "The two visitors stepped quietly back toward their vehicle, slamming doors cleanly into the wind before red taillights vanished south along the lava track.",
                    "Barasa let out a slow triumphant breath and tossed Wambui an orange from the crate. 'Not bad for an old bunker in the sand.'",
                ),
            ),
            NovelChapter(
                id = "rift_ch18",
                number = 18,
                title = "Listening Together",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Three days later, sunlight flooded the wide glass conference hall back at Upper Hill—this time packed eagerly with young Kenyan geologists, oceanographers, university students, and radio engineers streaming in from across the region.",
                    "Instead of hiding raw channels behind corporate dashboards, Professor Omolo projected the entire live open-source waveform cleanly across a wall-sized display.",
                    "A gentle murmuring awe moved through the auditorium as every repeating prime interval traced glowing coral peaks against dark charcoal.",
                    "Even skeptics leaned forward excitedly: whether the chamber held an extraordinary natural acoustic waveguide or a deeply buried artificial anomaly, exploring it openly promised decades of breathtaking science.",
                ),
            ),
            NovelChapter(
                id = "rift_ch19",
                number = 19,
                title = "Return to Borehole Nine",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Back at Hell's Gate, crisp morning breeze swept steam harmlessly across lush green ravines while Joseph smiled widely beside Wambui's repaired desk.",
                    "The rogue relay chip had been removed and cataloged as public evidence; in its place hummed a transparent open-access telemetry node streaming verified frequencies directly to university classrooms free of charge.",
                    "Schoolchildren visiting from Naivasha leaned eagerly over the acoustic monitor, giggling in delight each time the bedrock hummed back its quiet rising fifth.",
                    "Dr. Ouma tapped her teacup warmly against Wambui's mug. 'Look at them listening,' she smiled.",
                ),
            ),
            NovelChapter(
                id = "rift_ch20",
                number = 20,
                title = "The Deep Chamber Scan",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "With full national backing, a joint team of geologists and imaging engineers lowered fiber-optic micro-probes cleanly into the unmapped basalt cavity beneath Station Four without disturbing the surrounding rock walls.",
                    "Over two breathless weeks, millimeter-wave echoes resolved a breathtaking natural cathedral vaulted fifty meters wide—its smooth walls lined naturally with rare quartz crystals aligned precisely like tuning bars.",
                    "Yet embedded calmly inside the northern wall rested something no volcanic eruption ever shaped: a small sealed alloy plate etched with repeating concentric wave marks—silent, ancient, and completely intact.",
                    "Debate exploded immediately across global journals, turning sleepy Naivasha into the quiet center of the scientific world.",
                ),
            ),
            NovelChapter(
                id = "rift_ch21",
                number = 21,
                title = "Leaving the Seal Whole",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "When eager international teams lobbied to chisel the crystal cavity open immediately for rapid laboratory transport, Wambui joined Ouma and Barasa to champion patience.",
                    "'Every time we hurry to crack something rare apart,' Wambui told the assembled panel softly, 'we destroy the very context that explains why it sang in the first place. Measure gently. Leave it standing.'",
                    "The advisory council voted overwhelmingly to establish the Rift Acoustic Sanctuary—protecting both the deep crystal chamber and the migrating zebras grazing calmly above it.",
                    "Outside after the vote, sunset painted the sheer cliffs luminous crimson and gold.",
                ),
            ),
            NovelChapter(
                id = "rift_ch22",
                number = 22,
                title = "04:12 Again",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "One year later, Wambui stood voluntarily on the quiet night shift at Station Four, sipping warm Kericho tea while cooling fans hummed softly behind her.",
                    "This time, she wasn't alone. Live feeds glowing smoothly along the right wall connected students in Turkana, researchers in Nakuru, and a cheerful graduate class in Cape Town—all watching the same steady green pulse.",
                    "At 04:12 sharp, Channel Nine drew its clean rising fifth, rested peacefully across prime-number silences, and sang northward down the valley floor.",
                    "Wambui smiled softly against the steam of her cup and whispered back: 'Still here. Still listening.'",
                ),
            ),
        ),
    )
}
