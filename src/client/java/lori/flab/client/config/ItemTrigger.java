package lori.flab.client.config;

import java.util.regex.Pattern;

public class ItemTrigger {
    public enum Type {
        ITEM_ID("Item ID"),               // Ex: minecraft:iron_sword
        CUSTOM_NAME("Nome Customizado"),  // DataComponents.CUSTOM_NAME
        LORE("Lore (Linha)"),             // DataComponents.LORE
        ITEM_MODEL("Item Model"),         // DataComponents.ITEM_MODEL (ex: flab:espada_rei)
        CUSTOM_MODEL_DATA("CustomModelData"), // DataComponents.CUSTOM_MODEL_DATA
        CUSTOM_DATA("Custom Data / NBT"); // DataComponents.CUSTOM_DATA

        public final String displayName;
        Type(String displayName) { this.displayName = displayName; }
    }

    public enum MatchMode {
        EXACT("Exato"),
        CONTAINS("Contém"),
        REGEX("Regex"),
        IREGEX("Regex (Ignore Case)");

        public final String displayName;
        MatchMode(String displayName) { this.displayName = displayName; }
    }

    public Type type = Type.ITEM_ID;
    public MatchMode mode = MatchMode.EXACT;
    public boolean inverted = false; // Equivale ao prefixo '!' do Variants-CIT
    public String value = "";

    public ItemTrigger() {}

    public ItemTrigger(Type type, MatchMode mode, String value) {
        this.type = type;
        this.mode = mode;
        this.value = value;
    }

    public boolean test(String candidate) {
        if (candidate == null) candidate = "";
        boolean matched;
        try {
            matched = switch (mode) {
                case EXACT -> candidate.equals(value);
                case CONTAINS -> candidate.contains(value);
                case REGEX -> Pattern.compile(value).matcher(candidate).matches();
                case IREGEX -> Pattern.compile(value, Pattern.CASE_INSENSITIVE).matcher(candidate).matches();
            };
        } catch (Exception e) {
            // Evita crash enquanto o usuário ainda está digitando uma Regex incompleta na GUI
            matched = false;
        }
        return inverted != matched;
    }
}