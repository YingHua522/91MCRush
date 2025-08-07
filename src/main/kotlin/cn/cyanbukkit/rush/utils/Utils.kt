package cn.cyanbukkit.rush.utils

import cn.cyanbukkit.rush.cyanlib.NewTitleUtils
import org.bukkit.entity.Player


fun Player.sendTitles(p0: String, p1: String, i: Int, i2: Int, i3: Int) {
    NewTitleUtils.Title.send(this, p0, p1, i,i2, i3)
}