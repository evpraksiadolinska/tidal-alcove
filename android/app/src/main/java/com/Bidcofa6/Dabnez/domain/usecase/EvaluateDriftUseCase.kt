package com.Bidcofa6.Dabnez.domain.usecase

class EvaluateDriftUseCase {
    operator fun invoke(won: Boolean, releases: Int, par: Int): Int = when {
        !won -> 0
        releases <= par -> 3
        releases == par + 1 -> 2
        else -> 1
    }
}
