package lori.flab.client;

import lori.flab.client.config.FlabConfig;
import lori.flab.client.config.LayerAction;
import lori.flab.client.config.LayerRule;
import lori.flab.client.config.TriggerMatcher;
import lori.flab.compat.cpm.CPMCompat;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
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
        LocalPlayer player = client.player;
        if (player == null || !CPMCompat.isLoaded()) return;

        Set<String> allTrackedLayers = new HashSet<>(ACTIVE_LAYERS.keySet());
        List<LayerRule> matchingRules = new ArrayList<>();

        for (LayerRule rule : FlabConfig.getRules()) {
            if (rule.layerActions != null) {
                for (LayerAction action : rule.layerActions) {
                    if (action.layerName != null && !action.layerName.isBlank()) {
                        allTrackedLayers.add(action.layerName);
                    }
                }
            }
            if (TriggerMatcher.matchesRule(player.getInventory(), rule)) {
                matchingRules.add(rule);
            }
        }

        // Ordena da MAIOR prioridade para a MENOR prioridade
        matchingRules.sort((a, b) -> Integer.compare(b.priority, a.priority));

        // Resolve o estado final de cada Layer respeitando a prioridade
        Map<String, Boolean> resolvedStates = new HashMap<>();
        for (LayerRule rule : matchingRules) {
            for (LayerAction action : rule.layerActions) {
                if (action.layerName == null || action.layerName.isBlank()) continue;
                resolvedStates.putIfAbsent(action.layerName, action.turnOn);
            }
        }

        boolean forceResync = (++resyncTimer >= 20);
        if (forceResync) {
            resyncTimer = 0;
        }

        for (String layer : allTrackedLayers) {
            boolean shouldBeOn = resolvedStates.getOrDefault(layer, false);
            boolean wasOn = ACTIVE_LAYERS.getOrDefault(layer, false);

            if (shouldBeOn != wasOn || (shouldBeOn && forceResync)) {
                CPMCompat.setLayerActive(layer, shouldBeOn);
                ACTIVE_LAYERS.put(layer, shouldBeOn);
            }
        }
    }
}