package dev.plumpack.client.mixin;

import dev.plumpack.client.PlumPackSounds;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    private static final Identifier BACKGROUND=Identifier.of("plumpack","textures/gui/neptune_background.png");
    protected TitleScreenMixin(Text title){super(title);}

    @Inject(method="renderBackground",at=@At("HEAD"),cancellable=true)
    private void plumpack$background(DrawContext c,int mouseX,int mouseY,float delta,CallbackInfo ci){
        c.drawTexture(RenderPipelines.GUI_TEXTURED,BACKGROUND,0,0,0,0,width,height,1672,941);
        c.fill(0,0,width,height,0x7804000D);
        ci.cancel();
    }
    private int panelW(){return Math.min(820,width-32);}
    private int panelH(){return Math.min(470,height-32);}
    private int panelX(){return (width-panelW())/2;}
    private int panelY(){return (height-panelH())/2;}
    private int buttonsX(){return panelX()+panelW()-300;}
    private int buttonsY(){return panelY()+panelH()/2-72;}
    @Inject(method="init",at=@At("TAIL"))
    private void plumpack$init(CallbackInfo ci){
        clearChildren();MinecraftClient mc=MinecraftClient.getInstance();
        int x=buttonsX(),y=buttonsY(),w=260;
        addDrawableChild(ButtonWidget.builder(Text.empty(),b->mc.setScreen(new SelectWorldScreen((Screen)(Object)this))).dimensions(x,y,w,42).build());
        addDrawableChild(ButtonWidget.builder(Text.empty(),b->mc.setScreen(new MultiplayerScreen((Screen)(Object)this))).dimensions(x,y+54,w,42).build());
        addDrawableChild(ButtonWidget.builder(Text.empty(),b->mc.setScreen(new OptionsScreen((Screen)(Object)this,mc.options))).dimensions(x,y+108,125,38).build());
        addDrawableChild(ButtonWidget.builder(Text.empty(),b->mc.scheduleStop()).dimensions(x+135,y+108,125,38).build());
        addDrawableChild(ButtonWidget.builder(Text.empty(),b->Util.getOperatingSystem().open("https://t.me/plumstingray")).dimensions(width-150,16,132,28).build());
        PlumPackSounds.menuOpen();
    }
    @Inject(method="render",at=@At("TAIL"))
    private void plumpack$render(DrawContext c,int mx,int my,float delta,CallbackInfo ci){
        int x=panelX(),y=panelY(),w=panelW(),h=panelH(),bx=buttonsX(),by=buttonsY();
        c.fill(x-1,y-1,x+w+1,y+h+1,0x997D4A91);c.fill(x,y,x+w,y+h,0xD9080710);
        c.fill(x,y,x+3,y+h,0xFF9B55E8);
        // Left brand panel.
        c.fill(x+24,y+24,x+74,y+74,0xFF21172D);
        c.drawCenteredTextWithShadow(textRenderer,Text.literal("P"),x+49,y+43,0xFFD9B5FF);
        c.drawTextWithShadow(textRenderer,"PLUM",x+94,y+30,0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer,"CLIENT",x+96,y+58,0xFFBDA9D2);
        c.fill(x+24,y+104,x+310,y+105,0x554F3C5D);
        c.drawTextWithShadow(textRenderer,"WELCOME TO",x+28,y+138,0xFFBDA9D2);
        c.drawTextWithShadow(textRenderer,"PLUM CLIENT",x+28,y+164,0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer,"ТВОЙ МИР — ТВОИ ПРАВИЛА",x+28,y+204,0xFFD8A8FF);
        c.drawTextWithShadow(textRenderer,"Fabric 1.21.11  •  Java 21",x+28,y+h-48,0xFFBDA9D2);
        // Right-side action panel.
        c.fill(bx-20,by-34,bx+280,by+166,0x66000000);
        c.drawTextWithShadow(textRenderer,"ИГРА",bx,by-18,0xFFD8A8FF);
        button(c,bx,by,260,42,"ОДИНОЧНАЯ ИГРА",mx,my,true);
        button(c,bx,by+54,260,42,"СЕТЕВАЯ ИГРА",mx,my,false);
        button(c,bx,by+108,125,38,"НАСТРОЙКИ",mx,my,false);
        button(c,bx+135,by+108,125,38,"ВЫЙТИ",mx,my,false);
        button(c,width-150,16,132,28,"✦ PLUM",mx,my,false);
        c.drawTextWithShadow(textRenderer,"Minecraft 1.21.11",12,height-18,0xFFD0B6E8);
        String brand="PLUM PACK";c.drawTextWithShadow(textRenderer,brand,width-textRenderer.getWidth(brand)-12,height-18,0xFFB36BFF);
    }
    private void button(DrawContext c,int x,int y,int w,int h,String s,int mx,int my,boolean primary){
        boolean hover=mx>=x&&mx<x+w&&my>=y&&my<y+h;
        int edge=hover?0xFFE0B6FF:0xFF665174;
        int fill=primary?(hover?0xFF7540B5:0xFF4C2879):(hover?0xFF292032:0xE9100D18);
        c.fill(x,y,x+w,y+h,edge);c.fill(x+1,y+1,x+w-1,y+h-1,fill);
        c.drawCenteredTextWithShadow(textRenderer,Text.literal(s),x+w/2,y+(h-8)/2,0xFFF7F0FF);
    }
}