package com.lemonlightmc.zenith.commands;

import java.util.List;

import com.lemonlightmc.zenith.commands.executors.AbstractCommand;
import com.lemonlightmc.zenith.commands.executors.CommandContext;

public class SubCommand<S, CTX extends CommandContext<S, CTX>> extends AbstractCommand<SubCommand<S, CTX>, S, CTX> {

  public SubCommand(final CommandAPI<?, S, SubCommand<S, CTX>, ?> commandAPI, final String... aliases) {
    super(commandAPI, aliases);
  }

  public SubCommand(final CommandAPI<?, S, SubCommand<S, CTX>, ?> commandAPI, final List<String> aliases) {
    super(commandAPI, aliases);
  }

  public static <S, CTX extends CommandContext<S, CTX>> SubCommand<S, CTX> create(
      final CommandAPI<?, S, SubCommand<S, CTX>, CTX> commandAPI, final String... aliases) {
    return new SubCommand<S, CTX>(commandAPI, aliases);
  }

  public static <S, CTX extends CommandContext<S, CTX>> SubCommand<S, CTX> create(
      final CommandAPI<?, S, SubCommand<S, CTX>, CTX> commandAPI,
      final List<String> aliases) {
    return new SubCommand<S, CTX>(commandAPI, aliases);
  }

  @Override
  public SubCommand<S, CTX> self() {
    return this;
  }

  @Override
  public String name() {
    return aliases == null || aliases.isEmpty() ? null : aliases.get(0);
  }
}
