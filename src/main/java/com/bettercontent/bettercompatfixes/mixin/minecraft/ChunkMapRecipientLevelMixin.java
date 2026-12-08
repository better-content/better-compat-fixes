package com.bettercontent.bettercompatfixes.mixin.minecraft;

import com.mojang.logging.LogUtils;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;
import org.apache.commons.lang3.mutable.MutableObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkMap.class)
abstract class ChunkMapRecipientLevelMixin {
    @Unique private static final AtomicBoolean bettercompatfixes$reportedStaleChunk = new AtomicBoolean();

    // C2ME no-tick view distance queues this call with a captured player. A Font can move
    // them before it executes. Vanilla chunk packets have no level ID: the client would
    // decode the old sections using its NEW level's height. Check at send, not enqueue.
    @Inject(method = {"playerLoadedChunk", "m_183760_"}, at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void bettercompatfixes$rejectStaleLevel(ServerPlayer player,
            MutableObject<ClientboundLevelChunkWithLightPacket> packet, LevelChunk chunk, CallbackInfo ci) {
        if (player.serverLevel() == chunk.getLevel()) return;
        if (Boolean.getBoolean("bc.pack_test.debug") && bettercompatfixes$reportedStaleChunk.compareAndSet(false, true)) {
            LogUtils.getLogger().info("Skipped stale queued chunk {} from {} after player entered {}",
                    chunk.getPos(), chunk.getLevel().dimension().location(), player.serverLevel().dimension().location());
        }
        ci.cancel();
    }
}
