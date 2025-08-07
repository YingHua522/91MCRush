package cn.cyanbukkit.rush.data

import org.bukkit.Location
import org.bukkit.block.Block

/**
 *
 */
class NumberPair(a: Double, b: Double) {
    val min = minOf(a, b)
    val max = maxOf(a, b)
    operator fun contains(n: Double): Boolean {
        return n in (min-1) .. max
    }


    val len = max - (min - 1) + 1.0
}

data class Region(val pos1: Location, val pos2: Location, val world: org.bukkit.World) {
    val x = NumberPair(pos1.x, pos2.x)
    val y = NumberPair(pos1.y, pos2.y)
    val z = NumberPair(pos1.z, pos2.z)
    fun contains(location: Location): Boolean = location.world == world && location.x in x && location.y >= y.min && location.z in z
    fun contain(b: Block): Boolean = b.world == world && b.x.toDouble() in x && b.y.toDouble() in y && b.z.toDouble() in z
    val maxY = world.maxHeight
}