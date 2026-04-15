import javax.swing.*;
import java.awt.*;

class BackspaceIcon implements Icon {
    private final int w, h;
    BackspaceIcon(int w, int h) { this.w = w; this.h = h; }

    @Override public int getIconWidth()  { return w; }
    @Override public int getIconHeight() { return h; }

    @Override public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Arrow-head polygon (chevron shape of the ⌫ key)
        int[] px = { 6, 0, 6, w,  w };
        int[] py = { 0, h/2, h, h, 0 };
        g2.drawPolygon(px, py, 5);

        // X stroke inside
        int mx = (6 + w) / 2;
        int pad = h / 4;
        g2.drawLine(mx - pad, pad, mx + pad, h - pad);
        g2.drawLine(mx + pad, pad, mx - pad, h - pad);
        g2.dispose();
    }
}