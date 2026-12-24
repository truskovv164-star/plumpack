package dev.plumpack.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

public final class PlumPackScreen extends Screen {
    private static final int BG=0xFF07070B, PANEL=0xFF101017, CARD=0xFF171720;
    private static final int WHITE=0xFFF4F0FA, MUTED=0xFF9993A5, PURPLE=0xFFB36BFF;
    private static final String[] TABS={"Обзор","Combat","Visuals","Movement","Render","Misc","Settings"};
    private int tab, left, top, pw, ph, side, cx, cw;
    private int selectedSettings = -1;
    private boolean draggingRatio;
    private boolean draggingHitboxAlpha;
    private boolean draggingHitboxWidth;
    private final long openedAt = System.nanoTime();
    private long closingAt;
    private boolean closing;

    public PlumPackScreen(){ super(Text.literal("PlumPack")); }
    private void layout(){
        pw=Math.min(width-24,650); ph=Math.min(height-24,560);
        left=(width-pw)/2; top=(height-ph)/2; side=145; cx=left+side+22; cw=pw-side-42;
    }
    @Override public void render(DrawContext c,int mx,int my,float delta){
        layout();
        long now = System.nanoTime();
        float progress = closing ? 1.0F - Math.min(1.0F, (now - closingAt) / 160_000_000.0F)
                : Math.min(1.0F, (now - openedAt) / 200_000_000.0F);
        if (closing && progress <= 0.0F) { net.minecraft.client.MinecraftClient.getInstance().setScreen(null); return; }
        int overlayAlpha = (int)(0x99 * progress);
        c.fill(0,0,width,height,(overlayAlpha << 24));
        var matrices = c.getMatrices();
        matrices.pushMatrix();
        float scale = 0.94F + 0.06F * progress;
        matrices.translate(width / 2.0F, height / 2.0F);
        matrices.scale(scale, scale);
        matrices.translate(-width / 2.0F, -height / 2.0F);
        c.fill(left,top,left+pw,top+ph,BG);
        c.fill(left,top,left+pw,top+3,animatedAccent());
        c.fill(left,top,left+side,top+ph,0xFF0B0B11);
        c.fill(left+side,top,left+side+1,top+ph,0xFF292332);
        c.fill(left+18,top+19,left+21,top+48,PURPLE);
        c.drawText(textRenderer,"PLUMPACK",left+30,top+20,WHITE,true);
        c.drawText(textRenderer,"AMOLED  •  1.21.11",left+30,top+34,MUTED,false);
        for(int i=0;i<TABS.length;i++){
            int y=top+76+i*42; boolean active=tab==i;
            c.fill(left+10,y,left+side-10,y+32,active?0xFF261A31:0xFF0B0B11);
            if(active)c.fill(left+10,y,left+12,y+32,PURPLE);
            c.drawText(textRenderer,TABS[i],left+23,y+11,active?WHITE:MUTED,false);
        }
        c.drawText(textRenderer,"PLUM CLIENT  •  RIGHT SHIFT",left+17,top+ph-22,MUTED,false);
        c.drawText(textRenderer,TABS[tab].toUpperCase(),cx,top+24,WHITE,true);
        c.drawText(textRenderer,"Настройки применяются сразу",cx,top+42,MUTED,false);
        c.fill(cx,top+62,cx+cw,top+63,0xFF302A38);
        switch(tab){
            case 0 -> overview(c);
            case 1 -> combatModules(c);
            case 2 -> visuals(c,mx,my);
            case 3 -> movementModules(c);
            case 4 -> renderModules(c);
            case 5 -> miscModules(c);
            case 6 -> settings(c);
        }
        matrices.popMatrix();
    }
    private void overview(DrawContext c){
        card(c,cx,top+82,cw,65,"PLUMPACK","Лёгкий клиент Fabric с AMOLED-интерфейсом");
        card(c,cx,top+158,cw,65,"АКТИВНЫЕ ФУНКЦИИ",
            (PlumPackFeatures.targetEsp?"Target HUD  •  ":"")+(PlumPackFeatures.coordinates?"Coordinates  •  ":"")+(PlumPackFeatures.fpsHud?"FPS":""));
        c.drawText(textRenderer,"Выбери «Модули», чтобы настроить производительность и HUD.",cx,top+250,MUTED,false);
    }
    private void combatModules(DrawContext c){
        row(c,0,"Target ESP","Кольцо • tracer • имя и дистанция",PlumPackFeatures.targetEsp);
        row(c,1,"TriggerBot","Auto-attack while aiming at a target",PlumPackFeatures.triggerBot);
        c.drawText(textRenderer,"ПКМ по TriggerBot — задержка и дистанция",cx,top+190,MUTED,false);
        if(selectedSettings==1) triggerSettings(c);
    }
    private void movementModules(DrawContext c){
        row(c,0,"Freecam","Свободная камера; игрок остаётся на месте",PlumPackFeatures.freecam);
        row(c,1,"Freelook","Бинд: " + PlumBindManager.getBindName("freelook") + " • " + (PlumPackFeatures.freelookHoldMode ? "удержание" : "нажал — вкл/выкл"),PlumPackFeatures.freelook);
        row(c,2,"AutoSprint","Автоматический спринт при движении вперёд",PlumPackFeatures.autoSprint);
        c.drawText(textRenderer,"ЛКМ по Freelook — сменить удержание/переключение",cx,top+230,MUTED,false);
        c.drawText(textRenderer,".bind add freelook <клавиша> — изменить бинд",cx,top+266,MUTED,false);
        c.drawText(textRenderer,"WASD / Space / Shift — управление Freecam",cx,top+248,MUTED,false);
    }
    private void renderModules(DrawContext c){
        row(c,0,"Coordinates HUD","Показывать координаты",PlumPackFeatures.coordinates);
        row(c,1,"FPS Counter","Показывать FPS",PlumPackFeatures.fpsHud);
        c.drawText(textRenderer,"ASPECT RATIO",cx,top+202,animatedAccent(),true);
        c.drawText(textRenderer,String.format(java.util.Locale.ROOT,"%.2f",PlumPackFeatures.aspectRatio),cx+cw-38,top+202,WHITE,true);
        int sy=top+230;
        c.fill(cx,sy,cx+cw,sy+5,0xFF393342);
        int knob=cx+(int)((PlumPackFeatures.aspectRatio-1.12)/(1.87-1.12)*cw);
        c.fill(cx,sy,knob,sy+5,PURPLE); c.fill(knob-4,sy-5,knob+4,sy+10,WHITE);
        c.drawText(textRenderer,"HUD Editor: открой чат и перетаскивай элементы",cx,top+260,MUTED,false);
    }
    private void miscModules(DrawContext c){
        row(c,0,"Optimizer","Снижает визуальную нагрузку",PlumPackFeatures.optimizer);
        row(c,1,"FPS Boost","Уменьшает частицы и тени",PlumPackFeatures.fpsBoost);
        row(c,2,"Xray","Подсветка выбранных блоков сквозь стены",PlumPackFeatures.xray);
        c.drawText(textRenderer,"ПКМ по Xray — выбор блоков и радиуса",cx,top+230,MUTED,false);
        if(selectedSettings==2) xraySettings(c);
    }
    private void triggerSettings(DrawContext c){
        int y=top+80;
        c.fill(cx+cw-190,y,cx+cw,y+190,0xFF211A2B);
        c.drawText(textRenderer,"TRIGGERBOT SETTINGS",cx+cw-180,y+10,PURPLE,true);
        c.drawText(textRenderer,"Задержка: "+PlumPackFeatures.triggerBotDelayMs+" ms",cx+cw-180,y+34,WHITE,false);
        c.fill(cx+cw-180,y+55,cx+cw-12,y+60,0xFF51465C);
        int k=cx+cw-180+(int)(PlumPackFeatures.triggerBotDelayMs/1000.0*168);
        c.fill(k-3,y+51,k+3,y+64,PURPLE);
        c.drawText(textRenderer,String.format(java.util.Locale.ROOT,"Дистанция: %.1f",PlumPackFeatures.triggerBotRange),cx+cw-180,y+78,WHITE,false);
        c.fill(cx+cw-180,y+99,cx+cw-12,y+104,0xFF51465C);
        k=cx+cw-180+(int)((PlumPackFeatures.triggerBotRange-1.0)/5.0*168);
        c.fill(k-3,y+95,k+3,y+108,PURPLE);
        c.drawText(textRenderer,"Режим: "+(PlumPackFeatures.triggerBotCritOnly?"TICK CRIT":"COOLDOWN"),cx+cw-180,y+126,PURPLE,true);
        c.drawText(textRenderer,"Нажми, чтобы переключить режим",cx+cw-180,y+143,MUTED,false);
        c.drawText(textRenderer,"Бить со спринтом",cx+cw-180,y+166,WHITE,false);
        c.fill(cx+cw-24,y+163,cx+cw-12,y+175,PlumPackFeatures.triggerBotWhileSprinting?PURPLE:0xFF51465C);
    }
    private void xraySettings(DrawContext c){
        int y=top+80;
        c.fill(cx+cw-190,y,cx+cw,y+210,0xFF211A2B);
        c.drawText(textRenderer,"XRAY BLOCKS",cx+cw-180,y+10,PURPLE,true);
        String[] labels={"Алмазная руда","Железная руда","Спавнер","Сундук","Бочка"};
        boolean[] values={PlumPackFeatures.xrayDiamond,PlumPackFeatures.xrayIron,PlumPackFeatures.xraySpawner,PlumPackFeatures.xrayChest,PlumPackFeatures.xrayBarrel};
        for(int i=0;i<labels.length;i++){
            int yy=y+32+i*23;
            c.drawText(textRenderer,labels[i],cx+cw-180,yy,WHITE,false);
            c.fill(cx+cw-24,yy-2,cx+cw-12,yy+10,values[i]?PURPLE:0xFF51465C);
        }
        c.drawText(textRenderer,"Радиус: "+PlumPackFeatures.xrayRange+" блоков",cx+cw-180,y+154,WHITE,false);
        c.fill(cx+cw-180,y+177,cx+cw-12,y+182,0xFF51465C);
        int k=cx+cw-180+(int)((PlumPackFeatures.xrayRange-4)/44.0*168);
        c.fill(k-3,y+173,k+3,y+186,PURPLE);
    }
    private void visuals(DrawContext c,int mx,int my){
        row(c,0,"Purple Sky","Фиолетовая тема неба",PlumPackFeatures.purpleSky);
        row(c,1,"Hitboxes","3D-объём сущностей: контур + заливка",PlumPackFeatures.hitboxes);

        int[] colors={0xB36BFF,0x35D9FF,0xFF5577,0x55E6A5,0xFFD166,0xF4F0FA};
        String[] names={"PURPLE","CYAN","ROSE","MINT","GOLD","WHITE"};
        c.drawText(textRenderer,"TARGET ESP  •  ЦВЕТ КОЛЬЦА",cx,top+252,WHITE,true);
        drawPalette(c,top+275,colors,names,PlumPackFeatures.targetEspColor);
        c.drawText(textRenderer,"HITBOXES  •  ЦВЕТ ЗАЛИВКИ",cx,top+325,WHITE,true);
        drawPalette(c,top+348,colors,names,PlumPackFeatures.hitboxColor);

        c.drawText(textRenderer,"HITBOXES  •  ЦВЕТ КОНТУРА",cx,top+400,WHITE,true);
        drawPalette(c,top+421,colors,names,PlumPackFeatures.hitboxOutlineColor);
        c.drawText(textRenderer,"ПРОЗРАЧНОСТЬ ЗАЛИВКИ",cx,top+482,MUTED,false);
        c.drawText(textRenderer,Math.round(PlumPackFeatures.hitboxFillAlpha*100)+"%",cx+cw-30,top+482,WHITE,true);
        int ay=top+503;
        c.fill(cx,ay,cx+cw,ay+5,0xFF393342);
        int ak=cx+(int)(PlumPackFeatures.hitboxFillAlpha*cw);
        c.fill(cx,ay,ak,ay+5,animatedAccent());
        c.fill(ak-4,ay-5,ak+4,ay+10,WHITE);
        c.drawText(textRenderer,"ТОЛЩИНА КОНТУРА  •  "+String.format(java.util.Locale.ROOT,"%.1f",PlumPackFeatures.hitboxOutlineWidth),cx,top+520,MUTED,false);
        int wy=top+541;
        c.fill(cx,wy,cx+cw,wy+5,0xFF393342);
        int wk=cx+(int)((PlumPackFeatures.hitboxOutlineWidth-0.5F)/3.5F*cw);
        c.fill(cx,wy,wk,wy+5,animatedAccent()); c.fill(wk-4,wy-5,wk+4,wy+10,WHITE);
    }
    private void drawPalette(DrawContext c,int y,int[] colors,String[] names,int selected){
        int step=Math.min(42,(cw-8)/6);
        for(int i=0;i<colors.length;i++){
            int bx=cx+i*step;
            c.fill(bx,y,bx+25,y+25,0xFF25232D);
            c.fill(bx+3,y+3,bx+22,y+22,0xFF000000|colors[i]);
            if(selected==colors[i]) c.fill(bx,y+27,bx+25,y+29,animatedAccent());
            c.drawText(textRenderer,names[i],bx,y+31,MUTED,false);
        }
    }
    private void settings(DrawContext c){
        card(c,cx,top+82,cw,66,"УПРАВЛЕНИЕ","Right Shift — открыть меню    •    Esc — закрыть");
        card(c,cx,top+160,cw,66,"ПРОФИЛЬ","PlumPack AMOLED / Purple");
    }
    private void row(DrawContext c,int index,String name,String desc,boolean enabled){
        int y=top+80+index*46;
        c.fill(cx,y,cx+cw,y+40,0xFF14141C);
        c.drawText(textRenderer,name,cx+12,y+8,WHITE,false);
        c.drawText(textRenderer,desc,cx+12,y+24,MUTED,false);
        int tx=cx+cw-42;
        c.fill(tx,y+11,tx+29,y+27,enabled?0xFF7040A0:0xFF393640);
        c.fill(enabled?tx+15:tx+2,y+13,enabled?tx+27:tx+14,y+25,WHITE);
    }
    private void card(DrawContext c,int x,int y,int w,int h,String title,String desc){
        c.fill(x,y,x+w,y+h,CARD); c.fill(x,y,x+2,y+h,PURPLE);
        c.drawText(textRenderer,title,x+13,y+13,animatedAccent(),false);
        c.drawText(textRenderer,desc,x+13,y+34,WHITE,false);
    }
    @Override public boolean mouseClicked(Click click, boolean doubleClick){
        double mx=click.x(), my=click.y();
        int button=click.button();
        if(button!=0 && button!=1)return super.mouseClicked(click,doubleClick);
        layout();
        for(int i=0;i<TABS.length;i++){int y=top+76+i*42;if(mx>=left+10&&mx<left+side-10&&my>=y&&my<y+32){tab=i;return true;}}
        if(tab==1){
            if(selectedSettings==1 && button==0 && mx>=cx+cw-190 && my>=top+80 && mx<=cx+cw){
                int sy=(int)my-(top+80);
                if(sy>=48&&sy<=68) PlumPackFeatures.triggerBotDelayMs=Math.max(0,Math.min(1000,(int)((mx-(cx+cw-180))/168.0*1000)));
                if(sy>=92&&sy<=112) PlumPackFeatures.triggerBotRange=Math.max(1.0,Math.min(6.0,1.0+(mx-(cx+cw-180))/168.0*5.0));
                if(sy>=120&&sy<=160) { PlumPackFeatures.triggerBotCritOnly=!PlumPackFeatures.triggerBotCritOnly; PlumPackConfig.save(); }
                if(sy>=160&&sy<=184) { PlumPackFeatures.triggerBotWhileSprinting=!PlumPackFeatures.triggerBotWhileSprinting; PlumPackConfig.save(); }
                return true;
            }
            if(mx>=cx&&mx<cx+cw&&my>=top+80&&my<top+166){
                int i=(int)((my-(top+80))/46);
                if(button==1&&i==1){selectedSettings=selectedSettings==1?-1:1;return true;}
                if(button==0){if(i==0)PlumPackFeatures.targetEsp=!PlumPackFeatures.targetEsp;else if(i==1)PlumPackFeatures.triggerBot=!PlumPackFeatures.triggerBot;return true;}
            }
        } else if(tab==2){
            int y=top+80;if(mx>=cx&&mx<cx+cw&&my>=y&&my<y+45){PlumPackFeatures.purpleSky=!PlumPackFeatures.purpleSky;return true;}
            y=top+134;if(mx>=cx&&mx<cx+cw&&my>=y&&my<y+45){PlumPackFeatures.hitboxes=!PlumPackFeatures.hitboxes;return true;}
            int[] colors={0xB36BFF,0x35D9FF,0xFF5577,0x55E6A5,0xFFD166,0xF4F0FA};
            int step=Math.min(42,(cw-8)/6);
            int index=(int)((mx-cx)/step);
            if(index>=0&&index<colors.length&&my>=top+275&&my<=top+304){PlumPackFeatures.targetEspColor=colors[index];return true;}
            if(index>=0&&index<colors.length&&my>=top+348&&my<=top+377){PlumPackFeatures.hitboxColor=colors[index];return true;}
            if(index>=0&&index<colors.length&&my>=top+421&&my<=top+450){PlumPackFeatures.hitboxOutlineColor=colors[index];return true;}
            if(my>=top+498&&my<=top+522){setHitboxAlpha(mx);draggingHitboxAlpha=true;return true;}
            if(my>=top+536&&my<=top+558){setHitboxOutlineWidth(mx);draggingHitboxWidth=true;return true;}
        } else if(tab==3){
            if(button==0&&mx>=cx&&mx<cx+cw&&my>=top+80&&my<top+120){PlumPackFeatures.freecam=!PlumPackFeatures.freecam;PlumPackConfig.save();return true;}
            if(button==0&&mx>=cx&&mx<cx+cw&&my>=top+126&&my<top+166){PlumPackFeatures.freelookHoldMode=!PlumPackFeatures.freelookHoldMode;PlumPackFeatures.freelook=false;PlumPackConfig.save();return true;}
            if(button==0&&mx>=cx&&mx<cx+cw&&my>=top+172&&my<top+212){PlumPackFeatures.autoSprint=!PlumPackFeatures.autoSprint;PlumPackConfig.save();return true;}
        } else if(tab==4){
            if(button==0&&mx>=cx&&mx<cx+cw&&my>=top+80&&my<top+166){
                int i=(int)((my-(top+80))/46);
                if(i==0)PlumPackFeatures.coordinates=!PlumPackFeatures.coordinates;else PlumPackFeatures.fpsHud=!PlumPackFeatures.fpsHud;
                return true;
            }
            if(my>=top+222&&my<=top+245){setRatio(mx);draggingRatio=true;return true;}
        } else if(tab==5){
            if(selectedSettings==2 && button==0 && mx>=cx+cw-190 && my>=top+80 && mx<=cx+cw){
                int sy=(int)my-(top+80);
                if(sy>=28&&sy<147){int idx=(sy-28)/23;switch(idx){case 0->PlumPackFeatures.xrayDiamond=!PlumPackFeatures.xrayDiamond;case 1->PlumPackFeatures.xrayIron=!PlumPackFeatures.xrayIron;case 2->PlumPackFeatures.xraySpawner=!PlumPackFeatures.xraySpawner;case 3->PlumPackFeatures.xrayChest=!PlumPackFeatures.xrayChest;case 4->PlumPackFeatures.xrayBarrel=!PlumPackFeatures.xrayBarrel;}return true;}
                if(sy>=170&&sy<=190){PlumPackFeatures.xrayRange=Math.max(4,Math.min(48,4+(int)((mx-(cx+cw-180))/168.0*44)));return true;}
            }
            if(mx>=cx&&mx<cx+cw&&my>=top+80&&my<top+218){
                int i=(int)((my-(top+80))/46);
                if(button==1&&i==2){selectedSettings=selectedSettings==2?-1:2;return true;}
                if(button==0){if(i==0)PlumPackFeatures.optimizer=!PlumPackFeatures.optimizer;else if(i==1)PlumPackFeatures.fpsBoost=!PlumPackFeatures.fpsBoost;else if(i==2)PlumPackFeatures.xray=!PlumPackFeatures.xray;return true;}
            }
        }
        return super.mouseClicked(click,doubleClick);
    }
    private int animatedAccent(){
        double t=System.nanoTime()/1_000_000_000.0*0.8;
        int r=(int)(128+127*Math.sin(t));
        int g=(int)(128+127*Math.sin(t+2.094));
        int b=(int)(128+127*Math.sin(t+4.188));
        return 0xFF000000|(r<<16)|(g<<8)|b;
    }
    private void setRatio(double mx){double p=Math.max(0,Math.min(1,(mx-cx)/(double)cw));PlumPackFeatures.aspectRatio=Math.round((1.12+p*0.75)*100.0)/100.0;}
    private void setHitboxAlpha(double mx){PlumPackFeatures.hitboxFillAlpha=(float)Math.max(0,Math.min(1,(mx-cx)/(double)cw));}
    private void setHitboxOutlineWidth(double mx){PlumPackFeatures.hitboxOutlineWidth=(float)(0.5+Math.max(0,Math.min(1,(mx-cx)/(double)cw))*3.5);}
    @Override public boolean mouseDragged(Click click,double dx,double dy){
        if(draggingRatio){setRatio(click.x());return true;}
        if(draggingHitboxAlpha){setHitboxAlpha(click.x());return true;}
        if(draggingHitboxWidth){setHitboxOutlineWidth(click.x());return true;}
        return super.mouseDragged(click,dx,dy);
    }
    @Override public boolean mouseReleased(Click click){draggingRatio=false;draggingHitboxAlpha=false;draggingHitboxWidth=false;return super.mouseReleased(click);}
    @Override public boolean keyPressed(KeyInput input){int key=input.key();if(key==256&&!closing){closing=true;closingAt=System.nanoTime();return true;}if(key>=49&&key<=55){tab=key-49;return true;}return super.keyPressed(input);}
    @Override public void removed(){PlumPackConfig.save();}
    @Override public boolean shouldPause(){return false;}
}
