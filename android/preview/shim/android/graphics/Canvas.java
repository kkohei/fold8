package android.graphics;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.NoninvertibleTransformException;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;

/** JVM stand-in for android.graphics.Canvas on top of Java2D (preview tool only). */
public class Canvas {
    private final Graphics2D g;
    private final int w, h;
    private final ArrayDeque<Object[]> stack = new ArrayDeque<>();

    public Canvas(Bitmap b) {
        g = b.img.createGraphics();
        w = b.getWidth();
        h = b.getHeight();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
    }

    public int getWidth() {
        return w;
    }

    public int getHeight() {
        return h;
    }

    public int save() {
        stack.push(new Object[]{g.getTransform(), g.getClip()});
        return stack.size();
    }

    public void restore() {
        Object[] s = stack.pop();
        g.setTransform((AffineTransform) s[0]);
        g.setClip((Shape) s[1]);
    }

    public void translate(float dx, float dy) {
        g.translate(dx, dy);
    }

    public void scale(float sx, float sy) {
        g.scale(sx, sy);
    }

    public void rotate(float deg) {
        g.rotate(Math.toRadians(deg));
    }

    public void rotate(float deg, float px, float py) {
        g.rotate(Math.toRadians(deg), px, py);
    }

    public void concat(Matrix m) {
        if (m != null) g.transform(m.t);
    }

    public boolean clipRect(RectF r) {
        g.clip(new Rectangle2D.Float(r.left, r.top, r.width(), r.height()));
        return true;
    }

    public boolean clipRect(float l, float t, float r, float b) {
        g.clip(new Rectangle2D.Float(l, t, r - l, b - t));
        return true;
    }

    public boolean clipPath(Path p) {
        g.clip(p.p);
        return true;
    }

    public boolean clipOutPath(Path p) {
        Shape cur = g.getClip();
        Area a = new Area(cur != null ? cur : everything());
        a.subtract(new Area(p.p));
        g.setClip(a);
        return true;
    }

    private Shape everything() {
        try {
            return g.getTransform().createInverse().createTransformedShape(new Rectangle2D.Float(-8, -8, w + 16, h + 16));
        } catch (NoninvertibleTransformException e) {
            return new Rectangle2D.Float(-1e6f, -1e6f, 2e6f, 2e6f);
        }
    }

    public void drawColor(int c) {
        Composite oc = g.getComposite();
        g.setComposite(AlphaComposite.SrcOver);
        g.setPaint(Color.awt(c));
        g.fill(everything());
        g.setComposite(oc);
    }

    private void apply(Paint p) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                (p.flags & Paint.ANTI_ALIAS_FLAG) != 0 ? RenderingHints.VALUE_ANTIALIAS_ON : RenderingHints.VALUE_ANTIALIAS_OFF);
        if (p.shader != null) {
            g.setPaint(p.shader.awt());
            g.setComposite(AlphaComposite.SrcOver.derive(p.getAlpha() / 255f));
        } else {
            g.setPaint(Color.awt(p.color));
            g.setComposite(AlphaComposite.SrcOver);
        }
        g.setStroke(stroke(p));
    }

    private static Stroke stroke(Paint p) {
        int cap = p.cap == Paint.Cap.ROUND ? BasicStroke.CAP_ROUND : (p.cap == Paint.Cap.SQUARE ? BasicStroke.CAP_SQUARE : BasicStroke.CAP_BUTT);
        return new BasicStroke(p.strokeWidth <= 0f ? 1f : p.strokeWidth, cap, BasicStroke.JOIN_MITER, 10f);
    }

    private void shape(Shape s, Paint p) {
        apply(p);
        if (p.style != Paint.Style.STROKE) g.fill(s);
        if (p.style != Paint.Style.FILL) g.draw(s);
    }

    public void drawRect(RectF r, Paint p) {
        shape(new Rectangle2D.Float(r.left, r.top, r.width(), r.height()), p);
    }

    public void drawRect(float l, float t, float r, float b, Paint p) {
        shape(new Rectangle2D.Float(l, t, r - l, b - t), p);
    }

    public void drawRoundRect(RectF r, float rx, float ry, Paint p) {
        shape(new RoundRectangle2D.Float(r.left, r.top, r.width(), r.height(), rx * 2, ry * 2), p);
    }

    public void drawCircle(float cx, float cy, float r, Paint p) {
        shape(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2), p);
    }

    public void drawOval(RectF r, Paint p) {
        shape(new Ellipse2D.Float(r.left, r.top, r.width(), r.height()), p);
    }

    public void drawPath(Path path, Paint p) {
        shape(path.p, p);
    }

    public void drawLine(float x0, float y0, float x1, float y1, Paint p) {
        apply(p);
        g.draw(new Line2D.Float(x0, y0, x1, y1));
    }

    public void drawText(String s, float x, float y, Paint p) {
        apply(p);
        p.drawText(g, s, x, y);
    }

    public void drawBitmap(Bitmap b, float x, float y, Paint p) {
        image(b.img, AffineTransform.getTranslateInstance(x, y), p);
    }

    public void drawBitmap(Bitmap b, Matrix m, Paint p) {
        image(b.img, m.t, p);
    }

    public void drawBitmap(Bitmap b, Rect src, RectF dst, Paint p) {
        BufferedImage img = src == null ? b.img : b.img.getSubimage(src.left, src.top, src.width(), src.height());
        AffineTransform t = new AffineTransform();
        t.translate(dst.left, dst.top);
        t.scale(dst.width() / img.getWidth(), dst.height() / img.getHeight());
        image(img, t, p);
    }

    private void image(BufferedImage img, AffineTransform t, Paint p) {
        Composite oc = g.getComposite();
        g.setComposite(AlphaComposite.SrcOver.derive(p == null ? 1f : p.getAlpha() / 255f));
        boolean filter = p == null || (p.flags & Paint.FILTER_BITMAP_FLAG) != 0;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                filter ? RenderingHints.VALUE_INTERPOLATION_BILINEAR : RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(img, t, null);
        g.setComposite(oc);
    }
}
