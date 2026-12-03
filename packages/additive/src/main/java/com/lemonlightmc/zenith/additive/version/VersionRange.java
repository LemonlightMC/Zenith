package com.lemonlightmc.zenith.additive.version;

import com.lemonlightmc.zenith.additive.math.Range;

/**
 * Represents an inclusive or exclusive range of {@link Version} values.
 */
public class VersionRange extends Range<VersionRange, Version> {
  /** A range covering all supported versions. */
  public static VersionRange ALL = new VersionRange();
  /** The minimum representable version for a range bound. */
  public static final Version MIN_VALUE = Version.MIN_VALUE;
  /** The maximum representable version for a range bound. */
  public static final Version MAX_VALUE = Version.MAX_VALUE;

  /**
   * Creates a range covering all supported versions.
   */
  public VersionRange() {
    super(Version.MIN_VALUE, Version.MAX_VALUE);
  }

  /**
   * Creates a range starting at the given minimum version.
   *
   * @param min the minimum version bound
   */
  public VersionRange(final Version min) {
    super(min, Version.MAX_VALUE);
  }

  /**
   * Creates a range between the given bounds.
   *
   * @param min the minimum version bound
   * @param max the maximum version bound
   */
  public VersionRange(final Version min, final Version max) {
    super(min, true, max, false);
  }

  /**
   * Creates a range between the given bounds.
   *
   * @param min the minimum version bound
   * @param minInclusive whether the minimum bound is inclusive
   * @param max the maximum version bound
   * @param maxInclusive whether the maximum bound is inclusive
   */
  public VersionRange(final Version min, final boolean minInclusive, final Version max, final boolean maxInclusive) {
    super(min, minInclusive, max, maxInclusive);
  }

  /**
   * Creates a range containing a single version position.
   *
   * @param pos the version to use as both bounds
   * @return a range spanning {@code pos}
   */
  public static VersionRange at(final Version pos) {
    return new VersionRange(pos, pos);
  }

  /**
   * Creates a range between the given bounds.
   *
   * @param min the minimum version bound
   * @param max the maximum version bound
   * @return a new version range
   */
  public static VersionRange from(final Version min, final Version max) {
    return new VersionRange(min, max);
  }

  /**
   * Creates a range between the given bounds with explicit inclusivity.
   *
   * @param min the minimum version bound
   * @param minInclusive whether the minimum bound is inclusive
   * @param max the maximum version bound
   * @param maxInclusive whether the maximum bound is inclusive
   * @return a new version range
   */
  public static VersionRange from(final Version min, final boolean minInclusive, final Version max,
      final boolean maxInclusive) {
    return new VersionRange(min, minInclusive, max, maxInclusive);
  }

  /**
   * Creates a copy of the given range.
   *
   * @param range the range to copy
   * @return a cloned version range
   * @throws IllegalArgumentException if {@code range} is {@code null}
   */
  public static VersionRange from(final VersionRange range) {
    if (range == null) {
      throw new IllegalArgumentException("Range cant be null");
    }
    return range.clone();
  }

  /**
   * Creates a range that encompasses the bounds of two ranges.
   *
   * @param a the first range
   * @param b the second range
   * @return a range spanning the lowest minimum and highest maximum of the inputs
   * @throws IllegalArgumentException if either range is {@code null}
   */
  public static VersionRange encompassing(final VersionRange a, final VersionRange b) {
    if (a == null || b == null) {
      throw new IllegalArgumentException("Range cant be null");
    }
    return new VersionRange((a.getMin().compareTo(b.getMin())) != 1 ? a.getMin() : b.getMin(),
        (a.getMax().compareTo(b.getMax())) != -1 ? a.getMax() : b.getMax());
  }

  /**
   * Creates a range with an inclusive minimum and no upper limit.
   *
   * @param min the minimum version bound
   * @return a range from {@code min} to {@link #MAX_VALUE}
   */
  public static VersionRange rangeGreaterThanOrEq(final Version min) {
    return new VersionRange(min, Version.MAX_VALUE);
  }

  /**
   * Creates a range with no lower limit and an inclusive maximum.
   *
   * @param max the maximum version bound
   * @return a range from {@link #MIN_VALUE} to {@code max}
   */
  public static VersionRange rangeLessThanOrEq(final Version max) {
    return new VersionRange(Version.MIN_VALUE, max);
  }

  /**
   * Returns the intersection of this range with another range.
   *
   * @param range the range to intersect with
   * @return the intersecting range, or {@code null} if the ranges do not overlap or {@code range} is {@code null}
   */
  @Override
  public VersionRange intersection(final VersionRange range) {
    if (range == null || !overlaps(range)) {
      return null;
    }
    final Version newMin = getMin().compareTo(range.getMin()) > 0 ? getMin() : range.getMin();
    final Version newMax = getMax().compareTo(range.getMax()) < 0 ? getMax() : range.getMax();
    return new VersionRange(newMin, newMax);
  }

  /**
   * Clamps another range's bounds to this range.
   *
   * @param range the range whose bounds should be clamped
   * @return a range with bounds clamped to this range, or this range if {@code range} is {@code null}
   */
  @Override
  public VersionRange clamp(final VersionRange range) {
    if (range == null) {
      return this;
    }
    return new VersionRange(clamp(range.getMin()), clamp(range.getMax()));
  }

  /**
   * Returns the length of this range.
   *
   * @return never returns normally
   * @throws UnsupportedOperationException always, because version ranges do not support length
   */
  @Override
  public Version getLength() {
    throw new UnsupportedOperationException("VersionRange does not support length");
  }

  /**
   * Checks whether this range uses the maximum representable version as its upper bound.
   *
   * @return {@code true} if the maximum bound is {@link #MAX_VALUE}
   */
  @Override
  public boolean hasMaxValue() {
    return getMax() == Version.MAX_VALUE;
  }

  /**
   * Checks whether this range uses the minimum representable version as its lower bound.
   *
   * @return {@code true} if the minimum bound is {@link #MIN_VALUE}
   */
  @Override
  public boolean hasMinValue() {
    return getMin() == Version.MIN_VALUE;
  }

  /**
   * Creates a copy of this version range.
   *
   * @return a cloned {@link VersionRange}
   */
  @Override
  public VersionRange clone() {
    return new VersionRange(getMin(), isMinInclusive(), getMax(), isMaxInclusive());
  }
}
