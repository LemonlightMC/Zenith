package com.lemonlightmc.zenith.additive.version;

import com.lemonlightmc.zenith.additive.interfaces.Cloneable;

/**
 * Represents a comparable software version with common version component accessors.
 */
public abstract class Version implements Cloneable<Version>, Comparable<Version> {

  /** The canonical first semantic version ({@code 1.0.0.0}). */
  public static final SemverVersion FIRST_VERSION = new SemverVersion(1, 0, 0, 0, null, null);
  /** The minimum representable semantic version ({@code 0.0.0.0}). */
  public static final SemverVersion MIN_VALUE = new SemverVersion(0, 0, 0, 0, null, null);
  /** The maximum representable semantic version using {@link Integer#MAX_VALUE} for all components. */
  public static final SemverVersion MAX_VALUE = new SemverVersion(Integer.MAX_VALUE, Integer.MAX_VALUE,
      Integer.MAX_VALUE, Integer.MAX_VALUE, null, null);

  /**
   * Attempts to parse a semantic version string.
   *
   * @param raw the raw version string to parse
   * @return the parsed {@link SemverVersion}, or {@code null} if parsing fails
   */
  public static SemverVersion trySemver(final String raw) {
    try {
      return new SemverVersion(raw);
    } catch (Exception e) {
      return null;
    }
  }

  /**
   * Parses a semantic version string.
   *
   * @param raw the raw version string to parse
   * @return the parsed {@link SemverVersion}
   * @throws IllegalArgumentException if the version string cannot be parsed
   */
  public static SemverVersion semver(final String raw) {
    return new SemverVersion(raw);
  }

  /**
   * Creates a copy of an existing semantic version.
   *
   * @param version the semantic version to copy
   * @return a new {@link SemverVersion} with the same components
   */
  public static SemverVersion semver(final SemverVersion version) {
    return new SemverVersion(version);
  }

  /**
   * Creates a semantic version from explicit components.
   *
   * @param major the major version component
   * @param minor the minor version component
   * @param patch the patch version component
   * @param build the build version component
   * @param prefix the optional version prefix
   * @param qualifier the optional version qualifier
   * @return a new {@link SemverVersion}
   */
  public static SemverVersion semver(final int major,
      final int minor,
      final int patch,
      final int build,
      final String prefix,
      final String qualifier) {
    return new SemverVersion(major, minor, patch, build, prefix, qualifier);
  }

  /**
   * Creates a semantic version from numeric components.
   *
   * @param major the major version component
   * @param minor the minor version component
   * @param patch the patch version component
   * @param build the build version component
   * @return a new {@link SemverVersion}
   */
  public static SemverVersion semver(final int major,
      final int minor,
      final int patch,
      final int build) {
    return new SemverVersion(major, minor, patch, build, null, null);
  }

  /**
   * Creates a semantic version from major, minor, and patch components.
   *
   * @param major the major version component
   * @param minor the minor version component
   * @param patch the patch version component
   * @return a new {@link SemverVersion}
   */
  public static SemverVersion semver(final int major,
      final int minor,
      final int patch) {
    return new SemverVersion(major, minor, patch, 0, null, null);
  }

  /**
   * Creates a semantic version from major and minor components.
   *
   * @param major the major version component
   * @param minor the minor version component
   * @return a new {@link SemverVersion}
   */
  public static SemverVersion semver(final int major,
      final int minor) {
    return new SemverVersion(major, minor, 0, 0, null, null);
  }

  /**
   * Parses a complex version string.
   *
   * @param raw the raw version string to parse
   * @return the parsed {@link ComplexVersion}
   * @throws IllegalArgumentException if the version string cannot be parsed
   */
  public static ComplexVersion complex(final String raw) {
    return new ComplexVersion(raw);
  }

  /**
   * Creates a copy of an existing complex version.
   *
   * @param version the complex version to copy
   * @return a new {@link ComplexVersion} with the same data
   */
  public static ComplexVersion complex(final ComplexVersion version) {
    return new ComplexVersion(version);
  }

  /**
   * Creates a complex version from a raw string and explicit numeric components.
   *
   * @param raw the original version string
   * @param components the numeric version components
   * @return a new {@link ComplexVersion}
   */
  public static ComplexVersion complex(final String raw, final int[] components) {
    return new ComplexVersion(raw, components);
  }

  /**
   * Creates a complex version from major, minor, and patch components.
   *
   * @param major the major version component
   * @param minor the minor version component
   * @param patch the patch version component
   * @return a new {@link ComplexVersion}
   */
  public static ComplexVersion complex(final int major,
      final int minor,
      final int patch) {
    return new ComplexVersion(major, minor, patch);
  }

  /**
   * Creates a complex version from major and minor components.
   *
   * @param major the major version component
   * @param minor the minor version component
   * @return a new {@link ComplexVersion}
   */
  public static ComplexVersion complex(final int major, final int minor) {
    return new ComplexVersion(major, minor, 0);
  }

  /**
   * Compares two versions with null handling.
   *
   * @param v1 the first version, or {@code null}
   * @param v2 the second version, or {@code null}
   * @return a negative value if {@code v1} is older, zero if equal or both null, or a positive value if {@code v1} is newer
   */
  public static int compare(final Version v1, final Version v2) {
    if (v1 == null && v2 == null) {
      return 0;
    } else if (v1 == null) {
      return -1;
    } else if (v2 == null) {
      return 1;
    }
    return v1.compareTo(v2);
  }

  /** Cached string representation used by {@link #toString()}. */
  private String str;

  /**
   * Returns the major version component.
   *
   * @return the major version component
   */
  public abstract int major();

  /**
   * Returns the minor version component.
   *
   * @return the minor version component
   */
  public abstract int minor();

  /**
   * Returns the patch version component.
   *
   * @return the patch version component
   */
  public abstract int patch();

  /**
   * Returns the build version component.
   *
   * @return the build version component
   */
  public abstract int build();

  /**
   * Returns the numeric version components in order.
   *
   * @return the numeric version components
   */
  public abstract int[] components();

  /**
   * Checks whether this version compares as equal to another version.
   *
   * @param version the version to compare against
   * @return {@code true} if {@link #compareTo(Version)} returns {@code 0}
   */
  boolean isSame(final Version version) {
    return compareTo(version) == 0;
  }

  /**
   * Checks whether this version is newer than another version.
   *
   * @param other the version to compare against
   * @return {@code true} if this version compares greater than {@code other}
   */
  public boolean isNewerThan(final Version other) {
    return compareTo(other) == 1;
  }

  /**
   * Checks whether this version is older than another version.
   *
   * @param other the version to compare against
   * @return {@code true} if this version compares less than {@code other}
   */
  public boolean isOlderThan(final Version other) {
    return compareTo(other) == -1;
  }

  /**
   * Checks whether this version is at least as new as another version.
   *
   * @param other the version to compare against
   * @return {@code true} if this version is equal to or newer than {@code other}
   */
  public boolean isAtLeast(final Version other) {
    return compareTo(other) == 1 || compareTo(other) == 0;
  }

  /**
   * Checks whether this version is strictly between two bounds.
   *
   * <p>A {@code null} bound is treated as unconstrained for that side.
   *
   * @param minVersion the exclusive lower bound, or {@code null} for no lower bound
   * @param maxVersion the exclusive upper bound, or {@code null} for no upper bound
   * @return {@code true} if this version is newer than {@code minVersion} and older than {@code maxVersion}
   */
  public boolean isBetween(final Version minVersion, final Version maxVersion) {
    return (minVersion == null || isNewerThan(minVersion)) && (maxVersion == null || isOlderThan(maxVersion));
  }

  /**
   * Checks whether this version is outside two bounds.
   *
   * <p>A {@code null} bound is treated as unconstrained, which makes this method return {@code true}
   * for that side.
   *
   * @param minVersion the lower bound, or {@code null}
   * @param maxVersion the upper bound, or {@code null}
   * @return {@code true} if this version is older than {@code minVersion}, newer than {@code maxVersion}, or a bound is {@code null}
   */
  public boolean isOutside(final Version minVersion, final Version maxVersion) {
    return minVersion == null || isOlderThan(minVersion) || maxVersion == null || isNewerThan(maxVersion);
  }

  /**
   * Checks whether this version has the same major component as another version.
   *
   * @param version the version to compare against
   * @return {@code true} if both major components are equal
   */
  public boolean isSameMajor(final Version version) {
    return major() == version.major();
  }

  /**
   * Checks whether this version has the same minor component as another version.
   *
   * @param version the version to compare against
   * @return {@code true} if both minor components are equal
   */
  public boolean isSameMinor(final Version version) {
    return minor() == version.minor();

  }

  /**
   * Checks whether this version has the same patch component as another version.
   *
   * @param version the version to compare against
   * @return {@code true} if both patch components are equal
   */
  public boolean isSamePatch(final Version version) {
    return patch() == version.patch();
  }

  /**
   * Checks whether this version has the same build component as another version.
   *
   * @param version the version to compare against
   * @return {@code true} if both build components are equal
   */
  public boolean isSameBuild(final Version version) {
    return build() == version.build();

  }

  /**
   * Checks whether this version differs from another version.
   *
   * @param version the version to compare against
   * @return {@code true} if {@link #compareTo(Version)} does not return {@code 0}
   */
  public boolean isDifferent(final Version version) {
    return compareTo(version) != 0;
  }

  /**
   * Compares this version with another version for ordering.
   *
   * @param v the version to compare against
   * @return a negative integer, zero, or a positive integer as this version is older than, equal to, or newer than {@code v}
   */
  public abstract int compareTo(Version v);

  /**
   * Creates a copy of this version.
   *
   * @return a cloned version instance
   */
  public abstract Version clone();

  /**
   * Returns a hash code for this version.
   *
   * @return the hash code
   */
  public abstract int hashCode();

  /**
   * Checks whether this version is equal to another object.
   *
   * @param obj the object to compare with
   * @return {@code true} if the objects represent the same version
   */
  public abstract boolean equals(Object obj);

  /**
   * Formats this version using its numeric components.
   *
   * @return the formatted version string
   */
  public String formatted() {
    return formatted(null, true);
  }

  /**
   * Formats this version using its numeric components and an optional prefix.
   *
   * @param prefix the prefix to prepend, or {@code null} for no prefix
   * @return the formatted version string
   */
  public String formatted(final String prefix) {
    return formatted(prefix, true);
  }

  /**
   * Formats this version using its numeric components.
   *
   * @param includeEmpty whether trailing zero components should be included
   * @return the formatted version string
   */
  public String formatted(final boolean includeEmpty) {
    return formatted(null, includeEmpty);
  }

  /**
   * Formats this version using its numeric components.
   *
   * <p>Components after the major component are appended in order. When {@code includeEmpty} is
   * {@code false}, formatting stops at the first zero component encountered after the major component.
   *
   * @param prefix the prefix to prepend, or {@code null} for no prefix
   * @param includeEmpty whether trailing zero components should be included
   * @return the formatted version string
   */
  public String formatted(final String prefix, final boolean includeEmpty) {
    final StringBuilder builder = new StringBuilder(prefix == null ? "" : prefix);
    builder.append(major());
    final int[] components = components();
    for (int i = 1; i < components.length; i++) {
      if (components[i] == 0 && !includeEmpty) {
        break;
      }
      builder.append(".");
      builder.append(components[i]);
    }
    return builder.toString();
  }

  /**
   * Returns a cached string representation of this version.
   *
   * <p>The default format starts with {@code v} followed by dot-separated numeric components.
   *
   * @return the string representation of this version
   */
  @Override
  public String toString() {
    if (str == null) {
      final StringBuilder builder = new StringBuilder("v");
      builder.append(major());
      final int[] components = components();
      for (int i = 1; i < components.length; i++) {
        builder.append(".");
        builder.append(components[i]);
      }
      str = builder.toString();
    }
    return str;
  }

}
