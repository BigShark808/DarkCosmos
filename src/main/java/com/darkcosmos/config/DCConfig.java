package com.darkcosmos.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public final class DCConfig {
    public static final ForgeConfigSpec SERVER_SPEC;
    public static final Server SERVER;
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        ForgeConfigSpec.Builder sb = new ForgeConfigSpec.Builder();
        SERVER = new Server(sb);
        SERVER_SPEC = sb.build();
        ForgeConfigSpec.Builder cb = new ForgeConfigSpec.Builder();
        CLIENT = new Client(cb);
        CLIENT_SPEC = cb.build();
    }

    public static final class Server {
        public final ForgeConfigSpec.DoubleValue darknessDrain;
        public final ForgeConfigSpec.IntValue darknessLightLevel;
        public final ForgeConfigSpec.DoubleValue otherDimensionDrain;
        public final ForgeConfigSpec.DoubleValue decodeCost;
        public final ForgeConfigSpec.DoubleValue campfireRecovery;
        public final ForgeConfigSpec.DoubleValue petRecovery;
        public final ForgeConfigSpec.DoubleValue sleepRecovery;
        public final ForgeConfigSpec.DoubleValue calmingFoodRecovery;
        public final ForgeConfigSpec.DoubleValue wardCharmReduction;
        public final ForgeConfigSpec.BooleanValue milestoneGates;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> milestoneAdvancements;
        public final ForgeConfigSpec.IntValue maxInsightFromRubbings;

        Server(ForgeConfigSpec.Builder b) {
            b.comment("Sanity drain, all values are points per second (Sanity runs 0 to 100).").push("drain");
            darknessDrain = b.comment("Drain while below Y=0 in darkness.")
                    .defineInRange("darknessDrain", 0.025, 0.0, 10.0);
            darknessLightLevel = b.comment("Light level below which a spot counts as darkness.")
                    .defineInRange("darknessLightLevel", 4, 0, 15);
            otherDimensionDrain = b.comment("Drain while in any dimension other than the Overworld.")
                    .defineInRange("otherDimensionDrain", 0.01, 0.0, 10.0);
            decodeCost = b.comment("One-off Sanity cost for decoding a glyph rubbing.")
                    .defineInRange("decodeCost", 4.0, 0.0, 100.0);
            wardCharmReduction = b.comment("Fraction of drain a Ward Charm absorbs (0.5 = half).")
                    .defineInRange("wardCharmReduction", 0.5, 0.0, 1.0);
            b.pop();

            b.comment("Sanity recovery.").push("recovery");
            campfireRecovery = b.comment("Per second while within 4 blocks of a lit campfire.")
                    .defineInRange("campfireRecovery", 0.1, 0.0, 10.0);
            petRecovery = b.comment("Per second while one of your tamed pets is within 8 blocks.")
                    .defineInRange("petRecovery", 0.03, 0.0, 10.0);
            sleepRecovery = b.comment("Restored when waking up from a full night's sleep in a lit room.")
                    .defineInRange("sleepRecovery", 25.0, 0.0, 100.0);
            calmingFoodRecovery = b.comment("Restored by eating anything tagged #darkcosmos:calming_foods.")
                    .defineInRange("calmingFoodRecovery", 5.0, 0.0, 100.0);
            b.pop();

            b.comment("Insight progression.").push("insight");
            milestoneGates = b.comment("If true, each Insight step also needs a vanilla milestone advancement. The opt-in Awakening always stays on.")
                    .define("milestoneGates", true);
            milestoneAdvancements = b.comment("Advancement needed for Insight steps 1 to 5, in order.")
                    .defineList("milestoneAdvancements", List.of(
                            "minecraft:story/iron_tools",
                            "minecraft:story/mine_diamond",
                            "minecraft:story/enter_the_nether",
                            "minecraft:story/enter_the_end",
                            "minecraft:end/kill_dragon"), o -> o instanceof String);
            maxInsightFromRubbings = b.comment("Highest Insight step glyph rubbings alone can grant. Later steps come from later content.")
                    .defineInRange("maxInsightFromRubbings", 1, 0, 5);
            b.pop();
        }
    }

    public static final class Client {
        public final ForgeConfigSpec.BooleanValue whispers;
        public final ForgeConfigSpec.BooleanValue falseFootsteps;
        public final ForgeConfigSpec.BooleanValue torchFlicker;
        public final ForgeConfigSpec.DoubleValue effectFrequency;
        public final ForgeConfigSpec.BooleanValue showHud;

        Client(ForgeConfigSpec.Builder b) {
            b.comment("Uneasy effects. All are client-side only.").push("effects");
            whispers = b.define("whispers", true);
            falseFootsteps = b.define("falseFootsteps", true);
            torchFlicker = b.define("torchFlicker", true);
            effectFrequency = b.comment("Multiplier on how often effects fire. 0 turns them all off.")
                    .defineInRange("effectFrequency", 1.0, 0.0, 5.0);
            b.pop();
            b.push("hud");
            showHud = b.comment("Show the Sanity meter once you reach Insight 1.").define("showSanityMeter", true);
            b.pop();
        }
    }

    private DCConfig() {}
}
