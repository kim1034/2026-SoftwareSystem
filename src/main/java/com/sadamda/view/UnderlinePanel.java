package com.sadamda.view;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.geom.RoundRectangle2D;

/**
 * 탭 줄. 고른 탭 밑에 밑줄을 그리고, 다른 탭을 고르면 밑줄이 옆으로 미끄러져 간다 (약 0.22초).
 * 상단 화면 메뉴와 상품 목록의 카테고리 탭이 함께 쓴다.
 */
public class UnderlinePanel extends JPanel {
    private static final int DURATION_MS = 220;

    private final Color color;
    private final int bar;
    private final int inset;
    private float x = -1;
    private float y;
    private float w;
    private float fromX;
    private float fromY;
    private float fromW;
    private Component target;
    private long start;
    private final Timer timer = new Timer(15, e -> step());

    /** @param inset 탭 양옆에서 밑줄을 줄이는 폭 */
    public UnderlinePanel(LayoutManager layout, Color color, int bar, int inset) {
        super(layout);
        this.color = color;
        this.bar = bar;
        this.inset = inset;
        setOpaque(false);
    }

    /** 밑줄을 tab 아래로 옮긴다. null 이면 밑줄을 숨긴다. */
    public void moveTo(Component tab) {
        if (tab == target && x >= 0) {
            return;
        }
        target = tab;
        if (tab == null) {
            x = -1;
            timer.stop();
            repaint();
            return;
        }
        if (x < 0 || !isShowing()) { // 처음이거나 안 보이는 중이면 바로 그 자리에
            SwingUtilities.invokeLater(this::snap);
            return;
        }
        fromX = x;
        fromY = y;
        fromW = w;
        start = System.currentTimeMillis();
        timer.start();
    }

    private float toX() {
        return target.getX() + inset;
    }

    private float toY() {
        return target.getY() + target.getHeight() - bar;
    }

    private float toW() {
        return target.getWidth() - inset * 2f;
    }

    private void snap() {
        if (target != null) {
            x = toX();
            y = toY();
            w = toW();
            repaint();
        }
    }

    private void step() {
        if (target == null) {
            timer.stop();
            return;
        }
        float t = Math.min(1f, (System.currentTimeMillis() - start) / (float) DURATION_MS);
        float ease = 1 - (1 - t) * (1 - t) * (1 - t);
        x = fromX + (toX() - fromX) * ease;
        y = fromY + (toY() - fromY) * ease;
        w = fromW + (toW() - fromW) * ease;
        if (t >= 1f) {
            timer.stop();
        }
        repaint();
    }

    @Override
    public void doLayout() {
        super.doLayout();
        if (target != null && !timer.isRunning() && x >= 0) {
            snap();
        }
    }

    @Override
    protected void paintChildren(Graphics g) {
        super.paintChildren(g);
        if (target != null && x >= 0) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(color);
            g2.fill(new RoundRectangle2D.Float(x, y, w, bar, bar, bar));
            g2.dispose();
        }
    }
}
