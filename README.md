# TFC Create Heat Filter

Tiny Forge addon for Minecraft 1.20.1 that exposes TerraFirmaCraft item heat bands as Create Attribute Filter options.

It adds two Create item attributes for TFC heatable items:

- `TFC heat is <band>` for exact heat-band matching.
- `TFC heat is at least <band>` for threshold matching.

Examples of exposed heat bands are `very hot`, `yellow-white`, `white`, and `brilliant white`, using TerraFirmaCraft's own heat labels.

## Requirements

- Minecraft `1.20.1`
- Forge `47.4.13` or newer in the Forge 47 line
- Create `6.0.8` or newer
- TerraFirmaCraft `3.2.21` or newer

Install this mod anywhere the Create Attribute Filter needs to evaluate TFC heat. For a dedicated server, install it on both the server and clients.

## Installation

1. Download `tfc-create-heat-filter-0.1.1.jar` from the latest GitHub release.
2. Close Minecraft.
3. Put the jar in your instance's `mods` folder.
   - CurseForge: right-click the profile, choose **Open Folder**, then open `mods`.
   - Prism Launcher or MultiMC: edit the instance, open the Minecraft folder, then open `mods`.
4. Remove any older `tfc-create-heat-filter-*.jar` from the same `mods` folder.
5. Start the instance again.

## Usage

1. Heat a TFC heatable item, such as an ingot or bloom.
2. Put that heated item into a Create Attribute Filter.
3. Select either the exact heat attribute or the `at least` heat attribute.
4. Put the configured filter on Create logistics that support Attribute Filters, such as funnels, tunnels, or other item filters.

The filter checks the item's current TerraFirmaCraft heat capability when Create evaluates the item, so the match changes as the item heats or cools.

## Building

```powershell
.\gradlew.bat build
```

The built jar is written to `build/libs/`.
