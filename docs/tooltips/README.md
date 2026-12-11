# Assembled TCon hover tooltips

The item, TCon, and installed addons supply the tooltip content. Better Compat Fixes runs the normal item/Forge hover chain on a detached stack so native initialization cannot write to the inventory stack. It preserves the player's actual tooltip flag and the providers' key modes and panels. Loose parts and unrelated items go through the original chain directly.

On ordinary assembled-tool hover, `NativeToolRowsMixin` places the item's native stat rows before its modifiers. For each modifier TCon chooses to show, it groups the native display name with `Modifier.getDescription(tool, entry)`. Those are styled, translatable components from the actual modifier, not strings inferred from the ID or reconstructed from module JSON. Mixed descriptions remain intact even on combat-only equipment. Display previews and station APIs are not reformatted. The layout caps wrapping at 300 GUI pixels, subject to viewport space.

The old catalogue and renderer are **historical test fixtures only**. Do not add runtime descriptors or regenerate prose to match a dependency. If a provider changes its text or resource-pack translation, it owns that change.

## Validation

`ToolTooltipTest` covers the hover boundary and historical comparisons. `TooltipClientSmoke` builds assembled equipment including Stonebound and compares visible descriptions against the native modifier API, checking inventory NBT and both GUI scales. Compiling the fixture is not an in-game pass. Prior client-smoke results for the retired renderer do not certify this path.
