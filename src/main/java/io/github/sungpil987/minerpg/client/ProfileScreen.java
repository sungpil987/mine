package io.github.sungpil987.minerpg.client;

import io.github.sungpil987.minerpg.network.*;
import io.github.sungpil987.minerpg.player.*;
import io.github.sungpil987.minerpg.equipment.GearData;
import io.github.sungpil987.minerpg.equipment.GearRarity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import java.util.EnumMap;
import java.util.Locale;

/** Real client-side RPG menu; all character mutations still use validated server requests. */
public final class ProfileScreen extends Screen {
    private enum Page { CHARACTER, STATS, JOBS, SKILLS, GEAR }
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
        EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
    private final EnumMap<Stat, Button> invest = new EnumMap<>(Stat.class);
    private final EnumMap<Job, Button> jobs = new EnumMap<>(Job.class);
    private Page page = Page.CHARACTER;
    private MenuLayout layout;
    private Button cast, lock;
    private int zoom = 32;

    public ProfileScreen() { super(Component.translatable("mine_rpg.ui.menu")); }
    private static Component tr(String key, Object... args) { return Component.translatable("mine_rpg.ui."+key,args); }

    @Override protected void init() { rebuild(); }
    private void rebuild() {
        clearWidgets(); invest.clear(); jobs.clear(); cast = null; lock = null;
        layout = MenuLayout.fit(width,height);
        if (!layout.usable()) {
            addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(Math.max(0,(width-70)/2),Math.max(0,height-24),70,20).build());
            return;
        }
        int x=layout.left(), y=layout.top(), w=layout.width(), body=layout.bodyTop();
        for (Page tab : Page.values()) {
            Button b=addRenderableWidget(Button.builder(tr("tab."+tab.name().toLowerCase(Locale.ROOT)), ignored -> {
                page=tab; rebuild();
            }).bounds(layout.tabX(tab.ordinal()),y+24,layout.tabWidth(),20).build());
            b.active=tab!=page;
        }
        if(page==Page.CHARACTER) {
            addRenderableWidget(Button.builder(Component.translatable("mine_rpg.market.title"),b->GrowthNetwork.request(GrowthRequest.MARKET,0)).bounds(x+8,y+3,72,18).build());
            addRenderableWidget(Button.builder(Component.translatable("mine_rpg.quest.title"),b->{if(minecraft!=null)minecraft.setScreen(new QuestScreen(this));}).bounds(x+w-85,y+3,77,18).build());
            addRenderableWidget(Button.builder(Component.literal("-"), b -> zoom=Math.max(20,zoom-4))
                .bounds(x+12,layout.footerY(),22,20).build());
            addRenderableWidget(Button.builder(Component.literal("+"), b -> zoom=Math.min(44,zoom+4))
                .bounds(x+36,layout.footerY(),22,20).build());
            addRenderableWidget(Button.builder(Component.translatable("mine_rpg.hud.settings"),b->{
                if(minecraft!=null)minecraft.setScreen(new HudSettingsScreen(this));
            }).bounds(x+64,layout.footerY(),88,20).build());
        } else if(page==Page.STATS) {
            int colWidth=(w-24)/2;
            for(Stat stat:Stat.values()) {
                int sx=x+8+(stat.ordinal()%2)*(colWidth+8), sy=body+24+(stat.ordinal()/2)*23;
                Button b=addRenderableWidget(Button.builder(Component.literal("+"), ignored ->
                    GrowthNetwork.request(GrowthRequest.INVEST,stat.ordinal()))
                    .bounds(sx+colWidth-22,sy,22,20).build());
                b.setTooltip(Tooltip.create(Component.translatable(stat.translationKey())));
                invest.put(stat,b);
            }
        } else if(page==Page.JOBS) {
            addRenderableWidget(Button.builder(Component.translatable("mine_rpg.career.title"),b->{
                if(minecraft!=null)minecraft.setScreen(new CareerScreen(this));
            }).bounds(x+10,body+44,w-20,24).build());
        } else if(page==Page.GEAR) {
            addRenderableWidget(Button.builder(Component.translatable("mine_rpg.charm.title"),b->GrowthNetwork.request(GrowthRequest.CHARMS,0)).bounds(x+78,y+3,70,18).build());
            addRenderableWidget(Button.builder(Component.translatable("mine_rpg.upgrade.title"),b->{if(minecraft!=null)minecraft.setScreen(new UpgradeScreen(this));}).bounds(x+8,y+3,65,18).build());
            addRenderableWidget(Button.builder(Component.translatable("mine_rpg.warehouse.title"),b->{
                if(minecraft!=null)minecraft.setScreen(new WarehouseScreen(this));
            }).bounds(x+w-86,y+3,78,18).build());
            addRenderableWidget(Button.builder(Component.translatable("mine_rpg.inventory.sort"),b ->
                GrowthNetwork.request(GrowthRequest.SORT,0)).bounds(x+8,layout.footerY(),76,20).build());
            lock=addRenderableWidget(Button.builder(Component.translatable("mine_rpg.lock.button_on"),b->ClientEvents.toggleHeldLock())
                .bounds(x+88,layout.footerY(),78,20).build());
        } else if(page==Page.SKILLS) {
            var secondary=addRenderableWidget(Button.builder(Component.translatable("mine_rpg.secondary.cast"),b->{if(minecraft!=null){minecraft.setScreen(null);GrowthNetwork.request(GrowthRequest.SECONDARY,0);}}).bounds(x+8,y+3,74,18).build());
            secondary.setTooltip(Tooltip.create(Component.translatable("mine_rpg.secondary.help")));
            addRenderableWidget(Button.builder(Component.translatable("mine_rpg.career.title"),b->{
                if(minecraft!=null)minecraft.setScreen(new CareerScreen(this));
            }).bounds(x+w-93,y+3,85,18).build());
            cast=addRenderableWidget(Button.builder(tr("cast"), b -> {
                if(minecraft!=null && minecraft.player!=null) {
                    minecraft.setScreen(null);
                    GrowthNetwork.request(GrowthRequest.CAST,0);
                }
            }).bounds(x+10,layout.footerY(),100,20).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
            .bounds(x+w-78,layout.footerY(),70,20).build());
        refreshButtons();
    }

    private void confirmJob(Job job) {
        if(minecraft==null) return;
        minecraft.setScreen(new ConfirmScreen(confirmed -> {
            if(minecraft==null) return;
            minecraft.setScreen(this);
            if(confirmed) GrowthNetwork.request(GrowthRequest.CHOOSE,job.ordinal());
        },tr("confirm_job",Component.translatable(job.key())),tr("confirm_job_text")));
    }

    @Override public void tick() { super.tick(); refreshButtons(); }
    private void refreshButtons() {
        GrowthSnapshot s=ClientGrowth.get();
        boolean valid=s!=null && s.writable() && minecraft!=null && minecraft.player!=null
            && !minecraft.player.isCreative() && !minecraft.player.isSpectator() && minecraft.player.isAlive();
        for(var entry:invest.entrySet()) entry.getValue().active=valid && s.statPoints()>0 && s.rank(entry.getKey())<Stat.MAX_RANK;
        for(var entry:jobs.entrySet()) entry.getValue().active=valid && s.job()==Job.NONE && s.level()>=Job.MIN_LEVEL;
        if(lock!=null){
            ItemStack held=minecraft!=null&&minecraft.player!=null?minecraft.player.getMainHandItem():ItemStack.EMPTY;
            lock.active=valid&&!held.isEmpty()&&held.getCount()==1&&held.getMaxStackSize()==1;
            lock.setMessage(Component.translatable(io.github.sungpil987.minerpg.inventory.ItemLocks.locked(held)?"mine_rpg.lock.button_off":"mine_rpg.lock.button_on"));
        }
        if(cast!=null) cast.active=valid && s.job()!=Job.NONE && ClientGrowth.remaining()==0 && s.mana()>=s.job().manaCost();
    }

    private void line(GuiGraphics g, Component value, int x, int y, int max, int color) {
        g.drawString(font,font.plainSubstrByWidth(value.getString(),Math.max(0,max)),x,y,color);
    }
    private void attribute(GuiGraphics g, Attribute a, int x,int y,int max) {
        if(minecraft==null || minecraft.player==null) return;
        var instance=minecraft.player.getAttribute(a);
        if(instance==null) return;
        String value=String.format(Locale.ROOT,"%.2f",instance.getValue());
        line(g,Component.translatable(a.getDescriptionId()).append(": "+value),x,y,max,RpgPalette.TEXT);
    }

    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick) {
        renderBackground(g);
        if(!layout.usable()) {
            g.drawCenteredString(font,tr("small_screen"),width/2,Math.max(4,height/2-8),RpgPalette.TEXT);
            super.render(g,mouseX,mouseY,partialTick); return;
        }
        int x=layout.left(),y=layout.top(),w=layout.width(),body=layout.bodyTop();
        RpgPalette.panel(g,x,y,w,layout.height());
        g.drawCenteredString(font,title,width/2,y+8,RpgPalette.GOLD);
        g.fill(x+8,body-3,x+w-8,body-2,RpgPalette.GOLD);
        GrowthSnapshot s=ClientGrowth.get();
        ItemStack hovered=ItemStack.EMPTY;
        if(s==null || !s.writable()) {
            line(g,tr("waiting"),x+10,body+5,w-20,RpgPalette.TEXT);
        } else if(page==Page.CHARACTER) {
            int modelWidth=Math.min(108,w/3), mx=x+10+modelWidth/2, baseline=layout.footerY()-5;
            g.fill(x+10,body+3,x+10+modelWidth,baseline,RpgPalette.PANEL);
            if(minecraft!=null && minecraft.player!=null) {
                // Vanilla inventory renderer restores player rotations after drawing.
                int size=Math.min(zoom,Math.max(20,(baseline-body-10)/2));
                InventoryScreen.renderEntityInInventoryFollowsMouse(g,mx,baseline-3,size,mx-mouseX,body+38-mouseY,minecraft.player);
            }
            int tx=x+modelWidth+20, tw=x+w-10-tx;
            line(g,tr("level_job",s.level(),Component.translatable(s.job().key())),tx,body+5,tw,RpgPalette.GOLD);
            line(g,tr("experience",s.levelXp(),s.requiredXp()),tx,body+19,tw,RpgPalette.TEXT);
            RpgPalette.bar(g,tx,body+30,tw,6,s.levelXp(),s.requiredXp());
            line(g,tr("mana",s.mana(),s.maxMana()),tx,body+42,tw,RpgPalette.MANA);
            RpgPalette.bar(g,tx,body+53,tw,6,s.mana(),s.maxMana(),RpgPalette.MANA);
            line(g,tr("points",s.statPoints(),s.skillPoints()),tx,body+65,tw,RpgPalette.MUTED);
            attribute(g,Attributes.MAX_HEALTH,tx,body+78,tw);
            attribute(g,Attributes.ATTACK_DAMAGE,tx,body+90,tw);
            attribute(g,Attributes.ARMOR,tx,body+102,tw);
        } else if(page==Page.STATS) {
            line(g,tr("points",s.statPoints(),s.skillPoints()),x+10,body+5,w-20,RpgPalette.GOLD);
            int colWidth=(w-24)/2;
            for(Stat stat:Stat.values()) {
                int sx=x+8+(stat.ordinal()%2)*(colWidth+8),sy=body+30+(stat.ordinal()/2)*23;
                line(g,Component.translatable(stat.translationKey()).append(" "+s.rank(stat)+"/"+Stat.MAX_RANK),
                    sx,sy,colWidth-26,RpgPalette.TEXT);
            }
            int ay=body+97;
            attribute(g,Attributes.ATTACK_SPEED,x+10,ay,colWidth);
            attribute(g,Attributes.MOVEMENT_SPEED,x+14+colWidth,ay,colWidth);
        } else if(page==Page.JOBS) {
            line(g,tr("level_job",s.level(),Component.translatable(s.job().key())),x+10,body+5,w-20,RpgPalette.GOLD);
            line(g,Component.translatable("mine_rpg.career.path",Component.translatable(s.promotion().key())),x+10,body+21,w-20,RpgPalette.TEXT);
        } else if(page==Page.SKILLS) {
            line(g,tr("level_job",s.level(),Component.translatable(s.job().key())),x+10,body+5,w-20,RpgPalette.GOLD);
            if(s.job()==Job.NONE) line(g,tr("choose_first"),x+10,body+22,w-20,RpgPalette.TEXT);
            else {
                var text=Component.translatable(s.job().descriptionKey());
                var lines=font.split(text,w-20);
                int sy=body+20;
                for(var wrapped:lines) {
                    if(sy>body+65) break;
                    g.drawString(font,wrapped,x+10,sy,RpgPalette.TEXT); sy+=11;
                }
                line(g,tr("mana",s.mana(),s.maxMana()),x+10,body+78,w-20,RpgPalette.MANA);
                line(g,tr("cooldown",(ClientGrowth.remaining()+19)/20),x+10,body+91,w-20,RpgPalette.GOLD);
                line(g,tr("skill_aim"),x+10,body+104,w-20,RpgPalette.MUTED);
            }
        } else if(page==Page.GEAR && minecraft!=null && minecraft.player!=null) {
            int colWidth=(w-24)/2;
            for(int i=0;i<SLOTS.length;i++) {
                EquipmentSlot slot=SLOTS[i];
                int sx=x+8+(i%2)*(colWidth+8), sy=body+6+(i/2)*34;
                ItemStack stack=minecraft.player.getItemBySlot(slot);
                GearRarity rarity=GearData.read(stack);
                int border=rarity!=null && rarity.color().getColor()!=null ? 0xFF000000|rarity.color().getColor() : RpgPalette.GOLD;
                g.fill(sx,sy,sx+22,sy+22,border); g.fill(sx+1,sy+1,sx+21,sy+21,RpgPalette.PANEL);
                if(!stack.isEmpty()) { g.renderItem(stack,sx+3,sy+3); g.renderItemDecorations(font,stack,sx+3,sy+3); }
                line(g,tr("slot."+slot.getName()),sx+26,sy+1,colWidth-26,RpgPalette.MUTED);
                line(g,stack.isEmpty()?tr("empty"):stack.getHoverName(),sx+26,sy+12,colWidth-26,RpgPalette.TEXT);
                if(io.github.sungpil987.minerpg.inventory.ItemLocks.locked(stack))
                    g.drawString(font,"L",sx+14,sy+1,RpgPalette.GOLD);
                if(mouseX>=sx && mouseX<sx+colWidth && mouseY>=sy && mouseY<sy+25) hovered=stack;
            }
        }
        super.render(g,mouseX,mouseY,partialTick);
        if(!hovered.isEmpty()) g.renderTooltip(font,hovered,mouseX,mouseY);
    }
    @Override public boolean isPauseScreen() { return false; }
}
