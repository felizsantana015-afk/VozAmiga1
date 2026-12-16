package com.vozamiga.app;
import android.content.*;
import android.speech.tts.*;
import android.widget.Toast;
import java.util.*;
final class Speech {
 private final Context ctx; private TextToSpeech tts; private boolean ready,closed; private String pending; private Runnable callback;
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("settings",Context.MODE_PRIVATE);}
 Speech(Context c,Runnable onReady){ctx=c.getApplicationContext();callback=onReady;String engine=prefs(ctx).getString("engine","");
 TextToSpeech.OnInitListener listener=status->new android.os.Handler(android.os.Looper.getMainLooper()).post(()->{if(closed)return;ready=status==TextToSpeech.SUCCESS;if(callback!=null)callback.run();if(pending!=null){String p=pending;pending=null;speak(p);}});
 tts=engine.isEmpty()?new TextToSpeech(ctx,listener):new TextToSpeech(ctx,listener,engine);}
 boolean isReady(){return ready;}
 List<Voice> voices(){List<Voice> out=new ArrayList<>();if(!ready||tts.getVoices()==null)return out;
 for(Voice v:tts.getVoices())if(v.getLocale().getLanguage().equals("es")&&!v.isNetworkConnectionRequired()&&(v.getFeatures()==null||!v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)))out.add(v);
 out.sort(Comparator.<Voice>comparingInt(v->rank(v)).reversed().thenComparing(Voice::getName));return out;}
 private static int rank(Voice v){String c=v.getLocale().getCountry();return v.getQuality()+(c.equals("DO")?300:c.equals("US")||c.equals("MX")||c.equals("419")?150:0);}
 void speak(String text){if(closed||text==null||text.trim().isEmpty())return;
 if(!ready){pending=text;Toast.makeText(ctx,"Preparando voz. Si no habla, revisa el motor.",Toast.LENGTH_LONG).show();return;}
 List<Voice> options=voices();if(options.isEmpty()){Toast.makeText(ctx,"Instala una voz en español sin conexión en Ajustes de voz.",Toast.LENGTH_LONG).show();return;}
 String selected=prefs(ctx).getString("voice","");Voice voice=options.get(0);for(Voice v:options)if(v.getName().equals(selected)){voice=v;break;}
 if(tts.setVoice(voice)==TextToSpeech.ERROR){Toast.makeText(ctx,"No se pudo seleccionar la voz.",Toast.LENGTH_LONG).show();return;}
 tts.setSpeechRate(prefs(ctx).getFloat("rate",.95f));tts.setPitch(1f);tts.stop();
 String rem=text.trim();int i=0,max=Math.min(3000,TextToSpeech.getMaxSpeechInputLength());
 while(!rem.isEmpty()){int end=Math.min(max,rem.length());if(end<rem.length()){int sp=rem.lastIndexOf(' ',end);if(sp>end/2)end=sp;else if(Character.isHighSurrogate(rem.charAt(end-1)))end--;}
 if(tts.speak(rem.substring(0,end),i==0?TextToSpeech.QUEUE_FLUSH:TextToSpeech.QUEUE_ADD,null,"voz-"+System.nanoTime()+"-"+i)==TextToSpeech.ERROR){Toast.makeText(ctx,"Error de voz",Toast.LENGTH_SHORT).show();break;}rem=rem.substring(end).trim();i++;}}
 void stop(){pending=null;if(tts!=null)tts.stop();}void close(){closed=true;stop();if(tts!=null)tts.shutdown();}
 List<TextToSpeech.EngineInfo> engines(){return tts==null?Collections.emptyList():tts.getEngines();}
}