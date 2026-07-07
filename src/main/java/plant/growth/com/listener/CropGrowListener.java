package plant.growth.com.listener;

import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockGrowEvent;
import plant.growth.com.crop.CropManager;
import plant.growth.com.crop.CropType;
import plant.growth.com.tracker.CropTracker;

public class CropGrowListener implements Listener {

    private final CropTracker cropTracker;
    private final CropManager cropManager;

    public CropGrowListener(CropTracker cropTracker, CropManager cropManager) {
        this.cropTracker = cropTracker;
        this.cropManager = cropManager;
    }

    @EventHandler
    public void onBlockGrow(BlockGrowEvent event) {
        Block block = event.getBlock();
        CropType crop = CropType.fromMaterial(block.getType());

        if (crop == null || !crop.hasTimer()) return;

        if (!cropTracker.isTracked(block)) {
            cropTracker.track(block);
        }

        if (!cropManager.canGrow(block, crop)) {
            event.setCancelled(true);
            return;
        }

        cropTracker.resetTimer(block);
    }
}
