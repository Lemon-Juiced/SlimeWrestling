package site.scalarstudios.slimewrestling.entity;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.Tags;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.slimewrestling.entity.goal.AssistOwnerGoal;
import site.scalarstudios.slimewrestling.entity.goal.DefendOwnerGoal;
import site.scalarstudios.slimewrestling.item.LoveJellyItem;
import site.scalarstudios.slimewrestling.item.SaddleJellyItem;
import site.scalarstudios.slimewrestling.item.SlimeLinkerItem;
import site.scalarstudios.slimewrestling.item.SlimeWrestlingItems;
import site.scalarstudios.slimewrestling.item.StatJellyItem;
import site.scalarstudios.slimewrestling.item.WrestlingSlimeItem;
import site.scalarstudios.slimewrestling.item.component.SlimeWrestlingComponents;
import site.scalarstudios.slimewrestling.particle.SlimeWrestlingParticles;
import site.scalarstudios.slimewrestling.slime.Heritage;
import site.scalarstudios.slimewrestling.slime.SlimeColors;
import site.scalarstudios.slimewrestling.slime.SlimeData;
import site.scalarstudios.slimewrestling.slime.SlimeStat;
import site.scalarstudios.slimewrestling.slime.SlimeStats;
import site.scalarstudios.slimewrestling.slime.StatEffects;

import it.unimi.dsi.fastutil.ints.IntList;

import java.util.EnumSet;
import java.util.List;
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
 * A slime's color is its team. It attacks any slime of a different color it sees, and like a pet it fights back when
 * hurt, turns on anything that hurts its owner, joins in on whatever its owner attacks, and loosely follows its owner
 * around. It never attacks its owner or slimes of its own color, and only damages the thing it's fighting, by bumping
 * into it.
 *
 * A Saddle Jelly turns it into a Racing Slime instead: it stops fighting (and other slimes leave it alone), and its
 * owner can ride it. It hops along while ridden, and holding Space charges a bigger jump like a horse. Shears take the
 * saddle off again.
 */
public class WrestlingSlime extends AbstractCubeMob implements PlayerRideableJumping {
    private static final EntityDataAccessor<Byte> DATA_COLOR = SynchedEntityData.defineId(WrestlingSlime.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_HERITAGE = SynchedEntityData.defineId(WrestlingSlime.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> DATA_RACING = SynchedEntityData.defineId(WrestlingSlime.class, EntityDataSerializers.BOOLEAN);
    // Stats and generation are synced so the Slime Lens can show them. The five stats are packed 4 bits each into one int
    private static final EntityDataAccessor<Integer> DATA_STATS = SynchedEntityData.defineId(WrestlingSlime.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_GENERATION = SynchedEntityData.defineId(WrestlingSlime.class, EntityDataSerializers.INT);

    // Breeding: how long a slime stays in love after a Love Jelly, how far it looks for a partner, and how long before
    // it can breed again
    private static final int LOVE_TICKS = 30 * 20;
    private static final double PARTNER_RANGE = 8.0;
    private static final int BREEDING_COOLDOWN_TICKS = 5 * 60 * 20;

    // While ridden, a Racing Slime hops along on its own every HOP_INTERVAL ticks, this high
    private static final int HOP_INTERVAL = 8;
    private static final double HOP_POWER = 0.25;

    // Every wrestling slime is a medium (size 2) cube mob, then scaled up or down by its Size stat
    private static final int BASE_SIZE = 2;

    // Tells clients to draw a Sulfur Cube heritage slime's burst (an entity event id vanilla doesn't use)
    private static final byte SULFUR_BURST_EVENT = 100;

    // How far a Sulfur Cube heritage slime's burst reaches past the slime's own width, and how hard it hits compared to
    // the slime's normal attack
    private static final double SULFUR_BURST_BASE_RADIUS = 2.0;
    private static final float SULFUR_BURST_DAMAGE_MULTIPLIER = 2.0F;

    // Slime heritage regeneration: after this long out of combat it heals HEAL_AMOUNT every HEAL_INTERVAL ticks
    private static final int OUT_OF_COMBAT_TICKS = 15 * 20;
    private static final int HEAL_INTERVAL = 3 * 20;
    private static final float HEAL_AMOUNT = 1.0F;

    // How often a slime checks that its owner still has its item, in ticks
    private static final int LINK_CHECK_INTERVAL = 20;

    // The player whose Wrestling Slime item this slime came from (or who bred it)
    private @Nullable UUID owner;

    // False for a bred slime that hasn't been turned into an item with a Slime Linker yet. It has no item to go back
    // into, so it isn't removed when its owner logs out, and it drops as an item if it's defeated
    private boolean linked = true;

    // How much longer it's in love after a Love Jelly, who fed it, and the game time it can breed again
    private int inLove;
    private @Nullable UUID loveCause;
    private long breedingCooldownEnd;

    // The last tick this slime was in combat (had a target, took damage or dealt damage)
    private int lastCombatTick;

    // How charged the rider's jump is (0 when there's no jump waiting), and when the slime can next hop while ridden
    private float playerJumpPendingScale;
    private int hopCooldown;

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
        entityData.define(DATA_RACING, false);
        entityData.define(DATA_STATS, packStats(SlimeStats.DEFAULT));
        entityData.define(DATA_GENERATION, 1);
    }

    // Hop after the target (jumping more often while fighting), otherwise hop back toward the owner when it strays
    @Override
    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(2, new CubeMobAttackGoal(this));
        this.goalSelector.addGoal(3, new FollowOwnerGoal(this));
    }

    @Override
    protected void addTargetingGoals() {
        // Fight back when hurt, defend the owner, help the owner, then go after slimes of other colors
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new DefendOwnerGoal(this));
        this.targetSelector.addGoal(3, new AssistOwnerGoal(this));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, WrestlingSlime.class, true, (target, level) -> target instanceof WrestlingSlime other && other.getColor() != this.getColor()));
    }

    /**
     * Slimes never fight their owner or slimes of their own color, and Racing Slimes never fight at all (or get fought).
     * This also makes them drop a target that's dyed to their color mid-fight.
     */
    @Override
    public boolean canAttack(LivingEntity target) {
        if (this.isRacing() || (target instanceof WrestlingSlime other && other.isRacing())) {
            return false;
        }
        if (this.owner != null && this.owner.equals(target.getUUID())) {
            return false;
        }
        if (target instanceof WrestlingSlime other && other.getColor() == this.getColor()) {
            return false;
        }
        return super.canAttack(target);
    }

    // Only deals damage while it has something to fight
    @Override
    protected boolean canDealDamage() {
        return this.isEffectiveAi() && this.getTarget() != null && this.getTarget().isAlive();
    }

    // Only hurts the thing it's fighting, never a bystander it bumps into
    @Override
    protected void dealDamage(LivingEntity target) {
        if (target == this.getTarget()) {
            super.dealDamage(target);
            this.lastCombatTick = this.tickCount;
        }
    }

    // Vanilla slimes only hurt players and iron golems by touching them, so hurt any other target the same way
    @Override
    public void push(Entity entity) {
        super.push(entity);
        if (entity == this.getTarget() && !(entity instanceof IronGolem) && this.canDealDamage()) {
            this.dealDamage((LivingEntity) entity);
        }
    }

    // Defeated slimes go back into their item, so they never split like vanilla slimes
    @Override
    protected int getSplitCount() {
        return 0;
    }

    // Health comes from the Vitality stat, not the cube size
    @Override
    protected void setCubeMobHealth(int actualSize) {
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(StatEffects.maxHealth(this.getStats().vitality()));
    }

    // Setting the cube size resets movement speed (and health), so put the stats back on top of it
    @Override
    public void setSize(int size, boolean updateHealth) {
        super.setSize(size, updateHealth);
        this.applyStats();
    }

    /**
     * Turns the slime's stats into its attributes: Size scales it, Bounce sets how high it jumps, Speed how fast it
     * moves, Vitality its maximum health and Attack how hard it hits. See StatEffects for the numbers.
     */
    private void applyStats() {
        this.getAttribute(Attributes.SCALE).setBaseValue(StatEffects.scale(this.getStats().size()));
        this.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(StatEffects.jumpStrength(this.getStats().bounce()));
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(StatEffects.movementSpeed(this.getStats().speed()));
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(StatEffects.maxHealth(this.getStats().vitality()));
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(StatEffects.attackDamage(this.getStats().attack()));
        if (this.getHealth() > this.getMaxHealth()) {
            this.setHealth(this.getMaxHealth());
        }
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
        return unpackStats(this.entityData.get(DATA_STATS));
    }

    /**
     * Changes the slime's stats, updating its size, speed, health and so on to match
     *
     * @param stats the new stats
     */
    public void setStats(SlimeStats stats) {
        this.entityData.set(DATA_STATS, packStats(stats));
        this.applyStats();
    }

    public int getGeneration() {
        return this.entityData.get(DATA_GENERATION);
    }

    public boolean isLinked() {
        return this.linked;
    }

    private static int packStats(SlimeStats stats) {
        return stats.size() | stats.bounce() << 4 | stats.attack() << 8 | stats.vitality() << 12 | stats.speed() << 16;
    }

    private static SlimeStats unpackStats(int packed) {
        return new SlimeStats(packed & 15, packed >> 4 & 15, packed >> 8 & 15, packed >> 12 & 15, packed >> 16 & 15);
    }

    /**
     * Gets this slime's color, heritage and stats, to store on its item
     *
     * @return the slime's data
     */
    public boolean isRacing() {
        return this.entityData.get(DATA_RACING);
    }

    /**
     * Saddles or unsaddles the slime. A Racing Slime drops whatever it was fighting.
     *
     * @param racing true to make it a Racing Slime
     */
    public void setRacing(boolean racing) {
        this.entityData.set(DATA_RACING, racing);
        if (racing) {
            this.setTarget(null);
        } else {
            this.ejectPassengers();
        }
    }

    public SlimeData getSlimeData() {
        return new SlimeData(this.getColor(), this.getHeritage(), this.getStats(), this.isRacing(), this.getGeneration(), this.breedingCooldownEnd);
    }

    /**
     * Gives this slime the color, heritage and stats from its item
     *
     * @param data the slime's data
     */
    public void setSlimeData(SlimeData data) {
        this.setColor(data.color());
        this.entityData.set(DATA_HERITAGE, (byte) data.heritage().ordinal());
        this.entityData.set(DATA_RACING, data.racing());
        this.entityData.set(DATA_GENERATION, data.generation());
        this.breedingCooldownEnd = data.breedingCooldownEnd();
        this.setStats(data.stats());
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
    public @Nullable ServerPlayer getOnlineOwner() {
        if (this.owner == null || !(this.level() instanceof ServerLevel level)) {
            return null;
        }
        return level.getServer().getPlayerList().getPlayer(this.owner);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.isAlive()) {
            this.tickRegeneration();
            this.tickLove();
        }
        // A slime whose owner is offline, or no longer has its item, has nowhere to return to, so it removes itself
        // instead of lingering as a second copy. This mostly catches slimes that were in unloaded chunks when they were
        // recalled, since everything else recalls the slime directly
        if (!this.level().isClientSide() && this.isAlive() && this.linked && this.owner != null && this.tickCount % LINK_CHECK_INTERVAL == 0) {
            ServerPlayer owner = this.getOnlineOwner();
            if (owner == null || WrestlingSlimeItem.findLinkedStack(owner, this.getUUID()) == null) {
                this.discard();
            }
        }
    }

    /**
     * Slime heritage slowly regenerates once it's been out of combat for a while: after 15 seconds without a target,
     * taking damage or dealing damage, it heals half a heart every 3 seconds
     */
    private void tickRegeneration() {
        if (this.getTarget() != null) {
            this.lastCombatTick = this.tickCount;
        }
        if (this.getHeritage() != Heritage.SLIME || this.getHealth() >= this.getMaxHealth()) {
            return;
        }
        int outOfCombat = this.tickCount - this.lastCombatTick;
        if (outOfCombat >= OUT_OF_COMBAT_TICKS && (outOfCombat - OUT_OF_COMBAT_TICKS) % HEAL_INTERVAL == 0) {
            this.heal(HEAL_AMOUNT);
        }
    }

    // Taking damage counts as being in combat
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        boolean hurt = super.hurtServer(level, source, damage);
        if (hurt) {
            this.lastCombatTick = this.tickCount;
        }
        return hurt;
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
     * Sends a defeated slime back into its owner's item, and makes a Sulfur Cube heritage slime burst
     */
    @Override
    public void die(DamageSource source) {
        // Only react to the death itself, not to die being called again on a slime that's already dying
        boolean alreadyDead = this.dead;
        super.die(source);
        if (alreadyDead || this.level().isClientSide()) {
            return;
        }

        if (this.linked) {
            ServerPlayer owner = this.getOnlineOwner();
            if (owner != null) {
                ItemStack stack = WrestlingSlimeItem.findLinkedStack(owner, this.getUUID());
                if (stack != null) {
                    WrestlingSlimeItem.storeSlime(stack, this);
                }
            }
        } else if (this.level() instanceof ServerLevel level) {
            // A bred slime that was never linked has no item to go back into, so it drops as one instead of being lost
            this.spawnAtLocation(level, WrestlingSlimeItem.createStack(this.getSlimeData()));
        }

        if (this.getHeritage() == Heritage.SULFUR_CUBE && this.level() instanceof ServerLevel level) {
            this.sulfurBurst(level);
        }
    }

    /**
     * Bursts like a firework: damages the slime's enemies nearby (its target, and slimes of other colors) without
     * breaking any blocks or hurting its owner or allies. The damage is twice the slime's Attack damage, falling off to
     * half at the edge of the burst, and the burst grows with the slime's Size. A last resort that can drag the opponent
     * down with it and force a draw.
     *
     * @param level the level the slime is in
     */
    private void sulfurBurst(ServerLevel level) {
        double radius = SULFUR_BURST_BASE_RADIUS + this.getBbWidth();
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * SULFUR_BURST_DAMAGE_MULTIPLIER;
        LivingEntity target = this.getTarget();
        DamageSource burst = this.damageSources().explosion(this, this);

        for (LivingEntity nearby : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius))) {
            double distance = nearby.distanceTo(this);
            boolean enemy = nearby == target || nearby instanceof WrestlingSlime;
            if (nearby == this || !nearby.isAlive() || distance > radius || !enemy || !this.canAttack(nearby)) {
                continue;
            }
            float falloff = (float) (1.0 - 0.5 * distance / radius);
            if (nearby.hurtServer(level, burst, damage * falloff)) {
                // Knock it away from the burst
                nearby.knockback(0.6 * falloff, this.getX() - nearby.getX(), this.getZ() - nearby.getZ(), burst, damage * falloff);
            }
        }

        // The firework itself is drawn (and heard) on the clients, see handleEntityEvent
        level.broadcastEntityEvent(this, SULFUR_BURST_EVENT);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == SULFUR_BURST_EVENT) {
            // A firework in the slime's own color, fading to white
            FireworkExplosion explosion = new FireworkExplosion(FireworkExplosion.Shape.LARGE_BALL, IntList.of(this.getColor().getFireworkColor()), IntList.of(0xFFFFFF), false, true);
            this.level().createFireworks(this.getX(), this.getY() + this.getBbHeight() / 2.0, this.getZ(), 0.0, 0.0, 0.0, List.of(explosion), true);
        } else {
            super.handleEntityEvent(id);
        }
    }

    /**
     * Handles right clicking the slime: feeding it a Jelly, saddling it with a Saddle Jelly, unsaddling it with Shears,
     * dyeing it (like a sheep), or riding it if it's a Racing Slime
     */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!this.isAlive()) {
            return super.mobInteract(player, hand);
        }
        if (stack.getItem() instanceof StatJellyItem jelly) {
            return this.feed(player, stack, jelly);
        }
        if (stack.getItem() instanceof LoveJellyItem) {
            return this.fallInLove(player, stack);
        }
        if (stack.getItem() instanceof SlimeLinkerItem) {
            return this.link(player, stack);
        }
        if (stack.getItem() instanceof SaddleJellyItem) {
            return this.saddle(player, stack);
        }
        if (this.isRacing() && stack.is(Tags.Items.TOOLS_SHEAR)) {
            return this.unsaddle(player, stack, hand);
        }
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
        if (this.isRacing() && !player.isSecondaryUseActive() && !this.isVehicle()) {
            return this.mount(player);
        }
        return super.mobInteract(player, hand);
    }

    /**
     * Checks that a player is allowed to change or ride this slime, telling them if they aren't
     *
     * @param player the player
     * @return true if they're the owner (or the slime has none)
     */
    private boolean checkOwner(Player player) {
        if (this.owner != null && !this.owner.equals(player.getUUID())) {
            player.sendOverlayMessage(Component.translatable("entity.slimewrestling.wrestling_slime.not_owner").withStyle(ChatFormatting.RED));
            return false;
        }
        return true;
    }

    /**
     * Feeds the slime a Love Jelly so it looks for a partner to breed with: another slime of its color that's also in
     * love. The Jelly isn't used up if the slime is already in love or still recovering from breeding.
     *
     * @param player the player feeding it
     * @param stack  the Love Jelly
     * @return the result of the interaction
     */
    private InteractionResult fallInLove(Player player, ItemStack stack) {
        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!this.checkOwner(player)) {
            return InteractionResult.FAIL;
        }
        if (this.inLove > 0) {
            player.sendOverlayMessage(Component.translatable("entity.slimewrestling.wrestling_slime.already_in_love").withStyle(ChatFormatting.RED));
            return InteractionResult.FAIL;
        }
        long cooldownLeft = this.breedingCooldownEnd - this.level().getGameTime();
        if (cooldownLeft > 0) {
            player.sendOverlayMessage(Component.translatable("entity.slimewrestling.wrestling_slime.breeding_cooldown", (cooldownLeft + 19) / 20).withStyle(ChatFormatting.RED));
            return InteractionResult.FAIL;
        }
        this.inLove = LOVE_TICKS;
        this.loveCause = player.getUUID();
        stack.consume(1, player);
        this.playSound(SoundEvents.SLIME_SQUISH, 1.0F, 1.6F);
        this.heartParticles(3);
        return InteractionResult.SUCCESS_SERVER;
    }

    /**
     * Counts down the slime's love, and breeds with the first slime of its color nearby that's also in love
     */
    private void tickLove() {
        if (this.inLove <= 0) {
            return;
        }
        this.inLove--;
        if (this.tickCount % 10 == 0) {
            this.heartParticles(1);
        }
        if (this.tickCount % 10 != 0 || !(this.level() instanceof ServerLevel level)) {
            return;
        }
        for (WrestlingSlime partner : level.getEntitiesOfClass(WrestlingSlime.class, this.getBoundingBox().inflate(PARTNER_RANGE))) {
            if (partner != this && partner.isAlive() && partner.inLove > 0 && partner.getColor() == this.getColor()) {
                this.breedWith(level, partner);
                return;
            }
        }
    }

    /**
     * Breeds with another slime of the same color, making a new slime between them. The baby has the parents' color,
     * their averaged stats (see SlimeStats.breed), their heritage (a random one of the two if they differ), and is one
     * generation after the older parent. It belongs to whoever fed this slime its Love Jelly, but has no item until
     * they use a Slime Linker on it.
     *
     * @param level   the level the slimes are in
     * @param partner the other parent
     */
    private void breedWith(ServerLevel level, WrestlingSlime partner) {
        SlimeData mine = this.getSlimeData();
        SlimeData theirs = partner.getSlimeData();
        Heritage heritage = mine.heritage() == theirs.heritage() ? mine.heritage() : (this.random.nextBoolean() ? mine.heritage() : theirs.heritage());
        SlimeStats stats = SlimeStats.breed(mine.stats(), theirs.stats(), this.random);
        int generation = Math.max(mine.generation(), theirs.generation()) + 1;
        SlimeData babyData = new SlimeData(this.getColor(), heritage, stats, false, generation, 0L);
        UUID breeder = this.loveCause;

        WrestlingSlime baby = SlimeWrestlingEntities.WRESTLING_SLIME.get().spawn(level, placed -> {
            placed.setSlimeData(babyData);
            placed.setOwner(breeder);
            placed.linked = false;
        }, this.blockPosition(), EntitySpawnReason.BREEDING, false, false);
        if (baby == null) {
            return;
        }
        baby.setHealth(baby.getMaxHealth());
        baby.snapTo((this.getX() + partner.getX()) / 2.0, Math.max(this.getY(), partner.getY()), (this.getZ() + partner.getZ()) / 2.0, this.getYRot(), 0.0F);

        for (WrestlingSlime parent : List.of(this, partner)) {
            parent.inLove = 0;
            parent.loveCause = null;
            parent.breedingCooldownEnd = level.getGameTime() + BREEDING_COOLDOWN_TICKS;
            parent.syncToItem();
            parent.heartParticles(6);
        }
        this.playSound(SoundEvents.SLIME_SQUISH, 1.0F, 0.8F);
        ServerPlayer player = breeder == null ? null : level.getServer().getPlayerList().getPlayer(breeder);
        if (player != null) {
            player.sendOverlayMessage(Component.translatable("entity.slimewrestling.wrestling_slime.bred", generation).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }

    private void heartParticles(int count) {
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + this.getBbHeight() * 0.8, this.getZ(), count, this.getBbWidth() * 0.3, this.getBbHeight() * 0.2, this.getBbWidth() * 0.3, 0.0);
        }
    }

    /**
     * Turns a bred slime that hasn't got an item yet into one with a Slime Linker, giving it to the player
     *
     * @param player the player linking it
     * @param stack  the Slime Linker
     * @return the result of the interaction
     */
    private InteractionResult link(Player player, ItemStack stack) {
        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (this.linked) {
            player.sendOverlayMessage(Component.translatable("entity.slimewrestling.wrestling_slime.already_linked").withStyle(ChatFormatting.RED));
            return InteractionResult.FAIL;
        }
        if (!this.checkOwner(player)) {
            return InteractionResult.FAIL;
        }
        ItemStack slimeItem = WrestlingSlimeItem.createStack(this.getSlimeData());
        if (!player.getInventory().add(slimeItem) && this.level() instanceof ServerLevel level) {
            player.spawnAtLocation(level, slimeItem);
        }
        stack.consume(1, player);
        this.playSound(SoundEvents.SLIME_SQUISH_SMALL, 1.0F, 1.2F);
        this.discard();
        return InteractionResult.SUCCESS_SERVER;
    }

    /**
     * Saddles the slime with a Saddle Jelly, turning it into a Racing Slime. The Jelly isn't used up if it's already one.
     *
     * @param player the player saddling it
     * @param stack  the Saddle Jelly
     * @return the result of the interaction
     */
    private InteractionResult saddle(Player player, ItemStack stack) {
        // The owner isn't synced, so the client leaves the checks to the server
        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!this.checkOwner(player)) {
            return InteractionResult.FAIL;
        }
        if (this.isRacing()) {
            player.sendOverlayMessage(Component.translatable("entity.slimewrestling.wrestling_slime.already_racing").withStyle(ChatFormatting.RED));
            return InteractionResult.FAIL;
        }
        this.setRacing(true);
        this.syncToItem();
        stack.consume(1, player);
        this.level().playSound(null, this, SoundEvents.HORSE_SADDLE.value(), SoundSource.NEUTRAL, 1.0F, 1.2F);
        player.sendOverlayMessage(Component.translatable("entity.slimewrestling.wrestling_slime.saddled").withStyle(ChatFormatting.GREEN));
        return InteractionResult.SUCCESS_SERVER;
    }

    /**
     * Takes the saddle off a Racing Slime with Shears, turning it back into a Wrestling Slime and giving the Saddle Jelly
     * back
     *
     * @param player the player unsaddling it
     * @param shears the Shears
     * @param hand   the hand holding the Shears
     * @return the result of the interaction
     */
    private InteractionResult unsaddle(Player player, ItemStack shears, InteractionHand hand) {
        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!this.checkOwner(player)) {
            return InteractionResult.FAIL;
        }
        this.setRacing(false);
        this.syncToItem();
        shears.hurtAndBreak(1, player, hand.asEquipmentSlot());
        ItemStack saddle = new ItemStack(SlimeWrestlingItems.SADDLE_JELLY.get());
        if (!player.getInventory().add(saddle) && this.level() instanceof ServerLevel level) {
            player.spawnAtLocation(level, saddle);
        }
        this.level().playSound(null, this, SoundEvents.SADDLE_UNEQUIP.value(), SoundSource.NEUTRAL, 1.0F, 1.2F);
        return InteractionResult.SUCCESS_SERVER;
    }

    /**
     * Lets the owner climb onto a Racing Slime
     *
     * @param player the player
     * @return the result of the interaction
     */
    private InteractionResult mount(Player player) {
        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!this.checkOwner(player)) {
            return InteractionResult.FAIL;
        }
        player.startRiding(this);
        return InteractionResult.SUCCESS_SERVER;
    }

    // A saddled slime is called a Racing Slime everywhere its name shows up (the Slime Lens, Jade, death messages...)
    @Override
    protected Component getTypeName() {
        return this.isRacing() ? Component.translatable("entity.slimewrestling.racing_slime") : super.getTypeName();
    }

    // Only a Racing Slime's rider steers it
    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        return this.isRacing() && this.getFirstPassenger() instanceof Player rider ? rider : super.getControllingPassenger();
    }

    /**
     * Steers the slime with the rider: it faces where they look, hops along on its own while moving, and does the rider's
     * charged jump when it lands. This runs on the rider's client, which is in charge of the slime's movement.
     */
    @Override
    protected void tickRidden(Player controller, Vec3 riddenInput) {
        super.tickRidden(controller, riddenInput);
        this.setRot(controller.getYRot(), 0.0F);
        this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();
        if (!this.isLocalInstanceAuthoritative()) {
            return;
        }
        if (this.hopCooldown > 0) {
            this.hopCooldown--;
        }
        if (this.onGround()) {
            if (this.playerJumpPendingScale > 0.0F) {
                this.executeRidersJump(this.playerJumpPendingScale, riddenInput);
            } else if (riddenInput.lengthSqr() > 0.0 && this.hopCooldown <= 0) {
                Vec3 movement = this.getDeltaMovement();
                this.setDeltaMovement(movement.x, HOP_POWER, movement.z);
                this.hopCooldown = HOP_INTERVAL;
            }
            this.playerJumpPendingScale = 0.0F;
        }
    }

    // Moves with the rider's WASD, going backwards slowly
    @Override
    protected Vec3 getRiddenInput(Player controller, Vec3 selfInput) {
        float forward = controller.zza <= 0.0F ? controller.zza * 0.25F : controller.zza;
        return new Vec3(controller.xxa * 0.5F, 0.0, forward);
    }

    @Override
    protected float getRiddenSpeed(Player controller) {
        return StatEffects.ridingSpeed(this.getStats().speed());
    }

    /**
     * Does a charged jump, going higher with the slime's Bounce and the rider's charge, and forward if they're moving
     *
     * @param amount how charged the jump is, 0.4 to 1
     * @param input  the rider's movement input
     */
    private void executeRidersJump(float amount, Vec3 input) {
        Vec3 movement = this.getDeltaMovement();
        this.setDeltaMovement(movement.x, this.getJumpPower(amount * StatEffects.RACING_JUMP_MULTIPLIER), movement.z);
        this.needsSync = true;
        CommonHooks.onLivingJump(this);
        if (input.z > 0.0) {
            float sin = Mth.sin(this.getYRot() * Mth.DEG_TO_RAD);
            float cos = Mth.cos(this.getYRot() * Mth.DEG_TO_RAD);
            this.setDeltaMovement(this.getDeltaMovement().add(-0.4F * sin * amount, 0.0, 0.4F * cos * amount));
        }
        this.hopCooldown = HOP_INTERVAL;
    }

    @Override
    public void onPlayerJump(int jumpAmount) {
        if (this.isRacing()) {
            this.playerJumpPendingScale = this.getPlayerJumpPendingScale(Math.max(0, jumpAmount));
        }
    }

    @Override
    public boolean canJump() {
        return this.isRacing();
    }

    @Override
    public void handleStartJump(int jumpScale) {
        this.playSound(SoundEvents.SLIME_JUMP, 0.6F, 1.0F);
    }

    @Override
    public void handleStopJump() {}

    // Racing Slimes jump high, so they (and their rider) don't take fall damage
    @Override
    public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource damageSource) {
        return !this.isRacing() && super.causeFallDamage(fallDistance, damageModifier, damageSource);
    }

    /**
     * Feeds the slime a Jelly, moving a point from one stat to another. Only the owner can feed it, and the Jelly isn't
     * used up if it would push a stat past 10 or below 0.
     *
     * @param player the player feeding it
     * @param stack  the Jelly
     * @param jelly  the Jelly's item
     * @return the result of the interaction
     */
    private InteractionResult feed(Player player, ItemStack stack, StatJellyItem jelly) {
        // Stats and the owner aren't synced, so the client can't check anything and leaves it to the server
        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!this.checkOwner(player)) {
            return InteractionResult.FAIL;
        }

        SlimeStat up = jelly.getUp();
        SlimeStat down = jelly.getDown();
        if (this.getStats().get(up) >= SlimeStats.MAX) {
            player.sendOverlayMessage(Component.translatable("entity.slimewrestling.wrestling_slime.stat_maxed", up.getDisplayName(), SlimeStats.MAX).withStyle(ChatFormatting.RED));
            return InteractionResult.FAIL;
        }
        if (this.getStats().get(down) <= SlimeStats.MIN) {
            player.sendOverlayMessage(Component.translatable("entity.slimewrestling.wrestling_slime.stat_empty", down.getDisplayName(), SlimeStats.MIN).withStyle(ChatFormatting.RED));
            return InteractionResult.FAIL;
        }

        this.setStats(this.getStats().shift(up, down));
        this.syncToItem();
        stack.consume(1, player);

        this.playSound(SoundEvents.SLIME_SQUISH, 1.0F, 1.4F);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ(), 6, this.getBbWidth() * 0.3, this.getBbHeight() * 0.3, this.getBbWidth() * 0.3, 0.0);
        }
        player.sendOverlayMessage(Component.translatable("entity.slimewrestling.wrestling_slime.fed",
                up.getDisplayName(), this.getStats().get(up), down.getDisplayName(), this.getStats().get(down)).withStyle(ChatFormatting.GREEN));
        return InteractionResult.SUCCESS_SERVER;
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
        output.putBoolean("Linked", this.linked);
        output.putInt("InLove", this.inLove);
        output.storeNullable("LoveCause", UUIDUtil.CODEC, this.loveCause);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setSlimeData(input.read("SlimeData", SlimeData.CODEC).orElse(SlimeData.DEFAULT));
        this.owner = input.read("Owner", UUIDUtil.CODEC).orElse(null);
        this.linked = input.getBooleanOr("Linked", true);
        this.inLove = input.getIntOr("InLove", 0);
        this.loveCause = input.read("LoveCause", UUIDUtil.CODEC).orElse(null);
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
        this.setSize(BASE_SIZE, true);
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

    /**
     * Loosely follows the owner: once the slime strays too far it hops back toward them until it's close again, then
     * goes back to wandering. It only turns the slime, the vanilla cube mob goals keep it hopping. It doesn't teleport,
     * so a slime left far behind stays there until it's recalled.
     */
    private static class FollowOwnerGoal extends Goal {
        // Starts following past this distance, and stops once it's back within the closer one
        private static final double START_DISTANCE = 10.0;
        private static final double STOP_DISTANCE = 4.0;

        private final WrestlingSlime slime;
        private @Nullable ServerPlayer owner;

        FollowOwnerGoal(WrestlingSlime slime) {
            this.slime = slime;
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.slime.getTarget() != null || !(this.slime.getMoveControl() instanceof CubeMobMoveControl)) {
                return false;
            }
            ServerPlayer owner = this.slime.getOnlineOwner();
            if (owner == null || owner.level() != this.slime.level() || owner.isSpectator() || this.slime.distanceToSqr(owner) < START_DISTANCE * START_DISTANCE) {
                return false;
            }
            this.owner = owner;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.owner != null && this.owner.isAlive() && this.owner.level() == this.slime.level() && this.slime.getTarget() == null
                    && this.slime.distanceToSqr(this.owner) > STOP_DISTANCE * STOP_DISTANCE;
        }

        @Override
        public void stop() {
            this.owner = null;
        }

        @Override
        public void tick() {
            if (this.owner != null && this.slime.getMoveControl() instanceof CubeMobMoveControl<?> moveControl) {
                float yRot = (float) (Mth.atan2(this.owner.getZ() - this.slime.getZ(), this.owner.getX() - this.slime.getX()) * Mth.RAD_TO_DEG) - 90.0F;
                moveControl.setDirection(yRot, false);
            }
        }
    }
}
