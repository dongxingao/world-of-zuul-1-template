# World of Zuul 实践报告

## 项目结构与类图

| 版本 | 类图 | 结构 |
| --- | --- | --- |
| 原版（`a5ea747`） | [原版 PlantUML 类图](doc/zuul.puml) | 六个类，`Game` 通过条件分支处理命令。 |
| 最终版（`4a82583`） | [最终版 PlantUML 类图](doc/zuul-final.puml) | 增加 `Game.CommandHandler` 接口和 `Item` 类，`Game` 保存回退历史和传送配置。 |

`Main` 创建并启动 `Game`。`Game` 初始化地图、记录当前位置并运行命令循环。`Parser` 用 `CommandWords` 检查玩家输入，再把命令词和参数封装成 `Command`。`Room` 保存位置描述和出口，用方向查找相邻房间。我为这些类、方法及关键逻辑补充了 Javadoc，包级说明放在 `package-info.java`。

## 原版运行与行为记录

我先用 OpenJDK 24.0.2 编译运行原版，记录启动、帮助、移动和退出时的表现。

| 操作 | 我的记录 |
| --- | --- |
| 启动游戏 | 游戏显示欢迎信息，起点在大学正门外，出口方向为 `east`、`south`、`west`。 |
| 输入 `help` | 游戏显示帮助信息和 `go`、`quit`、`help` 三个可用命令。 |
| 在正门外输入 `go north` | 游戏提示 `There is no door!`。当前位置没有改变，接着输入 `go east` 后进入阶梯教室。 |
| 输入 `go east`，再输入 `go west` | 先进入阶梯教室，看到出口 `west`，再返回大学正门外。 |
| 输入 `go` | 游戏提示 `Go where?`，并继续等待下一条命令。 |
| 输入 `look` | 原版提示 `I don't know what you mean...`，并继续等待输入。 |
| 输入 `quit now` | 游戏提示 `Quit what?`，并继续等待输入。 |
| 输入 `quit` | 游戏显示 `Thank you for playing.  Good bye.`，随后退出。 |

### 房间与出口

| 房间 | 出口与目的地 |
| --- | --- |
| 大学正门外（起点） | `east` 到阶梯教室，`south` 到计算机实验室，`west` 到校园酒吧 |
| 阶梯教室 | `west` 到大学正门外 |
| 计算机实验室 | `north` 到大学正门外，`east` 到计算机行政办公室 |
| 计算机行政办公室 | `west` 到计算机实验室 |
| 校园酒吧 | `east` 到大学正门外 |

### 原版回归验证

我用下面这组输入走遍原版的五个房间，并检查帮助、错误提示和退出。编译原版 `a5ea747` 和仅重构分派后的 `166a468`，分别将输入传给游戏入口，比较得到的终端输出完全一致。

```sh
printf '%s\n' help 'go north' 'go east' 'go west' \
  'go south' 'go east' 'go west' 'go north' 'go west' 'go east' \
  go look 'quit now' quit
```

## 命令分派改进

原来的 `processCommand()` 用多段条件判断分派 `help`、`go` 和 `quit`。我把这三个命令注册到 `Map<String, CommandHandler>`，由 `processCommand()` 按命令词查找处理器。处理器用返回值通知主循环是否退出，未知命令仍由分派方法提示。后来加入 `look` 和 `back` 时，我在 `CommandWords` 中登记命令词，再把对应处理器注册到映射中。

## 功能扩充一：房间物品与 `look`

我给 `Room` 加了物品列表，用 `Item` 保存每件物品的描述和重量，重量按克记录。在游戏的命令表中注册了 `look`，帮助列表也会显示它。输入 `look` 可以查看当前位置、出口和全部物品。阶梯教室里放了 650 克的教材和 20 克的粉笔，起点是空房间，查看时会显示 `No items here.`。

## 功能扩充二：多步 `back`

我在 `Game` 中用栈保存每次成功移动前所在的房间。每输入一次 `back` 就取出最近记录的房间，连续输入可以沿原路退回起点。移动失败时不会写入记录，历史为空时会显示 `There is no previous room.`。

从正门外依次输入 `go south`、`go east`，再输入两次 `back`，就会经计算机实验室回到正门外。`back` 带参数时会提示 `Usage: back`。

## 功能扩充三：传送房间

我在计算机行政办公室加了一个 `up` 出口。从正门外依次输入 `go south`、`go east`、`go up`，进入传送房间后会立即随机到达正门外、阶梯教室、校园酒吧或计算机实验室。游戏会提示传送并显示落点的描述和出口。

传送房间使用 `Room` 表示，由 `Game` 在进入时随机选择落点。进入传送房间和到达落点共用一条移动记录。传送后输入一次 `back` 就能回到办公室，再输入 `back` 可以继续沿路线回退。

## 运行与测试

我用 OpenJDK 24.0.2 重跑了三项测试。

| 测试 | 检查内容 | 结果 |
| --- | --- | --- |
| `RoomLookTest` | 空房间、多件物品及重量、帮助列表、移动前后的 `look` 输出 | 通过 |
| `GameBackTest` | 连续回退、历史为空、无效方向和参数，以及回退后重新移动 | 通过 |
| `GameTeleportTest` | 控制随机选择依次覆盖四个落点，核对 `look` 和传送后的多步回退 | 通过 |

在项目根目录执行下面的命令。前三条 `java` 命令运行测试，最后一条启动游戏。进入游戏后可输入 `help` 查看可用命令。

```sh
(
  set -e
  test_classes=$(mktemp -d)
  trap 'rm -rf -- "$test_classes"' EXIT
  javac -encoding UTF-8 -d "$test_classes" src/cn/edu/whut/sept/zuul/*.java test/*.java
  java -cp "$test_classes" cn.edu.whut.sept.zuul.RoomLookTest
  java -cp "$test_classes" cn.edu.whut.sept.zuul.GameBackTest
  java -cp "$test_classes" cn.edu.whut.sept.zuul.GameTeleportTest
  java -cp "$test_classes" cn.edu.whut.sept.zuul.Main
)
```
