# Dark Cosmos

A slow-burn cosmic horror progression mod for Minecraft **1.20.1** (Forge 47.x).

Horror is opt-in. Every player starts **Dormant** and plays normal Minecraft. Only a player who takes a rubbing from a Glyph Stone, binds it into a Weathered Codex and chooses to **read on** is Awakened. From then on Sanity matters, and Insight unlocks step by step alongside vanilla milestones. Players can never harm each other.

## Building

```
./gradlew build
```

The jar lands in `build/libs/`. GitHub Actions builds it on every push (see the **Actions** tab, artifact `darkcosmos-jar`).

To play in a dev client: `./gradlew runClient`.

## Download

The latest build of `main` is always on the [dev release](../../releases/tag/dev). It needs Forge 47.x for Minecraft 1.20.1 and nothing else.

## What is in so far

### Phase 2: vertical slice

- **Hollow Watcher**: deep caves, only near Uneasy or worse players. Moves only while no Awakened player looks at it; looking at it drains Sanity. If it reaches you it takes 12 Sanity and vanishes (real damage only when Unmoored).
- **Tidebound** (melee) and **Tidebound Caller** (bow): coasts at night once you have Insight 1 or feel Uneasy, and inside Drowned Chapels.
- **Glyphmite**: small swarms near Fraying players that crawl to torches, lanterns, candles and campfires and put them out (respects `mobGriefing`).
- **Drowned Chapel**: ruined chapel on the sea floor with a ritual altar, a candle circle, a Glyph Stone and two chests with Forbidden Pages. Chests stay locked for Dormant players.
- **Ritual Altar**: offer items in order, light four candles two blocks out on each side, sneak-use at night. Rite of Forgetting (honey bottle, lily of the valley, glyph rubbing) makes the Draught of Forgetting. Rite of the Drowned Eye (forbidden page, prismarine shard, spider eye, full moon) makes the Eye of Far Seeing, which points to the nearest chapel within 256 blocks. Failed rites cost Sanity and may call Glyphmites.
- **Fraying** (Sanity 39 to 15): phantoms at the edge of vision that vanish when looked at, item names that read wrong, darkness creeping in from the screen edges.
- **Unmoored** (below 15): hallucinated attacks that deal real damage, short random teleports, more creatures.
- **Dormant players see nothing**: Dark Cosmos creatures are never sent to a Dormant player's client, their sounds only reach Awakened players, and they can never target or damage a Dormant player.

### Phase 0 and Phase 1

- **PvP guard**: blocks every player-to-player route: melee, projectiles, TNT, fireworks, pets, fishing hooks, harmful potion effects. See `docs/pvp-test-checklist.md`.
- **Dormant / Awakened** per player, with the Awakening flow: Rubbing Kit on a Glyph Stone, craft the Weathered Codex (book + ink sac + rubbing), read the warning page, choose *Read on*.
- **Sanity** (0 to 100, per player, resets on death): drains in darkness below Y=0 and in other dimensions, recovers near lit campfires, near your tamed pets, from calming foods and from sleeping in a lit room.
- **Insight** (0 to 5, kept on death): decode a glyph rubbing to gain Insight 1, gated by vanilla milestones (iron tools, diamonds, Nether, End, dragon). Each step is an advancement.
- **Ward Charm**: carried anywhere, absorbs half of each drain and wears out.
- **Draught of Forgetting**: made by the Rite of Forgetting; drinking it returns you to Dormant.
- **Uneasy effects** (client only): whispers, false footsteps behind you, nearby torches guttering.
- **Sanity meter** on the HUD, hidden until Insight 1.
- **Glyph Stones** in Overworld worldgen.
- **Palette**: `tools/palette.py` and `tools/palette.png`; three test blocks (Drowned Bricks, Bruised Stone, Bone Plaster).
- **Configs**: `darkcosmos-server.toml` (drain and recovery rates, milestone gates) and `darkcosmos-client.toml` (effect toggles and frequency).

## Tests

`./gradlew runGameTestServer` runs the in-game tests (PvP guard, Dormant protection, Sanity rules, rites, chapel template). CI runs them on every push.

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
