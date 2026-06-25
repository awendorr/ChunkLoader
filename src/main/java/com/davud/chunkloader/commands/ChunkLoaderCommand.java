package com.davud.chunkloader.commands;

import com.davud.chunkloader.ChunkLoaderPlugin;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class ChunkLoaderCommand implements CommandExecutor {

    private final ChunkLoaderPlugin plugin;

    public ChunkLoaderCommand(ChunkLoaderPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Bu komut sadece oyuncular tarafından kullanılabilir.");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("chunkloader.use")) {
            player.sendMessage(plugin.getMessage("no_permission"));
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(plugin.getMessage("invalid_usage"));
            return true;
        }

        String subCommand = args[0].toLowerCase();
        Chunk chunk = player.getLocation().getChunk();
        World world = chunk.getWorld();
        int cx = chunk.getX();
        int cz = chunk.getZ();

        switch (subCommand) {
            case "add":
            case "ekle":
                if (plugin.getDataManager().hasChunk(player.getUniqueId(), world.getName(), cx, cz)) {
                    player.sendMessage(plugin.getMessage("already_loaded"));
                    return true;
                }

                int currentLoaded = plugin.getDataManager().getPlayerChunks(player.getUniqueId()).size();
                int limit = plugin.getConfig().getInt("max-chunks-per-player", 2);

                if (currentLoaded >= limit && !player.hasPermission("chunkloader.bypass")) {
                    String msg = plugin.getMessage("limit_reached").replace("{limit}", String.valueOf(limit));
                    player.sendMessage(msg);
                    return true;
                }

                world.setChunkForceLoaded(cx, cz, true);
                plugin.getDataManager().addChunk(player.getUniqueId(), world.getName(), cx, cz);
                player.sendMessage(plugin.getMessage("chunk_added"));
                break;

            case "remove":
            case "sil":
                if (!plugin.getDataManager().hasChunk(player.getUniqueId(), world.getName(), cx, cz)) {
                    player.sendMessage(plugin.getMessage("not_loaded"));
                    return true;
                }

                world.setChunkForceLoaded(cx, cz, false);
                plugin.getDataManager().removeChunk(player.getUniqueId(), world.getName(), cx, cz);
                player.sendMessage(plugin.getMessage("chunk_removed"));
                break;

            case "list":
            case "liste":
                List<String> chunks = plugin.getDataManager().getPlayerChunks(player.getUniqueId());
                if (chunks.isEmpty()) {
                    player.sendMessage(plugin.getMessage("list_empty"));
                    return true;
                }

                String header = plugin.getMessage("list_header").replace("{count}", String.valueOf(chunks.size()));
                player.sendMessage(header);

                String itemFormat = plugin.getMessage("list_item");
                for (String chunkStr : chunks) {
                    String[] parts = chunkStr.split(";");
                    if (parts.length == 3) {
                        String msg = itemFormat
                                .replace("{world}", parts[0])
                                .replace("{x}", parts[1])
                                .replace("{z}", parts[2]);
                        player.sendMessage(msg);
                    }
                }
                break;

            default:
                player.sendMessage(plugin.getMessage("invalid_usage"));
                break;
        }

        return true;
    }
}
