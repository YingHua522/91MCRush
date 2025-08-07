package cn.cyanbukkit.rush.data

import com.mojang.authlib.GameProfile
import com.mojang.authlib.properties.Property
import org.bukkit.event.Cancellable
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.SkullMeta
import java.util.*
import java.util.function.Consumer

/**
 * 玩法模式 三种目前
 */
enum class GameSortType(
    val displayName: String,
    val slot : Int,
    val shortName : String,
    val maxScore : Int,
//    val icon : ItemStack,
    val click : Consumer<Cancellable>
                       ) {

    REMOVE_BED("拆床 - 单挑模式",2,  "拆床",10,{
        it.isCancelled = true
        // 随机的进入

    }),
    KICK_BACK("击退 - 单挑模式",4,  "击退", 30,{
        it.isCancelled = true
        // 匹配并进入
    }),
    BREAK_BED_TEAM("破床 - 团队模式",6,   "拆床",10,{
        it.isCancelled = true
        //
    });

}

fun ItemStack.getCustomSkull(base64: String): ItemStack {
    val skull = itemMeta as SkullMeta
    val profile = GameProfile(UUID.randomUUID(), null)
    profile.properties.put("textures", Property("textures", base64))
    try {
        val profileField = skull.javaClass.getDeclaredField("profile")
        profileField.isAccessible = true
        profileField[skull] = profile
    } catch (e: IllegalAccessException) {
        e.printStackTrace()
    } catch (e: NoSuchFieldException) {
        e.printStackTrace()
    }
    itemMeta = skull
    return this
}

/**
 * 菜单的命名
 */
fun ItemStack.setQueues(type: GameSortType): ItemStack {
//    this.getCustomSkull("")
    this.itemMeta = this.itemMeta.apply {

        this.displayName = "§a§l${type.displayName}"
        // 根据playerStatus
        val queuePlayers = playerStatus.count { it.value == PlayerStatusData.QUEUE }
        val playingPlayers = gameList[type]?.sumOf { it.getPlayingPlayer().size } ?: 0
        this.lore = listOf("",
            "§7队列中: §a${queuePlayers}",
            "§7游戏中: §a${playingPlayers}"
                          )
    }
    return this
}

