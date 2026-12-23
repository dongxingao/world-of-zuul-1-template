package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 管理 World of Zuul 游戏地图、玩家位置和命令循环。
 * 创建游戏实例后，调用 {@link #play()} 开始接收并处理玩家指令。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game
{
    /** 将玩家输入解析为命令并提供可用命令列表。 */
    private Parser parser;
    /** 玩家当前所在的房间，可用于查找移动方向对应的出口。 */
    private Room currentRoom;
    /** 保存每次成功移动前所在的房间。 */
    private final Deque<Room> roomHistory = new ArrayDeque<>();
    /** 将命令词映射到对应的处理逻辑。 */
    private final Map<String, CommandHandler> commandHandlers;
    /** 进入后立即触发传送的房间。 */
    private Room teleportRoom;
    /** 传送可能到达的普通房间。 */
    private Room[] teleportDestinations;
    /** 用于选择传送落点。 */
    private final Random random;

    /**
     * 创建游戏地图，将玩家放在大学正门外，并初始化命令解析器。
     */
    public Game()
    {
        this(new Random());
    }

    /**
     * 使用指定的随机数生成器创建游戏。
     *
     * @param random 用于选择传送落点的随机数生成器
     */
    Game(Random random)
    {
        this.random = random;
        createRooms();
        parser = new Parser();
        commandHandlers = new HashMap<>();
        registerCommandHandlers();
    }

    /** 注册游戏支持的命令及其处理方法。 */
    private void registerCommandHandlers()
    {
        commandHandlers.put("help", command -> {
            printHelp();
            return false;
        });
        commandHandlers.put("go", command -> {
            goRoom(command);
            return false;
        });
        commandHandlers.put("quit", this::quit);
        commandHandlers.put("look", command -> {
            lookAround();
            return false;
        });
        commandHandlers.put("back", command -> {
            goBack(command);
            return false;
        });
    }

    /**
     * 创建地图，设置出口、传送落点和示例物品，将大学正门外设为起点。
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");
        teleportRoom = new Room("in a teleport room");

        // 出口是单向连接，需要分别设置往返方向。
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);
        office.setExit("up", teleportRoom);
        teleportDestinations = new Room[] {outside, theater, pub, lab};

        theater.addItem(new Item("a course textbook", 650));
        theater.addItem(new Item("a piece of chalk", 20));

        currentRoom = outside;
    }

    /**
     * 显示欢迎信息，循环读取并处理命令，收到有效的退出命令后结束游戏。
     */
    public void play()
    {
        printWelcome();

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向终端输出欢迎信息、帮助提示和起点的完整描述。
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 根据命令词查找并执行对应的处理方法，未知命令会显示提示。
     *
     * @param command 解析器根据玩家输入生成的命令
     * @return 命令要求结束游戏时返回 {@code true}
     */
    private boolean processCommand(Command command)
    {
        if(command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        CommandHandler handler = commandHandlers.get(command.getCommandWord());
        if (handler == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }
        return handler.handle(command);
    }

    /**
     * 响应 {@code help}，在终端显示游戏提示和解析器提供的命令列表。
     */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /** 响应 {@code look}，显示当前房间的描述、出口和物品。 */
    private void lookAround()
    {
        System.out.println(currentRoom.getLongDescription());
        System.out.println(currentRoom.getItemDescription());
    }

    /**
     * 响应 {@code go}，沿指定出口移动。进入传送房间时，显示实际落点的描述。
     * 省略方向或对应出口不存在时，输出提示并保持当前位置。
     *
     * @param command 待执行的移动命令，第二个词为出口方向
     */
    private void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
            return;
        }

        if (nextRoom == teleportRoom) {
            nextRoom = teleportDestinations[random.nextInt(teleportDestinations.length)];
            System.out.println("You enter the teleport room and are teleported.");
        }

        roomHistory.push(currentRoom);
        currentRoom = nextRoom;
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 响应 {@code back}，取出最近一次移动前所在的房间并返回。
     *
     * @param command 待执行的回退命令，应不带参数
     */
    private void goBack(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Usage: back");
            return;
        }

        Room previousRoom = roomHistory.poll();
        if (previousRoom == null) {
            System.out.println("There is no previous room.");
            return;
        }

        currentRoom = previousRoom;
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 检查 {@code quit} 是否可以结束游戏，带参数时提示玩家并继续游戏。
     *
     * @param command 待检查的退出命令
     * @return 退出命令没有参数时返回 {@code true}
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;
        }
    }

    /** 表示接收命令并返回游戏是否应该结束的处理逻辑。 */
    @FunctionalInterface
    private interface CommandHandler
    {
        /**
         * 处理一条游戏命令。
         *
         * @param command 待处理的命令
         * @return 处理后游戏应结束时返回 {@code true}
         */
        boolean handle(Command command);
    }
}
