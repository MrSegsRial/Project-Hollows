# Ascension attributes • Codex 1 handoff

Feature baseline c67c8df on the independent feature/ascension-attributes branch. The original PlayerSystem, SystemProfile, MonsterXP, hologram, Dash and PacketDefense remain the owners of progression, interaction and movement. No parallel capability or boss edits. Test on a world copy. Use matching client and server builds. This feature advertises 0.0.8-attributes to keep incompatible snapshots away from the original 0.0.8 protocol. Coordinate the next release identifier before integration.

## Player and admin

After awakening, press K, choose Status, aim at stat names for details and use + or − to stage a batch. The blue values are committed totals. Confirm requests one atomic commit. Cancel, navigation and a new progression revision clear the draft. Derived cycles through the other values. As in the original System, left click can also swing a weapon.

Permission level 2 commands for online players

- /phsystem NAME inspect lists the profile and every resolved value.
- /phsystem NAME grant 25 gives unallocated points to an awakened player. One call accepts 1–1,000,000.
- /phsystem NAME reset refunds permanent allocations and preserves level, XP and other modifiers.

## Server configuration and storage

The first launch copies [the default registry](src/main/resources/ascension/attributes.json) to config/ascension-attributes.json. Edit on the server and restart. Preserve existing IDs. The first six entries must remain STR AGI VIT END INT PER. Each defaults to 10. Set system.points in config/projecthollow.cfg for future levels (0–100, fresh default 5). An existing explicit 3 stays 3 until changed. Level one starts with zero points. No retroactive awards. The old general.dashCooldown field is superseded. Dash seconds are max(dashFloor, dashBase / (1 + max(0, AGI − dashStart) × dashRate)). Defaults are 1, 8, 10 and 0.035 respectively. Round up once to ticks. An absolute server-world expiry survives rejoining. Distance, speed, protection and animation remain separate.

Append ordered JSON definitions up to 96 total. IDs use letters and underscores, descriptions up to 60 characters. weights maps earlier IDs to signed coefficients. For each dependency add weight × (resolved − configured base) to this stat's base. Primary allocations add one before modifiers. Then apply (base + flat sum) × max(0,1 + percent sum) × product of factors, sorted by stable key. Percent 0.1 means +10%, factor 1.1 means ×1.1. Product saturates at 1e9. For positive knee K, excess x over configured base maps to Kx/(K+x). Finally clamp min/max. Zero knee is linear. Defaults use fractions for probabilities and resistances, multipliers for damage and speeds and points/sec for regeneration. A VIT above baseline adds 2 HP and END adds 1 armor. Bounds are defined per stat. Allocation respects configured permanent headroom independent of gear.

PlayerPersisted.HollowSystem remains the save location. The five-entry legacy array migrates to STR AGI VIT 0 INT PER. Back up before first load. Old code cannot interpret the new ordering. An adjacent AscensionReserve stores current overflow and AscensionDashUntil stores the dash deadline. Forge copies the player-persisted subtag. Death clears current overflow while preserving its capacity. Owner snapshot 9 sends authoritative values. Packet 10 takes exactly 32 bytes (long revision then six ints). No IDs, costs, target player or resulting values are client-controlled. Netty rejects malformed sizes and negative deltas, throttles per connection owner and queues validation on the server. The main thread checks identity, life, awakening, revision, total and each bound before mutation.

## API

Use the logical server thread. These examples use hollow.Attributes and hollow.PlayerStats.

```java
Attributes a = PlayerStats.of(player);
a.put(new Attributes.Mod("engine:core/str", "STR", Attributes.Source.ENGINE,
    Attributes.Op.FLAT, 4, 0));
a.put(new Attributes.Mod("consumable:focus", "PER", Attributes.Source.CONSUMABLE,
    Attributes.Op.PERCENT, 0.20, player.world.getTotalWorldTime()+200));
a.remove("engine:core/str");
double seconds = skillSeconds * (1-a.get("cooldown_reduction"));
Attributes mob = PlayerStats.create();
PlayerStats.bindAttacker(monster, mob);
double stagger = Attributes.stagger(baseStagger, mob, a);
```

Use one key per source slot and stat. Source options include EQUIPMENT, SKILL, TITLE, BUFF and DEBUFF. Put replaces a key, remove detaches it, until=0 means no expiry within this entity's lifetime. Sources own their persistent equipment, skill and title state and should reapply on login or clone. Runtime-only effects end on replacement or logout. Timed player modifiers expire in world ticks. Dependents are invalidated recursively. Player equipment contributes its unclamped vanilla armor automatically. Never re-add the same armor through the API. The system:gear key is reserved. Standalone sheets must call expire themselves.

## Combat and compatibility

Normal attacks pass raw damage through Forge once. Flag magical sources with setMagicDamage(). Player weapons and bound attackers receive the registry multiplier and one server crit roll. The vanilla player crit event is denied to prevent double multiplication. Existing mob defenses stay in their original combat plans. Standalone calculations may call Attributes.damage(raw, magic, attacker, defender, roll) with null for a neutral side and roll in [0,1). Never feed that resolved amount back through the event hook. Stagger, mana, stamina, status and skill cooldown values are available to consumers. No new resource meters or changes to boss timing.

Player armor is rebuilt from native operations 0/1/2 excluding the framework's unsaved zeroing modifier. This modifier deliberately makes vanilla armor read zero to prevent double mitigation. Other mods querying getTotalArmorValue() will see zero. Use PlayerStats.of(player).get("armor") instead. Vanilla armor durability, shield, potion, enchantment and absorption handling remain host-owned. Check third-party special armor separately. Physical remaining damage uses armorK/(armorK + max(0, armor − penetration)), default K=50, times one minus resistance with a combined 5% minimum. Magic skips armor. Unblockable nonmagic and creative-bypass damage skip the normal formula.

Only player health receives a modifier. Above 1,024 the excess is an owner-synchronized reserve. Native getMaxHealth() stays capped. Standard Forge healing spills into reserve after filling native HP, and post-mitigation damage consumes reserve first. Direct setHealth calls bypass this mechanism. Natural regeneration uses the gamerule. Increasing capacity never directly fills it. The HUD rounds upward to whole HP, i.e. half a heart, with the previous layer under the current one. L is current layer. Colors cycle while the label remains numeric. ABS is absorption, PSN poison, WTH wither and HC hardcore. Two rows use one icon batch and cached labels. The dash countdown uses the existing defense feedback channel.

See [verification](verification/attributes/REPORT.md).
