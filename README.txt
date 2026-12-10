Advancement Weather Tracker update patch (version 1.0.2)

This package contains replacement source files for the existing project.
Copy the included src/ folder into the root of your project and allow it to overwrite
those matching Java files. Replace gradle.properties with the included version, or
change only mod_version from 1.0.1 to 1.0.2 in your existing file.

Changes:
- Thunderstorm popup is centered horizontally and vertically on the screen.
- Popup background color and opacity are configurable independently from the normal HUD.
- Popup border can be enabled/disabled, with a configurable border color.
- Existing pulse-border behavior remains available.
- Prefixes now always have a single separating space before their labels, even if a
  prefix is configured without a trailing space.
- New Cloth Config toggle: HUD Content > Show prefixes.

After applying, run: gradle --no-daemon --no-configuration-cache clean build

Note: GitHub direct-write permission was denied by the connected integration, so this
patch has not been committed to the GitHub repository. The source edits have not been
compiled in this runtime; build it with the project's existing GitHub Actions workflow
(or locally) before installing the resulting JAR.
