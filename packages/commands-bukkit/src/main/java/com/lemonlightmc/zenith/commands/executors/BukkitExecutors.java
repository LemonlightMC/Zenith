package com.lemonlightmc.zenith.commands.executors;

import org.bukkit.command.BlockCommandSender;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.ProxiedCommandSender;
import org.bukkit.command.RemoteConsoleCommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import com.lemonlightmc.zenith.commands.argumentsbase.CommandArguments;
import com.lemonlightmc.zenith.commands.context.BukkitCommandContext;
import com.lemonlightmc.zenith.commands.exceptions.CommandException;
import com.lemonlightmc.zenith.commands.executors.Executors.*;

/**
 * Bukkit-specific executor interfaces for handling commands from different
 * sender types.
 */
public class BukkitExecutors {
  /**
   * Identifies the sender type an executor supports.
   */
  public enum ExecutorType {
    /** Matches any command sender. */
    ALL,

    PLAYER,

    ENTITY,

    CONSOLE,

    BLOCK,

    // NativeProxyCommandSender
    PROXY,

    // NativeProxyCommandSender (always)
    NATIVE,

    // RemoteConsoleCommandSender
    REMOTE,

    // Paper's FeedbackForwardingSender
    FEEDBACK_FORWARDING,
  }

  /**
   * Executor for commands run by a {@link Player}.
   */
  @FunctionalInterface
  public interface PlayerCommandExecutor extends NormalExecutor<Player, BukkitCommandContext<Player>> {

    /**
     * Executes the command for a player source.
     *
     * @param source the player command source
     * @param args   the parsed command arguments
     * @throws CommandException if command execution fails
     */
    @Override
    void run(BukkitCommandContext<Player> source, CommandArguments args) throws CommandException;

    /**
     * Returns the executor type for player commands.
     *
     * @return {@link ExecutorType#PLAYER}
     */
    default ExecutorType getType() {
      return ExecutorType.PLAYER;
    }
  }

  /**
   * Executor for commands run by an {@link Entity}.
   */
  @FunctionalInterface
  public interface EntityCommandExecutor
      extends NormalExecutor<Entity, BukkitCommandContext<Entity>> {

    /**
     * Executes the command for an entity source.
     *
     * @param source the entity command source
     * @param args   the parsed command arguments
     * @throws CommandException if command execution fails
     */
    @Override
    void run(BukkitCommandContext<Entity> source, CommandArguments args) throws CommandException;

    /**
     * Returns the executor type for entity commands.
     *
     * @return {@link ExecutorType#ENTITY}
     */
    default ExecutorType getType() {
      return ExecutorType.ENTITY;
    }
  }

  /**
   * Executor for commands run by a {@link BlockCommandSender}.
   */
  @FunctionalInterface
  public interface CommandBlockExecutor
      extends NormalExecutor<BlockCommandSender, BukkitCommandContext<BlockCommandSender>> {

    /**
     * Executes the command for a command block source.
     *
     * @param source the command block source
     * @param args   the parsed command arguments
     * @throws CommandException if command execution fails
     */
    @Override
    void run(BukkitCommandContext<BlockCommandSender> source, CommandArguments args)
        throws CommandException;

    /**
     * Returns the executor type for command block commands.
     *
     * @return {@link ExecutorType#BLOCK}
     */
    default ExecutorType getType() {
      return ExecutorType.BLOCK;
    }
  }

  /**
   * Executor for commands run by a {@link ConsoleCommandSender}.
   */
  @FunctionalInterface
  public interface ConsoleCommandExecutor
      extends NormalExecutor<ConsoleCommandSender, BukkitCommandContext<ConsoleCommandSender>> {

    /**
     * Executes the command for a console source.
     *
     * @param source the console command source
     * @param args   the parsed command arguments
     * @throws CommandException if command execution fails
     */
    @Override
    abstract void run(BukkitCommandContext<ConsoleCommandSender> source, CommandArguments args)
        throws CommandException;

    /**
     * Returns the executor type for console commands.
     *
     * @return {@link ExecutorType#CONSOLE}
     */
    default ExecutorType getType() {
      return ExecutorType.CONSOLE;
    }
  }

  /**
   * Executor for commands run by a {@link RemoteConsoleCommandSender}.
   */
  @FunctionalInterface
  public interface RemoteConsoleCommandExecutor
      extends
      NormalExecutor<RemoteConsoleCommandSender, BukkitCommandContext<RemoteConsoleCommandSender>> {

    /**
     * Executes the command for a remote console source.
     *
     * @param source the remote console command source
     * @param args   the parsed command arguments
     * @throws CommandException if command execution fails
     */
    @Override
    void run(BukkitCommandContext<RemoteConsoleCommandSender> source, CommandArguments args)
        throws CommandException;

    /**
     * Returns the executor type for remote console commands.
     *
     * @return {@link ExecutorType#REMOTE}
     */
    default ExecutorType getType() {
      return ExecutorType.REMOTE;
    }
  }

  /**
   * Executor for feedback-forwarding command execution.
   */
  @FunctionalInterface
  public interface FeedbackForwardingExecutor
      extends
      NormalExecutor<CommandSender, BukkitCommandContext<CommandSender>> {

    /**
     * Executes the command for a feedback-forwarding source.
     *
     * @param source the command source
     * @param args   the parsed command arguments
     */
    @Override
    void run(BukkitCommandContext<CommandSender> source, CommandArguments args);

    /**
     * Returns the executor type for feedback-forwarding commands.
     *
     * @return {@link ExecutorType#FEEDBACK_FORWARDING}
     */
    default ExecutorType getType() {
      return ExecutorType.FEEDBACK_FORWARDING;
    }
  }

  /**
   * Executor for commands run by a {@link ProxiedCommandSender}.
   */
  @FunctionalInterface
  public interface ProxyCommandExecutor
      extends NormalExecutor<ProxiedCommandSender, BukkitCommandContext<ProxiedCommandSender>> {

    /**
     * Executes the command for a proxied source.
     *
     * @param source the proxied command source
     * @param args   the parsed command arguments
     * @throws CommandException if command execution fails
     */
    @Override
    void run(BukkitCommandContext<ProxiedCommandSender> source, CommandArguments args) throws CommandException;

    /**
     * Returns the executor type for proxied commands.
     *
     * @return {@link ExecutorType#PROXY}
     */
    default ExecutorType getType() {
      return ExecutorType.PROXY;
    }
  }

  /**
   * Executor for commands run by a native proxied sender.
   */
  @FunctionalInterface
  public interface NativeCommandExecutor
      extends NormalExecutor<ProxiedCommandSender, BukkitCommandContext<ProxiedCommandSender>> {

    /**
     * Executes the command for a native proxied source.
     *
     * @param source the proxied command source
     * @param args   the parsed command arguments
     * @throws CommandException if command execution fails
     */
    @Override
    void run(BukkitCommandContext<ProxiedCommandSender> source, CommandArguments args) throws CommandException;

    /**
     * Returns the executor type for native commands.
     *
     * @return {@link ExecutorType#NATIVE}
     */
    default ExecutorType getType() {
      return ExecutorType.NATIVE;
    }
  }
}
