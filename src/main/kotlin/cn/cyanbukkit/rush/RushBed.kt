package cn.cyanbukkit.rush

import cn.cyanbukkit.rush.command.DoMCerLoveLetter
import cn.cyanbukkit.rush.command.Kits
import cn.cyanbukkit.rush.command.PointedCommand
import cn.cyanbukkit.rush.command.Setting
import cn.cyanbukkit.rush.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import cn.cyanbukkit.rush.cyanlib.scoreboard.BoardManager
import cn.cyanbukkit.rush.data.gameList
import cn.cyanbukkit.rush.data.loadMaps
import cn.cyanbukkit.rush.feat.GameLobbyListener
import cn.cyanbukkit.rush.feat.MySQLManager
import cn.cyanbukkit.rush.feat.SignManager
import cn.cyanbukkit.rush.view.ScoreboardShow
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.configuration.file.YamlConfiguration
import java.io.File

object RushBed {

    val arenaFile = File(cyanPlugin.dataFolder, "arena.yml")
    lateinit var arena : YamlConfiguration

    val lobbyLocation : Location = cyanPlugin.config.getString("LobbyLocation")?.toLocation()
        ?: Bukkit.getWorlds()[0].spawnLocation

    fun onEnable() {
        val loadTime = System.currentTimeMillis()
        cyanPlugin.server.consoleSender.sendMessage("§a§lRushBed §c§l♥ -->§f§l♥DoMCer §7- §a插件加载中...")
        cyanPlugin.saveDefaultConfig()
        MySQLManager.createTableIfNotExists()
        BoardManager(cyanPlugin, ScoreboardShow)
        if (!arenaFile.exists()) {
            arenaFile.createNewFile()
        }
        arena = YamlConfiguration.loadConfiguration(arenaFile)
        DoMCerLoveLetter.register()
        Setting.register()
        PointedCommand.register()
        registerListener()
        loadMaps()
        SignManager.init()
        Kits.register()
        Bukkit.getWorlds().forEach { world ->
            world.setGameRuleValue("doMobSpawning", "false")
            world.setGameRuleValue("doMobLoot", "false")
            world.setGameRuleValue("doDaylightCycle", "false")
            world.time = 6000
        }
        cyanPlugin.server.consoleSender.sendMessage("§a§lRushBed §7- §a插件加载${System.currentTimeMillis() - loadTime}ms...")
    }




    /**
     * 注册监听
     */
    private fun registerListener() {
        cyanPlugin.server.pluginManager.registerEvents(GameLobbyListener, cyanPlugin)
    }

    fun String.toLocation() : Location {
        val parts = split(',')
        return Location(
            Bukkit.getWorld(parts[0]),
            parts[1].toDouble(),
            parts[2].toDouble(),
            parts[3].toDouble(),
            parts[4].toFloat(),
            parts[5].toFloat()
                       )
    }

    fun onDisable() {
        gameList.forEach { it ->
            it.value.forEach { room ->
                room.putBlockCollect.forEach { block ->
                    block.value.forEach {
                        it.type = Material.AIR
                    }
                }
            }
        }
    }


}