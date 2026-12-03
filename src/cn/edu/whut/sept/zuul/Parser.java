package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 从终端读取一行输入，将命令词及其可选参数封装为 {@link Command}。
 */
public class Parser
{
    /** 用于验证命令词并显示可用命令的列表。 */
    private CommandWords commands;
    /** 从标准输入逐行读取玩家指令。 */
    private Scanner reader;

    /**
     * 初始化命令列表和标准输入读取器。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 显示输入提示并读取一行，取其中前两个以空白分隔的词。
     *
     * @return 包含命令词和可选参数的对象，空行或无效命令的命令词为 {@code null}
     * @throws java.util.NoSuchElementException 标准输入已结束，无法读取下一行时抛出
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        // 第一个词用于识别命令，第二个词用于传递参数，其余内容忽略。
        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();   
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 将可用命令列表输出到终端，供游戏帮助使用。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
