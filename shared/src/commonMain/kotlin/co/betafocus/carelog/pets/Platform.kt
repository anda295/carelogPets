package co.betafocus.carelog.pets

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform