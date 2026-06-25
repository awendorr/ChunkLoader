package com.davud.chunkloader;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class DataManager {

    private final ChunkLoaderPlugin plugin;
    private File dataFile;
    private FileConfiguration dataConfig;

    // UUID -> List of Chunk Info (WorldName;X;Z)
    private final Map<UUID, List<String>> playerChunks = new HashMap<>();

    public DataManager(ChunkLoaderPlugin plugin) {
        this.plugin = plugin;
        saveDefaultConfig();
        loadData();
    }

    private void saveDefaultConfig() {
        if (dataFile == null) {
            dataFile = new File(plugin.getDataFolder(), "data.yml");
        }
        if (!dataFile.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    public void loadData() {
        playerChunks.clear();
        if (dataConfig.contains("players")) {
            for (String uuidStr : dataConfig.getConfigurationSection("players").getKeys(false)) {
                UUID uuid = UUID.fromString(uuidStr);
                List<String> chunks = dataConfig.getStringList("players." + uuidStr);
                playerChunks.put(uuid, new ArrayList<>(chunks));
            }
        }
    }

    public void saveData() {
        dataConfig.set("players", null); // clear old data
        for (Map.Entry<UUID, List<String>> entry : playerChunks.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                dataConfig.set("players." + entry.getKey().toString(), entry.getValue());
            }
        }
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<String> getPlayerChunks(UUID uuid) {
        return playerChunks.getOrDefault(uuid, new ArrayList<>());
    }

    public void addChunk(UUID uuid, String worldName, int x, int z) {
        List<String> chunks = getPlayerChunks(uuid);
        String chunkStr = worldName + ";" + x + ";" + z;
        if (!chunks.contains(chunkStr)) {
            chunks.add(chunkStr);
            playerChunks.put(uuid, chunks);
            saveData();
        }
    }

    public void removeChunk(UUID uuid, String worldName, int x, int z) {
        List<String> chunks = getPlayerChunks(uuid);
        String chunkStr = worldName + ";" + x + ";" + z;
        if (chunks.remove(chunkStr)) {
            playerChunks.put(uuid, chunks);
            saveData();
        }
    }

    public boolean hasChunk(UUID uuid, String worldName, int x, int z) {
        String chunkStr = worldName + ";" + x + ";" + z;
        return getPlayerChunks(uuid).contains(chunkStr);
    }

    // Force loads all chunks on server start
    public void applyForceLoadedChunks() {
        for (List<String> chunks : playerChunks.values()) {
            for (String chunkStr : chunks) {
                String[] parts = chunkStr.split(";");
                if (parts.length == 3) {
                    World world = Bukkit.getWorld(parts[0]);
                    if (world != null) {
                        int x = Integer.parseInt(parts[1]);
                        int z = Integer.parseInt(parts[2]);
                        world.setChunkForceLoaded(x, z, true);
                    }
                }
            }
        }
    }
}
