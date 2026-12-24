package net.wildernessbound.backup;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import net.wildernessbound.WildernessBoundPlugin;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * "All save update": zips every world (and plugin data) on a timer and
 * on demand with /wbackup. Runs off the main thread - the server first
 * does a full save, the zip is created one tick later asynchronously.
 */
public final class BackupManager {

    private final WildernessBoundPlugin plugin;
    private BukkitRunnable task;

    public BackupManager(WildernessBoundPlugin plugin) {
        this.plugin = plugin;
    }

    public void start() {
        if (!plugin.getConfig().getBoolean("backup.enabled", true)) {
            return;
        }
        long minutes = Math.max(1, plugin.getConfig().getInt("backup.interval-minutes", 30));
        long period = minutes * 60L * 20L;
        task = new BukkitRunnable() {
            @Override
            public void run() {
                startBackup(plugin.getServer().getConsoleSender());
            }
        };
        task.runTaskTimer(plugin, period, period);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    /** Flush the world to disk, then zip asynchronously one tick later. */
    public void startBackup(CommandSender sender) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "save-all flush");
        plugin.getServer().getScheduler().runTask(plugin, () ->
            plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
                try {
                    Path zip = createZip();
                    pruneOld();
                    plugin.getServer().getScheduler().runTask(plugin, () -> {
                        sender.sendMessage(net.kyori.adventure.text.Component.text(
                            "Backup created: " + zip.getFileName(),
                            net.kyori.adventure.text.format.NamedTextColor.GREEN));
                    });
                } catch (IOException e) {
                    plugin.getLogger().warning("Backup failed: " + e.getMessage());
                }
            }));
    }

    private Path createZip() throws IOException {
        File root = plugin.getServer().getWorldContainer();
        Path backupDir = root.toPath().resolve("backups");
        Files.createDirectories(backupDir);

        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        Path zipPath = backupDir.resolve("wilderness-backup-" + stamp + ".zip");

        List<String> worlds = plugin.getConfig().getStringList("backup.worlds");
        List<Path> sources = new ArrayList<>();
        for (String world : worlds) {
            Path dir = root.toPath().resolve(world);
            if (Files.isDirectory(dir)) {
                sources.add(dir);
            }
        }
        Path pluginData = plugin.getDataFolder().toPath();
        if (Files.isDirectory(pluginData)) {
            sources.add(pluginData);
        }

        try (OutputStream fos = Files.newOutputStream(zipPath);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            for (Path source : sources) {
                Path base = source.getParent();
                try (Stream<Path> walk = Files.walk(source)) {
                    for (Path path : (Iterable<Path>) walk::iterator) {
                        if (Files.isRegularFile(path)) {
                            String entryName = base.relativize(path).toString().replace(File.separatorChar, '/');
                            zos.putNextEntry(new ZipEntry(entryName));
                            Files.copy(path, zos);
                            zos.closeEntry();
                        }
                    }
                }
            }
        }
        return zipPath;
    }

    private void pruneOld() {
        int keep = Math.max(1, plugin.getConfig().getInt("backup.keep", 12));
        Path backupDir = plugin.getServer().getWorldContainer().toPath().resolve("backups");
        try (Stream<Path> walk = Files.list(backupDir)) {
            List<Path> zips = walk
                .filter(p -> p.getFileName().toString().startsWith("wilderness-backup-")
                    && p.getFileName().toString().endsWith(".zip"))
                .sorted(Comparator.comparingLong(p -> p.toFile().lastModified()))
                .collect(java.util.stream.Collectors.toList());
            int excess = zips.size() - keep;
            for (int i = 0; i < excess; i++) {
                Files.deleteIfExists(zips.get(i));
            }
        } catch (IOException e) {
            plugin.getLogger().warning("Could not prune old backups: " + e.getMessage());
        }
    }

    /** Online players trigger the async part without needing a message. */
    public void backupFor(Player player) {
        startBackup(player);
    }
}
