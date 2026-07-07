package plant.growth.com.tracker;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Display;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.TextDisplay;
import plant.growth.com.GlobalSystemPlantGrowth;
import plant.growth.com.config.ConfigManager;
import plant.growth.com.crop.CropManager;
import plant.growth.com.crop.CropType;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CropTracker implements Runnable {

    private final GlobalSystemPlantGrowth plugin;
    private final ConfigManager configManager;
    private final CropManager cropManager;
    private final Map<Location, TrackedCrop> crops = new ConcurrentHashMap<>();
    private int taskId = -1;

    private static class TrackedCrop {
        final CropType type;
        int elapsedTime;
        boolean fullyGrown;
        boolean lastTickCouldGrow;
        TextDisplay hologram;

        TrackedCrop(CropType type) {
            this.type = type;
            this.elapsedTime = 0;
            this.fullyGrown = false;
            this.lastTickCouldGrow = true;
        }
    }

    public CropTracker(GlobalSystemPlantGrowth plugin, ConfigManager configManager, CropManager cropManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.cropManager = cropManager;
    }

    public void start() {
        taskId = Bukkit.getScheduler().runTaskTimer(plugin, this, 0L, 20L).getTaskId();
    }

    public void stop() {
        if (taskId != -1) {
            Bukkit.getScheduler().cancelTask(taskId);
            taskId = -1;
        }
        for (TrackedCrop crop : crops.values()) {
            if (crop.hologram != null && !crop.hologram.isDead()) {
                crop.hologram.remove();
            }
        }
        crops.clear();
    }

    public void track(Block block) {
        CropType type = CropType.fromMaterial(block.getType());
        if (type == null) return;

        Location loc = block.getLocation();
        if (crops.containsKey(loc)) return;

        TrackedCrop crop = new TrackedCrop(type);
        crop.hologram = createHologram(block);
        crops.put(loc, crop);
    }

    public void untrack(Block block) {
        Location loc = block.getLocation();
        TrackedCrop crop = crops.remove(loc);
        if (crop != null && crop.hologram != null && !crop.hologram.isDead()) {
            crop.hologram.remove();
        }
    }

    public boolean isTracked(Block block) {
        return crops.containsKey(block.getLocation());
    }

    public void resetTimer(Block block) {
        Location loc = block.getLocation();
        TrackedCrop crop = crops.get(loc);
        if (crop != null) {
            crop.elapsedTime = 0;
        }
    }

    @Override
    public void run() {
        Iterator<Map.Entry<Location, TrackedCrop>> it = crops.entrySet().iterator();

        while (it.hasNext()) {
            Map.Entry<Location, TrackedCrop> entry = it.next();
            Location loc = entry.getKey();
            TrackedCrop crop = entry.getValue();
            Block block = loc.getBlock();

            if (!block.getChunk().isLoaded()) continue;

            if (block.getType() != crop.type.getMaterial()) {
                removeHologram(crop.hologram);
                it.remove();
                continue;
            }

            if (isFullyGrown(block)) {
                if (!crop.fullyGrown) {
                    crop.fullyGrown = true;
                    updateHologram(crop.hologram, "§a✔");
                }
                continue;
            }
            crop.fullyGrown = false;

            boolean canGrow = cropManager.canGrow(block, crop.type);

            if (canGrow) {
                int stageTime = configManager.getTimerStageTime();
                crop.elapsedTime++;

                if (crop.elapsedTime >= stageTime) {
                    advanceCrop(block);
                    crop.elapsedTime = 0;

                    loc.getWorld().spawnParticle(Particle.HAPPY_VILLAGER,
                            loc.clone().add(0.5, 0.5, 0.5), 3, 0.3, 0.3, 0.3, 0.01);

                    if (isFullyGrown(block)) {
                        crop.fullyGrown = true;
                        updateHologram(crop.hologram, "§a✔");
                    } else {
                        updateHologram(crop.hologram, stageTime + "s");
                    }
                } else {
                    int remaining = Math.max(0, stageTime - crop.elapsedTime);
                    if (remaining > 0) {
                        int seconds = remaining;
                        int minutes = seconds / 60;
                        seconds %= 60;
                        String text = minutes > 0 ? minutes + "m" + seconds + "s" : seconds + "s";
                        updateHologram(crop.hologram, text);
                    } else {
                        updateHologram(crop.hologram, "0s");
                    }
                }

                if (!crop.lastTickCouldGrow) {
                    crop.lastTickCouldGrow = true;
                }
            } else {
                if (crop.lastTickCouldGrow) {
                    crop.lastTickCouldGrow = false;
                    loc.getWorld().spawnParticle(Particle.SMOKE,
                            loc.clone().add(0.5, 0.5, 0.5), 5, 0.3, 0.3, 0.3, 0.01);
                }
            }
        }
    }

    private boolean isFullyGrown(Block block) {
        BlockData data = block.getBlockData();
        if (data instanceof Ageable ageable) {
            return ageable.getAge() >= ageable.getMaximumAge();
        }
        return false;
    }

    private void advanceCrop(Block block) {
        BlockData data = block.getBlockData();
        if (data instanceof Ageable ageable) {
            int newAge = Math.min(ageable.getAge() + 1, ageable.getMaximumAge());
            ageable.setAge(newAge);
            block.setBlockData(data);
        }
    }

    private TextDisplay createHologram(Block block) {
        Location loc = block.getLocation().add(0.5, 1.0, 0.5);
        TextDisplay display = (TextDisplay) block.getWorld().spawnEntity(loc, EntityType.TEXT_DISPLAY);
        display.setText("0s");
        display.setBillboard(Display.Billboard.CENTER);
        display.setSeeThrough(true);
        display.setDefaultBackground(false);
        display.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
        display.setPersistent(false);
        return display;
    }

    private void updateHologram(TextDisplay display, String text) {
        if (display != null && !display.isDead()) {
            display.setText(text);
        }
    }

    private void removeHologram(TextDisplay display) {
        if (display != null && !display.isDead()) {
            display.remove();
        }
    }
}
