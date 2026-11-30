package com.sadamda.view;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.UIManager;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * 앱 전체 드롭다운 모양: 흰 둥근 칸, 오른쪽 가는 ∨, 펼친 목록은 여백 있는 줄에 연한 베이지 선택.
 * UIManager 의 "ComboBoxUI" 로 등록해 안내 창 속 드롭다운(글씨 크기 고르기 등)도 같은 모양이 된다.
 */
public class ThemedComboBoxUI extends BasicComboBoxUI {

    public static ComponentUI createUI(JComponent c) {
        return new ThemedComboBoxUI();
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        comboBox.setBorder(Theme.roundBorder());
        comboBox.setBackground(Theme.CARD);
        comboBox.setForeground(Theme.TEXT);
        comboBox.setOpaque(false);
        Font base = UIManager.getFont("ComboBox.font");
        comboBox.setFont(base.deriveFont(Font.PLAIN));
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, selected, false);
                l.setBorder(index < 0 ? BorderFactory.createEmptyBorder(0, 2, 0, 0)
                        : BorderFactory.createEmptyBorder(9, 14, 9, 14));
                l.setBackground(index >= 0 && selected ? Theme.SECONDARY : Theme.CARD);
                l.setForeground(Theme.TEXT);
                l.setOpaque(index >= 0);
                return l;
            }
        });
    }

    @Override
    protected JButton createArrowButton() {
        JButton arrow = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                float size = 4.5f;
                float cx = getWidth() / 2f - 4;
                float cy = getHeight() / 2f;
                Path2D chevron = new Path2D.Float();
                chevron.moveTo(cx - size, cy - size / 2);
                chevron.lineTo(cx, cy + size / 2);
                chevron.lineTo(cx + size, cy - size / 2);
                g2.setColor(Theme.HINT);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(chevron);
                g2.dispose();
            }
        };
        arrow.setContentAreaFilled(false);
        arrow.setBorderPainted(false);
        arrow.setFocusable(false);
        arrow.setOpaque(false);
        arrow.setPreferredSize(new Dimension(32, 32));
        return arrow;
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(Theme.CARD);
        g2.fill(new RoundRectangle2D.Float(1, 1, c.getWidth() - 2, c.getHeight() - 2, 14, 14));
        g2.dispose();
        super.paint(g, c);
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        // 바탕은 위에서 그린 흰 칸 그대로
    }

    @Override
    protected ComboPopup createPopup() {
        BasicComboPopup popup = new BasicComboPopup(comboBox);
        popup.setBorder(Theme.popupBorder());
        popup.getList().setSelectionBackground(Theme.SECONDARY);
        popup.getList().setSelectionForeground(Theme.TEXT);
        return popup;
    }
}
