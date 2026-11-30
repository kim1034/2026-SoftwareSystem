package com.sadamda.view;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicCheckBoxUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicToggleButtonUI;
import javax.swing.text.JTextComponent;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.font.TextAttribute;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;

/**
 * 화면 공통 디자인: 색, 둥근 입력칸·버튼, 카드. 담당: 강준서
 * 글자 색은 배경 대비 4.5:1 이상 (NFR-01), 버튼은 높이 48px 이상 (NFR-02).
 * 글씨 크기 조절(UC-15) 때 updateComponentTreeUI 가 UI 를 다시 깔기 때문에, 모양은 updateUI 에서 지정한다.
 */
public final class Theme {
    // 아이보리·앤틱 골드·딥 차콜 톤.
    public static final Color PAGE = new Color(0xF7F4EE);      // 화면 배경: 웜 아이보리
    public static final Color CARD = Color.WHITE;
    public static final Color SOFT = new Color(0xF4F0E8);      // 사진 칸·카테고리 칸 배경
    public static final Color TEXT = new Color(0x1F1D1A);      // 흰 배경 대비 16.4:1
    public static final Color HINT = new Color(0x5C564E);      // 흰 배경 대비 7.2:1
    public static final Color LINE = new Color(0xE5DED2);      // 테두리 (글자 아님)
    public static final Color PRIMARY = new Color(0x2B2723);   // 딥 차콜. 흰 글씨 대비 14.7:1
    public static final Color SECONDARY = new Color(0xF1EBE0); // 연한 베이지. TEXT 글씨 대비 14:1
    public static final Color ERROR = new Color(0xC83E3B);     // 흰 배경 대비 5.3:1

    public static final Color GOLD = new Color(0xDFB042);        // 고른 알약·순위 뱃지. 위 글씨는 TEXT (8.5:1)
    public static final Color GOLD_TEXT = new Color(0x9A6D0F);   // 흰 배경 위 골드 글씨 (4.9:1)
    public static final Color GOLD_BORDER = new Color(0xD4A234); // 검색창·지금 메뉴 밑줄
    public static final Color BEIGE = new Color(0xEADFCF);       // [장바구니 담기] 버튼. TEXT 글씨 대비 12:1
    public static final Color OLIVE = GOLD;                      // 예전 올리브 자리. 브랜드 골드로 통일
    public static final Color PROMO_ROSE = new Color(0xF6E9E6);  // 홈 프로모션 카드
    public static final Color PROMO_OLIVE = new Color(0xF5ECD8); // 연한 골드 (브랜드 색)

    private static final float ARC = 14;
    private static final String INVALID = "Theme.invalid";
    /** 마우스를 올리거나 키보드로 왔을 때 그리는 테두리 굵기. 앱 전체에서 같다. */
    public static final float RING = 1.5f;

    /** 마지막 입력이 키보드였는지. 마우스로 누른 버튼에는 포커스 테두리를 그리지 않는다. */
    private static volatile boolean keyboardInput;
    private static boolean defaultsInstalled;

    private Theme() {
    }

    /**
     * 앱 전체 기본 모양: 얇은 스크롤 막대, 안내 창, 마우스/키보드 입력 추적. MainFrame 을 만들기 전에 한 번 부른다.
     */
    public static synchronized void installDefaults() {
        if (defaultsInstalled) {
            return;
        }
        defaultsInstalled = true;
        UIManager.put("ScrollBarUI", ThinScrollBarUI.class.getName());
        UIManager.put("ScrollBar.width", ThinScrollBarUI.THICKNESS);
        UIManager.put("OptionPaneUI", ThemedOptionPaneUI.class.getName());
        UIManager.put("OptionPane.background", CARD);
        // 버튼 글자 뒤의 "(Y)" 같은 단축키 표시를 없앤다
        UIManager.put("OptionPane.yesButtonText", "예");
        UIManager.put("OptionPane.noButtonText", "아니요");
        UIManager.put("OptionPane.okButtonText", "확인");
        UIManager.put("OptionPane.cancelButtonText", "취소");
        for (String key : new String[]{"yes", "no", "ok", "cancel"}) {
            UIManager.put("OptionPane." + key + "ButtonMnemonic", "0");
        }
        UIManager.put("Panel.background", CARD);
        UIManager.put("ToolTip.background", PRIMARY);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
        UIManager.put("ComboBoxUI", ThemedComboBoxUI.class.getName());
        UIManager.put("ComboBox.selectionBackground", SECONDARY);
        UIManager.put("PopupMenu.border", new PopupBorder());
        UIManager.put("PopupMenu.background", CARD);
        UIManager.put("MenuItem.background", CARD);
        UIManager.put("MenuItem.selectionBackground", SECONDARY);
        UIManager.put("MenuItem.selectionForeground", TEXT);
        UIManager.put("MenuItem.border", BorderFactory.createEmptyBorder(8, 14, 8, 24));
        UIManager.put("MenuItem.acceleratorForeground", HINT);
        UIManager.put("Spinner.border", new RoundBorder());
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("List.selectionBackground", SECONDARY);
        UIManager.put("List.selectionForeground", TEXT);
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
        UIManager.put("ToggleButton.focus", new Color(0, 0, 0, 0));
        UIManager.put("CheckBox.focus", new Color(0, 0, 0, 0));
        UIManager.put("Button.select", SECONDARY);
        UIManager.put("ToggleButton.select", SECONDARY);
        java.awt.Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            int id = event.getID();
            if (id == java.awt.event.KeyEvent.KEY_PRESSED) {
                keyboardInput = true;
            } else if (id == java.awt.event.MouseEvent.MOUSE_PRESSED) {
                keyboardInput = false;
            }
        }, java.awt.AWTEvent.KEY_EVENT_MASK | java.awt.AWTEvent.MOUSE_EVENT_MASK);
    }

    /**
     * 원티드 산스는 자리를 잴 때와 그릴 때의 글자 폭이 1~3px 다를 때가 있어, 글자가 "…"로 잘리지 않게 폭에 여유를 더한다.
     */
    public static java.awt.Dimension withSlack(java.awt.Dimension size, String text) {
        if (text == null || text.isEmpty() || text.startsWith("<html>")) {
            return size;
        }
        return new java.awt.Dimension(size.width + 2 + text.length() / 2, size.height);
    }

    /**
     * 앱 버튼 여백을 줄인다. 화면마다 따로 준 여백(setBorder)도 한꺼번에 작아지도록 버튼의 getInsets 에서 부른다.
     */
    public static Insets compact(Insets in) {
        return new Insets(Math.round(in.top * 0.6f), Math.round(in.left * 0.62f),
                Math.round(in.bottom * 0.6f), Math.round(in.right * 0.62f));
    }

    /** 키보드로 포커스가 와 있을 때만 true. 마우스로 누른 뒤에는 테두리를 그리지 않는다. */
    public static boolean showFocus(Component c) {
        return keyboardInput && c.isFocusOwner();
    }

    /** 누르거나 마우스를 올렸을 때 바탕색을 살짝만 바꾼다 (진한 덩어리가 튀지 않게). */
    public static Color pressedTone(Color base, boolean pressed, boolean rollover) {
        float amount = pressed ? 0.10f : rollover ? 0.05f : 0f;
        if (amount == 0f) {
            return base;
        }
        boolean dark = !isLight(base);
        Color toward = dark ? Color.WHITE : Color.BLACK;
        return new Color(
                Math.round(base.getRed() + (toward.getRed() - base.getRed()) * amount),
                Math.round(base.getGreen() + (toward.getGreen() - base.getGreen()) * amount),
                Math.round(base.getBlue() + (toward.getBlue() - base.getBlue()) * amount));
    }

    /** 알약 모양 버튼 안쪽의 포커스 테두리 (굵기 RING). */
    public static void paintRing(Graphics2D g2, Component c, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(RING));
        float arc = c.getHeight() - 6;
        g2.draw(new RoundRectangle2D.Float(3, 3, c.getWidth() - 6.5f, c.getHeight() - 6.5f, arc, arc));
    }

    /** 기본 글씨 크기의 scale 배 크기 라벨. 글씨 크기를 바꾸면 함께 바뀐다. */
    public static JLabel label(String text, float scale, int style, Color color) {
        JLabel label = new JLabel(text) {
            @Override
            public void updateUI() {
                super.updateUI();
                Font base = UIManager.getFont("Label.font");
                setFont(base.deriveFont(style, base.getSize2D() * scale));
            }

            @Override
            public java.awt.Dimension getPreferredSize() {
                return withSlack(super.getPreferredSize(), getText());
            }
        };
        label.setForeground(color);
        return label;
    }

    /** 입력 오류 문구. 오류가 없으면 빈 문자열이라 보이지 않는다. */
    public static JLabel errorLabel() {
        return label("", 1f, Font.PLAIN, ERROR);
    }

    /** 흰 바탕에 둥근 모서리를 그리는 카드. 내용은 addToCard 로 위에서 아래로 쌓는다. */
    public static JPanel card() {
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                g2.setColor(CARD);
                g2.fill(shape);
                g2.setColor(LINE);
                g2.draw(shape);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(40, 48, 40, 48));
        return card;
    }

    /** 카드 맨 아래에 한 줄을 추가한다. 카드 폭만큼 늘어난다. */
    public static void addToCard(JPanel card, JComponent component, int topGap) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = GridBagConstraints.RELATIVE; // 이전 줄 바로 아래
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(topGap, 0, 0, 0);
        card.add(component, c);
    }

    /**
     * 연한 회색 배경 가운데 위쪽에 카드를 둔 화면 내용.
     * 글씨를 키우거나 창이 작아도 모든 내용에 닿을 수 있게 스크롤을 둔다.
     */
    public static JScrollPane centeredPage(JPanel card) {
        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(PAGE);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.NORTH;
        c.weighty = 1; // 남는 공간은 아래로
        c.insets = new Insets(16, 16, 16, 16);
        page.add(card, c);

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    /** [이름표  오류 문구] 아래에 입력란. 오류 문구가 필요 없으면 error 는 null. */
    public static JPanel field(String label, JLabel error, JComponent input) {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        header.setOpaque(false);
        header.add(label(label, 1f, Font.BOLD, TEXT));
        if (error != null) {
            header.add(Box.createHorizontalStrut(16));
            header.add(error);
        }

        JPanel block = new JPanel(new BorderLayout(0, 8));
        block.setOpaque(false);
        block.add(header, BorderLayout.NORTH);
        block.add(input, BorderLayout.CENTER);
        return block;
    }

    /** 비어 있을 때 회색 안내 문구(hint)를 보여주는 둥근 입력칸. */
    public static JTextField textField(String hint) {
        JTextField field = new JTextField(20) {
            @Override
            public void updateUI() {
                super.updateUI();
                styleInput(this);
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                paintHint(this, g, hint);
            }
        };
        repaintOnFocus(field);
        return field;
    }

    /**
     * 여러 줄 입력칸 (예: 리뷰 내용). 둥근 테두리·안내 문구는 textField 와 같고, 폭에 맞춰 줄이 바뀐다.
     * Tab 은 글자 대신 다음 칸으로 이동한다 (키보드 사용자).
     */
    public static JTextArea textArea(String hint, int rows) {
        JTextArea area = new JTextArea(rows, 20) {
            @Override
            public void updateUI() {
                super.updateUI();
                styleInput(this);
                setLineWrap(true);
                setWrapStyleWord(true);
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                paintHint(this, g, hint);
            }
        };
        area.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
        area.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
        repaintOnFocus(area);
        return area;
    }

    public static JPasswordField passwordField(String hint) {
        JPasswordField field = new JPasswordField(20) {
            @Override
            public void updateUI() {
                super.updateUI();
                styleInput(this);
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                paintHint(this, g, hint);
            }
        };
        repaintOnFocus(field);
        return field;
    }

    /**
     * 둥근 테두리 드롭다운. 오른쪽에 가는 ∨, 펼친 목록은 흰 바탕에 여백 있는 줄.
     * macOS 기본 콤보박스는 글씨가 커져도 높이가 그대로라 글자가 잘려서, 기본 Swing 모양 위에 직접 그린다.
     */
    public static JComboBox<String> comboBox(String... items) {
        JComboBox<String> box = new JComboBox<>(items); // 모양은 ThemedComboBoxUI (installDefaults 에서 앱 전체에 등록)
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        repaintOnFocus(box);
        return box;
    }

    /** 입력칸·드롭다운의 둥근 테두리. */
    static AbstractBorder roundBorder() {
        return new RoundBorder();
    }

    /** 펼친 목록·메뉴의 테두리. */
    static AbstractBorder popupBorder() {
        return new PopupBorder();
    }

    /** 흰 바탕에 얇은 테두리를 두른 펼침 메뉴 (필터·정렬 등). */
    public static javax.swing.JPopupMenu popupMenu() {
        javax.swing.JPopupMenu menu = new javax.swing.JPopupMenu();
        menu.setBackground(CARD);
        menu.setBorder(new PopupBorder());
        return menu;
    }

    /** popupMenu 의 한 줄. 지금 고른 값이면 굵게, 마우스를 올리면 연한 베이지. */
    public static javax.swing.JMenuItem menuItem(String text, boolean current) {
        javax.swing.JMenuItem item = new javax.swing.JMenuItem(text) {
            @Override
            public void updateUI() {
                setUI(new javax.swing.plaf.basic.BasicMenuItemUI() {
                    @Override
                    protected void installDefaults() {
                        super.installDefaults();
                        selectionBackground = SECONDARY;
                        selectionForeground = TEXT;
                        acceleratorFont = menuItem.getFont();
                    }
                });
                Font base = UIManager.getFont("MenuItem.font");
                setFont(base.deriveFont(current ? Font.BOLD : Font.PLAIN));
            }
        };
        item.setBackground(CARD);
        item.setForeground(TEXT);
        item.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 28));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return item;
    }

    /** 펼친 목록 테두리: 얇은 선 + 위아래 여백. */
    private static final class PopupBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            g.setColor(LINE);
            g.drawRect(x, y, width - 1, height - 1);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 1, 6, 1);
        }
    }

    /** 주 버튼: 검정 바탕에 흰 글씨. */
    public static JButton primaryButton(String text) {
        return button(text, PRIMARY, Color.WHITE);
    }

    /** 보조 버튼: 연한 회색 바탕에 진한 글씨. */
    public static JButton secondaryButton(String text) {
        return button(text, SECONDARY, TEXT, null);
    }

    /** 보조 버튼과 같고, [글씨 크기]와 상관없이 본문 글씨를 baseSize(px)로 보고 그린다 (상단 메뉴의 [글씨 크기] 등). */
    public static JButton secondaryButton(String text, float baseSize) {
        return button(text, SECONDARY, TEXT, baseSize);
    }

    /** 바탕색·글씨색을 직접 정한 알약 버튼 (예: 상품 상세의 [AI로 입어보기], [장바구니 담기]). */
    public static JButton filledButton(String text, Color background, Color foreground) {
        return button(text, background, foreground, null);
    }

    private static JButton button(String text, Color background, Color foreground) {
        return button(text, background, foreground, null);
    }

    /** fixedBaseSize 가 null 이면 [글씨 크기]를 따른다. */
    private static JButton button(String text, Color background, Color foreground, Float fixedBaseSize) {
        JButton button = new JButton(text) {
            @Override
            public void updateUI() {
                setUI(new BasicButtonUI());
                // 버튼 글씨는 본문보다 1px 크게
                Font base = UIManager.getFont("Button.font");
                float size = fixedBaseSize == null ? base.getSize2D() : fixedBaseSize;
                setFont(base.deriveFont(Font.BOLD, size));
            }

            @Override
            public Insets getInsets() {
                return compact(super.getInsets());
            }

            @Override
            public java.awt.Dimension getPreferredSize() {
                return withSlack(super.getPreferredSize(), getText());
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                if (!isEnabled()) {
                    paintDisabled(this, g2);
                    return;
                }
                g2.setColor(pressedTone(background, getModel().isPressed(), getModel().isRollover()));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight())); // 알약 모양
                g2.dispose();
                super.paintComponent(g);
                paintFocusRing(this, g);
            }
        };
        button.setForeground(foreground);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setBorder(BorderFactory.createEmptyBorder(12, 32, 12, 32));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /**
     * 밑줄 있는 글자 링크 버튼 (예: 비밀번호 찾기). 누르는 영역은 48px 이상 (NFR-02).
     * 흑백 톤이라 색으로는 본문과 구별되지 않아서 밑줄로 링크임을 알린다.
     */
    public static JButton linkButton(String text) {
        JButton button = new JButton(text) {
            @Override
            public void updateUI() {
                setUI(new BasicButtonUI());
                Font base = UIManager.getFont("Button.font");
                setFont(base.deriveFont(Map.of(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON)));
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                paintFocusRing(this, g);
            }
        };
        button.setForeground(PRIMARY);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /** 밑줄 없는 글자 버튼 (예: [← 상품 목록으로]). 회색 글씨, 마우스를 올리면 진해진다. */
    public static JButton plainLink(String text) {
        JButton button = new JButton(text) {
            @Override
            public void updateUI() {
                setUI(new BasicButtonUI());
                setFont(UIManager.getFont("Button.font").deriveFont(Font.PLAIN));
            }
        };
        button.setForeground(HINT);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setRequestFocusEnabled(false);
        button.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 8));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.getModel().addChangeListener(e -> button.setForeground(button.getModel().isRollover() ? TEXT : HINT));
        return button;
    }

    /**
     * 여러 개 중 하나를 고르는 알약 모양 버튼 (예: 상품 카테고리). 고른 것은 검정, 나머지는 연한 회색.
     * ButtonGroup 으로 묶어 하나만 선택되게 쓴다. 높이 48px 이상 (NFR-02).
     */
    public static JToggleButton chip(String text) {
        return chip(text, false, PRIMARY);
    }

    /** 고르지 않았을 때 흰 바탕에 테두리만 있는 칩 (상품 상세의 사이즈·색상). 품절 칩보다 테두리와 글씨가 진하다. */
    public static JToggleButton outlineChip(String text) {
        return chip(text, true, PRIMARY);
    }

    /**
     * outlineChip 과 같고, 고르면 selectedFill 로 채운다 (상품 상세의 색상 칩을 그 색으로). null 이면 검정.
     * 글씨는 채운 색 위에서 더 잘 보이는 쪽(흰색·검정)으로 바꾸고, 밝은 색이면 흰 바탕과 구분되게 테두리를 둔다.
     */
    public static JToggleButton outlineChip(String text, Color selectedFill) {
        return chip(text, true, selectedFill == null ? PRIMARY : selectedFill);
    }

    /** 밝은 색인지 (상대 휘도 0.4 초과). 그 위의 글씨는 검정으로 쓴다. */
    private static boolean isLight(Color color) {
        double[] rgb = {color.getRed() / 255.0, color.getGreen() / 255.0, color.getBlue() / 255.0};
        for (int i = 0; i < 3; i++) {
            rgb[i] = rgb[i] <= 0.03928 ? rgb[i] / 12.92 : Math.pow((rgb[i] + 0.055) / 1.055, 2.4);
        }
        return 0.2126 * rgb[0] + 0.7152 * rgb[1] + 0.0722 * rgb[2] > 0.4;
    }

    private static JToggleButton chip(String text, boolean outline, Color selectedFill) {
        Color selectedText = isLight(selectedFill) ? TEXT : Color.WHITE;
        JToggleButton chip = new JToggleButton(text) {
            @Override
            public void updateUI() {
                setUI(new BasicToggleButtonUI());
                Font base = UIManager.getFont("Button.font");
                setFont(base.deriveFont(Font.BOLD, base.getSize2D()));
            }

            @Override
            public Insets getInsets() {
                return compact(super.getInsets());
            }

            @Override
            public java.awt.Dimension getPreferredSize() {
                return withSlack(super.getPreferredSize(), getText());
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                if (!isEnabled()) {
                    paintDisabled(this, g2); // 고를 수 없음 (예: 품절)
                    return;
                }
                RoundRectangle2D pill = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1,
                        getHeight(), getHeight());
                g2.setColor(isSelected() ? selectedFill : outline ? CARD : SECONDARY);
                g2.fill(pill);
                if (outline && isSelected() && isLight(selectedFill)) {
                    // 화이트·아이보리처럼 밝은 색을 골랐을 때도 고르지 않은 칩과 구분되게 진한 테두리
                    g2.setColor(PRIMARY);
                    g2.setStroke(new BasicStroke(RING));
                    g2.draw(new RoundRectangle2D.Float(1f, 1f, getWidth() - 2, getHeight() - 2,
                            getHeight() - 1, getHeight() - 1));
                } else if (outline && !isSelected()) {
                    g2.setColor(HINT);
                    g2.draw(pill);
                }
                g2.dispose();
                super.paintComponent(g);
                paintFocusRing(this, g);
            }
        };
        chip.setForeground(TEXT);
        chip.addItemListener(e -> chip.setForeground(chip.isSelected() ? selectedText : TEXT));
        chip.setContentAreaFilled(false);
        chip.setFocusPainted(false);
        chip.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return chip;
    }

    /** 글씨 크기에 맞춰 커지는 체크박스. macOS 기본 체크박스는 너무 작다 (NFR-02). */
    public static JCheckBox checkBox(String text) {
        JCheckBox box = new JCheckBox(text) {
            @Override
            public void updateUI() {
                setUI(new BasicCheckBoxUI());
                setFont(UIManager.getFont("Label.font").deriveFont(Font.PLAIN)); // 본문과 같은 크기, [글씨 크기]를 따른다
            }
        };
        box.setIcon(new CheckIcon(box, false));
        box.setSelectedIcon(new CheckIcon(box, true));
        box.setIconTextGap(12);
        box.setOpaque(false);
        box.setForeground(TEXT);
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return box;
    }

    /**
     * 비밀번호 칸 오른쪽에 [보기]/[숨기기] 버튼을 붙인다. 입력한 글자를 확인해 오타를 줄인다.
     * 두 버튼을 CardLayout 으로 겹쳐 두어, 글자가 바뀌어도 버튼 폭(=입력칸 폭)이 흔들리지 않는다.
     */
    public static JPanel passwordWithToggle(JPasswordField field) {
        char hiddenEchoChar = field.getEchoChar();
        CardLayout toggleCards = new CardLayout();
        JPanel toggle = new JPanel(toggleCards);
        toggle.setOpaque(false);

        JButton showButton = linkButton("보기");
        JButton hideButton = linkButton("숨기기");
        showButton.addActionListener(e -> {
            field.setEchoChar((char) 0);
            toggleCards.show(toggle, "hide");
            hideButton.requestFocusInWindow(); // 키보드로 누른 경우 포커스를 이어 준다.
        });
        hideButton.addActionListener(e -> {
            field.setEchoChar(hiddenEchoChar);
            toggleCards.show(toggle, "show");
            showButton.requestFocusInWindow();
        });
        toggle.add(showButton, "show");
        toggle.add(hideButton, "hide");

        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.add(field, BorderLayout.CENTER);
        row.add(toggle, BorderLayout.EAST);
        return row;
    }

    /**
     * 입력칸을 "틀림" 상태로 표시하거나 해제한다. 틀린 칸은 테두리가 빨갛게 된다.
     * 오류 문구(errorLabel)와 함께 쓴다. 색만으로 알리지 않기 위해서다.
     */
    public static void setInvalid(JComponent input, boolean invalid) {
        input.putClientProperty(INVALID, invalid);
        input.repaint();
    }

    /**
     * 누를 수 없는 알약 버튼: 흰 바탕 + 테두리 + 회색 글씨. 기본 흐린 글씨는 대비가 부족해 직접 그린다 (NFR-01).
     * g2 는 여기서 dispose 한다.
     */
    private static void paintDisabled(AbstractButton button, Graphics2D g2) {
        RoundRectangle2D pill = new RoundRectangle2D.Float(0.5f, 0.5f, button.getWidth() - 1, button.getHeight() - 1,
                button.getHeight(), button.getHeight());
        g2.setColor(CARD);
        g2.fill(pill);
        g2.setColor(LINE);
        g2.draw(pill);
        g2.setColor(HINT);
        g2.setFont(button.getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(button.getText(), (button.getWidth() - fm.stringWidth(button.getText())) / 2,
                (button.getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }

    /**
     * 키보드로 포커스가 왔을 때 버튼 안쪽에 글자색 테두리를 그린다.
     * 글자색은 배경 대비 4.5:1 이상이라 테두리도 잘 보인다.
     */
    private static void paintFocusRing(AbstractButton button, Graphics g) {
        if (!showFocus(button)) {
            return;
        }
        Graphics2D g2 = smooth(g);
        paintRing(g2, button, button.getForeground());
        g2.dispose();
    }

    private static void styleInput(JTextComponent field) {
        field.setBorder(new RoundBorder());
        field.setBackground(CARD);
        field.setForeground(TEXT);
    }

    /** 테두리 색이 포커스에 따라 바뀌므로 포커스가 바뀌면 다시 그린다. */
    private static void repaintOnFocus(Component c) {
        c.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                c.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                c.repaint();
            }
        });
    }

    private static void paintHint(JTextComponent field, Graphics g, String hint) {
        if (field.getDocument().getLength() > 0) {
            return;
        }
        Graphics2D g2 = smooth(g);
        g2.setColor(HINT);
        g2.setFont(field.getFont());
        Insets in = field.getInsets();
        FontMetrics fm = g2.getFontMetrics();
        int y = in.top + (field.getHeight() - in.top - in.bottom - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(hint, in.left, y);
        g2.dispose();
    }

    /** 찜 하트 모양. (x, y) 에서 size 정사각형 안에 둥글고 통통한 하트를 그린다. */
    public static Path2D heart(float x, float y, float size) {
        float[][] p = {
                {0.50f, 0.88f},
                {0.50f, 0.88f, 0.06f, 0.62f, 0.06f, 0.35f},
                {0.06f, 0.19f, 0.18f, 0.09f, 0.31f, 0.09f},
                {0.40f, 0.09f, 0.47f, 0.14f, 0.50f, 0.22f},
                {0.53f, 0.14f, 0.60f, 0.09f, 0.69f, 0.09f},
                {0.82f, 0.09f, 0.94f, 0.19f, 0.94f, 0.35f},
                {0.94f, 0.62f, 0.50f, 0.88f, 0.50f, 0.88f}};
        Path2D path = new Path2D.Float();
        path.moveTo(x + p[0][0] * size, y + p[0][1] * size);
        for (int i = 1; i < p.length; i++) {
            path.curveTo(x + p[i][0] * size, y + p[i][1] * size, x + p[i][2] * size, y + p[i][3] * size,
                    x + p[i][4] * size, y + p[i][5] * size);
        }
        path.closePath();
        return path;
    }

    /** 찜 하트 색 (찜했을 때). */
    public static final Color WISHED = new Color(0xE0483E);

    /** 안티앨리어싱을 켠 Graphics 복사본. 다 쓰면 dispose 한다. */
    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    /** 둥근 테두리. 틀린 칸이면 빨간색, 포커스가 있으면 검정으로 굵게 그린다. */
    private static final class RoundBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = smooth(g);
            boolean invalid = c instanceof JComponent jc && Boolean.TRUE.equals(jc.getClientProperty(INVALID));
            boolean focused = c.hasFocus();
            g2.setColor(invalid ? ERROR : focused ? PRIMARY : LINE);
            g2.setStroke(new BasicStroke(invalid || focused ? RING : 1f));
            g2.draw(new RoundRectangle2D.Float(x + 1, y + 1, width - 2, height - 2, ARC, ARC));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(12, 16, 12, 16);
        }
    }

    /** 체크박스 네모. 크기는 글씨 크기를 따른다. */
    private record CheckIcon(JCheckBox box, boolean checked) implements Icon {
        @Override
        public int getIconWidth() {
            return Math.round(box.getFont().getSize2D() * 1.3f);
        }

        @Override
        public int getIconHeight() {
            return getIconWidth();
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            int s = getIconWidth();
            Graphics2D g2 = smooth(g);
            RoundRectangle2D square = new RoundRectangle2D.Float(x + 1, y + 1, s - 2, s - 2, 8, 8);
            if (checked) {
                g2.setColor(PRIMARY);
                g2.fill(square);
                Path2D check = new Path2D.Float();
                check.moveTo(x + s * 0.25, y + s * 0.52);
                check.lineTo(x + s * 0.43, y + s * 0.70);
                check.lineTo(x + s * 0.76, y + s * 0.32);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(s / 9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(check);
            } else {
                g2.setColor(CARD);
                g2.fill(square);
                g2.setColor(HINT);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(square);
            }
            g2.dispose();
        }
    }
}
