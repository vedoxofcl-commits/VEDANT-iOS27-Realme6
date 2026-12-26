package com.vedant.ios27;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.*;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private HomeSurface surface;
    private final Handler clockHandler = new Handler();
    private final Runnable clockTick = new Runnable() { public void run() { if (surface != null) surface.invalidate(); clockHandler.postDelayed(this, 30_000L); } };
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(20,22,47));
        getWindow().setNavigationBarColor(Color.rgb(20,22,47));
        getWindow().getDecorView().setSystemUiVisibility(0);
        surface = new HomeSurface();
        setContentView(surface);
    }
    @Override protected void onResume() { super.onResume(); clockHandler.removeCallbacks(clockTick); clockHandler.post(clockTick); if (surface != null) surface.invalidate(); }
    @Override protected void onPause() { clockHandler.removeCallbacks(clockTick); super.onPause(); }

    private void launch(String pkg) {
        try {
            Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
            if (i != null) { startActivity(i); return; }
            Intent fallback = null;
            if (pkg.contains("dialer")) fallback = new Intent(Intent.ACTION_DIAL);
            else if (pkg.contains("messaging")) fallback = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING);
            else if (pkg.contains("camera")) fallback = new Intent("android.media.action.IMAGE_CAPTURE");
            else if (pkg.contains("settings")) fallback = new Intent(android.provider.Settings.ACTION_SETTINGS);
            else if (pkg.contains("photos")) fallback = new Intent(Intent.ACTION_VIEW).setType("image/*");
            else if (pkg.contains("documentsui")) fallback = new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*");
            else if (pkg.contains("youtube")) fallback = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.youtube.com"));
            else if (pkg.contains("chrome")) fallback = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com"));
            if (fallback != null && fallback.resolveActivity(getPackageManager()) != null) startActivity(fallback);
            else Toast.makeText(this, "App not available on this phone", Toast.LENGTH_SHORT).show();
        } catch (Exception e) { Toast.makeText(this, "Unable to open app", Toast.LENGTH_SHORT).show(); }
    }

    private class HomeSurface extends View {
        Paint p = new Paint(3); Canvas c; float sx, sy, density; int mode=0; float downX, downY; long downTime;
        final int white=Color.WHITE; final int muted=0xD9FFFFFF;
        final String[] names={"Phone","Messages","Camera","Photos","Settings","Music","Clock","Calendar","Files","Maps","YouTube","Chrome"};
        final String[] pkgs={"com.google.android.dialer","com.google.android.apps.messaging","com.android.camera2","com.google.android.apps.photos","com.android.settings","com.google.android.apps.youtube.music","com.google.android.deskclock","com.google.android.calendar","com.google.android.documentsui","com.google.android.apps.maps","com.google.android.youtube","com.android.chrome"};
        final int[] colors={0xFF48C78E,0xFF43A7F5,0xFF66758E,0xFFE2A7BC,0xFF8996A8,0xFFEA6682,0xFF5D9DEB,0xFFF4F4F4,0xFF9AA7B7,0xFF61B9A0,0xFFFF4545,0xFF5EA5F5};
        HomeSurface(){super(MainActivity.this); density=getResources().getDisplayMetrics().density; setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
        float dp(float v){return v*density;}
        void paint(int color){p.setColor(color);p.setStyle(Paint.Style.FILL);p.setShader(null);p.setShadowLayer(0,0,0,0);}
        void rr(float l,float t,float r,float b,float rad,int color){paint(color);c.drawRoundRect(l,t,r,b,rad,rad,p);}
        void txt(String s,float x,float y,float size,int color,boolean bold){paint(color);p.setTextSize(size);p.setTypeface(bold?Typeface.create("sans-serif",Typeface.BOLD):Typeface.create("sans-serif",Typeface.NORMAL));c.drawText(s,x,y,p);}
        void centered(String s,float x,float y,float size,int color,boolean bold){paint(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif",bold?1:0));c.drawText(s,x-p.measureText(s)/2,y,p);}
        @Override protected void onDraw(Canvas canvas){super.onDraw(canvas); c=canvas; sx=getWidth(); sy=getHeight();
            // Deep blue-violet wallpaper with soft aurora shapes.
            p.setShader(new LinearGradient(0,0,sx,sy, new int[]{0xFF10152F,0xFF292B58,0xFF536B88,0xFF17253D},null,Shader.TileMode.CLAMP)); c.drawRect(0,0,sx,sy,p); p.setShader(null);
            p.setShader(new RadialGradient(sx*.78f,sy*.28f,dp(220),new int[]{0x886F9FCB,0x003D7DAD},null,Shader.TileMode.CLAMP)); c.drawRect(0,0,sx,sy,p);p.setShader(null);
            if(mode==1){drawDrawer();return;} if(mode==2){drawControl();return;}
            drawStatus();
            txt(new SimpleDateFormat("EEEE, d MMMM",Locale.getDefault()).format(new Date()),dp(24),dp(83),dp(14),muted,true);
            centered(new SimpleDateFormat("h:mm",Locale.getDefault()).format(new Date()),sx/2,dp(154),dp(62),white,false);
            // Smart stack widget
            rr(dp(18),dp(177),sx-dp(18),dp(264),dp(23),0x4DFFFFFF);
            rr(dp(18),dp(177),sx-dp(18),dp(264),dp(23),0x20FFFFFF);
            txt("TUESDAY",dp(34),dp(202),dp(10),0xDFFFFFFF,true);
            txt(new SimpleDateFormat("d",Locale.getDefault()).format(new Date()),dp(34),dp(244),dp(34),white,true);
            txt("Your day, at a glance",dp(88),dp(222),dp(14),white,true);
            txt("Stay focused. Make it count.",dp(88),dp(242),dp(11),muted,false);
            // Search pill
            rr(dp(18),dp(279),sx-dp(18),dp(322),dp(22),0x42FFFFFF);
            centered("⌕   Search apps",sx/2,dp(306),dp(14),0xEFFFFFFF,false);
            // app grid
            float top=dp(354), side=dp(18), gap=(sx-2*side-4*dp(58))/3f;
            for(int i=0;i<12;i++){
                int col=i%4,row=i/4; float x=side+col*(dp(58)+gap)+dp(29), y=top+row*dp(91);
                drawAppIcon(i,x,y,dp(27)); centered(names[i],x,y+dp(48),dp(10),white,false);
            }
            // Dock glass
            rr(dp(13),sy-dp(94),sx-dp(13),sy-dp(17),dp(28),0x48FFFFFF);
            for(int i=0;i<4;i++){int idx=i; float x=sx*(.125f+.25f*i), y=sy-dp(56); drawAppIcon(idx,x,y,dp(25));}
            txt("Swipe up for apps  ·  Swipe down for controls",dp(22),sy-dp(103),dp(9),0xBFFFFFFF,false);
        }
        void drawStatus(){txt(new SimpleDateFormat("h:mm",Locale.getDefault()).format(new Date()),dp(22),dp(25),dp(12),white,true); centered("●  ●  ●",sx-dp(69),dp(25),dp(8),white,true); rr(sx-dp(43),dp(13),sx-dp(23),dp(24),dp(4),white); rr(sx-dp(22),dp(17),sx-dp(20),dp(20),dp(1),white);}
        void drawAppIcon(int i,float x,float y,float r){paint(colors[i]); p.setShadowLayer(dp(8),0,dp(4),0x33000000);c.drawRoundRect(x-r,y-r,x+r,y+r,dp(14),dp(14),p);p.clearShadowLayer(); centered(iconGlyph(i),x,y+dp(7),dp(24),i==7?0xFF333333:white,true);}
        String iconGlyph(int i){String[] g={"☎","●","◉","✿","⚙","♫","◷","▦","▤","⌖","▶","◉"};return g[i];}
        void drawDrawer(){drawStatus();txt("App Library",dp(24),dp(82),dp(28),white,true);rr(dp(18),dp(101),sx-dp(18),dp(144),dp(20),0x42FFFFFF);txt("⌕   Search",dp(34),dp(128),dp(14),white,false);int count=0;for(int i=0;i<names.length;i++){float x=dp(48)+(i%4)*(sx-dp(96))/3f,y=dp(197)+(i/4)*dp(100);drawAppIcon(i,x,y,dp(26));centered(names[i],x,y+dp(48),dp(10),white,false);count++;}txt("Tap an app to open",dp(24),sy-dp(35),dp(11),muted,false);}
        void drawControl(){drawStatus();txt("Control Center",dp(24),dp(82),dp(27),white,true);String[] labels={"Airplane Mode","Wi-Fi","Bluetooth","Focus","Brightness","Volume"};String[] glyph={"✈","⌁","ᛒ","◐","☼","◖"};for(int i=0;i<6;i++){int col=i%2,row=i/2;float l=dp(18)+col*(sx/2-dp(22)),t=dp(110)+row*dp(103);rr(l,t,l+sx/2-dp(28),t+dp(86),dp(20),0x55FFFFFF);centered(glyph[i],l+(sx/2-dp(28))/2,t+dp(37),dp(24),white,true);centered(labels[i],l+(sx/2-dp(28))/2,t+dp(65),dp(11),white,true);}rr(dp(18),dp(431),sx-dp(18),dp(493),dp(20),0x55FFFFFF);txt("Now Playing",dp(34),dp(458),dp(14),white,true);txt("No media playing",dp(34),dp(480),dp(11),muted,false);txt("Swipe up to return",dp(24),sy-dp(35),dp(11),muted,false);}
        @Override public boolean onTouchEvent(android.view.MotionEvent e){float x=e.getX(),y=e.getY();if(e.getAction()==MotionEvent.ACTION_DOWN){downX=x;downY=y;downTime=System.currentTimeMillis();return true;}if(e.getAction()==MotionEvent.ACTION_UP){float dy=y-downY,dx=x-downX;if(Math.abs(dy)>dp(55)){if(dy<0)mode= mode==2?0:1;else mode=2;invalidate();return true;}if(mode!=0){if(y<dp(75)&&mode==2){mode=0;}else if(mode==1){int col=Math.max(0,Math.min(3,(int)(x/(sx/4))));int row=Math.max(0,Math.min(2,(int)((y-dp(155))/dp(100))));int index=row*4+col;if(index<12)launch(pkgs[index]);}mode=0;invalidate();return true;}if(y>dp(335)&&y<sy-dp(105)){int col=Math.max(0,Math.min(3,(int)(x/(sx/4))));int row=Math.max(0,Math.min(2,(int)((y-dp(354))/dp(91))));int index=row*4+col;if(index<12)launch(pkgs[index]);return true;}if(y>dp(275)&&y<dp(330)){Intent i=new Intent(Intent.ACTION_ASSIST);try{startActivity(i);}catch(Exception ex){Toast.makeText(MainActivity.this,"Search is not available",Toast.LENGTH_SHORT).show();}return true;} }return true;}
    }
}
