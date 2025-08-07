package cn.cyanbukkit.rush.view

import cn.cyanbukkit.rush.cyanlib.inventory.ClickableItem
import cn.cyanbukkit.rush.cyanlib.inventory.content.InventoryContents
import cn.cyanbukkit.rush.cyanlib.inventory.content.InventoryProvider
import cn.cyanbukkit.rush.feat.PlayerRecord
import cn.cyanbukkit.rush.feat.PlayerRecord.getUnlockSkins
import cn.cyanbukkit.rush.skin.BlockSkin
import org.bukkit.DyeColor
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.material.Dye

class BlockSkinUI(
   val p : String
) : InventoryProvider  {

    private var currentPage = 1
    private val itemsPerPage = 28
    
    private val allSkins = BlockSkin.entries
    private val unlockedSkins = getUnlockSkins(p)
    
    val prev = ItemStack(Material.ARROW).apply {
        this.itemMeta = this.itemMeta.apply {
            displayName = "§a上一页"
        }
    }

    val next = ItemStack(Material.ARROW).apply {
        this.itemMeta = this.itemMeta.apply {
            displayName = "§a下一页"
        }
    }

    val lock: ItemStack = Dye(DyeColor.GRAY).toItemStack()

    override fun init(
        player: Player,
        contents: InventoryContents
    ) {
        updatePage(player, contents)
    }


    override fun update(
        player: Player,
        contents: InventoryContents
    ) {
        updatePage(player, contents)
    }
    
    private fun updatePage(player: Player, contents: InventoryContents) {
        // 清空展示槽位
        BlockSkin.showInInventory.forEach { slot ->
            contents.set(slot / 9, slot % 9, null)
        }
        
        // 确保 currentPage 不小于 1
        if (currentPage < 1) {
            currentPage = 1
        }

        // 计算当前页皮肤范围
        val startIndex = (currentPage - 1) * itemsPerPage
        val endIndex = minOf(startIndex + itemsPerPage, allSkins.size)
        
        // 填充当前页皮肤
        for ((index, skin) in allSkins.subList(startIndex, endIndex).withIndex()) {
            if (skin == BlockSkin.DEFAULT) continue
            val slot = BlockSkin.showInInventory[index]
            val itemName = "${skin.type.color}:${skin.display}"
            if (unlockedSkins.contains("${skin.material.name}:${skin.data}")) {
                val ite = ItemStack(skin.material, 1, skin.data.toShort())
                contents.set(slot / 9, slot % 9, ClickableItem.of(
                    ite.apply {
                        itemMeta = itemMeta.apply {
                            displayName = itemName
                            lore = listOf(
                                "§5",
                                "§7Rush - 方块皮肤",
                                "§5",
                                "§e点击选择"
                            )
                        }
                    }
                ) {
                    PlayerRecord.setSelectSkin(uuid = player.uniqueId.toString(),ite )
                    player.sendMessage("§a你选择了方块皮肤: ${skin.display}")
                    player.closeInventory()
                })
            } else {
                contents.set(slot / 9, slot % 9, ClickableItem.of(
                    lock.clone().apply {
                        amount = 1
                        itemMeta = itemMeta.apply {
                            displayName = itemName
                            lore = listOf(
                                "§5",
                                "§7Rush - 方块皮肤",
                                "§5",
                                "§e价格: §a${skin.price}积分",
                                "§e点击购买"
                            )
                        }
                    }
                ) {
                    // 购买
                    if (PlayerRecord.getPointed(p) >= skin.price) {
                        PlayerRecord.unLockSkin(p, ItemStack(skin.material, 1, skin.data.toShort()))
                    } else {
                        player.sendMessage("§c你的积分不足")
                    }
                    player.closeInventory()
                })
            }
        }
        
        // 设置翻页按钮
        if (currentPage > 1) {
            contents.set(5, 3, ClickableItem.of(
                prev
            ) {
                currentPage--
            })
        }
        contents.set(5, 4, ClickableItem.of(
            ItemStack(Material.SANDSTONE).apply {
                itemMeta = itemMeta.apply {
                    displayName = "§a默认"
                    lore = listOf(
                        "§6",
                        "§e点击选择"
                    )
                }
            }
        ) {
            PlayerRecord.setSelectSkin(uuid = player.uniqueId.toString(), ItemStack(Material.SANDSTONE) )
        })
        if (endIndex < allSkins.size) {
            contents.set(5, 5, ClickableItem.of(next) {
                currentPage++
            })
        }
    }
}