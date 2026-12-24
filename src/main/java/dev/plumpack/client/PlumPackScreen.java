package dev.plumpack.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

import java.util.List;

/** Single-page, left-to-right PlumPack control center. */
public final class PlumPackScreen extends Screen {
    private static final int BG=0xF0080712, PANEL=0xF0100D20, CARD=0xE8171228;
    private static final int WHITE=0xFFF5F0FF, MUTED=0xFFAAA0C2, PURPLE=0xFFB36BFF;
    private int left,top,pw,ph,side,contentX,contentW,colW,gap;
    private boolean closing;
    private long closingAt;
    private final long openedAt=System.nanoTime();
    private int selectedConfig;
    private String notice="Все настройки применяются сразу";
    private long noticeAt=System.nanoTime();

    public PlumPackScreen(){super(Text.literal("PlumPack"));}
    private void layout(){
        pw=Math.min(width-24,1320); ph=Math.min(height-24,760);
        left=(width-pw)/2; top=(height-ph)/2; side=Math.max(142,Math.min(176,pw/7));
        contentX=left+side+18; contentW=pw-side-36; gap=12; colW=(contentW-gap*3)/4;
    }
    @Override public void render(DrawContext c,int mx,int my,float delta){
        layout();
        long now=System.nanoTime();
        float progress=closing?1.0F-Math.min(1.0F,(now-closingAt)/150_000_000.0F):Math.min(1.0F,(now-openedAt)/190_000_000.0F);
        if(closing&&progress<=0){MinecraftClient.getInstance().setScreen(null);return;}
        c.fill(0,0,width,height,(int)(0xA0*progress)<<24);
        var m=c.getMatrices();m.pushMatrix();m.translate(width/2f,height/2f);m.scale(.96f+.04f*progress,.96f+.04f*progress);m.translate(-width/2f,-height/2f);
        c.fill(left,top,left+pw,top+ph,BG);c.fill(left,top,left+pw,top+3,accent());
        c.fill(left,top,left+side,top+ph,0xF00B0915);c.fill(left+side,top,left+side+1,top+ph,0xFF342344);
        c.drawText(textRenderer,"✦",left+18,top+20,PURPLE,true);
        c.drawText(textRenderer,"PLUMPACK",left+38,top+18,WHITE,true);
        c.drawText(textRenderer,"CLIENT  •  1.21.11",left+38,top+34,MUTED,false);
        String[] nav={"⌂  Главная","⚔  Combat","◈  Movement","◇  Visual","♙  Player","⬡  Misc","▣  Configs"};
        for(int i=0;i<nav.length;i++){int y=top+76+i*39;c.fill(left+10,y,left+side-10,y+30,i==0?0xFF29183C:0x00000000);if(i==0)c.fill(left+10,y,left+13,y+30,PURPLE);c.drawText(textRenderer,nav[i],left+22,y+10,i==0?WHITE:MUTED,false);}
        c.fill(left+14,top+ph-62,left+side-14,top+ph-14,0xFF171126);
        c.drawText(textRenderer,"✈  Разработчик",left+24,top+ph-52,WHITE,false);
        c.drawText(textRenderer,"@plumstingray",left+24,top+ph-34,MUTED,false);

        c.drawText(textRenderer,"Добро пожаловать в PlumPack",contentX,top+18,WHITE,true);
        c.drawText(textRenderer,"Все основные функции и настройки — на одном экране",contentX,top+36,MUTED,false);
        int right=left+pw-20;
        c.drawText(textRenderer,"RIGHT SHIFT  •  ESC",right-textRenderer.getWidth("RIGHT SHIFT  •  ESC"),top+26,PURPLE,false);
        int y=top+60, h=ph-78;
        int x0=contentX, x1=x0+colW+gap, x2=x1+colW+gap, x3=x2+colW+gap;

        section(c,x0,y,colW,"COMBAT","Бой и наведение");
        module(c,x0,y+42,colW,"Target ESP","Кольцо, tracer и имя цели",PlumPackFeatures.targetEsp);
        module(c,x0,y+88,colW,"TriggerBot","Автоматическая атака",PlumPackFeatures.triggerBot);
        small(c,x0,y+137,colW,"ПКМ по TriggerBot — настройки");
        if(PlumPackFeatures.triggerBot){
            small(c,x0,y+158,colW,"Задержка: "+PlumPackFeatures.triggerBotDelayMs+" ms");
            small(c,x0,y+177,colW,"Дистанция: "+String.format(java.util.Locale.ROOT,"%.1f",PlumPackFeatures.triggerBotRange));
            small(c,x0,y+196,colW,"Криты: "+(PlumPackFeatures.triggerBotCritOnly?"ON":"OFF")+"  •  Со спринтом: "+(PlumPackFeatures.triggerBotWhileSprinting?"ON":"OFF"));
        }
        section(c,x1,y,colW,"MOVEMENT","Передвижение");
        module(c,x1,y+42,colW,"Freecam","Свободная камера",PlumPackFeatures.freecam);
        module(c,x1,y+88,colW,"Freelook","Бинд: "+PlumBindManager.getBindName("freelook"),PlumPackFeatures.freelook);
        small(c,x1,y+130,colW,"Режим: "+(PlumPackFeatures.freelookHoldMode?"Удержание":"Переключение")+"  •  ЛКМ сменить");
        module(c,x1,y+155,colW,"AutoSprint","Автоматический спринт",PlumPackFeatures.autoSprint);
        small(c,x1,y+205,colW,".bind add freelook <клавиша>");

        section(c,x2,y,colW,"VISUAL","Визуал и HUD");
        module(c,x2,y+42,colW,"Purple Sky","Фиолетовое небо",PlumPackFeatures.purpleSky);
        module(c,x2,y+88,colW,"Hitboxes","Контуры сущностей",PlumPackFeatures.hitboxes);
        module(c,x2,y+134,colW,"FPS HUD","Счётчик FPS",PlumPackFeatures.fpsHud);
        module(c,x2,y+180,colW,"Coordinates","Координаты",PlumPackFeatures.coordinates);
        module(c,x2,y+220,colW,"Aspect Ratio","Включить растянутое разрешение",PlumPackFeatures.aspectRatioEnabled);
        small(c,x2,y+266,colW,"Соотношение: "+String.format(java.util.Locale.ROOT,"%.2f:1",PlumPackFeatures.aspectRatio));
        int sliderY=y+287;c.fill(x2+12,sliderY,x2+colW-12,sliderY+4,0xFF443650);
        int knob=x2+12+(int)((PlumPackFeatures.aspectRatio-1.12)/.75*(colW-24));c.fill(x2+12,sliderY,knob,sliderY+4,PURPLE);c.fill(knob-4,sliderY-4,knob+4,sliderY+8,WHITE);
        small(c,x2,y+303,colW,PlumPackFeatures.aspectRatioEnabled?"Ползунок меняет пропорции мира":"Включи функцию, чтобы применить");

        section(c,x3,y,colW,"PLAYER  /  MISC","Дополнительно");
        module(c,x3,y+42,colW,"Optimizer","Оптимизация графики",PlumPackFeatures.optimizer);
        module(c,x3,y+88,colW,"FPS Boost","Снижение нагрузки",PlumPackFeatures.fpsBoost);
        module(c,x3,y+134,colW,"Xray","Подсветка выбранных блоков",PlumPackFeatures.xray);
        small(c,x3,y+182,colW,"ПКМ по Xray — блоки и радиус");
        c.fill(x3,y+211,x3+colW,y+214,0xFF3B2A50);
        c.drawText(textRenderer,"CONFIG MANAGER",x3+10,y+226,PURPLE,true);
        c.drawText(textRenderer,".minecraft/Plum Pack",x3+10,y+244,MUTED,false);
        List<String> configs=PlumPackConfig.listConfigs();
        if(configs.isEmpty())c.drawText(textRenderer,"Конфиги пока не созданы",x3+10,y+267,MUTED,false);
        else{
            int idx=Math.min(selectedConfig,configs.size()-1);
            for(int i=0;i<Math.min(3,configs.size());i++){
                int yy=y+264+i*23;String name=configs.get(i);
                c.fill(x3+8,yy-3,x3+colW-8,yy+16,i==idx?0xFF2A1B3B:0xFF171222);
                c.drawText(textRenderer,name,x3+16,yy+1,WHITE,false);
                if(name.equals(PlumPackConfig.activeConfigName()))c.drawText(textRenderer,"●",x3+colW-22,yy+1,PURPLE,false);
            }
        }
        int by=y+h-96;
        button(c,x3+8,by,colW-16,24,"СОХРАНИТЬ default.cfg");
        button(c,x3+8,by+30,colW-16,24,"ЗАГРУЗИТЬ ВЫБРАННЫЙ");
        button(c,x3+8,by+60,colW-16,24,"УДАЛИТЬ ВЫБРАННЫЙ");
        c.drawText(textRenderer,notice,contentX,top+ph-20,noticeColor(),false);
        m.popMatrix();
    }
    private void section(DrawContext c,int x,int y,int w,String title,String desc){c.fill(x,y,x+w,top+ph-12,CARD);c.fill(x,y,x+2,top+ph-12,PURPLE);c.drawText(textRenderer,title,x+12,y+10,WHITE,true);c.drawText(textRenderer,desc,x+12,y+25,MUTED,false);}
    private void module(DrawContext c,int x,int y,int w,String title,String desc,boolean enabled){c.fill(x+8,y,x+w-8,y+40,0xFF211A30);c.drawText(textRenderer,title,x+17,y+7,WHITE,false);c.drawText(textRenderer,desc,x+17,y+23,MUTED,false);int tx=x+w-39;c.fill(tx,y+12,tx+23,y+26,enabled?0xFF8140C8:0xFF494052);c.fill(enabled?tx+12:tx+2,y+14,enabled?tx+21:tx+11,y+24,WHITE);}
    private void small(DrawContext c,int x,int y,int w,String value){c.drawText(textRenderer,value,x+12,y+4,MUTED,false);}
    private void button(DrawContext c,int x,int y,int w,int h,String label){c.fill(x,y,x+w,y+h,0xFF3A2057);c.fill(x+1,y+1,x+w-1,y+h-1,0xFF1D142B);c.drawCenteredTextWithShadow(textRenderer,Text.literal(label),x+w/2,y+8,WHITE);}
    private int accent(){return 0xFF8F43DB+(int)(25*Math.sin(System.nanoTime()/500_000_000.0));}
    private int noticeColor(){return System.nanoTime()-noticeAt<3_000_000_000L?0xFFD8B8FF:MUTED;}
    private void notify(String value){notice=value;noticeAt=System.nanoTime();}
    @Override public boolean mouseClicked(Click click,boolean doubleClick){
        layout();double mx=click.x(),my=click.y();int b=click.button();
        if(b!=0&&b!=1)return super.mouseClicked(click,doubleClick);
        int y=top+60,x0=contentX,x1=x0+colW+gap,x2=x1+colW+gap,x3=x2+colW+gap;
        if(hit(mx,my,x0,y+42,colW,40)&&b==0){PlumPackFeatures.targetEsp=!PlumPackFeatures.targetEsp;PlumPackConfig.save();return true;}
        if(hit(mx,my,x0,y+88,colW,40)){if(b==1){PlumPackFeatures.triggerBotCritOnly=!PlumPackFeatures.triggerBotCritOnly;}else PlumPackFeatures.triggerBot=!PlumPackFeatures.triggerBot;PlumPackConfig.save();return true;}
        if(hit(mx,my,x1,y+42,colW,40)&&b==0){PlumPackFeatures.freecam=!PlumPackFeatures.freecam;PlumPackConfig.save();return true;}
        if(hit(mx,my,x1,y+88,colW,40)&&b==0){PlumPackFeatures.freelookHoldMode=!PlumPackFeatures.freelookHoldMode;PlumPackFeatures.freelook=false;PlumPackConfig.save();return true;}
        if(hit(mx,my,x1,y+155,colW,40)&&b==0){PlumPackFeatures.autoSprint=!PlumPackFeatures.autoSprint;PlumPackConfig.save();return true;}
        if(hit(mx,my,x2,y+42,colW,40)&&b==0){PlumPackFeatures.purpleSky=!PlumPackFeatures.purpleSky;PlumPackConfig.save();return true;}
        if(hit(mx,my,x2,y+88,colW,40)&&b==0){PlumPackFeatures.hitboxes=!PlumPackFeatures.hitboxes;PlumPackConfig.save();return true;}
        if(hit(mx,my,x2,y+134,colW,40)&&b==0){PlumPackFeatures.fpsHud=!PlumPackFeatures.fpsHud;PlumPackConfig.save();return true;}
        if(hit(mx,my,x2,y+180,colW,40)&&b==0){PlumPackFeatures.coordinates=!PlumPackFeatures.coordinates;PlumPackConfig.save();return true;}
        if(hit(mx,my,x2,y+220,colW,40)&&b==0){PlumPackFeatures.aspectRatioEnabled=!PlumPackFeatures.aspectRatioEnabled;PlumPackConfig.save();return true;}
        if(hit(mx,my,x2,y+283,colW,16)&&b==0){double p=Math.max(0,Math.min(1,(mx-(x2+12.0))/(colW-24.0)));PlumPackFeatures.aspectRatio=Math.round((1.12+p*.75)*100.0)/100.0;PlumPackConfig.save();return true;}
        if(hit(mx,my,x3,y+42,colW,40)&&b==0){PlumPackFeatures.optimizer=!PlumPackFeatures.optimizer;PlumPackConfig.save();return true;}
        if(hit(mx,my,x3,y+88,colW,40)&&b==0){PlumPackFeatures.fpsBoost=!PlumPackFeatures.fpsBoost;PlumPackConfig.save();return true;}
        if(hit(mx,my,x3,y+134,colW,40)){if(b==0)PlumPackFeatures.xray=!PlumPackFeatures.xray;else PlumPackFeatures.xrayDiamond=!PlumPackFeatures.xrayDiamond;PlumPackConfig.save();return true;}
        List<String> configs=PlumPackConfig.listConfigs();
        if(hit(mx,my,x3+8,y+261,colW-16,72)&&!configs.isEmpty()){
            int idx=Math.max(0,Math.min(configs.size()-1,(int)((my-(y+261))/23)));
            selectedConfig=idx;
            if(b==0){notify("Выбран конфиг: "+configs.get(idx));return true;}
            return true;
        }
        int by=y+(ph-78)-96;
        if(hit(mx,my,x3+8,by,colW-16,24)&&b==0){boolean ok=PlumPackConfig.saveConfig("default.cfg");notify(ok?"Сохранён default.cfg":"Не удалось сохранить конфиг");return true;}
        if(hit(mx,my,x3+8,by+30,colW-16,24)&&b==0){if(!configs.isEmpty()){String name=configs.get(Math.min(selectedConfig,configs.size()-1));boolean ok=PlumPackConfig.loadConfig(name);notify(ok?"Загружен "+name:"Ошибка загрузки");}return true;}
        if(hit(mx,my,x3+8,by+60,colW-16,24)&&b==0){if(!configs.isEmpty()){String name=configs.get(Math.min(selectedConfig,configs.size()-1));boolean ok=PlumPackConfig.deleteConfig(name);selectedConfig=0;notify(ok?"Удалён "+name:"Нельзя удалить активный конфиг");}return true;}
        return super.mouseClicked(click,doubleClick);
    }
    private boolean hit(double mx,double my,int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
    @Override public boolean keyPressed(KeyInput input){if(input.key()==256&&!closing){closing=true;closingAt=System.nanoTime();return true;}return super.keyPressed(input);}
    @Override public void removed(){PlumPackConfig.save();}
    @Override public boolean shouldPause(){return false;}
}