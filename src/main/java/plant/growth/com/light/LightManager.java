package plant.growth.com.light;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import plant.growth.com.config.ConfigManager;

public class LightManager {

    private final ConfigManager configManager;

    public LightManager(ConfigManager configManager) {
        this.configManager = configManager;
    }

    public boolean hasSunlight(Block block) {
        World world = block.getWorld();

        if (configManager.isDayCycleEnabled() && !isDaytime(world)) {
            return false;
        }

        if (aboveBlocked(block)) {
            return false;
        }

        return hasSkyLight(block);
    }

    public boolean hasGreenhouseLight(Block block) {
        if (!configManager.isGreenhouseEnabled()) {
            return false;
        }
        return hasGreenhouseBlockNearby(block);
    }

    private boolean isDaytime(World world) {
        long time = world.getTime();
        return time >= 0 && time < 12000;
    }

    private boolean hasSkyLight(Block block) {
        return block.getLightFromSky() > 0;
    }

    private boolean aboveBlocked(Block block) {
        int x = block.getX();
        int z = block.getZ();
        int maxY = block.getWorld().getMaxHeight();

        for (int y = block.getY() + 1; y <= maxY; y++) {
            Block above = block.getWorld().getBlockAt(x, y, z);
            if (!above.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private boolean hasGreenhouseBlockNearby(Block block) {
        int radius = configManager.getGreenhouseRadius();

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    if (block.getRelative(x, y, z).getType() == Material.SHROOMLIGHT) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
