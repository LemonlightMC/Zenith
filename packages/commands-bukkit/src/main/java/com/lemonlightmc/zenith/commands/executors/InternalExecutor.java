package com.lemonlightmc.zenith.commands.executors;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;

import com.lemonlightmc.zenith.ZenithProvider;
import com.lemonlightmc.zenith.commands.BukkitCommandAPI;
import com.lemonlightmc.zenith.commands.Command;
import com.lemonlightmc.zenith.scheduler.GlobalScheduler;

/**
 * Bukkit {@link Command} adapter that delegates execution and tab completion to
 * a {@link Command}.
 */
public class InternalExecutor<S extends CommandSender> extends org.bukkit.command.Command {

  private final Command<S> cmd;
  private final BukkitCommandAPI api;
  private final boolean runAsync;

  /**
   * Creates a new internal executor for the given simple command.
   *
   * @param cmd      the simple command to delegate to
   * @param handler  the command handler to delegate execution to
   * @param runAsync {@code true} to execute command handling asynchronously
   * @throws IllegalArgumentException if {@code cmd} or {@code handler} is
   *                                  {@code null}
   */
  public InternalExecutor(final Command<S> cmd, final BukkitCommandAPI api,
      final boolean runAsync) {
    super(cmd == null ? null : cmd.name());
    if (cmd == null) {
      throw new IllegalArgumentException("Command cannot be null");
    }
    this.cmd = cmd;
    this.api = api;
    super.setAliases(List.copyOf(cmd.aliases()));
    this.runAsync = runAsync;
  }

  /**
   * Returns the delegated simple command.
   *
   * @return the simple command
   */
  public Command<S> getCommand() {
    return cmd;
  }

  /**
   * Returns the namespace of the delegated command.
   *
   * @return the command namespace
   */
  public String namespace() {
    return cmd.namespace();
  }

  /**
   * Returns the command label.
   *
   * @return the command label
   */
  @Override
  public String getLabel() {
    return super.getName();
  }

  /**
   * Updates the command label and synchronizes it with the delegated command key.
   *
   * @param label the new command label
   * @return {@code true} if the label was updated; {@code false} otherwise
   */
  @Override
  public boolean setLabel(final String label) {
    return false;
  }

  /**
   * Executes this command, optionally dispatching handling asynchronously.
   *
   * @param sender the command sender
   * @param label0 the command label used
   * @param args   the command arguments
   * @return {@code true} after handling is scheduled or completed
   */
  @SuppressWarnings("unchecked")
  @Override
  public boolean execute(final CommandSender sender, final String commandName, final String[] args) {
    if (!api.handler().shouldHandle((Command<CommandSender>) cmd, sender, commandName)) {
      return true;
    }
    if (!runAsync) {
      api.execute(sender, (Command<CommandSender>) cmd, commandName, args);
      return true;
    }
    GlobalScheduler.runAsync(() -> api.execute(sender, (Command<CommandSender>) cmd, commandName, args));
    return true;
  }

  /**
   * Provides tab-completion suggestions for this command.
   *
   * @param sender   the command sender
   * @param label    the command label used
   * @param args     the current command arguments
   * @param location the sender location, if available
   * @return the tab-completion suggestions
   */
  @Override
  @SuppressWarnings("unchecked")
  public List<String> tabComplete(
      final CommandSender sender,
      final String label,
      final String[] args,
      final Location location) {
    if (!api.handler().shouldHandle((Command<CommandSender>) cmd, sender, label)) {
      return List.of();
    }
    final com.lemonlightmc.zenith.commands.context.BukkitCommandContext<CommandSender> context = (com.lemonlightmc.zenith.commands.context.BukkitCommandContext<CommandSender>) api
        .handler().createCommandSource((Command<CommandSender>) cmd, label, sender);
    final String input = args == null ? "" : String.join(" ", args);
    return api.handler().tabComplete(context, input);
  }

  @Override
  public String toString() {
    return cmd.name().toString() + "(" + ZenithProvider.instance().getDescription().getFullName() + ")";
  }

  @Override
  public int hashCode() {
    return 31 + cmd.hashCode();
  }

  @Override
  public boolean equals(final Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    return cmd.equals(((InternalExecutor<?>) obj).cmd);
  }
}
