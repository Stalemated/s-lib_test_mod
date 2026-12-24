package com.stalemated.libtest.config.model;

import com.stalemated.lib.config.annotation.Comment;
import com.stalemated.lib.config.annotation.Ignore;
import com.stalemated.lib.config.annotation.ItemDropdown;
import com.stalemated.lib.config.annotation.Nest;
import com.stalemated.lib.config.annotation.RangeDouble;
import com.stalemated.lib.config.annotation.RangeFloat;
import com.stalemated.lib.config.annotation.RangeInt;
import com.stalemated.lib.config.annotation.RangeLong;
import com.stalemated.lib.config.annotation.Sync;
import com.stalemated.lib.config.annotation.Title;
import com.stalemated.lib.config.network.SyncMode;
import com.stalemated.lib.util.ResourceIds;
import com.stalemated.lib.util.math.Easing;
import com.stalemated.libtest.config.nested.CategorySettings;
import com.stalemated.libtest.config.nested.DummyEnchantmentRules;
import com.stalemated.libtest.config.nested.DummyTooltipEntry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.UUID;
import java.util.regex.Pattern;

public class TestModConfigLocal {

    @Title("primitives")
    @Comment("""
            ====================================================================================================
            1. Primitives & Numeric Constraints
            ====================================================================================================
            Demonstrates basic primitive types, numeric boundaries (@Range annotations), enums, and @Ignore.

            Integer with range bounds [-100 to 1000]
            """)
    @RangeInt(min = -100, max = 1000)
    public int testInt = 50;

    @Comment("Long integer with range bounds [-10000 to 100000]")
    @RangeLong(min = -10000L, max = 100000L, step = 500L)
    public long testLong = 25000L;

    @Comment("Floating-point value with range bounds [0.0 to 5.0]")
    @RangeFloat(min = 0.0f, max = 5.0f)
    public float testFloat = 2.5f;

    @Comment("Double-precision floating-point value with range bounds [-50.0 to 50.0]")
    @RangeDouble(min = -50.0, max = 50.0)
    public double testDouble = 25.0;

    @Comment("Basic boolean toggle")
    public boolean testBoolean = true;

    @Comment("Standard text string option")
    public String testString = "Hello World!";

    @Comment("Enum option (serialized by name: OPTION_A, OPTION_B, OPTION_C)")
    public TestEnum testEnum = TestEnum.OPTION_B;

    @Comment("Animation curve named by S-Lib through @SharedEnumNames (LINEAR, EASE_IN_SINE, ... EASE_IN_OUT_EXPO)")
    public Easing fadeCurve = Easing.EASE_OUT_CUBIC;

    @Comment("Animation curve whose LINEAR name comes from this mod's lang file; S-Lib names the others")
    public Easing slideCurve = Easing.LINEAR;

    @Comment("Ignored field demonstrating @Ignore (excluded from serialization, disk, and network)")
    @Ignore
    public String ignoredField = "This field is ignored by S-Lib";

    @Title("adapters")
    @Comment("""
            ====================================================================================================
            2. Built-in Type Adapters
            ====================================================================================================
            Demonstrates S-Lib's built-in adapters for AWT Color, Minecraft TextColor, Pattern, Identifier, and UUID.

            Standard opaque AWT Color (RGB)
            """)
    public Color primaryColor = new Color(70, 130, 180);

    @Comment("AWT Color with transparency / alpha channel (RGBA)")
    public Color translucentAccent = new Color(255, 105, 180, 128);

    @Comment("Named Minecraft TextColor (canonical color name e.g. 'gold')")
    public TextColor chatHighlightColor = TextColor.fromLegacyFormat(ChatFormatting.GOLD);

    @Comment("Custom RGB Minecraft TextColor (formatted as #RRGGBB hex)")
    public TextColor customRgbTextColor = TextColor.fromRgb(0x55FF55);

    @Comment("Compiled regex Pattern for item/entity filtering")
    public Pattern itemFilterRegex = Pattern.compile("minecraft:.*_pickaxe");

    @Comment("Direct Minecraft Item/Block identifier binding (uses Item dropdown without #tags)")
    @ItemDropdown(allowTags = false)
    public ResourceLocation favoriteWeapon = ResourceIds.of("minecraft", "netherite_sword");

    @Comment("Namespaced Identifier for sound events or custom registries")
    public ResourceLocation soundEffectId = ResourceIds.of("minecraft", "entity.player.levelup");

    @Comment("Standard UUID string serialization")
    public UUID playerProfileId = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Title("collections")
    @Comment("""
            ====================================================================================================
            3. Native Leaf Collections (No @Nest Needed)
            ====================================================================================================
            S-Lib automatically detects collections of primitives and built-in adapter types as leaves.

            Palette list of AWT Colors
            """)
    public List<Color> colorPalette = new ArrayList<>(List.of(
            new Color(255, 0, 0),
            new Color(0, 255, 0),
            new Color(0, 0, 255)
    ));

    @Comment("List of Minecraft TextColors (supports both named and hex colors)")
    public List<TextColor> statusIndicators = new ArrayList<>(List.of(
            Objects.requireNonNull(TextColor.fromLegacyFormat(ChatFormatting.GREEN)),
            Objects.requireNonNull(TextColor.fromLegacyFormat(ChatFormatting.YELLOW)),
            Objects.requireNonNull(TextColor.fromLegacyFormat(ChatFormatting.RED))
    ));

    @Comment("List of registered Minecraft Item or #Tag strings (supports items, #tags, and * wildcards)")
    @ItemDropdown
    public List<String> itemBlacklist = new ArrayList<>(List.of(
            "minecraft:tnt",
            "minecraft:lava_bucket",
            "#minecraft:logs"
    ));

    @Comment("List of dimension identifiers")
    public List<ResourceLocation> allowedDimensions = new ArrayList<>(List.of(
            ResourceIds.of("minecraft", "overworld"),
            ResourceIds.of("minecraft", "the_nether"),
            ResourceIds.of("minecraft", "the_end")
    ));

    @Comment("Key-value translation aliases map with native primitive string leaves")
    public Map<String, String> translationAliases = new TreeMap<>(Map.of(
            "gui.confirm", "Acknowledge",
            "gui.dismiss", "Decline"
    ));

    @Title("network_modes")
    @Comment("""
            ====================================================================================================
            4. Network & Sync Modes (Inert Local Test)
            ====================================================================================================
            In LocalConfigManager, @Sync annotations MUST HAVE ZERO EFFECT.

            Marked as OVERRIDE_CLIENT: Under LocalConfigManager, this must NOT accept server overrides.
            """)
    @Sync(SyncMode.OVERRIDE_CLIENT)
    @RangeInt(min = 0, max = 500)
    public int serverDrivenInt = 100;

    @Comment("Marked as INFORM_SERVER: Under LocalConfigManager, this must NOT dispatch a C2S packet.")
    @Sync(SyncMode.INFORM_SERVER)
    public String clientPreferences = "high_performance";

    @Comment("Marked as NONE: Standard local behavior.")
    @Sync(SyncMode.NONE)
    public boolean localClientToggle = true;

    @Title("enchantment_rules")
    @Comment("""
            ====================================================================================================
            5. Unrestricted Enchanting Simulation (Map with Nested POJOs via @Nest)
            ====================================================================================================
            Simulates a complex map mapping enchantment identifiers to nested rule objects.
            """)
    @Nest
    public Map<String, DummyEnchantmentRules> enchantmentRules = new TreeMap<>(Map.of(
            "minecraft:mending", new DummyEnchantmentRules(
                    List.of(ResourceIds.of("minecraft", "infinity")),
                    List.of(ResourceIds.of("minecraft", "unbreaking")),
                    1,
                    true
            ),
            "minecraft:sharpness", new DummyEnchantmentRules(
                    List.of(ResourceIds.of("minecraft", "smite"), ResourceIds.of("minecraft", "bane_of_arthropods")),
                    List.of(),
                    2,
                    false
            )
    ));

    @Title("tooltip_entries")
    @Comment("""
            ====================================================================================================
            6. Custom Tooltip API Simulation (List with Nested POJOs via @Nest)
            ====================================================================================================
            Simulates a list of complex tooltip entries using nested POJOs with enums, colors, and constraints.
            """)
    @Nest
    @Sync(SyncMode.NONE)
    public List<DummyTooltipEntry> tooltipEntries = new ArrayList<>(List.of(
            new DummyTooltipEntry()
    ));

    @Title("visualSettings")
    @Comment("""
            ====================================================================================================
            7. Hierarchical Nested Categories (@Nest POJOs)
            ====================================================================================================
            Demonstrates multi-level nested categories with UI/Visual preferences and sub-categories.
            """)
    @Nest
    public CategorySettings visualSettings = new CategorySettings();
}
