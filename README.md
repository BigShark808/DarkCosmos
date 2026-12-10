# Dark Cosmos

A slow-burn cosmic horror progression mod for Minecraft **1.20.1** (Forge 47.x).

Horror is opt-in. Every player starts **Dormant** and plays normal Minecraft. Only a player who takes a rubbing from a Glyph Stone, binds it into a Weathered Codex and chooses to **read on** is Awakened. From then on Sanity matters, and Insight unlocks step by step alongside vanilla milestones. Players can never harm each other.

## Building

```
./gradlew build
```

The jar lands in `build/libs/`. GitHub Actions builds it on every push (see the **Actions** tab, artifact `darkcosmos-jar`).

To play in a dev client: `./gradlew runClient`.

## What is in so far (Phase 0 and Phase 1 core)

- **PvP guard**: blocks every player-to-player route: melee, projectiles, TNT, fireworks, pets, fishing hooks, harmful potion effects. See `docs/pvp-test-checklist.md`.
- **Dormant / Awakened** per player, with the Awakening flow: Rubbing Kit on a Glyph Stone, craft the Weathered Codex (book + ink sac + rubbing), read the warning page, choose *Read on*.
- **Sanity** (0 to 100, per player, resets on death): drains in darkness below Y=0 and in other dimensions, recovers near lit campfires, near your tamed pets, from calming foods and from sleeping in a lit room.
- **Insight** (0 to 5, kept on death): decode a glyph rubbing to gain Insight 1, gated by vanilla milestones (iron tools, diamonds, Nether, End, dragon). Each step is an advancement.
- **Ward Charm**: carried anywhere, absorbs half of each drain and wears out.
- **Draught of Forgetting**: returns you to Dormant (stand-in for the Ritual of Forgetting).
- **Uneasy effects** (client only): whispers, false footsteps behind you, nearby torches guttering.
- **Sanity meter** on the HUD, hidden until Insight 1.
- **Glyph Stones** in Overworld worldgen.
- **Palette**: `tools/palette.py` and `tools/palette.png`; three test blocks (Drowned Bricks, Bruised Stone, Bone Plaster).
- **Configs**: `darkcosmos-server.toml` (drain and recovery rates, milestone gates) and `darkcosmos-client.toml` (effect toggles and frequency).

## Debug command

```
/darkcosmos get <player>
/darkcosmos sanity <player> <0-100>
/darkcosmos insight <player> <0-5>
/darkcosmos awaken <player>
/darkcosmos forget <player>
```

## Regenerating assets

```
python3 tools/gen_textures.py   # placeholder textures in the palette
python3 tools/gen_data.py       # models, recipes, loot, advancements, worldgen JSON
```
