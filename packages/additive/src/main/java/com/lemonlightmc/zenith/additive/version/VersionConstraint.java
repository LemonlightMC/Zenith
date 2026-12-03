package com.lemonlightmc.zenith.additive.version;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Represents a constraint that can match and select compatible {@link Version} values.
 */
public abstract class VersionConstraint {
  private static final Pattern CONSTRAINT_PART = Pattern.compile(
      "([<>=!]+)?\\s*([^\\s<>=!]+)");

  /**
   * Creates an exact-match version constraint.
   *
   * @param version the version that must be matched exactly
   * @return an exact version constraint
   * @throws IllegalArgumentException if {@code version} is {@code null}
   */
  public static VersionConstraintExact exact(final Version version) {
    if (version == null) {
      throw new IllegalArgumentException("VersionConstraint Exact Version cannot be null");
    }
    return new VersionConstraintExact(version);
  }

  /**
   * Creates a range-based version constraint.
   *
   * @param range the version range to enforce
   * @return a range version constraint
   * @throws IllegalArgumentException if {@code range} is {@code null}
   */
  public static VersionConstraintRange range(final VersionRange range) {
    if (range == null) {
      throw new IllegalArgumentException("VersionConstraint Version Range cannot be null");
    }
    return new VersionConstraintRange(range);
  }

  /**
   * Creates a range-based version constraint between two versions.
   *
   * @param min the minimum version bound
   * @param max the maximum version bound
   * @return a range version constraint
   * @throws IllegalArgumentException if {@code min} or {@code max} is {@code null}
   */
  public static VersionConstraintRange range(final Version min, final Version max) {
    if (min == null) {
      throw new IllegalArgumentException("VersionConstraint Min Version cannot be null");
    }
    if (max == null) {
      throw new IllegalArgumentException("VersionConstraint Max Version cannot be null");
    }
    return new VersionConstraintRange(new VersionRange(min, max));
  }

  /**
   * Creates a range-based version constraint with explicit bound inclusivity.
   *
   * @param min the minimum version bound
   * @param minInclusive whether the minimum bound is inclusive
   * @param max the maximum version bound
   * @param maxInclusive whether the maximum bound is inclusive
   * @return a range version constraint
   * @throws IllegalArgumentException if {@code min} or {@code max} is {@code null}
   */
  public static VersionConstraintRange range(final Version min, final boolean minInclusive, final Version max,
      final boolean maxInclusive) {
    if (min == null) {
      throw new IllegalArgumentException("VersionConstraint Min Version cannot be null");
    }
    if (max == null) {
      throw new IllegalArgumentException("VersionConstraint Max Version cannot be null");
    }
    return new VersionConstraintRange(new VersionRange(min, minInclusive, max, maxInclusive));
  }

  /**
   * Creates a minimum version constraint that includes the lower bound.
   *
   * @param min the minimum allowed version
   * @return a minimum version constraint
   * @throws IllegalArgumentException if {@code min} is {@code null}
   */
  public static VersionConstraintMinimum atleast(final Version min) {
    if (min == null) {
      throw new IllegalArgumentException("VersionConstraint Version Range cannot be null");
    }
    return new VersionConstraintMinimum(min, true);
  }

  /**
   * Creates a minimum version constraint.
   *
   * @param min the minimum version bound
   * @param inclusive whether the minimum bound is inclusive
   * @return a minimum version constraint
   * @throws IllegalArgumentException if {@code min} is {@code null}
   */
  public static VersionConstraintMinimum atleast(final Version min, final boolean inclusive) {
    if (min == null) {
      throw new IllegalArgumentException("VersionConstraint Version Range cannot be null");
    }
    return new VersionConstraintMinimum(min, inclusive);
  }

  /**
   * Creates a constraint that accepts any version.
   *
   * @return a latest/any-version constraint
   */
  public static VersionConstraintLatest latest() {
    return new VersionConstraintLatest();
  }

  /**
   * Parses a version constraint expression.
   *
   * <p>Supports {@code *}, plain exact versions, and comparison operators such as {@code >=},
   * {@code >}, {@code <=}, {@code <}, and {@code =}.
   *
   * @param expression the constraint expression to parse
   * @return the parsed version constraint
   * @throws IllegalArgumentException if the expression cannot be parsed or produces an unsupported constraint form
   */
  public static VersionConstraint parse(final String expression) {
    if (expression == null || expression.isBlank() || expression.equals("*")) {
      return latest();
    }

    final String trimmed = expression.trim();

    // Check for operators
    if (!trimmed.contains(">") && !trimmed.contains("<") && !trimmed.contains("=")) {
      // Simple version string - exact match
      return exact(Version.semver(trimmed));
    }

    Version min = null;
    boolean minInclusive = false;
    Version max = null;
    boolean maxInclusive = false;

    final Matcher matcher = CONSTRAINT_PART.matcher(trimmed);
    while (matcher.find()) {
      final String op = matcher.group(1);
      final Version version = Version.semver(matcher.group(2));

      if (op == null || op.isEmpty() || op.equals("=") || op.equals("==")) {
        // Exact match
        return exact(version);
      }

      switch (op) {
        case ">=":
          min = version;
          minInclusive = true;
          break;
        case ">":
          min = version;
          minInclusive = false;
          break;
        case "<=":
          max = version;
          maxInclusive = true;
          break;
        case "<":
          max = version;
          maxInclusive = false;
          break;
        default:
          throw new IllegalArgumentException("Unknown operator: " + op);
      }
    }

    if (min == null && max == null) {
      throw new IllegalArgumentException("Could not parse constraint: " + expression);
    }

    return range(min, minInclusive, max, maxInclusive);
  }

  /**
   * Checks whether the given version satisfies this constraint.
   *
   * @param version the version to test
   * @return {@code true} if the version satisfies this constraint
   */
  public abstract boolean isSatisfiedBy(Version version);

  /**
   * Merges this constraint with another constraint.
   *
   * @param other the constraint to merge with
   * @return the merged constraint, or {@code null} if the constraints are incompatible
   */
  public abstract VersionConstraint merge(VersionConstraint other);

  /**
   * Selects the highest available version that satisfies this constraint.
   *
   * @param available the available versions to evaluate
   * @return the best matching version, or {@code null} if none match
   */
  public Version selectBest(final List<Version> available) {
    if (available == null || available.isEmpty()) {
      return null;
    }

    final List<Version> sorted = new ArrayList<>(available);
    Collections.sort(sorted, Collections.reverseOrder()); // Highest first

    for (final Version v : sorted) {
      if (isSatisfiedBy(v)) {
        return v;
      }
    }

    return null;
  }

  /**
   * Checks whether this constraint is an exact-version constraint.
   *
   * @return {@code true} if this is a {@link VersionConstraintExact}
   */
  public boolean isExact() {
    return this instanceof VersionConstraintExact;
  }

  /**
   * Returns this constraint as an exact-version constraint.
   *
   * @return this constraint as a {@link VersionConstraintExact}
   * @throws IllegalStateException if this constraint is not exact
   */
  public VersionConstraintExact asExact() {
    if (this instanceof final VersionConstraintExact exact) {
      return exact;
    } else {
      throw new IllegalStateException("VersionConstraint is not an exact constraint");
    }
  }

  /**
   * Checks whether this constraint accepts any version.
   *
   * @return {@code true} if this is a {@link VersionConstraintLatest}
   */
  public boolean isLatest() {
    return this instanceof VersionConstraintLatest;
  }

  /**
   * Returns this constraint as a latest-version constraint.
   *
   * @return this constraint as a {@link VersionConstraintLatest}
   * @throws IllegalStateException if this constraint is not a latest constraint
   */
  public VersionConstraintLatest asLatest() {
    if (this instanceof final VersionConstraintLatest latest) {
      return latest;
    } else {
      throw new IllegalStateException("VersionConstraint is not a latest constraint");
    }
  }

  /**
   * Checks whether this constraint is a range constraint.
   *
   * @return {@code true} if this is a {@link VersionConstraintRange}
   */
  public boolean isRange() {
    return this instanceof VersionConstraintRange;
  }

  /**
   * Returns this constraint as a range constraint.
   *
   * @return this constraint as a {@link VersionConstraintRange}
   * @throws IllegalStateException if this constraint is not a range constraint
   */
  public VersionConstraintRange asRange() {
    if (this instanceof final VersionConstraintRange range) {
      return range;
    } else {
      throw new IllegalStateException("VersionConstraint is not a range constraint");
    }
  }

  /**
   * Checks whether this constraint is a minimum-version constraint.
   *
   * @return {@code true} if this is a {@link VersionConstraintMinimum}
   */
  public boolean isMinimum() {
    return this instanceof VersionConstraintMinimum;
  }

  /**
   * Returns this constraint as a minimum-version constraint.
   *
   * @return this constraint as a {@link VersionConstraintMinimum}
   * @throws IllegalStateException if this constraint is not a minimum constraint
   */
  public VersionConstraintMinimum asMinimum() {
    if (this instanceof final VersionConstraintMinimum minimum) {
      return minimum;
    } else {
      throw new IllegalStateException("VersionConstraint is not a minimum constraint");
    }
  }

  /**
   * A constraint that matches exactly one version.
   */
  public static class VersionConstraintExact extends VersionConstraint {

    private final Version version;

    /**
     * Creates an exact-version constraint.
     *
     * @param version the required version
     */
    public VersionConstraintExact(final Version version) {
      this.version = version;
    }

    /**
     * Returns the required version.
     *
     * @return the exact version
     */
    public Version version() {
      return version;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isSatisfiedBy(final Version version) {
      return this.version.equals(version);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public VersionConstraint merge(final VersionConstraint other) {
      return other == null || other.isSatisfiedBy(this.version) ? this : null;
    }
  }

  /**
   * A constraint that accepts any version.
   */
  private static class VersionConstraintLatest extends VersionConstraint {

    /**
     * Creates a latest/any-version constraint.
     */
    public VersionConstraintLatest() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isSatisfiedBy(final Version version) {
      return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public VersionConstraint merge(final VersionConstraint other) {
      if (other == null || other instanceof VersionConstraintLatest) {
        return this;
      }
      return other;
    }
  }

  /**
   * A constraint that requires versions at or above a minimum bound.
   */
  public static class VersionConstraintMinimum extends VersionConstraint {

    private final Version min;
    private final boolean minInclusive;

    /**
     * Creates a minimum-version constraint.
     *
     * @param min the minimum version bound
     * @param minInclusive whether the minimum bound is inclusive
     */
    public VersionConstraintMinimum(final Version min, final boolean minInclusive) {
      this.min = min;
      this.minInclusive = minInclusive;
    }

    /**
     * Returns the minimum version bound.
     *
     * @return the minimum version
     */
    public Version min() {
      return min;
    }

    /**
     * Checks whether the minimum bound is inclusive.
     *
     * @return {@code true} if the minimum bound is inclusive
     */
    public boolean isMinInclusive() {
      return minInclusive;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isSatisfiedBy(final Version version) {
      return minInclusive ? version.isAtLeast(min) : version.isNewerThan(min);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public VersionConstraint merge(final VersionConstraint other) {
      if (other instanceof VersionConstraintLatest) {
        return this;
      }
      if (other instanceof final VersionConstraintExact exactConstraint) {
        return isSatisfiedBy(exactConstraint.version) ? this : null;
      }
      if (!(other instanceof final VersionConstraintMinimum minimumConstraint)) {
        return other.merge(this);
      }
      return minimumConstraint.min.isNewerThan(this.min) ? minimumConstraint : this;
    }
  }

  /**
   * A constraint that restricts versions to a {@link VersionRange}.
   */
  public static class VersionConstraintRange extends VersionConstraint {

    private final VersionRange range;

    /**
     * Creates a range-based version constraint.
     *
     * @param range the version range to enforce
     */
    public VersionConstraintRange(final VersionRange range) {
      this.range = range;
    }

    /**
     * Returns the underlying version range.
     *
     * @return the version range
     */
    public VersionRange range() {
      return range;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isSatisfiedBy(final Version version) {
      return range.isInRange(version);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public VersionConstraint merge(final VersionConstraint other) {
      if (other instanceof VersionConstraintLatest) {
        return this;
      }
      if (other instanceof final VersionConstraintExact exactConstraint) {
        return range.isInRange(exactConstraint.version) ? this : null;
      }
      Version otherMin = null;
      boolean otherMinInclusive = true;
      Version otherMax = null;
      boolean otherMaxInclusive = false;
      if (other instanceof final VersionConstraintMinimum minConstraint) {
        otherMin = minConstraint.min;
        otherMinInclusive = minConstraint.minInclusive;
      } else if (other instanceof final VersionConstraintRange rangeConstraint) {
        otherMin = rangeConstraint.range.getMin();
        otherMinInclusive = rangeConstraint.range.isMinInclusive();
        otherMax = rangeConstraint.range.getMax();
        otherMaxInclusive = rangeConstraint.range.isMaxInclusive();
      } else {
        throw new IllegalArgumentException("Cannot merge VersionConstraint of type " + other.getClass().getName());
      }

      // Merge ranges - take highest min and lowest max
      Version newMin = null;
      boolean newMinInclusive = false;
      if (otherMin != null) {
        final int cmp = range.getMin().compareTo(otherMin);
        if (cmp > 0) {
          newMin = range.getMin();
          newMinInclusive = range.isMinInclusive();
        } else if (cmp < 0) {
          newMin = otherMin;
          newMinInclusive = otherMinInclusive;
        } else {
          newMin = range.getMin();
          newMinInclusive = range.isMinInclusive() && otherMinInclusive;
        }
      } else {
        newMin = range.getMin();
        newMinInclusive = range.isMinInclusive();
      }

      Version newMax = null;
      boolean newMaxInclusive = false;

      if (otherMax != null) {
        final int cmp = range.getMax().compareTo(otherMax);
        if (cmp < 0) {
          newMax = range.getMax();
          newMaxInclusive = range.isMaxInclusive();
        } else if (cmp > 0) {
          newMax = otherMax;
          newMaxInclusive = otherMaxInclusive;
        } else {
          newMax = range.getMax();
          newMaxInclusive = range.isMaxInclusive() && otherMaxInclusive;
        }
      } else {
        newMax = range.getMax();
        newMaxInclusive = range.isMaxInclusive();
      }

      // Check if the merged range is valid
      if (newMin != null && newMax != null) {
        final int cmp = newMin.compareTo(newMax);
        if (cmp > 0 || (cmp == 0 && !(newMinInclusive && newMaxInclusive))) {
          return null; // Invalid range
        }
      }

      return range(newMin, newMinInclusive, newMax, newMaxInclusive);
    }
  }
}
