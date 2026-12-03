package site.scalarstudios.slimewrestling.slime;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * One of the five stats that decide how a slime fights
 */
public enum SlimeStat {
    SIZE("size"),
    BOUNCE("bounce"),
    ATTACK("attack"),
    VITALITY("vitality"),
    SPEED("speed");

    private final String name;

    SlimeStat(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    /**
     * Gets the translated name of this stat
     *
     * @return the stat's display name
     */
    public MutableComponent getDisplayName() {
        return Component.translatable("stat.slimewrestling." + this.name);
    }
}
