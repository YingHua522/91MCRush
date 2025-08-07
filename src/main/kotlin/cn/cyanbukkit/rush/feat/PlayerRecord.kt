package cn.cyanbukkit.rush.feat

import cn.cyanbukkit.rush.feat.MySQLManager.mySQLDataBase
import com.alibaba.fastjson2.JSONArray
import com.alibaba.fastjson2.JSONObject
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import java.util.concurrent.ConcurrentHashMap

object PlayerRecord {
    private val dataCache = ConcurrentHashMap<String, JSONObject>()
    private val pointedCache = ConcurrentHashMap<String, Int>()
    private var lastUpdateTime = 0L
    
    /**
     * 从数据库获取玩家数据
     */
    private fun getDataFromDB(uuid: String): JSONObject {
        return mySQLDataBase.connection.use { conn ->
            conn.prepareStatement("""
                SELECT data FROM rushbed_player_data WHERE uuid = ?
            """).use { stmt ->
                stmt.setString(1, uuid)
                val rs = stmt.executeQuery()
                if (rs.next()) {
                    JSONObject.parseObject(rs.getString("data"))
                } else {
                    JSONObject()
                }
            }
        }
    }
    /**
     * 获取skin的
     */
    fun getSkin(uuid: String): JSONObject {
        val allJSON = getDataFromDB(uuid)
        if (!allJSON.containsKey("skin")) {
            val newObj = JSONObject()
            // 保存默认的选择
            newObj["select"] = "${Material.SANDSTONE.name}:0"
            newObj["allSkin"] = JSONArray(String::class.java)
            allJSON["skin"] = newObj
            saveData(uuid, allJSON)
            return newObj
        } else {
            return allJSON.getJSONObject("skin")
        }
    }


    /**
     * 设置与获取选择皮肤
     */
    fun getSelectSkin(uuid: String): ItemStack {
        val total = getSkin(uuid)
        val select = total.getString("select").split(":")
        return ItemStack(Material.valueOf(select[0]), 64, select[1].toShort())
    }

    fun setSelectSkin(uuid: String, item: ItemStack) {
        val allJSON = getDataFromDB(uuid)
        val skinJSON = allJSON.getJSONObject("skin")
        skinJSON["select"] = "${item.type.name}:${item.data.data}"
        allJSON["skin"] = skinJSON
        saveData(uuid, allJSON)
    }



    /**
     * 获取所有解锁的皮肤
     * @param uuid 玩家UUID
     */
    fun getUnlockSkins(uuid: String) : List<String> {
        val empty = mutableListOf<String>()
        val json = getSkin(uuid)
        val total = if (json.containsKey("allSkin"))
            json.getJSONArray("allSkin").toList(String::class.java)
        else empty
        return total
    }

    fun unLockSkin(uuid: String, material: ItemStack) {
        val allJson = getDataFromDB(uuid)
        val skin = allJson.getJSONObject("skin")
        val list = skin.getJSONArray("allSkin").toJavaList(String::class.java).toMutableList()
        list.add("${material.type.name}:${material.data.data}")
        skin["allSkin"] = list
        allJson["skin"] = skin
        saveData(uuid,allJson )
    }

    /**
     * 获取玩家指定游戏模式的胜利数
     * @param uuid 玩家UUID
     * @param gameType 游戏模式(REMOVE_BED/KICK_BACK/BREAK_BED_TEAM)
     */
    fun getWins(uuid: String, gameType: String): Int {
        updateCacheIfNeeded(uuid)
        return dataCache[uuid]?.getIntValue("wins_$gameType") ?: 0
    }

    /**
     * 增加玩家指定游戏模式的胜利数
     * @param uuid 玩家UUID
     * @param gameType 游戏模式(REMOVE_BED/KICK_BACK/BREAK_BED_TEAM)
     * @param amount 要增加的胜利数
     */
    fun addWins(uuid: String, gameType: String, amount: Int) {
        val data = getData(uuid)
        val current = data.getIntValue("wins_$gameType", 0)
        data["wins_$gameType"] = current + amount
        saveData(uuid, data)
    }

    /**
     * 保存玩家数据到数据库
     */
    fun saveData(uuid: String, data: JSONObject) {
        mySQLDataBase.connection.use { conn ->
            conn.prepareStatement("""
                INSERT INTO rushbed_player_data (uuid, data)
                VALUES (?, ?)
                ON DUPLICATE KEY UPDATE data = ?
            """.trimIndent()
            ).use { stmt ->
                stmt.setString(1, uuid)
                stmt.setString(2, data.toJSONString())
                stmt.setString(3, data.toJSONString())
                stmt.executeUpdate()
            }
        }
    }

    /**
     * 获取玩家积分
     * @param uuid 玩家UUID
     */
    fun getPointed(uuid: String): Int {
        updateCacheIfNeeded(uuid)
        return pointedCache[uuid] ?: 0
    }
    
    private fun updateCacheIfNeeded(uuid: String) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastUpdateTime > 5000) {
            dataCache[uuid] = getDataFromDB(uuid)
            pointedCache[uuid] = mySQLDataBase.connection.use { conn ->
                conn.prepareStatement("""
                    SELECT pointed FROM rushbed_player_data WHERE uuid = ?
                """.trimIndent()).use { stmt ->
                    stmt.setString(1, uuid)
                    val rs = stmt.executeQuery()
                    if (rs.next()) rs.getInt("pointed") else 0
                }
            }
            lastUpdateTime = currentTime
        }
    }
    
    /**
     * 从数据库获取玩家数据
     */
    private fun getData(uuid: String): JSONObject {
        return dataCache[uuid] ?: getDataFromDB(uuid)
    }

    /**
     * 设置玩家积分
     * @param uuid 玩家UUID
     * @param level 要设置的等级
     */
    fun addPointed(uuid: String, pointed: Int) {
        mySQLDataBase.connection.use { conn ->
            conn.prepareStatement("""
                UPDATE rushbed_player_data SET pointed = pointed + ? WHERE uuid = ?
            """.trimIndent()).use { stmt ->
                stmt.setInt(1, pointed)
                stmt.setString(2, uuid)
                stmt.executeUpdate()
            }
        }
    }

}