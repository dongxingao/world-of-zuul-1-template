package cn.edu.whut.sept.zuul;

/**
 * 提供从命令行启动 World of Zuul 游戏的入口。
 */
public class Main {

    /**
     * 创建入口类实例。启动游戏由静态方法 {@link #main(String[])} 完成。
     */
    public Main() {
    }

    /**
     * 创建游戏实例并启动游戏循环。
     *
     * @param args 命令行参数，当前版本不读取这些参数
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
