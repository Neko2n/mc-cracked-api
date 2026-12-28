package nekotune.minecraft.cracked_api.common.server.service;

import net.minecraft.world.level.chunk.ChunkAccess;

public interface IChunkAware {

    public void onChunkLoad(final ChunkAccess chunk);
    
    public void onChunkUnload(final ChunkAccess chunk);
}
