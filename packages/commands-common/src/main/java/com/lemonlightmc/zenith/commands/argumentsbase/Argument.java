package com.lemonlightmc.zenith.commands.argumentsbase;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

import com.lemonlightmc.zenith.additive.StringUtils;
import com.lemonlightmc.zenith.commands.exceptions.CommandSyntaxException;
import com.lemonlightmc.zenith.commands.executors.CommandContext;
import com.lemonlightmc.zenith.commands.suggestions.Suggestions;
import com.lemonlightmc.zenith.actions.bukkit.Conditions;
import com.lemonlightmc.zenith.actions.common.ActionContext;
import com.lemonlightmc.zenith.actions.common.Condition;
import com.lemonlightmc.zenith.actions.common.Condition.ConditionSet;

/**
 * Base class for command arguments that parse values from command input.
 *
 * @param <Type> the parsed value type
 * @param <ArgType> the concrete argument type for fluent chaining
 * @param <S> the platform sender/source type
 * @param <CTX> the command context type
 */
public abstract class Argument<Type, ArgType extends Argument<Type, ArgType, S, CTX>, S, CTX extends CommandContext<S, CTX>> {
  protected String name;
  protected ArgumentType rawType;
  protected Class<Type> primitiveType;
  protected boolean isOptional = false;
  protected boolean isListed = true;
  protected ConditionSet requirements;
  protected List<Suggestions<S, CTX>> suggestions = new ArrayList<>(4);
  protected List<ArgumentValidator<Type, S, CTX>> validators = new ArrayList<>(0);

  protected Argument(final String name, final Class<Type> primitiveType, final ArgumentType rawType) {
    if (name == null || name.length() == 0) {
      throw new IllegalArgumentException("Invalid Argument Name");
    }
    if (primitiveType == null || !(primitiveType instanceof Class<Type>)) {
      throw new IllegalArgumentException("Invalid Primitive Type");
    }
    if (rawType == null || !(rawType instanceof ArgumentType)) {
      throw new IllegalArgumentException("Invalid Argument Type");
    }
    this.name = name;
    this.rawType = rawType;
    this.primitiveType = primitiveType;
  }

  public abstract ArgType self();

  public CommandSyntaxException createError(final StringReader reader, final String value) {
    return new CommandSyntaxException(reader,
        "Invalid Value '" + value + "' for " + rawType.name() + " Argument '" + name + "'");
  }

  public abstract Type parseArgument(CTX source, StringReader reader, String key)
      throws CommandSyntaxException;

  public String name() {
    return name;
  }

  public ArgumentType type() {
    return rawType;
  }

  public Class<Type> primitiveType() {
    return primitiveType;
  }

  public ArgumentType argumentType() {
    return rawType;
  }

  // Listed
  public boolean isListed() {
    return this.isListed;
  }

  public ArgType setListed(final boolean listed) {
    this.isListed = listed;
    return self();
  }

  // Optional
  public boolean isOptional() {
    return isOptional;
  }

  public ArgType setOptional(final boolean optional) {
    this.isOptional = optional;
    return self();
  }

  // Suggestions

  public ArgType withSuggestions(final Suggestions<S, CTX> func) {
    this.suggestions.add(func);
    return self();
  }

  public ArgType withSuggestions(final String... suggestions) {
    this.suggestions.add(Suggestions.from(suggestions));
    return self();
  }

  public ArgType withSuggestions(final Collection<String> suggestions) {
    this.suggestions.add(Suggestions.from(suggestions));
    return self();
  }

  public List<Suggestions<S, CTX>> suggestions() {
    return this.suggestions;
  }

  // ============ Validators ============
  public ArgType withValidator(final ArgumentValidator<Type, S, CTX> validator) {
    if (validator != null) {
      this.validators.add(validator);
    }
    return self();
  }

  public ArgType withValidator(final Predicate<Type> predicate, final String errorMessage) {
    if (predicate == null) {
      return self();
    }
    final String message = errorMessage == null ? "Invalid value for argument '" + name + "'" : errorMessage;
    return withValidator((context, reader, value) -> {
      if (!predicate.test(value)) {
        throw new CommandSyntaxException(reader, message);
      }
    });
  }

  public ArgType withValidator(final Predicate<Type> predicate) {
    return withValidator(predicate, null);
  }

  public List<ArgumentValidator<Type, S, CTX>> validators() {
    return Collections.unmodifiableList(validators);
  }

  public void validate(final CTX context, final StringReader reader, final Type value)
      throws CommandSyntaxException {
    for (final ArgumentValidator<Type, S, CTX> validator : validators) {
      validator.validate(context, reader, value);
    }
  }

  // ============ Requirements ============
  public ArgType withRequirements(final Condition condition) {
    requirements().add(condition);
    return self();
  }

  @SafeVarargs
  public final ArgType withRequirements(final Condition... conditions) {
    requirements().addAll(conditions);
    return self();
  }

  public ArgType withRequirements(final Collection<Condition> conditions) {
    requirements().addAll(conditions);
    return self();
  }

  public ArgType withRequirements(final Predicate<ActionContext> predicate) {
    requirements().add(Condition.of(predicate));
    return self();
  }

  public ArgType withPermissions(String permission) {
    permission = StringUtils.prepare(permission);
    if (permission == null) {
      return self();
    }
    requirements().add(Conditions.PermissionConditions.allowed(permission));
    return self();
  }

  public ArgType withPermissions(final String... permissions) {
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

  public ArgType withPermissions(final Collection<String> permissions) {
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

  public ArgType setRequirements(final List<Condition> requirements) {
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

  public ArgType clearRequirements() {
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
    return requirements.test(source.toActionContext());
  }

  // Help
  public String helpString() {
    if (!isListed) {
      return name;
    }
    return isOptional ? "[" + name + "]" : "<" + name + ">";
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, rawType, primitiveType, isOptional, isListed, requirements, suggestions, validators);
  }

  @Override
  public boolean equals(final Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    final Argument<?, ?, ?, ?> other = (Argument<?, ?, ?, ?>) obj;
    return isOptional == other.isOptional
        && isListed == other.isListed
        && rawType == other.rawType
        && Objects.equals(name, other.name)
        && Objects.equals(primitiveType, other.primitiveType)
        && Objects.equals(requirements, other.requirements)
        && Objects.equals(suggestions, other.suggestions)
        && Objects.equals(validators, other.validators);
  }

  @Override
  public String toString() {
    return toStringWithMore(null);
  }

  public String toStringWithMore(final String str) {
    return self().getClass().getName() + " [name=" + name + ", rawType=" + rawType + ", primitiveType="
        + primitiveType + ", isOptional="
        + isOptional + ", isListed=" + isListed + ", requirements=" + requirements
        + ", suggestions=" + suggestions + ", validators=" + validators
        + (str == null || str.isEmpty() ? "]" : ", " + str + "]");
  }
}
