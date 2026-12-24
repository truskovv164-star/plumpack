package dev.plumpack.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import java.util.List;

/** Tabbed PlumPack ClickGUI with a compact navigation rail and focused module panels. */
public final class PlumPackScreen extends Screen {
    private static final int BG=0xF0080712, PANEL=0xF0100D20, CARD=0xE8171228;
    private static final int WHITE=0xFFF5F0FF, MUTED=0xFFAAA0C2, PURPLE=0xFFB36BFF;
    private static final String[] TABS={"Главная","Combat","Movement","Visual","Player","Misc","Configs"};
    private int tab=0, left,top,pw,ph,side,contentX,contentW,scrollOffset;
    private final int[] tabScroll=new int[TABS.length];
    private boolean closing;
    private long closingAt;
    private final long openedAt=System.nanoTime();
    private int selectedConfig;
    private String notice="Изменения сохраняются автоматически";
    private int lastEnabledFeatureCount=enabledFeatureCount();
    private long noticeAt=System.nanoTime();

    public PlumPackScreen(){super(Text.literal("PlumPack"));}
    private void layout(){
        pw=Math.min(width-28,1180); ph=Math.min(height-28,700);
        left=(width-pw)/2; top=(height-ph)/2; side=Math.max(150,Math.min(184,pw/5));
        contentX=left+side+20; contentW=pw-side-40;
    }
    @Override public void render(DrawContext c,int mx,int my,float delta){
        layout();
        long now=System.nanoTime();
        float progress=closing?1.0F-Math.min(1.0F,(now-closingAt)/140_000_000.0F):Math.min(1.0F,(now-openedAt)/180_000_000.0F);
        if(closing&&progress<=0){MinecraftClient.getInstance().setScreen(null);return;}
        c.fill(0,0,width,height,(int)(0xA8*progress)<<24);
        var m=c.getMatrices();m.pushMatrix();m.translate(width/2f,height/2f);m.scale(.97f+.03f*progress,.97f+.03f*progress);m.translate(-width/2f,-height/2f);
        c.fill(left,top,left+pw,top+ph,BG);c.fill(left,top,left+pw,top+3,accent());
        c.fill(left,top,left+side,top+ph,0xF00B0915);c.fill(left+side,top,left+side+1,top+ph,0xFF342344);
        c.drawText(textRenderer,"✦",left+18,top+18,PURPLE,true);
        c.drawText(textRenderer,"PLUMPACK",left+38,top+16,WHITE,true);
        c.drawText(textRenderer,"CLIENT  •  1.21.11",left+38,top+32,MUTED,false);
        for(int i=0;i<TABS.length;i++){
            int y=top+66+i*39;boolean active=i==tab;
            if(active){c.fill(left+10,y,left+side-10,y+30,0xFF29183C);c.fill(left+10,y,left+13,y+30,PURPLE);}
            c.drawText(textRenderer,TABS[i],left+23,y+10,active?WHITE:MUTED,false);
        }
        c.fill(left+14,top+ph-62,left+side-14,top+ph-14,0xFF171126);
        c.drawText(textRenderer,"Разработчик",left+24,top+ph-52,WHITE,false);
        c.drawText(textRenderer,"@plumstingray",left+24,top+ph-34,MUTED,false);
        c.drawText(textRenderer,titleForTab(),contentX,top+18,WHITE,true);
        c.drawText(textRenderer,subtitleForTab(),contentX,top+36,MUTED,false);
        String hint="RIGHT SHIFT  •  ESC";
        c.drawText(textRenderer,hint,left+pw-20-textRenderer.getWidth(hint),top+25,PURPLE,false);
        // Keep navigation and title fixed; clip and scroll only the content panel.
        int viewportTop=top+58, viewportBottom=top+ph-40;
        int viewportHeight=Math.max(1,viewportBottom-viewportTop);
        int maxScroll=Math.max(0,contentHeightForTab()-Math.max(0,viewportHeight-10));
        scrollOffset=Math.max(0,Math.min(tabScroll[tab],maxScroll));
        c.enableScissor(contentX-6,viewportTop,left+pw-12,viewportBottom);
        m.pushMatrix();
        m.translate(0.0F,-scrollOffset);
        if(tab==0)renderHome(c);
        else if(tab==1)renderCombat(c);
        else if(tab==2)renderMovement(c);
        else if(tab==3)renderVisual(c);
        else if(tab==4)renderPlayer(c);
        else if(tab==5)renderMisc(c);
        else renderConfigs(c);
        m.popMatrix();
        c.disableScissor();
        if(maxScroll>0)renderScrollBar(c,viewportBottom,viewportTop,viewportHeight,maxScroll);
        c.drawText(textRenderer,notice,contentX,top+ph-20,noticeColor(),false);
        String scrollHint="КОЛЁСИКО МЫШИ — ПРОКРУТКА";
        if(maxScroll>0)c.drawText(textRenderer,scrollHint,left+pw-20-textRenderer.getWidth(scrollHint),top+ph-20,MUTED,false);
        m.popMatrix();
    }
    private int contentHeightForTab(){
        return switch(tab){
            case 0 -> 260;
            case 1 -> 250;
            case 2 -> 150;
            case 3 -> 548;
            case 4 -> 210;
            case 5 -> 270;
            default -> 280;
        };
    }
    private void renderScrollBar(DrawContext c,int bottom,int viewportTop,int viewportHeight,int maxScroll){
        int trackX=left+pw-8,trackTop=viewportTop+4,trackBottom=bottom-4;
        int trackHeight=Math.max(1,trackBottom-trackTop);
        int thumbHeight=Math.max(28,(int)(trackHeight*(viewportHeight/(double)(viewportHeight+maxScroll))));
        int thumbTravel=Math.max(0,trackHeight-thumbHeight);
        int thumbY=trackTop+(int)(thumbTravel*(scrollOffset/(double)Math.max(1,maxScroll)));
        c.fill(trackX,trackTop,trackX+2,trackBottom,0xFF30253D);
        c.fill(trackX-1,thumbY,trackX+3,thumbY+thumbHeight,0xFFB36BFF);
    }
    private String titleForTab(){return switch(tab){case 0->"Панель управления";case 1->"Combat";case 2->"Movement";case 3->"Visual";case 4->"Player";case 5->"Misc";default->"Менеджер конфигов";};}
    private String subtitleForTab(){return switch(tab){case 0->"Быстрый доступ к основным возможностям";case 1->"Боевые модули и параметры наведения";case 2->"Передвижение и управление камерой";case 3->"Визуальные эффекты, HUD и пропорции";case 4->"Настройки игрока и отображения";case 5->"Дополнительные инструменты клиента";default->"Конфигурации хранятся в .minecraft/Plum Pack";};}
    private void renderHome(DrawContext c){
        int w=(contentW-18)/2,y=top+68;
        card(c,contentX,y,w,112,"PLUM PACK","Minecraft 1.21.11  •  Fabric","Нажми категорию слева, чтобы открыть функции.");
        card(c,contentX+w+18,y,w,112,"БЫСТРЫЕ КЛАВИШИ","Right Shift — открыть меню","Freelook: "+PlumBindManager.getBindName("freelook"));
        card(c,contentX,y+128,w,120,"АКТИВНЫЕ МОДУЛИ",activeCount()+" функций включено","Все изменения сохраняются в текущий CFG.");
        card(c,contentX+w+18,y+128,w,120,"КОНФИГ","default.cfg","Папка: .minecraft/Plum Pack");
    }
    private int activeCount(){int n=0;boolean[] a={PlumPackFeatures.targetEsp,PlumPackFeatures.triggerBot,PlumPackFeatures.freecam,PlumPackFeatures.freelook,PlumPackFeatures.autoSprint,PlumPackFeatures.purpleSky,PlumPackFeatures.hitboxes,PlumPackFeatures.fpsHud,PlumPackFeatures.coordinates,PlumPackFeatures.aspectRatioEnabled,PlumPackFeatures.optimizer,PlumPackFeatures.fpsBoost,PlumPackFeatures.xray};for(boolean b:a)if(b)n++;return n;}
    private void renderCombat(DrawContext c){
        int w=(contentW-18)/2,y=top+68,x=contentX;
        module(c,x,y,w,"Target ESP","Кольцо, tracer и имя цели",PlumPackFeatures.targetEsp);
        module(c,x+w+18,y,w,"TriggerBot","Автоматическая атака по цели",PlumPackFeatures.triggerBot);
        module(c,x,y+58,w,"HitBubble","Кольцо в месте попадания",PlumPackFeatures.hitBubble);
        module(c,x+w+18,y+58,w,"HitParticles","Частицы при попадании",PlumPackFeatures.hitParticles);
        option(c,x+w+18,y+116,w,"Критические удары",PlumPackFeatures.triggerBotCritOnly);
        option(c,x+w+18,y+148,w,"Атака со спринтом",PlumPackFeatures.triggerBotWhileSprinting);
        value(c,x+12,y+124,"Target ESP animation: "+new String[]{"Pulse","Orbit","Wave","Scan","Soul"}[Math.max(0,Math.min(4,PlumPackFeatures.targetEspAnimation))]+" (ПКМ по Target ESP)");
        value(c,x+w+30,y+194,"Задержка: "+PlumPackFeatures.triggerBotDelayMs+" ms");
        value(c,x+w+30,y+216,"Дистанция: "+String.format(java.util.Locale.ROOT,"%.1f",PlumPackFeatures.triggerBotRange));
    }
    private void renderMovement(DrawContext c){int w=(contentW-18)/2,y=top+68;module(c,contentX,y,w,"Freecam","Свободное перемещение камеры",PlumPackFeatures.freecam);module(c,contentX+w+18,y,w,"Freelook","Свободный обзор: "+PlumBindManager.getBindName("freelook"),PlumPackFeatures.freelook);option(c,contentX+w+18,y+54,w,"Режим удержания (выкл. — toggle)",PlumPackFeatures.freelookHoldMode);module(c,contentX,y+66,w,"AutoSprint","Автоматический спринт",PlumPackFeatures.autoSprint);value(c,contentX,y+122,"Бинд Freelook по умолчанию: Left Alt");}
    private void renderVisual(DrawContext c){
        int w=(contentW-18)/2,y=top+68,x=contentX;
        module(c,x,y,w,"Array List","Список активных функций справа",PlumPackFeatures.arrayList);
        module(c,x+w+18,y,w,"China Hat","Конус над игроками",PlumPackFeatures.chinaHat);
        module(c,x,y+58,w,"Particles","Снежинки вокруг игрока",PlumPackFeatures.particles);
        module(c,x+w+18,y+58,w,"Block Overlay","Зелёный контур блока",PlumPackFeatures.blockOverlay);
        module(c,x,y+116,w,"Crosshair","Кастомный прицел",PlumPackFeatures.customCrosshair);
        module(c,x+w+18,y+116,w,"Fullbright","Максимальная яркость",PlumPackFeatures.fullbright);
        module(c,x,y+174,w,"WorldParticle","Частицы в мире",PlumPackFeatures.worldParticle);
        module(c,x+w+18,y+174,w,"ItemPhysic","Физика предметов",PlumPackFeatures.itemPhysic);
        module(c,x,y+232,w,"HitColor","Цвет при получении урона",PlumPackFeatures.hitColor);
        module(c,x+w+18,y+232,w,"Purple Sky","Фиолетовое небо",PlumPackFeatures.purpleSky);
        module(c,x,y+290,w,"Hitboxes","Контуры сущностей",PlumPackFeatures.hitboxes);
        module(c,x+w+18,y+290,w,"Aspect Ratio","Растянутая перспектива",PlumPackFeatures.aspectRatioEnabled);
        value(c,x+12,y+348,"Crosshair preset: "+new String[]{"Minecraft","CS 1.6 / CS2","Standoff 2","Valorant","Fortnite","Apex Legends","Overwatch 2","Quake"}[Math.max(0,Math.min(7,PlumPackFeatures.crosshairPreset))]+"  (ПКМ — следующий)");
        value(c,x+12,y+366,"HitColor: #"+Integer.toHexString(PlumPackFeatures.hitColorRgb)+"  •  Alpha "+Math.round(PlumPackFeatures.hitColorAlpha*100)+"%");
        value(c,x+12,y+384,"Aspect Ratio: "+String.format(java.util.Locale.ROOT,"%.2f:1",PlumPackFeatures.aspectRatio));
        slider(c,x+12,y+405,w-24,PlumPackFeatures.aspectRatio,1.12,1.87);
        value(c,x+12,y+428,"HitColor palette:");
        int[] colors={0x55FF55,0xFF4040,0x40A0FF,0xB36BFF,0xFFFF40,0xFF80D0,0xFFFFFF,0x20E0C0};
        for(int i=0;i<colors.length;i++){int sx=x+12+i*25;c.fill(sx,y+445,sx+19,y+459,0xFF000000|colors[i]);if(PlumPackFeatures.hitColorRgb==colors[i])c.fill(sx-1,y+444,sx+20,y+460,0xFFFFFFFF);}
        value(c,x+12,y+470,"HitColor mode: "+(PlumPackFeatures.hitColorMode==0?"Skin":"Full")+"  •  ПКМ по HitColor — сменить режим");
        value(c,x+12,y+484,"Full окрашивает также дополнительные слои, включая броню.");
        slider(c,x+12,y+490,w-24,PlumPackFeatures.hitColorAlpha,0.0,1.0);
        value(c,x+12,y+514,"WorldParticle style: "+(PlumPackFeatures.worldParticleStyle==0?"Snow":"Transparent squares")+"  (ПКМ по функции)");
    }
    private void renderPlayer(DrawContext c){int w=(contentW-18)/2,y=top+68;card(c,contentX,y,w,100,"PLAYER","Настройки игрока","Параметры HUD и положения рук доступны в соответствующих редакторах.");card(c,contentX+w+18,y,w,100,"HUD","FPS и координаты","Переключатели находятся во вкладке Visual.");}
    private void renderMisc(DrawContext c){
        int w=(contentW-18)/2,y=top+68,x=contentX;
        module(c,x,y,w,"Optimizer","Отключение тяжёлых эффектов",PlumPackFeatures.optimizer);
        module(c,x+w+18,y,w,"FPS Boost","Снижение нагрузки",PlumPackFeatures.fpsBoost);
        module(c,x,y+58,w,"Xray","Подсветка выбранных блоков",PlumPackFeatures.xray);
        module(c,x+w+18,y+58,w,"JumpCircles","Круг при отрыве от земли",PlumPackFeatures.jumpCircles);
        module(c,x,y+116,w,"WorldParticle","Снежинки / квадраты в мире",PlumPackFeatures.worldParticle);
        module(c,x+w+18,y+116,w,"Client Sounds","Звуки интерфейса и функций",PlumPackFeatures.clientSounds);
        value(c,x+12,y+180,"ПКМ по Xray переключает набор блоков.");
        value(c,x+12,y+202,"Алмазная руда • Железная руда • Спавнер • Сундук • Бочка");
        value(c,x+12,y+232,"Array List и позиции HUD настраиваются отдельно.");
    }
    private void renderConfigs(DrawContext c){int w=(contentW-18)/2,y=top+68;int x=contentX;c.fill(x,y,x+w,y+260,CARD);c.drawText(textRenderer,"СОХРАНЁННЫЕ CFG",x+14,y+14,PURPLE,true);List<String> configs=PlumPackConfig.listConfigs();if(configs.isEmpty())value(c,x+14,y+48,"Конфиги пока не созданы");else for(int i=0;i<Math.min(7,configs.size());i++){int yy=y+44+i*27;boolean active=i==Math.min(selectedConfig,configs.size()-1);c.fill(x+10,yy-4,x+w-10,yy+18,active?0xFF2A1B3B:0xFF171222);c.drawText(textRenderer,configs.get(i),x+18,yy+2,WHITE,false);if(configs.get(i).equals(PlumPackConfig.activeConfigName()))c.drawText(textRenderer,"●",x+w-25,yy+2,PURPLE,false);}int bx=x+w+18;card(c,bx,y,w,260,"CONFIG MANAGER","Папка .minecraft/Plum Pack","Сохранить, загрузить или удалить выбранный конфиг.");button(c,bx+12,y+144,w-24,28,"СОХРАНИТЬ default.cfg");button(c,bx+12,y+180,w-24,28,"ЗАГРУЗИТЬ ВЫБРАННЫЙ");button(c,bx+12,y+216,w-24,28,"УДАЛИТЬ ВЫБРАННЫЙ");}
    private void card(DrawContext c,int x,int y,int w,int h,String head,String line,String desc){c.fill(x,y,x+w,y+h,CARD);c.fill(x,y,x+2,y+h,PURPLE);c.drawText(textRenderer,head,x+14,y+14,PURPLE,true);c.drawText(textRenderer,line,x+14,y+43,WHITE,false);c.drawText(textRenderer,desc,x+14,y+64,MUTED,false);}
    private void module(DrawContext c,int x,int y,int w,String name,String desc,boolean enabled){c.fill(x,y,x+w,y+48,CARD);c.drawText(textRenderer,name,x+14,y+8,WHITE,true);c.drawText(textRenderer,desc,x+14,y+27,MUTED,false);toggle(c,x+w-44,y+15,enabled);}
    private void option(DrawContext c,int x,int y,int w,String name,boolean enabled){c.fill(x,y,x+w,y+28,0xFF171222);c.drawText(textRenderer,name,x+10,y+9,MUTED,false);toggle(c,x+w-38,y+7,enabled);}
    private void toggle(DrawContext c,int x,int y,boolean on){c.fill(x,y,x+28,y+14,on?0xFF8140C8:0xFF494052);c.fill(on?x+15:x+2,y+2,on?x+26:x+13,y+12,WHITE);}
    private void value(DrawContext c,int x,int y,String s){c.drawText(textRenderer,s,x,y,MUTED,false);}
    private void slider(DrawContext c,int x,int y,int w,double v,double min,double max){int k=x+(int)((v-min)/(max-min)*w);c.fill(x,y,x+w,y+4,0xFF443650);c.fill(x,y,k,y+4,PURPLE);c.fill(k-4,y-4,k+4,y+8,WHITE);}
    private void button(DrawContext c,int x,int y,int w,int h,String s){c.fill(x,y,x+w,y+h,0xFF3A2057);c.fill(x+1,y+1,x+w-1,y+h-1,0xFF1D142B);c.drawCenteredTextWithShadow(textRenderer,Text.literal(s),x+w/2,y+10,WHITE);}
    private int accent(){return 0xFF8F43DB+(int)(18*Math.sin(System.nanoTime()/500_000_000.0));}
    private int noticeColor(){return System.nanoTime()-noticeAt<3_000_000_000L?0xFFD8B8FF:MUTED;}
    private void notify(String s){notice=s;noticeAt=System.nanoTime();}
    @Override public boolean mouseClicked(Click click,boolean doubleClick){
        layout();double mx=click.x(),my=click.y();int b=click.button();if(b!=0&&b!=1)return super.mouseClicked(click,doubleClick);
        for(int i=0;i<TABS.length;i++){int y=top+66+i*39;if(hit(mx,my,left+10,y,side-20,30)&&b==0){tab=i;return true;}}
        int viewportTop=top+58,viewportBottom=top+ph-40;
        if(my<viewportTop||my>=viewportBottom)return super.mouseClicked(click,doubleClick);
        my+=scrollOffset;
        int w=(contentW-18)/2,y=top+68,x=contentX;
        if(tab==1){
            if(hit(mx,my,x,y,w,48)){if(b==0)PlumPackFeatures.targetEsp=!PlumPackFeatures.targetEsp;else PlumPackFeatures.targetEspAnimation=(PlumPackFeatures.targetEspAnimation+1)%5;save();return true;}
            if(hit(mx,my,x+w+18,y,w,48)){if(b==0)PlumPackFeatures.triggerBot=!PlumPackFeatures.triggerBot;else PlumPackFeatures.triggerBotCritOnly=!PlumPackFeatures.triggerBotCritOnly;save();return true;}
            if(hit(mx,my,x,y+58,w,48)&&b==0){PlumPackFeatures.hitBubble=!PlumPackFeatures.hitBubble;save();return true;}
            if(hit(mx,my,x+w+18,y+58,w,48)&&b==0){PlumPackFeatures.hitParticles=!PlumPackFeatures.hitParticles;save();return true;}
            if(hit(mx,my,x+w+18,y+116,w,28)&&b==0){PlumPackFeatures.triggerBotCritOnly=!PlumPackFeatures.triggerBotCritOnly;save();return true;}
            if(hit(mx,my,x+w+18,y+148,w,28)&&b==0){PlumPackFeatures.triggerBotWhileSprinting=!PlumPackFeatures.triggerBotWhileSprinting;save();return true;}
        }
        if(tab==2){if(hit(mx,my,x,y,w,48)&&b==0){PlumPackFeatures.freecam=!PlumPackFeatures.freecam;save();return true;}if(hit(mx,my,x+w+18,y,w,48)){if(b==0)PlumPackFeatures.freelook=!PlumPackFeatures.freelook;else PlumPackFeatures.freelookHoldMode=!PlumPackFeatures.freelookHoldMode;save();return true;}if(hit(mx,my,x+w+18,y+54,w,28)&&b==0){PlumPackFeatures.freelookHoldMode=!PlumPackFeatures.freelookHoldMode;PlumPackFeatures.freelook=false;save();return true;}if(hit(mx,my,x,y+66,w,48)&&b==0){PlumPackFeatures.autoSprint=!PlumPackFeatures.autoSprint;save();return true;}}
        if(tab==3){
            if(hit(mx,my,x,y,w,48)&&b==0){PlumPackFeatures.arrayList=!PlumPackFeatures.arrayList;save();return true;}
            if(hit(mx,my,x+w+18,y,w,48)&&b==0){PlumPackFeatures.chinaHat=!PlumPackFeatures.chinaHat;save();return true;}
            if(hit(mx,my,x,y+58,w,48)&&b==0){PlumPackFeatures.particles=!PlumPackFeatures.particles;save();return true;}
            if(hit(mx,my,x+w+18,y+58,w,48)&&b==0){PlumPackFeatures.blockOverlay=!PlumPackFeatures.blockOverlay;save();return true;}
            if(hit(mx,my,x,y+116,w,48)){if(b==0)PlumPackFeatures.customCrosshair=!PlumPackFeatures.customCrosshair;else PlumPackFeatures.crosshairPreset=(PlumPackFeatures.crosshairPreset+1)%8;save();return true;}
            if(hit(mx,my,x+w+18,y+116,w,48)&&b==0){PlumPackFeatures.fullbright=!PlumPackFeatures.fullbright;save();return true;}
            if(hit(mx,my,x,y+174,w,48)&&b==0){PlumPackFeatures.worldParticle=!PlumPackFeatures.worldParticle;save();return true;}
            if(hit(mx,my,x+w+18,y+174,w,48)&&b==0){PlumPackFeatures.itemPhysic=!PlumPackFeatures.itemPhysic;save();return true;}
            if(hit(mx,my,x,y+232,w,48)){if(b==0)PlumPackFeatures.hitColor=!PlumPackFeatures.hitColor;else PlumPackFeatures.hitColorMode=(PlumPackFeatures.hitColorMode+1)%2;save();return true;}
            if(hit(mx,my,x+w+18,y+232,w,48)&&b==0){PlumPackFeatures.purpleSky=!PlumPackFeatures.purpleSky;save();return true;}
            if(hit(mx,my,x,y+290,w,48)&&b==0){PlumPackFeatures.hitboxes=!PlumPackFeatures.hitboxes;save();return true;}
            if(hit(mx,my,x+w+18,y+290,w,48)&&b==0){PlumPackFeatures.aspectRatioEnabled=!PlumPackFeatures.aspectRatioEnabled;save();return true;}
            if(hit(mx,my,x+12,y+405,w-24,16)&&b==0){double p=Math.max(0,Math.min(1,(mx-(x+12.0))/(w-24.0)));PlumPackFeatures.aspectRatio=Math.round((1.12+p*.75)*100.0)/100.0;save();return true;}
            if(hit(mx,my,x+12,y+445,8*25,15)&&b==0){int index=Math.max(0,Math.min(7,(int)((mx-(x+12))/25)));int[] colors={0x55FF55,0xFF4040,0x40A0FF,0xB36BFF,0xFFFF40,0xFF80D0,0xFFFFFF,0x20E0C0};PlumPackFeatures.hitColorRgb=colors[index];save();return true;}
            if(hit(mx,my,x+12,y+490,w-24,16)&&b==0){double p=Math.max(0,Math.min(1,(mx-(x+12.0))/(w-24.0)));PlumPackFeatures.hitColorAlpha=(float)p;save();return true;}
            if(hit(mx,my,x+12,y+514,w-24,18)&&b==1){PlumPackFeatures.worldParticleStyle=(PlumPackFeatures.worldParticleStyle+1)%2;save();return true;}
        }
        if(tab==5){if(hit(mx,my,x,y,w,48)&&b==0){PlumPackFeatures.optimizer=!PlumPackFeatures.optimizer;save();return true;}if(hit(mx,my,x+w+18,y,w,48)&&b==0){PlumPackFeatures.fpsBoost=!PlumPackFeatures.fpsBoost;save();return true;}if(hit(mx,my,x,y+58,w,48)){if(b==0)PlumPackFeatures.xray=!PlumPackFeatures.xray;else PlumPackFeatures.xrayDiamond=!PlumPackFeatures.xrayDiamond;save();return true;}if(hit(mx,my,x+w+18,y+58,w,48)&&b==0){PlumPackFeatures.jumpCircles=!PlumPackFeatures.jumpCircles;save();return true;}if(hit(mx,my,x,y+116,w,48)&&b==0){PlumPackFeatures.worldParticle=!PlumPackFeatures.worldParticle;save();return true;}if(hit(mx,my,x+w+18,y+116,w,48)&&b==0){PlumPackFeatures.clientSounds=!PlumPackFeatures.clientSounds;save();return true;}}
        if(tab==6){List<String> configs=PlumPackConfig.listConfigs();if(hit(mx,my,x,y+40,w,190)&&!configs.isEmpty()){selectedConfig=Math.max(0,Math.min(configs.size()-1,(int)((my-(y+40))/27)));return true;}int bx=x+w+18;if(hit(mx,my,bx+12,y+144,w-24,28)&&b==0){notify(PlumPackConfig.saveConfig("default.cfg")?"Сохранён default.cfg":"Ошибка сохранения");return true;}if(hit(mx,my,bx+12,y+180,w-24,28)&&b==0&&!configs.isEmpty()){String n=configs.get(Math.min(selectedConfig,configs.size()-1));notify(PlumPackConfig.loadConfig(n)?"Загружен "+n:"Ошибка загрузки");return true;}if(hit(mx,my,bx+12,y+216,w-24,28)&&b==0&&!configs.isEmpty()){String n=configs.get(Math.min(selectedConfig,configs.size()-1));notify(PlumPackConfig.deleteConfig(n)?"Удалён "+n:"Нельзя удалить активный CFG");selectedConfig=0;return true;}}
        return super.mouseClicked(click,doubleClick);
    }
    private boolean hit(double mx,double my,int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
    private int enabledFeatureCount(){boolean[] flags={PlumPackFeatures.optimizer,PlumPackFeatures.fpsBoost,PlumPackFeatures.targetEsp,PlumPackFeatures.hitboxes,PlumPackFeatures.purpleSky,PlumPackFeatures.coordinates,PlumPackFeatures.fpsHud,PlumPackFeatures.aspectRatioEnabled,PlumPackFeatures.triggerBot,PlumPackFeatures.freecam,PlumPackFeatures.freelook,PlumPackFeatures.autoSprint,PlumPackFeatures.xray,PlumPackFeatures.arrayList,PlumPackFeatures.chinaHat,PlumPackFeatures.particles,PlumPackFeatures.blockOverlay,PlumPackFeatures.customCrosshair,PlumPackFeatures.itemPhysic,PlumPackFeatures.hitColor,PlumPackFeatures.fullbright,PlumPackFeatures.worldParticle,PlumPackFeatures.hitBubble,PlumPackFeatures.jumpCircles,PlumPackFeatures.hitParticles,PlumPackFeatures.clientSounds};int count=0;for(boolean flag:flags)if(flag)count++;return count;}\n    private void save(){int count=enabledFeatureCount();if(count!=lastEnabledFeatureCount){PlumPackSounds.feature(count>lastEnabledFeatureCount);lastEnabledFeatureCount=count;}PlumPackConfig.save();notify("Настройки сохранены");}
    @Override
    public boolean mouseScrolled(double mouseX,double mouseY,double horizontalAmount,double verticalAmount){
        layout();
        int viewportTop=top+58,viewportBottom=top+ph-40;
        if(mouseX>=contentX-6&&mouseX<=left+pw-12&&mouseY>=viewportTop&&mouseY<viewportBottom){
            int maxScroll=Math.max(0,contentHeightForTab()-Math.max(0,(viewportBottom-viewportTop)-10));
            if(maxScroll>0){
                tabScroll[tab]=Math.max(0,Math.min(maxScroll,tabScroll[tab]-(int)Math.signum(verticalAmount)*42));
                scrollOffset=tabScroll[tab];
                return true;
            }
        }
        return super.mouseScrolled(mouseX,mouseY,horizontalAmount,verticalAmount);
    }
    @Override public boolean keyPressed(KeyInput input){if(input.key()==256&&!closing){closing=true;closingAt=System.nanoTime();PlumPackSounds.menuClose();return true;}return super.keyPressed(input);}
    @Override public void removed(){PlumPackConfig.save();}
    @Override public boolean shouldPause(){return false;}
}
