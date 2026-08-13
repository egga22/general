package com.egga.absurdaccessibility;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Bitmap;
import android.graphics.ColorSpace;
import android.graphics.Path;
import android.graphics.Rect;
import android.hardware.HardwareBuffer;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

public class BoxesAccessibilityService extends AccessibilityService implements GridOverlayView.Listener {
    private static BoxesAccessibilityService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private WindowManager windowManager;
    private GridOverlayView overlay;
    private boolean overlayAdded = false;
    private boolean roundPending = false;

    public static void refreshIfRunning() { BoxesAccessibilityService s=instance; if(s!=null) s.handler.post(s::syncFromPrefs); }
    @Override protected void onServiceConnected(){ super.onServiceConnected(); instance=this; windowManager=(WindowManager)getSystemService(WINDOW_SERVICE); handler.postDelayed(this::syncFromPrefs,250); }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt(){ hideOverlay(); }
    @Override public boolean onUnbind(android.content.Intent intent){ hideOverlay(); if(instance==this)instance=null; return super.onUnbind(intent); }

    private void syncFromPrefs(){ if(Prefs.boxesEnabled(this)){ if(!overlayAdded&&!roundPending)beginRound(100); } else { roundPending=false; handler.removeCallbacksAndMessages(null); hideOverlay(); } }
    private void beginRound(long delayMs){ if(!Prefs.boxesEnabled(this)||roundPending)return; roundPending=true; handler.postDelayed(()->{ roundPending=false; if(!Prefs.boxesEnabled(this))return; hideOverlay(); captureAndShow(); },delayMs); }
    private void captureAndShow(){ try { takeScreenshot(Display.DEFAULT_DISPLAY,getMainExecutor(),new TakeScreenshotCallback(){ @Override public void onSuccess(ScreenshotResult screenshot){ Bitmap copy=null; HardwareBuffer buffer=screenshot.getHardwareBuffer(); try{ ColorSpace cs=screenshot.getColorSpace(); Bitmap hw=Bitmap.wrapHardwareBuffer(buffer,cs); if(hw!=null)copy=hw.copy(Bitmap.Config.ARGB_8888,false); }catch(Throwable ignored){}finally{try{buffer.close();}catch(Throwable ignored){}} showOverlay(copy); } @Override public void onFailure(int errorCode){ showOverlay(null); }}); } catch(Throwable t){ showOverlay(null); } }

    private void showOverlay(Bitmap screenshot){
        if(!Prefs.boxesEnabled(this)||windowManager==null)return;
        hideOverlay();
        overlay=new GridOverlayView(this);
        overlay.setListener(this);
        overlay.configure(Prefs.cols(this),Prefs.rows(this),Prefs.precision(this),Prefs.zoom(this),Prefs.labels(this),Prefs.info(this));
        overlay.setScreenshot(screenshot);

        // Important: do NOT extend the touchable accessibility overlay into Android's
        // system navigation areas. The old build used FLAG_LAYOUT_IN_SCREEN and
        // FLAG_LAYOUT_NO_LIMITS, which could intercept Pixel Home/Recents gestures.
        // Keeping this as a normal non-focusable, non-modal accessibility overlay
        // lets Android own its status/navigation regions while Boxes owns app content.
        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        WindowManager.LayoutParams params=new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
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

    private void hideOverlay(){ if(overlayAdded&&overlay!=null&&windowManager!=null){try{windowManager.removeViewImmediate(overlay);}catch(Throwable ignored){}} overlayAdded=false; overlay=null; }
    @Override public void onPointChosen(float screenX,float screenY){ hideOverlay(); Path path=new Path(); path.moveTo(screenX,screenY); GestureDescription g=new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path,0,80)).build(); try{ dispatchGesture(g,new GestureResultCallback(){@Override public void onCompleted(GestureDescription d){beginRound(420);}@Override public void onCancelled(GestureDescription d){beginRound(220);}},null);}catch(Throwable t){beginRound(220);} }
    @Override public void onSwipe(float sx,float sy,float ex,float ey,long durationMs){ hideOverlay(); Path path=new Path();path.moveTo(sx,sy);path.lineTo(ex,ey);long duration=Math.max(100,Math.min(1200,durationMs));GestureDescription g=new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path,0,duration)).build();try{dispatchGesture(g,new GestureResultCallback(){@Override public void onCompleted(GestureDescription d){beginRound(300);}@Override public void onCancelled(GestureDescription d){beginRound(180);}},null);}catch(Throwable t){beginRound(180);} }
    @Override public void onPauseRequested(){ Prefs.get(this).edit().putBoolean(Prefs.BOXES_ENABLED,false).apply(); hideOverlay(); }
}
