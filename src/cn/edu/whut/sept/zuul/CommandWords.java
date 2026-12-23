package cn.edu.whut.sept.zuul;

/**
 * 提供有效命令词的查询和显示功能。
 */
public class CommandWords
{
    /** 有效命令词，数组顺序也决定帮助中的显示顺序。 */
    private static final String[] validCommands = {
            "go", "quit", "help", "look", "back"
    };

    /**
     * 创建命令词查询对象，由所有实例共用静态命令列表。
     */
    public CommandWords()
    {
    }

    /**
     * 按原样匹配输入词与有效命令列表。
     *
     * @param aString 待验证的输入词，可以为 {@code null}
     * @return 输入词与列表中任意命令完全一致时返回 {@code true}
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 按列表顺序在终端输出所有有效命令词。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
