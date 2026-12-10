Advancement Weather Tracker update patch (version 1.0.4)

This package contains replacement source files for the existing project.
Copy the included src/ folder into the root of your project and allow it to overwrite
those matching Java files. Replace gradle.properties with the included version, or
change only mod_version from 1.0.3 to 1.0.4 in your existing file.

Changes in this patch (includes the prior 1.0.2 updates):
- Thunderstorm popup is centered horizontally and vertically on the screen.
- Popup background color and opacity are configurable independently from the normal HUD.
- Popup border can be enabled/disabled, with a configurable border color.
- Existing pulse-border behavior remains available.
- Prefixes always have a single separating space before their labels, even when a
  prefix is configured without a trailing space.
- New Cloth Config toggle: HUD Content > Show prefixes.
- New General toggle: Only show HUD during thunderstorms. When enabled, the persistent
  weather panel is hidden during clear weather and ordinary rain. In dimensions without
  local weather (such as the Nether or End), the panel follows the last Overworld thunder
  state observed by this client. The separate thunderstorm alert popup is unaffected.

After applying, run: gradle --no-daemon --no-configuration-cache clean build

Note: GitHub direct-write permission was denied by the connected integration, so this
patch has not been committed to the GitHub repository. The source edits have not been
compiled in this runtime; build it with the project's existing GitHub Actions workflow
(or locally) before installing the resulting JAR.

- When "Show prefixes" is disabled, all HUD text rows are horizontally centered
  within the panel. This prevents short weather values (such as Clear or Rain)
  from looking offset when the panel is wider than the text.

This is an incremental update to the 1.0.3 patch and includes the same config and
renderer features from that patch. The HUD panel's width calculation and padding
are unchanged; only text alignment changes while prefixes are disabled.
