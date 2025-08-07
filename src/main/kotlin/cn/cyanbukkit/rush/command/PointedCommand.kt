package cn.cyanbukkit.rush.command

import cn.cyanbukkit.rush.cyanlib.command.CyanCommand
import cn.cyanbukkit.rush.cyanlib.command.RegisterSubCommand
import cn.cyanbukkit.rush.feat.PlayerRecord
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender

object PointedCommand : CyanCommand("pointed", "pointed") {
    override fun mainExecute(
        sender: CommandSender?,
        commandLabel: String?,
        args: Array<out String?>?
    ) {
    }



    @RegisterSubCommand(subName = "add")
    fun give(command: CommandSender, label: String, args: Array<out String>) {
        if (args.size == 2) {
            val send = Bukkit.getPlayer(args[0])
            val int = args[1].toInt()
            PlayerRecord.addPointed(send.uniqueId.toString(), int)
        }
    }


}