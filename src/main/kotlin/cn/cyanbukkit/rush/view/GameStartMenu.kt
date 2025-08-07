package cn.cyanbukkit.rush.view

import cn.cyanbukkit.rush.cyanlib.inventory.ClickableItem
import cn.cyanbukkit.rush.cyanlib.inventory.content.InventoryContents
import cn.cyanbukkit.rush.cyanlib.inventory.content.InventoryProvider
import cn.cyanbukkit.rush.cyanlib.inventory.content.SlotPos
import cn.cyanbukkit.rush.data.GameSortType
import cn.cyanbukkit.rush.data.matchToRoom
import cn.cyanbukkit.rush.data.setQueues
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/**
 * 菜单
 */
class GameStartMenu : InventoryProvider {
    override fun init(player: Player, contents: InventoryContents) {
        GameSortType.entries.forEach { type ->
            contents.set(SlotPos(1,type.slot),
                ClickableItem.of(ItemStack(Material.SKULL_ITEM).apply {
                    this.setQueues(type)
                }, {
                    type.click
                    matchToRoom(player, type)
                }))
        }

        contents.set(SlotPos(2,4),
            ClickableItem.of(ItemStack(Material.ANVIL).apply {
                this.itemMeta = this.itemMeta.apply {
                    this.displayName = "§a§l观战模式"
                }
            }) {
                SpectatorUI.open(player)
            })
    }

    override fun update(player: Player, contents: InventoryContents) {
        GameSortType.entries.forEach { type ->
            contents.set(SlotPos(1,type.slot),
                ClickableItem.of(ItemStack(Material.SKULL_ITEM).apply {
                    this.setQueues(type)
                }, {
                    type.click
                    matchToRoom(player, type)
                }))
        }
    }
}