package GUI;

public interface GuiAnimable {

    public void animateMovement(Drawable drawable);
    public void animateChangeState(Drawable drawable);
    public void animateHint(Drawable drawable);
    public void playExplosionSound();
    public void deleteDrawable(Drawable drawable);
}