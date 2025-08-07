package cn.cyanbukkit.rush.feat

import cn.cyanbukkit.rush.RushBed
import cn.cyanbukkit.rush.cyanlib.inventory.SmartInventory
import cn.cyanbukkit.rush.cyanlib.launcher.CyanPluginLauncher
import cn.cyanbukkit.rush.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import cn.cyanbukkit.rush.data.PlayerStatusData
import cn.cyanbukkit.rush.data.gameList
import cn.cyanbukkit.rush.data.playerStatus
import cn.cyanbukkit.rush.data.wait
import cn.cyanbukkit.rush.room.IGameRoom
import cn.cyanbukkit.rush.view.GameStartMenu
import cn.cyanbukkit.rush.view.SettingMenu
import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.Material
import org.bukkit.block.Sign
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockExplodeEvent
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityDamageEvent
import org.bukkit.event.entity.FoodLevelChangeEvent
import org.bukkit.event.player.*
import org.bukkit.event.weather.WeatherChangeEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.scheduler.BukkitRunnable
import org.bukkit.scheduler.BukkitTask
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.IOException
import java.util.*

object GameLobbyListener : Listener {


    val stick = ItemStack(Material.STICK).apply {
        this.itemMeta = this.itemMeta.apply {
            this.displayName = "§a§l自动队列 §9(右键点击)"
        }
    }

    private val anvil = ItemStack(Material.ANVIL).apply {
        this.itemMeta = this.itemMeta.apply {
            this.displayName = "§b§l杂项设置 §9(右键点击)"
        }
    }

    private val back = ItemStack(Material.BED).apply {
        this.itemMeta = this.itemMeta.apply {
            this.displayName = "§b§l返回大厅 §9(右键点击)"
        }
    }


    val quitItem = ItemStack(Material.REDSTONE).apply {
        itemMeta = itemMeta?.apply {
            addEnchant(Enchantment.LUCK, 1,false)
            displayName = "§b§l退出队列§7§l（右键点击）"
        }
    }

    @EventHandler
    fun onJoin(e: PlayerJoinEvent) {
        // 给物品
        e.joinMessage = ""
        // 给物品
        val domcer = e.player
        MySQLManager.initializePlayerData(domcer.uniqueId.toString())
        domcer.joinLobby()
    }



	/**
	 * 无伤害
	 */
    @EventHandler
	fun onDamage(e: EntityDamageEvent) {
		if (e.entity is Player) {
			val p = e.entity as Player
			if (playerStatus[p] == PlayerStatusData.IDLE) {
				e.isCancelled = true
			}
		}
	}
	
	
	
	/**
	* 避免掉落虚空后无法回去
	*/
    @EventHandler
	fun onDamage(e: PlayerMoveEvent) {
		if (e.player is Player) {
			val p = e.player as Player
			if (playerStatus[p] == PlayerStatusData.IDLE) {
				if (e.to.y <= 0) {
					p.joinLobby()
				}
			}
		}
	}
	
	
	


    /**
     * 爆炸保护=
     */
    @EventHandler
    fun onExplained(e: BlockExplodeEvent) {
        e.isCancelled = true
        e.blockList().clear()
    }




    @EventHandler()
    fun onQuit(e: PlayerQuitEvent) { // 避免下次看不到对方
        val domcer = e.player
        for ((a, b) in gameList) {
            b.forEach { room ->
                room.getTeam .forEach { t, u ->
                    val p = Bukkit.getPlayer(UUID.fromString(t))
                    if (p != null) {
                        p.hidePlayer(domcer) //
                        domcer.hidePlayer(p)
                    }
                }
            }
        }
    }


    val oldPlayerItems = mutableMapOf<Player, MutableList<ItemStack>>()

    fun Player.joinLobby() {
        if(cyanPlugin.config.getBoolean("LobbyItemsEnable", true)) {
            this.inventory.clear()
            this.gameMode = GameMode.ADVENTURE
            this.inventory.setItem(0, stick)
            this.inventory.setItem(4, anvil)
            this.inventory.setItem(8, back)
            teleport(RushBed.lobbyLocation)
        } else {
            if (oldPlayerItems.containsKey(this)) {
                this.inventory.clear()
                oldPlayerItems[this]?.forEach {
                    this.inventory.addItem(it)
                }
            }
        }
        playerStatus[this] = PlayerStatusData.IDLE
        this.health = this.maxHealth
        this.level = 0
        this.exp = 0.0f
        this.foodLevel = 20
        // 除了进来的看不到正在玩的人其他人都能看见
        // 刷新可见
        // 正在玩的看不到外面
        val onlinePlayer = Bukkit.getOnlinePlayers().toMutableList()
        for ((a, b) in gameList) {
            b.forEach { room ->
                room.getTeam .forEach { t, u ->
                    val p = Bukkit.getPlayer(UUID.fromString(t))
                    if (p == null) {
                        return@forEach
                    }
                    p.hidePlayer(this) //
                    hidePlayer(p)
                    onlinePlayer.remove(p)
                }
            }
        } //
        onlinePlayer.forEach { np ->
            np.showPlayer(this)
            showPlayer(np)
        }
    }
	
	


    private fun Player.connectTo() {
        Bukkit.getMessenger().registerOutgoingPluginChannel(CyanPluginLauncher.cyanPlugin, "BungeeCord")
        // 这个怎么办
        val buf = ByteArrayOutputStream()
        val out = DataOutputStream(buf)
        try {
            out.writeUTF("Connect")
            out.writeUTF(CyanPluginLauncher.cyanPlugin.config.getString("LobbyName"))
            sendPluginMessage(CyanPluginLauncher.cyanPlugin, "BungeeCord", buf.toByteArray())
        } catch (e1: IOException) {
            e1.printStackTrace()
        }
    }

    val taskMap = mutableMapOf<String, BukkitTask>()


    /**
     * 严禁大厅打人
     */
    @EventHandler
    fun onLobbyPvP(e: EntityDamageByEntityEvent) {
        if (e.entity is Player && e.damager is Player) {
            val enStatic = playerStatus[e.entity]
            val killStatus = playerStatus[e.damager]
            if (enStatic == PlayerStatusData.IDLE ||
                enStatic == PlayerStatusData.QUEUE ||
                killStatus == PlayerStatusData.QUEUE ||
                killStatus == PlayerStatusData.IDLE
            ) {
                e.isCancelled = true
            }
        }
    }

    @EventHandler
    fun onOpen(e: PlayerInteractEvent) {
        // =_= 点击
        val domcer = e.player
        // 看他用的是哪个物品
        if (e.hasItem()) {
            when (e.item) {
                stick -> {
                    SmartInventory.builder()
                        .provider(GameStartMenu())
                        .size(3, 9)
                        .build().open(domcer)
                    e.isCancelled = true
                }

                anvil -> {
                    SmartInventory.builder()
                        .provider(SettingMenu)
                        .size(3, 9)
                        .build().open(domcer)
                    e.isCancelled = true
                }

                back -> {
                    if (taskMap.contains(domcer.name)) {
                        domcer.sendMessage("§c你取消了传送！")
                        taskMap[domcer.name]!!.cancel()
                        taskMap.remove(domcer.name)
                        return
                    }
                    domcer.sendMessage("§a3秒后将你传送回大厅...再次右键取消传送！")
                    taskMap[domcer.name] = object : BukkitRunnable() {
                        override fun run() {
                            domcer.connectTo()
                            taskMap.remove(domcer.name)
                        }
                    }.runTaskLater(cyanPlugin, 60)
                    e.isCancelled = true
                }

                quitItem -> {
                    if (wait.contains(domcer)) {
                        wait[domcer]!!.task.cancel()
                        wait.remove(domcer)
                        domcer.inventory.setItem(0, stick)
                    }
                    e.isCancelled = true
                }

                else -> {
                    return
                }
            }
        }else if (e.hasBlock()) {
            if (e.clickedBlock.state is Sign) {
                val sign = e.clickedBlock.state as Sign
                if (sign.hasMetadata("room")) {
                    val room = sign.getMetadata("room")[0].value() as IGameRoom
                    if (room.getTeam.size != room.room.maxPlayer) {
                        if (wait.contains(domcer)) {
                            wait[domcer]!!.task.cancel()
                            wait.remove(domcer)
                            domcer.inventory.setItem(0, stick)
                        }
                        room.join(domcer)
                    } else {
                        domcer.sendMessage("§c该房间已经满人换个吧")
                    }
                }
            }
        }
    }

    /**
     * 禁止乱扔垃圾
     */
    @EventHandler
    fun onDrop(e: PlayerDropItemEvent) {
        e.isCancelled = true
    }


    /**
     * 饥饿值
     */
    @EventHandler
    fun onLevel(e: FoodLevelChangeEvent) {
        if (e.foodLevel != 20) {
            e.isCancelled = true
            e.foodLevel = 20
        }
    }

    /**
     * 禁止世界下雨
     */
    @EventHandler
    fun onWeatherChange(e: WeatherChangeEvent) {
        if (e.toWeatherState()) {
            e.isCancelled = true
            e.world.weatherDuration = 0
        }
    }


}