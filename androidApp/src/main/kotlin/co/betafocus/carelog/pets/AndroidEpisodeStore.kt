package co.betafocus.carelog.pets

import android.content.Context

class AndroidEpisodeStore(context: Context) : EpisodeStore {
    private val preferences = context.getSharedPreferences("carelog_pets", Context.MODE_PRIVATE)

    override fun loadEpisodes(): List<Episode> =
        decodeEpisodes(preferences.getString(KEY_EPISODES, null).orEmpty())

    override fun saveEpisodes(episodes: List<Episode>) {
        preferences
            .edit()
            .putString(KEY_EPISODES, encodeEpisodes(episodes))
            .apply()
    }
}

private const val KEY_EPISODES = "episodes"
