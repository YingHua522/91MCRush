package cn.cyanbukkit.rush.command

import cn.cyanbukkit.rush.cyanlib.command.CyanCommand
import cn.cyanbukkit.rush.feat.getKitsSlot
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

object Kits : CyanCommand(
    "kits",
  "",
) {
    override fun mainExecute(
        sender: CommandSender,
        commandLabel: String,
        args: Array<String>
    ) {
        if (sender is Player) {
            sender.getKitsSlot().forEach { item ->
                sender.inventory.addItem(item)
            }
        }
    }
}