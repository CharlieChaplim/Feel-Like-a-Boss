package lori.flab.client.gui;

import lori.flab.client.config.FlabConfig;
import lori.flab.client.config.ItemTrigger;
import lori.flab.client.config.LayerAction;
import lori.flab.client.config.LayerRule;
import lori.flab.client.config.TriggerMatcher;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class FlabScreen extends Screen {
    private int selectedRuleIndex = 0;
    private int layerPage = 0;
    private int triggerPage = 0;

    public FlabScreen() {
        super(Component.literal("This Isn't Even My Final Form"));
    }

    private static @NonNull String nonNull(@Nullable String value) {
        return value != null ? value : "";
    }

    private static @NonNull Component text(@Nullable String value) {
        return Component.literal(nonNull(value));
    }

    private void rebuildScreen() {
        this.clearWidgets();
        this.init();
    }

    @Override
    protected void init() {
        super.init();

        List<LayerRule> rules = FlabConfig.getRules();
        if (rules.isEmpty()) {
            selectedRuleIndex = -1;
        } else if (selectedRuleIndex < 0 || selectedRuleIndex >= rules.size()) {
            selectedRuleIndex = 0;
        }

        int margin = 12;
        int topY = 26;
        int bottomY = this.height - 28;
        int leftWidth = 130;
        int rightX = margin + leftWidth + 10;
        int rightWidth = this.width - rightX - margin;

        // =========================================================
        // PAINEL ESQUERDO: LISTA DE REGRAS
        // =========================================================
        this.addRenderableWidget(Button.builder(Component.translatable("gui.flab.new_rule"), btn -> {
            LayerRule nova = new LayerRule();
            nova.ruleName = Component.translatable("gui.flab.default_rule_name", rules.size() + 1).getString();
            rules.add(nova);
            selectedRuleIndex = rules.size() - 1;
            layerPage = 0;
            triggerPage = 0;
            rebuildScreen();
        }).bounds(margin, topY, leftWidth, 20).build());

        int ruleY = topY + 26;
        for (int i = 0; i < rules.size(); i++) {
            if (ruleY + 20 > bottomY) break;
            final int idx = i;
            LayerRule r = rules.get(i);
            String stateTag = !r.enabled ? "[OFF] " : "[P" + r.priority + "] ";
            String prefix = (i == selectedRuleIndex ? "> " : "") + stateTag;
            String name = (r.ruleName == null || r.ruleName.isBlank())
                ? Component.translatable("gui.flab.unnamed_rule").getString()
                : r.ruleName;

            this.addRenderableWidget(Button.builder(text(prefix + name), btn -> {
                selectedRuleIndex = idx;
                layerPage = 0;
                triggerPage = 0;
                rebuildScreen();
            }).bounds(margin, ruleY, leftWidth, 20).build());

            ruleY += 22;
        }

        // =========================================================
        // PAINEL DIREITO: EDITOR DA REGRA SELECIONADA
        // =========================================================
        if (selectedRuleIndex >= 0 && selectedRuleIndex < rules.size()) {
            LayerRule current = rules.get(selectedRuleIndex);
            int y = topY;

            // Linha 1: Nome da Regra | Prioridade (- / P:0 / +) | Ativa | Excluir
            int rightControlsW = 192;
            int nameWidth = Math.max(60, rightWidth - rightControlsW - 6);

            EditBox nameBox = new EditBox(this.font, rightX, y, nameWidth, 18, Component.translatable("gui.flab.rule_name"));
            nameBox.setMaxLength(64);
            nameBox.setValue(nonNull(current.ruleName));
            nameBox.setHint(Component.translatable("gui.flab.rule_name"));
            nameBox.setResponder(val -> current.ruleName = val);
            this.addRenderableWidget(nameBox);

            int prioX = rightX + nameWidth + 4;
            this.addRenderableWidget(Button.builder(Component.literal("-"), btn -> {
                current.priority--;
                rebuildScreen();
            }).bounds(prioX, y, 16, 18).tooltip(Tooltip.create(Component.translatable("gui.flab.priority.dec"))).build());

            this.addRenderableWidget(Button.builder(text("P:" + current.priority), btn -> {
                current.priority = 0;
                rebuildScreen();
            })
            .bounds(prioX + 17, y, 42, 18)
            .tooltip(Tooltip.create(Component.translatable("gui.flab.priority.tooltip")))
            .build());

            this.addRenderableWidget(Button.builder(Component.literal("+"), btn -> {
                current.priority++;
                rebuildScreen();
            }).bounds(prioX + 60, y, 16, 18).tooltip(Tooltip.create(Component.translatable("gui.flab.priority.inc"))).build());

            this.addRenderableWidget(Button.builder(
                Component.translatable(current.enabled ? "gui.flab.enabled.yes" : "gui.flab.enabled.no"),
                btn -> {
                    current.enabled = !current.enabled;
                    rebuildScreen();
                }
            ).bounds(prioX + 79, y, 64, 18).build());

            this.addRenderableWidget(Button.builder(Component.translatable("gui.flab.delete"), btn -> {
                rules.remove(selectedRuleIndex);
                layerPage = 0;
                triggerPage = 0;
                rebuildScreen();
            }).bounds(prioX + 145, y, 45, 18).build());

            y += 21;

            // Linha 2: Modo Multi-Slot | Condição de Mão | Capturar do Slot
            int captureW = 72;
            int condAreaW = rightWidth - captureW - 6;
            int halfCondW = condAreaW / 2;

            this.addRenderableWidget(Button.builder(Component.translatable(current.slotMatchMode.translationKey), btn -> {
                current.slotMatchMode = (current.slotMatchMode == LayerRule.SlotMatchMode.ALL)
                    ? LayerRule.SlotMatchMode.ANY
                    : LayerRule.SlotMatchMode.ALL;
                rebuildScreen();
            })
            .bounds(rightX, y, halfCondW, 18)
            .tooltip(Tooltip.create(Component.translatable("gui.flab.slot_mode.tooltip")))
            .build());

            this.addRenderableWidget(Button.builder(Component.translatable(current.heldCondition.translationKey), btn -> {
                LayerRule.HeldCondition[] vals = LayerRule.HeldCondition.values();
                current.heldCondition = vals[(current.heldCondition.ordinal() + 1) % vals.length];
                rebuildScreen();
            })
            .bounds(rightX + halfCondW + 2, y, halfCondW, 18)
            .tooltip(Tooltip.create(Component.translatable("gui.flab.held.tooltip")))
            .build());

            this.addRenderableWidget(Button.builder(Component.translatable("gui.flab.capture"), btn -> {
                LocalPlayer player = this.minecraft.player;
                if (player != null) {
                    for (int slotIdx : current.targetSlots) {
                        ItemStack stack = TriggerMatcher.getStackInConfiguredSlot(
                            player.getInventory(),
                            slotIdx
                        );
                        if (!stack.isEmpty()) {
                            current.triggers = TriggerMatcher.extractTriggersFromStack(stack);
                            triggerPage = 0;
                            rebuildScreen();
                            break;
                        }
                    }
                }
            })
            .bounds(rightX + rightWidth - captureW, y, captureW, 18)
            .tooltip(Tooltip.create(Component.translatable("gui.flab.capture.tooltip")))
            .build());

            y += 22;

            // Linha 3: Slots Especiais (Mão Ativa, Offhand, Armadura)
            this.addRenderableWidget(createSlotButton(rightX, y, 82, 15, -1, Component.translatable("gui.flab.slot.mainhand"), current));
            this.addRenderableWidget(createSlotButton(rightX + 85, y, 66, 15, 40, Component.translatable("gui.flab.slot.offhand"), current));

            int armorX = rightX + 156;
            this.addRenderableWidget(createSlotButton(armorX, y, 30, 15, 39, Component.translatable("gui.flab.slot.head"), current));
            this.addRenderableWidget(createSlotButton(armorX + 32, y, 30, 15, 38, Component.translatable("gui.flab.slot.chest"), current));
            this.addRenderableWidget(createSlotButton(armorX + 64, y, 30, 15, 37, Component.translatable("gui.flab.slot.legs"), current));
            this.addRenderableWidget(createSlotButton(armorX + 96, y, 30, 15, 36, Component.translatable("gui.flab.slot.feet"), current));

            y += 18;

            // Grade 9x4: Inventário (9..35) + Hotbar (0..8)
            int slotW = Math.min(28, (rightWidth - 16) / 9);
            int slotH = 13;
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 9; col++) {
                    int slotIdx = 9 + (row * 9) + col;
                    int sx = rightX + col * (slotW + 2);
                    int sy = y + row * (slotH + 1);
                    this.addRenderableWidget(createSlotButton(sx, sy, slotW, slotH, slotIdx, text(String.valueOf(slotIdx)), current));
                }
            }

            y += 3 * (slotH + 1) + 3;

            for (int col = 0; col < 9; col++) {
                int sx = rightX + col * (slotW + 2);
                this.addRenderableWidget(createSlotButton(sx, y, slotW, slotH, col, Component.literal("H" + (col + 1)), current));
            }

            y += slotH + 6;

            // =========================================================
            // BLOCO DE LAYERS DO CPM (Múltiplas por regra: Ligar / Desligar)
            // =========================================================
            int maxLayerRows = Math.max(1, Math.min(3, (bottomY - y - 55) / 18));
            int totalLayers = current.layerActions.size();
            int totalLayerPages = Math.max(1, (int) Math.ceil(totalLayers / (double) maxLayerRows));
            if (layerPage >= totalLayerPages) layerPage = totalLayerPages - 1;

            this.addRenderableWidget(Button.builder(Component.translatable("gui.flab.add_layer"), btn -> {
                current.layerActions.add(new LayerAction("", true));
                layerPage = Math.max(0, (int) Math.ceil(current.layerActions.size() / (double) maxLayerRows) - 1);
                rebuildScreen();
            }).bounds(rightX, y, 82, 16).build());

            if (totalLayerPages > 1) {
                this.addRenderableWidget(Button.builder(Component.literal("<"), btn -> {
                    layerPage = Math.max(0, layerPage - 1);
                    rebuildScreen();
                }).bounds(rightX + 86, y, 18, 16).build());

                this.addRenderableWidget(Button.builder(Component.literal(">"), btn -> {
                    layerPage = Math.min(totalLayerPages - 1, layerPage + 1);
                    rebuildScreen();
                }).bounds(rightX + 106, y, 18, 16).build());
            }

            y += 18;

            int startLayer = layerPage * maxLayerRows;
            int endLayer = Math.min(totalLayers, startLayer + maxLayerRows);

            for (int l = startLayer; l < endLayer; l++) {
                final int layerIdx = l;
                LayerAction la = current.layerActions.get(l);

                int modeBtnW = 64;
                int delBtnW = 18;
                int layerBoxW = Math.max(60, rightWidth - modeBtnW - delBtnW - 6);

                this.addRenderableWidget(Button.builder(
                    Component.translatable(la.turnOn ? "gui.flab.layer.on" : "gui.flab.layer.off"),
                    btn -> {
                        la.turnOn = !la.turnOn;
                        rebuildScreen();
                    }
                )
                .bounds(rightX, y, modeBtnW, 16)
                .tooltip(Tooltip.create(Component.translatable(la.turnOn ? "gui.flab.layer.on.tooltip" : "gui.flab.layer.off.tooltip")))
                .build());

                EditBox layerBox = new EditBox(this.font, rightX + modeBtnW + 3, y, layerBoxW, 16, Component.translatable("gui.flab.layer_name"));
                layerBox.setMaxLength(128);
                layerBox.setValue(nonNull(la.layerName));
                layerBox.setHint(Component.translatable("gui.flab.layer_name.hint"));
                layerBox.setResponder(v -> la.layerName = v);
                this.addRenderableWidget(layerBox);

                this.addRenderableWidget(Button.builder(Component.literal("X"), btn -> {
                    current.layerActions.remove(layerIdx);
                    if (current.layerActions.isEmpty()) {
                        current.layerActions.add(new LayerAction("", true));
                    }
                    rebuildScreen();
                }).bounds(rightX + rightWidth - delBtnW, y, delBtnW, 16).build());

                y += 18;
            }

            y += 3;

            // =========================================================
            // BLOCO DE TRIGGERS (Variants-CIT)
            // =========================================================
            int maxTriggerRows = Math.max(1, (bottomY - y - 20) / 19);
            int totalTriggers = current.triggers.size();
            int totalTriggerPages = Math.max(1, (int) Math.ceil(totalTriggers / (double) maxTriggerRows));
            if (triggerPage >= totalTriggerPages) triggerPage = totalTriggerPages - 1;

            this.addRenderableWidget(Button.builder(Component.translatable("gui.flab.add_trigger"), btn -> {
                current.triggers.add(new ItemTrigger());
                triggerPage = Math.max(0, (int) Math.ceil(current.triggers.size() / (double) maxTriggerRows) - 1);
                rebuildScreen();
            }).bounds(rightX, y, 74, 16).build());

            if (totalTriggerPages > 1) {
                this.addRenderableWidget(Button.builder(Component.literal("<"), btn -> {
                    triggerPage = Math.max(0, triggerPage - 1);
                    rebuildScreen();
                }).bounds(rightX + 80, y, 18, 16).build());

                this.addRenderableWidget(Button.builder(Component.literal(">"), btn -> {
                    triggerPage = Math.min(totalTriggerPages - 1, triggerPage + 1);
                    rebuildScreen();
                }).bounds(rightX + 100, y, 18, 16).build());
            }

            y += 18;

            int startIdx = triggerPage * maxTriggerRows;
            int endIdx = Math.min(totalTriggers, startIdx + maxTriggerRows);

            for (int t = startIdx; t < endIdx; t++) {
                final int triggerIdx = t;
                ItemTrigger trig = current.triggers.get(t);

                int typeW = 86;
                int modeW = 58;
                int invW = 18;
                int delW = 18;
                int valW = Math.max(50, rightWidth - (typeW + modeW + invW + delW + 10));

                this.addRenderableWidget(Button.builder(Component.translatable(nonNull(trig.type.displayName)), btn -> {
                    ItemTrigger.Type[] vals = ItemTrigger.Type.values();
                    trig.type = vals[(trig.type.ordinal() + 1) % vals.length];
                    rebuildScreen();
                }).bounds(rightX, y, typeW, 17).build());

                this.addRenderableWidget(Button.builder(Component.translatable(nonNull(trig.mode.displayName)), btn -> {
                    ItemTrigger.MatchMode[] vals = ItemTrigger.MatchMode.values();
                    trig.mode = vals[(trig.mode.ordinal() + 1) % vals.length];
                    rebuildScreen();
                }).bounds(rightX + typeW + 2, y, modeW, 17).build());

                this.addRenderableWidget(Button.builder(text(trig.inverted ? "!" : "="), btn -> {
                    trig.inverted = !trig.inverted;
                    rebuildScreen();
                })
                .bounds(rightX + typeW + modeW + 4, y, invW, 17)
                .tooltip(Tooltip.create(Component.translatable(trig.inverted ? "gui.flab.trigger.inverted.tooltip" : "gui.flab.trigger.normal.tooltip")))
                .build());

                EditBox valBox = new EditBox(this.font, rightX + typeW + modeW + invW + 6, y, valW, 17, Component.translatable("gui.flab.trigger.value"));
                valBox.setMaxLength(256);
                valBox.setValue(nonNull(trig.value));
                valBox.setHint(Component.translatable("gui.flab.trigger.value.hint"));
                valBox.setResponder(v -> trig.value = v);
                this.addRenderableWidget(valBox);

                this.addRenderableWidget(Button.builder(Component.literal("X"), btn -> {
                    current.triggers.remove(triggerIdx);
                    rebuildScreen();
                }).bounds(rightX + rightWidth - delW, y, delW, 17).build());

                y += 19;
            }
        }

        // =========================================================
        // RODAPÉ: SALVAR E FECHAR
        // =========================================================
        this.addRenderableWidget(Button.builder(Component.translatable("gui.flab.save_close"), btn -> {
            FlabConfig.save();
            this.onClose();
        }).bounds((this.width / 2) - 75, this.height - 24, 150, 20).build());
    }

    private Button createSlotButton(int x, int y, int w, int h, int slotIndex, @NonNull Component label, LayerRule rule) {
        boolean isSelected = rule.targetSlots.contains(slotIndex);
        @NonNull String itemDesc = getSlotItemDescription(slotIndex);
        Component buttonText = isSelected
            ? Component.literal("[").append(label).append("]")
            : label;

        return Button.builder(buttonText, btn -> {
            if (rule.targetSlots.contains(slotIndex)) {
                rule.targetSlots.remove(Integer.valueOf(slotIndex));
            } else {
                rule.targetSlots.add(slotIndex);
            }
            rebuildScreen();
        })
        .bounds(x, y, w, h)
        .tooltip(Tooltip.create(Component.translatable(
            isSelected ? "gui.flab.slot.tooltip.selected" : "gui.flab.slot.tooltip",
            slotIndex,
            itemDesc
        )))
        .build();
    }

    private @NonNull String getSlotItemDescription(int slotIndex) {
        LocalPlayer player = this.minecraft.player;
        if (player == null) {
            return Component.translatable("gui.flab.slot.unavailable").getString();
        }
        Inventory inv = player.getInventory();
        ItemStack stack = TriggerMatcher.getStackInConfiguredSlot(inv, slotIndex);
        if (stack.isEmpty()) {
            return Component.translatable("gui.flab.slot.empty").getString();
        }
        return stack.getHoverName().getString();
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int margin = 12;
        int topY = 22;
        int bottomY = this.height - 28;
        int leftWidth = 130;
        int rightX = margin + leftWidth + 10;

        graphics.fill(margin - 4, topY, margin + leftWidth + 4, bottomY, 0x66000000);
        graphics.fill(rightX - 4, topY, this.width - margin + 4, bottomY, 0x66000000);

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.centeredText(
            this.font,
            Component.literal("This Isn't Even My Final Form — Layers & Triggers"),
            this.width / 2,
            8,
            0xFFFFFFFF
        );

        if (FlabConfig.getRules().isEmpty()) {
            graphics.centeredText(
                this.font,
                Component.translatable("gui.flab.empty_rules"),
                rightX + ((this.width - rightX - margin) / 2),
                this.height / 2,
                0xFFAAAAAA
            );
        }
    }

    @Override
    public void onClose() {
        FlabConfig.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}