package com.darkcosmos.test;

import com.darkcosmos.DarkCosmos;
import com.darkcosmos.mind.MindCapability;
import com.darkcosmos.mind.PlayerMind;
import com.darkcosmos.mind.SanityStage;
import com.darkcosmos.block.Rites;
import com.darkcosmos.entity.DCMonster;
import com.darkcosmos.entity.Tidebound;
import com.darkcosmos.registry.ModEntities;
import com.darkcosmos.registry.ModItems;
import net.minecraft.world.item.Items;
import java.util.List;
import net.minecraft.world.Difficulty;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Run with ./gradlew runGameTestServer. CI runs these on every push. */
@GameTestHolder(DarkCosmos.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DCGameTests {

    private static void check(GameTestHelper h, boolean ok, String msg) {
        if (!ok) h.fail(msg);
    }

    @GameTest(template = "empty")
    public static void pvpMeleeBlocked(GameTestHelper h) {
        Player a = h.makeMockPlayer();
        Player b = h.makeMockPlayer();
        float before = b.getHealth();
        b.hurt(h.getLevel().damageSources().playerAttack(a), 5f);
        check(h, b.getHealth() == before, "Player melee damaged another player");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void pvpArrowBlocked(GameTestHelper h) {
        Player a = h.makeMockPlayer();
        Player b = h.makeMockPlayer();
        Arrow arrow = new Arrow(h.getLevel(), a);
        float before = b.getHealth();
        b.hurt(h.getLevel().damageSources().arrow(arrow, a), 5f);
        check(h, b.getHealth() == before, "Another player's arrow did damage");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void pvpTntBlocked(GameTestHelper h) {
        Player a = h.makeMockPlayer();
        Player b = h.makeMockPlayer();
        PrimedTnt tnt = new PrimedTnt(h.getLevel(), 0, 0, 0, a);
        float before = b.getHealth();
        b.hurt(h.getLevel().damageSources().explosion(tnt, a), 5f);
        check(h, b.getHealth() == before, "Another player's TNT did damage");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void selfAndMobDamageStillWork(GameTestHelper h) {
        h.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        Player a = h.makeMockPlayer();
        Zombie zombie = new Zombie(EntityType.ZOMBIE, h.getLevel());
        float before = a.getHealth();
        a.hurt(h.getLevel().damageSources().mobAttack(zombie), 3f);
        check(h, a.getHealth() < before, "Mob damage to a player was wrongly blocked");
        float mid = a.getHealth();
        a.invulnerableTime = 0;
        Arrow own = new Arrow(h.getLevel(), a);
        a.hurt(h.getLevel().damageSources().arrow(own, a), 3f);
        check(h, a.getHealth() < mid, "A player's own arrow should still hurt them");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void mindStartsDormantAndResetsOnDeath(GameTestHelper h) {
        Player a = h.makeMockPlayer();
        PlayerMind mind = MindCapability.get(a).orElse(null);
        check(h, mind != null, "Player has no mind capability");
        check(h, !mind.isAwakened(), "New players must start Dormant");
        mind.addSanity(-50);
        check(h, mind.getSanity() == PlayerMind.MAX_SANITY, "Dormant players must not lose Sanity");
        mind.setAwakened(true);
        mind.setInsight(2);
        mind.addSanity(-50);
        check(h, mind.getStage() == SanityStage.UNEASY, "Sanity 50 should be Uneasy");
        PlayerMind respawned = new PlayerMind();
        respawned.copyOnDeath(mind);
        check(h, respawned.getSanity() == PlayerMind.MAX_SANITY, "Sanity must reset on death");
        check(h, respawned.getInsight() == 2 && respawned.isAwakened(), "Insight and Awakened must survive death");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void creaturesNeverHurtDormantPlayers(GameTestHelper h) {
        h.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        Player dormant = h.makeMockPlayer();
        Player awake = h.makeMockPlayer();
        MindCapability.get(awake).ifPresent(m -> m.setAwakened(true));
        Tidebound tide = new Tidebound(ModEntities.TIDEBOUND.get(), h.getLevel());
        float before = dormant.getHealth();
        dormant.hurt(h.getLevel().damageSources().mobAttack(tide), 4f);
        check(h, dormant.getHealth() == before, "A Dark Cosmos creature hurt a Dormant player");
        float awakeBefore = awake.getHealth();
        awake.hurt(h.getLevel().damageSources().mobAttack(tide), 4f);
        check(h, awake.getHealth() < awakeBefore, "Creatures should still hurt Awakened players");
        check(h, !DCMonster.canHunt(dormant), "Dormant players must never be hunted");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void ritesMatchOnlyInOrder(GameTestHelper h) {
        Rites.Rite forgetting = Rites.ALL.get(0);
        check(h, forgetting.matches(List.of(Items.HONEY_BOTTLE, Items.LILY_OF_THE_VALLEY, ModItems.GLYPH_RUBBING.get())), "Rite of Forgetting should match");
        check(h, !forgetting.matches(List.of(Items.LILY_OF_THE_VALLEY, Items.HONEY_BOTTLE, ModItems.GLYPH_RUBBING.get())), "Order must matter");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void chapelTemplateLoads(GameTestHelper h) {
        var template = h.getLevel().getStructureManager().get(DarkCosmos.id("drowned_chapel"));
        check(h, template.isPresent(), "drowned_chapel.nbt did not load");
        check(h, template.get().getSize().getX() == 11 && template.get().getSize().getZ() == 15, "drowned_chapel.nbt has the wrong size");
        h.succeed();
    }

    private DCGameTests() {}
}
