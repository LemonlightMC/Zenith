package com.lemonlightmc.zenith.actions.bukkit;

import com.lemonlightmc.zenith.actions.common.Action;
import com.lemonlightmc.zenith.actions.common.ActionContext;
import com.lemonlightmc.zenith.actions.common.Condition;

import java.math.BigDecimal;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

import com.lemonlightmc.zenith.ZenithProvider;
import com.lemonlightmc.zenith.integrations.LuckPerms;

import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import net.milkbowl.vault2.economy.Economy;

/**
 * Integration-related action implementations (currency, permissions).
 */
public class Actions3 {

  /**
   * Action that deposits currency into a player's Vault economy balance.
   */
  public static class AddCurrencyAction extends Action {

    /** Amount of currency to add. */
    private final double amount;

    /**
     * Creates an add-currency action.
     *
     * @param amount the amount to deposit
     */
    public AddCurrencyAction(final double amount) {
      this(amount, null);
    }

    /**
     * Creates an add-currency action with conditions.
     *
     * @param amount the amount to deposit
     * @param conditions execution conditions
     */
    public AddCurrencyAction(final double amount, final Condition conditions) {
      super(conditions);
      this.amount = amount;
    }

    /**
     * Creates an add-currency action with conditions and sync mode.
     *
     * @param amount the amount to deposit
     * @param conditions execution conditions
     * @param useSync whether to execute synchronously
     */
    public AddCurrencyAction(final double amount, final Condition conditions, final boolean useSync) {
      super(conditions, useSync);
      this.amount = amount;
    }

    /**
     * Returns the amount to add.
     *
     * @return the amount
     */
    public double getAmount() {
      return amount;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean run(final ActionContext context) {
      final Player player = context.player();
      if (player == null) {
        return false;
      }
      final RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
      if (rsp == null || rsp.getProvider() == null) {
        return true;
      }
      rsp.getProvider().deposit(ZenithProvider.instance().getName(), player.getUniqueId(), BigDecimal.valueOf(amount));
      return true;
    }
  }

  /**
   * Action that withdraws currency from a player's Vault economy balance.
   */
  public static class RemoveCurrencyAction extends Action {

    /** Amount of currency to remove. */
    private final double amount;

    /**
     * Creates a remove-currency action.
     *
     * @param amount the amount to withdraw
     */
    public RemoveCurrencyAction(final double amount) {
      this(amount, null);
    }

    /**
     * Creates a remove-currency action with conditions.
     *
     * @param amount the amount to withdraw
     * @param conditions execution conditions
     */
    public RemoveCurrencyAction(final double amount, final Condition conditions) {
      super(conditions);
      this.amount = amount;
    }

    /**
     * Creates a remove-currency action with conditions and sync mode.
     *
     * @param amount the amount to withdraw
     * @param conditions execution conditions
     * @param useSync whether to execute synchronously
     */
    public RemoveCurrencyAction(final double amount, final Condition conditions, final boolean useSync) {
      super(conditions, useSync);
      this.amount = amount;
    }

    /**
     * Returns the amount to remove.
     *
     * @return the amount
     */
    public double getAmount() {
      return amount;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean run(final ActionContext context) {
      final Player player = context.player();
      if (player == null) {
        return false;
      }
      final RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
      if (rsp == null || rsp.getProvider() == null) {
        return true;
      }
      rsp.getProvider().withdraw(ZenithProvider.instance().getName(), player.getUniqueId(), BigDecimal.valueOf(amount));
      return true;
    }
  }

  /**
   * Action that grants, revokes, or sets a permission for a player (LuckPerms if available, otherwise Bukkit attachments).
   */
  public static class PermissionAction extends Action {

    /** Permission mode. */
    public enum Mode {
      /** Grants the permission. */
      GRANT,
      /** Revokes the permission. */
      REVOKE,
      /** Sets the permission to an explicit value. */
      SET
    }

    /** Permission node. */
    private final String permission;
    /** Action mode. */
    private final Mode mode;
    /** Value used when mode is {@link Mode#SET}. */
    private final boolean value;

    /**
     * Creates a permission action (defaults to GRANT).
     *
     * @param permission the permission node
     * @param mode the operation mode
     */
    public PermissionAction(final String permission, final Mode mode) {
      this(permission, mode, true, null);
    }

    /**
     * Creates a permission action with an explicit value.
     *
     * @param permission the permission node
     * @param mode the operation mode
     * @param value the value for SET mode
     */
    public PermissionAction(final String permission, final Mode mode, final boolean value) {
      this(permission, mode, value, null);
    }

    /**
     * Creates a permission action with conditions.
     *
     * @param permission the permission node
     * @param mode the operation mode
     * @param value the value for SET mode
     * @param conditions execution conditions
     */
    public PermissionAction(final String permission, final Mode mode, final boolean value,
        final Condition conditions) {
      super(conditions);
      this.permission = permission;
      this.mode = mode == null ? Mode.GRANT : mode;
      this.value = value;
    }

    /**
     * Creates a permission action with conditions and sync mode.
     *
     * @param permission the permission node
     * @param mode the operation mode
     * @param value the value for SET mode
     * @param conditions execution conditions
     * @param useSync whether to execute synchronously
     */
    public PermissionAction(final String permission, final Mode mode, final boolean value,
        final Condition conditions, final boolean useSync) {
      super(conditions, useSync);
      this.permission = permission;
      this.mode = mode == null ? Mode.GRANT : mode;
      this.value = value;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected boolean run(final ActionContext context) {
      if (permission == null || permission.isEmpty()) {
        return true;
      }
      final Player player = context.player();
      if (player == null) {
        return false;
      }
      if (LuckPerms.isEnabled()) {
        final net.luckperms.api.LuckPerms luckPerms = LuckPerms.getOrNull();
        if (luckPerms != null) {
          applyLuckPerms(luckPerms, player);
          return true;
        }
      }
      applyBukkit(player);
      return true;
    }

    private void applyLuckPerms(final net.luckperms.api.LuckPerms luckPerms, final Player player) {
      luckPerms.getUserManager().modifyUser(player.getUniqueId(), (final User user) -> {
        final Node baseNode = Node.builder(permission).build();
        user.data().remove(baseNode);
        if (mode == Mode.REVOKE) {
          user.data().add(Node.builder(permission).value(false).build());
        } else if (mode == Mode.SET) {
          user.data().add(Node.builder(permission).value(value).build());
        } else {
          user.data().add(Node.builder(permission).value(true).build());
        }
      });
    }

    private void applyBukkit(final Player player) {
      try {
        if (mode == Mode.REVOKE) {
          player.addAttachment(ZenithProvider.instance(), permission, false);
        } else if (mode == Mode.SET) {
          player.addAttachment(ZenithProvider.instance(), permission, value);
        } else {
          player.addAttachment(ZenithProvider.instance(), permission, true);
        }
      } catch (final Throwable ignored) {
      }
    }
  }
}
