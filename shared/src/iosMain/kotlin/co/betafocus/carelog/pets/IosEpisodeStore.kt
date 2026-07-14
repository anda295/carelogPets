package co.betafocus.carelog.pets

import platform.Foundation.NSUserDefaults

class IosEpisodeStore : EpisodeStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun loadEpisodes(): List<Episode> =
        decodeEpisodes(defaults.stringForKey(KEY_EPISODES).orEmpty())

    override fun saveEpisodes(episodes: List<Episode>) {
        defaults.setObject(encodeEpisodes(episodes), forKey = KEY_EPISODES)
    }
}

private const val KEY_EPISODES = "episodes"
