package com.lemonlightmc.zenith.integrations.vault;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

import com.lemonlightmc.zenith.ZenithProvider;

import net.milkbowl.vault2.economy.AccountPermission;
import net.milkbowl.vault2.economy.Economy;
import net.milkbowl.vault2.economy.EconomyResponse;
import net.milkbowl.vault2.economy.EconomyResponse.ResponseType;
import net.milkbowl.vault2.economy.MultiEconomyResponse;

/**
 * Wrapper around the VaultUnlocked (Vault2) {@link Economy} provider.
 *
 * <p>
 * Delegates to the registered provider and exposes convenience methods that
 * accept {@link Player}/{@link OfflinePlayer}/{@link UUID} and
 * {@code double}/{@link BigDecimal} amounts. All methods handle a missing Vault
 * provider safely.
 * </p>
 */
public class SimpleVault {

  public static boolean hasVault() {
    return Bukkit.getServer().getPluginManager().isPluginEnabled("Vault");
  }

  private static SimpleVault globalVault;

  public static SimpleVault global() {
    if (globalVault != null) {
      return globalVault;
    }
    globalVault = new SimpleVault();
    return globalVault;
  }

  public static SimpleVault create() {
    return new SimpleVault();
  }

  private Economy economy;
  private String pluginName;

  public SimpleVault() {
    this.pluginName = resolveName();
    setupEconomy();
  }

  public boolean setupEconomy() {
    if (!hasVault()) {
      this.economy = null;
      return false;
    }
    final RegisteredServiceProvider<Economy> rsp = Bukkit
        .getServer()
        .getServicesManager()
        .getRegistration(Economy.class);
    if (rsp == null || rsp.getProvider() == null) {
      this.economy = null;
      return false;
    }
    this.pluginName = resolveName();
    this.economy = rsp.getProvider();
    return this.economy != null;
  }

  private static String resolveName() {
    try {
      if (ZenithProvider.instance() != null) {
        return ZenithProvider.instance().getName();
      }
    } catch (final Throwable ignored) {
      // ZenithProvider may not be initialized in all contexts.
    }
    return "Zenith";
  }

  public Economy economy() {
    return economy;
  }

  public boolean hasEconomy() {
    return economy != null && economy.isEnabled();
  }

  private static BigDecimal bd(final double amount) {
    return BigDecimal.valueOf(amount);
  }

  private static EconomyResponse failure(final String message) {
    return new EconomyResponse(BigDecimal.ZERO, BigDecimal.ZERO, ResponseType.FAILURE, message);
  }

  private static EconomyResponse notImplemented(final String message) {
    return new EconomyResponse(BigDecimal.ZERO, BigDecimal.ZERO, ResponseType.NOT_IMPLEMENTED, message);
  }

  private static MultiEconomyResponse multiFailure(final String message) {
    return new MultiEconomyResponse(BigDecimal.ZERO, ResponseType.FAILURE, message);
  }

  private EconomyResponse noProvider() {
    return failure("No economy provider");
  }

  private MultiEconomyResponse noProviderMulti() {
    return multiFailure("No economy provider");
  }

  // ---------------------------------------------------------------------------
  // Provider / currency info
  // ---------------------------------------------------------------------------

  public boolean isEnabled() {
    return hasEconomy();
  }

  public String economyPluginName() {
    return hasEconomy() ? economy.getName() : "SimpleVault (unavailable)";
  }

  public boolean hasSharedAccountSupport() {
    return hasEconomy() && economy.hasSharedAccountSupport();
  }

  public boolean hasMultiCurrencySupport() {
    return hasEconomy() && economy.hasMultiCurrencySupport();
  }

  public int fractionalDigits() {
    return hasEconomy() ? economy.fractionalDigits(pluginName) : -1;
  }

  public int fractionalDigits(final String currency) {
    return hasEconomy() ? economy.fractionalDigits(pluginName, currency) : -1;
  }

  public String format(final BigDecimal amount) {
    return hasEconomy() ? economy.format(pluginName, amount) : amount.toPlainString();
  }

  public String format(final double amount) {
    return format(bd(amount));
  }

  public String format(final BigDecimal amount, final String currency) {
    return hasEconomy() ? economy.format(pluginName, amount, currency) : amount.toPlainString();
  }

  public String format(final double amount, final String currency) {
    return format(bd(amount), currency);
  }

  public boolean hasCurrency(final String currency) {
    return hasEconomy() && economy.hasCurrency(currency);
  }

  public String getDefaultCurrency() {
    return hasEconomy() ? economy.getDefaultCurrency(pluginName) : "";
  }

  public String defaultCurrencyNamePlural() {
    return hasEconomy() ? economy.defaultCurrencyNamePlural(pluginName) : "";
  }

  public String defaultCurrencyNameSingular() {
    return hasEconomy() ? economy.defaultCurrencyNameSingular(pluginName) : "";
  }

  public Collection<String> currencies() {
    return hasEconomy() ? economy.currencies() : Collections.emptyList();
  }

  // ---------------------------------------------------------------------------
  // Accounts
  // ---------------------------------------------------------------------------

  public boolean createAccount(final UUID accountID, final String name, final boolean player) {
    return hasEconomy() && economy.createAccount(accountID, name, player);
  }

  public boolean createAccount(final UUID accountID, final String name, final String worldName, final boolean player) {
    return hasEconomy() && economy.createAccount(accountID, name, worldName, player);
  }

  public boolean createAccount(final OfflinePlayer player) {
    final String name = player.getName() == null ? player.getUniqueId().toString() : player.getName();
    return createAccount(player.getUniqueId(), name, player instanceof Player);
  }

  public boolean createAccount(final OfflinePlayer player, final String worldName) {
    final String name = player.getName() == null ? player.getUniqueId().toString() : player.getName();
    return createAccount(player.getUniqueId(), name, worldName, player instanceof Player);
  }

  public Map<UUID, String> getUUIDNameMap() {
    return hasEconomy() ? economy.getUUIDNameMap() : Collections.emptyMap();
  }

  public Optional<String> getAccountName(final UUID accountID) {
    return hasEconomy() ? economy.getAccountName(accountID) : Optional.empty();
  }

  public boolean hasAccount(final UUID accountID) {
    return hasEconomy() && economy.hasAccount(accountID);
  }

  public boolean hasAccount(final OfflinePlayer player) {
    return hasAccount(player.getUniqueId());
  }

  public boolean hasAccount(final UUID accountID, final String worldName) {
    return hasEconomy() && economy.hasAccount(accountID, worldName);
  }

  public boolean hasAccount(final OfflinePlayer player, final String worldName) {
    return hasAccount(player.getUniqueId(), worldName);
  }

  public boolean renameAccount(final UUID accountID, final String name) {
    return hasEconomy() && economy.renameAccount(accountID, name);
  }

  public boolean deleteAccount(final UUID accountID) {
    return hasEconomy() && economy.deleteAccount(pluginName, accountID);
  }

  public boolean deleteAccount(final OfflinePlayer player) {
    return deleteAccount(player.getUniqueId());
  }

  public boolean accountSupportsCurrency(final UUID accountID, final String currency) {
    return hasEconomy() && economy.accountSupportsCurrency(pluginName, accountID, currency);
  }

  public boolean accountSupportsCurrency(final OfflinePlayer player, final String currency) {
    return accountSupportsCurrency(player.getUniqueId(), currency);
  }

  public boolean accountSupportsCurrency(final UUID accountID, final String currency, final String world) {
    return hasEconomy() && economy.accountSupportsCurrency(pluginName, accountID, currency, world);
  }

  public boolean accountSupportsCurrency(final OfflinePlayer player, final String currency, final String world) {
    return accountSupportsCurrency(player.getUniqueId(), currency, world);
  }

  // ---------------------------------------------------------------------------
  // Balance / checks
  // ---------------------------------------------------------------------------

  public BigDecimal balance(final UUID accountID) {
    return hasEconomy() ? economy.balance(pluginName, accountID) : BigDecimal.ZERO;
  }

  public BigDecimal balance(final OfflinePlayer player) {
    return balance(player.getUniqueId());
  }

  public BigDecimal balance(final UUID accountID, final String worldName) {
    return hasEconomy() ? economy.balance(pluginName, accountID, worldName) : BigDecimal.ZERO;
  }

  public BigDecimal balance(final OfflinePlayer player, final String worldName) {
    return balance(player.getUniqueId(), worldName);
  }

  public BigDecimal balance(final UUID accountID, final String worldName, final String currency) {
    return hasEconomy() ? economy.balance(pluginName, accountID, worldName, currency) : BigDecimal.ZERO;
  }

  public BigDecimal balance(final OfflinePlayer player, final String worldName, final String currency) {
    return balance(player.getUniqueId(), worldName, currency);
  }

  public boolean has(final UUID accountID, final BigDecimal amount) {
    return hasEconomy() && economy.has(pluginName, accountID, amount);
  }

  public boolean has(final OfflinePlayer player, final BigDecimal amount) {
    return has(player.getUniqueId(), amount);
  }

  public boolean has(final UUID accountID, final double amount) {
    return has(accountID, bd(amount));
  }

  public boolean has(final OfflinePlayer player, final double amount) {
    return has(player.getUniqueId(), amount);
  }

  public boolean has(final UUID accountID, final String worldName, final BigDecimal amount) {
    return hasEconomy() && economy.has(pluginName, accountID, worldName, amount);
  }

  public boolean has(final OfflinePlayer player, final String worldName, final BigDecimal amount) {
    return has(player.getUniqueId(), worldName, amount);
  }

  public boolean has(final UUID accountID, final String worldName, final double amount) {
    return has(accountID, worldName, bd(amount));
  }

  public boolean has(final OfflinePlayer player, final String worldName, final double amount) {
    return has(player.getUniqueId(), worldName, amount);
  }

  public boolean has(final UUID accountID, final String worldName, final String currency, final BigDecimal amount) {
    return hasEconomy() && economy.has(pluginName, accountID, worldName, currency, amount);
  }

  public boolean has(final OfflinePlayer player, final String worldName, final String currency,
      final BigDecimal amount) {
    return has(player.getUniqueId(), worldName, currency, amount);
  }

  public boolean has(final UUID accountID, final String worldName, final String currency, final double amount) {
    return has(accountID, worldName, currency, bd(amount));
  }

  public boolean has(final OfflinePlayer player, final String worldName, final String currency, final double amount) {
    return has(player.getUniqueId(), worldName, currency, amount);
  }

  // ---------------------------------------------------------------------------
  // Withdraw / deposit / set / transfer
  // ---------------------------------------------------------------------------

  public EconomyResponse withdraw(final UUID accountID, final BigDecimal amount) {
    return hasEconomy() ? economy.withdraw(pluginName, accountID, amount) : noProvider();
  }

  public EconomyResponse withdraw(final OfflinePlayer player, final BigDecimal amount) {
    return withdraw(player.getUniqueId(), amount);
  }

  public EconomyResponse withdraw(final UUID accountID, final double amount) {
    return withdraw(accountID, bd(amount));
  }

  public EconomyResponse withdraw(final OfflinePlayer player, final double amount) {
    return withdraw(player.getUniqueId(), amount);
  }

  public EconomyResponse withdraw(final UUID accountID, final String worldName, final BigDecimal amount) {
    return hasEconomy() ? economy.withdraw(pluginName, accountID, worldName, amount) : noProvider();
  }

  public EconomyResponse withdraw(final OfflinePlayer player, final String worldName, final BigDecimal amount) {
    return withdraw(player.getUniqueId(), worldName, amount);
  }

  public EconomyResponse withdraw(final UUID accountID, final String worldName, final double amount) {
    return withdraw(accountID, worldName, bd(amount));
  }

  public EconomyResponse withdraw(final OfflinePlayer player, final String worldName, final double amount) {
    return withdraw(player.getUniqueId(), worldName, amount);
  }

  public EconomyResponse withdraw(final UUID accountID, final String worldName, final String currency,
      final BigDecimal amount) {
    return hasEconomy() ? economy.withdraw(pluginName, accountID, worldName, currency, amount) : noProvider();
  }

  public EconomyResponse withdraw(final OfflinePlayer player, final String worldName, final String currency,
      final BigDecimal amount) {
    return withdraw(player.getUniqueId(), worldName, currency, amount);
  }

  public EconomyResponse withdraw(final UUID accountID, final String worldName, final String currency,
      final double amount) {
    return withdraw(accountID, worldName, currency, bd(amount));
  }

  public EconomyResponse withdraw(final OfflinePlayer player, final String worldName, final String currency,
      final double amount) {
    return withdraw(player.getUniqueId(), worldName, currency, amount);
  }

  public EconomyResponse deposit(final UUID accountID, final BigDecimal amount) {
    return hasEconomy() ? economy.deposit(pluginName, accountID, amount) : noProvider();
  }

  public EconomyResponse deposit(final OfflinePlayer player, final BigDecimal amount) {
    return deposit(player.getUniqueId(), amount);
  }

  public EconomyResponse deposit(final UUID accountID, final double amount) {
    return deposit(accountID, bd(amount));
  }

  public EconomyResponse deposit(final OfflinePlayer player, final double amount) {
    return deposit(player.getUniqueId(), amount);
  }

  public EconomyResponse deposit(final UUID accountID, final String worldName, final BigDecimal amount) {
    return hasEconomy() ? economy.deposit(pluginName, accountID, worldName, amount) : noProvider();
  }

  public EconomyResponse deposit(final OfflinePlayer player, final String worldName, final BigDecimal amount) {
    return deposit(player.getUniqueId(), worldName, amount);
  }

  public EconomyResponse deposit(final UUID accountID, final String worldName, final double amount) {
    return deposit(accountID, worldName, bd(amount));
  }

  public EconomyResponse deposit(final OfflinePlayer player, final String worldName, final double amount) {
    return deposit(player.getUniqueId(), worldName, amount);
  }

  public EconomyResponse deposit(final UUID accountID, final String worldName, final String currency,
      final BigDecimal amount) {
    return hasEconomy() ? economy.deposit(pluginName, accountID, worldName, currency, amount) : noProvider();
  }

  public EconomyResponse deposit(final OfflinePlayer player, final String worldName, final String currency,
      final BigDecimal amount) {
    return deposit(player.getUniqueId(), worldName, currency, amount);
  }

  public EconomyResponse deposit(final UUID accountID, final String worldName, final String currency,
      final double amount) {
    return deposit(accountID, worldName, currency, bd(amount));
  }

  public EconomyResponse deposit(final OfflinePlayer player, final String worldName, final String currency,
      final double amount) {
    return deposit(player.getUniqueId(), worldName, currency, amount);
  }

  public EconomyResponse set(final UUID accountID, final BigDecimal amount) {
    return hasEconomy() ? economy.set(pluginName, accountID, amount) : noProvider();
  }

  public EconomyResponse set(final OfflinePlayer player, final BigDecimal amount) {
    return set(player.getUniqueId(), amount);
  }

  public EconomyResponse set(final UUID accountID, final double amount) {
    return set(accountID, bd(amount));
  }

  public EconomyResponse set(final OfflinePlayer player, final double amount) {
    return set(player.getUniqueId(), amount);
  }

  public EconomyResponse set(final UUID accountID, final String worldName, final BigDecimal amount) {
    return hasEconomy() ? economy.set(pluginName, accountID, worldName, amount) : noProvider();
  }

  public EconomyResponse set(final OfflinePlayer player, final String worldName, final BigDecimal amount) {
    return set(player.getUniqueId(), worldName, amount);
  }

  public EconomyResponse set(final UUID accountID, final String worldName, final double amount) {
    return set(accountID, worldName, bd(amount));
  }

  public EconomyResponse set(final OfflinePlayer player, final String worldName, final double amount) {
    return set(player.getUniqueId(), worldName, amount);
  }

  public EconomyResponse set(final UUID accountID, final String worldName, final String currency,
      final BigDecimal amount) {
    return hasEconomy() ? economy.set(pluginName, accountID, worldName, currency, amount) : noProvider();
  }

  public EconomyResponse set(final OfflinePlayer player, final String worldName, final String currency,
      final BigDecimal amount) {
    return set(player.getUniqueId(), worldName, currency, amount);
  }

  public EconomyResponse set(final UUID accountID, final String worldName, final String currency, final double amount) {
    return set(accountID, worldName, currency, bd(amount));
  }

  public EconomyResponse set(final OfflinePlayer player, final String worldName, final String currency,
      final double amount) {
    return set(player.getUniqueId(), worldName, currency, amount);
  }

  public MultiEconomyResponse transfer(final UUID from, final UUID to, final BigDecimal amount) {
    return hasEconomy() ? economy.transfer(pluginName, from, to, amount) : noProviderMulti();
  }

  public MultiEconomyResponse transfer(final OfflinePlayer from, final OfflinePlayer to, final BigDecimal amount) {
    return transfer(from.getUniqueId(), to.getUniqueId(), amount);
  }

  public MultiEconomyResponse transfer(final UUID from, final UUID to, final double amount) {
    return transfer(from, to, bd(amount));
  }

  public MultiEconomyResponse transfer(final OfflinePlayer from, final OfflinePlayer to, final double amount) {
    return transfer(from.getUniqueId(), to.getUniqueId(), amount);
  }

  public MultiEconomyResponse transfer(final UUID from, final UUID to, final String worldName,
      final BigDecimal amount) {
    return hasEconomy() ? economy.transfer(pluginName, from, to, worldName, amount) : noProviderMulti();
  }

  public MultiEconomyResponse transfer(final OfflinePlayer from, final OfflinePlayer to, final String worldName,
      final BigDecimal amount) {
    return transfer(from.getUniqueId(), to.getUniqueId(), worldName, amount);
  }

  public MultiEconomyResponse transfer(final UUID from, final UUID to, final String worldName, final double amount) {
    return transfer(from, to, worldName, bd(amount));
  }

  public MultiEconomyResponse transfer(final UUID from, final UUID to, final String worldName, final String currency,
      final BigDecimal amount) {
    return hasEconomy() ? economy.transfer(pluginName, from, to, worldName, currency, amount) : noProviderMulti();
  }

  public MultiEconomyResponse transfer(final OfflinePlayer from, final OfflinePlayer to, final String worldName,
      final String currency, final BigDecimal amount) {
    return transfer(from.getUniqueId(), to.getUniqueId(), worldName, currency, amount);
  }

  public MultiEconomyResponse transfer(final UUID from, final UUID to, final String worldName, final String currency,
      final double amount) {
    return transfer(from, to, worldName, currency, bd(amount));
  }

  // ---------------------------------------------------------------------------
  // canWithdraw / canDeposit
  // ---------------------------------------------------------------------------

  public EconomyResponse canWithdraw(final UUID accountID, final BigDecimal amount) {
    return hasEconomy() ? economy.canWithdraw(pluginName, accountID, amount) : notImplemented("No economy provider");
  }

  public EconomyResponse canWithdraw(final OfflinePlayer player, final BigDecimal amount) {
    return canWithdraw(player.getUniqueId(), amount);
  }

  public EconomyResponse canWithdraw(final UUID accountID, final double amount) {
    return canWithdraw(accountID, bd(amount));
  }

  public EconomyResponse canWithdraw(final UUID accountID, final String worldName, final BigDecimal amount) {
    return hasEconomy() ? economy.canWithdraw(pluginName, accountID, worldName, amount)
        : notImplemented("No economy provider");
  }

  public EconomyResponse canWithdraw(final UUID accountID, final String worldName, final double amount) {
    return canWithdraw(accountID, worldName, bd(amount));
  }

  public EconomyResponse canWithdraw(final UUID accountID, final String worldName, final String currency,
      final BigDecimal amount) {
    return hasEconomy() ? economy.canWithdraw(pluginName, accountID, worldName, currency, amount)
        : notImplemented("No economy provider");
  }

  public EconomyResponse canWithdraw(final UUID accountID, final String worldName, final String currency,
      final double amount) {
    return canWithdraw(accountID, worldName, currency, bd(amount));
  }

  public EconomyResponse canDeposit(final UUID accountID, final BigDecimal amount) {
    return hasEconomy() ? economy.canDeposit(pluginName, accountID, amount) : notImplemented("No economy provider");
  }

  public EconomyResponse canDeposit(final OfflinePlayer player, final BigDecimal amount) {
    return canDeposit(player.getUniqueId(), amount);
  }

  public EconomyResponse canDeposit(final UUID accountID, final double amount) {
    return canDeposit(accountID, bd(amount));
  }

  public EconomyResponse canDeposit(final UUID accountID, final String worldName, final BigDecimal amount) {
    return hasEconomy() ? economy.canDeposit(pluginName, accountID, worldName, amount)
        : notImplemented("No economy provider");
  }

  public EconomyResponse canDeposit(final UUID accountID, final String worldName, final double amount) {
    return canDeposit(accountID, worldName, bd(amount));
  }

  public EconomyResponse canDeposit(final UUID accountID, final String worldName, final String currency,
      final BigDecimal amount) {
    return hasEconomy() ? economy.canDeposit(pluginName, accountID, worldName, currency, amount)
        : notImplemented("No economy provider");
  }

  public EconomyResponse canDeposit(final UUID accountID, final String worldName, final String currency,
      final double amount) {
    return canDeposit(accountID, worldName, currency, bd(amount));
  }

  // ---------------------------------------------------------------------------
  // Shared accounts
  // ---------------------------------------------------------------------------

  public boolean createSharedAccount(final UUID accountID, final String name, final UUID owner) {
    return hasEconomy() && economy.createSharedAccount(pluginName, accountID, name, owner);
  }

  public List<UUID> accountsWithOwnerOf(final UUID accountID) {
    return hasEconomy() ? economy.accountsWithOwnerOf(pluginName, accountID) : Collections.emptyList();
  }

  public List<UUID> accountsWithMembershipTo(final UUID accountID) {
    return hasEconomy() ? economy.accountsWithMembershipTo(pluginName, accountID) : Collections.emptyList();
  }

  @SuppressWarnings("deprecation")
  public List<String> accountsAccessTo(final UUID accountID, final AccountPermission... permissions) {
    return hasEconomy() ? economy.accountsAccessTo(pluginName, accountID, permissions) : Collections.emptyList();
  }

  public List<UUID> accountsWithAccessTo(final UUID accountID, final AccountPermission... permissions) {
    return hasEconomy() ? economy.accountsWithAccessTo(pluginName, accountID, permissions) : Collections.emptyList();
  }

  public boolean isAccountOwner(final UUID accountID, final UUID uuid) {
    return hasEconomy() && economy.isAccountOwner(pluginName, accountID, uuid);
  }

  public boolean setOwner(final UUID accountID, final UUID uuid) {
    return hasEconomy() && economy.setOwner(pluginName, accountID, uuid);
  }

  public boolean isAccountMember(final UUID accountID, final UUID uuid) {
    return hasEconomy() && economy.isAccountMember(pluginName, accountID, uuid);
  }

  public boolean addAccountMember(final UUID accountID, final UUID uuid) {
    return hasEconomy() && economy.addAccountMember(pluginName, accountID, uuid);
  }

  public boolean addAccountMember(final UUID accountID, final UUID uuid,
      final AccountPermission... initialPermissions) {
    return hasEconomy() && economy.addAccountMember(pluginName, accountID, uuid, initialPermissions);
  }

  public boolean removeAccountMember(final UUID accountID, final UUID uuid) {
    return hasEconomy() && economy.removeAccountMember(pluginName, accountID, uuid);
  }

  public boolean hasAccountPermission(final UUID accountID, final UUID uuid, final AccountPermission permission) {
    return hasEconomy() && economy.hasAccountPermission(pluginName, accountID, uuid, permission);
  }

  public boolean updateAccountPermission(final UUID accountID, final UUID uuid, final AccountPermission permission,
      final boolean value) {
    return hasEconomy() && economy.updateAccountPermission(pluginName, accountID, uuid, permission, value);
  }
}