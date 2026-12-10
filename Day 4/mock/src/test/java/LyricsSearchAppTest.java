import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;

class LyricsSearchAppTest {

    /*
     * Auftrag 2: Dummy
     *
     * A dummy is an object that is only passed in because a constructor or method
     * needs one. It does nothing and has no influence on the test.
     *
     * LyricsSearchApp needs a LyricsService in its constructor, but containsWord()
     * never uses it. So we give it a dummy, just so we can create the app.
     * Here the dummy is an unstubbed Mockito mock; a simple empty class or even
     * null would work too.
     */

    @Test
    void containsWordFindsWordWithDummyService() {
        // The dummy: only needed so the constructor gets a LyricsService.
        LyricsService dummyService = Mockito.mock(LyricsService.class);
        LyricsSearchApp app = new LyricsSearchApp(dummyService);

        // containsWord() only works with the text it gets, not with the service.
        boolean result = app.containsWord("night", "walking through the night");

        // "night" is in the lyrics, so the result must be true.
        assertTrue(result);

        // Proof that it really was a dummy: no method was ever called on it.
        verifyNoInteractions(dummyService);
    }

    @Test
    void containsWordReturnsFalseWithDummyService() {
        // Same dummy setup as above.
        LyricsService dummyService = Mockito.mock(LyricsService.class);
        LyricsSearchApp app = new LyricsSearchApp(dummyService);

        // "sun" does not appear in the lyrics.
        boolean result = app.containsWord("sun", "walking through the night");

        // So the result must be false.
        assertFalse(result);

        // The dummy was again not used at all.
        verifyNoInteractions(dummyService);
    }

    /*
     * Auftrag 2: Fake
     *
     * searchLyrics() really uses the LyricsService, which in real life would need
     * the internet. Instead we pass in FakeLyricsService, which answers from a map
     * in memory (see FakeLyricsService.java).
     */

    @Test
    void searchLyricsReturnsLyricsFromFakeService() {
        // Fill the fake with two songs, like a tiny lyrics website.
        FakeLyricsService fakeService = new FakeLyricsService();
        fakeService.addLyrics("Song A", "Artist A", "lyrics of song A");
        fakeService.addLyrics("Song B", "Artist B", "lyrics of song B");

        // The app doesn't know it's a fake; it just sees a LyricsService.
        LyricsSearchApp app = new LyricsSearchApp(fakeService);

        // Each search must return the lyrics of the song we asked for.
        // Using two songs makes sure the app passes song and artist on correctly
        // (this test caught the bug where the app always searched for the same song).
        assertEquals("lyrics of song A", app.searchLyrics("Song A", "Artist A"));
        assertEquals("lyrics of song B", app.searchLyrics("Song B", "Artist B"));
    }

    @Test
    void searchLyricsReturnsNullForUnknownSong() {
        // An empty fake: no songs stored.
        FakeLyricsService fakeService = new FakeLyricsService();
        LyricsSearchApp app = new LyricsSearchApp(fakeService);

        // A song that isn't in the fake gives back null ("not found").
        assertNull(app.searchLyrics("Unknown", "Nobody"));
    }
}
