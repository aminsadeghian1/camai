package com.camai.android.ui.home

internal enum class GreetingPeriod {
    Morning,
    Afternoon,
    Evening,
}

internal fun greetingPeriod(hour: Int): GreetingPeriod = when (hour) {
    in 5..11 -> GreetingPeriod.Morning
    in 12..16 -> GreetingPeriod.Afternoon
    else -> GreetingPeriod.Evening
}
