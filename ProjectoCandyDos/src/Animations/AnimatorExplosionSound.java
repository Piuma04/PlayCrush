package Animations;

import GUI.Drawable;
import GUI.SoundManager;
import VisualPlayers.SoundPlayer;

public class AnimatorExplosionSound implements Animator {

    private static final int _id = 3;

    protected AnimatorDriver manager;
    private SoundPlayer sound;

    public AnimatorExplosionSound(AnimatorDriver manager) { this.manager = manager; }

    @Override public Drawable getDrawable() { return null; }
    @Override public void startAnimation() {
        SoundManager.explosion();
        manager.notifyEndAnimation(this);
    }
    @Override public final int id() { return _id; }
    public String toString()  { return "Sound(" + sound.toString() + ")"; }
}
