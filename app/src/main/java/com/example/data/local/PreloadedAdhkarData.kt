package com.example.data.local

import com.example.model.AdhkarCategory
import com.example.model.DhikrItem

object PreloadedAdhkarData {

    val items: List<DhikrItem> = listOf(
        // MORNING
        DhikrItem(
            id = "m_1",
            category = AdhkarCategory.MORNING,
            arabicText = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "Asbahna wa asbahal-mulku lillah, wal-hamdu lillah, la ilaha illallahu wahdahu la sharika lah...",
            meaningEn = "We have reached the morning and at this very time all sovereignty belongs to Allah, and all praise is for Allah.",
            meaningFr = "Nous voici au matin et la royauté appartient à Allah. Louange à Allah, nul n'est digne d'adoration en dehors de Lui.",
            virtueAr = "صحيح مسلم — افتتاح الصباح بتوحيد الله وحمده وسؤاله خير اليوم.",
            virtueEn = "Sahih Muslim — Opening the day with gratitude and reliance upon Allah.",
            virtueFr = "Sahih Mouslim — Débuter la journée dans la gratitude et la confiance en Allah.",
            targetCount = 1
        ),
        DhikrItem(
            id = "m_2",
            category = AdhkarCategory.MORNING,
            arabicText = "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ",
            transliteration = "Allahumma bika asbahna, wa bika amsayna, wa bika nahya, wa bika namutu, wa ilaykan-nushur.",
            meaningEn = "O Allah, by Your leave we have reached the morning, and by Your leave we reach the evening; by You we live and die, and unto You is the resurrection.",
            meaningFr = "Ô Allah, c'est par Toi que nous atteignons le matin et le soir, par Toi que nous vivons et mourons, et vers Toi est la résurrection.",
            virtueAr = "الترمذي وأبو داود — استحضار معية الله في كل وقت.",
            virtueEn = "At-Tirmidhi & Abu Dawud — Anchoring the day in awareness of Allah.",
            virtueFr = "At-Tirmidhi & Abou Daoud — Ancrer la journée dans la conscience d'Allah.",
            targetCount = 1
        ),
        DhikrItem(
            id = "m_3",
            category = AdhkarCategory.MORNING,
            arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillahil-ladhi la yadurru ma'as-mihi shay'un fil-ardi wa la fis-sama'i wa huwas-Sami'ul-'Alim.",
            meaningEn = "In the name of Allah, with whose name nothing on earth or in heaven can cause harm, and He is the All-Hearing, All-Knowing.",
            meaningFr = "Au nom d'Allah, rien sur terre ni au ciel ne peut nuire avec Son nom ; Il est l'Audient, l'Omniscient.",
            virtueAr = "أبو داود والترمذي — من قالها ثلاثاً لم يضره شيء بإذن الله.",
            virtueEn = "Abu Dawud & At-Tirmidhi — Recited 3 times for divine protection throughout the day.",
            virtueFr = "Abou Daoud & At-Tirmidhi — Récité 3 fois pour être préservé tout au long du jour.",
            targetCount = 3
        ),
        DhikrItem(
            id = "m_4",
            category = AdhkarCategory.MORNING,
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            transliteration = "SubhanAllahi wa bihamdihi.",
            meaningEn = "Glory be to Allah and praise Him.",
            meaningFr = "Gloire et louange à Allah.",
            virtueAr = "صحيح البخاري ومسلم — حُطت خطاياه وإن كانت مثل زبد البحر (١٠٠ مرة).",
            virtueEn = "Al-Bukhari & Muslim — Sins are forgiven even if like the foam of the sea.",
            virtueFr = "Al-Boukhari & Mouslim — Les péchés sont pardonnés fussent-ils comme l'écume de la mer.",
            targetCount = 100
        ),

        // EVENING
        DhikrItem(
            id = "e_1",
            category = AdhkarCategory.EVENING,
            arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            transliteration = "Amsayna wa amsal-mulku lillah, wal-hamdu lillah...",
            meaningEn = "We have reached the evening and all sovereignty belongs to Allah, and all praise is due to Allah alone.",
            meaningFr = "Nous voici au soir et la royauté appartient à Allah. Louange à Allah seul.",
            virtueAr = "صحيح مسلم — ذكر المساء الجامع للشكر والاستعاذة.",
            virtueEn = "Sahih Muslim — Evening remembrance of gratitude and refuge.",
            virtueFr = "Sahih Mouslim — Invocation du soir pour la gratitude et la protection.",
            targetCount = 1
        ),
        DhikrItem(
            id = "e_2",
            category = AdhkarCategory.EVENING,
            arabicText = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            transliteration = "A'udhu bikalimatillahit-tammati min sharri ma khalaq.",
            meaningEn = "I seek refuge in the perfect words of Allah from the evil of what He has created.",
            meaningFr = "Je cherche refuge auprès des paroles parfaites d'Allah contre le mal de ce qu'Il a créé.",
            virtueAr = "صحيح مسلم — حصن المساء من كل أذى.",
            virtueEn = "Sahih Muslim — Evening shield against harm.",
            virtueFr = "Sahih Mouslim — Protection du soir contre toute nuisance.",
            targetCount = 3
        ),
        DhikrItem(
            id = "e_3",
            category = AdhkarCategory.EVENING,
            arabicText = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            transliteration = "Hasbiyallahu la ilaha illa Huwa, 'alayhi tawakkaltu wa Huwa Rabbul-'Arshil-'Azim.",
            meaningEn = "Allah is sufficient for me; there is no deity except Him. On Him I rely, and He is the Lord of the Mighty Throne.",
            meaningFr = "Allah me suffit. Nul autre dieu que Lui. En Lui je place ma confiance ; Il est le Seigneur du Trône immense.",
            virtueAr = "أبو داود — من قالها سبعاً كفاه الله ما أهمه.",
            virtueEn = "Abu Dawud — Recited 7 times, Allah suffices one against all worries.",
            virtueFr = "Abou Daoud — Récité 7 fois, Allah suffit contre tout souci.",
            targetCount = 7
        ),

        // AFTER PRAYER
        DhikrItem(
            id = "p_1",
            category = AdhkarCategory.AFTER_PRAYER,
            arabicText = "أَسْتَغْفِرُ اللَّهَ (ثلاثاً) اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            transliteration = "Astaghfirullah (3x). Allahumma Antas-Salamu wa minkas-salam, tabarakta ya Dhal-Jalali wal-Ikram.",
            meaningEn = "I seek Allah's forgiveness. O Allah, You are Peace and from You comes peace. Blessed are You, O Possessor of Majesty and Honor.",
            meaningFr = "Je demande pardon à Allah (3x). Ô Allah, Tu es la Paix et la paix vient de Toi. Béni sois-Tu, ô Détenteur de majesté et de générosité.",
            virtueAr = "صحيح مسلم — كان النبي ﷺ يفتتح بها أذكار دبر كل صلاة مكتوبة.",
            virtueEn = "Sahih Muslim — Spoken immediately after concluding obligatory prayers.",
            virtueFr = "Sahih Mouslim — Prononcé immédiatement après chaque prière obligatoire.",
            targetCount = 3
        ),
        DhikrItem(
            id = "p_2",
            category = AdhkarCategory.AFTER_PRAYER,
            arabicText = "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَاللَّهُ أَكْبَرُ",
            transliteration = "SubhanAllah (33), Alhamdulillah (33), Allahu Akbar (33).",
            meaningEn = "Glory be to Allah, all praise is due to Allah, and Allah is the Greatest.",
            meaningFr = "Gloire à Allah, louange à Allah, Allah est le Plus Grand.",
            virtueAr = "صحيح مسلم — ٣٣ تسبيحة و٣٣ تحميدة و٣٣ تكبيرة تمام المائة بقول لا إله إلا الله.",
            virtueEn = "Sahih Muslim — 33x each after prayer brings immense forgiveness.",
            virtueFr = "Sahih Mouslim — Répété après la prière pour une immense bénédiction.",
            targetCount = 33
        ),

        // SLEEP
        DhikrItem(
            id = "s_1",
            category = AdhkarCategory.SLEEP,
            arabicText = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            transliteration = "Bismika Allahumma amutu wa ahya.",
            meaningEn = "In Your name, O Allah, I die and I live.",
            meaningFr = "En Ton nom, ô Allah, je meurs et je vis.",
            virtueAr = "صحيح البخاري — دعاء النوم والتوكل على الله.",
            virtueEn = "Sahih Al-Bukhari — Entering sleep with complete trust in Allah.",
            virtueFr = "Sahih Al-Boukhari — S'endormir en plaçant sa confiance en Allah.",
            targetCount = 1
        ),
        DhikrItem(
            id = "s_2",
            category = AdhkarCategory.SLEEP,
            arabicText = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي، وَبِكَ أَرْفَعُهُ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ",
            transliteration = "Bismika Rabbi wada'tu janbi wa bika arfa'uhu...",
            meaningEn = "In Your name my Lord, I lay down my side, and in Your name I raise it. If You take my soul, have mercy on it, and if You send it back, protect it.",
            meaningFr = "En Ton nom Seigneur, je m'allonge et par Toi je me relève. Si Tu retiens mon âme, fais-lui miséricorde, et si Tu la renvoies, protège-la.",
            virtueAr = "متفق عليه — راحة القلب قبل المنام.",
            virtueEn = "Al-Bukhari & Muslim — Peace of heart before resting.",
            virtueFr = "Al-Boukhari & Mouslim — Sérénité du cœur avant le sommeil.",
            targetCount = 1
        ),

        // TRAVEL
        DhikrItem(
            id = "t_1",
            category = AdhkarCategory.TRAVEL,
            arabicText = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ، وَإِنَّا إِلَىٰ رَبِّنَا لَمُنقَلِبُونَ",
            transliteration = "Subhanal-ladhi sakhkhara lana hadha wa ma kunna lahu muqrinin, wa inna ila Rabbina lamunqalibun.",
            meaningEn = "Glory be to Him who has subjected this to us, though we could never have controlled it ourselves, and surely to our Lord we shall return.",
            meaningFr = "Gloire à Celui qui nous a soumis ceci alors que nous n'étions pas capables de le dominer, et c'est vers notre Seigneur que nous retournerons.",
            virtueAr = "صحيح مسلم — دعاء ركوب الدابة والسفر.",
            virtueEn = "Sahih Muslim — Prophetic supplication when embarking on a journey.",
            virtueFr = "Sahih Mouslim — Invocation prophétique au départ d'un voyage.",
            targetCount = 1
        ),

        // DISTRESS & DUA
        DhikrItem(
            id = "d_1",
            category = AdhkarCategory.DISTRESS,
            arabicText = "لَا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
            transliteration = "La ilaha illa Anta subhanaka inni kuntu minaz-zalimin.",
            meaningEn = "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
            meaningFr = "Pas de divinité à part Toi ! Pureté à Toi ! J'ai été vraiment du nombre des injustes.",
            virtueAr = "الترمذي — دعوة ذي النون، ما دعا بها مسلم في شيء إلا استجاب الله له.",
            virtueEn = "At-Tirmidhi — The supplication of Prophet Yunus (AS) for relief in distress.",
            virtueFr = "At-Tirmidhi — L'invocation du prophète Younous pour le soulagement dans l'épreuve.",
            targetCount = 3
        ),
        DhikrItem(
            id = "d_2",
            category = AdhkarCategory.DISTRESS,
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْجُبْنِ وَالْبُخْلِ، وَضَلَعِ الدَّيْنِ وَغَلَبَةِ الرِّجَالِ",
            transliteration = "Allahumma inni a'udhu bika minal-hammi wal-hazan, wal-'ajzi wal-kasal...",
            meaningEn = "O Allah, I seek refuge in You from anxiety and sorrow, weakness and laziness, cowardice and miserliness, and from being overwhelmed by debt or people.",
            meaningFr = "Ô Allah, je cherche refuge auprès de Toi contre l'angoisse et la tristesse, l'incapacité et la paresse, et le poids des dettes.",
            virtueAr = "صحيح البخاري — دعاء تفريج الهموم والضيق.",
            virtueEn = "Sahih Al-Bukhari — Seeking relief from grief, anxiety, and burdens.",
            virtueFr = "Sahih Al-Boukhari — Invocation pour apaiser l'angoisse et les soucis.",
            targetCount = 1
        )
    )
}
