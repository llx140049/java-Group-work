package market;

import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.util.concurrent.ExecutionException;

/**
 * 发布商品弹窗（组员2负责表单界面，组员3的 GoodsService 负责校验和保存）。
 */
public class PublishGoodsDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private final GoodsService goodsService;
    private final User currentUser;

    private final JTextField nameField;
    private final JComboBox<String> categoryBox;
    private final JTextField priceField;
    private final JTextArea descriptionArea;
    private final JLabel errorLabel;
    private final AppButton publishButton;
    private final AppButton cancelButton;

    private Goods publishedGoods;

    public PublishGoodsDialog(JFrame owner, GoodsService goodsService, User currentUser) {
        super(owner, "发布商品", true);
        this.goodsService = goodsService;
        this.currentUser = currentUser;

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setIconImage(UiTheme.appIcon(32));
        setMinimumSize(new Dimension(560, 560));
        setSize(590, 600);
        setLocationRelativeTo(owner);

        nameField = new HintTextField("例如：《Java 程序设计》教材", 30);
        nameField.setPreferredSize(new Dimension(500, 40));
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        categoryBox = UiTheme.comboBox(
                GoodsService.CATEGORIES.toArray(new String[GoodsService.CATEGORIES.size()]));
        categoryBox.setPreferredSize(new Dimension(240, 40));
        priceField = new HintTextField("例如：25.00", 10);
        priceField.setPreferredSize(new Dimension(240, 40));
        priceField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        descriptionArea = new JTextArea();
        UiTheme.styleTextArea(descriptionArea);
        descriptionArea.setRows(6);
        errorLabel = UiTheme.label(" ", 12, Font.PLAIN, UiTheme.DANGER);
        errorLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        publishButton = UiTheme.primaryButton("发布商品");
        publishButton.setPreferredSize(new Dimension(122, 40));
        publishButton.setMaximumSize(new Dimension(122, 40));
        cancelButton = UiTheme.secondaryButton("取 消");
        cancelButton.setPreferredSize(new Dimension(92, 40));
        cancelButton.setMaximumSize(new Dimension(92, 40));

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiTheme.SURFACE);
        root.setBorder(new EmptyBorder(24, 26, 20, 26));
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildForm(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);
        setContentPane(root);

        getRootPane().setDefaultButton(publishButton);
        publishButton.addActionListener(e -> handlePublish());
        cancelButton.addActionListener(e -> dispose());

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close-publish");
        getRootPane().getActionMap().put("close-publish", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);
        JLabel title = UiTheme.label("发布闲置", 24, Font.BOLD, UiTheme.TEXT);
        JLabel subtitle = UiTheme.label("描述清楚，更容易遇到合适的买家", 13, Font.PLAIN,
                UiTheme.TEXT_MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitle);

        JLabel seller = UiTheme.label("发布人 · " + displayName(currentUser), 12,
                Font.PLAIN, UiTheme.TEXT_MUTED);
        seller.setAlignmentY(Component.BOTTOM_ALIGNMENT);

        header.add(titles, BorderLayout.WEST);
        header.add(seller, BorderLayout.EAST);
        return header;
    }

    private JComponent buildForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        form.add(fieldGroup("商品名称", nameField));
        form.add(Box.createVerticalStrut(12));

        JPanel twoColumns = new JPanel(new GridLayout(1, 2, 12, 0));
        twoColumns.setOpaque(false);
        twoColumns.setAlignmentX(Component.LEFT_ALIGNMENT);
        twoColumns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        twoColumns.add(fieldGroup("分类", categoryBox));
        twoColumns.add(fieldGroup("售价（元，允许 0 元）", priceField));
        form.add(twoColumns);
        form.add(Box.createVerticalStrut(12));

        JPanel descriptionHeader = new JPanel(new BorderLayout());
        descriptionHeader.setOpaque(false);
        descriptionHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        descriptionHeader.add(UiTheme.label("商品描述（选填）", 12, Font.BOLD, UiTheme.TEXT),
                BorderLayout.WEST);
        descriptionHeader.add(UiTheme.label("不支持竖线和换行", 11, Font.PLAIN,
                UiTheme.TEXT_MUTED), BorderLayout.EAST);
        form.add(descriptionHeader);
        form.add(Box.createVerticalStrut(7));

        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        UiTheme.styleScrollPane(descriptionScroll);
        descriptionScroll.setBorder(new LineBorder(UiTheme.BORDER, 1, true));
        descriptionScroll.setViewportBorder(null);
        descriptionScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionScroll.setPreferredSize(new Dimension(500, 130));
        descriptionScroll.setMinimumSize(new Dimension(100, 90));
        form.add(descriptionScroll);
        form.add(Box.createVerticalStrut(9));
        form.add(errorLabel);

        return form;
    }

    private JPanel fieldGroup(String labelText, Component field) {
        JPanel group = new JPanel(new BorderLayout(0, 7));
        group.setOpaque(false);
        group.setAlignmentX(Component.LEFT_ALIGNMENT);
        group.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        group.add(UiTheme.label(labelText, 12, Font.BOLD, UiTheme.TEXT), BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        return group;
    }

    private JComponent buildFooter() {
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.X_AXIS));
        footer.setOpaque(false);
        footer.add(Box.createHorizontalGlue());
        footer.add(cancelButton);
        footer.add(Box.createHorizontalStrut(10));
        footer.add(publishButton);
        return footer;
    }

    public Goods getPublishedGoods() {
        return publishedGoods;
    }

    private void handlePublish() {
        String rawName = nameField.getText();
        String name = rawName == null ? "" : rawName.trim();
        String category = categoryBox.getSelectedItem() == null
                ? "" : categoryBox.getSelectedItem().toString();
        String priceText = priceField.getText().trim();
        String rawDescription = descriptionArea.getText();
        String description = rawDescription == null ? "" : rawDescription.trim();

        if (name.isEmpty()) {
            showError("请输入商品名称");
            nameField.requestFocusInWindow();
            return;
        }
        if (containsForbidden(rawName)) {
            showError("商品名称不能包含竖线或换行");
            nameField.requestFocusInWindow();
            return;
        }
        if (!priceText.matches("[0-9]+(\\.[0-9]{1,2})?")) {
            showError("请输入大于或等于 0 的价格，最多两位小数");
            priceField.requestFocusInWindow();
            return;
        }
        BigDecimal price;
        try {
            price = new BigDecimal(priceText);
        } catch (NumberFormatException ex) {
            showError("请输入正确的价格");
            priceField.requestFocusInWindow();
            return;
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            showError("价格不能小于 0");
            priceField.requestFocusInWindow();
            return;
        }
        if (containsForbidden(rawDescription)) {
            showError("商品描述不能包含竖线或换行");
            descriptionArea.requestFocusInWindow();
            return;
        }

        setFormEnabled(false);
        showError(" ");
        new SwingWorker<Goods, Void>() {
            @Override
            protected Goods doInBackground() throws Exception {
                return goodsService.publish(name, priceText, category, description,
                        currentUser.getUsername());
            }

            @Override
            protected void done() {
                try {
                    publishedGoods = get();
                    dispose();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("发布已取消");
                    setFormEnabled(true);
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String message = cause == null ? null : cause.getMessage();
                    if (message == null || message.trim().isEmpty()) {
                        message = "发布失败，请检查 data 目录是否可写";
                    }
                    showError(message);
                    setFormEnabled(true);
                }
            }
        }.execute();
    }

    private static boolean containsForbidden(String value) {
        return value != null && (value.indexOf('|') >= 0
                || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0);
    }

    private static String displayName(User user) {
        if (user == null) {
            return "";
        }
        String nickname = user.getNickname();
        if (nickname != null && !nickname.trim().isEmpty()) {
            return nickname.trim();
        }
        return user.getUsername() == null ? "" : user.getUsername();
    }

    private void setFormEnabled(boolean enabled) {
        nameField.setEnabled(enabled);
        categoryBox.setEnabled(enabled);
        priceField.setEnabled(enabled);
        descriptionArea.setEnabled(enabled);
        publishButton.setEnabled(enabled);
        cancelButton.setEnabled(enabled);
    }

    private void showError(String text) {
        errorLabel.setText(text);
    }
}
