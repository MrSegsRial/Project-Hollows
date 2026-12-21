# Ascension artifacts

[Install 0.0.9.1](INSTALL.md) on both sides. The 142 designs, rank assignments, 32×32 textures come from the original catalog. New rolls use Essence of Power ranges.

## Equipment

After awakening, press **E** in survival or select Inventory from the System. Place a ring in one of the three left or three right sockets beside the player inventory. Hover for rank, bonus and penalty. Flawless rings have no penalty. A ring in your offhand does not apply modifiers. Empty sockets are gray. Higher tiers change border color.

The server opens a separate Survival window with sockets 46–51. Window zero retains the 46 vanilla slots in both modes. Minecraft handles the carried stack and window transactions. The mod accepts one ring per socket. Equipment has no separate client-authored roll or transfer packet. Each occupied slot contributes its own two modifier keys. The server writes the complete stacks to PlayerPersisted / AscensionRingsV2 and refreshes modifiers on equipment changes. Equipped rings persist through death. Clear inventory space before returning items from older ten-slot saves.

Find rings in dungeons or use `/give @p projecthollow:artifact_bloodthirst 1`. The server initializes an unrolled item when carried. Status in the hologram still shows modifier sources and temporary effects.

On upgrade from ten slots, the first three slots of each hand stay equipped. The four retired slots return to empty inventory spaces automatically. Pending items remain saved in AscensionRings without granting modifiers until space opens. Back up the world before upgrading.

## Status

Select any primary or derived name to expand it. The permanent primary base includes invested points. Signed subtotals group flat values, additive percentages and factors separately before limits and diminishing returns. The final field uses the combat cache. Agility includes computed dash cooldown. Derived details include each weighted contribution. Select Effects to see active framework modifiers with expiry ticks or explicit BUFF / DEBUFF sources. Counts are modifier counts. Duration uses synchronized world time and the server removes expired modifiers. Untimed equipment stays outside the effect list. Vanilla potion effects are not independently imported.

For server loot use `Artifacts.create("artifact_bloodthirst", world.rand, false)`. Pass true to force a maximum positive roll without a penalty. Read the AscensionArtifact stack compound with Artifacts.read(stack). A missing compound means unrolled. Preserve complete ItemStack NBT on trade, drop and save. Only accept actual server inventory stacks for equipment, never client-submitted roll data.

## Balance

On first start the mod copies ascension/artifacts.json to config/ascension-artifacts-091.json. Stop the server before editing. Keep all 142 IDs, names and ranks fixed. The SSS list contains seven supplied names. Configure each entry independently.

* pool contains two to five different STR, END, VIT, AGI, PER or INT keys. Half the time the first key wins directly. Otherwise pick uniformly from the entire pool.
* positive and negative are inclusive integer magnitude pairs between 1 and 100000. Apply one flat bonus and deduct one roll from a random attribute outside the pool. Attribute framework limits still apply.
* flawless is a probability from 0 to 1, initially 0.05. Natural flawless rolls omit the cost and still randomize the bonus. Changes affect future rolls only.

## Art production

Run from the repository root with Python 3, Pillow and DejaVu Sans installed.

    python artifacts/catalog.py
    python artifacts/paint.py 0 142
    python artifacts/verify.py
    python artifacts/sheet.py

Keep designs.txt in catalog order. Rank headings delimit entries. Each name is followed by a vertical bar, material and primary attribute. The first 70 specify band family and engraving. The next 32 specify glyph, individual band path and decoration. The last 40 add freehand paths separated by slashes. Hex digit pairs are x,y on a 16 by 16 grid scaled to 32 pixels. paint.py contains the reliefs, shading, material palettes and index-specific settings. Export ranges are half-open. Only static PNGs, item JSON and the runtime catalog ship. Editing a name also changes the derived registry key and would require save migration.
