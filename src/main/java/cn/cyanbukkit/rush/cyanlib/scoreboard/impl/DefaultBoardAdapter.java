package cn.cyanbukkit.rush.cyanlib.scoreboard.impl;


import cn.cyanbukkit.rush.cyanlib.scoreboard.BoardAdapter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;


public class DefaultBoardAdapter implements BoardAdapter {

    @Override
    public String getTitle() {
        return "qwq";
    }

    @Override
    public List<String> getStrings(Player p) {
        return Arrays.asList("qwq");
    }


}
