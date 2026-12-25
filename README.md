# 校园二手市场

## 项目功能

校园二手市场是一个使用 Java Swing 开发的桌面应用，用于发布和查找校园闲置物品。

- 注册账号、登录和退出登录。
- 发布商品，浏览商品列表并查看详情。
- 按商品名称或描述搜索，也可以按分类筛选。
- 支持手动刷新和每 15 秒自动刷新。账号和商品保存在本地 TXT 文件中。

## 运行说明

1. 在 GitHub 仓库点 **Code → Download ZIP**，下载后解压。 [项目仓库](https://github.com/llx140049/java-Group-work)

   已安装 Git 的同学也可以在准备存放项目的目录运行下面这条命令。

   ```powershell
   git clone https://github.com/llx140049/java-Group-work.git
   ```

2. 安装 JDK 8 或更高版本。用 VS Code 打开能看到 `src` 和 `README.md` 的那一层文件夹，再点 **终端 → 新建终端**，在 PowerShell 中执行下面三行。

   ```powershell
   New-Item -ItemType Directory -Force out
   javac -encoding UTF-8 -d out (Get-ChildItem src/market/*.java).FullName
   java -cp out market.Main
   ```

3. 登录窗口打开后，可以用演示账号 `demo` 登录，密码为 `123456`。

用 IDEA 时，把 `src` 标记为 Sources Root，再运行 `src/market/Main.java`。

## 分工

- **组员 1** 负责用户模块和 TXT 文件读写。
- **组员 2** 负责 Swing 界面和交互。
- **组员 3** 负责商品模型、发布、关键词搜索和分类筛选。
- **组员 4** 负责项目报告、汇报 PPT 和现场演示。
