package cn.cyanbukkit.rush.cyanlib.launcher;

import cn.cyanbukkit.rush.RushBed;
import cn.cyanbukkit.rush.cyanlib.inventory.SmartInvsPlugin;
import cn.cyanbukkit.rush.cyanlib.loader.KotlinBootstrap;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * 嵌套框架
 */

public class CyanPluginLauncher extends JavaPlugin {

    public static CyanPluginLauncher cyanPlugin;

    public CyanPluginLauncher() {
        cyanPlugin = this;
        KotlinBootstrap.init();
        JavaHandle.getJavaVersionToDownloadHikaricp();
        KotlinBootstrap.loadDepend("com.alibaba", "fastjson","2.0.57");
        KotlinBootstrap.loadDepend("com.alibaba.fastjson2", "fastjson2","2.0.57");
        KotlinBootstrap.loadDepend("com.alibaba.fastjson2", "fastjson2-extension","2.0.57");
    }


    @Override
    public void onLoad() {
    }


    @Override
    public void onEnable() {
        new SmartInvsPlugin().onEnable(this); // 写GUI必要的加载入口
        RushBed.INSTANCE.onEnable(); // 写GUI必要的加载入口
    }

    @Override
    public void onDisable() {
        RushBed.INSTANCE.onDisable();
    }



}