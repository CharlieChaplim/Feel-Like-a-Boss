package lori.flab.client.gui;

import lori.flab.client.config.FlabConfig;
import lori.flab.client.config.ItemTrigger;
import lori.flab.client.config.LayerRule;
import lori.flab.client.config.TriggerMatcher;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class FlabScreen extends Screen {
    private int selectedRuleIndex = 0;
    private int triggerPage = 0;

    public FlabScreen() {
        super(Component.literal("Feel Like a Boss"));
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
        int leftWidth = 125;
        int rightX = margin + leftWidth + 10;
        int rightWidth = this.width - rightX - margin;

        // =========================================================
        // PAINEL ESQUERDO: LISTA DE REGRAS
        // =========================================================
        this.addRenderableWidget(Button.builder(Component.literal("+ Nova Regra"), btn -> {
            LayerRule nova = new LayerRule();
            nova.ruleName = "Regra " + (rules.size() + 1);
            rules.add(nova);
            selectedRuleIndex = rules.size() - 1;
            triggerPage = 0;
            rebuildScreen();
        }).bounds(margin, topY, leftWidth, 20).build());

        int ruleY = topY + 26;
        for (int i = 0; i < rules.size(); i++) {
            if (ruleY + 20 > bottomY) break;
            final int idx = i;
            LayerRule r = rules.get(i);
            String stateTag = !r.enabled ? "[OFF] " : (r.action == LayerRule.RuleAction.DEACTIVATE ? "[-] " : "[+] ");
            String prefix = (i == selectedRuleIndex ? "> " : "") + stateTag;
            String label = prefix + (r.ruleName.isBlank() ? "Sem nome" : r.ruleName);

            this.addRenderableWidget(Button.builder(Component.literal(label), btn -> {
                selectedRuleIndex = idx;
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

            // Linha 1: Nome da Regra | Ativa | Excluir
            int actionButtonsWidth = 124;
            int nameWidth = Math.max(80, rightWidth - actionButtonsWidth - 6);

            EditBox nameBox = new EditBox(this.font, rightX, y, nameWidth, 18, Component.literal("Nome da Regra"));
            nameBox.setMaxLength(64);
            nameBox.setValue(current.ruleName);
            nameBox.setHint(Component.literal("Nome da Regra"));
            nameBox.setResponder(val -> current.ruleName = val);
            this.addRenderableWidget(nameBox);

            this.addRenderableWidget(Button.builder(
                Component.literal(current.enabled ? "Ativa: SIM" : "Ativa: NÃO"),
                btn -> {
                    current.enabled = !current.enabled;
                    rebuildScreen();
                }
            ).bounds(rightX + nameWidth + 4, y, 68, 18).build());

            this.addRenderableWidget(Button.builder(Component.literal("Excluir"), btn -> {
                rules.remove(selectedRuleIndex);
                triggerPage = 0;
                rebuildScreen();
            }).bounds(rightX + nameWidth + 74, y, 50, 18).build());

            y += 22;

            // Linha 2: Layer do CPM | Ação (Ligar/Desligar) | Capturar do Slot
            int rightControlsW = 186;
            int layerWidth = Math.max(80, rightWidth - rightControlsW - 6);

            EditBox layerBox = new EditBox(this.font, rightX, y, layerWidth, 18, Component.literal("Layer CPM"));
            layerBox.setMaxLength(128);
            layerBox.setValue(current.cpmLayerName);
            layerBox.setHint(Component.literal("Nome da Layer no CPM"));
            layerBox.setResponder(val -> current.cpmLayerName = val);
            this.addRenderableWidget(layerBox);

            this.addRenderableWidget(Button.builder(Component.literal(current.action.displayName), btn -> {
                current.action = (current.action == LayerRule.RuleAction.ACTIVATE)
                    ? LayerRule.RuleAction.DEACTIVATE
                    : LayerRule.RuleAction.ACTIVATE;
                rebuildScreen();
            })
            .bounds(rightX + layerWidth + 4, y, 88, 18)
            .tooltip(Tooltip.create(Component.literal("Define se esta regra LIGA a layer ou força ela a DESLIGAR")))
            .build());

            this.addRenderableWidget(Button.builder(Component.literal("Capturar"), btn -> {
                if (this.minecraft != null && this.minecraft.player != null) {
                    for (int slotIdx : current.targetSlots) {
                        ItemStack stack = TriggerMatcher.getStackInConfiguredSlot(
                            this.minecraft.player.getInventory(),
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
            .bounds(rightX + layerWidth + 94, y, 92, 18)
            .tooltip(Tooltip.create(Component.literal("Captura os triggers do primeiro item encontrado nos slots selecionados")))
            .build());

            y += 22;

            // Linha 3: Condições de Multi-Slot e Mão (Segurando)
            int halfW = (rightWidth - 4) / 2;
            this.addRenderableWidget(Button.builder(Component.literal(current.slotMatchMode.displayName), btn -> {
                current.slotMatchMode = (current.slotMatchMode == LayerRule.SlotMatchMode.ALL)
                    ? LayerRule.SlotMatchMode.ANY
                    : LayerRule.SlotMatchMode.ALL;
                rebuildScreen();
            })
            .bounds(rightX, y, halfW, 18)
            .tooltip(Tooltip.create(Component.literal("Todos (E): exige item em todos os slots marcados | Qualquer (OU): basta 1 slot bater")))
            .build());

            this.addRenderableWidget(Button.builder(Component.literal(current.heldCondition.displayName), btn -> {
                LayerRule.HeldCondition[] vals = LayerRule.HeldCondition.values();
                current.heldCondition = vals[(current.heldCondition.ordinal() + 1) % vals.length];
                rebuildScreen();
            })
            .bounds(rightX + halfW + 4, y, halfW, 18)
            .tooltip(Tooltip.create(Component.literal("Exige que o jogador esteja segurando (ou não segurando) o item no slot")))
            .build());

            y += 23;

            // Linha 4: Slots Especiais (Mão Ativa, Offhand, Armadura) — Multi-seleção
            this.addRenderableWidget(createSlotButton(rightX, y, 82, 16, -1, "Mão Ativa", current));
            this.addRenderableWidget(createSlotButton(rightX + 85, y, 66, 16, 40, "Offhand", current));

            int armorX = rightX + 156;
            this.addRenderableWidget(createSlotButton(armorX, y, 30, 16, 39, "Cap", current));
            this.addRenderableWidget(createSlotButton(armorX + 32, y, 30, 16, 38, "Pei", current));
            this.addRenderableWidget(createSlotButton(armorX + 64, y, 30, 16, 37, "Cal", current));
            this.addRenderableWidget(createSlotButton(armorX + 96, y, 30, 16, 36, "Bot", current));

            y += 19;

            // Grade 9x4: Inventário (9..35) + Hotbar (0..8) — Multi-seleção
            int slotW = Math.min(28, (rightWidth - 16) / 9);
            int slotH = 14;
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 9; col++) {
                    int slotIdx = 9 + (row * 9) + col;
                    int sx = rightX + col * (slotW + 2);
                    int sy = y + row * (slotH + 1);
                    this.addRenderableWidget(createSlotButton(sx, sy, slotW, slotH, slotIdx, String.valueOf(slotIdx), current));
                }
            }

            y += 3 * (slotH + 1) + 4;

            for (int col = 0; col < 9; col++) {
                int sx = rightX + col * (slotW + 2);
                this.addRenderableWidget(createSlotButton(sx, y, slotW, slotH, col, "H" + (col + 1), current));
            }

            y += slotH + 7;

            // Cabeçalho dos Triggers + Paginação + Botão Adicionar
            int maxRows = Math.max(1, (bottomY - y - 22) / 20);
            int totalTriggers = current.triggers.size();
            int totalPages = Math.max(1, (int) Math.ceil(totalTriggers / (double) maxRows));
            if (triggerPage >= totalPages) triggerPage = totalPages - 1;

            this.addRenderableWidget(Button.builder(Component.literal("+ Trigger"), btn -> {
                current.triggers.add(new ItemTrigger());
                triggerPage = Math.max(0, (int) Math.ceil(current.triggers.size() / (double) maxRows) - 1);
                rebuildScreen();
            }).bounds(rightX, y, 74, 18).build());

            if (totalPages > 1) {
                this.addRenderableWidget(Button.builder(Component.literal("<"), btn -> {
                    triggerPage = Math.max(0, triggerPage - 1);
                    rebuildScreen();
                }).bounds(rightX + 80, y, 20, 18).build());

                this.addRenderableWidget(Button.builder(Component.literal(">"), btn -> {
                    triggerPage = Math.min(totalPages - 1, triggerPage + 1);
                    rebuildScreen();
                }).bounds(rightX + 102, y, 20, 18).build());
            }

            y += 21;

            // Lista de Triggers da página atual
            int startIdx = triggerPage * maxRows;
            int endIdx = Math.min(totalTriggers, startIdx + maxRows);

            for (int t = startIdx; t < endIdx; t++) {
                final int triggerIdx = t;
                ItemTrigger trig = current.triggers.get(t);

                int typeW = 86;
                int modeW = 58;
                int invW = 18;
                int delW = 18;
                int valW = Math.max(50, rightWidth - (typeW + modeW + invW + delW + 10));

                this.addRenderableWidget(Button.builder(Component.literal(trig.type.displayName), btn -> {
                    ItemTrigger.Type[] vals = ItemTrigger.Type.values();
                    trig.type = vals[(trig.type.ordinal() + 1) % vals.length];
                    rebuildScreen();
                }).bounds(rightX, y, typeW, 18).build());

                this.addRenderableWidget(Button.builder(Component.literal(trig.mode.displayName), btn -> {
                    ItemTrigger.MatchMode[] vals = ItemTrigger.MatchMode.values();
                    trig.mode = vals[(trig.mode.ordinal() + 1) % vals.length];
                    rebuildScreen();
                }).bounds(rightX + typeW + 2, y, modeW, 18).build());

                this.addRenderableWidget(Button.builder(Component.literal(trig.inverted ? "!" : "="), btn -> {
                    trig.inverted = !trig.inverted;
                    rebuildScreen();
                })
                .bounds(rightX + typeW + modeW + 4, y, invW, 18)
                .tooltip(Tooltip.create(Component.literal(trig.inverted ? "Invertido (!): ativa quando NÃO bater" : "Normal (=): ativa quando bater")))
                .build());

                EditBox valBox = new EditBox(this.font, rightX + typeW + modeW + invW + 6, y, valW, 18, Component.literal("Valor"));
                valBox.setMaxLength(256);
                valBox.setValue(trig.value);
                valBox.setHint(Component.literal("Valor..."));
                valBox.setResponder(v -> trig.value = v);
                this.addRenderableWidget(valBox);

                this.addRenderableWidget(Button.builder(Component.literal("X"), btn -> {
                    current.triggers.remove(triggerIdx);
                    rebuildScreen();
                }).bounds(rightX + rightWidth - delW, y, delW, 18).build());

                y += 20;
            }
        }

        // =========================================================
        // RODAPÉ: SALVAR E FECHAR
        // =========================================================
        this.addRenderableWidget(Button.builder(Component.literal("Salvar e Fechar"), btn -> {
            FlabConfig.save();
            this.onClose();
        }).bounds((this.width / 2) - 75, this.height - 24, 150, 20).build());
    }

    private Button createSlotButton(int x, int y, int w, int h, int slotIndex, String label, LayerRule rule) {
        boolean isSelected = rule.targetSlots.contains(slotIndex);
        String itemDesc = getSlotItemDescription(slotIndex);
        String text = isSelected ? "[" + label + "]" : label;

        return Button.builder(Component.literal(text), btn -> {
            if (rule.targetSlots.contains(slotIndex)) {
                rule.targetSlots.remove(Integer.valueOf(slotIndex));
            } else {
                rule.targetSlots.add(slotIndex);
            }
            rebuildScreen();
        })
        .bounds(x, y, w, h)
        .tooltip(Tooltip.create(Component.literal("Slot " + slotIndex + " — " + itemDesc + (isSelected ? " (Selecionado)" : ""))))
        .build();
    }

    private String getSlotItemDescription(int slotIndex) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return "Indisponível fora do jogo";
        }
        Inventory inv = this.minecraft.player.getInventory();
        ItemStack stack = TriggerMatcher.getStackInConfiguredSlot(inv, slotIndex);
        if (stack.isEmpty()) {
            return "Vazio";
        }
        return stack.getHoverName().getString();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int margin = 12;
        int topY = 22;
        int bottomY = this.height - 28;
        int leftWidth = 125;
        int rightX = margin + leftWidth + 10;

        graphics.fill(margin - 4, topY, margin + leftWidth + 4, bottomY, 0x66000000);
        graphics.fill(rightX - 4, topY, this.width - margin + 4, bottomY, 0x66000000);

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.centeredText(
            this.font,
            Component.literal("Feel Like a Boss — Layers & Triggers"),
            this.width / 2,
            8,
            0xFFFFFFFF
        );

        if (FlabConfig.getRules().isEmpty()) {
            graphics.centeredText(
                this.font,
                Component.literal("Clique em '+ Nova Regra' à esquerda para começar"),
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