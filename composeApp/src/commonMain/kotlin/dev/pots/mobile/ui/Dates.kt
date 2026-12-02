package dev.pots.mobile.ui

import kotlinx.datetime.LocalDate

private val MonthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

/** A date the way it is written in the UK, for example "3 Dec 2026". */
fun LocalDate.display(): String = "$day ${MonthNames[month.ordinal]} $year"
