package market;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * 圆角按钮（组员2的界面小组件）。
 */
public class AppButton extends JButton {
    private static final long serialVersionUID = 1L;

    private final Color normalFill;
    private final Color hoverFill;
    private final Color pressedFill;
    private final Color borderColor;
    private final Color foreground;
    private final Color disabledFill;
    private final int arc = 14;

    public AppButton(String text, Color normalFill, Color hoverFill, Color pressedFill,
                     Color borderColor, Color foreground, Color disabledFill) {
        super(text);
        this.normalFill = normalFill;
        this.hoverFill = hoverFill;
        this.pressedFill = pressedFill;
        this.borderColor = borderColor;
        this.foreground = foreground;
        this.disabledFill = disabledFill;
        setFont(UiTheme.font(14, Font.BOLD));
        setForeground(foreground);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setBorder(new EmptyBorder(7, 16, 7, 16));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color paint = normalFill;
        if (!isEnabled()) {
            paint = disabledFill;
        } else if (getModel().isPressed()) {
            paint = pressedFill;
        } else if (getModel().isRollover()) {
            paint = hoverFill;
        }
        g2.setColor(paint);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        }
        g2.dispose();
        if (isEnabled()) {
            setForeground(foreground);
        }
        super.paintComponent(g);
    }
}
