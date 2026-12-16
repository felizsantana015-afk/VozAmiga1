package com.vozamiga.app;
import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import java.util.*;
public class WhatsAppReader extends AccessibilityService implements SharedPreferences.OnSharedPreferenceChangeListener{
 private WindowManager wm;private ImageButton button;private View selector;private Speech speech;private boolean connected,refreshPending;
 private final Handler handler=new Handler(Looper.getMainLooper());private final Runnable refresh=()->{refreshPending=false;refreshOverlay();};
 private static boolean whatsapp(CharSequence p){return p!=null&&(p.toString().equals("com.whatsapp")||p.toString().equals("com.whatsapp.w4b"));}
 @Override protected void onServiceConnected(){connected=true;wm=(WindowManager)getSystemService(WINDOW_SERVICE);speech=new Speech(this,null);Speech.prefs(this).registerOnSharedPreferenceChangeListener(this);refreshOverlay();}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){if(!connected||refreshPending)return;refreshPending=true;handler.postDelayed(refresh,100);}
 private AccessibilityNodeInfo whatsappRoot(){AccessibilityNodeInfo root=getRootInActiveWindow();if(root!=null&&whatsapp(root.getPackageName()))return root;if(root!=null)root.recycle();
 for(AccessibilityWindowInfo w:getWindows()){if(w.getType()!=AccessibilityWindowInfo.TYPE_APPLICATION||(!w.isActive()&&!w.isFocused()))continue;AccessibilityNodeInfo r=w.getRoot();if(r!=null){if(whatsapp(r.getPackageName()))return r;r.recycle();}}return null;}
 private void refreshOverlay(){if(!connected)return;AccessibilityNodeInfo root=whatsappRoot();boolean show=root!=null;if(root!=null)root.recycle();if(show&&button==null&&selector==null)showButton();else if(!show){hideSelector();hideButton();if(speech!=null)speech.stop();}}
 private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private void showButton(){ImageButton b=new ImageButton(this);b.setImageResource(R.drawable.ic_voice);b.setScaleType(ImageView.ScaleType.FIT_CENTER);b.setPadding(dp(8),dp(8),dp(8),dp(8));GradientDrawable bg=new GradientDrawable();bg.setColor(Color.WHITE);bg.setShape(GradientDrawable.OVAL);b.setBackground(bg);b.setElevation(dp(8));b.setContentDescription("Seleccionar mensaje para escuchar. Mantén presionado para detener.");b.setOnClickListener(v->chooseMessage());b.setOnLongClickListener(v->{if(speech!=null)speech.stop();return true;});
 WindowManager.LayoutParams p=new WindowManager.LayoutParams(dp(64),dp(64),WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);p.gravity=Gravity.END|Gravity.CENTER_VERTICAL;p.x=dp(12);try{wm.addView(b,p);button=b;}catch(RuntimeException ex){button=null;}}
 private void hideButton(){if(button!=null){try{wm.removeView(button);}catch(RuntimeException ignored){}button=null;}}
 private static class Candidate{final String text;final Rect bounds;Candidate(String t,Rect r){text=t;bounds=new Rect(r);}}
 private static boolean messageId(String id){if(id==null)return false;String n=id.substring(id.lastIndexOf('/')+1);return n.equals("message_text")||n.equals("caption")||n.equals("message_caption")||n.equals("text_message");}
 private List<Candidate> findMessages(){List<Candidate> found=new ArrayList<>();AccessibilityNodeInfo root=whatsappRoot();if(root==null)return found;
 ArrayDeque<AccessibilityNodeInfo> q=new ArrayDeque<>();q.add(root);int inspected=0;
 while(!q.isEmpty()&&inspected++<3000){AccessibilityNodeInfo n=q.removeFirst();try{if(n.isVisibleToUser()&&!n.isEditable()&&messageId(n.getViewIdResourceName())){CharSequence t=n.getText();if(t!=null&&!t.toString().trim().isEmpty()){Rect r=new Rect();n.getBoundsInScreen(r);if(!r.isEmpty())found.add(new Candidate(t.toString(),r));}}for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i);if(c!=null)q.addLast(c);}}finally{n.recycle();}}
 while(!q.isEmpty())q.removeFirst().recycle();return found;}
 private void chooseMessage(){if(selector!=null){hideSelector();return;}List<Candidate> found=findMessages();if(found.isEmpty()){speech.speak("No encontré mensajes escritos visibles. Mantén presionado el mensaje y elige compartir con Cristian VozAmiga, o cópialo y abre la aplicación.");return;}
 if(found.size()==1){speech.speak(found.get(0).text);return;}
 final List<Candidate> choices=new ArrayList<>(found);hideButton();
 FrameLayout layer=new FrameLayout(this);layer.setBackgroundColor(0x16000000);
 View marks=new View(this){final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 @Override protected void onDraw(Canvas c){super.onDraw(c);int[] origin=new int[2];getLocationOnScreen(origin);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(2));paint.setColor(0xffef4444);for(Candidate m:choices){RectF r=new RectF(m.bounds);r.offset(-origin[0],-origin[1]);r.inset(-dp(3),-dp(3));c.drawRoundRect(r,dp(8),dp(8),paint);}}
 @Override public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()==MotionEvent.ACTION_UP){int x=(int)e.getRawX(),y=(int)e.getRawY();Candidate chosen=null;long best=Long.MAX_VALUE;for(Candidate m:choices){Rect r=new Rect(m.bounds);r.inset(-dp(12),-dp(8));if(r.contains(x,y)){long area=(long)m.bounds.width()*m.bounds.height();if(area<best){best=area;chosen=m;}}}hideSelector();refreshOverlay();if(chosen!=null)speech.speak(chosen.text);else speech.stop();performClick();return true;}return true;}
 @Override public boolean performClick(){super.performClick();return true;}};
 layer.addView(marks,new FrameLayout.LayoutParams(-1,-1));TextView hint=new TextView(this);hint.setText("🔊 Toca el mensaje · ✕ Cancelar");hint.setTextSize(17);hint.setGravity(Gravity.CENTER);hint.setTextColor(Color.WHITE);hint.setBackgroundColor(0xffc51c35);FrameLayout.LayoutParams hp=new FrameLayout.LayoutParams(-1,dp(54),Gravity.TOP);layer.addView(hint,hp);hint.setOnClickListener(v->{hideSelector();speech.stop();refreshOverlay();});
 WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
 try{wm.addView(layer,p);selector=layer;speech.speak("Toca el mensaje que quieres escuchar.");}catch(RuntimeException ex){selector=null;refreshOverlay();speech.speak("No pude activar la selección. Comparte el texto con Cristian VozAmiga.");}}
 private void hideSelector(){if(selector!=null){View old=selector;selector=null;try{wm.removeView(old);}catch(RuntimeException ignored){}}}
 @Override public void onSharedPreferenceChanged(SharedPreferences p,String key){if("engine".equals(key)){if(speech!=null)speech.close();speech=new Speech(this,null);}}
 @Override public void onInterrupt(){if(speech!=null)speech.stop();}
 @Override public boolean onUnbind(android.content.Intent i){cleanup();return super.onUnbind(i);}
 @Override public void onDestroy(){cleanup();super.onDestroy();}
 private void cleanup(){connected=false;refreshPending=false;handler.removeCallbacksAndMessages(null);hideSelector();hideButton();Speech.prefs(this).unregisterOnSharedPreferenceChangeListener(this);if(speech!=null){speech.close();speech=null;}}
}