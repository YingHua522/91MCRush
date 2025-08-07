package cn.cyanbukkit.rush.data

import cn.cyanbukkit.rush.RushBed
import cn.cyanbukkit.rush.RushBed.toLocation
import cn.cyanbukkit.rush.cyanlib.ActionBarUtils
import cn.cyanbukkit.rush.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import cn.cyanbukkit.rush.feat.GameLobbyListener.quitItem
import cn.cyanbukkit.rush.room.IGameRoom
import cn.cyanbukkit.rush.room.RoomConfig
import cn.cyanbukkit.rush.room.RoomStatusData
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitRunnable
import org.bukkit.scheduler.BukkitTask

/**
 * 正在玩与匹配中的队列
 */
val gameList = mutableMapOf<GameSortType, MutableList<IGameRoom>>()


/**
 * 总玩家游戏状态
 */
val playerStatus = mutableMapOf<Player, PlayerStatusData>()

/**
 * 另一个匹配 1=1 然后再开
 * 
 */

data class WaitInfo(
    val task : BukkitTask,
    val selectType : GameSortType
)

val wait = mutableMapOf<Player, WaitInfo>()

/**
 * 匹配机制
 */
fun matchToRoom(player: Player, type: GameSortType) {
    with(player) {
        inventory.setItem(0, quitItem)
        playSound(location, Sound.LEVEL_UP, 1.0f, 2.0f)
        closeInventory()
        wait[this] = WaitInfo(
            object : BukkitRunnable() {
                override fun run() {
                    ActionBarUtils.sendActionBar(this@with, "§a单挑模式队列§e${wait.count { it.value.selectType == type }}§a人")
                    
                    // 单人匹配逻辑：检查是否有单人房间
                    gameList[type]?.firstOrNull { 
                        it.status == RoomStatusData.WAITING && 
                        it.getTeam.size == 1
                    }?.let { room ->
                        Bukkit.getScheduler().runTask(cyanPlugin) {
                            room.join(player)
                            cleanupPlayer(player)
                            this.cancel()
                        }
                    }
                }
            }.runTaskTimerAsynchronously(cyanPlugin, 0, 20),
            type
        )
    }

    // 原有双人匹配逻辑
    wait.filter { it.value.selectType == type }
        .takeIf { it.size >= 2 }
        ?.let { l ->
            gameList[type]?.let { rooms ->
                rooms.firstOrNull { 
                    it.status == RoomStatusData.WAITING && 
                    it.getTeam.isEmpty()
                }?.processMatch(l)
            } ?: run {
                player.sendMessage("§c没空着的地图了")
                cleanupPlayer(player)
            }
        }
}

private fun IGameRoom.processMatch(players: Map<Player, WaitInfo>) {
    players.keys.take(2).forEach { player ->
        join(player)
        players[player]?.let { waitInfo ->
            waitInfo.task.cancel()
            wait.remove(player)
        }
    }
}

private fun cleanupPlayer(player: Player ) {
    wait[player]?.let {
        it.task.cancel()
        wait.remove(player)
//        player.inventory.setItem(0, stick)
    }
}


/**
 * 加载
 */
enum class GameTeam(val color: String) {
    NO_TEAM("§7没分配"),
    RED("§c红队"),
    BLUE("§9蓝队"),
    SPECTATOR("§7观察者");


}


val allFace = listOf(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST)

/**
 * 加载地图
 */
fun loadMaps() {
    RushBed.arena.getConfigurationSection("rooms")?.getKeys(false)?.forEach { typeName ->
        val type = GameSortType.valueOf(typeName)
        /*val configList =*/ RushBed.arena.getMapList("rooms.$typeName").map { map ->
            //红色
            val redBedLocations = mutableListOf<Block>()
            val redBedHead = (map["bedRed"] as? String)?.toLocation()!!.block
            allFace.forEach { it ->
                val face = redBedHead.getRelative(it)
                Bukkit.getConsoleSender().sendMessage("这个是${face.type}方块在${it}")
                if (face.type == Material.BED_BLOCK) {
                    redBedLocations.add(face)
                }
            }
            redBedLocations.add(redBedHead)
            // 蓝色
            val blueBedLocations = mutableListOf<Block>()
            val blueBedHead = (map["bedBlue"] as? String)?.toLocation()!!.block
            allFace.forEach { it ->
                val face = blueBedHead.getRelative(it)
                Bukkit.getConsoleSender().sendMessage("这个是${face.type}方块在${it}")
                if (face.type == Material.BED_BLOCK) {
                    blueBedLocations.add(face)
                }
            }
            blueBedLocations.add(blueBedHead)
            val room = RoomConfig(
                (map["pos1"] as String).toLocation(),
                (map["pos2"] as String).toLocation(),
                (map["middle"] as String).toLocation(),
                (map["spawnRed"] as String).toLocation(),
                mutableMapOf(
                    GameTeam.BLUE to blueBedLocations.toMutableList(),
                    GameTeam.RED to redBedLocations.toMutableList()
                ),
                (map["spawnBlue"] as String).toLocation(),
                (map["spectator"] as String).toLocation(),
                type,
                map["maxPlayer"] as Int
            )
            val li = gameList[type] ?: mutableListOf()
            li.add(
                IGameRoom(
                    room = room,
                    type = type,
                )
            )
            gameList[type] = li
        }
    }
}


enum class PlayerStatusData {

    QUEUE,

    PLAYING,

    IDLE
}

