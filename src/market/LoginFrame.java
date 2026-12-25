package market;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

/**
 * 登录窗口（组员2负责）。
 *
 * 只负责界面和交互，账号校验交给组员1的 UserService。
 */
public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final UserService userService;
    private final GoodsService goodsService;

    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final AppButton loginButton;
    private final JButton registerButton;
    private final JLabel statusLabel;

    public LoginFrame(UserService userService, GoodsService goodsService) {
        super("校园二手市场 - 登录");
        this.userService = userService;
        this.goodsService = goodsService;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(UiTheme.appIcon(48));
        setMinimumSize(new Dimension(920, 600));
        setSize(1020, 660);
        setLocationRelativeTo(null);

        usernameField = UiTheme.textField(20);
        usernameField.setPreferredSize(new Dimension(360, 40));
        passwordField = UiTheme.passwordField(20);
        passwordField.setPreferredSize(new Dimension(360, 40));

        loginButton = UiTheme.primaryButton("登 录");
        loginButton.setPreferredSize(new Dimension(360, 44));
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        registerButton = UiTheme.linkButton("立即注册");
        statusLabel = UiTheme.label(" ", 13, Font.PLAIN, UiTheme.DANGER);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        statusLabel.setPreferredSize(new Dimension(360, 22));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.SURFACE);
        root.add(new BrandPanel(), BorderLayout.WEST);
        root.add(buildFormPanel(), BorderLayout.CENTER);
        setContentPane(root);

        getRootPane().setDefaultButton(loginButton);
        loginButton.addActionListener(e -> handleLogin());
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
        passwordField.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> openRegisterDialog());

        SwingUtilities.invokeLater(() -> usernameField.requestFocusInWindow());
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UiTheme.SURFACE);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        JLabel title = UiTheme.label("欢迎回来", 27, Font.BOLD, UiTheme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitle = UiTheme.label("登录账号，继续浏览校园闲置好物", 14, Font.PLAIN,
                UiTheme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(title);
        form.add(Box.createVerticalStrut(8));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(28));
        form.add(fieldGroup("账号", usernameField));
        form.add(Box.createVerticalStrut(14));
        form.add(fieldGroup("密码", passwordField));
        form.add(Box.createVerticalStrut(22));
        form.add(loginButton);
        form.add(Box.createVerticalStrut(8));
        form.add(statusLabel);
        form.add(Box.createVerticalStrut(10));

        JPanel registerRow = new JPanel();
        registerRow.setLayout(new BoxLayout(registerRow, BoxLayout.X_AXIS));
        registerRow.setOpaque(false);
        registerRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerRow.add(UiTheme.label("还没有账号？", 13, Font.PLAIN, UiTheme.TEXT_MUTED));
        registerRow.add(registerButton);
        form.add(registerRow);
        form.add(Box.createVerticalStrut(18));

        RoundedPanel demoCard = new RoundedPanel(new BorderLayout(), new Color(0xF8FAFC),
                12, UiTheme.BORDER);
        demoCard.setBorder(new EmptyBorder(9, 12, 9, 12));
        demoCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        demoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        demoCard.setPreferredSize(new Dimension(360, 40));
        demoCard.add(UiTheme.label("演示账号：demo　密码：123456", 12, Font.PLAIN,
                UiTheme.TEXT_MUTED), BorderLayout.CENTER);
        form.add(demoCard);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.anchor = GridBagConstraints.CENTER;
        panel.add(form, constraints);
        return panel;
    }

    private JPanel fieldGroup(String text, Component field) {
        JPanel group = new JPanel(new BorderLayout(0, 7));
        group.setOpaque(false);
        group.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel label = UiTheme.label(text, 13, Font.BOLD, UiTheme.TEXT);
        group.add(label, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        group.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        return group;
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);
        Arrays.fill(passwordChars, '\0');

        if (username.isEmpty()) {
            showStatus("请输入账号", true);
            usernameField.requestFocusInWindow();
            return;
        }
        if (password.isEmpty()) {
            showStatus("请输入密码", true);
            passwordField.requestFocusInWindow();
            return;
        }

        setFormEnabled(false);
        showStatus("正在登录...", false);
        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() {
                return userService.login(username, password);
            }

            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user == null) {
                        String message = userService.getMessage();
                        showStatus(message == null || message.trim().isEmpty()
                                ? "账号或密码不正确，请重新输入" : message, true);
                        setFormEnabled(true);
                        passwordField.selectAll();
                        passwordField.requestFocusInWindow();
                        return;
                    }
                    statusLabel.setForeground(UiTheme.PRIMARY);
                    statusLabel.setText("登录成功，正在进入...");
                    dispose();
                    new MarketFrame(userService, goodsService, user).setVisible(true);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showStatus("登录已取消", true);
                    setFormEnabled(true);
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String message = cause == null ? null : cause.getMessage();
                    if (message == null || message.trim().isEmpty()) {
                        message = "无法读取账号数据，请检查 data 目录";
                    }
                    showStatus(message, true);
                    setFormEnabled(true);
                }
            }
        }.execute();
    }

    private void setFormEnabled(boolean enabled) {
        usernameField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        loginButton.setEnabled(enabled);
        registerButton.setEnabled(enabled);
    }

    private void showStatus(String text, boolean error) {
        statusLabel.setForeground(error ? UiTheme.DANGER : UiTheme.TEXT_MUTED);
        statusLabel.setText(text);
    }

    private void openRegisterDialog() {
        RegisterDialog dialog = new RegisterDialog(this, userService);
        dialog.setVisible(true);
        String newUsername = dialog.getRegisteredUsername();
        if (newUsername != null) {
            usernameField.setText(newUsername);
            passwordField.setText("");
            showStatus("注册成功，请输入密码登录", false);
            statusLabel.setForeground(UiTheme.PRIMARY);
            passwordField.requestFocusInWindow();
        }
    }

    private static final class BrandPanel extends JPanel {
        private static final long serialVersionUID = 1L;

        BrandPanel() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setPreferredSize(new Dimension(400, 0));
            setBorder(new EmptyBorder(54, 46, 38, 46));

            JLabel logo = new JLabel(UiTheme.logoIcon(66, Color.WHITE, UiTheme.PRIMARY_DARK));
            logo.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(logo);
            add(Box.createVerticalStrut(26));

            JLabel eyebrow = UiTheme.label("CAMPUS SECOND-HAND MARKET", 11, Font.BOLD,
                    new Color(255, 255, 255, 175));
            eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(eyebrow);
            add(Box.createVerticalStrut(12));

            JLabel title = UiTheme.label("校园二手市场", 30, Font.BOLD, Color.WHITE);
            title.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(title);
            add(Box.createVerticalStrut(8));

            JLabel subtitle = UiTheme.label("让闲置流动起来", 16, Font.PLAIN,
                    new Color(255, 255, 255, 220));
            subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(subtitle);
            add(Box.createVerticalStrut(36));

            addFeature("发布闲置", "填写名称、价格和描述，几分钟挂出一件好物");
            add(Box.createVerticalStrut(15));
            addFeature("快速查找", "按关键词与分类筛选，省时省力");
            add(Box.createVerticalStrut(15));
            addFeature("本地存储", "账号与商品保存在 TXT 文件，无需联网");

            add(Box.createVerticalGlue());

            JLabel footer = UiTheme.label("Java Swing · 课程设计作品", 11, Font.PLAIN,
                    new Color(255, 255, 255, 145));
            footer.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(footer);
            add(Box.createVerticalStrut(5));
            JLabel localData = UiTheme.label("数据仅保存在本机 data 目录", 11, Font.PLAIN,
                    new Color(255, 255, 255, 130));
            localData.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(localData);
        }

        private void addFeature(String titleText, String description) {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(false);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

            JLabel bullet = UiTheme.label("•", 22, Font.BOLD,
                    new Color(255, 255, 255, 190));
            row.add(bullet, BorderLayout.WEST);

            JPanel texts = new JPanel();
            texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
            texts.setOpaque(false);
            JLabel title = UiTheme.label(titleText, 14, Font.BOLD, Color.WHITE);
            title.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel desc = UiTheme.label(description, 11, Font.PLAIN,
                    new Color(255, 255, 255, 175));
            desc.setAlignmentX(Component.LEFT_ALIGNMENT);
            texts.add(title);
            texts.add(Box.createVerticalStrut(3));
            texts.add(desc);
            row.add(texts, BorderLayout.CENTER);
            add(row);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, new Color(0x0D5C56),
                    getWidth(), getHeight(), new Color(0x128577)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(255, 255, 255, 17));
            g2.fillOval(getWidth() - 155, -100, 300, 300);
            g2.fillOval(-110, getHeight() - 170, 260, 260);
            g2.setColor(new Color(255, 255, 255, 10));
            g2.fillOval(getWidth() - 75, getHeight() - 85, 160, 160);
            g2.dispose();
        }
    }
}
