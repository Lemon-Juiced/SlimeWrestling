package site.scalarstudios.slimewrestling.entity.goal;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import site.scalarstudios.slimewrestling.entity.WrestlingSlime;

import java.util.EnumSet;

/**
 * Makes a Wrestling Slime join in on whatever its owner attacks, like a tamed wolf does. It still won't attack slimes
 * of its own color.
 */
public class AssistOwnerGoal extends TargetGoal {
    private final WrestlingSlime slime;
    private LivingEntity ownerTarget;
    // When the owner last hit something, so the slime only reacts once to each hit
    private int timestamp;

    public AssistOwnerGoal(WrestlingSlime slime) {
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
        this.ownerTarget = owner.getLastHurtMob();
        return owner.getLastHurtMobTimestamp() != this.timestamp && this.canAttack(this.ownerTarget, TargetingConditions.DEFAULT);
    }

    @Override
    public void start() {
        this.mob.setTarget(this.ownerTarget);
        ServerPlayer owner = this.slime.getOnlineOwner();
        if (owner != null) {
            this.timestamp = owner.getLastHurtMobTimestamp();
        }
        super.start();
    }
}
