package com.lemonlightmc.zenith.commands;

import java.util.Arrays;
import java.util.List;

import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;

import com.lemonlightmc.zenith.additive.StringUtils;
import com.lemonlightmc.zenith.commands.context.BukkitCommandAPIConfig;
import com.lemonlightmc.zenith.commands.context.BukkitCommandContext;
import com.lemonlightmc.zenith.commands.exceptions.InvalidCommandNameException;
import com.lemonlightmc.zenith.commands.executors.AbstractCommand;
import com.lemonlightmc.zenith.commands.executors.BukkitExecutors.*;
import com.lemonlightmc.zenith.commands.executors.Executors.ExecutorType;
import com.lemonlightmc.zenith.data.KeyedBukkit;
import com.lemonlightmc.zenith.data.Namespaced;
import com.lemonlightmc.zenith.exceptions.PlatformException;
import com.lemonlightmc.zenith.utils.ServerPlatform;

/**
 * Bukkit-backed root command implementation for building, registering, and
 * executing Zenith commands.
 */
public class Command extends AbstractCommand<Command, CommandSender> implements Namespaced, KeyedBukkit {

  private final NamespacedKey key;

  /**
   * Creates a new command with the given namespaced key.
   *
   * @param key the command key
   * @throws InvalidCommandNameException if the provided key is invalid
   */
  public Command(
      final CommandAPI<BukkitCommandAPIConfig, CommandSender, Command, BukkitCommandContext> commandAPI,
      final NamespacedKey key) {
    super(commandAPI);
    if (key == null) {
      throw new IllegalArgumentException("Command key cannot be null!");
    }
    this.key = key;
    withAliases(key.getKey());
  }

  public Command(
      final CommandAPI<BukkitCommandAPIConfig, CommandSender, Command, BukkitCommandContext> commandAPI,
      final String name) {
    super(commandAPI);
    if (name == null || name.isEmpty()) {
      throw new IllegalArgumentException("Command Name cannot be null or empty!");
    }
    this.key = new NamespacedKey(commandAPI.config().commandPrefix(), StringUtils.prepareLowercase(name));
    withAliases(key.getKey());
  }

  /**
   * Returns this command instance.
   *
   * @return this command
   */
  @Override
  public Command self() {
    return this;
  }

  /**
   * Creates a new simple command with the given namespaced key.
   *
   * @param key the command key
   * @return a new simple command
   */
  public static Command create(
      final CommandAPI<BukkitCommandAPIConfig, CommandSender, Command, BukkitCommandContext> commandAPI,
      final NamespacedKey key) {
    return new Command(commandAPI, key);
  }

  public static Command create(
      final CommandAPI<BukkitCommandAPIConfig, CommandSender, Command, BukkitCommandContext> commandAPI,
      final String name) {
    return new Command(commandAPI, name);
  }

  /**
   * Creates a new subcommand with the given aliases.
   *
   * @param aliases the subcommand aliases
   * @return a new subcommand builder
   */
  public static SubCommand<CommandSender> subcommand(
      final CommandAPI<?, CommandSender, SubCommand<CommandSender>, ?> commandAPI,
      final String... aliases) {
    return new SubCommand<CommandSender>(commandAPI, aliases);
  }

  public static SubCommand<CommandSender> subcommand(
      final CommandAPI<?, CommandSender, SubCommand<CommandSender>, ?> commandAPI,
      final List<String> aliases) {
    return new SubCommand<CommandSender>(commandAPI, aliases);
  }

  /**
   * Returns the namespace of this command.
   *
   * @return the command namespace
   */
  @Override
  public String namespace() {
    return key.getNamespace();
  }

  /**
   * Returns the key portion of this command's name.
   *
   * @return the command key
   */
  @Override
  public NamespacedKey key() {
    return key;
  }

  /**
   * Returns the namespaced key identifying this command.
   *
   * @return the command name
   */

  public String name() {
    return key.getKey();
  }

  /**
   * Registers an executor for player senders.
   *
   * @param executor the player command executor
   * @return this command
   */
  public Command executesPlayer(final PlayerCommandExecutor executor) {
    addExecutor(ExecutorType.PLAYER, executor);
    return self();
  }

  /**
   * Registers an executor for entity senders.
   *
   * @param executor the entity command executor
   * @return this command
   */
  public Command executesEntity(final EntityCommandExecutor executor) {
    addExecutor(ExecutorType.ENTITY, executor);
    return self();
  }

  /**
   * Registers an executor for command block senders.
   *
   * @param executor the command block executor
   * @return this command
   */
  public Command executesCommandBlock(final CommandBlockExecutor executor) {
    addExecutor(ExecutorType.BLOCK, executor);
    return self();
  }

  /**
   * Registers an executor for console senders.
   *
   * @param executor the console command executor
   * @return this command
   */
  public Command executesConsole(final ConsoleCommandExecutor executor) {
    addExecutor(ExecutorType.CONSOLE, executor);
    return self();
  }

  /**
   * Registers an executor for remote console senders.
   *
   * @param executor the remote console command executor
   * @return this command
   */
  public Command executesRemoteConsole(final RemoteConsoleCommandExecutor executor) {
    addExecutor(ExecutorType.REMOTE, executor);
    return self();
  }

  /**
   * Registers an executor for native senders.
   *
   * @param executor the native command executor
   * @return this command
   */
  public Command executesNative(final NativeCommandExecutor executor) {
    addExecutor(ExecutorType.NATIVE, executor);
    return self();
  }

  /**
   * Registers an executor for proxied senders.
   *
   * @param executor the proxy command executor
   * @return this command
   */
  public Command executesProxy(final ProxyCommandExecutor executor) {
    addExecutor(ExecutorType.PROXY, executor);
    return self();
  }

  /**
   * Registers a feedback-forwarding executor for Paper platforms.
   *
   * @param executor the feedback-forwarding executor
   * @return this command
   * @throws PlatformException if called on a non-Paper platform
   */
  public Command executesFeedbackForwarding(final FeedbackForwardingExecutor executor) {
    if (!ServerPlatform.isPaper()) {
      throw new PlatformException(
          "Attempted to use a FeedbackForwardingCommandExecutor on a non-paper platform ("
              + ServerPlatform.detect().name() + ")!");
    }
    addExecutor(ExecutorType.FEEDBACK_FORWARDING, executor);
    return self();
  }

  @Override
  public int hashCode() {
    return 31 * super.hashCode() + key.hashCode();
  }

  @Override
  public boolean equals(final Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || !super.equals(obj) || getClass() != obj.getClass()) {
      return false;
    }
    final Command other = (Command) obj;
    if (key == null) {
      if (other.key != null) {
        return false;
      }
    } else if (!key.equals(other.key)) {
      return false;
    }
    return true;
  }

  @Override
  public String toString() {
    return "Command [key=" + key + ", aliases=" + aliases + ", arguments=" + arguments + ", subcommands=" + subcommands
        + ", shortDescription=" + shortDescription + ", usageDescription=" + Arrays.toString(usageDescription)
        + ", cooldown=" + cooldown + ", delay=" + delay + "]";
  }
}
