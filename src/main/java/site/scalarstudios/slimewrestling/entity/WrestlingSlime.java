package site.scalarstudios.slimewrestling.entity;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.slimewrestling.item.WrestlingSlimeItem;
import site.scalarstudios.slimewrestling.item.component.SlimeWrestlingComponents;
import site.scalarstudios.slimewrestling.particle.SlimeWrestlingParticles;
import site.scalarstudios.slimewrestling.slime.Heritage;
import site.scalarstudios.slimewrestling.slime.SlimeColors;
import site.scalarstudios.slimewrestling.slime.SlimeData;
import site.scalarstudios.slimewrestling.slime.SlimeStats;

import java.util.UUID;

/**
 * A slime raised to wrestle. It's deployed from a Wrestling Slime item and carries that item's color, heritage and
 * stats. It can be dyed like a sheep to change its color (its team).
 *
 * The item stays in its owner's inventory the whole time. When the slime is defeated it goes back into that item
 * instead of dying for good (and doesn't split like a vanilla slime). A slime only stays out while its owner is online
 * and still has its item; otherwise it removes itself, so a slime can never be out twice. Anything that changes while
 * it's out (like its color) is written to the item straight away, so nothing is lost when that happens.
 *
 * For now it only hops around peacefully: it never targets or damages anything. Fighting and teams come later.
 */
public class WrestlingSlime extends AbstractCubeMob {
    private static final EntityDataAccessor<Byte> DATA_COLOR = SynchedEntityData.defineId(WrestlingSlime.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_HERITAGE = SynchedEntityData.defineId(WrestlingSlime.class, EntityDataSerializers.BYTE);

    // Every wrestling slime is this size until the Size stat is hooked up
    private static final int PLACEHOLDER_SIZE = 2;

    // How often a slime checks that its owner still has its item, in ticks
    private static final int LINK_CHECK_INTERVAL = 20;

    // Only the server needs the stats for now, so they aren't synced
    private SlimeStats stats = SlimeStats.DEFAULT;

    // The player whose Wrestling Slime item this slime came from
    private @Nullable UUID owner;

    public WrestlingSlime(EntityType<? extends WrestlingSlime> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_COLOR, (byte) SlimeData.DEFAULT_COLOR.getId());
        entityData.define(DATA_HERITAGE, (byte) Heritage.SLIME.ordinal());
    }

    // No fighting yet
    @Override
    protected void addBehaviourGoals() {}

    @Override
    protected void addTargetingGoals() {}

    @Override
    protected boolean canDealDamage() {
        return false;
    }

    public DyeColor getColor() {
        return DyeColor.byId(this.entityData.get(DATA_COLOR));
    }

    public void setColor(DyeColor color) {
        this.entityData.set(DATA_COLOR, (byte) color.getId());
    }

    public Heritage getHeritage() {
        return Heritage.byId(this.entityData.get(DATA_HERITAGE));
    }

    public SlimeStats getStats() {
        return this.stats;
    }

    /**
     * Gets this slime's color, heritage and stats, to store on its item
     *
     * @return the slime's data
     */
    public SlimeData getSlimeData() {
        return new SlimeData(this.getColor(), this.getHeritage(), this.stats);
    }

    /**
     * Gives this slime the color, heritage and stats from its item
     *
     * @param data the slime's data
     */
    public void setSlimeData(SlimeData data) {
        this.setColor(data.color());
        this.entityData.set(DATA_HERITAGE, (byte) data.heritage().ordinal());
        this.stats = data.stats();
    }

    public @Nullable UUID getOwner() {
        return this.owner;
    }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
    }

    /**
     * Gets this slime's owner if they're online
     *
     * @return the owner, or null if there isn't one or they're offline
     */
    private @Nullable ServerPlayer getOnlineOwner() {
        if (this.owner == null || !(this.level() instanceof ServerLevel level)) {
            return null;
        }
        return level.getServer().getPlayerList().getPlayer(this.owner);
    }

    @Override
    public void tick() {
        super.tick();
        // A slime whose owner is offline, or no longer has its item, has nowhere to return to, so it removes itself
        // instead of lingering as a second copy. This mostly catches slimes that were in unloaded chunks when they were
        // recalled, since everything else recalls the slime directly
        if (!this.level().isClientSide() && this.isAlive() && this.owner != null && this.tickCount % LINK_CHECK_INTERVAL == 0) {
            ServerPlayer owner = this.getOnlineOwner();
            if (owner == null || WrestlingSlimeItem.findLinkedStack(owner, this.getUUID()) == null) {
                this.discard();
            }
        }
    }

    /**
     * Writes this slime's current data to its owner's item, so changes made while it's out are never lost
     */
    private void syncToItem() {
        ServerPlayer owner = this.getOnlineOwner();
        if (owner != null) {
            ItemStack stack = WrestlingSlimeItem.findLinkedStack(owner, this.getUUID());
            if (stack != null) {
                stack.set(SlimeWrestlingComponents.SLIME_DATA.get(), this.getSlimeData());
            }
        }
    }

    /**
     * Sends a defeated slime back into its owner's item
     */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        ServerPlayer owner = this.getOnlineOwner();
        if (owner != null) {
            ItemStack stack = WrestlingSlimeItem.findLinkedStack(owner, this.getUUID());
            if (stack != null) {
                WrestlingSlimeItem.storeSlime(stack, this);
            }
        }
    }

    /**
     * Dyes the slime when it's right clicked with a dye, like a sheep
     */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        DyeColor dye = stack.get(DataComponents.DYE);
        if (dye != null && this.isAlive() && this.getColor() != dye) {
            this.level().playSound(player, this, SoundEvents.DYE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
            if (!this.level().isClientSide()) {
                this.setColor(dye);
                this.syncToItem();
                stack.consume(1, player);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    // Magma Cube heritage is immune to fire and lava
    @Override
    public boolean fireImmune() {
        return this.getHeritage() == Heritage.MAGMA_CUBE || super.fireImmune();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("SlimeData", SlimeData.CODEC, this.getSlimeData());
        output.storeNullable("Owner", UUIDUtil.CODEC, this.owner);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setSlimeData(input.read("SlimeData", SlimeData.CODEC).orElse(SlimeData.DEFAULT));
        this.owner = input.read("Owner", UUIDUtil.CODEC).orElse(null);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData groupData) {
        // Never spawn as a baby
        if (groupData == null) {
            groupData = new AgeableMob.AgeableMobGroupData(false);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    @Override
    protected void setSpawnSize(ServerLevelAccessor level, DifficultyInstance difficulty) {
        this.setSize(PLACEHOLDER_SIZE, true);
    }

    @Override
    protected boolean canBeABaby() {
        return false;
    }

    // Placed slimes belong to someone, so they never despawn
    @Override
    public boolean removeWhenFarAway(double distSqr) {
        return false;
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }

    // The landing splat, in the slime's color
    @Override
    protected ParticleOptions getParticleType() {
        return ColorParticleOption.create(SlimeWrestlingParticles.SLIME.get(), SlimeColors.get(this.getColor()));
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isTiny() ? SoundEvents.SLIME_HURT_SMALL : SoundEvents.SLIME_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isTiny() ? SoundEvents.SLIME_DEATH_SMALL : SoundEvents.SLIME_DEATH;
    }

    @Override
    protected SoundEvent getSquishSound() {
        return this.isTiny() ? SoundEvents.SLIME_SQUISH_SMALL : SoundEvents.SLIME_SQUISH;
    }

    @Override
    protected SoundEvent getJumpSound() {
        return this.isTiny() ? SoundEvents.SLIME_JUMP_SMALL : SoundEvents.SLIME_JUMP;
    }
}
