package cn.edu.whut.sept.zuul;

/**
 * 保存一次输入的命令词和可选参数，供游戏主循环处理。
 */
public class Command
{
    /** 已识别的命令词，未知命令用 {@code null} 表示。 */
    private String commandWord;
    /** 输入中的第二个词，省略时为 {@code null}。 */
    private String secondWord;

    /**
     * 保存解析后的命令词与参数。
     *
     * @param firstWord 命令词，未知命令传入 {@code null}
     * @param secondWord 可选参数，省略时传入 {@code null}
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 返回用于分派处理的命令词。
     *
     * @return 已识别的命令词，未知命令返回 {@code null}
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 返回命令的可选参数。
     *
     * @return 输入中的第二个词，省略时返回 {@code null}
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断输入的命令词是否未被识别。
     *
     * @return 命令词为 {@code null} 时返回 {@code true}
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断输入是否包含第二个词。
     *
     * @return 存在第二个词时返回 {@code true}
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
