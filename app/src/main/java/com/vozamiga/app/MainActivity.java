package com.vozamiga.app;
import android.app.Activity;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.speech.tts.*;
import android.view.*;
import android.widget.*;
import java.util.*;
public class MainActivity extends Activity {
 private Speech speech;private TextView status,voiceStatus;private Spinner voiceSpinner,engineSpinner;private boolean populating=true;
 private static final int BG=0xff171a22,WHITE=0xfff6f7fb,MUTED=0xffc0c5d0,RED=0xffc51c35;
 @Override public void onCreate(Bundle b){super.onCreate(b);
 ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);
 LinearLayout body=new LinearLayout(this);body.setOrientation(1);body.setPadding(dp(22),dp(24),dp(22),dp(28));scroll.addView(body);setContentView(scroll);
 scroll.setOnApplyWindowInsetsListener((v,in)->{body.setPadding(dp(22)+in.getSystemWindowInsetLeft(),dp(24)+in.getSystemWindowInsetTop(),dp(22)+in.getSystemWindowInsetRight(),dp(28)+in.getSystemWindowInsetBottom());return in;});
 ImageView icon=new ImageView(this);icon.setImageResource(R.drawable.ic_voice);LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(80),dp(80));ip.gravity=Gravity.CENTER;body.addView(icon,ip);
 TextView title=label("Cristian VozAmiga",30,WHITE);title.setTypeface(null,Typeface.BOLD);title.setGravity(Gravity.CENTER);body.addView(title);
 TextView sub=label("Escucha tus mensajes. Sin barreras.",17,MUTED);sub.setGravity(Gravity.CENTER);body.addView(sub);
 status=label("",17,WHITE);body.addView(status);
 button(body,"1 • Activar lector de WhatsApp",RED,()->launch(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
 button(body,"2 • Abrir WhatsApp",0xff246b50,()->{Intent i=getPackageManager().getLaunchIntentForPackage("com.whatsapp");if(i==null)i=getPackageManager().getLaunchIntentForPackage("com.whatsapp.w4b");if(i!=null)launch(i);else Toast.makeText(this,"WhatsApp no está instalado",Toast.LENGTH_LONG).show();});
 button(body,"🔊 Escuchar instrucciones",0xff303644,()->speech.speak("Bienvenido a Cristian VozAmiga. Activa el lector en Accesibilidad. Abre una conversación de WhatsApp. Toca el botón rojo y después toca el mensaje que deseas escuchar. Mantén presionado el botón rojo para detener."));
 button(body,"📋 Escuchar texto copiado",0xff303644,()->{ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);ClipData clip=cm.getPrimaryClip();if(clip!=null&&clip.getItemCount()>0){CharSequence t=clip.getItemAt(0).getText();if(t!=null&&!t.toString().trim().isEmpty()){speech.speak(t.toString());return;}}speech.speak("No hay texto copiado. Copia primero el mensaje en WhatsApp.");});
 body.addView(label("Tu voz",22,WHITE));body.addView(label("Voces gratuitas de Android. La voz de ChatGPT requiere un servicio de pago independiente.",14,MUTED));voiceStatus=label("Cargando voces…",15,MUTED);body.addView(voiceStatus);
 body.addView(label("Motor de voz",15,MUTED));engineSpinner=spinner(body);
 body.addView(label("Voz en español (sin conexión)",15,MUTED));voiceSpinner=spinner(body);
 button(body,"🔊 Probar voz",RED,()->speech.speak("Hola, soy tu voz amiga. Ahora puedes escuchar tus mensajes de WhatsApp, con calma y claridad."));
 button(body,"Ajustes y descarga de voces",0xff303644,()->launch(new Intent("com.android.settings.TTS_SETTINGS")));
 body.addView(label("Velocidad de lectura",16,MUTED));SeekBar rate=new SeekBar(this);rate.setMax(80);rate.setProgress(Math.round((Speech.prefs(this).getFloat("rate",.95f)-.6f)*100));body.addView(rate);
 rate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean user){if(user)Speech.prefs(MainActivity.this).edit().putFloat("rate",.6f+p/100f).apply();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});
 body.addView(label("Privacidad: no guardamos tus mensajes. Solo se examinan los textos visibles al pulsar el botón. También puedes compartir o seleccionar texto y elegir Escuchar con Cristian VozAmiga.",14,MUTED));reloadSpeech();}
 private void reloadSpeech(){if(speech!=null)speech.close();populating=true;speech=new Speech(this,this::loadOptions);}
 private void loadOptions(){populating=true;engineSpinner.setOnItemSelectedListener(null);voiceSpinner.setOnItemSelectedListener(null);
 List<String> names=new ArrayList<>(),ids=new ArrayList<>();names.add("Motor predeterminado");ids.add("");
 for(TextToSpeech.EngineInfo e:speech.engines()){names.add(e.label==null?e.name:e.label);ids.add(e.name);}
 engineSpinner.setAdapter(adapter(names));engineSpinner.setSelection(Math.max(0,ids.indexOf(Speech.prefs(this).getString("engine",""))));
 engineSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> a){}public void onItemSelected(AdapterView<?> a,View v,int p,long id){if(populating||p>=ids.size())return;String s=ids.get(p);if(!s.equals(Speech.prefs(MainActivity.this).getString("engine",""))){Speech.prefs(MainActivity.this).edit().putString("engine",s).remove("voice").apply();reloadSpeech();}}});
 List<Voice> voices=speech.voices();List<String> labels=new ArrayList<>(),voiceIds=new ArrayList<>();labels.add("Automática (mejor disponible)");voiceIds.add("");
 for(Voice v:voices){labels.add(v.getLocale().getDisplayName(new Locale("es"))+" · "+v.getName());voiceIds.add(v.getName());}
 voiceSpinner.setAdapter(adapter(labels));voiceSpinner.setSelection(Math.max(0,voiceIds.indexOf(Speech.prefs(this).getString("voice",""))));
 voiceSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> a){}public void onItemSelected(AdapterView<?> a,View v,int p,long id){if(!populating&&p<voiceIds.size())Speech.prefs(MainActivity.this).edit().putString("voice",voiceIds.get(p)).apply();}});
 voiceStatus.setText(!speech.isReady()?"Motor no disponible. Selecciona otro.":voices.isEmpty()?"No hay voces en español instaladas. Abre Ajustes y descarga una.":voices.size()+" voces sin conexión disponibles.");engineSpinner.post(()->populating=false);}
 private ArrayAdapter<String> adapter(List<String> items){ArrayAdapter<String>a=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,items){@Override public View getView(int p,View v,ViewGroup parent){TextView t=(TextView)super.getView(p,v,parent);t.setTextColor(WHITE);t.setTextSize(16);t.setPadding(dp(10),dp(10),dp(10),dp(10));return t;}};a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);return a;}
 private Spinner spinner(LinearLayout l){Spinner s=new Spinner(this);s.setBackgroundColor(0xff303644);l.addView(s,new LinearLayout.LayoutParams(-1,dp(54)));return s;}
 @Override protected void onResume(){super.onResume();String enabled=Settings.Secure.getString(getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);ComponentName target=new ComponentName(this,WhatsAppReader.class);boolean ok=false;if(enabled!=null)for(String x:enabled.split(":"))if(target.equals(ComponentName.unflattenFromString(x)))ok=true;status.setText(ok?"● Lector activado":"○ Lector desactivado");status.setTextColor(ok?0xff80e4ac:WHITE);if(speech!=null&&speech.isReady())loadOptions();}
 @Override protected void onDestroy(){if(speech!=null)speech.close();super.onDestroy();}
 private void launch(Intent i){try{startActivity(i);}catch(Exception e){Toast.makeText(this,"No se pudo abrir. Busca Texto a voz en Ajustes.",Toast.LENGTH_LONG).show();}}
 private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(5),0,dp(5));return t;}
 private void button(LinearLayout l,String s,int color,Runnable click){Button b=new Button(this);b.setText(s);b.setTextColor(WHITE);b.setTextSize(17);b.setAllCaps(false);GradientDrawable bg=new GradientDrawable();bg.setColor(color);bg.setCornerRadius(dp(15));b.setBackground(bg);b.setMinHeight(dp(60));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(10);l.addView(b,p);b.setOnClickListener(v->click.run());}
}