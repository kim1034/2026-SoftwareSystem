package com.sadamda.view;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.RoundRectangle2D;

/**
 * 앱 전체 스크롤 막대. 화살표 없이 얇고 둥근 손잡이만 그린다.
 * UIManager 의 "ScrollBarUI" 로 등록해 두어, 글씨 크기를 바꿔 UI 를 다시 깔아도 이 모양이 유지된다 (Theme.installDefaults).
 */
public class ThinScrollBarUI extends BasicScrollBarUI {
    public static final int THICKNESS = 10;
    private static final Color THUMB = new Color(0xD9D0C2);
    private static final Color THUMB_HOVER = new Color(0xBFB3A1);
    private static final Color THUMB_DRAG = new Color(0x9C8F7C);

    public static ComponentUI createUI(JComponent c) {
        return new ThinScrollBarUI();
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        scrollbar.setOpaque(false);
        if (scrollbar.getUnitIncrement() < 16) {
            scrollbar.setUnitIncrement(24);
        }
    }

    @Override
    protected void configureScrollBarColors() {
        thumbColor = THUMB;
        trackColor = new Color(0, 0, 0, 0);
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return hiddenButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return hiddenButton();
    }

    private static JButton hiddenButton() {
        JButton button = new JButton();
        Dimension zero = new Dimension(0, 0);
        button.setPreferredSize(zero);
        button.setMinimumSize(zero);
        button.setMaximumSize(zero);
        button.setFocusable(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        return button;
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        return scrollbar.getOrientation() == JScrollBar.VERTICAL
                ? new Dimension(THICKNESS, 48) : new Dimension(48, THICKNESS);
    }

    @Override
    protected Dimension getMinimumThumbSize() {
        return new Dimension(THICKNESS * 4, THICKNESS * 4);
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        // 트랙은 그리지 않는다 (배경이 그대로 보인다)
    }

    @Override
    protected void paintThumb(Graphics graphics, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g = Theme.smooth(graphics);
        g.setColor(isDragging ? THUMB_DRAG : isThumbRollover() ? THUMB_HOVER : THUMB);
        float inset = 2f;
        float w = r.width - inset * 2;
        float h = r.height - inset * 2;
        float arc = Math.min(w, h);
        g.fill(new RoundRectangle2D.Float(r.x + inset, r.y + inset, w, h, arc, arc));
        g.dispose();
    }
}
