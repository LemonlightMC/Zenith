package com.lemonlightmc.zenith.actions.common;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.lemonlightmc.zenith.additive.logger.GlobalLogger;
import com.lemonlightmc.zenith.additive.logger.LoggerAdapter;

/**
 * Manages and executes named action chains for command sender/player contexts.
 */
public class ActionManager {
  /** Logger used for action execution warnings. */
  static final LoggerAdapter LOGGER = GlobalLogger.getLogger(ActionManager.class.getName());

  /** Registered action holders keyed by name. */
  private final Map<String, ActionHolder> actionsMap = new ConcurrentHashMap<>();

  /**
   * Creates a new empty action manager.
   */
  public ActionManager() {
  }

  /**
   * Executes the action holder registered under the given key for the sender.
   *
   * @param key the action holder key
   * @param sender the command sender
   * @return {@code true} if execution was attempted/allowed, otherwise {@code false}
   */
  public boolean execute(final String key, final CommandSender sender) {
    return execute(key, new ActionContext(sender));
  }

  /**
   * Executes the action holder registered under the given key for the sender and player.
   *
   * @param key the action holder key
   * @param sender the command sender
   * @param player the player context
   * @return {@code true} if execution was attempted/allowed, otherwise {@code false}
   */
  public boolean execute(final String key, final CommandSender sender, final Player player) {
    return execute(key, new ActionContext(sender, player));
  }

  /**
   * Executes the action holder registered under the given key.
   *
   * @param key the action holder key
   * @param context the action context
   * @return {@code true} if the key/context were valid (even if no holder exists), otherwise {@code false}
   */
  public boolean execute(final String key, final ActionContext context) {
    if (key == null || key.isEmpty()) {
      return false;
    }
    if (context == null || context.isStopped()) {
      return false;
    }
    final ActionHolder snapshot = actionsMap.get(key);
    if (snapshot == null) {
      return true;
    }
    snapshot.execute(context);
    return true;
  }

  /**
   * Returns an unmodifiable view of all registered action holders.
   *
   * @return unmodifiable map of holders
   */
  public Map<String, ActionHolder> actions() {
    return Collections.unmodifiableMap(actionsMap);
  }

  /**
   * Returns the action holder for the given key.
   *
   * @param key the holder key
   * @return the holder, or {@code null} if not found
   */
  public ActionHolder getHolder(final String key) {
    return actionsMap.get(key);
  }

  /**
   * Checks whether no action holders are registered.
   *
   * @return {@code true} if empty, otherwise {@code false}
   */
  public boolean isEmpty() {
    return actionsMap.isEmpty();
  }

  /**
   * Checks whether the holder for the given key is missing or empty.
   *
   * @param key the holder key
   * @return {@code true} if missing or empty, otherwise {@code false}
   */
  public boolean isEmpty(final String key) {
    final ActionHolder snapshot = actionsMap.get(key);
    return snapshot == null || snapshot.isEmpty();
  }

  /**
   * Returns the number of registered action holders.
   *
   * @return holder count
   */
  public int size() {
    return actionsMap.size();
  }

  /**
   * Returns the number of actions in the holder for the given key.
   *
   * @param key the holder key
   * @return action count, or {@code 0} if missing
   */
  public int size(final String key) {
    final ActionHolder snapshot = actionsMap.get(key);
    return snapshot == null ? 0 : snapshot.size();
  }

  /**
   * Registers or replaces an action holder for the given key.
   *
   * @param key the holder key
   * @param holder the holder to store
   * @return this manager for chaining
   */
  public ActionManager addAction(final String key, final ActionHolder holder) {
    if (key == null || key.isEmpty() || holder == null) {
      return this;
    }
    actionsMap.put(key, holder);
    return this;
  }

  /**
   * Removes the action holder for the given key.
   *
   * @param key the holder key
   * @return this manager for chaining
   */
  public ActionManager removeActions(final String key) {
    if (key == null || key.isEmpty()) {
      return this;
    }
    actionsMap.remove(key);
    return this;
  }

  /**
   * Checks whether a non-empty action holder exists for the given key.
   *
   * @param key the holder key
   * @return {@code true} if present and has actions, otherwise {@code false}
   */
  public boolean hasActions(final String key) {
    final ActionHolder snapshot = key == null || key.isEmpty() ? null : actionsMap.get(key);
    return snapshot != null && snapshot.hasActions();
  }

  /**
   * Clears all registered action holders.
   *
   * @return this manager for chaining
   */
  public ActionManager clearActions() {
    actionsMap.clear();
    return this;
  }

  /**
   * Clears the action holder for the given key, if present.
   *
   * @param key the holder key
   * @return this manager for chaining
   */
  public ActionManager clearActions(final String key) {
    if (key != null) {
      actionsMap.remove(key);
    }
    return this;
  }

}
