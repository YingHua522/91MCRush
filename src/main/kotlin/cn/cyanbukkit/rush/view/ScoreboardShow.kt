package cn.cyanbukkit.rush.view

import cn.cyanbukkit.rush.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import cn.cyanbukkit.rush.cyanlib.scoreboard.BoardAdapter
import cn.cyanbukkit.rush.data.GameSortType
import cn.cyanbukkit.rush.data.GameTeam
import cn.cyanbukkit.rush.data.PlayerStatusData.*
import cn.cyanbukkit.rush.data.gameList
import cn.cyanbukkit.rush.data.playerStatus
import cn.cyanbukkit.rush.feat.LevelManager
import cn.cyanbukkit.rush.feat.PlayerRecord
import cn.cyanbukkit.rush.room.IGameRoom
import org.bukkit.entity.Player

object ScoreboardShow : BoardAdapter {

    val serverIp = if (cyanPlugin.config.getBoolean("isLMC", false)) {
        "lanternmc.cn"
    } else {
        "mc91.top"
    }

    /**
     * 获取当前日期字符串，格式为日/月/年
     */
    private fun getCurrentDate(): String {
        val formatter = java.text.SimpleDateFormat("dd/MM/yy")
        return formatter.format(java.util.Date())
    }


    /**
     * 查找玩家所在的游戏房间
     */
    private fun findPlayerRoom(uuid: String): IGameRoom? {
        return gameList.values.flatten().find { it.getTeam.containsKey(uuid) }
    }

    val titles = listOf(
        "§e§l击退起床"
    )
    var i = 0

    override fun getTitle(): String {
        return if (cyanPlugin.config.getBoolean("isLMC", false)) {
            ""
        } else {
            i++
            if (i >= titles.size) {
                i = 0
            }
            titles[i]
        }
    }

    override fun getStrings(p: Player): List<String> {
        val status = playerStatus[p]!!
        return when (status) {
            QUEUE -> {
                val room = findPlayerRoom(p.uniqueId.toString())!!
                //先知道玩家在哪個room配置文件
                waitTemplate.map { line ->
                    line.replace("%total%", room.getTeam.size.toString())
                        .replace("%max%", room.room.maxPlayer.toString())
                        .replace("%map%", room.toString().takeLast(6))
                        .replace("%mode%", room.type.displayName)
                }
            }

            PLAYING -> {
                val room = findPlayerRoom(p.uniqueId.toString())!!
                gamingTemplate.map { line ->
                    line.replace("%mode%", room.type.displayName)
                        .replace("%redscore%", room.score[GameTeam.RED].toString())
                        .replace("%maxCount%", room.type.maxScore.toString())
                        .replace("%bluescore%", room.score[GameTeam.BLUE].toString())
                }
            }

            IDLE -> {
                if (!cyanPlugin.config.getBoolean("isLMC", false)) {
                    lobbyTemplate.map { lin ->
                        lin.replace("%level%", LevelManager.getPlayerLevel(p.uniqueId.toString()).toString())
                            .replace("%total%", LevelManager.getPlayerExp(p.uniqueId.toString()).toString())
                            .replace("%pointe%", PlayerRecord.getPointed(p.uniqueId.toString()).toString())
                            .replace("%max%", "500")
                            .replace("%xp_bar%", LevelManager.getExpProgressBar(p.uniqueId.toString()))
                            .replace(
                                "%solo_wins%",
                                PlayerRecord.getWins(p.uniqueId.toString(), GameSortType.REMOVE_BED.name).toString()
                            )
                            .replace(
                                "%party_wins%",
                                PlayerRecord.getWins(p.uniqueId.toString(), GameSortType.BREAK_BED_TEAM.name).toString()
                            )
                    }
                } else {
                    mutableListOf()
                }
            }

        }
    }


    val lobbyTemplate = mutableListOf(
        "§b",
        "§f你的等级: %level%✫",
        "§7",
        "§f进度: §b%total%§r§7/§a%max%",
        "§8[%xp_bar%§8]",
        "§7",
        "§f积分: §6%pointe%",
        "§7",
        "§f单挑胜利: §a%solo_wins%",
        "§f组队胜利: §a%party_wins%",
        "§7",
        "§e${serverIp}",
    )

    val waitTemplate = mutableListOf(
        "§7#${getCurrentDate()}",
        "§6",
        "§f玩家: §a%total%/%max%",
        "§6",
        "§f地图: §a%map%",
        "§f模式: §a%mode%",
        "§6",
        "§e${serverIp}",
    )

    //游戏中
    val gamingTemplate = mutableListOf(
        "§7#${getCurrentDate()}",
        "§6",
        "§c队伍 红队: §e%redscore%§7/§a%maxCount%",
        "§9队伍 蓝队: §e%bluescore%§7/§a%maxCount%",
        "§6",
        "§f模式: §a%mode%",
        "§6",
        "§e${serverIp}",
    )


}