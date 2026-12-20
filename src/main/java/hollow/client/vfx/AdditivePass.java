package hollow.client.vfx;

import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL20.*;

/** Compatibility-profile, untextured model-space pass. Never enter inside glBegin. */
public final class AdditivePass {
    private AdditivePass(){}
    public enum Path { SHADER, FIXED, SKIPPED }
    public interface Draw { void render(VfxProgram active); }

    public static Path draw(VfxProgram effect, boolean enabled, Draw draw){
        ContextCapabilities caps=GLContext.getCapabilities();
        if(caps.OpenGL20){
            if(glGetInteger(GL_CURRENT_PROGRAM)!=0)return Path.SKIPPED;
        }else if(caps.GL_ARB_shader_objects)return Path.SKIPPED;
        if(!caps.OpenGL13&&!caps.GL_ARB_multitexture)return Path.SKIPPED;
        int unit=glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int mode=glGetInteger(GL_MATRIX_MODE);
        boolean shader=enabled&&effect.ready();
        glPushAttrib(GL_ENABLE_BIT|GL_LIGHTING_BIT|GL_COLOR_BUFFER_BIT|GL_DEPTH_BUFFER_BIT|GL_CURRENT_BIT|GL_TEXTURE_BIT);
        glMatrixMode(GL_MODELVIEW);
        glPushMatrix();
        try{
            // Raw GL only. Minecraft's cached state remains untouched across the scope.
            OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
            glDisable(GL_TEXTURE_2D);
            OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
            glDisable(GL_TEXTURE_2D);
            glDisable(GL_LIGHTING);
            glShadeModel(GL_SMOOTH);
            glDisable(GL_ALPHA_TEST);
            glDisable(GL_CULL_FACE);
            glEnable(GL_BLEND);
            glBlendFunc(GL_SRC_ALPHA,GL_ONE);
            glDepthMask(false);
            if(shader)effect.bind();
            draw.render(shader?effect:null);
            return shader?Path.SHADER:Path.FIXED;
        }finally{
            if(shader)glUseProgram(0);
            glMatrixMode(GL_MODELVIEW);
            glPopMatrix();
            glMatrixMode(mode);
            glPopAttrib();
            OpenGlHelper.setActiveTexture(unit);
        }
    }
}
