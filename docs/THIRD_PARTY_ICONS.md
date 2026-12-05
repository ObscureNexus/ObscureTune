# Third-party icons

ObscureTune can draw its symbols in the style of the IBM Carbon icon set (Settings, Display, *Carbon icons*; on by default, a restart applies a change). The outlines are taken from the npm package `@carbon/icons` 11.93.0 (<https://github.com/carbon-design-system/carbon/tree/main/packages/icons>), which is licensed under the **Apache License 2.0** (copyright IBM Corp.). The licence text ships with the package; the npm metadata names `Apache-2.0`. Only the outlines are used, as vector paths; no code of the package is included.

`scripts/generate_carbon_icons.py` converts the 32 px SVG files into `shared/src/commonMain/kotlin/com/metrolist/shared/ui/icons/CarbonIconData.kt`. Its table maps each Material symbol the app uses to a Carbon icon. Symbols without a match (for example brand logos and song status badges) keep their Material shape, which comes from Google Material Symbols (Apache-2.0).

The file only stores the converted shapes. IBM and Carbon are trademarks of International Business Machines Corporation; this project is not affiliated with or endorsed by IBM.
