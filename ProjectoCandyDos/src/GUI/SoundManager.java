package GUI;

import VisualPlayers.SoundPlayer;

public class SoundManager {

    private static boolean bMuted = false;

    private final SoundPlayer backgroundMusic = new SoundPlayer("backgroundMusic.wav");
    private final SoundPlayer lostSound = new SoundPlayer("lost.wav");

    private final SoundPlayer blockMove = new SoundPlayer("blockMove.wav");
    private final SoundPlayer entityMove = new SoundPlayer("entityMove.wav");

    private final SoundPlayer explosion = new SoundPlayer("destroy.wav");
    private final SoundPlayer award = new SoundPlayer("award.wav");
    private final SoundPlayer bombExplosion = new SoundPlayer("bomb.wav");


    public void setMute(boolean muted) { bMuted = muted; if (bMuted) backgroundMusic.stop(); else backgroundMusic.loop(); }

    public void loopBackgroundMusic() { if (!bMuted) backgroundMusic.loop(); }
    public void stopBackgroundMusic() { backgroundMusic.stop(); }
    public void gameOver() { if (!bMuted) lostSound.play(); }

    public void blockMove() { if (!bMuted) blockMove.playNew(); }
    public void entityMove() { if (!bMuted) entityMove.playNew(); }
    
    public SoundPlayer getExplosionSound() { return bMuted ? null : explosion; }
    public void bombExplosion() { if (!bMuted) bombExplosion.play(); }
    public void win() { if (!bMuted) award.play(); }
}
