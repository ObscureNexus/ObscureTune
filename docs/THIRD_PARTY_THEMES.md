# Third-party colour themes

The colour values of these themes were taken from the VS Code themes below. Only colours are used, no code. Every project below is MIT-licensed except Remedy (BSD-3-Clause) and JellyFish (Apache-2.0); the licence texts are in `docs/licenses/`.

| Theme | Source | Copyright |
| --- | --- | --- |
| GitHub Dark / Light | https://github.com/primer/github-vscode-theme @ `738b0ac78f6a` | (c) 2020 Primer, MIT ([licence](licenses/github-vscode-theme-LICENSE.txt)) |
| Gruvbox Material Dark / Light | https://github.com/sainnhe/gruvbox-material-vscode @ `91ff2deaecd2` | (c) 2020 sainnhe, MIT ([licence](licenses/gruvbox-material-vscode-LICENSE.txt)) |
| Tokyo Night / Tokyo Night Light | https://github.com/enkia/tokyo-night-vscode-theme @ `7c0f11eaef32` | (c) 2018-present Enkia, MIT ([licence](licenses/tokyo-night-vscode-theme-LICENSE.txt)) |
| Dracula | https://github.com/dracula/visual-studio-code @ `b50e62e32090` | (c) 2016 Dracula Theme, MIT ([licence](licenses/dracula-visual-studio-code-LICENSE.txt)) |
| fairyfloss | https://github.com/nopjmp/vscode-fairyfloss @ `1c39bfd4a2c7` (port of https://github.com/sailorhg/fairyfloss) | (c) 2017 nopjmp, MIT ([licence](licenses/vscode-fairyfloss-LICENSE.txt)). The original palette by sailorhg has no licence file in its repository; only the MIT-licensed port is relied on here |
| Dark Magic Light | https://github.com/Dark-Magic-Studios/dark-magic-themes @ `e528e36d8f26` | (c) 2022 Dark Magic Studios, MIT ([licence](licenses/dark-magic-themes-LICENSE.txt)) |
| Remedy Bright (Straight) | https://github.com/robertrossmann/vscode-remedy @ `f0509b8f5fa3` | (c) 2019 Robert Rossmann, BSD-3-Clause ([licence](licenses/vscode-remedy-LICENSE.txt)) |
| Amethyst Light | https://github.com/eamodio/vscode-amethyst-theme @ `4221a2071beb` | (c) 2017-2024 Eric Amodio, MIT ([licence](licenses/vscode-amethyst-theme-LICENSE.txt)) |
| Snazzy Light | https://github.com/loilo/vscode-snazzy-light @ `84f38e935ec0` | (c) 2020 Florian Reuschel, MIT ([licence](licenses/vscode-snazzy-light-LICENSE.txt)) |
| Midnight Synth | https://github.com/emkelley/midnight-synth @ `dae309cc7ca4` | (c) 2024 Eric Kelley, MIT ([licence](licenses/midnight-synth-LICENSE.txt)) |
| Vue High Contrast | https://github.com/mariorodeghiero/vue-theme-vscode @ `87fe74cabe5e` | (c) 2018 Mário Antônio do Amaral Rodeghiero, MIT ([licence](licenses/vue-theme-vscode-LICENSE.txt)) |
| JellyFish | https://github.com/pawelborkar/vscode-jellyfish @ `2f1a271760d2` | (c) 2021-23 Pawel Borkar, Apache-2.0 ([licence](licenses/vscode-jellyfish-LICENSE.txt)) |
| Night Owl | https://github.com/sdras/night-owl-vscode-theme @ `cc291eba7976` | (c) 2018 Sarah Drasner, MIT ([licence](licenses/night-owl-vscode-theme-LICENSE.txt)) |
| Tokyo Night Light Frameless | https://github.com/magdalenalipka/tokyo-night-frameless @ `81f4ea1af86f` | (c) 2021 Magdalena Lipka, MIT ([licence](licenses/tokyo-night-frameless-LICENSE.txt)) |
| Ayu Dark | https://github.com/ayu-theme/vscode-ayu @ `605c9c850468` | (c) 2016 Ike Kurghinyan, MIT ([licence](licenses/vscode-ayu-LICENSE.txt)) |

The first five revisions were read on 6 December 2026, the others on 18 December 2026 (the layer steps of Tokyo Night Light Frameless are own tints of its single canvas colour). Only the colours were used; the VS Code theme files were not copied. Remedy generates its colours in code, so its values come from the iTerm2 export of the Bright theme in the same repository. Kawaii (dark and light) uses an own palette of pink and plum tones chosen for this app. Pink Bow uses the Material pink ramp (Material Design colours such as `#E91E63` and `#F48FB1`), the same ramp the Hello Kitty VS Code theme (https://github.com/oguzhan18/hello-kitty-vscode-theme, no licence file) is built on; no theme file was copied. It has a neutral name because "Hello Kitty" is a Sanrio trademark.

GitHub colours are from the public Primer palette, not read from the theme files. Tokens live in `androidApp/.../ui/theme/AhuTheme.kt`.

Midnight Synth is the default theme. Its pink accent (`#FF7EDB`) is replaced with the app's green (`#2AFF87`).

## Contrast adjustments

To keep text readable (WCAG AA, 4.5:1) the accent, second colour and error colour of Snazzy Light and Dark Magic Light, the accent of Remedy Bright, the colours of the layers and secondary text of several of these themes (which have no matching VS Code value), the secondary text of Gruvbox Material light and Tokyo Night light and the text on the accent of Gruvbox Material light were darkened or lightened slightly from the original VS Code values. A unit test (`AhuThemeContrastTest`) checks the text, accent and error colours of every flat theme.
