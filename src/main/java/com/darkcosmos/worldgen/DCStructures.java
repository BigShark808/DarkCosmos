package com.darkcosmos.worldgen;

import com.darkcosmos.DarkCosmos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

public final class DCStructures {
    public static final ResourceKey<Structure> DROWNED_CHAPEL = ResourceKey.create(Registries.STRUCTURE, DarkCosmos.id("drowned_chapel"));
    public static final TagKey<Structure> EYE_REVEALS = TagKey.create(Registries.STRUCTURE, DarkCosmos.id("eye_reveals"));

    public static boolean inChapel(ServerLevel level, BlockPos pos) {
        return level.structureManager().getStructureWithPieceAt(pos, DROWNED_CHAPEL).isValid();
    }

    private DCStructures() {}
}
