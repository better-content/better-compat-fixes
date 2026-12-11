package com.bettercontent.bettercompatfixes.client.tooltip;

import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Loading-time metadata only. No optional/client classes are linked by this plugin. */
public final class ToolTooltipMixinPlugin implements IMixinConfigPlugin {
    private static boolean supported(String id, String version) {
        var mods = FMLLoader.getLoadingModList();
        if (mods == null || mods.getModFileById(id) == null) return false;
        return mods.getModFileById(id).getMods().stream().anyMatch(mod -> id.equals(mod.getModId())
                && (version == null || version.equals(mod.getVersion().toString())));
    }
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        return supported("tconstruct", "3.11.2.166");
    }
    @Override public void onLoad(String packageName) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
