# World of Zuul 实践报告

## 原版结构

参见 [原版 UML 类图](doc/zuul.puml)，图中列出了六个类的字段、方法和关系。该图使用 PlantUML 编写，可用 PlantUML 插件或在线 PlantUML 工具生成图片。

## 原版运行与行为记录

这次我先把原版运行起来，记录启动、帮助、移动和退出时的表现。我在 `world-of-zuul-1-template` 目录执行 `../run.sh`，脚本用 `javac` 编译 `src` 下的 Java 文件，再启动 `cn.edu.whut.sept.zuul.Main`。运行环境是 OpenJDK 24.0.2。

| 操作 | 我的记录 |
| --- | --- |
| 启动游戏 | 游戏显示欢迎信息，起点在大学正门外，出口方向为 `east`、`south`、`west`。 |
| 输入 `help` | 游戏显示帮助信息和 `go`、`quit`、`help` 三个可用命令。 |
| 在正门外输入 `go north` | 游戏提示 `There is no door!`。当前位置没有改变，接着输入 `go east` 后进入阶梯教室。 |
| 输入 `go east`，再输入 `go west` | 先进入阶梯教室，看到出口 `west`，再返回大学正门外。 |
| 输入 `go` | 游戏提示 `Go where?`，并继续等待下一条命令。 |
| 输入 `look` | 当前版本不识别该命令，提示 `I don't know what you mean...`，并继续等待输入。 |
| 输入 `quit now` | 游戏提示 `Quit what?`，并继续等待输入。 |
| 输入 `quit` | 游戏显示 `Thank you for playing.  Good bye.`，随后退出。 |

从运行结果看，原版支持帮助、房间移动和退出。输入的方向没有出口、命令缺少参数或命令不在可用列表中时，游戏会给出提示，并继续接收输入。

### 房间与出口

| 房间 | 出口与目的地 |
| --- | --- |
| 大学正门外（起点） | `east` 到阶梯教室，`south` 到计算机实验室，`west` 到校园酒吧 |
| 阶梯教室 | `west` 到大学正门外 |
| 计算机实验室 | `north` 到大学正门外，`east` 到计算机行政办公室 |
| 计算机行政办公室 | `west` 到计算机实验室 |
| 校园酒吧 | `east` 到大学正门外 |

### 复现过程

我用下面这组命令检查了帮助、错误提示、移动和退出，也走过了地图中的五个房间。在项目目录运行即可重放。

```sh
printf '%s\n' help 'go north' 'go east' 'go west' \
  'go south' 'go east' 'go west' 'go north' 'go west' 'go east' \
  go look 'quit now' quit | ../run.sh
```

这组命令记录的是原版行为。查看加入 `look` 后的测试方法见下文。

## 命令分派改进

原来的 `processCommand()` 用多段条件判断处理 `help`、`go` 和 `quit`。现在由 `commandHandlers` 保存命令词和处理方法的对应关系，初始化时注册现有命令。收到输入后，`processCommand()` 查找处理方法并执行。之后增加命令时，可以添加处理方法并注册对应命令词，避免继续扩展条件分支。

未知命令的提示、帮助内容、移动规则和退出行为保持原有表现。命令分派使用的 `CommandHandler` 接口已补充到 [UML 类图](doc/zuul.puml)。

## 功能扩充一：房间物品与 `look`

我给 `Room` 加了物品列表，用 `Item` 保存每件物品的描述和重量，重量按克记录。在游戏的命令表中注册了 `look`，帮助列表也会显示它。输入 `look` 可以查看当前位置、出口和全部物品。阶梯教室里放了 650 克的教材和 20 克的粉笔，起点是空房间，查看时会显示 `No items here.`。

我在 `RoomLookTest` 中检查了空房间和多件物品的显示，也用 `help`、`look`、`go east`、`look`、`go west`、`look`、`quit` 走了一遍实际的命令流程。

## 功能扩充二：多步 `back`

我在 `Game` 中用栈保存每次成功移动前所在的房间。每输入一次 `back` 就取出最近记录的房间，连续输入可以沿原路退回起点。移动失败时不会写入记录，历史为空时会显示 `There is no previous room.`。

`GameBackTest` 从大学正门外走到计算机实验室，再进入计算机行政办公室，中途尝试走错方向、漏输方向和给 `back` 加参数。测试检查了两次回退后能回到起点，以及回到起点重新移动后还能回退。

## 功能扩充三：传送房间

我在计算机行政办公室加了一个 `up` 出口。从正门外依次输入 `go south`、`go east`、`go up`，进入传送房间后会立即随机到达正门外、阶梯教室、校园酒吧或计算机实验室。游戏会提示传送并显示落点的描述和出口。

进入传送房间和到达落点共用一条移动记录。传送后输入一次 `back` 就能回到办公室，再输入 `back` 可以继续沿路线回退。`GameTeleportTest` 依次验证了四个落点，检查了每个落点的 `look` 输出和传送后的回退。

## 运行测试

在项目根目录运行以下命令，检查房间物品、多步回退和传送房间。

```sh
(
  set -e
  test_classes=$(mktemp -d)
  trap 'rm -rf -- "$test_classes"' EXIT
  javac -encoding UTF-8 -d "$test_classes" src/cn/edu/whut/sept/zuul/*.java test/*.java
  java -cp "$test_classes" cn.edu.whut.sept.zuul.RoomLookTest
  java -cp "$test_classes" cn.edu.whut.sept.zuul.GameBackTest
  java -cp "$test_classes" cn.edu.whut.sept.zuul.GameTeleportTest
)
```
