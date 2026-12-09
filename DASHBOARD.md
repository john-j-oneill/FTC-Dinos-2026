# FTC Dashboard (practice only)

We use [FTC Dashboard](https://github.com/acmerobotics/ftc-dashboard) (version 0.6.0) to tune the launcher PIDF live and to graph target against actual velocity.

## ⚠️ Turn it off before every event

Rule **R704 D** of the BIOBUZZ Competition Manual (version TU12) says:

> Software may only stream robot control data, debugging data, and telemetry to and from the ROBOT using the FTC Driver Station Application. Additional logging/streaming services, such as those hosted by third party plugins and tools such as FTC Dashboard, FTControl Panels, and others are prohibited.

The rule isn't limited to matches, so treat the Dashboard as off for the **whole event, pits included**. (The Dashboard's own [competition notes](https://github.com/acmerobotics/ftc-dashboard/blob/master/docs/competition.md) mention pit use, but they were written for an older, narrower rule.)

Before every event, do this, or have the local robot inspector check it:

1. **Check it from the Driver Station.** Select the TeleOp **"Enable/Disable Dashboard"** (group "Dashboard") and press **INIT** only. The Driver Station shows *"Dashboard is currently enabled. Press Start to disable it."* or *"...currently disabled. Press Start to enable it."*
2. **If it says enabled, press Start** to disable it, then INIT it again to confirm. **If it already says disabled, press Stop.** Start always switches it, so pressing Start here would turn it back on.

The Dashboard's authors added this TeleOp for exactly this purpose. (A phone used as the Robot Controller also has a Disable Dashboard menu item and shows "Dashboard: disabled" on its screen, but a Control Hub has no screen, so use the Driver Station check.)

Our OpModes (`BOM_Aviva`, `Corner_Start`, `Wall_Start`) also show the state on the Driver Station when you press INIT: either "Dashboard: disabled (OK for events)" or a "DASHBOARD ENABLED - NOT LEGAL AT EVENTS" warning. Glance at it before every match. New OpModes should use `InitInfo.waitForStart(this, gamepadsNeeded)` in place of `waitForStart()` to get this (and the controller and battery checks) too.

No code change is needed. The disabled setting is saved on the Control Hub and survives restarts until someone enables it again. Re-check before each event, because enabling it at practice also sticks.

What "disabled" means in Dashboard 0.6.0 (from the library source):
- The Dashboard ignores all telemetry, config changes, gamepad input and camera frames, and stops its background tasks.
- The `/dash` page **still loads** in a browser, and the library's connection port stays open, but it only answers "disabled". Visiting the page is not a valid check; use the Driver Station check above.
- To have no Dashboard code in the app at all, you'd have to remove the library from the build. If an inspector asks for that, ask Coach Dr. Inspector John. `Dashboard.java` and `LauncherTuning.java` import the library, so deleting the Gradle line alone breaks the build.

## Using it at practice

1. Join the Dashboard tablet to the robot's Wi-Fi. (The 8" tablet is for the Dashboard; the laptop stays free for code changes.)
2. Open **http://192.168.43.1:8080/dash**. On the tablet, hold it in landscape and pick the **Original** layout from the drop-down at the top: graph on the left, Configuration and telemetry on the right, which is everything you need for tuning on one screen. The tablet's browser remembers the choice.
3. Start `BOM_Aviva` on the Driver Station.
4. **Configuration** panel → **Launcher**: edit `P`, `I`, `D`, `F` and `DEFAULT_VELOCITY`. A typed value isn't sent until you press **Enter** or tap the **Save** (disk) icon at the top of the panel; after that it applies on the next loop. If the tablet keyboard's Enter key doesn't send it, use the Save icon.
5. **Graph** panel: plot `launchTarget` and `launchVelocity` to watch the response.
6. **Spin-up test:** hold **Y** on the operator controller until the flywheel stops, then let go. The graph shows the spin-up from zero to the target.

Edits in the Dashboard are lost when the Robot Controller app restarts. When you find values you like, copy them into `LauncherTuning.java`.

## How the code is organized

- `Dashboard.java` is the only class that talks to FTC Dashboard. It has `wrap(telemetry)` and `streamCamera(source, maxFps)`. Go through it rather than calling `FtcDashboard` directly.
- Tunable values go in `public static` (not `final`) fields of a class marked `@Config("Group Name")`, like `LauncherTuning`. Code has to read them every loop for edits to take effect.
