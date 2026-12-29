package io.github.sungpil987.minerpg.client;

import io.github.sungpil987.minerpg.network.GrowthNetwork;
import io.github.sungpil987.minerpg.storage.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class WarehouseTransferScreen extends Screen{
    private final WarehouseScreen parent;
    private final WarehouseSnapshot snapshot;
    private final boolean deposit;
    private final int max;
    private final String name;
    private int index;
    private EditBox amount;
    private Button submit;
    public WarehouseTransferScreen(WarehouseScreen parent,WarehouseSnapshot snapshot,boolean deposit,int index,int max,String name){
        super(tr(deposit?"deposit":"withdraw"));this.parent=parent;this.snapshot=snapshot;this.deposit=deposit;this.index=index;this.max=Math.min(64,max);this.name=name;
    }
    private static Component tr(String key,Object...args){return Component.translatable("mine_rpg.warehouse."+key,args);}
    private int number(){try{return Integer.parseInt(amount.getValue());}catch(NumberFormatException ex){return 0;}}
    private Component destination(){var pos=snapshot.positions().get(index);return Component.literal("XYZ: "+pos.getX()+", "+pos.getY()+", "+pos.getZ());}
    @Override protected void init(){
        int x=width/2-110,y=height/2-70;
        if(deposit)addRenderableWidget(Button.builder(destination(),b->{index=(index+1)%snapshot.positions().size();b.setMessage(destination());}).bounds(x,y+36,220,20).build());
        amount=addRenderableWidget(new EditBox(font,x,y+65,100,20,tr("amount")));amount.setMaxLength(2);amount.setValue(Integer.toString(max));amount.setFilter(s->s.matches("[0-9]{0,2}"));
        addRenderableWidget(Button.builder(Component.literal("1"),b->amount.setValue("1")).bounds(x+105,y+65,50,20).build());
        addRenderableWidget(Button.builder(tr("all"),b->amount.setValue(Integer.toString(max))).bounds(x+160,y+65,60,20).build());
        submit=addRenderableWidget(Button.builder(title,b->{
            int n=number();if(n<1||n>max)return;
            ClientWarehouse.clear();parent.awaitTransfer();
            GrowthNetwork.CHANNEL.sendToServer(new TransferRequest(snapshot.token(),deposit,index,n));
            if(minecraft!=null)minecraft.setScreen(parent);
        }).bounds(x,y+100,105,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"),b->onClose()).bounds(x+115,y+100,105,20).build());
    }
    @Override public void tick(){if(submit!=null)submit.active=number()>0&&number()<=max&&ClientWarehouse.get()==snapshot;}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);int x=width/2-118,y=height/2-78;
        RpgPalette.panel(g,x,y,236,148);
        g.drawCenteredString(font,title,width/2,y+10,RpgPalette.GOLD);
        g.drawCenteredString(font,font.plainSubstrByWidth(name,220),width/2,y+27,RpgPalette.TEXT);
        super.render(g,mx,my,partial);
    }
    @Override public void onClose(){if(minecraft!=null)minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
