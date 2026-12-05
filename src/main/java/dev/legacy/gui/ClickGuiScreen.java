package dev.legacy.gui;
import dev.legacy.LegacyClient;
import dev.legacy.core.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import java.util.*;
public final class ClickGuiScreen extends Screen {
    private Category category=Category.COMBAT; private int scroll=0;
    public ClickGuiScreen(){super(Component.literal("Legacy Client"));}
    @Override protected void init(){clearWidgets();int x=10;for(Category c:Category.values()){Category chosen=c;
        addRenderableWidget(Button.builder(Component.literal(c.name()),b->{category=chosen;init();}).bounds(x,10,85,20).build());x+=88;}
        addRenderableWidget(Button.builder(Component.literal("Save"),b->LegacyClient.CONFIG.save()).bounds(10,height-30,70,20).build());
        addRenderableWidget(Button.builder(Component.literal("Disable all"),b->LegacyClient.MODULES.disableAll()).bounds(86,height-30,95,20).build());
    }
    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        renderBackground(g,mx,my,delta);g.fill(8,36,width-8,height-36,0xDD10151E);
        g.drawString(font,"LEGACY / "+category.name(),16,43,0xFFFFFFFF);
        var bot = LegacyClient.MODULES.get("PvPBot");
        if (bot instanceof dev.legacy.modules.CombatModules.PvPBot pvp && pvp.enabled())
            g.drawString(font,"PVPBOT: "+pvp.status(),width-190,43,0xFF7DE69C);
        int y=62-scroll;
        for(LegacyModule m:LegacyClient.MODULES.all())if(m.category()==category){
            if(y>50&&y<height-38){g.fill(14,y-3,width/2-6,y+17,m.enabled()?0xFF24523D:0xFF252D39);
                g.drawString(font,m.name(),20,y,0xFFFFFFFF);g.drawString(font,m.enabled()?"ON":"OFF",width/2-42,y,m.enabled()?0xFF7DE69C:0xFFAAAAAA);}
            y+=24;
        }
        LegacyModule botModule=LegacyClient.MODULES.get("PvPBot");
        if(category==Category.COMBAT && botModule!=null){
            g.drawString(font,"PVPBOT SETTINGS (click to toggle)",width/2+8,62,0xFF7DE69C);
            int oy=82;
            for(var entry:botModule.options().entrySet()){
                if(oy<height-38){g.fill(width/2+6,oy-3,width-14,oy+15,entry.getValue()?0xFF24523D:0xFF252D39);
                    g.drawString(font,entry.getKey(),width/2+12,oy,0xFFFFFFFF);
                    g.drawString(font,entry.getValue()?"ON":"OFF",width-38,oy,entry.getValue()?0xFF7DE69C:0xFFAAAAAA);}
                oy+=19;
            }
        }
        g.drawString(font,"Right Shift: GUI | R: PvPBot | P: panic",14,height-43,0xFFB8C4D8);
        super.render(g,mx,my,delta);
    }
    @Override public boolean mouseClicked(MouseButtonEvent click, boolean doubled){
        double x = click.x(), y = click.y();
        int button = click.button();
        if(button==0&&y>=60&&y<height-36){
            if(category==Category.COMBAT && x>=width/2){
                LegacyModule bot=LegacyClient.MODULES.get("PvPBot");
                if(bot!=null){int row=((int)y-82)/19;int n=0;
                    for(String option:bot.options().keySet())if(n++==row){bot.options().put(option,!bot.option(option));return true;}}
            } else {
                int row=((int)y-60+scroll)/24;int n=0;
                for(LegacyModule m:LegacyClient.MODULES.all())if(m.category()==category&&n++==row){m.toggle();return true;}
            }
        }
        return super.mouseClicked(click,doubled);
    }
    @Override public boolean mouseScrolled(double x,double y,double horizontalAmount,double verticalAmount){scroll=Math.max(0,scroll-(int)(verticalAmount*24));return true;}
    @Override public boolean isPauseScreen(){return false;}
}
