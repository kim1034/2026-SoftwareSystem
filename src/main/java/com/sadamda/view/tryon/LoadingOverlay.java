package com.sadamda.view.tryon;

import com.sadamda.view.Theme;

import javax.swing.JComponent;
import javax.swing.Timer;
import javax.swing.UIManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * 그림을 만드는 동안 큰 그림 칸 위에 덮는 안내. 흐린 흰 막 위 가운데에 흰 카드,
 * 그 안에 골드 원이 돌고 아래에 짧은 문구와 작은 회색 안내를 둔다. 보이지 않을 때는 돌지 않는다.
 */
final class LoadingOverlay extends JComponent {
    private final Timer timer = new Timer(16, e -> repaint());
    private String message = " ";
    private String detail = " ";
    private long start;

    LoadingOverlay() {
        setOpaque(false);
        setVisible(false);
    }

    /** 안내를 보이고 돌기 시작한다. */
    void start(String message, String detail) {
        this.message = message;
        this.detail = detail;
        start = System.currentTimeMillis();
        setVisible(true);
        timer.start();
    }

    void stop() {
        timer.stop();
        setVisible(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Theme.smooth(graphics);
        int w = getWidth();
        int h = getHeight();
        g.setColor(new Color(255, 255, 255, 150));
        g.fill(new RoundRectangle2D.Float(0, 0, w, h, 28, 28));

        Font base = UIManager.getFont("Label.font");
        Font titleFont = base.deriveFont(Font.BOLD, base.getSize2D() * 1.05f);
        Font detailFont = base.deriveFont(Font.PLAIN, base.getSize2D() * 0.85f);
        FontMetrics tm = g.getFontMetrics(titleFont);
        FontMetrics dm = g.getFontMetrics(detailFont);
        int ring = 44;
        int cardW = Math.max(tm.stringWidth(message), dm.stringWidth(detail)) + 64;
        int cardH = 28 + ring + 20 + tm.getHeight() + 4 + dm.getHeight() + 26;
        int cx = (w - cardW) / 2;
        int cy = (h - cardH) / 2;
        g.setColor(new Color(0, 0, 0, 18));
        g.fill(new RoundRectangle2D.Float(cx, cy + 4, cardW, cardH, 24, 24));
        g.setColor(Theme.CARD);
        g.fill(new RoundRectangle2D.Float(cx, cy, cardW, cardH, 24, 24));

        // 돌아가는 골드 원: 연한 바탕 원 위에 길이가 늘었다 줄었다 하는 호
        float rx = (w - ring) / 2f;
        float ry = cy + 28;
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(Theme.SECONDARY);
        g.draw(new Ellipse2D.Float(rx, ry, ring, ring));
        double t = (System.currentTimeMillis() - start) / 1000.0;
        double angle = -(t * 300) % 360;
        double extent = 70 + 140 * (0.5 + 0.5 * Math.sin(t * 2.4));
        g.setColor(Theme.GOLD_BORDER);
        g.draw(new Arc2D.Double(rx, ry, ring, ring, angle, extent, Arc2D.OPEN));

        int y = (int) (ry + ring + 20);
        g.setFont(titleFont);
        g.setColor(Theme.TEXT);
        g.drawString(message, (w - tm.stringWidth(message)) / 2, y + tm.getAscent());
        y += tm.getHeight() + 4;
        g.setFont(detailFont);
        g.setColor(Theme.HINT);
        g.drawString(detail, (w - dm.stringWidth(detail)) / 2, y + dm.getAscent());
        g.dispose();
    }
}
