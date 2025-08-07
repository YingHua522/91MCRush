package cn.cyanbukkit.rush.room

import cn.cyanbukkit.rush.data.GameSortType
import cn.cyanbukkit.rush.data.GameTeam
import org.bukkit.Location
import org.bukkit.block.Block

data class RoomConfig(
    val pos1 : Location,
    val pos2 : Location,
    val middle : Location,
    val spawnRed : Location,
    val bedBlock: MutableMap<GameTeam, MutableList<Block>> ,
    val spawnBlue : Location,
    val spectator : Location,
    val type : GameSortType,
    val maxPlayer : Int
                     )