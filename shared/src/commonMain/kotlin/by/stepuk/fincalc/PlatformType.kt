package by.stepuk.fincalc

/** Тип целевой платформы — для адаптации элементов ввода и стиля графика. */
enum class PlatformType { ANDROID, IOS, DESKTOP, WEB }

/** Платформа выполнения (expect/actual). */
expect fun platformType(): PlatformType
