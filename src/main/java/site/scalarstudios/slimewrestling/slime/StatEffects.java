package site.scalarstudios.slimewrestling.slime;

/**
 * What each stat point is worth. Every stat goes from 0 to 10, and at 5 (where every slime starts) a Wrestling Slime
 * matches a medium (size 2) vanilla slime, apart from health and damage.
 *
 * - Size: how big the slime is, from half size to one and a half times size
 * - Bounce: how high it jumps, from about 1.25 blocks (a normal jump, just enough to climb a block) to about 3.3 blocks
 * - Speed: how fast it moves
 * - Vitality: its maximum health, from 5 to 15 hearts
 * - Attack: how much damage each hit deals, from half a heart to 2.5 hearts
 */
public final class StatEffects {
    private StatEffects() {}

    /**
     * Gets how much bigger or smaller the slime is than normal
     *
     * @param size the Size stat
     * @return the scale, 0.5 to 1.5
     */
    public static double scale(int size) {
        return 0.5 + 0.1 * size;
    }

    /**
     * Gets how hard the slime jumps (the jump strength attribute, 0.42 is a normal jump)
     *
     * @param bounce the Bounce stat
     * @return the jump strength, 0.42 to 0.72
     */
    public static double jumpStrength(int bounce) {
        return 0.42 + 0.03 * bounce;
    }

    /**
     * Gets how fast the slime moves (the movement speed attribute, 0.4 matches a medium vanilla slime)
     *
     * @param speed the Speed stat
     * @return the movement speed, 0.25 to 0.55
     */
    public static double movementSpeed(int speed) {
        return 0.25 + 0.03 * speed;
    }

    /**
     * Gets the slime's maximum health
     *
     * @param vitality the Vitality stat
     * @return the maximum health, 10 to 30 (5 to 15 hearts)
     */
    public static double maxHealth(int vitality) {
        return 10.0 + 2.0 * vitality;
    }

    /**
     * Gets how much damage each of the slime's hits deals
     *
     * @param attack the Attack stat
     * @return the attack damage, 1 to 5 (half a heart to 2.5 hearts)
     */
    public static double attackDamage(int attack) {
        return 1.0 + 0.4 * attack;
    }
}
