package market;

import java.util.List;
import java.util.Scanner;

// 程序入口，目前是控制台版本
public class Main {

    public static void main(String[] args) {
        UserService userService = new UserService();
        TxtStore.ensure(TxtStore.GOODS_FILE, null);
        printDataInfo();
        // 待补充：组员2 的 LoginFrame 登录窗口，写好后从这里启动，替换下面的控制台入口
        startConsole(userService);
    }

    // 启动时打印数据文件位置和条数，路径不对时便于排查
    private static void printDataInfo() {
        System.out.println("数据目录：" + TxtStore.USER_FILE.getAbsoluteFile().getParent());
        System.out.println("用户文件：users.txt（" + TxtStore.readLines(TxtStore.USER_FILE).size() + " 条记录）");
        System.out.println("商品文件：goods.txt（" + TxtStore.readLines(TxtStore.GOODS_FILE).size() + " 条记录）");
        System.out.println();
    }

    private static void startConsole(UserService userService) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("校园二手市场平台");
            System.out.println("1. 注册   2. 登录   3. 浏览商品列表   0. 退出");
            System.out.print("请选择：");
            String choice = scanner.nextLine().trim();
            System.out.println();

            if ("0".equals(choice)) {
                System.out.println("已退出，数据已保存到 data 目录。");
                return;
            } else if ("1".equals(choice)) {
                handleRegister(scanner, userService);
            } else if ("2".equals(choice)) {
                handleLogin(scanner, userService);
            } else if ("3".equals(choice)) {
                showGoodsList();
            } else {
                System.out.println("请输入 0~3 之间的数字。");
            }
            System.out.println();
        }
    }

    private static void handleRegister(Scanner scanner, UserService userService) {
        System.out.println("--- 注册 ---");
        System.out.print("账号（3~16 位字母/数字/下划线）：");
        String username = scanner.nextLine();
        System.out.print("密码（6~20 位）：");
        String password = scanner.nextLine();
        System.out.print("确认密码：");
        String confirm = scanner.nextLine();
        System.out.print("昵称：");
        String nickname = scanner.nextLine();
        System.out.print("手机号：");
        String phone = scanner.nextLine();

        String error = userService.register(username, password, confirm, nickname, phone);
        if (error == null) {
            System.out.println("【成功】" + userService.getMessage());
        } else {
            System.out.println("【失败】" + error);
        }
    }

    private static void handleLogin(Scanner scanner, UserService userService) {
        System.out.println("--- 登录 ---");
        System.out.print("账号：");
        String username = scanner.nextLine();
        System.out.print("密码：");
        String password = scanner.nextLine();

        User user = userService.login(username, password);
        if (user != null) {
            System.out.println("【成功】登录成功，欢迎你，" + user.getNickname());
            System.out.println("       当前在售商品共 " + TxtStore.readLines(TxtStore.GOODS_FILE).size() + " 件。");
        } else {
            System.out.println("【失败】" + userService.getMessage());
        }
    }

    private static void showGoodsList() {
        List<String> lines = TxtStore.readLines(TxtStore.GOODS_FILE);
        if (lines.isEmpty()) {
            System.out.println("暂无商品");
            return;
        }
        System.out.println(pad("编号", 12) + pad("名称", 26) + pad("价格", 10)
                + pad("分类", 12) + "发布人");
        for (String line : lines) {
            String[] f = TxtStore.split(line);
            if (f.length < 6) {
                continue;
            }
            System.out.println(pad(shortId(f[0]), 12)
                    + pad(f[1], 26)
                    + pad(f[2], 10)
                    + pad(f[3], 12)
                    + f[5]);
        }
    }

    // 编号是 UUID，控制台只用前 8 位显示，全号仍在文件里
    private static String shortId(String id) {
        return id.length() > 8 ? id.substring(0, 8) : id;
    }

    // 按显示宽度右补空格，一个汉字占两格，保证控制台表格对齐
    private static String pad(String text, int width) {
        String value = text == null ? "" : text;
        int current = 0;
        for (char c : value.toCharArray()) {
            current += c > 127 ? 2 : 1;
        }
        StringBuilder sb = new StringBuilder(value);
        for (int i = current; i < width; i++) {
            sb.append(' ');
        }
        if (current > width) {
            sb.append(' ');
        }
        return sb.toString();
    }
}
