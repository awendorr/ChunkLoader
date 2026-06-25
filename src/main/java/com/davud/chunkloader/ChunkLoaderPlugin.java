package com.davud.chunkloader;

import com.davud.chunkloader.commands.ChunkLoaderCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class ChunkLoaderPlugin extends JavaPlugin {

    private DataManager dataManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        dataManager = new DataManager(this);
        
        // Sunucu başladığında kaydedilmiş tüm chunkları yükle
        dataManager.applyForceLoadedChunks();

        getCommand("chunkloader").setExecutor(new ChunkLoaderCommand(this));

        getLogger().info("ChunkLoader aktif edildi!");
    }

    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.saveData();
        }
        getLogger().info("ChunkLoader devre dışı bırakıldı!");
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public String getMessage(String path) {
        String msg = getConfig().getString("messages." + path);
        if (msg == null) return "Message not found: " + path;
        return msg.replace("&", "§"); // in case someone uses & instead of § in config
    }
}
