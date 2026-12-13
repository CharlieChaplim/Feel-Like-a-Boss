package lori.flab.client.config;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.List;

public class TriggerMatcher {

    public static ItemStack getStackInConfiguredSlot(Inventory inv, int targetSlot) {
        if (targetSlot == -1) {
            return inv.getSelectedItem();
        }
        if (targetSlot >= 0 && targetSlot < inv.getContainerSize()) {
            return inv.getItem(targetSlot);
        }
        return ItemStack.EMPTY;
    }

    public static boolean isSlotCurrentlyHeld(Inventory inv, int targetSlot) {
        if (targetSlot == -1 || targetSlot == 40) {
            return true; // Mão ativa ou Offhand estão sempre em mãos
        }
        if (targetSlot >= 0 && targetSlot <= 8) {
            return inv.getSelectedSlot() == targetSlot;
        }
        return false; // Inventário interno (9..35) e armadura (36..39) não ficam na mão
    }

    public static boolean matchesRule(Inventory inv, LayerRule rule) {
        if (!rule.enabled || rule.cpmLayerName == null || rule.cpmLayerName.isBlank()) {
            return false;
        }
        if (rule.triggers == null || rule.triggers.isEmpty()) {
            return false;
        }
        if (rule.targetSlots == null || rule.targetSlots.isEmpty()) {
            return false;
        }

        boolean requireAll = (rule.slotMatchMode == LayerRule.SlotMatchMode.ALL);

        for (int slotIndex : rule.targetSlots) {
            boolean slotPassed = matchesSingleSlot(inv, slotIndex, rule);

            if (requireAll && !slotPassed) {
                return false; // Modo E: se um slot falhar, a regra inteira falha
            }
            if (!requireAll && slotPassed) {
                return true;  // Modo OU: se um slot passar, a regra já ativa
            }
        }

        return requireAll;
    }

    private static boolean matchesSingleSlot(Inventory inv, int slotIndex, LayerRule rule) {
        // 1. Verifica condição de estar segurando ou não o item daquele slot
        boolean isHeld = isSlotCurrentlyHeld(inv, slotIndex);
        if (rule.heldCondition == LayerRule.HeldCondition.HELD && !isHeld) {
            return false;
        }
        if (rule.heldCondition == LayerRule.HeldCondition.NOT_HELD && isHeld) {
            return false;
        }

        // 2. Verifica o item no slot e todos os triggers configurados
        ItemStack stack = getStackInConfiguredSlot(inv, slotIndex);
        if (stack.isEmpty()) {
            return false;
        }

        for (ItemTrigger trigger : rule.triggers) {
            if (!matchesTrigger(stack, trigger)) {
                return false;
            }
        }
        return true;
    }

    private static boolean matchesTrigger(ItemStack stack, ItemTrigger trigger) {
        return switch (trigger.type) {
            case ITEM_ID -> {
                String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                yield trigger.test(id);
            }
            case CUSTOM_NAME -> {
                Component customName = stack.get(DataComponents.CUSTOM_NAME);
                String nameStr = customName != null ? customName.getString() : "";
                yield trigger.test(nameStr);
            }
            case LORE -> {
                ItemLore lore = stack.get(DataComponents.LORE);
                if (lore == null || lore.lines().isEmpty()) {
                    yield trigger.test("");
                }
                boolean anyLineMatches = false;
                ItemTrigger raw = new ItemTrigger(trigger.type, trigger.mode, trigger.value);
                for (Component line : lore.lines()) {
                    if (raw.test(line.getString())) {
                        anyLineMatches = true;
                        break;
                    }
                }
                yield trigger.inverted != anyLineMatches;
            }
            case ITEM_MODEL -> {
                Object modelId = stack.get(DataComponents.ITEM_MODEL);
                String modelStr = modelId != null ? modelId.toString() : "";
                yield trigger.test(modelStr);
            }
            case CUSTOM_MODEL_DATA -> {
                CustomModelData cmd = stack.get(DataComponents.CUSTOM_MODEL_DATA);
                if (cmd == null) {
                    yield trigger.test("");
                }
                List<String> candidates = new ArrayList<>(cmd.strings());
                for (Float f : cmd.floats()) {
                    candidates.add(f % 1 == 0 ? String.valueOf(f.intValue()) : String.valueOf(f));
                }
                boolean anyMatch = false;
                ItemTrigger raw = new ItemTrigger(trigger.type, trigger.mode, trigger.value);
                for (String c : candidates) {
                    if (raw.test(c)) {
                        anyMatch = true;
                        break;
                    }
                }
                yield trigger.inverted != anyMatch;
            }
            case CUSTOM_DATA -> {
                CustomData data = stack.get(DataComponents.CUSTOM_DATA);
                String nbtStr = data != null ? data.copyTag().toString() : "";
                yield trigger.test(nbtStr);
            }
        };
    }

    public static List<ItemTrigger> extractTriggersFromStack(ItemStack stack) {
        List<ItemTrigger> list = new ArrayList<>();
        if (stack.isEmpty()) return list;

        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        list.add(new ItemTrigger(ItemTrigger.Type.ITEM_ID, ItemTrigger.MatchMode.EXACT, id));

        Component customName = stack.get(DataComponents.CUSTOM_NAME);
        if (customName != null) {
            list.add(new ItemTrigger(ItemTrigger.Type.CUSTOM_NAME, ItemTrigger.MatchMode.EXACT, customName.getString()));
        }

        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore != null && !lore.lines().isEmpty()) {
            list.add(new ItemTrigger(ItemTrigger.Type.LORE, ItemTrigger.MatchMode.CONTAINS, lore.lines().getFirst().getString()));
        }

        Object itemModel = stack.get(DataComponents.ITEM_MODEL);
        if (itemModel != null) {
            list.add(new ItemTrigger(ItemTrigger.Type.ITEM_MODEL, ItemTrigger.MatchMode.EXACT, itemModel.toString()));
        }

        return list;
    }
}