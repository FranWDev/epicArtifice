# Epic Artifice: Epic Fight x Iron's Arms 'n Artifice

![NeoForge](https://img.shields.io/badge/NeoForge-1.21.1-blue)
![License](https://img.shields.io/badge/License-GPLv3-green)

**Epic Artifice** acts as a bridge between **Epic Fight** and **Iron's Arms 'n Artifice**, bringing firearm compatibility, a hybrid animation system, and combat balancing mechanics to Minecraft 1.21.1 on NeoForge.

## Key Features

### Hybrid Animation System
Enjoy the best of both worlds:
- **First-Person (FPS):** Retains the **Iron's Arms 'n Artifice** first-person animations and rendering.
- **Third-Person:** Uses custom animations by **hd42** through the **Epic Fight** engine for pistols, rifles, aiming, reloading, and bayonet charging. (Note: Other players will always see these animations).

### Combat Balancing & Realism
Firearms are integrated into the stamina, movement, and melee systems:
- **Stamina Management:** Firing weapons consumes stamina based on the **weapon's recoil**, and shots are blocked when stamina is too low.
- **Bayonet & Gun Melee:** Dedicated melee keybind (`V` by default) to perform bayonet thrusts or weapon strikes within Epic Fight without interfering with left-click shooting.
- **Movement Restrictions:** Actions are restricted based on movement state to encourage tactical play:
  - **Sprinting:** You can shoot and charge with a bayonet, but **cannot scope or reload**.
  - **Jumping:** You **cannot shoot or scope**.
  - **Dodging/Rolling:** All actions (**shooting, scoping, and reloading**) are blocked.
- **Mob & Camera Support:** Armed mobs (including gunslingers, illificers, skeletons, drowned, and illagers) use Epic Fight firearm animations, with optional **Shoulder Surfing Reloaded** aiming alignment.
- **Full Customization:** Balancing rules and per-weapon stamina overrides can be tweaked or disabled via the mod's configuration file.

## Tested Versions
The mod has been built for the following versions:
- **Minecraft:** 1.21.1
- **NeoForge:** 21.1.219
- **Epic Fight:** 21.17.0+
- **Iron's Arms 'n Artifice:** 1.21.1
- **GeckoLib:** 4.9.3+

## Contributing
Contributions are welcome! Whether it's reporting bugs, suggesting features, or submitting Pull Requests, your help is appreciated.
- **Developers:** Feel free to fork the repo and submit PRs for any improvements or fixes.

## Credits
- **Base Animations/Structure:** [hd42](https://www.curseforge.com/members/hd42)
- **Developed by:** [FranWDev](https://www.curseforge.com/members/franwdev)

## License
Licensed under the **GNU General Public License v3.0**. See the [LICENSE](LICENSE) file for more details.
