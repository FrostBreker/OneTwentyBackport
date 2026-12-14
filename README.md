<p align="center">
  <img src="banner.png" alt="OneTwentyBackport Banner" width="760"/>
</p>

# 🌸 OneTwentyBackport (Trails & Tales)

[![CurseForge](https://img.shields.io/badge/CurseForge-OneTwentyBackport-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/onetwenty-1-20-backport)
[![Modrinth](https://img.shields.io/badge/Modrinth-Trails%20%26%20Tales-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/mod/trailstales-backport)
[![Requires](https://img.shields.io/badge/Requires-FrostBackportLib%201.0.0+-3B82F6?style=for-the-badge)](https://github.com/FrostBreker/FrostBackportLib)

**OneTwentyBackport** (`onetwenty`) brings the **Minecraft 1.20 _Trails & Tales_** update to older versions of Minecraft Forge (`1.19.4`, `1.19.2`, `1.18.2`, `1.16.5`, and `1.12.2`) as part of the **FrostBackport Ecosystem**.

---

## 📦 Branches & Supported Versions

| Branch / Minecraft | Latest Version | Loader | Java | Required Library | Status |
| :--- | :---: | :--- | :---: | :---: | :---: |
| [`1.19.4`](https://github.com/FrostBreker/OneTwentyBackport/tree/1.19.4) | `1.0.2` | Forge 45.x (rec. `45.4.0`) | 17 | *None (standalone)* | ✅ Supported |
| [`1.19.2`](https://github.com/FrostBreker/OneTwentyBackport/tree/1.19.2) | `2.0.0` | Forge 43.x (rec. `43.5.0`) | 17 | `FrostBackportLib 1.0.0+` | ✅ Supported |
| [`1.18.2`](https://github.com/FrostBreker/OneTwentyBackport/tree/1.18.2) | `2.0.0` | Forge 40.x (rec. `40.2.0`) | 17 | `FrostBackportLib 1.0.0+` | ✅ Supported |
| [`1.16.5`](https://github.com/FrostBreker/OneTwentyBackport/tree/1.16.5) | `2.0.0` | Forge 36.x (rec. `36.2.39`) | 8 | `FrostBackportLib 1.0.0+` | ✅ Supported |
| [`1.12.2`](https://github.com/FrostBreker/OneTwentyBackport/tree/1.12.2) | `2.0.0` | Forge 14.23.5 (rec. `2860`) | 8 | `FrostBackportLib 1.0.0+` | ✅ Supported |

---

## ✨ Highlights

- **Cherry Grove & Wood Sets**: Cherry Grove biome, branching Cherry Trees, Pink Petals, full Cherry & Bamboo wood sets (planks, mosaic, stairs, slabs, doors, trapdoors, fences, gates, signs, all 11 hanging signs, boats/rafts).
- **Archaeology & Blocks**: Brush, Suspicious Sand & Suspicious Gravel, all 20 Pottery Sherds, 3D Decorated Pot, Chiseled Bookshelf, Calibrated Sculk Sensor, Piglin Head, Torchflower, Pitcher Plant, and Music Disc *Relic*.
- **Mobs**: **Camel** and **Sniffer** (with 3D Sniffer Egg hatching & ancient seeds).
- **Smithing Table & 3D Armor Trims**: All 16 1.20 Armor Trim patterns with 3D armor rendering on players, armor stands, and mobs — plus automatic cross-mod synergies via **[FrostBackportLib](https://github.com/FrostBreker/FrostBackportLib)**:
  - **Bolt & Flow** trims + **Flow/Guster/Scrape** sherds from **[OneTwentyOneBackport](https://github.com/FrostBreker/OneTwentyOneBackport)** (1.21)
  - **Netherite Upgrade**, **Netherite Trim Material**, and **Crimson/Warped Hanging Signs** from **[NetherUpdate](https://github.com/FrostBreker/NetherUpdate-Backport-Mod)** (1.16)

---

## 🔗 FrostBackport Ecosystem

| Mod | Backports | Repository |
| :--- | :--- | :--- |
| **FrostBackportLib** *(Required for v2.0.0+)* | Shared APIs, tags & config | [FrostBreker/FrostBackportLib](https://github.com/FrostBreker/FrostBackportLib) |
| **OneTwentyOneBackport** | Minecraft 1.21 *Tricky Trials* | [FrostBreker/OneTwentyOneBackport](https://github.com/FrostBreker/OneTwentyOneBackport) |
| **OneTwentyBackport** *(this repo)* | Minecraft 1.20 *Trails & Tales* | [FrostBreker/OneTwentyBackport](https://github.com/FrostBreker/OneTwentyBackport) |
| **NetherUpdate** | Minecraft 1.16 *Nether Update* | [FrostBreker/NetherUpdate-Backport-Mod](https://github.com/FrostBreker/NetherUpdate-Backport-Mod) |

---

## 🛠️ Building from Source

For `v2.0.0+` branches (`1.19.2`, `1.18.2`, `1.16.5`, `1.12.2`), first build & install **FrostBackportLib** locally (`./gradlew publishToMavenLocal`), then:

```bash
./gradlew build
```

---

## 📄 License

All Rights Reserved — © 2026 **FrostBreker**. See [LICENSE](LICENSE) for details.
