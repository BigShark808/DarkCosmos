package com.darkcosmos.block;

import com.darkcosmos.config.DCConfig;
import com.darkcosmos.mind.MindCapability;
import com.darkcosmos.registry.ModBlockEntities;
import com.darkcosmos.registry.ModEntities;
import com.darkcosmos.spawn.DCSpawner;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds up to three offerings in the order they were placed. A rite needs four lit candles
 * two blocks out on each side, darkness (night), and for some rites a full moon.
 */
public class RitualAltarBlockEntity extends BlockEntity {
    public static final int MAX_OFFERINGS = 3;
    private final List<Item> offerings = new ArrayList<>();

    public RitualAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RITUAL_ALTAR.get(), pos, state);
    }

    public boolean offer(ItemStack stack) {
        if (offerings.size() >= MAX_OFFERINGS || stack.isEmpty()) return false;
        offerings.add(stack.getItem());
        setChanged();
        return true;
    }

    public Component describe() {
        if (offerings.isEmpty()) return Component.translatable("message.darkcosmos.altar_empty");
        MutableComponent c = Component.translatable("message.darkcosmos.altar_offerings");
        for (int i = 0; i < offerings.size(); i++) {
            c.append(i == 0 ? " " : ", ").append(offerings.get(i).getDescription());
        }
        return c;
    }

    public void dropOfferings() {
        if (level == null) return;
        for (Item item : offerings) {
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, new ItemStack(item));
        }
        offerings.clear();
    }

    private int litCandles(ServerLevel level) {
        int lit = 0;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockState s = level.getBlockState(worldPosition.relative(d, 2));
            if (s.is(BlockTags.CANDLES) && s.getValue(BlockStateProperties.LIT)) lit++;
        }
        return lit;
    }

    public void perform(ServerPlayer player) {
        if (!(level instanceof ServerLevel server)) return;
        if (offerings.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.darkcosmos.altar_empty"), true);
            return;
        }
        if (litCandles(server) < 4) {
            player.displayClientMessage(Component.translatable("message.darkcosmos.rite_no_circle").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (server.isDay()) {
            player.displayClientMessage(Component.translatable("message.darkcosmos.rite_needs_night").withStyle(ChatFormatting.GRAY), true);
            return;
        }

        Rites.Rite rite = Rites.ALL.stream().filter(r -> r.matches(offerings)).findFirst().orElse(null);
        boolean moonOk = rite != null && (!rite.fullMoon() || server.getMoonPhase() == 0);
        offerings.clear();
        setChanged();
        double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 1.1, z = worldPosition.getZ() + 0.5;

        if (rite != null && moonOk) {
            server.sendParticles(ParticleTypes.SOUL, x, y, z, 30, 0.6, 0.4, 0.6, 0.02);
            server.playSound(null, worldPosition, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0f, 0.5f);
            Containers.dropItemStack(server, x, y, z, rite.result().get());
            player.displayClientMessage(Component.translatable("message.darkcosmos.rite_success." + rite.id()).withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC), false);
        } else {
            server.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 20, 0.5, 0.3, 0.5, 0.01);
            server.playSound(null, worldPosition, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.BLOCKS, 0.6f, 0.5f);
            MindCapability.get(player).ifPresent(m -> m.addSanity(-DCConfig.SERVER.ritualFailureCost.get().floatValue()));
            player.displayClientMessage(Component.translatable(rite != null ? "message.darkcosmos.rite_wrong_moon" : "message.darkcosmos.rite_failed")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), false);
            if (server.random.nextFloat() < 0.3f) {
                int n = 2 + server.random.nextInt(2);
                for (int i = 0; i < n; i++) DCSpawner.spawn(server, ModEntities.GLYPHMITE.get(), worldPosition.above(), server.random);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag list = new ListTag();
        for (Item item : offerings) list.add(StringTag.valueOf(BuiltInRegistries.ITEM.getKey(item).toString()));
        tag.put("Offerings", list);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        offerings.clear();
        for (Tag t : tag.getList("Offerings", Tag.TAG_STRING)) {
            ResourceLocation id = ResourceLocation.tryParse(t.getAsString());
            if (id != null && BuiltInRegistries.ITEM.containsKey(id)) offerings.add(BuiltInRegistries.ITEM.get(id));
        }
    }
}
