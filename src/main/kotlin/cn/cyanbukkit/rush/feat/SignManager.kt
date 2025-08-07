package cn.cyanbukkit.rush.feat

import cn.cyanbukkit.rush.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import cn.cyanbukkit.rush.data.GameSortType
import cn.cyanbukkit.rush.data.gameList
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.block.Sign
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.SignChangeEvent
import org.bukkit.metadata.FixedMetadataValue
import org.bukkit.scheduler.BukkitRunnable

/**
 * 告示牌进房系统
 */

object SignManager : Listener {

    @EventHandler
    fun onSign(e: SignChangeEvent) {
        val si = e.lines[0]
        if (si.contains("[Rush]")) { // 格式: 1.[Rush]类型 2.列表值
            // 辨别模式
            val sortType = si.replace("[Rush]", "").trim()
            val id = e.lines[1]
            MySQLManager.saveLocation(id, sortType,
                e.block.world.name,
                e.block.x,
                e.block.y,
                e.block.z)
            e.player.sendMessage("§a保存成功")
        }
    }


    fun init() {
        cyanPlugin.server.pluginManager.registerEvents(this, cyanPlugin)
        MySQLManager.getAllLocations().forEach {
            object : BukkitRunnable() {
                override fun run() {
                    updateNumb(it)
                }
            }.runTaskTimer(cyanPlugin, 0, 20)
        }
    }

    fun updateNumb(config : Map<String, Any>) {
        val id = config["id"].toString().toInt()
        val world = Bukkit.getWorld(config["world"] as String)
        val x = config["x"] as Int
        val y = config["y"] as Int
        val z = config["z"] as Int
        val type = config["type"] as String
        val map = gameList[GameSortType.valueOf(type)]?.get(id)!!
        val b = world.getBlockAt(x,y,z)
        if (b.type != Material.WALL_SIGN) {
            Bukkit.broadcastMessage("§c当前告示牌缺失无法同步数据 位置在§5${x} $y $z §c请在此位置放置墙上告示牌~")
            return
        }
        val sign = b.state as Sign
        sign.setLine(0, "§2[Rush] §7- §a${GameSortType.valueOf(type).shortName}")
        sign.setLine(1, "§0${id}")
        sign.setLine(2, "§0${map.getTeam.size}/${map.room.maxPlayer}")
        sign.setLine(3, "§a右键进入")
        sign.update()
        sign.setMetadata("room", FixedMetadataValue(cyanPlugin, map))
    }




}