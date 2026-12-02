package com.lemonlightmc.zenith.commands;

import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;

import org.bukkit.NamespacedKey;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.ProxiedCommandSender;
import org.bukkit.command.RemoteConsoleCommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import com.lemonlightmc.zenith.additive.StringUtils;
import com.lemonlightmc.zenith.commands.context.BukkitCommandAPIConfig;
import com.lemonlightmc.zenith.commands.context.BukkitCommandContext;
import com.lemonlightmc.zenith.commands.exceptions.CommandException;
import com.lemonlightmc.zenith.commands.exceptions.InvalidCommandNameException;
import com.lemonlightmc.zenith.commands.exceptions.ProcessorException;
import com.lemonlightmc.zenith.commands.executors.AbstractCommand;
import com.lemonlightmc.zenith.commands.executors.BukkitExecutors.*;
import com.lemonlightmc.zenith.commands.executors.Executors.NormalExecutor;
import com.lemonlightmc.zenith.data.KeyedBukkit;
import com.lemonlightmc.zenith.data.Namespaced;
import com.lemonlightmc.zenith.exceptions.PlatformException;
import com.lemonlightmc.zenith.integrations.vault.SimpleVault;
import com.lemonlightmc.zenith.utils.ServerPlatform;

/**
 * Bukkit-backed root command implementation for building, registering, and
 * executing Zenith commands.
 */
public class Command<S extends CommandSender>
    extends AbstractCommand<Command<S>, S, BukkitCommandContext<S>>
    implements Namespaced, KeyedBukkit {

  private final NamespacedKey key;
  private double cost;
  protected EnumMap<ExecutorType, NormalExecutor<S, BukkitCommandContext<S>>[]> executors;

  /**
   * Creates a new command with the given namespaced key.
   *
   * @param key the command key
   * @throws InvalidCommandNameException if the provided key is invalid
   */
  public Command(
      final CommandAPI<BukkitCommandAPIConfig<S>, S, Command<S>, BukkitCommandContext<S>> commandAPI,
      final NamespacedKey key) {
    super(commandAPI);
    if (key == null) {
      throw new IllegalArgumentException("Command key cannot be null!");
    }
    this.key = key;
    withAliases(key.getKey());
    this.executors = new EnumMap<>(ExecutorType.class);
    this.cost = commandAPI.config().defaultCost();
  }

  public Command(
      final CommandAPI<BukkitCommandAPIConfig<S>, S, Command<S>, BukkitCommandContext<S>> commandAPI,
      String name) {
    super(commandAPI);
    name = StringUtils.prepareLowercase(name);
    if (name == null) {
      throw new IllegalArgumentException("Command Name cannot be null or empty!");
    }
    final String prefix = commandAPI.config().commandPrefix();
    this.key = new NamespacedKey(prefix == null || prefix.isBlank() ? "zenith" : prefix, name);
    withAliases(key.getKey());
    this.executors = new EnumMap<>(ExecutorType.class);
    this.cost = commandAPI.config().defaultCost();
  }

  /**
   * Returns this command instance.
   *
   * @return this command
   */
  @Override
  public Command<S> self() {
    return this;
  }

  /**
   * Creates a new simple command with the given namespaced key.
   *
   * @param key the command key
   * @return a new simple command
   */
  public static <S extends CommandSender> Command<S> create(
      final CommandAPI<BukkitCommandAPIConfig<S>, S, Command<S>, BukkitCommandContext<S>> commandAPI,
      final NamespacedKey key) {
    return new Command<S>(commandAPI, key);
  }

  public static <S extends CommandSender> Command<S> create(
      final CommandAPI<BukkitCommandAPIConfig<S>, S, Command<S>, BukkitCommandContext<S>> commandAPI,
      final String name) {
    return new Command<S>(commandAPI, name);
  }

  /**
   * Creates a new subcommand with the given aliases.
   *
   * @param aliases the subcommand aliases
   * @return a new subcommand builder
   */
  public static <S extends CommandSender> SubCommand<S, BukkitCommandContext<S>> subcommand(
      final CommandAPI<?, S, SubCommand<S, BukkitCommandContext<S>>, BukkitCommandContext<S>> commandAPI,
      final String... aliases) {
    return new SubCommand<S, BukkitCommandContext<S>>(commandAPI, aliases);
  }

  public static <S extends CommandSender> SubCommand<S, BukkitCommandContext<S>> subcommand(
      final CommandAPI<?, S, SubCommand<S, BukkitCommandContext<S>>, BukkitCommandContext<S>> commandAPI,
      final List<String> aliases) {
    return new SubCommand<S, BukkitCommandContext<S>>(commandAPI, aliases);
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

  public double cost() {
    return cost;
  }

  public Command<S> withCost(final double cost) {
    this.cost = Math.max(0, cost);
    return self();
  }

  @SuppressWarnings("unchecked")
  private BukkitCommandAPIConfig<S> bukkitConfig() {
    return (BukkitCommandAPIConfig<S>) commandConfig;
  }

  @Override
  public void preProcess(final BukkitCommandContext<S> context) throws ProcessorException {
    if (cost > 0.0D && context.sender() instanceof final Player player && SimpleVault.global().hasEconomy()) {
      if (!SimpleVault.global().has(player, cost)) {
        final BigDecimal balance = SimpleVault.global().balance(player);
        final String msg = bukkitConfig().insufficientFundsMessage();
        if (msg != null && !msg.isBlank()) {
          context.sendMessage(msg, null, null, SimpleVault.global().format(cost), SimpleVault.global().format(balance));
        }
        throw ProcessorException.preProcessor(this, new CommandException((String) null));
      }
    }
    super.preProcess(context);
  }

  @Override
  public void postProcess(final BukkitCommandContext<S> context)
      throws ProcessorException {
    if (cost > 0.0D && context.sender() instanceof final Player player && SimpleVault.global().hasEconomy()) {
      if (!SimpleVault.global().withdraw(player, cost).transactionSuccess()) {
        final BigDecimal balance = SimpleVault.global().balance(player);
        final String msg = bukkitConfig().insufficientFundsMessage();
        if (msg != null && !msg.isBlank()) {
          context.sendMessage(msg, null, null, SimpleVault.global().format(cost), SimpleVault.global().format(balance));
        }
      }
    }
    super.postProcess(context);
  }

  public boolean hasExecutors() {
    return !executors.isEmpty();
  }

  public NormalExecutor<S, BukkitCommandContext<S>>[] executors(final ExecutorType type) {
    return executors.get(type);
  }

  public EnumMap<ExecutorType, NormalExecutor<S, BukkitCommandContext<S>>[]> executors() {
    return executors;
  }

  public Command<S> clearExecutors() {
    if (executors != null) {
      executors.clear();
    }
    return self();
  }

  @SuppressWarnings("unchecked")
  protected Command<S> addExecutor(final ExecutorType type, final NormalExecutor<?, ?> executor) {
    final NormalExecutor<S, BukkitCommandContext<S>> typed = (NormalExecutor<S, BukkitCommandContext<S>>) executor;
    final NormalExecutor<S, BukkitCommandContext<S>>[] ex = executors.get(type);
    if (ex == null || ex.length == 0) {
      executors.put(type, (NormalExecutor<S, BukkitCommandContext<S>>[]) new NormalExecutor[] { typed });
      return self();
    }

    final NormalExecutor<S, BukkitCommandContext<S>>[] newEx = (NormalExecutor<S, BukkitCommandContext<S>>[]) Array
        .newInstance(
            ex.getClass().getComponentType(),
            ex.length + 1);
    System.arraycopy(ex, 0, newEx, 0, ex.length);
    newEx[ex.length] = typed;
    executors.put(type, newEx);
    return self();
  }

  public <T extends S> Command<S> executes(
      final NormalExecutor<T, BukkitCommandContext<T>> executor,
      final ExecutorType... types) {
    if (types == null || types.length == 0) {
      addExecutor(ExecutorType.ALL, executor);
    } else {
      for (final ExecutorType type : types) {
        addExecutor(type, executor);
      }
    }
    return self();
  }

  @Override
  public Command<S> executes(final NormalExecutor<S, BukkitCommandContext<S>> executor) {
    addExecutor(ExecutorType.ALL, executor);
    return self();
  }

  /**
   * Registers an executor for player senders.
   *
   * @param executor the player command executor
   * @return this command
   */
  public Command<S> executesPlayer(final PlayerCommandExecutor executor) {
    addExecutor(ExecutorType.PLAYER, executor);
    return self();
  }

  /**
   * Registers an executor for entity senders.
   *
   * @param executor the entity command executor
   * @return this command
   */
  public Command<S> executesEntity(final EntityCommandExecutor executor) {
    addExecutor(ExecutorType.ENTITY, executor);
    return self();
  }

  /**
   * Registers an executor for command block senders.
   *
   * @param executor the command block executor
   * @return this command
   */
  public Command<S> executesCommandBlock(final CommandBlockExecutor executor) {
    addExecutor(ExecutorType.BLOCK, executor);
    return self();
  }

  /**
   * Registers an executor for console senders.
   *
   * @param executor the console command executor
   * @return this command
   */
  public Command<S> executesConsole(final ConsoleCommandExecutor executor) {
    addExecutor(ExecutorType.CONSOLE, executor);
    return self();
  }

  /**
   * Registers an executor for remote console senders.
   *
   * @param executor the remote console command executor
   * @return this command
   */
  public Command<S> executesRemoteConsole(final RemoteConsoleCommandExecutor executor) {
    addExecutor(ExecutorType.REMOTE, executor);
    return self();
  }

  /**
   * Registers an executor for native senders.
   *
   * @param executor the native command executor
   * @return this command
   */
  public Command<S> executesNative(final NativeCommandExecutor executor) {
    addExecutor(ExecutorType.NATIVE, executor);
    return self();
  }

  /**
   * Registers an executor for proxied senders.
   *
   * @param executor the proxy command executor
   * @return this command
   */
  public Command<S> executesProxy(final ProxyCommandExecutor executor) {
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
  public Command<S> executesFeedbackForwarding(final FeedbackForwardingExecutor executor) {
    if (!ServerPlatform.isPaper()) {
      throw new PlatformException(
          "Attempted to use a FeedbackForwardingCommandExecutor on a non-paper platform ("
              + ServerPlatform.detect().name() + ")!");
    }
    addExecutor(ExecutorType.FEEDBACK_FORWARDING, executor);
    return self();
  }

  protected NormalExecutor<S, BukkitCommandContext<S>>[] resolveExecutors(
      final BukkitCommandContext<S> context) {
    NormalExecutor<S, BukkitCommandContext<S>>[] ex = executors(getExecutorType(context.sender()));
    if (ex == null) {
      ex = executors(ExecutorType.NATIVE);
    }
    if (ex == null) {
      ex = executors(ExecutorType.ALL);
    }
    return ex;
  }

  private static ExecutorType getExecutorType(final CommandSender sender) {
    if (sender == null) {
      return ExecutorType.ALL;
    } else if (sender instanceof Player) {
      return ExecutorType.PLAYER;
    } else if (sender instanceof Entity) {
      return ExecutorType.ENTITY;
    } else if (sender instanceof ConsoleCommandSender) {
      return ExecutorType.CONSOLE;
    } else if (sender instanceof BlockCommandSender) {
      return ExecutorType.BLOCK;
    } else if (sender instanceof ProxiedCommandSender) {
      return ExecutorType.PROXY;
    } else if (sender instanceof RemoteConsoleCommandSender) {
      return ExecutorType.REMOTE;
    }
    return ExecutorType.ALL;
  }

  @Override
  public int hashCode() {
    return 31 * super.hashCode() + Objects.hash(key, cost);
  }

  @Override
  public boolean equals(final Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || !super.equals(obj) || getClass() != obj.getClass()) {
      return false;
    }
    final Command<?> other = (Command<?>) obj;
    return Double.compare(cost, other.cost) == 0 && Objects.equals(key, other.key);
  }

  @Override
  public String toString() {
    return "Command [key=" + key + ", aliases=" + aliases + ", arguments=" + arguments + ", subcommands=" + subcommands
        + ", shortDescription=" + shortDescription + ", usageDescription=" + Arrays.toString(usageDescription)
        + ", cost=" + cost + ", cooldown=" + cooldown + ", delay=" + delay + "]";
  }
}
