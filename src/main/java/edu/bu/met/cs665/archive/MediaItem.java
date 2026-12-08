package edu.bu.met.cs665.archive;

import edu.bu.met.cs665.model.MediaCategory;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Course: CS-665 Software Designs and Patterns
 * Date: 12/05/2026
 * Name: Tiansheng Fu
 * Description: Immutable physical media item representing a Leaf in the Composite pattern,
 * constructed exclusively through MediaItemBuilder.
 */

public final class MediaItem implements ArchiveComponent {

  // All fields are final so the item remains immutable after construction.
  private final String title;
  private final MediaCategory category;
  private final String formatOrPlatform;
  private final int releaseYear;
  private final boolean completeInBox;
  private final boolean limitedEdition;
  private final double estimatedValue;

  /** Package-private constructor so items are created only via MediaItemBuilder. */
  MediaItem(MediaItemBuilder builder) {
    this.title = builder.title.trim();
    this.category = builder.category;
    this.formatOrPlatform = builder.formatOrPlatform.trim();
    this.releaseYear = builder.releaseYear;
    this.completeInBox = builder.completeInBox;
    this.limitedEdition = builder.limitedEdition;
    this.estimatedValue = builder.estimatedValue;
  }

  @Override
  public String getName() {
    return title;
  }

  public MediaCategory getCategory() {
    return category;
  }

  public String getFormatOrPlatform() {
    return formatOrPlatform;
  }

  public int getReleaseYear() {
    return releaseYear;
  }

  public boolean isCompleteInBox() {
    return completeInBox;
  }

  public boolean isLimitedEdition() {
    return limitedEdition;
  }

  public double getEstimatedValue() {
    return estimatedValue;
  }

  @Override
  public int getItemCount() {
    return 1;
  }

  @Override
  public double getTotalValue() {
    return estimatedValue;
  }

  @Override
  public String display(String indent) {
    String prefix = indent == null ? "" : indent;
    return String.format(Locale.US, "%s- %s [%s | %s | $%.2f]",
        prefix, title, category, formatOrPlatform, estimatedValue);
  }

  @Override
  public List<MediaItem> findByCategory(MediaCategory targetCategory) {
    if (targetCategory == null) {
      throw new IllegalArgumentException("Category must not be null.");
    }
    // Return this item if its category matches; otherwise return an empty list.
    return this.category == targetCategory
        ? Collections.singletonList(this)
        : Collections.emptyList();
  }
}