package com.vozamiga.app;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.*;
import android.graphics.Color;
public class ShareActivity extends Activity {
 private Speech speech;
 @Override public void onCreate(Bundle b){super.onCreate(b);Intent i=getIntent();CharSequence raw=Intent.ACTION_PROCESS_TEXT.equals(i.getAction())?i.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT):Intent.ACTION_SEND.equals(i.getAction())?i.getCharSequenceExtra(Intent.EXTRA_TEXT):null;String message=raw==null?"":raw.toString();
 ScrollView scroll=new ScrollView(this);LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(30,100,30,50);l.setBackgroundColor(0xff171a22);scroll.addView(l);setContentView(scroll);
 TextView t=new TextView(this);t.setText("Cristian VozAmiga");t.setTextColor(Color.WHITE);t.setTextSize(24);l.addView(t);
 EditText edit=new EditText(this);edit.setTextColor(Color.WHITE);edit.setHintTextColor(0xffb0b0b0);edit.setHint("Texto para escuchar");edit.setText(message);edit.setTextSize(19);edit.setMinLines(3);edit.setSingleLine(false);l.addView(edit);speech=new Speech(this,null);
 Button play=new Button(this);play.setText("🔊 Escuchar texto o selección");l.addView(play);play.setOnClickListener(v->{int a=edit.getSelectionStart(),z=edit.getSelectionEnd();String s=edit.getText().toString();if(a>=0&&z>=0&&a!=z)s=s.substring(Math.min(a,z),Math.max(a,z));speech.speak(s);});
 Button stop=new Button(this);stop.setText("Detener");l.addView(stop);stop.setOnClickListener(v->speech.stop());Button close=new Button(this);close.setText("Volver");l.addView(close);close.setOnClickListener(v->finish());if(!message.isEmpty())speech.speak(message);}
 @Override protected void onDestroy(){if(speech!=null)speech.close();super.onDestroy();}
}