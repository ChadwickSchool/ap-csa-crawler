# Dungeon Crawler · AP CSA

A small dungeon game written in Java. The game comes with its own classes, packed in a jar. You replace them with yours,
one class at a time, and the game keeps running on what you wrote.

The steps for every quest are on the class site, on the **Quests** page: https://chadwickschool.github.io/cs-review/#quests
If your laptop is not set up yet, start at https://chadwickschool.github.io/cs-review/#setup

## Play it first

```
bash scripts/play.sh            the window
bash scripts/play.sh --text     the same game in the terminal
bash scripts/play.sh 4          start on level 4, which is your own level
```

In the window: arrows or WASD move. Walk into a monster to attack it and into a person to talk. `F` shoots an arrow the
way you are facing and `T` throws a stone. `1` to `4` cast spells. `P` drinks a potion, `Tab` changes the leader, `M`
turns the music off and `R` starts again. In a conversation, `1` and `2` pick an answer and Enter moves on.

## What is where

| Folder | What it is | Do you edit it? |
|---|---|---|
| **`src/mine/`** | Your classes. Each file starts with `package mine;`, so your `Monster` never gets in the way of the game's own while you are still writing it. | **Yes** |
| **`given/`** | The game's classes in `crawler.jar`, the three levels, and **`API.md`**, the list of every method you may call. | No |
| **`my/`** | Text files: your character, your spell, your level, your conversation, and the files a quest asks for. | Yes, whenever you like |
| **`assets/`** | The pictures and sounds. Replace any of them with a file of the same name. | Yes, whenever you like |
| **`tests/`** and **`tools/`** | The checker. | No |
| **`CREDITS.md`** | Where your art and music came from, and any help you had. | Yes |

## Doing a quest

1. Open the quest's page on the class site. The table of rows on it is exactly what the checker runs.
2. Open the file it names in `src/mine/`. Delete the line that says `NOT STARTED YET`.
3. Write the code.
4. Run the checker: `bash scripts/check.sh Quest18`
5. Commit and push.

`bash scripts/check.sh` with no quest named checks everything you have started. **Each row of a quest's table is one point.**

**`PASS`, `FAIL`, `TRY` and `....`** A `FAIL` line shows the call the checker made, what came back, and what should have.
`TRY` is the same thing on a challenge, which is extra and not graded. `....` means not started. After the checks comes the
AP subset scan: Java that works and will not be available to you on the exam in May.

When a part works, the game uses it: `bash scripts/play.sh --text` says which of your classes are in. If one of them goes
wrong in play, the game says so once and uses its own.

**The debugger.** Click in the margin to the left of a line number so a red dot appears, then press **F5** and pick **Check
one quest** or **Play the game**. The program stops before the red dot, with the line in yellow, and the **Variables** pane
on the left shows what every variable holds. **F10** runs one line, **F11** steps into a method call, **F5** continues,
**Shift+F5** stops. On a Mac the function keys need Fn held: Fn+F5, Fn+F10, Fn+F11.

## Branches and pull requests

| Branch | What goes on it | Pull request into `main` |
|---|---|---|
| `classes` | Quests 18 to 26: your own classes | after Quest 26 |
| `arrays` | Quests 27 to 35: arrays and ArrayList | after Quest 35 |
| `grids` | Quests 36 to 42: 2D arrays, files, recursion | after Quest 42 |

There is no Quest 24 this year. `main` is never edited directly: it receives your pull requests and updates to the template.

## Updating from the template

A fix to the template does not reach your repository by itself. Every command runs in a terminal inside your repository
folder, with nothing uncommitted.

Once, the first time only:

```
git remote add template https://github.com/ChadwickSchool/ap-csa-crawler.git
git fetch template --tags
git checkout main
git merge -s ours --allow-unrelated-histories -m "Link template history" baseline
git push
```

Every time there is an update:

```
git checkout main
git fetch template
git merge template/main
git push
git checkout <the branch you are on>
git merge main
git push
```

## Help, and what kind

**Your Java is yours.** You may ask a chatbot to explain an error message or to explain code you
already wrote. You may not turn in code you did not write.

**Art and music are different.** You may use the pictures and sounds that came with the game, make
your own, or use a chatbot to make them. Art and music are not graded. **Saying where they came
from is.** Every picture, song and chatbot you used goes in `CREDITS.md`.

**What your characters say is your writing**, like the rest of your Java.

## If something breaks

**It does not compile.** Read the first error. It names a file and a line number. The errors after it are usually
consequences of the first.

**`play.sh` says LEVEL PROBLEM or DIALOGUE PROBLEM.** It names the file and what is wrong with it. The game will not start
on a level that cannot be finished.

**A quest says `not started` and you have written it.** The line `NOT STARTED YET` is still in the file. Delete it.
