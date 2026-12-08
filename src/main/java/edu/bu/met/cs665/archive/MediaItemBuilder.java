package edu.bu.met.cs665.archive;

import edu.bu.met.cs665.model.MediaCategory;

/**
 * Course: CS-665 Software Designs and Patterns
 * Date: 12/05/2026
 * Name: Tiansheng Fu
 * Description: Fluent Builder class for validating and constructing immutable MediaItem
 * instances without telescoping constructors.
 */

public class MediaItemBuilder {

  private static final String DEFAULT_FORMAT = "Standard";

  // Package-private fields read by MediaItem's package-private constructor.
  final String title;
  final MediaCategory category;
  String formatOrPlatform = DEFAULT_FORMAT;
  int releaseYear = 0;
  boolean completeInBox = false;
  boolean limitedEdition = false;
  double estimatedValue = 0.0;

  /** Starts building a MediaItem with the required title and category. */
  public MediaItemBuilder(String title, MediaCategory category) {
    this.title = title;
    this.category = category;
  }

  /** Sets the physical format or platform (for example, PS5, 4K UHD, or Vinyl LP). */
  public MediaItemBuilder formatOrPlatform(String formatOrPlatform) {
    this.formatOrPlatform = formatOrPlatform;
    return this;
  }

  /** Sets the release year of the media item. */
  public MediaItemBuilder releaseYear(int releaseYear) {
    this.releaseYear = releaseYear;
    return this;
  }

  /** Sets whether the item includes its original box, case, and inserts. */
  public MediaItemBuilder completeInBox(boolean completeInBox) {
    this.completeInBox = completeInBox;
    return this;
  }

  /** Sets whether the item is a limited or collector's edition. */
  public MediaItemBuilder limitedEdition(boolean limitedEdition) {
    this.limitedEdition = limitedEdition;
    return this;
  }

  /** Sets the estimated collector value in USD. */
  public MediaItemBuilder estimatedValue(double estimatedValue) {
    this.estimatedValue = estimatedValue;
    return this;
  }

  /** Validates all fields and builds an immutable MediaItem. */
  public MediaItem build() {
    validate();
    return new MediaItem(this);
  }

  // Rejects missing required fields or invalid values before object creation.
  private void validate() {
    if (isBlank(title)) {
      throw new IllegalArgumentException("Title must not be null or blank.");
    }
    if (category == null) {
      throw new IllegalArgumentException("Category must not be null.");
    }
    if (isBlank(formatOrPlatform)) {
      throw new IllegalArgumentException("Format or platform must not be null or blank.");
    }
    if (releaseYear < 0) {
      throw new IllegalArgumentException("Release year cannot be negative.");
    }
    if (estimatedValue < 0.0) {
      throw new IllegalArgumentException("Estimated value cannot be negative.");
    }
  }

  private static boolean isBlank(String value) {
    return value == null || value.trim().isEmpty();
  }
}