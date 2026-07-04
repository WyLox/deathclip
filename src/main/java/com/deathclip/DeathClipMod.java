package com.deathclip;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.stat.Stats;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class DeathClipMod implements ClientModInitializer {

    public static final String MOD_ID = "deathclip";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private final OBSWebSocketClient obsClient = new OBSWebSocketClient();

    @Override
    public void onInitializeClient() {
        DeathClipConfig.load();
        TriggerManager.init(obsClient);

        DeathClipConfig.Triggers t = DeathClipConfig.getInstance().triggers;

        // — Mort
        if (t.death) {
            ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
                if (screen instanceof DeathScreen) {
                    TriggerManager.fire("death");
                }
            });
        }

        // — Kill et low health (vérifiés à chaque tick)
        AtomicInteger prevKills = new AtomicInteger(-1);
        AtomicBoolean wasLowHealth = new AtomicBoolean(false);

        if (t.kill || t.lowHealth) {
            ClientTickEvents.END_CLIENT_TICK.register(client -> {
                if (client.player == null) return;

                if (t.kill) {
                    int kills = client.player.getStatHandler().getStat(Stats.CUSTOM.getOrCreateStat(Stats.PLAYER_KILLS))
                              + client.player.getStatHandler().getStat(Stats.CUSTOM.getOrCreateStat(Stats.MOB_KILLS));
                    if (prevKills.get() == -1) {
                        prevKills.set(kills);
                    } else if (kills > prevKills.get()) {
                        prevKills.set(kills);
                        TriggerManager.fire("kill");
                    }
                }

                if (t.lowHealth && !client.player.isDead()) {
                    float hearts = client.player.getHealth() / 2f;
                    boolean isLow = hearts > 0 && hearts <= t.lowHealthThreshold;
                    if (isLow && !wasLowHealth.get()) {
                        TriggerManager.fire("low_health");
                    }
                    wasLowHealth.set(isLow);
                }
            });
        }

        // — Touche manuelle (F8 par défaut, reconfigurable dans Options > Contrôles)
        if (t.manualKey) {
            KeyBinding saveKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.deathclip.save",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F8,
                "category.deathclip"
            ));
            ClientTickEvents.END_CLIENT_TICK.register(client -> {
                if (saveKey.wasPressed()) {
                    TriggerManager.fire("manual");
                }
            });
        }
    }
}
