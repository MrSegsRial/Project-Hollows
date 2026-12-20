# Ascension artifacts

Isolated build for Forge 1.12.2, Java 8 and the existing GeckoLib dependency. Install the same artifact branch build on both ends in place of the attributes development JAR. This includes the attribute branch. Avoid loading saves containing these items on older builds.

## Use

Find rings in Combat or run `/give @p projecthollow:artifact_bloodthirst 1`. Carrying an unrolled ring initializes its stack on the server. After awakening, open the holographic System and select Inventory. Choose a ring on the hotbar and left-click an empty slot. The left and right columns each have three slots. Select an occupied slot to return that exact stack to the first empty main inventory space. Free space before removing a ring. The offhand no longer grants artifact effects. Existing offhand rings remain ordinary inventory items until equipped here.

The server accepts only a slot, a selected hotbar index (or -1 for removal) and the current System revision. It checks the live connection, player, container, cursor, stored slot and single-item source on the server thread. Successful transfers advance the revision. Each physical copy can contribute once, including repeated copies of the same design. Failed requests leave the inventory unchanged. There is no direct swap or drop on overflow.

The save path is ForgeData / PlayerPersisted / AscensionRingsV2 / slot0 through slot5. Equipped stacks survive death independently of keepInventory. Ephemeral modifier keys artifact:0:bonus and artifact:0:cost through slot 5 are reconstructed on refresh. Only the owner receives the presentation summary. Do not install alongside the older mod. Both peers need 0.0.8-rings.

On upgrade from ten slots, the first three slots of each hand stay equipped. The four retired slots return to empty inventory spaces automatically. Pending items remain saved in AscensionRings without granting modifiers until space opens. Back up the world before upgrading.

## Status

Select any primary or derived name to expand it. The permanent primary base includes invested points. Signed subtotals group flat values, additive percentages and factors separately before limits and diminishing returns. The final field uses the combat cache. Agility includes computed dash cooldown. Derived details include each weighted contribution. Select Effects to see active framework modifiers with expiry ticks or explicit BUFF / DEBUFF sources. Counts are modifier counts. Duration uses synchronized world time and the server removes expired modifiers. Untimed equipment stays outside the effect list. Vanilla potion effects are not independently imported.

For server loot use `Artifacts.create("artifact_bloodthirst", world.rand, false)`. Pass true to force a maximum positive roll without a penalty. Read the AscensionArtifact stack compound with Artifacts.read(stack). A missing compound means unrolled. Preserve complete ItemStack NBT on trade, drop and save. Only accept actual server inventory stacks for equipment, never client-submitted roll data.

## Balance

On first start the mod copies ascension/artifacts.json to config/ascension-artifacts.json. Stop the server before editing. Keep all 142 IDs, names and ranks fixed. The SSS list contains seven supplied names. Configure each entry independently.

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

The optional verification/artifacts/RingProbe.java is a development client check. Add verification/artifacts as a temporary main Java source directory for runClient only. At the main menu it checks all registry identities, stack NBT round trips, baked models and sprite lookup, then closes the client. Exclude the probe from distribution and run a clean build.
