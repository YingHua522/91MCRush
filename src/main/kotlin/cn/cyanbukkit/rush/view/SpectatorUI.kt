package cn.cyanbukkit.rush.view

import cn.cyanbukkit.rush.cyanlib.inventory.ClickableItem
import cn.cyanbukkit.rush.cyanlib.inventory.SmartInventory
import cn.cyanbukkit.rush.cyanlib.inventory.content.InventoryContents
import cn.cyanbukkit.rush.cyanlib.inventory.content.InventoryProvider
import cn.cyanbukkit.rush.data.gameList
import cn.cyanbukkit.rush.room.RoomStatusData
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

object SpectatorUI  : InventoryProvider {

    fun open(player: Player) {
        SmartInventory.builder()
            .provider(this)
            .size(5, 9)
            .title("§c§l旁观者界面")
            .build().open(player)
    }

    override fun init(
        player: Player,
        contents: InventoryContents
    ) {
        val list = gameList.filter { a-> a.value.any { it.status == RoomStatusData.PLAYING } }
        var i = 0
        var j = 0
        list.forEach { (_, roomList) ->
            roomList.forEach { room ->
                contents.set(i, j, ClickableItem.of(ItemStack(Material.SKULL_ITEM).apply {
                    itemMeta = itemMeta.apply {
                        displayName = "§a§l对战室 "
                        val l = mutableListOf<String>()
                        room.getTeam.forEach {
                            l.add("§e${it.key}")
                        }
                    }
                }, {
                    room.joinSpec(player)
                } ))

                j++
                if(j == 9) {
                    j = 0
                    i++
                }
            }
        }
    }


}