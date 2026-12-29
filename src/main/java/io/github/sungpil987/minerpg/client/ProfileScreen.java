package io.github.sungpil987.minerpg.client;

import io.github.sungpil987.minerpg.network.*;
import io.github.sungpil987.minerpg.player.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.EnumMap;

public final class ProfileScreen extends Screen {
    private final EnumMap<Stat, Button> invest = new EnumMap<>(Stat.class);
    private final EnumMap<Job, Button> jobs = new EnumMap<>(Job.class);
    private int left, top, panelWidth, panelHeight;
    public ProfileScreen() { super(Component.translatable("mine_rpg.ui.profile")); }

    @Override protected void init() {
        panelWidth = Math.min(310, width - 12);
        panelHeight = Math.min(218, height - 12);
        left = (width-panelWidth)/2; top = (height-panelHeight)/2;
        invest.clear(); jobs.clear();
        // At very high GUI scales, a compact two-column stat layout preserves all controls.
        int statWidth = (panelWidth-24)/2;
        for (Stat stat : Stat.values()) {
            int col = stat.ordinal()%2, row = stat.ordinal()/2;
            int x = left+8+col*(statWidth+8), y = top+68+row*22;
            invest.put(stat, addRenderableWidget(Button.builder(Component.literal("+"), b ->
                GrowthNetwork.request(GrowthRequest.INVEST, stat.ordinal())).bounds(x+statWidth-22, y, 22, 20).build()));
        }
        int jobWidth = (panelWidth-24)/3;
        for (Job job : Job.values()) {
            if (job == Job.NONE) continue;
            int x = left+8+(job.ordinal()-1)*(jobWidth+4);
            jobs.put(job, addRenderableWidget(Button.builder(Component.translatable(job.key()), b ->
                GrowthNetwork.request(GrowthRequest.CHOOSE, job.ordinal())).bounds(x, top+145, jobWidth, 20).build()));
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
            .bounds(left+(panelWidth-70)/2, top+panelHeight-26, 70, 20).build());
        refreshButtons();
    }

    @Override public void tick() { super.tick(); refreshButtons(); }

    private void refreshButtons() {
        GrowthSnapshot s = ClientGrowth.get();
        boolean valid = s != null && s.writable() && minecraft != null && minecraft.player != null
            && !minecraft.player.isCreative() && !minecraft.player.isSpectator() && minecraft.player.isAlive();
        for (var e : invest.entrySet())
            e.getValue().active = valid && s.statPoints() > 0 && s.rank(e.getKey()) < Stat.MAX_RANK;
        for (var e : jobs.entrySet())
            e.getValue().active = valid && s.job() == Job.NONE && s.level() >= Job.MIN_LEVEL;
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        RpgPalette.panel(g, left, top, panelWidth, panelHeight);
        g.drawCenteredString(font, title, width/2, top+8, RpgPalette.GOLD);
        GrowthSnapshot s = ClientGrowth.get();
        if (s == null || !s.writable()) {
            g.drawCenteredString(font, Component.translatable("mine_rpg.ui.waiting"), width/2, top+27, RpgPalette.TEXT);
        } else {
            g.drawString(font, Component.translatable("mine_rpg.ui.level_job", s.level(), Component.translatable(s.job().key())),
                left+8, top+23, RpgPalette.TEXT);
            int xp = Progression.xpInLevel(s.xp()), required = Progression.xpRequired(s.level());
            RpgPalette.bar(g, left+8, top+38, panelWidth-16, 7, xp, required);
            g.drawString(font, Component.translatable("mine_rpg.ui.points", s.statPoints(), s.skillPoints()),
                left+8, top+50, RpgPalette.MUTED);
            int statWidth = (panelWidth-24)/2;
            for (Stat stat : Stat.values()) {
                int x = left+8+(stat.ordinal()%2)*(statWidth+8), y = top+74+(stat.ordinal()/2)*22;
                String line = Component.translatable(stat.translationKey()).getString()+" "+s.rank(stat);
                g.drawString(font, font.plainSubstrByWidth(line, Math.max(0,statWidth-26)), x, y, RpgPalette.TEXT);
            }
            g.drawString(font, Component.translatable("mine_rpg.ui.choose", Job.MIN_LEVEL), left+8, top+134, RpgPalette.MUTED);
            if (s.job() != Job.NONE)
                g.drawString(font, Component.translatable("mine_rpg.ui.cooldown", (ClientGrowth.remaining()+19)/20), left+8, top+173, RpgPalette.GOLD);
            g.drawString(font, Component.translatable("mine_rpg.ui.mana", s.mana(), s.maxMana()), left+8, top+184, RpgPalette.MANA);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
    @Override public boolean isPauseScreen() { return false; }
}
