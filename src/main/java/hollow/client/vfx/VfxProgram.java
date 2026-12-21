package hollow.client.vfx;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.*;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.*;
import org.lwjgl.opengl.GLContext;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL20.*;

/** One resource pair per effect, owned and used only on the client render thread. */
public final class VfxProgram implements IResourceManagerReloadListener, AutoCloseable {
    private static final Logger LOG=LogManager.getLogger("ProjectHollow/VFX");
    private final ResourceLocation vertex,fragment;
    private final Map<String,Integer> uniforms=new HashMap<>();
    private int program;
    private boolean failed;

    public VfxProgram(String name){
        vertex=new ResourceLocation("projecthollow","shaders/"+name+".vert");
        fragment=new ResourceLocation("projecthollow","shaders/"+name+".frag");
    }

    public static boolean supported(){return GLContext.getCapabilities().OpenGL21;}

    private int compile(ResourceLocation path,int stage)throws IOException{
        StringBuilder source=new StringBuilder();
        try(IResource resource=Minecraft.getMinecraft().getResourceManager().getResource(path);
            BufferedReader in=new BufferedReader(new InputStreamReader(resource.getInputStream(),StandardCharsets.UTF_8))){
            String line;
            while((line=in.readLine())!=null)source.append(line).append('\n');
        }
        int shader=glCreateShader(stage);
        if(shader==0)throw new IOException("Cannot allocate "+path);
        try{
            glShaderSource(shader,source);
            glCompileShader(shader);
            if(glGetShaderi(shader,GL_COMPILE_STATUS)==GL_FALSE)
                throw new IOException(path+" compile failed: "+glGetShaderInfoLog(shader,16384));
            return shader;
        }catch(IOException|RuntimeException ex){
            glDeleteShader(shader);
            throw ex;
        }
    }

    boolean ready(){
        if(failed||!supported())return false;
        if(program!=0)return true;
        int vs=0,fs=0,id=0;
        try{
            vs=compile(vertex,GL_VERTEX_SHADER);
            fs=compile(fragment,GL_FRAGMENT_SHADER);
            id=glCreateProgram();
            if(id==0)throw new IOException("Cannot allocate program");
            glAttachShader(id,vs);
            glAttachShader(id,fs);
            glLinkProgram(id);
            if(glGetProgrami(id,GL_LINK_STATUS)==GL_FALSE)
                throw new IOException("Link failed: "+glGetProgramInfoLog(id,16384));
            glDetachShader(id,vs);
            glDetachShader(id,fs);
            program=id;
            LOG.info("Linked {} and {}",vertex,fragment);
            return true;
        }catch(IOException|RuntimeException ex){
            failed=true;
            LOG.warn("Using fixed pipeline until reload for "+vertex+" and "+fragment,ex);
            return false;
        }finally{
            if(id!=0&&program!=id)glDeleteProgram(id);
            if(vs!=0)glDeleteShader(vs);
            if(fs!=0)glDeleteShader(fs);
        }
    }

    void bind(){glUseProgram(program);}
    private int location(String name){
        return uniforms.computeIfAbsent(name,key->glGetUniformLocation(program,key));
    }
    // Set uniforms inside the pass, before glBegin. Missing optional uniforms have location -1.
    public void scalar(String name,float value){glUniform1f(location(name),value);}
    public void integer(String name,int value){glUniform1i(location(name),value);}
    public void vector(String name,float x,float y,float z,float w){glUniform4f(location(name),x,y,z,w);}

    @Override public void onResourceManagerReload(IResourceManager manager){close();}
    @Override public void close(){
        if(program!=0)glDeleteProgram(program);
        program=0;
        failed=false;
        uniforms.clear();
    }
}
