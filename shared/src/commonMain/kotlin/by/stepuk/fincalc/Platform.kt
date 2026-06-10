package by.stepuk.fincalc

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform