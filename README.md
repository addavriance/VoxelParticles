<div align="center">

<br>

<img width="1014" height="126" alt="logo" src="https://github.com/user-attachments/assets/d686474c-bd38-47e6-8a1a-e74c85b05c7b" />

<br>
<br>
<br>

<a href="https://modrinth.com/mod/voxelparticles"><img src="https://raw.githubusercontent.com/addavriance/VoxelParticles/master/docs/media/badges/modrinth.svg" alt="Modrinth"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/voxelparticles"><img src="https://raw.githubusercontent.com/addavriance/VoxelParticles/master/docs/media/badges/curseforge.svg" alt="CurseForge"></a>
<a href="https://github.com/addavriance/VoxelParticles"><img src="https://raw.githubusercontent.com/addavriance/VoxelParticles/master/docs/media/badges/github.svg" alt="GitHub"></a>
<a href="#supported-versions"><img src="https://raw.githubusercontent.com/addavriance/VoxelParticles/master/docs/media/badges/minecraft.svg" alt="Minecraft 1.20.1 to 26.2"></a>

</div>

Vanilla particles are flat cards that always face the camera. Voxel Particles turns each one into a small
3D model built from the sprite's own pixels.

Every sprite particle, vanilla or modded, is picked up automatically (even resourcepacks).

## Showcase

### Break block particles
![break_block](https://i.imgur.com/Fh7o7cH.gif)

### Campfire smoke with real depth
![campfire](https://i.imgur.com/4eRhNME.gif)

### Crumbs of the food you eat
![eating](https://i.imgur.com/vQya5t5.gif)

### Potions effects particles
![potions](https://i.imgur.com/wBryMO1.gif)

### Modded particles (as example Fire Staff from [Wizards](https://modrinth.com/mod/wizards))
![modded](https://i.imgur.com/2684UwB.gif)

### On and off comparison
![comparison](https://i.imgur.com/UYwNbWS.gif)

### In-game settings
<img width="869" height="471" alt="image" src="https://github.com/user-attachments/assets/763a5506-508f-4fae-8eb9-16f289ce7a86" />
<img width="873" height="473" alt="image" src="https://github.com/user-attachments/assets/2caeb1f4-41a8-4ecb-bffb-1ef8896581b3" />


## Features

- **Any particle, any mod.** Vanilla and modded sprite particles become 3D with no extra support.
- **Real crumbs.** Block and item particles keep their own piece of the texture and its shape.
- **Four motions.** None, gentle sway (default), spin and tumble.
- **Physical debris.** Falling crumbs tumble in the air and land flat on the ground.
- **Any resource pack.** Custom textures turn 3D just like the vanilla ones.
- **Knows when to back off.** Distant and tiny particles stay flat, meshes are cached, and a watchdog
  pauses the effect for a few seconds if it ever gets too expensive.

## Compatibility

| Mod or content | Status |
|---|---|
| [Sodium](https://modrinth.com/mod/sodium) | Works |
| [Iris](https://modrinth.com/mod/iris) and shader packs | Works |
| Custom resource packs | Works |
| Particles from other mods | Works |

> **One exception:** particles that draw their own geometry instead of a sprite stay as they are.
> For example, the slash effects of [Better Combat](https://modrinth.com/mod/better-combat) remain flat.

<details>
<summary><b>Configuration</b></summary>

Open **Voxel Particles** through **Mod Menu** on Fabric or the loader’s **Mods** screen on Forge/NeoForge.
You can also edit `config/voxelparticles.json` while the game is closed.

| Option | Default | What it does |
|---|---|---|
| `enabled` | `true` | Turns the whole effect on and off |
| `maxResolution` | `16` | Detail: the largest model size per side, `4` to `64` |
| `lodDistance` | `64` | Particles farther than this many blocks are drawn flat, `0` for no limit |
| `excludedSprites` | see below | Sprite ids that always stay flat, `*` works as a wildcard |

Block, item and other particles each have their own section: `blocks`, `items` and `particles`. They take the same options:

| Option | Default | What it does |
|---|---|---|
| `enabled` | `true` | Makes this kind of particle 3D |
| `motion` | `SWAY` | `BILLBOARD` (faces the camera like vanilla), `SWAY`, `SPIN` or `TUMBLE` |
| `depth` | `1.0` (`3.0` for blocks) | Thickness, `0.1` to `4`. At `1.0` every pixel is a cube |
| `shading` | `1.0` | How much darker the sides are than the front, `0` to `1` |
| `motionSpeed` | `1.0` | Speed of sway, spin and tumble, `0` to `5` |
| `tumbleDebris` | `true` | Crumbs tumble in the air and land flat (`blocks` and `items` only) |

```json
{
  "blocks": { "depth": 3.0, "motion": "TUMBLE" },
  "items": { "depth": 1.0, "motion": "TUMBLE" },
  "particles": { "depth": 0.3, "motion": "SWAY" }
}
```

</details>
<details>
<summary><b>Keeping a particle flat</b></summary>

<br>

Big effects like sweeps and explosions look better flat, so a few sprites are excluded out of the box:

```json
"excludedSprites": [
  "minecraft:sweep_*",
  "minecraft:sonic_boom_*",
  "minecraft:flash",
  "minecraft:explosion_*",
  "minecraft:shriek",
  "minecraft:vibration",
  "minecraft:missingno"
]
```

Open **Voxel Particles → Excluded Sprites List** to browse the loaded particle sprites with
texture previews. Search by sprite ID, use **Exclude** or **Remove**, then click **Done**
to save and apply. You can also add an ID or a wildcard such as `somemod:glow_*`.

Rules match sprite IDs, not particle command names; wildcard rules are listed separately.

Vanilla technical marker icons (Barrier, Light and Structure Void) stay flat independently
of this list. The sprite browser lists the particle atlas, not these item textures.

</details>

## Development

<details>
<summary><b>Build from source</b></summary>

<br>

Gradle has to run on Java 25 (the Loom version used requires it). The mod itself targets Java 21 or 25
depending on the Minecraft version.

```sh
./gradlew dist                            # every target, jars go to dist/
./gradlew build -Ptargets=1.21.4-fabric   # a single target
```

Project layout:

| Path | Contents |
|---|---|
| `core/` | Code that does not touch Minecraft |
| `mc/<name>/` | API layers shared by several Minecraft versions |
| `loader/` | Loader entry points |
| `versions/<minecraft>/` | One target each; `version.properties` lists the layers it uses |

</details>
