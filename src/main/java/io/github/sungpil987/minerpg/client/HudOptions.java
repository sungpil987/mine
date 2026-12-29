package io.github.sungpil987.minerpg.client;

import java.util.Properties;

/** Pure, bounded HUD preferences and geometry; independent of world data. */
public record HudOptions(boolean enabled, int xPercent, int yPercent, int scale, int opacity, int fields) {
    public static final int IDENTITY=1, HEALTH=2, XP=4, MANA=8, SKILL=16, ALL=31;
    public static final int WIDTH=164;
    public static final HudOptions DEFAULT=new HudOptions(true,0,0,100,90,ALL);
    public HudOptions {
        xPercent=clamp(xPercent,0,100); yPercent=clamp(yPercent,0,100);
        scale=clamp(scale,60,150); opacity=clamp(opacity,25,100); fields &= ALL;
    }
    private static int clamp(int n,int min,int max){ return Math.max(min,Math.min(max,n)); }
    public boolean has(int flag){ return (fields & flag)!=0; }
    public HudOptions toggle(int flag){ return new HudOptions(enabled,xPercent,yPercent,scale,opacity,fields ^ (flag & ALL)); }
    public HudOptions withEnabled(boolean value){return new HudOptions(value,xPercent,yPercent,scale,opacity,fields);}
    public HudOptions with(int index,int value){
        return switch(index){
            case 0 -> new HudOptions(enabled,value,yPercent,scale,opacity,fields);
            case 1 -> new HudOptions(enabled,xPercent,value,scale,opacity,fields);
            case 2 -> new HudOptions(enabled,xPercent,yPercent,value,opacity,fields);
            case 3 -> new HudOptions(enabled,xPercent,yPercent,scale,value,fields);
            default -> throw new IllegalArgumentException("Unknown HUD option");
        };
    }
    public int value(int index){return switch(index){case 0->xPercent;case 1->yPercent;case 2->scale;case 3->opacity;default->throw new IllegalArgumentException();};}
    public int height(){return 10+(has(IDENTITY)?12:0)+(has(HEALTH)?17:0)+(has(XP)?17:0)+(has(MANA)?17:0)+(has(SKILL)?12:0);}
    public record Placement(int x,int y,float scale) {}
    public Placement fit(int screenWidth,int screenHeight){
        int availableWidth=Math.max(1,screenWidth-12), availableHeight=Math.max(1,screenHeight-12);
        float factor=Math.min(scale/100f,Math.min(availableWidth/(float)WIDTH,availableHeight/(float)height()));
        int freeX=Math.max(0,availableWidth-(int)Math.ceil(WIDTH*factor));
        int freeY=Math.max(0,availableHeight-(int)Math.ceil(height()*factor));
        return new Placement(Math.min(6,Math.max(0,screenWidth/2))+Math.round(freeX*xPercent/100f),
            Math.min(6,Math.max(0,screenHeight/2))+Math.round(freeY*yPercent/100f),factor);
    }
    public Properties encode(){
        Properties p=new Properties();
        p.setProperty("version","1"); p.setProperty("enabled",Boolean.toString(enabled));
        p.setProperty("x",Integer.toString(xPercent)); p.setProperty("y",Integer.toString(yPercent));
        p.setProperty("scale",Integer.toString(scale)); p.setProperty("opacity",Integer.toString(opacity));
        p.setProperty("fields",Integer.toString(fields)); return p;
    }
    public static HudOptions decode(Properties p){
        if(!"1".equals(p.getProperty("version","1"))) throw new IllegalArgumentException("Unsupported HUD preferences");
        String enabled=p.getProperty("enabled","true");
        return new HudOptions(!"false".equalsIgnoreCase(enabled),number(p,"x",0),number(p,"y",0),
            number(p,"scale",100),number(p,"opacity",90),number(p,"fields",ALL));
    }
    private static int number(Properties p,String key,int fallback){
        try{return Integer.parseInt(p.getProperty(key,Integer.toString(fallback)));}
        catch(NumberFormatException ex){return fallback;}
    }
}
