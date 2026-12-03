package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 表示地图中的一个房间，保存房间描述和各方向出口连接的房间。
 */
public class Room
{
    /** 用于描述房间位置的文字。 */
    private String description;
    /** 从出口方向到目标房间的映射。 */
    private HashMap<String, Room> exits;

    /**
     * 创建房间并初始化空的出口映射。
     *
     * @param description 房间的位置描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 设置指定方向的出口，覆盖该方向已有的连接。
     *
     * @param direction 出口方向，如 {@code east}
     * @param neighbor 此出口连接的目标房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的位置描述。
     *
     * @return 创建房间时提供的描述文字
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 生成进入房间时显示的文字。
     *
     * @return 包含位置描述和出口列表的两行文字
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 将出口映射中的方向拼接成一行文字。
     *
     * @return 以 {@code Exits:} 开头的出口列表，方向顺序由映射遍历决定
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 查询指定方向连接的房间。
     *
     * @param direction 要查询的出口方向
     * @return 出口连接的房间，没有对应出口时返回 {@code null}
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}


