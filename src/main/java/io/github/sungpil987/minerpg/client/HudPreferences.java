package io.github.sungpil987.minerpg.client;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import java.io.IOException;
import java.nio.file.*;
import java.util.Properties;

/** Client-only preferences. Atomic replacement where supported; never edits world saves. */
public final class HudPreferences {
    private static final Logger LOG=LogUtils.getLogger();
    private static HudOptions current;
    private static boolean unsupported;
    private HudPreferences(){}
    private static Path path(){return Minecraft.getInstance().gameDirectory.toPath().resolve("config/mine_rpg-hud.properties");}
    public static HudOptions get(){
        if(current!=null)return current;
        current=HudOptions.DEFAULT;
        Path file=path();
        if(Files.exists(file)) try(var in=Files.newInputStream(file)){
            Properties p=new Properties(); p.load(in);
            if(!"1".equals(p.getProperty("version","1"))) unsupported=true;
            else current=HudOptions.decode(p);
        }catch(IOException|IllegalArgumentException ex){LOG.warn("Could not read RPG HUD preferences",ex);}
        return current;
    }
    public static boolean save(HudOptions next){
        get();
        if(unsupported){LOG.warn("Future RPG HUD preferences version; preserving file");return false;}
        Path file=path(),temp=null;
        try{
            Files.createDirectories(file.getParent());
            temp=Files.createTempFile(file.getParent(),"mine_rpg-hud-",".tmp");
            try(var out=Files.newOutputStream(temp)){next.encode().store(out,"Mine RPG HUD preferences");}
            try{Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(AtomicMoveNotSupportedException ex){Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING);}
            current=next;return true;
        }catch(IOException|SecurityException ex){LOG.warn("Could not save RPG HUD preferences",ex);return false;}
        finally{if(temp!=null)try{Files.deleteIfExists(temp);}catch(IOException ignored){}}
    }
}
