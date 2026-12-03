package kava.client.util;

import net.minecraft.entity.LivingEntity;

public final class AntiBot {
    private AntiBot() {
    }

    public static boolean isBot(LivingEntity entity) {
        if (entity == null) {
            return true;
        }

        String name = entity.getName().getString();
        if (name == null || name.isEmpty()) {
            return true;
        }

        String lower = name.toLowerCase();
        return lower.contains("bot")
                || lower.contains("[npc]")
                || lower.startsWith("npc")
                || name.length() < 2;
    }
}
