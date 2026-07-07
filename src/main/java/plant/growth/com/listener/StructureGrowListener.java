package plant.growth.com.listener;

import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.StructureGrowEvent;
import plant.growth.com.crop.CropManager;
import plant.growth.com.crop.CropType;

public class StructureGrowListener implements Listener {

    private final CropManager cropManager;

    public StructureGrowListener(CropManager cropManager) {
        this.cropManager = cropManager;
    }

    @EventHandler
    public void onStructureGrow(StructureGrowEvent event) {
        if (event.isCancelled()) return;

        Block block = event.getLocation().getBlock();
        CropType sapling = CropType.fromMaterial(block.getType());

        if (sapling == null || sapling.hasTimer()) return;

        if (!cropManager.canGrow(block, sapling)) {
            event.setCancelled(true);
        }
    }
}
