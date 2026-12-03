package com.lemonlightmc.zenith.actions.common;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.lemonlightmc.zenith.scheduler.GlobalScheduler;

/**
 * Collection of universal/control-flow action implementations.
 */
public class Actions {

  /**
   * Action that stops further execution of the current action chain.
   */
  public static final class StopAction extends Action {
    /**
     * Creates a stop action with no conditions.
     */
    public StopAction() {
      super(null, true);
    }

    /**
     * Creates a stop action with the given conditions.
     *
     * @param conditions the conditions required to execute this action
     */
    public StopAction(final Condition conditions) {
      super(conditions, true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean run(final ActionContext context) {
      context.stop();
      return false;
    }
  }

  /**
   * Action that introduces a delay (handled by the action runner).
   */
  public static class DelayAction extends Action {

    /** Delay duration in ticks. */
    private final long delayTicks;

    /**
     * Creates a delay action from the given duration.
     *
     * @param duration the delay duration
     */
    public DelayAction(final Duration duration) {
      super(null, true);
      this.delayTicks = Math.max(0L, duration.getSeconds() * 20);
    }

    /**
     * Creates a delay action from the given duration and conditions.
     *
     * @param duration the delay duration
     * @param conditions the conditions required to execute this action
     */
    public DelayAction(final Duration duration, final Condition conditions) {
      super(conditions, true);
      this.delayTicks = Math.max(0L, duration.getSeconds() * 20);
    }

    /**
     * Returns the delay in ticks.
     *
     * @return delay ticks
     */
    public long getDelayTicks() {
      return delayTicks;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean run(final ActionContext context) {
      return true;
    }
  }

  /**
   * Action that logs a message with optional player placeholder substitution.
   */
  public static class LogAction extends Action {

    /** Default logger instance for this action type. */
    private static final Logger LOGGER = Logger.getLogger(LogAction.class.getName());
    /** Message template to log. */
    private final String message;
    /** Log level. */
    private final Level level;
    /** Optional logger name override. */
    private final String loggerName;

    /**
     * Creates a log action with INFO level.
     *
     * @param message the message to log
     */
    public LogAction(final String message) {
      this(message, Level.INFO, null, null);
    }

    /**
     * Creates a log action with the given level.
     *
     * @param message the message to log
     * @param level the log level
     */
    public LogAction(final String message, final Level level) {
      this(message, level, null, null);
    }

    /**
     * Creates a log action with the given level and logger name.
     *
     * @param message the message to log
     * @param level the log level
     * @param loggerName optional logger name
     */
    public LogAction(final String message, final Level level, final String loggerName) {
      this(message, level, loggerName, null);
    }

    /**
     * Creates a log action with conditions.
     *
     * @param message the message to log
     * @param level the log level
     * @param loggerName optional logger name
     * @param conditions execution conditions
     */
    public LogAction(final String message, final Level level, final String loggerName,
        final Condition conditions) {
      super(conditions, true);
      this.message = message == null ? "" : message;
      this.level = level == null ? Level.INFO : level;
      this.loggerName = loggerName;
    }

    /**
     * Creates a log action with conditions and sync mode.
     *
     * @param message the message to log
     * @param level the log level
     * @param loggerName optional logger name
     * @param conditions execution conditions
     * @param useSync whether to execute synchronously
     */
    public LogAction(final String message, final Level level, final String loggerName,
        final Condition conditions, final boolean useSync) {
      super(conditions, useSync);
      this.message = message == null ? "" : message;
      this.level = level == null ? Level.INFO : level;
      this.loggerName = loggerName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean run(final ActionContext context) {
      String out = message;
      if (context.player() != null) {
        final org.bukkit.entity.Player player = context.player();
        out = out.replace("%player%", player.getName())
            .replace("%uuid%", player.getUniqueId().toString())
            .replace("%world%", player.getWorld() == null ? "" : player.getWorld().getName());
      }
      final Logger logger = (loggerName == null || loggerName.isEmpty()) ? LOGGER : Logger.getLogger(loggerName);
      logger.log(level, out);
      return true;
    }
  }

  /**
   * Action that executes one randomly selected child action.
   */
  public static class RandomAction extends Action {

    /** Candidate actions. */
    private final List<Action> actions;

    /**
     * Creates a random action from the given actions.
     *
     * @param actions the candidate actions
     */
    @SafeVarargs
    public RandomAction(final Action... actions) {
      this(actions == null ? Collections.emptyList() : Arrays.asList(actions), null);
    }

    /**
     * Creates a random action from the given collection.
     *
     * @param actions the candidate actions
     */
    public RandomAction(final Collection<? extends Action> actions) {
      this(actions, null);
    }

    /**
     * Creates a random action with conditions.
     *
     * @param actions the candidate actions
     * @param conditions execution conditions
     */
    public RandomAction(final Collection<? extends Action> actions,
        final Condition conditions) {
      super(conditions);
      this.actions = actions == null ? Collections.emptyList() : new ArrayList<>(actions);
    }

    /**
     * Creates a random action with conditions and sync mode.
     *
     * @param actions the candidate actions
     * @param conditions execution conditions
     * @param useSync whether to execute synchronously
     */
    public RandomAction(final Collection<? extends Action> actions,
        final Condition conditions,
        final boolean useSync) {
      super(conditions, useSync);
      this.actions = actions == null ? Collections.emptyList() : new ArrayList<>(actions);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean run(final ActionContext context) {
      final List<Action> candidates = new ArrayList<>();
      for (final Action action : actions) {
        if (action != null) {
          candidates.add(action);
        }
      }
      if (candidates.isEmpty()) {
        return true;
      }
      final Action chosen = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
      return chosen.execute(context);
    }
  }

  /**
   * Action that executes a child action chosen by weighted random selection.
   */
  public static class WeightedRandomAction extends Action {

    /** Weighted entries. */
    private final List<Entry> entries = new ArrayList<>();

    /**
     * A weighted action entry.
     */
    public static final class Entry {
      /** The action to run. */
      private final Action action;
      /** The selection weight. */
      private final double weight;

      /**
       * Creates a weighted entry.
       *
       * @param action the action
       * @param weight the weight (non-negative)
       */
      public Entry(final Action action, final double weight) {
        this.action = action;
        this.weight = weight;
      }

      /**
       * Returns the action.
       *
       * @return the action
       */
      public Action getAction() {
        return action;
      }

      /**
       * Returns the weight.
       *
       * @return the weight
       */
      public double getWeight() {
        return weight;
      }
    }

    public WeightedRandomAction(final Map<Action, ? extends Number> weightedActions) {
      this(toEntries(weightedActions), null);
    }

    public WeightedRandomAction(final Map<Action, ? extends Number> weightedActions,
        final Condition conditions) {
      this(toEntries(weightedActions), conditions);
    }

    public WeightedRandomAction(final Collection<Entry> weightedEntries) {
      this(weightedEntries, null);
    }

    public WeightedRandomAction(final Collection<Entry> weightedEntries, final Condition conditions) {
      super(conditions);
      addEntries(weightedEntries);
    }

    public WeightedRandomAction(final Collection<Entry> weightedEntries, final Condition conditions,
        final boolean useSync) {
      super(conditions, useSync);
      addEntries(weightedEntries);
    }

    private static Collection<Entry> toEntries(final Map<Action, ? extends Number> weightedActions) {
      if (weightedActions == null || weightedActions.isEmpty()) {
        return Collections.emptyList();
      }
      final List<Entry> list = new ArrayList<>();
      for (final Map.Entry<Action, ? extends Number> e : weightedActions.entrySet()) {
        if (e.getKey() != null && e.getValue() != null) {
          list.add(new Entry(e.getKey(), Math.max(0.0, e.getValue().doubleValue())));
        }
      }
      return list;
    }

    private void addEntries(final Collection<Entry> weightedEntries) {
      if (weightedEntries == null) {
        return;
      }
      for (final Entry e : weightedEntries) {
        if (e != null && e.getAction() != null) {
          entries.add(new Entry(e.getAction(), Math.max(0.0, e.getWeight())));
        }
      }
    }

    @Override
    protected boolean run(final ActionContext context) {
      if (entries.isEmpty()) {
        return true;
      }
      double total = 0.0;
      for (final Entry entry : entries) {
        total += entry.getWeight();
      }
      if (total <= 0.0) {
        return true;
      }
      double r = ThreadLocalRandom.current().nextDouble(total);
      for (final Entry entry : entries) {
        r -= entry.getWeight();
        if (r <= 0.0) {
          return entry.getAction() == null ? true : entry.getAction().execute(context);
        }
      }
      final Entry last = entries.get(entries.size() - 1);
      return last.getAction() == null ? true : last.getAction().execute(context);
    }
  }

  /**
   * Action that repeats a set of child actions a number of times.
   */
  public static class RepeatAction extends Action {

    /** Actions to repeat. */
    private final List<Action> actions;
    /** Number of times to repeat. */
    private final int times;
    /** Interval between repetitions in ticks. */
    private final long intervalTicks;
    /** Initial delay before first repetition in ticks. */
    private final long initialDelayTicks;

    public RepeatAction(final Action action, final int times) {
      this(action == null ? Collections.emptyList() : Collections.singletonList(action), times, 0L, 0L, null);
    }

    @SafeVarargs
    public RepeatAction(final int times, final Action... actions) {
      this(actions == null ? Collections.emptyList() : Arrays.asList(actions), times, 0L, 0L, null);
    }

    public RepeatAction(final Collection<? extends Action> actions, final int times) {
      this(actions, times, 0L, 0L, null);
    }

    /**
     * Creates a repeat action.
     *
     * @param actions actions to repeat
     * @param times number of repetitions
     * @param intervalTicks ticks between repetitions
     * @param initialDelayTicks initial delay in ticks
     * @param conditions execution conditions
     */
    public RepeatAction(final Collection<? extends Action> actions, final int times,
        final long intervalTicks,
        final long initialDelayTicks, final Condition conditions) {
      super(conditions);
      this.actions = actions == null ? Collections.emptyList() : new ArrayList<>(actions);
      this.times = Math.max(0, times);
      this.intervalTicks = Math.max(0L, intervalTicks);
      this.initialDelayTicks = Math.max(0L, initialDelayTicks);
    }

    public RepeatAction(final Collection<? extends Action> actions, final int times,
        final long intervalTicks,
        final long initialDelayTicks, final Condition conditions, final boolean useSync) {
      super(conditions, useSync);
      this.actions = actions == null ? Collections.emptyList() : new ArrayList<>(actions);
      this.times = Math.max(0, times);
      this.intervalTicks = Math.max(0L, intervalTicks);
      this.initialDelayTicks = Math.max(0L, initialDelayTicks);
    }

    @Override
    protected boolean run(final ActionContext context) {
      if (times <= 0 || actions.isEmpty() || context == null) {
        return true;
      }

      if (intervalTicks <= 0L && initialDelayTicks <= 0L) {
        for (int i = 0; i < times; i++) {
          if (context.isStopped()) {
            return false;
          }
          if (!runOnce(context)) {
            return false;
          }
        }
        return !context.isStopped();
      }

      if (intervalTicks <= 0L) {
        GlobalScheduler.runLater(() -> {
          for (int i = 0; i < times; i++) {
            if (context.isStopped()) {
              return;
            }
            if (!runOnce(context)) {
              return;
            }
          }
        }, initialDelayTicks);
        return true;
      }

      final int[] remaining = new int[] { times };
      final Runnable[] holder = new Runnable[1];
      holder[0] = () -> {
        if (context.isStopped() || remaining[0] <= 0) {
          return;
        }
        remaining[0]--;
        if (!runOnce(context) || context.isStopped() || remaining[0] <= 0) {
          return;
        }
        GlobalScheduler.runLater(holder[0], intervalTicks);
      };
      GlobalScheduler.runLater(holder[0], initialDelayTicks);
      return true;
    }

    private boolean runOnce(final ActionContext context) {
      for (final Action action : actions) {
        if (context.isStopped()) {
          return false;
        }
        if (action == null) {
          continue;
        }
        final boolean ok = action.execute(context);
        if (!ok || context.isStopped()) {
          return false;
        }
      }
      return true;
    }
  }
}
