package check;
import net.minecraft.world.WorldServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.init.Blocks;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.storage.ThreadedFileIOBase;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
@Mod(modid="reloadcontrol",name="Reload control",version="1")
public class Reload {
    @Mod.EventHandler public void start(FMLServerStartedEvent event)throws Exception{
        WorldServer w=FMLCommonHandler.instance().getMinecraftServerInstance().getWorld(0);
        for(int pass=0;pass<2;pass++){
            int lost=0,unloaded=0;
            for(int j=0;j<32;j++){
                BlockPos p=new BlockPos(4008+(pass*32+j)*16,7,4008);
                Chunk c=w.getChunk(p);
                w.setBlockState(p,Blocks.CHEST.getDefaultState(),18);
                if(w.getTileEntity(p)==null)throw new AssertionError();
                w.getChunkProvider().queueUnload(c);
                w.getChunkProvider().tick();
                if(w.isBlockLoaded(p))continue;
                unloaded++;
                if(pass==1)ThreadedFileIOBase.getThreadedIOInstance().waitForFinish();
                if(w.getChunk(p).getBlockState(p).getBlock()!=Blocks.CHEST)lost++;
            }
            System.out.println("RELOAD wait="+pass+" lost="+lost+" unloaded="+unloaded);
        }
    }
}
