package market;

import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * 带提示文字的单行输入框（组员2的界面小组件）。
 */
public class HintTextField extends JTextField {
    private static final long serialVersionUID = 1L;

    private final String hint;

    public HintTextField(String hint, int columns) {
        super(columns);
        this.hint = hint;
        UiTheme.styleField(this);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (!getText().isEmpty() || isFocusOwner() || hint == null || hint.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(getFont());
        g2.setColor(new Color(0x9CA3AF));
        FontMetrics metrics = g2.getFontMetrics();
        int x = getInsets().left;
        int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
        g2.drawString(hint, x, y);
        g2.dispose();
    }
}
