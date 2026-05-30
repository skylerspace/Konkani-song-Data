package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SongRepository(
    private val songDao: SongDao,
    private val settingDao: SettingDao
) {
    val allSongs: Flow<List<Song>> = songDao.getAllSongs()

    fun getSettingFlow(key: String): Flow<AppSetting?> = settingDao.getSettingFlow(key)

    suspend fun getSetting(key: String): String? {
        return settingDao.getSetting(key)?.value
    }

    suspend fun saveSetting(key: String, value: String) {
        settingDao.insertSetting(AppSetting(key, value))
    }

    suspend fun insertSong(song: Song): Long = songDao.insertSong(song)

    suspend fun updateSong(song: Song) = songDao.updateSong(song)

    suspend fun deleteSong(song: Song) = songDao.deleteSong(song)

    suspend fun setFavorite(id: Int, isFavorite: Boolean) = songDao.setFavorite(id, isFavorite)

    suspend fun ensurePrepopulated() {
        try {
            val currentSongs = songDao.getAllSongs().first()
            if (currentSongs.isEmpty()) {
                val prepopulatedSongs = listOf(
                    Song(
                        title = "ಭಾಗ್ಯದ ಲಕ್ಷ್ಮಿ ಬಾರಮ್ಮ",
                        englishTitle = "Bhagyada Lakshmi Baramma",
                        category = "ಭಕ್ತಿ ಗೀತೆ (Devotional)",
                        lyrics = "ಭಾಗ್ಯದ ಲಕ್ಷ್ಮಿ ಬಾರಮ್ಮ ನಮ್ಮಮ್ಮ ನೀ ಸೌಭಾಗ್ಯದ ಲಕ್ಷ್ಮಿ ಬಾರಮ್ಮ\n\nಹೆಜ್ಜೆಯ ಮೇಲೆ ಹೆಜ್ಜೆಯನ್ನಿಡುತ\nಗೆಜ್ಜೆಯ ಕಾಲಿನ ಧ್ವನಿಯನು ಮಾಡುತ\nಸಜ್ಜನ ಸಾಧು ಪೂಜೆಯ ವೇಳೆಗೆ\nಮಜ್ಜಿಗೆಯೊಳಗಿನ ಬೆಣ್ಣೆಯಂತೆ\n\nಕನಕವೃಷ್ಟಿಯ ಕರೆಯುತ ಬಾರೆ\nಮನಕಾಮನೆಯ ಸಿದ್ಧಿಯ ನೀರೆ\nದೀನಶರಣ್ಯೆ ಧರ್ಮಶರಣ್ಯೆ\nಜ್ಞಾನಪ್ರಕಾಶಿನಿ ಆನಂದಮಯಿ\n\nಭಾಗ್ಯದ ಲಕ್ಷ್ಮಿ ಬಾರಮ್ಮ...",
                        lyricsEnglish = "Bhagyada Lakshmi baramma nammamma nee saubhagyada Lakshmi baramma\n\nHejjeya mele hejjeyanniduta\nGejjeya kaalina dhvaniya maadhuta\nSajjana saadhu poojeya velega\nMajjigeyolagina benneyante\n\nKanaka vrashtiya kareyuta baare\nManakamaniya siddhiya neere\nDeenasharanye dharmasharanye\nJnana prakashini anandamaaye\n\nBhagyada lakshmee baramma...",
                        firstLetter = "ಭ"
                    ),
                    Song(
                        title = "ಕಾಯೋ ಶ್ರೀ ಗೌರಿ",
                        englishTitle = "Kayo Sri Gauri",
                        category = "ಮೈಸೂರು ರಾಜ್ಯ ಗೀತೆ (State Anthem)",
                        lyrics = "ಕಾಯೋ ಶ್ರೀ ಗೌರಿ ಕರುಣಾಸಹೋದರಿ\nಕಾದಂಬರಿ ಬಾಗೇ ಹರಭಗಿನಿ ಸೋದರಿ\n\nಶಂಕರ ಜಾಮಿನಿ ಕುಂಕುಮ ಧಾರಿಣಿ\nಕಲ್ಯಾಣಿ ರಂಜಿನಿ ಕಾವ್ಯ ವಿಲಾಸಿನಿ\n\nವರಮಣಿ ಕುಂಡಲ ಮಂಡಿತ ಗಂಡೆ\nಸುರಕುಲ ಪೂಜಿತ ಕೋಮಲ ದಂಡೆ\n\nಕಾಯೋ ಶ್ರೀ ಗೌರಿ...",
                        lyricsEnglish = "Kaayo shri Gauri karuna sahothari\nKaathambari baage hara bhagini sothari\n\nShankara jaamini kunkuma dhaarini\nKalyaani ranjini kaavya vilaasini\n\nVaramani kundala manditha gande\nSurakula poojitha koomala dande\n\nKaayo shri Gauri...",
                        firstLetter = "ಕ"
                    ),
                    Song(
                        title = "ಹಚ್ಚೇವು ಕನ್ನಡದ ದೀಪ",
                        englishTitle = "Hachevu Kannadada Deepa",
                        category = "ಭಾವಗೀತೆಗಳು (Light Music)",
                        lyrics = "ಹಚ್ಚೇವು ಕನ್ನಡದ ದೀಪ!\nಕರುನಾಡ ದೀಪ, sirinudiga deepa,\nಒಲವಿನ ಹಣತೆಯ ಹಚ್ಚೇವು ಜೀಪ!\n\nಬಾಡದ ಹೂವಿನ ಮುಡಿಯಲಿ ದೀಪ,\nನಾಡಿನ ಗುಡಿಯಲಿ ನೆಟ್ಟ ನಂದಾದೀಪ,\nನಿತ್ಯೋತ್ಸವದ ನಮ್ಮ ತಾಯಿಯ ದೀಪ!\n\nಹಚ್ಚೇವು ಕನ್ನಡದ ದೀಪ...",
                        lyricsEnglish = "Hachevu Kannadada Deepa!\nKarunaada deepa, sirinudiga deepa,\nOlavina hanateya hachevu deepa!\n\nBaadada hoovina mudiyali deepa,\nNaadina gudiyali netta nandaadeepa,\nNityotsavada namma taayiya deepa!\n\nHachevu Kannadada Deepa...",
                        firstLetter = "ಹ"
                    ),
                    Song(
                        title = "ಜಯ ಭಾರತ ಜನನಿಯ ತನುಜಾತೆ",
                        englishTitle = "Jaya Bharata Jananiya Tanujate",
                        category = "ಕರ್ನಾಟಕ ನಾಡಗೀತೆ (State Song)",
                        lyrics = "ಜಯ ಭಾರತ ಜನನಿಯ ತನುಜಾತೆ,\nಜಯ ಹೇ ಕರ್ನಾಟಕ ಮಾತೆ!\n\nಜಯ ಸುಂದರ ನದಿ ವನಗಳ ನಾಡೇ,\nಜಯ ಹೇ ರಸಋಷಿಗಳ ಬೀಡೇ!\n\nಸರ್ವಜನಾಂಗದ ಶಾಂತ್ಯುದ್ಯಾನ,\nರಸಿಕರ ಕಂಗಳ ಸೆಳೆಯುವ ತಾಣ,\nಹಿಂದೂ ಬೌದ್ಧ ಸಿಖ್ ಜೈನ,\nಪಾರಸಿಕ ಮುಸಲ್ಮಾನ ಕ್ರಿಸ್ತರ ಗಾನ!\n\nಜಯ ಭಾರತ ಜನನಿಯ ತನುಜಾತೆ...",
                        lyricsEnglish = "Jaya Bharata Jananiya Tanujate,\nJaya he Karnataka mate!\n\nJaya sundara nadi vanagala nade,\nJaya he rasarishigala bide!\n\nSarvajanangada shantyudyana,\nRasikara kangala seleyuva tana,\nHindu Bauddha Sikh Jaina,\nParasika Musalmana Christara gana!\n\nJaya Bharata Jananiya Tanujate...",
                        firstLetter = "ಜ"
                    ),
                    Song(
                        title = "ಬಾರಿಸು ಕನ್ನಡ ಡಿಂಡಿಮವ",
                        englishTitle = "Barisu Kannada Dindimava",
                        category = "ಭಾವಗೀತೆಗಳು (Light Music)",
                        lyrics = "ಬಾರಿಸು ಕನ್ನಡ ಡಿಂಡಿಮವ\nಓ ಕರ್ನಾಟಕ ಹೃದಯ ಶಿವ!\n\nಸತ್ತಂತಿಹರನು ಬಡಿದೆಚ್ಚರಿಸು,\nಕಚ್ಚಾಡುವರನು ಕೂಡಿಸಿ ಒಲಿಸು,\nಹೊಟ್ಟೆಯ ಕಿಚ್ಚಿಗೆ ಕಣ್ಣೀರ ಸುರಿಸು!\n\nಒಂದೇ ತಾಯಿ ಮಕ್ಕಳಂತೆ\nಒಂದೇ ಜೇನ ಹಕ್ಕಿಗಳಂತೆ\nಒಂದೇ ಗೂಡಿನ ಹಕ್ಕಿಗಳಂತೆ!\n\nಬಾರಿಸು ಕನ್ನಡ ಡಿಂಡಿಮವ...",
                        lyricsEnglish = "Barisu Kannada Dindimava\nO Karnataka hridaya Shiva!\n\nSattantiharanu badidecharisu,\nKachaduvaranu kudisi olisu,\nHotteya kichige kannera surisu!\n\nOndhe taayi makkalante\nOndhe jena hakkigalante\nOndhe gudina hakkigalante!\n\nBarisu Kannada dindimava...",
                        firstLetter = "ಬ"
                    ),
                    Song(
                        title = "ಎಲ್ಲಾದ್ರೂ ಇರು ಎಂತಾದ್ರೂ ಇರು",
                        englishTitle = "Elladru Iru Entadru Iru",
                        category = "ಪ್ರೇಮ / ದೇಶಭಕ್ತಿ ಗೀತೆ (Patriotic)",
                        lyrics = "ಎಲ್ಲಾದ್ರೂ ಇರು ಎಂತಾದ್ರೂ ಇರು\nಗಾತಾಳ್ಗೆಯಾಗಿರು ನೀ ಕನ್ನಡದಾ\nಕನ್ನಡವೇ ಸತ್ಯ ಕನ್ನಡವೇ ನಿತ್ಯ\n\nಕನ್ನಡ ಕೋಗಿಲೆ ಹಾಡುವ ತನಕ\nಕನ್ನಡ ನವಿಲುಗಳು ಆಡುವ ತನಕ\nಕನ್ನಡ ಕುವರರು ನಗುವಿನ ತನಕ\nಕಲ್ಲಾಗಲಿ ಕನ್ನಡದ ದೇವಸ್ಥಾನ!\n\nಎಲ್ಲಾದ್ರೂ ಇರು ಎಂತಾದ್ರೂ ಇರು...",
                        lyricsEnglish = "Elladru Iru Entadru Iru\nGathalgeyaagirgu nee Kannadadaa\nKannadave sathya Kannadave nithya\n\nKannada kogile haduva tanaka\nKannada navilugalu aduva tanaka\nKannada kuvararu naguvina tanaka\nKallagali Kannadada devasthana!\n\nElladru Iru Entadru Iru...",
                        firstLetter = "ಎ"
                    )
                )
                for (song in prepopulatedSongs) {
                    songDao.insertSong(song)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
