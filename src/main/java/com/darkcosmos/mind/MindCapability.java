package com.darkcosmos.mind;

import com.darkcosmos.DarkCosmos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public final class MindCapability {
    public static final Capability<PlayerMind> MIND = CapabilityManager.get(new CapabilityToken<>() {});
    public static final ResourceLocation KEY = DarkCosmos.id("mind");

    public static Optional<PlayerMind> get(Player player) {
        return player.getCapability(MIND).resolve();
    }

    public static boolean isAwakened(Player player) {
        return get(player).map(PlayerMind::isAwakened).orElse(false);
    }

    public static class Provider implements ICapabilitySerializable<CompoundTag> {
        private final PlayerMind mind = new PlayerMind();
        private final LazyOptional<PlayerMind> optional = LazyOptional.of(() -> mind);

        @Override
        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return cap == MIND ? optional.cast() : LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT() { return mind.save(); }

        @Override
        public void deserializeNBT(CompoundTag tag) { mind.load(tag); }

        public void invalidate() { optional.invalidate(); }
    }

    private MindCapability() {}
}
