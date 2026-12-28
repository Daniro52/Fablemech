package com.fablemech.entity;

import com.fablemech.Fablemech;
import com.fablemech.block.HeartFlowerBlock;
import com.fablemech.blockentity.WorkshopCoreBlockEntity;
import com.fablemech.config.FablemechConfig;
import com.fablemech.progress.FableProgressData;
import com.fablemech.registry.ModEntities;
import com.fablemech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Gray King (M9) — the first boss of Fablemech, fought at the Forgotten Workshop arena.
 * <p>
 * Mechanics: while his gray armor is whole, damage is cut drastically. Heart Flowers around the
 * arena can be lit by feeding them Hum/Radiance or cleansing them with Purifying Dust; when all
 * required flowers burn together the armor shatters for a short window, during which he takes full
 * damage. When the armor closes again (and periodically while it holds), the King silences lit
 * flowers. At half health he enters phase 2: he summons Wilted husks and silences flowers more
 * aggressively. On death he grants the Motif of the Crown, drops a Crown Seed and a reward chest.
 */
public class GrayKingEntity extends Monster {
    private static final int BOSS_XP = 50;

    @Nullable
    private BlockPos arenaCenter;
    private final List<BlockPos> flowerPositions = new ArrayList<>();
    private int phase = 1;
    private int armorBrokenTicks;
    private int silenceCooldown;
    private int hurtHintCooldown;
    private int flowerRefreshCooldown;

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("boss.fablemech.gray_king"),
            BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);

    public GrayKingEntity(EntityType<? extends GrayKingEntity> entityType, Level level) {
        super(entityType, level);
        this.setPersistenceRequired();
        this.xpReward = BOSS_XP;
        applyConfigAttributes();
    }

    private void applyConfigAttributes() {
        if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(FablemechConfig.GRAY_KING_MAX_HEALTH.get());
        }
        if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(FablemechConfig.GRAY_KING_ATTACK_DAMAGE.get());
        }
        if (this.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(FablemechConfig.GRAY_KING_MOVEMENT_SPEED.get());
        }
        this.setHealth(this.getMaxHealth());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    // ---------------------------------------------------------------------
    // Arena binding & heart flowers
    // ---------------------------------------------------------------------

    public void setArena(@Nullable BlockPos center) {
        this.arenaCenter = center == null ? null : center.immutable();
        refreshFlowers();
    }

    @Nullable
    public BlockPos getArenaCenter() {
        return arenaCenter;
    }

    private void refreshFlowers() {
        flowerPositions.clear();
        if (arenaCenter == null || !(level() instanceof ServerLevel serverLevel)) {
            return;
        }
        int radius = FablemechConfig.GRAY_KING_ARENA_RADIUS.get();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -3; dy <= 4; dy++) {
                    cursor.set(arenaCenter.getX() + dx, arenaCenter.getY() + dy, arenaCenter.getZ() + dz);
                    if (serverLevel.getBlockState(cursor).getBlock() instanceof HeartFlowerBlock) {
                        flowerPositions.add(cursor.immutable());
                    }
                }
            }
        }
    }

    private int requiredFlowers() {
        int found = flowerPositions.size();
        if (found == 0) {
            return 0;
        }
        return Math.max(1, Math.min(FablemechConfig.GRAY_KING_HEART_FLOWERS_REQUIRED.get(), found));
    }

    private int countLitFlowers() {
        int lit = 0;
        for (BlockPos pos : flowerPositions) {
            BlockState state = level().getBlockState(pos);
            if (state.getBlock() instanceof HeartFlowerBlock && state.getValue(HeartFlowerBlock.LIT)) {
                lit++;
            }
        }
        return lit;
    }

    private boolean isArmorActive() {
        return requiredFlowers() > 0 && armorBrokenTicks <= 0;
    }

    private int currentSilenceInterval() {
        int ticks = phase >= 2
                ? FablemechConfig.GRAY_KING_PHASE2_SILENCE_INTERVAL_TICKS.get()
                : FablemechConfig.GRAY_KING_SILENCE_INTERVAL_TICKS.get();
        return Math.max(10, ticks);
    }

    private int currentSilenceCount() {
        return phase >= 2
                ? FablemechConfig.GRAY_KING_PHASE2_SILENCE_COUNT.get()
                : FablemechConfig.GRAY_KING_SILENCE_COUNT.get();
    }

    private void silenceLitFlowers(ServerLevel level, int count) {
        if (count <= 0) {
            return;
        }
        List<BlockPos> lit = new ArrayList<>();
        for (BlockPos pos : flowerPositions) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof HeartFlowerBlock && state.getValue(HeartFlowerBlock.LIT)) {
                lit.add(pos);
            }
        }
        if (lit.isEmpty()) {
            return;
        }
        Collections.shuffle(lit, new Random(this.random.nextLong()));
        int toSilence = Math.min(count, lit.size());
        for (int i = 0; i < toSilence; i++) {
            HeartFlowerBlock.silence(level, lit.get(i));
        }
    }

    // ---------------------------------------------------------------------
    // Fight flow
    // ---------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (this.random.nextInt(6) == 0) {
                level().addParticle(ParticleTypes.ASH,
                        this.getRandomX(0.7), this.getRandomY() + 0.4, this.getRandomZ(0.7), 0.0, 0.02, 0.0);
            }
            return;
        }
        if (!(level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (this.hurtHintCooldown > 0) {
            this.hurtHintCooldown--;
        }
        if (--this.flowerRefreshCooldown <= 0) {
            this.flowerRefreshCooldown = 20;
            refreshFlowers();
        }
        this.bossEvent.setProgress(Mth.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F));

        if (this.phase == 1 && this.getHealth() > 0.0F
                && this.getHealth() <= this.getMaxHealth() * FablemechConfig.GRAY_KING_PHASE2_THRESHOLD.get().floatValue()) {
            enterPhase2(serverLevel);
        }

        int required = requiredFlowers();
        if (required <= 0) {
            return;
        }
        if (this.armorBrokenTicks > 0) {
            this.armorBrokenTicks--;
            if (this.armorBrokenTicks == 0) {
                onArmorRestored(serverLevel);
            }
        } else if (countLitFlowers() >= required) {
            breakArmor(serverLevel);
        } else {
            if (this.silenceCooldown > 0) {
                this.silenceCooldown--;
            }
            if (this.silenceCooldown <= 0) {
                this.silenceCooldown = currentSilenceInterval();
                silenceLitFlowers(serverLevel, currentSilenceCount());
            }
        }
    }

    private void breakArmor(ServerLevel level) {
        this.armorBrokenTicks = Math.max(1, FablemechConfig.GRAY_KING_ARMOR_BREAK_TICKS.get());
        this.bossEvent.setName(Component.translatable("boss.fablemech.gray_king.broken"));
        this.bossEvent.setColor(BossEvent.BossBarColor.YELLOW);
        announce(level, Component.translatable("message.fablemech.gray_king.armor_broken"));
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ANVIL_BREAK, SoundSource.HOSTILE, 1.0F, 0.7F);
        level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.3, this.getZ(), 30, 0.8, 1.0, 0.8, 0.04);
        level.sendParticles(ParticleTypes.ASH, this.getX(), this.getY() + 1.3, this.getZ(), 24, 0.8, 1.0, 0.8, 0.04);
    }

    private void onArmorRestored(ServerLevel level) {
        this.bossEvent.setName(Component.translatable(this.phase >= 2
                ? "boss.fablemech.gray_king.rage" : "boss.fablemech.gray_king"));
        this.bossEvent.setColor(this.phase >= 2 ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.WHITE);
        this.silenceCooldown = currentSilenceInterval();
        silenceLitFlowers(level, currentSilenceCount());
        announce(level, Component.translatable("message.fablemech.gray_king.armor_restored"));
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.0F, 0.6F);
    }

    private void enterPhase2(ServerLevel level) {
        this.phase = 2;
        this.silenceCooldown = currentSilenceInterval();
        if (this.armorBrokenTicks <= 0) {
            this.bossEvent.setName(Component.translatable("boss.fablemech.gray_king.rage"));
            this.bossEvent.setColor(BossEvent.BossBarColor.RED);
        }
        announce(level, Component.translatable("message.fablemech.gray_king.phase2"));
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.2F, 0.8F);

        int count = FablemechConfig.GRAY_KING_PHASE2_WILTED_COUNT.get();
        BlockPos center = this.arenaCenter != null ? this.arenaCenter : this.blockPosition();
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 / Math.max(1, count)) * i + this.random.nextDouble() * 0.6;
            int x = center.getX() + (int) Math.round(Math.cos(angle) * 4.0);
            int z = center.getZ() + (int) Math.round(Math.sin(angle) * 4.0);
            BlockPos spawnPos = new BlockPos(x, center.getY() + 1, z);
            if (!level.isEmptyBlock(spawnPos)) {
                spawnPos = spawnPos.above();
            }
            WiltedEntity wilted = new WiltedEntity(ModEntities.WILTED.get(), level);
            wilted.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5,
                    this.random.nextFloat() * 360.0F, 0.0F);
            if (this.getTarget() != null) {
                wilted.setTarget(this.getTarget());
            }
            level.addFreshEntity(wilted);
            level.sendParticles(ParticleTypes.ASH,
                    spawnPos.getX() + 0.5, spawnPos.getY() + 0.9, spawnPos.getZ() + 0.5, 18, 0.3, 0.5, 0.3, 0.02);
        }
    }

    // ---------------------------------------------------------------------
    // Damage & defeat
    // ---------------------------------------------------------------------

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean armored = isArmorActive() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (armored) {
            amount *= FablemechConfig.GRAY_KING_ARMOR_DAMAGE_MULTIPLIER.get().floatValue();
            if (this.hurtHintCooldown <= 0) {
                this.hurtHintCooldown = 40;
                if (source.getEntity() instanceof ServerPlayer serverPlayer) {
                    serverPlayer.displayClientMessage(Component.translatable("message.fablemech.gray_king.armored_hint"), true);
                }
                if (level() instanceof ServerLevel serverLevel) {
                    serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                            SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 0.9F, 0.6F);
                }
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide && level() instanceof ServerLevel serverLevel) {
            handleDefeat(serverLevel, source);
        }
        super.die(source);
    }

    private void handleDefeat(ServerLevel level, DamageSource source) {
        ServerPlayer killer = null;
        if (source.getEntity() instanceof ServerPlayer serverPlayer) {
            killer = serverPlayer;
        } else if (this.getKillCredit() instanceof ServerPlayer serverPlayer) {
            killer = serverPlayer;
        }
        if (killer != null) {
            FableProgressData.grantMotif(killer, "crown");
            FableProgressData.grantFlag(killer, "gray_king");
        }

        BlockPos dropPos = this.blockPosition();
        Block.popResource(level, dropPos, new ItemStack(ModItems.CROWN_SEED.get()));

        // Reward chest at the arena core (or at the King's feet when summoned outside an arena).
        BlockPos chestPos = this.arenaCenter != null ? this.arenaCenter.above() : dropPos;
        boolean placedChest = false;
        if (level.getBlockState(chestPos).canBeReplaced()) {
            level.setBlockAndUpdate(chestPos, Blocks.CHEST.defaultBlockState());
            RandomizableContainer.setBlockEntityLootTable(level, this.random, chestPos,
                    ResourceKey.create(Registries.LOOT_TABLE,
                            ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "chests/gray_king")));
            placedChest = level.getBlockState(chestPos).is(Blocks.CHEST);
        }
        if (!placedChest) {
            Block.popResource(level, dropPos, new ItemStack(ModItems.RADIANCE_CRYSTAL.get(), 2));
            Block.popResource(level, dropPos, new ItemStack(ModItems.PURIFYING_DUST.get(), 2));
        }

        BlockPos center = this.arenaCenter != null ? this.arenaCenter : dropPos;
        BlockEntity core = this.arenaCenter != null ? level.getBlockEntity(this.arenaCenter) : null;
        if (core instanceof WorkshopCoreBlockEntity workshopCore) {
            workshopCore.onBossDefeated(level);
        }

        int radius = FablemechConfig.GRAY_KING_ARENA_RADIUS.get();
        for (WiltedEntity wilted : level.getEntitiesOfClass(WiltedEntity.class,
                new AABB(center).inflate(radius, 8.0, radius))) {
            level.sendParticles(ParticleTypes.ASH, wilted.getX(), wilted.getY() + 0.8, wilted.getZ(),
                    8, 0.3, 0.4, 0.3, 0.02);
            wilted.discard();
        }

        announce(level, Component.translatable("message.fablemech.gray_king.defeated"));
        level.playSound(null, dropPos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private void announce(ServerLevel level, Component message) {
        double radiusSq = 64.0 * 64.0;
        for (ServerPlayer player : level.getPlayers(p -> p.distanceToSqr(this) < radiusSq)) {
            player.displayClientMessage(message, false);
        }
    }

    // ---------------------------------------------------------------------
    // Boss bar, sounds, saving
    // ---------------------------------------------------------------------

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossEvent.removeAllPlayers();
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.arenaCenter != null) {
            tag.putInt("ArenaX", this.arenaCenter.getX());
            tag.putInt("ArenaY", this.arenaCenter.getY());
            tag.putInt("ArenaZ", this.arenaCenter.getZ());
        }
        tag.putInt("Phase", this.phase);
        tag.putInt("ArmorBrokenTicks", this.armorBrokenTicks);
        tag.putInt("SilenceCooldown", this.silenceCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ArenaX")) {
            setArena(new BlockPos(tag.getInt("ArenaX"), tag.getInt("ArenaY"), tag.getInt("ArenaZ")));
        }
        this.phase = Math.max(1, tag.getInt("Phase"));
        this.armorBrokenTicks = tag.getInt("ArmorBrokenTicks");
        this.silenceCooldown = tag.getInt("SilenceCooldown");
        if (this.phase >= 2) {
            this.bossEvent.setName(Component.translatable("boss.fablemech.gray_king.rage"));
            this.bossEvent.setColor(BossEvent.BossBarColor.RED);
        }
    }
}
