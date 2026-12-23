package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/** 验证传送房间的所有落点和传送后的回退行为。 */
public final class GameTeleportTest
{
    private GameTeleportTest()
    {
    }

    /**
     * 依次选择各个落点并验证命令输出。
     *
     * @param args 命令行参数
     * @throws UnsupportedEncodingException 无法创建 UTF-8 输出流时抛出
     */
    public static void main(String[] args) throws UnsupportedEncodingException
    {
        String[] destinations = {
            "You are outside the main entrance of the university.",
            "You are in a lecture theater.",
            "You are in the campus pub.",
            "You are in a computing lab."
        };
        Random random = new Random() {
            private int nextIndex;

            @Override
            public int nextInt(int bound)
            {
                if (bound != destinations.length || nextIndex >= bound) {
                    throw new AssertionError("Unexpected teleport selection: " + nextIndex + "/" + bound);
                }
                return nextIndex++;
            }
        };

        StringBuilder input = new StringBuilder("go south\ngo east\n");
        for (int i = 0; i < destinations.length; i++) {
            input.append("go up\nlook\nback\n");
        }
        input.append("back\nback\nback\nquit\n");

        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(output, true, "UTF-8")) {
            System.setIn(new ByteArrayInputStream(input.toString().getBytes(StandardCharsets.UTF_8)));
            System.setOut(captured);
            new Game(random).play();
        }
        finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }

        String transcript = new String(output.toByteArray(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        String[] responses = transcript.split("(?m)^> ");
        int expectedLength = 1 + 2 + destinations.length * 3 + 4;
        if (responses.length != expectedLength) {
            throw new AssertionError("Unexpected command transcript:\n" + transcript);
        }

        String office = "You are in the computing admin office.\n";
        String teleportMessage = "You enter the teleport room and are teleported.\n";
        assertStartsWith(responses[1], "You are in a computing lab.\n");
        assertStartsWith(responses[2], office);
        int responseIndex = 3;
        for (String destination : destinations) {
            assertStartsWith(responses[responseIndex++], teleportMessage + destination + "\n");
            assertStartsWith(responses[responseIndex++], destination + "\n");
            assertStartsWith(responses[responseIndex++], office);
        }
        assertStartsWith(responses[responseIndex++], "You are in a computing lab.\n");
        assertStartsWith(responses[responseIndex++], "You are outside the main entrance of the university.\n");
        assertStartsWith(responses[responseIndex++], "There is no previous room.\n");
        assertStartsWith(responses[responseIndex], "Thank you for playing.  Good bye.\n");
        System.out.println("GameTeleportTest passed.");
    }

    private static void assertStartsWith(String actual, String expectedPrefix)
    {
        if (!actual.startsWith(expectedPrefix)) {
            throw new AssertionError("Expected [" + expectedPrefix + "] but got [" + actual + "]");
        }
    }
}
