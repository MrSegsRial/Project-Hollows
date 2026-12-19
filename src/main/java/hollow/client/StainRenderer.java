package hollow.client;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import static org.lwjgl.opengl.GL11.*;

/** Cache tinted baked surfaces by chunk. Tile-only renderers keep their usual appearance. */
final class StainRenderer {
    static class Batch {
        List<BlockPos> points;
        int handle;
        long refresh;
        void release(){if(handle!=0)glDeleteLists(handle,1);handle=0;}
        void bake(World w){
            release();
            handle=glGenLists(1);
            glNewList(handle,GL_COMPILE);
            for(BlockPos p:points)try{
                if(!w.isAreaLoaded(p,1))continue;
                IBlockState s=w.getBlockState(p);
                if(s.getRenderType()!=EnumBlockRenderType.MODEL)continue;
                s=s.getActualState(w,p);
                IBakedModel model=Minecraft.getMinecraft().getBlockRendererDispatcher().getModelForState(s);
                s=s.getBlock().getExtendedState(s,w,p);
                for(int f=-1;f<6;f++){
                    EnumFacing side=f<0?null:EnumFacing.values()[f];
                    if(side!=null&&!s.shouldSideBeRendered(w,p,side))continue;
                    for(BakedQuad q:model.getQuads(s,side,MathHelper.getPositionRandom(p))){
                        int[] v=q.getVertexData();
                        int step=v.length/4;
                        if(step<6||q.getFormat().getUvOffsetById(0)!=16)continue;
                        glBegin(GL_QUADS);
                        for(int j=0;j<4;j++){
                            int i=j*step;
                            float power=((p.toLong()+j+f)&3)==0?1:.48f;
                            glColor4f(.72f*power,.25f*power,1,.73f);
                            glTexCoord2f(Float.intBitsToFloat(v[i+4]),Float.intBitsToFloat(v[i+5]));
                            glVertex3d(p.getX()+(double)Float.intBitsToFloat(v[i]),p.getY()+(double)Float.intBitsToFloat(v[i+1]),p.getZ()+(double)Float.intBitsToFloat(v[i+2]));
                        }
                        glEnd();
                    }
                }
            }catch(RuntimeException incompatible){ /* Unsupported dynamic model. Leave the original visible. */ }
            glEndList();
            refresh=w.getTotalWorldTime()+40;
        }
    }
    final Map<Long,Batch> batches=new HashMap<>();
    void sync(long[] positions){
        Map<Long,List<BlockPos>> next=new HashMap<>();
        for(long raw:positions){
            BlockPos p=BlockPos.fromLong(raw);
            next.computeIfAbsent(ChunkPos.asLong(p.getX()>>4,p.getZ()>>4),k->new ArrayList<>()).add(p);
        }
        batches.entrySet().removeIf(e->{
            if(next.containsKey(e.getKey()))return false;
            e.getValue().release();return true;
        });
        next.forEach((k,v)->{
            Batch b=batches.computeIfAbsent(k,id->new Batch());
            if(!v.equals(b.points)){b.points=v;b.release();}
        });
    }
    void draw(double x,double y,double z){
        if(batches.isEmpty())return;
        Minecraft mc=Minecraft.getMinecraft();
        glPushAttrib(GL_ALL_ATTRIB_BITS);glPushMatrix();
        try{
            glTranslated(-x,-y,-z);
            glEnable(GL_TEXTURE_2D);
            glBindTexture(GL_TEXTURE_2D,mc.getTextureManager().getTexture(TextureMap.LOCATION_BLOCKS_TEXTURE).getGlTextureId());
            glEnable(GL_POLYGON_OFFSET_FILL);glPolygonOffset(-1,-1);
            glDepthMask(false);glEnable(GL_ALPHA_TEST);glAlphaFunc(GL_GREATER,.1f);
            glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);
            int budget=3;
            for(Batch b:batches.values()){
                if(!mc.world.isBlockLoaded(b.points.get(0)))continue;
                if((b.handle==0||mc.world.getTotalWorldTime()>=b.refresh)&&budget-->0)b.bake(mc.world);
                if(b.handle!=0)glCallList(b.handle);
            }
        }finally{glPopMatrix();glPopAttrib();}
    }
}
