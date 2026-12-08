package edu.bu.met.cs665.archive;

import edu.bu.met.cs665.model.MediaCategory;
import java.util.List;

/**
 * Course: CS-665 Software Designs and Patterns
 * Date: 12/05/2026
 * Name: Tiansheng Fu
 * Description: Common component interface for the Composite pattern, allowing individual
 * media items and nested collections to be treated uniformly.
 */

public interface ArchiveComponent {

  /** Returns the display name of this media item or collection. */
  String getName();

  /** Returns the total number of physical media items represented by this component. */
  int getItemCount();

  /** Returns the total estimated collector value in USD. */
  double getTotalValue();

  /** Formats a readable indented tree view of this component. */
  String display(String indent);

  /** Returns all media items in this component matching the given category. */
  List<MediaItem> findByCategory(MediaCategory category);
}