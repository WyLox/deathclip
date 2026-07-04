package com.deathclip;

public class TriggerManager {

    private static OBSWebSocketClient obsClient;

    public static void init(OBSWebSocketClient client) {
        obsClient = client;
    }

    public static void fire(String trigger) {
        DeathClipMod.LOGGER.info("[DeathClip] Trigger: {} — saving OBS replay buffer", trigger);
        obsClient.saveReplayBuffer(DeathClipConfig.getInstance().delaySeconds);
    }
}
