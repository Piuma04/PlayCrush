package Animations;
import GUI.Drawable;
import Interfaces.LogicEntity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import javax.swing.ImageIcon;
import javax.swing.Icon;

public class AnimatorHint extends Thread implements Animator {

    private static final int _id = 4;

    protected AnimatorDriver manager;
    protected Drawable drawable;

    private int totalFrames = 10;
    //private int delay = 20;
    private int delay = 5;

    /**
     * Initializes the internal state of the animator.
     *
     * @param manager  The animation manager to which it will notify the end of the animation when appropriate.
     * @param drawable The animated cell.
     */
    public AnimatorHint(AnimatorDriver manager, Drawable drawable) {
        this.manager = manager;
        this.drawable = drawable;
    }

    @Override
    public void run() {
        bounce();
        //glow();
        manager.notifyEndAnimation(this);
    }

    public void glow() {
        Icon originalIcon = drawable.getIcon();

        BufferedImage bufferedImage = new BufferedImage(
                originalIcon.getIconWidth(),
                originalIcon.getIconHeight(),
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2d = bufferedImage.createGraphics();
        originalIcon.paintIcon(drawable, g2d, 0, 0);
        g2d.dispose();

        smoothFade(bufferedImage, 255, 0);
        smoothFade(bufferedImage, 0, 255);

        drawable.setIcon(originalIcon);
        drawable.repaint();
    }

    private void setAlpha(BufferedImage image, int alpha) {
        for (int i = 0; i < image.getHeight(); i++) {
            for (int j = 0; j < image.getWidth(); j++) {
                Color color = new Color(image.getRGB(j, i), true);
                int newAlpha = alpha;
                Color newColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), newAlpha);
                image.setRGB(j, i, newColor.getRGB());
            }
        }
    }
    
    private void smoothFade(BufferedImage image, int srcAlpha, int dstAlpha) {
        int currentFrame = 0;
        ImageIcon glowingIcon = new ImageIcon();
        while (currentFrame < totalFrames) {
            int alpha = srcAlpha + (int) ((dstAlpha - srcAlpha) * ((double) currentFrame / totalFrames));
            setAlpha(image, alpha);
            glowingIcon.setImage(image);
            drawable.setIcon(glowingIcon);
            drawable.repaint();
            try { sleep(delay); } catch (InterruptedException e) { e.printStackTrace();}
            currentFrame++;
        }
    }

    public void bounce() {
        final int bounceMagnitude = 16;

        int start_x = drawable.getX();
        int start_y = drawable.getY();
        moveTo(start_x, start_y - bounceMagnitude/2);
        moveTo(start_x, start_y + bounceMagnitude/2);
        moveTo(start_x, start_y);
    }

    public void moveTo(int pos_x_destination, int pos_y_destination) {
        int pos_x_actual = drawable.getX();
        int pos_y_actual = drawable.getY();
        
        int paso_en_x = 0;
        int paso_en_y = 0;
        int step = 1;
        
        if (pos_x_actual != pos_x_destination)
            paso_en_x = (pos_x_actual < pos_x_destination ? 1 : -1);
        
        if (pos_y_actual != pos_y_destination)
            paso_en_y = (pos_y_actual < pos_y_destination ? 1 : -1);

        while( (pos_x_actual != pos_x_destination) || (pos_y_actual != pos_y_destination)) {
            int dx = paso_en_x * step;
            int dy = paso_en_y * step;
            pos_x_actual += dx;
            pos_y_actual += dy;

            drawable.setLocation(pos_x_actual, pos_y_actual);
            drawable.repaint();
            try { sleep(delay); } catch (InterruptedException e) { e.printStackTrace(); }
        }
    }

    @Override
    public Drawable getDrawable() {
        return drawable;
    }

    @Override
    public void startAnimation() {
        this.start();
    }

    @Override
    public int id() {
        return _id;
    }

    public String toString() {
        LogicEntity log = drawable.getLogicalEntity();
        return "Hint(" + log.toString() + ")";
    }
}