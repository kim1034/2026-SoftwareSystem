package com.sadamda.view;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicOptionPaneUI;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.event.HierarchyEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * 앱 전체 안내 창(JOptionPane) 모양. 아이콘 없이 흰 바탕, 넉넉한 여백, 알약 모양 버튼.
 * 첫 번째(기본) 버튼은 진한 차콜, 나머지는 연한 베이지. UIManager 의 "OptionPaneUI" 로 등록한다 (Theme.installDefaults).
 */
public class ThemedOptionPaneUI extends BasicOptionPaneUI {

    public static ComponentUI createUI(JComponent c) {
        return new ThemedOptionPaneUI();
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        optionPane.setBackground(Theme.CARD);
        optionPane.setBorder(BorderFactory.createEmptyBorder(28, 36, 24, 36));
    }

    @Override
    protected Icon getIconForType(int messageType) {
        return null; // 경고·정보 아이콘 없이 글로만
    }

    @Override
    protected void installComponents() {
        super.installComponents();
        style(optionPane);
        // 안내 창 자체 바탕도 흰색으로
        optionPane.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && optionPane.isShowing()) {
                Window window = SwingUtilities.getWindowAncestor(optionPane);
                if (window instanceof JDialog dialog) {
                    dialog.getContentPane().setBackground(Theme.CARD);
                }
            }
        });
    }

    @Override
    protected Container createButtonArea() {
        Container area = super.createButtonArea();
        if (area instanceof JComponent c) {
            c.setBorder(BorderFactory.createEmptyBorder(24, 0, 0, 0));
        }
        if (area.getLayout() instanceof ButtonAreaLayout layout) {
            layout.setPadding(10);
            layout.setSyncAllWidths(false);
            layout.setCentersChildren(true);
        }
        return area;
    }

    /** 안의 패널은 투명하게, 글자는 본문 색, 버튼은 알약 모양으로. */
    private void style(Container parent) {
        boolean first = true;
        for (Component child : parent.getComponents()) {
            if (child instanceof JButton button) {
                pill(button, first);
                first = false;
            } else if (child instanceof JLabel label) {
                label.setForeground(Theme.TEXT);
                Font f = label.getFont();
                label.setFont(f.deriveFont(Font.PLAIN, f.getSize2D() + 1));
            } else if (child instanceof JScrollPane) {
                continue;
            }
            if (child instanceof JPanel panel) {
                panel.setOpaque(false);
            }
            if (child instanceof Container c && !(child instanceof AbstractButton)) {
                style(c);
            }
        }
    }

    /** 안내 창 버튼을 알약 모양으로 바꾼다. */
    static void pill(JButton button, boolean primary) {
        Color bg = primary ? Theme.PRIMARY : Theme.SECONDARY;
        button.setUI(new PillUI(bg));
        button.setForeground(primary ? Color.WHITE : Theme.TEXT);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setMnemonic(0);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Dimension d = button.getPreferredSize();
        button.setPreferredSize(new Dimension(Math.max(d.width, 84), d.height));
    }

    private static final class PillUI extends BasicButtonUI {
        private final Color background;

        PillUI(Color background) {
            this.background = background;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(Theme.pressedTone(background, b.getModel().isPressed(), b.getModel().isRollover()));
            g2.fill(new RoundRectangle2D.Float(0, 0, c.getWidth(), c.getHeight(), c.getHeight(), c.getHeight()));
            if (Theme.showFocus(c)) {
                Theme.paintRing(g2, c, b.getForeground());
            }
            g2.dispose();
            super.paint(g, c);
        }
    }
}
