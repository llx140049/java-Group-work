package market;

import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * 商品详情弹窗（组员2负责）。
 *
 * 展示组员3的 Goods 实体中的字段，不在界面层读写文件。
 */
public class GoodsDetailDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private final Goods goods;

    public GoodsDetailDialog(JFrame owner, Goods goods) {
        super(owner, "商品详情", true);
        this.goods = goods;

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setIconImage(UiTheme.appIcon(32));
        setMinimumSize(new Dimension(560, 500));
        setSize(620, 580);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiTheme.SURFACE);
        root.setBorder(new EmptyBorder(24, 24, 22, 24));
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildContent(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);
        setContentPane(root);

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close-detail");
        getRootPane().getActionMap().put("close-detail", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private JComponent buildHeader() {
        RoundedPanel header = new RoundedPanel(new BorderLayout(), new Color(0xF2FAF7),
                16, UiTheme.PRIMARY_LIGHT);
        header.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel category = UiTheme.label("分类 · " + safe(goods.getCategory()), 12, Font.BOLD,
                UiTheme.PRIMARY);
        category.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(category);
        content.add(Box.createVerticalStrut(8));

        JTextArea nameArea = new JTextArea(safe(goods.getName()));
        nameArea.setEditable(false);
        nameArea.setFocusable(false);
        nameArea.setOpaque(false);
        nameArea.setFont(UiTheme.font(22, Font.BOLD));
        nameArea.setForeground(UiTheme.TEXT);
        nameArea.setLineWrap(true);
        nameArea.setWrapStyleWord(true);
        nameArea.setBorder(new EmptyBorder(0, 0, 0, 0));
        nameArea.setRows(2);
        nameArea.setPreferredSize(new Dimension(510, 62));
        nameArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        nameArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        nameArea.setToolTipText(safe(goods.getName()));
        content.add(nameArea);
        content.add(Box.createVerticalStrut(4));

        JLabel price = UiTheme.label(UiTheme.formatPrice(goods.getPrice()), 27, Font.BOLD,
                UiTheme.PRICE);
        price.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(price);

        header.add(content, BorderLayout.CENTER);
        return header;
    }

    private JComponent buildContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JPanel meta = new JPanel(new GridBagLayout());
        meta.setOpaque(false);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        meta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        addMetaRow(meta, 0, "卖家账号", safe(goods.getSellerUsername()));
        addMetaRow(meta, 1, "商品编号", safe(goods.getId()));
        content.add(meta);
        content.add(Box.createVerticalStrut(12));

        JPanel descriptionHeader = new JPanel(new BorderLayout());
        descriptionHeader.setOpaque(false);
        descriptionHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        JLabel label = UiTheme.label("商品描述", 13, Font.BOLD, UiTheme.TEXT);
        JLabel hint = UiTheme.label("校园内当面交易，请先核实商品情况", 11, Font.PLAIN,
                UiTheme.TEXT_MUTED);
        descriptionHeader.add(label, BorderLayout.WEST);
        descriptionHeader.add(hint, BorderLayout.EAST);
        content.add(descriptionHeader);
        content.add(Box.createVerticalStrut(7));

        String description = goods.getDescription() == null ? "" : goods.getDescription().trim();
        JTextArea descriptionArea = new JTextArea(
                description.isEmpty() ? "卖家没有填写商品描述。" : description);
        UiTheme.styleTextArea(descriptionArea);
        descriptionArea.setEditable(false);
        descriptionArea.setRows(6);
        if (description.isEmpty()) {
            descriptionArea.setForeground(UiTheme.TEXT_MUTED);
        }
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        UiTheme.styleScrollPane(descriptionScroll);
        descriptionScroll.setBorder(new LineBorder(UiTheme.BORDER, 1, true));
        descriptionScroll.setViewportBorder(null);
        descriptionScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionScroll.setPreferredSize(new Dimension(540, 150));
        descriptionScroll.setMinimumSize(new Dimension(100, 100));
        content.add(descriptionScroll);
        return content;
    }

    private void addMetaRow(JPanel panel, int row, String labelText, String valueText) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.NORTHWEST;
        labelConstraints.insets = new Insets(0, 0, 8, 14);
        JLabel label = UiTheme.label(labelText, 12, Font.PLAIN, UiTheme.TEXT_MUTED);
        panel.add(label, labelConstraints);

        GridBagConstraints valueConstraints = new GridBagConstraints();
        valueConstraints.gridx = 1;
        valueConstraints.gridy = row;
        valueConstraints.weightx = 1;
        valueConstraints.anchor = GridBagConstraints.NORTHWEST;
        valueConstraints.fill = GridBagConstraints.HORIZONTAL;
        valueConstraints.insets = new Insets(0, 0, 8, 0);
        String display = valueText == null || valueText.trim().isEmpty() ? "未填写" : valueText;
        JLabel value = UiTheme.label(display, 13, Font.PLAIN, UiTheme.TEXT);
        value.setToolTipText(display);
        panel.add(value, valueConstraints);
    }

    private JComponent buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        JLabel safeTip = UiTheme.label("请通过商品编号和卖家账号核对商品信息", 11, Font.PLAIN,
                UiTheme.TEXT_MUTED);
        footer.add(safeTip, BorderLayout.WEST);

        AppButton closeButton = UiTheme.primaryButton("关 闭");
        closeButton.setPreferredSize(new Dimension(92, 40));
        closeButton.setMaximumSize(new Dimension(92, 40));
        closeButton.addActionListener(e -> dispose());
        JPanel buttonWrap = new JPanel();
        buttonWrap.setOpaque(false);
        buttonWrap.add(closeButton);
        footer.add(buttonWrap, BorderLayout.EAST);
        return footer;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
