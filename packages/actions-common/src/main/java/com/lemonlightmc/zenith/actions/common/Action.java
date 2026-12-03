package com.lemonlightmc.zenith.actions.common;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Represents an executable action that can be conditionally run for a player or command-sender
 * context.
 * <p>
 * Subclasses implement {@link #run(ActionContext)} to perform the action logic. Execution is
 * guarded by an optional {@link Condition} and may be marked for synchronous execution via
 * {@link #isUseSync()}.
 */
public abstract class Action {

    /** Optional condition that must pass before {@link #run(ActionContext)} is invoked. */
    private final Condition condition;
    /** Whether this action should be executed synchronously by the caller. */
    private final boolean useSync;

    /**
     * Creates a new action with the given condition, defaulting to synchronous execution.
     *
     * @param conditions the condition that must pass for this action to run, or {@code null} to always allow
     */
    public Action(final Condition conditions) {
        this(conditions, true);
    }

    /**
     * Creates a new action with the given condition and synchronization mode.
     *
     * @param condition the condition that must pass for this action to run, or {@code null} to always allow
     * @param useSync whether this action should be executed synchronously
     */
    public Action(final Condition condition, final boolean useSync) {
        this.condition = condition;
        this.useSync = useSync;
    }

    /**
     * Executes the action's core behavior.
     *
     * @param context the action context to run against
     * @return {@code true} to continue the action chain, or {@code false} to stop further actions
     */
    protected abstract boolean run(ActionContext context);

    /**
     * Returns the condition associated with this action.
     *
     * @return the condition, or {@code null} if none is set
     */
    public Condition condition() {
        return condition;
    }

    /**
     * Returns whether this action is intended to run synchronously.
     *
     * @return {@code true} if synchronous execution is requested, otherwise {@code false}
     */
    public boolean isUseSync() {
        return useSync;
    }

    /**
     * Executes this action using the given command sender.
     *
     * @param sender the sender to execute as
     * @return {@code true} if the action chain should continue, otherwise {@code false}
     */
    public boolean execute(final CommandSender sender) {
        return execute(new ActionContext(sender));
    }

    /**
     * Executes this action using the given command sender and player context.
     *
     * @param sender the sender to execute as
     * @param player the player context, or {@code null} if not applicable
     * @return {@code true} if the action chain should continue, otherwise {@code false}
     */
    public boolean execute(final CommandSender sender, final Player player) {
        return execute(new ActionContext(sender, player));
    }

    /**
     * Checks whether this action should run for the given context.
     *
     * @param context the action context to evaluate
     * @return {@code true} if the action is allowed to run, otherwise {@code false}
     */
    public boolean shouldRun(final ActionContext context) {
        if (context == null || context.isStopped()) {
            return false;
        }
        return condition == null || condition.test(context);
    }

    /**
     * Executes this action for the given context, applying condition checks first.
     *
     * @param context the action context to run against
     * @return {@code true} if the action chain should continue, otherwise {@code false}
     */
    public boolean execute(final ActionContext context) {
        if (context == null || context.isStopped()) {
            return false;
        }
        if (condition != null && !condition.test(context)) {
            return true;
        }
        return run(context);
    }

}
