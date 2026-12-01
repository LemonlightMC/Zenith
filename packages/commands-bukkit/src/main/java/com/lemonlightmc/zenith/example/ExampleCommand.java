package com.lemonlightmc.zenith.example;

import com.lemonlightmc.zenith.commands.BukkitCommandAPI;
import com.lemonlightmc.zenith.commands.Command;
import com.lemonlightmc.zenith.commands.arguments.NumberArguments.*;
import com.lemonlightmc.zenith.commands.argumentsbase.CommandArguments;
import com.lemonlightmc.zenith.commands.context.BukkitCommandContext;
import com.lemonlightmc.zenith.commands.exceptions.CommandException;
import com.lemonlightmc.zenith.commands.executors.BukkitExecutors.ExecutorType;
import com.lemonlightmc.zenith.commands.suggestions.BukkitSuggestions;
import com.lemonlightmc.zenith.commands.suggestions.SuggestionInfo;
import com.lemonlightmc.zenith.commands.suggestions.Suggestions;

import java.util.List;

import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

/**
 * Example command demonstrating basic command registration and executor wiring.
 */
public class ExampleCommand extends Command<CommandSender> {

  /**
   * Creates and configures the example command.
   */
  public ExampleCommand(final BukkitCommandAPI commandAPI) {
    super(commandAPI, NamespacedKey.fromString("moreplugins:example"));
    withAliases("example2");
    withShortDescription("An example command");
    withFullDescription("An example command that does random stuff!");
    withUsage("&cUsage: /example <random|player>");
    withPermissions("moreplugins.example");
    // withHelp(List.of("&e/example &7- &fAn example command"));
    withArguments(
        new DoubleArgument("amount").withSuggestions(
            BukkitSuggestions.from((final SuggestionInfo<CommandSender, BukkitCommandContext<CommandSender>> info) -> {
              return List.of("64", "128");
            })));
    withArguments(new DoubleArgument("amount2").withSuggestions("1", "2", "3"));
    final DoubleArgument amount3 = new DoubleArgument("amount3")
        .withSuggestions(Suggestions.from("1", "2"));
    withArguments(amount3);
    executes(ExampleCommand::executes2, ExecutorType.ALL);
    executes(ExampleCommand::executes2);
    executesConsole(ExampleCommand::executesConsole2);
  }

  public static void executes1(final BukkitCommandContext<CommandSender> sender, final CommandArguments args)
      throws CommandException {
  }

  public static void executes2(final BukkitCommandContext<Player> sender, final CommandArguments args)
      throws CommandException {
  }

  public static void executesConsole2(
      final BukkitCommandContext<ConsoleCommandSender> sender,
      final CommandArguments args) throws CommandException {
  }
}
