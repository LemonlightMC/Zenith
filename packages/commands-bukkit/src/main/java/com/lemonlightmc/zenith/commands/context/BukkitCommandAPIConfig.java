package com.lemonlightmc.zenith.commands.context;

import org.bukkit.command.CommandSender;

public class BukkitCommandAPIConfig<S extends CommandSender>
        extends CommandAPIConfig<BukkitCommandAPIConfig<S>, S, BukkitCommandContext<S>> {

    private long cost = 0;

    @SuppressWarnings("unchecked")
    public BukkitCommandAPIConfig(Class<S> sourceClass,
            CommandContextFactory<S, BukkitCommandContext<S>> contextFactory) {
        super(sourceClass != null ? sourceClass
                : (Class<S>) CommandSender.class,
                contextFactory != null ? contextFactory : BukkitCommandContext::create);
    }

    @Override
    public BukkitCommandAPIConfig<S> self() {
        return this;
    }

    public long cost() {
        return cost;
    }

    public BukkitCommandAPIConfig<S> cost(long cost) {
        this.cost = cost;
        return self();
    }

}
