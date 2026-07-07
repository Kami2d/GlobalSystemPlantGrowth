package plant.growth.com.crop;

import org.bukkit.Material;
import org.bukkit.block.Biome;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public enum CropType {

    WHEAT(Material.WHEAT, true, Biome.PLAINS, Biome.SAVANNA),
    SWEET_BERRIES(Material.SWEET_BERRY_BUSH, true, Biome.TAIGA, Biome.SNOWY_TAIGA),
    CARROT(Material.CARROTS, true, Biome.DESERT, Biome.SAVANNA, Biome.BADLANDS, Biome.SUNFLOWER_PLAINS),
    POTATO(Material.POTATOES, true, Biome.TAIGA, Biome.GROVE, Biome.WINDSWEPT_HILLS, Biome.SUNFLOWER_PLAINS),
    BEETROOT(Material.BEETROOTS, true, Biome.FOREST, Biome.DARK_FOREST, Biome.SUNFLOWER_PLAINS),
    MELON(Material.MELON_STEM, true, Biome.SAVANNA),
    PUMPKIN(Material.PUMPKIN_STEM, true, Biome.SAVANNA),
    SUGAR_CANE(Material.SUGAR_CANE, true, Biome.SWAMP),

    OAK(Material.OAK_SAPLING, false, Biome.FOREST, Biome.FLOWER_FOREST, Biome.DARK_FOREST,
            Biome.PLAINS, Biome.SUNFLOWER_PLAINS, Biome.BIRCH_FOREST, Biome.OLD_GROWTH_BIRCH_FOREST,
            Biome.WINDSWEPT_HILLS, Biome.WINDSWEPT_FOREST, Biome.WINDSWEPT_GRAVELLY_HILLS,
            Biome.SWAMP, Biome.MANGROVE_SWAMP),
    SPRUCE(Material.SPRUCE_SAPLING, false, Biome.TAIGA, Biome.SNOWY_TAIGA,
            Biome.OLD_GROWTH_PINE_TAIGA, Biome.OLD_GROWTH_SPRUCE_TAIGA,
            Biome.GROVE, Biome.WINDSWEPT_FOREST),
    BIRCH(Material.BIRCH_SAPLING, false, Biome.FOREST, Biome.BIRCH_FOREST,
            Biome.OLD_GROWTH_BIRCH_FOREST, Biome.FLOWER_FOREST),
    JUNGLE(Material.JUNGLE_SAPLING, false, Biome.JUNGLE, Biome.SPARSE_JUNGLE, Biome.BAMBOO_JUNGLE),
    ACACIA(Material.ACACIA_SAPLING, false, Biome.SAVANNA, Biome.SAVANNA_PLATEAU, Biome.WINDSWEPT_SAVANNA),
    DARK_OAK(Material.DARK_OAK_SAPLING, false, Biome.DARK_FOREST),
    CHERRY(Material.CHERRY_SAPLING, false, Biome.CHERRY_GROVE),
    MANGROVE(Material.MANGROVE_PROPAGULE, false, Biome.MANGROVE_SWAMP);

    private final Material material;
    private final boolean hasTimer;
    private final List<Biome> defaultBiomes;

    CropType(Material material, boolean hasTimer, Biome... biomes) {
        this.material = material;
        this.hasTimer = hasTimer;
        this.defaultBiomes = Collections.unmodifiableList(Arrays.asList(biomes));
    }

    public Material getMaterial() {
        return material;
    }

    public boolean hasTimer() {
        return hasTimer;
    }

    public List<Biome> getDefaultBiomes() {
        return defaultBiomes;
    }

    public static CropType fromMaterial(Material material) {
        for (CropType type : values()) {
            if (type.material == material) {
                return type;
            }
        }
        return null;
    }
}
