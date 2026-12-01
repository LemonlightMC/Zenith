package com.lemonlightmc.zenith.commands.suggestions;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Supplier;

import com.lemonlightmc.zenith.commands.exceptions.CommandException;
import com.lemonlightmc.zenith.commands.executors.CommandContext;

@FunctionalInterface
public interface Suggestions<S, CTX extends CommandContext<S, CTX>> {

  abstract Collection<String> suggest(SuggestionInfo<S, CTX> info) throws CommandException;

  public static <T, CTX extends CommandContext<T, CTX>> Suggestions<T, CTX> empty() {
    return info -> List.of();
  }

  public static <T, CTX extends CommandContext<T, CTX>> Suggestions<T, CTX> from(final String... strings) {
    return info -> List.of(strings);
  }

  public static <T, CTX extends CommandContext<T, CTX>> Suggestions<T, CTX> from(final Collection<String> strings) {
    return info -> List.copyOf(strings);
  }

  public static <T, CTX extends CommandContext<T, CTX>> Suggestions<T, CTX> from(
      final Function<SuggestionInfo<T, CTX>, Collection<String>> suggestions) {
    return info -> List.copyOf(suggestions.apply(info));
  }

  public static <T, CTX extends CommandContext<T, CTX>> Suggestions<T, CTX> from(
      final Supplier<Collection<String>> suggestions) {
    return info -> List.copyOf(suggestions.get());
  }

  public static <T, CTX extends CommandContext<T, CTX>> Suggestions<T, CTX> from(
      final Suggestions<T, CTX> suggestions) {
    return suggestions;
  }

  public static <T, CTX extends CommandContext<T, CTX>> Suggestions<T, CTX> fromAsync(
      final CompletableFuture<Collection<String>> suggestions) {
    return (info) -> {
      try {
        return List.copyOf(suggestions.get());
      } catch (final Exception e) {
        return null;
      }
    };
  }

  public static <T, CTX extends CommandContext<T, CTX>> Suggestions<T, CTX> fromAsync(
      final Function<SuggestionInfo<T, CTX>, CompletableFuture<Collection<String>>> suggestions) {
    return (info) -> {
      try {
        return List.copyOf(suggestions.apply(info).get());
      } catch (final Exception e) {
        return null;
      }
    };
  }

  public static <T, CTX extends CommandContext<T, CTX>> Suggestions<T, CTX> fromProvider(
      final SuggestionProvider<T, CTX> provider) {
    return provider == null ? null : info -> provider.getSuggestions(info);
  }

  @SuppressWarnings("unchecked")
  public static <T, CTX extends CommandContext<T, CTX>> Suggestions<T, CTX> fromProvider(
      final SuggestionProvider<T, CTX>... providers) {
    if (providers == null || providers.length == 0) {
      return null;
    }
    return info -> {
      final List<String> list = new ArrayList<>();
      for (final SuggestionProvider<T, CTX> provider : providers) {
        list.addAll(provider.getSuggestions(info));
      }
      return list;
    };
  }

  public static <T, CTX extends CommandContext<T, CTX>> Suggestions<T, CTX> fromProvider(
      final Collection<SuggestionProvider<T, CTX>> providers) {
    if (providers == null || providers.isEmpty()) {
      return null;
    }
    return info -> {
      final List<String> list = new ArrayList<>();
      for (final SuggestionProvider<T, CTX> provider : providers) {
        list.addAll(provider.getSuggestions(info));
      }
      return list;
    };
  }

  @SuppressWarnings("unchecked")
  public static <T, CTX extends CommandContext<T, CTX>> Suggestions<T, CTX> fromProvider(final Class<?> provider) {
    if (provider == null) {
      return null;
    }
    return info -> {
      try {
        return (List<String>) provider.getMethod("getSuggestions", SuggestionInfo.class).invoke(null, info);
      } catch (final Exception e) {
        return null;
      }
    };
  }

  public static <T, CTX extends CommandContext<T, CTX>> Suggestions<T, CTX> fromProviderAsync(
      final CompletableFuture<SuggestionProvider<T, CTX>> future) {
    return (info) -> {
      try {
        final SuggestionProvider<T, CTX> provider = future.get();
        return provider == null ? null : provider.getSuggestions(info);
      } catch (final Exception e) {
        return List.of();
      }
    };
  }
}
