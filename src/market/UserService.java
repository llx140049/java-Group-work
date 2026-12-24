package market;

import java.util.ArrayList;
import java.util.List;

// 用户业务：注册、登录、改密码
// 规则：账号 3~16 位字母数字下划线且唯一（不区分大小写），密码 6~20 位，
// 昵称 1~10 字，手机号 1 开头 11 位，内容不能含 |
public class UserService {

    // 上一次操作的提示语，成功失败都能取
    private String message = "";

    public UserService() {
        TxtStore.ensure(TxtStore.USER_FILE, null);
    }

    public String getMessage() {
        return message;
    }

    // 注册：成功返回 null，失败返回错误提示
    public String register(String username, String password, String confirmPassword,
                           String nickname, String phone) {
        String name = trim(username);
        String error = checkUsername(name);
        if (error != null) {
            return message = error;
        }
        error = checkPassword(password);
        if (error != null) {
            return message = error;
        }
        if (!password.equals(confirmPassword)) {
            return message = "两次输入的密码不一致";
        }
        error = checkNickname(nickname);
        if (error != null) {
            return message = error;
        }
        error = checkPhone(phone);
        if (error != null) {
            return message = error;
        }

        List<String> lines = TxtStore.readLines(TxtStore.USER_FILE);
        for (String line : lines) {
            User user = User.fromLine(line);
            if (user != null && user.getUsername().equalsIgnoreCase(name)) {
                return message = "账号已存在，请换一个";
            }
        }

        User user = new User(nextId(lines), name, password, trim(nickname), trim(phone), TxtStore.now());
        TxtStore.appendLine(TxtStore.USER_FILE, user.toLine());
        message = "注册成功，请登录";
        return null;
    }

    // 登录：成功返回用户对象，失败返回 null，失败原因用 getMessage() 取
    public User login(String username, String password) {
        String name = trim(username);
        if (name.isEmpty()) {
            message = "请输入账号";
            return null;
        }
        if (password == null || password.isEmpty()) {
            message = "请输入密码";
            return null;
        }
        for (String line : TxtStore.readLines(TxtStore.USER_FILE)) {
            User user = User.fromLine(line);
            if (user == null || !user.getUsername().equalsIgnoreCase(name)) {
                continue;
            }
            if (!user.getPassword().equals(password)) {
                message = "密码错误，请重新输入";
                return null;
            }
            message = "登录成功";
            return user;
        }
        message = "账号不存在，请先注册";
        return null;
    }

    // 修改密码：成功返回 true
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        String error = checkPassword(newPassword);
        if (error != null) {
            message = error;
            return false;
        }
        List<String> lines = TxtStore.readLines(TxtStore.USER_FILE);
        List<String> newLines = new ArrayList<>();
        boolean found = false;
        for (String line : lines) {
            User user = User.fromLine(line);
            if (user != null && user.getId() == userId) {
                if (!user.getPassword().equals(oldPassword)) {
                    message = "原密码错误";
                    return false;
                }
                user.setPassword(newPassword);
                found = true;
            }
            newLines.add(user == null ? line : user.toLine());
        }
        if (found) {
            TxtStore.writeLines(TxtStore.USER_FILE, newLines);
            message = "密码修改成功";
        }
        return found;
    }

    // 下一个可用编号：现有最大 id + 1
    private int nextId(List<String> lines) {
        int max = 0;
        for (String line : lines) {
            User user = User.fromLine(line);
            if (user != null) {
                max = Math.max(max, user.getId());
            }
        }
        return max + 1;
    }

    private String checkUsername(String username) {
        if (username.isEmpty()) {
            return "账号不能为空";
        }
        if (separatorError(username) != null) {
            return separatorError(username);
        }
        if (!username.matches("[A-Za-z0-9_]{3,16}")) {
            return "账号需为 3~16 位字母、数字或下划线";
        }
        return null;
    }

    private String checkPassword(String password) {
        if (password == null || password.isEmpty()) {
            return "密码不能为空";
        }
        if (separatorError(password) != null) {
            return separatorError(password);
        }
        if (password.length() < 6 || password.length() > 20) {
            return "密码长度需为 6~20 位";
        }
        return null;
    }

    private String checkNickname(String nickname) {
        String value = trim(nickname);
        if (value.isEmpty()) {
            return "昵称不能为空";
        }
        if (separatorError(value) != null) {
            return separatorError(value);
        }
        if (value.length() > 10) {
            return "昵称不能超过 10 个字";
        }
        return null;
    }

    private String checkPhone(String phone) {
        String value = trim(phone);
        if (value.isEmpty()) {
            return "手机号不能为空";
        }
        if (!value.matches("1\\d{10}")) {
            return "手机号需为 1 开头的 11 位数字";
        }
        return null;
    }

    // 内容不能含分隔符 | 或换行，否则会把数据文件的列搞乱
    private String separatorError(String value) {
        if (value.contains("|")) {
            return "内容不能包含分隔符 |";
        }
        if (value.contains("\n") || value.contains("\r")) {
            return "内容不能换行";
        }
        return null;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
