# Group Event Notifications

Safe first version of a RuneLite Plugin Hub plugin that turns recognised Group Ironman broadcasts into prominent overlay cards.

## Included

- Drop, level-up, quest, achievement diary, combat achievement, and collection-log parsers
- Item name lookup, GE value threshold, quantity handling, and RuneLite item sprite
- Colour-coded overlay queue and optional local system sound
- Separate category toggles, display duration, always-notify list, and ignore list
- Debug mode that writes received chat type, sender, and plain message to the local RuneLite log
- Parser unit tests and the official RuneLite example-plugin Gradle layout

## Important first-run limitation

Jagex has changed broadcast wording over time, and wording may differ by language or event. The included patterns are deliberately easy to edit in:

`src/main/java/com/groupeventnotifications/GroupEventParser.java`

Enable **Debug mode**, reproduce a real group event, and inspect RuneLite's `client.log`. Add the exact plain-text message as a parser test before changing a regular expression. Debug mode may log ordinary chat locally, so turn it off after testing and do not share a log without reviewing it.

## Requirements

- IntelliJ IDEA Community Edition
- Java 11 or newer (the plugin targets Java 11)
- Internet access for the first Gradle dependency download

## Run in development

1. Open this folder in IntelliJ as a Gradle project.
2. Let Gradle finish downloading dependencies.
3. Open the Gradle tool window and run `Tasks > other > run`.
4. Enable **Group Event Notifications** in the development RuneLite client.

With a Jagex Account, follow RuneLite's current development-login guide linked below.

## Build

On Windows:

```text
gradlew.bat clean test jar
```

The small plugin JAR is written to `build/libs/`. The included JAR in this package was built from the tested sources.

## Installing for normal everyday RuneLite use

The supported automatic-install route is **Plugin Hub**. A normal RuneLite installation does not officially load an arbitrary JAR merely because it was copied into a folder. The supplied JAR is useful as a verified build artifact, but development use should go through the Gradle `run` task; normal-client distribution should go through Plugin Hub.

Before submission:

1. Put this project in a public GitHub repository with the BSD-2-Clause license.
2. Test using real GIM broadcast messages and add tests for each supported wording.
3. Submit a Plugin Hub marker containing your repository URL and full commit hash.

## Safety and privacy

This plugin only reads chat events already delivered to the local client, reads RuneLite's local item data, draws an overlay, and optionally plays a local sound. It does not click, type, automate gameplay, send data over HTTP, or start external programs.

## Official references

- https://github.com/runelite/plugin-hub#creating-new-plugins
- https://github.com/runelite/example-plugin
- https://github.com/runelite/runelite/wiki/Developer-Guide
- https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts
- https://github.com/runelite/runelite/wiki/Rejected-or-Rolled-Back-Features
