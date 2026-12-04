package android.graphics;

import java.awt.image.BufferedImage;

public final class Bitmap {
    public enum Config { ALPHA_8, RGB_565, ARGB_8888, HARDWARE }

    public final BufferedImage img;

    private Bitmap(BufferedImage img) {
        this.img = img;
    }

    /** Preview tool only. */
    public static Bitmap wrap(BufferedImage img) {
        if (img.getType() != BufferedImage.TYPE_INT_ARGB) {
            BufferedImage c = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g = c.createGraphics();
            g.drawImage(img, 0, 0, null);
            g.dispose();
            img = c;
        }
        return new Bitmap(img);
    }

    public static Bitmap createBitmap(int w, int h, Config config) {
        return new Bitmap(new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB));
    }

    public int getWidth() {
        return img.getWidth();
    }

    public int getHeight() {
        return img.getHeight();
    }
}
