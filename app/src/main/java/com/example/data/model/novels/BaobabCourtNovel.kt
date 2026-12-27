package com.example.data.model.novels

import com.example.data.model.CoverMotif
import com.example.data.model.CoverPalette
import com.example.data.model.Novel
import com.example.data.model.NovelChapter
import com.example.data.model.NovelGenre

internal object BaobabCourtNovel {
    val novel = Novel(
        id = "baobab_court",
        title = "Chronicles of the Baobab Court",
        author = "Wanjira Njoroge",
        synopsis = "An apprentice archivist carrying a carved wooden seal travels from the ancient baobab sanctuary of Kwale through Tsavo, Machakos, and the cedar slopes of Mount Kenya to restore a forgotten treaty of water and forest. A 20-chapter fantasy epic.",
        genres = listOf(NovelGenre.FANTASY, NovelGenre.AFRICAN_FICTION),
        year = 2026,
        rating = 4.9,
        isTrending = true,
        coverPalette = CoverPalette(
            topHex = 0xFF281F1A,
            bottomHex = 0xFF0E0B09,
            accentHex = 0xFFD99B52,
        ),
        coverMotif = CoverMotif.BAOBAB,
        chapters = listOf(
            NovelChapter(
                id = "baobab_ch1",
                number = 1,
                title = "The Hollow Trunk",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "In the oldest grove west of Kwale stood a baobab wide enough to shelter forty elders beneath its winter ribs. Its bark shimmered silver-gray after rain, etched with spirals so faint that visitors mistook them for dry lightning scars.",
                    "Tawi swept dry seed pods from the stone threshold every sunrise. As junior archivist to the Court of Roots, her duties were humble: copy weather songs, mend torn goatskin scrolls, and keep red clay lamps away from ancient leaves.",
                    "One breathless Tuesday, a tremor no louder than a drum tap ran beneath her sandals. A hairline seam along the western trunk eased open a hand's width, releasing the cool scent of cedar resin and buried rain.",
                    "Inside rested a single cylindrical seal carved from dark ebony—warm against her palm, stamped with four emblems: wave, ridge, flame, and cloud.",
                ),
            ),
            NovelChapter(
                id = "baobab_ch2",
                number = 2,
                title = "The Keeper's Warning",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Blind Elder Mwikali did not need her eyes to recognize the timber seal. The moment Tawi laid it across her woven tray, Mwikali stopped humming and pressed two knuckles gently over the carved cloud.",
                    "'Three hundred years ago,' she whispered, 'the four stewards divided the spring-waters along the ridges so no valley would ever thirst while another drowned. Each valley held one token, and the Court kept the center key.'",
                    "The seasonal rains had thinned across three straight harvests. Dry riverbeds glared white under the noon sun, and quarrels between hill farmers and lowland herders grew sharper with every market day.",
                    "'The key woke because two seals have fallen silent,' Mwikali said firmly. 'Pack dry millet, strong twine, and your fast boots. You walk north before sunrise.'",
                ),
            ),
            NovelChapter(
                id = "baobab_ch3",
                number = 3,
                title = "Leaving the Coastal Mist",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Before leaving the sanctuary, Tawi received a traveling satchel packed by her cousin Juma: roasted groundnuts, beeswax ointment, a folded copper whistle, and a hand-drawn strip map tracing wells hidden beneath fever trees.",
                    "Juma walked beside her to the edge of the red ridge where blue Indian Ocean shimmer gave way to rolling green thornbush. 'Listen to goats before scouts,' he advised cheerfully. 'Goats never lie about where grass hides.'",
                    "By afternoon, humidity thinned into crisp inland wind humming gently across dry grass. Tawi checked the wooden seal tucked inside her linen vest—its ridges faintly humming each time she turned northwest.",
                    "Ahead stretched the vast amber savannah guarding Tsavo's volcanic hills.",
                ),
            ),
            NovelChapter(
                id = "baobab_ch4",
                number = 4,
                title = "Red Earth of Tsavo",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Red dust painted Tawi's shins rusty orange before noon. Giant anthills rose beside the footpath like miniature castles sculpted by patient hands, and distant elephants moved softly beneath acacia shade like slow gray clouds.",
                    "She camped near a circular rock cistern hollowed smoothly by centuries of rainwater. Just as she lit a modest twig fire to warm ginger water, soft footsteps rustled beyond the thorn fence.",
                    "A young tracker named Kilonzo stepped calmly into the amber ring, carrying a bow slung loosely across one shoulder and a carved gourd of cold well water. He glanced at the faintly glowing knot of her satchel.",
                    "'Only Court messengers carry cedar oil out here,' he noted wryly. 'And usually they travel with mules instead of stubborn feet.'",
                ),
            ),
            NovelChapter(
                id = "baobab_ch5",
                number = 5,
                title = "The Well That Sang",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "At dawn Kilonzo guided her off the dusty wagon track into a shallow basalt gorge framed by whistling thorn. Halfway along the shaded cliff sat a stone ring covered by heavy ironwood slats.",
                    "When they slid the cover aside, cool air rose carrying a quiet musical hum—wind drawing across underground water chambers no wider than a courtyard.",
                    "Kilonzo confessed his clan's steward had grown old and fearful after a drought-year dispute, locking the wave seal inside a sunken niche where few remembered the riddle that freed it.",
                    "Tawi pressed the ebony center key softly against the damp rim. The humming deepened by a full tone, and a narrow marble lever clicked loose beneath wet moss.",
                ),
            ),
            NovelChapter(
                id = "baobab_ch6",
                number = 6,
                title = "First Emblem Awoken",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "The stone niche yielded a palm-sized disc of blue-green soapstone carved with rippling wave lines. The instant Tawi lifted it beside her ebony key, a crisp ribbon of cool spring water surged along the dry stone trough behind them.",
                    "Swallows dropped from the basalt ledges almost immediately, dipping bright wings toward the fresh mirror.",
                    "Kilonzo stared silently before smiling wider than Tawi had thought possible. 'My grandmother said the trough carried water to six gardens when she was a girl. I thought it was only a bedtime story.'",
                    "He slung his canvas pack across both shoulders. 'If you are climbing toward the central hills to wake the other tokens, you will want someone who knows which cliffs don't crumble after rain.'",
                ),
            ),
            NovelChapter(
                id = "baobab_ch7",
                number = 7,
                title = "The Ridge of Echoes",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "For four days they followed high volcanic ridges north toward Machakos, sleeping under leaning euphorbia branches while hyenas traded distant calls across silver valleys.",
                    "Along the terraced gardens of the foothills, farmers paused behind oxen to offer bowls of steaming githeri and cool fermented porridge. Everyone noticed the faint blue shimmer tucked at Tawi's belt, and every elder nodded quietly without asking intrusive questions.",
                    "At dusk on the fourth evening, a sudden hail squall chased them beneath the overhang of a massive granite boulder overlooking steep misty valleys.",
                    "There, curled quietly around a tiny driftwood fire, waited a silver-haired tinker named Njambi mending copper kettles by firelight.",
                ),
            ),
            NovelChapter(
                id = "baobab_ch8",
                number = 8,
                title = "The Copper Tinker",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Njambi examined the wave seal closely through thick iron-rimmed lenses. 'Old work,' she murmured approvingly. 'Balanced to ring cleanly when paired with bronze.'",
                    "She explained that the second missing token—the Ridge seal—had been forged into the clapper of an old watchtower bell above the green valley of Kangundo. Years ago, traders quarreling over hilltop springs removed the bell and hid it inside a smith's storeroom.",
                    "'Pride makes worse walls than stone,' Njambi said while tapping a loose kettle handle flush. 'If the council agrees to listen instead of argue, the valley wakes fast enough.'",
                    "Next morning she led them down a steep footpath edged with wild sage toward the village forge where charcoal smoke twisted lazily into blue sky.",
                ),
            ),
            NovelChapter(
                id = "baobab_ch9",
                number = 9,
                title = "Bellows and Old Debts",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "The master smith, Kamau, stood broad-shouldered beside glowing embers, distrust sharpening his brow as Tawi unwrapped her goatskin copy of the ancient treaty.",
                    "He remembered the year his uncle's terraced fields withered because the upper sluice stayed shut during a bitter feud. 'Why should I return a bell to people who never lent a bucket when my corn turned yellow?' he asked quietly.",
                    "Tawi did not recite laws or command him. She pulled her own fresh copy of the southern cistern notes from her satchel and laid it beside his anvil. 'Because the lowlands already opened their well to six gardens yesterday—and they asked us to bring the water higher.'",
                    "Kamau studied the parchment for three long breaths before crossing to the back rack and unlocking a heavy leather-wrapped parcel.",
                ),
            ),
            NovelChapter(
                id = "baobab_ch10",
                number = 10,
                title = "The Bronze Clapper",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "When the oiled hide dropped away, the bronze Ridge token caught morning sunlight like trapped honey. Etched cleanly along its spine ran twin mountain peaks cradling a single crescent spring.",
                    "Outside the forge, word brought elders from both sides of the ridge together beneath a sprawling fig tree. For the first time in twelve harvests, upper and lower stewards drank from the same clay gourd before signing a shared water calendar.",
                    "As Tawi touched the ebony key against the bronze token, a clean deep note rang across the hillsides—loud enough to stir doves from three valleys.",
                    "That afternoon, thin clear ribbons began trickling softly down the stone-lined hillside furrows.",
                ),
            ),
            NovelChapter(
                id = "baobab_ch11",
                number = 11,
                title = "Into the Cold Highlands",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "With two tokens humming warmly in her vest, Tawi, Kilonzo, and Njambi turned north toward the cool red highlands where tea bushes spread like emerald quilts across rolling shoulders.",
                    "Evenings demanded wool shawls and thick millet soup brewed with crushed rosemary. Morning fog clung between tall eucalyptus rows, turning distant voices bell-clear.",
                    "One night near Thika's twin waterfalls, the ebony key unexpectedly turned icy cold against Tawi's palm. Far ahead, where the jagged silhouette of Mount Kenya hid beneath heavy indigo clouds, a faint orange flicker pulsed three times along the upper timberline.",
                    "'The Flame steward,' Njambi whispered solemnly. 'Someone is guarding the beacon—or warning us away.'",
                ),
            ),
            NovelChapter(
                id = "baobab_ch12",
                number = 12,
                title = "The Charcoal Makers' Pass",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "Climbing past the last coffee estates, they entered mossy bamboo corridors where drops fell like soft drumbeats onto dark fern floors. Every mile thinned the air and sharpened the resinous scent of cedar.",
                    "A band of forest wardens stepped silently from behind mossy boulders, spears dipped politely across their chests. Their leader, a sharp-eyed woman named Nyambura, recognized the Court's cedar seal instantly.",
                    "'A greedy timber lord climbed this ridge three moons ago,' she reported gravely. 'He believes the Flame token controls the highland springs alone—and plans to block the eastern weir unless we surrender the pass.'",
                    "Tawi adjusted her pack straps calmly. 'Then let us reach the upper hearth before dawn breaks.'",
                ),
            ),
            NovelChapter(
                id = "baobab_ch13",
                number = 13,
                title = "Lanterns Beneath the Bamboo",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Guided by Nyambura's wardens, they climbed silently beneath hanging moss and cold starlight. Nobody spoke above a whisper; Kilonzo steadied loose scree with his staff while Njambi hummed softly beneath her breath to calm the chill.",
                    "Near midnight, they smelled woodsmoke and heard boisterous laughter drifting up from a clearing ringed with stone. Eight hired guards warmed tin mugs beside a bright fire while stacks of felled cedar trunks lay chained across the trail.",
                    "Instead of charging blindly down the slope, Tawi studied the ridge contour in faint moonlight. 'The old stone aqueduct runs directly above their clearing,' she whispered to Nyambura. 'If we clear the fallen brush from the upper sluice, the cold meltwater will douse their hearth without shedding a single drop of blood.'",
                    "Nyambura flashed a quiet fierce grin and handed Kilonzo a wooden lever.",
                ),
            ),
            NovelChapter(
                id = "baobab_ch14",
                number = 14,
                title = "Cold Water, Warm Peace",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "With one rhythmic heave, the cedar beam lifted free of the stone channel. A bright rushing sheet of glacial meltwater poured smoothly down the mossy gully—hissing cleanly over the camp's bonfire in a billowing cloud of fragrant steam.",
                    "Startled guards scrambled backward across slick grass while Nyambura's wardens lit four resin torches along the high rock rim above them, framing the ridge calmly without lowering a single weapon.",
                    "Deprived of fire and advantage, the timber lord quickly agreed to lay down his iron axes and retreat before morning.",
                    "When steam thinned into moonlight, Tawi stepped forward to examine the wet mossy slab at the heart of the camp—and uncovered an iron ring hidden beneath ash.",
                ),
            ),
            NovelChapter(
                id = "baobab_ch15",
                number = 15,
                title = "The Hearth of Red Stone",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Beneath the stone slab lay a vaulted chamber lined with dry red volcanic rock, completely untouched by the cold rain outside. At the center sat a low brazier containing the third token: a bright obsidian disc ringed with copper flame marks.",
                    "Unlike the calm blue hum of Wave or the deep chime of Ridge, Flame radiated steady comfort—like cupping hands over morning chai after a frosted walk.",
                    "As Tawi touched the ebony key to the obsidian ring, warmth pulsed outward into the chamber walls, melting thin frost creeping across the doorway stones.",
                    "Only one token remained silent: Cloud, carried high above the forest canopy inside the ancient stone observatory near the alpine moorlands.",
                ),
            ),
            NovelChapter(
                id = "baobab_ch16",
                number = 16,
                title = "Above the Timberline",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Giant lobelias stood tall like shaggy sentinels across the misty moorland as Tawi and her companions climbed past fourteen thousand feet. Breath puffed white in crisp morning air while pale snowfields shone silver ahead.",
                    "The stone observatory clung effortlessly to a knife-edge ridge—circular basalt walls fitted cleanly without mortar, open to the spinning heavens above.",
                    "Inside, wrapped warmly in a thick camel-wool blanket, sat an elderly sky-watcher named Omondi checking wind vanes made of polished reed.",
                    "'You kept the Court waiting three generations,' he remarked warmly, pouring thick spiced tea from an insulated flask. 'Come—before the clouds drop, sit where the whole treaty can be read at once.'",
                ),
            ),
            NovelChapter(
                id = "baobab_ch17",
                number = 17,
                title = "The Cloud Token",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "At the heart of the observatory rested a shallow bowl of carved quartz filled with pure snowmelt. Floating steadily in its center lay a translucent white stone etched with curving wind-spirals.",
                    "Omondi explained why the Cloud seal had hidden longest: 'Water belongs neither to the mountain that holds the snow nor to the shore that drinks the river. It belongs only to the cycle itself.'",
                    "He invited Tawi to place Wave, Ridge, and Flame in the three carved hollows around the rim while pressing the ebony key directly down onto the quartz surface.",
                    "A breathless silence fell over the moorland ridge. Then clouds drifted effortlessly into three glowing spirals overhead, casting soft emerald-blue shadows across the valley floor far below.",
                ),
            ),
            NovelChapter(
                id = "baobab_ch18",
                number = 18,
                title = "The Treaty of Rain",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "As all four tokens locked into harmony around the ebony center key, thin golden seams lit up across the ancient stone floor—revealing a relief map linking Mount Kenya, Kangundo's ridges, Tsavo's wells, and Kwale's baobab grove.",
                    "Every steward's mistake became painfully clear: hoarding water broke the loop. When every slope released just enough, clouds refreshed every ridge in turn.",
                    "Tawi copied the full relief coordinates cleanly onto four fresh parchment sheets—one for Omondi, one for Nyambura's wardens, one for Njambi and Kamau, and one to return south to the ancient grove.",
                    "Before sunset, soft thunder rolled gently over the lower tea ridges—the first true long rain in three anxious seasons.",
                ),
            ),
            NovelChapter(
                id = "baobab_ch19",
                number = 19,
                title = "The Walk Home",
                estimatedMinutes = 6,
                paragraphs = listOf(
                    "The journey south moved twice as easily as the climb north. Dry creeks murmured softly with cool water; red dust settled neatly beneath fresh green shoots pushing through cracks in the murram.",
                    "At Kangundo, farmers gathered beneath the fig tree to share roasted maize while Kamau's bronze bell chimed proudly over new sprouts. Down in Tsavo, elephants stood happily shoulder-deep in replenished clay pans reflecting dusk amber sky.",
                    "Kilonzo walked all the way back to the green hills outside Kwale before pausing beside the coastal crest, smiling at the distant silver line of the sea.",
                    "'Next dry season,' he said warmly, 'I'll bring the fresh maps myself.'",
                ),
            ),
            NovelChapter(
                id = "baobab_ch20",
                number = 20,
                title = "Beneath the Silver Ribs",
                estimatedMinutes = 7,
                paragraphs = listOf(
                    "Rain pattered softly across the wide branches of the sanctuary baobab as Tawi stepped through the quiet courtyard. Elder Mwikali waited beside the hollow trunk, holding four fresh clay cups fragrant with cardamom.",
                    "Without a word, Tawi returned the ebony key and the four paired impressions into the cool bark niche. The seam whispered softly closed, sealing no secret now—only keeping the memory safely anchored.",
                    "'You walked out as a sweeper of leaves,' Mwikali said, smiling gently toward the silver rain. 'You return knowing how a continent breathes.'",
                    "Outside the grove, Juma hung dry woven mats beneath the eaves while children laughed along the wet path—proof that the oldest treaties are not carved in stone, but kept alive by neighbors who share what falls from the sky.",
                ),
            ),
        ),
    )
}
