package com.lemonlightmc.zenith.commands;

import java.util.ArrayList;
import java.util.List;

import com.lemonlightmc.zenith.commands.executors.AbstractCommand;
import com.lemonlightmc.zenith.commands.executors.CommandContext;
import com.lemonlightmc.zenith.commands.executors.Executors.CommandExecutor;
import com.lemonlightmc.zenith.commands.executors.Executors.NormalExecutor;

public class SubCommand<S, CTX extends CommandContext<S, CTX>> extends AbstractCommand<SubCommand<S, CTX>, S, CTX> {

  private final List<CommandExecutor<S, CTX>> executors = new ArrayList<>();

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

  @Override
  protected NormalExecutor<? extends S, CTX>[] resolveExecutors(final CTX context) {
    @SuppressWarnings("unchecked")
    final NormalExecutor<? extends S, CTX>[] arr = executors.toArray(NormalExecutor[]::new);
    return arr;
  }

  @Override
  public boolean hasExecutors() {
    return !executors.isEmpty();
  }

  @Override
  public SubCommand<S, CTX> executes(NormalExecutor<S, CTX> executor) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'executes'");
  }
}
