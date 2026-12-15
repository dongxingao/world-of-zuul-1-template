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

重构命令分派后，可以重放这组输入，检查移动、错误提示和退出行为。若将 `look` 加入游戏，则应更新帮助列表和 `look` 的预期结果。

## 命令分派改进

原来的 `processCommand()` 用多段条件判断处理 `help`、`go` 和 `quit`。现在由 `commandHandlers` 保存命令词和处理方法的对应关系，初始化时注册现有命令。收到输入后，`processCommand()` 查找处理方法并执行。之后增加命令时，可以添加处理方法并注册对应命令词，避免继续扩展条件分支。

未知命令的提示、帮助内容、移动规则和退出行为保持原有表现。命令分派使用的 `CommandHandler` 接口已补充到 [UML 类图](doc/zuul.puml)。
