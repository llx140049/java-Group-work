package market;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * 程序入口：启动组员2的登录窗口。
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        UiTheme.install();
        SwingUtilities.invokeLater(() -> {
            try {
                TxtStore.ensure(TxtStore.USER_FILE, null);
                TxtStore.ensure(TxtStore.GOODS_FILE, null);
                UserService userService = new UserService();
                GoodsService goodsService = new GoodsService(new TxtGoodsStore());
                new LoginFrame(userService, goodsService).setVisible(true);
            } catch (Throwable throwable) {
                throwable.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "程序启动失败：" + throwable.getMessage(),
                        "启动失败", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
