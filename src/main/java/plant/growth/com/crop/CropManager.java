package plant.growth.com.crop;

import org.bukkit.block.Block;
import plant.growth.com.altitude.AltitudeManager;
import plant.growth.com.biome.BiomeManager;
import plant.growth.com.config.ConfigManager;
import plant.growth.com.light.LightManager;

public class CropManager {

    private final BiomeManager biomeManager;
    private final LightManager lightManager;
    private final AltitudeManager altitudeManager;

    public CropManager(ConfigManager configManager) {
        this.biomeManager = new BiomeManager(configManager);
        this.lightManager = new LightManager(configManager);
        this.altitudeManager = new AltitudeManager(configManager);
    }

    public boolean canGrow(Block block, CropType crop) {
        if (crop == null) return true;

        if (!biomeManager.isValidBiome(crop, block.getBiome())) return false;

        if (!altitudeManager.isValidAltitude(block)) return false;

        if (lightManager.hasSunlight(block)) return true;

        return lightManager.hasGreenhouseLight(block);
    }
}
