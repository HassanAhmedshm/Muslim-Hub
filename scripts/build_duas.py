#!/usr/bin/env python3
"""
Builds app/src/main/assets/duas.json — a curated collection of supplications
(du'as) from the Qur'an and authentic Sunnah, organised by occasion.

This file is the source of truth for the collection. Re-run after editing:
    python3 scripts/build_duas.py

Every entry carries an explicit reference (Qur'an ayah, or hadith collection and
number) so the user can verify authenticity. Only well-known authentic texts are
included; graded-weak narrations are deliberately excluded.
"""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT_PATH = ROOT / "app" / "src" / "main" / "assets" / "duas.json"

ARABIC_DIGITS = "٠١٢٣٤٥٦٧٨٩"

COLLECTIONS = {
    "quran": ("Qur'an", "القرآن"),
    "bukhari": ("Sahih al-Bukhari", "صحيح البخاري"),
    "muslim": ("Sahih Muslim", "صحيح مسلم"),
    "abudawud": ("Sunan Abi Dawud", "سنن أبي داود"),
    "tirmidhi": ("Jami' at-Tirmidhi", "جامع الترمذي"),
    "nasai": ("Sunan an-Nasa'i", "سنن النسائي"),
    "ibnmajah": ("Sunan Ibn Majah", "سنن ابن ماجه"),
    "ibnhibban": ("Sahih Ibn Hibban", "صحيح ابن حبان"),
    "ahmad": ("Musnad Ahmad", "مسند أحمد"),
}


def to_arabic_num(value: int) -> str:
    return "".join(ARABIC_DIGITS[int(ch)] for ch in str(value))


def reference(refs):
    en_parts, ar_parts = [], []
    for collection, number in refs:
        en_name, ar_name = COLLECTIONS[collection]
        if collection == "quran":
            surah, ayah = str(number).split(":")
            if "-" in ayah:
                first, last = ayah.split("-")
                ar_ayah = f"{to_arabic_num(int(first))}–{to_arabic_num(int(last))}"
            else:
                ar_ayah = to_arabic_num(int(ayah))
            en_parts.append(f"{en_name} {surah}:{ayah}")
            ar_parts.append(f"{ar_name} {to_arabic_num(int(surah))}:{ar_ayah}")
        else:
            en_parts.append(f"{en_name} {number}")
            ar_parts.append(f"{ar_name} {to_arabic_num(int(number))}")
    return ", ".join(en_parts), "، ".join(ar_parts)


# (arabic, english translation, repeat, references)
CHAPTERS = [
    {
        "id": 201,
        "titleEn": "Forgiveness & mercy",
        "titleAr": "أدعية المغفرة والرحمة",
        "tradition": "QURAN",
        "items": [
            (
                "رَبَّنَا ظَلَمْنَا أَنفُسَنَا وَإِن لَّمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ",
                "Our Lord, we have wronged ourselves. If You do not forgive us and have mercy on us, we will surely be among the losers.",
                1,
                [("quran", "7:23")],
            ),
            (
                "رَبِّ اغْفِرْ وَارْحَمْ وَأَنتَ خَيْرُ الرَّاحِمِينَ",
                "My Lord, forgive and have mercy, for You are the best of those who show mercy.",
                1,
                [("quran", "23:118")],
            ),
            (
                "رَبِّ إِنِّي ظَلَمْتُ نَفْسِي فَاغْفِرْ لِي",
                "My Lord, I have wronged myself, so forgive me.",
                1,
                [("quran", "28:16")],
            ),
            (
                "رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا، رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَا إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِينَ مِن قَبْلِنَا، رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ، وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا، أَنتَ مَوْلَانَا فَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ",
                "Our Lord, do not hold us accountable if we forget or fall into error. Our Lord, do not lay on us a burden like that which You laid on those before us. Our Lord, do not burden us with more than we have strength to bear. Pardon us, forgive us, and have mercy on us. You are our Protector, so give us victory over the disbelieving people.",
                1,
                [("quran", "2:286")],
            ),
            (
                "رَبَّنَا اغْفِرْ لَنَا ذُنُوبَنَا وَإِسْرَافَنَا فِي أَمْرِنَا وَثَبِّتْ أَقْدَامَنَا وَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ",
                "Our Lord, forgive us our sins and our excesses in our affairs, make our feet firm, and give us victory over the disbelieving people.",
                1,
                [("quran", "3:147")],
            ),
            (
                "رَبَّنَا تَقَبَّلْ مِنَّا إِنَّكَ أَنتَ السَّمِيعُ الْعَلِيمُ",
                "Our Lord, accept this from us. Indeed, You are the All-Hearing, the All-Knowing.",
                1,
                [("quran", "2:127")],
            ),
        ],
    },
    {
        "id": 202,
        "titleEn": "Guidance & steadfastness",
        "titleAr": "أدعية الهداية والثبات",
        "tradition": "QURAN",
        "items": [
            (
                "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                "Guide us to the straight path.",
                1,
                [("quran", "1:6")],
            ),
            (
                "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً إِنَّكَ أَنتَ الْوَهَّابُ",
                "Our Lord, do not let our hearts deviate after You have guided us, and grant us mercy from Yourself. Indeed, You are the Bestower.",
                1,
                [("quran", "3:8")],
            ),
            (
                "رَبِّ زِدْنِي عِلْمًا",
                "My Lord, increase me in knowledge.",
                1,
                [("quran", "20:114")],
            ),
            (
                "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي",
                "My Lord, expand for me my chest and ease for me my task.",
                1,
                [("quran", "20:25-26")],
            ),
            (
                "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
                "Our Lord, give us good in this world and good in the Hereafter, and protect us from the punishment of the Fire.",
                1,
                [("quran", "2:201")],
            ),
            (
                "رَبَّنَا آتِنَا مِن لَّدُنكَ رَحْمَةً وَهَيِّئْ لَنَا مِنْ أَمْرِنَا رَشَدًا",
                "Our Lord, grant us mercy from Yourself and guide us rightly in our affair.",
                1,
                [("quran", "18:10")],
            ),
        ],
    },
    {
        "id": 203,
        "titleEn": "Hardship, patience & relief",
        "titleAr": "أدعية الكرب والصبر والفرج",
        "tradition": "QURAN",
        "items": [
            (
                "رَبَّنَا أَفْرِغْ عَلَيْنَا صَبْرًا وَثَبِّتْ أَقْدَامَنَا وَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ",
                "Our Lord, pour upon us patience, make our feet firm, and give us victory over the disbelieving people.",
                1,
                [("quran", "2:250")],
            ),
            (
                "إِنَّا لِلَّهِ وَإِنَّا إِلَيْهِ رَاجِعُونَ",
                "Indeed we belong to Allah, and indeed to Him we will return.",
                1,
                [("quran", "2:156")],
            ),
            (
                "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
                "Allah is sufficient for us, and He is the best Disposer of affairs.",
                1,
                [("quran", "3:173")],
            ),
            (
                "لَا إِلَهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
                "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
                1,
                [("quran", "21:87")],
            ),
            (
                "أَنِّي مَسَّنِيَ الضُّرُّ وَأَنتَ أَرْحَمُ الرَّاحِمِينَ",
                "Indeed, adversity has touched me, and You are the most merciful of the merciful.",
                1,
                [("quran", "21:83")],
            ),
            (
                "رَبِّ نَجِّنِي مِنَ الْقَوْمِ الظَّالِمِينَ",
                "My Lord, save me from the wrongdoing people.",
                1,
                [("quran", "28:21")],
            ),
        ],
    },
    {
        "id": 204,
        "titleEn": "Family, parents & children",
        "titleAr": "أدعية الأهل والوالدين والذرية",
        "tradition": "QURAN",
        "items": [
            (
                "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
                "Our Lord, grant us from among our spouses and offspring comfort to our eyes, and make us leaders for the righteous.",
                1,
                [("quran", "25:74")],
            ),
            (
                "رَبِّ هَبْ لِي مِنَ الصَّالِحِينَ",
                "My Lord, grant me from among the righteous.",
                1,
                [("quran", "37:100")],
            ),
            (
                "رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِن ذُرِّيَّتِي رَبَّنَا وَتَقَبَّلْ دُعَاءِ",
                "My Lord, make me an establisher of prayer, and from my descendants. Our Lord, and accept my supplication.",
                1,
                [("quran", "14:40")],
            ),
            (
                "رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ",
                "Our Lord, forgive me and my parents and the believers on the Day the account is established.",
                1,
                [("quran", "14:41")],
            ),
            (
                "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
                "My Lord, have mercy upon them as they brought me up when I was small.",
                1,
                [("quran", "17:24")],
            ),
            (
                "رَبِّ أَوْزِعْنِي أَنْ أَشْكُرَ نِعْمَتَكَ الَّتِي أَنْعَمْتَ عَلَيَّ وَعَلَىٰ وَالِدَيَّ وَأَنْ أَعْمَلَ صَالِحًا تَرْضَاهُ وَأَدْخِلْنِي بِرَحْمَتِكَ فِي عِبَادِكَ الصَّالِحِينَ",
                "My Lord, enable me to be grateful for Your favour which You have bestowed upon me and upon my parents, and to do righteousness of which You approve. And admit me by Your mercy into the ranks of Your righteous servants.",
                1,
                [("quran", "27:19")],
            ),
        ],
    },
    {
        "id": 205,
        "titleEn": "Provision, protection & safety",
        "titleAr": "أدعية الرزق والحماية والأمن",
        "tradition": "QURAN",
        "items": [
            (
                "رَبِّ إِنِّي لِمَا أَنزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيرٌ",
                "My Lord, indeed I am, for whatever good You would send down to me, in need.",
                1,
                [("quran", "28:24")],
            ),
            (
                "رَبَّنَا لَا تَجْعَلْنَا فِتْنَةً لِّلْقَوْمِ الظَّالِمِينَ وَنَجِّنَا بِرَحْمَتِكَ مِنَ الْقَوْمِ الْكَافِرِينَ",
                "Our Lord, make us not a trial for the wrongdoing people, and save us by Your mercy from the disbelieving people.",
                1,
                [("quran", "10:85-86")],
            ),
            (
                "رَبِّ أَدْخِلْنِي مُدْخَلَ صِدْقٍ وَأَخْرِجْنِي مُخْرَجَ صِدْقٍ وَاجْعَل لِّي مِن لَّدُنكَ سُلْطَانًا نَّصِيرًا",
                "My Lord, cause me to enter a sound entrance and to exit a sound exit, and grant me from Yourself a supporting authority.",
                1,
                [("quran", "17:80")],
            ),
            (
                "رَبَّنَا عَلَيْكَ تَوَكَّلْنَا وَإِلَيْكَ أَنَبْنَا وَإِلَيْكَ الْمَصِيرُ",
                "Our Lord, upon You we have relied, and to You we have returned, and to You is the destination.",
                1,
                [("quran", "60:4")],
            ),
            (
                "رَبَّنَا افْتَحْ بَيْنَنَا وَبَيْنَ قَوْمِنَا بِالْحَقِّ وَأَنتَ خَيْرُ الْفَاتِحِينَ",
                "Our Lord, decide between us and our people in truth, and You are the best of those who give decision.",
                1,
                [("quran", "7:89")],
            ),
            (
                "وَقُل رَّبِّ أَعُوذُ بِكَ مِنْ هَمَزَاتِ الشَّيَاطِينِ وَأَعُوذُ بِكَ رَبِّ أَن يَحْضُرُونِ",
                "My Lord, I seek refuge in You from the incitements of the devils, and I seek refuge in You, my Lord, lest they be present with me.",
                1,
                [("quran", "23:97-98")],
            ),
        ],
    },
    {
        "id": 206,
        "titleEn": "Faith & the Hereafter",
        "titleAr": "أدعية الإيمان والآخرة",
        "tradition": "QURAN",
        "items": [
            (
                "رَبَّنَا آمَنَّا فَاغْفِرْ لَنَا وَارْحَمْنَا وَأَنتَ خَيْرُ الرَّاحِمِينَ",
                "Our Lord, we have believed, so forgive us and have mercy upon us, and You are the best of the merciful.",
                1,
                [("quran", "23:109")],
            ),
            (
                "رَبَّنَا آمَنَّا بِمَا أَنزَلْتَ وَاتَّبَعْنَا الرَّسُولَ فَاكْتُبْنَا مَعَ الشَّاهِدِينَ",
                "Our Lord, we have believed in what You revealed and have followed the messenger, so register us among the witnesses.",
                1,
                [("quran", "3:53")],
            ),
            (
                "رَبَّنَا وَآتِنَا مَا وَعَدتَّنَا عَلَىٰ رُسُلِكَ وَلَا تُخْزِنَا يَوْمَ الْقِيَامَةِ إِنَّكَ لَا تُخْلِفُ الْمِيعَادَ",
                "Our Lord, grant us what You promised us through Your messengers and do not disgrace us on the Day of Resurrection. Indeed, You do not fail in Your promise.",
                1,
                [("quran", "3:194")],
            ),
            (
                "رَبَّنَا اصْرِفْ عَنَّا عَذَابَ جَهَنَّمَ إِنَّ عَذَابَهَا كَانَ غَرَامًا",
                "Our Lord, avert from us the punishment of Hell. Indeed, its punishment is ever adhering.",
                1,
                [("quran", "25:65")],
            ),
            (
                "رَبَّنَا مَا خَلَقْتَ هَٰذَا بَاطِلًا سُبْحَانَكَ فَقِنَا عَذَابَ النَّارِ",
                "Our Lord, You did not create this in vain; exalted are You. Then protect us from the punishment of the Fire.",
                1,
                [("quran", "3:191")],
            ),
            (
                "رَبَّنَا أَتْمِمْ لَنَا نُورَنَا وَاغْفِرْ لَنَا إِنَّكَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
                "Our Lord, perfect for us our light and forgive us. Indeed, You are over all things competent.",
                1,
                [("quran", "66:8")],
            ),
        ],
    },
    {
        "id": 207,
        "titleEn": "The most comprehensive du'as",
        "titleAr": "جوامع الدعاء",
        "tradition": "SUNNAH",
        "items": [
            (
                "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى",
                "O Allah, I ask You for guidance, piety, chastity and contentment.",
                1,
                [("muslim", 2721)],
            ),
            (
                "اللَّهُمَّ أَصْلِحْ لِي دِينِي الَّذِي هُوَ عِصْمَةُ أَمْرِي، وَأَصْلِحْ لِي دُنْيَايَ الَّتِي فِيهَا مَعَاشِي، وَأَصْلِحْ لِي آخِرَتِي الَّتِي فِيهَا مَعَادِي، وَاجْعَلِ الْحَيَاةَ زِيَادَةً لِي فِي كُلِّ خَيْرٍ، وَاجْعَلِ الْمَوْتَ رَاحَةً لِي مِنْ كُلِّ شَرٍّ",
                "O Allah, set right my religion, which is the safeguard of my affairs; set right my worldly life, wherein is my livelihood; set right my Hereafter, to which is my return. Make life an increase for me in every good, and make death a relief for me from every evil.",
                1,
                [("muslim", 2720)],
            ),
            (
                "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْجَنَّةَ وَأَعُوذُ بِكَ مِنَ النَّارِ",
                "O Allah, I ask You for Paradise and seek refuge in You from the Fire.",
                1,
                [("abudawud", 792)],
            ),
            (
                "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ نَبِيًّا",
                "I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad as my Prophet.",
                3,
                [("abudawud", 1529), ("tirmidhi", 3389)],
            ),
            (
                "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنَ الْخَيْرِ كُلِّهِ، عَاجِلِهِ وَآجِلِهِ، مَا عَلِمْتُ مِنْهُ وَمَا لَمْ أَعْلَمْ، وَأَعُوذُ بِكَ مِنَ الشَّرِّ كُلِّهِ، عَاجِلِهِ وَآجِلِهِ، مَا عَلِمْتُ مِنْهُ وَمَا لَمْ أَعْلَمْ",
                "O Allah, I ask You for all that is good, in this world and the Hereafter, what I know of it and what I do not know. And I seek refuge in You from all that is evil, in this world and the Hereafter, what I know of it and what I do not know.",
                1,
                [("ibnmajah", 3846)],
            ),
            (
                "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالسَّدَادَ",
                "O Allah, I ask You for guidance and steadfastness.",
                1,
                [("muslim", 2725)],
            ),
        ],
    },
    {
        "id": 208,
        "titleEn": "Worry, grief & distress",
        "titleAr": "دعاء الهم والحزن والكرب",
        "tradition": "SUNNAH",
        "items": [
            (
                "لَا إِلَهَ إِلَّا اللَّهُ الْعَظِيمُ الْحَلِيمُ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ الْعَرْشِ الْعَظِيمِ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ السَّمَاوَاتِ وَرَبُّ الْأَرْضِ وَرَبُّ الْعَرْشِ الْكَرِيمِ",
                "There is no deity except Allah, the Mighty, the Forbearing. There is no deity except Allah, Lord of the Magnificent Throne. There is no deity except Allah, Lord of the heavens, Lord of the earth, and Lord of the Noble Throne.",
                1,
                [("bukhari", 6345), ("muslim", 2730)],
            ),
            (
                "اللَّهُمَّ رَحْمَتَكَ أَرْجُو، فَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ، وَأَصْلِحْ لِي شَأْنِي كُلَّهُ، لَا إِلَهَ إِلَّا أَنْتَ",
                "O Allah, it is Your mercy that I hope for. Do not leave me to myself even for the blink of an eye, and set right all my affairs. There is no deity except You.",
                1,
                [("abudawud", 5090)],
            ),
            (
                "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْبُخْلِ وَالْجُبْنِ، وَضَلَعِ الدَّيْنِ وَغَلَبَةِ الرِّجَالِ",
                "O Allah, I seek refuge in You from anxiety and sorrow, from weakness and laziness, from miserliness and cowardice, from the burden of debt and from being overpowered by others.",
                1,
                [("bukhari", 6369)],
            ),
            (
                "إِنَّا لِلَّهِ وَإِنَّا إِلَيْهِ رَاجِعُونَ، اللَّهُمَّ أْجُرْنِي فِي مُصِيبَتِي وَأَخْلِفْ لِي خَيْرًا مِنْهَا",
                "Indeed we belong to Allah, and indeed to Him we will return. O Allah, reward me for my calamity and replace it for me with something better.",
                1,
                [("muslim", 918)],
            ),
            (
                "اللَّهُمَّ لَا سَهْلَ إِلَّا مَا جَعَلْتَهُ سَهْلًا، وَأَنْتَ تَجْعَلُ الْحَزْنَ إِذَا شِئْتَ سَهْلًا",
                "O Allah, nothing is easy except what You make easy, and You make sorrow easy when You will.",
                1,
                [("ibnhibban", 974)],
            ),
            (
                "اللَّهُ اللَّهُ رَبِّي لَا شَرِيكَ لَهُ",
                "Allah, Allah is my Lord; He has no partner.",
                1,
                [("abudawud", 1525)],
            ),
        ],
    },
    {
        "id": 209,
        "titleEn": "Protection from harm",
        "titleAr": "أدعية الحفظ من الأذى والسوء",
        "tradition": "SUNNAH",
        "items": [
            (
                "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
                "In the name of Allah, with whose name nothing on earth or in heaven can cause harm, and He is the All-Hearing, the All-Knowing.",
                3,
                [("abudawud", 5088), ("tirmidhi", 3388)],
            ),
            (
                "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
                "I seek refuge in the perfect words of Allah from the evil of what He has created.",
                3,
                [("muslim", 2708)],
            ),
            (
                "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ شَرِّ مَا عَمِلْتُ وَمِنْ شَرِّ مَا لَمْ أَعْمَلْ",
                "O Allah, I seek refuge in You from the evil of what I have done and from the evil of what I have not done.",
                1,
                [("muslim", 2716)],
            ),
            (
                "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ",
                "I seek refuge in Allah from Satan, the accursed.",
                1,
                [("quran", "16:98")],
            ),
            (
                "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ زَوَالِ نِعْمَتِكَ، وَتَحَوُّلِ عَافِيَتِكَ، وَفُجَاءَةِ نِقْمَتِكَ، وَجَمِيعِ سَخَطِكَ",
                "O Allah, I seek refuge in You from the loss of Your favour, the change of Your protection, the suddenness of Your punishment, and from all that displeases You.",
                1,
                [("muslim", 2739)],
            ),
            (
                "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
                "Allah is sufficient for me. There is no deity except Him; upon Him I have relied, and He is Lord of the Magnificent Throne.",
                7,
                [("quran", "9:129")],
            ),
        ],
    },
    {
        "id": 210,
        "titleEn": "Health & healing",
        "titleAr": "أدعية الشفاء والعافية",
        "tradition": "SUNNAH",
        "items": [
            (
                "اللَّهُمَّ رَبَّ النَّاسِ، أَذْهِبِ الْبَاسَ، اشْفِ أَنْتَ الشَّافِي، لَا شَافِيَ إِلَّا أَنْتَ",
                "O Allah, Lord of mankind, remove the hardship. Heal, for You are the Healer; there is no healer except You.",
                1,
                [("bukhari", 5675), ("muslim", 2191)],
            ),
            (
                "أَسْأَلُ اللَّهَ الْعَظِيمَ رَبَّ الْعَرْشِ الْعَظِيمِ أَنْ يَشْفِيَكَ",
                "I ask Allah the Mighty, Lord of the Magnificent Throne, to heal you.",
                7,
                [("tirmidhi", 2083), ("abudawud", 3106)],
            ),
            (
                "أَعُوذُ بِعِزَّةِ اللَّهِ وَقُدْرَتِهِ مِنْ شَرِّ مَا أَجِدُ وَأُحَاذِرُ",
                "I seek refuge in the might and power of Allah from the evil of what I feel and fear.",
                7,
                [("muslim", 2202)],
            ),
            (
                "اللَّهُمَّ عَافِنِي فِي بَدَنِي، اللَّهُمَّ عَافِنِي فِي سَمْعِي، اللَّهُمَّ عَافِنِي فِي بَصَرِي، لَا إِلَهَ إِلَّا أَنْتَ",
                "O Allah, grant health to my body; O Allah, grant health to my hearing; O Allah, grant health to my sight. There is no deity except You.",
                3,
                [("abudawud", 5090)],
            ),
            (
                "بِسْمِ اللَّهِ أَرْقِيكَ مِنْ كُلِّ شَيْءٍ يُؤْذِيكَ، مِنْ شَرِّ كُلِّ نَفْسٍ أَوْ عَيْنِ حَاسِدٍ، اللَّهُ يَشْفِيكَ، بِسْمِ اللَّهِ أَرْقِيكَ",
                "In the name of Allah I recite over you against everything that harms you, from the evil of every soul or an envious eye. May Allah heal you; in the name of Allah I recite over you.",
                1,
                [("muslim", 2186)],
            ),
            (
                "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْبَرَصِ، وَالْجُنُونِ، وَالْجُذَامِ، وَمِنْ سَيِّئِ الْأَسْقَامِ",
                "O Allah, I seek refuge in You from leprosy, madness, elephantiasis, and from evil diseases.",
                1,
                [("abudawud", 1554)],
            ),
        ],
    },
    {
        "id": 211,
        "titleEn": "Provision & debt",
        "titleAr": "أدعية الرزق وقضاء الدين",
        "tradition": "SUNNAH",
        "items": [
            (
                "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
                "O Allah, suffice me with what You have made lawful against what You have made unlawful, and make me independent of all besides You by Your bounty.",
                1,
                [("tirmidhi", 3563)],
            ),
            (
                "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْكُفْرِ وَالْفَقْرِ، وَأَعُوذُ بِكَ مِنْ عَذَابِ الْقَبْرِ",
                "O Allah, I seek refuge in You from disbelief and poverty, and I seek refuge in You from the punishment of the grave.",
                1,
                [("abudawud", 5090)],
            ),
            (
                "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ غَلَبَةِ الدَّيْنِ وَقَهْرِ الرِّجَالِ",
                "O Allah, I seek refuge in You from the burden of debt and from being overpowered by others.",
                1,
                [("abudawud", 1555)],
            ),
            (
                "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
                "O Allah, I ask You for beneficial knowledge, wholesome provision, and accepted deeds.",
                1,
                [("ibnmajah", 925)],
            ),
            (
                "الْحَمْدُ لِلَّهِ الَّذِي كَفَانِي وَآوَانِي، وَأَطْعَمَنِي وَسَقَانِي",
                "Praise be to Allah, who has sufficed me, sheltered me, fed me, and given me drink.",
                1,
                [("muslim", 2715)],
            ),
        ],
    },
    {
        "id": 212,
        "titleEn": "Knowledge & the Qur'an",
        "titleAr": "أدعية العلم والقرآن",
        "tradition": "SUNNAH",
        "items": [
            (
                "اللَّهُمَّ انْفَعْنِي بِمَا عَلَّمْتَنِي، وَعَلِّمْنِي مَا يَنْفَعُنِي، وَزِدْنِي عِلْمًا",
                "O Allah, benefit me by what You have taught me, teach me what will benefit me, and increase me in knowledge.",
                1,
                [("tirmidhi", 3599), ("ibnmajah", 251)],
            ),
            (
                "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ عِلْمٍ لَا يَنْفَعُ، وَمِنْ قَلْبٍ لَا يَخْشَعُ، وَمِنْ نَفْسٍ لَا تَشْبَعُ، وَمِنْ دَعْوَةٍ لَا يُسْتَجَابُ لَهَا",
                "O Allah, I seek refuge in You from knowledge that does not benefit, a heart that does not humble itself, a soul that is never satisfied, and a supplication that is not answered.",
                1,
                [("muslim", 2722)],
            ),
            (
                "اللَّهُمَّ فَقِّهْنِي فِي الدِّينِ",
                "O Allah, give me deep understanding of the religion.",
                1,
                [("bukhari", 143)],
            ),
            (
                "اللَّهُمَّ ارْزُقْنِي حُبَّكَ، وَحُبَّ مَنْ يَنْفَعُنِي حُبُّهُ عِنْدَكَ",
                "O Allah, grant me Your love, and the love of those whose love benefits me with You.",
                1,
                [("tirmidhi", 3490)],
            ),
            (
                "اللَّهُمَّ اجْعَلِ الْقُرْآنَ نُورَ صَدْرِي، وَجَلَاءَ حُزْنِي، وَذَهَابَ هَمِّي",
                "O Allah, make the Qur'an the light of my heart, the dispeller of my sorrow, and the remover of my anxiety.",
                1,
                [("ahmad", 3712)],
            ),
        ],
    },
    {
        "id": 213,
        "titleEn": "Istighfar & repentance",
        "titleAr": "أدعية الاستغفار والتوبة",
        "tradition": "SUNNAH",
        "items": [
            (
                "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي، فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
                "O Allah, You are my Lord; there is no deity except You. You created me and I am Your servant. I keep Your covenant and promise as much as I am able. I seek refuge in You from the evil of what I have done. I acknowledge Your favour upon me, and I acknowledge my sin, so forgive me, for none forgives sins except You.",
                1,
                [("bukhari", 6306), ("muslim", 2702)],
            ),
            (
                "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
                "I seek the forgiveness of Allah and turn to Him in repentance.",
                100,
                [("bukhari", 6307), ("muslim", 2702)],
            ),
            (
                "اللَّهُمَّ اغْفِرْ لِي ذَنْبِي كُلَّهُ، دِقَّهُ وَجِلَّهُ، وَأَوَّلَهُ وَآخِرَهُ، وَعَلَانِيَتَهُ وَسِرَّهُ",
                "O Allah, forgive me all my sins: the small and the great, the first and the last, the open and the hidden.",
                1,
                [("muslim", 483)],
            ),
            (
                "رَبِّ اغْفِرْ لِي وَتُبْ عَلَيَّ، إِنَّكَ أَنْتَ التَّوَّابُ الرَّحِيمُ",
                "My Lord, forgive me and accept my repentance. Indeed, You are the Accepter of Repentance, the Most Merciful.",
                3,
                [("abudawud", 1516), ("tirmidhi", 3434)],
            ),
            (
                "اللَّهُمَّ إِنِّي ظَلَمْتُ نَفْسِي ظُلْمًا كَثِيرًا، وَلَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ، فَاغْفِرْ لِي مَغْفِرَةً مِنْ عِنْدِكَ، وَارْحَمْنِي، إِنَّكَ أَنْتَ الْغَفُورُ الرَّحِيمُ",
                "O Allah, I have wronged myself greatly, and none forgives sins except You. Grant me forgiveness from Yourself and have mercy on me. Indeed, You are the Forgiving, the Merciful.",
                1,
                [("bukhari", 834), ("muslim", 2705)],
            ),
        ],
    },
    {
        "id": 214,
        "titleEn": "Praise & blessings upon the Prophet",
        "titleAr": "أدعية الحمد والصلاة على النبي ﷺ",
        "tradition": "SUNNAH",
        "items": [
            (
                "اللَّهُمَّ لَكَ الْحَمْدُ كَمَا يَنْبَغِي لِجَلَالِ وَجْهِكَ وَعَظِيمِ سُلْطَانِكَ",
                "O Allah, to You belongs all praise as befits the majesty of Your face and the greatness of Your authority.",
                1,
                [("ibnmajah", 3808)],
            ),
            (
                "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ",
                "O Allah, help me to remember You, to give thanks to You, and to worship You well.",
                1,
                [("abudawud", 1522), ("nasai", 1303)],
            ),
            (
                "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ",
                "O Allah, send blessings upon Muhammad and upon the family of Muhammad, as You sent blessings upon Ibrahim and the family of Ibrahim. Indeed, You are Praiseworthy, Most Glorious.",
                10,
                [("bukhari", 3370), ("muslim", 406)],
            ),
            (
                "الْحَمْدُ لِلَّهِ الَّذِي بِنِعْمَتِهِ تَتِمُّ الصَّالِحَاتُ",
                "Praise be to Allah, by whose favour good deeds are completed.",
                1,
                [("ibnmajah", 3803)],
            ),
            (
                "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                "Glory be to Allah and praise be to Him; glory be to Allah, the Almighty.",
                3,
                [("bukhari", 6682), ("muslim", 2694)],
            ),
            (
                "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
                "There is no deity except Allah alone, with no partner. To Him belongs all sovereignty and all praise, and He is over all things competent.",
                100,
                [("bukhari", 3293), ("muslim", 2691)],
            ),
        ],
    },
    {
        "id": 215,
        "titleEn": "Marriage & children",
        "titleAr": "أدعية الزواج والذرية",
        "tradition": "SUNNAH",
        "items": [
            (
                "بَارَكَ اللَّهُ لَكَ، وَبَارَكَ عَلَيْكَ، وَجَمَعَ بَيْنَكُمَا فِي خَيْرٍ",
                "May Allah bless you, and shower His blessings upon you, and join you both together in goodness.",
                1,
                [("abudawud", 2130), ("tirmidhi", 1091)],
            ),
            (
                "اللَّهُمَّ إِنِّي أَسْأَلُكَ خَيْرَهَا وَخَيْرَ مَا جَبَلْتَهَا عَلَيْهِ، وَأَعُوذُ بِكَ مِنْ شَرِّهَا وَشَرِّ مَا جَبَلْتَهَا عَلَيْهِ",
                "O Allah, I ask You for her good and the good upon which You created her, and I seek refuge in You from her evil and the evil upon which You created her.",
                1,
                [("abudawud", 2160)],
            ),
            (
                "أُعِيذُكُمَا بِكَلِمَاتِ اللَّهِ التَّامَّةِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ، وَمِنْ كُلِّ عَيْنٍ لَامَّةٍ",
                "I place you both under the protection of Allah's perfect words from every devil, every harmful creature, and every evil eye.",
                1,
                [("bukhari", 3371)],
            ),
        ],
    },
    {
        "id": 216,
        "titleEn": "Food, drink & guests",
        "titleAr": "أدعية الطعام والشراب والضيافة",
        "tradition": "SUNNAH",
        "items": [
            (
                "بِسْمِ اللَّهِ",
                "In the name of Allah.",
                1,
                [("abudawud", 3767)],
            ),
            (
                "بِسْمِ اللَّهِ أَوَّلَهُ وَآخِرَهُ",
                "In the name of Allah at its beginning and its end.",
                1,
                [("abudawud", 3767), ("tirmidhi", 1858)],
            ),
            (
                "اللَّهُمَّ بَارِكْ لَنَا فِيهِ، وَأَطْعِمْنَا خَيْرًا مِنْهُ",
                "O Allah, bless it for us and feed us with something better than it.",
                1,
                [("tirmidhi", 3455)],
            ),
            (
                "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِينَ",
                "Praise be to Allah, who has fed us, given us drink, and made us Muslims.",
                1,
                [("tirmidhi", 3457), ("abudawud", 3850)],
            ),
            (
                "اللَّهُمَّ أَطْعِمْ مَنْ أَطْعَمَنِي، وَاسْقِ مَنْ سَقَانِي",
                "O Allah, feed the one who has fed me, and give drink to the one who has given me drink.",
                1,
                [("muslim", 2055)],
            ),
            (
                "اللَّهُمَّ بَارِكْ لَهُمْ فِيمَا رَزَقْتَهُمْ، وَاغْفِرْ لَهُمْ وَارْحَمْهُمْ",
                "O Allah, bless them in what You have provided them, and forgive them and have mercy on them.",
                1,
                [("muslim", 2042)],
            ),
        ],
    },
    {
        "id": 217,
        "titleEn": "Travel",
        "titleAr": "أدعية السفر",
        "tradition": "SUNNAH",
        "items": [
            (
                "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ، وَإِنَّا إِلَى رَبِّنَا لَمُنقَلِبُونَ",
                "Glory be to the One who has subjected this to us, though we could not have subdued it ourselves; and indeed, to our Lord we will surely return.",
                1,
                [("quran", "43:13-14"), ("abudawud", 2602)],
            ),
            (
                "اللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَذَا الْبِرَّ وَالتَّقْوَى، وَمِنَ الْعَمَلِ مَا تَرْضَى، اللَّهُمَّ هَوِّنْ عَلَيْنَا سَفَرَنَا هَذَا وَاطْوِ عَنَّا بُعْدَهُ، اللَّهُمَّ أَنْتَ الصَّاحِبُ فِي السَّفَرِ، وَالْخَلِيفَةُ فِي الْأَهْلِ، اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ وَعْثَاءِ السَّفَرِ، وَكَآبَةِ الْمُنْقَلَبِ، وَسُوءِ الْمَنْظَرِ فِي الْأَهْلِ وَالْمَالِ",
                "O Allah, we ask You on this journey of ours for righteousness, piety, and deeds that please You. O Allah, make this journey easy for us and shorten its distance. O Allah, You are the Companion on the journey and the Guardian of the family. O Allah, I seek refuge in You from the hardship of travel, from a sorrowful return, and from seeing harm befall my family and wealth.",
                1,
                [("muslim", 1342)],
            ),
            (
                "آيِبُونَ، تَائِبُونَ، عَابِدُونَ، لِرَبِّنَا حَامِدُونَ",
                "Returning, repenting, worshipping, and praising our Lord.",
                1,
                [("muslim", 1342)],
            ),
        ],
    },
    {
        "id": 218,
        "titleEn": "Fear & anger",
        "titleAr": "أدعية الخوف والغضب",
        "tradition": "SUNNAH",
        "items": [
            (
                "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ",
                "I seek refuge in Allah from Satan, the accursed.",
                1,
                [("bukhari", 3282), ("muslim", 2610)],
            ),
            (
                "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ جَهْدِ الْبَلَاءِ، وَدَرَكِ الشَّقَاءِ، وَسُوءِ الْقَضَاءِ، وَشَمَاتَةِ الْأَعْدَاءِ",
                "O Allah, I seek refuge in You from overwhelming calamity, from being overtaken by misery, from an evil decree, and from the gloating of enemies.",
                1,
                [("bukhari", 6347), ("muslim", 2707)],
            ),
            (
                "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ غَضَبِهِ وَعِقَابِهِ، وَشَرِّ عِبَادِهِ، وَمِنْ هَمَزَاتِ الشَّيَاطِينِ وَأَنْ يَحْضُرُونِ",
                "I seek refuge in Allah's perfect words from His anger and His punishment, from the evil of His servants, and from the incitements of the devils and their presence.",
                1,
                [("abudawud", 3893), ("tirmidhi", 3528)],
            ),
            (
                "اللَّهُمَّ إِنَّا نَجْعَلُكَ فِي نُحُورِهِمْ، وَنَعُوذُ بِكَ مِنْ شُرُورِهِمْ",
                "O Allah, we place You before them, and we seek refuge in You from their evil.",
                1,
                [("abudawud", 1537)],
            ),
        ],
    },
    {
        "id": 219,
        "titleEn": "The heart & good character",
        "titleAr": "أدعية القلب وحسن الخلق",
        "tradition": "SUNNAH",
        "items": [
            (
                "اللَّهُمَّ اهْدِنِي لِأَحْسَنِ الْأَخْلَاقِ، فَإِنَّهُ لَا يَهْدِي لِأَحْسَنِهَا إِلَّا أَنْتَ، وَاصْرِفْ عَنِّي سَيِّئَهَا، فَإِنَّهُ لَا يَصْرِفُ عَنِّي سَيِّئَهَا إِلَّا أَنْتَ",
                "O Allah, guide me to the best of character, for none can guide to its best except You; and turn away from me its worst, for none can turn away its worst from me except You.",
                1,
                [("muslim", 771)],
            ),
            (
                "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ",
                "O Turner of hearts, make my heart firm upon Your religion.",
                1,
                [("tirmidhi", 3522)],
            ),
            (
                "اللَّهُمَّ مُصَرِّفَ الْقُلُوبِ صَرِّفْ قُلُوبَنَا عَلَى طَاعَتِكَ",
                "O Allah, Director of hearts, direct our hearts to Your obedience.",
                1,
                [("muslim", 2654)],
            ),
            (
                "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ شَرِّ سَمْعِي، وَمِنْ شَرِّ بَصَرِي، وَمِنْ شَرِّ لِسَانِي، وَمِنْ شَرِّ قَلْبِي، وَمِنْ شَرِّ مَنِيِّي",
                "O Allah, I seek refuge in You from the evil of my hearing, the evil of my sight, the evil of my tongue, the evil of my heart, and the evil of my desires.",
                1,
                [("abudawud", 1551), ("tirmidhi", 3544)],
            ),
            (
                "اللَّهُمَّ اجْعَلْ لِي فِي قَلْبِي نُورًا، وَفِي لِسَانِي نُورًا، وَاجْعَلْ لِي فِي سَمْعِي نُورًا، وَفِي بَصَرِي نُورًا، وَاجْعَلْ مِنْ خَلْفِي نُورًا، وَمِنْ أَمَامِي نُورًا، وَاجْعَلْ مِنْ فَوْقِي نُورًا، وَمِنْ تَحْتِي نُورًا، اللَّهُمَّ أَعْطِنِي نُورًا",
                "O Allah, place light in my heart, light on my tongue, light in my hearing, light in my sight, light behind me, light before me, light above me, and light below me. O Allah, grant me light.",
                1,
                [("bukhari", 6316)],
            ),
            (
                "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ مُنْكَرَاتِ الْأَخْلَاقِ وَالْأَعْمَالِ وَالْأَهْوَاءِ",
                "O Allah, I seek refuge in You from reprehensible character, deeds, and desires.",
                1,
                [("tirmidhi", 3591)],
            ),
        ],
    },
]


def build():
    categories = []
    next_item_id = 9001
    for chapter in CHAPTERS:
        items = []
        for arabic, translation, repeat, refs in chapter["items"]:
            source_en, source_ar = reference(refs)
            items.append(
                {
                    "id": next_item_id,
                    "arabic": arabic,
                    "transliteration": "",
                    "translation": translation,
                    "repeat": repeat,
                    "sourceEn": source_en,
                    "sourceAr": source_ar,
                }
            )
            next_item_id += 1
        categories.append(
            {
                "id": chapter["id"],
                "titleAr": chapter["titleAr"],
                "titleEn": chapter["titleEn"],
                "group": "DUA",
                "tradition": chapter["tradition"],
                "featured": False,
                "items": items,
            }
        )

    OUT_PATH.write_text(
        json.dumps({"categories": categories}, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )
    total = sum(len(c["items"]) for c in categories)
    quranic = sum(1 for c in categories if c["tradition"] == "QURAN")
    print(
        f"  -> Wrote {OUT_PATH.name}: {len(categories)} occasions, {total} du'as "
        f"({quranic} Qur'anic chapters), {OUT_PATH.stat().st_size // 1024} KB"
    )


if __name__ == "__main__":
    build()
