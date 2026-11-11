package smk.adzikro.yodavoli

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform