# v0.4 positional audio handoff

The asset branch supplies Petra, Irradiant, [Inverto](../../inverto/README.md), [Cacophony](../../cacophony/README.md), [Miasma](../../miasma/README.md) and [Nilak audio](../../nilak/README.md). The gameplay branch owns event dispatch. To import only the five Irradiant sound banks, run from ethereal_assets on ethereal-asset-development using a fresh destination.

```sh
python3 shared/stage.py --audio-only /tmp/hollow-irradiant irradiant_humanoid irradiant_quadruped irradiant_hunter irradiant_heavy irradiant_avian
```

Omit the five IDs to stage all six normal rosters and [Annaza](../../black_death/annaza/). Select black_death_annaza for the boss alone. The audio-only export contains sounds.json and OGG files. Copy the staged sounds/ tree into src/main/resources/assets/projecthollow/ and merge the event definitions as described below. Keep each variant prefix when combining banks. Select the matching registration rows in the example, and update existing registration code if Petra is already in the target branch.

## Irradiant cues

[Audition the sampler](../previews/irradiant.mp3). The Humanoid begins at 0 s, Quadruped at 3 s, Hunter at 6 s, Avian at 9 s and Heavy at 12 s. The Heavy sequence includes a roar, charge and ground slam. Radiance begins at 20 s.

Each Irradiant species has its Petra counterpart's timing plus two events. Trigger spawn at animation tick 4. Trigger radiance once at tick 0. The rise to the halo crest at tick 21 is in the file. Use pitch 1.0 when precise alignment matters. Play irradiant_heavy.charge once on entry and irradiant_heavy.charge_step at ticks 0 and 7 of each 14-tick cycle. The charge roar can span multiple strides.

For rebuilds run python3 shared/audio/irradiant.py heavy from ethereal_assets. Substitute any of the five species names. Only cue metadata and nominal durations are inherited from the corresponding Petra events.json. Waveforms are synthesized independently. Run python3 shared/catalog.py followed by python3 shared/audio/reel.py irradiant and python3 shared/check_library.py. Each take records a sample peak and a four-times-oversampled peak estimate. Audition concurrent voices and distance attenuation in Forge before release.

## Shared registration and playback

Run the staging tool in the library guide. **Merge the generated sounds.json keys into your existing assets/projecthollow/sounds.json before copying resources.** Keep only one definition per key. The staged files sit under assets/projecthollow/sounds/ethereals/VARIANT_SPECIES/. Minecraft selects one take for each event. The pack uses 44.1 kHz mono Vorbis, short nonstreaming one-shots.

Copy SoundRegistration.java into src/main/java/projecthollow/audio/ during integration, keeping the rows for imported species. The static Forge 1.12.2 subscriber registers on both sides. Do not also register these IDs by hand. The example is isolated and has not run in Forge. Use SoundCategory.HOSTILE and the entity position when playing an event. For example, projecthollow:petra_heavy.charge is a single roar on entry, while projecthollow:petra_heavy.charge_step fires on each contact.

Each species manifest embeds sounds/events.json under audio. Cues use local ticks at 20 Hz. The on_detection and on_aggression triggers refer to future state entry. Select occasional idle loops with a cooldown. Ordinary contact times are suggested gait phases. Heavy sprint and charge use authored foot contacts. Start windups ahead of impact. Fire crossed timestamps once, accounting for partial ticks and wrap. Avoid doubling the same event on server and client.

Volume is a recommended linear gain and pitch is a randomized multiplier range. Start quietly, limit concurrent voices, and audition stacked footsteps, roars and impacts before shipping. Peak measurements are per decoded file, not a guarantee of mix or device loudness.

For editable Petra synthesis run python3 shared/audio/forge_voice.py heavy from ethereal_assets with NumPy, SciPy and FFmpeg with libvorbis installed. Substitute another Petra species as needed. Rebuild metadata with python3 shared/catalog.py. Deterministic seeds drive the noise, resonators and pitch envelopes. No external samples are used.
