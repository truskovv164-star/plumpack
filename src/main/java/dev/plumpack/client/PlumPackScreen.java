package dev.plumpack.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

public final class PlumPackScreen extends Screen {
    private static final int BG=0xFF07070B, PANEL=0xFF101017, CARD=0xFF171720;
    private static final int WHITE=0xFFF4F0FA, MUTED=0xFF9993A5, PURPLE=0xFFB36BFF;
    private static final String[] TABS={"Обзор","Модули","Визуал","Настройки"};
    private int tab, left, top, pw, ph, side, cx, cw;
    private boolean draggingRatio;
    private boolean draggingHitboxAlpha;

    public PlumPackScreen(){ super(Text.literal("PlumPack")); }
    private void layout(){
        pw=Math.min(width-24,650); ph=Math.min(height-24,460);
        left=(width-pw)/2; top=(height-ph)/2; side=145; cx=left+side+22; cw=pw-side-42;
    }
    @Override public void render(DrawContext c,int mx,int my,float delta){
        layout();
        c.fill(0,0,width,height,0x99000000);
        c.fill(left,top,left+pw,top+ph,BG);
        c.fill(left,top,left+pw,top+3,animatedAccent());
        c.fill(left,top,left+side,top+ph,0xFF0B0B11);
        c.fill(left+side,top,left+side+1,top+ph,0xFF292332);
        c.fill(left+18,top+19,left+21,top+48,PURPLE);
        c.drawText(textRenderer,"PLUMPACK",left+30,top+20,WHITE,true);
        c.drawText(textRenderer,"FABRIC  •  1.21.11",left+30,top+34,MUTED,false);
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
            case 1 -> modules(c,mx,my);
            case 2 -> visuals(c,mx,my);
            case 3 -> settings(c);
        }
    }
    private void overview(DrawContext c){
        card(c,cx,top+82,cw,65,"PLUMPACK","Лёгкий клиент Fabric с AMOLED-интерфейсом");
        card(c,cx,top+158,cw,65,"АКТИВНЫЕ ФУНКЦИИ",
            (PlumPackFeatures.targetEsp?"Target HUD  •  ":"")+(PlumPackFeatures.coordinates?"Coordinates  •  ":"")+(PlumPackFeatures.fpsHud?"FPS":""));
        c.drawText(textRenderer,"Выбери «Модули», чтобы настроить производительность и HUD.",cx,top+250,MUTED,false);
    }
    private void modules(DrawContext c,int mx,int my){
        row(c,0,"Optimizer","Снижает визуальную нагрузку",PlumPackFeatures.optimizer);
        row(c,1,"FPS Boost","Отдельный быстрый режим частиц",PlumPackFeatures.fpsBoost);
        row(c,2,"Target ESP","Анимированная карточка цели под прицелом",PlumPackFeatures.targetEsp);
        row(c,3,"Coordinates HUD","Координаты в левом верхнем углу",PlumPackFeatures.coordinates);
        row(c,4,"FPS Counter","Счётчик FPS",PlumPackFeatures.fpsHud);
        c.drawText(textRenderer,"Optimizer и FPS Boost можно включать независимо.",cx,top+355,MUTED,false);
    }
    private void visuals(DrawContext c,int mx,int my){
        row(c,0,"Purple Sky","Фиолетовая тема неба",PlumPackFeatures.purpleSky);
        row(c,1,"Hitboxes","3D-объём сущностей: контур + заливка",PlumPackFeatures.hitboxes);

        c.drawText(textRenderer,"ASPECT RATIO",cx,top+190,animatedAccent(),true);
        c.drawText(textRenderer,String.format(java.util.Locale.ROOT,"%.2f",PlumPackFeatures.aspectRatio),cx+cw-38,top+190,WHITE,true);
        int sx=cx, sy=top+218, sw=cw;
        c.fill(sx,sy,sx+sw,sy+5,0xFF393342);
        int knob=sx+(int)((PlumPackFeatures.aspectRatio-1.12)/(1.87-1.12)*sw);
        c.fill(sx,sy,sx+sw,sy+5,PURPLE); c.fill(knob-4,sy-5,knob+4,sy+10,WHITE);
        c.drawText(textRenderer,"1.12  —  Узко",sx,sy+17,MUTED,false);
        c.drawText(textRenderer,"Широко  —  1.87",sx+sw-textRenderer.getWidth("Широко  —  1.87"),sy+17,MUTED,false);

        int[] colors={0xB36BFF,0x35D9FF,0xFF5577,0x55E6A5,0xFFD166,0xF4F0FA};
        String[] names={"PURPLE","CYAN","ROSE","MINT","GOLD","WHITE"};
        c.drawText(textRenderer,"TARGET ESP  •  ЦВЕТ ОБВОДКИ",cx,top+252,WHITE,true);
        drawPalette(c,top+275,colors,names,PlumPackFeatures.targetEspColor);
        c.drawText(textRenderer,"HITBOXES  •  ЦВЕТ ЗАЛИВКИ",cx,top+325,WHITE,true);
        drawPalette(c,top+348,colors,names,PlumPackFeatures.hitboxColor);

        c.drawText(textRenderer,"ПРОЗРАЧНОСТЬ ЗАЛИВКИ",cx,top+390,MUTED,false);
        c.drawText(textRenderer,Math.round(PlumPackFeatures.hitboxFillAlpha*100)+"%",cx+cw-30,top+390,WHITE,true);
        int ay=top+411;
        c.fill(cx,ay,cx+cw,ay+5,0xFF393342);
        int ak=cx+(int)(PlumPackFeatures.hitboxFillAlpha*cw);
        c.fill(cx,ay,ak,ay+5,animatedAccent());
        c.fill(ak-4,ay-5,ak+4,ay+10,WHITE);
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
        int y=top+80+index*54;
        c.fill(cx,y,cx+cw,y+45,0xFF14141C);
        c.drawText(textRenderer,name,cx+12,y+8,WHITE,false);
        c.drawText(textRenderer,desc,cx+12,y+24,MUTED,false);
        int tx=cx+cw-42;
        c.fill(tx,y+13,tx+29,y+29,enabled?0xFF7040A0:0xFF393640);
        c.fill(enabled?tx+15:tx+2,y+15,enabled?tx+27:tx+14,y+27,WHITE);
    }
    private void card(DrawContext c,int x,int y,int w,int h,String title,String desc){
        c.fill(x,y,x+w,y+h,CARD); c.fill(x,y,x+2,y+h,PURPLE);
        c.drawText(textRenderer,title,x+13,y+13,animatedAccent(),false);
        c.drawText(textRenderer,desc,x+13,y+34,WHITE,false);
    }
    @Override public boolean mouseClicked(Click click, boolean doubleClick){
        double mx=click.x(), my=click.y();
        int button=click.button();
        if(button!=0)return super.mouseClicked(click,doubleClick);
        layout();
        for(int i=0;i<TABS.length;i++){int y=top+76+i*42;if(mx>=left+10&&mx<left+side-10&&my>=y&&my<y+32){tab=i;return true;}}
        if(tab==1){
            for(int i=0;i<5;i++){int y=top+80+i*54;if(mx>=cx&&mx<cx+cw&&my>=y&&my<y+45){
                switch(i){case 0->PlumPackFeatures.optimizer=!PlumPackFeatures.optimizer;case 1->PlumPackFeatures.fpsBoost=!PlumPackFeatures.fpsBoost;case 2->PlumPackFeatures.targetEsp=!PlumPackFeatures.targetEsp;case 3->PlumPackFeatures.coordinates=!PlumPackFeatures.coordinates;case 4->PlumPackFeatures.fpsHud=!PlumPackFeatures.fpsHud;}return true;}}
        } else if(tab==2){
            int y=top+80;if(mx>=cx&&mx<cx+cw&&my>=y&&my<y+45){PlumPackFeatures.purpleSky=!PlumPackFeatures.purpleSky;return true;}
            y=top+134;if(mx>=cx&&mx<cx+cw&&my>=y&&my<y+45){PlumPackFeatures.hitboxes=!PlumPackFeatures.hitboxes;return true;}
            if(my>=top+210&&my<=top+245){setRatio(mx);draggingRatio=true;return true;}
            int[] colors={0xB36BFF,0x35D9FF,0xFF5577,0x55E6A5,0xFFD166,0xF4F0FA};
            int step=Math.min(42,(cw-8)/6);
            int index=(int)((mx-cx)/step);
            if(index>=0&&index<colors.length&&my>=top+275&&my<=top+304){PlumPackFeatures.targetEspColor=colors[index];return true;}
            if(index>=0&&index<colors.length&&my>=top+348&&my<=top+377){PlumPackFeatures.hitboxColor=colors[index];return true;}
            if(my>=top+406&&my<=top+430){setHitboxAlpha(mx);draggingHitboxAlpha=true;return true;}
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
    @Override public boolean mouseDragged(Click click,double dx,double dy){
        if(draggingRatio){setRatio(click.x());return true;}
        if(draggingHitboxAlpha){setHitboxAlpha(click.x());return true;}
        return super.mouseDragged(click,dx,dy);
    }
    @Override public boolean mouseReleased(Click click){draggingRatio=false;draggingHitboxAlpha=false;return super.mouseReleased(click);}
    @Override public boolean keyPressed(KeyInput input){int key=input.key();if(key>=49&&key<=52){tab=key-49;return true;}return super.keyPressed(input);}
    @Override public void removed(){PlumPackConfig.save();}
    @Override public boolean shouldPause(){return false;}
}
