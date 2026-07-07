package plant.growth.com.listener;

import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import plant.growth.com.crop.CropType;
import plant.growth.com.tracker.CropTracker;

public class CropInteractionListener implements Listener {

    private final CropTracker cropTracker;

    public CropInteractionListener(CropTracker cropTracker) {
        this.cropTracker = cropTracker;
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (event.isCancelled()) return;

        Block block = event.getBlock();
        CropType type = CropType.fromMaterial(block.getType());
        if (type != null && type.hasTimer()) {
            cropTracker.track(block);
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled()) return;

        Block block = event.getBlock();
        CropType type = CropType.fromMaterial(block.getType());
        if (type != null && type.hasTimer()) {
            cropTracker.untrack(block);
        }
    }
}
