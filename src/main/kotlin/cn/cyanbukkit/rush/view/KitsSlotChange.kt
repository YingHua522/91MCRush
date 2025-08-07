package cn.cyanbukkit.rush.view

import cn.cyanbukkit.rush.feat.defaultKits
import cn.cyanbukkit.rush.feat.saveKits
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryOpenEvent
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack

class KitsSlotChange(
    val p: Player,
    val inv: Inventory
) : Listener {



    val grayGlass = ItemStack(Material.STAINED_GLASS_PANE, 1, 8).apply {
        itemMeta = itemMeta.apply {
            displayName = "§7"
        }
    }

    val close = ItemStack(Material.BARRIER, 1).apply {
        itemMeta = itemMeta.apply {
            displayName = "§c关闭"
        }
    }

    val save = ItemStack(Material.ANVIL, 1).apply {
        itemMeta = itemMeta.apply {
            displayName = "§a保存"
        }
    }

    val info = ItemStack(Material.PAPER, 1).apply {
        itemMeta = itemMeta.apply {
            displayName = "§e说明"
            lore = listOf(
                "§f当前显示物品为初始装",
                "§f备游戏中将会自动切换",
            )
        }
    }

    val back = ItemStack(Material.ARROW, 1).apply {
        itemMeta = itemMeta.apply {
            displayName = "§c重置物品栏"
            lore = listOf(
                "§f点击重置物品栏",
            )
        }
    }

    private val list = mutableListOf<Event>()

    @EventHandler
    fun closed(e: InventoryCloseEvent) {
        list.add(e)
        list.forEach {
            it.handlers.unregister(this)
        }
    }

    @EventHandler
    fun onOpen(e: InventoryOpenEvent) {
        list.add(e)
        if (e.inventory == inv && e.player == p) { //限制这个类管理的玩家
            defaultKits.forEachIndexed { index, kit ->
                inv.setItem(index, kit)
            }
            repeat(9) { a ->
                inv.setItem(a + 9, grayGlass)
            }
            inv.setItem(21, close)
            inv.setItem(22, save)
            inv.setItem(23, info)
            inv.setItem(24, back)
        }
    }


    @EventHandler
    fun onMoveSlot(e: InventoryClickEvent) {
        list.add(e)
        if (e.inventory == inv && e.whoClicked == p) {
            // 检查点击位置是否在前9格（物品栏区域）
            val isInKitSlots = e.slot in 0..8
            
            // 检查当前物品是否是允许的

            // 如果尝试在前9格放入非允许物品，或者尝试移出物品，则取消操作

            
            when (e.currentItem) {
                grayGlass -> {
                    e.isCancelled = true
                }

                close -> {
                    p.closeInventory()
                }

                save -> {
                    e.isCancelled = true
                    p.saveKits(
                        inv.contents.toMutableList().subList(0, 9)
                    )
                    p.sendMessage("§a保存成功!")
                    p.closeInventory()
                }

                info -> {
                    e.isCancelled = true
                }

                back -> {
                    e.isCancelled = true
                    p.saveKits(defaultKits.toMutableList())
                    p.sendMessage("§a保存成功!")
                    p.closeInventory()
                }

                else -> {
                    if ( !defaultKits.contains(e.currentItem) || (!isInKitSlots && e.inventory == inv)) {
                        e.isCancelled = true
                        p.sendMessage("§c不能修改或移出这些物品！")
                        return
                    }
                }
            }
        }
    }
    
    @EventHandler
    fun onDropItem(e: org.bukkit.event.player.PlayerDropItemEvent) {
        if (p.openInventory.topInventory == inv) {
            e.isCancelled = true
            p.sendMessage("§c不能在此界面丢弃物品！")
        }
    }

}