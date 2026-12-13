package lori.flab.client;

import lori.flab.client.config.FlabConfig;
import lori.flab.client.config.LayerRule;
import lori.flab.client.config.TriggerMatcher;
import lori.flab.compat.cpm.CPMCompat;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class LayerSyncHandler {
    private static final Map<String, Boolean> ACTIVE_LAYERS = new HashMap<>();
    private static int resyncTimer = 0;

    public static void register() {
        FlabConfig.load();

        ClientTickEvents.END_CLIENT_TICK.register(LayerSyncHandler::onClientTick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ACTIVE_LAYERS.clear();
            resyncTimer = 0;
        });
    }

    private static void onClientTick(Minecraft client) {
        if (client.player == null || !CPMCompat.isLoaded()) return;

        Set<String> allTrackedLayers = new HashSet<>(ACTIVE_LAYERS.keySet());
        Set<String> activatedLayers = new HashSet<>();
        Set<String> deactivatedLayers = new HashSet<>();

        for (LayerRule rule : FlabConfig.getRules()) {
            if (rule.cpmLayerName == null || rule.cpmLayerName.isBlank()) continue;
            allTrackedLayers.add(rule.cpmLayerName);

            if (TriggerMatcher.matchesRule(client.player.getInventory(), rule)) {
                if (rule.action == LayerRule.RuleAction.DEACTIVATE) {
                    deactivatedLayers.add(rule.cpmLayerName);
                } else {
                    activatedLayers.add(rule.cpmLayerName);
                }
            }
        }

        boolean forceResync = (++resyncTimer >= 20);
        if (forceResync) {
            resyncTimer = 0;
        }

        for (String layer : allTrackedLayers) {
            // Só fica ligada se alguma regra ACTIVATE bateu E nenhuma regra DEACTIVATE forçou desligar
            boolean shouldBeOn = activatedLayers.contains(layer) && !deactivatedLayers.contains(layer);
            boolean wasOn = ACTIVE_LAYERS.getOrDefault(layer, false);

            if (shouldBeOn != wasOn || (shouldBeOn && forceResync)) {
                CPMCompat.setLayerActive(layer, shouldBeOn);
                ACTIVE_LAYERS.put(layer, shouldBeOn);
            }
        }
    }
}