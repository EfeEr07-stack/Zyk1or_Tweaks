ZYK1OR TWEAKS v1.0.0
Minecraft Java 1.21.11 | Fabric | Java 21

============================================================
1. WAS DIE MOD MACHT
============================================================

- Rechts-Shift oeffnet das Zyk1or-Tweaks-Menue.
- Standard-D-Tap-Hotkey ist C. Er kann im Menue geaendert werden.
- Der Inventar-Scan durchsucht alle 36 normalen Inventar-/Hotbar-Slots.
- Fehlende Items werden vor dem Start erkannt.
- Wenn Auto Obsidian AN ist, setzt die Mod Obsidian an die angezielte Blockseite.
- Danach wartet sie auf die Bestaetigung des Obsidian-Blocks durch die Welt.
- Anschliessend wird ein Endkristall platziert und nach Erkennung der Kristall-Entity angegriffen.
- Wenn Zweiter Kristall AN ist, wartet die Mod darauf, dass der erste Kristall verschwunden ist,
  platziert den zweiten Kristall auf derselben Basis und greift ihn ebenfalls an.
- Wenn moeglich, werden temporaere Inventar-Swaps am Ende rueckgaengig gemacht und der vorherige
  Hotbar-Slot wird wieder ausgewaehlt.
- Geschwindigkeit, Wartezeiten, Server-Wartefenster und Farben werden gespeichert.

WICHTIG ZUR BENUTZUNG:
1. Schaue auf die Seite eines Blocks, neben/auf der Obsidian platziert werden soll.
2. Druecke C (oder deinen eingestellten D-Tap-Hotkey) einmal.
3. Halte den Hotkey nicht gedrueckt; die Ausloesung erfolgt beim Druecken.
4. Unter Auto Obsidian AUS musst du bereits auf Obsidian oder Bedrock zielen.
5. Fuer den Zwei-Kristall-Ablauf muessen mindestens 2 Endkristalle im Inventar sein.

Die Mod erkennt nicht automatisch, ob dein Schlag den Gegner getroffen hat. Sie fuehrt die
Platzierungs-/Kristall-Sequenz aus, sobald du den Hotkey drueckst und auf eine gueltige Blockflaeche
zielst. Ob zwei Totems ausgeloest werden, haengt unter anderem von Gegnerposition, Hoehe,
Ruestung, Explosion-Schutz, Server-Tickrate und Ping ab.

============================================================
2. VORAUSSETZUNGEN
============================================================

- Minecraft Java Edition 1.21.11
- Fabric Loader 0.19.5 oder neuer
- Fabric API 0.141.7+1.21.11
- Java Development Kit (JDK) 21
- Gradle 9.2.0 (wird von Fabric Loom 1.14 benoetigt)
- Windows 10 oder Windows 11 zum Bauen mit build.bat

============================================================
3. JAR ERSTELLEN - SCHRITT FUER SCHRITT (WINDOWS)
============================================================

A) ZIP entpacken
1. Lade Zyk1or_Tweaks_Entprodukt_Quellcode.zip herunter.
2. Rechtsklick auf die ZIP-Datei.
3. "Alle extrahieren" anklicken.
4. Den entpackten Ordner Zyk1orTweaks an einen einfachen Ort legen,
   zum Beispiel auf den Desktop.
5. Oeffne den Ordner. Dort muessen build.gradle, settings.gradle,
   gradle.properties, build.bat und src sichtbar sein.

B) JDK 21 installieren
1. Oeffne https://adoptium.net/temurin/releases/?version=21
2. Waehle Windows, x64, JDK und MSI.
3. Lade die MSI-Datei herunter und installiere sie mit den Standardoptionen.
4. Starte Windows nach der Installation bei Bedarf neu.
5. Oeffne die Windows-Suche und tippe cmd.
6. Oeffne die Eingabeaufforderung und gib ein:
   java -version
7. Die Ausgabe muss 21 anzeigen. Wenn nicht, muss JAVA_HOME/PATH auf das JDK 21 zeigen.

C) Gradle 9.2.0 installieren
1. Oeffne https://gradle.org/releases/
2. Suche Gradle 9.2.0.
3. Lade die Binary-only ZIP herunter (gradle-9.2.0-bin.zip).
4. Entpacke sie beispielsweise nach C:\Gradle\gradle-9.2.0.
5. Oeffne Windows-Suche → "Umgebungsvariablen bearbeiten".
6. Klicke auf "Umgebungsvariablen".
7. Unter den Benutzervariablen die Variable Path markieren → Bearbeiten → Neu.
8. Fuege diesen Pfad ein:
   C:\Gradle\gradle-9.2.0\bin
9. Alle Fenster mit OK schliessen.
10. Schliesse alte Eingabeaufforderungen und oeffne CMD neu.
11. Gib ein:
    gradle --version
12. Die Ausgabe muss Gradle 9.2.0 und JVM 21 anzeigen.

D) Projekt bauen
1. Oeffne den entpackten Ordner Zyk1orTweaks.
2. Doppelklicke auf build.bat.
3. Beim ersten Durchlauf laedt Gradle Minecraft, Fabric, Yarn und Bibliotheken herunter.
   Das kann einige Minuten dauern. Internet muss eingeschaltet sein.
4. Warte, bis "BUILD SUCCESSFUL" angezeigt wird.
5. Wenn "BUILD FAILED" erscheint, markiere die komplette rote Fehlermeldung und kopiere sie.
   Nicht einfach irgendeine JAR aus dem Ordner build/libs nehmen.

E) Die richtige JAR finden
Nach erfolgreichem Build findest du die fertige, remappte Mod hier:

   Zyk1orTweaks\build\libs\zyk1or-tweaks-1.0.0.jar

Nimm NICHT eine Datei mit "-dev" im Namen, falls eine solche zusaetzlich vorhanden ist.

============================================================
4. MOD IN MINECRAFT INSTALLIEREN
============================================================

1. Stelle sicher, dass Minecraft Java 1.21.11 einmal gestartet wurde.
2. Installiere Fabric Loader fuer Minecraft 1.21.11.
3. Lade Fabric API 0.141.7+1.21.11 herunter.
4. Druecke Windows-Taste + R.
5. Gib %appdata%\.minecraft\mods ein und druecke Enter.
   Falls der mods-Ordner nicht existiert, erstelle ihn.
6. Kopiere diese beiden Dateien in den mods-Ordner:
   - zyk1or-tweaks-1.0.0.jar
   - fabric-api-0.141.7+1.21.11.jar
7. Starte den Minecraft Launcher.
8. Waehle das Fabric-Profil fuer 1.21.11.
9. Starte Minecraft.

============================================================
5. STEUERUNG UND MENUE
============================================================

Rechts-Shift = Menue oeffnen (Standard)
C             = D-Tap ausfuehren (Standard)

Menue-Kategorien:
- D-Tap: Hotkey, Geschwindigkeit, Auto Obsidian, Auto Crystal, zweiter Kristall,
  Wartezeit nach Obsidian und Abstand zwischen den Kristallen.
- Allgemein: Mod an/aus, Menue-Hotkey, Server-Wartefenster und Reset.
- Design: Akzent, Highlight und Rahmenfarbe.
- Farben: Akzent, Hintergrund, Rahmen, Text und Highlight.
- Ueber: Versions- und Minecraft-Informationen.

Farben werden ueber eine Palette durchgeschaltet. Das ist eine Auswahl vorgegebener Farben,
kein freier HEX-Farbeditor.

============================================================
6. WENN DER BUILD NICHT FUNKTIONIERT
============================================================

- Pruefe java -version: muss Java 21 sein.
- Pruefe gradle --version: muss Gradle 9.2.0 anzeigen.
- Pruefe, dass du im Projektordner build.bat startest.
- Pruefe die Internetverbindung; Gradle muss Abhaengigkeiten laden koennen.
- Wenn Gradle eine inkompatible Java-Version meldet, stelle in JAVA_HOME/Path JDK 21 ein.
- Wenn der Build scheitert, sende die vollstaendige Fehlermeldung, nicht nur die letzte Zeile.

Die JAR wird lokal auf deinem PC durch Gradle gebaut. Dieses ZIP ist das Quellprojekt,
keine bereits kompilierte JAR.
