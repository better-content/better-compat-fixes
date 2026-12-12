# Assembled TCon hover tooltips

Better Compat Fixes no longer intercepts assembled-tool hover, adds Shift stats or modifier descriptions, or sets a custom wrap width. Tinkers’ Construct and the other installed providers supply the normal tooltip.

The old catalogue and renderer are historical test fixtures only. `ToolTooltipTest` checks that the production archive contains neither the hover hooks nor the historical catalogue. `TooltipClientSmoke` exercises native hover separately; compiling it is not an in-game pass.
