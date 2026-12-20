▶ **[Play it in your browser](https://mohamedfarah-cs.github.io/Asteroids-Game/)** (the game loads in a few seconds)

# Asteroids — Team Power

Mohamed Farah Mohamed & Josh Tsen

A Java version of the classic arcade game Asteroids.

<p align="center">
  <img src="images/gameplay.png" width="60%">
</p>

## How to Compile and Launch

From the project folder:

```bash
javac -d bin src/animation/*.java src/asteroids/*.java
java -cp bin asteroids.AsteroidsGame
```

> Run both commands from the project folder, so the game can find `sounds/` and save `highscore.txt`.

## How to Play

Click Play, shoot the asteroids and saucers, and don't get hit. After game over, click Restart.

| Key | Action |
| :---: | :--- |
| `←` / `→` | Rotate |
| `↑` | Thrust |
| `Space` | Shoot |
| `↓` | Hyperspace |
| `Q` | Quit (`Y` / `N`) |

Each wave has more and faster asteroids. The high score is saved between games.

## Asteroids and Scoring

Asteroids come in two sizes. Every wave starts with big ones.

| Target | Points | When hit |
| :--- | :---: | :--- |
| Big asteroid | 20 | Splits into two small asteroids |
| Small asteroid | 50 | Disappears |
| Saucer | 200 | Disappears |

The two small pieces start where the big asteroid was. They move at the same speed it did, in new random directions.
Clearing one big rock is worth 20 + 50 + 50 = **120** points.

## How to Run the Tests

From the project folder:

```bash
javac -d bin -cp lib/junit-platform-console-standalone-1.14.4.jar $(find src test -name '*.java')
java -jar lib/junit-platform-console-standalone-1.14.4.jar execute -cp bin --scan-classpath
```