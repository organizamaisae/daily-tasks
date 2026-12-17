package com.example.dailytasks

import java.util.Calendar

/** Constantes e rotulos dos dias da semana. */
object Days {

    const val MONDAY = "MONDAY"
    const val TUESDAY = "TUESDAY"
    const val WEDNESDAY = "WEDNESDAY"
    const val THURSDAY = "THURSDAY"
    const val FRIDAY = "FRIDAY"
    const val SATURDAY = "SATURDAY"
    const val SUNDAY = "SUNDAY"

    val ALL: List<String> = listOf(
        MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
    )

    fun shortLabel(day: String): String = when (day) {
        MONDAY -> "Seg"
        TUESDAY -> "Ter"
        WEDNESDAY -> "Qua"
        THURSDAY -> "Qui"
        FRIDAY -> "Sex"
        SATURDAY -> "Sab"
        SUNDAY -> "Dom"
        else -> day
    }

    fun fullLabel(day: String): String = when (day) {
        MONDAY -> "Segunda-feira"
        TUESDAY -> "Terca-feira"
        WEDNESDAY -> "Quarta-feira"
        THURSDAY -> "Quinta-feira"
        FRIDAY -> "Sexta-feira"
        SATURDAY -> "Sabado"
        SUNDAY -> "Domingo"
        else -> day
    }

    /** Dia da semana atual do aparelho. */
    fun today(): String = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> MONDAY
        Calendar.TUESDAY -> TUESDAY
        Calendar.WEDNESDAY -> WEDNESDAY
        Calendar.THURSDAY -> THURSDAY
        Calendar.FRIDAY -> FRIDAY
        Calendar.SATURDAY -> SATURDAY
        else -> SUNDAY
    }
}