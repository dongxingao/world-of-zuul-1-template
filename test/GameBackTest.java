package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

/** 验证连续回退、空历史以及无效输入对回退记录的影响。 */
public final class GameBackTest
{
    private GameBackTest()
    {
    }

    /**
     * 通过游戏入口运行命令序列并验证每条命令的结果。
     *
     * @param args 命令行参数
     * @throws UnsupportedEncodingException 无法创建 UTF-8 输出流时抛出
     */
    public static void main(String[] args) throws UnsupportedEncodingException
    {
        String[] commands = {
            "back", "go south", "go east", "go north", "go", "back east",
            "back", "back", "back", "go east", "back", "back", "quit"
        };
        String outside = "You are outside the main entrance of the university.";
        String lab = "You are in a computing lab.";
        String noPreviousRoom = "There is no previous room.";
        String[] expected = {
            noPreviousRoom, lab, "You are in the computing admin office.",
            "There is no door!", "Go where?", "Usage: back",
            lab, outside, noPreviousRoom, "You are in a lecture theater.",
            outside, noPreviousRoom, "Thank you for playing.  Good bye."
        };

        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        String input = String.join("\n", commands) + "\n";
        try (PrintStream captured = new PrintStream(output, true, "UTF-8")) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(captured);
            Main.main(new String[0]);
        }
        finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }

        String transcript = new String(output.toByteArray(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        String[] responses = transcript.split("(?m)^> ");
        if (responses.length != commands.length + 1) {
            throw new AssertionError("Unexpected command transcript:\n" + transcript);
        }
        for (int i = 0; i < commands.length; i++) {
            if (!responses[i + 1].startsWith(expected[i] + "\n")) {
                throw new AssertionError(commands[i] + " should show [" + expected[i]
                        + "] but got [" + responses[i + 1] + "]");
            }
        }
        System.out.println("GameBackTest passed.");
    }
}
