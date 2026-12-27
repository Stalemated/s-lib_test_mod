package com.stalemated.libtest.config.nested;

import com.stalemated.lib.config.annotation.Comment;
import com.stalemated.lib.config.annotation.EnabledIf;
import com.stalemated.lib.config.annotation.ItemDropdown;
import com.stalemated.lib.config.annotation.RangeInt;
import net.minecraft.network.chat.TextColor;

import java.util.ArrayList;
import java.util.List;

public class ItemRule {

    @Comment("Name on the button of this rule (a blank name shows as Unnamed)")
    public String name = "New Rule";

    @Comment("Color of the name on the button")
    public TextColor color = TextColor.fromRgb(0xFFFFFF);

    @Comment("Items and #tags of this rule")
    @ItemDropdown
    public List<String> targets = new ArrayList<>();

    @Comment("Whether the items glow")
    public boolean glow = false;

    @Comment("Glow strength [1 - 10] (needs glow of the same rule)")
    @EnabledIf("glow")
    @RangeInt(min = 1, max = 10)
    public int glowStrength = 5;

    public ItemRule() {
    }

    public ItemRule(String name, TextColor color, List<String> targets, boolean glow) {
        this.name = name;
        this.color = color;
        this.targets = new ArrayList<>(targets);
        this.glow = glow;
    }
}
