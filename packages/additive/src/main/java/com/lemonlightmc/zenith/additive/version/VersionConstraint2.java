package com.lemonlightmc.zenith.additive.version;

import java.util.List;
import java.util.stream.Collectors;

import com.lemonlightmc.zenith.additive.version.VersionConstraintsHolder.CaretConstraint;
import com.lemonlightmc.zenith.additive.version.VersionConstraintsHolder.CompositeConstraint;
import com.lemonlightmc.zenith.additive.version.VersionConstraintsHolder.ExactVersionConstraint;
import com.lemonlightmc.zenith.additive.version.VersionConstraintsHolder.OrConstraint;
import com.lemonlightmc.zenith.additive.version.VersionConstraintsHolder.RangeConstraint;
import com.lemonlightmc.zenith.additive.version.VersionConstraintsHolder.TildeConstraint;
import com.lemonlightmc.zenith.additive.version.VersionConstraintsHolder.VersionConstraintParser;

/**
 * Represents a version constraint that can evaluate whether specific versions satisfy its defined rules and conditions.
 * <p>
 * Implementations may represent exact matches, ranges, semantic-version operators, or composite constraints.
 */
public interface VersionConstraint2 {
  /**
   * Determines if the given version satisfies the constraints defined by this
   * implementation.
   *
   * @param version the version to be checked against the constraints
   * @return true if the version satisfies the constraints, false otherwise
   */
  boolean satisfies(Version version);

  /**
   * Retrieves the original constraint string as it was input or defined.
   *
   * @return the original version constraint string that was used to create this
   *         constraint.
   */
  String original();

  /**
   * Retrieves a list of version constraints represented as strings.
   * <p>
   * This method aggregates all conditions that define valid versions and returns
   * them
   * in a standardized string format for further interpretation or display.
   *
   * @return a list of strings where each string specifies a version constraint.
   */
  List<String> getVersions();

  /**
   * Retrieves the lowest version that satisfies the version constraint.
   * <p>
   * The result depends on how the specific implementation computes the lowest
   * version.
   * It may return null if the constraint defines no minimum version.
   * <p>
   *
   * @return the lowest version as a string
   */
  Version getLowVersion();

  /**
   * Retrieves the highest version defined by the version constraint.
   * <p>
   * Depending on the implementing class, this may involve calculating the
   * maximum version based on one or more underlying version constraints.
   *
   * @return the maximum version as a string
   */
  Version getMaxVersion();

  /**
   * Creates an exact version constraint.
   *
   * @param version the version that must be matched exactly
   * @return an exact version constraint
   * @throws IllegalArgumentException if {@code version} is {@code null}
   */
  public static ExactVersionConstraint exact(final Version version) {
    if (version == null) {
      throw new IllegalArgumentException("VersionConstraint Exact Version cannot be null");
    }
    return new ExactVersionConstraint(version);
  }

  /**
   * Creates a tilde version constraint.
   *
   * @param version the base version for the tilde constraint
   * @return a tilde version constraint
   * @throws IllegalArgumentException if {@code version} is {@code null}
   */
  public static TildeConstraint tilde(final Version version) {
    if (version == null) {
      throw new IllegalArgumentException("VersionConstraint Exact Version cannot be null");
    }
    return new TildeConstraint(version, version.toString());
  }

  /**
   * Creates a caret version constraint.
   *
   * @param version the base version for the caret constraint
   * @return a caret version constraint
   * @throws IllegalArgumentException if {@code version} is {@code null}
   */
  public static CaretConstraint caret(final Version version) {
    if (version == null) {
      throw new IllegalArgumentException("VersionConstraint Exact Version cannot be null");
    }
    return new CaretConstraint(version, version.toString());
  }

  /**
   * Creates a range constraint from a {@link VersionRange}.
   *
   * @param range the version range to enforce
   * @return a range version constraint
   * @throws IllegalArgumentException if {@code range} is {@code null}
   */
  public static RangeConstraint range(final VersionRange range) {
    if (range == null) {
      throw new IllegalArgumentException("VersionConstraint Version Range cannot be null");
    }
    return new RangeConstraint(range);
  }

  /**
   * Creates an inclusive range constraint between two versions.
   *
   * @param min the minimum version bound
   * @param max the maximum version bound
   * @return a range version constraint
   * @throws IllegalArgumentException if {@code min} or {@code max} is {@code null}
   */
  public static RangeConstraint range(final Version min, final Version max) {
    if (min == null) {
      throw new IllegalArgumentException("VersionConstraint Min Version cannot be null");
    }
    if (max == null) {
      throw new IllegalArgumentException("VersionConstraint Max Version cannot be null");
    }
    return new RangeConstraint(min, max, true, true, min + "-" + max);
  }

  /**
   * Creates a range constraint with explicit bound inclusivity.
   *
   * @param min the minimum version bound
   * @param minInclusive whether the minimum bound is inclusive
   * @param max the maximum version bound
   * @param maxInclusive whether the maximum bound is inclusive
   * @return a range version constraint
   * @throws IllegalArgumentException if {@code min} or {@code max} is {@code null}
   */
  public static RangeConstraint range(final Version min, final boolean minInclusive, final Version max,
      final boolean maxInclusive) {
    if (min == null) {
      throw new IllegalArgumentException("VersionConstraint Min Version cannot be null");
    }
    if (max == null) {
      throw new IllegalArgumentException("VersionConstraint Max Version cannot be null");
    }
    return new RangeConstraint(min, max, minInclusive, maxInclusive,
        (minInclusive ? ">=" : ">") + min + " " + (maxInclusive ? "<=" : "<") + max);
  }

  /**
   * Creates a minimum version constraint that includes the lower bound.
   *
   * @param min the minimum version bound
   * @return a range version constraint representing the minimum
   * @throws IllegalArgumentException if {@code min} is {@code null}
   */
  public static RangeConstraint atleast(final Version min) {
    if (min == null) {
      throw new IllegalArgumentException("VersionConstraint Version Range cannot be null");
    }
    return new RangeConstraint(min, null, true, false, ">=" + min);
  }

  /**
   * Creates a minimum version constraint.
   *
   * @param min the minimum version bound
   * @param inclusive whether the minimum bound is inclusive
   * @return a range version constraint representing the minimum
   * @throws IllegalArgumentException if {@code min} is {@code null}
   */
  public static RangeConstraint atleast(final Version min, final boolean inclusive) {
    if (min == null) {
      throw new IllegalArgumentException("VersionConstraint Version Range cannot be null");
    }
    return new RangeConstraint(min, null, inclusive, false, (inclusive ? ">=" : ">") + min);
  }

  /**
   * Creates a constraint that is satisfied when any child constraint is satisfied.
   *
   * @param constraints the constraints to combine
   * @return an OR version constraint
   * @throws IllegalArgumentException if {@code constraints} is null or empty
   */
  public static OrConstraint or(final List<VersionConstraint2> constraints) {
    if (constraints == null || constraints.isEmpty()) {
      throw new IllegalArgumentException("VersionConstraint Or Constraints cannot be null or empty");
    }
    return new OrConstraint(constraints, constraints.stream()
        .map(VersionConstraint2::original)
        .collect(Collectors.joining(" || ")));
  }

  /**
   * Creates a constraint that is satisfied only when all child constraints are satisfied.
   *
   * @param constraints the constraints to combine
   * @return a composite AND version constraint
   * @throws IllegalArgumentException if {@code constraints} is null or empty
   */
  public static CompositeConstraint composite(final List<VersionConstraint2> constraints) {
    if (constraints == null || constraints.isEmpty()) {
      throw new IllegalArgumentException("VersionConstraint And Constraints cannot be null or empty");
    }
    return new CompositeConstraint(constraints, constraints.stream()
        .map(VersionConstraint2::original)
        .collect(Collectors.joining(" ")));
  }

  /**
   * Parses a version constraint string.
   *
   * @param constraintSt the constraint string to parse
   * @return the parsed version constraint
   * @throws IllegalArgumentException if the constraint string cannot be parsed
   */
  public static VersionConstraint2 parse(final String constraintSt) {
    return VersionConstraintParser.parse(constraintSt);
  }
}