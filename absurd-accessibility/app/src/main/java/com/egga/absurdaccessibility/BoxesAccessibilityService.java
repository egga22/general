package com.egga.absurdaccessibility;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Bitmap;
import android.graphics.ColorSpace;
import android.graphics.Insets;
import android.graphics.Path;
import android.graphics.Rect;
import android.hardware.HardwareBuffer;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.Gravity;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowMetrics;
import android.view.accessibility.AccessibilityEvent;

public class BoxesAccessibilityService extends AccessibilityService implements GridOverlayView.Listener {
    private static BoxesAccessibilityService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private WindowManager windowManager;
    private GridOverlayView overlay;
    private boolean overlayAdded = false;
    private boolean roundPending = false;
    private boolean actionPending = false;

    public static void refreshIfRunning() {
        BoxesAccessibilityService s=instance;
        if(s!=null) s.handler.post(s::syncFromPrefs);
    }

    @Override protected void onServiceConnected(){
        super.onServiceConnected();
        instance=this;
        windowManager=(WindowManager)getSystemService(WINDOW_SERVICE);
        handler.postDelayed(this::syncFromPrefs,250);
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt(){ hideOverlay(); }
    @Override public boolean onUnbind(android.content.Intent intent){ hideOverlay(); if(instance==this)instance=null; return super.onUnbind(intent); }

    private void syncFromPrefs(){
        if(Prefs.boxesEnabled(this)){
            if(!overlayAdded&&!roundPending&&!actionPending) beginRound(100);
        } else {
            roundPending=false;
            actionPending=false;
            handler.removeCallbacksAndMessages(null);
            hideOverlay();
        }
    }

    private void beginRound(long delayMs){
        if(!Prefs.boxesEnabled(this)||roundPending||actionPending)return;
        roundPending=true;
        handler.postDelayed(()->{
            roundPending=false;
            if(!Prefs.boxesEnabled(this)||actionPending)return;
            hideOverlay();
            captureAndShow();
        },delayMs);
    }

    private void captureAndShow(){
        try {
            takeScreenshot(Display.DEFAULT_DISPLAY,getMainExecutor(),new TakeScreenshotCallback(){
                @Override public void onSuccess(ScreenshotResult screenshot){
                    Bitmap copy=null;
                    HardwareBuffer buffer=screenshot.getHardwareBuffer();
                    try{
                        ColorSpace cs=screenshot.getColorSpace();
                        Bitmap hw=Bitmap.wrapHardwareBuffer(buffer,cs);
                        if(hw!=null)copy=hw.copy(Bitmap.Config.ARGB_8888,false);
                    }catch(Throwable ignored){}finally{try{buffer.close();}catch(Throwable ignored){}}
                    showOverlay(copy);
                }
                @Override public void onFailure(int errorCode){ showOverlay(null); }
            });
        } catch(Throwable t){ showOverlay(null); }
    }

    private int navigationSafeBottomPx(){
        int fallback=Ui.dp(this,48);
        if(windowManager==null)return fallback;
        try{
            WindowMetrics metrics=windowManager.getCurrentWindowMetrics();
            WindowInsets wi=metrics.getWindowInsets();
            Insets nav=wi.getInsets(WindowInsets.Type.navigationBars() |
                    WindowInsets.Type.systemGestures() |
                    WindowInsets.Type.mandatorySystemGestures());
            return Math.max(fallback,nav.bottom);
        }catch(Throwable ignored){
            return fallback;
        }
    }

    private void showOverlay(Bitmap screenshot){
        if(!Prefs.boxesEnabled(this)||windowManager==null||actionPending)return;
        hideOverlay();
        overlay=new GridOverlayView(this);
        overlay.setListener(this);
        overlay.configure(Prefs.cols(this),Prefs.rows(this),Prefs.precision(this),Prefs.zoom(this),Prefs.labels(this),Prefs.info(this));
        overlay.setScreenshot(screenshot);

        // TYPE_ACCESSIBILITY_OVERLAY can still occupy the Pixel gesture-navigation area
        // even without layout-in-screen flags. Make the touch window physically shorter
        // so the bottom system-gesture strip is not part of Boxes at all.
        int height=WindowManager.LayoutParams.MATCH_PARENT;
        try{
            int displayHeight=windowManager.getCurrentWindowMetrics().getBounds().height();
            height=Math.max(Ui.dp(this,200),displayHeight-navigationSafeBottomPx());
        }catch(Throwable ignored){}

        int flags=WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        WindowManager.LayoutParams params=new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                height,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                flags,
                android.graphics.PixelFormat.TRANSLUCENT);
        params.gravity=Gravity.TOP|Gravity.START;
        params.setTitle("Absurd Accessibility — Boxes");
        try{
            windowManager.addView(overlay,params);
            overlayAdded=true;
            overlay.post(()->{
                int[]loc=new int[2];
                overlay.getLocationOnScreen(loc);
                overlay.setScreenBounds(new Rect(loc[0],loc[1],loc[0]+overlay.getWidth(),loc[1]+overlay.getHeight()));
            });
        }catch(Throwable t){overlay=null;overlayAdded=false;}
    }

    private void hideOverlay(){
        if(overlayAdded&&overlay!=null&&windowManager!=null){
            try{windowManager.removeViewImmediate(overlay);}catch(Throwable ignored){}
        }
        overlayAdded=false;
        overlay=null;
    }

    @Override public void onPointChosen(float screenX,float screenY){
        // Removing an accessibility overlay and dispatching a gesture in the same frame
        // can cause the tap to hit/disappear with the old overlay window. Give WindowManager
        // a moment to finish detaching it before injecting the real tap underneath.
        if(actionPending)return;
        actionPending=true;
        hideOverlay();
        handler.postDelayed(()->dispatchTapAfterOverlay(screenX,screenY),140);
    }

    private void dispatchTapAfterOverlay(float screenX,float screenY){
        if(!Prefs.boxesEnabled(this)){actionPending=false;return;}
        Path path=new Path();
        path.moveTo(screenX,screenY);
        GestureDescription g=new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path,0,90))
                .build();
        try{
            boolean accepted=dispatchGesture(g,new GestureResultCallback(){
                @Override public void onCompleted(GestureDescription d){
                    actionPending=false;
                    beginRound(360);
                }
                @Override public void onCancelled(GestureDescription d){
                    actionPending=false;
                    beginRound(220);
                }
            },null);
            if(!accepted){
                actionPending=false;
                beginRound(220);
            }
        }catch(Throwable t){
            actionPending=false;
            beginRound(220);
        }
    }

    @Override public void onSwipe(float sx,float sy,float ex,float ey,long durationMs){
        if(actionPending)return;
        actionPending=true;
        hideOverlay();
        handler.postDelayed(()->{
            if(!Prefs.boxesEnabled(this)){actionPending=false;return;}
            Path path=new Path();
            path.moveTo(sx,sy);
            path.lineTo(ex,ey);
            long duration=Math.max(100,Math.min(1200,durationMs));
            GestureDescription g=new GestureDescription.Builder()
                    .addStroke(new GestureDescription.StrokeDescription(path,0,duration))
                    .build();
            try{
                boolean accepted=dispatchGesture(g,new GestureResultCallback(){
                    @Override public void onCompleted(GestureDescription d){actionPending=false;beginRound(260);}
                    @Override public void onCancelled(GestureDescription d){actionPending=false;beginRound(180);}
                },null);
                if(!accepted){actionPending=false;beginRound(180);}
            }catch(Throwable t){actionPending=false;beginRound(180);}
        },110);
    }

    @Override public void onPauseRequested(){
        Prefs.get(this).edit().putBoolean(Prefs.BOXES_ENABLED,false).apply();
        actionPending=false;
        hideOverlay();
    }
}
