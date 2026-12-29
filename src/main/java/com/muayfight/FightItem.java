package com.muayfight;

import net.minecraft.world.item.Item;

public class FightItem extends Item {
    public final Style style;

    public FightItem(Style style) {
        super(new Item.Properties().stacksTo(1));
        this.style = style;
    }
}
