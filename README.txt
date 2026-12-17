Blade Combat - Forge 1.20.1 (47.3.0)

Setup:
1. Download the Forge 1.20.1 MDK (files.minecraftforge.net) and extract it.
2. Copy from this folder into the MDK, replacing existing files:
   build.gradle, settings.gradle, gradle.properties, and the whole src/ folder.
   (Delete the MDK's example src/main/java/com/example/examplemod folder.)
3. Open in IntelliJ IDEA (JDK 17) and run the Gradle task: genIntellijRuns
   Test with:  ./gradlew runClient
   Build jar:  ./gradlew build   (output in build/libs)

Controls: hold the Daywalker Sword (Creative > Combat tab), press G to dash (rebindable).

Build online (no install): create a GitHub repo, upload ALL files of this folder
(including the hidden .github folder), open the Actions tab -> "Build mod" ->
when it finishes, download the artifact "bladecombat-jar" and put the jar in your mods folder.
