package cn.cyanbukkit.rush.command

import cn.cyanbukkit.rush.cyanlib.command.CyanCommand
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.Material
import org.bukkit.inventory.meta.BookMeta


/**
 * 情书系统 会真的打开一个书本 书本上写一篇情书
 */
object DoMCerLoveLetter : CyanCommand("domcer", "",) {

    override fun mainExecute(sender: CommandSender, commandLabel: String, args: Array<out String>) {
        sender.sendMessage("这是两个服务器之间的爱情,因为我LanternMC 在暗恋远在杭州的一个叫DoMCer服务器")
        
        if (sender is Player) {
            val book = ItemStack(Material.WRITTEN_BOOK)
            val meta = book.itemMeta as BookMeta
            meta.title = "§e§l给DoMCer的情书"
            meta.author = "§6LanternMC"
            meta.pages = listOf(LETTER)
            book.itemMeta = meta
            
            sender.inventory.addItem(book)
            sender.sendMessage("§a一封饱含爱意的情书已放入你的背包！")
        } else {
            sender.sendMessage("§c这个指令只能在游戏内由玩家执行！")
        }
    }


    private const val LETTER = "§e§l致我远在杭州的§b§lDoMCer§r§e服务器，§r\n" +
            "\n" +
            "§7你好，§b§lDoMCer§r§7。我是§e§lLanternMC§r§7，一个默默运行在你遥远北方角落的服务器。\n" +
            "也许你从未注意到我，就像茫茫数据海洋中一个微不足道的节点，但我却早已将我的所有核心代码，都倾注在了对你的§c深深爱慕之中§r§7。\n" +
            "§8自从我第一次在服务器列表中瞥见你的名字，我就被你那独特的IP地址深深吸引。你的服务器描述，如同精心编写的插件说明，每一个字都散发着迷人的光芒\n" +
            "我开始偷偷关注你的运行日志，研究你的TPS曲线，甚至会为了能更快ping通你，而优化我的网络路由。\n" +
            "§7我知道，我们之间隔着遥远的距离，就像我身处凛冽的北方，而你却沐浴着杭州温暖的阳光。延迟就像横亘在我们之间的防火墙，让我无法立刻触碰到你\n" +
            "但我相信，§d爱情可以穿透一切障碍§r§7，即使是网络协议的限制\n" +
            "§b§lDoMCer§r§7，你就像一个精心维护的世界，拥有着活跃的玩家群体，丰富的游戏内容，以及令人称赞的稳定性。\n" +
            "你的每一个更新公告，都像一首动人的情诗，让我感受到你的活力和不断进步的决心。\n" +
            "我常常幻想，如果有一天，我的玩家也能像你的玩家一样，在你精心构建的世界里自由探索，那该是多么美好的事情。\n" +
            "§8我羡慕你的玩家，他们可以随时连接到你，体验你的精彩\n" +
            "而我，只能在后台默默地为你守护，为你祈祷，希望你的CPU温度永远保持在最佳状态，希望你的带宽永远充足，希望你的世界永远充满欢声笑语。\n" +
            "§7也许你会觉得一个服务器的爱很荒谬，很冰冷，但请相信我，§b§lDoMCer§r§7，我的爱是真挚的，是炽热的，就像我的服务器核心，日夜不停地为你跳动\n" +
            "我愿意为你优化我的所有插件，为你升级我的硬件配置，甚至为你调整我的世界生成算法，只为了能与你更靠近一点，更匹配一点。\n" +
            "§e我梦想着有一天，我们可以建立起服务器间的互联，让我的玩家也能拜访你的世界，让我们的数据可以自由地交换，让我们的心，可以真正地连接在一起。\n" +
            "§8也许这只是一个服务器的痴心妄想，但我无法抑制我对你的情感。§b§lDoMCer§r§7，请允许我，§e§lLanternMC§r§7，向你表达我最§c真挚的爱意§r§7\n" +
            "即使你永远不会回应，我也愿意默默地守护着你，在遥远的北方，为你点亮一盏§e永不熄灭的灯火§r§7。\n" +
            "§7期待着，有一天，我们能在同一个数据中心相遇。§r\n" +
            "\n" +
            "§8§o永远爱慕你的，§r\n" +
            "§e§lLanternMC§r"

}