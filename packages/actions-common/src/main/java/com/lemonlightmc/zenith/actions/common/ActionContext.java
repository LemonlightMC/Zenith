package com.lemonlightmc.zenith.actions.common;

import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import com.lemonlightmc.zenith.apis.ChatAPI;
import com.lemonlightmc.zenith.utils.WorldUtils;

/**
 * Execution context passed to actions, containing the sender, optional player, location, and state.
 */
public class ActionContext {

    /** Whether action execution has been stopped for this context. */
    private volatile boolean stopped;
    /** The command sender associated with this context. */
    private final CommandSender sender;
    /** The player associated with this context, if any. */
    private final Player player;
    /** The entity associated with this context, if any. */
    private Entity entity;
    /** The location associated with this context, if any. */
    private Location location;

    /** Stable UUID used when the sender is the console. */
    private static final UUID CONSOLE_UUID = UUID.nameUUIDFromBytes("zenith-console".getBytes());

    /**
     * Creates a new context from the given command sender.
     *
     * @param sender the command sender (must not be {@code null})
     * @throws IllegalArgumentException if {@code sender} is {@code null}
     */
    public ActionContext(final CommandSender sender) {
        if (sender == null) {
            throw new IllegalArgumentException("Action Sender cannot be null");
        }
        this.sender = sender;
        if (sender instanceof final Player player2) {
            this.player = player2;
        } else {
            this.player = null;
        }
        this.location = WorldUtils.getLocation(sender);
        this.entity = WorldUtils.getEntity(sender);
    }

    /**
     * Creates a new context from the given command sender and player.
     *
     * @param sender the command sender (must not be {@code null})
     * @param player the player to associate, or {@code null} to infer from {@code sender} when possible
     * @throws IllegalArgumentException if {@code sender} is {@code null}
     */
    public ActionContext(final CommandSender sender, final Player player) {
        this.sender = sender;
        if (sender == null) {
            throw new IllegalArgumentException("Action Sender cannot be null");
        }
        if (player != null) {
            this.player = player;
        } else if (sender instanceof final Player player2) {
            this.player = player2;
        } else {
            this.player = null;
        }
    }

    /**
     * Returns the player associated with this context.
     *
     * @return the player, or {@code null} if the sender is not a player
     */
    public Player player() {
        return player;
    }

    /**
     * Returns the underlying sender associated with this context.
     *
     * @return the command sender
     */
    public CommandSender sender() {
        return sender;
    }

    /**
     * Returns whether this context has an associated player.
     *
     * @return {@code true} if a player is present, otherwise {@code false}
     */
    public boolean isPlayer() {
        return player != null;
    }

    /**
     * Returns whether the sender is the server console.
     *
     * @return {@code true} if the sender is a {@link ConsoleCommandSender}, otherwise {@code false}
     */
    public boolean isConsole() {
        return sender instanceof ConsoleCommandSender;
    }

    /**
     * Returns whether action execution has been stopped for this context.
     *
     * @return {@code true} if stopped, otherwise {@code false}
     */
    public boolean isStopped() {
        return stopped;
    }

    /**
     * Marks this context as stopped, preventing further action execution in the current chain.
     */
    public void stop() {
        this.stopped = true;
    }

    /**
     * Returns the location associated with this context.
     *
     * @return the location, or {@code null} if unavailable
     */
    public Location location() {
        return location;
    }

    /**
     * Returns the world of the associated location.
     *
     * @return the world, or {@code null} if no location/world is available
     */
    public org.bukkit.World world() {
        return location == null ? null : location.getWorld();
    }

    /**
     * Returns the entity associated with this context.
     *
     * @return the entity, or {@code null} if unavailable
     */
    public Entity entity() {
        return entity;
    }

    /**
     * Returns the UUID for this context (console uses a fixed synthetic UUID).
     *
     * @return the player UUID, or a synthetic console UUID
     */
    public UUID uuid() {
        return this.isConsole() ? CONSOLE_UUID : this.player().getUniqueId();
    }

    /**
     * Checks whether the underlying sender has the specified permission.
     *
     * @param perm the permission node to check, or {@code null}
     * @return {@code true} if the sender has the permission, otherwise {@code false}
     */
    public boolean hasPermission(final String perm) {
        return perm != null && sender.hasPermission(perm);
    }

    /**
     * Sends a message to the sender.
     *
     * @param str the message to send
     */
    public void sendMessage(final String str) {
        ChatAPI.send(sender, str);
    }

    /**
     * Sends a command error message to the underlying sender.
     *
     * @param e the command exception describing the error
     */
    public void sendError(final Exception e) {
        sendMessage(e.getMessage());
    }

    /**
     * Creates a copy of this source for a different sender while preserving
     * location and entity context.
     *
     * @param <T>       the new sender type
     * @param newSender the sender to associate with the copied context
     * @return a copied context for the new sender
     */
    public <T extends CommandSender> ActionContext copyFor(final T newSender) {
        return new ActionContext(newSender);
    }

    /**
     * Creates a copy of this context.
     *
     * @return a copied context
     */
    public ActionContext copy() {
        return new ActionContext(sender, player);
    }

}
