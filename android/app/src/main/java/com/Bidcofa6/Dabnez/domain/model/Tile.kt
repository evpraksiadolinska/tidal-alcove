package com.Bidcofa6.Dabnez.domain.model

enum class Depth { SURFACE, DEEP }

enum class TileType { STRAIGHT, ELBOW, SHAFT_DOWN, SHAFT_UP, INTAKE, OUTLET, ICE_BLOCK }

data class Tile(
    val cell: Int,
    val col: Int,
    val row: Int,
    val type: TileType,
    val turns: Int = 0,
    val frozen: Boolean = false,
    val port: Direction = Direction.EAST
) {
    val rotation: Int
        get() = ((turns % 4) + 4) % 4

    val rotatable: Boolean
        get() = (type == TileType.STRAIGHT || type == TileType.ELBOW) && !frozen

    val locked: Boolean
        get() = type != TileType.STRAIGHT && type != TileType.ELBOW

    val shaft: Boolean
        get() = type == TileType.SHAFT_DOWN || type == TileType.SHAFT_UP

    fun ports(): Set<Direction> = when (type) {
        TileType.STRAIGHT -> setOf(
            Direction.NORTH.rotatedCw(rotation),
            Direction.SOUTH.rotatedCw(rotation)
        )
        TileType.ELBOW -> setOf(
            Direction.NORTH.rotatedCw(rotation),
            Direction.EAST.rotatedCw(rotation)
        )
        TileType.INTAKE, TileType.OUTLET -> setOf(port)
        TileType.SHAFT_DOWN, TileType.SHAFT_UP -> setOf(
            Direction.NORTH,
            Direction.EAST,
            Direction.SOUTH,
            Direction.WEST
        )
        TileType.ICE_BLOCK -> emptySet()
    }
}

object TileMath {
    fun straightTurns(a: Direction): Int = if (a.vertical) 0 else 1

    fun elbowTurns(a: Direction, b: Direction): Int {
        val wanted = setOf(a, b)
        for (quarter in 0..3) {
            val candidate = setOf(
                Direction.NORTH.rotatedCw(quarter),
                Direction.EAST.rotatedCw(quarter)
            )
            if (candidate == wanted) return quarter
        }
        return 0
    }

    fun turnsFor(type: TileType, incoming: Direction, outgoing: Direction): Int = when (type) {
        TileType.STRAIGHT -> straightTurns(outgoing)
        TileType.ELBOW -> elbowTurns(incoming, outgoing)
        else -> 0
    }
}
