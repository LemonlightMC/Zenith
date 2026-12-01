package com.lemonlightmc.zenith.commands.context;

import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import com.lemonlightmc.zenith.apis.ChatAPI;
import com.lemonlightmc.zenith.commands.executors.CommandContext;
import com.lemonlightmc.zenith.commands.executors.AbstractCommand;
import com.lemonlightmc.zenith.utils.WorldUtils;

public class BukkitCommandContext extends CommandContext<CommandSender, BukkitCommandContext> {

    private final Player player;
    private Entity entity;
    private Location location;

    public BukkitCommandContext(final AbstractCommand<?, CommandSender, BukkitCommandContext> cmd, final String label,
            final CommandSender sender) {
        super(cmd, label, sender);
        if (sender instanceof final Player player2) {
            this.player = player2;
        } else {
            this.player = null;
        }
        this.location = WorldUtils.getLocation(sender);
        this.entity = WorldUtils.getEntity(sender);
    }

    public BukkitCommandContext(final AbstractCommand<?, CommandSender, BukkitCommandContext> cmd, final String label,
            final CommandSender sender,
            final Player player) {
        super(cmd, label, sender);
        if (player != null) {
            this.player = player;
        } else if (sender instanceof final Player player2) {
            this.player = player2;
        } else {
            this.player = null;
        }
    }

    public static BukkitCommandContext create(final AbstractCommand<?, CommandSender, BukkitCommandContext> cmd,
            final String label, final CommandSender sender) {
        return new BukkitCommandContext(cmd, label, sender);
    }

    @Override
    public boolean hasPermission(final String perm) {
        return perm != null && sender.hasPermission(perm);
    }

    @Override
    public BukkitCommandContext copyFor(final CommandSender newSender) {
        return new BukkitCommandContext(cmd, label, newSender);
    }

    @Override
    public BukkitCommandContext copy() {
        return new BukkitCommandContext(cmd, label, sender);
    }

    @Override
    public void sendMessage(final String message) {
        ChatAPI.send(sender, formatMessage(message));
    }

    public Player player() {
        return player;
    }

    /**
     * Checks whether the underlying sender has the specified permission.
     *
     * @param perm the permission node to check, or {@code null} or empty for no
     *             restriction
     * @return {@code true} if the sender has permission or no permission is
     *         required; {@code false} otherwise
     */
    public boolean isPlayer() {
        return player != null;
    }

    public Location location() {
        return location;
    }

    public org.bukkit.World world() {
        return location == null ? null : location.getWorld();
    }

    public Entity entity() {
        return entity;
    }

    public UUID uuid() {
        return this.isConsole() ? CONSOLE_UUID : this.player().getUniqueId();
    }

    public boolean isConsole() {
        return sender instanceof ConsoleCommandSender;
    }
}
