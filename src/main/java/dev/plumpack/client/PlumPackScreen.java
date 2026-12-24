package dev.plumpack.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import java.util.Locale;

/** Wide five-column PlumPack ClickGUI. */
public final class PlumPackScreen extends Screen {
    private static final int BG=0xE9090812, PANEL=0xF0100D1A, CARD=0xFF171321;
    private static final int WHITE=0xFFF5F0FF, MUTED=0xFFAAA0C2, PURPLE=0xFFB36BFF;
    private static final String[] CATEGORIES={"COMBAT","MOVEMENT","VISUAL","PLAYER","MISC"};
    private static final String[][] MODULES={
        {"Target ESP","TriggerBot","HitBubble","HitParticles"},
        {"Freecam","Freelook","AutoSprint"},
        {"Array List","China Hat","Particles","Block Overlay","Crosshair","Fullbright","WorldParticle","ItemPhysic","HitColor","Purple Sky","Hitboxes","Aspect Ratio"},
        {"FPS HUD","Coordinates","Hand View"},
        {"Optimizer","FPS Boost","Xray","JumpCircles","Client Sounds"}
    };
    private int left,top,pw,ph,colW,gap,scroll;
    private String search="";
    private boolean closing;
    private long closeAt;
    private final long openedAt=System.nanoTime();
    private long noticeAt=System.nanoTime();
    private String notice="ПКМ по функции — дополнительные настройки";
    private boolean searchFocused;

    public PlumPackScreen(){super(Text.literal("PlumPack"));}
    private void layout(){
        pw=Math.min(width-24,1420);ph=Math.min(height-24,820);
        left=(width-pw)/2;top=(height-ph)/2;gap=10;colW=(pw-48-gap*4)/5;
    }
    @Override public void render(DrawContext c,int mx,int my,float delta){
        layout();long now=System.nanoTime();
        float t=closing?1-Math.min(1,(now-closeAt)/140_000_000f):Math.min(1,(now-openedAt)/180_000_000f);
        if(closing&&t<=0){MinecraftClient.getInstance().setScreen(null);return;}
        c.fill(0,0,width,height,(int)(0xA8*t)<<24);
        var m=c.getMatrices();m.pushMatrix();m.translate(width/2f,height/2f);m.scale(.97f+.03f*t,.97f+.03f*t);m.translate(-width/2f,-height/2f);
        c.fill(left-1,top-1,left+pw+1,top+ph+1,0xAA8F43DB);c.fill(left,top,left+pw,top+ph,BG);
        c.fill(left,top,left+pw,top+3,0xFF9B55E8);
        c.drawText(textRenderer,"PLUM",left+22,top+17,WHITE,true);
        c.drawText(textRenderer,"CLIENT  /  FABRIC 1.21.11",left+86,top+21,MUTED,false);
        String esc="RIGHT SHIFT  •  ESC";c.drawText(textRenderer,esc,left+pw-22-textRenderer.getWidth(esc),top+22,PURPLE,false);
        c.fill(left+18,top+48,left+pw-18,top+49,0x553F3150);
        int bodyY=top+62,bodyBottom=top+ph-52,bodyH=bodyBottom-bodyY;
        c.enableScissor(left+12,bodyY,left+pw-12,bodyBottom);
        for(int i=0;i<5;i++){
            int x=left+18+i*(colW+gap);
            c.fill(x,bodyY,x+colW,bodyBottom,0xB90D0B15);
            c.fill(x,bodyY,x+colW,bodyY+32,0xFF21182D);
            c.fill(x,bodyY,x+3,bodyY+32,PURPLE);
            c.drawText(textRenderer,CATEGORIES[i],x+12,bodyY+12,WHITE,true);
            int yy=bodyY+40-scroll;
            for(String module:MODULES[i]){
                if(!matches(module))continue;
                drawModule(c,x,yy,colW,module,enabled(module),mx,my);
                yy+=56;
                if(i==0&&module.equals("Target ESP")){drawSetting(c,x,yy,colW,"Animation: "+targetAnimation(),mx,my);yy+=34;}
                if(i==0&&module.equals("TriggerBot")){drawSetting(c,x,yy,colW,"Delay: "+PlumPackFeatures.triggerBotDelayMs+" ms",mx,my);yy+=34;}
                if(i==1&&module.equals("Freelook")){drawSetting(c,x,yy,colW,PlumPackFeatures.freelookHoldMode?"Hold mode":"Toggle mode",mx,my);yy+=34;}
                if(i==2&&module.equals("Crosshair")){drawSetting(c,x,yy,colW,crosshairName(),mx,my);yy+=34;}
                if(i==2&&module.equals("HitColor")){drawSetting(c,x,yy,colW,PlumPackFeatures.hitColorMode==0?"Skin mode":"Full mode",mx,my);yy+=34;}
                if(i==2&&module.equals("Aspect Ratio")){drawSetting(c,x,yy,colW,String.format(Locale.ROOT,"Ratio %.2f",PlumPackFeatures.aspectRatio),mx,my);yy+=34;}
                if(i==4&&module.equals("Xray")){drawSetting(c,x,yy,colW,xrayName(),mx,my);yy+=34;}
            }
        }
        c.disableScissor();
        int sy=top+ph-40;
        c.fill(left+18,sy-5,left+pw-18,sy+25,0xFF171321);
        c.drawText(textRenderer,search.isEmpty()?"⌕  Поиск функций...":"⌕  "+search+(searchFocused?"▏":""),left+30,sy+5,searchFocused?WHITE:MUTED,false);
        c.drawText(textRenderer,notice,left+18,top+ph-17,System.nanoTime()-noticeAt<3_000_000_000L?0xFFD8B8FF:MUTED,false);
        m.popMatrix();
    }
    private boolean matches(String name){return search.isBlank()||name.toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT));}
    private void drawModule(DrawContext c,int x,int y,int w,String name,boolean on,int mx,int my){
        c.fill(x+7,y,x+w-7,y+48,0xFF352A43);c.fill(x+8,y+1,x+w-8,y+47,CARD);
        c.drawText(textRenderer,name,x+17,y+9,WHITE,true);
        c.drawText(textRenderer,""+(on?"ENABLED":"DISABLED"),x+17,y+27,on?PURPLE:MUTED,false);
        int tx=x+w-48,ty=y+16;c.fill(tx,ty,tx+32,ty+16,on?0xFF7543C7:0xFF494052);
        c.fill(on?tx+17:tx+2,ty+2,on?tx+29:tx+14,ty+14,WHITE);
    }
    private void drawSetting(DrawContext c,int x,int y,int w,String s,int mx,int my){c.fill(x+7,y,x+w-7,y+28,0xFF211A2B);c.drawText(textRenderer,s,x+16,y+10,MUTED,false);c.drawText(textRenderer,"›",x+w-22,y+9,PURPLE,false);}
    private boolean enabled(String n){return switch(n){
        case "Target ESP"->PlumPackFeatures.targetEsp;case "TriggerBot"->PlumPackFeatures.triggerBot;case "HitBubble"->PlumPackFeatures.hitBubble;case "HitParticles"->PlumPackFeatures.hitParticles;
        case "Freecam"->PlumPackFeatures.freecam;case "Freelook"->PlumPackFeatures.freelook;case "AutoSprint"->PlumPackFeatures.autoSprint;
        case "Array List"->PlumPackFeatures.arrayList;case "China Hat"->PlumPackFeatures.chinaHat;case "Particles"->PlumPackFeatures.particles;case "Block Overlay"->PlumPackFeatures.blockOverlay;case "Crosshair"->PlumPackFeatures.customCrosshair;case "Fullbright"->PlumPackFeatures.fullbright;case "WorldParticle"->PlumPackFeatures.worldParticle;case "ItemPhysic"->PlumPackFeatures.itemPhysic;case "HitColor"->PlumPackFeatures.hitColor;case "Purple Sky"->PlumPackFeatures.purpleSky;case "Hitboxes"->PlumPackFeatures.hitboxes;case "Aspect Ratio"->PlumPackFeatures.aspectRatioEnabled;
        case "FPS HUD"->PlumPackFeatures.fpsHud;case "Coordinates"->PlumPackFeatures.coordinates;
        case "Optimizer"->PlumPackFeatures.optimizer;case "FPS Boost"->PlumPackFeatures.fpsBoost;case "Xray"->PlumPackFeatures.xray;case "JumpCircles"->PlumPackFeatures.jumpCircles;case "Client Sounds"->PlumPackFeatures.clientSounds;default->false;};}
    private void toggle(String n){switch(n){
        case "Target ESP"->PlumPackFeatures.targetEsp=!PlumPackFeatures.targetEsp;case "TriggerBot"->PlumPackFeatures.triggerBot=!PlumPackFeatures.triggerBot;case "HitBubble"->PlumPackFeatures.hitBubble=!PlumPackFeatures.hitBubble;case "HitParticles"->PlumPackFeatures.hitParticles=!PlumPackFeatures.hitParticles;
        case "Freecam"->PlumPackFeatures.freecam=!PlumPackFeatures.freecam;case "Freelook"->PlumPackFeatures.freelook=!PlumPackFeatures.freelook;case "AutoSprint"->PlumPackFeatures.autoSprint=!PlumPackFeatures.autoSprint;
        case "Array List"->PlumPackFeatures.arrayList=!PlumPackFeatures.arrayList;case "China Hat"->PlumPackFeatures.chinaHat=!PlumPackFeatures.chinaHat;case "Particles"->PlumPackFeatures.particles=!PlumPackFeatures.particles;case "Block Overlay"->PlumPackFeatures.blockOverlay=!PlumPackFeatures.blockOverlay;case "Crosshair"->PlumPackFeatures.customCrosshair=!PlumPackFeatures.customCrosshair;case "Fullbright"->PlumPackFeatures.fullbright=!PlumPackFeatures.fullbright;case "WorldParticle"->PlumPackFeatures.worldParticle=!PlumPackFeatures.worldParticle;case "ItemPhysic"->PlumPackFeatures.itemPhysic=!PlumPackFeatures.itemPhysic;case "HitColor"->PlumPackFeatures.hitColor=!PlumPackFeatures.hitColor;case "Purple Sky"->PlumPackFeatures.purpleSky=!PlumPackFeatures.purpleSky;case "Hitboxes"->PlumPackFeatures.hitboxes=!PlumPackFeatures.hitboxes;case "Aspect Ratio"->PlumPackFeatures.aspectRatioEnabled=!PlumPackFeatures.aspectRatioEnabled;
        case "FPS HUD"->PlumPackFeatures.fpsHud=!PlumPackFeatures.fpsHud;case "Coordinates"->PlumPackFeatures.coordinates=!PlumPackFeatures.coordinates;
        case "Optimizer"->PlumPackFeatures.optimizer=!PlumPackFeatures.optimizer;case "FPS Boost"->PlumPackFeatures.fpsBoost=!PlumPackFeatures.fpsBoost;case "Xray"->PlumPackFeatures.xray=!PlumPackFeatures.xray;case "JumpCircles"->PlumPackFeatures.jumpCircles=!PlumPackFeatures.jumpCircles;case "Client Sounds"->PlumPackFeatures.clientSounds=!PlumPackFeatures.clientSounds;
    } PlumPackConfig.save();PlumPackSounds.feature(enabled(n));notice="Сохранено";noticeAt=System.nanoTime();}
    private String targetAnimation(){return new String[]{"Pulse","Orbit","Wave","Scan","Soul"}[Math.floorMod(PlumPackFeatures.targetEspAnimation,5)];}
    private String crosshairName(){return new String[]{"Minecraft","CS 1.6 / CS2","Standoff 2","Valorant","Fortnite","Apex Legends","Overwatch 2","Quake"}[Math.floorMod(PlumPackFeatures.crosshairPreset,8)];}
    private String xrayName(){return PlumPackFeatures.xrayDiamond?"Diamond":"All ores / containers";}
    @Override public boolean mouseClicked(Click click,boolean doubleClick){
        layout();double mx=click.x(),my=click.y();int b=click.button();
        int sy=top+ph-40;if(my>=sy-5&&my<=sy+25&&b==0){searchFocused=true;return true;}
        if(my<top+62||my>top+ph-52)return super.mouseClicked(click,doubleClick);
        int bodyY=top+62;
        for(int i=0;i<5;i++){int x=left+18+i*(colW+gap);if(mx<x||mx>x+colW)continue;int yy=bodyY+40-scroll;
            for(String module:MODULES[i]){
                if(!matches(module))continue;
                if(my>=yy&&my<yy+48){if(b==0)toggle(module);else cycleSetting(module);return true;}
                yy+=56;
                if(i==0&&module.equals("Target ESP"))yy+=34;
                if(i==0&&module.equals("TriggerBot"))yy+=34;
                if(i==1&&module.equals("Freelook"))yy+=34;
                if(i==2&&module.equals("Crosshair"))yy+=34;
                if(i==2&&module.equals("HitColor"))yy+=34;
                if(i==2&&module.equals("Aspect Ratio"))yy+=34;
                if(i==4&&module.equals("Xray"))yy+=34;
            }
        }return super.mouseClicked(click,doubleClick);
    }
    private void cycleSetting(String n){switch(n){
        case "Target ESP"->PlumPackFeatures.targetEspAnimation=(PlumPackFeatures.targetEspAnimation+1)%5;
        case "TriggerBot"->PlumPackFeatures.triggerBotCritOnly=!PlumPackFeatures.triggerBotCritOnly;
        case "Freelook"->PlumPackFeatures.freelookHoldMode=!PlumPackFeatures.freelookHoldMode;
        case "Crosshair"->PlumPackFeatures.crosshairPreset=(PlumPackFeatures.crosshairPreset+1)%8;
        case "HitColor"->PlumPackFeatures.hitColorMode=(PlumPackFeatures.hitColorMode+1)%2;
        case "Aspect Ratio"->PlumPackFeatures.aspectRatio=Math.min(1.87,PlumPackFeatures.aspectRatio+.05);
        case "Xray"->PlumPackFeatures.xrayDiamond=!PlumPackFeatures.xrayDiamond;
    }PlumPackConfig.save();notice="Настройка изменена";noticeAt=System.nanoTime();}
    @Override public boolean charTyped(net.minecraft.client.input.CharacterEvent e){if(searchFocused){search+=e.codepointAsString();scroll=0;return true;}return super.charTyped(e);}
    @Override public boolean keyPressed(KeyInput input){if(input.key()==256&&!closing){closing=true;closeAt=System.nanoTime();PlumPackSounds.menuClose();return true;}if(searchFocused&&input.key()==259&&!search.isEmpty()){search=search.substring(0,search.length()-1);return true;}if(input.key()==256&&searchFocused){searchFocused=false;return true;}return super.keyPressed(input);}
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){scroll=Math.max(0,Math.min(520,scroll-(int)Math.signum(vertical)*48));return true;}
    @Override public void removed(){PlumPackConfig.save();}
    @Override public boolean shouldPause(){return false;}
}