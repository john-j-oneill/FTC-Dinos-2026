# FTC Dashboard (practice only)

We use [FTC Dashboard](https://github.com/acmerobotics/ftc-dashboard) (version 0.6.0) to tune the launcher PIDF live and to graph target against actual velocity.

## ⚠️ Turn it off before every event

**Rule R704 D** of the 2026-27 game manual allows streaming only through the Driver Station app, and names FTC Dashboard as a prohibited third-party streaming service. Before every event, do this, or have the local robot inspector check it:

1. **Disable the Dashboard.** On the Driver Station, run the TeleOp **"Enable/Disable Dashboard"** (group "Dashboard") and press Start. It switches between enabled and disabled. Or use **Disable Dashboard** in the Robot Controller app's menu.
2. **Check it.** The Robot Controller screen should say **"Dashboard: disabled"**. If it says "server attached", it's still on.
3. **Set the code switch to false.** In `TeamCode/.../Dashboard.java`, set `ENABLED = false` and deploy. This marks the build as an event build. Step 1 is what actually turns the Dashboard off.

The disabled setting is saved on the Control Hub and survives restarts until someone enables it again. Re-check before each event, because enabling it at practice also sticks.

What "disabled" means in Dashboard 0.6.0 (from the library source):
- The Dashboard ignores all telemetry, config changes, gamepad input and camera frames, and stops its background tasks.
- The `/dash` page **still loads** in a browser, and the library's connection port stays open, but it only answers "disabled". Visiting the page is not a valid check; use the status line from step 2.
- To have no Dashboard code in the app at all, you'd have to remove the library from the build. If an inspector asks for that, ask Coach. `Dashboard.java` and `LauncherTuning.java` import the library, so deleting the Gradle line alone breaks the build.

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
