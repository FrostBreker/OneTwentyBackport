package fr.frostbreker.onetwenty.jukebox;

/** What the mod asks from a jukebox. */
public interface JukeboxPlaying {
    boolean onetwenty$isPlaying();

    /** Called once per second during a song, and when it ends. Gives the ticks until the next call, 0 for none. */
    int onetwenty$playOn();
}
