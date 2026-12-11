package com.bettercontent.bettercompatfixes.client.tooltip;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "better_compat_fixes", value = Dist.CLIENT)
public final class ToolTooltipClientEvents {
    private ToolTooltipClientEvents() {}
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void gather(RenderTooltipEvent.GatherComponents event) {
        if (!ToolTooltipOwner.owns(event.getItemStack())) return;
        int width = Math.max(40, Math.min(300, event.getScreenWidth() - 24));
        if (event.getMaxWidth() > 0) width = Math.min(width, event.getMaxWidth());
        event.setMaxWidth(width);
    }
}
