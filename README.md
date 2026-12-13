# Asteroids — Team Power

 Mohamed Farah Mohamed & Josh Tsen

A Java version of the classic arcade game Asteroids.

## How to Compile and Launch

From the `Team-Power-Asteroids` folder:

```bash
javac -d bin src/animation/*.java src/asteroids/*.java
java -cp bin asteroids.AsteroidsGame
```

> Run both commands from this folder, so the game can find `sounds/` and save `highscore.txt`.

## How to Play

Click Play, shoot the asteroids and saucers, and don't get hit. After game over, click Restart.

| Key | Action |
| :---: | :--- |
| `←` / `→` | Rotate |
| `↑` | Thrust |
| `Space` | Shoot |
| `↓` | Hyperspace |
| `Q` | Quit (`Y` / `N`) |

Scoring: large asteroid 20 · medium 50 · small 100 · saucer 200.
Large asteroids split into medium ones, and medium into small. Each wave has more and faster asteroids. The high score is saved between games.

