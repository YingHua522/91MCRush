package cn.cyanbukkit.rush.feat

import cn.cyanbukkit.rush.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import cn.cyanbukkit.rush.feat.MySQLManager.mySQLDataBase
import org.bukkit.Bukkit
import java.util.concurrent.ConcurrentHashMap

object LevelManager {
    private val playerExpCache = ConcurrentHashMap<String, Int>()
    private val playerLevelCache = ConcurrentHashMap<String, Int>()
    private var lastUpdateTime = 0L
    
    init {
        Bukkit.getScheduler().runTaskTimerAsynchronously(
            cyanPlugin,
            { updateCache() }, 
            0L, 
            100L // 每5秒更新一次缓存
        )
    }
    
    private fun updateCache() {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastUpdateTime < 5000) return
        
        mySQLDataBase.connection.use { conn ->
            conn.prepareStatement("""
                SELECT uuid, exp, level FROM rushbed_player_data
            """).use { stmt ->
                val rs = stmt.executeQuery()
                while (rs.next()) {
                    val uuid = rs.getString("uuid")
                    playerExpCache[uuid] = rs.getInt("exp")
                    playerLevelCache[uuid] = rs.getInt("level")
                }
            }
        }
        lastUpdateTime = currentTime
    }

    /**
     * 给玩家加经验
     * @param playerUUID 玩家UUID
     * @param exp 要设置的经验值
     */
    fun addPlayerExp(playerUUID: String, exp: Int) {
        mySQLDataBase.connection.use { conn ->
            // 先添加经验
            conn.prepareStatement("""
                    UPDATE rushbed_player_data 
                    SET exp = exp + ?
                    WHERE uuid = ?
                """).use { stmt ->
                stmt.setInt(1, exp)
                stmt.setString(2, playerUUID)
                stmt.executeUpdate()
            }
            // 更新缓存
            playerExpCache[playerUUID] = (playerExpCache.getOrDefault(playerUUID, 0) + exp).coerceAtLeast(0)
            // 检查是否需要升级
            val currentExp = playerExpCache[playerUUID] ?: 0
            if (currentExp >= 500) {
                conn.prepareStatement("""
                    UPDATE rushbed_player_data 
                    SET exp = 0, level = level +1
                    WHERE uuid = ?
                """).use { stmt ->
                    stmt.setString(1, playerUUID)
                    stmt.executeUpdate()
                }
                playerLevelCache[playerUUID] = (playerLevelCache.getOrDefault(playerUUID, 0) + 1).coerceAtLeast(0)
                playerExpCache[playerUUID] = 0
            } 
        }
    }

    /**
     * 获取玩家当前经验值
     * @param playerUUID 玩家UUID
     * @return 玩家当前经验值
     */
    fun getPlayerExp(playerUUID: String): Int {
        return playerExpCache.getOrDefault(playerUUID, 0)
    }

    /**
     * 获取玩家当前等级
     * @param playerUUID 玩家UUID
     * @return 玩家当前等级
     */
    fun getPlayerLevel(playerUUID: String): Int {
        return playerLevelCache.getOrDefault(playerUUID, 0)
    }




    /**
     * 生成经验进度条
     * @param currentExp 当前经验值
     * @param totalExp 总经验值
     * @return 格式化的进度条字符串，包含10个方块，§b为已获得部分，§7为未获得部分
     */
    fun getExpProgressBar(uuid : String): String {
        val currentExp = getPlayerExp(uuid)
        val totalExp = 500
        val progress = (currentExp.toDouble() / totalExp.toDouble()).coerceIn(0.0, 1.0)
        val filledBlocks = (progress * 10).toInt()
        return "§b" + "■".repeat(filledBlocks) + "§7" + "■".repeat(10 - filledBlocks)
    }



}