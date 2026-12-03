package site.scalarstudios.slimewrestling.entity.goal;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import site.scalarstudios.slimewrestling.entity.WrestlingSlime;

import java.util.EnumSet;

/**
 * Makes a Wrestling Slime turn on whatever just hurt its owner, like a tamed wolf does
 */
public class DefendOwnerGoal extends TargetGoal {
    private final WrestlingSlime slime;
    private LivingEntity ownerAttacker;
    // When the owner was last hurt, so the slime only reacts once to each hit
    private int timestamp;

    public DefendOwnerGoal(WrestlingSlime slime) {
        super(slime, false);
        this.slime = slime;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        ServerPlayer owner = this.slime.getOnlineOwner();
        if (owner == null || owner.level() != this.slime.level()) {
            return false;
        }
        DamageSource lastDamage = owner.getLastDamageSource(100);
        if (lastDamage == null || lastDamage.is(DamageTypeTags.NO_WOLF_RETALIATION)) {
            return false;
        }
        this.ownerAttacker = owner.getLastHurtByMob();
        return owner.getLastHurtByMobTimestamp() != this.timestamp && this.canAttack(this.ownerAttacker, TargetingConditions.DEFAULT);
    }

    @Override
    public void start() {
        this.mob.setTarget(this.ownerAttacker);
        ServerPlayer owner = this.slime.getOnlineOwner();
        if (owner != null) {
            this.timestamp = owner.getLastHurtByMobTimestamp();
        }
        super.start();
    }
}
