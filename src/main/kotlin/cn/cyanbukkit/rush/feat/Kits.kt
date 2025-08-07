package cn.cyanbukkit.rush.feat

import cn.cyanbukkit.rush.feat.MySQLManager.mySQLDataBase
import cn.cyanbukkit.rush.feat.PlayerRecord.getSelectSkin
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/**]
 * 固定内容
 */
val defaultKits = mutableListOf(
    ItemStack(Material.STICK).apply {
        itemMeta = itemMeta.apply {
            addEnchant(Enchantment.KNOCKBACK, 1, true)
        }
    },
    ItemStack(Material.SANDSTONE,64),
    ItemStack(Material.WOOD_PICKAXE).apply {
        itemMeta = itemMeta.apply {
            addEnchant(Enchantment.DIG_SPEED, 1, true)
        }
    },
    ItemStack(Material.WOOD_AXE).apply {
        itemMeta = itemMeta.apply {
            addEnchant(Enchantment.DIG_SPEED, 1, true)
        }
    }
                            )




fun defaultKits() : String {
    val items = mutableListOf<ItemStack>()
    items.addAll(defaultKits)
    repeat(9 - items.size) {
        items.add(ItemStack(Material.AIR))
    }
    val slotString = items.joinToString(",") {
        if (it.type == Material.AIR) "NULL" else it.type.name
    }
    return slotString
}


/*
保存套件位置
 */
fun Player.saveKits(list : MutableList<ItemStack>) {
    val stringList = mutableListOf<String>()
   list.forEach {
        if (it == null || it.type == Material.AIR) {
            stringList.add("NULL")
        } else {
            stringList.add(it.type.name)
        }
    }
    val itemsString = "[${stringList.joinToString(",")}]"
    mySQLDataBase.connection.use { conn ->
        conn.prepareStatement("""
            INSERT INTO rushbed_player_data (uuid, slots)
            VALUES (?, ?)
            ON DUPLICATE KEY UPDATE slots = ?
        """.trimIndent())
            .apply {
                setString(1, uniqueId.toString())
                setString(2, itemsString)
                setString(3, itemsString)
            }
            .executeUpdate()
    }
}


// 获取现在设置的
// 储存格式是个List[]里面有九个   0-8
// [NULL,STICK,SANDSTONE,WOOD_PICKAXE,NULL,NULL,NULL,NULL,NULL] 就是在背包中 物品栏就是显示 NULL 是空气
fun Player.getKitsSlot() : MutableList<ItemStack> {
    val items = mutableListOf<ItemStack>()
    mySQLDataBase.connection.use { conn ->
        val result = conn.prepareStatement("SELECT slots FROM rushbed_player_data WHERE uuid = ?")
            .apply { setString(1, uniqueId.toString()) }
            .executeQuery()
        if (result.next()) {
            val arrayString = result.getString("slots")
            val rawList = arrayString.removeSurrounding("[", "]")
                .split(",").map { it.trim() }
            if (rawList.size != 9) {
                items.addAll(defaultKits)
                repeat(9 - defaultKits.size) { items.add(ItemStack(Material.AIR)) }
                return@use
            }
            rawList.forEach { element ->
                if (element == "NULL") {
                    items.add(ItemStack(Material.AIR))
                } else {
                    items.add(ItemStack(Material.valueOf(element)).apply {
                        // 还原原有的数量在默认套件中的属性
                        defaultKits.forEach { defaultItem ->
                            if (defaultItem.type == type) {
                                amount = defaultItem.amount
                                itemMeta = defaultItem.itemMeta
                            }
                        }
                    })
                }
            }
        } else {
            // 初始化空物品栏
            items.addAll(defaultKits)
            repeat(9 - defaultKits.size) { items.add(ItemStack(Material.AIR)) }
        }
    }
    // 方块皮肤过滤将SANDSTONE替换为玩家的方块皮肤
    val item = getSelectSkin(uniqueId.toString()).apply {
        amount = 64
    }
    items.forEachIndexed { index, itemStack ->
        if (itemStack.type == Material.SANDSTONE) {
            items[index] = item
        }
    }
    return items
}