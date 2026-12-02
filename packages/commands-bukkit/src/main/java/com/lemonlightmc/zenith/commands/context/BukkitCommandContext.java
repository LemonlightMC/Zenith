package com.lemonlightmc.zenith.commands.context;

import java.util.Objects;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import com.lemonlightmc.zenith.actions.common.ActionContext;
import com.lemonlightmc.zenith.apis.ChatAPI;
import com.lemonlightmc.zenith.commands.executors.CommandContext;
import com.lemonlightmc.zenith.commands.executors.AbstractCommand;
import com.lemonlightmc.zenith.utils.WorldUtils;

/**
 * Bukkit-specific command context wrapping a {@link CommandSender}.
 *
 * @param <S> the Bukkit command sender type
 */
public class BukkitCommandContext<S extends CommandSender> extends CommandContext<S, BukkitCommandContext<S>> {

    private final Player player;
    private Entity entity;
    private Location location;

    public BukkitCommandContext(final AbstractCommand<?, S, BukkitCommandContext<S>> cmd,
            final String label,
            final S sender) {
        super(cmd, label, sender);
        if (sender instanceof final Player player2) {
            this.player = player2;
        } else {
            this.player = null;
        }
        this.location = WorldUtils.getLocation(sender);
        this.entity = WorldUtils.getEntity(sender);
    }

    public BukkitCommandContext(final AbstractCommand<?, S, BukkitCommandContext<S>> cmd,
            final String label,
            final S sender,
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

    public static <S extends CommandSender> BukkitCommandContext<S> create(
            final AbstractCommand<?, S, BukkitCommandContext<S>> cmd,
            final String label, final S sender) {
        return new BukkitCommandContext<S>(cmd, label, sender);
    }

    @Override
    public boolean hasPermission(final String perm) {
        return perm != null && sender.hasPermission(perm);
    }

    @Override
    public <T extends S> BukkitCommandContext<S> copyFor(final T newSender) {
        return new BukkitCommandContext<S>((AbstractCommand<?, S, BukkitCommandContext<S>>) cmd, label, newSender);
    }

    @Override
    public BukkitCommandContext<S> copy() {
        return new BukkitCommandContext<S>(cmd, label, sender);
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
    @Override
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

    @Override
    public UUID uuid() {
        return this.isConsole() ? CONSOLE_UUID : this.player().getUniqueId();
    }

    public boolean isConsole() {
        return sender instanceof ConsoleCommandSender;
    }

    @Override
    public ActionContext toActionContext() {
        return new ActionContext(sender);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), player, entity, location);
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!super.equals(obj) || getClass() != obj.getClass()) {
            return false;
        }
        final BukkitCommandContext<?> other = (BukkitCommandContext<?>) obj;
        return Objects.equals(player, other.player)
                && Objects.equals(entity, other.entity)
                && Objects.equals(location, other.location);
    }

    @Override
    public String toString() {
        return "BukkitCommandContext[label=" + label + ", command=" + (cmd == null ? null : cmd.name())
                + ", sender=" + sender + ", player=" + player + ", location=" + location + "]";
    }
}
