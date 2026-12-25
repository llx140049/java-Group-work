package market;

import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

/**
 * 注册弹窗（组员2负责界面，组员1的 UserService 负责校验和保存）。
 */
public class RegisterDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private final UserService userService;
    private final JTextField usernameField;
    private final JTextField nicknameField;
    private final JTextField phoneField;
    private final JPasswordField passwordField;
    private final JPasswordField confirmField;
    private final AppButton registerButton;
    private final AppButton cancelButton;
    private final JLabel errorLabel;

    private String registeredUsername;

    public RegisterDialog(JFrame owner, UserService userService) {
        super(owner, "注册账号", true);
        this.userService = userService;

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setResizable(false);
        setSize(480, 650);
        setLocationRelativeTo(owner);

        usernameField = UiTheme.textField(20);
        nicknameField = UiTheme.textField(20);
        phoneField = new HintTextField("例如：13800000000", 20);
        passwordField = UiTheme.passwordField(20);
        confirmField = UiTheme.passwordField(20);
        usernameField.setPreferredSize(new Dimension(380, 40));
        nicknameField.setPreferredSize(new Dimension(380, 40));
        phoneField.setPreferredSize(new Dimension(380, 40));
        passwordField.setPreferredSize(new Dimension(380, 40));
        confirmField.setPreferredSize(new Dimension(380, 40));

        registerButton = UiTheme.primaryButton("注 册");
        registerButton.setPreferredSize(new Dimension(132, 40));
        registerButton.setMaximumSize(new Dimension(132, 40));
        cancelButton = UiTheme.secondaryButton("取 消");
        cancelButton.setPreferredSize(new Dimension(92, 40));
        cancelButton.setMaximumSize(new Dimension(92, 40));
        errorLabel = UiTheme.label(" ", 12, Font.PLAIN, UiTheme.DANGER);
        errorLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        errorLabel.setPreferredSize(new Dimension(380, 22));

        setContentPane(buildContent());
        getRootPane().setDefaultButton(registerButton);

        registerButton.addActionListener(e -> handleRegister());
        cancelButton.addActionListener(e -> dispose());
        usernameField.addActionListener(e -> nicknameField.requestFocusInWindow());
        nicknameField.addActionListener(e -> phoneField.requestFocusInWindow());
        phoneField.addActionListener(e -> passwordField.requestFocusInWindow());
        passwordField.addActionListener(e -> confirmField.requestFocusInWindow());
        confirmField.addActionListener(e -> handleRegister());

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close-dialog");
        getRootPane().getActionMap().put("close-dialog", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UiTheme.SURFACE);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel logo = new JLabel(UiTheme.logoIcon(44, UiTheme.PRIMARY, Color.WHITE));
        header.add(logo, BorderLayout.WEST);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        JLabel title = UiTheme.label("注册新账号", 23, Font.BOLD, UiTheme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitle = UiTheme.label("加入校园二手市场，发布你的第一件闲置", 13, Font.PLAIN,
                UiTheme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.add(title);
        heading.add(Box.createVerticalStrut(3));
        heading.add(subtitle);
        header.add(heading, BorderLayout.CENTER);
        form.add(header);
        form.add(Box.createVerticalStrut(22));

        form.add(fieldGroup("账号（3~16 位字母、数字、下划线）", usernameField));
        form.add(Box.createVerticalStrut(10));
        form.add(fieldGroup("昵称（1~10 个字）", nicknameField));
        form.add(Box.createVerticalStrut(10));
        form.add(fieldGroup("手机号（1 开头的 11 位数字）", phoneField));
        form.add(Box.createVerticalStrut(10));
        form.add(fieldGroup("密码（6~20 位）", passwordField));
        form.add(Box.createVerticalStrut(10));
        form.add(fieldGroup("确认密码", confirmField));
        form.add(Box.createVerticalStrut(10));
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(8));

        JPanel buttonRow = new JPanel();
        buttonRow.setLayout(new BoxLayout(buttonRow, BoxLayout.X_AXIS));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        buttonRow.add(Box.createHorizontalGlue());
        buttonRow.add(cancelButton);
        buttonRow.add(Box.createHorizontalStrut(10));
        buttonRow.add(registerButton);
        form.add(buttonRow);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.anchor = GridBagConstraints.CENTER;
        root.add(form, constraints);
        return root;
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

    public String getRegisteredUsername() {
        return registeredUsername;
    }

    private void handleRegister() {
        String username = usernameField.getText().trim();
        String nickname = nicknameField.getText().trim();
        String phone = phoneField.getText().trim();
        char[] passwordChars = passwordField.getPassword();
        char[] confirmChars = confirmField.getPassword();
        String password = new String(passwordChars);
        String confirm = new String(confirmChars);
        Arrays.fill(passwordChars, '\0');
        Arrays.fill(confirmChars, '\0');

        if (username.isEmpty()) {
            showError("请输入账号");
            usernameField.requestFocusInWindow();
            return;
        }
        if (nickname.isEmpty()) {
            showError("请输入昵称");
            nicknameField.requestFocusInWindow();
            return;
        }
        if (phone.isEmpty()) {
            showError("请输入手机号");
            phoneField.requestFocusInWindow();
            return;
        }
        if (password.isEmpty()) {
            showError("请输入密码");
            passwordField.requestFocusInWindow();
            return;
        }
        if (!password.equals(confirm)) {
            showError("两次输入的密码不一致");
            confirmField.selectAll();
            confirmField.requestFocusInWindow();
            return;
        }

        setFormEnabled(false);
        showError(" ");
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return userService.register(username, password, confirm, nickname, phone);
            }

            @Override
            protected void done() {
                try {
                    String error = get();
                    if (error != null) {
                        showError(error);
                        setFormEnabled(true);
                        return;
                    }
                    registeredUsername = username;
                    dispose();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("注册已取消");
                    setFormEnabled(true);
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String message = cause == null ? null : cause.getMessage();
                    showError(message == null || message.trim().isEmpty()
                            ? "注册失败，请检查 data 目录是否可写" : message);
                    setFormEnabled(true);
                }
            }
        }.execute();
    }

    private void setFormEnabled(boolean enabled) {
        usernameField.setEnabled(enabled);
        nicknameField.setEnabled(enabled);
        phoneField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        confirmField.setEnabled(enabled);
        registerButton.setEnabled(enabled);
        cancelButton.setEnabled(enabled);
    }

    private void showError(String text) {
        errorLabel.setText(text);
    }
}
