package com.lemonlightmc.zenith.commands.context;

import java.util.function.Function;

/**
 * Maps platform command sources to and from API source types.
 *
 * @param <P> the platform source type
 * @param <S> the mapped source type
 */
public interface CommandSourceMapper<P, S extends P> {

    @SuppressWarnings("unchecked")
    static <P> CommandSourceMapper<P, P> identity() {
        return (CommandSourceMapper<P, P>) IdentityHolder.INSTANCE;
    }

    static <P, S extends P> CommandSourceMapper<P, S> of(
            final Function<P, S> wrap,
            final Function<S, P> unwrap) {
        return new CommandSourceMapper<>() {
            @Override
            public S wrap(final P platformSource) {
                return wrap.apply(platformSource);
            }

            @Override
            public P unwrap(final S source) {
                return unwrap.apply(source);
            }
        };
    }

    static <P, S extends P> CommandSourceMapper<P, S> wrapping(
            final Function<P, S> wrap) {
        return wrap::apply;
    }

    S wrap(P platformSource);

    default P unwrap(final S source) {
        return source;
    }

    @SuppressWarnings("rawtypes")
    final class IdentityHolder {

        static final CommandSourceMapper INSTANCE = new CommandSourceMapper<>() {
            @Override
            public Object wrap(final Object platformSource) {
                return platformSource;
            }
        };

        private IdentityHolder() {
        }
    }
}