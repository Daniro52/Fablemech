package com.fablemech.item;

import com.fablemech.Fablemech;
import com.fablemech.block.GlimmerPodBlock;
import com.fablemech.block.GlowbloomBlock;
import com.fablemech.block.CopperVeinBlock;
import com.fablemech.block.FireflyLanternBlock;
import com.fablemech.block.FlywheelBlock;
import com.fablemech.block.GlimmerPodBlock;
import com.fablemech.block.HeartFlowerBlock;
import com.fablemech.block.LightvineBlock;
import com.fablemech.block.ResonatorBlock;
import com.fablemech.block.RootPipeBlock;
import com.fablemech.block.WindmillBlock;
import com.fablemech.block.WorkshopCoreBlock;
import com.fablemech.menu.FableMenus;
import com.fablemech.blockentity.GardenAutomatonBlockEntity;
import com.fablemech.blockentity.GlimmerPodBlockEntity;
import com.fablemech.blockentity.GlowbloomBlockEntity;
import com.fablemech.blockentity.HeartFlowerBlockEntity;
import com.fablemech.blockentity.RootPipeBlockEntity;
import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.HumEnergy;
import com.fablemech.energy.IHumStorage;
import com.fablemech.energy.IRadianceStorage;
import com.fablemech.energy.RadianceEnergy;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;

import java.util.ArrayList;
import java.util.List;

/**
 * Living Tool (M8) — a hybrid of a brass wrench and a fairytale staff.
 * <p>
 * Two modes, toggled with right-click in the air (Shift+right-click shows the status):
 * <ul>
 *   <li><b>Key mode</b> — right-click a Fablemech machine to read its Hum/Radiance or to toggle the
 *       Garden Automaton's replanting; Shift+right-click a machine to dismantle it back into an item.</li>
 *   <li><b>Staff mode</b> — right-click a Glowbloom or a Glimmer Pod to drain Radiance into the
 *       tool's internal buffer. Left-click attacks trigger a magic impulse around the struck enemy
 *       (spending Radiance): nearby enemies are hurt, knocked back and lit up with Glowing.</li>
 * </ul>
 * Upgrades live in the tool's custom data: the Light graft ({@link #GRAFT_LIGHT}) and the Haste
 * module ({@link #MODULE_HASTE}). They are installed by crafting the tool together with the graft.
 */
public class LivingToolItem extends DiggerItem {
    public static final String GRAFT_LIGHT = "light";
    public static final String MODULE_HASTE = "haste";

    private static final String TAG_STAFF_MODE = "StaffMode";
    private static final String TAG_RADIANCE = "Radiance";
    private static final String TAG_GRAFT_PREFIX = "Graft_";

    /** Base stats of the Living Tool (durability, mining speed, damage bonus, repair item). */
    public static final Tier TIER = new Tier() {
        @Override
        public int getUses() {
            return 512;
        }

        @Override
        public float getSpeed() {
            return 6.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 2.0F;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return Tiers.IRON.getIncorrectBlocksForDrops();
        }

        @Override
        public int getEnchantmentValue() {
            return 14;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(Items.AMETHYST_SHARD);
        }
    };

    public LivingToolItem(Properties properties) {
        super(TIER, BlockTags.MINEABLE_WITH_PICKAXE,
                properties.attributes(DiggerItem.createAttributes(TIER, 3.0F, -2.4F)));
    }

    // ---------------------------------------------------------------------
    // Tool state stored in the stack's custom data
    // ---------------------------------------------------------------------

    private static boolean getBool(ItemStack stack, String key) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().getBoolean(key);
    }

    private static void setBool(ItemStack stack, String key, boolean value) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (value) {
                tag.putBoolean(key, true);
            } else {
                tag.remove(key);
            }
        });
    }

    public static boolean isStaffMode(ItemStack stack) {
        return getBool(stack, TAG_STAFF_MODE);
    }

    public static void setStaffMode(ItemStack stack, boolean staff) {
        setBool(stack, TAG_STAFF_MODE, staff);
    }

    public static int getCharge(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return 0;
        }
        int capacity = FablemechConfig.LIVING_TOOL_RADIANCE_CAPACITY.get();
        return Math.max(0, Math.min(capacity, data.copyTag().getInt(TAG_RADIANCE)));
    }

    public static void setCharge(ItemStack stack, int amount) {
        int capacity = FablemechConfig.LIVING_TOOL_RADIANCE_CAPACITY.get();
        int clamped = Math.max(0, Math.min(capacity, amount));
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (clamped <= 0) {
                tag.remove(TAG_RADIANCE);
            } else {
                tag.putInt(TAG_RADIANCE, clamped);
            }
        });
    }

    public static boolean hasGraft(ItemStack stack, String graftId) {
        return getBool(stack, TAG_GRAFT_PREFIX + graftId);
    }

    /**
     * Installs a graft/module into the tool stack. Returns false if the item isn't a Living Tool
     * or already has this graft.
     */
    public static boolean installGraft(ItemStack stack, String graftId) {
        if (!(stack.getItem() instanceof LivingToolItem) || hasGraft(stack, graftId)) {
            return false;
        }
        setBool(stack, TAG_GRAFT_PREFIX + graftId, true);
        return true;
    }

    private static Component graftsText(ItemStack stack) {
        List<Component> parts = new ArrayList<>();
        if (hasGraft(stack, GRAFT_LIGHT)) {
            parts.add(Component.translatable("item.fablemech.graft_light"));
        }
        if (hasGraft(stack, MODULE_HASTE)) {
            parts.add(Component.translatable("item.fablemech.module_haste"));
        }
        if (parts.isEmpty()) {
            return Component.translatable("message.fablemech.living_tool.grafts.none");
        }
        MutableComponent out = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                out.append(", ");
            }
            out.append(parts.get(i));
        }
        return out;
    }

    // ---------------------------------------------------------------------
    // Right-click in the air: toggle mode / show status
    // ---------------------------------------------------------------------

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand == InteractionHand.OFF_HAND && player.getMainHandItem().getItem() == this) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                player.displayClientMessage(Component.translatable("message.fablemech.living_tool.status",
                        Component.translatable(isStaffMode(stack)
                                ? "message.fablemech.living_tool.mode.staff"
                                : "message.fablemech.living_tool.mode.key"),
                        getCharge(stack), FablemechConfig.LIVING_TOOL_RADIANCE_CAPACITY.get(),
                        graftsText(stack)), true);
            } else {
                boolean staff = !isStaffMode(stack);
                setStaffMode(stack, staff);
                player.displayClientMessage(Component.translatable(staff
                        ? "message.fablemech.living_tool.mode_staff"
                        : "message.fablemech.living_tool.mode_key"), true);
                player.playNotifySound(SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.7F, staff ? 1.3F : 1.0F);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    // ---------------------------------------------------------------------
    // Right-click on a block: key operations or staff charging
    // ---------------------------------------------------------------------

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if (context.getHand() != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();

        if (isStaffMode(stack)) {
            if (block instanceof HeartFlowerBlock) {
                if (level instanceof ServerLevel serverLevel) {
                    feedHeartFlower(stack, serverLevel, pos, state, player);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (block instanceof GlowbloomBlock || block instanceof GlimmerPodBlock) {
                if (level instanceof ServerLevel serverLevel) {
                    chargeFromBlock(stack, serverLevel, pos, player);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            return InteractionResult.PASS;
        }

        // Key mode: Root Pipe — plain click opens the pipe control panel; Shift+click toggles the clicked end.
        if (block instanceof RootPipeBlock) {
            if (level.isClientSide) {
                return InteractionResult.SUCCESS;
            }
            if (!(level.getBlockEntity(pos) instanceof RootPipeBlockEntity pipe)) {
                return InteractionResult.PASS;
            }
            if (player.isShiftKeyDown()) {
                Direction face = context.getClickedFace();
                BlockPos neighborPos = pos.relative(face);
                boolean neighborIsPipe = level.getBlockState(neighborPos).getBlock() instanceof RootPipeBlock;
                boolean neighborHasInventory = level.getCapability(Capabilities.ItemHandler.BLOCK, neighborPos, face.getOpposite()) != null;
                if (neighborIsPipe || !neighborHasInventory) {
                    player.displayClientMessage(Component.translatable("message.fablemech.root_pipe.no_inventory"), true);
                    return InteractionResult.CONSUME;
                }
                boolean nowExtract = pipe.toggleExtract(face);
                Component modeText = Component.translatable(nowExtract
                        ? "message.fablemech.root_pipe.end_extract" : "message.fablemech.root_pipe.end_insert");
                player.displayClientMessage(Component.translatable("message.fablemech.root_pipe.end_switched", modeText), true);
                level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.7F,
                        nowExtract ? 1.35F : 0.85F);
                return InteractionResult.CONSUME;
            }
            if (player instanceof ServerPlayer serverPlayer) {
                FableMenus.openRootPipe(serverPlayer, pos);
            }
            return InteractionResult.CONSUME;
        }
        // Key mode: Workshop Core has no energy storage but still has a themed info panel.
        if (block instanceof WorkshopCoreBlock) {
            if (level.isClientSide) {
                return InteractionResult.SUCCESS;
            }
            if (player instanceof ServerPlayer serverPlayer) {
                FableMenus.openInfo(serverPlayer, pos);
            }
            return InteractionResult.CONSUME;
        }

        // Key mode: only Fablemech machine blocks (block entities) are handled here.
        if (!(block instanceof EntityBlock) || !Fablemech.MOD_ID.equals(BuiltInRegistries.BLOCK.getKey(block).getNamespace())) {
            return InteractionResult.PASS;
        }
        // Keep client and server decisions in sync: machines without an automated interaction are
        // passed through to their own right-click handling (e.g. the Hand Crank).
        Direction face = context.getClickedFace();
        if (!(level.getBlockEntity(pos) instanceof GardenAutomatonBlockEntity)
                && HumEnergy.getStorage(level, pos, face) == null
                && RadianceEnergy.getStorage(level, pos, face) == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }

        if (player.isShiftKeyDown()) {
            // Dismantle the machine back into an item, dropping any stored contents.
            if (!player.isCreative()) {
                block.playerWillDestroy(level, pos, state, player);
            }
            level.destroyBlock(pos, !player.isCreative(), player);
            player.displayClientMessage(Component.translatable("message.fablemech.living_tool.dismantled",
                    block.getName()), true);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8F, 0.9F);
            return InteractionResult.CONSUME;
        }

        if (level.getBlockEntity(pos) instanceof GardenAutomatonBlockEntity automaton) {
            boolean enabled = automaton.toggleReplant();
            player.displayClientMessage(Component.translatable(enabled
                    ? "message.fablemech.garden_automaton.replant_on"
                    : "message.fablemech.garden_automaton.replant_off"), true);
            player.playNotifySound(SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.6F, enabled ? 1.3F : 0.9F);
            return InteractionResult.CONSUME;
        }

        // Conduits and energy machines open their themed info panel only with the Living Tool (Key).
        if (block instanceof CopperVeinBlock || block instanceof WindmillBlock || block instanceof FlywheelBlock
                || block instanceof ResonatorBlock || block instanceof GlimmerPodBlock
                || block instanceof FireflyLanternBlock || block instanceof HeartFlowerBlock
                || block instanceof LightvineBlock) {
            FableMenus.openInfo(serverPlayer, pos);
            return InteractionResult.CONSUME;
        }

        return showMachineStatus(serverLevel, pos, block, player, face);
    }

    private static InteractionResult showMachineStatus(ServerLevel level, BlockPos pos, Block block, Player player, Direction side) {
        IHumStorage hum = HumEnergy.getStorage(level, pos, side);
        IRadianceStorage radiance = RadianceEnergy.getStorage(level, pos, side);
        if (hum == null && radiance == null) {
            // No energy storage to inspect: let the block's own interaction handle the click.
            return InteractionResult.PASS;
        }
        Component energy;
        if (hum != null && radiance != null) {
            energy = Component.translatable("message.fablemech.living_tool.energy_both",
                    hum.getHumStored(), hum.getHumCapacity(),
                    radiance.getRadianceStored(), radiance.getRadianceCapacity());
        } else if (hum != null) {
            energy = Component.translatable("message.fablemech.living_tool.energy_hum",
                    hum.getHumStored(), hum.getHumCapacity());
        } else {
            energy = Component.translatable("message.fablemech.living_tool.energy_radiance",
                    radiance.getRadianceStored(), radiance.getRadianceCapacity());
        }
        player.displayClientMessage(Component.translatable("message.fablemech.living_tool.machine_status",
                block.getName(), energy), true);
        return InteractionResult.CONSUME;
    }

    private static void chargeFromBlock(ItemStack stack, ServerLevel level, BlockPos pos, Player player) {
        int capacity = FablemechConfig.LIVING_TOOL_RADIANCE_CAPACITY.get();
        int charge = getCharge(stack);
        if (charge >= capacity) {
            player.displayClientMessage(Component.translatable("message.fablemech.living_tool.full",
                    charge, capacity), true);
            return;
        }
        IRadianceStorage storage = null;
        if (level.getBlockEntity(pos) instanceof GlowbloomBlockEntity glowbloom) {
            storage = glowbloom.getRadianceStorage();
        } else if (level.getBlockEntity(pos) instanceof GlimmerPodBlockEntity glimmerPod) {
            storage = glimmerPod.getRadianceStorage();
        }
        if (storage == null) {
            return;
        }
        int want = Math.min(FablemechConfig.LIVING_TOOL_CHARGE_PER_USE.get(), capacity - charge);
        int extracted = storage.extractRadiance(want, false);
        if (extracted <= 0) {
            player.displayClientMessage(Component.translatable("message.fablemech.living_tool.source_empty"), true);
            return;
        }
        setCharge(stack, charge + extracted);
        player.displayClientMessage(Component.translatable("message.fablemech.living_tool.charged",
                charge + extracted, capacity, extracted), true);
        level.sendParticles(ParticleTypes.END_ROD,
                pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.02);
        player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.6F, 1.25F);
    }

    /**
     * Staff-mode right-click on a Heart Flower (M9): pours Radiance from the tool's charge into the
     * flower, lighting it as soon as its threshold is reached.
     */
    private static void feedHeartFlower(ItemStack stack, ServerLevel level, BlockPos pos, BlockState state, Player player) {
        if (state.getValue(HeartFlowerBlock.LIT)) {
            player.displayClientMessage(Component.translatable("message.fablemech.heart_flower.already_lit"), true);
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof HeartFlowerBlockEntity flower)) {
            return;
        }
        int cost = FablemechConfig.HEART_FLOWER_RADIANCE_COST.get();
        int stored = flower.getRadianceStorage().getRadianceStored();
        int need = cost - stored;
        if (need <= 0) {
            flower.tryLight(level, pos, level.getBlockState(pos));
            return;
        }
        int charge = getCharge(stack);
        if (charge <= 0) {
            player.displayClientMessage(Component.translatable("message.fablemech.heart_flower.need_charge",
                    cost, stored), true);
            return;
        }
        int moved = flower.getRadianceStorage().receiveRadiance(Math.min(charge, need), false);
        if (moved <= 0) {
            return;
        }
        setCharge(stack, charge - moved);
        flower.setChanged();
        level.sendParticles(ParticleTypes.END_ROD,
                pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 8, 0.25, 0.25, 0.25, 0.02);
        player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.5F, 1.2F);
        int after = flower.getRadianceStorage().getRadianceStored();
        if (after >= cost) {
            flower.tryLight(level, pos, level.getBlockState(pos));
        } else {
            player.displayClientMessage(Component.translatable("message.fablemech.heart_flower.fed", after, cost), true);
        }
    }

    // ---------------------------------------------------------------------
    // Staff mode combat: magic impulse
    // ---------------------------------------------------------------------

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (isStaffMode(stack) && attacker instanceof ServerPlayer player
                && target.level() instanceof ServerLevel serverLevel) {
            int cost = FablemechConfig.LIVING_TOOL_IMPULSE_COST.get();
            int charge = getCharge(stack);
            if (charge >= cost) {
                if (cost > 0) {
                    setCharge(stack, charge - cost);
                }
                applyImpulse(stack, serverLevel, player, target);
            } else {
                player.displayClientMessage(Component.translatable("message.fablemech.living_tool.no_charge",
                        charge, cost), true);
            }
        }
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }

    private static void applyImpulse(ItemStack stack, ServerLevel level, ServerPlayer player, LivingEntity target) {
        boolean light = hasGraft(stack, GRAFT_LIGHT);
        double radius = FablemechConfig.LIVING_TOOL_IMPULSE_RADIUS.get()
                + (light ? FablemechConfig.LIVING_TOOL_GRAFT_LIGHT_RADIUS_BONUS.get() : 0.0);
        float damage = (float) (FablemechConfig.LIVING_TOOL_IMPULSE_DAMAGE.get()
                + (light ? FablemechConfig.LIVING_TOOL_GRAFT_LIGHT_DAMAGE_BONUS.get() : 0.0));
        int glowingSeconds = light
                ? FablemechConfig.LIVING_TOOL_GRAFT_LIGHT_GLOWING_SECONDS.get()
                : FablemechConfig.LIVING_TOOL_IMPULSE_GLOWING_SECONDS.get();
        int glowingTicks = glowingSeconds * 20;

        if (glowingTicks > 0 && target.isAlive()) {
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, glowingTicks, 0), player);
        }

        if (radius > 0.0) {
            AABB box = target.getBoundingBox().inflate(radius);
            List<LivingEntity> victims = level.getEntitiesOfClass(LivingEntity.class, box,
                    e -> e != player && e != target && e.isAlive() && e.isAttackable());
            for (LivingEntity victim : victims) {
                if (victim.hurt(level.damageSources().magic(), damage)) {
                    victim.knockback(0.45,
                            target.getX() - victim.getX(), target.getZ() - victim.getZ());
                    if (glowingTicks > 0) {
                        victim.addEffect(new MobEffectInstance(MobEffects.GLOWING, glowingTicks, 0), player);
                    }
                }
            }
        }

        level.sendParticles(light ? ParticleTypes.END_ROD : ParticleTypes.HAPPY_VILLAGER,
                target.getX(), target.getY() + 0.7, target.getZ(),
                light ? 24 : 14, radius * 0.35, 0.35, radius * 0.35, 0.03);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7F, light ? 1.5F : 1.1F);
    }

    // ---------------------------------------------------------------------
    // Mining speed, tooltip
    // ---------------------------------------------------------------------

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        float speed = super.getDestroySpeed(stack, state);
        if (speed <= 1.01F) {
            // The wrench is decent on every block, not only on pickaxe-mineable ones.
            speed = 2.0F;
        }
        if (hasGraft(stack, MODULE_HASTE)) {
            speed *= FablemechConfig.LIVING_TOOL_HASTE_SPEED_MULTIPLIER.get().floatValue();
        }
        return speed;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.fablemech.living_tool.mode",
                        Component.translatable(isStaffMode(stack)
                                ? "message.fablemech.living_tool.mode.staff"
                                : "message.fablemech.living_tool.mode.key"))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.fablemech.living_tool.charge",
                getCharge(stack), FablemechConfig.LIVING_TOOL_RADIANCE_CAPACITY.get()).withStyle(ChatFormatting.AQUA));
        if (hasGraft(stack, GRAFT_LIGHT)) {
            tooltip.add(Component.translatable("tooltip.fablemech.graft.light").withStyle(ChatFormatting.GREEN));
        }
        if (hasGraft(stack, MODULE_HASTE)) {
            tooltip.add(Component.translatable("tooltip.fablemech.module.haste").withStyle(ChatFormatting.YELLOW));
        }
        tooltip.add(Component.translatable("tooltip.fablemech.living_tool.hint_toggle").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(isStaffMode(stack)
                        ? "tooltip.fablemech.living_tool.hint_staff"
                        : "tooltip.fablemech.living_tool.hint_key")
                .withStyle(ChatFormatting.GRAY));
    }
}
