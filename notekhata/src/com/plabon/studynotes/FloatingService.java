package com.plabon.studynotes;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.util.*;

// Floating Study Window: draggable bubble over other apps; tap expands a small
// study panel (quick note saved into the real notes, 25-min focus timer,
// open app, close). Needs "draw over other apps" permission, asked in-app.
public class FloatingService extends Service {
  WindowManager wm; View bubble, panel; boolean expanded=false;
  WindowManager.LayoutParams lp;
  Handler handler=new Handler(Looper.getMainLooper());
  long timerEnd=0; TextView timerTv; Runnable tick;
  @Override public IBinder onBind(Intent i){return null;}
  int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
  GradientDrawable round(int c,int r){GradientDrawable g=new GradientDrawable();
    g.setColor(c);g.setCornerRadius(dp(r));return g;}

  @Override public int onStartCommand(Intent intent,int flags,int startId){
    if(bubble!=null)return START_STICKY;
    if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
    wm=(WindowManager)getSystemService(WINDOW_SERVICE);
    int type=Build.VERSION.SDK_INT>=26
      ?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
      :WindowManager.LayoutParams.TYPE_PHONE;
    lp=new WindowManager.LayoutParams(dp(58),dp(58),type,
      WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
    lp.gravity=Gravity.TOP|Gravity.START;lp.x=dp(12);lp.y=dp(180);
    TextView b=new TextView(this);b.setText("📓");b.setTextSize(26);
    b.setGravity(Gravity.CENTER);b.setContentDescription("নোটখাতা ভাসমান জানালা");
    GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
      new int[]{0xFF4F46E5,0xFF0D9488});bg.setShape(GradientDrawable.OVAL);
    b.setBackground(bg);b.setElevation(dp(8));
    bubble=b;
    final int[] down={0,0,0,0};final boolean[] moved={false};
    b.setOnTouchListener((v,ev)->{
      switch(ev.getActionMasked()){
        case MotionEvent.ACTION_DOWN:
          down[0]=(int)ev.getRawX();down[1]=(int)ev.getRawY();down[2]=lp.x;down[3]=lp.y;
          moved[0]=false;return true;
        case MotionEvent.ACTION_MOVE:
          int dx=(int)ev.getRawX()-down[0],dy=(int)ev.getRawY()-down[1];
          if(Math.abs(dx)>dp(6)||Math.abs(dy)>dp(6))moved[0]=true;
          if(moved[0]&&!expanded){lp.x=down[2]+dx;lp.y=down[3]+dy;
            try{wm.updateViewLayout(bubble,lp);}catch(Exception e){}}
          return true;
        case MotionEvent.ACTION_UP:
          if(!moved[0])toggle();return true;
      }return false;});
    try{wm.addView(bubble,lp);}catch(Exception e){stopSelf();}
    return START_STICKY;
  }
  void toggle(){if(expanded)collapse();else expand();}
  void collapse(){
    expanded=false;
    try{if(panel!=null)wm.removeView(panel);}catch(Exception e){}
    panel=null;bubble.setVisibility(View.VISIBLE);
  }
  Button btn(String s,int bg,int fg){Button b=new Button(this);b.setText(s);
    b.setTextColor(fg);b.setTextSize(13);b.setAllCaps(false);
    b.setTypeface(Typeface.DEFAULT_BOLD);b.setBackground(round(bg,14));
    b.setMinHeight(dp(46));b.setPadding(dp(10),dp(6),dp(10),dp(6));return b;}
  void expand(){
    expanded=true;bubble.setVisibility(View.GONE);
    LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
    root.setBackground(round(0xFFFFFFFF,20));root.setElevation(dp(12));
    root.setPadding(dp(16),dp(14),dp(16),dp(16));
    LinearLayout hr=new LinearLayout(this);hr.setOrientation(LinearLayout.HORIZONTAL);
    hr.setGravity(Gravity.CENTER_VERTICAL);root.addView(hr);
    TextView t=new TextView(this);t.setText("📓 পড়ার জানালা");t.setTextSize(16);
    t.setTextColor(0xFF111827);t.setTypeface(Typeface.DEFAULT_BOLD);
    hr.addView(t,new LinearLayout.LayoutParams(0,-2,1));
    Button min=btn("—",0xFFF1F5F9,0xFF111827);
    hr.addView(min,new LinearLayout.LayoutParams(dp(46),dp(42)));
    min.setOnClickListener(v->collapse());
    Button close=btn("✕",0xFFFEE2E2,0xFFDC2626);
    LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(dp(46),dp(42));
    cp.leftMargin=dp(6);hr.addView(close,cp);
    close.setOnClickListener(v->stopSelf());
    EditText note=new EditText(this);
    note.setHint("দ্রুত নোট লিখো… (সেভ করলে নোটখাতায় যাবে)");
    note.setTextSize(14);note.setMinLines(2);note.setMaxLines(4);
    note.setBackground(round(0xFFF6F7F9,14));
    note.setPadding(dp(12),dp(10),dp(12),dp(10));
    LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2);
    np.topMargin=dp(12);root.addView(note,np);
    Button save=btn("💾 নোটে সেভ করো",0xFF4F46E5,Color.WHITE);
    LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,dp(48));
    sp.topMargin=dp(10);root.addView(save,sp);
    save.setOnClickListener(v->{String txt=note.getText().toString().trim();
      if(txt.isEmpty()){toast("আগে কিছু লিখো");return;}
      if(saveQuickNote(txt)){note.setText("");toast("নোট সেভ হয়েছে ✓");}
      else toast("সেভ হয়নি");});
    LinearLayout tr=new LinearLayout(this);tr.setOrientation(LinearLayout.HORIZONTAL);
    LinearLayout.LayoutParams trp=new LinearLayout.LayoutParams(-1,-2);
    trp.topMargin=dp(10);root.addView(tr,trp);
    timerTv=new TextView(this);timerTv.setText("⏱️ 25:00");timerTv.setTextSize(16);
    timerTv.setTextColor(0xFF111827);timerTv.setTypeface(Typeface.DEFAULT_BOLD);
    timerTv.setGravity(Gravity.CENTER);
    tr.addView(timerTv,new LinearLayout.LayoutParams(0,-2,1));
    Button start=btn("Focus শুরু",0xFFECFDF5,0xFF059669);
    tr.addView(start,new LinearLayout.LayoutParams(0,dp(46),1));
    start.setOnClickListener(v->startTimer(start));
    Button open=btn("📓 নোটখাতা খুলো",0xFFF1F5F9,0xFF111827);
    LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(-1,dp(48));
    op.topMargin=dp(10);root.addView(open,op);
    open.setOnClickListener(v->{Intent i=new Intent(this,MainActivity.class);
      i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);collapse();});
    panel=root;
    int type=Build.VERSION.SDK_INT>=26
      ?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
      :WindowManager.LayoutParams.TYPE_PHONE;
    WindowManager.LayoutParams pp=new WindowManager.LayoutParams(
      Math.min(dp(330),getResources().getDisplayMetrics().widthPixels-dp(24)),
      WindowManager.LayoutParams.WRAP_CONTENT,type,
      WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
    pp.gravity=Gravity.TOP|Gravity.START;
    pp.x=Math.max(0,Math.min(lp.x,getResources().getDisplayMetrics().widthPixels-dp(340)));
    pp.y=Math.max(dp(40),lp.y);
    pp.softInputMode=WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
    try{wm.addView(panel,pp);}catch(Exception e){expanded=false;bubble.setVisibility(View.VISIBLE);}
  }
  void startTimer(Button start){
    if(timerEnd>System.currentTimeMillis()){timerEnd=0;start.setText("Focus শুরু");
      if(timerTv!=null)timerTv.setText("⏱️ 25:00");return;}
    timerEnd=System.currentTimeMillis()+25*60*1000L;start.setText("থামাও");
    if(tick!=null)handler.removeCallbacks(tick);
    tick=new Runnable(){public void run(){
      long left=timerEnd-System.currentTimeMillis();
      if(timerEnd==0)return;
      if(left<=0){timerEnd=0;if(timerTv!=null)timerTv.setText("✅ শেষ!");
        start.setText("Focus শুরু");toast("⏱️ Focus শেষ — একটু বিশ্রাম নাও");return;}
      if(timerTv!=null)timerTv.setText(String.format(Locale.ENGLISH,
        "⏱️ %d:%02d",left/60000,(left/1000)%60));
      handler.postDelayed(this,500);}};
    handler.post(tick);
  }
  boolean saveQuickNote(String txt){
    try{File f=new File(getFilesDir(),"notes.json");
      JSONArray notes=f.exists()?new JSONArray(readAll(new FileInputStream(f))):new JSONArray();
      JSONObject o=new JSONObject();
      o.put("id",UUID.randomUUID().toString());
      o.put("book","দ্রুত নোট");o.put("subject","সাধারণ");o.put("topic","ভাসমান জানালা");
      String title=txt.split("\n")[0];
      o.put("title",title.length()>48?title.substring(0,48):title);
      o.put("body",txt);o.put("img","");o.put("tags","quick,floating");
      long now=System.currentTimeMillis();o.put("ts",now);o.put("createdAt",now);
      notes.put(o);
      File tmp=new File(getFilesDir(),"notes.json.tmp");
      FileOutputStream out=new FileOutputStream(tmp);
      out.write(notes.toString().getBytes("UTF-8"));out.flush();out.getFD().sync();out.close();
      if(!tmp.renameTo(f)){FileOutputStream o2=new FileOutputStream(f);
        o2.write(notes.toString().getBytes("UTF-8"));o2.close();tmp.delete();}
      return true;
    }catch(Exception e){return false;}
  }
  String readAll(InputStream in)throws Exception{ByteArrayOutputStream b=new ByteArrayOutputStream();
    byte[]buf=new byte[8192];int n;while((n=in.read(buf))>0)b.write(buf,0,n);in.close();
    return b.toString("UTF-8");}
  void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
  @Override public void onDestroy(){
    if(tick!=null)handler.removeCallbacks(tick);
    try{if(panel!=null)wm.removeView(panel);}catch(Exception e){}
    try{if(bubble!=null)wm.removeView(bubble);}catch(Exception e){}
    panel=null;bubble=null;super.onDestroy();
  }
}
