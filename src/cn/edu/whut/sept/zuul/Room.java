package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 表示地图中的一个房间，保存描述、出口和房间内的物品。
 */
public class Room
{
    /** 用于描述房间位置的文字。 */
    private String description;
    /** 从出口方向到目标房间的映射。 */
    private HashMap<String, Room> exits;
    /** 按添加顺序保存房间内的物品。 */
    private final List<Item> items = new ArrayList<>();

    /**
     * 创建房间并初始化空的出口映射和物品列表。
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
     * 将一件物品放入房间。
     *
     * @param item 要添加的物品
     * @throws NullPointerException 物品为 {@code null} 时抛出
     */
    public void addItem(Item item)
    {
        items.add(Objects.requireNonNull(item));
    }

    /**
     * 生成供玩家查看的物品列表。
     *
     * @return 各件物品的描述和重量，空房间返回 {@code No items here.}
     */
    public String getItemDescription()
    {
        if (items.isEmpty()) {
            return "No items here.";
        }

        StringBuilder description = new StringBuilder("Items:");
        for (Item item : items) {
            description.append("\n- ").append(item.getDescription())
                    .append(" (").append(item.getWeightInGrams()).append(" g)");
        }
        return description.toString();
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


