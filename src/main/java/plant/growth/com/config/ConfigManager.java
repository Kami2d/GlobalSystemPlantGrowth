package plant.growth.com.config;

import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import plant.growth.com.crop.CropType;

import java.util.ArrayList;
import java.util.List;

public class ConfigManager {

    private final JavaPlugin plugin;
    private FileConfiguration config;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    public List<Biome> getValidBiomes(CropType crop) {
        String path = "biomes." + crop.name();
        if (!config.contains(path)) {
            return crop.getDefaultBiomes();
        }
        List<String> names = config.getStringList(path);
        List<Biome> biomes = new ArrayList<>();
        for (String name : names) {
            try {
                biomes.add(Biome.valueOf(name.toUpperCase()));
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid biome in config: " + name);
            }
        }
        return biomes;
    }

    public int getMinY() {
        return config.getInt("altitude.minY", 63);
    }

    public int getMaxY() {
        return config.getInt("altitude.maxY", 120);
    }

    public boolean isGreenhouseEnabled() {
        return config.getBoolean("greenhouse.enabled", true);
    }

    public Material getGreenhouseBlock() {
        String blockName = config.getString("greenhouse.block", "SHROOMLIGHT");
        try {
            return Material.valueOf(blockName.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Material.SHROOMLIGHT;
        }
    }

    public int getGreenhouseRadius() {
        return config.getInt("greenhouse.radius", 5);
    }

    public boolean isSunlightRequired() {
        return config.getBoolean("settings.require_sunlight", true);
    }

    public boolean isDayCycleEnabled() {
        return config.getBoolean("settings.enable_day_cycle", true);
    }

    public boolean isTimerEnabled() {
        return config.getBoolean("timer.enabled", true);
    }

    public int getTimerStageTime() {
        return Math.max(1, config.getInt("timer.stage_time", 30));
    }

    public FileConfiguration getRawConfig() {
        return config;
    }
}
