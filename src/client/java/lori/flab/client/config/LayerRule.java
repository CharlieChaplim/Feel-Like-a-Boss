package lori.flab.client.config;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LayerRule {
    public enum RuleAction {
        ACTIVATE("Ação: Ligar"),
        DEACTIVATE("Ação: Desligar");

        public final String displayName;
        RuleAction(String displayName) { this.displayName = displayName; }
    }

    public enum SlotMatchMode {
        ALL("Slots: Todos (E)"),
        ANY("Slots: Qualquer (OU)");

        public final String displayName;
        SlotMatchMode(String displayName) { this.displayName = displayName; }
    }

    public enum HeldCondition {
        ANY("Segurando: Tanto faz"),
        HELD("Segurando: Sim"),
        NOT_HELD("Segurando: Não");

        public final String displayName;
        HeldCondition(String displayName) { this.displayName = displayName; }
    }

    public String id = UUID.randomUUID().toString();
    public String ruleName = "Nova Regra";
    public boolean enabled = true;

    public RuleAction action = RuleAction.ACTIVATE;
    public SlotMatchMode slotMatchMode = SlotMatchMode.ALL;
    public HeldCondition heldCondition = HeldCondition.ANY;

    /** Lista de slots monitorados (-1 = Mão Ativa, 0..8 = Hotbar, 9..35 = Inv, 36..39 = Armadura, 40 = Offhand) */
    public List<Integer> targetSlots = new ArrayList<>(List.of(0));

    /** Campo legado mantido apenas para migrar regras antigas automaticamente */
    public Integer targetSlot = null;

    /** Nome exato da Layer configurada no Customizable Player Models */
    public String cpmLayerName = "";

    /** Todos os triggers desta lista precisam passar para validar o item do slot */
    public List<ItemTrigger> triggers = new ArrayList<>();
}