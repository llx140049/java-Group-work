package market;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.text.JTextComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 组员2的界面主题：统一颜色、字体、按钮、输入框和弹窗样式。
 */
public final class UiTheme {
    public static final Color BACKGROUND = new Color(0xF3F6F7);
    public static final Color SURFACE = Color.WHITE;
    public static final Color PRIMARY = new Color(0x0F766E);
    public static final Color PRIMARY_DARK = new Color(0x115E59);
    public static final Color PRIMARY_HOVER = new Color(0x0D6A62);
    public static final Color PRIMARY_LIGHT = new Color(0xE3F2EE);
    public static final Color TEXT = new Color(0x1F2937);
    public static final Color TEXT_MUTED = new Color(0x6B7280);
    public static final Color BORDER = new Color(0xE2E8F0);
    public static final Color ROW_ALT = new Color(0xF8FAFC);
    public static final Color DANGER = new Color(0xDC2626);
    public static final Color PRICE = new Color(0xEA580C);

    public static final String FONT_FAMILY = pickFontFamily();

    private UiTheme() {
    }

    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception ignoredAgain) {
                // 使用 Swing 默认主题也可以正常运行。
            }
        }
        UIManager.put("OptionPane.messageFont", font(14, Font.PLAIN));
        UIManager.put("OptionPane.buttonFont", font(13, Font.PLAIN));
        UIManager.put("ToolTip.font", font(12, Font.PLAIN));
        UIManager.put("Label.font", font(14, Font.PLAIN));
        UIManager.put("Button.font", font(13, Font.PLAIN));
        UIManager.put("TextField.font", font(14, Font.PLAIN));
        UIManager.put("TextArea.font", font(14, Font.PLAIN));
        UIManager.put("ComboBox.font", font(14, Font.PLAIN));
        UIManager.put("Table.font", font(14, Font.PLAIN));
        UIManager.put("TableHeader.font", font(12, Font.BOLD));
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
    }

    public static Font font(int size, int style) {
        return new Font(FONT_FAMILY, style, size);
    }

    public static JLabel label(String text, int size, int style, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(size, style));
        label.setForeground(color);
        label.setOpaque(false);
        return label;
    }

    public static JTextField textField(int columns) {
        JTextField field = new JTextField(columns);
        styleField(field);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return field;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        styleField(field);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return field;
    }

    public static void styleField(JTextComponent field) {
        field.setFont(font(14, Font.PLAIN));
        field.setForeground(TEXT);
        field.setBackground(Color.WHITE);
        field.setCaretColor(PRIMARY_DARK);
        field.setSelectionColor(PRIMARY_LIGHT);
        field.setSelectedTextColor(TEXT);
        field.setBorder(fieldBorder(BORDER));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(fieldBorder(PRIMARY));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(fieldBorder(BORDER));
            }
        });
    }

    private static Border fieldBorder(Color color) {
        return new CompoundBorder(new LineBorder(color, 1, true),
                new EmptyBorder(8, 11, 8, 11));
    }

    public static JComboBox<String> comboBox(String[] items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(font(14, Font.PLAIN));
        box.setForeground(TEXT);
        box.setBackground(Color.WHITE);
        box.setFocusable(true);
        box.setBorder(new LineBorder(BORDER, 1, true));
        box.setMaximumRowCount(12);
        box.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                                                          int index, boolean isSelected,
                                                          boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                label.setFont(font(14, Font.PLAIN));
                label.setBorder(new EmptyBorder(7, 10, 7, 10));
                if (isSelected) {
                    label.setBackground(PRIMARY_LIGHT);
                    label.setForeground(PRIMARY_DARK);
                } else {
                    label.setBackground(Color.WHITE);
                    label.setForeground(TEXT);
                }
                return label;
            }
        });
        return box;
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(font(14, Font.PLAIN));
        area.setForeground(TEXT);
        area.setBackground(Color.WHITE);
        area.setCaretColor(PRIMARY_DARK);
        area.setSelectionColor(PRIMARY_LIGHT);
        area.setSelectedTextColor(TEXT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(10, 12, 10, 12));
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setBackground(Color.WHITE);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
    }

    public static AppButton primaryButton(String text) {
        return new AppButton(text, PRIMARY, PRIMARY_HOVER, PRIMARY_DARK,
                null, Color.WHITE, new Color(0xCBD5E1));
    }

    public static AppButton secondaryButton(String text) {
        return new AppButton(text, Color.WHITE, new Color(0xF1F5F9), new Color(0xE2E8F0),
                BORDER, TEXT, new Color(0xF1F5F9));
    }

    public static AppButton headerButton(String text) {
        return new AppButton(text, new Color(255, 255, 255, 34),
                new Color(255, 255, 255, 62), new Color(255, 255, 255, 82),
                null, Color.WHITE, new Color(255, 255, 255, 25));
    }

    public static JButton linkButton(String text) {
        JButton button = new JButton(text);
        button.setFont(font(13, Font.BOLD));
        button.setForeground(PRIMARY);
        button.setBackground(new Color(0, 0, 0, 0));
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(2, 2, 2, 2));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(PRIMARY_DARK);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(PRIMARY);
            }
        });
        return button;
    }

    public static Icon emptyIcon(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        Color line = new Color(0xA7B4C2);
        Color fill = new Color(0xF1F5F9);
        float stroke = Math.max(2f, size / 28f);
        g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        double x = size * 0.17;
        double y = size * 0.48;
        double width = size * 0.56;
        double height = size * 0.36;
        RoundRectangle2D box = new RoundRectangle2D.Double(
                x, y, width, height, size * 0.08, size * 0.08);
        g2.setColor(fill);
        g2.fill(box);
        g2.setColor(line);
        g2.draw(box);

        g2.drawLine((int) (size * 0.17), (int) (size * 0.48),
                (int) (size * 0.29), (int) (size * 0.38));
        g2.drawLine((int) (size * 0.29), (int) (size * 0.38),
                (int) (size * 0.62), (int) (size * 0.38));
        g2.drawLine((int) (size * 0.62), (int) (size * 0.38),
                (int) (size * 0.73), (int) (size * 0.48));

        double cx = size * 0.70;
        double cy = size * 0.34;
        double radius = size * 0.13;
        g2.setColor(new Color(0xFF, 0xFF, 0xFF, 235));
        g2.fillOval((int) (cx - radius), (int) (cy - radius),
                (int) (radius * 2), (int) (radius * 2));
        g2.setColor(line);
        g2.drawOval((int) (cx - radius), (int) (cy - radius),
                (int) (radius * 2), (int) (radius * 2));
        g2.drawLine((int) (cx + radius * 0.72), (int) (cy + radius * 0.72),
                (int) (cx + radius * 1.60), (int) (cy + radius * 1.60));
        g2.dispose();
        return new ImageIcon(image);
    }

    public static Image appIcon(int size) {
        return logoIcon(size, PRIMARY, Color.WHITE).getImage();
    }

    public static ImageIcon logoIcon(int size, Color background, Color foreground) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(background);
        float arc = size * 0.30f;
        g2.fill(new RoundRectangle2D.Float(0, 0, size, size, arc, arc));
        g2.setColor(foreground);
        g2.setFont(new Font(FONT_FAMILY, Font.BOLD, Math.max(10, (int) (size * 0.52))));
        FontMetrics metrics = g2.getFontMetrics();
        String glyph = "校";
        int x = (size - metrics.stringWidth(glyph)) / 2;
        int y = (size - metrics.getHeight()) / 2 + metrics.getAscent();
        g2.drawString(glyph, x, y);
        g2.dispose();
        return new ImageIcon(image);
    }

    public static String formatPrice(BigDecimal price) {
        if (price == null) {
            return "¥ --";
        }
        return "¥ " + new DecimalFormat("#,##0.00").format(price);
    }

    public static String formatPrice(double price) {
        if (!Double.isFinite(price)) {
            return "¥ --";
        }
        return "¥ " + new DecimalFormat("#,##0.00").format(price);
    }

    public static void showError(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private static String pickFontFamily() {
        String[] candidates = {
                "Microsoft YaHei UI", "Microsoft YaHei", "PingFang SC",
                "Noto Sans CJK SC", "Source Han Sans SC", "SimSun", "SansSerif"
        };
        try {
            Set<String> installed = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            for (String candidate : candidates) {
                if (installed.contains(candidate)) {
                    return candidate;
                }
            }
        } catch (Throwable ignored) {
            // 无图形环境时回退到逻辑字体。
        }
        return "SansSerif";
    }
}
