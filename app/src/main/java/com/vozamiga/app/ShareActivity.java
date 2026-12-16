package com.vozamiga.app;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.*;
import android.graphics.Color;
public class ShareActivity extends Activity {
 private Speech speech;
 @Override public void onCreate(Bundle b){super.onCreate(b);CharSequence raw=Intent.ACTION_SEND.equals(getIntent().getAction())?getIntent().getCharSequenceExtra(Intent.EXTRA_TEXT):null;String message=raw==null?"":raw.toString();
 LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(30,100,30,40);l.setBackgroundColor(0xff171a22);setContentView(l);
 TextView t=new TextView(this);t.setText(message.isEmpty()?"No se recibió texto":"Texto listo para escuchar");t.setTextColor(Color.WHITE);t.setTextSize(24);l.addView(t);speech=new Speech(this,null);
 Button play=new Button(this);play.setText("🔊 Escuchar");l.addView(play);play.setEnabled(!message.isEmpty());play.setOnClickListener(v->speech.speak(message));
 Button stop=new Button(this);stop.setText("Detener");l.addView(stop);stop.setOnClickListener(v->speech.stop());Button close=new Button(this);close.setText("Volver");l.addView(close);close.setOnClickListener(v->finish());if(!message.isEmpty())speech.speak(message);}
 @Override protected void onDestroy(){if(speech!=null)speech.close();super.onDestroy();}
}