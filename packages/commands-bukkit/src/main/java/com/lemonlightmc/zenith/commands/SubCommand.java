package com.lemonlightmc.zenith.commands;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.lemonlightmc.zenith.commands.executors.AbstractCommand;
import com.lemonlightmc.zenith.commands.executors.CommandContext;
import com.lemonlightmc.zenith.commands.executors.Executors.NormalExecutor;

/**
 * A subcommand that can be attached to another command.
 *
 * @param <S> the platform sender/source type
 * @param <CTX> the command context type
 */
public class SubCommand<S, CTX extends CommandContext<S, CTX>> extends AbstractCommand<SubCommand<S, CTX>, S, CTX> {

  private final List<NormalExecutor<S, CTX>> executors = new ArrayList<>();

  public SubCommand(final CommandAPI<?, S, SubCommand<S, CTX>, CTX> commandAPI, final String... aliases) {
    super(commandAPI, aliases);
  }

  public SubCommand(final CommandAPI<?, S, SubCommand<S, CTX>, CTX> commandAPI, final List<String> aliases) {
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
  public SubCommand<S, CTX> executes(final NormalExecutor<S, CTX> executor) {
    if (executor != null) {
      this.executors.add(executor);
    }
    return self();
  }

  public SubCommand<S, CTX> clearExecutors() {
    this.executors.clear();
    return self();
  }

  public List<NormalExecutor<S, CTX>> executors() {
    return executors;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), executors);
  }

  @Override
  public boolean equals(final Object obj) {
    if (this == obj) {
      return true;
    }
    if (!super.equals(obj) || getClass() != obj.getClass()) {
      return false;
    }
    final SubCommand<?, ?> other = (SubCommand<?, ?>) obj;
    return Objects.equals(executors, other.executors);
  }

  @Override
  public String toString() {
    return "SubCommand [name=" + name() + ", aliases=" + aliases + ", arguments=" + arguments + ", subcommands=" + subcommands
        + ", executors=" + executors.size() + "]";
  }
}
