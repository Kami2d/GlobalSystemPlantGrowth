package plant.growth.com.altitude;

import org.bukkit.block.Block;
import plant.growth.com.config.ConfigManager;

public class AltitudeManager {

    private final ConfigManager configManager;

    public AltitudeManager(ConfigManager configManager) {
        this.configManager = configManager;
    }

    public boolean isValidAltitude(Block block) {
        int y = block.getY();
        int minY = configManager.getMinY();
        int maxY = configManager.getMaxY();
        return y >= minY && y <= maxY;
    }
}
