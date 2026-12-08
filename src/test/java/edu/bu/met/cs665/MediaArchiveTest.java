package edu.bu.met.cs665;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import edu.bu.met.cs665.archive.MediaCollection;
import edu.bu.met.cs665.archive.MediaItem;
import edu.bu.met.cs665.archive.MediaItemBuilder;
import edu.bu.met.cs665.model.MediaCategory;
import java.util.List;
import org.junit.Test;

/**
 * Course: CS-665 Software Designs and Patterns
 * Date: 12/05/2026
 * Name: Tiansheng Fu
 * Description: JUnit 4 test suite verifying the Builder and Composite design patterns
 * in the Physical Media Collection Manager.
 */

public class MediaArchiveTest {

  private static final double DELTA = 0.001;

  @Test
  public void testBuilderDefaultsAndOptionalFields() {
    // Given: a minimal MediaItem built with only required fields.
    MediaItem minimalItem =
        new MediaItemBuilder("Ghost of Tsushima", MediaCategory.GAME).build();

    // Then: sensible default values are applied.
    assertEquals("Ghost of Tsushima", minimalItem.getName());
    assertEquals(MediaCategory.GAME, minimalItem.getCategory());
    assertEquals("Standard", minimalItem.getFormatOrPlatform());
    assertEquals(0, minimalItem.getReleaseYear());
    assertFalse(minimalItem.isCompleteInBox());
    assertFalse(minimalItem.isLimitedEdition());
    assertEquals(0.0, minimalItem.getEstimatedValue(), DELTA);

    // Given: a fully configured MediaItem using fluent builder chaining.
    MediaItem collectorItem =
        new MediaItemBuilder("Red Dead Redemption 2", MediaCategory.GAME)
            .formatOrPlatform("PS4")
            .releaseYear(2018)
            .completeInBox(true)
            .limitedEdition(true)
            .estimatedValue(79.99)
            .build();

    // Then: all optional fields reflect the configured values.
    assertEquals("PS4", collectorItem.getFormatOrPlatform());
    assertEquals(2018, collectorItem.getReleaseYear());
    assertTrue(collectorItem.isCompleteInBox());
    assertTrue(collectorItem.isLimitedEdition());
    assertEquals(79.99, collectorItem.getEstimatedValue(), DELTA);
  }

  @Test
  public void testBuilderRejectsInvalidInput() {
    // Blank title should be rejected.
    try {
      new MediaItemBuilder("   ", MediaCategory.MOVIE).build();
      fail("Expected IllegalArgumentException for blank title.");
    } catch (IllegalArgumentException expected) {
      assertTrue(expected.getMessage().contains("Title"));
    }

    // Null category should be rejected.
    try {
      new MediaItemBuilder("Inception", null).build();
      fail("Expected IllegalArgumentException for null category.");
    } catch (IllegalArgumentException expected) {
      assertTrue(expected.getMessage().contains("Category"));
    }

    // Negative estimated value should be rejected.
    try {
      new MediaItemBuilder("Dark Side of the Moon", MediaCategory.MUSIC)
          .estimatedValue(-10.0)
          .build();
      fail("Expected IllegalArgumentException for negative estimated value.");
    } catch (IllegalArgumentException expected) {
      assertTrue(expected.getMessage().contains("Estimated value"));
    }
  }

  @Test
  public void testNestedCollectionCountsAndTotalValue() {
    // Given: items organized into nested shelves.
    MediaItem game =
        new MediaItemBuilder("Elden Ring", MediaCategory.GAME)
            .formatOrPlatform("PS5")
            .estimatedValue(50.00)
            .build();
    MediaItem movie =
        new MediaItemBuilder("Dune: Part Two", MediaCategory.MOVIE)
            .formatOrPlatform("4K UHD")
            .estimatedValue(30.00)
            .build();
    MediaItem album =
        new MediaItemBuilder("Random Access Memories", MediaCategory.MUSIC)
            .formatOrPlatform("Vinyl LP")
            .estimatedValue(40.00)
            .build();

    MediaCollection gamesShelf = new MediaCollection("Games Shelf");
    gamesShelf.add(game);

    MediaCollection mediaShelf = new MediaCollection("Movies & Music");
    mediaShelf.add(movie);
    mediaShelf.add(album);

    MediaCollection mainArchive = new MediaCollection("Main Archive");
    mainArchive.add(gamesShelf);
    mainArchive.add(mediaShelf);

    // Then: Composite counts and totals aggregate accurately across nested levels.
    assertEquals(1, gamesShelf.getItemCount());
    assertEquals(2, mediaShelf.getItemCount());
    assertEquals(3, mainArchive.getItemCount());
    assertEquals(120.00, mainArchive.getTotalValue(), DELTA);
    assertTrue(mainArchive.display("").contains("Main Archive (3 items, $120.00)"));
  }

  @Test
  public void testCollectionAddRemoveAndSafetyRules() {
    // Given: a collection and one media item.
    MediaCollection shelf = new MediaCollection("Favorites");
    MediaItem item =
        new MediaItemBuilder("God of War", MediaCategory.GAME)
            .estimatedValue(25.00)
            .build();

    // When: adding the same item twice.
    shelf.add(item);
    shelf.add(item);

    // Then: the duplicate entry is ignored.
    assertEquals(1, shelf.getItemCount());

    // When: removing the item.
    shelf.remove(item);

    // Then: the collection is empty.
    assertEquals(0, shelf.getItemCount());
    assertEquals(0.0, shelf.getTotalValue(), DELTA);

    // Adding a collection to itself must be rejected.
    try {
      shelf.add(shelf);
      fail("Expected IllegalArgumentException when adding a collection to itself.");
    } catch (IllegalArgumentException expected) {
      assertTrue(expected.getMessage().contains("itself"));
    }

    // Adding an ancestor collection to a nested child must also be rejected.
    MediaCollection subShelf = new MediaCollection("Sub Shelf");
    shelf.add(subShelf);
    try {
      subShelf.add(shelf);
      fail("Expected IllegalArgumentException when creating an indirect cycle.");
    } catch (IllegalArgumentException expected) {
      assertTrue(expected.getMessage().contains("cycle"));
    }
  }

  @Test
  public void testFindByCategoryAcrossNestedCollections() {
    // Given: a root archive containing games, a movie, and music across nested shelves.
    MediaItem game1 = new MediaItemBuilder("Cyberpunk 2077", MediaCategory.GAME).build();
    MediaItem game2 = new MediaItemBuilder("Resident Evil 4", MediaCategory.GAME).build();
    MediaItem movie = new MediaItemBuilder("Blade Runner 2049", MediaCategory.MOVIE).build();
    MediaItem music = new MediaItemBuilder("Thriller", MediaCategory.MUSIC).build();

    MediaCollection actionShelf = new MediaCollection("Action Games");
    actionShelf.add(game1);
    actionShelf.add(game2);

    MediaCollection rootArchive = new MediaCollection("Root Archive");
    rootArchive.add(actionShelf);
    rootArchive.add(movie);
    rootArchive.add(music);

    // When: searching for GAME items from the root archive.
    List<MediaItem> foundGames = rootArchive.findByCategory(MediaCategory.GAME);

    // Then: both nested games are returned, excluding movies and music.
    assertEquals(2, foundGames.size());
    assertTrue(foundGames.contains(game1));
    assertTrue(foundGames.contains(game2));
  }
}