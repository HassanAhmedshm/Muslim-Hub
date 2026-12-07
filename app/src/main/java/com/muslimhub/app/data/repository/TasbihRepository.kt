package com.muslimhub.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.muslimhub.app.data.model.TasbihPreset
import com.muslimhub.app.data.model.TasbihStoredState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

private val Context.tasbihDataStore: DataStore<Preferences> by preferencesDataStore(name = "muslim_hub_tasbih")

class TasbihRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    val builtInPresets: List<TasbihPreset> = listOf(
        TasbihPreset(
            id = "subhanallah",
            arabic = "سُبْحَانَ اللَّهِ",
            transliteration = "SubhanAllah",
            translationEn = "Glory be to Allah",
            target = 33
        ),
        TasbihPreset(
            id = "alhamdulillah",
            arabic = "الْحَمْدُ لِلَّهِ",
            transliteration = "Alhamdulillah",
            translationEn = "All praise is due to Allah",
            target = 33
        ),
        TasbihPreset(
            id = "allahuakbar",
            arabic = "اللَّهُ أَكْبَرُ",
            transliteration = "Allahu Akbar",
            translationEn = "Allah is the Greatest",
            target = 33
        ),
        TasbihPreset(
            id = "lailahaillallah",
            arabic = "لَا إِلَهَ إِلَّا اللَّهُ",
            transliteration = "La ilaha illallah",
            translationEn = "There is no god worthy of worship except Allah",
            target = 100
        ),
        TasbihPreset(
            id = "astaghfirullah",
            arabic = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ",
            transliteration = "Astaghfirullah al-Azim",
            translationEn = "I seek forgiveness from Allah the Almighty",
            target = 100
        ),
        TasbihPreset(
            id = "salawat",
            arabic = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ",
            transliteration = "Allahumma salli 'ala Muhammad",
            translationEn = "O Allah, send blessings upon Muhammad",
            target = 100
        ),
        TasbihPreset(
            id = "subhanallah_wabihamdihi",
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            transliteration = "SubhanAllahi wa bihamdihi",
            translationEn = "Glory be to Allah and praise Him",
            target = 100
        ),
        TasbihPreset(
            id = "hawqalah",
            arabic = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            transliteration = "La hawla wa la quwwata illa billah",
            translationEn = "There is no might nor power except with Allah",
            target = 100
        ),
        TasbihPreset(
            id = "free",
            arabic = "ذِكْرٌ عَامٌّ",
            transliteration = "Free Dhikr",
            translationEn = "Open counter with no fixed target",
            target = 0
        )
    )

    val randomGoodDhikrPool: List<TasbihPreset> = listOf(
        TasbihPreset("rd_1", "سُبْحَانَ اللَّهِ", "SubhanAllah", "Glory be to Allah", 0),
        TasbihPreset("rd_2", "الْحَمْدُ لِلَّهِ", "Alhamdulillah", "All praise is due to Allah", 0),
        TasbihPreset("rd_3", "اللَّهُ أَكْبَرُ", "Allahu Akbar", "Allah is the Greatest", 0),
        TasbihPreset("rd_4", "لَا إِلَهَ إِلَّا اللَّهُ", "La ilaha illallah", "None has the right to be worshipped but Allah", 0),
        TasbihPreset("rd_5", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", "SubhanAllahi wa bihamdihi", "Glory be to Allah and praise Him", 0),
        TasbihPreset("rd_6", "سُبْحَانَ اللَّهِ الْعَظِيمِ", "SubhanAllahil-Azim", "Glory be to Allah the Almighty", 0),
        TasbihPreset("rd_7", "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ", "Astaghfirullah al-Azim", "I seek forgiveness from Allah the Almighty", 0),
        TasbihPreset("rd_8", "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ", "Astaghfirullaha wa atubu ilayh", "I seek Allah's forgiveness and repent to Him", 0),
        TasbihPreset("rd_9", "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ", "Allahumma salli wa sallim 'ala Muhammad", "O Allah, send peace and blessings upon Muhammad", 0),
        TasbihPreset("rd_10", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "La hawla wa la quwwata illa billah", "There is no might nor power except with Allah", 0),
        TasbihPreset("rd_11", "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ", "Hasbunallahu wa ni'mal-Wakil", "Allah is Sufficient for us, the Best Disposer of affairs", 0),
        TasbihPreset("rd_12", "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ", "Ya Hayyu Ya Qayyum bi-rahmatika astaghith", "O Ever-Living, O Sustainer, in Your mercy I seek relief", 0),
        TasbihPreset("rd_13", "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ", "La ilaha illa Anta Subhanaka inni kuntu minaz-zalimin", "None is worthy of worship but You; Glory to You, I was among the wrongdoers", 0),
        TasbihPreset("rd_14", "رَبِّ اغْفِرْ لِي وَتُبْ عَلَيَّ", "Rabbighfir li wa tub 'alayya", "My Lord, forgive me and accept my repentance", 0),
        TasbihPreset("rd_15", "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي", "Allahumma innaka 'Afuwwun tuhibbul-'afwa fa'fu 'anni", "O Allah, You are Forgiving and love forgiveness, so forgive me", 0),
        TasbihPreset("rd_16", "الْحَمْدُ لِلَّهِ عَلَى كُلِّ حَالٍ", "Alhamdulillahi 'ala kulli hal", "All praise is due to Allah in every condition", 0),
        TasbihPreset("rd_17", "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ", "Allahumma a'inni 'ala dhikrika wa shukrika", "O Allah, help me remember You and thank You", 0),
        TasbihPreset("rd_18", "سُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ وَلَا إِلَهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ", "SubhanAllahi wal-hamdu lillahi wa la ilaha illallahu wallahu Akbar", "Glory to Allah, praise to Allah, none is worthy of worship but Allah, Allah is Greatest", 0),
        TasbihPreset("rd_19", "رَضِيتُ بِاللَّهِ رَبًّا وَبِالْإِسْلَامِ دِينًا", "Raditu billahi Rabban wa bil-Islami dina", "I am pleased with Allah as Lord and Islam as religion", 0),
        TasbihPreset("rd_20", "اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ", "Allahumma barik 'ala Muhammad", "O Allah, bless Muhammad", 0),
        TasbihPreset("rd_21", "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ", "Subhanakallahumma wa bihamdika", "Glory to You, O Allah, and praise be to You", 0),
        TasbihPreset("rd_22", "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ", "Ya Muqallibal-qulub thabbit qalbi 'ala dinik", "O Turner of hearts, keep my heart firm upon Your religion", 0),
        TasbihPreset("rd_23", "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً", "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanah", "Our Lord, grant us good in this world and good in the Hereafter", 0),
        TasbihPreset("rd_24", "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَافِيَةَ", "Allahumma inni as'aluka al-'afiyah", "O Allah, I ask You for well-being and safety", 0)
    )

    val stateFlow: Flow<TasbihStoredState> = context.tasbihDataStore.data.map { prefs ->
        val raw = prefs[KEY_TASBIH_STATE]
        val parsed = raw?.let {
            runCatching { json.decodeFromString<TasbihStoredState>(it) }.getOrNull()
        } ?: TasbihStoredState()
        val today = LocalDate.now().toString()
        if (parsed.todayDate != today) {
            parsed.copy(todayDate = today, todayTotal = 0)
        } else {
            parsed
        }
    }

    suspend fun updateState(transform: (TasbihStoredState) -> TasbihStoredState) {
        val today = LocalDate.now().toString()
        context.tasbihDataStore.edit { prefs ->
            val current = prefs[KEY_TASBIH_STATE]?.let {
                runCatching { json.decodeFromString<TasbihStoredState>(it) }.getOrNull()
            } ?: TasbihStoredState()
            val normalized = if (current.todayDate != today) {
                current.copy(todayDate = today, todayTotal = 0)
            } else {
                current
            }
            val updated = transform(normalized).copy(todayDate = today)
            prefs[KEY_TASBIH_STATE] = json.encodeToString(updated)
        }
    }

    companion object {
        private val KEY_TASBIH_STATE = stringPreferencesKey("tasbih_state_json")
    }
}
