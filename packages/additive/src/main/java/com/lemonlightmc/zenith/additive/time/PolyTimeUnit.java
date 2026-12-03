package com.lemonlightmc.zenith.additive.time;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Represents supported time units and their duration conversions.
 */
public enum PolyTimeUnit {
  /** Represents a Minecraft tick unit of 50 milliseconds. */
  TICKS(TimeUnit.MILLISECONDS, 50, "t"),
  /** Represents the nanosecond time unit. */
  NANOSSECONDS(TimeUnit.NANOSECONDS, 1, "n"),
  /** Represents the microsecond time unit. */
  MICROSECONDS(TimeUnit.MICROSECONDS, 1, "mics"),
  /** Represents the millisecond time unit. */
  MILLISECONDS(TimeUnit.MILLISECONDS, 1, "ms"),
  /** Represents the second time unit. */
  SECONDS(TimeUnit.SECONDS, 1, "s"),
  /** Represents the minute time unit. */
  MINUTES(TimeUnit.MINUTES, 1, "min"),
  /** Represents the hour time unit. */
  HOURS(TimeUnit.HOURS, 1, "h"),
  /** Represents the day time unit. */
  DAYS(TimeUnit.DAYS, 1, "d"),
  /** Represents a week unit of seven days. */
  WEEKS(TimeUnit.DAYS, 7, "w"),
  /** Represents an approximate month unit based on 365/12 days. */
  MONTHS(TimeUnit.DAYS, 365 / 12, "M"),
  /** Represents an approximate year unit of 365 days. */
  YEARS(TimeUnit.DAYS, 365, "y");

  private final TimeUnit unit;
  private final Duration duration;
  private String formalStringPlural;
  private String formalStringSingular;
  private final String conciseString;

  PolyTimeUnit(final TimeUnit unit, final long scale, final String conciseString) {
    this.unit = unit;
    this.duration = unit.toChronoUnit().getDuration().multipliedBy(scale);
    this.conciseString = conciseString;
  }

  private String getFormalSingularString() {
    if (formalStringSingular == null) {
      formalStringSingular = unit.name().substring(0, unit.name().length() - 1).toLowerCase(Locale.ROOT);
    }
    return formalStringSingular;
  }

  private String getFormalPluralString() {
    if (formalStringPlural == null) {
      formalStringPlural = unit.name().toLowerCase(Locale.ROOT);
    }
    return formalStringPlural;
  }

  /**
   * Converts a duration from another {@link PolyTimeUnit} to this unit.
   *
   * @param srcDuration the source duration value
   * @param srcUnit the unit of the source duration
   * @return the converted duration in this unit
   */
  public long convert(final long srcDuration, final PolyTimeUnit srcUnit) {
    final long durationInMillis = srcUnit.toMillis(srcDuration);
    return this.unit.convert(durationInMillis, TimeUnit.MILLISECONDS);
  }

  /**
   * Returns the size of this unit in nanoseconds.
   *
   * @return the unit size in nanoseconds
   */
  public long toNanos() {
    return this.duration.toNanos();
  }

  /**
   * Converts a duration in this unit to nanoseconds.
   *
   * @param duration the duration value in this unit
   * @return the converted duration in nanoseconds
   */
  public long toNanos(final long duration) {
    return this.duration.toNanos() * duration;
  }

  /**
   * Returns the size of this unit in milliseconds.
   *
   * @return the unit size in milliseconds
   */
  public long toMillis() {
    return this.duration.toMillis();
  }

  /**
   * Converts a duration in this unit to milliseconds.
   *
   * @param duration the duration value in this unit
   * @return the converted duration in milliseconds
   */
  public long toMillis(final long duration) {
    return this.duration.toMillis() * duration;
  }

  /**
   * Returns the size of this unit in Minecraft ticks.
   *
   * @return the unit size in ticks
   */
  public long toTicks() {
    return Ticks.fromDuration(this.duration);
  }

  /**
   * Converts a duration in this unit to Minecraft ticks.
   *
   * @param duration the duration value in this unit
   * @return the converted duration in ticks
   */
  public long toTicks(final long duration) {
    return Ticks.fromDuration(this.duration) * duration;
  }

  /**
   * Returns the size of this unit in seconds.
   *
   * @return the unit size in seconds
   */
  public long toSeconds() {
    return this.duration.toSeconds();
  }

  /**
   * Converts a duration in this unit to seconds.
   *
   * @param duration the duration value in this unit
   * @return the converted duration in seconds
   */
  public long toSeconds(final long duration) {
    return this.duration.toSeconds() * duration;
  }

  /**
   * Returns the size of this unit in minutes.
   *
   * @return the unit size in minutes
   */
  public long toMinutes() {
    return this.duration.toMinutes();
  }

  /**
   * Converts a duration in this unit to minutes.
   *
   * @param duration the duration value in this unit
   * @return the converted duration in minutes
   */
  public long toMinutes(final long duration) {
    return this.duration.toMinutes() * duration;
  }

  /**
   * Returns the size of this unit in hours.
   *
   * @return the unit size in hours
   */
  public long toHours() {
    return this.duration.toHours();
  }

  /**
   * Converts a duration in this unit to hours.
   *
   * @param duration the duration value in this unit
   * @return the converted duration in hours
   */
  public long toHours(final long duration) {
    return this.duration.toHours() * duration;
  }

  /**
   * Returns the size of this unit in days.
   *
   * @return the unit size in days
   */
  public long toDays() {
    return this.duration.toDays();
  }

  /**
   * Converts a duration in this unit to days.
   *
   * @param duration the duration value in this unit
   * @return the converted duration in days
   */
  public long toDays(final long duration) {
    return this.duration.toDays() * duration;
  }

  /**
   * Converts a duration in this unit to the target unit.
   *
   * @param duration the duration value in this unit
   * @param unit the target unit
   * @return the converted duration in the target unit
   */
  public long to(final long duration, final PolyTimeUnit unit) {
    if (isSmaller(unit)) {
      return unit.toMillis() * this.duration.toMillis();
    } else if (isBigger(unit)) {
      return this.duration.toMillis() / unit.toMillis();
    } else {
      return this.duration.toMillis();
    }
  }

  /**
   * Returns the corresponding {@link ChronoUnit} for this unit.
   *
   * @return the corresponding chrono unit
   */
  public ChronoUnit toChronoUnit() {
    return this.unit.toChronoUnit();
  }

  /**
   * Returns the underlying {@link TimeUnit} for this unit.
   *
   * @return the corresponding time unit
   */
  public TimeUnit toTimeUnit() {
    return this.unit;
  }

  /**
   * Returns the duration represented by a single value of this unit.
   *
   * @return the duration of this unit
   */
  public Duration toDuration() {
    return this.duration;
  }

  /**
   * Checks whether this unit has the same duration as another unit.
   *
   * @param unit the unit to compare against
   * @return {@code true} if both units have the same duration
   */
  public boolean isSame(final PolyTimeUnit unit) {
    return this.duration.compareTo(unit.toDuration()) == 0;
  }

  /**
   * Checks whether this unit is larger than another unit.
   *
   * @param unit the unit to compare against
   * @return {@code true} if this unit is larger than the given unit
   */
  public boolean isBigger(final PolyTimeUnit unit) {
    return this.duration.compareTo(unit.toDuration()) == 1;
  }

  /**
   * Checks whether this unit is smaller than another unit.
   *
   * @param unit the unit to compare against
   * @return {@code true} if this unit is smaller than the given unit
   */
  public boolean isSmaller(final PolyTimeUnit unit) {
    return this.duration.compareTo(unit.toDuration()) == -1;
  }

  /**
   * Checks whether this unit falls between two other units based on duration comparison.
   *
   * @param lower the lower comparison unit
   * @param upper the upper comparison unit
   * @return {@code true} if this unit is between the given units by the current comparison logic
   */
  public boolean between(final PolyTimeUnit lower, final PolyTimeUnit upper) {
    return this.duration.compareTo(upper.toDuration()) + this.duration.compareTo(lower.toDuration()) == 0;
  }

  /**
   * Returns a display string for this unit.
   *
   * @param concise whether to use the concise unit label
   * @param n the value used to choose singular or plural form
   * @return the formatted unit label
   */
  public String toString(final boolean concise, final long n) {
    if (concise) {
      return conciseString;
    }
    if (n == 1) {
      return getFormalSingularString();
    } else {
      return getFormalPluralString();
    }
  }

  /**
   * Resolves a {@link PolyTimeUnit} from a millisecond duration.
   *
   * @param millis the duration in milliseconds
   * @return the matching time unit
   * @throws IllegalArgumentException if no matching time unit is found
   */
  public static PolyTimeUnit from(final long millis) {
    if (millis > 0 && millis < 1000) {
      return millis % 50 == 0 ? TICKS : MILLISECONDS;
    } else if (millis >= 1000 && millis < 60000) {
      return SECONDS;
    } else if (millis >= 60000 && millis < 3600000) {
      return MINUTES;
    } else if (millis >= 3600000 && millis < 86400000) {
      return HOURS;
    } else if (millis >= 86400000 && millis < 604800000) {
      return DAYS;
    } else if (millis >= 604800000 && millis < 2629800000L) {
      return WEEKS;
    } else if (millis >= 2629800000L && millis < 31557600000L) {
      return MONTHS;
    } else if (millis >= 31557600000L) {
      return YEARS;
    }
    throw new IllegalArgumentException(
        "No matching TimeUnit for duration " + millis);
  }

  /**
   * Resolves a {@link PolyTimeUnit} whose exact duration matches the given milliseconds.
   *
   * @param millis the duration in milliseconds
   * @return the exactly matching time unit
   * @throws IllegalArgumentException if no exact matching time unit is found
   */
  public static PolyTimeUnit fromPrecise(final long millis) {
    for (final PolyTimeUnit unit : values()) {
      if (unit.duration.toMillis() == millis) {
        return unit;
      }
    }
    throw new IllegalArgumentException(
        "No matching TimeUnit for duration " + millis);
  }

  /**
   * Resolves a {@link PolyTimeUnit} from a {@link Duration}.
   *
   * @param duration the duration to convert
   * @return the matching time unit
   * @throws IllegalArgumentException if no matching time unit is found
   */
  public static PolyTimeUnit from(final Duration duration) {
    return from(duration.toMillis());
  }

  /**
   * Resolves a {@link PolyTimeUnit} from another {@link PolyTimeUnit}.
   *
   * @param unit the unit to convert
   * @return the matching time unit
   * @throws IllegalArgumentException if no matching time unit is found
   */
  public static PolyTimeUnit from(final PolyTimeUnit unit) {
    return from(unit.toDuration().toMillis());
  }

  /**
   * Resolves a {@link PolyTimeUnit} from a {@link ChronoUnit}.
   *
   * @param unit the chrono unit to convert
   * @return the matching time unit
   * @throws IllegalArgumentException if no matching time unit is found
   */
  public static PolyTimeUnit from(final ChronoUnit unit) {
    return from(unit.getDuration().toMillis());
  }

  /**
   * Resolves a {@link PolyTimeUnit} from a {@link TimeUnit}.
   *
   * @param unit the time unit to convert
   * @return the matching time unit
   * @throws IllegalArgumentException if no matching time unit is found
   */
  public static PolyTimeUnit from(final TimeUnit unit) {
    return from(unit.toChronoUnit().getDuration().toMillis());
  }

  /**
   * Resolves a {@link PolyTimeUnit} from its string representation.
   *
   * @param str the string representation to parse
   * @return the matching time unit, or {@code null} if no match is found
   */
  public static PolyTimeUnit from(String str) {
    if (str == null || str.isEmpty()) {
      return null;
    }
    str = str.trim();
    for (final PolyTimeUnit unit : values()) {
      if (str.equalsIgnoreCase(unit.conciseString)) {
        return unit;
      }
    }
    for (final PolyTimeUnit unit : values()) {
      if (str.equalsIgnoreCase(unit.getFormalSingularString()) ||
          str.equalsIgnoreCase(unit.getFormalPluralString())) {
        return unit;
      }
    }
    return null;
  }
}
