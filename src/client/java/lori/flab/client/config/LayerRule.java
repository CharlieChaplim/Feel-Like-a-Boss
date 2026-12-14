package lori.flab.client.config;

import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LayerRule {
    public enum RuleAction {
        ACTIVATE,
        DEACTIVATE
    }

    public enum SlotMatchMode {
        ALL("gui.flab.slot_mode.all"),
        ANY("gui.flab.slot_mode.any");

        public final @NonNull String translationKey;
        SlotMatchMode(@NonNull String translationKey) { this.translationKey = translationKey; }
    }

    public enum HeldCondition {
        ANY("gui.flab.held.any"),
        HELD("gui.flab.held.held"),
        NOT_HELD("gui.flab.held.not_held");

        public final @NonNull String translationKey;
        HeldCondition(@NonNull String translationKey) { this.translationKey = translationKey; }
    }

    public String id = UUID.randomUUID().toString();
    public String ruleName = "Rule";
    public boolean enabled = true;

    public int priority = 0;

    public SlotMatchMode slotMatchMode = SlotMatchMode.ALL;
    public HeldCondition heldCondition = HeldCondition.ANY;

    public List<Integer> targetSlots = new ArrayList<>();
    public List<LayerAction> layerActions = new ArrayList<>();
    public List<ItemTrigger> triggers = new ArrayList<>();

    public Integer targetSlot = null;
    public String cpmLayerName = null;
    public RuleAction action = null;

    public LayerRule() {
        targetSlots.add(0);
        layerActions.add(new LayerAction("", true));
    }
}