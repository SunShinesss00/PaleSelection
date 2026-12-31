package ru.paledesire.paleselection;

import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.world.World;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class PaleSelection extends JavaPlugin implements Listener {

    private static final double PARTICLE_STEP = 0.75D;
    private static final int MAX_POINTS_PER_EDGE = 160;
    private static final long UPDATE_PERIOD_TICKS = 3L;

    private BukkitTask particleTask;

    @Override
    public void onEnable() {
        if (Bukkit.getPluginManager().getPlugin("WorldEdit") == null) {
            getLogger().severe("WorldEdit was not found. PaleSelection will be disabled.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        Bukkit.getPluginManager().registerEvents(this, this);
        particleTask = Bukkit.getScheduler().runTaskTimer(
                this, this::updateOutlines, 1L, UPDATE_PERIOD_TICKS
        );

        getLogger().info("PaleSelection enabled.");
    }

    @Override
    public void onDisable() {
        if (particleTask != null) {
            particleTask.cancel();
        }
    }

    /*
     * Block WorldEdit selection/edit commands for non-OP players.
     * OP players keep using the normal WorldEdit commands.
     */
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (player.isOp()) {
            return;
        }

        String message = event.getMessage().toLowerCase(java.util.Locale.ROOT).trim();
        boolean worldEditCommand = message.startsWith("//")
                || message.equals("/we")
                || message.startsWith("/we ")
                || message.equals("/worldedit")
                || message.startsWith("/worldedit ")
                || message.startsWith("/worldedit:");

        if (worldEditCommand) {
            event.setCancelled(true);
            player.sendMessage("§cТолько оператор сервера может использовать WorldEdit.");
        }
    }

    /*
     * The default WorldEdit wand is a wooden axe. This also prevents
     * non-OP players from setting selection points with the default wand.
     */
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onWandUse(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        if (player.isOp()
                || event.getHand() != EquipmentSlot.HAND
                || event.getItem() == null
                || event.getItem().getType() != Material.WOODEN_AXE) {
            return;
        }

        Action action = event.getAction();
        if (action == Action.LEFT_CLICK_BLOCK
                || action == Action.RIGHT_CLICK_BLOCK
                || action == Action.LEFT_CLICK_AIR
                || action == Action.RIGHT_CLICK_AIR) {
            event.setCancelled(true);
        }
    }

    private void updateOutlines() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.isOnline() || !player.isOp()) {
                continue;
            }

            try {
                com.sk89q.worldedit.entity.Player actor = BukkitAdapter.adapt(player);
                LocalSession session = WorldEdit.getInstance()
                        .getSessionManager()
                        .get(actor);

                World selectionWorld = session.getSelectionWorld();
                if (selectionWorld == null
                        || !selectionWorld.equals(BukkitAdapter.adapt(player.getWorld()))) {
                    continue;
                }

                Region region = session.getSelection(selectionWorld);
                drawCuboidOutline(player, region);
            } catch (Exception ignored) {
                // A selection may be incomplete while the player is choosing points.
            }
        }
    }

    private void drawCuboidOutline(Player viewer, Region region) {
        var min = region.getMinimumPoint();
        var max = region.getMaximumPoint();

        double x1 = min.getX();
        double y1 = min.getY();
        double z1 = min.getZ();
        double x2 = max.getX() + 1.0D;
        double y2 = max.getY() + 1.0D;
        double z2 = max.getZ() + 1.0D;

        // Four bottom edges, four top edges and four vertical edges.
        edge(viewer, x1, y1, z1, x2, y1, z1);
        edge(viewer, x1, y1, z2, x2, y1, z2);
        edge(viewer, x1, y2, z1, x2, y2, z1);
        edge(viewer, x1, y2, z2, x2, y2, z2);

        edge(viewer, x1, y1, z1, x1, y2, z1);
        edge(viewer, x2, y1, z1, x2, y2, z1);
        edge(viewer, x1, y1, z2, x1, y2, z2);
        edge(viewer, x2, y1, z2, x2, y2, z2);

        edge(viewer, x1, y1, z1, x1, y1, z2);
        edge(viewer, x2, y1, z1, x2, y1, z2);
        edge(viewer, x1, y2, z1, x1, y2, z2);
        edge(viewer, x2, y2, z1, x2, y2, z2);
    }

    private void edge(Player viewer,
                      double x1, double y1, double z1,
                      double x2, double y2, double z2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);

        int points = Math.max(
                1,
                Math.min(MAX_POINTS_PER_EDGE, (int) Math.ceil(length / PARTICLE_STEP))
        );

        Particle.DustOptions redDust =
                new Particle.DustOptions(Color.fromRGB(255, 20, 20), 1.0F);

        for (int i = 0; i <= points; i++) {
            double progress = (double) i / points;
            viewer.spawnParticle(
                    Particle.DUST,
                    x1 + dx * progress,
                    y1 + dy * progress,
                    z1 + dz * progress,
                    1,
                    0.0D, 0.0D, 0.0D,
                    0.0D,
                    redDust
            );
        }
    }
}
