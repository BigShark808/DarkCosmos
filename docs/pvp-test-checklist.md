# PvP guard test checklist (two-player LAN)

Run with two players, A and B, both in Survival. Every row must do **no damage and no effect** to B when A does it.

| # | Route | How to test | Expected |
|---|-------|-------------|----------|
| 1 | Melee | A hits B with fist, sword, axe (with Fire Aspect, Knockback) | No damage, no fire, no knockback |
| 2 | Arrows | A shoots B with a bow and crossbow, including Flame and Punch | Arrow passes through B |
| 3 | Tipped arrows | A shoots B with an arrow of Poison / Harming | No damage, no effect |
| 4 | Trident | A throws a trident at B (and Riptide into B) | No damage |
| 5 | Firework crossbow | A fires a firework rocket at B | No damage |
| 6 | Splash potion | A throws Poison, Harming, Weakness, Slowness at B | No damage; harmful effects removed next tick |
| 7 | Lingering potion | A throws a lingering Poison at B's feet | Effect removed each tick B stands in it |
| 8 | Helpful potion | A throws Regeneration at B | B **does** get Regeneration (helpful effects are allowed) |
| 9 | TNT | A lights TNT next to B | B takes no damage (A still can) |
| 10 | Wolves | A's tamed wolf; A hits B | Wolf does not target B |
| 11 | Fishing rod | A casts at B and reels in | B is not hooked or pulled |
| 12 | Snowball / egg | A throws at B | No knockback |
| 13 | Self harm | A shoots self with an arrow, A's own TNT | A **does** take damage |

Known gaps (stretch goal, not yet handled): lava or fire buckets placed by A, beds or respawn anchors set off in the wrong dimension, end crystals, pistons and anvils.
