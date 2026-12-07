package net.torosamy.torosamyWife.config;

import net.torosamy.torosamyCore.config.IConfigManage;

import java.util.ArrayList;
import java.util.List;

public class MainConfig implements IConfigManage {
    public List<String> disableSummonWorld = new ArrayList<>();
    public Integer volume = 1;
    public Integer pitch = 1;
    public Integer teleportDistance = 16;
    public Integer moveSpeed = 1;
    public Integer stopDistance = 3;
}
