package plant.growth.com.biome;

import org.bukkit.block.Biome;
import plant.growth.com.config.ConfigManager;
import plant.growth.com.crop.CropType;

import java.util.List;

public class BiomeManager {

    private final ConfigManager configManager;

    public BiomeManager(ConfigManager configManager) {
        this.configManager = configManager;
    }

    public boolean isValidBiome(CropType crop, Biome biome) {
        List<Biome> validBiomes = configManager.getValidBiomes(crop);
        return validBiomes.contains(biome);
    }
}
