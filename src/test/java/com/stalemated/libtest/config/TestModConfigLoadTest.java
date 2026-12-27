package com.stalemated.libtest.config;

import com.stalemated.lib.config.LocalConfigManager;
import com.stalemated.lib.config.SLibConfig;
import com.stalemated.lib.config.io.ConfigLoadFailure;
import com.stalemated.lib.config.io.InvalidEntry;
import com.stalemated.libtest.SLibTestMod;
import com.stalemated.libtest.config.model.TestEnum;
import com.stalemated.libtest.config.model.TestModConfig;
import com.stalemated.libtest.config.nested.ItemRule;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TestModConfigLoadTest {
    @TempDir
    Path tempDir;

    @Test
    void aKeyWrittenInOtherCaseLoadsAndTheFileGetsItsRealName() throws IOException {
        Path file = tempDir.resolve("config.json5");
        Files.writeString(file, "{ \"TESTINT\": 7 }");

        List<ConfigLoadFailure> failures = new ArrayList<>();
        LocalConfigManager<TestModConfig> manager = SLibConfig.local("s_lib_test_mod_other_case", TestModConfig.class)
                .configPath(file)
                .onLoadFailed(failures::add)
                .register();

        assertEquals(7, manager.get().testInt);
        assertEquals(List.of(), failures);
        assertTrue(Files.readString(file).contains("\"testInt\": 7"), Files.readString(file));
        assertFalse(Files.readString(file).contains("TESTINT"), Files.readString(file));
    }

    @Test
    void valuesTheirTypeCannotReadKeepTheDefaultAndDropOnlyThemselves() throws IOException {
        Path file = tempDir.resolve("config.json5");
        Files.writeString(file, """
                {
                  "testEnum": "OPTION_Z",
                  "chatHighlightColor": 000080,
                  "playerProfileId": null,
                  "enumWeights": { "OPTION_A": 5, "OPTION_Z": 9 }
                }
                """);

        List<ConfigLoadFailure> failures = new ArrayList<>();
        LocalConfigManager<TestModConfig> manager = SLibConfig.local("s_lib_test_mod_strict_values", TestModConfig.class)
                .configPath(file)
                .onLoadFailed(failures::add)
                .register();

        TestModConfig config = manager.get();
        TestModConfig defaults = new TestModConfig();
        assertEquals(defaults.testEnum, config.testEnum);
        assertEquals(defaults.chatHighlightColor, config.chatHighlightColor);
        assertEquals(defaults.playerProfileId, config.playerProfileId);
        assertEquals(Map.of(TestEnum.OPTION_A, 5), config.enumWeights);
        assertEquals(List.of("testEnum", "chatHighlightColor", "playerProfileId", "enumWeights.OPTION_Z"),
                failures.stream().flatMap(failure -> failure.rejectedValues().stream()).map(InvalidEntry::path).toList());
    }

    @Test
    void badElementsInNestedListsDropOnlyThemselves() throws IOException {
        Path file = tempDir.resolve("config.json5");
        Files.writeString(file, """
                {
                  "enchantmentRules": {
                    "minecraft:mending": { "allowed": ["minecraft:infinity", "Not An Id"] }
                  },
                  "tooltipEntries": [
                    { "comment": "kept", "textColors": ["#FF0000", "not a color"] }
                  ]
                }
                """);

        List<ConfigLoadFailure> failures = new ArrayList<>();
        LocalConfigManager<TestModConfig> manager = SLibConfig.local(SLibTestMod.MOD_ID, TestModConfig.class)
                .configPath(file)
                .onLoadFailed(failures::add)
                .register();

        TestModConfig config = manager.get();
        assertEquals(List.of("minecraft:infinity"), config.enchantmentRules.get("minecraft:mending").allowed.stream().map(ResourceLocation::toString).toList());
        assertEquals("kept", config.tooltipEntries.get(0).comment);
        assertEquals(1, config.tooltipEntries.get(0).textColors.size());
        assertEquals(List.of("enchantmentRules.minecraft:mending.allowed[1]", "tooltipEntries[0].textColors[1]"),
                failures.stream().flatMap(failure -> failure.rejectedValues().stream()).map(InvalidEntry::path).toList());
    }

    @Test
    void aNullRuleIsDroppedAndANullFieldOfARuleKeepsItsDefault() throws IOException {
        Path file = tempDir.resolve("config.json5");
        Files.writeString(file, "{ \"itemRules\": [null, { \"name\": null, \"glow\": true }] }");

        List<ConfigLoadFailure> failures = new ArrayList<>();
        LocalConfigManager<TestModConfig> manager = SLibConfig.local(SLibTestMod.MOD_ID, TestModConfig.class)
                .configPath(file)
                .onLoadFailed(failures::add)
                .register();

        List<ItemRule> rules = manager.get().itemRules;
        assertEquals(1, rules.size());
        assertEquals("New Rule", rules.get(0).name);
        assertTrue(rules.get(0).glow);
        assertEquals(List.of("itemRules[0]", "itemRules[1].name"),
                failures.stream().flatMap(failure -> failure.rejectedValues().stream()).map(InvalidEntry::path).toList());
    }
}
