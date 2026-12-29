![Pocket Orange — Remap the orange button and other buttons on the KONKR Pocket Block](art/pocket-orange.jpg)

<p align="center">
  <strong><a href="https://github.com/HyperXcess/pocket-orange/releases/latest">Download APK</a></strong> &nbsp; · &nbsp;
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22local.pocket.orange%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FHyperXcess%2Fpocket-orange%22%2C%22author%22%3A%22HyperXcess%22%2C%22name%22%3A%22Pocket%20Orange%22%2C%22categories%22%3A%5B%22Utilities%22%5D%2C%22additionalSettings%22%3A%22%7B%5C%22about%5C%22%3A%5C%22Customize%20the%20controls%20on%20your%20KONKR%20Pocket%20Block.%20Remap%20the%20orange%20button%2C%20both%20side%20buttons%20and%20the%20gray%20bar%20with%20separate%20shortcuts%20for%20taps%20and%20holds.%20Smart%20Mode%20lets%20you%20choose%20where%20the%20orange%20button%20acts%20as%20a%20hotkey%20and%20what%20it%20does%20everywhere%20else.%5C%22%7D%22%7D">Add to Obtainium</a> &nbsp; · &nbsp;
  <a href="#set-up-on-the-handheld">Setup guide</a> &nbsp; · &nbsp;
  <a href="#access-and-privacy">Permissions</a>
</p>

Use the orange button as a **hotkey in your emulators** and keep **Home and Recent Apps** in your frontend. Pocket Orange is a free Android app for the KONKR Pocket Block by [HyperXcess](https://github.com/HyperXcess).

<p align="center">
  <img src="art/orange.png" width="49%" alt="Orange selected with left Ctrl for RetroArch and ARMSX1, and Home and Recent Apps elsewhere">
  <img src="art/mode.png" width="49%" alt="Side button 1 set to increase brightness on tap and hold">
</p>

**New in 5.6.1** · [Review and save button changes](#using-the-dashboard)

**Dashboard guides** · [Optional gray-bar control](#gray-bar-setup) · [D-pad and joystick switch](#switch-between-d-pad-and-left-joystick)

**Quick guides** · [Brightness controls](#brightness-controls) · [Separate tap and hold keys](#separate-tap-and-hold-keys) · [RetroArch Back](#retroarch-back)

Install over your existing copy to keep your mappings. All new assignments are opt-in.

<p align="center">
  <img src="art/dpad.png" width="49%" alt="D-pad and left joystick choices on the dashboard">
  <img src="art/gray.png" width="49%" alt="Gray bar with Pocket Orange control, AYA Space on tap and left Ctrl on hold">
</p>

## Smart Mode

Choose your emulators under **Hotkey apps** and leave your frontend unchecked. Here's what the default layout does with Smart Mode on.

| Where you are | What you press | What happens |
| --- | --- | --- |
| RetroArch | Hold orange and press a gamepad button | Runs the shortcut you assigned with Ctrl as Hotkey Enable |
| ARMSX1 | Hold orange and tap Y | Opens Menu / Pause once you bind that combination |
| Your frontend or another unselected app | Tap orange | Goes Home |
| Your frontend or another unselected app | Hold orange for 0.6 seconds (default) | Opens Recent Apps |

Prefer a hotkey everywhere? Leave **Smart Mode** off. You can also customize **1**, **2** and the **gray bar** separately.

## Set up on the handheld

You'll need **Android 12 or newer** and **Gboard**. Tested on a KONKR Pocket Block running Android 12.

1. Install the [latest APK](https://github.com/HyperXcess/pocket-orange/releases/latest) or use the Obtainium link above. Install updates over your existing copy to keep your mappings.
2. Open Pocket Orange. If the checklist doesn’t appear, choose **Settings → Android setup**. In Accessibility, select **Pocket Orange** and turn on **Use Pocket Orange**. The separate **Pocket Orange D-pad** helper is optional. Leave **Pocket Orange shortcut** off to avoid a floating button.
3. Enable **Pocket Orange keyboard**. Keep **Gboard** selected for everyday typing.
4. In **AYANEO Handheld Settings → Controller → Custom Keys**, clear **Short Press =** with the × button to prevent duplicate actions. Leave **Short Press 2** alone for Back.
5. Turn on **Remapping** in Pocket Orange. Select orange, open **Hotkey apps**, check your emulators and tap **Save**. Bind the shortcut in each emulator using the examples below.

**Try it outside the editor.** Open Android Settings and tap orange to go Home. From Home, hold orange until Recent Apps appears, then release. If both presses go Home, check **Other apps → Tap → Home** and **Hold → Recent Apps**, then choose **Save**. Updates preserve saved choices, including **Home only**.

## Button shortcuts

### Brightness controls

1. In Pocket Orange, select **1 → Assignment → Brightness up**. This fills in both Tap and Hold. Review the two actions before saving.
2. If prompted, tap **Allow brightness control**, allow Pocket Orange to modify system settings in Android, then go back and tap **Save**. This permission is only needed for brightness. Pocket Orange leaves adaptive brightness alone, so switch to manual brightness to use these actions.
3. If **Short Press 2** is assigned to Back in **AYANEO Handheld Settings → Controller → Custom Keys**, clear it before remapping 2 to avoid triggering both actions. Note the old assignment so you can restore it later.
4. Select **2 → Assignment → Brightness down → Save**. Leave Pocket Orange and try both buttons in Android Settings.

Tap for one step. Hold to keep adjusting after the delay in **Settings → Hold duration**. Release to stop. To reverse the directions or use another button, choose a brightness action under **Tap**, select **Repeat on hold**, then save. You can also give Tap a different job and put brightness only on Hold.

### Separate tap and hold keys

For example, give side button 1 a quick F12 shortcut and a held Ctrl modifier.

1. Select **1 → Assignment → Tap and hold**.
2. Choose **Tap → Send key → F12**, then **Hold → Hold key → Ctrl (left)**.
3. Tap **Save**. In your emulator, bind each key to the command you want.
4. Tap and release for F12. For a combo, hold 1 past the delay (0.6 seconds by default), press the other button, then release 1 to release Ctrl.

You can mix keys and Android actions, such as **Tap → Back** and **Hold → Recent Apps**. To press a key immediately with no tap action, choose **Assignment → Held key** instead. For orange, edit **Other apps** with Smart Mode on. See [gray bar limitations](#gray-bar-setup) before assigning the gray bar.

### RetroArch Back

If Android Back does nothing in RetroArch's menus, try **Back (B in RetroArch)**. This optional tap action sends gamepad B in RetroArch and Android Back elsewhere. It leaves the existing **Back** action unchanged.

1. To use orange for navigation, open **Orange → Hotkey apps**, turn **Smart Mode** on, uncheck RetroArch and tap **Save**. This gives up the orange hotkey in RetroArch. To keep that hotkey, leave RetroArch checked and use a side button under **Assignment → Tap and hold** instead.
2. Open **Orange → Other apps** if using orange. Choose **Tap → Back (B in RetroArch)** and **Hold → Recent Apps** or **Home**. Tap **Save**. Orange uses these actions in every unchecked app.
3. Test from RetroArch’s **Load Core** screen. On our Pocket Block, tapping orange returned to **Main Menu** without a virtual controller warning.

**During gameplay this also sends B.** Check your game bindings. If you swapped confirm and cancel, you can assign **Tap → Send key → A (gamepad)** instead. That choice sends A in every app where the assignment applies.

## Settings

Open **Settings** from the dashboard. **General** contains Remapping, Android setup and About. The three-step checklist shows which permissions and keyboard settings are ready. Choose **Explore dashboard** to look around first or **Open dashboard** once all three checks pass. Under **Updates**, you can check GitHub or open Pocket Orange directly in Obtainium.

<p align="center">
  <img src="art/setup.png" width="49%" alt="Android setup with all three checks complete">
  <img src="art/settings.png" width="49%" alt="Pocket Orange Settings on a KONKR Pocket Block with General and Updates side by side and the 0.6 second hold duration selected">
</p>

Choose a **Hold duration** along the bottom to change when a hold action fires. This leaves your emulator hotkeys and button assignments intact.

## Bind a shortcut

### RetroArch example

Open **Settings → Input → Hotkeys** and select the action you want. Hold orange for at least one second until **Key ctrl** appears. Choose **Hotkey Enable** if you want orange to act as a modifier for other buttons. If you prefer a standalone action, clear any conflicting Ctrl assignment first. Use **Main Menu → Configuration File → Save Current Configuration** if automatic saving is off.

### ARMSX1 example

Open **Controls → Hotkeys → Menu / Pause**. Hold orange, tap Y and release orange. With the default output, look for **CTRL_LEFT + Button Y**.

<details>
<summary><strong>Other apps, supported keys and tested combinations</strong></summary>

1. In Pocket Orange, choose **Output key**, select your key and tap **Save**. Options include left or right Ctrl, right Shift, F1–F12, keyboard C, or gamepad A, B, C or L3. Gamepad Tester recognized gamepad C and L3. Individual emulators may ignore synthesized gamepad inputs. Left Ctrl is the default. Choose a key that does not conflict with shortcuts you already use.
2. In the target app, open its controls or hotkeys menu and select the command you want.
3. **For one button**, press orange and release it. **For a combination**, hold orange, wait a moment for the keyboard to switch, press the second button and release orange last. The app must support combinations.
4. Save the binding in that app and test it. Start with a harmless command such as opening a menu.

To change just one app’s shortcut, edit it in that app. Changing **Output key** in Pocket Orange affects all apps that use the hotkey, so you may need to rebind shortcuts that used the previous key.

The receiving app must accept the chosen input. If it lets you assign a key to an action, open the binding prompt and press orange. Apps that only accept physical gamepad buttons may ignore it. Pocket Orange does not create a new gamepad button or add a shortcut menu to other apps.

| App | What we verified on a Pocket Block running Android 12 |
| --- | --- |
| ARMSX1 | Menu / Pause accepted left Ctrl alone and left Ctrl + Button Y. |
| RetroArch (64-bit) | The Hotkeys screen recognized a held orange button as Ctrl. |
| Gamepad Tester | A quick tap sent F12 without an extra Ctrl after clearing the AYANEO shortcut. |
| ARMSX2 | Untested. Try a binding prompt before relying on it in a game. |

</details>

## Using the dashboard

Press a physical button or tap its illustration to select it. The tiles below show what you can change. While you edit, Pocket Orange shows the press duration and pauses its own shortcuts.

**Changing a button assignment, output key or hotkey app?** Your current mapping stays active until you tap **Save**. An orange dot marks unsaved changes. **Cancel** and **Save** stay visible while you scroll.

<p align="center">
  <img src="art/save-changes.png" width="49%" alt="The output key list scrolled past F1 with Unsaved changes · F1 and the orange Save button still visible">
  <img src="art/saved.png" width="49%" alt="The dashboard shows F1 as the output key and a green Saved checkmark">
</p>

In this example, picking **F1** lights up **Save**. Tap it to return to the dashboard and see the green **Saved** checkmark. If you choose your original key again before saving, **Save** turns gray. Actions that need permission will ask you to finish setup first.

Use **Cancel** or go back to leave the editor. If you have unsaved changes, choose **Keep editing** to return or **Discard** to keep your previous settings. Settings switches, hold duration and the D-pad mode selector still apply immediately.

<details>
<summary><strong>Button assignments and AYANEO shortcuts</strong></summary>

Use the D-pad to navigate the tiles, A to select and B to go back. Open **Settings** for remapping, Android setup and About. Each tile below the handheld edits the selected control.

With **Orange** selected, use **Output key** to pick your hotkey, **Hotkey apps** to choose where it works and **Other apps** to set the other actions in Smart Mode. For **1** or **2**, open **Assignment**. Select **Gray bar → Control → Assignment** to change the gray-bar layout. Tap a gesture tile to edit it directly.

* **Tap and hold** lets you assign two gestures independently. Choose Home, Recent Apps, Back, Notifications, Quick Settings, AYA Space, brightness, a key or Disabled. Select **Save** to apply both. A short press normally runs on release. Matching brightness actions start immediately. Holding triggers the second action at the hold delay and skips the tap.
* **Settings → Hold duration** sets the delay for all four buttons using Tap and hold. Choose 0.4 s, 0.6 s (default), 0.8 s or 1.0 s. This leaves your assignments and held hotkeys unchanged.
* **Held key** assigns one output to 1, 2 or the gray bar for the duration of a press. Choose a key and tap **Save**. Bind it in your emulator. Only one generated key can be held at a time. You can combine it with a physical gamepad button.
* **Assignment → Original** returns a button to its firmware behavior. For orange, **Other apps → Home only** restores Home outside hotkey apps.

### Two example layouts

**Orange for games and navigation** — Enable Smart Mode and select your emulators. Outside those apps, tap orange for Home or hold it until Recent Apps opens. Orange remains a held key in selected apps even on long presses.

**Dedicated hotkey everywhere** — Turn off Smart Mode in **Hotkey apps** and save. Under **1 · Mode → Assignment → Tap and hold**, save **Tap → Home** and **Hold → Recent Apps**. Leave 2 on Original for Back and choose your orange key under **Output key**.

### AYANEO shortcuts

* **2** already goes Back on the tested handheld. To give it a different action, first clear **Short Press 2** in AYANEO Handheld Settings → Controller → Custom Keys. With the shortcut present we saw both L3 and Back. If you remove it, restore Back in AYANEO manually when you stop using the override.
* **Gray bar** can trigger two actions if both AYANEO and Pocket Orange handle the press. **Disabled** only silences Pocket Orange. See [gray-bar setup](#gray-bar-setup) to choose which app handles it.

The picker lists launchable apps. The choice applies to the whole app, so select RetroArch for all of its cores. If a frontend launches a separate emulator, select that emulator. The editor always selects buttons, even if you previously added Pocket Orange to your hotkey apps.

Keep AYANEO **Short Press =** cleared in all modes. To restore the firmware action instead, turn off **Remapping** and set **Short Press =** back to **Return to Home Screen** in AYANEO Custom Keys.

</details>

<details>
<summary><strong>Smart Mode, saved choices and Obtainium updates</strong></summary>

Want a hotkey in games and Home in your frontend? Open **Hotkey apps**, check your emulators or games and press **Save**. Checking an app turns on **Smart Mode**. Leave your frontend unchecked.

* **Selected apps** get your output key, including in menus. Hold orange to use a combination.
* **Everywhere else** a tap opens **Home** by default. Hold orange to open **Recent Apps** while the button is still down.
* **Updating to 5.2.1** applies this default if you never saved an outside-app mapping. Saved choices, including **Home only**, stay in place. If a hold still opens Home, select **Orange → Other apps**, choose **Tap → Home** and **Hold → Recent Apps**, then tap **Save**. Test from the Android Home screen with your launcher unchecked in **Hotkey apps**.
* **Clear selection → Save** applies your outside-app actions everywhere. To use the hotkey everywhere again, turn **Smart Mode** off and save. Switching it off keeps your list. Fresh installs and upgrades from 3.0 start with the hotkey everywhere.

In **Settings → Updates**, choose **Check for updates** to check GitHub now. **Check on launch** is off by default. Turn it on to check at most once a day after a successful check when you open Pocket Orange. If a newer version is available, choose **View release** or **Later**. Download the APK from the release page and install it over your existing copy to keep your settings. You can also keep using Obtainium.

Tap **Settings → Updates → Open in Obtainium** to open your existing Pocket Orange entry. If the repository is new to Obtainium, it opens Add App with the GitHub URL filled in. For a first-time import with the description and **Utilities** category, use the **Add to Obtainium** link above instead. Skip that import if you already track Pocket Orange. You can edit the description under **Pocket Orange → pencil icon → Additional options → About** and select **Utilities** on the details page.

</details>

## Gray-bar setup

Tap the **gray bar** above the D-pad and face buttons in the dashboard illustration, then open **Control**. You can also use L1 / R1 to select it.

**The trade-off** · Full control pauses AYANEO’s shortcut service across the device. Pocket Orange can launch full-screen AYA Space, but it cannot open the original slide-out panel. You can still [switch the D-pad to a joystick](#switch-between-d-pad-and-left-joystick) independently.

| Control tile | What happens |
| --- | --- |
| **AYANEO** | The original tap opens the side panel. A hold opens AYA Space. Leave **Assignment → Original** selected to keep this behavior. |
| **Shared** | Your custom assignment and AYANEO can both respond. The panel may open or AYA Space may interrupt a hold. |
| **Pocket Orange** | Pocket Orange handles gray. AYANEO’s panel and other shortcuts such as Back on button 2 may be unavailable. |

**Prevent gray-bar flash** only pauses AYANEO shortcuts while editing. They return when you leave the editor unless you also enable full control.

### Give Pocket Orange control everywhere

1. Open **Gray bar → Control**. If prompted, follow the pairing guide below. Pairing enables editor-only flash prevention. Taking control requires separate confirmation.
2. Select **Take control of gray bar**. Read the warning and confirm. **This pauses AYANEO’s shortcut service across the device.** Its slide-out panel and other custom shortcuts, including Back on button 2, may be unavailable. The service can remain paused across restarts.
3. A saved gray assignment stays in effect. If gray was on Original, a tap now opens full-screen AYA Space and a hold sends left Ctrl. This temporary layout leaves your saved mapping untouched. To customize it, select **Gray bar → Control → Assignment → Tap and hold**, or edit the **Tap** and **Hold** tiles directly. Choose **Save** and test outside the editor.
4. To undo, choose **Gray bar → Control → Restore AYANEO shortcuts**. This restores the service and keeps your saved custom assignments. Choose **Gray bar → Control → Assignment → Original** for stock gray behavior. If editor-only flash prevention is enabled, leave the dashboard to test the restored panel.

**Restore AYANEO shortcuts before uninstalling or force-stopping Pocket Orange.** If interrupted, enable AYAHome in Android Accessibility. Turning off Remapping also ends full gray control. If you kept a custom gray assignment, AYANEO may respond alongside it once restored.

<details>
<summary><strong>Pair on the handheld and restore AYAHome</strong></summary>

1. Connect to trusted Wi-Fi. Enable Developer options if needed by tapping Build number seven times in About device.
2. Choose **Pair on this device**. Android opens Developer options. Turn on **Wireless debugging** and tap its name.
3. Choose **Pair device with pairing code**. Enter the six digits on the Pocket Orange keypad beside Android’s dialog. Each key lights up and the last digit appears briefly. Use **⌫** to correct a mistake, then tap **Pair**. If pairing fails, tap **Retry**, dismiss any old code and choose **Pair device with pairing code** again. The keypad appears during this setup only. The app does not read the code from the screen.
4. After success, forget the temporary PocketOrange pairing in Android and turn off Wireless debugging. Return to **Gray bar → Control** to review your options.

Only grant this if you trust the APK. The grant allows broad changes to Android secure settings. Pocket Orange uses it to temporarily remove the AYAHome button service from the enabled accessibility list and restore it. Turning the feature off stops the changes but leaves the permission granted. If interrupted, reopen Pocket Orange or re-enable AYAHome in Accessibility. Exit the editor before uninstalling or force-stopping the app.

</details>

## Switch between D-pad and left joystick

This feature works independently of gray-bar control. Tap the illustrated **D-pad** on the dashboard or cycle to it with L1 / R1. A checkmark shows which mode is active.

1. Select the other mode. On first use, enable **Pocket Orange D-pad** in Android Accessibility. Leave its floating shortcut off. This helper is separate from the main button service.
2. Return to the dashboard and select **D-pad** or **Left joystick**. AYANEO Handheld Settings appears briefly. Wait for Pocket Orange to return before touching the controls.
3. To use a physical button, select a button, open its **Tap** or **Hold** picker, choose **D-pad / joystick** and tap **Save**. For orange, this is under **Other apps** with Smart Mode on. Switching briefly leaves your current app, so pause gameplay first.
4. Select the previous mode to switch back. To stop using this feature, choose your preferred mode and disable **Pocket Orange D-pad** in Accessibility.

Tested on Pocket Block with AYAHome 1.0.122. Firmware changes can affect this shortcut. The manual path is **AYANEO Handheld Settings → Controller → Custom Button → D-Pad**.

## Access and privacy

**Pocket Orange D-pad** is optional. Android grants this helper screen-reading and gesture access. During a requested switch, it looks for AYANEO’s controller settings, selects the other mode and closes the settings screen it opened. It does not record screen contents. [Helper source](PadHelper.java)

**Modify system settings** is optional for brightness controls. Pocket Orange uses this access to adjust screen brightness. You can revoke it in Android Settings under **Special app access → Modify system settings → Pocket Orange**.

Accessibility identifies the active app and handles button presses. The keyboard sends your hotkey, then switches back to Gboard. Pocket Orange stores mappings on the handheld and keeps no keystroke log. Wireless debugging is only needed for the optional gray-bar setup.

Update checks contact GitHub over HTTPS for the latest release tag. GitHub receives your IP address and a generic PocketOrange user agent. Version comparison happens on your device. The check sends no mappings or installed app list and never downloads or installs an APK automatically.

<details>
<summary><strong>How input and local pairing work</strong></summary>

[Button handler](Orange.java) · [Keyboard code](Keys.java)

Android accessibility lets Pocket Orange receive window changes and filter hardware keys across apps. It checks GPIO keys 752, 753 and 754 and controller Mode 316. Other inputs pass through. The keyboard sends the chosen key through Android’s input connection. It uses the built-in controller ID when available so compatible apps can pair it with other buttons. RetroArch receives keyboard outputs through the virtual keyboard ID. Gamepad outputs use the controller ID when available.

Pocket Orange switches away from Gboard only for hotkey presses. It requests Gboard again on release, app change or a 60-second safety timeout. A short tap can finish just after release. The on-device pairing flow uses Android network discovery and connects to the local debugging service on 127.0.0.1. The temporary key is held in a separate setup process. The only command requests the secure settings permission for Pocket Orange itself. There is no keystroke log. The app saves your button assignments, output key, remapping and Smart Mode settings, and selected package names locally. It uses window changes to identify the current app. If the current app is unknown in Smart Mode, orange uses the outside-app mapping.

</details>

<details>
<summary><strong>Troubleshooting and removal</strong></summary>

* **Floating button on the screen?** Open **Android Settings → Accessibility → Pocket Orange**. Turn off **Pocket Orange shortcut** and leave **Use Pocket Orange** on. The physical button will still work.
* If the icon is missing after an upgrade, restart the AYANEO Home launcher or reboot the handheld to refresh its app list.
* If Android setup is incomplete, check both services and select Gboard. After reboot, unlock Android first.
* If the keyboard gets stuck, use **Switch keyboard** to choose Gboard. Toggle Pocket Orange’s accessibility service if needed.
* Turning off remapping stops all Pocket Orange actions. Before uninstalling, restore AYANEO shortcuts under **Gray bar → Control**, select Gboard and disable both Pocket Orange accessibility services if enabled. Restore any prior AYANEO or emulator bindings manually.

</details>

<details>
<summary><strong>Build from source and verify the signing certificate</strong></summary>

Use Bash, curl, shasum, JDK 17, zip, unzip, Android SDK Platform 34 and Build Tools 34.0.0. Set JAVA_HOME and ANDROID_HOME, then run `./build.sh`. It prompts for a local signing key password and writes `build/Pocket-Orange.apk`. Use POCKET_KEYSTORE to supply your own keystore. A locally signed build cannot update the published APK unless it uses the same signing key.

Build dependencies are pinned in [dependencies.sh](dependencies.sh). See [third-party notices](third-party/README.txt).

Release signing certificate SHA-256

```
04e00233ba3e243fab8df34dd6b40ad90f4d0392927956c387a7f147002d352c
```

</details>

---

[Report an issue](https://github.com/HyperXcess/pocket-orange/issues) · [Release history](https://github.com/HyperXcess/pocket-orange/releases) · Created by **HyperXcess**
