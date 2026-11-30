# DivineRPG 1.7.10 - bug fixes

This branch is the upstream `1.7.10` branch (DivineRPG 1.4.2.3) plus bug fixes found while running DivineRPG on a
modpack server. Every fix is its own commit; nothing else in the mod is changed (no balance, no new content).

The fixes were first made as load-time patches in the DivineRPG Extended add-on. A build of this branch carries the class
`net.divinerpg.libs.Fixes`; the add-on sees it and does not patch the same code again.

| Area | Problem | Fix |
|---|---|---|
| Infinite furnaces | Side logic copied from the vanilla furnace: no slots from the side, the result could not be taken from below, so hoppers and pipes did not work | Top and sides insert into the input, the bottom extracts the result |
| Sounds | Every mob and boss voice is in the `master` category: only the master volume reaches them | Mob and boss voices in `hostile`, friendly creatures (bunny, merchants, pets) in `neutral` |
| Bosses | `EntityDivineRPGBoss` lacks `IBossDisplayData`, so other mods treat bosses as plain mobs (Blood Magic sacrificial dagger kills them in one hit) | Bosses implement `IBossDisplayData` |
| Ayeraco | Saving a dragon whose pack siblings are not linked (after a chunk load, a lone one, summoned by a command) throws in the chunk save: crash or chunk loss; with Morph also on the kill | Missing siblings are saved as an empty ID |
| Armor set bonuses | The worn pieces were kept in shared fields of the single handler, overwritten by the client and server threads and by the attacker and victim handlers: bonuses fired on the wrong player or not at all | Pieces are read into local variables of each handler |
| Ayeraco summon | Every beam and the spawn were announced to the whole server | Only players within 64 blocks get the messages |
| Biome IDs | DivineRPG wrote its biomes into the configured slots without checking whether they were taken, overwriting other mods' biomes; the defaults 100-107 collide with Biomes O' Plenty | A taken ID is moved to the nearest free one, written back to the config and logged; defaults 170-177 (existing configs keep their values) |
| Twilight world trees | Trees were placed from the chunk corner without the +8 shift: crowns reached into neighbor chunks the player had loaded, and every such block made the client recompute sky light (stutter in Eden and Wildwood) | Trees use the +8 shift like the other decorations |
| Portals | Looking for the paired portal read every block of a 257 x 257 square over the whole height (about 17 million reads, generating 289 chunks) on every entry | The same search over chunk arrays, skipping empty sections and chunks that were never generated |
| Weapon lightning | Storm Sword and Serenade Striker lightning set blocks on fire (in anyone's base), burned dropped loot and hit the caster | `EntityWeaponLightning` puts out the fire it lit and does not strike its caster, items or experience |
| Ender Scepter | Teleported into protected regions | On hybrid servers (Cauldron, Thermos, Crucible) the Bukkit teleport event is fired, so region plugins can cancel it as for an ender pearl |
| Vethea generation | Decorations placed blocks with neighbor updates and read blocks of chunks that did not exist yet, creating and populating them in a chain: fast flight froze the server (steps up to 9 s) | Decorations go through `VetheaGen`: no neighbor updates, nothing is read or placed in chunks that do not exist yet. Structures are built whole as before |

## Building

```
./gradlew build
```

Needs JDK 8. `gradle/wrapper/gradle-wrapper.jar` is not in the upstream repository; take it from any Gradle 7 project.
