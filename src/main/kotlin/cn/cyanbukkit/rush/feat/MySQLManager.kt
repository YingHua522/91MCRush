package cn.cyanbukkit.rush.feat

import cn.cyanbukkit.rush.cyanlib.launcher.CyanPluginLauncher.cyanPlugin
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource

object MySQLManager{
    /**
     * 数据库
     */
    lateinit var mySQLDataBase: HikariDataSource

    /**
     * 创建初始化
     */
    fun createTableIfNotExists() {
        // 链接MySQL
        val hikConfig = HikariConfig().apply {
            this.driverClassName = cyanPlugin.config.getString("MySQL.driver")
            this.jdbcUrl = cyanPlugin.config.getString("MySQL.url")
            this.username = cyanPlugin.config.getString("MySQL.username")
            this.password = cyanPlugin.config.getString("MySQL.password")
        }
        mySQLDataBase = HikariDataSource(hikConfig)
        mySQLDataBase.connection.use { conn ->
            conn.createStatement().executeUpdate(
                """
                CREATE TABLE IF NOT EXISTS rushbed_player_data (
                    uuid VARCHAR(36) PRIMARY KEY,
                    level INT NOT NULL DEFAULT 0,
                    exp INT NOT NULL DEFAULT 0,
                    pointed INT NOT NULL DEFAULT 0,
                    slots VARCHAR(255) NOT NULL DEFAULT '[]',
                    data TEXT
                )
            """.trimIndent()
            )
            
            // 创建location表
            conn.createStatement().executeUpdate(
                """
                CREATE TABLE IF NOT EXISTS rushbed_locations (
                    id VARCHAR(36) PRIMARY KEY,
                    type VARCHAR(32) NOT NULL,
                    world VARCHAR(64) NOT NULL,
                    x INT NOT NULL,
                    y INT NOT NULL,
                    z INT NOT NULL,
                    INDEX idx_type (type)
                )
            """.trimIndent()
            )
        }
    }


    /**
     * 初始化玩家数据（不存在时插入默认值）
     * @param playerUUID 玩家UUID
     */
    fun initializePlayerData(playerUUID: String) {
        mySQLDataBase.connection.use { conn ->
            conn.prepareStatement(
                """
            INSERT INTO rushbed_player_data (uuid, level, exp, pointed, slots, data)
            VALUES (?, 1, 0, 0, '[${defaultKits()}]', '{}')
            ON DUPLICATE KEY UPDATE uuid = uuid
        """.trimIndent()
            ).use { stmt ->
                stmt.setString(1, playerUUID)
                stmt.executeUpdate()
            }
        }
    }
    
    /**
     * 写入位置数据
     * @param id 位置ID
     * @param type 位置类型
     * @param world 世界名称
     * @param x X坐标
     * @param y Y坐标
     * @param z Z坐标
     */
    fun saveLocation(id: String, type: String, world: String, x: Int, y: Int, z: Int) {
        mySQLDataBase.connection.use { conn ->
            conn.prepareStatement(
                """
                INSERT INTO rushbed_locations (id, type, world, x, y, z)
                VALUES (?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE 
                    type = VALUES(type),
                    world = VALUES(world),
                    x = VALUES(x),
                    y = VALUES(y),
                    z = VALUES(z)
            """.trimIndent()
            ).use { stmt ->
                stmt.setString(1, id)
                stmt.setString(2, type)
                stmt.setString(3, world)
                stmt.setInt(4, x)
                stmt.setInt(5, y)
                stmt.setInt(6, z)
                stmt.executeUpdate()
            }
        }
    }
    
    /**
     * 查询所有位置数据
     * @return List<Map<String, Any>> 位置数据列表
     */
    fun getAllLocations(): List<Map<String, Any>> {
        return mySQLDataBase.connection.use { conn ->
            conn.prepareStatement("SELECT * FROM rushbed_locations").use { stmt ->
                stmt.executeQuery().use { rs ->
                    val result = mutableListOf<Map<String, Any>>()
                    while (rs.next()) {
                        result.add(mapOf(
                            "id" to rs.getString("id"),
                            "type" to rs.getString("type"),
                            "world" to rs.getString("world"),
                            "x" to rs.getInt("x"),
                            "y" to rs.getInt("y"),
                            "z" to rs.getInt("z")
                        ))
                    }
                    result
                }
            }
        }
    }
}
