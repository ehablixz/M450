public class LyricsSearchApp {
    private final LyricsService lyricsService;

    public LyricsSearchApp(LyricsService lyricsService) {
        this.lyricsService = lyricsService;
    }

    public String searchLyrics(String song, String artist) {
        String lyrics = lyricsService.search(song, artist);
        return lyrics;
    }

    public boolean containsWord(String word, String lyrics) {
        return lyrics.contains(word);
    }
}
