package cn.cyanbukkit.rush.room

import cn.cyanbukkit.rush.api.RoomStatusChange
import cn.cyanbukkit.rush.cyanlib.NewTitleUtils
import cn.cyanbukkit.rush.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import cn.cyanbukkit.rush.data.*
import cn.cyanbukkit.rush.data.GameSortType.*
import cn.cyanbukkit.rush.data.GameTeam.*
import cn.cyanbukkit.rush.feat.GameLobbyListener
import cn.cyanbukkit.rush.feat.GameLobbyListener.joinLobby
import cn.cyanbukkit.rush.feat.LevelManager
import cn.cyanbukkit.rush.feat.PlayerRecord
import cn.cyanbukkit.rush.feat.getKitsSlot
import cn.cyanbukkit.rush.room.RoomStatusData.*
import cn.cyanbukkit.rush.utils.sendTitles
import org.bukkit.*
import org.bukkit.block.Block
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityDamageEvent
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.player.PlayerBedEnterEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.metadata.FixedMetadataValue
import org.bukkit.scheduler.BukkitRunnable
import org.bukkit.scheduler.BukkitTask
import java.util.*


/**
 * \!/  重复利用
 * 这个东西是主控实力 正在游玩的实例
 *
 * val player : Player,var team : GameTeam, val room : RoomConfig *
 * NOW: 改成可重复利用
 */
class IGameRoom( // 传参数每个点不一样
    val room: RoomConfig, // 房间配置  方便调用也能防止重复使用
    val getTeam: MutableMap<String, GameTeam> = mutableMapOf(),  //  String 是UUID 分辨队伍的 游戏开始后定义重置时记得 还原
    val type: GameSortType,   // 能具体是什么
    val score: MutableMap<GameTeam, Int> = mutableMapOf() // 分数系统
) : Listener {
    init {
        cyanPlugin.server.pluginManager.registerEvents(this, cyanPlugin)
    }

    /**
     * 缓存好的玩家装备
     */
    val playerKits = mutableMapOf<Player, MutableList<ItemStack>>()

    /**
     * 是否结束取决于判定
     */
    var status : RoomStatusData = WAITING

    /**
     * 放置的方块
     */
    val putBlockCollect = mutableMapOf<String, MutableList<Block>>() // 玩家与放置方块的映射关系



    /**
     * 经验条控制系统
     * 1. 每秒自动增加2点经验值
     * 2. 经验条会随着进度增加
     * 3. 达到100级时触发特效并重置
     * 4. 右键木棍触发2秒击退效果
     */
    private var closeTask: BukkitTask? = null
    private var expTask: BukkitTask? = null
    /**
     * 返回的床
     */
    private val bed = ItemStack(Material.MAGMA_CREAM).apply {
        itemMeta = itemMeta?.apply {
            displayName = "§c退出大厅§7（右键点击）"
        }
    }

    /**
     * 地图区域
     */
    private val mapRegion = Region(room.pos1, room.pos2, room.middle.world)

    /**
     * 双方传送与给物品
     */
    private fun doubleTp() = getTeam.keys.forEach { player ->
        Bukkit.getPlayer(UUID.fromString(player)).respawn()
    }

    /**
     * Rule
     */
    private val gameRule = """
        §a▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬
                                    §fRush §7- §a拆床
                                
                                 §e通过手中的击退棒和方块
                                 §e将敌人打到虚空并且挖床
                                 
                                 §e优先得到10分的队伍获胜
                                
        §a▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬
    """.trimIndent()

    /**
     * 获取玩家复活点
     */
    private fun getSpawnPos(p: Player): Location {
        val team = getTeam[p.uniqueId.toString()]!!
        return when (team) {
            RED -> {
                room.spawnRed
            }

            BLUE -> {
                room.spawnBlue
            }

            SPECTATOR -> {
                room.spectator
            }

            NO_TEAM -> {
                room.middle
            }
        }
    }

    private fun getRandomPos(p: Player): Location {
        if (getTeam[p.uniqueId.toString()]!! == SPECTATOR || getTeam[p.uniqueId.toString()]!! == NO_TEAM) {
            return room.spectator
        }
        val team = listOf( room.spawnRed, room.spawnBlue).random()
        return team
    }

    /**
     * 获取对面
     */
    private fun GameTeam.getOpposite() : GameTeam {
        return when(this) {
            NO_TEAM -> NO_TEAM
            RED -> BLUE
            BLUE -> RED
            SPECTATOR -> SPECTATOR
        }
    }

    /**
     * 房间的配置 房间的玩家数
     */
    fun getPlayingPlayer(): List<Player> {
        return getTeam.keys.toList().map { Bukkit.getPlayer(UUID.fromString(it)) }
    }


    /**
     * 加入但不代表要开始游戏 只是在中间点等着
     */
    fun join(p: Player) {
        GameLobbyListener.oldPlayerItems[p] = p.inventory.contents.toMutableList()
        // 满人检测
        if (getTeam.size > room.maxPlayer) {
            p.sendMessage("§c房间已经满人~换个房间吧！")
            return
        }
        getTeam[p.uniqueId.toString()] = NO_TEAM
        // 1.设置玩家可见性
        Bukkit.getOnlinePlayers().forEach { onlinePlayer ->
            if (onlinePlayer != p) {
                if (getTeam.containsKey(onlinePlayer.uniqueId.toString())) {
                    // 同房间玩家相互可见
                    p.showPlayer(onlinePlayer)
                    onlinePlayer.showPlayer(p)
                } else {
                    // 非同房间玩家相互不可见
                    p.hidePlayer(onlinePlayer)
                    onlinePlayer.hidePlayer(p)
                }
            }
        }
        // tp
        p.teleport(room.middle)
        p.inventory.clear()
        playerStatus[p] = PlayerStatusData.QUEUE
        // 2.检查房间状态
        if (getPlayingPlayer().size == room.maxPlayer) {
            start()
        } else {
            // 给玩家退出物品
            p.inventory.setItem(8, bed)
        }
    }


    /**
     * 离开房间🈶退出就得有离开
     */
    fun leave(p: Player) {
        // 移除玩家 玩家跑路没分
        val uuid = p.uniqueId
        val team = getTeam[uuid.toString()]!!
        // 离开时 要清除玩家的可见性
        getTeam.remove(uuid.toString())
        when (status) {
            WAITING -> {
            }
            PLAYING -> {
                // 检查剩余队伍
                Bukkit.getConsoleSender().sendMessage("这个${p} 已经退出检查房间状态")
                if (getTeam.filter { (_, value) -> value == team }.isEmpty()) {
                    score[team] = 0
                    Bukkit.getConsoleSender().sendMessage("$team 分数作废游戏可能结束")
                }
                checkRemainingTeams()
                if (team == SPECTATOR) { }
            }
            RESTART -> {

            }
        }
        // 检查玩家是不是还在线还在线就返回Lobby Location
        if (Bukkit.getPlayer(uuid) != null) {
            p.joinLobby()
        }
        Bukkit.getOnlinePlayers().forEach { onlinePlayer ->
            if (onlinePlayer != p) {
                p.showPlayer(onlinePlayer)
                onlinePlayer.showPlayer(p)
            }
        }
    }


    /**
     * 进入旁观者模式
     * 旁观者模式下 玩家可以看到其他玩家的物品
     */
    fun joinSpec(p: Player) {
        p.inventory.clear()
        p.allowFlight = true
        p.isFlying = true
        p.teleport(room.spectator)
        getTeam[p.uniqueId.toString()] = SPECTATOR
        // 给玩家退出物品
        p.inventory.setItem(8, bed)
        getTeam.forEach { (player, team) ->
            if (player != p.uniqueId.toString()) {
                val p2 = Bukkit.getPlayer(UUID.fromString(player))
                if (p2!= null) {
                    p2.hidePlayer(p)
                    p.showPlayer(p2)
                }
            }
        }
    }


    /**
     * 匹配完要开之前的 满人了
     */
    private fun start() {
        getTeam.forEach { (pp, _) ->
            val a = Bukkit.getPlayer(UUID.fromString(pp))
            if (a == null) {
                restart()
            } else {
                a.inventory.setItem(8, bed  )
            }
        }
        var i = 10
        object : BukkitRunnable() {
            override fun run() {
                if (getTeam.size != room.maxPlayer) {
                    getTeam.forEach { (pp, _) ->
                        val ip = Bukkit.getPlayer(UUID.fromString(pp))
                        if (ip != null) {
                            ip.sendMessage("§c人数不够")
                            ip.sendTitles("§c§l", "§c人数不够倒计时终止", 1, 200, 1)
                            ip.playSound(ip.location, Sound.NOTE_BASS_GUITAR, 1.0f, 1.0f)
                            ip.level = 0
                        }
                        cancel()
                    }
                    return
                }
                if (i <= 3) {
                    getTeam.forEach { (pp, _) ->
                        val ip = Bukkit.getPlayer(UUID.fromString(pp))
                        if (ip != null) {
                            ip.sendMessage("§e游戏将在§c${i}§e秒后开始")
                            ip.sendTitles("§c§l$i", "§e准备战斗吧！", 1, 200, 1)
                            ip.playSound(ip.location, Sound.CLICK, 1.0f, 1.0f)
                        } else {
                            // 有个人不在线了退了
                            restart()
                            cancel()
                            return
                        }
                    }
                }
                i--
                getTeam.forEach { (pp, _) ->
                    val ip = Bukkit.getPlayer(UUID.fromString(pp))
                    if (ip != null) {
                        ip.level = i
                    } else {
                        // 有个人不在线了退了
                        restart()
                        cancel()
                        return
                    }
                }
                if (i < 0) {
                    // 开始小游戏
                    gameRoundStart()
                    cancel()
                }
            }
        }.runTaskTimer(cyanPlugin, 20, 20)
    }

    /**
     * 开始回合游戏
     */
    fun gameRoundStart() {
        status = PLAYING
        Bukkit.getPluginManager().callEvent(RoomStatusChange(this, status))
        // 随机匹配将
        getTeam.keys.shuffled().forEachIndexed { index, player ->
            val ip = Bukkit.getPlayer(UUID.fromString(player))
            if (ip != null) {
                getTeam[player] = when (index % 2) {
                    0 -> RED
                    else -> BLUE
                }
                // 设置玩家的状态
                playerStatus[ip] = PlayerStatusData.PLAYING
                // 初始化玩家经验条
                ip.level = 0
                ip.exp = 0f
                ip.sendMessage(gameRule)
                playerKits[ip] = ip.getKitsSlot()
            } else {
                // 有个人不在线了退了
                restart()
                return
            }
        }
        // 重置分数
        GameTeam.entries.forEach { e ->
            score[e] = 0
        }
        // 传送所有玩家到出生点
        // 启动经验条自动增长任务
        startExpTask()
        autoClose()
        doubleTp()
    }








    /**
     * 判定获胜者
     * 如果两队分数相同且都为0，则返回null表示无人获胜
     */
    private fun determineWinner(): GameTeam? {
        val nonZeroScores = score.filter { it.value > 0 }
        return if (nonZeroScores.isEmpty()) {
            null // 所有队伍分数都为0
        } else {
            nonZeroScores.maxByOrNull { it.value }?.key
        }
    }

    /**
     * 房间释放
     */
    private fun restart() {
        status = RESTART
        Bukkit.getPluginManager().callEvent(RoomStatusChange(this, status))
        // 清理放置的所有方块
        putBlockCollect.forEach { (_, blocks) ->
            blocks.forEach { block ->
                block.world.playEffect(block.location, Effect.STEP_SOUND, block.type)
                block.type = Material.AIR
            }
        }
        putBlockCollect.clear()
        // 计分系统
        val winner = determineWinner()
        Bukkit.broadcastMessage("§c§m========§e=================§c==========")
        Bukkit.broadcastMessage("§6在 ${BLUE.color}: ${(getTeam.filter { it.value == BLUE }.keys).joinToString(" ") { Bukkit.getPlayer(
            UUID.fromString(it)).name }}")
        Bukkit.broadcastMessage("§6与 ${RED.color}: ${(getTeam.filter { it.value == RED }.keys).joinToString(" ") { Bukkit.getPlayer(
            UUID.fromString(it)).name }}")
        Bukkit.broadcastMessage("§6比赛中 ${winner?.color?: "§7无人" } §6获得了胜利！")
        Bukkit.broadcastMessage("§c§m========§e=================§c==========")
        // 在胜利方位置播放3次烟花
        winner?.let { winningTeam ->
            val spawnLoc = when(winningTeam) {
                RED -> room.spawnRed
                BLUE -> room.spawnBlue
                else -> room.middle
            }
            repeat(3) {
                spawnLoc.world.playEffect(spawnLoc, Effect.BLAZE_SHOOT, 1)
                spawnLoc.world.playSound(spawnLoc, Sound.FIREWORK_BLAST, 1f, 1f)
            }
            getTeam.forEach { t, u ->
                if (u == winningTeam) {
                    PlayerRecord.addWins(t, type.name,1)
                    PlayerRecord.addPointed(t, 10)
                    LevelManager.addPlayerExp(t, 10)
                }
            }
        }
        score.clear()
        // 全部玩家设置
        getTeam.forEach { t, u ->
            val ip = Bukkit.getPlayer(UUID.fromString(t))
            if (ip != null) {
                playerStatus[ip] = PlayerStatusData.IDLE
                ip.joinLobby()
            } 
        }
        getTeam.clear()
        // 取消任务
        if (expTask != null) {
            expTask!!.cancel()
            expTask = null
        }
        if (closeTask!= null) {
            closeTask!!.cancel()
            closeTask = null
        }
        playerKits.clear()
        // 判定参数移除
        status = WAITING
        Bukkit.getPluginManager().callEvent(RoomStatusChange(this, status))
    }

    /**
     * 检查剩余队伍数量，如果只剩下一支队伍则结束游戏
     */
    private fun checkRemainingTeams() {
        val activeTeams = getTeam.values.distinct().filter { it != NO_TEAM && it != SPECTATOR }
        if (activeTeams.size <= 1) {
            restart()
        }
    }



    /**
     * 复活
     */
    fun Player.respawn() {
        this.removeMetadata("comboCount", cyanPlugin)
        this.setMetadata("respawn", FixedMetadataValue(cyanPlugin, true))
        // 掉下来了给他传送上来
        player.gameMode = GameMode.SURVIVAL
        inventory.clear()
        playerKits[this]!!.forEach { item ->
            inventory.addItem(item)
        }
        when (this@IGameRoom.type) {
            REMOVE_BED -> {
                teleport(getSpawnPos(this))
            }
            KICK_BACK -> {
                putBlockCollect.getOrPut(this.uniqueId.toString()) { mutableListOf() }.forEach { b->
                    b.world.playEffect(b.location, Effect.STEP_SOUND, b.type)
                    b.type = Material.AIR
                }
                teleport(getRandomPos(this))
            }
            BREAK_BED_TEAM -> {
                teleport(getSpawnPos(this))
            }
        }
    }

    /***
     * 纯击退
     */
    fun Player.checkKiller() {
        // 看看有没有杀手
        val killer = this.killer
        if (killer != null) {
            val team = getTeam[killer.uniqueId.toString()]!!
            score[team] = if (score.contains(team)) score[team]!! + 1 else  1
            // 检查是否胜利胜利
            if (score[team]!! >= this@IGameRoom.type.maxScore) {
                getTeam.forEach { t, u ->
                    val ip = Bukkit.getPlayer(UUID.fromString(t))
                    ip?.sendTitles(team.color, "§e获得最终的胜利",1, 50, 1)
                }
                restart()
            }
        }
        respawn()
    }


    /**
     * 监听处理
     */

    /**
     * 方块放置判定
     * 通用的
     */
    @EventHandler
    fun onBlockPlace(e: BlockPlaceEvent) {
        val domcer = e.player.uniqueId.toString()
        if (!getTeam.containsKey(domcer)) return // 确认这个玩家是这个监听类该监听的
        // 获取这个方块的实在这个 范围的
        if (!mapRegion.contain(e.block)) {
            e.isCancelled = true
            return
        }
        putBlockCollect.getOrPut(domcer) { mutableListOf() }.add(e.block)
    }

    /**
     * 禁止移动
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    fun onMoveToVoid(e: PlayerMoveEvent) {
        val domcer = e.player
        val uuid = domcer.uniqueId.toString()
        if (!getTeam.containsKey(uuid)) return // 确认这个玩家是这个监听类该监听的
        // 掉虚空拉回
        if (e.to.y <= mapRegion.y.min) {
            when (status) {
                WAITING -> {
                    domcer.setMetadata("respawn", FixedMetadataValue(cyanPlugin, true))
                    domcer.teleport(room.middle)
                }
                PLAYING -> {
                    when (type) {
                        REMOVE_BED -> {
                            domcer.respawn()
                        }
                        KICK_BACK -> {
                            domcer.checkKiller()
                        }
                        BREAK_BED_TEAM -> {
                            domcer.respawn()
                        }
                    }
                }
                RESTART -> {}
            }
            return
        }
    }


    /**
     * 方块破坏判定
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    fun onPlayerBreak(e: BlockBreakEvent) {
        val domcer = e.player
        val uuid = domcer.uniqueId.toString()
        if (!getTeam.containsKey(uuid)) return // 确认这个玩家是这个监听类该监听的
        if (getTeam[uuid] == SPECTATOR || getTeam[uuid] == NO_TEAM) {
            // 不是红蓝队就关闭
            e.isCancelled = true
            return
        }
        if (putBlockCollect.any { it.value.contains(e.block) }) {
            putBlockCollect.forEach { (_, blocks) ->
                if (blocks.contains(e.block)) {
                    blocks.remove(e.block)
                }
            }
        } else {
            e.isCancelled = true
            when (type) {
                REMOVE_BED, BREAK_BED_TEAM  -> {
                    val team = getTeam[uuid]!!
                    // 如果挖的是床
                    if (e.block.type == Material.BED || e.block.type == Material.BED_BLOCK) {
                        // 检测时挖的自己的床还是别人的床
                        if (room.bedBlock[team]?.contains(e.block) == true) {
                            domcer.sendMessage("你TM挖自己床干什么")
                            return
                        } else if (room.bedBlock[team.getOpposite()]?.contains(e.block) == true) {
                            // 增加分数 （避免这东西报闹）
                            score[team] = if (score.contains(team)) score[team]!! + 1 else  1
                            // 清理放置的方块
                            putBlockCollect.forEach { (_, blocks) ->
                                blocks.forEach { block ->
                                    block.world.playEffect(block.location, Effect.STEP_SOUND, block.type)
                                    block.type = Material.AIR
                                }
                            }
                            putBlockCollect.clear()
                            // 检查是否胜利胜利
                            if (score[team]!! >= type.maxScore) {
                                getTeam.forEach { t, u ->
                                    val ip = Bukkit.getPlayer(UUID.fromString(t))
                                    ip?.sendTitles(team.color, "§e获得最终的胜利",1, 50, 1)
                                }
                                restart()
                            } else {
                                domcer.sendMessage("§a队伍 $team 挖床得分！当前分数: ${score[team]}")
                                doubleTp()
                            }
                        }
                    }
                }

                KICK_BACK -> {}
            }
        }
    }


    /**
     * 击退物品
     */
    @EventHandler
    fun onLeave(e: PlayerInteractEvent) {
        val domcer = e.player
        val uuid = domcer.uniqueId.toString()
        if (!getTeam.containsKey(uuid)) return // 确认这个玩家是这个监听类该监听的
        if (e.hasItem() && e.item == bed) {
            if (playerStatus[domcer]!! == PlayerStatusData.QUEUE) {
                leave(domcer)
                e.isCancelled = true
            }
        }
    }

    /**
     * 启动经验条自动增长任务
     */
    private fun startExpTask() {
        expTask?.cancel()
        expTask = object : BukkitRunnable() {
            var shiny = 0 //
            override fun run() {
                getTeam.keys.forEach { player ->
                    val p = Bukkit.getPlayer(UUID.fromString(player))
                    if (p != null) {
                        if (p.gameMode == GameMode.SURVIVAL) {
                            val currentExp = p.level
                            if (currentExp < 100) {
                                shiny = 0
                                p.level = currentExp + 2
                                p.exp = p.level.toFloat() / 100
                            } else {
                                // 达到100级触发特效
                                if (shiny >= 2) {
                                    shiny = 1
                                    p.exp = 1f
                                    return@forEach
                                }
                                if (shiny == 1) {
                                    p.exp = 0.5f
                                }
                                shiny++
                            }
                        }
                    }
                }
            }
        }.runTaskTimer(cyanPlugin, 0L, 20L) // 每秒执行一次
    }


    /**
     * 半小时后自动关房结束
     */
    fun autoClose()  {
        closeTask?.cancel()
        closeTask = object : BukkitRunnable() {
            override fun run() {
                restart()
            }
        }.runTaskLater(cyanPlugin, cyanPlugin.config.getInt("MaxTimeSecond") * 60 * 20L)
    }
    
    /**
     * 监听木棍右键触发击退效果
     */
    @EventHandler
    fun onStickRightClick(e: PlayerInteractEvent) {
        val player = e.player
        val uuid = player.uniqueId.toString()
        if (!getTeam.containsKey(uuid) ) {
            return
        }
        if (e.action == Action.RIGHT_CLICK_AIR || e.action == Action.RIGHT_CLICK_BLOCK) {
            if (e.item?.type == Material.STICK) {
                if (player.level >= 100) {
                    player.level = 0
                    player.exp = 0f
                    player.world.playSound(player.location, Sound.ENDERDRAGON_GROWL, 1f, 1f)
                    // 给木棍添加击退2附魔
                    val stick = e.item!!
                    val meta = stick.itemMeta
                    meta.addEnchant(Enchantment.KNOCKBACK, 2, true)
                    stick.itemMeta = meta
                    // 给玩家2秒击退效果
                    Bukkit.getScheduler().runTaskLater(cyanPlugin, {
                        // 移除击退附魔
                        val newMeta = stick.itemMeta
                        newMeta.removeEnchant(Enchantment.KNOCKBACK)
                        newMeta.addEnchant(Enchantment.KNOCKBACK, 1, true)
                        stick.itemMeta = newMeta
                        // 找背包那个栏位进行替换
                        val inventory = player.inventory
                        for (i in 0 until 8) {
                            if (inventory.getItem(i).type == Material.STICK) {
                                inventory.setItem(i, stick)
                                break
                            }
                        }
                    }, 40L) // 2秒后移除
                }
            }
        }
    }

    /**
     * 监听玩家死亡
     */
    @EventHandler
    fun onPlayerDeath(e: PlayerDeathEvent) {
        val domcer = e.entity
        val uuid = domcer.uniqueId.toString()
        if (!getTeam.containsKey(uuid)) {
            return
        }
        when (status) {
            WAITING -> {
                domcer.setMetadata("respawn", FixedMetadataValue(cyanPlugin, true))
                domcer.teleport(room.middle)
            }
            PLAYING -> {
                when (type) {
                    REMOVE_BED -> {
                        domcer.respawn()
                    }
                    KICK_BACK -> {
                        domcer.checkKiller()
                    }
                    BREAK_BED_TEAM -> {
                        domcer.respawn()
                    }
                }
            }
            RESTART -> {}
        }
        return
    }
    
    /**
     * 修改击退效果，增加经验条判断
     */
    @EventHandler
    fun onDamage(e: EntityDamageByEntityEvent) {
        if (e.entity is Player) {
            if (e.damager is Player) {
                val attacker = e.damager as Player
                val attackerUUID = attacker.uniqueId.toString()
                val victim = e.entity as Player
                val victimUUID = victim.uniqueId.toString()
                if (!getTeam.containsKey(attackerUUID) || !getTeam.containsKey(victimUUID)) {
                    return
                }
                if (playerStatus[attacker] == PlayerStatusData.QUEUE
                    || playerStatus[victim] == PlayerStatusData.QUEUE ) {
                    e.isCancelled = true
                    return
                }
                // 获取或初始化连击计数器
                val comboCount = (if (attacker.hasMetadata("comboCount")) (attacker.getMetadata("comboCount").firstOrNull()?.asInt() ?: 0)  else 0  )  + 1
                attacker.setMetadata("comboCount", FixedMetadataValue(cyanPlugin, comboCount))
                // 计算经验加成
                val expBonus = when (comboCount) {
                    1 -> 5
                    2 -> 10
                    3 -> 15
                    4 -> 20
                    else -> 20
                }
                // 应用经验加成
                attacker.level = (attacker.level + expBonus).coerceAtMost(100)
                // 显示Title 连击中
                if (comboCount >= 2) NewTitleUtils.Title.send(attacker, "§7§l${comboCount}连击", "", 20,40,20)
                attacker.playSound(attacker.location, Sound.CLICK, 0f, 0f)
            }
        }
    }



    @EventHandler
    fun onDamage(e: EntityDamageEvent) {
        if (e.entity is Player) {
            val victim = e.entity as Player
            val uuid =victim.uniqueId.toString()
            if (!getTeam.containsKey(uuid)) {
                return
            }
            if (playerStatus[victim] == PlayerStatusData.QUEUE) {
                e.isCancelled = true
                return
            }
            if (victim.hasMetadata("respawn") ) {
                e.isCancelled = true
                victim.removeMetadata("respawn", cyanPlugin)
                victim.health = victim.maxHealth
                return
            }
            victim.player.health = 20.0
        }
    }

    /**
     * 退出
     */
    @EventHandler
    fun onQuit(e: PlayerQuitEvent) {
        // 独属于这具游戏的 一段多图的一键退出
        val domcer = e.player
        val uuid = domcer.uniqueId.toString()
        if (!getTeam.containsKey(uuid)) return // 确认这个玩家是这个监听类该监听的
        leave(domcer)
    }



    /**
     * 禁止睡觉
     */
    @EventHandler
    fun antiSleep(e: PlayerBedEnterEvent) {
        // 独属于这具游戏的 一段多图的一键退出
        val domcer = e.player
        val uuid = domcer.uniqueId.toString()
        if (!getTeam.containsKey(uuid)) return // 确认这个玩家是这个监听类该监听的
        e.isCancelled = true
        domcer.sendMessage("§1睡§2你§3麻§4痹§5起§6来§a嗨")
    }


}
