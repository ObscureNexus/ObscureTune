# Third-party colour themes

The colour values of these themes were taken from the VS Code themes below. Only colours are used, no code. Every project below is MIT-licensed; the licence texts are in `docs/licenses/`.

| Theme | Source | Copyright |
| --- | --- | --- |
| GitHub Dark / Light | https://github.com/primer/github-vscode-theme @ `738b0ac78f6a` | (c) 2020 Primer, MIT ([licence](licenses/github-vscode-theme-LICENSE.txt)) |
| Gruvbox Material Dark / Light | https://github.com/sainnhe/gruvbox-material-vscode @ `91ff2deaecd2` | (c) 2020 sainnhe, MIT ([licence](licenses/gruvbox-material-vscode-LICENSE.txt)) |
| Tokyo Night / Tokyo Night Light | https://github.com/enkia/tokyo-night-vscode-theme @ `7c0f11eaef32` | (c) 2018-present Enkia, MIT ([licence](licenses/tokyo-night-vscode-theme-LICENSE.txt)) |
| Dracula | https://github.com/dracula/visual-studio-code @ `b50e62e32090` | (c) 2016 Dracula Theme, MIT ([licence](licenses/dracula-visual-studio-code-LICENSE.txt)) |
| fairyfloss | https://github.com/nopjmp/vscode-fairyfloss @ `1c39bfd4a2c7` (port of https://github.com/sailorhg/fairyfloss) | (c) 2017 nopjmp, MIT ([licence](licenses/vscode-fairyfloss-LICENSE.txt)). The original palette by sailorhg has no licence file in its repository; only the MIT-licensed port is relied on here |

The revisions were read on 6 December 2026. Kawaii (dark and light) uses an own palette of pink and plum tones chosen for this app. Pink Bow uses the Material pink ramp (Material Design colours such as `#E91E63` and `#F48FB1`), the same ramp the Hello Kitty VS Code theme (https://github.com/oguzhan18/hello-kitty-vscode-theme, no licence file) is built on; no theme file was copied. It has a neutral name because "Hello Kitty" is a Sanrio trademark.

GitHub colours are from the public Primer palette, not read from the theme files. Tokens live in `androidApp/.../ui/theme/AhuTheme.kt`.

## Contrast adjustments

To keep text readable (WCAG AA, 4.5:1) the secondary text of Gruvbox Material light and Tokyo Night light and the text on the accent of Gruvbox Material light were darkened or lightened slightly from the original VS Code values. A unit test (`AhuThemeContrastTest`) checks the text, accent and error colours of every flat theme.
