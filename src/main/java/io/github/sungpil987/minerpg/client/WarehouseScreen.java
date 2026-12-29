package io.github.sungpil987.minerpg.client;

import io.github.sungpil987.minerpg.network.*;
import io.github.sungpil987.minerpg.storage.*;
import io.github.sungpil987.minerpg.equipment.GearRarity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public final class WarehouseScreen extends Screen {
    private final Screen parent;
    private int left,top,w,h,page,cat=-1,rare=-1;
    private EditBox search;
    private String query="";
    private List<WarehouseSnapshot.Row> matches=List.of();
    private WarehouseSnapshot last;
    private boolean requested;
    private Button prev,next,deposit;
    public WarehouseScreen(Screen parent){super(tr("title"));this.parent=parent;}
    private static Component tr(String key,Object...args){return Component.translatable("mine_rpg.warehouse."+key,args);}
    @Override protected void init(){
        w=Math.min(400,width-12);h=Math.min(260,height-12);left=(width-w)/2;top=(height-h)/2;
        if(w<248||h<190){addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->onClose()).bounds((width-70)/2,height-24,70,20).build());return;}
        search=addRenderableWidget(new EditBox(font,left+8,top+28,w-100,20,tr("search")));
        search.setMaxLength(80);search.setValue(query);search.setHint(tr("search"));
        search.setResponder(s->{query=s;page=0;filter();});
        addRenderableWidget(Button.builder(tr("refresh"),b->refresh()).bounds(left+w-86,top+28,78,20).build());
        int cw=(w-22)/2;
        addRenderableWidget(Button.builder(categoryLabel(),b->{cat=(cat+2)%7-1;page=0;b.setMessage(categoryLabel());filter();}).bounds(left+8,top+52,cw,20).build());
        addRenderableWidget(Button.builder(rarityLabel(),b->{rare=(rare+2)%8-1;page=0;b.setMessage(rarityLabel());filter();}).bounds(left+14+cw,top+52,cw,20).build());
        prev=addRenderableWidget(Button.builder(Component.literal("<"),b->{page=Math.max(0,page-1);}).bounds(left+8,top+h-25,24,20).build());
        next=addRenderableWidget(Button.builder(Component.literal(">"),b->{page=Math.min(maxPage(),page+1);}).bounds(left+36,top+h-25,24,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->onClose()).bounds(left+w-78,top+h-25,70,20).build());
        deposit=addRenderableWidget(Button.builder(tr("deposit"),b->{
            var s=ClientWarehouse.get();
            if(minecraft==null||minecraft.player==null||s==null||s.token()==0||s.positions().isEmpty())return;
            var held=minecraft.player.getMainHandItem();
            if(held.isEmpty()||io.github.sungpil987.minerpg.inventory.ItemLocks.locked(held))return;
            minecraft.setScreen(new WarehouseTransferScreen(this,s,true,0,held.getCount(),held.getHoverName().getString()));
        }).bounds(left+65,top+h-25,100,20).build());
        if(!requested){requested=true;refresh();}else filter();
    }
    public void awaitTransfer(){last=null;matches=List.of();page=0;}
    private void refresh(){ClientWarehouse.clear();last=null;matches=List.of();page=0;GrowthNetwork.request(GrowthRequest.WAREHOUSE,0);}
    private Component categoryLabel(){return cat<0?tr("all_categories"):tr("cat."+cat);}
    private Component rarityLabel(){return rare<0?tr("all_rarities"):Component.translatable(GearRarity.values()[rare].key());}
    private String displayName(WarehouseSnapshot.Row row){
        if(!row.customName().isEmpty())return row.customName();
        return new ItemStack(BuiltInRegistries.ITEM.get(row.item())).getHoverName().getString();
    }
    private void filter(){
        var s=ClientWarehouse.get();last=s;
        matches=s==null?List.of():s.rows().stream().filter(row->row.matches(query,displayName(row),cat,rare)).toList();
        page=Math.min(page,maxPage());
    }
    private int rowsPerPage(){return Math.max(1,(h-116)/25);}
    private int maxPage(){return Math.max(0,(matches.size()-1)/rowsPerPage());}
    @Override public void tick(){
        if(last!=ClientWarehouse.get())filter();
        if(prev!=null)prev.active=page>0;
        if(next!=null)next.active=page<maxPage();
        if(deposit!=null){var s=ClientWarehouse.get();deposit.active=s!=null&&s.token()>0&&!s.positions().isEmpty()&&minecraft!=null&&minecraft.player!=null&&!minecraft.player.getMainHandItem().isEmpty()&&!io.github.sungpil987.minerpg.inventory.ItemLocks.locked(minecraft.player.getMainHandItem());}
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        renderBackground(g);
        if(w<248||h<190){g.drawCenteredString(font,Component.translatable("mine_rpg.ui.small_screen"),width/2,height/2,RpgPalette.TEXT);super.render(g,mouseX,mouseY,partial);return;}
        RpgPalette.panel(g,left,top,w,h);
        g.drawCenteredString(font,title,width/2,top+9,RpgPalette.GOLD);
        var s=ClientWarehouse.get();
        String state=s==null?tr("waiting").getString():s.status()!=WarehouseSnapshot.OK?tr(s.status()==WarehouseSnapshot.BUSY?"busy":"denied").getString():
            tr("summary",s.containers(),matches.size(),s.rows().size()).getString()+(s.truncated()?" "+tr("limited").getString():"");
        g.drawString(font,font.plainSubstrByWidth(state,w-16),left+8,top+77,RpgPalette.MUTED);
        int start=page*rowsPerPage(),end=Math.min(matches.size(),start+rowsPerPage());
        for(int i=start;i<end;i++){
            var row=matches.get(i);int y=top+91+(i-start)*25;
            g.fill(left+8,y,left+w-8,y+24,mouseX>=left+8&&mouseX<left+w-8&&mouseY>=y&&mouseY<y+24?0xFF514333:RpgPalette.PANEL);
            var stack=new ItemStack(BuiltInRegistries.ITEM.get(row.item()));
            g.renderItem(stack,left+11,y+3);
            int color=GearRarity.values()[row.rarity()].color().getColor()==null?RpgPalette.TEXT:
                0xFF000000|GearRarity.values()[row.rarity()].color().getColor();
            String line=displayName(row)+" ×"+row.count()+(row.locked()?" [L]":"");
            g.drawString(font,font.plainSubstrByWidth(line,w-46),left+33,y+3,color);
            var pos=row.pos();
            g.drawString(font,tr("location",pos.getX(),pos.getY(),pos.getZ(),row.slot()+1),left+33,y+14,RpgPalette.MUTED);
        }
        g.drawString(font,Component.literal((page+1)+"/"+(maxPage()+1)),left+w-42,top+9,RpgPalette.MUTED);
        super.render(g,mouseX,mouseY,partial);
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(button==0&&w>=248&&h>=190&&mx>=left+8&&mx<left+w-8&&my>=top+91&&my<top+91+rowsPerPage()*25){
            int i=page*rowsPerPage()+(int)(my-top-91)/25;
            var s=ClientWarehouse.get();
            if(i<matches.size()&&s!=null&&s==last&&s.token()>0&&minecraft!=null){
                var row=matches.get(i);int index=s.rows().indexOf(row);
                if(index>=0&&!row.locked()){minecraft.setScreen(new WarehouseTransferScreen(this,s,false,index,row.count(),displayName(row)));return true;}
            }
        }
        return super.mouseClicked(mx,my,button);
    }
    @Override public void onClose(){ClientWarehouse.clear();if(minecraft!=null)minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
