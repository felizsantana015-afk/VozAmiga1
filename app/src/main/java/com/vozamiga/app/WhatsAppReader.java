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
 private WindowManager wm;private ImageButton button;private Speech speech;private boolean connected,refreshPending;
 private final Handler handler=new Handler(Looper.getMainLooper());private final Runnable refresh=()->{refreshPending=false;refreshOverlay();};
 private static boolean whatsapp(CharSequence p){return p!=null&&(p.toString().equals("com.whatsapp")||p.toString().equals("com.whatsapp.w4b"));}
 @Override protected void onServiceConnected(){connected=true;wm=(WindowManager)getSystemService(WINDOW_SERVICE);speech=new Speech(this,null);Speech.prefs(this).registerOnSharedPreferenceChangeListener(this);refreshOverlay();}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){if(!connected||refreshPending)return;refreshPending=true;handler.postDelayed(refresh,100);}
 private AccessibilityNodeInfo whatsappRoot(){AccessibilityNodeInfo root=getRootInActiveWindow();if(root!=null&&whatsapp(root.getPackageName()))return root;if(root!=null)root.recycle();
 for(AccessibilityWindowInfo w:getWindows()){if(w.getType()!=AccessibilityWindowInfo.TYPE_APPLICATION||(!w.isActive()&&!w.isFocused()))continue;AccessibilityNodeInfo r=w.getRoot();if(r!=null){if(whatsapp(r.getPackageName()))return r;r.recycle();}}return null;}
 private void refreshOverlay(){if(!connected)return;AccessibilityNodeInfo root=whatsappRoot();boolean show=root!=null;if(root!=null)root.recycle();if(show&&button==null)showButton();else if(!show&&button!=null){hideButton();if(speech!=null)speech.stop();}}
 private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private void showButton(){ImageButton b=new ImageButton(this);b.setImageResource(R.drawable.ic_voice);b.setScaleType(ImageView.ScaleType.FIT_CENTER);b.setPadding(dp(8),dp(8),dp(8),dp(8));GradientDrawable bg=new GradientDrawable();bg.setColor(Color.WHITE);bg.setShape(GradientDrawable.OVAL);b.setBackground(bg);b.setElevation(dp(8));b.setContentDescription("Escuchar último mensaje visible. Mantén presionado para detener.");b.setOnClickListener(v->readLatest());b.setOnLongClickListener(v->{if(speech!=null)speech.stop();return true;});
 WindowManager.LayoutParams p=new WindowManager.LayoutParams(dp(64),dp(64),WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);p.gravity=Gravity.END|Gravity.CENTER_VERTICAL;p.x=dp(12);try{wm.addView(b,p);button=b;}catch(RuntimeException ex){button=null;}}
 private void hideButton(){if(button!=null){try{wm.removeView(button);}catch(RuntimeException ignored){}button=null;}}
 private static class Candidate{final String text;final int bottom,top;Candidate(String t,Rect r){text=t;bottom=r.bottom;top=r.top;}}
 private static boolean messageId(String id){if(id==null)return false;String n=id.substring(id.lastIndexOf('/')+1);return n.equals("message_text")||n.equals("caption")||n.equals("message_caption")||n.equals("text_message");}
 private void readLatest(){AccessibilityNodeInfo root=whatsappRoot();if(root==null){speech.speak("Abre una conversación de WhatsApp.");return;}
 ArrayDeque<AccessibilityNodeInfo> q=new ArrayDeque<>();q.add(root);List<Candidate> found=new ArrayList<>();int inspected=0;
 while(!q.isEmpty()&&inspected++<3000){AccessibilityNodeInfo n=q.removeFirst();try{if(n.isVisibleToUser()&&!n.isEditable()&&messageId(n.getViewIdResourceName())){CharSequence t=n.getText();if(t!=null&&!t.toString().trim().isEmpty()){Rect r=new Rect();n.getBoundsInScreen(r);if(!r.isEmpty())found.add(new Candidate(t.toString(),r));}}for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i);if(c!=null)q.addLast(c);}}finally{n.recycle();}}
 while(!q.isEmpty())q.removeFirst().recycle();if(found.isEmpty()){speech.speak("No encontré un mensaje escrito visible. Mantén presionado el mensaje y cópialo. Abre VozAmiga y pulsa escuchar texto copiado.");return;}found.sort(Comparator.comparingInt((Candidate c)->c.bottom).thenComparingInt(c->c.top));speech.speak(found.get(found.size()-1).text);}
 @Override public void onSharedPreferenceChanged(SharedPreferences p,String key){if("engine".equals(key)){if(speech!=null)speech.close();speech=new Speech(this,null);}}
 @Override public void onInterrupt(){if(speech!=null)speech.stop();}
 @Override public boolean onUnbind(android.content.Intent i){cleanup();return super.onUnbind(i);}
 @Override public void onDestroy(){cleanup();super.onDestroy();}
 private void cleanup(){connected=false;refreshPending=false;handler.removeCallbacksAndMessages(null);hideButton();Speech.prefs(this).unregisterOnSharedPreferenceChangeListener(this);if(speech!=null){speech.close();speech=null;}}
}