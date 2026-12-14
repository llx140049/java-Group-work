# 校园二手市场

课程作业的 Java 项目骨架。使用 JDK 8 或更高版本，界面使用 Swing。

## 运行

用 IDEA 打开这个目录，选择本机 JDK，把 `src` 标记为 Sources Root，然后运行 `src/market/Main.java`。运行后会打开一个空白窗口。

也可以在项目根目录执行以下 PowerShell 命令。

```powershell
New-Item -ItemType Directory -Force out
javac -encoding UTF-8 -d out (Get-ChildItem src/market/*.java).FullName
java -cp out market.Main
```

## 分工

| 成员 | 文件 | 后续任务 |
| --- | --- | --- |
| 组员 1 | `User.java`、`UserService.java`、`TxtStore.java` | 用户、登录注册、TXT 文件读写 |
| 组员 2 | `LoginFrame.java`、`MarketFrame.java` | 登录窗口、商品列表、发布窗口和详情 |
| 组员 3 | `Goods.java`、`GoodsService.java` | 商品字段、发布逻辑、关键词搜索和分类筛选 |

`Main.java` 是程序入口。`data/` 预留给 TXT 数据文件。开始写功能前，三人先一起确定商品字段和 TXT 的存储格式。
