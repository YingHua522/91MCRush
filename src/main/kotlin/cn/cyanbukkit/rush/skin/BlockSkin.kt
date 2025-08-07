package cn.cyanbukkit.rush.skin

import org.bukkit.Material

enum class BlockSkin(
    val type : BlockSkinType,
    val material : Material,
    val data : Byte,
    val display : String,
    val price : Int
) {
    
    
    WOOD(BlockSkinType.COMMON, Material.WOOD, 0, "木板", 2500),
    STONE(BlockSkinType.COMMON, Material.STONE, 0, "石头", 2500),
    WOOL(BlockSkinType.COMMON, Material.WOOL, 0, "羊毛", 2500),
    GLASS(BlockSkinType.COMMON, Material.GLASS, 0, "玻璃", 2500),
    LEAVES(BlockSkinType.COMMON, Material.LEAVES, 0, "树叶", 2500),
    BOOKSHELF(BlockSkinType.COMMON, Material.BOOKSHELF, 0, "书架", 2500),
    GRASS(BlockSkinType.COMMON, Material.GRASS, 0, "草方块", 2500),
    WHITE_CLAY(BlockSkinType.COMMON, Material.CLAY, 0, "白色粘土", 2500),
    ORANGE_CLAY(BlockSkinType.COMMON, Material.CLAY, 1, "橙色粘土", 2500),
    MAGENTA_CLAY(BlockSkinType.COMMON, Material.CLAY, 2, "品红色粘土", 2500),
    LIGHT_BLUE_CLAY(BlockSkinType.COMMON, Material.CLAY, 3, "浅蓝色粘土", 2500),
    YELLOW_CLAY(BlockSkinType.COMMON, Material.CLAY, 4, "黄色粘土", 2500),
    LIME_CLAY(BlockSkinType.COMMON, Material.CLAY, 5, "黄绿色粘土", 2500),
    PINK_CLAY(BlockSkinType.COMMON, Material.CLAY, 6, "粉色粘土", 2500),
    GRAY_CLAY(BlockSkinType.COMMON, Material.CLAY, 7, "灰色粘土", 2500),
    LIGHT_GRAY_CLAY(BlockSkinType.COMMON, Material.CLAY, 8, "淡灰色粘土", 2500),
    PURPLE_CLAY(BlockSkinType.COMMON, Material.CLAY, 10, "紫色粘土", 2500),
    BLUE_CLAY(BlockSkinType.COMMON, Material.CLAY, 11, "蓝色粘土", 2500),
    BROWN_CLAY(BlockSkinType.COMMON, Material.CLAY, 12, "棕色粘土", 2500),
    GREEN_CLAY(BlockSkinType.COMMON, Material.CLAY, 13, "绿色粘土", 2500),
    RED_CLAY(BlockSkinType.COMMON, Material.CLAY, 14, "红色粘土", 2500),
    BLACK_CLAY(BlockSkinType.COMMON, Material.CLAY, 15, "黑色粘土", 2500),
    // 稀有
    COAL_ORE(BlockSkinType.RARE, Material.COAL_ORE, 0, "煤矿", 5000),
    IRON_ORE(BlockSkinType.RARE, Material.IRON_ORE, 0, "铁矿", 5000),
    GOLD_ORE(BlockSkinType.RARE, Material.GOLD_ORE, 0, "金矿", 5000),
    LAPIS_ORE(BlockSkinType.RARE, Material.LAPIS_ORE, 0, "青金石矿", 5000),
    REDSTONE_ORE(BlockSkinType.RARE, Material.REDSTONE_ORE, 0, "红石矿", 10000),
    EMERALD_ORE(BlockSkinType.RARE, Material.EMERALD_ORE, 0, "绿宝石矿", 10000),
    DIAMOND_ORE(BlockSkinType.RARE, Material.DIAMOND_ORE, 0, "钻石矿", 10000),
    ORANGE_WOOL(BlockSkinType.RARE, Material.WOOL, 1, "橙色羊毛", 10000),
    MAGENTA_WOOL(BlockSkinType.RARE, Material.WOOL, 2, "紫色羊毛", 10000),
    LIGHT_BLUE_WOOL(BlockSkinType.RARE, Material.WOOL, 3, "蓝色羊毛", 10000),
    YELLOW_WOOL(BlockSkinType.RARE, Material.WOOL, 4, "黄色羊毛", 10000),
    LIME_WOOL(BlockSkinType.RARE, Material.WOOL, 5, "绿色羊毛", 10000),
    PINK_WOOL(BlockSkinType.RARE, Material.WOOL, 6, "粉色羊毛", 10000),
    RED_WOOL(BlockSkinType.RARE, Material.WOOL, 14, "红色羊毛", 10000),
    QUARTZ_BLOCK(BlockSkinType.EPIC, Material.QUARTZ_BLOCK, 0, "石英块", 15000),
    QUARTZ_BLOCK_2(BlockSkinType.EPIC, Material.QUARTZ_BLOCK, 1, "錾制石英块", 15000),
    GLOWN_STONE(BlockSkinType.EPIC, Material.GLOWSTONE, 1, "萤石", 15000),
    BRICK_BLOCK(BlockSkinType.EPIC, Material.SMOOTH_BRICK, 0, "砖块", 15000),
    STONEBRICK(BlockSkinType.EPIC, Material.getMaterial(98), 1, "苔石", 15000),
    MYCELIUM(BlockSkinType.EPIC, Material.MYCEL, 0, "菌丝", 15000),
    HAY_BLOCK(BlockSkinType.EPIC, Material.HAY_BLOCK, 0, "干草", 15000),
    // 传说
    BLACK_GLASS(BlockSkinType.LEGENDARY, Material.STAINED_GLASS, 15, "黑色玻璃", 50000),
    SEA_LANTERN(BlockSkinType.LEGENDARY, Material.SEA_LANTERN, 0, "海晶灯", 50000),
    SPONGE(BlockSkinType.LEGENDARY, Material.SPONGE, 0, "海绵", 80000),
    MO_SHAN_CHANG_STONE(BlockSkinType.LEGENDARY, Material.STONE, 4, "磨制闪长岩", 80000),
    IRON_BLOCK(BlockSkinType.LEGENDARY, Material.IRON_BLOCK, 0, "铁块", 100000),
    GOLD_BLOCK(BlockSkinType.LEGENDARY, Material.GOLD_BLOCK, 0, "金块", 100000),
    DIAMOND_BLOCK(BlockSkinType.LEGENDARY, Material.DIAMOND_BLOCK, 0, "钻石块", 100000),
    ICE_BLOCK(BlockSkinType.LEGENDARY, Material.ICE, 0, "冰", 200000),
    QUARTZ_ORE(BlockSkinType.LEGENDARY, Material.QUARTZ_ORE, 0, "石英矿石", 500000),
    LIGHT_BLUE_BLOCK(BlockSkinType.LEGENDARY, Material.STAINED_GLASS, 3, "浅蓝色染色玻璃", 100000),
    WHITE_GLASS(BlockSkinType.LEGENDARY, Material.STAINED_GLASS, 0, "白色染色玻璃", 100000),
    ORANGE_GLASS(BlockSkinType.LEGENDARY, Material.STAINED_GLASS, 1, "橙色染色玻璃", 100000),
    YELLOW_GLASS(BlockSkinType.LEGENDARY, Material.STAINED_GLASS, 4, "黄色染色玻璃", 100000),
    MAGENTA_GLASS(BlockSkinType.LEGENDARY, Material.STAINED_GLASS, 2, "品红色染色玻璃", 100000),
    PINK_GLASS(BlockSkinType.LEGENDARY, Material.STAINED_GLASS, 6, "紫色染色玻璃", 100000),
    RED_GLASS(BlockSkinType.LEGENDARY, Material.STAINED_GLASS, 14, "红色染色玻璃", 100000),
    SNOW_BLOCK(BlockSkinType.LEGENDARY, Material.SNOW_BLOCK, 0, "雪", 100000),
    // 限定
    REDSANDBLOCK(BlockSkinType.SPECIAL, Material.RED_SANDSTONE, 0, "红砂石", 0),
    REDSANDBLOCK_2(BlockSkinType.SPECIAL, Material.RED_SANDSTONE, 1, "錾制红砂石", 0),
    REDSANDBLOCK_3(BlockSkinType.SPECIAL, Material.RED_SANDSTONE, 2, "平滑錾制红砂石", 0),


    DEFAULT(BlockSkinType.COMMON, Material.SANDSTONE, 0, "沙石", 0);


    companion object {
        val showInInventory = listOf(
            10,11,12,13,14,15,16,
            19,20,21,22,23,24,25,
            28,29,30,31,32,33,34,
            37,38,39,40,41,42,43,
        )
    }

}