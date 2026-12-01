package com.lemonlightmc.zenith.commands;

import java.math.BigDecimal;

import org.bukkit.entity.Player;

import com.lemonlightmc.zenith.integrations.vault.SimpleVault;

import net.milkbowl.vault2.economy.EconomyResponse;

/**
 * Utility for accessing the Vault economy integration used by commands.
 */
public final class BukkitEconomy {

  private static volatile SimpleVault vault;
  private static volatile boolean vaultAttempted;

  private BukkitEconomy() {
  }

  private static SimpleVault getVault() {
    final SimpleVault current = vault;
    if (current != null) {
      return current;
    }
    return discoverVault();
  }

  private static synchronized SimpleVault discoverVault() {
    if (vault != null || vaultAttempted) {
      return vault;
    }
    vaultAttempted = true;
    try {
      if (SimpleVault.hasVault()) {
        final SimpleVault created = SimpleVault.create();
        if (created.getEconomy() != null) {
          vault = created;
        }
      }
    } catch (final Throwable ignored) {
      // Vault/Integrations not available
    }
    return vault;
  }

  /**
   * Checks whether a Vault economy provider is available.
   *
   * @return {@code true} if an economy provider is available
   */
  public static boolean isEconomyAvailable() {
    final SimpleVault v = getVault();
    return v != null && v.getEconomy() != null;
  }

  /**
   * Checks whether a player has at least the given amount.
   *
   * @param player the player to check
   * @param amount the required amount
   * @return {@code true} if the player has sufficient funds
   */
  public static boolean hasFunds(final Player player, final double amount) {
    final SimpleVault v = getVault();
    if (v == null || player == null || v.getEconomy() == null) {
      return false;
    }
    try {
      return v.checkMoney(player, amount);
    } catch (final Throwable ignored) {
      return false;
    }
  }

  /**
   * Gets a player's economy balance.
   *
   * @param player the player to query
   * @return the player's balance, or {@code 0.0D} if unavailable
   */
  public static double getBalance(final Player player) {
    final SimpleVault v = getVault();
    if (v == null || player == null || v.getEconomy() == null) {
      return 0.0D;
    }
    try {
      final BigDecimal money = v.getMoney(player);
      return money != null ? money.doubleValue() : 0.0D;
    } catch (final Throwable ignored) {
      return 0.0D;
    }
  }

  /**
   * Withdraws the given amount from a player.
   *
   * @param player the player to withdraw from
   * @param amount the amount to withdraw
   * @return {@code true} if the withdrawal succeeded
   */
  public static boolean withdraw(final Player player, final double amount) {
    final SimpleVault v = getVault();
    if (v == null || player == null || v.getEconomy() == null) {
      return false;
    }
    try {
      if (!v.checkMoney(player, amount)) {
        return false;
      }
      final EconomyResponse response = v.removeMoney(player, amount);
      return response != null && response.transactionSuccess();
    } catch (final Throwable ignored) {
      return false;
    }
  }
}
