package com.lemonlightmc.zenith.commands;

import java.util.List;

import com.lemonlightmc.zenith.commands.executors.AbstractCommand;

public class SubCommand<S> extends AbstractCommand<SubCommand<S>, S> {

  public SubCommand(final CommandAPI<?, S, SubCommand<S>, ?> commandAPI, final String... aliases) {
    super(commandAPI, aliases);
  }

  public SubCommand(final CommandAPI<?, S, SubCommand<S>, ?> commandAPI, final List<String> aliases) {
    super(commandAPI, aliases);
  }

  public static <S> SubCommand<S> create(final CommandAPI<?, S, SubCommand<S>, ?> commandAPI, final String... aliases) {
    return new SubCommand<S>(commandAPI, aliases);
  }

  public static <S> SubCommand<S> create(final CommandAPI<?, S, SubCommand<S>, ?> commandAPI,
      final List<String> aliases) {
    return new SubCommand<S>(commandAPI, aliases);
  }

  @Override
  public SubCommand<S> self() {
    return this;
  }

  @Override
  public String name() {
    return aliases == null || aliases.isEmpty() ? null : aliases.get(0);
  }

}
