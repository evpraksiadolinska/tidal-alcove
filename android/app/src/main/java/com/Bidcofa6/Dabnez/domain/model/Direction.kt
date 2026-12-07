package com.Bidcofa6.Dabnez.domain.model

enum class Direction {
    NORTH, EAST, SOUTH, WEST;

    val vertical: Boolean
        get() = this == NORTH || this == SOUTH

    val deltaCol: Int
        get() = when (this) {
            EAST -> 1
            WEST -> -1
            else -> 0
        }

    val deltaRow: Int
        get() = when (this) {
            SOUTH -> 1
            NORTH -> -1
            else -> 0
        }

    fun opposite(): Direction = when (this) {
        NORTH -> SOUTH
        SOUTH -> NORTH
        EAST -> WEST
        WEST -> EAST
    }

    fun rotatedCw(quarters: Int): Direction {
        val all = entries
        val step = ((ordinal + quarters) % all.size + all.size) % all.size
        return all[step]
    }
}
