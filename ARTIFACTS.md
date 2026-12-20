# Ascension artifacts

Isolated build for Forge 1.12.2, Java 8 and the existing GeckoLib dependency. Install the same artifact branch build on both ends in place of the attributes development JAR. This includes the attribute branch. Avoid loading saves containing these items on older builds.

## Use

Find rings in Combat or run `/give @p projecthollow:artifact_bloodthirst 1`. Carrying an unrolled ring initializes its stack on the server. Equip one in the offhand to apply it. This provisional slot competes with shields. Gear changes and a ten-tick safety check refresh the two equipment modifiers. No additional inventory, drops or active powers are included.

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
