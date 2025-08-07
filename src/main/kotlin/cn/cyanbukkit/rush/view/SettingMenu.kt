package cn.cyanbukkit.rush.view

import cn.cyanbukkit.rush.cyanlib.inventory.ClickableItem
import cn.cyanbukkit.rush.cyanlib.inventory.SmartInventory
import cn.cyanbukkit.rush.cyanlib.inventory.content.InventoryContents
import cn.cyanbukkit.rush.cyanlib.inventory.content.InventoryProvider
import cn.cyanbukkit.rush.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

object SettingMenu : InventoryProvider {
    
    private object Config {
        //TODO: 数据库模块
        var useBlazeRod = false
        var showSuffix = false
    }

    override fun init(player: Player, contents: InventoryContents) {
        // 设置4行9列布局
        // 第10个槽位（第二行第二个）
        contents.set(1, 1, player.createBlazeRodItem())

        // 第12个槽位（第二行第四个）
        contents.set(1, 3, player.createBlockSkinItem())

        // 第14个槽位（第二行第六个）
        contents.set(1, 5, player.createSuffixItem())

        // 第16个槽位（第二行第八个）
        contents.set(1, 7, player.createArmorItem())
    }




    private fun Player.createBlazeRodItem(): ClickableItem {
        val item = ItemStack(Material.BLAZE_ROD).apply {
            itemMeta = itemMeta?.apply {
                displayName = "${ChatColor.YELLOW}开启/关闭使用烈焰棒"
                lore = listOf(
                    "${ChatColor.GRAY}当前状态: ${getStateColor(Config.useBlazeRod)}${if (Config.useBlazeRod)
                        "开启" 
                    else 
                        "关闭"}"
                )
            }
        }
        return ClickableItem.of(item) { e ->
            //TODO： 烈焰棒？
        }
    }

    private fun Player.createBlockSkinItem(): ClickableItem {
        val item = ItemStack(Material.SANDSTONE).apply {
            this.itemMeta = this.itemMeta.apply {
                displayName = "§a方块皮肤"
            }
        }
        return ClickableItem.of(item) { e ->
            SmartInventory.builder()
                .provider(BlockSkinUI(this.uniqueId.toString()))
                .size(6, 9)
                .build().open(this)
        }
    }

    private fun Player.createSuffixItem(): ClickableItem {
        val item = ItemStack(Material.NAME_TAG).apply {
            itemMeta = itemMeta?.apply {
                displayName = "${ChatColor.YELLOW}开启或者关闭后缀显示"
                lore = listOf(
                    "${ChatColor.GRAY}当前状态: ${getStateColor(Config.showSuffix)}${if (Config.showSuffix) "开启" else "关闭"}",
                    "",
                    "§7点击${if (Config.showSuffix) 
                        ChatColor.RED 
                    else 
                        ChatColor.GREEN}${if (Config.showSuffix)
                            "关闭" 
                    else 
                        "开启"} §7后缀显示"
                )
            }
        }
        return ClickableItem.of(item) { e ->
            //TODO： 后缀显示
        }
    }




    private fun Player.createArmorItem(): ClickableItem {
        val item = ItemStack(Material.DIAMOND_CHESTPLATE).apply {
            this.itemMeta = this.itemMeta.apply {
                displayName = "§e装备编辑"
            }
        }
        return ClickableItem.of(item) { e ->
            val inv = Bukkit.createInventory(
                null,
                27,
                "§0装备编辑"
            )
            server.pluginManager.registerEvents(KitsSlotChange(
                this,
                inv
            ), cyanPlugin)
            this.openInventory(inv)
        }
    }


    private fun getStateColor(state: Boolean): ChatColor = if (state)
        ChatColor.GREEN
    else
        ChatColor.RED

}