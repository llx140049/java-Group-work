package market;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;

/**
 * 渐变背景面板（组员2的界面小组件）。
 */
public class GradientPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final Color start;
    private final Color end;

    public GradientPanel(LayoutManager layout, Color start, Color end) {
        super(layout);
        this.start = start;
        this.end = end;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(0, 0, start, getWidth(), getHeight(), end));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
