# FTC Dashboard (practice only)

We use [FTC Dashboard](https://github.com/acmerobotics/ftc-dashboard) (version 0.6.0) to tune the launcher PIDF live and to graph target against actual velocity.

## ⚠️ Turn it off before every event

**Rule R704 D** of the 2026-27 game manual allows streaming only through the Driver Station app, and names FTC Dashboard as a prohibited third-party streaming service. Before every event, either do **both** of these, or have the local robot inspector check them:

1. **Set the code switch to false.** In `TeamCode/.../Dashboard.java`, set `ENABLED = false` and deploy to the robot. Our OpModes then stop sending telemetry and camera frames to the Dashboard.
2. **Turn off the Dashboard's own server.** The library starts its web server by itself whenever it's built into the app, whatever `ENABLED` says. Turn it off in the Robot Controller app's menu (the Dashboard adds an Enable/Disable Dashboard item). Then check that `http://192.168.43.1:8080/dash` no longer loads from a laptop on the robot's Wi-Fi.

Don't remove the Gradle dependency to turn it off. `Dashboard.java` and `LauncherTuning.java` import the library, so the code won't compile without it.

## Using it at practice

1. Join a laptop to the robot's Wi-Fi.
2. Open **http://192.168.43.1:8080/dash**.
3. Start `BOM_Aviva` on the Driver Station.
4. **Configuration** panel → **Launcher**: edit `P`, `I`, `D`, `F` and `DEFAULT_VELOCITY`. Changes apply on the next loop.
5. **Graph** panel: plot `launchTarget` and `launchVelocity` to watch the response.

Edits in the Dashboard are lost when the Robot Controller app restarts. When you find values you like, copy them into `LauncherTuning.java`.

## How the code is organized

- `Dashboard.java` is the only class that talks to FTC Dashboard. It has the `ENABLED` switch, `wrap(telemetry)` and `streamCamera(source, maxFps)`. Go through it rather than calling `FtcDashboard` directly.
- Tunable values go in `public static` (not `final`) fields of a class marked `@Config("Group Name")`, like `LauncherTuning`. Code has to read them every loop for edits to take effect.
