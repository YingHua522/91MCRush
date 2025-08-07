package cn.cyanbukkit.rush.api

import cn.cyanbukkit.rush.room.IGameRoom
import cn.cyanbukkit.rush.room.RoomStatusData
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

class RoomStatusChange(
    val room : IGameRoom,
    val status : RoomStatusData
) : Event() {




    companion object {
        private val handlerList = HandlerList()
        @JvmStatic
        fun getHandlerList() = handlerList
    }



    override fun getHandlers(): HandlerList {
        return handlerList
    }




}