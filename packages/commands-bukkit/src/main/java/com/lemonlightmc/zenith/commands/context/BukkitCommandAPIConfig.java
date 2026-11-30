package com.lemonlightmc.zenith.commands.context;

import org.bukkit.command.CommandSender;

public class BukkitCommandAPIConfig
        extends CommandAPIConfig<BukkitCommandAPIConfig, CommandSender, BukkitCommandContext> {

    private long cost = 0;

    public BukkitCommandAPIConfig(Class<CommandSender> sourceClass,
            CommandContextFactory<CommandSender, BukkitCommandContext> contextFactory) {
        super(sourceClass != null ? sourceClass : CommandSender.class,
                contextFactory != null ? contextFactory : BukkitCommandContext::create);
    }

    @Override
    public BukkitCommandAPIConfig self() {
        return this;
    }

    public long cost() {
        return cost;
    }

    public BukkitCommandAPIConfig cost(long cost) {
        this.cost = cost;
        return self();
    }

}
