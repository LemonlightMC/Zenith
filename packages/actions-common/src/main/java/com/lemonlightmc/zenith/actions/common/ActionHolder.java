package com.lemonlightmc.zenith.actions.common;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.lemonlightmc.zenith.scheduler.GlobalScheduler;
import com.lemonlightmc.zenith.actions.common.Actions.DelayAction;

/**
 * Holds an ordered list of {@link Action}s with an optional gate condition and failure message.
 *
 * @param actions the action list (may be {@code null} when empty)
 * @param condition optional condition that must pass before running actions
 * @param conditionFailureMsg optional message sent when the condition fails
 */
public record ActionHolder(List<Action> actions, Condition condition,
        String conditionFailureMsg) {
    /**
     * Canonical constructor that normalizes empty lists to {@code null} and blank messages to {@code null}.
     *
     * @param actions the action list
     * @param condition optional gate condition
     * @param conditionFailureMsg optional failure message
     */
    public ActionHolder(final List<Action> actions, final Condition condition, final String conditionFailureMsg) {
        this.actions = actions != null && actions.isEmpty() ? null : actions;
        this.condition = condition;
        this.conditionFailureMsg = conditionFailureMsg != null && conditionFailureMsg.isBlank() ? null
                : conditionFailureMsg;
    }

    /**
     * Creates a holder with no failure message.
     *
     * @param actions the action list
     * @param condition optional gate condition
     */
    public ActionHolder(final List<Action> actions, final Condition condition) {
        this(actions != null && actions.isEmpty() ? null : actions, condition, null);
    }

    /**
     * Creates a holder with no condition or failure message.
     *
     * @param actions the action list
     */
    public ActionHolder(final List<Action> actions) {
        this(actions != null && actions.isEmpty() ? null : actions, null, null);
    }

    /**
     * Creates an empty holder.
     */
    public ActionHolder() {
        this(List.of(), null, null);
    }

    /**
     * Executes the held actions for the given context (scheduled shortly after invocation).
     *
     * @param context the action context
     */
    public void execute(final ActionContext context) {
        if (context == null || context.isStopped()) {
            return;
        }
        GlobalScheduler.runLater(() -> runFrom(context, 0), 1);
    }

    /**
     * Executes the held actions for the given sender.
     *
     * @param sender the command sender
     */
    public void execute(final CommandSender sender) {
        if (sender == null) {
            return;
        }
        GlobalScheduler.runLater(() -> runFrom(new ActionContext(sender), 0), 1);
    }

    /**
     * Executes the held actions for the given sender and player.
     *
     * @param sender the command sender
     * @param player the player context
     */
    public void execute(final CommandSender sender, final Player player) {
        if (sender == null) {
            return;
        }
        GlobalScheduler.runLater(() -> runFrom(new ActionContext(sender, player), 0), 1);
    }

    void runFrom(final ActionContext context, final int startIndex) {
        if (actions == null || actions.isEmpty()) {
            return;
        }
        final int len = actions.size();
        if (condition != null && !condition.test(context)) {
            if (conditionFailureMsg != null) {
                context.sendMessage(conditionFailureMsg);
            }
            return;
        }
        for (int i = startIndex; i < len; i++) {
            if (context.isStopped()) {
                return;
            }
            final Action action = actions.get(i);
            if (action == null) {
                continue;
            }

            // Delay actions are handled by the manager to preserve ordered execution.
            if (action instanceof DelayAction delay) {
                final Condition delayCondition = delay.condition();
                if (delayCondition == null || ((Condition) delayCondition).test(context)) {
                    final int next = i + 1;
                    if (next < len) {
                        GlobalScheduler.runLater(() -> runFrom(context, next), delay.getDelayTicks());
                    }
                    return;
                }
                continue;
            }

            final boolean continueChain;
            if (action.isUseSync()) {
                continueChain = safeExecute(context, action);
            } else {
                // Async actions may complete out of order
                GlobalScheduler.runAsync(() -> safeExecute(context, action));
                continueChain = true;
            }

            if (!continueChain || context.isStopped()) {
                return;
            }
        }
    }

    private boolean safeExecute(final ActionContext context, final Action action) {
        try {
            if (action.condition() != null && !action.condition().test(context)) {
                return true;
            }
            final boolean result = action.run(context);
            if (!result) {
                context.stop();
            }
            return result;
        } catch (final Throwable t) {
            ActionManager.LOGGER.warn("Action execution failed: " + action.getClass().getName(), t);
            return true; // isolate errors and continue chain
        }
    }

    /**
     * Adds a single action to this holder.
     *
     * @param action the action to add
     * @return this holder for chaining
     */
    public ActionHolder addActions(final Action action) {
        if (action == null || actions == null) {
            return this;
        }
        actions.add(action);
        return this;
    }

    /**
     * Adds multiple actions to this holder.
     *
     * @param toAdd the actions to add
     * @return this holder for chaining
     */
    @SafeVarargs
    public final ActionHolder addActions(final Action... toAdd) {
        if (toAdd == null || toAdd.length == 0 || actions == null) {
            return this;
        }
        actions.addAll(List.of(toAdd));
        return this;
    }

    /**
     * Adds actions from a collection to this holder.
     *
     * @param toAdd the actions to add
     * @return this holder for chaining
     */
    public ActionHolder addActions(final Collection<? extends Action> toAdd) {
        if (toAdd == null || toAdd.isEmpty() || actions == null) {
            return this;
        }
        actions.addAll(toAdd);
        return this;
    }

    /**
     * Removes a single action from this holder.
     *
     * @param action the action to remove
     * @return this holder for chaining
     */
    public ActionHolder removeActions(final Action action) {
        if (action == null || actions == null) {
            return this;
        }
        actions.remove(action);
        return this;
    }

    /**
     * Removes multiple actions from this holder.
     *
     * @param toRemove the actions to remove
     * @return this holder for chaining
     */
    @SafeVarargs
    public final ActionHolder removeActions(final Action... toRemove) {
        if (toRemove == null || toRemove.length == 0 || actions == null) {
            return this;
        }
        this.actions.removeAll(List.of(toRemove));
        return this;
    }

    /**
     * Removes actions contained in the given collection from this holder.
     *
     * @param toRemove the actions to remove
     * @return this holder for chaining
     */
    public ActionHolder removeActions(final Collection<? extends Action> toRemove) {
        if (toRemove == null || toRemove.isEmpty() || actions == null) {
            return this;
        }
        actions.removeAll(toRemove);
        return this;
    }

    /**
     * Clears all actions from this holder.
     *
     * @return this holder for chaining
     */
    public ActionHolder clearActions() {
        if (actions != null) {
            actions.clear();
        }
        return this;
    }

    /**
     * Checks whether this holder contains the given action.
     *
     * @param action the action to check
     * @return {@code true} if present, otherwise {@code false}
     */
    public boolean hasAction(final Action action) {
        return action != null && actions != null && actions.contains(action);
    }

    /**
     * Checks whether this holder has any actions.
     *
     * @return {@code true} if one or more actions are present, otherwise {@code false}
     */
    public boolean hasActions() {
        return actions != null && !actions.isEmpty();
    }

    /**
     * Checks whether this holder is empty.
     *
     * @return {@code true} if no actions are present, otherwise {@code false}
     */
    public boolean isEmpty() {
        return actions == null || actions.isEmpty();
    }

    /**
     * Returns an unmodifiable view of the actions list.
     *
     * @return unmodifiable actions list, or an empty list if none
     */
    public List<Action> actions() {
        return actions == null ? List.of() : Collections.unmodifiableList(actions);
    }

    /**
     * Returns the number of actions in this holder.
     *
     * @return action count
     */
    public int size() {
        return actions == null ? 0 : actions.size();
    }
}
