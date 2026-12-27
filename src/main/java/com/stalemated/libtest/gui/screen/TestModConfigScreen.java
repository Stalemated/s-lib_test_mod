package com.stalemated.libtest.gui.screen;

import com.stalemated.lib.compat.yacl.builder.EntryScreens;
import com.stalemated.lib.compat.yacl.builder.NestListBinding;
import com.stalemated.lib.compat.yacl.builder.YaclCategoryBuilder;
import com.stalemated.lib.compat.yacl.builder.YaclScreenBuilder;
import com.stalemated.lib.compat.yacl.registry.YaclControllerRegistry;
import com.stalemated.lib.config.ConfigManager;
import com.stalemated.libtest.SLibTestMod;
import com.stalemated.libtest.config.TestModConfigRegistry;
import com.stalemated.libtest.config.model.TestModConfig;
import com.stalemated.libtest.config.model.TestModConfigInherited;
import com.stalemated.libtest.config.model.TestModConfigLocal;
import com.stalemated.libtest.config.model.TestShape;
import com.stalemated.libtest.config.nested.DummyEnchantmentRules;
import com.stalemated.libtest.config.nested.ItemRule;
import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TestModConfigScreen {
    private static final List<String> CLIENT_PREFERENCES = List.of("high_performance", "balanced", "high_quality");
    private static final String NUMBER = "\\s*(-?\\d+(?:\\.\\d+)?(?:[eE]-?\\d+)?)\\s*";
    private static final Pattern VECTOR = Pattern.compile(NUMBER + "," + NUMBER + "," + NUMBER);

    private TestModConfigScreen() {
    }

    public static Screen create(Screen parent) {
        return builder(parent, TestModConfigRegistry.CONFIG, TestModConfigRegistry.LOCAL, TestModConfigRegistry.INHERITED, EnchantmentIds::current)
                .generateScreen();
    }

    static YaclScreenBuilder builder(
            Screen parent,
            ConfigManager<TestModConfig> synced,
            ConfigManager<TestModConfigLocal> local,
            ConfigManager<TestModConfigInherited> inherited,
            Supplier<Collection<String>> enchantmentIds
    ) {
        return YaclScreenBuilder.create(parent, Component.translatable("s_lib_test_mod.config.title"), SLibTestMod.MOD_ID)
                .controllerRegistry(controllers())
                .category(synced, "synced", category -> category
                        .label(Component.translatableWithFallback("s_lib_test_mod.client_pack.probe", "Client pack: not loaded"))
                        .group("primitives", group -> group
                                .include("testInt", "testLong", "testFloat", "testDouble", "sliderStep005", "sliderStep0002",
                                        "percentage", "preciseDouble", "testBoolean", "testString", "testEnum"))
                        .group("adapters", group -> group
                                .include("primaryColor", "translucentAccent", "chatHighlightColor", "customRgbTextColor",
                                        "itemFilterRegex", "literalFilter", "favoriteWeapon", "soundEffectId", "playerProfileId", "spawnOffset")
                                .configureOption("playerProfileId", option -> option.available(false)))
                        .listOption("colorPalette")
                        .listOption("statusIndicators")
                        .listOption("shapes")
                        .group("list_elements", group -> group
                                .listElement("statusIndicators", 0, "first_status_indicator", TextColor.fromRgb(0x55FF55))
                                .listElement("shapes", 0, "first_shape", TestShape.ROUND))
                        .listOption("itemBlacklist")
                        .listOption("allowedDimensions")
                        .mapPairsOption("translationAliases")
                        .group("network_modes", group -> group
                                .dropdown("clientPreferences", CLIENT_PREFERENCES)
                                .include("serverInformedInt", "localClientToggle", "localDouble"))
                        .nestedMap("enchantmentRules")
                        .nestedList("tooltipEntries"))
                .category(synced, "visual_settings", category -> category
                        .group("overlay_gate", group -> group.include("testBoolean"))
                        .nested("visualSettings"))
                .category(synced, "enchantment_allowed", category -> category
                        .nestedMapLists("enchantmentRules", allowedEnchantments(enchantmentIds)))
                .category(synced, "tooltip_entries", category -> category
                        .group("tooltip_tools", group -> group
                                .option(button("edit_first_entry", !synced.get().tooltipEntries.isEmpty(),
                                        screen -> TooltipEntryScreen.edit(screen, synced)))
                                .option(button("add_entry", true, screen -> TooltipEntryScreen.add(screen, synced))))
                        .nestedList("tooltipEntries"))
                .category(synced, "item_rules", category -> category
                        .group("pending_edit", group -> group.include("testInt"))
                        .nestedListScreens("itemRules", "item_rule", itemRules()))
                .category(HandMadeCategory::create)
                .category(local, "local", YaclCategoryBuilder::autoGenerate)
                .category(inherited, "inherited", YaclCategoryBuilder::autoGenerate);
    }

    private static ButtonOption button(String key, boolean available, UnaryOperator<Screen> opened) {
        return ButtonOption.createBuilder()
                .name(Component.translatable("s_lib_test_mod.option." + key))
                .description(OptionDescription.of(Component.translatable("s_lib_test_mod.option." + key + ".desc")))
                .available(available)
                .action((screen, option) -> show(opened.apply(screen)))
                .text(Component.empty())
                .build();
    }

    private static void show(Screen screen) {
        //? if <26.2 {
        Minecraft.getInstance().setScreen(screen);
        //?} else {
        /*Minecraft.getInstance().gui.setScreen(screen);
        *///?}
    }

    private static NestListBinding<DummyEnchantmentRules> allowedEnchantments(Supplier<Collection<String>> enchantmentIds) {
        return NestListBinding.of(ResourceLocation.class,
                        (DummyEnchantmentRules rules) -> rules.allowed,
                        (DummyEnchantmentRules rules, List<ResourceLocation> allowed) -> rules.allowed = allowed)
                .withKeys(enchantmentIds, DummyEnchantmentRules::new)
                .withEntryNames(id -> Component.translatable("s_lib_test_mod.option.enchantment_allowed.entry", id))
                .withDescription(Component.translatable("s_lib_test_mod.option.enchantment_allowed.desc"));
    }

    private static EntryScreens<ItemRule> itemRules() {
        return EntryScreens.of(ItemRule.class, rule -> Component.literal(rule.name).withStyle(style -> style.withColor(rule.color)))
                .withSummary(rule -> Component.translatable("s_lib_test_mod.item_rule.target_count", rule.targets.size()))
                .withContents(rule -> rule
                        .group("look", group -> group.include("name", "color", "glow", "glowStrength"))
                        .listOption("targets"));
    }

    private static YaclControllerRegistry controllers() {
        YaclControllerRegistry registry = YaclControllerRegistry.createDefault();
        registry.registerAdapted(Vector3f.class, TestModConfigScreen::formatVector, TestModConfigScreen::parseVector, "0.0,0.0,0.0",
                (info, option) -> StringControllerBuilder.create(option));
        return registry;
    }

    private static String formatVector(Vector3f vector) {
        return vector.x() + "," + vector.y() + "," + vector.z();
    }

    private static Vector3f parseVector(String text) {
        Matcher matcher = VECTOR.matcher(text);
        if (!matcher.matches()) {
            SLibTestMod.LOGGER.warn("A Vector3f must be written as x,y,z, got '{}'", text);
            return null;
        }
        return new Vector3f(Float.parseFloat(matcher.group(1)), Float.parseFloat(matcher.group(2)), Float.parseFloat(matcher.group(3)));
    }
}
