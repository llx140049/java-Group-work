package market;

// 用户实体，对应 data/users.txt 一行：id|账号|密码|昵称|手机号|注册时间
public class User {

    private int id;
    private String username;
    private String password;
    private String nickname;
    private String phone;
    private String registerTime;

    public User() {
    }

    public User(int id, String username, String password, String nickname, String phone, String registerTime) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nickname = nickname;
        this.phone = phone;
        this.registerTime = registerTime;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRegisterTime() {
        return registerTime;
    }

    public void setRegisterTime(String registerTime) {
        this.registerTime = registerTime;
    }

    // 转成一行文本，写文件时用
    public String toLine() {
        return TxtStore.join(String.valueOf(id), username, password, nickname, phone, registerTime);
    }

    // 从一行文本还原对象，字段数不足返回 null
    public static User fromLine(String line) {
        String[] f = TxtStore.split(line);
        if (f.length < 6) {
            return null;
        }
        return new User(TxtStore.toInt(f[0], 0), f[1], f[2], f[3], f[4], f[5]);
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', nickname='" + nickname + "'}";
    }
}
