# Abyss Defender

Pixel-art arcade shooter written in pure Java Swing for the Visual Programming course.
Pilot a submarine through five depth zones, fight sea-monster bosses and survive the endless abyss.

**Play in the browser:** https://game.mustafaemrecelebi.com

## Team

- Mustafa Emre Çelebi
- Ahmet Can Yanık
- İmran Magomedov

## Modes

- **Classic Campaign**: 5 depth zones (Coral Reef, Sunken Trench, Midnight Zone, Storm Current, Dark Abyss), each with waves and a boss fight (King Claw, Iron Jaw, The Kraken, Volt Ray, Sea Serpent). Clearing a zone unlocks the next one.
- **Endless Abyss**: dive as deep as you can through falling rocks and mines while the speed keeps rising.
- **1v1 Duel**: two players on one keyboard, best of 3 rounds. Each player has a 4-shot magazine that reloads over time, every shot needs its own key press, and shooting an ammo pack fills the magazine to 6.
- **2P Co-op**: play the campaign or endless mode together, with revives between waves.
- Four difficulty levels: Easy, Normal, Hard, Insane.

## Features

- 5 submarines with their own stats, weapons, two skills (E and Q) and a passive: Marlin, Barracuda, Tortuga, Medusa and Leviathan (unlocked by finishing the campaign)
- XP and level-ups: pick one of three upgrades (damage, extra harpoon, fire rate, armor, regen, max hull, speed, cooldown, magnet)
- 7 power-ups dropped by enemies
- Ocean theme with its own names, sprites, backgrounds, music and sound effects
- Chiptune music and sound effects generated in code with `javax.sound`
- All sprites drawn from code: there are no image or sound files
- High scores and campaign progress are saved between runs

## Controls

| Key | Player 1 | Player 2 |
|---|---|---|
| Move | WASD | Arrow keys |
| Fire | Space / F | Enter / J |
| Skills | E and Q | K and L |

| Key | Action |
|---|---|
| C | 1P / 2P |
| B | Auto-fire |
| M | Sound on/off |
| Esc | Pause |
| 1 / 2 / 3 | Pick an upgrade on level-up (1P) |
| A / D + Space, Left / Right + Enter | Pick an upgrade on level-up (2P) |

### Controller (desktop, Linux)

Connect a controller over USB or Bluetooth. The first one is Player 1, the second is Player 2.

| Button | Action |
|---|---|
| Left stick / D-pad | Move, menu navigation |
| A / RT | Fire, select |
| X / Y / LB | Skill E |
| B / RB | Skill Q, back in menus |
| Start | Pause |

## Running

Open the project in NetBeans and run it, or from the terminal:

```
javac -encoding UTF-8 -d build/classes src/proje/*.java
java -cp build/classes proje.AbyssDefender
```

On Windows, `OyunuBaslat.bat` builds and starts the game.

## Web version

The browser version runs the same Swing game through [CheerpJ](https://cheerpj.com), which runs Java in WebAssembly.
It also works on phones and tablets: the page fits the screen in portrait and landscape, and touch devices get an on-screen D-pad with FIRE, Q/E, PAUSE, OK and 1/2/3 buttons (auto-fire starts on).
The page is in `docs/` and is served by a Cloudflare Worker. To update it, rebuild the jar (`Paketle.bat` on Windows), or:

```
javac --release 8 -encoding UTF-8 -d build/web src/proje/*.java
jar cfe docs/AbyssDefender.jar proje.AbyssDefender -C build/web .
```

then commit `docs/AbyssDefender.jar` and deploy the Worker. A push to GitHub does not update the site by itself.
