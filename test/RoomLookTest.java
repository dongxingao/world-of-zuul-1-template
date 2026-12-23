package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

/** 验证房间物品列表与 {@code look} 命令。 */
public final class RoomLookTest
{
    private RoomLookTest()
    {
    }

    /**
     * 运行测试，检查失败时抛出错误。
     *
     * @param args 命令行参数
     * @throws UnsupportedEncodingException 无法创建 UTF-8 输出流时抛出
     */
    public static void main(String[] args) throws UnsupportedEncodingException
    {
        testRoomItems();
        testLookCommand();
        System.out.println("RoomLookTest passed.");
    }

    private static void testRoomItems()
    {
        Room room = new Room("in a test room");
        assertEquals("No items here.", room.getItemDescription());

        room.addItem(new Item("a pencil", 5));
        room.addItem(new Item("a notebook", 120));
        room.addItem(new Item("a second pencil", 5));
        assertEquals("Items:\n- a pencil (5 g)\n- a notebook (120 g)\n- a second pencil (5 g)",
                room.getItemDescription());
    }

    private static void testLookCommand() throws UnsupportedEncodingException
    {
        String commands = "help\nlook\ngo east\nlook\ngo west\nlook\nquit\n";
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (PrintStream captured = new PrintStream(output, true, "UTF-8")) {
            System.setIn(new ByteArrayInputStream(commands.getBytes(StandardCharsets.UTF_8)));
            System.setOut(captured);
            Main.main(new String[0]);
        }
        finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }

        String transcript = new String(output.toByteArray(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        String[] responses = transcript.split("(?m)^> ");
        if (responses.length != 8) {
            throw new AssertionError("Unexpected command transcript:\n" + transcript);
        }
        assertContains(responses[1], "go  quit  help  look  back");
        assertContains(responses[2], "You are outside the main entrance of the university.\n");
        assertContains(responses[2], "\nNo items here.\n");
        assertEquals("You are in a lecture theater.\nExits: west\n", responses[3]);
        assertEquals("You are in a lecture theater.\nExits: west\nItems:\n"
                + "- a course textbook (650 g)\n- a piece of chalk (20 g)\n", responses[4]);
        assertEquals(responses[2], responses[6]);
        assertEquals("Thank you for playing.  Good bye.\n", responses[7]);
    }

    private static void assertEquals(String expected, String actual)
    {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected [" + expected + "] but got [" + actual + "]");
        }
    }

    private static void assertContains(String actual, String expectedFragment)
    {
        if (!actual.contains(expectedFragment)) {
            throw new AssertionError("Expected [" + actual + "] to contain [" + expectedFragment + "]");
        }
    }
}
