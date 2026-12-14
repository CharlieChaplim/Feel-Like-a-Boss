package lori.flab.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FlabConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("flab_rules.json");

    private static List<LayerRule> rules = new ArrayList<>();

    public static List<LayerRule> getRules() {
        return rules;
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }
        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            Type listType = new TypeToken<ArrayList<LayerRule>>() {}.getType();
            List<LayerRule> loaded = GSON.fromJson(reader, listType);
            rules = loaded != null ? loaded : new ArrayList<>();

            for (LayerRule rule : rules) {
                if (rule.targetSlots == null) {
                    rule.targetSlots = new ArrayList<>();
                }
                if (rule.targetSlot != null) {
                    if (!rule.targetSlots.contains(rule.targetSlot)) {
                        rule.targetSlots.add(rule.targetSlot);
                    }
                    rule.targetSlot = null;
                }

                if (rule.layerActions == null) {
                    rule.layerActions = new ArrayList<>();
                }
                // Migra regras antigas que tinham apenas 1 cpmLayerName
                if (rule.cpmLayerName != null) {
                    if (!rule.cpmLayerName.isBlank()) {
                        boolean turnOn = (rule.action != LayerRule.RuleAction.DEACTIVATE);
                        rule.layerActions.add(new LayerAction(rule.cpmLayerName, turnOn));
                    }
                    rule.cpmLayerName = null;
                    rule.action = null;
                }
                if (rule.layerActions.isEmpty()) {
                    rule.layerActions.add(new LayerAction("", true));
                }

                if (rule.slotMatchMode == null) rule.slotMatchMode = LayerRule.SlotMatchMode.ALL;
                if (rule.heldCondition == null) rule.heldCondition = LayerRule.HeldCondition.ANY;
                if (rule.triggers == null) rule.triggers = new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            rules = new ArrayList<>();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(rules, writer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}