package cn.cyanbukkit.rush.command

import cn.cyanbukkit.rush.RushBed
import cn.cyanbukkit.rush.RushBed.toLocation
import cn.cyanbukkit.rush.cyanlib.command.CyanCommand
import cn.cyanbukkit.rush.cyanlib.command.RegisterSubCommand
import cn.cyanbukkit.rush.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import cn.cyanbukkit.rush.data.GameSortType
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent


object Setting : CyanCommand(
    "setting", "lanternmc.admin"
                            ), Listener {

    init {
        // 注册绑图工具
        cyanPlugin.server.pluginManager.registerEvents(this, cyanPlugin)
    }

    val item = org.bukkit.inventory.ItemStack(Material.STICK).apply {
        this.itemMeta = this.itemMeta.apply {
            displayName = "bind item"
        }
    }

    @EventHandler
    fun onBlockBreak(e: BlockBreakEvent) {
        val player = e.player
        if(!playerSteps.containsKey(player.name)) return // 如果不包含就(ノ｀Д)ノ
        if (player.inventory.itemInHand != item) return
        e.isCancelled = true
        if (e.block.type != Material.BED_BLOCK) {
            player.sendMessage("请挖床头进行绑定")
            return
        }
        when (playerSteps[player.name]) {
            SetupStep.BED_RED -> {
                tempPositions.getOrPut(player.name) { mutableMapOf() }["bedRed"] = e.block.location
                playerSteps[player.name] = SetupStep.BED_RED
                player.sendMessage("§a红队床头已绑定 (${e.block.x},${e.block.y},${e.block.z})")
                player.sendMessage("§e接下来请设置蓝队出生点 /setting spawnBlue")
            }
            SetupStep.BLUE_BED -> {
                tempPositions.getOrPut(player.name) { mutableMapOf() }["bedBlue"] = e.block.location
                playerSteps[player.name] = SetupStep.BLUE_BED
                player.sendMessage("§a蓝队床头已绑定 (${e.block.x},${e.block.y},${e.block.z})")
                player.sendMessage("§e接下来请设置观战点 /setting spectator")
            }
            else -> {}
        }
    }


    // 玩家设置状态跟踪
    private enum class SetupStep {
        NONE, POS1, POS2, MIDDLE, SPAWN_RED,BED_RED, SPAWN_BLUE, BLUE_BED, SPECTATOR
    }

    private val playerSteps = mutableMapOf<String, SetupStep>()
    private val tempPositions = mutableMapOf<String, MutableMap<String, Location>>()

    //
    @RegisterSubCommand(subName = "pos1", permission = "rush.admin", howToUse = "设置区域第一个点")
    fun setPos1(sender: CommandSender, commandLabel: String, args: Array<String>) {
        if (sender !is Player) return
        playerSteps[sender.name] = SetupStep.POS1 // 第一步
        tempPositions.getOrPut(sender.name) { mutableMapOf() }["pos1"] = sender.location
        sender.sendMessage("§a成功记录站立位置 (${sender.location.x},${sender.location.y},${sender.location.z})")
        sender.sendMessage("§e接下来请使用 /setting pos2 设置第二个点")
    }

    @RegisterSubCommand(subName = "pos2", permission = "rush.admin", howToUse = "设置区域第二个点")
    fun setPos2(sender: CommandSender, commandLabel: String, args: Array<String>) {
        if (sender !is Player) return
        // 是不是完成第一步并且设置
        if (checkStep(sender, SetupStep.POS1, "请先设置pos1")) return
        tempPositions.getOrPut(sender.name) { mutableMapOf() }["pos2"] = sender.location
        playerSteps[sender.name] = SetupStep.POS2
        sender.sendMessage("§a成功记录站立位置 (${sender.location.x},${sender.location.y},${sender.location.z})")
        sender.sendMessage("§e接下来请使用 /setting middle 设置中心点")
    }

    @RegisterSubCommand(subName = "middle", permission = "rush.admin", howToUse = "设置中心点")
    fun setMiddle(sender: CommandSender, commandLabel: String, args: Array<String>) {
        if (sender !is Player) return
        // 是不是完成第二步
        if (checkStep(sender, SetupStep.POS2, "请先完成pos1和pos2设置"))
            return
        tempPositions[sender.name]?.put("middle", sender.location)
        playerSteps[sender.name] = SetupStep.MIDDLE
        sender.sendMessage("§a成功记录中心位置 (${sender.location.x},${sender.location.y},${sender.location.z})")
        sender.sendMessage("§e接下来请设置个队伍队出生点 /setting spawnRed ")
    }

    @RegisterSubCommand(subName = "spawnRed", permission = "rush.admin", howToUse = "设置红队出生点")
    fun setSpawnRed(sender: CommandSender, commandLabel: String, args: Array<String>) {
        // 是不是完成第三步
        if (checkStep(sender, SetupStep.MIDDLE, "请先设置中心点"))
            return
        handleSpawnPoint(sender, "spawnRed", "红队")
        sender.sendMessage("§e接下来请设置红队床 /setting bedRed ")
    }

    @RegisterSubCommand(subName = "bedRed", permission = "rush.admin", howToUse = "设置红队床头")
    fun setBedRed(sender: CommandSender, commandLabel: String, args: Array<String>) {
        if (sender !is Player) return
        if (checkStep(sender, SetupStep.SPAWN_RED, "请先设置红队出生点")) return
        playerSteps[sender.name] = SetupStep.BED_RED
        if (!sender.inventory.contains(item)) {
            sender.inventory.addItem(item)
        }
        sender.sendMessage("§e请使用左键破坏红队床头方块进行绑定")
    }


    @RegisterSubCommand(subName = "spawnBlue", permission = "rush.admin", howToUse = "设置蓝队出生点")
    fun setSpawnBlue(sender: CommandSender, commandLabel: String, args: Array<String>) {
        if (checkStep(sender, SetupStep.BED_RED, "请先设置红队床")) {
            return
        }
        handleSpawnPoint(sender, "spawnBlue", "蓝队")
        sender.sendMessage("§e接下来请设置红队床 /setting bedBlue ")
    }



    @RegisterSubCommand(subName = "bedBlue", permission = "rush.admin", howToUse = "设置蓝队床头")
    fun setBedBlue(sender: CommandSender, commandLabel: String, args: Array<String>) {
        if (sender !is Player) return
        if (checkStep(sender, SetupStep.SPAWN_BLUE, "请先设置蓝队出生点")) return
        playerSteps[sender.name] = SetupStep.BLUE_BED
        if (!sender.inventory.contains(item)) {
            sender.inventory.addItem(item)
        }
        sender.sendMessage("§e请左键破坏蓝队床头方块进行绑定")
    }



    @RegisterSubCommand(subName = "spectator", permission = "rush.admin", howToUse = "设置观战点")
    fun setSpectator(sender: CommandSender, commandLabel: String, args: Array<String>) {
        if (sender !is Player) return  // 观察者
        if (checkStep(sender, SetupStep.BLUE_BED, "请先设置蓝队床")) return
        sender.location.let {
            tempPositions[sender.name]?.put("spectator", it)
            playerSteps[sender.name] = SetupStep.SPECTATOR
            sender.sendMessage("§a观战点已设置 (${it.x},${it.y},${it.z})")
            sender.sendMessage("§e输入 /setting save ${GameSortType.entries.joinToString("/")}}保存配置")
        }
    }

    @RegisterSubCommand(subName = "save", permission = "rush.admin", howToUse = "保存当前配置")
    fun saveConfigCommand(sender: CommandSender, commandLabel: String, args: Array<String>) {
        if (sender !is Player) return
        // 检查完成
        if (checkStep(sender, SetupStep.SPECTATOR, "请完成所有点位设置")) return
        // 检查区域是否重复
        if (isDuplicateArea(sender)) {
            sender.sendMessage("§c该区域配置已存在，请勿重复绑定！")
            return
        }
        if (args.size != 1) {
            sender.sendMessage("§c请说出设置的区域类型")
            return
        }
        // 重置设置状态
        saveConfig(sender,args[0])
        playerSteps.remove(sender.name)
        tempPositions.remove(sender.name)
    }

    private fun handleSpawnPoint(sender: CommandSender, pointType: String, teamName: String) {
        if (sender !is Player) return
        sender.location.let {
            tempPositions[sender.name]?.put(pointType, it)
            playerSteps[sender.name] = SetupStep.valueOf("SPAWN_${pointType.substring(5).uppercase()}")
            sender.sendMessage("§a${teamName}出生点已设置 (${it.x},${it.y},${it.z})")
        }
    }

    private fun isDuplicateArea(sender: Player): Boolean {
        val currentPos1 = tempPositions[sender.name]?.get("pos1") ?: return false
        val currentPos2 = tempPositions[sender.name]?.get("pos2") ?: return false

        // 生成坐标哈希（排序坐标保证区域唯一性）
        fun hashCords(posA: Location, posB: Location): String {
            val sorted = listOf(posA.toVector(), posB.toVector()).sortedWith(compareBy(
                { it.x }, { it.y }, { it.z }
                                                                                      ))
            return "${sorted[0].x},${sorted[0].y},${sorted[0].z}_${sorted[1].x},${sorted[1].y},${sorted[1].z}"
        }

        val currentHash = hashCords(currentPos1, currentPos2)

        // 遍历现有配置检查重复
        // 使用run作用域函数返回最终的布尔值
        return (RushBed.arena.getConfigurationSection("rooms") ?: RushBed.arena.createSection("rooms")).run {
            // 展开所有配置项并检查重复
            getKeys(false).flatMap { key ->
                getMapList(key)
            }.any { config ->
                val existingPos1 = config["pos1"]?.toString()?.toLocation()
                val existingPos2 = config["pos2"]?.toString()?.toLocation()
                existingPos1 != null && existingPos2 != null && 
                hashCords(existingPos1, existingPos2) == currentHash
            }
        }
    }

    private fun checkStep(sender: CommandSender, requiredStep: SetupStep, errorMsg: String): Boolean {
        val player = sender as? Player ?: return true
        if (playerSteps[player.name] != requiredStep) {
            sender.sendMessage("§c$errorMsg")
            return true
        }
        return false
    }

    override fun mainExecute(sender: CommandSender, commandLabel: String, args: Array<String>) {
    }

    // 保存配置到arena.yml
    private fun saveConfig(player: Player, type: String) {
        val locToString = { loc: Location -> "${loc.world?.name},${loc.x},${loc.y},${loc.z},${loc.yaw},${loc.pitch}" }
        val configMap = mapOf(
            "pos1" to locToString(checkNotNull(tempPositions[player.name]?.get("pos1")) { "pos1未设置" }),
            "pos2" to locToString(checkNotNull(tempPositions[player.name]?.get("pos2")) { "pos2未设置" }),
            "middle" to locToString(checkNotNull(tempPositions[player.name]?.get("middle")) { "middle未设置" }),
            "spawnRed" to locToString(checkNotNull(tempPositions[player.name]?.get("spawnRed")) { "红队出生点未设置" }),
            "bedRed" to locToString(checkNotNull(tempPositions[player.name]?.get("bedRed")) { "红队床头未设置" }),
            "spawnBlue" to locToString(checkNotNull(tempPositions[player.name]?.get("spawnBlue")) { "蓝队出生点未设置" }),
            "bedBlue" to locToString(checkNotNull(tempPositions[player.name]?.get("bedBlue")) { "蓝队床头未设置" }),
            "spectator" to locToString(checkNotNull(tempPositions[player.name]?.get("spectator")) { "观战点未设置" }),
            "maxPlayer" to  if (type == GameSortType.BREAK_BED_TEAM.name) 4 else 2
                             )
        RushBed.arena.apply {
            // 防重复检查后添加配置
            val configKey = "rooms.${type}"
            val existingConfigs = getMapList(configKey).toMutableList()

            if (!existingConfigs.any { existing ->
                    existing["pos1"] == configMap["pos1"] &&
                            existing["pos2"] == configMap["pos2"]
                }) {
                existingConfigs.add(configMap)
                set(configKey, existingConfigs)
            }
            save(RushBed.arenaFile)
        }
        player.sendMessage("§a区域配置已保存！")
    }



}