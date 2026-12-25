# 校园二手市场

课程作业的 Java 项目骨架。使用 JDK 8 或更高版本，界面使用 Swing。

## 运行

用 VS Code 打开项目根目录，也就是能看到 `src` 和 `README.md` 的那一层。打开 PowerShell 终端，执行下面三行。运行后会打开登录窗口。

```powershell
New-Item -ItemType Directory -Force out
javac -encoding UTF-8 -d out (Get-ChildItem src/market/*.java).FullName
java -cp out market.Main
```

用 IDEA 的同学可以把 `src` 标记为 Sources Root，然后运行 `src/market/Main.java`。

演示账号：`demo / 123456`。

## 分工

| 成员 | 文件 | 后续任务 |
| --- | --- | --- |
| 组员 1 | `User.java`、`UserService.java`、`TxtStore.java` | 用户、登录注册、TXT 文件读写 |
| 组员 2 | `LoginFrame.java`、`MarketFrame.java`、`RegisterDialog.java`、`PublishGoodsDialog.java`、`GoodsDetailDialog.java` | 登录注册、商品列表、发布窗口、详情和界面主题 |
| 组员 3 | `Goods.java`、`GoodsService.java` | 商品字段、发布逻辑、关键词搜索和分类筛选 |

`Main.java` 是程序入口。`data/` 预留给 TXT 数据文件。

## 商品字段和 TXT 格式

### Goods 字段

| 字段 | Java 类型 | 填写规则 |
| --- | --- | --- |
| `id` | `String` | 发布时用 `UUID.randomUUID().toString()` 生成商品编号 |
| `name` | `String` | 商品名称，必填 |
| `price` | `BigDecimal` | 人民币价格，允许 0 元，最多两位小数 |
| `category` | `String` | 从「教材书籍、数码电子、生活用品、其他」中选一个 |
| `description` | `String` | 商品描述，可以留空 |
| `sellerUsername` | `String` | 取当前登录用户的用户名 |

发布表单填写名称、价格、分类和描述。商品列表筛选时可以选「全部」，文件里保存商品的实际分类。

### 商品文件

商品保存到项目根目录下的 `data/goods.txt`。文件用 UTF-8 编码，一行一件商品，首行直接写商品记录。字段顺序固定，用竖线 `|` 分隔。

```text
id|name|price|category|description|sellerUsername
```

第二条示例的描述为空，所以有两个相邻的竖线。

```text
550e8400-e29b-41d4-a716-446655440000|Java 程序设计教材|15.00|教材书籍|有少量笔记|student01
c9b6fa48-8dca-4b3f-9f8b-ad0c0a834f40|衣架|0.00|生活用品||student02
```

价格按两位小数写入，比如 `15.00`。商品文本字段里不能输入竖线或换行。组员 1 读取时用 `line.split("\\|", -1)` 拆成六列。组员 3 负责发布时的字段校验，组员 2 按上表做表单和筛选选项。

### 商品功能联调

- 组员 1 让 `TxtStore` 实现 `GoodsService.Store`。`readGoods()` 从文件读出商品列表，文件还未创建时返回空列表。`appendGoods(Goods goods)` 把一件商品追加到文件。当前分支先用 `TxtGoodsStore` 做临时适配，组员 1 的存储对象完成后可以在 `Main` 里替换。
- 组员 2 把存储对象传给 `GoodsService`。点击发布时调用 `publish(name, priceText, category, description, sellerUsername)`，最后一个参数传当前登录的用户名。发布成功后刷新列表，输入有误时可以直接显示 `IllegalArgumentException` 的消息，读写失败时显示文件错误提示。
- 发布表单用 `GoodsService.CATEGORIES` 填分类选项，列表筛选再加上 `GoodsService.ALL_CATEGORIES`。打开列表、点击筛选和定时刷新时都调用 `search(keyword, category)`。它会重新读取商品，按名称或描述匹配关键词，并应用选中的分类。

## 组员2的图形界面

- 登录窗口：账号、密码、回车登录、注册入口、演示账号提示。
- 注册弹窗：账号、昵称、手机号、密码、确认密码，校验由 `UserService` 负责。
- 主界面：商品表格、关键词搜索、分类筛选、重置、手动刷新、15 秒自动刷新。
- 商品详情：双击商品行或选中后按回车打开，支持按 Esc 关闭。
- 发布商品：填写名称、价格、分类和描述，调用 `GoodsService.publish` 保存；发布成功后刷新列表并定位到新商品。
- 退出登录：确认后回到登录窗口。

## 用 Git 一起开发

### 第一次拿到项目

在准备放项目的目录打开 PowerShell，依次执行下面两行，再用 VS Code 打开 `java-Group-work` 文件夹。

```powershell
git clone git@github.com:llx140049/java-Group-work.git
cd java-Group-work
```

用 HTTPS 的同学可以把克隆地址换成 `https://github.com/llx140049/java-Group-work.git`。

### 进入自己的分支

刚克隆项目后，在项目终端执行自己那一行。第一、二组员新建分支，第三组员的分支已在 GitHub 上，可以直接切过去。

| 成员 | 第一次进入分支 |
| --- | --- |
| 组员 1 | `git switch -c member1_user` |
| 组员 2 | `git switch -c member2_gui` |
| 组员 3 | `git switch --track origin/member3_goods` |

平时用 `git status -sb` 看自己在哪个分支。`main` 用来放大家一起跑过的版本。

### 提交并上传

改好一小块功能，先运行一下项目，再用 `git status` 看改了哪些文件。比如组员 2 改好了登录窗口，可以这样提交。

```powershell
git add src/market/LoginFrame.java
git commit -m "添加登录窗口"
git push -u origin member2_gui
```

`git add` 选中这次要交的文件，`git commit` 保存到本地，`git push` 上传到 GitHub。照着示例操作时，把文件名、提交说明和分支名换成自己的。第一次推送设置好分支后，以后提交完执行 `git push` 即可。

### 合并和同步

大家先一起跑通「登录 → 显示一条商品」再做第一次合并。代码推上去后，在 GitHub 开一个 Pull Request，`base` 选 `main`，`compare` 选自己的分支， 检查后合并。

当 `main` 有新代码时，先提交手上写好的改动，再在自己的分支上执行下面两行。同步完运行一下项目，再接着写。

```powershell
git fetch origin
git merge origin/main
```

## 用户文件和登录注册

用户模块已完成注册、登录和改密码。账号保存在 `data/users.txt` 中，写法和 `goods.txt` 一样：UTF-8 编码，一行一个用户，首行直接写记录，字段用竖线分隔。

| 字段 | Java 类型 | 填写规则 |
| --- | --- | --- |
| `id` | `int` | 注册时自动生成，现有最大编号加 1 |
| `username` | `String` | 账号，3~16 位字母、数字或下划线，不能重复 |
| `password` | `String` | 密码，6~20 位 |
| `nickname` | `String` | 昵称，1~10 个字 |
| `phone` | `String` | 手机号，1 开头的 11 位数字 |
| `registerTime` | `String` | 注册时间，`yyyy-MM-dd HH:mm:ss` |

```text
id|username|password|nickname|phone|registerTime
```

```text
1|demo|123456|示例同学|13800000000|2026-12-20 09:30:00
2|test|123456|测试号|13900000000|2026-12-21 14:05:00
```

读取时用 `line.split("\\|", -1)` 拆成六列，账号、昵称里不能有竖线和换行，`UserService` 已经拦掉了。界面不用读写文件，`new UserService()` 之后直接调：

```java
User user = userService.login(账号, 密码);   // 失败返回 null，原因看 getMessage()
String error = userService.register(账号, 密码, 确认密码, 昵称, 手机号);   // 成功返回 null，失败弹 error
```

改密码用 `changePassword(用户编号, 原密码, 新密码)`，成功返回 `true`。文件读写都在 `TxtStore`：读、写、追加用 `readLines`、`writeLines`、`appendLine`，拆字段用 `split`，拼一行用 `join`，价格用 `price` 保两位小数，商品编号用 `newId()`。界面没写好就先跑 `Main.java`，控制台能注册、登录、看商品列表。
