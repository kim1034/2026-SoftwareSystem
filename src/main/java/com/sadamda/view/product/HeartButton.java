package com.sadamda.view.product;

import com.sadamda.view.Theme;

import javax.swing.JButton;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * 상품 사진 오른쪽 아래의 찜 하트 (UC-10 1a). 상품 목록 카드(ProductCard)와 홈 카드(ShopProductCard)가 함께 쓴다.
 * 찜하지 않았으면 흰 테두리 하트, 찜했으면 빨간 하트. 크기는 48px 정사각형으로 놓는다 (NFR-02).
 */
final class HeartButton extends JButton {
    private static final Color WISHED = new Color(0xE53935);

    static final int SIZE = 44;

    HeartButton() {
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public void updateUI() {
        setUI(new BasicButtonUI());
    }

    @Override
    protected void paintComponent(Graphics g) {
        // 홈 카드의 하트(HomeParts.HeartToggle)와 같은 모양: 가는 회색 선, 찜하면 같은 크기로 빨갛게 채운다
        Graphics2D g2 = Theme.smooth(g);
        float size = 22;
        Path2D heartShape = Theme.heart((getWidth() - size) / 2f, (getHeight() - size) / 2f + 1, size);
        if (isSelected()) {
            g2.setColor(Theme.WISHED);
            g2.fill(heartShape);
        }
        g2.setColor(isSelected() ? Theme.WISHED : getModel().isRollover() ? Theme.TEXT : Theme.HINT);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(heartShape);
        if (Theme.showFocus(this)) { // 키보드 사용자를 위한 테두리
            g2.setColor(Theme.TEXT);
            g2.setStroke(new BasicStroke(Theme.RING));
            g2.draw(new java.awt.geom.RoundRectangle2D.Float(2, 2, getWidth() - 5, getHeight() - 5, 10, 10));
        }
        g2.dispose();
    }
}
