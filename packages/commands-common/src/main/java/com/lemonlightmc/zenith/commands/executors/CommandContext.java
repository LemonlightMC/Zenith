package com.lemonlightmc.zenith.commands.executors;

import java.util.Objects;
import java.util.UUID;

/**
 * Base context for command execution and suggestion handling.
 *
 * <p>A command context wraps the sender, the resolved command, and the label
 * used to invoke it. Platform implementations provide permission checks,
 * messaging, and conversion to action contexts.
 *
 * @param <S> the platform sender/source type
 * @param <CTX> the concrete command context type
 */
public abstract class CommandContext<S, CTX extends CommandContext<S, CTX>> {
    protected static final UUID CONSOLE_UUID = UUID.nameUUIDFromBytes("zenith-console".getBytes());

    protected final String label;
    protected final AbstractCommand<?, S, CTX> cmd;
    protected final S sender;

    public CommandContext(final AbstractCommand<?, S, CTX> cmd, final String label, final S sender) {
        if (sender == null) {
            throw new IllegalArgumentException("CommandContext Sender cannot be null");
        }
        if (cmd == null) {
            throw new IllegalArgumentException("CommandContext Command cannot be null");
        }
        if (label == null || label.isEmpty() || !cmd.hasAlias(label)) {
            throw new IllegalArgumentException("CommandContext Label cannot be empty and be an aliases of the cmd");
        }
        this.label = label;
        this.cmd = cmd;
        this.sender = sender;
    }

    /**
     * Returns the underlying sender associated with this context.
     *
     * @return the command sender
     */
    public S sender() {
        return sender;
    }

    /**
     * Returns the label used to invoke the command.
     *
     * @return the command label
     */
    public String label() {
        return label;
    }

    /**
     * Returns the command associated with this context.
     *
     * @return the command
     */
    public AbstractCommand<?, S, CTX> command() {
        return cmd;
    }

    /**
     * Checks whether the sender has the given permission.
     *
     * @param perm the permission node to check
     * @return {@code true} if the sender has permission; {@code false} otherwise
     */
    public abstract boolean hasPermission(final String perm);

    /**
     * Returns whether this context originated from a player sender.
     *
     * @return {@code true} if the sender is a player
     */
    public abstract boolean isPlayer();

    /**
     * Returns the UUID associated with this sender. Player contexts should return
     * the player's UUID; non-player contexts should return
     * {@link #CONSOLE_UUID}.
     *
     * @return the sender UUID
     */
    public abstract UUID uuid();

    /**
     * Creates a copy of this source for a different sender while preserving
     * location and entity context.
     *
     * @param <T>       the new sender type
     * @param newSender the sender to associate with the copied context
     * @return a copied context for the new sender
     */
    public abstract <T extends S> CTX copyFor(final T newSender);

    /**
     * Creates a copy of this context.
     *
     * @return a copied context
     */
    public abstract CTX copy();

    /**
     * Sends a message to the sender.
     *
     * @param str the message to send
     */
    public abstract void sendMessage(String message);

    public void sendMessage(String message, final String remaining, final String delay, final String cost,
            final String balance) {
        if (message == null || message.isBlank()) {
            return;
        }
        if (label != null) {
            message = message.replace("{command}", label);
        }
        if (remaining != null) {
            message = message.replace("{remaining}", remaining);
        }
        if (delay != null) {
            message = message.replace("{delay}", delay);
        }
        if (cost != null) {
            message = message.replace("{cost}", cost);
        }
        if (balance != null) {
            message = message.replace("{balance}", balance);
        }
        sendMessage(message);
    }

    /**
     * Sends a command error message to the underlying sender.
     *
     * @param e the command exception describing the error
     */
    public void sendError(final Exception e) {
        sendMessage(e.getMessage());
    }

    protected String formatMessage(String message) {
        if (message == null) {
            return message;
        }
        if (label != null) {
            message = message.replace("{command}", label);
        }
        return message;
    }

    /**
     * Returns an ActionContext view of this command context.
     *
     * @return the action context
     */
    public abstract com.lemonlightmc.zenith.actions.common.ActionContext toActionContext();

    @Override
    public int hashCode() {
        return Objects.hash(label, cmd == null ? null : cmd.name(), sender);
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        final CommandContext<?, ?> other = (CommandContext<?, ?>) obj;
        return Objects.equals(label, other.label)
                && Objects.equals(cmd == null ? null : cmd.name(), other.cmd == null ? null : other.cmd.name())
                && Objects.equals(sender, other.sender);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[label=" + label + ", command=" + (cmd == null ? null : cmd.name()) + ", sender=" + sender + "]";
    }

}
