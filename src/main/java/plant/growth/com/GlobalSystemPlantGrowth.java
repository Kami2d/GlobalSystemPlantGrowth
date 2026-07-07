package plant.growth.com;

import org.bukkit.plugin.java.JavaPlugin;
import plant.growth.com.config.ConfigManager;
import plant.growth.com.crop.CropManager;
import plant.growth.com.listener.CropGrowListener;
import plant.growth.com.listener.CropInteractionListener;
import plant.growth.com.listener.StructureGrowListener;
import plant.growth.com.tracker.CropTracker;

public class GlobalSystemPlantGrowth extends JavaPlugin {

    private static GlobalSystemPlantGrowth instance;
    private ConfigManager configManager;
    private CropManager cropManager;
    private CropTracker cropTracker;

    @Override
    public void onEnable() {
        instance = this;

        configManager = new ConfigManager(this);
        configManager.load();

        cropManager = new CropManager(configManager);

        cropTracker = new CropTracker(this, configManager, cropManager);
        cropTracker.start();

        getServer().getPluginManager().registerEvents(new CropGrowListener(cropTracker, cropManager), this);
        getServer().getPluginManager().registerEvents(new CropInteractionListener(cropTracker), this);
        getServer().getPluginManager().registerEvents(new StructureGrowListener(cropManager), this);

        getLogger().info(getDescription().getName() + " enabled!");
    }

    @Override
    public void onDisable() {
        if (cropTracker != null) {
            cropTracker.stop();
        }
        getLogger().info(getDescription().getName() + " disabled!");
    }

    public static GlobalSystemPlantGrowth getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public CropManager getCropManager() {
        return cropManager;
    }
}
