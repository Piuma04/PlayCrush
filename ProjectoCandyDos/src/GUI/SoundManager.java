package GUI;

import VisualPlayers.SoundPlayer;

public class SoundManager {

    private static boolean bMuted = false;

    private static final SoundPlayer backgroundMusic = new SoundPlayer("ps/introMusic.wav");
    private static final SoundPlayer lostSound = new SoundPlayer("ps/ps2error.wav");

    private static final SoundPlayer explosion = new SoundPlayer("ps/move2.wav"); // new SoundPlayer("nam.wav");
    private static final SoundPlayer blockMove = new SoundPlayer("ps/move100.wav");
    private static final SoundPlayer entityMove = new SoundPlayer("ps/click.wav");

    public static void setMute(boolean muted) { bMuted = muted; if (bMuted) backgroundMusic.stop(); else backgroundMusic.loop(); }

    public static void loopBackgroundMusic() { if (!bMuted) backgroundMusic.loop(); }
    public static void stopBackgroundMusic() { backgroundMusic.stop(); }
    public static void gameOver() { if (!bMuted) lostSound.play(); }

    public static void blockMove() { if (!bMuted) blockMove.playNew(); }
    public static void entityMove() { if (!bMuted) entityMove.playNew(); }
    
    public static void explosion() { if (!bMuted) explosion.play(); }
}
