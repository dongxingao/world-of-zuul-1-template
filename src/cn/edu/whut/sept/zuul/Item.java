package cn.edu.whut.sept.zuul;

import java.util.Objects;

/**
 * 表示房间中的物品，记录描述和以克为单位的重量。
 */
public final class Item
{
    /** 玩家查看物品时看到的描述。 */
    private final String description;
    /** 物品重量，单位为克。 */
    private final int weightInGrams;

    /**
     * 创建物品并记录其描述和重量。
     *
     * @param description 物品描述
     * @param weightInGrams 物品重量，单位为克
     * @throws NullPointerException 物品描述为 {@code null} 时抛出
     * @throws IllegalArgumentException 重量为负数时抛出
     */
    public Item(String description, int weightInGrams)
    {
        this.description = Objects.requireNonNull(description);
        if (weightInGrams < 0) {
            throw new IllegalArgumentException("Item weight must be non-negative.");
        }
        this.weightInGrams = weightInGrams;
    }

    /**
     * 获取物品描述。
     *
     * @return 创建物品时提供的描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 获取物品重量。
     *
     * @return 以克为单位的物品重量
     */
    public int getWeightInGrams()
    {
        return weightInGrams;
    }
}
