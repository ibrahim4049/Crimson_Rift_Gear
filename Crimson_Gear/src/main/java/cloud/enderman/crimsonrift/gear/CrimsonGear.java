package cloud.enderman.crimsonrift.gear;

import net.kyori.adventure.text.Component;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class CrimsonGear extends JavaPlugin {

    private GearManager gearManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.gearManager = new GearManager(this);

        getServer().getPluginManager().registerEvents(new AbilityListener(this, gearManager), this);

        var cmd = getCommand("crimsongear");
        if (cmd != null) {
            GearCommands executor = new GearCommands(this, gearManager);
            cmd.setExecutor(executor);
            cmd.setTabCompleter(executor);
        }

        getLogger().info("CrimsonGear enabled (Paper 1.21.11 | Ultra-Lightweight PDC Engine)");
    }

    @Override
    public void onDisable() {
        if (gearManager != null) {
            gearManager.clearCooldowns();
        }
    }

    public GearManager getGearManager() {
        return gearManager;
    }

    public boolean isWorldDisabled(String worldName) {
        List<String> disabled = getConfig().getStringList("settings.disabled-worlds");
        for (String w : disabled) {
            if (w.equalsIgnoreCase(worldName)) return true;
        }
        return false;
    }

    public String rawMsg(String key) {
        return getConfig().getString("messages." + key, "");
    }

    public Component msg(String key) {
        return ColorUtil.color(rawMsg("prefix") + rawMsg(key));
    }
}
