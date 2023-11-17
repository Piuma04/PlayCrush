package GUI;

import VisualPlayers.SoundPlayer;

public class SoundManager {

    private static boolean bMuted = false;

    private final SoundPlayer backgroundMusic = new SoundPlayer("ps/introMusic.wav");
    private final SoundPlayer lostSound = new SoundPlayer("ps/ps2error.wav");

    private final SoundPlayer blockMove = new SoundPlayer("ps/move100.wav");
    private final SoundPlayer entityMove = new SoundPlayer("ps/click.wav");

    private final SoundPlayer explosion = new SoundPlayer("ps/move2.wav"); // new SoundPlayer("nam.wav");
    private final SoundPlayer bombExplosion = new SoundPlayer("expsound.wav");


    public void setMute(boolean muted) { bMuted = muted; if (bMuted) backgroundMusic.stop(); else backgroundMusic.loop(); }

    public void loopBackgroundMusic() { if (!bMuted) backgroundMusic.loop(); }
    public void stopBackgroundMusic() { backgroundMusic.stop(); }
    public void gameOver() { if (!bMuted) lostSound.play(); }

    public void blockMove() { if (!bMuted) blockMove.playNew(); }
    public void entityMove() { if (!bMuted) entityMove.playNew(); }
    
    public SoundPlayer getExplosionSound() { return bMuted ? null : explosion; }
    public void bombExplosion() { if (!bMuted) bombExplosion.play(); }
}
