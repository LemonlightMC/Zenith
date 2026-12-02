package com.lemonlightmc.zenith.commands.executors;

import com.lemonlightmc.zenith.actions.common.ActionContext;
import com.lemonlightmc.zenith.actions.common.Condition;
import com.lemonlightmc.zenith.actions.common.Condition.ConditionSet;
import com.lemonlightmc.zenith.actions.bukkit.Conditions;
import com.lemonlightmc.zenith.additive.StringUtils;
import com.lemonlightmc.zenith.additive.time.DurationFormatter;
import com.lemonlightmc.zenith.additive.time.PolyTimeUnit;
import com.lemonlightmc.zenith.commands.CommandAPI;
import com.lemonlightmc.zenith.commands.argumentsbase.Argument;
import com.lemonlightmc.zenith.commands.argumentsbase.CommandArguments;
import com.lemonlightmc.zenith.commands.context.CommandAPIConfig;
import com.lemonlightmc.zenith.commands.exceptions.CommandException;
import com.lemonlightmc.zenith.commands.exceptions.DuplicateArgumentException;
import com.lemonlightmc.zenith.commands.exceptions.GreedyArgumentException;
import com.lemonlightmc.zenith.commands.exceptions.MissingCommandExecutorException;
import com.lemonlightmc.zenith.commands.exceptions.OptionalArgumentException;
import com.lemonlightmc.zenith.commands.exceptions.ProcessorException;
import com.lemonlightmc.zenith.commands.executors.Executors.NormalExecutor;
import com.lemonlightmc.zenith.commands.suggestions.SuggestionInfo;
import com.lemonlightmc.zenith.commands.suggestions.Suggestions;
import com.lemonlightmc.zenith.scheduler.GlobalScheduler;
import com.lemonlightmc.zenith.utils.CooldownStore;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * Base implementation for commands and subcommands.
 *
 * <p>Provides alias management, arguments, subcommands, requirements,
 * cooldown/delay handling, processors, and execution dispatch.
 *
 * @param <T> the concrete command type for fluent chaining
 * @param <S> the platform sender/source type
 * @param <CTX> the command context type
 */
public abstract class AbstractCommand<T extends AbstractCommand<T, S, CTX>, S, CTX extends CommandContext<S, CTX>> {

  protected List<String> aliases = new ArrayList<>();
  protected List<Argument<?, ?, S, CTX>> arguments = new ArrayList<>();
  protected boolean hasOptional = false;

  // per alias mapping - keep initalialized to null when empty
  protected Map<String, AbstractCommand<?, S, CTX>> subcommands = null;
  // keep initalialized to null when empty
  protected ConditionSet requirements = null;
  private final List<CommandProcessor<S, CTX>> preProcessors = new ArrayList<>();
  private final List<CommandProcessor<S, CTX>> postProcessors = new ArrayList<>();
  protected final CommandAPIConfig<?, S, CTX> commandConfig;

  protected String shortDescription;
  protected String fullDescription;
  protected String[] usageDescription;
  protected String helpMessage;

  // null means use config default; Duration.ZERO disables.
  protected Duration cooldown = null;
  protected Duration delay = null;
  protected CooldownStore<UUID> cooldownStore = null;

  public AbstractCommand(final CommandAPI<?, S, ?, CTX> commandAPI) {
    if (commandAPI == null) {
      throw new IllegalArgumentException("CommandAPI cannot be null");
    }
    this.commandConfig = commandAPI.config();
    this.cooldown = commandConfig.defaultCooldown();
    this.delay = commandConfig.defaultDelay();
  }

  public AbstractCommand(final CommandAPI<?, S, ?, CTX> commandAPI, final String[] aliases) {
    this(commandAPI);
    withAliases(aliases);
  }

  public AbstractCommand(final CommandAPI<?, S, ?, CTX> commandAPI, final Collection<String> aliases) {
    this(commandAPI);
    withAliases(aliases);
  }

  public abstract T self();

  public abstract String name();

  protected abstract NormalExecutor<? extends S, CTX>[] resolveExecutors(final CTX context);

  public abstract boolean hasExecutors();

  public abstract T executes(final NormalExecutor<S, CTX> executor);

  // ============ Usage ============
  public String shortDescription() {
    return shortDescription;
  }

  public T withShortDescription(final String desc) {
    this.shortDescription = desc;
    return self();
  }

  public String fullDescription() {
    return fullDescription;
  }

  public T withFullDescription(final String desc) {
    this.fullDescription = desc;
    return self();
  }

  /**
   * Sets the usage description from a newline-separated string.
   *
   * @param usage the usage description
   * @return this command
   */

  public T withUsage(final String usage) {
    this.usageDescription = usage == null ? null : usage.split("\n");
    return self();
  }

  /**
   * Sets the usage description lines for this command.
   *
   * @param usage the usage description lines
   * @return this command
   */

  public T withUsage(final String... usage) {
    this.usageDescription = usage;
    return self();
  }

  /**
   * Sets the usage description lines for this command.
   *
   * @param usage the usage description lines
   * @return this command
   */

  public T withUsage(final List<String> usage) {
    this.usageDescription = usage == null ? null : usage.toArray(String[]::new);
    return self();
  }

  /**
   * Returns the configured usage description lines.
   *
   * @return the usage description lines, or {@code null} if not set
   */

  public String[] usage() {
    return usageDescription;
  }

  /**
   * Sets the short and full help descriptions for this command.
   *
   * @param shortDesc the short description
   * @param fullDesc  the full description
   * @return this command
   */

  public T withHelp(
      final String shortDesc,
      final String fullDesc) {
    this.shortDescription = shortDesc;
    this.fullDescription = fullDesc;
    return self();
  }

  /**
   * Sets the help message from multiple lines.
   *
   * @param help the help message lines
   * @return this command
   */

  public T withHelp(final List<String> help) {
    this.helpMessage = String.join("\n", help);
    return self();
  }

  /**
   * Sets the help message for this command.
   *
   * @param help the help message
   * @return this command
   */

  public T withHelp(final String help) {
    this.helpMessage = help;
    return self();
  }

  /**
   * Returns the configured help message as individual lines.
   *
   * @return the help message lines, or {@code null} if not set
   */

  public List<String> help() {
    return helpMessage == null ? null : List.of(helpMessage.split("\n"));
  }

  // ============ Aliases ============

  public List<String> resolveAliases(final String commandPrefix) {
    final List<String> resolved = new ArrayList<>();
    for (String alias : aliases) {
      if (resolved.contains(alias)) {
        continue;
      }
      resolved.add(alias);
      if (alias.contains(":") || commandPrefix == null) {
        continue;
      }
      alias = commandPrefix + ":" + alias;
      if (resolved.contains(alias)) {
        continue;
      }
      resolved.add(alias);
    }
    return resolved;
  }

  public T withAliases(String alias) {
    alias = StringUtils.prepareLowercase(alias);
    if (alias == null || aliases.contains(alias)) {
      return self();
    }
    aliases.add(alias);
    return self();
  }

  public T withAliases(final Collection<String> aliases) {
    if (aliases == null || aliases.isEmpty()) {
      return self();
    }
    for (final String alias : aliases) {
      withAliases(alias);
    }
    return self();
  }

  public T withAliases(final String... aliases) {
    if (aliases == null || aliases.length == 0) {
      return self();
    }
    for (final String alias : aliases) {
      withAliases(alias);
    }
    return self();
  }

  public T removeAliases(String alias) {
    if (aliases.isEmpty()) {
      return self();
    }
    alias = StringUtils.lowercase(alias);
    if (alias != null) {
      this.aliases.remove(alias);
    }
    return self();
  }

  public T removeAliases(final Collection<String> aliases) {
    if (aliases == null || aliases.isEmpty() || aliases.isEmpty()) {
      return self();
    }
    for (String alias : aliases) {
      alias = StringUtils.lowercase(alias);
      if (alias != null) {
        this.aliases.remove(alias);
      }
    }
    return self();
  }

  public T removeAliases(final String... aliases) {
    if (aliases == null || aliases.length == 0 || this.aliases.isEmpty()) {
      return self();
    }
    for (String alias : aliases) {
      alias = StringUtils.lowercase(alias);
      if (alias != null) {
        this.aliases.remove(alias);
      }
    }
    return self();
  }

  public T clearAliases() {
    if (aliases != null) {
      this.aliases.clear();
    }
    return self();
  }

  public List<String> aliases() {
    return this.aliases;
  }

  public boolean hasAlias(final String alias) {
    return alias == null || alias.isEmpty() || aliases.isEmpty() ? false
        : this.aliases.contains(StringUtils.lowercase(alias));
  }

  public boolean hasAliases() {
    return !aliases.isEmpty();
  }

  // ============ Requirements ============
  public T withRequirements(final Condition condition) {
    requirements().add(condition);
    return self();
  }

  @SafeVarargs
  public final T withRequirements(final Condition... conditions) {
    requirements().addAll(conditions);
    return self();
  }

  public T withRequirements(final Collection<Condition> conditions) {
    requirements().addAll(conditions);
    return self();
  }

  public T withRequirements(final Predicate<ActionContext> predicate) {
    requirements().add(Condition.of(predicate));
    return self();
  }

  public T withPermissions(String permission) {
    permission = StringUtils.prepare(permission);
    if (permission == null) {
      return self();
    }
    requirements().add(Conditions.PermissionConditions.allowed(permission));
    return self();
  }

  public T withPermissions(final String... permissions) {
    if (permissions == null || permissions.length == 0) {
      return self();
    }
    for (String perm : permissions) {
      perm = StringUtils.prepare(perm);
      if (perm != null) {
        requirements().add(Conditions.PermissionConditions.allowed(perm));
      }
    }
    return self();
  }

  public T withPermissions(final Collection<String> permissions) {
    if (permissions == null || permissions.isEmpty()) {
      return self();
    }
    for (String perm : permissions) {
      perm = StringUtils.prepare(perm);
      if (perm != null) {
        requirements().add(Conditions.PermissionConditions.allowed(perm));
      }
    }
    return self();
  }

  public T setRequirements(final List<Condition> requirements) {
    if (requirements == null) {
      return self();
    }
    if (requirements.isEmpty()) {
      this.requirements = null;
      return self();
    }
    requirements().addAll(requirements);
    return self();
  }

  public boolean hasRequirements() {
    return requirements != null && !requirements.isEmpty();
  }

  public T clearRequirements() {
    if (requirements != null) {
      requirements.clear();
    }
    return self();
  }

  public ConditionSet requirements() {
    if (requirements == null) {
      requirements = new ConditionSet();
    }
    return requirements;
  }

  public boolean checkRequirements(final CTX source) {
    if (requirements == null) {
      return true;
    }
    return requirements.test((com.lemonlightmc.zenith.actions.common.ActionContext) (Object) source);
  }

  // ============ Arguments ============
  public T withArguments(final Argument<?, ?, S, CTX> arg, final Boolean optional) {
    if (arg == null) {
      return self();
    }
    if (!arguments.isEmpty() && arguments.get(arguments.size() - 1).type().isGreedy()) {
      throw new GreedyArgumentException(arg.name(), GreedyArgumentException.buildArgsStr(arguments));
    }
    for (final Argument<?, ?, S, CTX> tempArg : arguments) {
      if (tempArg.name().equals(arg.name())) {
        throw new DuplicateArgumentException(arg.name());
      }
    }
    if (optional != null) {
      arg.setOptional(optional);
    }

    final boolean seenOptional = arguments.stream().anyMatch(Argument::isOptional);
    if (arg.isOptional()) {
      hasOptional = true;
    } else if (seenOptional) {
      final Argument<?, ?, S, CTX> lastOptional = arguments.stream().filter(Argument::isOptional).reduce((a, b) -> b)
          .orElse(null);
      if (lastOptional != null) {
        throw new OptionalArgumentException(arg.name(), lastOptional.name());
      }
      throw new OptionalArgumentException(arg.name());
    } else {
      hasOptional = seenOptional;
    }

    arguments.add(arg);
    return self();
  }

  @SafeVarargs
  public final T withArguments(final Argument<?, ?, S, CTX>... args) {
    if (args == null || args.length == 0) {
      return self();
    }
    for (final Argument<?, ?, S, CTX> arg : args) {
      withArguments(arg, null);
    }
    return self();
  }

  public T withArguments(final Collection<Argument<?, ?, S, CTX>> args) {
    if (args == null || args.isEmpty()) {
      return self();
    }
    for (final Argument<?, ?, S, CTX> arg : args) {
      withArguments(arg, null);
    }
    return self();
  }

  public T withArguments(final Collection<Argument<?, ?, S, CTX>> args, final boolean optional) {
    if (args == null || args.isEmpty()) {
      return self();
    }
    for (final Argument<?, ?, S, CTX> arg : args) {
      withArguments(arg, optional);
    }
    return self();
  }

  public T withArguments(final Argument<?, ?, S, CTX>[] args, final boolean optional) {
    if (args == null || args.length == 0) {
      return self();
    }
    for (final Argument<?, ?, S, CTX> arg : args) {
      withArguments(arg, optional);
    }
    return self();
  }

  public T withOptionalArguments(final Collection<Argument<?, ?, S, CTX>> args) {
    return withArguments(args, true);
  }

  @SafeVarargs
  public final T withOptionalArguments(final Argument<?, ?, S, CTX>... args) {
    return withArguments(args, true);
  }

  public T setArguments(final List<Argument<?, ?, S, CTX>> args) {
    arguments.clear();
    hasOptional = false;
    if (args != null && !args.isEmpty()) {
      for (final Argument<?, ?, S, CTX> arg : args) {
        withArguments(arg, null);
      }
    }
    return self();
  }

  @SuppressWarnings("unchecked")
  public boolean hasArguments(final Argument<?, ?, S, CTX>... args) {
    return args != null && args.length != 0 && arguments.containsAll(List.of(args));
  }

  public boolean hasArguments() {
    return !arguments.isEmpty();
  }

  public List<Argument<?, ?, S, CTX>> arguments() {
    return arguments;
  }

  public List<Argument<?, ?, S, CTX>> getOptionalArguments() {
    final List<Argument<?, ?, S, CTX>> list = new ArrayList<>();
    for (final Argument<?, ?, S, CTX> argument : arguments) {
      if (argument.isOptional()) {
        list.add(argument);
      }
    }
    return list;
  }

  private void recomputeHasOptional() {
    hasOptional = arguments.stream().anyMatch(Argument::isOptional);
  }

  public T removeArguments(final Collection<Argument<?, ?, S, CTX>> args) {
    if (args != null && !args.isEmpty()) {
      arguments.removeAll(args);
      recomputeHasOptional();
    }
    return self();
  }

  @SafeVarargs
  public final T removeArguments(final Argument<?, ?, S, CTX>... args) {
    if (args != null && args.length != 0) {
      arguments.removeAll(List.of(args));
      recomputeHasOptional();
    }
    return self();
  }

  public T clearArguments() {
    arguments.clear();
    hasOptional = false;
    return self();
  }

  // ============ Subcommands ============
  public T withSubcommands(final Collection<AbstractCommand<?, S, CTX>> subs) {
    if (subs == null || subs.isEmpty()) {
      return self();
    }
    if (subcommands == null) {
      subcommands = new HashMap<>();
    }
    for (final AbstractCommand<?, S, CTX> sub : subs) {
      if (sub == null || sub.aliases().isEmpty()) {
        continue;
      }
      for (final String alias : sub.aliases()) {
        subcommands.put(alias, sub);
      }
    }
    return self();
  }

  @SafeVarargs
  public final T withSubcommands(final AbstractCommand<?, S, CTX>... subs) {
    if (subs == null || subs.length == 0) {
      return self();
    }
    if (subcommands == null) {
      subcommands = new HashMap<>();
    }
    for (final AbstractCommand<?, S, CTX> sub : subs) {
      if (sub == null || sub.aliases.isEmpty()) {
        continue;
      }
      for (final String alias : sub.aliases) {
        subcommands.put(alias, sub);
      }
    }
    return self();
  }

  public final T withSubcommands(final AbstractCommand<?, S, CTX> sub) {
    if (sub == null || sub.aliases.isEmpty()) {
      return self();
    }
    if (subcommands == null) {
      subcommands = new HashMap<>();
    }
    for (final String alias : sub.aliases) {
      subcommands.put(alias, sub);
    }
    return self();
  }

  public T setSubcommands(final List<AbstractCommand<?, S, CTX>> subs) {
    if (subs == null) {
      return self();
    }
    if (subs.isEmpty()) {
      subcommands = null;
      return self();
    }
    if (subcommands == null) {
      subcommands = new HashMap<>();
    } else {
      subcommands.clear();
    }
    for (final AbstractCommand<?, S, CTX> sub : subs) {
      if (sub == null || sub.aliases.isEmpty()) {
        continue;
      }
      for (final String alias : sub.aliases) {
        subcommands.put(alias, sub);
      }
    }
    return self();
  }

  @SafeVarargs
  public final T removeSubcommands(final AbstractCommand<?, S, CTX>... subs) {
    if (subs == null || subs.length == 0 || !hasSubcommands()) {
      return self();
    }
    for (final AbstractCommand<?, S, CTX> sub : subs) {
      if (sub == null || sub.aliases.isEmpty()) {
        continue;
      }
      for (final String alias : sub.aliases) {
        subcommands.put(alias, sub);
      }
    }
    return self();
  }

  public T removeSubcommands(final Collection<AbstractCommand<?, S, CTX>> subs) {
    if (subs == null || subs.isEmpty() || !hasSubcommands()) {
      return self();
    }
    for (final AbstractCommand<?, S, CTX> sub : subs) {
      if (sub == null || sub.aliases.isEmpty()) {
        continue;
      }
      for (final String alias : sub.aliases) {
        subcommands.put(alias, sub);
      }
    }
    return self();
  }

  public T removeSubcommands(final AbstractCommand<?, S, CTX> sub) {
    if (sub == null || sub.aliases.isEmpty() || !hasSubcommands()) {
      return self();
    }
    for (final String alias : sub.aliases) {
      subcommands.put(alias, sub);
    }
    return self();
  }

  public T clearSubcommands() {
    if (subcommands != null) {
      subcommands.clear();
      subcommands = null;
    }
    return self();
  }

  public boolean hasSubcommand(final AbstractCommand<?, S, CTX> sub) {
    if (sub == null || sub.aliases.isEmpty() || !hasSubcommands()) {
      return false;
    }
    for (final String key : sub.aliases) {
      if (subcommands.containsKey(key)) {
        return true;
      }
    }
    return false;
  }

  public boolean hasSubcommands() {
    return subcommands != null && !subcommands.isEmpty();
  }

  public boolean isSubcommand(String sub) {
    if (!hasSubcommands()) {
      return false;
    }
    sub = StringUtils.prepareLowercase(sub);
    return sub != null && subcommands.containsKey(sub);
  }

  public AbstractCommand<?, S, CTX> getSubcommand(String sub) {
    if (!hasSubcommands()) {
      return null;
    }
    sub = StringUtils.prepareLowercase(sub);
    if (sub == null) {
      return null;
    }
    return subcommands.get(sub);
  }

  public Map<String, AbstractCommand<?, S, CTX>> subcommands() {
    return subcommands;
  }

  // ============ Cooldown/Delay ============

  public Duration cooldown() {
    return cooldown;
  }

  public T withCooldown(final Duration cooldown) {
    if (cooldown == null || cooldown.isNegative() || cooldown.isZero()) {
      this.cooldown = Duration.ZERO;
    } else {
      this.cooldown = cooldown;
    }
    return self();
  }

  public T withCooldown(final long ticks) {
    return withCooldown(ticks <= 0L ? Duration.ZERO : Duration.ofMillis(ticks * 50));
  }

  public T withCooldown(final long amount, final PolyTimeUnit unit) {
    return withCooldown(amount <= 0L ? Duration.ZERO : Duration.ofMillis(unit.toMillis(amount)));
  }

  public Duration delay() {
    return delay;
  }

  public T withDelay(final Duration delay) {
    if (delay == null || delay.isNegative() || delay.isZero()) {
      this.delay = Duration.ZERO;
    } else {
      this.delay = delay;
    }
    return self();
  }

  public T withDelay(final long ticks) {
    return withDelay(ticks <= 0L ? Duration.ZERO : Duration.ofMillis(ticks * 50L));
  }

  public T withDelay(final long amount, final PolyTimeUnit unit) {
    return withDelay(amount <= 0L ? Duration.ZERO : Duration.ofMillis(unit.toMillis(amount)));
  }

  protected CooldownStore<UUID> cooldownStore() {
    if (cooldownStore == null) {
      cooldownStore = new CooldownStore<UUID>(0L);
    }
    return cooldownStore;
  }

  // ============ Pre/Post Processors ============

  public void withPreProcessor(final CommandProcessor<S, CTX> preProcessor) {
    this.preProcessors.add(preProcessor);
  }

  public boolean hasPreProcessors() {
    return !preProcessors.isEmpty();
  }

  public List<CommandProcessor<S, CTX>> preProcessors() {
    return preProcessors;
  }

  public void clearPreProcessors() {
    this.preProcessors.clear();
  }

  public void preProcess(final CTX context) throws ProcessorException {
    try {
      for (final CommandProcessor<S, CTX> processor : commandConfig.preProcessors()) {
        processor.process(context);
      }
      for (final CommandProcessor<S, CTX> processor : preProcessors) {
        processor.process(context);
      }
    } catch (final CommandException e) {
      throw ProcessorException.preProcessor(this, e);
    }
  }

  public void withPostProcessor(final CommandProcessor<S, CTX> postProcessor) {
    this.postProcessors.add(postProcessor);
  }

  public boolean hasPostProcessors() {
    return !postProcessors.isEmpty();
  }

  public List<CommandProcessor<S, CTX>> postProcessors() {
    return postProcessors;
  }

  public void clearPostProcessors() {
    this.postProcessors.clear();
  }

  public void postProcess(final CTX context) throws ProcessorException {
    try {
      for (final CommandProcessor<S, CTX> processor : commandConfig.postProcessors()) {
        processor.process(context);
      }
      for (final CommandProcessor<S, CTX> processor : postProcessors) {
        processor.process(context);
      }
    } catch (final CommandException e) {
      throw ProcessorException.postProcessor(this, e);
    }
  }

  // ============ execution ============
  protected boolean hasAnyExecutors() {
    if (hasExecutors()) {
      return true;
    }
    if (!hasSubcommands()) {
      return false;
    }
    for (final AbstractCommand<?, S, CTX> sub : subcommands.values()) {
      if (sub.hasAnyExecutors()) {
        return true;
      }
    }
    return false;
  }

  protected void run(final CTX context, final CommandArguments args, final int idx)
      throws CommandException {
    final AbstractCommand<?, S, CTX> sub = getSubcommand(args.getRaw(idx));
    if (sub != null) {
      sub.run(context, args, idx + 1);
      return;
    }
    if (!hasExecutors()) {
      return;
    }

    if (!checkCooldown(context)) {
      return;
    }
    try {
      preProcess(context);
    } catch (final ProcessorException e) {
      final Throwable cause = e.getCause();
      if (cause instanceof final CommandException ce && ce.getMessage() != null) {
        context.sendError(ce);
      } else if (e.getMessage() != null && cause == null) {
        context.sendError(e);
      }
      return;
    }

    final long delayMillis = delay.toMillis();
    if (delayMillis > 0L) {
      if (!commandConfig.delayMessage().isEmpty()) {
        context.sendMessage(commandConfig.delayMessage(), null,
            DurationFormatter.CONCISE.format(delayMillis), null, null);
      }
      GlobalScheduler.runLater(() -> {
        executeResolved(context, args);
      }, Math.max(1L, (delayMillis + 49L) / 50L));
      return;
    }

    executeResolved(context, args);
  }

  private void executeResolved(final CTX context, final CommandArguments args) throws CommandException {
    try {
      for (final NormalExecutor<? extends S, CTX> normalExecutor : context.command().resolveExecutors(context)) {
        normalExecutor.executeWith(context, args);
      }
    } catch (final CommandException e) {
      context.sendError(e);
    } catch (final Throwable t) {
      context
          .sendError(new CommandException("Exception while executing command '" + context.label() + "'", t));
    }

    if (!context.isPlayer()) {
      return;
    }
    if (!cooldown.isZero()) {
      cooldownStore().set(context.uuid(), cooldown.toMillis());
    }
    try {
      postProcess(context);
    } catch (final ProcessorException e) {
      final Throwable cause = e.getCause();
      if (cause instanceof final CommandException ce && ce.getMessage() != null) {
        context.sendError(ce);
      } else if (e.getMessage() != null && cause == null) {
        context.sendError(e);
      }
    }
  }

  private boolean checkCooldown(final CTX source) {
    if (!source.isPlayer() || cooldown.isZero()) {
      return true;
    }
    final UUID uuid = source.uuid();
    final CooldownStore<UUID> store = cooldownStore();
    if (!store.isOnCooldown(uuid)) {
      return true;
    }
    final long remaining = Math.max(0L, store.getRemaining(uuid));
    if (!commandConfig.cooldownMessage().isEmpty()) {
      source.sendMessage(commandConfig.cooldownMessage(), DurationFormatter.CONCISE.format(remaining), null, null,
          null);
    }
    return false;
  }

  public List<Suggestions<S, CTX>> tabComplete(final SuggestionInfo<S, CTX> info, int idx) {
    if (arguments.isEmpty() && subcommands.isEmpty()) {
      return null;
    }

    if (idx >= 0) {
      if (idx < info.args().count()) {
        final AbstractCommand<?, S, CTX> sub = getSubcommand(info.args().getRaw(idx));
        if (sub != null) {
          if (!sub.checkRequirements(info.context())) {
            return null;
          }
          return sub.tabComplete(info, idx + 1);
        }
      }
      if (!subcommands.isEmpty() && idx == 0) {
        final List<String> list = new ArrayList<>();
        for (final AbstractCommand<?, S, CTX> sub : subcommands.values()) {
          if (!sub.checkRequirements(info.context())) {
            continue;
          }
          list.addAll(sub.aliases());
        }
        if (!list.isEmpty()) {
          return List.of(Suggestions.from(list));
        }
      }
      if (arguments.isEmpty()) {
        return null;
      }
      idx = -(info.args().count() - idx);
    }

    final int argIndex = Math.abs(idx + 1);
    if (argIndex < 0 || argIndex >= arguments.size()) {
      return null;
    }
    final Argument<?, ?, S, CTX> arg = arguments.get(argIndex);
    if (arg == null || !arg.checkRequirements(info.context())) {
      return null;
    }
    return arg.suggestions();
  }

  /**
   * Prepares this command for registration by validating executors and populating
   * default metadata.
   *
   * @throws MissingCommandExecutorException if no executors are configured
   */
  public void build() {
    if (!hasAnyExecutors()) {
      throw new MissingCommandExecutorException(name().toString());
    }
    if (fullDescription == null || fullDescription.isBlank()) {
      fullDescription = shortDescription == null || shortDescription.isBlank()
          ? "Executes the " + name() + " command."
          : shortDescription;
    }
    if (shortDescription == null || shortDescription.isBlank()) {
      shortDescription = fullDescription;
    }
    if (usageDescription == null || usageDescription.length == 0) {
      usageDescription = buildUsageString("/", this, name()).toArray(String[]::new);
    }
    if (helpMessage == null || helpMessage.isBlank()) {
      final StringBuilder builder = new StringBuilder();
      builder.append(shortDescription);
      if (!Objects.equals(shortDescription, fullDescription)) {
        builder.append('\n').append(fullDescription);
      }

      if (usageDescription != null && usageDescription.length != 0) {
        builder.append("\nUsage:");
        for (final String usageLine : usageDescription) {
          if (usageLine != null && !usageLine.isBlank()) {
            builder.append("\n  ").append(usageLine);
          }
        }
      }

      final List<String> aliasList = new ArrayList<>();
      if (aliases != null && !aliases.isEmpty()) {
        for (final String alias : aliases) {
          if (alias != null && !alias.isBlank() && !alias.equalsIgnoreCase(name())) {
            aliasList.add(alias);
          }
        }
      }
      if (!aliasList.isEmpty()) {
        aliasList.sort(String.CASE_INSENSITIVE_ORDER);
        builder.append("\nAliases: ").append(String.join(", ", aliasList));
      }

      helpMessage = builder.toString();
    }
  }

  private List<String> buildUsageString(final String prefix, final AbstractCommand<?, S, CTX> command,
      final String label) {
    final List<String> usages = new ArrayList<>();
    final String effectiveLabel = (label == null || label.isBlank()) ? formatAliases(command.aliases()) : label;
    final String base = prefix + effectiveLabel;

    final StringBuilder own = new StringBuilder(base);
    if (command.arguments() != null) {
      for (final Argument<?, ?, S, CTX> arg : command.arguments()) {
        own.append(' ').append(arg.helpString());
      }
    }

    if (command.hasSubcommands()) {
      if (command.hasExecutors()) {
        usages.add(own.toString());
      }
      for (final AbstractCommand<?, S, CTX> subCmd : command.subcommands().values()) {
        usages.addAll(buildUsageString(base + " ", subCmd, formatAliases(subCmd.aliases())));
      }
    } else {
      usages.add(own.toString());
    }
    return usages;
  }

  private String formatAliases(final Collection<String> aliases) {
    if (aliases == null || aliases.isEmpty()) {
      return "<command>";
    }
    if (aliases.size() == 1) {
      return aliases.iterator().next();
    }
    final List<String> sorted = new ArrayList<>(aliases);
    sorted.sort(String.CASE_INSENSITIVE_ORDER);
    return "<" + String.join("|", sorted) + ">";
  }

  @Override
  public String toString() {
    return "AbstractCommand [arguments=" + arguments + ", subcommands=" + subcommands + ", aliases=" + aliases
        + ", requirements=" + requirements + ", cooldown=" + cooldown
        + ", delay=" + delay + "]";
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), arguments, subcommands, aliases, requirements, shortDescription,
        fullDescription,
        hasOptional, cooldown, delay);
  }

  @Override
  public boolean equals(final Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || !super.equals(obj) || getClass() != obj.getClass()) {
      return false;
    }
    final AbstractCommand<?, ?, ?> other = (AbstractCommand<?, ?, ?>) obj;
    return hasOptional == other.hasOptional
        && Objects.equals(arguments, other.arguments)
        && Objects.equals(subcommands, other.subcommands)
        && Objects.equals(aliases, other.aliases)
        && Objects.equals(requirements, other.requirements)
        && Objects.equals(shortDescription, other.shortDescription)
        && Objects.equals(fullDescription, other.fullDescription)
        && Objects.equals(cooldown, other.cooldown)
        && Objects.equals(delay, other.delay);
  }
}
