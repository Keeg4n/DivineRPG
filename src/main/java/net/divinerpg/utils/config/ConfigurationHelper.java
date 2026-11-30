package net.divinerpg.utils.config;

import java.io.File;
import java.util.HashMap;

import net.minecraftforge.common.config.Configuration;

public class ConfigurationHelper {

    public static Configuration             cfg;
    private static HashMap<String, Integer> configMap = new HashMap<String, Integer>();

    public static void init(File dir) {
        cfg = new Configuration(new File(dir, "DivineRPG.cfg"));

        cfg.load();
        dimensionInit();
        miscInit();
        cfg.save();
    }

    public static boolean keepLoadingEden, keepLoadingWildwood, keepLoadingApalachia, keepLoadingSkythern, keepLoadingMortum, keepLoadingVethea, keepLoadingArcana, keepLoadingIceika;
    public static boolean canShowOverlay, updateChecker;
    public static boolean generateHuts, generateTrees, generateTar, generateIceikaVillage, generateIceikaSantaHouse, generateIceikaLights, generateIceikaRollumDungeons, generateIceikaArcherDungeons, generateHunger, generateCrypts, generateHive, generatePyramids, generateQuadro, generateKaros, generateRaglok, generateWreck, generateLuna;

    public static int eden, wildwood, apalachia, skythern, mortum, vethea, arcana, iceika;
    public static int edenBiome, wildwoodBiome, apalachiaBiome, skythernBiome, mortumBiome, vetheaBiome, arcanaBiome, iceikaBiome;
    public static int arcanaX, arcanaY;

    public static int ancientEntityDim, theWatcherDim, kingOfScorchersDim, ayeracoHordeDim, twilightDim;

    public static boolean     vetheaInventory;
    public static boolean     startupMessage, devMessage;

    /** Biome IDs DivineRPG has taken in this run. */
    private static final java.util.Set<Integer> biomeIds = new java.util.HashSet<Integer>();

    /**
     * A biome ID from the config, checked against the biomes registered so far. DivineRPG used to write its biome into the slot
     * without looking, overwriting whatever biome another mod had there (or being overwritten): both worlds then got the wrong
     * biome. A taken ID is replaced with the nearest free one above it, written back to the config so it stays the same on the
     * next start (chunks store biome IDs), and logged.
     */
    private static int biomeId(String key, int def) {
        net.minecraftforge.common.config.Property prop = cfg.get("Dimension", key, def);
        int id = prop.getInt();
        net.minecraft.world.biome.BiomeGenBase[] all = net.minecraft.world.biome.BiomeGenBase.getBiomeGenArray();
        if (id >= 0 && id < all.length && all[id] == null && !biomeIds.contains(id)) {
            biomeIds.add(id);
            return id;
        }
        for (int i = 1; i < all.length; i++) {
            int free = (Math.max(id, 0) + i) % all.length;
            if (free == 0 || all[free] != null || biomeIds.contains(free)) continue;
            org.apache.logging.log4j.LogManager.getLogger("DivineRPG").warn("{} {} is taken by {}, using {} (written to the config)", key, id,
                id >= 0 && id < all.length && all[id] != null ? all[id].biomeName : "DivineRPG", free);
            prop.set(free);
            biomeIds.add(free);
            return free;
        }
        throw new IllegalStateException("No free biome ID for " + key);
    }

    public static void dimensionInit() {
        // defaults 170-177: the old 100-107 collided with Biomes O' Plenty biomes and mixed them up; an ID that is
        // already taken when DivineRPG registers its biomes is moved to a free one (biomeId)
        edenBiome = biomeId("Eden biome ID", 170);
        wildwoodBiome = biomeId("Wildwood biome ID", 171);
        apalachiaBiome = biomeId("Apalachia biome ID", 172);
        skythernBiome = biomeId("Skythern biome ID", 173);
        mortumBiome = biomeId("Mortum biome ID", 174);
        vetheaBiome = biomeId("Vethea biome ID", 175);
        arcanaBiome = biomeId("Arcana biome ID", 176);
        iceikaBiome = biomeId("Iceika biome ID", 177);

        eden = cfg.get("Dimension", "Eden dimension ID", 50).getInt();
        wildwood = cfg.get("Dimension", "Wildwood dimension ID", 51).getInt();
        apalachia = cfg.get("Dimension", "Apalachia dimension ID", 52).getInt();
        skythern = cfg.get("Dimension", "Skythern dimension ID", 53).getInt();
        mortum = cfg.get("Dimension", "Mortum dimension ID", 54).getInt();
        vethea = cfg.get("Dimension", "Vethea dimension ID", 55).getInt();
        arcana = cfg.get("Dimension", "Arcana dimension ID", 56).getInt();
        iceika = cfg.get("Dimension", "Iceika dimension ID", 57).getInt();

        keepLoadingEden = cfg.get("Dimension", "Keep loading Eden", false).getBoolean(true);
        keepLoadingWildwood = cfg.get("Dimension", "Keep loading The Wildwood", false).getBoolean(true);
        keepLoadingApalachia = cfg.get("Dimension", "Keep loading Apalachia", false).getBoolean(true);
        keepLoadingSkythern = cfg.get("Dimension", "Keep loading Skythern", false).getBoolean(true);
        keepLoadingMortum = cfg.get("Dimension", "Keep loading Mortum", false).getBoolean(true);
        keepLoadingVethea = cfg.get("Dimension", "Keep loading Vethea", false).getBoolean(true);
        keepLoadingArcana = cfg.get("Dimension", "Keep loading Arcana", false).getBoolean(true);
        keepLoadingIceika = cfg.get("Dimension", "Keep loading Iceika", false).getBoolean(true);

        vetheaInventory = cfg.get("Vethea Inventory", "Enable Vethea-exclusive inventory system", true).getBoolean(true);
    }

    public static void miscInit() {
        generateHuts = cfg.get("Overworld Worldgen", "Generate livestock merchant huts in the Overworld?", true).getBoolean(true);
        generateTrees = cfg.get("Overworld Worldgen", "Generate divine trees in the Overworld?", true).getBoolean(true);
        generateTar = cfg.get("Overworld Worldgen", "Generate tar lakes in the Overworld?", true).getBoolean(true);

        generateIceikaLights = cfg.get("Iceika Worldgen", "Generate lights in Iceika?", true).getBoolean(true);
        generateIceikaVillage = cfg.get("Iceika Worldgen", "Generate workshop houses in Iceika?", true).getBoolean(true);
        generateIceikaSantaHouse = cfg.get("Iceika Worldgen", "Generate a rare 'Santa's House' in Iceika?", true).getBoolean(true);
        generateIceikaRollumDungeons = cfg.get("Iceika Worldgen", "Generate Rollum dungeons in Iceika?", true).getBoolean(true);
        generateIceikaArcherDungeons = cfg.get("Iceika Worldgen", "Generate Archer dungeons in Iceika?", true).getBoolean(true);

        generateHunger = cfg.get("Vethea Worldgen", "Generate Floating Villages in Vethea?", true).getBoolean(true);
        generateCrypts = cfg.get("Vethea Worldgen", "Generate Crypts in Vethea?", true).getBoolean(true);
        generateHive = cfg.get("Vethea Worldgen", "Generate Hive Nests in Vethea?", true).getBoolean(true);
        generatePyramids = cfg.get("Vethea Worldgen", "Generate Pyramids in Vethea?", true).getBoolean(true);
        generateQuadro = cfg.get("Vethea Worldgen", "Generate Quadrotic Posts in Vethea?", true).getBoolean(true);
        generateKaros = cfg.get("Vethea Worldgen", "Generate Karos Madhouses in Vethea?", true).getBoolean(true);
        generateRaglok = cfg.get("Vethea Worldgen", "Generate Raglok Chambers in Vethea?", true).getBoolean(true);
        generateWreck = cfg.get("Vethea Worldgen", "Generate Wreck Halls in Vethea?", true).getBoolean(true);
        generateLuna = cfg.get("Vethea Worldgen", "Generate Evergardens in Vethea?", true).getBoolean(true);

        canShowOverlay = cfg.get("GUI", "Can show overlay in top left corner or debug screen", true).getBoolean(true);
        arcanaX = cfg.get("GUI", "Arcana Bar X", 111).getInt();
        arcanaY = cfg.get("GUI", "Arcana Bar Y", 18).getInt();
        startupMessage = cfg.get("GUI", "Enable a special Thank-You message for installing Divine RPG upon entering a world", true).getBoolean(true);
        devMessage = cfg.get("GUI", "Enable a special message for devs upon entering a world", true).getBoolean(true);
        updateChecker = cfg.get("Updates", "Check For Updates", true).getBoolean(true);

        ancientEntityDim = cfg.get("Bosses", "Dimension ID the Ancient Entity can be summoned in (Default is the Overworld)", 0).getInt();
        theWatcherDim = cfg.get("Bosses", "Dimension ID the Watcher can be summoned in (Default is the Nether)", -1).getInt();
        kingOfScorchersDim = cfg.get("Bosses", "Dimension ID the King Of Scorchers can be summoned in (Default is the Nether)", -1).getInt();
        ayeracoHordeDim = cfg.get("Bosses", "Dimension ID the Ayeraco Horde can be summoned in (Default is the End)", 1).getInt();
        twilightDim = cfg.get("Bosses", "Dimension ID the Twilight Bosses can be summoned in (Default is Mortum)", 54).getInt();
    }

    public static int getConfig(String name) {
        return configMap.get(name);
    }
}
