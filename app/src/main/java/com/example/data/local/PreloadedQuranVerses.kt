package com.example.data.local

import com.example.model.Ayah

object PreloadedQuranVerses {

    val bySurah: Map<Int, List<Ayah>> = mapOf(
        1 to listOf(
            Ayah(1, 1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
                "Au nom d'Allah, le Tout Miséricordieux, le Très Miséricordieux.",
                "أبدأ قراءة القرآن مستعيناً باسم الله تعالى، ذي الرحمة الواسعة التي وسعت كل شيء.",
                "Beginning with the name of Allah, invoking His vast and perpetual mercy.",
                "Commencer par le nom d'Allah, en invoquant Sa miséricorde infinie.", 1, 1),
            Ayah(2, 2, 1, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                "[All] praise is [due] to Allah, Lord of the worlds -",
                "Louange à Allah, Seigneur de l'univers.",
                "الثناء الكامل والشكر الخالص لله وحده مالك كل المخلوقات ومربيها بنعمه.",
                "All gratitude and perfection belong to Allah, Creator and Sustainer of all worlds.",
                "Toute louange appartient à Allah, Créateur et Maître de tous les mondes.", 1, 1),
            Ayah(3, 3, 1, "الرَّحْمَٰنِ الرَّحِيمِ",
                "The Entirely Merciful, the Especially Merciful,",
                "Le Tout Miséricordieux, le Très Miséricordieux,",
                "المتصف بالرحمة العامة لجميع خلقه، والرحمة الخاصة بالمؤمنين.",
                "Possessor of universal mercy and special compassion for believers.",
                "Le Tout Miséricordieux envers toute Sa création, le Très Miséricordieux.", 1, 1),
            Ayah(4, 4, 1, "مَالِكِ يَوْمِ الدِّينِ",
                "Sovereign of the Day of Recompense.",
                "Maître du Jour de la rétribution.",
                "المتصرف وحده في يوم القيامة والحساب والجزاء.",
                "Absolute Sovereign of the Day of Judgment and Accountability.",
                "Souverain absolu du Jour du Jugement dernier.", 1, 1),
            Ayah(5, 5, 1, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                "It is You we worship and You we ask for help.",
                "C'est Toi [Seul] que nous adorons, et c'est Toi [Seul] dont nous implorons secours.",
                "نخصّك وحدك بالعبادة والطاعة، ونطلب منك وحدك العون والتوفيق في كل أمورنا.",
                "Sincere devotion belongs solely to Allah, and from Him alone we seek strength.",
                "Nous n'adorons que Toi et c'est uniquement auprès de Toi que nous cherchons secours.", 1, 1),
            Ayah(6, 6, 1, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                "Guide us to the straight path -",
                "Guide-nous dans le droit chemin,",
                "دلّنا وأرشدنا وثبتنا على الطريق الواضح الموصل إلى رضاك وجنتك.",
                "A supplication for continuous guidance, clarity, and steadfastness on the right path.",
                "Une invocation pour la guidance constante sur la voie droite.", 1, 1),
            Ayah(7, 7, 1, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
                "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.",
                "le chemin de ceux que Tu as comblés de faveurs, non pas de ceux qui ont encouru Ta colère, ni des égarés.",
                "طريق الأنبياء والصديقين والشهداء والصالحين، بعيداً عن طريق الجاحدين والتائهين عن الحق.",
                "The way of the prophets and the righteous, safeguarded from arrogance and heedlessness.",
                "La voie des prophètes et des pieux, préservée de l'égarement.", 1, 1)
        ),
        2 to listOf(
            Ayah(8, 1, 2, "الم",
                "Alif, Lam, Meem.",
                "Alif, Lam, Mim.",
                "حروف مقطعة في أوائل السور تشير إلى إعجاز القرآن الكريم.",
                "Disconnected letters signifying the miraculous literary nature of the Quran.",
                "Lettres isolées attestant du caractère miraculeux du Coran.", 2, 1),
            Ayah(9, 2, 2, "ذَٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ",
                "This is the Book about which there is no doubt, a guidance for those conscious of Allah -",
                "C'est le Livre au sujet duquel il n'y a aucun doute, c'est un guide pour les pieux,",
                "هذا القرآن العظيم لا شك فيه أنه من عند الله، وهو نور وهداية للمتقين.",
                "A scripture beyond doubt, serving as living guidance for God-conscious hearts.",
                "Ce Livre est indubitablement une guidance pour les cœurs pieux.", 2, 1),
            Ayah(262, 255, 2, "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
                "Allah - there is no deity except Him, the Ever-Living, the Sustainer of [all] existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is [presently] before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.",
                "Allah ! Point de divinité à part Lui, le Vivant, Celui qui subsiste par lui-même. Ni somnolence ni sommeil ne Le saisissent. À Lui appartient tout ce qui est dans les cieux et sur la terre. Qui peut intercéder auprès de Lui sans Sa permission ? Il connaît leur passé et leur futur. Et, de Sa science, ils n'embrassent que ce qu'Il veut. Son Trône déborde les cieux et la terre, dont la garde ne Lui coûte aucune peine. Et Il est le Très Haut, le Très Grand.",
                "آية الكرسي أعظم آية في كتاب الله، تثبت وحدانية الله وكمال حياته وقيوميته وعلمه وسلطانه.",
                "Ayat al-Kursi: the greatest verse in the Quran, affirming Allah's absolute oneness, eternal life, and effortless preservation of creation.",
                "Ayat al-Kursi : le verset du Trône, proclamant l'unicité absolue et la souveraineté d'Allah.", 42, 3)
        ),
        55 to listOf(
            Ayah(4902, 1, 55, "الرَّحْمَٰنُ", "The Most Merciful", "Le Tout Miséricordieux", "الله المتصف بالرحمة الواسعة.", "Allah, the Source of all mercy.", "Allah, Source de toute miséricorde.", 531, 27),
            Ayah(4903, 2, 55, "عَلَّمَ الْقُرْآنَ", "Taught the Qur'an,", "Il a enseigné le Coran.", "علّم عباده القرآن ويسّره لحفظهم وفهمهم.", "He taught humanity the Quran as a gift of clarity.", "Il a enseigné le Coran par pure grâce.", 531, 27),
            Ayah(4904, 3, 55, "خَلَقَ الْإِنسَانَ", "Created man,", "Il a créé l'homme.", "أوجد الإنسان في أحسن تقويم.", "He fashioned humankind in the finest form.", "Il a créé l'être humain.", 531, 27),
            Ayah(4905, 4, 55, "عَلَّمَهُ الْبَيَانَ", "And taught him eloquence.", "Il lui a appris à s'exprimer clairement.", "علمه النطق والفهم والتعبير.", "And gifted him speech, reason, and clarity.", "Et Il lui a enseigné l'éloquence.", 531, 27),
            Ayah(4914, 13, 55, "فَبِأَيِّ آلَاءِ رَبِّكُمَا تُكَذِّبَانِ", "So which of the favors of your Lord would you deny?", "Lequel donc des bienfaits de votre Seigneur nierez-vous ?", "فبأي نعم الله الظاهرة والباطنة تجحدون؟", "A rhythmic reminder to reflect with gratitude on Allah's countless blessings.", "Un rappel pour méditer avec gratitude sur les bienfaits d'Allah.", 531, 27)
        ),
        67 to listOf(
            Ayah(5242, 1, 67, "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
                "Blessed is He in whose hand is dominion, and He is over all things competent -",
                "Béni soit celui dans la main de qui est la royauté, et Il est Omnipotent.",
                "تعاظم خير الله وبركته، فهو المالك للكون كله القادر على كل شيء.",
                "Blessed is the Sovereign who holds all dominion and power over all things.",
                "Béni soit Celui qui détient la royauté absolue sur toute chose.", 562, 29),
            Ayah(5243, 2, 67, "الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا ۚ وَهُوَ الْعَزِيزُ الْغَفُورُ",
                "[He] who created death and life to test you [as to] which of you is best in deed - and He is the Exalted in Might, the Forgiving -",
                "Celui qui a créé la mort et la vie afin de vous éprouver (et de savoir) qui de vous est le meilleur en œuvre, et c'est Lui le Puissant, le Pardonneur.",
                "أوجد الموت والحياة ليختبركم أيّكم أخلص وأصوب عملاً، وهو العزيز الغفور.",
                "Life and death are a purposeful test of excellence in character and deeds.",
                "La vie et la mort sont une épreuve pour révéler les meilleures actions.", 562, 29)
        ),
        93 to listOf(
            Ayah(6080, 1, 93, "وَالضُّحَىٰ", "By the morning brightness", "Par le Jour montant !", "أقسم الله بوقت الضحى وبهاء نوره.", "Allah swears by the tranquil brightness of the morning.", "Allah jure par la clarté paisible du matin.", 596, 30),
            Ayah(6081, 2, 93, "وَاللَّيْلِ إِذَا سَجَىٰ", "And [by] the night when it covers with darkness,", "Et par la nuit quand elle couvre tout !", "وبالليل إذا سكن وهدأ واشتد ظلامه.", "And by the stillness and calm of the night.", "Et par le calme profond de la nuit.", 596, 30),
            Ayah(6082, 3, 93, "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ", "Your Lord has not taken leave of you, [O Muhammad], nor has He detested [you].", "Ton Seigneur ne t'a ni abandonné, ni détesté.", "ما تركك ربك يا محمد وما أبغضك منذ اختارك.", "A tender reassurance that Allah never abandons His faithful servant.", "Une assurance réconfortante qu'Allah n'abandonne jamais les Siens.", 596, 30),
            Ayah(6083, 4, 93, "وَلَلْآخِرَةُ خَيْرٌ لَّكَ مِنَ الْأُولَىٰ", "And the Hereafter is better for you than the first [life].", "La vie dernière t'est, certes, meilleure que la vie présente.", "والدار الآخرة وما أعد الله لك فيها أعظم وأبقى من الدنيا.", "The eternal Hereafter surpasses every fleeting hardship of this world.", "L'au-delà est meilleur et plus durable que la vie présente.", 596, 30),
            Ayah(6084, 5, 93, "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ", "And your Lord is going to give you, and you will be satisfied.", "Ton Seigneur t'accordera certes [Ses faveurs], et alors tu seras satisfait.", "ولسوف يعطيك ربك من الخير والنصر والشفاعة حتى ترضى.", "Promise of abundant divine favor until the heart is completely content.", "Promesse d'une grâce abondante jusqu'à pleine satisfaction.", 596, 30),
            Ayah(6085, 6, 93, "أَلَمْ يَجِدْكَ يَتِيمًا فَآوَىٰ", "Did He not find you an orphan and give [you] refuge?", "Ne t'a-t-Il pas trouvé orphelin ? Alors Il t'a accueilli !", "ألم يجدك يتيماً صغيراً فرعاك وآواك؟", "Recalling past divine care to inspire trust in future relief.", "Rappel de la protection divine passée pour nourrir l'espérance.", 596, 30),
            Ayah(6086, 7, 93, "وَوَجَدَكَ ضَالًّا فَهَدَىٰ", "And He found you lost and guided [you],", "Ne t'a-t-Il pas trouvé égaré ? Alors Il t'a guidé.", "ووجدك لا تدري ما الكتاب ولا الإيمان فهداك إلى الحق.", "He guided you to revelation and purpose.", "Il t'a guidé vers la lumière de la révélation.", 596, 30),
            Ayah(6087, 8, 93, "وَوَجَدَكَ عَائِلًا فَأَغْنَىٰ", "And He found you poor and made [you] self-sufficient.", "Ne t'a-t-Il pas trouvé pauvre ? Alors Il t'a enrichi.", "ووجدك فقيراً فأغنى قلبك بالقناعة والرزق.", "He enriched your heart and sustained you.", "Il t'a comblé de ses biens et de contentement.", 596, 30),
            Ayah(6088, 9, 93, "فَأَمَّا الْيَتِيمَ فَلَا تَقْهَرْ", "So as for the orphan, do not oppress [him].", "Quant à l'orphelin, donc, ne le maltraite pas.", "فلا تذل اليتيم ولا تهنه بل أكرمه وارفق به.", "Honor and protect the orphan with gentleness.", "Honore l'orphelin avec douceur et respect.", 596, 30),
            Ayah(6089, 10, 93, "وَأَمَّا السَّائِلَ فَلَا تَنْهَرْ", "And as for the petitioner, do not repel [him].", "Quant au demandeur, ne le repousse pas.", "ولا تزجر السائل المحتاج بل أعطه أو ردّه بقول كريم.", "Never turn away someone in need with harshness.", "Ne repousse jamais celui qui demande avec dureté.", 596, 30),
            Ayah(6090, 11, 93, "وَأَمَّا بِنِعْمَةِ رَبِّكَ فَحَدِّثْ", "But as for the favor of your Lord, report [it].", "Et quant au bienfait de ton Seigneur, proclame-le.", "وأظهر نعم الله عليك شكراً وثناءً لربك.", "Express gratitude by acknowledging Allah's blessings.", "Proclame les bienfaits de ton Seigneur avec gratitude.", 596, 30)
        ),
        94 to listOf(
            Ayah(6091, 1, 94, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "Did We not expand for you, [O Muhammad], your breast?", "N'avons-Nous pas ouvert pour toi ta poitrine ?", "ألم نوسّع قلبك بنور الإيمان والحكمة والسكينة؟", "Allah grants tranquility and openness of heart.", "Allah accorde sérénité et apaisement au cœur.", 596, 30),
            Ayah(6092, 2, 94, "وَوَضَعْنَا عَنكَ وِزْرَكَ", "And We removed from you your burden", "Et ne t'avons-Nous pas déchargé du fardeau", "وحططنا عنك ما كان يثقل كاهلك.", "Relieving spiritual and emotional burdens.", "Allégeant le fardeau qui pesait sur tes épaules.", 596, 30),
            Ayah(6093, 3, 94, "الَّذِي أَنقَضَ ظَهْرَكَ", "Which had weighed upon your back", "qui accablait ton dos ?", "الذي أثقل ظهرك من هموم الدعوة.", "The heavy responsibility carried on your path.", "Qui pesait lourdement sur ton dos.", 596, 30),
            Ayah(6094, 4, 94, "وَرَفَعْنَا لَكَ ذِكْرَكَ", "And raised high for you your repute.", "Et exalté pour toi ta renommée ?", "وأعلينا قدرك وذكرك في العالمين.", "Elevating remembrance and honor.", "Élevant ta renommée avec honneur.", 596, 30),
            Ayah(6095, 5, 94, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "For indeed, with hardship [will be] ease.", "À côté de la difficulté est, certes, une facilité !", "إن مع كل ضيق وشدة فرجاً قريباً ويسراً.", "With every hardship comes ease — not merely after it, but alongside it.", "Certes, à côté de la difficulté se trouve une facilité.", 596, 30),
            Ayah(6096, 6, 94, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "Indeed, with hardship [will be] ease.", "À côté de la difficulté est, certes, une facilité !", "تأكيد من الله أن العسر الواحد لن يغلب يسرين.", "Repeated divine promise: one hardship can never overcome two eases.", "Double promesse divine que la facilité accompagne l'épreuve.", 596, 30),
            Ayah(6097, 7, 94, "فَإِذَا فَرَغْتَ فَانصَبْ", "So when you have finished [your duties], then stand up [for worship].", "Quand tu te libères, donc, lève-toi,", "فإذا فرغت من شؤونك فاجتهد في العبادة والدعاء.", "Devote quiet moments of completion to sincere worship.", "Consacre tes moments libres à l'adoration sincère.", 596, 30),
            Ayah(6098, 8, 94, "وَإِلَىٰ رَبِّكَ فَارْغَب", "And to your Lord direct [your] longing.", "et à ton Seigneur aspire.", "واجعل رغبتك ورجاءك في الله وحده.", "Direct all hope and longing solely toward your Lord.", "Et tourne toute ton espérance vers ton Seigneur.", 596, 30)
        ),
        95 to listOf(
            Ayah(6099, 1, 95, "وَالتِّينِ وَالزَّيْتُونِ", "By the fig and the olive", "Par le figuier et l'olivier !", "أقسم الله بالتين والزيتون ومواطن النبوة المباركة.", "Swearing by blessed lands of revelation.", "Par les terres bénies des prophètes.", 597, 30),
            Ayah(6100, 2, 95, "وَطُورِ سِينِينَ", "And [by] Mount Sinai", "Et par le Mont Sînin !", "وبجبل طور سيناء حيث كلم الله موسى.", "And by Mount Sinai where Musa spoke with Allah.", "Et par le mont Sinaï.", 597, 30),
            Ayah(6101, 3, 95, "وَهَٰذَا الْبَلَدِ الْأَمِينِ", "And [by] this secure city [Makkah],", "Et par cette Cité sûre !", "وبمكة المكرمة البلد الآمن.", "And by Makkah, the sanctuary of peace.", "Et par cette cité sécurisée, La Mecque.", 597, 30),
            Ayah(6102, 4, 95, "لَقَدْ خَلَقْنَا الْإِنسَانَ فِي أَحْسَنِ تَقْوِيمٍ", "We have certainly created man in the best of stature;", "Nous avons certes créé l'homme dans la forme la plus parfaite.", "لقد خلقنا الإنسان في أكمل صورة وهيئة وخلق.", "Humankind is created with dignity and excellence.", "L'être humain a été créé dans la plus noble forme.", 597, 30),
            Ayah(6103, 5, 95, "ثُمَّ رَدَدْنَاهُ أَسْفَلَ سَافِلِينَ", "Then We return him to the lowest of the low,", "Ensuite, Nous l'avons ramené au niveau le plus bas,", "إذا لم يشكر نعمة ربه واتبع هواه.", "Except when faith and righteous action elevate the soul.", "Sauf pour ceux qui préservent la foi et les bonnes œuvres.", 597, 30),
            Ayah(6104, 6, 95, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ فَلَهُمْ أَجْرٌ غَيْرُ مَمْنُونٍ", "Except for those who believe and do righteous deeds, for they will have a reward uninterrupted.", "sauf ceux qui croient et accomplissent les bonnes œuvres : ceux-là auront une récompense jamais interrompue.", "أما المؤمنون الصالحون فلهم أجر دائم لا ينقطع.", "Believers who do good receive an unending reward.", "Ceux qui croient et œuvrent bien ont une récompense sans fin.", 597, 30),
            Ayah(6105, 7, 95, "فَمَا يُكَذِّبُكَ بَعْدُ بِالدِّينِ", "So what yet causes you to deny the Recompense?", "Après cela, qu'est-ce qui te fait traiter la rétribution de mensonge ?", "فأي شيء يدفعك بعد هذه الدلائل إلى إنكار البعث؟", "With such clear signs, why deny accountability?", "Après tant de preuves, comment nier le Jugement ?", 597, 30),
            Ayah(6106, 8, 95, "أَلَيْسَ اللَّهُ بِأَحْكَمِ الْحَاكِمِينَ", "Is not Allah the most just of judges?", "Allah n'est-Il pas le plus sage des Juges ?", "بلى، هو أحكم الحاكمين وأعدلهم سبحانه.", "Allah is indeed the Wisest and Most Just of all judges.", "Allah n'est-Il pas le plus juste des juges ?", 597, 30)
        ),
        97 to listOf(
            Ayah(6126, 1, 97, "إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "Indeed, We sent the Qur'an down during the Night of Decree.", "Nous l'avons certes fait descendre pendant la nuit d'Al-Qadr.", "أنزلنا القرآن الكريم في ليلة القدر المباركة من رمضان.", "The Quran began its descent on the blessed Night of Decree.", "Le Coran fut révélé durant la Nuit du Destin.", 598, 30),
            Ayah(6127, 2, 97, "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ", "And what can make you know what is the Night of Decree?", "Et qui te dira ce qu'est la nuit d'Al-Qadr ?", "تعظيم لشأن هذه الليلة المباركة وفضلها.", "Highlighting the unmatched majesty of this night.", "Soulignant l'immense valeur de cette nuit bénie.", 598, 30),
            Ayah(6128, 3, 97, "لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ", "The Night of Decree is better than a thousand months.", "La nuit d'Al-Qadr est meilleure que mille mois.", "العبادة فيها تفوق عبادة ألف شهر أي أكثر من ثلاث وثمانين سنة.", "Worship on this single night surpasses eighty-three years of devotion.", "L'adoration en cette nuit vaut plus que mille mois.", 598, 30),
            Ayah(6129, 4, 97, "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍ", "The angels and the Spirit descend therein by permission of their Lord for every matter.", "Durant celle-ci descendent les Anges ainsi que l'Esprit, par permission de leur Seigneur pour tout ordre.", "تتنزل الملائكة وجبريل بالرحمة والبركة بأمر الله.", "Angels and Jibril descend with peace and divine decrees.", "Les anges et l'Esprit descendent avec bénédiction.", 598, 30),
            Ayah(6130, 5, 97, "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ", "Peace it is until the emergence of dawn.", "Elle est paix et salut jusqu'à l'apparition de l'aube.", "هي ليلة سلام وأمان وخير من أولها حتى طلوع الفجر.", "Pure peace and serenity from sunset until the break of dawn.", "Elle est paix et sérénité jusqu'au lever de l'aube.", 598, 30)
        ),
        103 to listOf(
            Ayah(6177, 1, 103, "وَالْعَصْرِ", "By time,", "Par le Temps !", "أقسم الله بالدهر والزمن لما فيه من العبر.", "Allah swears by time — humanity's most precious vessel.", "Allah jure par le temps qui s'écoule.", 601, 30),
            Ayah(6178, 2, 103, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "Indeed, mankind is in loss,", "L'homme est certes en perdition,", "إن كل إنسان في نقصان وخسارة إن لم يغتنم عمره.", "Everyone drifts toward loss unless anchored in purpose.", "L'être humain court à sa perte sans guidance.", 601, 30),
            Ayah(6179, 3, 103, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ",
                "Except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience.",
                "sauf ceux qui croient et accomplissent les bonnes œuvres, s'enjoignent mutuellement la vérité et s'enjoignent mutuellement l'endurance.",
                "الناجون هم أهل الإيمان والعمل الصالح والتواصي بالحق والصبر.",
                "Four pillars of salvation: sincere faith, righteous deeds, mutual truth, and patience.",
                "Quatre piliers de salut : foi, bonnes œuvres, vérité et patience.", 601, 30)
        ),
        108 to listOf(
            Ayah(6205, 1, 108, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "Indeed, We have granted you, [O Muhammad], al-Kawthar.", "Nous t'avons certes accordé l'Abondance.", "إنا وهبناك الخير الكثير في الدنيا ونهر الكوثر في الجنة.", "A gift of boundless goodness and the river of Kawthar in Paradise.", "Un don d'abondance infinie et le fleuve du Paradis.", 602, 30),
            Ayah(6206, 2, 108, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "So pray to your Lord and sacrifice [to Him alone].", "Accomplis la Salat pour ton Seigneur et sacrifie.", "أخلص صلاتك ونسكك لله وحده شكراً له.", "Respond to divine blessings with sincere prayer and generosity.", "Réponds aux bienfaits par la prière sincère et le sacrifice.", 602, 30),
            Ayah(6207, 3, 108, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "Indeed, your enemy is the one cut off.", "Celui qui te hait sera certes sans postérité.", "إن مبغضك هو المنقطع ذكره وخيره.", "Malice fades while the legacy of faith endures.", "La haine s'efface tandis que la foi demeure.", 602, 30)
        ),
        109 to listOf(
            Ayah(6208, 1, 109, "قُلْ يَا أَيُّهَا الْكَافِرُونَ", "Say, \"O disbelievers,", "Dis : « Ô vous les infidèles !", "إعلان التميز العقدي والوضوح في التوحيد.", "A clear declaration of pure monotheism.", "Proclamation claire du monothéisme pur.", 603, 30),
            Ayah(6209, 2, 109, "لَا أَعْبُدُ مَا تَعْبُدُونَ", "I do not worship what you worship.", "Je n'adore pas ce que vous adorez.", "لا أعبد ما تعبدون من دون الله.", "Sincere worship belongs to Allah alone.", "Je n'adore nullement ce que vous adorez.", 603, 30),
            Ayah(6210, 3, 109, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "Nor are you worshippers of what I worship.", "Et vous n'êtes pas adorateurs de ce que j'adore.", "ولا أنتم تعبدون الله بإخلاص.", "Distinguishing pure devotion from polytheism.", "Et vous n'adorez pas Celui que j'adore.", 603, 30),
            Ayah(6211, 4, 109, "وَلَا أَنَا عَابِدٌ مَّا عَبَدتُّمْ", "Nor will I be a worshipper of what you worship.", "Je ne suis pas adorateur de ce que vous adorez.", "ثبات واستمرارية على التوحيد الخالص.", "Steadfastness upon pure faith.", "Constance inébranlable sur l'unicité.", 603, 30),
            Ayah(6212, 5, 109, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "Nor will you be worshippers of what I worship.", "Et vous n'êtes pas adorateurs de ce que j'adore.", "تأكيد التباين في المعتقد.", "Clear boundary in creed.", "Clarification nette de la foi.", 603, 30),
            Ayah(6213, 6, 109, "لَكُمْ دِينُكُمْ وَلِيَ دِينِ", "For you is your religion, and for me is my religion.\"", "À vous votre religion, et à moi ma religion. »", "لكم دينكم الذي اخترتموه، ولي ديني الذي ارتضاه الله لي.", "Peaceful coexistence with uncompromised conviction.", "Coexistence pacifique sans compromis sur la foi.", 603, 30)
        ),
        110 to listOf(
            Ayah(6214, 1, 110, "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ", "When the victory of Allah has come and the conquest,", "Lorsque vient le secours d'Allah ainsi que la victoire,", "إذا تحقق نصر الله وفتح مكة.", "Victory is a gift from Allah.", "La victoire provient du secours d'Allah.", 603, 30),
            Ayah(6215, 2, 110, "وَرَأَيْتَ النَّاسَ يَدْخُلُونَ فِي دِينِ اللَّهِ أَفْوَاجًا", "And you see the people entering into the religion of Allah in multitudes,", "et que tu vois les gens entrer en foule dans la religion d'Allah,", "ورأيت الناس يدخلون الإسلام جماعات.", "Hearts turning to truth in great numbers.", "Les cœurs entrant en foule dans la foi.", 603, 30),
            Ayah(6216, 3, 110, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُ ۚ إِنَّهُ كَانَ تَوَّابًا", "Then exalt [Him] with praise of your Lord and ask forgiveness of Him. Indeed, He is ever Accepting of repentance.", "alors, par la louange, célèbre la gloire de ton Seigneur et implore Son pardon. Car c'est Lui le grand Accueillant au repentir.", "فسبح الله واحمده واستغفره؛ إنه كثير التوبة على عباده.", "Respond to triumph with humility, gratitude, and istighfar.", "Réponds au succès par la louange et la demande de pardon.", 603, 30)
        ),
        112 to listOf(
            Ayah(6222, 1, 112, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Say, \"He is Allah, [who is] One,", "Dis : « Il est Allah, Unique.", "قل يا محمد: هو الله الواحد الأحد الذي لا شريك له.", "Allah is uniquely One, without partner or equal.", "Allah est l'Unique, sans associé ni égal.", 604, 30),
            Ayah(6223, 2, 112, "اللَّهُ الصَّمَدُ", "Allah, the Eternal Refuge.", "Allah, Le Seul à être imploré pour ce que nous désirons.", "الله المقصود في الحوائج كلها، الكامل في صفاته.", "The Eternal Refuge upon whom all creation depends.", "L'Absolu vers qui toute la création se tourne.", 604, 30),
            Ayah(6224, 3, 112, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "He neither begets nor is born,", "Il n'a jamais engendré, n'a pas été engendré non plus.", "منزه سبحانه عن الولد والوالد.", "Transcendent above family, origin, or physical likeness.", "Il n'engendre pas et n'a pas été engendré.", 604, 30),
            Ayah(6225, 4, 112, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Nor is there to Him any equivalent.\"", "Et nul n'est égal à Lui. »", "وليس له مثيل ولا نظير ولا شبيه سبحانه.", "Nothing in existence compares to His majesty.", "Rien ni personne ne Lui est comparable.", 604, 30)
        ),
        113 to listOf(
            Ayah(6226, 1, 113, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Say, \"I seek refuge in the Lord of daybreak", "Dis : « Je cherche protection auprès du Seigneur de l'aube naissante,", "أعتصم وأتحصن بالله خالق الصبح وفالقه.", "Seeking protection in the Creator of dawn and light.", "Chercher refuge auprès du Seigneur de l'aube.", 604, 30),
            Ayah(6227, 2, 113, "مِن شَرِّ مَا خَلَقَ", "From the evil of that which He created", "contre le mal des êtres qu'Il a créés,", "من أذى كل مخلوق فيه شر.", "From every harm among creation.", "Contre le mal de toute créature.", 604, 30),
            Ayah(6228, 3, 113, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "And from the evil of darkness when it settles", "contre le mal de l'obscurité quand elle s'approfondit,", "ومن شر الليل وما ينتشر فيه إذا أظلم.", "From hidden harms of the deep night.", "Contre les dangers de la nuit obscure.", 604, 30),
            Ayah(6229, 4, 113, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "And from the evil of the blowers in knots", "contre le mal de celles qui soufflent sur les nœuds,", "ومن شر السحرة والمفسدين.", "From harmful deceit and sorcery.", "Contre la malveillance et la sorcellerie.", 604, 30),
            Ayah(6230, 5, 113, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "And from the evil of an envier when he envies.\"", "et contre le mal de l'envieux quand il envie. »", "ومن شر الحاسد إذا أظهر حسده.", "And from destructive envy.", "Et contre le mal de l'envieux.", 604, 30)
        ),
        114 to listOf(
            Ayah(6231, 1, 114, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Say, \"I seek refuge in the Lord of mankind,", "Dis : « Je cherche protection auprès du Seigneur des hommes,", "ألوذ برب الناس ومربيهم وحافظهم.", "Seeking shelter in the Sustainer of humanity.", "Chercher refuge auprès du Seigneur des hommes.", 604, 30),
            Ayah(6232, 2, 114, "مَلِكِ النَّاسِ", "The Sovereign of mankind.", "Le Souverain des hommes,", "المالك المتصرف في شؤون الناس أجمعين.", "The true King of humankind.", "Le Souverain des hommes.", 604, 30),
            Ayah(6233, 3, 114, "إِلَٰهِ النَّاسِ", "The God of mankind,", "Dieu des hommes,", "المعبود بحق وحده لا شريك له.", "The only One worthy of worship.", "Le Dieu des hommes.", 604, 30),
            Ayah(6234, 4, 114, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "From the evil of the retreating whisperer -", "contre le mal du mauvais conseiller, furtif,", "من شر الشيطان الذي يوسوس ثم يختفي عند ذكر الله.", "From the subtle whisperer that retreats when Allah is remembered.", "Contre le tentateur qui fuit dès qu'on évoque Allah.", 604, 30),
            Ayah(6235, 5, 114, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Who whispers [evil] into the breasts of mankind -", "qui souffle le mal dans les poitrines des hommes,", "الذي يلقي الشكوك والفتن في القلوب.", "Targeting the heart with doubt and anxiety.", "Qui insuffle le doute dans les cœurs.", 604, 30),
            Ayah(6236, 6, 114, "مِنَ الْجِنَّةِ وَالنَّاسِ", "From among the jinn and mankind.\"", "qu'il (le conseiller) soit un djinn, ou un être humain. »", "سواء كان الوسواس من شياطين الجن أو الإنس.", "Whether those whispers come from jinn or people.", "Qu'il provienne des djinns ou des humains.", 604, 30)
        )
    )
}
