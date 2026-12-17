package com.plabon.studynotes;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.speech.tts.TextToSpeech;
import android.graphics.pdf.PdfDocument;
import android.graphics.pdf.PdfRenderer;
import android.database.Cursor;
import android.provider.OpenableColumns;
import android.media.ExifInterface;
import android.text.*;
import android.text.style.*;
import android.util.Base64;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
  static final int PURPLE=0xFF4F46E5, BLUE=0xFF0D9488, NAVY=0xFF111827, BG=0xFFF6F7F9, MUT=0xFF6B7280, AMBER=0xFFF59E0B;
  JSONArray notes=new JSONArray();
  String filterBook="সব বই", filterSubject="সব বিষয়", filterTag="সব tag", query=""; boolean favOnly=false; int filterColor=0;
  static final String[] LABEL_NAMES={"রং নেই","🔴 লাল — খুব গুরুত্বপূর্ণ","🟠 কমলা — পরীক্ষায় আসতে পারে","🟢 সবুজ — শেখা শেষ","🔵 নীল — পরে পড়ব","🟣 বেগুনি — কঠিন"};
  static final int[] LABEL_COLORS={0,0xFFDC2626,0xFFEA580C,0xFF059669,0xFF2563EB,0xFF7C3AED};
  JSONObject editing=null, current=null;
  Bitmap pendingBmp=null; boolean pendingDirty=false; java.util.List<Bitmap> pendingBmps=new ArrayList<>(); TextView fPageInfo; String viewerPageFile=null; boolean boardAddPage=false;
  EditText fBook,fSubject,fTopic,fTitle,fBody,fTags; ImageView fPreview;
  static final int REQ_GALLERY=11, REQ_CAMERA=12;
  TextToSpeech tts=null; boolean ttsReady=false, speaking=false;
  boolean atHome=false, lockOpen=false; java.util.Set<String> practiceKnown=new java.util.HashSet<>(), practiceUnknown=new java.util.HashSet<>(), practiceRevealed=new java.util.HashSet<>(); long practiceSeed=0; String summarySubject="সব বিষয়"; java.util.Set<String> summaryOff=new java.util.HashSet<>(); String targetSubject="সব বিষয়"; java.util.Set<String> targetKnown=new java.util.HashSet<>(), targetUnknown=new java.util.HashSet<>(), targetRevealed=new java.util.HashSet<>(); boolean targetApplied=false; String vivaSubject="সব বিষয়"; int vivaIdx=0, vivaScore=0; java.util.Set<String> vivaDone=new java.util.HashSet<>(), vivaWeak=new java.util.HashSet<>(); boolean vivaRevealed=false, vivaApplied=false; long vivaSeed=0; String cqSubject="সব বিষয়"; int cqIdx=0; java.util.Set<String> cqChecks=new java.util.HashSet<>(), cqDone=new java.util.HashSet<>(); java.util.Map<String,Integer> cqMarks=new java.util.HashMap<>(); boolean cqRevealed=false, cqApplied=false; long cqSeed=0; int mockToken=0; String pendingImport=null; long lastBack=0; boolean viewerOpen=false, boardNew=false, editorOpen=false, returnToEditor=false; String editorSnapshot="", savedEditorSnapshot=""; String[] savedEditorValues=null; java.util.List<Bitmap> savedPending=null; Bitmap boardSavedBmp=null; JSONObject viewerNote=null; Bitmap viewerBmp=null, viewerOrig=null; ZoomView zoomView; TextView zoomPct, viewerPageLabel; int viewerPageIdx=-1;

  int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
  GradientDrawable grad(int a,int b,float r){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b});g.setCornerRadius(dp((int)r));return g;}
  boolean dark(){return prefs().getBoolean("dark",false);}
  int bgC(){return dark()?0xFF0F1115:BG;}
  int cardC(){return dark()?0xFF1B1E26:Color.WHITE;}
  int inkC(){return dark()?0xFFF1F5F9:NAVY;}
  int mutC(){return dark()?0xFF94A3B8:MUT;}
  GradientDrawable cardBg(int c,float r){GradientDrawable g=new GradientDrawable();g.setColor(c==Color.WHITE?cardC():c);g.setCornerRadius(dp((int)r));g.setStroke(dp(1),dark()?0xFF2A2E3A:0xFFE9EBF1);return g;}
  TextView tv(String s,float sp,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);t.setTextColor(color==NAVY?inkC():color==MUT?mutC():color);if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);t.setLineSpacing(0,1.35f);return t;}
  Button btn(String s,int bg,int fg){Button b=new Button(this);b.setText(s);b.setTextColor(fg==NAVY?inkC():fg);b.setTextSize(14.5f);b.setTypeface(Typeface.DEFAULT_BOLD);b.setAllCaps(false);b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(dp(50));b.setElevation(bg==PURPLE?dp(3):0);b.setBackground(bg==PURPLE?grad(PURPLE,BLUE,16):cardBg(bg,16));b.setPadding(dp(16),dp(10),dp(16),dp(10));return b;}
  int tint(int c){if(dark())return Color.argb(255,(Color.red(c)+27*3)/4,(Color.green(c)+30*3)/4,(Color.blue(c)+38*3)/4);
    return Color.argb(255,(Color.red(c)+255*5)/6,(Color.green(c)+255*5)/6,(Color.blue(c)+255*5)/6);}
  View iconBadge(String icon,int accent,int size){TextView t=tv(icon,size*0.45f,NAVY,false);t.setGravity(Gravity.CENTER);
    GradientDrawable g=new GradientDrawable();g.setShape(GradientDrawable.OVAL);g.setColor(tint(accent));t.setBackground(g);
    t.setLayoutParams(new LinearLayout.LayoutParams(dp(size),dp(size)));return t;}
  void section(LinearLayout body,String title,String sub){
    LinearLayout h=row();body.addView(h,lp(-1,-2,26));
    LinearLayout t=col();h.addView(t,new LinearLayout.LayoutParams(0,-2,1));
    t.addView(tv(title,18,NAVY,true));
    if(sub!=null&&!sub.isEmpty())t.addView(tv(sub,12.5f,MUT,false));}
  View tile(String icon,String title,String sub,int accent,Runnable r){
    LinearLayout c=col();c.setBackground(cardBg(cardC(),20));pad(c,16,16,16,16);c.setElevation(dp(1));
    c.setMinimumHeight(dp(112));c.addView(iconBadge(icon,accent,44));
    c.addView(tv(title,15,NAVY,true),lp(-1,-2,12));
    if(sub!=null&&!sub.isEmpty()){TextView st=tv(sub,12,MUT,false);st.setMaxLines(2);c.addView(st,lp(-1,-2,3));}
    c.setContentDescription(title);c.setOnClickListener(v->r.run());return c;}
  void addTiles(LinearLayout body,java.util.List<View> tiles){
    for(int i=0;i<tiles.size();i+=2){LinearLayout r=row();r.setGravity(Gravity.TOP);body.addView(r,lp(-1,-2,12));
      r.addView(tiles.get(i),new LinearLayout.LayoutParams(0,-2,1));
      View gap=new View(this);r.addView(gap,new LinearLayout.LayoutParams(dp(12),1));
      if(i+1<tiles.size())r.addView(tiles.get(i+1),new LinearLayout.LayoutParams(0,-2,1));
      else r.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));}}
  View wideCard(String icon,String title,String sub,int accent,Runnable r){
    LinearLayout c=row();c.setBackground(cardBg(cardC(),20));pad(c,16,16,16,16);c.setElevation(dp(1));
    c.addView(iconBadge(icon,accent,48));
    LinearLayout t=col();t.setPadding(dp(14),0,0,0);c.addView(t,new LinearLayout.LayoutParams(0,-2,1));
    t.addView(tv(title,16,NAVY,true));t.addView(tv(sub,12.5f,MUT,false),lp(-1,-2,2));
    c.addView(tv("›",24,MUT,true));c.setContentDescription(title);c.setOnClickListener(v->r.run());return c;}
  int tab=0;
  LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
  LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
  void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
  LinearLayout.LayoutParams lp(int w,int h,int mt){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w,h);p.topMargin=dp(mt);return p;}

  @Override protected void onCreate(Bundle s){super.onCreate(s);load();touchStreak();updateWidget();scheduleDailyReminder();
    Uri data=getIntent().getData();
    for(JSONObject o:list())if(o.optLong("remindAt")>System.currentTimeMillis())scheduleReminder(o);
    if(data!=null && data.getQueryParameter("n")!=null)pendingImport=data.getQueryParameter("n");
    if(!prefs().getString("pinHash","").isEmpty())showLock();
    else startApp();
  }
  void startApp(){
    if(level().isEmpty()){showLevelPicker(true);return;}
    showHome();
    if(pendingImport!=null){String c=pendingImport;pendingImport=null;importCode(c);}}
  @Override public void setContentView(View v){stopSpeech();mockToken++;try{getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);}catch(Exception e){}super.setContentView(v);atHome=false;}
  long notesMtime=0;
  @Override protected void onResume(){super.onResume();
    try{File f=notesFile();
      if(!editorOpen&&f.exists()&&f.lastModified()>notesMtime+500){
        notesMtime=f.lastModified();load();notesMtime=f.lastModified();
        if(atHome)showHome();}
    }catch(Exception e){}}
  @Override protected void onDestroy(){stopSpeech();if(tts!=null){tts.shutdown();tts=null;}super.onDestroy();}
  @Override public void onBackPressed(){
    if(lockOpen){finish();return;}
    if(levelPickOpen){if(level().isEmpty()){toast("আগে তোমার level বেছে নাও 🎓");return;}
      levelPickOpen=false;showHome();return;}
    if(atHome&&tab!=0){tab=0;showHome();return;}
    if(atHome){long now=System.currentTimeMillis();
      if(now-lastBack<2000)finish();else{lastBack=now;toast("বের হতে আবার back চাপ দাও");}return;}
    if(viewerOpen){viewerOpen=false;
      if(returnToEditor){returnToEditor=false;restoreEditor();}
      else if(viewerNote!=null)showDetail(viewerNote);else showHome();}
    else if(editorOpen)leaveEditor();
    else showHome();}
  String editorState(){if(fBook==null)return "";
    return fBook.getText()+"\u0001"+fSubject.getText()+"\u0001"+fTopic.getText()+"\u0001"+fTags.getText()
      +"\u0001"+fTitle.getText()+"\u0001"+fBody.getText()+"\u0001"+pendingBmps.size();}
  void leaveEditor(){
    if(editorState().equals(editorSnapshot)){editorOpen=false;showHome();return;}
    new AlertDialog.Builder(this).setTitle("সেভ না করে বের হবে?")
      .setMessage("নোটে বদল আছে — সেভ না করলে এই বদলগুলো হারিয়ে যাবে।")
      .setPositiveButton("💾 সেভ করো",(d,w)->saveNote())
      .setNeutralButton("বের হও",(d,w)->{editorOpen=false;pendingBmps.clear();showHome();})
      .setNegativeButton("থাকো",null).show();
  }

  void captureEditor(){savedEditorValues=new String[]{fBook.getText().toString(),fSubject.getText().toString(),
      fTopic.getText().toString(),fTags.getText().toString(),fTitle.getText().toString(),fBody.getText().toString()};
    savedPending=new ArrayList<>(pendingBmps);savedEditorSnapshot=editorSnapshot;boardSavedBmp=null;returnToEditor=true;}
  void restoreEditor(){JSONObject o=editing;showEditor(o);
    if(savedEditorValues!=null){fBook.setText(savedEditorValues[0]);fSubject.setText(savedEditorValues[1]);
      fTopic.setText(savedEditorValues[2]);fTags.setText(savedEditorValues[3]);
      fTitle.setText(savedEditorValues[4]);fBody.setText(savedEditorValues[5]);}
    pendingBmps.clear();if(savedPending!=null)pendingBmps.addAll(savedPending);
    if(boardSavedBmp!=null&&!pendingBmps.contains(boardSavedBmp))pendingBmps.add(boardSavedBmp);
    pendingBmp=pendingBmps.isEmpty()?null:pendingBmps.get(pendingBmps.size()-1);
    if(fPreview!=null&&pendingBmp!=null)fPreview.setImageBitmap(pendingBmp);
    editorSnapshot=savedEditorSnapshot;updatePageInfo();}
  // ---------- storage ----------
  File notesFile(){return new File(getFilesDir(),"notes.json");}
  void load(){try{File f=notesFile();
    if(f.exists()){notes=new JSONArray(readAll(new FileInputStream(f)));}
    else{seed();save();}
  }catch(Exception e){
    // main file unreadable/corrupt: fall back to the last good backup copy
    try{File bak=new File(getFilesDir(),"notes.json.bak");
      if(bak.exists()){notes=new JSONArray(readAll(new FileInputStream(bak)));save();}
      else notes=new JSONArray();
    }catch(Exception e2){notes=new JSONArray();}
  }}
  // atomic save: write temp file, keep previous good copy as .bak, then rename.
  // A crash/power cut mid-save can no longer wipe every note.
  synchronized void save(){try{
    File tmp=new File(getFilesDir(),"notes.json.tmp");
    FileOutputStream o=new FileOutputStream(tmp);
    o.write(notes.toString().getBytes("UTF-8"));o.flush();o.getFD().sync();o.close();
    File cur=notesFile(),bak=new File(getFilesDir(),"notes.json.bak");
    if(cur.exists()){if(bak.exists())bak.delete();cur.renameTo(bak);}
    if(!tmp.renameTo(cur)){ // fallback: direct copy
      FileOutputStream o2=new FileOutputStream(cur);
      o2.write(notes.toString().getBytes("UTF-8"));o2.close();tmp.delete();}
    notesMtime=cur.lastModified();
  }catch(Exception e){}}
  String readAll(InputStream in)throws Exception{ByteArrayOutputStream b=new ByteArrayOutputStream();byte[]buf=new byte[8192];int n;while((n=in.read(buf))>0)b.write(buf,0,n);in.close();return b.toString("UTF-8");}
  void seed(){try{
    addSeed("HSC পদার্থবিজ্ঞান ১ম পত্র","পদার্থবিজ্ঞান","ভেক্টর","ভেক্টরের মূল সূত্র","• ডট গুণ: A·B = AB cosθ\n• ক্রস গুণ: |A×B| = AB sinθ\n• একক ভেক্টর: â = A/|A|\n\nমনে রাখো: ডট গুণ স্কেলার, ক্রস গুণ ভেক্টর।");
    addSeed("HSC উচ্চতর গণিত ১ম পত্র","উচ্চতর গণিত","ম্যাট্রিক্স","বিপরীত ম্যাট্রিক্স","A⁻¹ = adj(A) / det(A)\nশর্ত: det(A) ≠ 0\n\nধাপ: ১) det বের করো ২) সহগুণক ম্যাট্রিক্স ৩) transpose = adj");
    addSeed("HSC রসায়ন ১ম পত্র","রসায়ন","পর্যায় সারণি","পর্যায়বৃত্ত ধর্ম","বাম→ডান: আকার কমে, আয়নীকরণ শক্তি বাড়ে।\nউপর→নিচ: আকার বাড়ে, ধাতব ধর্ম বাড়ে।");
  }catch(Exception e){}}
  void addSeed(String book,String sub,String topic,String title,String body)throws Exception{
    JSONObject o=new JSONObject();o.put("id",UUID.randomUUID().toString());o.put("book",book);o.put("subject",sub);
    o.put("topic",topic);o.put("title",title);o.put("body",body);o.put("img","");o.put("ts",System.currentTimeMillis());o.put("sample",true);notes.put(o);
  }
  SharedPreferences prefs(){return getSharedPreferences("notekhata",MODE_PRIVATE);}
  List<JSONObject> list(){List<JSONObject> r=new ArrayList<>();for(int i=0;i<notes.length();i++){JSONObject o=notes.optJSONObject(i);if(o!=null&&!o.optBoolean("trash")&&!o.optBoolean("archived"))r.add(o);}
    int mode=prefs().getInt("sort",0);
    Collections.sort(r,(a,b)->{boolean pa=a.optBoolean("pin"),pb=b.optBoolean("pin");if(pa!=pb)return pa?-1:1;
      boolean fa=a.optBoolean("fav"),fb=b.optBoolean("fav");if(fa!=fb)return fa?-1:1;
      if(mode==1)return Long.compare(a.optLong("ts"),b.optLong("ts"));
      if(mode==2)return a.optString("title").compareToIgnoreCase(b.optString("title"));
      if(mode==3)return a.optString("subject").compareToIgnoreCase(b.optString("subject"));
      return Long.compare(b.optLong("ts"),a.optLong("ts"));});return r;}
  List<JSONObject> archiveList(){List<JSONObject> r=new ArrayList<>();for(int i=0;i<notes.length();i++){JSONObject o=notes.optJSONObject(i);if(o!=null&&o.optBoolean("archived")&&!o.optBoolean("trash"))r.add(o);}return r;}
  int wordCount(JSONObject o){String t=(o.optString("body")+" "+o.optString("ocrText")).trim();if(t.isEmpty())return 0;return t.split("\\s+").length;}
  List<JSONObject> trashList(){List<JSONObject> r=new ArrayList<>();for(int i=0;i<notes.length();i++){JSONObject o=notes.optJSONObject(i);if(o!=null&&o.optBoolean("trash"))r.add(o);}return r;}
  String storageText(){long total=0;File[] fs=getFilesDir().listFiles();if(fs!=null)for(File f:fs)total+=f.length();
    if(total<1024*1024)return Math.max(1,total/1024)+" KB";return String.format(Locale.ENGLISH,"%.1f MB",total/1048576.0);}
  Set<String> books(){LinkedHashSet<String> s=new LinkedHashSet<>();for(JSONObject o:list())s.add(o.optString("book"));return s;}
  Set<String> subjects(){LinkedHashSet<String> s=new LinkedHashSet<>();for(JSONObject o:list())s.add(o.optString("subject"));return s;}
  List<String> tagsOf(JSONObject o){List<String> r=new ArrayList<>();
    for(String t:o.optString("tags").split("[,\uFF0C]")){t=t.trim().replace("#","");if(!t.isEmpty()&&!r.contains(t))r.add(t);}return r;}
  Set<String> allTags(){LinkedHashSet<String> s=new LinkedHashSet<>();for(JSONObject o:list())s.addAll(tagsOf(o));return s;}
  int favCount(){int n=0;for(JSONObject o:list())if(o.optBoolean("fav"))n++;return n;}
  void logActivity(String type){try{
    JSONObject a=new JSONObject(prefs().getString("activity","{}"));
    String day=new SimpleDateFormat("yyyy-MM-dd",Locale.ENGLISH).format(new Date());
    JSONObject d=a.optJSONObject(day);if(d==null)d=new JSONObject();
    d.put(type,d.optInt(type)+1);a.put(day,d);
    prefs().edit().putString("activity",a.toString()).apply();}catch(Exception e){}}
  // multi-page: "pages" array of filenames; legacy single "img" = first page
  List<String> pages(JSONObject o){List<String> r=new ArrayList<>();JSONArray a=o.optJSONArray("pages");
    if(a!=null)for(int i=0;i<a.length();i++){String f=a.optString(i);if(!f.isEmpty())r.add(f);}
    if(r.isEmpty()&&!o.optString("img").isEmpty())r.add(o.optString("img"));return r;}
  void setPages(JSONObject o,List<String> ps)throws Exception{JSONArray a=new JSONArray();
    for(String f:ps)a.put(f);o.put("pages",a);o.put("img",ps.isEmpty()?"":ps.get(0));}
  String writePage(JSONObject o,Bitmap bmp)throws Exception{
    String name="img_"+o.optString("id")+"_"+System.currentTimeMillis()+"_"+new Random().nextInt(99999)+".jpg";
    FileOutputStream out=new FileOutputStream(new File(getFilesDir(),name));
    bmp.compress(Bitmap.CompressFormat.JPEG,85,out);out.close();return name;}
  void appendPage(JSONObject o,Bitmap bmp){try{List<String> ps=pages(o);ps.add(writePage(o,bmp));
    setPages(o,ps);o.put("ts",System.currentTimeMillis());save();}catch(Exception e){}}
  String remindText(JSONObject o){long t=o.optLong("remindAt");if(t<=0)return "";
    return new SimpleDateFormat("d MMM, h:mm a",Locale.ENGLISH).format(new Date(t));}
  void scheduleReminder(JSONObject o){
    try{AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
      Intent i=new Intent(this,ReminderReceiver.class);
      i.putExtra("title",o.optString("title"));i.putExtra("id",o.optString("id"));
      PendingIntent pi=PendingIntent.getBroadcast(this,o.optString("id").hashCode(),i,
        PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
      long t=o.optLong("remindAt");
      if(t>System.currentTimeMillis())am.set(AlarmManager.RTC_WAKEUP,t,pi);else am.cancel(pi);
    }catch(Exception e){}}
  void askNotifPermission(){if(Build.VERSION.SDK_INT>=33)
    try{requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},41);}catch(Exception e){}}
  void setReminder(JSONObject o,long when){try{o.put("remindAt",when);save();
    if(when>0){askNotifPermission();scheduleReminder(o);
      toast("🔔 Revision reminder: "+remindText(o));}
    else{scheduleReminder(o);toast("Reminder বন্ধ");}
    showDetail(o);}catch(Exception e){}}
  void showReminderDialog(JSONObject o){
    String[] names={"আগামীকাল সকাল ৯টা","৩ দিন পরে","৭ দিন পরে","৩০ দিন পরে","📅 নিজে তারিখ বেছে নাও","বন্ধ করো"};
    new AlertDialog.Builder(this).setTitle("🔔 Revision reminder")
      .setMessage(o.optLong("remindAt")>0?"এখন set আছে: "+remindText(o):"কবে এই নোটটা আবার পড়তে মনে করিয়ে দেব?")
      .setItems(names,(d,w)->{
        Calendar c=Calendar.getInstance();c.set(Calendar.HOUR_OF_DAY,9);c.set(Calendar.MINUTE,0);c.set(Calendar.SECOND,0);
        if(w==0){c.add(Calendar.DAY_OF_YEAR,1);setReminder(o,c.getTimeInMillis());}
        else if(w==1){c.add(Calendar.DAY_OF_YEAR,3);setReminder(o,c.getTimeInMillis());}
        else if(w==2){c.add(Calendar.DAY_OF_YEAR,7);setReminder(o,c.getTimeInMillis());}
        else if(w==3){c.add(Calendar.DAY_OF_YEAR,30);setReminder(o,c.getTimeInMillis());}
        else if(w==5)setReminder(o,0);
        else{Calendar now=Calendar.getInstance();
          new DatePickerDialog(this,(dp2,y,m,day)->{
            new TimePickerDialog(this,(tp,h,mi)->{Calendar cc=Calendar.getInstance();
              cc.set(y,m,day,h,mi,0);setReminder(o,cc.getTimeInMillis());},9,0,false).show();
          },now.get(Calendar.YEAR),now.get(Calendar.MONTH),now.get(Calendar.DAY_OF_MONTH)).show();}
      }).setNegativeButton("বাতিল",null).show();}

  // ---------- home ----------
  int nextReviewDays(int count){int[] d={1,3,7,15,30,60};return d[Math.min(Math.max(count,0),d.length-1)];}
  void completeReview(JSONObject o){try{int c=o.optInt("reviewCount")+1;int days=nextReviewDays(c);
    o.put("reviewCount",c);o.put("lastReviewed",System.currentTimeMillis());
    o.put("remindAt",System.currentTimeMillis()+days*86400000L);logActivity("review");save();scheduleReminder(o);
    toast("Revision হয়ে গেছে ✓ পরেরটা "+days+" দিন পর");}catch(Exception e){}}

  // ---------- v2.4.0: quick note, related notes, note dates ----------
  String dateText(long t){if(t<=0)return "—";
    return new SimpleDateFormat("d MMM yyyy",Locale.ENGLISH).format(new Date(t));}
  int relatedScore(JSONObject a,JSONObject b){int sc=0;
    if(!a.optString("topic").isEmpty()&&a.optString("topic").equals(b.optString("topic")))sc+=3;
    if(!a.optString("subject").isEmpty()&&a.optString("subject").equals(b.optString("subject")))sc+=2;
    if(!a.optString("book").isEmpty()&&a.optString("book").equals(b.optString("book")))sc+=1;
    for(String t:tagsOf(a))if(tagsOf(b).contains(t))sc+=2;
    return sc;}
  List<JSONObject> relatedNotes(JSONObject o){List<JSONObject> r=new ArrayList<>();
    for(JSONObject x:list())if(!x.optString("id").equals(o.optString("id"))&&relatedScore(o,x)>=2)r.add(x);
    Collections.sort(r,(a,b)->{int d=Integer.compare(relatedScore(o,b),relatedScore(o,a));
      return d!=0?d:Long.compare(b.optLong("ts"),a.optLong("ts"));});
    return r.size()>5?new ArrayList<>(r.subList(0,5)):r;}
  void showQuickNote(){
    LinearLayout box=col();pad(box,20,10,20,4);
    EditText t=new EditText(this);t.setHint("শিরোনাম (যেমন: আজকের সূত্র)");t.setTextSize(15);
    t.setTextColor(inkC());t.setHintTextColor(mutC());box.addView(t);
    EditText b=new EditText(this);b.setHint("নোটটা লেখো…");b.setTextSize(15);b.setMinLines(4);
    b.setGravity(Gravity.TOP);b.setTextColor(inkC());b.setHintTextColor(mutC());
    box.addView(b,lp(-1,-2,10));
    box.addView(tv("সেভ হবে: "+levelName()+" › সাধারণ › দ্রুত নোট — পরে বদলে সাজানো যাবে।",12,MUT,false),lp(-1,-2,8));
    new AlertDialog.Builder(this).setTitle("⚡ দ্রুত নোট").setView(box)
      .setPositiveButton("💾 সেভ করো",(d,w)->{String title=t.getText().toString().trim();
        String body=b.getText().toString().trim();
        if(title.isEmpty()&&body.isEmpty()){toast("কিছু লেখো আগে");return;}
        if(title.isEmpty())title=body.length()>40?body.substring(0,40)+"…":body;
        try{JSONObject o=new JSONObject();long now=System.currentTimeMillis();
          o.put("id",UUID.randomUUID().toString());o.put("book",levelName());
          o.put("subject","সাধারণ");o.put("topic","দ্রুত নোট");o.put("title",title);
          o.put("body",body);o.put("tags","দ্রুত নোট");o.put("img","");
          o.put("ts",now);o.put("createdAt",now);
          notes.put(o);logActivity("create");save();toast("দ্রুত নোট সেভ হয়েছে ✓");showDetail(o);
        }catch(Exception e){toast("সেভ হয়নি");}})
      .setNegativeButton("বাতিল",null).show();
  }

  // ---------- v2.8.0 local: study calendar + daily study reminder ----------
  String dailyRemindText(){int h=prefs().getInt("dailyRemindHour",20),m=prefs().getInt("dailyRemindMin",0);
    Calendar c=Calendar.getInstance();c.set(Calendar.HOUR_OF_DAY,h);c.set(Calendar.MINUTE,m);
    return new SimpleDateFormat("h:mm a",Locale.ENGLISH).format(c.getTime());}
  void scheduleDailyReminder(){
    try{AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
      Intent i=new Intent(this,ReminderReceiver.class);i.putExtra("type","daily");
      i.putExtra("title","আজকের পড়া");
      PendingIntent pi=PendingIntent.getBroadcast(this,987654,i,
        PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
      if(!prefs().getBoolean("dailyRemindOn",false)){am.cancel(pi);return;}
      Calendar c=Calendar.getInstance();
      c.set(Calendar.HOUR_OF_DAY,prefs().getInt("dailyRemindHour",20));
      c.set(Calendar.MINUTE,prefs().getInt("dailyRemindMin",0));
      c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);
      if(c.getTimeInMillis()<=System.currentTimeMillis())c.add(Calendar.DAY_OF_YEAR,1);
      am.setRepeating(AlarmManager.RTC_WAKEUP,c.getTimeInMillis(),AlarmManager.INTERVAL_DAY,pi);
    }catch(Exception e){}}
  int activityPoints(JSONObject d){if(d==null)return 0;
    return d.optInt("open")+d.optInt("review")*2+d.optInt("create")+d.optInt("task")
      +d.optInt("flash")+d.optInt("quiz")+d.optInt("mastered")*2+d.optInt("focus");}
  void showCalendar(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setGravity(Gravity.CENTER);back.setContentDescription("ফিরে যাও");
    hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  📅 পড়ার ক্যালেন্ডার",22,NAVY,true));
    root.addView(tv("শেষ ৩৫ দিনে কোন দিন কতটা পড়া হয়েছে — রং যত গাঢ়, পড়া তত বেশি। নিচের সংখ্যা = ওই দিনের পয়েন্ট।",13,MUT,false),lp(-1,-2,10));
    JSONObject act;try{act=new JSONObject(prefs().getString("activity","{}"));}catch(Exception e){act=new JSONObject();}
    int active=0,total=0;
    // weekday header (oldest day first, rows of 7)
    String[] wd={"শনি","রবি","সোম","মঙ্গল","বুধ","বৃহঃ","শুক্র"};
    LinearLayout grid=col();grid.setBackground(cardBg(cardC(),16));pad(grid,12,12,12,12);
    root.addView(grid,lp(-1,-2,12));
    Calendar start=Calendar.getInstance();start.add(Calendar.DAY_OF_YEAR,-34);
    // align first row label by actual weekday of each cell instead of fixed header
    for(int r=0;r<5;r++){LinearLayout rowL=row();grid.addView(rowL,lp(-1,-2,r==0?0:6));
      for(int colI=0;colI<7;colI++){Calendar c=(Calendar)start.clone();
        c.add(Calendar.DAY_OF_YEAR,r*7+colI);
        String key=new SimpleDateFormat("yyyy-MM-dd",Locale.ENGLISH).format(c.getTime());
        int pts=activityPoints(act.optJSONObject(key));
        if(pts>0)active++;total+=pts;
        boolean today=key.equals(new SimpleDateFormat("yyyy-MM-dd",Locale.ENGLISH).format(new Date()));
        LinearLayout cell=col();cell.setGravity(Gravity.CENTER);
        int colr=pts==0?(dark()?0xFF1E293B:0xFFF1F5F9):pts<3?0xFFA7F3D0:pts<6?0xFF34D399:pts<10?0xFF059669:0xFF065F46;
        GradientDrawable gd=new GradientDrawable();gd.setColor(colr);gd.setCornerRadius(dp(10));
        if(today)gd.setStroke(dp(2),AMBER);
        cell.setBackground(gd);pad(cell,2,8,2,8);
        cell.setContentDescription(key+" — "+pts+" পয়েন্ট");
        int ink=pts>=6?Color.WHITE:NAVY;
        cell.addView(tv(new SimpleDateFormat("d MMM",Locale.ENGLISH).format(c.getTime()),10,ink,true));
        cell.addView(tv(pts>0?pts+"":"·",13,ink,true));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1);
        if(colI>0)cp.leftMargin=dp(6);rowL.addView(cell,cp);}}
    LinearLayout sum=col();sum.setBackground(grad(0xFF059669,BLUE,16));pad(sum,16,14,16,14);
    root.addView(sum,lp(-1,-2,12));
    sum.addView(tv("শেষ ৩৫ দিনে "+active+" দিন পড়া হয়েছে  •  মোট "+total+" পয়েন্ট",16,Color.WHITE,true));
    sum.addView(tv("🔥 Streak: "+streakDays()+" দিন  •  আজ: "+todayPoints()+"/"+dailyGoal()+" পয়েন্ট",13,Color.WHITE,false));
    // daily reminder controls
    LinearLayout rc=col();rc.setBackground(cardBg(cardC(),16));pad(rc,16,14,16,14);
    root.addView(rc,lp(-1,-2,12));
    boolean on=prefs().getBoolean("dailyRemindOn",false);
    rc.addView(tv("🔔 প্রতিদিন পড়ার reminder",16,NAVY,true));
    rc.addView(tv(on?"চালু আছে — প্রতিদিন "+dailyRemindText()+"-এ মনে করিয়ে দেবে।":"বন্ধ আছে — চালু করলে প্রতিদিন একই সময়ে পড়তে মনে করিয়ে দেবে।",13,MUT,false),lp(-1,-2,6));
    Button setT=btn(on?"⏰ সময় বদলাও ("+dailyRemindText()+")":"⏰ সময় ঠিক করে চালু করো",PURPLE,Color.WHITE);
    rc.addView(setT,lp(-1,dp(50),12));
    setT.setOnClickListener(v->new TimePickerDialog(this,(tp,h,m)->{
      prefs().edit().putBoolean("dailyRemindOn",true).putInt("dailyRemindHour",h).putInt("dailyRemindMin",m).apply();
      askNotifPermission();scheduleDailyReminder();
      toast("🔔 প্রতিদিন "+dailyRemindText()+"-এ reminder আসবে");showCalendar();
    },prefs().getInt("dailyRemindHour",20),prefs().getInt("dailyRemindMin",0),false).show());
    if(on){Button off=btn("🔕 Reminder বন্ধ করো",Color.WHITE,0xFFDC2626);
      rc.addView(off,lp(-1,dp(50),10));
      off.setOnClickListener(v->{prefs().edit().putBoolean("dailyRemindOn",false).apply();
        scheduleDailyReminder();toast("দৈনিক reminder বন্ধ");showCalendar();});}
    root.addView(tv("সৎ কথা: reminder inexact alarm-এ চলে, তাই ফোনের battery saving-এর কারণে মাঝে মাঝে কয়েক মিনিট দেরি হতে পারে। Notification permission না দিলে reminder দেখা যাবে না।",12,MUT,false),lp(-1,-2,12));
    setContentView(sv);
  }
  void showTodayQueue(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);back.setMinWidth(dp(48));back.setMinHeight(dp(48));back.setGravity(Gravity.CENTER);
    back.setContentDescription("ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  🎯 আজকের পড়া",22,NAVY,true));
    root.addView(tv("আগে due revision, তারপর শিখছি/প্রিয় নোট, শেষে অনেকদিন না-পড়া নোট — একসাথে সর্বোচ্চ ১০টা।",13,MUT,false),lp(-1,-2,10));
    long now=System.currentTimeMillis();List<JSONObject> q=new ArrayList<>();
    List<JSONObject> due=new ArrayList<>(),learn=new ArrayList<>(),old=new ArrayList<>();
    for(JSONObject o:list()){if(o.optLong("remindAt")>0&&o.optLong("remindAt")<=now)due.add(o);
      else if(!"mastered".equals(o.optString("mastery"))&&(o.optBoolean("fav")||"learning".equals(o.optString("mastery"))))learn.add(o);
      else if(!"mastered".equals(o.optString("mastery")))old.add(o);}
    Collections.sort(due,(a,b)->Long.compare(a.optLong("remindAt"),b.optLong("remindAt")));
    Collections.sort(old,(a,b)->Long.compare(Math.max(a.optLong("lastReviewed"),a.optLong("lastOpened")),Math.max(b.optLong("lastReviewed"),b.optLong("lastOpened"))));
    q.addAll(due);q.addAll(learn);q.addAll(old);if(q.size()>10)q=new ArrayList<>(q.subList(0,10));
    if(q.isEmpty())root.addView(tv("🎉 আজকের পড়া শেষ — সব নোট শেখা হয়ে গেছে!",16,NAVY,true),lp(-1,-2,18));
    int i=1;
    for(JSONObject o:q){final JSONObject fo=o;
      LinearLayout rc=row();rc.setBackground(cardBg(cardC(),16));pad(rc,14,12,14,12);
      LinearLayout rt=col();rc.addView(rt,new LinearLayout.LayoutParams(0,-2,1));
      String why=o.optLong("remindAt")>0&&o.optLong("remindAt")<=now?"⏰ Revision due":o.optBoolean("fav")?"⭐ প্রিয়":"📖 পড়া বাকি";
      rt.addView(tv(i+". "+o.optString("title"),15,NAVY,true));
      rt.addView(tv(o.optString("subject")+" › "+o.optString("topic")+"  •  "+why,12,MUT,false));i++;
      Button done=btn("পড়া শেষ ✓",Color.WHITE,0xFF059669);done.setTextSize(12);rc.addView(done);
      done.setOnClickListener(v->{completeReview(fo);showTodayQueue();});
      rc.setOnClickListener(v->showDetail(fo));root.addView(rc,lp(-1,-2,8));}
    setContentView(sv);
  }

  // ---------- v8.2.0: study level (first entry select, changeable later) ----------
  boolean levelPickOpen=false;
  static final String[][] LEVELS={
    {"primary","🌱","প্রাথমিক","১ম–৫ম শ্রেণি","বাংলা • English • গণিত • বিজ্ঞান • ধর্ম"},
    {"jsc","🎒","ষষ্ঠ–অষ্টম / JSC","৬ষ্ঠ–৮ম শ্রেণি","বাংলা • English • গণিত • বিজ্ঞান • ICT • ধর্ম"},
    {"ssc","📘","SSC","৯ম–১০ম শ্রেণি","বিজ্ঞান / মানবিক / ব্যবসায় — বোর্ড পরীক্ষা"},
    {"hsc","🎓","HSC","একাদশ–দ্বাদশ শ্রেণি","বিজ্ঞান / মানবিক / ব্যবসায় — বোর্ড পরীক্ষা"},
    {"university","🏛️","বিশ্ববিদ্যালয়","অনার্স / মাস্টার্স","নিজের বিভাগের বিষয় অনুযায়ী"},
    {"job","💼","চাকরি / ভর্তি প্রস্তুতি","BCS • ব্যাংক • সরকারি চাকরি • ভর্তি","বাংলা • English • গণিত • সাধারণ জ্ঞান • ICT"}};
  String level(){return prefs().getString("studyLevel","");}
  String[] levelInfo(){for(String[] l:LEVELS)if(l[0].equals(level()))return l;return LEVELS[3];}
  String levelName(){return levelInfo()[2];}
  // which study modules belong to which level; tools are for everyone
  boolean levelShows(String id){
    String lv=level(); if(lv.isEmpty()||lv.equals("hsc")||lv.equals("university"))return true;
    java.util.Set<String> hide=new java.util.HashSet<>();
    if(lv.equals("primary"))hide.addAll(java.util.Arrays.asList("formula","gpa","ict-tools","syllabus","cq-practice","bangla-literature","biology","chemistry","physics","higher-math","ict-revision","statistics","geography","civics","slide-rule","vernier","chem-tools","periodic-table","logic","psychology","sociology","social-work","economics","accounting","business","finance","marketing"));
    else if(lv.equals("jsc"))hide.addAll(java.util.Arrays.asList("gpa","syllabus","cq-practice","logic","psychology","sociology","social-work","accounting","business","finance","marketing"));
    else if(lv.equals("ssc"))hide.addAll(java.util.Arrays.asList("syllabus","logic","psychology","sociology","social-work","finance","marketing"));
    else if(lv.equals("job"))hide.addAll(java.util.Arrays.asList("syllabus","gpa","agriculture","home-science","physical-ed","social-work"));
    return !hide.contains(id);
  }
  String levelSubjects(){
    String lv=level();
    if(lv.equals("primary"))return "বাংলা, English, গণিত, বিজ্ঞান, বাংলাদেশ ও বিশ্বপরিচয়, ধর্ম";
    if(lv.equals("jsc"))return "বাংলা, English, গণিত, বিজ্ঞান, ICT, বাংলাদেশ ও বিশ্বপরিচয়, ধর্ম, কৃষি/গার্হস্থ্য";
    if(lv.equals("ssc"))return "বাংলা, English, গণিত, ICT, ধর্ম + বিজ্ঞান/মানবিক/ব্যবসায়ের বিষয়";
    if(lv.equals("university"))return "নিজের বিভাগের কোর্স অনুযায়ী বই › বিষয় › টপিক সাজাও";
    if(lv.equals("job"))return "বাংলা, English, গণিত, সাধারণ জ্ঞান, ICT, মানসিক দক্ষতা";
    return "বাংলা, English, ICT + বিজ্ঞান/মানবিক/ব্যবসায়ের বিষয়";
  }
  String levelBookHint(){
    String lv=level();
    if(lv.equals("primary"))return "যেমন: আমার বাংলা বই (৫ম শ্রেণি)";
    if(lv.equals("jsc"))return "যেমন: গণিত (৮ম শ্রেণি)";
    if(lv.equals("ssc"))return "যেমন: পদার্থবিজ্ঞান (SSC)";
    if(lv.equals("university"))return "যেমন: কোর্সের বই / স্লাইডের নাম";
    if(lv.equals("job"))return "যেমন: BCS সাধারণ জ্ঞান";
    return "যেমন: HSC পদার্থবিজ্ঞান ১ম পত্র";
  }
  // fresh installs get example notes for their own level, not HSC ones.
  // Only replaces notes when every existing note is still an untouched sample.
  void ensureLevelSeeds(){
    boolean allSample=notes.length()>0;
    for(int i=0;i<notes.length();i++){JSONObject o=notes.optJSONObject(i);
      if(o==null||!o.optBoolean("sample")){allSample=false;break;}}
    if(!allSample)return;
    String lv=level(); if(lv.equals("hsc"))return;
    notes=new JSONArray();
    try{
      if(lv.equals("primary")){
        addSeed("আমার বাংলা বই (৫ম শ্রেণি)","বাংলা","ব্যাকরণ","বিশেষ্য পদ","যে পদ দিয়ে কোনো ব্যক্তি, বস্তু, স্থান বা ভাবের নাম বোঝায় তাকে বিশেষ্য পদ বলে।\nযেমন: ঢাকা, বই, সততা।");
        addSeed("প্রাথমিক গণিত (৫ম শ্রেণি)","গণিত","ভগ্নাংশ","ভগ্নাংশ যোগ","হর একই হলে লব যোগ হয়।\nযেমন: ১/৪ + ২/৪ = ৩/৪।");
        addSeed("English (Class 5)","English","Grammar","Present Simple","I play. He plays.\nHe/She/It-এর পরে verb-এর সঙ্গে s/es যোগ হয়।");
      }else if(lv.equals("jsc")){
        addSeed("গণিত (৮ম শ্রেণি)","গণিত","বীজগণিত","(a+b)²-এর সূত্র","(a+b)² = a² + 2ab + b²\n(a−b)² = a² − 2ab + b²");
        addSeed("বিজ্ঞান (৮ম শ্রেণি)","বিজ্ঞান","কোষ","কোষের অংশ","কোষপ্রাচীর, কোষঝিল্লি, সাইটোপ্লাজম, নিউক্লিয়াস — নিউক্লিয়াস কোষের সব কাজ নিয়ন্ত্রণ করে।");
        addSeed("English (Class 8)","English","Grammar","Tense চেনা","Present: I read every day.\nPast: I read yesterday.\nFuture: I shall read tomorrow.");
      }else if(lv.equals("ssc")){
        addSeed("পদার্থবিজ্ঞান (SSC)","পদার্থবিজ্ঞান","গতি","গতির সমীকরণ","v = u + at\ns = ut + ½at²\nv² = u² + 2as");
        addSeed("রসায়ন (SSC)","রসায়ন","পর্যায় সারণি","পর্যায়বৃত্ত ধর্ম","বাম→ডান: আকার কমে, আয়নীকরণ শক্তি বাড়ে।\nউপর→নিচ: আকার বাড়ে, ধাতব ধর্ম বাড়ে।");
        addSeed("English (SSC)","English","Grammar","Right Form of Verb","Subject singular হলে verb-এ s/es: He goes.\nYesterday থাকলে past form বসে।");
      }else if(lv.equals("university")){
        addSeed("কোর্সের বই / স্লাইড","আমার বিভাগ","প্রথম অধ্যায়","ক্লাস নোটের ধরন","বইয়ে কোর্সের নাম, বিষয়ে কোর্স, টপিকে অধ্যায়/লেকচার দিলে সব সাজানো থাকবে।");
        addSeed("গবেষণা / অ্যাসাইনমেন্ট","আমার বিভাগ","রেফারেন্স","রেফারেন্স লেখা","লেখক, বছর, শিরোনাম, প্রকাশক — অ্যাসাইনমেন্টের শেষে রেফারেন্স তালিকা দিতে হয়।");
      }else if(lv.equals("job")){
        addSeed("BCS সাধারণ জ্ঞান","সাধারণ জ্ঞান","বাংলাদেশ","ভাষা আন্দোলন","২১ ফেব্রুয়ারি ১৯৫২ — ঢাকায় ছাত্রদের ওপর গুলি, শহিদ সালাম, বরকত, রফিক, জব্বার।\n১৯৯৯ সালে UNESCO দিনটিকে আন্তর্জাতিক মাতৃভাষা দিবস ঘোষণা করে।");
        addSeed("চাকরির গণিত","গণিত","শতকরা","শতকরার হিসাব","x-এর y% = x × y/100\nযেমন: ২০০-এর ১৫% = ৩০।");
        addSeed("English for Job","English","Grammar","Subject-Verb Agreement","Everyone/Everybody-এর পরে singular verb: Everyone is present.");
      }
    }catch(Exception e){}
    save();
  }

  void showLevelPicker(boolean first){
    levelPickOpen=true;editorOpen=false;
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,20,36,20,40);sv.addView(root);
    LinearLayout mark=row();root.addView(mark);
    TextView logo=tv("📓",22,Color.WHITE,false);logo.setGravity(Gravity.CENTER);
    logo.setBackground(grad(PURPLE,BLUE,14));mark.addView(logo,new LinearLayout.LayoutParams(dp(48),dp(48)));
    TextView nm=tv("নোটখাতা",20,NAVY,true);nm.setPadding(dp(12),0,0,0);mark.addView(nm);
    root.addView(tv(first?"তুমি কোন level-এ পড়ো?":"তোমার level বেছে নাও",26,NAVY,true),lp(-1,-2,28));
    root.addView(tv("ভেতরের বিষয় আর সরঞ্জাম তোমার level অনুযায়ী সাজানো থাকবে। পরে যেকোনো সময় বদলানো যাবে।",14,MUT,false),lp(-1,-2,8));
    for(String[] l:LEVELS){final String id=l[0];
      boolean sel=id.equals(level());
      LinearLayout card=row();card.setBackground(cardBg(cardC(),20));
      if(sel){GradientDrawable g=new GradientDrawable();g.setColor(cardC());g.setCornerRadius(dp(20));g.setStroke(dp(2),PURPLE);card.setBackground(g);}
      pad(card,16,16,16,16);card.setElevation(dp(1));root.addView(card,lp(-1,-2,12));
      card.addView(iconBadge(l[1],PURPLE,52));
      LinearLayout t=col();t.setPadding(dp(14),0,0,0);card.addView(t,new LinearLayout.LayoutParams(0,-2,1));
      t.addView(tv(l[2],17,NAVY,true));
      t.addView(tv(l[3],12.5f,MUT,false),lp(-1,-2,2));
      t.addView(tv(l[4],12,MUT,false),lp(-1,-2,2));
      card.addView(tv(sel?"✓":"›",20,sel?PURPLE:MUT,true));
      card.setContentDescription(l[2]+" বেছে নাও");
      card.setOnClickListener(v->{
        prefs().edit().putString("studyLevel",id).apply();
        levelPickOpen=false;tab=0;ensureLevelSeeds();
        toast(l[1]+" "+l[2]+" level সেট হয়েছে ✓");
        showHome();
        if(pendingImport!=null){String c=pendingImport;pendingImport=null;importCode(c);}
      });
    }
    root.addView(tv("নোট, ছবি, বোর্ড, share link আর backup সব level-এই কাজ করবে। Level বদলালে তোমার নোট মুছে যাবে না।",12,MUT,false),lp(-1,-2,18));
    if(!first){Button back=btn("← ফিরে যাও",Color.WHITE,NAVY);
      root.addView(back,lp(-1,dp(52),14));
      back.setOnClickListener(v->{levelPickOpen=false;showHome();});}
    setContentView(sv);
  }

  // ---------- tab shell ----------
  void showHome(){editorOpen=false;levelPickOpen=false;
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());sv.setVerticalScrollBarEnabled(false);
    LinearLayout body=col();pad(body,20,24,20,28);sv.addView(body);
    if(tab==0)pageHome(body);
    else if(tab==1)pageNotes(body);
    else if(tab==2)pageStudy(body);
    else if(tab==3)pageTools(body);
    else pageProfile(body);
    FrameLayout frame=new FrameLayout(this);frame.setBackgroundColor(bgC());
    FrameLayout.LayoutParams sp=new FrameLayout.LayoutParams(-1,-1);sp.bottomMargin=dp(76);
    frame.addView(sv,sp);
    if(tab==0||tab==1){
      Button fab=btn("＋  নতুন নোট",PURPLE,Color.WHITE);fab.setTextSize(15);
      FrameLayout.LayoutParams fp=new FrameLayout.LayoutParams(-2,dp(54));fp.gravity=Gravity.BOTTOM|Gravity.END;
      fp.setMargins(0,0,dp(18),dp(92));frame.addView(fab,fp);
      fab.setOnClickListener(v->showEditor(null));}
    frame.addView(bottomNav(),new FrameLayout.LayoutParams(-1,dp(76),Gravity.BOTTOM));
    setContentView(frame);atHome=true;
  }
  View bottomNav(){
    LinearLayout bar=row();bar.setBackground(cardBg(cardC(),0));bar.setElevation(dp(8));pad(bar,8,8,8,10);
    String[][] items={{"🏠","হোম"},{"📝","নোট"},{"🎓","পড়া"},{"🧰","টুলস"},{"👤","আমার"}};
    for(int i=0;i<items.length;i++){final int ix=i;boolean sel=tab==i;
      LinearLayout it=col();it.setGravity(Gravity.CENTER);pad(it,4,6,4,6);
      if(sel){GradientDrawable g=new GradientDrawable();g.setColor(tint(PURPLE));g.setCornerRadius(dp(16));it.setBackground(g);}
      TextView ic=tv(items[i][0],19,sel?PURPLE:MUT,true);ic.setGravity(Gravity.CENTER);it.addView(ic);
      TextView lb=tv(items[i][1],11.5f,sel?PURPLE:MUT,true);lb.setGravity(Gravity.CENTER);it.addView(lb);
      it.setContentDescription(items[i][1]);
      it.setOnClickListener(v->{if(tab!=ix){tab=ix;showHome();}});
      bar.addView(it,new LinearLayout.LayoutParams(0,-1,1));}
    return bar;
  }
  void pageTitle(LinearLayout body,String title,String sub){
    body.addView(tv(title,26,NAVY,true));
    if(sub!=null&&!sub.isEmpty())body.addView(tv(sub,13.5f,MUT,false),lp(-1,-2,4));}

  // ---------- Home ----------
  void pageHome(LinearLayout body){
    LinearLayout hr=row();body.addView(hr);
    TextView logo=tv("📓",20,Color.WHITE,false);logo.setGravity(Gravity.CENTER);
    logo.setBackground(grad(PURPLE,BLUE,13));hr.addView(logo,new LinearLayout.LayoutParams(dp(44),dp(44)));
    LinearLayout ht=col();ht.setPadding(dp(12),0,0,0);hr.addView(ht,new LinearLayout.LayoutParams(0,-2,1));
    ht.addView(tv("নোটখাতা",19,NAVY,true));
    ht.addView(tv(levelInfo()[1]+" "+levelName(),12.5f,MUT,false));
    TextView darkT=tv(dark()?"☀️":"🌙",17,NAVY,false);darkT.setGravity(Gravity.CENTER);
    darkT.setBackground(cardBg(cardC(),22));darkT.setContentDescription(dark()?"হালকা মোড":"রাতের মোড");
    hr.addView(darkT,new LinearLayout.LayoutParams(dp(44),dp(44)));
    darkT.setOnClickListener(v->{prefs().edit().putBoolean("dark",!dark()).apply();showHome();});
    body.addView(tv("আজ কী পড়বে?",27,NAVY,true),lp(-1,-2,26));
    body.addView(tv("তোমার নোট আর revision এক জায়গায় সাজানো।",14,MUT,false),lp(-1,-2,5));
    LinearLayout search=row();search.setBackground(cardBg(cardC(),18));pad(search,16,15,16,15);search.setElevation(dp(1));
    body.addView(search,lp(-1,-2,18));
    search.addView(tv("🔍",16,MUT,false));
    TextView sh=tv(query.isEmpty()?"নোট, টপিক বা বিষয় খুঁজুন":query,14.5f,MUT,false);sh.setPadding(dp(10),0,0,0);search.addView(sh);
    search.setContentDescription("নোট খুঁজুন");
    search.setOnClickListener(v->{tab=1;showHome();});

    // today primary card
    LinearLayout today=col();today.setBackground(grad(PURPLE,BLUE,24));pad(today,20,20,20,20);today.setElevation(dp(4));
    body.addView(today,lp(-1,-2,20));
    LinearLayout tr=row();today.addView(tr);
    LinearLayout tt=col();tr.addView(tt,new LinearLayout.LayoutParams(0,-2,1));
    tt.addView(tv("আজকের পড়া",20,Color.WHITE,true));
    tt.addView(tv("Due revision আর দুর্বল নোট সাজিয়ে দেওয়া আছে",13,0xFFE0E7FF,false),lp(-1,-2,4));
    TextView go=tv("শুরু করো →",13.5f,PURPLE,true);go.setGravity(Gravity.CENTER);
    GradientDrawable gg=new GradientDrawable();gg.setColor(Color.WHITE);gg.setCornerRadius(dp(999));go.setBackground(gg);
    pad(go,16,10,16,10);tr.addView(go);
    LinearLayout meta=row();today.addView(meta,lp(-1,-2,16));
    meta.addView(tv("🔥 "+streakDays()+" দিনের streak",12.5f,Color.WHITE,true));
    TextView mg=tv("🏆 লক্ষ্য "+Math.min(todayPoints(),dailyGoal())+"/"+dailyGoal()+" পয়েন্ট",12.5f,Color.WHITE,true);
    mg.setPadding(dp(16),0,0,0);meta.addView(mg);
    today.setContentDescription("আজকের পড়া শুরু করো");
    today.setOnClickListener(v->showTodayQueue());

    long examAt=prefs().getLong("examAt",0);
    if(examAt>0){long days=(examAt-System.currentTimeMillis()+86399999L)/86400000L;
      body.addView(wideCard("🎯",prefs().getString("examName","পরীক্ষা")+" — "+(days>=0?days+" দিন বাকি":"হয়ে গেছে"),
        new SimpleDateFormat("d MMMM yyyy",Locale.ENGLISH).format(new Date(examAt)),0xFFDC2626,()->showPlanner()),lp(-1,-2,12));}
    long lastBackup=prefs().getLong("lastBackupAt",0);
    if(list().size()>=3&&(lastBackup==0||System.currentTimeMillis()-lastBackup>7*86400000L)){
      body.addView(wideCard("💾",lastBackup==0?"এখনো Backup নেওয়া হয়নি":"Backup পুরোনো হয়ে গেছে",
        "ফোন হারালে নোট যাবে — চাপ দিয়ে Backup রাখো",AMBER,()->exportBackup()),lp(-1,-2,12));}
    JSONObject recent=null;
    for(JSONObject o:list())if(o.optLong("lastOpened")>0&&(recent==null||o.optLong("lastOpened")>recent.optLong("lastOpened")))recent=o;
    if(recent!=null){final JSONObject ro=recent;
      body.addView(wideCard("▶️","যেখানে ছেড়েছিলে",ro.optString("title")+"  •  "+ro.optString("subject")+" › "+ro.optString("topic"),
        0xFF059669,()->showDetail(ro)),lp(-1,-2,12));}

    section(body,"দ্রুত শুরু",null);
    java.util.List<View> quick=new ArrayList<>();
    quick.add(tile("⚡","দ্রুত নোট","লিখলেই সেভ",AMBER,()->showQuickNote()));
    quick.add(tile("🃏","Flashcard","মনে করে যাচাই",PURPLE,()->showFlashcards()));
    quick.add(tile("❓","Quiz","MCQ অনুশীলন",0xFF0D9488,()->startQuiz()));
    quick.add(tile("⏱️","Focus timer","মনোযোগ দিয়ে পড়ো",0xFF059669,()->showFocus()));
    addTiles(body,quick);

    LinearLayout stats=row();body.addView(stats,lp(-1,-2,24));
    stats.addView(statCard("📚",books().size()+"","বই"),new LinearLayout.LayoutParams(0,-2,1));
    View g1=new View(this);stats.addView(g1,new LinearLayout.LayoutParams(dp(12),1));
    stats.addView(statCard("📝",list().size()+"","নোট"),new LinearLayout.LayoutParams(0,-2,1));
    View g2=new View(this);stats.addView(g2,new LinearLayout.LayoutParams(dp(12),1));
    stats.addView(statCard("💾",storageText(),"জায়গা"),new LinearLayout.LayoutParams(0,-2,1));

    section(body,"সব পড়া এক জায়গায়",null);
    body.addView(wideCard("🤖","AI পড়ার সহকারী","নোট বুঝিয়ে দেবে, সারাংশ আর কুইজ — নিজের Gemini key দিয়ে",0xFF7C3AED,()->showAiAssistant()),lp(-1,-2,12));
    body.addView(wideCard("📚","Revision Library","সব বিষয় ও সরঞ্জাম খুঁজে নাও ("+revisionModules().length+"টা)",PURPLE,()->showRevisionLibrary()),lp(-1,-2,12));
    body.addView(wideCard("🧭","আজকের স্মার্ট plan","এখন কী পড়বে, কোনটার পর কোনটা",0xFF2563EB,()->showSmartPlan()),lp(-1,-2,12));
  }

  // ---------- Notes ----------
  void pageNotes(LinearLayout body){
    pageTitle(body,"আমার নোট","বই › বিষয় › টপিক অনুযায়ী সাজানো");
    EditText search=new EditText(this);search.setHint("🔍  নোট, টপিক বা বিষয় খুঁজুন");search.setText(query);
    search.setBackground(cardBg(cardC(),18));search.setTextColor(inkC());search.setHintTextColor(mutC());
    search.setTextSize(15);search.setSingleLine(true);pad(search,16,14,16,14);search.setElevation(dp(1));
    body.addView(search,lp(-1,-2,18));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){query=a.toString();renderList();}
      public void afterTextChanged(Editable a){}});
    chipRow(body,"বই",allBooks(),filterBook,v->{filterBook=v;showHome();});
    chipRow(body,"বিষয়",allSubjects(),filterSubject,v->{filterSubject=v;showHome();});
    if(!allTags().isEmpty())chipRow(body,"Tag",allTags2(),filterTag,v->{filterTag=v;showHome();});
    // colour labels
    body.addView(tv("রঙের label",12,MUT,true),lp(-1,-2,16));
    HorizontalScrollView hs4=new HorizontalScrollView(this);hs4.setHorizontalScrollBarEnabled(false);
    LinearLayout cchips=row();pad(cchips,0,8,0,4);hs4.addView(cchips);body.addView(hs4);
    for(int ci=0;ci<LABEL_NAMES.length;ci++){final int cix=ci;
      String lab=ci==0?"সব রং":LABEL_NAMES[ci].substring(0,LABEL_NAMES[ci].indexOf(" —"));
      TextView c=chipView(lab,filterColor==ci);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);cchips.addView(c,cp);
      c.setOnClickListener(v->{filterColor=cix;showHome();});}
    LinearLayout frow=row();body.addView(frow,lp(-1,-2,16));
    Button favB=btn(favOnly?"⭐ প্রিয় নোট ("+favCount()+") ✓":"⭐ প্রিয় নোট ("+favCount()+")",favOnly?PURPLE:Color.WHITE,favOnly?Color.WHITE:NAVY);
    frow.addView(favB,new LinearLayout.LayoutParams(0,-2,1));
    favB.setOnClickListener(v->{favOnly=!favOnly;showHome();});
    View fg=new View(this);frow.addView(fg,new LinearLayout.LayoutParams(dp(12),1));
    Button sortB=btn("↕️ সাজানো",Color.WHITE,NAVY);frow.addView(sortB,new LinearLayout.LayoutParams(0,-2,1));
    sortB.setOnClickListener(v->showSort());
    // revision due
    java.util.List<JSONObject> rev=new ArrayList<>();
    for(JSONObject o:list())if(o.optLong("remindAt")>0)rev.add(o);
    Collections.sort(rev,(a,b)->Long.compare(a.optLong("remindAt"),b.optLong("remindAt")));
    if(!rev.isEmpty()){
      section(body,"Revision",null);
      int shown=0;
      for(JSONObject o:rev){if(shown>=5)break;shown++;
        boolean due=o.optLong("remindAt")<=System.currentTimeMillis();
        LinearLayout rc=row();rc.setBackground(cardBg(cardC(),18));pad(rc,16,14,16,14);rc.setElevation(dp(1));
        LinearLayout rt=col();rc.addView(rt,new LinearLayout.LayoutParams(0,-2,1));
        rt.addView(tv((due?"⏰ আজ পড়ো: ":"🔔 ")+o.optString("title"),15,NAVY,true));
        rt.addView(tv(o.optString("subject")+" › "+o.optString("topic")+"  •  "+remindText(o),12,MUT,false),lp(-1,-2,2));
        Button done=btn("হয়ে গেছে ✓",Color.WHITE,0xFF059669);done.setTextSize(12);rc.addView(done);
        done.setOnClickListener(v->{completeReview(o);showHome();});
        rc.setOnClickListener(v->showDetail(o));
        body.addView(rc,lp(-1,-2,10));}
    }
    listBox=col();body.addView(listBox);
    renderList();
  }
  java.util.List<String> allBooks(){java.util.List<String> a=new ArrayList<>();a.add("সব বই");a.addAll(books());return a;}
  java.util.List<String> allSubjects(){java.util.List<String> a=new ArrayList<>();a.add("সব বিষয়");a.addAll(subjects());return a;}
  java.util.List<String> allTags2(){java.util.List<String> a=new ArrayList<>();a.add("সব tag");a.addAll(allTags());return a;}
  TextView chipView(String label,boolean sel){
    TextView c=tv(label,13,sel?Color.WHITE:NAVY,true);
    if(sel){GradientDrawable g=new GradientDrawable();g.setColor(PURPLE);g.setCornerRadius(dp(999));c.setBackground(g);}
    else c.setBackground(cardBg(cardC(),999));
    pad(c,16,9,16,9);c.setMinHeight(dp(42));c.setGravity(Gravity.CENTER);return c;}
  interface ChipPick{void pick(String v);}
  void chipRow(LinearLayout body,String label,java.util.List<String> items,String current,ChipPick pick){
    body.addView(tv(label,12,MUT,true),lp(-1,-2,16));
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,8,0,4);hs.addView(chips);body.addView(hs);
    for(String b:items){TextView c=chipView(b.equals("সব tag")||!label.equals("Tag")?b:"#"+b,b.equals(current));
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(c,cp);
      c.setOnClickListener(v->pick.pick(b));}}

  // ---------- Study ----------
  void pageStudy(LinearLayout body){
    pageTitle(body,"পড়া",levelName()+" level অনুযায়ী সাজানো");
    body.addView(wideCard("📚","Revision Library","সব বিষয় ও সরঞ্জাম খুঁজে নাও ("+revisionModules().length+"টা)",PURPLE,()->showRevisionLibrary()),lp(-1,-2,18));
    section(body,"অনুশীলন",null);
    java.util.List<View> pr=new ArrayList<>();
    if(levelShows("mock"))pr.add(tile("📝","মক পরীক্ষা","সময় ধরে অনুশীলন",0xFFDC2626,()->showMockCalc()));
    pr.add(tile("✍️","প্রশ্নপত্র","উত্তর লুকিয়ে যাচাই",0xFF059669,()->showPracticeSheet()));
    pr.add(tile("🎯","লক্ষ্য অনুশীলন","৮টা নোটের session",PURPLE,()->showTargetPractice()));
    pr.add(tile("🎤","মৌখিক পরীক্ষা","মুখে উত্তর দাও",0xFFBE123C,()->showViva()));
    if(levelShows("cq-practice"))pr.add(tile("✒️","CQ অনুশীলন","ক/খ/গ/ঘ কাঠামো",0xFF0F766E,()->showCqPractice()));
    pr.add(tile("🏃","৭ দিনের sprint","দিনে ভাগ করে plan",0xFFEA580C,()->showRevisionSprint()));
    pr.add(tile("📄","এক পৃষ্ঠার সারাংশ","শেষ মুহূর্তের ঝালাই",0xFFB45309,()->showOnePageSummary()));
    pr.add(tile("🎲","এলোমেলো revision","দুর্বল নোট থেকে",0xFFBE123C,()->showRandomRevision()));
    addTiles(body,pr);
    section(body,"বিষয়","Quick revision কার্ড");
    java.util.List<View> su=new ArrayList<>();
    if(levelShows("bangla-grammar"))su.add(tile("📖","বাংলা ব্যাকরণ","সমাস, কারক, সন্ধি",0xFF9D174D,()->showBanglaGrammar()));
    if(levelShows("bangla-literature"))su.add(tile("📚","বাংলা সাহিত্য","গদ্য, কবিতা, উপন্যাস",0xFF9A3412,()->showBanglaLiterature()));
    if(levelShows("english-grammar"))su.add(tile("✍️","English Grammar","Tense, voice, narration",0xFF6D28D9,()->showEnglishGrammar()));
    if(levelShows("english-vocab"))su.add(tile("🔤","English শব্দ","অর্থ ও উদাহরণ",0xFF2563EB,()->showVocab()));
    if(levelShows("higher-math"))su.add(tile("📐","উচ্চতর গণিত","ম্যাট্রিক্স, ক্যালকুলাস",0xFFBE123C,()->showHigherMath()));
    if(levelShows("physics"))su.add(tile("🚀","পদার্থবিজ্ঞান","ভেক্টর, বল, তড়িৎ",0xFF4338CA,()->showPhysics()));
    if(levelShows("chemistry"))su.add(tile("⚗️","রসায়ন","মোল, pH, জৈব",0xFF0369A1,()->showChemistry()));
    if(levelShows("biology"))su.add(tile("🧬","জীববিজ্ঞান","কোষ, জিন, মানবদেহ",0xFF15803D,()->showBiology()));
    if(levelShows("ict-revision"))su.add(tile("🌐","ICT","নেটওয়ার্ক, HTML, C",0xFF0F766E,()->showIctRevision()));
    if(levelShows("general-knowledge"))su.add(tile("🌍","সাধারণ জ্ঞান","বাংলাদেশ ও বিশ্ব",0xFF059669,()->showGeneralKnowledge()));
    if(levelShows("geography"))su.add(tile("🗺️","ভূগোল ও পরিবেশ","পৃথিবী, জলবায়ু",0xFF0E7490,()->showGeography()));
    if(levelShows("economics"))su.add(tile("💹","অর্থনীতি","বাজার, ব্যাংক, বাজেট",0xFF166534,()->showEconomics()));
    if(levelShows("civics"))su.add(tile("🏛️","পৌরনীতি","রাষ্ট্র, সংবিধান",0xFF9A3412,()->showCivics()));
    if(levelShows("history"))su.add(tile("🏺","ইতিহাস","ভাষা আন্দোলন, মুক্তিযুদ্ধ",0xFF92400E,()->showHistory()));
    if(levelShows("logic"))su.add(tile("🧠","যুক্তিবিদ্যা","যুক্তি, সত্য সারণি",0xFF155E75,()->showLogic()));
    if(levelShows("accounting"))su.add(tile("🧾","হিসাববিজ্ঞান","ডেবিট-ক্রেডিট",0xFF0F766E,()->showAccounting()));
    if(levelShows("business"))su.add(tile("💼","ব্যবসায়","সংগঠন ও ব্যবস্থাপনা",0xFF9A3412,()->showBusiness()));
    if(levelShows("finance"))su.add(tile("🏦","ফিন্যান্স ও ব্যাংকিং","NPV, ব্যাংক, বীমা",0xFF065F46,()->showFinance()));
    if(levelShows("marketing"))su.add(tile("📣","বিপণন","পণ্য, মূল্য, প্রচার",0xFF9D174D,()->showMarketing()));
    if(levelShows("psychology"))su.add(tile("🧩","মনোবিজ্ঞান","মন, শিখন, স্মৃতি",0xFF7E22CE,()->showPsychology()));
    if(levelShows("sociology"))su.add(tile("👥","সমাজবিজ্ঞান","সমাজ, সংস্কৃতি",0xFF9A3412,()->showSociology()));
    if(levelShows("islam"))su.add(tile("🕌","ইসলাম শিক্ষা","ঈমান, ইবাদত, আখলাক",0xFF166534,()->showIslam()));
    if(levelShows("social-work"))su.add(tile("🤝","সমাজকর্ম","পদ্ধতি ও কল্যাণ",0xFF0F766E,()->showSocialWork()));
    if(levelShows("agriculture"))su.add(tile("🌾","কৃষি শিক্ষা","মাটি, ফসল, সেচ",0xFF15803D,()->showAgriculture()));
    if(levelShows("home-science"))su.add(tile("🏠","গার্হস্থ্য বিজ্ঞান","খাদ্য, পুষ্টি, গৃহ",0xFFBE185D,()->showHomeScience()));
    if(levelShows("statistics"))su.add(tile("📊","পরিসংখ্যান","গড়, সম্ভাবনা",0xFF1D4ED8,()->showStatistics()));
    if(levelShows("physical-ed"))su.add(tile("🏃","শারীরিক শিক্ষা","ব্যায়াম ও খেলা",0xFFEA580C,()->showPhysicalEd()));
    if(levelShows("arabic"))su.add(tile("🕌","আরবি শিক্ষা","বর্ণ ও ব্যাকরণ",0xFF0E7490,()->showArabic()));
    addTiles(body,su);
  }

  // ---------- Tools ----------
  void pageTools(LinearLayout body){
    pageTitle(body,"টুলস","পড়া সাজানো আর নোটের কাজ");
    section(body,"নতুন সুবিধা","অসীম পাতা, সম্পর্কের মানচিত্র, ভাসমান জানালা");
    java.util.List<View> nf=new ArrayList<>();
    nf.add(tile("♾️","Infinite Notebook","Zoom করে অসীম পাতায় লেখো",0xFF4F46E5,()->showInfinite()));
    nf.add(tile("🗂️","Layer System","স্তরে স্তরে লেখা/আঁকা",0xFF7C3AED,()->showLayers()));
    nf.add(tile("🕰️","Time Travel","আগের version-এ ফিরো",0xFFB45309,()->showTimeTravelHome()));
    nf.add(tile("🕸️","Relationship Map","নোটের সম্পর্কের মানচিত্র",0xFF0D9488,()->showRelationshipMap()));
    nf.add(tile("🪟","Floating Window","অন্য app-এর উপরেও পড়া",0xFF2563EB,()->showFloatingSetup()));
    nf.add(tile("📖","Dictionary","EN ⇄ বাংলা, offline",0xFF059669,()->showDictionary()));
    nf.add(tile("🧑‍🏫","Smart Board","আঁকা, equation, graph, diagram",0xFFBE185D,()->showSmartBoard()));
    nf.add(tile("✍️","Math Recognition","হাতে লেখা অঙ্ক চিনে হিসাব",0xFF0F766E,()->showMathRecognition()));
    nf.add(tile("🎯","Career & Admission","ক্যারিয়ার, ভর্তি, CV, চাকরি",0xFFB45309,()->showCareerCenter()));
    nf.add(tile("🧠","Cross-Note Intelligence","সম্পর্কিত নোট নিজে খুঁজে দেয়",0xFF7C3AED,()->showCrossNote()));
    addTiles(body,nf);
    section(body,"শিক্ষা সরঞ্জাম","হাতে-কলমে অনুশীলনের যন্ত্র");
    java.util.List<View> edu=new ArrayList<>();
    edu.add(tile("🧮","ক্যালকুলেটর","বৈজ্ঞানিক হিসাব",0xFF4F46E5,()->showCalculator()));
    edu.add(tile("🤖","AI পড়ার সহকারী","ব্যাখ্যা, সারাংশ, কুইজ — নিজের Gemini key",0xFF7C3AED,()->showAiAssistant()));
    edu.add(tile("📏","স্কেল / রুলার","cm ও inch মাপো",0xFF0D9488,()->showRuler()));
    if(levelShows("slide-rule"))edu.add(tile("🎚️","স্লাইড রুল","log স্কেলে গুণ-ভাগ",0xFFB45309,()->showSlideRule()));
    if(levelShows("vernier"))edu.add(tile("🔩","ভার্নিয়ার স্কেল","0.1 mm পর্যন্ত মাপ",0xFF0369A1,()->showVernier()));
    edu.add(tile("📐","চাঁদা / প্রট্র্যাক্টর","কোণ মাপো",0xFF7C3AED,()->showProtractor()));
    if(levelShows("chem-tools"))edu.add(tile("⚗️","রসায়নের টুল","মোলার ভর, pH, লঘুকরণ",0xFF059669,()->showChemTools()));
    if(levelShows("periodic-table"))edu.add(tile("🧪","পর্যায় সারণি","মৌল খুঁজে দেখো",0xFF0F766E,()->showPeriodic()));
    edu.add(tile("🔄","একক রূপান্তর","সূত্রের খাতায়",0xFFBE123C,()->showFormulas()));
    addTiles(body,edu);
    section(body,"পড়া সাজাও",null);
    java.util.List<View> t=new ArrayList<>();
    t.add(tile("🧭","স্মার্ট plan","আজকের ক্রম",0xFF2563EB,()->showSmartPlan()));
    t.add(tile("🗓️","পড়ার plan","কাজ ও countdown",PURPLE,()->showPlanner()));
    t.add(tile("📅","ক্যালেন্ডার","পড়ার দিন ও reminder",0xFF059669,()->showCalendar()));
    t.add(tile("📌","রুটিন ও হোমওয়ার্ক",homeworkPending()>0?homeworkPending()+"টা হোমওয়ার্ক বাকি":"ক্লাসের রুটিন",PURPLE,()->showRoutineHomework()));
    t.add(tile("🧯","ভুলের খাতা",mistakeOpenCount()>0?mistakeOpenCount()+"টা ভুল বাকি":"ভুল ধরে ঠিক করো",0xFFDC2626,()->showMistakes()));
    t.add(tile("🧭","পরীক্ষার প্রস্তুতি","Revision plan",0xFFB45309,()->showExamReady()));
    t.add(tile("🎯","দুর্বল জায়গা","কোথায় মনোযোগ দরকার",0xFF9A3412,()->showWeakSpots()));
    t.add(tile("🏆","লক্ষ্য ও অর্জন","পয়েন্ট ও badge",PURPLE,()->showGoals()));
    t.add(tile("📔","পড়ার ডায়েরি","আজ কী পড়লে",0xFF0E7490,()->showStudyDiary()));
    t.add(tile("📊","পড়ার হিসাব","Streak ও activity",0xFF2563EB,()->showStats()));
    t.add(tile("🗓️","সাপ্তাহিক লক্ষ্য","এই সপ্তাহের মিনিট",0xFF155E75,()->showWeeklyGoal()));
    t.add(tile("📈","মাসিক report","শেষ ৩০ দিন",0xFF0369A1,()->showMonthlyReport()));
    if(levelShows("formula"))t.add(tile("🧮","সূত্রের খাতা","সূত্র ও একক রূপান্তর",0xFF0F766E,()->showFormulas()));
    if(levelShows("gpa"))t.add(tile("🎓","GPA হিসাব","গ্রেড ও পর্যায় সারণি",0xFF0F766E,()->showGpaPeriodic()));
    if(levelShows("ict-tools"))t.add(tile("💻","ICT টুল","সংখ্যা পদ্ধতি ও গেট",0xFF0F766E,()->showIct()));
    if(levelShows("syllabus"))t.add(tile("📚","অধ্যায় checklist","কতটুকু শেষ",PURPLE,()->showSyllabus()));
    t.add(tile("🔎","সব খুঁজুন","নোট ও মডিউল",0xFF0F766E,()->showGlobalSearch()));
    t.add(tile("🩺","নোটের স্বাস্থ্য","Backup ও সমস্যা যাচাই",0xFF059669,()->showNoteHealth()));
    addTiles(body,t);
    section(body,"নোটের কাজ",null);
    java.util.List<View> u=new ArrayList<>();
    u.add(tile("🎨","আঁকার বোর্ড","আঙুল দিয়ে লেখো",PURPLE,()->showBoard(null,false)));
    u.add(tile("🔗","কোড দিয়ে আনুন","অন্যের নোট আনো",0xFF2563EB,()->askImport()));
    u.add(tile("☁️","Google Drive","নিজের Drive-এ রাখো",0xFF0E7490,()->showDrive()));
    u.add(tile("💾","Backup নাও","নোট সুরক্ষিত রাখো",0xFF059669,()->exportBackup()));
    u.add(tile("♻️","Backup ফেরাও","আগের backup আনো",0xFF155E75,()->{
      Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("*/*");
      try{startActivityForResult(i,13);}catch(Exception e){toast("ফাইল বেছে নেওয়া গেল না");}}));
    u.add(tile("📥","লেখা ফাইল আনো",".txt / .md থেকে নোট",0xFF0369A1,()->{
      Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("text/*");i.addCategory(Intent.CATEGORY_OPENABLE);
      try{startActivityForResult(i,25);}catch(Exception e){toast("ফাইল বেছে নেওয়া গেল না");}}));
    u.add(tile("📤","সব নোট পাঠাও","এক লেখা ফাইলে",0xFF4338CA,()->exportAllText()));
    u.add(tile("📕","PDF থেকে নোট","PDF-এর পৃষ্ঠা নোটে",0xFFDC2626,()->{
      Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("application/pdf");i.addCategory(Intent.CATEGORY_OPENABLE);
      try{startActivityForResult(i,26);}catch(Exception e){toast("PDF বেছে নেওয়া গেল না");}}));
    u.add(tile("🗄️","Archive",archiveList().size()+"টা পুরোনো নোট",PURPLE,()->showArchive()));
    u.add(tile("🗑️","Trash",trashList().size()+"টা মোছা নোট",0xFF6B7280,()->showTrash()));
    addTiles(body,u);
  }

  // ---------- Profile ----------
  void pageProfile(LinearLayout body){
    pageTitle(body,"আমার","তোমার পড়া আর সেটিংস");
    LinearLayout lvl=row();lvl.setBackground(cardBg(cardC(),20));pad(lvl,16,16,16,16);lvl.setElevation(dp(1));
    body.addView(lvl,lp(-1,-2,18));
    lvl.addView(iconBadge(levelInfo()[1],PURPLE,52));
    LinearLayout lt=col();lt.setPadding(dp(14),0,0,0);lvl.addView(lt,new LinearLayout.LayoutParams(0,-2,1));
    lt.addView(tv(levelName()+" level",17,NAVY,true));
    lt.addView(tv(levelSubjects(),12.5f,MUT,false),lp(-1,-2,2));
    Button ch=btn("বদলাও",Color.WHITE,PURPLE);ch.setTextSize(13);lvl.addView(ch);
    ch.setOnClickListener(v->showLevelPicker(false));
    lvl.setOnClickListener(v->showLevelPicker(false));
    LinearLayout stats=row();body.addView(stats,lp(-1,-2,16));
    stats.addView(statCard("🔥",streakDays()+"","দিনের streak"),new LinearLayout.LayoutParams(0,-2,1));
    View g1=new View(this);stats.addView(g1,new LinearLayout.LayoutParams(dp(12),1));
    stats.addView(statCard("📝",list().size()+"","নোট"),new LinearLayout.LayoutParams(0,-2,1));
    View g2=new View(this);stats.addView(g2,new LinearLayout.LayoutParams(dp(12),1));
    stats.addView(statCard("🏆",Math.min(todayPoints(),dailyGoal())+"/"+dailyGoal(),"আজকের লক্ষ্য"),new LinearLayout.LayoutParams(0,-2,1));
    section(body,"সেটিংস",null);
    body.addView(wideCard(dark()?"☀️":"🌙",dark()?"হালকা মোড":"রাতের মোড","চোখের আরামের জন্য রং বদলাও",PURPLE,
      ()->{prefs().edit().putBoolean("dark",!dark()).apply();showHome();}),lp(-1,-2,12));
    body.addView(wideCard("🤖","AI পড়ার সহকারী (Gemini key)",aiKey().isEmpty()?"নিজের key বসাও — অ্যাপে কোনো key নেই":"Key বসানো আছে ✓ • "+aiModelLabel(),0xFF7C3AED,()->showAiAssistant()),lp(-1,-2,12));
    body.addView(wideCard("🔐",prefs().getString("pinHash","").isEmpty()?"অ্যাপ lock (PIN)":"অ্যাপ lock চালু ✓",
      "৪ সংখ্যার PIN দিয়ে নোট সুরক্ষিত রাখো",0xFF111827,()->showPinSettings()),lp(-1,-2,12));
    body.addView(wideCard("💾","Backup","নোট Drive-এ সুরক্ষিত রাখো",0xFF059669,()->exportBackup()),lp(-1,-2,12));
    body.addView(wideCard("☁️","Google Drive","নিজের 15 GB ফ্রি storage",0xFF0E7490,()->showDrive()),lp(-1,-2,12));
    section(body,"সম্পর্কে",null);
    body.addView(wideCard("📓","নোটখাতা সম্পর্কে","সুবিধা আর সৎ সীমাবদ্ধতা",PURPLE,()->showInfo()),lp(-1,-2,12));
    body.addView(tv("নোট ফোনেই থাকে — internet ছাড়াও পড়া যায়। Share link-এর জন্য cloud লাগে।",12.5f,MUT,false),lp(-1,-2,14));
  }

  LinearLayout listBox;
  View statCard(String icon,String big,String small){LinearLayout c=col();c.setBackground(cardBg(cardC(),20));pad(c,14,16,14,16);c.setGravity(Gravity.CENTER);c.setElevation(dp(1));
    c.addView(tv(icon,18,NAVY,false));c.addView(tv(big,21,NAVY,true),lp(-1,-2,4));c.addView(tv(small,11.5f,MUT,false));return c;}

  // v2.6.0 local: highlight every search word where it matched
  CharSequence highlighted(String text){
    if(text==null||query.trim().isEmpty())return text==null?"":text;
    SpannableString sp=new SpannableString(text);String low=text.toLowerCase();
    for(String w:query.trim().toLowerCase().split("\\s+")){
      if(w.isEmpty())continue;int from=0;
      while(true){int i=low.indexOf(w,from);if(i<0)break;
        sp.setSpan(new BackgroundColorSpan(dark()?0xFF854D0E:0xFFFDE68A),i,i+w.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sp.setSpan(new ForegroundColorSpan(dark()?0xFFFFF7ED:0xFF78350F),i,i+w.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sp.setSpan(new StyleSpan(Typeface.BOLD),i,i+w.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        from=i+Math.max(1,w.length());}}
    return sp;}
  TextView tvH(String text,float sp,int color,boolean bold){TextView t=tv("",sp,color,bold);t.setText(highlighted(text));return t;}
  String searchSnippet(String body){
    if(body.length()<=110||query.trim().isEmpty())return body.length()>110?body.substring(0,110)+"…":body;
    String low=body.toLowerCase();int hit=-1;
    for(String w:query.trim().toLowerCase().split("\\s+")){int i=low.indexOf(w);if(i>=0&&(hit<0||i<hit))hit=i;}
    if(hit<0)return body.substring(0,110)+"…";
    int a=Math.max(0,hit-35),b=Math.min(body.length(),hit+85);
    return (a>0?"…":"")+body.substring(a,b)+(b<body.length()?"…":"");}
  void renderList(){if(listBox==null)return;listBox.removeAllViews();
    Map<String,List<JSONObject>> groups=new LinkedHashMap<>();
    for(JSONObject o:list()){
      if(!filterBook.equals("সব বই")&&!o.optString("book").equals(filterBook))continue;
      if(!filterSubject.equals("সব বিষয়")&&!o.optString("subject").equals(filterSubject))continue;
      if(favOnly&&!o.optBoolean("fav"))continue;
      if(!filterTag.equals("সব tag")&&!tagsOf(o).contains(filterTag))continue;
      if(filterColor>0&&o.optInt("color")!=filterColor)continue;
      String hay=(o.optString("book")+" "+o.optString("subject")+" "+o.optString("topic")+" "+o.optString("title")+" "+o.optString("body")+" "+o.optString("tags")+" "+o.optString("ocrText")).toLowerCase();
      boolean qok=true;
      for(String w:query.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){qok=false;break;}
      if(!qok)continue;
      String key=o.optString("book")+"  ›  "+o.optString("subject")+"  ›  "+o.optString("topic");
      if(!groups.containsKey(key))groups.put(key,new ArrayList<>());
      groups.get(key).add(o);
    }
    int found=0;for(List<JSONObject> g:groups.values())found+=g.size();
    boolean filtered=!query.trim().isEmpty()||favOnly||!filterBook.equals("সব বই")
      ||!filterSubject.equals("সব বিষয়")||!filterTag.equals("সব tag")||filterColor>0;
    LinearLayout rh=row();listBox.addView(rh,lp(-1,-2,16));
    rh.addView(tv(found+"টা নোট"+(filtered?" (filter করা)":""),16,NAVY,true),
      new LinearLayout.LayoutParams(0,-2,1));
    if(filtered){Button clr=btn("✕ সব filter মুছো",Color.WHITE,0xFFDC2626);clr.setTextSize(12);
      clr.setContentDescription("সব filter মুছে ফেলো");rh.addView(clr);
      clr.setOnClickListener(v->{query="";favOnly=false;filterBook="সব বই";
        filterSubject="সব বিষয়";filterTag="সব tag";filterColor=0;showHome();});}
    if(groups.isEmpty()){TextView e=tv(filtered?"এই খোঁজে কোনো নোট পাওয়া যায়নি।\nওপরের ✕ চাপ দিয়ে সব নোট দেখো।"
        :"কোনো নোট পাওয়া যায়নি।\n＋ নতুন নোট চাপ দিয়ে প্রথম নোট বানাও।",15,MUT,false);
      e.setGravity(Gravity.CENTER);pad(e,20,40,20,20);listBox.addView(e);return;}
    for(Map.Entry<String,List<JSONObject>> en:groups.entrySet()){
      TextView h=tvH(en.getKey(),13,MUT,true);listBox.addView(h,lp(-1,-2,20));
      for(JSONObject o:en.getValue())listBox.addView(noteCard(o),lp(-1,-2,12));
    }
  }
  View noteCard(JSONObject o){LinearLayout c=row();c.setBackground(cardBg(cardC(),20));pad(c,16,16,16,16);c.setElevation(dp(1));
    int lc=o.optInt("color");if(lc>0&&lc<LABEL_COLORS.length){View bar=new View(this);
      GradientDrawable bgd=new GradientDrawable();bgd.setColor(LABEL_COLORS[lc]);bgd.setCornerRadius(dp(3));bar.setBackground(bgd);
      bar.setContentDescription(LABEL_NAMES[lc]);
      LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(6),-1);bp.rightMargin=dp(12);c.addView(bar,bp);}
    String img=o.optString("img");
    if(!img.isEmpty()){File f=new File(getFilesDir(),img);
      if(f.exists()){ImageView iv=new ImageView(this);iv.setImageBitmap(decodeSampled(f,192));iv.setContentDescription(o.optString("title"));
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);iv.setBackground(cardBg(0xFFF1F5F9,10));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(64),dp(64));p.rightMargin=dp(12);c.addView(iv,p);}}
    LinearLayout t=col();c.addView(t,new LinearLayout.LayoutParams(0,-2,1));
    t.addView(tvH((o.optBoolean("pin")?"📌 ":"")+(o.optBoolean("fav")?"⭐ ":"")+("mastered".equals(o.optString("mastery"))?"✅ ":"")+o.optString("title"),16,NAVY,true));
    String body=searchSnippet(o.optString("body"));
    if(!body.isEmpty())t.addView(tvH(body,13,MUT,false));
    String date=new SimpleDateFormat("d MMM yyyy",Locale.ENGLISH).format(new Date(o.optLong("ts")));
    int pc=pages(o).size();
    if(!tagsOf(o).isEmpty()){StringBuilder tb=new StringBuilder();
      for(String tg:tagsOf(o))tb.append("#").append(tg).append("  ");
      t.addView(tvH(tb.toString().trim(),12,0xFFD97706,true));}
    t.addView(tv((pc==0?"✍️ টাইপ করা নোট":"📷 "+pc+" পৃষ্ঠা")+"  •  "+date+(o.optBoolean("sample")?"  •  উদাহরণ":"")
      +(o.optLong("remindAt")>0?"  •  🔔 "+remindText(o):""),11,0xFF94A3B8,false));
    c.addView(tv("›",24,MUT,true));
    c.setOnClickListener(v->showDetail(o));
    c.setOnLongClickListener(v->{quickActions(o);return true;});
    return c;
  }
  // long-press a note card: quick actions without opening the note
  void quickActions(JSONObject o){
    String[] items={o.optBoolean("pin")?"📌 Pin খুলো":"📌 Pin করো",
      o.optBoolean("fav")?"⭐ প্রিয় থেকে সরাও":"⭐ প্রিয় করো",
      "✏️ বদলাও","📄 কপি বানাও","🎨 রঙের label দাও","🗄️ Archive-এ রাখো","🗑️ Trash-এ পাঠাও"};
    new AlertDialog.Builder(this).setTitle(o.optString("title"))
      .setItems(items,(d,w)->{try{
        if(w==0){o.put("pin",!o.optBoolean("pin"));save();showHome();}
        else if(w==1){o.put("fav",!o.optBoolean("fav"));save();showHome();}
        else if(w==2)showEditor(o);
        else if(w==3){JSONObject c=new JSONObject(o.toString());
          c.put("id",UUID.randomUUID().toString());c.put("title",o.optString("title")+" (কপি)");
          c.put("ts",System.currentTimeMillis());c.remove("pin");c.remove("remindAt");
          c.remove("lastOpened");c.remove("views");c.remove("reviewCount");
          c.remove("lastReviewed");c.remove("sample");c.put("trash",false);
          List<String> ps=new ArrayList<>();
          for(String pf:pages(o)){File src=new File(getFilesDir(),pf);
            if(src.exists()){Bitmap b=BitmapFactory.decodeFile(src.getAbsolutePath());
              if(b!=null)ps.add(writePage(c,b));}}
          setPages(c,ps);notes.put(c);save();toast("কপি বানানো হয়েছে ✓");showHome();}
        else if(w==4)showColorPicker(o,false);
        else if(w==5){o.put("archived",true);save();toast("Archive-এ গেছে 🗄️");showHome();}
        else{o.put("trash",true);save();toast("Trash-এ গেছে");showHome();}
      }catch(Exception e){toast("হয়নি");}})
      .setNegativeButton("বাতিল",null).show();
  }

  void showColorPicker(JSONObject o,boolean fromDetail){
    new AlertDialog.Builder(this).setTitle("🎨 রঙের label — "+o.optString("title"))
      .setItems(LABEL_NAMES,(d,w)->{try{o.put("color",w);save();
        toast(w==0?"রঙের label সরানো হয়েছে":"Label দেওয়া হয়েছে: "+LABEL_NAMES[w]);if(fromDetail)showDetail(o);else showHome();}
        catch(Exception e){toast("হয়নি");}})
      .setNegativeButton("বাতিল",null).show();}
  // ---------- editor ----------
  EditText field(LinearLayout parent,String label,String hint,String val,boolean multi){
    parent.addView(tv(label,13,PURPLE,true),lp(-1,-2,14));
    EditText e=new EditText(this);e.setHint(hint);e.setText(val);e.setTextSize(15);e.setTextColor(inkC());e.setHintTextColor(mutC());e.setBackground(cardBg(cardC(),12));pad(e,14,12,14,12);
    if(multi){e.setMinLines(6);e.setGravity(Gravity.TOP);}
    parent.addView(e,lp(-1,-2,6));return e;
  }
  void showEditor(JSONObject o){
    editorOpen=true;
    editing=o;pendingBmp=null;pendingDirty=false;pendingBmps.clear();
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setGravity(Gravity.CENTER);back.setContentDescription("ফিরে যাও");
    hr.addView(back);back.setOnClickListener(v->leaveEditor());
    TextView title=tv(o==null?"  নতুন নোট":"  নোট বদলাও",22,NAVY,true);hr.addView(title);
    root.addView(tv(levelName()+" level • বিষয়: "+levelSubjects()+"\nবই, বিষয় আর টপিক দিলে নোটটা নিজে থেকেই সাজানো জায়গায় থাকবে।",13,MUT,false),lp(-1,-2,8));
    fBook=field(root,"📚 বই",levelBookHint(),o==null?"":o.optString("book"),false);
    fSubject=field(root,"🎓 বিষয়","যেমন: পদার্থবিজ্ঞান",o==null?"":o.optString("subject"),false);
    fTopic=field(root,"🏷️ টপিক / অধ্যায়","যেমন: ভেক্টর",o==null?"":o.optString("topic"),false);
    fTags=field(root,"🏷️ Tag (কমা দিয়ে আলাদা করো)","যেমন: পরীক্ষা, সূত্র, গুরুত্বপূর্ণ",o==null?"":o.optString("tags"),false);
    fTitle=field(root,"✏️ নোটের শিরোনাম","যেমন: ভেক্টরের মূল সূত্র",o==null?"":o.optString("title"),false);
    Button tplB=btn("🧩 তৈরি ছক (template) বসাও — সূত্র / সংজ্ঞা / MCQ ভুল",Color.WHITE,PURPLE);
    root.addView(tplB,lp(-1,dp(48),14));tplB.setOnClickListener(v->showTemplates());
    fBody=field(root,"📝 নোট লেখো (টাইপ করে)","এখানে তোমার নোট লেখো…",o==null?"":o.optString("body"),true);
    root.addView(tv("📷 ছবি / স্ক্যান যোগ করো (একাধিক পৃষ্ঠা যোগ করা যায়)",13,PURPLE,true),lp(-1,-2,18));
    fPageInfo=tv("",12,MUT,false);root.addView(fPageInfo,lp(-1,-2,6));updatePageInfo();
    LinearLayout pr=row();root.addView(pr,lp(-1,-2,8));
    Button cam=btn("📸 ছবি তোলো",Color.WHITE,NAVY);pr.addView(cam,new LinearLayout.LayoutParams(0,-2,1));
    cam.setOnClickListener(v->{Intent i=new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
      try{File cf=new File(getFilesDir(),"camera_tmp.jpg");if(cf.exists())cf.delete();cf.createNewFile();
        Uri uri=Uri.parse("content://com.plabon.studynotes.share/camera_tmp.jpg");
        i.putExtra(MediaStore.EXTRA_OUTPUT,uri);
        i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivityForResult(i,REQ_CAMERA);}catch(Exception e){toast("ক্যামেরা খোলা গেল না");}});
    View gg=new View(this);pr.addView(gg,new LinearLayout.LayoutParams(dp(10),1));
    Button gal=btn("🖼️ গ্যালারি থেকে",Color.WHITE,NAVY);pr.addView(gal,new LinearLayout.LayoutParams(0,-2,1));
    gal.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("image/*");startActivityForResult(i,REQ_GALLERY);});
    Button drawB=btn("🎨 আঁকার বোর্ডে লেখো",Color.WHITE,PURPLE);
    root.addView(drawB,lp(-1,dp(48),10));
    drawB.setOnClickListener(v->{captureEditor();showBoard(editing,false);});
    fPreview=new ImageView(this);fPreview.setAdjustViewBounds(true);fPreview.setBackground(cardBg(0xFFF1F5F9,14));
    root.addView(fPreview,lp(-1,-2,12));
    fPreview.setOnClickListener(v->{Bitmap b=pendingBmps.isEmpty()?pendingBmp:pendingBmps.get(pendingBmps.size()-1);
      String pf=null;
      if(b==null&&editing!=null&&!pages(editing).isEmpty()){pf=pages(editing).get(0);
        File ff=new File(getFilesDir(),pf);
        if(ff.exists())b=BitmapFactory.decodeFile(ff.getAbsolutePath());}
      if(b!=null){captureEditor();showPhotoViewer(editing,b,pf);}else toast("আগে ছবি যোগ করো");});
    if(o!=null&&!pages(o).isEmpty()){File f=new File(getFilesDir(),pages(o).get(0));
      if(f.exists())fPreview.setImageBitmap(BitmapFactory.decodeFile(f.getAbsolutePath()));}
    Button saveB=btn("💾  নোট সেভ করো",PURPLE,Color.WHITE);saveB.setTextSize(16);
    root.addView(saveB,lp(-1,dp(54),22));saveB.setOnClickListener(v->saveNote());
    editorSnapshot=editorState();
    setContentView(sv);
  }
  void updatePageInfo(){if(fPageInfo==null)return;
    int existing=editing==null?0:pages(editing).size();
    fPageInfo.setText("পৃষ্ঠা: "+(existing+pendingBmps.size())+"টা"
      +(pendingBmps.isEmpty()?"":" (নতুন "+pendingBmps.size()+"টা সেভ করলেই যোগ হবে)"));}
  @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);
    if(res!=RESULT_OK)return; if(data==null&&req!=REQ_CAMERA&&req!=23)return;
    if(req==REQ_AI_GALLERY||req==REQ_AI_CAMERA){
      try{Bitmap b=null;
        if(req==REQ_AI_CAMERA){File cf=new File(getFilesDir(),"camera_tmp.jpg");
          if(cf.exists()&&cf.length()>1000){b=decodeSampled(cf,1600);b=applyExif(cf,b);}
          else if(data!=null&&data.getExtras()!=null)b=(Bitmap)data.getExtras().get("data");}
        else if(data!=null&&data.getData()!=null)b=decodeUriSampled(data.getData(),1600);
        if(b!=null){aiPendingBmp=scale(b,1024);toast("ছবি যোগ হয়েছে ✓ এখন ➤ পাঠাও");}
        else toast("ছবি নেওয়া গেল না");
      }catch(Exception e){toast("ছবি নেওয়া গেল না");}
      showAiAssistant(aiNote,"");return;}
    if(req==13&&data!=null&&data.getData()!=null){importBackup(data.getData());return;}
    if(req==25&&data!=null&&data.getData()!=null){importTextFile(data.getData());return;}
    if(req==26&&data!=null&&data.getData()!=null){importPdf(data.getData());return;}
    try{Bitmap b=null;
      if(req==REQ_CAMERA){File cf=new File(getFilesDir(),"camera_tmp.jpg");
        if(cf.exists()&&cf.length()>1000){b=decodeSampled(cf,2000);b=applyExif(cf,b);}
        else if(data.getExtras()!=null)b=(Bitmap)data.getExtras().get("data");}
      else if((req==REQ_GALLERY||req==24)&&data.getData()!=null)b=decodeUriSampled(data.getData(),2000);
      else if(req==23){File cf=new File(getFilesDir(),"camera_tmp.jpg");
        if(cf.exists()&&cf.length()>1000){b=decodeSampled(cf,2000);b=applyExif(cf,b);}}
      if(b!=null&&(req==23||req==24)&&current!=null){
        appendPage(current,scale(b,1600));toast("নতুন পৃষ্ঠা যোগ হয়েছে ✓ ("+pages(current).size()+" পৃষ্ঠা)");showDetail(current);}
      else if(b!=null){pendingBmp=scale(b,1600);pendingBmps.add(pendingBmp);pendingDirty=true;
        if(fPreview!=null)fPreview.setImageBitmap(pendingBmp);updatePageInfo();
        toast("পৃষ্ঠা যোগ হয়েছে ✓ (মোট "+((editing==null?0:pages(editing).size())+pendingBmps.size())+" পৃষ্ঠা)");}
    }catch(Exception e){toast("ছবি নেওয়া গেল না");}
  }
  Bitmap scale(Bitmap b,int max){int w=b.getWidth(),h=b.getHeight();if(w<=max&&h<=max)return b;
    float s=(float)max/Math.max(w,h);return Bitmap.createScaledBitmap(b,(int)(w*s),(int)(h*s),true);}
  void saveNote(){
    String book=fBook.getText().toString().trim(),sub=fSubject.getText().toString().trim(),
      topic=fTopic.getText().toString().trim(),title=fTitle.getText().toString().trim(),body=fBody.getText().toString().trim();
    if(title.isEmpty()){toast("শিরোনাম দাও");return;}
    if(book.isEmpty())book="আমার বই";if(sub.isEmpty())sub="সাধারণ";if(topic.isEmpty())topic="সাধারণ";
    try{JSONObject o=editing;
      if(o!=null&&( !o.optString("title").equals(title)||!o.optString("body").equals(body)
          ||!o.optString("book").equals(book)||!o.optString("subject").equals(sub)
          ||!o.optString("topic").equals(topic)))noteSnapshot(o);
      if(o==null){o=new JSONObject();o.put("id",UUID.randomUUID().toString());o.put("img","");notes.put(o);}
      boolean isNew=editing==null;
      o.put("book",book);o.put("subject",sub);o.put("topic",topic);o.put("title",title);o.put("body",body);
      o.put("tags",fTags.getText().toString().trim());
      if(isNew)logActivity("create");
      if(o.optLong("createdAt")<=0)o.put("createdAt",isNew?System.currentTimeMillis():Math.max(1,o.optLong("ts")));
      o.put("ts",System.currentTimeMillis());o.remove("sample");
      if(!pendingBmps.isEmpty()){List<String> ps=pages(o);
        for(Bitmap pb:pendingBmps)ps.add(writePage(o,pb));
        setPages(o,ps);pendingBmps.clear();pendingDirty=false;}
      save();editorOpen=false;toast("নোট সেভ হয়েছে ✓");showDetail(o);
    }catch(Exception e){toast("সেভ হয়নি");}
  }

  // ---------- detail ----------
  void showDetail(JSONObject o){current=o;
    try{long now=System.currentTimeMillis();
      if(now-o.optLong("lastOpened")>60000){o.put("views",o.optInt("views")+1);logActivity("open");}
      o.put("lastOpened",now);save();}catch(Exception e){}
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  "+o.optString("book")+" › "+o.optString("subject")+" › "+o.optString("topic"),12,PURPLE,true));
    LinearLayout card=col();card.setBackground(cardBg(Color.WHITE,18));pad(card,18,18,18,18);root.addView(card,lp(-1,-2,14));
    card.addView(tv(o.optString("title"),22,NAVY,true));
    List<String> pgs=pages(o);
    for(int pi=0;pi<pgs.size();pi++){final int idx=pi;final String pf=pgs.get(pi);
      File f=new File(getFilesDir(),pf);if(!f.exists())continue;
      card.addView(tv("📄 পৃষ্ঠা "+(pi+1)+" / "+pgs.size(),13,PURPLE,true),lp(-1,-2,16));
      ImageView iv=new ImageView(this);iv.setAdjustViewBounds(true);
      iv.setImageBitmap(decodeSampled(f,800));iv.setContentDescription("পৃষ্ঠা "+(pi+1)+" — বড় করে দেখতে চাপ দাও");card.addView(iv,lp(-1,-2,8));
      // viewer/edit gets the full-resolution page so saving never degrades it
      iv.setOnClickListener(v->{boardNew=false;boardAddPage=false;
        Bitmap full=BitmapFactory.decodeFile(f.getAbsolutePath());
        if(full!=null)showPhotoViewer(o,full,pf);else toast("পৃষ্ঠা খোলা গেল না");});
      LinearLayout prow=row();card.addView(prow,lp(-1,-2,8));
      Button up=btn("⬆️ আগে",Color.WHITE,NAVY);up.setTextSize(12);prow.addView(up,new LinearLayout.LayoutParams(0,-2,1));
      up.setOnClickListener(v->{if(idx==0)return;try{List<String> ps=pages(o);
        Collections.swap(ps,idx,idx-1);setPages(o,ps);save();showDetail(o);}catch(Exception e){}});
      View pg1=new View(this);prow.addView(pg1,new LinearLayout.LayoutParams(dp(8),1));
      Button dn=btn("⬇️ পরে",Color.WHITE,NAVY);dn.setTextSize(12);prow.addView(dn,new LinearLayout.LayoutParams(0,-2,1));
      dn.setOnClickListener(v->{try{List<String> ps=pages(o);if(idx>=ps.size()-1)return;
        Collections.swap(ps,idx,idx+1);setPages(o,ps);save();showDetail(o);}catch(Exception e){}});
      View pg2=new View(this);prow.addView(pg2,new LinearLayout.LayoutParams(dp(8),1));
      Button pd=btn("🗑️ পৃষ্ঠা মুছো",Color.WHITE,0xFFDC2626);pd.setTextSize(12);prow.addView(pd,new LinearLayout.LayoutParams(0,-2,1));
      pd.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("এই পৃষ্ঠা মুছবে?")
        .setPositiveButton("মুছো",(d,w)->{try{List<String> ps=pages(o);ps.remove(pf);
          new File(getFilesDir(),pf).delete();setPages(o,ps);save();showDetail(o);}catch(Exception e){}})
        .setNegativeButton("না",null).show());}
    if(!pgs.isEmpty()){TextView hint=tv("🔍 যেকোনো পৃষ্ঠায় চাপ দাও — বড় করে পড়া, zoom আর সম্পাদনা করা যাবে",12,PURPLE,true);
      hint.setGravity(Gravity.CENTER);card.addView(hint,lp(-1,-2,10));}
    LinearLayout addRow=row();card.addView(addRow,lp(-1,-2,14));
    Button addCam=btn("📸 পৃষ্ঠা যোগ",Color.WHITE,PURPLE);addCam.setTextSize(13);
    addRow.addView(addCam,new LinearLayout.LayoutParams(0,-2,1));
    addCam.setOnClickListener(v->{current=o;Intent i=new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
      try{File cf=new File(getFilesDir(),"camera_tmp.jpg");if(cf.exists())cf.delete();cf.createNewFile();
        i.putExtra(MediaStore.EXTRA_OUTPUT,Uri.parse("content://com.plabon.studynotes.share/camera_tmp.jpg"));
        i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivityForResult(i,23);}catch(Exception e){toast("ক্যামেরা খোলা গেল না");}});
    View ag1=new View(this);addRow.addView(ag1,new LinearLayout.LayoutParams(dp(8),1));
    Button addGal=btn("🖼️ গ্যালারি",Color.WHITE,PURPLE);addGal.setTextSize(13);
    addRow.addView(addGal,new LinearLayout.LayoutParams(0,-2,1));
    addGal.setOnClickListener(v->{current=o;Intent i=new Intent(Intent.ACTION_GET_CONTENT);
      i.setType("image/*");startActivityForResult(i,24);});
    View ag2=new View(this);addRow.addView(ag2,new LinearLayout.LayoutParams(dp(8),1));
    Button addBoard=btn("🎨 বোর্ড পৃষ্ঠা",Color.WHITE,PURPLE);addBoard.setTextSize(13);
    addRow.addView(addBoard,new LinearLayout.LayoutParams(0,-2,1));
    addBoard.setOnClickListener(v->showBoard(o,true));
    if(!o.optString("body").isEmpty()){TextView bt=tv(o.optString("body"),prefs().getInt("textSize",16),NAVY,false);card.addView(bt,lp(-1,-2,14));
      LinearLayout trow=row();card.addView(trow,lp(-1,-2,10));
      Button smaller=btn("A− ছোট",Color.WHITE,NAVY);trow.addView(smaller,new LinearLayout.LayoutParams(0,-2,1));
      smaller.setOnClickListener(v->{int z=Math.max(13,prefs().getInt("textSize",16)-1);prefs().edit().putInt("textSize",z).apply();showDetail(o);});
      View tg=new View(this);trow.addView(tg,new LinearLayout.LayoutParams(dp(10),1));
      Button bigger=btn("A＋ বড়",Color.WHITE,NAVY);trow.addView(bigger,new LinearLayout.LayoutParams(0,-2,1));
      bigger.setOnClickListener(v->{int z=Math.min(24,prefs().getInt("textSize",16)+1);prefs().edit().putInt("textSize",z).apply();showDetail(o);});}
    if(!tagsOf(o).isEmpty()){StringBuilder tb=new StringBuilder("🏷️ ");
      for(String tg:tagsOf(o))tb.append("#").append(tg).append("  ");
      root.addView(tv(tb.toString().trim(),13,0xFFD97706,true),lp(-1,-2,14));}
    if(!o.optString("ocrText").isEmpty()){
      LinearLayout oc=col();oc.setBackground(cardBg(cardC(),16));pad(oc,16,14,16,14);root.addView(oc,lp(-1,-2,14));
      oc.addView(tv("🔤 ছবি থেকে নেওয়া লেখা (OCR)",14,PURPLE,true));
      oc.addView(tv(o.optString("ocrText"),14,NAVY,false),lp(-1,-2,8));
      Button ocp=btn("📋 লেখাটা কপি করো",Color.WHITE,NAVY);oc.addView(ocp,lp(-1,-2,10));
      ocp.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("ocr",o.optString("ocrText")));toast("কপি হয়েছে ✓");});}
    LinearLayout fr2=row();root.addView(fr2,lp(-1,-2,14));
    Button fav=btn(o.optBoolean("fav")?"⭐ প্রিয় থেকে সরাও":"⭐ প্রিয় করো",Color.WHITE,0xFFD97706);
    fr2.addView(fav,new LinearLayout.LayoutParams(0,-2,1));
    fav.setOnClickListener(v->{try{o.put("fav",!o.optBoolean("fav"));save();showDetail(o);}catch(Exception e){}});
    View fg2=new View(this);fr2.addView(fg2,new LinearLayout.LayoutParams(dp(10),1));
    Button ocr=btn("🔤 ছবি থেকে লেখা (OCR)",Color.WHITE,PURPLE);
    fr2.addView(ocr,new LinearLayout.LayoutParams(0,-2,1));
    ocr.setOnClickListener(v->showOcr(o));
    int curColor=o.optInt("color");
    Button colorB=btn(curColor>0?"🎨 Label: "+LABEL_NAMES[curColor]+"  (বদলাও)":"🎨 রঙের label দাও — গুরুত্বপূর্ণ নোট চিহ্নিত করো",Color.WHITE,curColor>0?LABEL_COLORS[curColor]:PURPLE);
    root.addView(colorB,lp(-1,dp(50),10));colorB.setOnClickListener(v->showColorPicker(o,true));
    int wc=wordCount(o);
    root.addView(tv("📖 "+(wc>0?wc+" শব্দ  •  পড়তে প্রায় "+Math.max(1,(wc+149)/150)+" মিনিট":"ছবির নোট")+"  •  "+Math.max(1,pgs.size())+" পৃষ্ঠা",12,MUT,false),lp(-1,-2,12));
    LinearLayout rrow=row();root.addView(rrow,lp(-1,-2,10));
    Button readB=btn("📖 পড়ার মোড",Color.WHITE,0xFF059669);rrow.addView(readB,new LinearLayout.LayoutParams(0,-2,1));
    readB.setOnClickListener(v->showReading(o));
    View rg=new View(this);rrow.addView(rg,new LinearLayout.LayoutParams(dp(10),1));
    Button copyB=btn("📋 লেখা কপি",Color.WHITE,NAVY);rrow.addView(copyB,new LinearLayout.LayoutParams(0,-2,1));
    copyB.setOnClickListener(v->{String t=o.optString("title")+"\n"+o.optString("book")+" › "+o.optString("subject")+" › "+o.optString("topic")+"\n\n"+o.optString("body")+(o.optString("ocrText").isEmpty()?"":"\n\n"+o.optString("ocrText"));
      android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
      cm.setPrimaryClip(ClipData.newPlainText("note",t));toast("নোটের লেখা কপি হয়েছে ✓");});
    Button listenB=btn("🔊 নোটটা শুনে পড়ো",Color.WHITE,0xFF059669);
    root.addView(listenB,lp(-1,dp(50),12));listenB.setOnClickListener(v->toggleSpeech(o,listenB));
    Button recallB=btn("🧠 মুখস্থ পরীক্ষা — নোট না দেখে মনে করে লেখো",Color.WHITE,0xFF7C3AED);
    root.addView(recallB,lp(-1,dp(50),10));recallB.setOnClickListener(v->showRecall(o));
    LinearLayout aiRow=row();root.addView(aiRow,lp(-1,-2,14));
    Button aiEx=btn("🤖 AI ব্যাখ্যা",Color.WHITE,0xFF7C3AED);aiEx.setTextSize(13);
    aiRow.addView(aiEx,new LinearLayout.LayoutParams(0,dp(50),1));
    aiEx.setOnClickListener(v->showAiAssistant(o,"explain"));
    View agx=new View(this);aiRow.addView(agx,new LinearLayout.LayoutParams(dp(8),1));
    Button aiSum=btn("📄 AI সারাংশ",Color.WHITE,0xFF7C3AED);aiSum.setTextSize(13);
    aiRow.addView(aiSum,new LinearLayout.LayoutParams(0,dp(50),1));
    aiSum.setOnClickListener(v->showAiAssistant(o,"summary"));
    View agy=new View(this);aiRow.addView(agy,new LinearLayout.LayoutParams(dp(8),1));
    Button aiQuiz=btn("❓ AI কুইজ",Color.WHITE,0xFF7C3AED);aiQuiz.setTextSize(13);
    aiRow.addView(aiQuiz,new LinearLayout.LayoutParams(0,dp(50),1));
    aiQuiz.setOnClickListener(v->showAiAssistant(o,"quiz"));
    showRelatedSection(root,o);
    Button share=btn("🔗  শেয়ার লিংক বানাও",PURPLE,Color.WHITE);share.setTextSize(16);
    root.addView(share,lp(-1,dp(54),18));share.setOnClickListener(v->shareLink(o,share));
    root.addView(tv("লিংক পাঠালে অন্যরা এই নোটটাই দেখতে পাবে। ছবি compress করে পাঠানো হয়, তাই ফ্রি storage-এ অনেক নোট ধরে।",12,MUT,false),lp(-1,-2,8));
    LinearLayout r2=row();root.addView(r2,lp(-1,-2,14));
    Button drive=btn("☁️ Drive-এ রাখো",Color.WHITE,NAVY);r2.addView(drive,new LinearLayout.LayoutParams(0,-2,1));
    drive.setOnClickListener(v->shareToDrive(o));
    View gg=new View(this);r2.addView(gg,new LinearLayout.LayoutParams(dp(10),1));
    Button edit=btn("✏️ বদলাও",Color.WHITE,NAVY);r2.addView(edit,new LinearLayout.LayoutParams(0,-2,1));
    edit.setOnClickListener(v->showEditor(o));
    Button ttB=btn("🕰️ Time Travel — আগের version ("+versionsOf("note:"+o.optString("id")).length()+"টা)",Color.WHITE,0xFFB45309);
    root.addView(ttB,lp(-1,dp(50),12));ttB.setOnClickListener(v->showNoteVersions(o));
    LinearLayout r3=row();root.addView(r3,lp(-1,-2,12));
    Button pin=btn(o.optBoolean("pin")?"📌 Pin খুলো":"📌 Pin করো",Color.WHITE,NAVY);
    r3.addView(pin,new LinearLayout.LayoutParams(0,-2,1));
    pin.setOnClickListener(v->{try{o.put("pin",!o.optBoolean("pin"));save();showDetail(o);}catch(Exception e){}});
    View gg2=new View(this);r3.addView(gg2,new LinearLayout.LayoutParams(dp(10),1));
    Button dup=btn("📄 কপি বানাও",Color.WHITE,NAVY);r3.addView(dup,new LinearLayout.LayoutParams(0,-2,1));
    dup.setOnClickListener(v->{try{JSONObject c=new JSONObject(o.toString());
      c.put("id",UUID.randomUUID().toString());c.put("title",o.optString("title")+" (কপি)");
      c.put("ts",System.currentTimeMillis());
      List<String> nps=new ArrayList<>();
      for(String pf:pages(o)){String nn="img_"+c.optString("id")+"_"+new Random().nextInt(999999)+".jpg";
        java.nio.file.Files.copy(new File(getFilesDir(),pf).toPath(),new File(getFilesDir(),nn).toPath());nps.add(nn);}
      setPages(c,nps);c.put("remindAt",0);c.remove("pin");c.remove("lastOpened");
      c.remove("views");c.remove("reviewCount");c.remove("lastReviewed");
      c.remove("sample");c.put("trash",false);
      notes.put(c);save();toast("কপি তৈরি ✓");showDetail(c);}catch(Exception e){toast("কপি হয়নি");}});
    String mastery=o.optString("mastery");
    Button mast=btn("mastered".equals(mastery)?"✅ শেখা হয়ে গেছে — আবার শিখছি করো":("learning".equals(mastery)?"📖 শিখছি — শেখা হলে চাপ দাও":"🎓 শেখা শুরু করো"),Color.WHITE,0xFF059669);
    root.addView(mast,lp(-1,dp(50),12));
    mast.setOnClickListener(v->{try{String cur=o.optString("mastery");
      o.put("mastery","mastered".equals(cur)?"learning":("learning".equals(cur)?"mastered":"learning"));
      if("mastered".equals(o.optString("mastery")))logActivity("mastered");
      save();toast("mastered".equals(o.optString("mastery"))?"✅ শেখা হয়ে গেছে!":"📖 শেখা চলছে");showDetail(o);}catch(Exception e){}});
    Button rem=btn(o.optLong("remindAt")>0?"🔔 Revision: "+remindText(o):"🔔 Revision reminder দাও",Color.WHITE,PURPLE);
    root.addView(rem,lp(-1,dp(50),12));rem.setOnClickListener(v->showReminderDialog(o));
    Button pdf=btn("📄 PDF বানিয়ে পাঠাও ("+Math.max(1,pages(o).size())+" পৃষ্ঠা)",Color.WHITE,PURPLE);root.addView(pdf,lp(-1,dp(50),12));
    pdf.setOnClickListener(v->exportPdf(o));
    Button arch=btn(o.optBoolean("archived")?"🗄️ Archive থেকে ফেরাও":"🗄️ Archive-এ রাখো",Color.WHITE,PURPLE);
    root.addView(arch,lp(-1,dp(50),12));
    arch.setOnClickListener(v->{try{boolean a=!o.optBoolean("archived");o.put("archived",a);save();
      toast(a?"Archive-এ গেছে 🗄️":"Archive থেকে ফিরেছে ✓");if(a)showHome();else showDetail(o);}catch(Exception e){}});
    long created=o.optLong("createdAt")>0?o.optLong("createdAt"):o.optLong("ts");
    root.addView(tv("🗓️ তৈরি: "+dateText(created)+"  •  শেষ বদল: "+dateText(o.optLong("ts"))
      +(o.optLong("lastOpened")>0?"  •  শেষ পড়া: "+dateText(o.optLong("lastOpened")):"")
      +"  •  Revision: "+o.optInt("reviewCount")+" বার",12,MUT,false),lp(-1,-2,14));
    List<JSONObject> rel=relatedNotes(o);
    if(!rel.isEmpty()){
      root.addView(tv("🔗 সম্পর্কিত নোট",15,PURPLE,true),lp(-1,-2,16));
      for(JSONObject x:rel){final JSONObject fx=x;
        LinearLayout rc=row();rc.setBackground(cardBg(cardC(),16));pad(rc,14,12,14,12);
        LinearLayout rt=col();rc.addView(rt,new LinearLayout.LayoutParams(0,-2,1));
        rt.addView(tv(x.optString("title"),15,NAVY,true));
        rt.addView(tv(x.optString("book")+" › "+x.optString("subject")+" › "+x.optString("topic"),12,MUT,false));
        rc.addView(tv("›",20,PURPLE,true));
        rc.setContentDescription("সম্পর্কিত নোট: "+x.optString("title"));
        rc.setOnClickListener(v->showDetail(fx));
        root.addView(rc,lp(-1,-2,8));}}
    Button del=btn("🗑️ Trash-এ পাঠাও",Color.WHITE,0xFFDC2626);root.addView(del,lp(-1,-2,12));
    del.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("মুছে ফেলবে?")
      .setMessage("নোটটা Trash-এ যাবে — সেখান থেকে ফেরানো যাবে।")
      .setPositiveButton("Trash-এ পাঠাও",(d,w)->{try{o.put("trash",true);save();toast("Trash-এ গেছে");showHome();}catch(Exception e){}}).setNegativeButton("না",null).show());
    setContentView(sv);
  }


  // ---------- v2.9.0 local: recall test (মুখস্থ পরীক্ষা) ----------
  java.util.Set<String> keyWords(String text){
    java.util.Set<String> stop=new HashSet<>(Arrays.asList("এবং","হলো","হয়","করে","থেকে","জন্য","সাথে","এটা","এই","যে","না","কি","কী","আর","বা","এর","তে","কে","the","and","for","with","that","this","from","are","was"));
    java.util.Set<String> out=new LinkedHashSet<>();
    for(String w:text.toLowerCase().split("[^\\p{L}\\p{N}]+")){
      if(w.length()>=3&&!stop.contains(w))out.add(w);
      if(out.size()>=120)break;
    }
    return out;
  }
  void showRecall(JSONObject o){
    String source=(o.optString("body")+" "+o.optString("ocrText")).trim();
    if(source.length()<20){toast("এই নোটে লেখা কম — আগে লেখা/OCR যোগ করো, তারপর মুখস্থ পরীক্ষা");return;}
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);back.setMinWidth(dp(48));back.setMinHeight(dp(48));back.setGravity(Gravity.CENTER);
    back.setContentDescription("নোটে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showDetail(o));
    hr.addView(tv("  🧠 মুখস্থ পরীক্ষা",22,NAVY,true));
    root.addView(tv(o.optString("title"),18,NAVY,true),lp(-1,-2,16));
    root.addView(tv(o.optString("book")+" › "+o.optString("subject")+" › "+o.optString("topic"),13,MUT,false),lp(-1,-2,6));
    root.addView(tv("নোটটা না দেখে যা যা মনে আছে নিচে লেখো। তারপর যাচাই চাপলে মূল শব্দ কতগুলো মনে পড়েছে দেখাবে — এটাই আসল মুখস্থ যাচাই।",14,MUT,false),lp(-1,-2,12));
    EditText ans=new EditText(this);ans.setHint("মনে করে লেখো…");ans.setTextSize(16);ans.setTextColor(inkC());ans.setHintTextColor(mutC());
    ans.setBackground(cardBg(cardC(),14));pad(ans,14,12,14,12);ans.setMinLines(7);ans.setGravity(Gravity.TOP);
    root.addView(ans,lp(-1,-2,14));
    TextView result=tv("",15,NAVY,true);root.addView(result,lp(-1,-2,14));
    Button check=btn("✅ যাচাই করো",PURPLE,Color.WHITE);root.addView(check,lp(-1,dp(54),14));
    check.setOnClickListener(v->{
      java.util.Set<String> keys=keyWords(source);
      java.util.Set<String> mine=keyWords(ans.getText().toString());
      if(mine.isEmpty()){toast("আগে মনে করে কিছু লেখো");return;}
      List<String> hit=new ArrayList<>(),miss=new ArrayList<>();
      for(String k:keys){if(mine.contains(k))hit.add(k);else miss.add(k);}
      int pct=keys.isEmpty()?0:(int)Math.round(100.0*hit.size()/keys.size());
      String verdict=pct>=80?"🏆 দারুণ! প্রায় সব মনে আছে":pct>=50?"👍 ভালো — আরেকবার পড়লে পাকা হবে":pct>=25?"📖 অর্ধেকের কম — নোটটা আবার পড়ো":"💪 এখনো কাঁচা — পড়ে আবার পরীক্ষা দাও";
      StringBuilder sb=new StringBuilder();
      sb.append(verdict).append("\nমূল শব্দ ").append(keys.size()).append("টার মধ্যে মনে পড়েছে ").append(hit.size()).append("টা (").append(pct).append("%)");
      if(!miss.isEmpty()){sb.append("\n\n❌ বাদ পড়েছে: ");
        for(int i=0;i<Math.min(20,miss.size());i++){if(i>0)sb.append(", ");sb.append(miss.get(i));}
        if(miss.size()>20)sb.append(" … আরও ").append(miss.size()-20).append("টা");}
      result.setText(sb.toString());
      try{o.put("recallBest",Math.max(o.optInt("recallBest"),pct));o.put("recallCount",o.optInt("recallCount")+1);save();}catch(Exception e){}
      logActivity("recall");
    });
    if(o.optInt("recallCount")>0)root.addView(tv("আগের সেরা score: "+o.optInt("recallBest")+"%  •  পরীক্ষা দিয়েছ "+o.optInt("recallCount")+" বার",13,MUT,false),lp(-1,-2,10));
    Button reveal=btn("👀 নোটটা দেখো (হার মানলে)",Color.WHITE,PURPLE);root.addView(reveal,lp(-1,dp(50),12));
    reveal.setOnClickListener(v->showDetail(o));
    setContentView(sv);
  }

  // ---------- templates + read aloud (v2.1.0) ----------
  void showTemplates(){
    String[] names={"📐 সূত্রের নোট","📖 সংজ্ঞা ও ব্যাখ্যা","❌ MCQ ভুলের খাতা","🧾 অধ্যায় সারাংশ","🧮 অঙ্কের ধাপ","🌍 English vocabulary"};
    String[] bodies={
      "📌 সূত্র:\n\n🔹 প্রতীকগুলোর মানে:\n• \n• \n\n✅ কখন ব্যবহার করব:\n\n⚠️ সাধারণ ভুল:\n\n✍️ একটা উদাহরণ:\n",
      "📌 সংজ্ঞা:\n\n💡 সহজ ভাষায় মানে:\n\n🔹 মূল পয়েন্ট:\n• \n• \n• \n\n✍️ উদাহরণ:\n\n❓ পরীক্ষায় কীভাবে আসতে পারে:\n",
      "❌ প্রশ্ন:\n\nআমার উত্তর:\nসঠিক উত্তর:\n\n🤔 কেন ভুল হলো:\n\n✅ মনে রাখার নিয়ম:\n\n🔁 আবার দেখব (তারিখ):\n",
      "🧾 অধ্যায়ের মূল কথা:\n\n🔹 গুরুত্বপূর্ণ টপিক:\n• \n• \n• \n\n📐 সূত্র / তারিখ / নাম:\n• \n\n⚠️ যেখানে ভুল হয়:\n\n✅ শেষ মুহূর্তে যা দেখব:\n",
      "🧮 প্রশ্ন:\n\nদেওয়া আছে:\nবের করতে হবে:\n\nধাপ ১:\nধাপ ২:\nধাপ ৩:\n\n✅ উত্তর:\n⚠️ খেয়াল রাখব:\n",
      "Word:\nMeaning (বাংলা):\nSynonym:\nAntonym:\n\n✍️ Sentence:\n\n🧠 মনে রাখার কৌশল:\n"};
    String[] tags={"সূত্র","সংজ্ঞা","MCQ ভুল","সারাংশ","অঙ্ক","vocabulary"};
    new AlertDialog.Builder(this).setTitle("🧩 কোন ছকটা বসাবে?")
      .setItems(names,(d,w)->{
        String cur=fBody.getText().toString();
        fBody.setText(cur.trim().isEmpty()?bodies[w]:cur.trim()+"\n\n————————\n"+bodies[w]);
        fBody.setSelection(fBody.getText().length());
        String tg=fTags.getText().toString().trim();
        if(!tg.contains(tags[w]))fTags.setText(tg.isEmpty()?tags[w]:tg+", "+tags[w]);
        toast("ছক বসেছে ✓ — এখন পূরণ করো");})
      .setNegativeButton("বাতিল",null).show();
  }
  void stopSpeech(){speaking=false;if(tts!=null)try{tts.stop();}catch(Exception e){}}
  void toggleSpeech(JSONObject o,Button b){
    if(speaking){stopSpeech();b.setText("🔊 শুনে পড়ো");toast("পড়া থামল");return;}
    String text=(o.optString("title")+". "+o.optString("body")+" "+o.optString("ocrText")).trim();
    if(text.replace(".","").trim().isEmpty()){toast("শোনার মতো লেখা নেই — আগে লেখা/OCR যোগ করো");return;}
    Runnable speak=()->{
      int r=tts.setLanguage(new Locale("bn","BD"));
      if(r==TextToSpeech.LANG_MISSING_DATA||r==TextToSpeech.LANG_NOT_SUPPORTED)
        r=tts.setLanguage(new Locale("bn","IN"));
      if(r==TextToSpeech.LANG_MISSING_DATA||r==TextToSpeech.LANG_NOT_SUPPORTED){
        toast("ফোনে বাংলা voice নেই — Settings › Text-to-speech থেকে বাংলা voice নামাও");return;}
      tts.setSpeechRate(0.95f);speaking=true;b.setText("⏹️ পড়া থামাও");
      toast("🔊 পড়ছি… থামাতে আবার চাপ দাও");
      // queue in chunks so long notes are not cut off
      int mode=TextToSpeech.QUEUE_FLUSH;
      for(int i=0;i<text.length();i+=3000){
        tts.speak(text.substring(i,Math.min(text.length(),i+3000)),mode,null,"note"+i);
        mode=TextToSpeech.QUEUE_ADD;}
    };
    if(tts!=null&&ttsReady)speak.run();
    else{toast("Voice তৈরি হচ্ছে…");
      tts=new TextToSpeech(this,st->{ttsReady=(st==TextToSpeech.SUCCESS);
        if(ttsReady)speak.run();else toast("Voice চালু হলো না");});}
  }
  void showArchive(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  🗄️ Archive",20,NAVY,true));
    root.addView(tv("পুরোনো নোট এখানে আলাদা থাকে — হোমে ভিড় করে না, কিন্তু হারায়ও না।",13,MUT,false),lp(-1,-2,10));
    List<JSONObject> ar=archiveList();
    if(ar.isEmpty())root.addView(tv("Archive খালি। নোট খুলে “Archive-এ রাখো” চাপ দিলে এখানে আসবে।",15,MUT,false),lp(-1,-2,30));
    for(JSONObject o:ar){LinearLayout c=col();c.setBackground(cardBg(Color.WHITE,16));pad(c,14,14,14,14);root.addView(c,lp(-1,-2,12));
      c.addView(tv(o.optString("title"),16,NAVY,true));
      c.addView(tv(o.optString("book")+" › "+o.optString("subject")+" › "+o.optString("topic"),12,MUT,false));
      LinearLayout r=row();c.addView(r,lp(-1,-2,10));
      Button open=btn("📖 খোলো",Color.WHITE,PURPLE);r.addView(open,new LinearLayout.LayoutParams(0,-2,1));
      open.setOnClickListener(v->showDetail(o));
      View g=new View(this);r.addView(g,new LinearLayout.LayoutParams(dp(8),1));
      Button restore=btn("♻️ হোমে ফেরাও",Color.WHITE,0xFF059669);r.addView(restore,new LinearLayout.LayoutParams(0,-2,1));
      restore.setOnClickListener(v->{try{o.put("archived",false);save();toast("হোমে ফিরেছে ✓");showArchive();}catch(Exception e){}});}
    setContentView(sv);
  }
  void showReading(JSONObject o){
    boolean sepia=prefs().getBoolean("readSepia",true);
    int bg=sepia?0xFFF7F0DC:(dark()?0xFF0B1120:Color.WHITE);
    int ink=sepia?0xFF3E2F1C:inkC();
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bg);
    LinearLayout root=col();pad(root,24,28,24,60);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,ink,true);hr.addView(back);back.setOnClickListener(v->{getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);showDetail(o);});
    hr.addView(tv("  📖 পড়ার মোড",15,ink,true));
    root.addView(tv(o.optString("title"),26,ink,true),lp(-1,-2,18));
    root.addView(tv(o.optString("book")+" › "+o.optString("subject")+" › "+o.optString("topic"),13,PURPLE,true),lp(-1,-2,8));
    int fs=prefs().getInt("readSize",19);
    String body=o.optString("body");
    if(!body.isEmpty()){TextView bt=tv(body,fs,ink,false);bt.setLineSpacing(0,1.55f);root.addView(bt,lp(-1,-2,20));}
    if(!o.optString("ocrText").isEmpty()){root.addView(tv("🔤 ছবি থেকে নেওয়া লেখা",15,PURPLE,true),lp(-1,-2,22));
      TextView ot=tv(o.optString("ocrText"),fs,ink,false);ot.setLineSpacing(0,1.55f);root.addView(ot,lp(-1,-2,10));}
    if(body.isEmpty()&&o.optString("ocrText").isEmpty())
      root.addView(tv("এই নোটে লেখা নেই — ছবির পৃষ্ঠা বড় করে দেখতে নোটে ফিরে পৃষ্ঠায় চাপ দাও।",16,ink,false),lp(-1,-2,20));
    Button listenR=btn("🔊 শুনে পড়ো",Color.WHITE,0xFF059669);
    root.addView(listenR,lp(-1,dp(50),24));listenR.setOnClickListener(v->toggleSpeech(o,listenR));
    LinearLayout cr=row();root.addView(cr,lp(-1,-2,12));
    Button sm=btn("A−",Color.WHITE,NAVY);cr.addView(sm,new LinearLayout.LayoutParams(0,-2,1));
    sm.setOnClickListener(v->{prefs().edit().putInt("readSize",Math.max(15,prefs().getInt("readSize",19)-1)).apply();showReading(o);});
    View g1=new View(this);cr.addView(g1,new LinearLayout.LayoutParams(dp(8),1));
    Button bg2=btn("A＋",Color.WHITE,NAVY);cr.addView(bg2,new LinearLayout.LayoutParams(0,-2,1));
    bg2.setOnClickListener(v->{prefs().edit().putInt("readSize",Math.min(30,prefs().getInt("readSize",19)+1)).apply();showReading(o);});
    View g2=new View(this);cr.addView(g2,new LinearLayout.LayoutParams(dp(8),1));
    Button th=btn(sepia?"🌙 রাতের রং":"📜 কাগজের রং",Color.WHITE,PURPLE);cr.addView(th,new LinearLayout.LayoutParams(0,-2,1));
    th.setOnClickListener(v->{prefs().edit().putBoolean("readSepia",!prefs().getBoolean("readSepia",true)).apply();showReading(o);});
    root.addView(tv("পড়ার সময় screen জেগে থাকবে।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  }
  void deleteNote(JSONObject o){JSONArray n=new JSONArray();
    for(int i=0;i<notes.length();i++){JSONObject x=notes.optJSONObject(i);
      if(!x.optString("id").equals(o.optString("id")))n.put(x);}
    notes=n;save();
    for(String pf:pages(o))new File(getFilesDir(),pf).delete();
    toast("মুছে ফেলা হয়েছে");
  }


  // ---------- PDF-like photo viewer + editor ----------
  Bitmap decodeSampled(File f,int max){
    BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
    BitmapFactory.decodeFile(f.getAbsolutePath(),o);
    int sample=1;while(Math.max(o.outWidth,o.outHeight)/sample>max*2)sample*=2;
    BitmapFactory.Options o2=new BitmapFactory.Options();o2.inSampleSize=sample;
    return BitmapFactory.decodeFile(f.getAbsolutePath(),o2);
  }
  // gallery photos can be huge (50MP+): decode sampled so low-RAM phones don't crash
  Bitmap decodeUriSampled(Uri uri,int max)throws Exception{
    BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
    InputStream in1=getContentResolver().openInputStream(uri);
    BitmapFactory.decodeStream(in1,null,o);if(in1!=null)in1.close();
    int sample=1;while(Math.max(o.outWidth,o.outHeight)/sample>max*2)sample*=2;
    BitmapFactory.Options o2=new BitmapFactory.Options();o2.inSampleSize=sample;
    InputStream in2=getContentResolver().openInputStream(uri);
    Bitmap b=BitmapFactory.decodeStream(in2,null,o2);if(in2!=null)in2.close();
    return b;
  }
  Bitmap applyExif(File f,Bitmap b){try{
    int ori=new ExifInterface(f.getAbsolutePath()).getAttributeInt(ExifInterface.TAG_ORIENTATION,ExifInterface.ORIENTATION_NORMAL);
    Matrix m=new Matrix();
    if(ori==ExifInterface.ORIENTATION_ROTATE_90)m.postRotate(90);
    else if(ori==ExifInterface.ORIENTATION_ROTATE_180)m.postRotate(180);
    else if(ori==ExifInterface.ORIENTATION_ROTATE_270)m.postRotate(270);
    else return b;
    return Bitmap.createBitmap(b,0,0,b.getWidth(),b.getHeight(),m,true);
  }catch(Exception e){return b;}}

  class ZoomView extends View{
    Matrix m=new Matrix(); float baseScale=1, curScale=1;
    ScaleGestureDetector sgd; GestureDetector gd;
    float lastX,lastY; boolean dragging=false;
    boolean cropMode=false, drawMode=false;
    java.util.List<Path> strokes=new ArrayList<>(), redoStrokes=new ArrayList<>(); java.util.List<int[]> redoStyle=new ArrayList<>(); java.util.List<int[]> strokeStyle=new ArrayList<>();
    Path curPath=null; int penColor=0xFF111827; float penWidth=6f; float cropX1,cropY1,cropX2,cropY2; boolean cropDrag=false;
    boolean lineMode=false; float lineX,lineY; String pendingText=null;
    ZoomView(Context c){super(c);setBackgroundColor(0xFF111827);
      sgd=new ScaleGestureDetector(c,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
        public boolean onScale(ScaleGestureDetector d){
          float ns=Math.max(baseScale*0.8f,Math.min(baseScale*14f,curScale*d.getScaleFactor()));
          float f=ns/curScale;curScale=ns;
          m.postScale(f,f,d.getFocusX(),d.getFocusY());clamp();invalidate();updatePct();return true;}
      });
      gd=new GestureDetector(c,new GestureDetector.SimpleOnGestureListener(){
        public boolean onDoubleTap(MotionEvent e){
          float target=curScale>baseScale*1.4f?baseScale:baseScale*3f;
          float f=target/curScale;curScale=target;
          m.postScale(f,f,e.getX(),e.getY());clamp();invalidate();updatePct();return true;}
      });
    }
    void setBitmap(){m.reset();curScale=baseScale=1;requestLayout();invalidate();}
    protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);fit();}
    void fit(){if(viewerBmp==null||getWidth()==0)return;
      float sx=(float)getWidth()/viewerBmp.getWidth(), sy=(float)getHeight()/viewerBmp.getHeight();
      baseScale=Math.min(sx,sy);curScale=baseScale;m.reset();m.postScale(baseScale,baseScale);
      m.postTranslate((getWidth()-viewerBmp.getWidth()*baseScale)/2f,(getHeight()-viewerBmp.getHeight()*baseScale)/2f);
      invalidate();updatePct();}
    void clamp(){if(viewerBmp==null)return;
      float[] v=new float[9];m.getValues(v);
      float iw=viewerBmp.getWidth()*curScale, ih=viewerBmp.getHeight()*curScale;
      float tx=v[Matrix.MTRANS_X], ty=v[Matrix.MTRANS_Y];
      float ntx=iw<=getWidth()?(getWidth()-iw)/2f:Math.max(getWidth()-iw,Math.min(0,tx));
      float nty=ih<=getHeight()?(getHeight()-ih)/2f:Math.max(getHeight()-ih,Math.min(0,ty));
      m.postTranslate(ntx-tx,nty-ty);}
    protected void onDraw(Canvas cv){super.onDraw(cv);
      if(viewerBmp!=null){Paint p=new Paint(Paint.FILTER_BITMAP_FLAG|Paint.ANTI_ALIAS_FLAG);
        // page shadow / PDF feel
        float[] v=new float[9];m.getValues(v);
        Paint sh=new Paint();sh.setColor(0x66000000);
        cv.drawRect(v[2]+6,v[5]+8,v[2]+viewerBmp.getWidth()*curScale+6,v[5]+viewerBmp.getHeight()*curScale+8,sh);
        cv.drawBitmap(viewerBmp,m,p);}
      if(!strokes.isEmpty()||curPath!=null){cv.save();cv.concat(m);
        for(int i=0;i<strokes.size();i++){Paint sp=new Paint(Paint.ANTI_ALIAS_FLAG);
          sp.setColor(strokeStyle.get(i)[0]);sp.setStrokeWidth(strokeStyle.get(i)[1]/10f);
          sp.setStyle(Paint.Style.STROKE);sp.setStrokeCap(Paint.Cap.ROUND);sp.setStrokeJoin(Paint.Join.ROUND);
          cv.drawPath(strokes.get(i),sp);}
        if(curPath!=null){Paint sp=new Paint(Paint.ANTI_ALIAS_FLAG);sp.setColor(penColor);
          sp.setStrokeWidth(penWidth);sp.setStyle(Paint.Style.STROKE);
          sp.setStrokeCap(Paint.Cap.ROUND);sp.setStrokeJoin(Paint.Join.ROUND);cv.drawPath(curPath,sp);}
        cv.restore();}
      if(cropMode&&cropDrag){Paint cp=new Paint();cp.setColor(0xFF7C3AED);cp.setStyle(Paint.Style.STROKE);cp.setStrokeWidth(4);
        cv.drawRect(Math.min(cropX1,cropX2),Math.min(cropY1,cropY2),Math.max(cropX1,cropX2),Math.max(cropY1,cropY2),cp);
        Paint fill=new Paint();fill.setColor(0x337C3AED);
        cv.drawRect(Math.min(cropX1,cropX2),Math.min(cropY1,cropY2),Math.max(cropX1,cropX2),Math.max(cropY1,cropY2),fill);}
    }
    void stampText(String text,float[] pt){
      if(viewerBmp==null)return;
      Bitmap out=viewerBmp.copy(Bitmap.Config.ARGB_8888,true);
      Canvas cv=new Canvas(out);
      Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);
      tp.setColor(penColor==Color.WHITE||(penColor>>>24)<200?0xFFDC2626:penColor);
      tp.setTextSize(Math.max(30f,viewerBmp.getWidth()/16f));
      tp.setTypeface(Typeface.DEFAULT_BOLD);
      float tw=tp.measureText(text);
      Paint bg=new Paint();bg.setColor(0xCCFFFFFF);
      cv.drawRect(pt[0]-8,pt[1]-tp.getTextSize()-6,pt[0]+tw+8,pt[1]+12,bg);
      cv.drawText(text,pt[0],pt[1],tp);
      viewerBmp=out;
    }
    float[] toBitmap(float x,float y){Matrix inv=new Matrix();m.invert(inv);
      float[] pts={x,y};inv.mapPoints(pts);return pts;}
    public boolean onTouchEvent(MotionEvent e){
      if(drawMode){
        float[] pt=toBitmap(e.getX(),e.getY());
        if(e.getAction()==MotionEvent.ACTION_DOWN&&pendingText!=null){stampText(pendingText,pt);pendingText=null;invalidate();return true;}
        if(e.getAction()==MotionEvent.ACTION_DOWN){curPath=new Path();curPath.moveTo(pt[0],pt[1]);lineX=pt[0];lineY=pt[1];}
        else if(e.getAction()==MotionEvent.ACTION_MOVE&&curPath!=null){
          if(lineMode){curPath.reset();curPath.moveTo(lineX,lineY);curPath.lineTo(pt[0],pt[1]);}
          else curPath.lineTo(pt[0],pt[1]);}
        else if(e.getAction()==MotionEvent.ACTION_UP&&curPath!=null){
          strokes.add(curPath);strokeStyle.add(new int[]{penColor,(int)(penWidth*10)});curPath=null;}
        invalidate();return true;
      }
      if(cropMode){
        if(e.getAction()==MotionEvent.ACTION_DOWN){cropX1=cropX2=e.getX();cropY1=cropY2=e.getY();cropDrag=true;}
        else if(e.getAction()==MotionEvent.ACTION_MOVE){cropX2=e.getX();cropY2=e.getY();}
        invalidate();return true;
      }
      sgd.onTouchEvent(e);gd.onTouchEvent(e);
      if(e.getPointerCount()==1){
        if(e.getAction()==MotionEvent.ACTION_DOWN){lastX=e.getX();lastY=e.getY();dragging=true;}
        else if(e.getAction()==MotionEvent.ACTION_MOVE&&dragging&&!sgd.isInProgress()){
          m.postTranslate(e.getX()-lastX,e.getY()-lastY);lastX=e.getX();lastY=e.getY();clamp();invalidate();}
        else if(e.getAction()==MotionEvent.ACTION_UP)dragging=false;
      }
      return true;
    }
    RectF cropRectInBitmap(){
      Matrix inv=new Matrix();if(!m.invert(inv))return null;
      float[] pts={Math.min(cropX1,cropX2),Math.min(cropY1,cropY2),Math.max(cropX1,cropX2),Math.max(cropY1,cropY2)};
      inv.mapPoints(pts);
      return new RectF(Math.max(0,pts[0]),Math.max(0,pts[1]),
        Math.min(viewerBmp.getWidth(),pts[2]),Math.min(viewerBmp.getHeight(),pts[3]));
    }
  }
  void updatePct(){if(zoomPct!=null&&zoomView!=null&&zoomView.baseScale>0)
    zoomPct.setText(Math.round(zoomView.curScale/zoomView.baseScale*100)+"%");}

  void showPhotoViewer(JSONObject o,Bitmap bmp){showPhotoViewer(o,bmp,null);}
  void showPhotoViewer(JSONObject o,Bitmap bmp,String pageFile){
    viewerOpen=true;viewerNote=o;viewerBmp=bmp;viewerOrig=bmp;viewerPageFile=pageFile;
    viewerPageIdx=(o!=null&&pageFile!=null)?pages(o).indexOf(pageFile):-1;
    FrameLayout frame=new FrameLayout(this);frame.setBackgroundColor(0xFF111827);
    zoomView=new ZoomView(this);
    frame.addView(zoomView,new FrameLayout.LayoutParams(-1,-1));
    // top bar
    LinearLayout top=row();top.setBackgroundColor(0xCC111827);pad(top,14,10,14,10);
    TextView close=tv("✕",22,Color.WHITE,true);close.setMinWidth(dp(48));close.setMinHeight(dp(48));
    close.setGravity(Gravity.CENTER);close.setContentDescription("বন্ধ করো");top.addView(close);
    close.setOnClickListener(v->onBackPressed());
    TextView ttl=tv("  "+(o==null?"নোটের ছবি":o.optString("title")),16,Color.WHITE,true);
    top.addView(ttl,new LinearLayout.LayoutParams(0,-2,1));
    if(o!=null&&viewerPageIdx>=0&&pages(o).size()>1){
      TextView prev=tv("‹ আগের  ",14,Color.WHITE,true);prev.setMinHeight(dp(48));
      prev.setGravity(Gravity.CENTER);prev.setContentDescription("আগের পৃষ্ঠা");top.addView(prev);
      prev.setOnClickListener(v->navViewerPage(-1));
      viewerPageLabel=tv("পৃষ্ঠা "+(viewerPageIdx+1)+"/"+pages(o).size(),13,0xFFDDD6FE,true);top.addView(viewerPageLabel);
      TextView next=tv("  পরের ›  ",14,Color.WHITE,true);next.setMinHeight(dp(48));
      next.setGravity(Gravity.CENTER);next.setContentDescription("পরের পৃষ্ঠা");top.addView(next);
      next.setOnClickListener(v->navViewerPage(1));
    } else viewerPageLabel=null;
    zoomPct=tv("100%",13,0xFFDDD6FE,true);top.addView(zoomPct);
    FrameLayout.LayoutParams tp=new FrameLayout.LayoutParams(-1,-2);tp.gravity=Gravity.TOP;
    frame.addView(top,tp);
    // bottom edit bar
    LinearLayout bottom=col();bottom.setBackgroundColor(0xE6111827);pad(bottom,10,8,10,12);
    TextView hint=tv("দুই আঙুলে zoom • টেনে সরাও • দুইবার চাপে বড়/ছোট",11,0xFFCBD5E1,false);
    hint.setGravity(Gravity.CENTER);bottom.addView(hint);
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout tools=row();pad(tools,0,8,0,0);hs.addView(tools);bottom.addView(hs);
    String[][] defs={{"✨ লেখা স্পষ্ট","enhance"},{"✂️ কাটো","crop"},{"↻ ঘোরাও","rotate"},
      {"☀️ উজ্জ্বল+","bright"},{"◐ কনট্রাস্ট+","contrast"},
      {"🖊️ আঁকো","draw"},{"🎨 রং","color"},{"〰️ মোটা/চিকন","width"},{"🖍️ হাইলাইট","highlight"},{"📏 সোজা লাইন","line"},{"🔤 লেখা বসাও","text"},{"⌫ আঁকা মুছো","undo"},{"↪️ Redo","redo"},{"🧽 ইরেজার","eraser"},{"↔️ Fit","fit"},
      {"🔍＋","zoomin"},{"🔍－","zoomout"},
      {"↩️ আগের মতো","reset"},{"💾 সেভ করো","save"}};
    for(String[] d:defs){Button b=btn(d[0],0xFF1F2937,Color.WHITE);b.setTextSize(13);
      LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,dp(46));bp.rightMargin=dp(8);
      tools.addView(b,bp);final String act=d[1];
      b.setOnClickListener(v->viewerAction(act,b));}
    FrameLayout.LayoutParams bp2=new FrameLayout.LayoutParams(-1,-2);bp2.gravity=Gravity.BOTTOM;
    frame.addView(bottom,bp2);
    setContentView(frame);
    zoomView.post(()->zoomView.fit());
  }
  void navViewerPage(int dir){
    if(viewerNote==null||viewerPageIdx<0)return;
    List<String> ps=pages(viewerNote);
    int ni=viewerPageIdx+dir;
    if(ni<0||ni>=ps.size()){toast(dir<0?"এটাই প্রথম পৃষ্ঠা":"এটাই শেষ পৃষ্ঠা");return;}
    // auto-save current page edits before leaving it
    try{viewerBmp=bakeStrokes();
      if(viewerPageFile!=null&&!viewerPageFile.isEmpty()){
        FileOutputStream out=new FileOutputStream(new File(getFilesDir(),viewerPageFile));
        viewerBmp.compress(Bitmap.CompressFormat.JPEG,88,out);out.close();}
    }catch(Exception e){}
    String pf=ps.get(ni);File f=new File(getFilesDir(),pf);
    Bitmap bmp=f.exists()?BitmapFactory.decodeFile(f.getAbsolutePath()):null;
    if(bmp==null){toast("পৃষ্ঠা খোলা গেল না");return;}
    viewerPageIdx=ni;viewerPageFile=pf;viewerBmp=bmp;viewerOrig=bmp;
    if(zoomView!=null){zoomView.strokes.clear();zoomView.strokeStyle.clear();
      zoomView.redoStrokes.clear();zoomView.redoStyle.clear();zoomView.cropMode=false;zoomView.pendingText=null;}
    if(viewerPageLabel!=null)viewerPageLabel.setText("পৃষ্ঠা "+(ni+1)+"/"+ps.size());
    refreshViewer();toast("📄 পৃষ্ঠা "+(ni+1)+" / "+ps.size());
  }
  void refreshViewer(){if(zoomView!=null){zoomView.fit();zoomView.invalidate();}}
  void viewerAction(String act,Button b){
    if(act.equals("enhance")){b.setEnabled(false);b.setText("⏳ হচ্ছে…");
      new Thread(()->{Bitmap r=enhanceWriting(viewerBmp);
        runOnUiThread(()->{viewerBmp=r;b.setEnabled(true);b.setText("✨ লেখা স্পষ্ট");refreshViewer();
          toast("লেখা স্পষ্ট হয়েছে — ভালো লাগলে সেভ করো");});}).start();}
    else if(act.equals("rotate")){Matrix m=new Matrix();m.postRotate(90);
      viewerBmp=Bitmap.createBitmap(viewerBmp,0,0,viewerBmp.getWidth(),viewerBmp.getHeight(),m,true);refreshViewer();}
    else if(act.equals("bright")){viewerBmp=adjust(viewerBmp,1.0f,18);refreshViewer();}
    else if(act.equals("contrast")){viewerBmp=adjust(viewerBmp,1.25f,-18);refreshViewer();}
    else if(act.equals("reset")){viewerBmp=viewerOrig;zoomView.cropMode=false;refreshViewer();toast("আগের ছবি ফিরেছে");}
    else if(act.equals("crop")){
      if(!zoomView.cropMode){zoomView.cropMode=true;zoomView.cropDrag=false;b.setText("✂️ কাটা নিশ্চিত করো");
        toast("ছবির ওপর আঙুল টেনে যে অংশ রাখবে সেটা বেছে নাও");}
      else{RectF r=zoomView.cropRectInBitmap();zoomView.cropMode=false;b.setText("✂️ কাটো");
        if(r!=null&&r.width()>40&&r.height()>40){
          viewerBmp=Bitmap.createBitmap(viewerBmp,(int)r.left,(int)r.top,(int)r.width(),(int)r.height());
          refreshViewer();toast("কাটা হয়েছে — সেভ করো");}
        else toast("আরেকটু বড় অংশ বেছে নাও");}
    }
    else if(act.equals("draw")){zoomView.drawMode=!zoomView.drawMode;zoomView.cropMode=false;
      b.setText(zoomView.drawMode?"🖊️ আঁকা শেষ":"🖊️ আঁকো");
      toast(zoomView.drawMode?"আঙুল দিয়ে ছবির ওপর লেখো / আঁকো":"আঁকা শেষ — সেভ করো");}
    else if(act.equals("color")){int[] cols={0xFF111827,0xFFDC2626,0xFF2563EB,0xFF059669,0xFFF59E0B,0xFF7C3AED};
      int idx=0;for(int i=0;i<cols.length;i++)if(cols[i]==zoomView.penColor)idx=i;
      zoomView.penColor=cols[(idx+1)%cols.length];zoomView.drawMode=true;toast("কলমের রং বদলেছে");}
    else if(act.equals("width")){zoomView.penWidth=zoomView.penWidth>=14?3:zoomView.penWidth+4;
      zoomView.drawMode=true;toast("কলম "+(zoomView.penWidth>=10?"মোটা":"চিকন"));}
    else if(act.equals("undo")){if(!zoomView.strokes.isEmpty()){
      zoomView.redoStrokes.add(zoomView.strokes.remove(zoomView.strokes.size()-1));
      zoomView.redoStyle.add(zoomView.strokeStyle.remove(zoomView.strokeStyle.size()-1));zoomView.invalidate();}}
    else if(act.equals("redo")){if(!zoomView.redoStrokes.isEmpty()){
      zoomView.strokes.add(zoomView.redoStrokes.remove(zoomView.redoStrokes.size()-1));
      zoomView.strokeStyle.add(zoomView.redoStyle.remove(zoomView.redoStyle.size()-1));zoomView.invalidate();}}
    else if(act.equals("highlight")){zoomView.penColor=0x66FDE047;zoomView.penWidth=26;zoomView.drawMode=true;zoomView.lineMode=false;
      toast("হাইলাইটার — লেখার ওপর টানো");}
    else if(act.equals("line")){zoomView.lineMode=!zoomView.lineMode;zoomView.drawMode=true;
      b.setText(zoomView.lineMode?"📏 লাইন শেষ":"📏 সোজা লাইন");
      toast(zoomView.lineMode?"আঙুল টানলেই সোজা লাইন হবে":"সোজা লাইন বন্ধ");}
    else if(act.equals("text")){
      EditText e=new EditText(this);e.setHint("যে লেখাটা বসাবে");e.setSingleLine(true);
      new AlertDialog.Builder(this).setTitle("🔤 লেখা বসাও").setView(e)
        .setPositiveButton("বসাও",(d,w)->{String t=e.getText().toString().trim();
          if(!t.isEmpty()){zoomView.pendingText=t;zoomView.drawMode=true;
            toast("যেখানে বসাবে, সেখানে চাপ দাও");}})
        .setNegativeButton("বাতিল",null).show();}
    else if(act.equals("eraser")){zoomView.penColor=Color.WHITE;zoomView.penWidth=18;zoomView.drawMode=true;
      toast("ইরেজার — আঙুল দিয়ে মুছো");}
    else if(act.equals("fit")){float target=(float)zoomView.getWidth()/viewerBmp.getWidth();
      if(Math.abs(zoomView.curScale-target)<0.01f)zoomView.fit();
      else{float f=target/zoomView.curScale;zoomView.curScale=target;
        zoomView.m.postScale(f,f,zoomView.getWidth()/2f,0);zoomView.clamp();zoomView.invalidate();updatePct();}}
    else if(act.equals("zoomin")||act.equals("zoomout")){
      float f=act.equals("zoomin")?1.6f:0.625f;
      float ns=Math.max(zoomView.baseScale*0.8f,Math.min(zoomView.baseScale*14f,zoomView.curScale*f));
      float ff=ns/zoomView.curScale;zoomView.curScale=ns;
      zoomView.m.postScale(ff,ff,zoomView.getWidth()/2f,zoomView.getHeight()/2f);
      zoomView.clamp();zoomView.invalidate();updatePct();}
    else if(act.equals("save"))saveViewerImage();
  }
  Bitmap bakeStrokes(){
    if(zoomView==null||zoomView.strokes.isEmpty())return viewerBmp;
    Bitmap out=viewerBmp.copy(Bitmap.Config.ARGB_8888,true);
    Canvas cv=new Canvas(out);
    for(int i=0;i<zoomView.strokes.size();i++){Paint sp=new Paint(Paint.ANTI_ALIAS_FLAG);
      sp.setColor(zoomView.strokeStyle.get(i)[0]);sp.setStrokeWidth(zoomView.strokeStyle.get(i)[1]/10f);
      sp.setStyle(Paint.Style.STROKE);sp.setStrokeCap(Paint.Cap.ROUND);sp.setStrokeJoin(Paint.Join.ROUND);
      cv.drawPath(zoomView.strokes.get(i),sp);}
    zoomView.strokes.clear();zoomView.strokeStyle.clear();
    return out;
  }
  void showBoard(JSONObject o,boolean addPage){boardAddPage=addPage;
    Bitmap b=Bitmap.createBitmap(1200,1600,Bitmap.Config.ARGB_8888);
    Canvas cv=new Canvas(b);cv.drawColor(Color.WHITE);
    Paint line=new Paint();line.setColor(0xFFE0E7FF);line.setStrokeWidth(2);
    for(int y=120;y<1600;y+=64)cv.drawLine(0,y,1200,y,line);
    Paint margin=new Paint();margin.setColor(0xFFFCA5A5);margin.setStrokeWidth(3);
    cv.drawLine(90,0,90,1600,margin);
    boardNew=(o==null&&!returnToEditor);
    showPhotoViewer(o,b);
    if(zoomView!=null)zoomView.drawMode=true;
    toast("আঙুল দিয়ে বোর্ডে লেখো / আঁকো — শেষে সেভ করো");
  }
  void saveViewerImage(){
    try{viewerBmp=bakeStrokes();
      if(boardNew){
        JSONObject o=new JSONObject();o.put("id",UUID.randomUUID().toString());
        o.put("book","আমার বই");o.put("subject","আঁকার বোর্ড");o.put("topic","হাতে লেখা");
        o.put("title","বোর্ড নোট "+new SimpleDateFormat("d MMM, h:mm a",Locale.ENGLISH).format(new Date()));
        o.put("body","");o.put("ts",System.currentTimeMillis());
        String name=writePage(o,viewerBmp);setPages(o,Arrays.asList(name));
        notes.put(o);save();boardNew=false;viewerNote=o;viewerOrig=viewerBmp;viewerPageFile=name;
        toast("বোর্ড নোট সেভ হয়েছে ✓");return;
      }
      if(boardAddPage&&viewerNote!=null){
        appendPage(viewerNote,viewerBmp);boardAddPage=false;
        viewerPageFile=pages(viewerNote).get(pages(viewerNote).size()-1);
        viewerOrig=viewerBmp;toast("বোর্ড পৃষ্ঠা যোগ হয়েছে ✓ ("+pages(viewerNote).size()+" পৃষ্ঠা)");
      }else if(viewerNote!=null&&viewerPageFile!=null&&!viewerPageFile.isEmpty()){
        FileOutputStream out=new FileOutputStream(new File(getFilesDir(),viewerPageFile));
        viewerBmp.compress(Bitmap.CompressFormat.JPEG,88,out);out.close();
        viewerOrig=viewerBmp;toast("সেভ হয়েছে ✓");
      }else{
        pendingBmp=viewerBmp;boardSavedBmp=viewerBmp;pendingBmps.add(viewerBmp);pendingDirty=true;updatePageInfo();
        if(fPreview!=null)fPreview.setImageBitmap(viewerBmp);
        toast("ছবি ঠিক হয়েছে — নোট সেভ করলেই থেকে যাবে ✓");
      }
    }catch(Exception e){toast("সেভ হয়নি");}
  }
  Bitmap adjust(Bitmap src,float contrast,float bright){
    Bitmap out=Bitmap.createBitmap(src.getWidth(),src.getHeight(),Bitmap.Config.ARGB_8888);
    Canvas cv=new Canvas(out);Paint p=new Paint();
    ColorMatrix cm=new ColorMatrix(new float[]{
      contrast,0,0,0,bright, 0,contrast,0,0,bright, 0,0,contrast,0,bright, 0,0,0,1,0});
    p.setColorFilter(new ColorMatrixColorFilter(cm));cv.drawBitmap(src,0,0,p);return out;
  }
  // scan-like enhance: local adaptive threshold + sharpen, writing becomes dark & clear
  Bitmap enhanceWriting(Bitmap src){
    int w=src.getWidth(),h=src.getHeight();
    int[] px=new int[w*h];src.getPixels(px,0,w,0,0,w,h);
    int[] gray=new int[w*h];
    for(int i=0;i<px.length;i++){int c=px[i];
      gray[i]=(int)(0.299*Color.red(c)+0.587*Color.green(c)+0.114*Color.blue(c));}
    // integral image
    long[] integ=new long[(w+1)*(h+1)];
    for(int y=0;y<h;y++){long rowSum=0;
      for(int x=0;x<w;x++){rowSum+=gray[y*w+x];
        integ[(y+1)*(w+1)+x+1]=integ[y*(w+1)+x+1]+rowSum;}}
    int rad=Math.max(12,Math.min(w,h)/40);
    int[] outPx=new int[w*h];
    for(int y=0;y<h;y++)for(int x=0;x<w;x++){
      int x1=Math.max(0,x-rad),x2=Math.min(w-1,x+rad),y1=Math.max(0,y-rad),y2=Math.min(h-1,y+rad);
      long sum=integ[(y2+1)*(w+1)+x2+1]-integ[y1*(w+1)+x2+1]-integ[(y2+1)*(w+1)+x1]+integ[y1*(w+1)+x1];
      double mean=(double)sum/((x2-x1+1)*(y2-y1+1));
      int g=gray[y*w+x];
      int v;
      if(g<mean-12)v=Math.max(0,(int)((g-(mean-70))*2.2));       // ink -> dark
      else v=255;                                                // paper -> white
      if(v>255)v=255;
      outPx[y*w+x]=Color.rgb(v,v,v);
    }
    // sharpen pass
    int[] sharp=new int[w*h];System.arraycopy(outPx,0,sharp,0,outPx.length);
    for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++){
      int i=y*w+x;int c=Color.red(outPx[i]);
      int blur=(Color.red(outPx[i-1])+Color.red(outPx[i+1])+Color.red(outPx[i-w])+Color.red(outPx[i+w]))/4;
      int v=Math.max(0,Math.min(255,c+(c-blur)));
      sharp[i]=Color.rgb(v,v,v);
    }
    Bitmap out=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
    out.setPixels(sharp,0,w,0,0,w,h);return out;
  }

  // ---------- share link (Firebase RTDB, compressed) ----------
  String topicFor(String code)throws Exception{
    byte[] h=MessageDigest.getInstance("SHA-256").digest(("studynotes:"+code).getBytes("UTF-8"));
    StringBuilder sb=new StringBuilder("sh-");
    for(int i=0;i<8;i++)sb.append(String.format("%02x",h[i]));
    return sb.toString();
  }
  String fbUrl(String code)throws Exception{
    return "https://secret-hangout-default-rtdb.firebaseio.com/"+topicFor(code)+"/0000000000001-b17bd001.json";
  }
  String http(String url,String method,String body)throws Exception{
    HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
    c.setRequestMethod(method);c.setConnectTimeout(15000);c.setReadTimeout(20000);
    if(body!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");
      OutputStream os=c.getOutputStream();os.write(body.getBytes("UTF-8"));os.close();}
    int code=c.getResponseCode();
    InputStream in=code<400?c.getInputStream():c.getErrorStream();
    String r=in==null?"":readAll(in);
    if(code>=400)throw new Exception("HTTP "+code);
    return r;
  }
  void shareLink(JSONObject o,Button btn){
    btn.setEnabled(false);btn.setText("⏳ লিংক বানানো হচ্ছে…");
    new Thread(()->{try{
      JSONObject d=new JSONObject();
      d.put("book",o.optString("book"));d.put("subject",o.optString("subject"));d.put("topic",o.optString("topic"));
      d.put("title",o.optString("title"));d.put("body",o.optString("body"));d.put("tags",o.optString("tags"));d.put("ocrText",o.optString("ocrText"));
      JSONArray pageData=new JSONArray();
      for(String pf:pages(o)){File f=new File(getFilesDir(),pf);
        if(f.exists()){Bitmap b=scale(BitmapFactory.decodeFile(f.getAbsolutePath()),1200);
          ByteArrayOutputStream bos=new ByteArrayOutputStream();b.compress(Bitmap.CompressFormat.JPEG,62,bos);
          pageData.put("data:image/jpeg;base64,"+Base64.encodeToString(bos.toByteArray(),Base64.NO_WRAP));}}
      d.put("pages",pageData);
      if(pageData.length()>0)d.put("img",pageData.getString(0));
      String alphabet="ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
      String code=null;Random rnd=new Random();
      for(int attempt=0;attempt<6&&code==null;attempt++){
        StringBuilder cb=new StringBuilder();for(int i=0;i<6;i++)cb.append(alphabet.charAt(rnd.nextInt(alphabet.length())));
        String cand=cb.toString();
        String existing=http(fbUrl(cand),"GET",null);
        if(existing!=null&&!existing.equals("null"))continue;
        JSONObject rec=new JSONObject();rec.put("m",d.toString());
        http(fbUrl(cand),"PUT",rec.toString());code=cand;
      }
      if(code==null)throw new Exception("code");
      final String link="https://mdfrb575-alt.github.io/birthday-wish/notes/?n="+code;
      final String fc=code;
      runOnUiThread(()->{btn.setEnabled(true);btn.setText("🔗  শেয়ার লিংক বানাও");
        new AlertDialog.Builder(this).setTitle("লিংক তৈরি ✓")
          .setMessage(link+"\n\nকোড: "+fc+"\n\nএই লিংক যাকে পাঠাবে, সে এই নোটটাই দেখতে পাবে। অ্যাপ থাকলে কোড দিয়েও নোট আনা যাবে।")
          .setPositiveButton("পাঠাও",(dd,w)->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");
            i.putExtra(Intent.EXTRA_TEXT,"📓 "+o.optString("title")+"\n"+link);startActivity(Intent.createChooser(i,"নোট পাঠাও"));})
          .setNeutralButton("কপি করো",(dd,w)->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("note",link));toast("লিংক কপি হয়েছে ✓");})
          .setNegativeButton("বন্ধ",null).show();});
    }catch(Exception e){runOnUiThread(()->{btn.setEnabled(true);btn.setText("🔗  শেয়ার লিংক বানাও");
      toast("লিংক বানানো গেল না — internet দেখো");});}
    }).start();
  }
  void askImport(){
    EditText e=new EditText(this);e.setHint("৬ অক্ষরের কোড, যেমন Ab3x9K");pad(e,16,12,16,12);
    new AlertDialog.Builder(this).setTitle("কোড দিয়ে নোট আনুন").setView(e)
      .setPositiveButton("আনুন",(d,w)->{String c=e.getText().toString().trim();
        if(c.contains("n="))c=c.substring(c.indexOf("n=")+2);
        if(c.length()>6)c=c.substring(0,6);
        importCode(c);}).setNegativeButton("বাতিল",null).show();
  }
  void importCode(String code){
    toast("নোট আনা হচ্ছে…");
    new Thread(()->{try{
      String r=http(fbUrl(code),"GET",null);
      JSONObject rec=new JSONObject(r);JSONObject d=new JSONObject(rec.getString("m"));
      JSONObject o=new JSONObject();o.put("id",UUID.randomUUID().toString());
      o.put("book",d.optString("book","আমার বই"));o.put("subject",d.optString("subject","সাধারণ"));
      o.put("topic",d.optString("topic","সাধারণ"));o.put("title",d.optString("title","নোট"));
      o.put("body",d.optString("body"));o.put("tags",d.optString("tags"));o.put("ocrText",d.optString("ocrText"));o.put("ts",System.currentTimeMillis());o.put("img","");
      List<String> ips=new ArrayList<>();
      JSONArray pd=d.optJSONArray("pages");
      if(pd!=null)for(int i=0;i<pd.length();i++){String im=pd.optString(i);
        if(im.startsWith("data:image")){byte[] bytes=Base64.decode(im.substring(im.indexOf(",")+1),Base64.DEFAULT);
          String name="img_"+o.optString("id")+"_"+i+".jpg";
          FileOutputStream out=new FileOutputStream(new File(getFilesDir(),name));out.write(bytes);out.close();ips.add(name);}}
      if(ips.isEmpty()){String img=d.optString("img");
        if(img.startsWith("data:image")){byte[] bytes=Base64.decode(img.substring(img.indexOf(",")+1),Base64.DEFAULT);
          String name="img_"+o.optString("id")+".jpg";
          FileOutputStream out=new FileOutputStream(new File(getFilesDir(),name));out.write(bytes);out.close();ips.add(name);}}
      setPages(o,ips);
      notes.put(o);save();
      runOnUiThread(()->{toast("নোট এসেছে ✓");showDetail(o);});
    }catch(Exception e){runOnUiThread(()->toast("নোট পাওয়া গেল না — কোডটা দেখো"));}
    }).start();
  }


  // ---------- backup / restore ----------
  void exportBackup(){
    try{JSONArray arr=new JSONArray();
      for(int bi=0;bi<notes.length();bi++){JSONObject o=notes.optJSONObject(bi);if(o==null)continue;JSONObject c=new JSONObject(o.toString());
        JSONArray pdata=new JSONArray();
        for(String pf:pages(o)){File f=new File(getFilesDir(),pf);
          if(f.exists())pdata.put(Base64.encodeToString(java.nio.file.Files.readAllBytes(f.toPath()),Base64.NO_WRAP));}
        c.put("pagesData",pdata);
        if(pdata.length()>0)c.put("imgData",pdata.getString(0));
        arr.put(c);}
      JSONObject root=new JSONObject();root.put("app","notekhata");root.put("version",1);root.put("notes",arr);
      String name="notekhata-backup.json";
      FileOutputStream out=new FileOutputStream(new File(getFilesDir(),name));
      out.write(root.toString().getBytes("UTF-8"));out.close();
      Intent i=new Intent(Intent.ACTION_SEND);i.setType("application/json");
      i.putExtra(Intent.EXTRA_STREAM,Uri.parse("content://com.plabon.studynotes.share/"+name));
      i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
      prefs().edit().putLong("lastBackupAt",System.currentTimeMillis()).apply();
      startActivity(Intent.createChooser(i,"Backup কোথায় রাখবে? Drive বেছে নাও"));
    }catch(Exception e){toast("Backup হয়নি");}
  }
  void importBackup(Uri uri){
    new Thread(()->{try{
      String txt=readAll(getContentResolver().openInputStream(uri));
      JSONObject root=new JSONObject(txt);JSONArray arr=root.getJSONArray("notes");
      int added=0;
      for(int i=0;i<arr.length();i++){JSONObject o=arr.getJSONObject(i);
        o.put("id",UUID.randomUUID().toString());
        List<String> rps=new ArrayList<>();
        JSONArray pdata=o.optJSONArray("pagesData");o.remove("pagesData");
        if(pdata!=null)for(int j=0;j<pdata.length();j++){
          String name="img_"+o.optString("id")+"_"+j+".jpg";
          FileOutputStream out=new FileOutputStream(new File(getFilesDir(),name));
          out.write(Base64.decode(pdata.optString(j),Base64.DEFAULT));out.close();rps.add(name);}
        String data=o.optString("imgData");o.remove("imgData");
        if(rps.isEmpty()&&!data.isEmpty()){String name="img_"+o.optString("id")+".jpg";
          FileOutputStream out=new FileOutputStream(new File(getFilesDir(),name));
          out.write(Base64.decode(data,Base64.DEFAULT));out.close();rps.add(name);}
        setPages(o,rps);o.put("remindAt",0);
        notes.put(o);added++;}
      save();final int fa=added;
      runOnUiThread(()->{toast(fa+"টা নোট ফিরে এসেছে ✓");showHome();});
    }catch(Exception e){runOnUiThread(()->toast("Backup ফাইলটা ঠিক নয়"));}}).start();
  }


  // ---------- text import / export (v2.2.0) ----------
  void importTextFile(Uri uri){
    new Thread(()->{try{
      String txt=readAll(getContentResolver().openInputStream(uri));
      if(txt==null||txt.trim().isEmpty())throw new Exception("empty");
      boolean cut=false;
      if(txt.length()>200000){txt=txt.substring(0,200000);cut=true;}
      String title="আনা নোট";
      for(String line:txt.split("\\n")){String t=line.trim().replaceAll("^#+\\s*","");
        if(!t.isEmpty()){title=t.length()>80?t.substring(0,80):t;break;}}
      JSONObject o=new JSONObject();
      o.put("id",UUID.randomUUID().toString());o.put("img","");
      o.put("book","আনা নোট");o.put("subject","ফাইল থেকে");o.put("topic","লেখা ফাইল");
      o.put("title",title);o.put("body",txt.trim());o.put("tags","imported");
      o.put("ts",System.currentTimeMillis());
      notes.put(o);save();logActivity("create");
      final boolean fc=cut;
      runOnUiThread(()->{toast(fc?"নোট আনা হয়েছে ✓ (বড় ফাইল, প্রথম অংশ রাখা হয়েছে)":"নোট আনা হয়েছে ✓");showDetail(o);});
    }catch(Exception e){runOnUiThread(()->toast("লেখা ফাইলটা পড়া গেল না — .txt বা .md ফাইল দাও"));}}).start();
  }
  void exportAllText(){
    try{List<JSONObject> all=list();
      if(all.isEmpty()){toast("পাঠানোর মতো নোট নেই");return;}
      StringBuilder sb=new StringBuilder();
      sb.append("# নোটখাতা — সব নোট\n");
      sb.append(new SimpleDateFormat("d MMMM yyyy",Locale.ENGLISH).format(new Date()))
        .append("  •  ").append(all.size()).append("টা নোট\n");
      for(JSONObject o:all){
        sb.append("\n---\n\n## ").append(o.optString("title")).append("\n");
        sb.append(o.optString("book")).append(" › ").append(o.optString("subject"))
          .append(" › ").append(o.optString("topic")).append("\n");
        if(!tagsOf(o).isEmpty()){sb.append("Tag: ");
          for(String t:tagsOf(o))sb.append("#").append(t).append(" ");sb.append("\n");}
        if(pages(o).size()>0)sb.append("📄 ছবির পৃষ্ঠা: ").append(pages(o).size())
          .append("টা (ছবি এই লেখা ফাইলে থাকে না — ছবিসহ Backup নাও)\n");
        if(!o.optString("body").isEmpty())sb.append("\n").append(o.optString("body")).append("\n");
        if(!o.optString("ocrText").isEmpty())sb.append("\n").append(o.optString("ocrText")).append("\n");
      }
      String name="notekhata-all-notes.txt";
      FileOutputStream out=new FileOutputStream(new File(getFilesDir(),name));
      out.write(sb.toString().getBytes("UTF-8"));out.close();
      Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");
      i.putExtra(Intent.EXTRA_STREAM,Uri.parse("content://com.plabon.studynotes.share/"+name));
      i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
      startActivity(Intent.createChooser(i,"সব নোট কোথায় পাঠাবে?"));
    }catch(Exception e){toast("পাঠানো গেল না");}
  }
  void shareWeeklyReport(){
    try{JSONObject act=new JSONObject(prefs().getString("activity","{}"));
      int open=0,review=0,created=0,mastered=0;
      for(int i=6;i>=0;i--){Calendar c=Calendar.getInstance();c.add(Calendar.DAY_OF_YEAR,-i);
        JSONObject d=act.optJSONObject(dayKey(c.getTimeInMillis()));
        if(d!=null){open+=d.optInt("open");review+=d.optInt("review");
          created+=d.optInt("create");mastered+=d.optInt("mastered");}}
      String txt="📓 নোটখাতা — আমার সাপ্তাহিক পড়ার report\n"
        +"🔥 Streak: "+streakDays()+" দিন\n"
        +"📝 মোট নোট: "+list().size()+"টা\n"
        +"👀 এই সপ্তাহে নোট খুলেছি: "+open+" বার\n"
        +"🔁 Revision শেষ: "+review+"টা\n"
        +"✏️ নতুন নোট: "+created+"টা\n"
        +"✅ শেখা হয়ে গেছে: "+mastered+"টা";
      Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");
      i.putExtra(Intent.EXTRA_TEXT,txt);
      startActivity(Intent.createChooser(i,"Report কোথায় পাঠাবে?"));
    }catch(Exception e){toast("Report পাঠানো গেল না");}
  }

  void showSort(){String[] names={"নতুন আগে","পুরোনো আগে","শিরোনাম A–Z","বিষয় অনুযায়ী"};
    new AlertDialog.Builder(this).setTitle("↕️ নোট সাজাও")
      .setSingleChoiceItems(names,prefs().getInt("sort",0),(d,w)->{prefs().edit().putInt("sort",w).apply();d.dismiss();showHome();})
      .setNegativeButton("বাতিল",null).show();}
  void showTrash(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  🗑️ Trash",22,NAVY,true));
    root.addView(tv("এখান থেকে নোট ফেরানো যায়, বা একেবারে মুছে ফেলা যায়।",13,MUT,false),lp(-1,-2,8));
    List<JSONObject> tr=trashList();
    if(tr.isEmpty())root.addView(tv("Trash খালি।",15,MUT,false),lp(-1,-2,30));
    for(JSONObject o:tr){LinearLayout c=col();c.setBackground(cardBg(Color.WHITE,16));pad(c,14,14,14,14);root.addView(c,lp(-1,-2,12));
      c.addView(tv(o.optString("title"),16,NAVY,true));
      c.addView(tv(o.optString("book")+" › "+o.optString("subject")+" › "+o.optString("topic"),12,MUT,false));
      LinearLayout r=row();c.addView(r,lp(-1,-2,10));
      Button restore=btn("♻️ ফেরাও",Color.WHITE,PURPLE);r.addView(restore,new LinearLayout.LayoutParams(0,-2,1));
      restore.setOnClickListener(v->{try{o.put("trash",false);save();toast("নোট ফিরে এসেছে ✓");showTrash();}catch(Exception e){}});
      View g=new View(this);r.addView(g,new LinearLayout.LayoutParams(dp(10),1));
      Button forever=btn("একেবারে মুছো",Color.WHITE,0xFFDC2626);r.addView(forever,new LinearLayout.LayoutParams(0,-2,1));
      forever.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("একেবারে মুছবে?")
        .setMessage("এটা আর ফেরানো যাবে না।")
        .setPositiveButton("মুছো",(d,w)->{deleteNote(o);showTrash();}).setNegativeButton("না",null).show());}
    setContentView(sv);
  }
  void exportPdf(JSONObject o){
    new Thread(()->{try{
      PdfDocument doc=new PdfDocument();
      int W=595,H=842,margin=48;
      PdfDocument.PageInfo info=new PdfDocument.PageInfo.Builder(W,H,1).create();
      PdfDocument.Page page=doc.startPage(info);Canvas cv=page.getCanvas();cv.drawColor(Color.WHITE);
      Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setColor(NAVY);tp.setTextSize(24);tp.setTypeface(Typeface.DEFAULT_BOLD);
      Paint mp=new Paint(Paint.ANTI_ALIAS_FLAG);mp.setColor(MUT);mp.setTextSize(12);
      Paint bp=new Paint(Paint.ANTI_ALIAS_FLAG);bp.setColor(0xFF334155);bp.setTextSize(14);
      float y=margin+24; int pageNo=1;
      cv.drawText(o.optString("title"),margin,y,tp);y+=24;
      cv.drawText(o.optString("book")+" › "+o.optString("subject")+" › "+o.optString("topic"),margin,y,mp);y+=28;
      String body=o.optString("body");
      if(!body.isEmpty()){
        TextPaint textPaint=new TextPaint(bp);
        StaticLayout layout=StaticLayout.Builder.obtain(body,0,body.length(),textPaint,W-margin*2)
          .setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(0,1.3f).build();
        int drawn=0;
        while(drawn<layout.getHeight()){
          float avail=H-y-margin;
          if(avail<60){doc.finishPage(page);pageNo++;
            page=doc.startPage(new PdfDocument.PageInfo.Builder(W,H,pageNo).create());
            cv=page.getCanvas();cv.drawColor(Color.WHITE);y=margin;avail=H-margin*2;}
          int chunk=(int)Math.min(avail,layout.getHeight()-drawn);
          cv.save();cv.clipRect(margin,y,W-margin,y+chunk);
          cv.translate(margin,y-drawn);layout.draw(cv);cv.restore();
          drawn+=chunk;y+=chunk;
          if(drawn<layout.getHeight()){doc.finishPage(page);pageNo++;
            page=doc.startPage(new PdfDocument.PageInfo.Builder(W,H,pageNo).create());
            cv=page.getCanvas();cv.drawColor(Color.WHITE);y=margin;}
        }
        y+=20;
      }
      for(String pf:pages(o)){
        File f=new File(getFilesDir(),pf);if(!f.exists())continue;
        Bitmap bmp=decodeSampled(f,1600);
        float availW=W-margin*2, availH=H-y-margin;
        if(availH<220){doc.finishPage(page);pageNo++;
          page=doc.startPage(new PdfDocument.PageInfo.Builder(W,H,pageNo).create());
          cv=page.getCanvas();cv.drawColor(Color.WHITE);y=margin;availH=H-margin*2;}
        float sc=Math.min(availW/bmp.getWidth(),availH/bmp.getHeight());
        RectF dst=new RectF(margin,y,margin+bmp.getWidth()*sc,y+bmp.getHeight()*sc);
        cv.drawBitmap(bmp,null,dst,new Paint(Paint.FILTER_BITMAP_FLAG));
        y+=bmp.getHeight()*sc+24;
      }
      doc.finishPage(page);
      String name="notekhata-"+o.optString("id").substring(0,8)+".pdf";
      File outFile=new File(getFilesDir(),name);
      FileOutputStream out=new FileOutputStream(outFile);doc.writeTo(out);out.close();doc.close();
      runOnUiThread(()->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("application/pdf");
        i.putExtra(Intent.EXTRA_STREAM,Uri.parse("content://com.plabon.studynotes.share/"+name));
        i.putExtra(Intent.EXTRA_SUBJECT,o.optString("title"));
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(i,"PDF পাঠাও / Drive-এ রাখো"));});
    }catch(Exception e){runOnUiThread(()->toast("PDF বানানো গেল না"));}}).start();
    toast("PDF বানানো হচ্ছে…");
  }

  // ---------- Drive / info ----------
  void shareToDrive(JSONObject o){
    if(pages(o).size()>1){toast("সব পৃষ্ঠা একসঙ্গে PDF করে পাঠানো হচ্ছে");exportPdf(o);return;}
    try{Intent i=new Intent(Intent.ACTION_SEND);
      if(!o.optString("img").isEmpty()&&new File(getFilesDir(),o.optString("img")).exists()){
        i.setType("image/jpeg");
        Uri uri=Uri.parse("content://com.plabon.studynotes.share/"+o.optString("img"));
        i.putExtra(Intent.EXTRA_STREAM,uri);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
      }else{
        String name="note_"+o.optString("id")+".txt";
        FileOutputStream out=new FileOutputStream(new File(getFilesDir(),name));
        out.write((o.optString("book")+" › "+o.optString("subject")+" › "+o.optString("topic")+"\n\n"+o.optString("title")+"\n\n"+o.optString("body")).getBytes("UTF-8"));out.close();
        i.setType("text/plain");
        Uri uri=Uri.parse("content://com.plabon.studynotes.share/"+name);
        i.putExtra(Intent.EXTRA_STREAM,uri);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
      }
      i.putExtra(Intent.EXTRA_SUBJECT,o.optString("title"));
      startActivity(Intent.createChooser(i,"Google Drive বেছে নাও"));
    }catch(Exception e){toast("শেয়ার করা গেল না");}
  }
  void showDrive(){
    new AlertDialog.Builder(this).setTitle("☁️ Google Drive দিয়ে রাখা")
      .setMessage("সবচেয়ে বুদ্ধিমান উপায়: নোট থাকবে তোমার নিজের Google Drive-এ (15 GB ফ্রি, তোমার নিজের)।\n\n"
        +"• যেকোনো নোট খুলে “Drive-এ রাখো” চাপ দাও\n"
        +"• তালিকা থেকে Google Drive বেছে নাও\n"
        +"• Drive-এ বইয়ের নামে folder বানিয়ে সেখানে রাখো\n\n"
        +"এতে আমাদের storage খরচ শূন্য — যত student-ই ব্যবহার করুক। ফোন হারালেও Drive থেকে নোট ফিরে পাবে।\n\n"
        +"সৎ কথা: অ্যাপের ভেতর থেকে সরাসরি Drive-এ auto-save করতে Google-এর অনুমতি (OAuth) সেটআপ লাগে, সেটা এখনো করা হয়নি। তাই এখন share দিয়ে রাখতে হবে।")
      .setPositiveButton("বুঝেছি",null).show();
  }
  // ---------- v3.0.0 local: PDF import + PIN app lock ----------
  String displayName(Uri uri){try(Cursor c=getContentResolver().query(uri,null,null,null,null)){
    if(c!=null&&c.moveToFirst()){int i=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
      if(i>=0&&c.getString(i)!=null)return c.getString(i);}}catch(Exception e){}
    return "PDF নোট";}
  void importPdf(Uri uri){
    toast("📕 PDF পড়ছি… একটু অপেক্ষা করো");
    new Thread(()->{PdfRenderer renderer=null;ParcelFileDescriptor fd=null;
      try{String name=displayName(uri);
        String title=name.replaceAll("(?i)\\.pdf$","").trim();if(title.isEmpty())title="PDF নোট";
        File tmp=new File(getCacheDir(),"import.pdf");
        try(InputStream in=getContentResolver().openInputStream(uri);
            FileOutputStream out=new FileOutputStream(tmp)){
          byte[]buf=new byte[16384];int n;while((n=in.read(buf))>0)out.write(buf,0,n);}
        fd=ParcelFileDescriptor.open(tmp,ParcelFileDescriptor.MODE_READ_ONLY);
        renderer=new PdfRenderer(fd);
        int total=renderer.getPageCount();int count=Math.min(total,30);
        JSONObject o=new JSONObject();o.put("id",UUID.randomUUID().toString());
        o.put("book","আনা নোট");o.put("subject","PDF");o.put("topic",title);
        o.put("title",title);o.put("tags","pdf,imported");
        o.put("body","📕 PDF ফাইল থেকে আনা নোট।\nমোট পৃষ্ঠা: "+total
          +(total>count?"\n(প্রথম "+count+" পৃষ্ঠা আনা হয়েছে — বড় PDF-এর বাকি পৃষ্ঠা আনতে PDF ভাগ করে আনো)":"")
          +"\n\nপৃষ্ঠায় চাপ দিলে PDF-এর মতো বড় করে zoom করে পড়া যাবে, লেখা স্পষ্ট করা ও আঁকাও যাবে।");
        o.put("ts",System.currentTimeMillis());o.put("createdAt",System.currentTimeMillis());
        List<String> ps=new ArrayList<>();
        for(int i=0;i<count;i++){PdfRenderer.Page page=renderer.openPage(i);
          int w=1240;int h=Math.max(1,(int)((long)w*page.getHeight()/Math.max(1,page.getWidth())));
          Bitmap bmp=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
          Canvas cv=new Canvas(bmp);cv.drawColor(Color.WHITE);
          page.render(bmp,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
          page.close();ps.add(writePage(o,bmp));bmp.recycle();}
        setPages(o,ps);notes.put(o);save();logActivity("create");
        final JSONObject fo=o;final int ft=total,fc=count;
        runOnUiThread(()->{toast("📕 PDF নোট তৈরি ✓ "+fc+"/"+ft+" পৃষ্ঠা");showDetail(fo);});
      }catch(Exception e){
        runOnUiThread(()->toast("PDF আনা গেল না — ফাইলটা password দেওয়া বা নষ্ট হতে পারে"));
      }finally{try{if(renderer!=null)renderer.close();}catch(Exception e){}
        try{if(fd!=null)fd.close();}catch(Exception e){}}
    }).start();}
  String pinHash(String pin){try{MessageDigest md=MessageDigest.getInstance("SHA-256");
    byte[]d=md.digest(("notekhata:"+pin).getBytes("UTF-8"));StringBuilder sb=new StringBuilder();
    for(byte b:d)sb.append(String.format("%02x",b));return sb.toString();}catch(Exception e){return "";}}
  EditText pinField(String hint){EditText e=new EditText(this);e.setHint(hint);
    e.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_PASSWORD);
    e.setGravity(Gravity.CENTER);e.setTextSize(22);e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
    return e;}
  void showLock(){lockOpen=true;
    LinearLayout root=col();root.setBackground(grad(0xFF4C1D95,BLUE,0));pad(root,28,60,28,28);
    root.setGravity(Gravity.CENTER_HORIZONTAL);
    TextView ic=tv("🔐",56,Color.WHITE,false);ic.setGravity(Gravity.CENTER);root.addView(ic);
    TextView t=tv("নোটখাতা lock করা",24,Color.WHITE,true);t.setGravity(Gravity.CENTER);root.addView(t,lp(-1,-2,10));
    TextView sub=tv("তোমার ৪ সংখ্যার PIN দাও",14,0xFFDDD6FE,false);sub.setGravity(Gravity.CENTER);root.addView(sub,lp(-1,-2,6));
    EditText pin=pinField("••••");pin.setBackground(cardBg(Color.WHITE,14));
    root.addView(pin,lp(-1,dp(60),22));
    Button open=btn("খোলো",Color.WHITE,PURPLE);root.addView(open,lp(-1,dp(54),14));
    open.setOnClickListener(v->{
      if(pinHash(pin.getText().toString()).equals(prefs().getString("pinHash",""))){
        lockOpen=false;toast("স্বাগতম ✓");startApp();}
      else{pin.setText("");toast("ভুল PIN — আবার চেষ্টা করো");}});
    TextView note=tv("PIN ভুলে গেলে অ্যাপের data মুছলে (Settings › Apps › নোটখাতা › Clear data) lock উঠে যাবে, কিন্তু ফোনের নোটও যাবে — তাই Backup রাখো।",
      12,0xFFDDD6FE,false);note.setGravity(Gravity.CENTER);root.addView(note,lp(-1,-2,18));
    setContentView(root);}
  void askPin(String title,String msg,java.util.function.Consumer<String> done){
    EditText pin=pinField("৪ সংখ্যার PIN");
    new AlertDialog.Builder(this).setTitle(title).setMessage(msg).setView(pin)
      .setPositiveButton("ঠিক আছে",(d,w)->{String v=pin.getText().toString().trim();
        if(v.length()!=4)toast("PIN ঠিক ৪ সংখ্যার হতে হবে");else done.accept(v);})
      .setNegativeButton("বাতিল",null).show();}
  void showPinSettings(){
    boolean has=!prefs().getString("pinHash","").isEmpty();
    if(!has){askPin("🔐 নতুন PIN বসাও","অ্যাপ খুললেই এই PIN লাগবে। মনে রাখবে এমন ৪ সংখ্যা দাও।",
      p1->askPin("আবার একই PIN দাও","নিশ্চিত হতে একই PIN আবার দাও।",p2->{
        if(p1.equals(p2)){prefs().edit().putString("pinHash",pinHash(p1)).apply();
          toast("🔐 অ্যাপ lock চালু হয়েছে");showHome();}
        else toast("দুই PIN মেলেনি — আবার চেষ্টা করো");}));}
    else new AlertDialog.Builder(this).setTitle("🔐 অ্যাপ lock চালু আছে")
      .setItems(new String[]{"PIN বদলাও","Lock বন্ধ করো"},(d,w)->
        askPin("এখনকার PIN দাও","আগে এখনকার PIN দিয়ে নিশ্চিত করো।",cur->{
          if(!pinHash(cur).equals(prefs().getString("pinHash",""))){toast("ভুল PIN");return;}
          if(w==1){prefs().edit().remove("pinHash").apply();toast("Lock বন্ধ হয়েছে");showHome();}
          else askPin("নতুন PIN বসাও","নতুন ৪ সংখ্যার PIN দাও।",p1->
            askPin("আবার একই PIN দাও","নিশ্চিত হতে একই PIN আবার দাও।",p2->{
              if(p1.equals(p2)){prefs().edit().putString("pinHash",pinHash(p1)).apply();
                toast("PIN বদলানো হয়েছে ✓");showHome();}
              else toast("দুই PIN মেলেনি");}));}))
      .setNegativeButton("বাতিল",null).show();}

  // ---------- v3.1.0 local: formula sheet + unit converter ----------
  static final String[][] FORMULAS={
    {"গণিত","দ্বিঘাত সমীকরণ","x = [-b ± √(b²-4ac)] / 2a","ax²+bx+c=0 (a≠0)"},
    {"গণিত","সরলরেখার ঢাল","m = (y₂-y₁)/(x₂-x₁)","দুই বিন্দুগামী রেখা"},
    {"গণিত","বিন্দু থেকে রেখার দূরত্ব","d = |ax₁+by₁+c| / √(a²+b²)","রেখা ax+by+c=0"},
    {"গণিত","বৃত্তের সমীকরণ","(x-h)²+(y-k)² = r²","কেন্দ্র (h,k), ব্যাসার্ধ r"},
    {"গণিত","ত্রিকোণমিতি মূল সম্পর্ক","sin²θ + cos²θ = 1","tanθ = sinθ/cosθ"},
    {"গণিত","sin(A+B)","sinA cosB + cosA sinB","cos(A+B)=cosA cosB − sinA sinB"},
    {"গণিত","সমান্তর ধারা","Sₙ = n/2 [2a+(n-1)d]","n-তম পদ: a+(n-1)d"},
    {"গণিত","গুণোত্তর ধারা","Sₙ = a(rⁿ-1)/(r-1)","n-তম পদ: arⁿ⁻¹"},
    {"গণিত","বিন্যাস ও সমাবেশ","ⁿPᵣ = n!/(n-r)!  •  ⁿCᵣ = n!/[r!(n-r)!]","ক্রম গুরুত্বপূর্ণ হলে বিন্যাস"},
    {"গণিত","অন্তরজের মূল নিয়ম","d/dx (xⁿ) = n·xⁿ⁻¹","d/dx(sin x)=cos x, d/dx(eˣ)=eˣ"},
    {"গণিত","যোগজের মূল নিয়ম","∫xⁿdx = xⁿ⁺¹/(n+1) + c","∫(1/x)dx = ln|x| + c"},
    {"গণিত","ভেক্টরের ডট গুণ","A·B = |A||B|cosθ","লম্ব হলে A·B = 0"},
    {"পদার্থ","গতির সমীকরণ","v = u+at  •  s = ut+½at²  •  v² = u²+2as","সুষম ত্বরণের জন্য"},
    {"পদার্থ","নিউটনের দ্বিতীয় সূত্র","F = ma","ভরবেগ p = mv"},
    {"পদার্থ","কাজ ও শক্তি","W = Fs cosθ  •  Eₖ = ½mv²  •  Eₚ = mgh","ক্ষমতা P = W/t"},
    {"পদার্থ","মহাকর্ষ বল","F = G m₁m₂ / r²","G = 6.674×10⁻¹¹ N m²/kg²"},
    {"পদার্থ","সরল ছন্দিত গতি","T = 2π√(m/k)  •  T = 2π√(L/g)","স্প্রিং / সরল দোলক"},
    {"পদার্থ","তরঙ্গ","v = fλ","f = কম্পাঙ্ক, λ = তরঙ্গদৈর্ঘ্য"},
    {"পদার্থ","ওহমের সূত্র","V = IR","ক্ষমতা P = VI = I²R"},
    {"পদার্থ","কুলম্বের সূত্র","F = (1/4πε₀) q₁q₂/r²","তড়িৎ ক্ষেত্র E = F/q"},
    {"পদার্থ","লেন্সের সূত্র","1/f = 1/v + 1/u","বিবর্ধন m = v/u"},
    {"পদার্থ","আলোক তড়িৎ ক্রিয়া","E = hf = hc/λ","h = 6.626×10⁻³⁴ J·s"},
    {"রসায়ন","মোলের হিসাব","n = m/M  •  কণার সংখ্যা = n × 6.022×10²³","M = মোলার ভর"},
    {"রসায়ন","আদর্শ গ্যাস সমীকরণ","PV = nRT","R = 0.0821 L·atm/(mol·K)"},
    {"রসায়ন","pH","pH = −log[H⁺]","pH + pOH = 14 (25°C)"},
    {"রসায়ন","ঘনমাত্রা (মোলারিটি)","M = দ্রাবের মোল / দ্রবণের লিটার","লঘুকরণ: M₁V₁ = M₂V₂"},
    {"রসায়ন","শতকরা সংযুক্তি","% = (উপাদানের ভর/মোট ভর) × 100",""},
    {"ICT","সংখ্যা পদ্ধতি","বাইনারি: 2  •  অক্টাল: 8  •  দশমিক: 10  •  হেক্সা: 16","1 byte = 8 bit, 1 KB = 1024 byte"},
    {"ICT","লজিক গেট","AND: A·B  •  OR: A+B  •  NOT: Ā","XOR: A⊕B, NAND = NOT(AND)"},
    {"ICT","ডেটা ট্রান্সমিশন","ব্যান্ডউইথ = প্রতি সেকেন্ডে বিট (bps)","1 Mbps = 10⁶ bps"},
  };
  String formulaCat="সব";String formulaQuery="";
  void showFormulas(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🧮 সূত্রের খাতা",22,NAVY,true));
    root.addView(tv("HSC-র দরকারি সূত্র এক জায়গায়। কার্ডে চাপ দিলে সূত্র কপি হবে, ‘নোটে সেভ’ চাপলে নিজের খাতায় নোট হয়ে যাবে।",13,MUT,false),lp(-1,-2,10));
    EditText search=new EditText(this);search.setHint("🔍  সূত্র খুঁজুন… যেমন: বৃত্ত, pH, গ্যাস");
    search.setText(formulaQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,14));
    LinearLayout chips=row();root.addView(chips,lp(-1,-2,12));
    for(String c:new String[]{"সব","গণিত","পদার্থ","রসায়ন","ICT"}){
      TextView chip=tv(c,13,c.equals(formulaCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(formulaCat)?grad(0xFF0F766E,BLUE,20):cardBg(cardC(),20));
      pad(chip,14,9,14,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{formulaCat=c;showFormulas();});}
    LinearLayout listBox=col();root.addView(listBox,lp(-1,-2,6));
    Runnable render=()->{listBox.removeAllViews();int shown=0;
      String q=formulaQuery.trim().toLowerCase(Locale.ROOT);
      for(String[] f:FORMULAS){
        if(!"সব".equals(formulaCat)&&!formulaCat.equals(f[0]))continue;
        String hay=(f[0]+" "+f[1]+" "+f[2]+" "+f[3]).toLowerCase(Locale.ROOT);
        if(!q.isEmpty()&&!hay.contains(q))continue;shown++;
        LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
        card.addView(tv(f[0]+"  •  "+f[1],13,PURPLE,true));
        card.addView(tv(f[2],18,NAVY,true),lp(-1,-2,6));
        if(!f[3].isEmpty())card.addView(tv(f[3],12,MUT,false),lp(-1,-2,4));
        LinearLayout br=row();card.addView(br,lp(-1,-2,10));
        Button copy=btn("📋 কপি",Color.WHITE,NAVY);copy.setTextSize(13);br.addView(copy,new LinearLayout.LayoutParams(0,-2,1));
        View gg=new View(this);br.addView(gg,new LinearLayout.LayoutParams(dp(10),1));
        Button saveB=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);saveB.setTextSize(13);br.addView(saveB,new LinearLayout.LayoutParams(0,-2,1));
        copy.setOnClickListener(v->{try{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
          cm.setPrimaryClip(android.content.ClipData.newPlainText("formula",f[1]+": "+f[2]));toast("সূত্র কপি হয়েছে ✓");}catch(Exception e){toast("কপি করা গেল না");}});
        card.setOnClickListener(v->copy.performClick());
        saveB.setOnClickListener(v->{try{JSONObject o=new JSONObject();
          o.put("id",UUID.randomUUID().toString());o.put("book","সূত্রের খাতা");o.put("subject",f[0]);
          o.put("topic",f[1]);o.put("title",f[1]+" — সূত্র");o.put("tags","সূত্র,"+f[0]);
          o.put("body",f[2]+(f[3].isEmpty()?"":"\n\n"+f[3]));
          o.put("ts",System.currentTimeMillis());o.put("createdAt",System.currentTimeMillis());
          notes.put(o);save();logActivity("create");toast("নোটে সেভ হয়েছে ✓");showDetail(o);
        }catch(Exception e){toast("সেভ করা গেল না");}});
        listBox.addView(card,lp(-1,-2,10));}
      if(shown==0)listBox.addView(tv("এই নামে সূত্র পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",14,MUT,false),lp(-1,-2,16));};
    render.run();
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){formulaQuery=a.toString();render.run();}
      public void afterTextChanged(Editable a){}});
    // unit converter
    root.addView(tv("🔄 একক রূপান্তর",18,NAVY,true),lp(-1,-2,22));
    root.addView(tv("একটা সংখ্যা লিখলেই নিচে সব রূপান্তর দেখাবে।",12,MUT,false),lp(-1,-2,4));
    EditText num=new EditText(this);num.setHint("সংখ্যা লিখুন… যেমন: 5");
    num.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL|InputType.TYPE_NUMBER_FLAG_SIGNED);
    num.setBackground(cardBg(cardC(),14));num.setTextColor(inkC());num.setHintTextColor(mutC());
    num.setTextSize(17);pad(num,16,12,16,12);root.addView(num,lp(-1,-2,10));
    TextView out=tv("",15,NAVY,false);out.setBackground(cardBg(cardC(),16));pad(out,16,14,16,14);
    root.addView(out,lp(-1,-2,10));
    Runnable conv=()->{String t=num.getText().toString().trim();double x;
      try{x=Double.parseDouble(t);}catch(Exception e){out.setText("সংখ্যা লিখলেই এখানে রূপান্তর দেখাবে।");return;}
      out.setText(String.format(Locale.ENGLISH,
        "%.4g km = %.4g m = %.4g cm\n%.4g m = %.4g ft = %.4g inch\n%.4g kg = %.4g g = %.4g lb\n%.4g L = %.4g mL\n%.4g °C = %.4g °F = %.4g K\n%.4g ঘণ্টা = %.4g মিনিট = %.4g সেকেন্ড\n%.4g eV = %.4g J",
        x,x*1000,x*100000, x,x*3.28084,x*39.3701, x,x*1000,x*2.20462, x,x*1000,
        x,x*9.0/5.0+32,x+273.15, x,x*60,x*3600, x,x*1.602e-19));};
    conv.run();
    num.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){conv.run();}
      public void afterTextChanged(Editable a){}});
    setContentView(sv);
  }

  // ---------- v3.2.0 local: mock exam + scientific calculator ----------
  int mockMinutes=60; String mockSubject="সব বিষয়";
  void showMockCalc(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  📝 মক পরীক্ষা",22,NAVY,true));
    root.addView(tv("নিজের নোট থেকে প্রশ্ন আসবে, নোট না দেখে খাতায় লিখবে। সময় শেষ হলে ঘণ্টা বাজবে — পরীক্ষার হলের মতো অনুশীলন।",13,MUT,false),lp(-1,-2,10));
    root.addView(tv("সময় বেছে নাও",15,NAVY,true),lp(-1,-2,16));
    LinearLayout mrow=row();root.addView(mrow,lp(-1,-2,8));
    for(int m:new int[]{25,60,120,180}){
      TextView chip=tv(m+" মিনিট",13,m==mockMinutes?Color.WHITE:NAVY,true);
      chip.setBackground(m==mockMinutes?grad(0xFFDC2626,AMBER,20):cardBg(cardC(),20));
      pad(chip,14,9,14,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);mrow.addView(chip,cp);
      chip.setOnClickListener(v->{mockMinutes=m;showMockCalc();});}
    root.addView(tv("বিষয় বেছে নাও",15,NAVY,true),lp(-1,-2,16));
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout schips=row();pad(schips,0,8,0,4);hs.addView(schips);root.addView(hs);
    List<String> sall=new ArrayList<>();sall.add("সব বিষয়");sall.addAll(subjects());
    for(String b:sall){TextView c=tv(b,13,b.equals(mockSubject)?Color.WHITE:NAVY,true);
      c.setBackground(b.equals(mockSubject)?grad(0xFF059669,BLUE,20):cardBg(cardC(),20));
      pad(c,16,9,16,9);c.setMinHeight(dp(44));c.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);schips.addView(c,cp);
      c.setOnClickListener(v->{mockSubject=b;showMockCalc();});}
    int pool=0;for(JSONObject o:list())if("সব বিষয়".equals(mockSubject)||mockSubject.equals(o.optString("subject")))pool++;
    root.addView(tv("এই বিষয়ে নোট আছে "+pool+"টা — মক পরীক্ষায় সর্বোচ্চ ৭টা প্রশ্ন আসবে।"
      +(prefs().getInt("mockCount",0)>0?"  আগের মক: "+prefs().getInt("mockCount",0)+"বার, সেরা "+prefs().getInt("mockBest",0)+"টা শেষ।":""),12,MUT,false),lp(-1,-2,10));
    Button start=btn("▶️ মক পরীক্ষা শুরু করো",PURPLE,Color.WHITE);
    root.addView(start,lp(-1,dp(54),14));
    start.setOnClickListener(v->startMock());
    // calculator
    root.addView(tv("🧮 বৈজ্ঞানিক ক্যালকুলেটর",18,NAVY,true),lp(-1,-2,28));
    root.addView(tv("sin/cos/tan ডিগ্রিতে (°) হিসাব হয়। যেমন: sin(30), sqrt(2)^2, log(100), 2*pi",12,MUT,false),lp(-1,-2,4));
    EditText expr=new EditText(this);expr.setHint("হিসাব লিখুন… যেমন: (5+3)*2^2");
    expr.setBackground(cardBg(cardC(),14));expr.setTextColor(inkC());expr.setHintTextColor(mutC());
    expr.setTextSize(18);pad(expr,16,12,16,12);root.addView(expr,lp(-1,-2,10));
    TextView ans=tv("উত্তর এখানে দেখাবে",17,NAVY,true);ans.setBackground(cardBg(cardC(),16));pad(ans,16,14,16,14);
    root.addView(ans,lp(-1,-2,10));
    String[][] keys={{"7","8","9","÷","C"},{"4","5","6","×","⌫"},{"1","2","3","−","("},
      {"0",".","pi","e",")"},{"sin(","cos(","tan(","sqrt(","^"},{"log(","ln(","+","=","📋"}};
    for(String[] kr:keys){LinearLayout krow=row();root.addView(krow,lp(-1,-2,6));
      for(String k:kr){Button kb=btn(k,"=".equals(k)?PURPLE:Color.WHITE,"=".equals(k)?Color.WHITE:NAVY);
        kb.setTextSize(15);krow.addView(kb,new LinearLayout.LayoutParams(0,dp(48),1));
        View gg=new View(this);krow.addView(gg,new LinearLayout.LayoutParams(dp(6),1));
        kb.setOnClickListener(v->{String t=expr.getText().toString();
          if("C".equals(k)){expr.setText("");ans.setText("উত্তর এখানে দেখাবে");}
          else if("⌫".equals(k)){if(!t.isEmpty())expr.setText(t.substring(0,t.length()-1));}
          else if("=".equals(k)){try{double r=evalExpr(t);
              String rs=(r==Math.rint(r)&&Math.abs(r)<1e15)?String.valueOf((long)r)
                :String.format(Locale.ENGLISH,"%.8g",r);
              ans.setText("= "+rs);expr.setTag(rs);
            }catch(Exception e){ans.setText("হিসাবটা ঠিকমতো লেখা হয়নি — বন্ধনী/চিহ্ন দেখে আবার চেষ্টা করো");}}
          else if("📋".equals(k)){Object tg=expr.getTag();
            if(tg!=null){try{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
              cm.setPrimaryClip(android.content.ClipData.newPlainText("calc",tg.toString()));toast("উত্তর কপি হয়েছে ✓");}catch(Exception e){}}
            else toast("আগে = চেপে উত্তর বের করো");}
          else expr.setText(t+k);
          expr.setSelection(expr.getText().length());});}}
    setContentView(sv);
  }
  void startMock(){
    List<JSONObject> pool=new ArrayList<>();
    for(JSONObject o:list())if("সব বিষয়".equals(mockSubject)||mockSubject.equals(o.optString("subject")))pool.add(o);
    if(pool.isEmpty()){toast("এই বিষয়ে নোট নেই — আগে নোট বানাও");return;}
    Collections.shuffle(pool);
    List<JSONObject> qs=pool.subList(0,Math.min(7,pool.size()));
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    root.addView(tv("📝 মক পরীক্ষা চলছে",22,NAVY,true));
    root.addView(tv(mockSubject+"  •  "+mockMinutes+" মিনিট  •  "+qs.size()+"টা প্রশ্ন — নোট না দেখে খাতায় লিখো",13,MUT,false),lp(-1,-2,6));
    TextView timer=tv("",34,0xFFDC2626,true);timer.setGravity(Gravity.CENTER);
    timer.setBackground(cardBg(cardC(),16));pad(timer,16,14,16,14);root.addView(timer,lp(-1,-2,14));
    List<CheckBox> checks=new ArrayList<>();
    int i=1;
    for(JSONObject o:qs){
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      card.addView(tv("প্রশ্ন "+(i++)+"  •  "+o.optString("subject")+" › "+o.optString("topic"),12,PURPLE,true));
      card.addView(tv("‘"+o.optString("title")+"’ — যা যা মনে আছে সব লিখো",16,NAVY,true),lp(-1,-2,6));
      CheckBox cb=new CheckBox(this);cb.setText("লেখা শেষ ✓");cb.setTextColor(inkC());cb.setTextSize(14);
      cb.setMinHeight(dp(44));card.addView(cb,lp(-1,-2,6));checks.add(cb);
      root.addView(card,lp(-1,-2,10));}
    Button finish=btn("🏁 পরীক্ষা শেষ করো",PURPLE,Color.WHITE);
    root.addView(finish,lp(-1,dp(54),16));
    Button quit=btn("মাঝপথে বের হও",Color.WHITE,NAVY);
    root.addView(quit,lp(-1,dp(48),10));quit.setOnClickListener(v->showMockCalc());
    setContentView(sv);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    final long endAt=System.currentTimeMillis()+mockMinutes*60000L;
    final int my=mockToken;final boolean[] done={false};
    Handler h=new Handler(Looper.getMainLooper());
    Runnable tick=new Runnable(){public void run(){
      if(my!=mockToken||done[0])return;
      long left=endAt-System.currentTimeMillis();
      if(left<=0){timer.setText("⏰ সময় শেষ!");finish.performClick();return;}
      long sec=left/1000;
      timer.setText(String.format(Locale.ENGLISH,"%d:%02d:%02d",sec/3600,(sec%3600)/60,sec%60));
      h.postDelayed(this,500);}};
    h.post(tick);
    finish.setOnClickListener(v->{if(done[0])return;done[0]=true;
      getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
      int got=0;for(CheckBox cb:checks)if(cb.isChecked())got++;
      try{android.os.Vibrator vb=(android.os.Vibrator)getSystemService(VIBRATOR_SERVICE);
        if(vb!=null)vb.vibrate(400);}catch(Exception e){}
      prefs().edit().putInt("mockCount",prefs().getInt("mockCount",0)+1)
        .putInt("mockBest",Math.max(prefs().getInt("mockBest",0),got)).apply();
      logActivity("mock");
      new AlertDialog.Builder(this).setTitle("🏁 মক পরীক্ষা শেষ")
        .setMessage(qs.size()+"টা প্রশ্নের মধ্যে "+got+"টা লেখা শেষ করেছ।\n\nএবার নোট খুলে মিলিয়ে দেখো কোনটা বাদ পড়ল — বাদ-পড়া টপিকগুলোতে revision reminder বসিয়ে দাও।")
        .setPositiveButton("নোট মিলিয়ে দেখি", (d,w)->showHome())
        .setNegativeButton("আবার মক দেব", (d,w)->showMockCalc()).show();});
  }
  // tiny expression evaluator: + - * / ^ ( ) sin cos tan log ln sqrt pi e (degrees)
  static final java.util.regex.Pattern[] CALC_VAR_PAT={
    java.util.regex.Pattern.compile("(?<![A-Za-z])Ans(?![A-Za-z])"),
    java.util.regex.Pattern.compile("(?<![A-Za-z])A(?![A-Za-z])"),
    java.util.regex.Pattern.compile("(?<![A-Za-z])B(?![A-Za-z])"),
    java.util.regex.Pattern.compile("(?<![A-Za-z])C(?![A-Za-z])"),
    java.util.regex.Pattern.compile("(?<![A-Za-z])D(?![A-Za-z])"),
    java.util.regex.Pattern.compile("(?<![A-Za-z])E(?![A-Za-z])"),
    java.util.regex.Pattern.compile("(?<![A-Za-z])F(?![A-Za-z])"),
    java.util.regex.Pattern.compile("(?<![A-Za-z])X(?![A-Za-z])"),
    java.util.regex.Pattern.compile("(?<![A-Za-z])Y(?![A-Za-z])"),
    java.util.regex.Pattern.compile("(?<![A-Za-z])M(?![A-Za-z])"),
    java.util.regex.Pattern.compile("(?<![A-Za-z])T(?![A-Za-z])")};
  static final String[] CALC_VAR_REP={"ans","var_a","var_b","var_c","var_d","var_e",
    "var_f","var_x","var_y","var_m","var_t"};
  double evalExpr(String s)throws Exception{
    String t=s.replace("×","*").replace("÷","/").replace("−","-").replace(",",";")
      .replace("π","pi").replace("√","sqrt").trim();
    for(int i=0;i<CALC_VAR_PAT.length;i++)
      t=CALC_VAR_PAT[i].matcher(t).replaceAll(CALC_VAR_REP[i]);
    t=t.toLowerCase(Locale.ROOT)
      .replace("sin⁻¹","asin").replace("cos⁻¹","acos").replace("tan⁻¹","atan")
      .replace("sinh⁻¹","asinh").replace("cosh⁻¹","acosh").replace("tanh⁻¹","atanh");
    if(t.isEmpty())throw new Exception("empty");
    int[] pos={0};double v=parseAdd(t,pos);
    skipWs(t,pos);if(pos[0]<t.length())throw new Exception("trailing");
    if(Double.isNaN(v)||Double.isInfinite(v))throw new Exception("bad");
    return v;}
  void skipWs(String t,int[] p){while(p[0]<t.length()&&t.charAt(p[0])==' ')p[0]++;}
  double parseAdd(String t,int[] p)throws Exception{double v=parseMul(t,p);
    while(true){skipWs(t,p);if(p[0]<t.length()&&(t.charAt(p[0])=='+'||t.charAt(p[0])=='-')){
      char op=t.charAt(p[0]++);double r=parseMul(t,p);v=op=='+'?v+r:v-r;}else return v;}}
  double parseMul(String t,int[] p)throws Exception{double v=parsePow(t,p);
    while(true){skipWs(t,p);
      if(p[0]<t.length()&&(t.charAt(p[0])=='*'||t.charAt(p[0])=='/')){
        char op=t.charAt(p[0]++);double r=parsePow(t,p);v=op=='*'?v*r:v/r;}
      else if(p[0]<t.length()&&(t.charAt(p[0])=='('||Character.isLetter(t.charAt(p[0])))){
        v=v*parsePow(t,p);} // implicit multiplication: 2pi, 2(3+1), 3sin(30)
      else return v;}}
  double parsePow(String t,int[] p)throws Exception{double v=parsePostfix(t,p);
    skipWs(t,p);if(p[0]<t.length()&&t.charAt(p[0])=='^'){p[0]++;return Math.pow(v,parsePow(t,p));}return v;}
  double parsePostfix(String t,int[] p)throws Exception{double v=parseAtom(t,p);
    while(true){skipWs(t,p);if(p[0]>=t.length())return v;
      char c=t.charAt(p[0]);
      if(c=='!'){p[0]++;v=factorial(v);}
      else if(c=='%'){p[0]++;v=v/100.0;}
      else return v;}}
  double factorial(double v)throws Exception{
    if(v<0&&v==Math.rint(v))throw new Exception("fact");
    if(v==Math.rint(v)&&v<=170){double r=1;for(long i=2;i<=v;i++)r*=i;return r;}
    // Lanczos gamma(v+1)
    double[] c={0.99999999999980993,676.5203681218851,-1259.1392167224028,
      771.32342877765313,-176.61502916214059,12.507343278686905,
      -0.13857109526572012,9.9843695780195716e-6,1.5056327351493116e-7};
    double x=v+1;if(x<0.5)return Math.PI/(Math.sin(Math.PI*x)*factorial(-x));
    x-=1;double a=c[0],tt=x+7.5;
    for(int i=1;i<c.length;i++)a+=c[i]/(x+i);
    return Math.sqrt(2*Math.PI)*Math.pow(tt,x+0.5)*Math.exp(-tt)*a;}
  double toRad(double a){return calcAngle==0?Math.toRadians(a):calcAngle==2?a*Math.PI/200:a;}
  double fromRad(double a){return calcAngle==0?Math.toDegrees(a):calcAngle==2?a*200/Math.PI:a;}
  double parseAtom(String t,int[] p)throws Exception{skipWs(t,p);
    if(p[0]>=t.length())throw new Exception("eof");
    char c=t.charAt(p[0]);
    if(c=='-'){p[0]++;return -parseAtom(t,p);}
    if(c=='+'){p[0]++;return parseAtom(t,p);}
    if(c=='('){p[0]++;double v=parseAdd(t,p);skipWs(t,p);
      if(p[0]>=t.length()||t.charAt(p[0])!=')')throw new Exception("paren");p[0]++;return v;}
    if(Character.isDigit(c)||c=='.'){int st=p[0];
      while(p[0]<t.length()&&(Character.isDigit(t.charAt(p[0]))||t.charAt(p[0])=='.'))p[0]++;
      // scientific notation 1.5e3 / 1e-3 (but not Euler's e alone)
      if(p[0]<t.length()&&t.charAt(p[0])=='e'){
        int q=p[0]+1;if(q<t.length()&&(t.charAt(q)=='+'||t.charAt(q)=='-'))q++;
        if(q<t.length()&&Character.isDigit(t.charAt(q))){
          p[0]=q;while(p[0]<t.length()&&Character.isDigit(t.charAt(p[0])))p[0]++;}}
      return Double.parseDouble(t.substring(st,p[0]));}
    if(t.startsWith("var_",p[0])){String vn=t.substring(p[0]+4,p[0]+5);p[0]+=5;
      if(vn.equals("m"))return calcMem;
      Double vv=calcVars.get(vn);return vv==null?0:vv;}
    if(t.startsWith("ans",p[0])){p[0]+=3;return calcAns;}
    String[] two={"logb","npr","ncr","gcd","lcm","mod","root"};
    for(String fn:two)if(t.startsWith(fn,p[0])){
      p[0]+=fn.length();skipWs(t,p);
      if(p[0]>=t.length()||t.charAt(p[0])!='(')throw new Exception("fn(");
      p[0]++;double a=parseAdd(t,p);skipWs(t,p);
      // comma was stripped for thousands; two-arg uses ';' or space? accept ';'
      if(p[0]<t.length()&&t.charAt(p[0])==';')p[0]++;
      double b=parseAdd(t,p);skipWs(t,p);
      if(p[0]>=t.length()||t.charAt(p[0])!=')')throw new Exception("fn)");
      p[0]++;
      switch(fn){
        case "logb":return Math.log(b)/Math.log(a);
        case "npr":return factorial(a)/factorial(a-b);
        case "ncr":return factorial(a)/(factorial(b)*factorial(a-b));
        case "gcd":{long x=Math.abs(Math.round(a)),y=Math.abs(Math.round(b));
          while(y!=0){long r=x%y;x=y;y=r;}return x;}
        case "lcm":{long x=Math.abs(Math.round(a)),y=Math.abs(Math.round(b));
          if(x==0||y==0)return 0;long g=x,yy=y;while(yy!=0){long r=g%yy;g=yy;yy=r;}return x/g*y;}
        case "mod":return a%b;
        default:return Math.pow(b,1.0/a);}}
    String[] fns={"asinh","acosh","atanh","asin","acos","atan","sinh","cosh","tanh",
      "sin","cos","tan","cot","sec","csc","log","ln","sqrt","cbrt","abs","exp","ceil","floor","round"};
    for(String fn:fns)if(t.startsWith(fn,p[0])){
      p[0]+=fn.length();double a=parseAtom(t,p);
      switch(fn){
        case "sin":return Math.sin(toRad(a));
        case "cos":return Math.cos(toRad(a));
        case "tan":return Math.tan(toRad(a));
        case "cot":return 1/Math.tan(toRad(a));
        case "sec":return 1/Math.cos(toRad(a));
        case "csc":return 1/Math.sin(toRad(a));
        case "asin":return fromRad(Math.asin(a));
        case "acos":return fromRad(Math.acos(a));
        case "atan":return fromRad(Math.atan(a));
        case "sinh":return Math.sinh(a);
        case "cosh":return Math.cosh(a);
        case "tanh":return Math.tanh(a);
        case "asinh":return Math.log(a+Math.sqrt(a*a+1));
        case "acosh":return Math.log(a+Math.sqrt(a*a-1));
        case "atanh":return 0.5*Math.log((1+a)/(1-a));
        case "log":return Math.log10(a);
        case "ln":return Math.log(a);
        case "sqrt":return Math.sqrt(a);
        case "cbrt":return Math.cbrt(a);
        case "abs":return Math.abs(a);
        case "exp":return Math.exp(a);
        case "ceil":return Math.ceil(a);
        case "floor":return Math.floor(a);
        default:return Math.rint(a);}}
    if(t.startsWith("pi",p[0])){p[0]+=2;return Math.PI;}
    if(t.startsWith("tau",p[0])){p[0]+=3;return 2*Math.PI;}
    if(c=='e'){p[0]++;return Math.E;}
    throw new Exception("bad char");}


  // ---------- educational tools ----------
  ScrollView eduSv;
  LinearLayout eduRoot(String title,String sub){
    eduSv=new ScrollView(this);eduSv.setBackgroundColor(bgC());eduSv.setVerticalScrollBarEnabled(false);
    LinearLayout root=col();pad(root,20,24,20,40);eduSv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",24,NAVY,true);back.setGravity(Gravity.CENTER);
    back.setBackground(cardBg(cardC(),22));back.setContentDescription("ফিরে যাও");
    hr.addView(back,new LinearLayout.LayoutParams(dp(44),dp(44)));
    back.setOnClickListener(v->{tab=3;showHome();});
    TextView t=tv(title,23,NAVY,true);t.setPadding(dp(14),0,0,0);hr.addView(t);
    if(sub!=null&&!sub.isEmpty())root.addView(tv(sub,13.5f,MUT,false),lp(-1,-2,12));
    return root;}
  void eduDone(){setContentView(eduSv);}
  Paint paint(int color,float w){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(color);p.setStrokeWidth(w);p.setStyle(Paint.Style.STROKE);return p;}
  Paint fillPaint(int color){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(color);p.setStyle(Paint.Style.FILL);return p;}
  Paint textPaint(int color,float sp,boolean bold){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(color);
    p.setTextSize(sp*getResources().getDisplayMetrics().scaledDensity);if(bold)p.setTypeface(Typeface.DEFAULT_BOLD);return p;}

  // ---------- v8.5.0: full scientific calculator (screenshot style) ----------
  String calcExpr="", calcResult=""; int calcCursor=0;
  boolean calcShift=false, calcAlpha=false, calcHyp=false, calcEng=false, calcFrac=false, calcJustEq=false;
  int calcAngle=0, calcTheme=0, calcHistIdx=-1; // angle 0=DEG 1=RAD 2=GRAD
  double calcAns=0, calcPreAns=0, calcMem=0;
  java.util.Map<String,Double> calcVars=new java.util.HashMap<>();
  java.util.List<String> calcHist=new ArrayList<>();
  TextView calcExprView, calcResView, calcStatusView, calcDegView;
  java.util.Map<String,TextView> calcKeyViews=new java.util.HashMap<>();
  java.util.Map<String,Integer> calcKeyBgLast=new java.util.HashMap<>();
  String calcLastEvalExpr=null, calcLastEvalRes=""; long calcLastLog=0;
  int calcBg(){return calcTheme==1?0xFF0B1226:calcTheme==2?0xFF1D0A14:0xFF101114;}
  int calcKeyBg(){return calcTheme==1?0xFF33415E:calcTheme==2?0xFF452A38:0xFF3D4048;}
  int calcNumBg(){return calcTheme==1?0xFF1A2440:calcTheme==2?0xFF2C1622:0xFF22242A;}
  GradientDrawable calcRound(int c,float r){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp((int)r));return g;}
  int calcShade(int c,float f){return Color.rgb(Math.min(255,(int)(Color.red(c)*f)),Math.min(255,(int)(Color.green(c)*f)),Math.min(255,(int)(Color.blue(c)*f)));}
  GradientDrawable calcGrad(int a,int b,float r){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{a,b});g.setCornerRadius(dp((int)r));return g;}
  // realistic key: soft drop shadow + dark bottom edge (key thickness) + glossy gradient face + rim light
  Drawable calcKeyFace(int base,float r){
    GradientDrawable shadow=calcRound(0x66000000,r);
    GradientDrawable edge=calcGrad(calcShade(base,0.55f),calcShade(base,0.32f),r);
    GradientDrawable face=calcGrad(calcShade(base,1.45f),calcShade(base,0.88f),r);
    face.setStroke(Math.max(1,dp(1)),Color.argb(90,255,255,255));
    LayerDrawable ld=new LayerDrawable(new Drawable[]{shadow,edge,face});
    ld.setLayerInset(0,dp(1),dp(4),dp(1),0);
    ld.setLayerInset(1,0,dp(3),0,0);
    ld.setLayerInset(2,0,0,0,dp(3));
    return ld;}
  void calcPressAnim(View v){
    // instant tactile feedback only: no long animation tail delaying the next tap
    v.setOnTouchListener((view,ev)->{
      int a=ev.getActionMasked();
      if(a==MotionEvent.ACTION_DOWN){view.animate().cancel();
        view.setScaleX(0.96f);view.setScaleY(0.94f);view.setTranslationY(dp(1));}
      else if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL){
        view.setScaleX(1f);view.setScaleY(1f);view.setTranslationY(0);}
      return false;});}

  void showCalculator(){
    calcKeyViews.clear();calcKeyBgLast.clear();
    LinearLayout root=col();
    root.setBackground(calcTheme==1?calcGrad(0xFF16213F,0xFF070D1F,0)
      :calcTheme==2?calcGrad(0xFF33101F,0xFF12050C,0):calcGrad(0xFF23252D,0xFF0A0B0E,0));
    pad(root,12,10,12,12);
    // status line like the reference: S A STO RCL FIX-5 MATH DECI
    calcStatusView=tv("",10.5f,0xFFB8C0CC,true);calcStatusView.setTypeface(Typeface.MONOSPACE);
    calcStatusView.setLetterSpacing(0.12f);calcStatusView.setPadding(dp(4),0,dp(4),0);
    root.addView(calcStatusView,lp(-1,-2,0));
    // big pale display
    LinearLayout disp=col();
    GradientDrawable glass=calcGrad(0xFFF4FBFC,0xFFC9DEE4,20);
    glass.setStroke(dp(1),0xFF9FB6BE);
    GradientDrawable glassShadow=calcRound(0x80000000,20);
    LayerDrawable glassLd=new LayerDrawable(new Drawable[]{glassShadow,glass});
    glassLd.setLayerInset(0,dp(2),dp(5),dp(2),0);glassLd.setLayerInset(1,0,0,0,dp(4));
    disp.setBackground(glassLd);disp.setElevation(dp(6));pad(disp,18,10,14,14);
    View sheen=new View(this);
    GradientDrawable sheenG=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
      new int[]{Color.argb(150,255,255,255),Color.argb(0,255,255,255)});
    sheenG.setCornerRadii(new float[]{dp(18),dp(18),dp(18),dp(18),dp(40),dp(40),dp(40),dp(40)});
    sheen.setBackground(sheenG);
    disp.addView(sheen,new LinearLayout.LayoutParams(-1,dp(26)));
    LinearLayout.LayoutParams dlp=new LinearLayout.LayoutParams(-1,0,1.85f);dlp.topMargin=dp(6);root.addView(disp,dlp);
    LinearLayout dtop=row();disp.addView(dtop);
    calcExprView=tv("",26,0xFF111827,false);calcExprView.setTypeface(Typeface.MONOSPACE);
    calcExprView.setGravity(Gravity.TOP|Gravity.START);
    dtop.addView(calcExprView,new LinearLayout.LayoutParams(0,-1,1));
    TextView dots=tv("⋮",20,0xFF6B7280,true);dots.setGravity(Gravity.TOP|Gravity.CENTER);
    dots.setContentDescription("ক্যালকুলেটর মেনু");dtop.addView(dots,new LinearLayout.LayoutParams(dp(30),-1));
    dots.setOnClickListener(v->calcMenu());
    calcResView=tv("",30,0xFF0B3B3F,true);calcResView.setTypeface(Typeface.MONOSPACE);
    calcResView.setGravity(Gravity.END);disp.addView(calcResView,lp(-1,-2,4));
    // toolbar: menu PRO palette sigma gear fraction camera DEG
    LinearLayout bar=row();root.addView(bar,lp(-1,dp(44),8));
    String[][] tools={{"☰","menu"},{"◆ PRO","pro"},{"🎨","theme"},{"Σ","hist"},{"⚙","set"},{"S⇔D","sd"},{"📷","share"}};
    for(String[] t:tools){
      TextView b=tv(t[0],"pro".equals(t[1])?12.5f:15,"pro".equals(t[1])?Color.WHITE:0xFFE5E7EB,true);
      b.setGravity(Gravity.CENTER);b.setBackground(calcKeyFace("pro".equals(t[1])?0xFF7C6CF0:calcKeyBg(),22));
      calcPressAnim(b);
      LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-1,"pro".equals(t[1])?1.35f:1f);
      bp.rightMargin=dp(6);bar.addView(b,bp);
      final String id=t[1];b.setContentDescription(t[0]);
      b.setOnClickListener(v->calcTool(id));}
    TextView deg=tv(calcAngle==0?"DEG":calcAngle==1?"RAD":"GRAD",13,0xFFE5E7EB,true);
    deg.setGravity(Gravity.CENTER);deg.setBackground(calcKeyFace(0xFF0F766E,22));
    calcPressAnim(deg);deg.setContentDescription("কোণের একক");
    bar.addView(deg,new LinearLayout.LayoutParams(0,-1,1.1f));
    calcDegView=deg;deg.setOnClickListener(v->{calcAngle=(calcAngle+1)%3;calcRelabel();calcRefresh();});
    // top block: SHIFT/ALPHA + CALC/integral | D-pad | MODE/2nd + x-1/log
    LinearLayout top=row();top.setGravity(Gravity.TOP);
    root.addView(top,new LinearLayout.LayoutParams(-1,0,2.45f));
    LinearLayout left=col();left.setMinimumWidth(0);top.addView(left,new LinearLayout.LayoutParams(0,-1,1f));
    LinearLayout lr1=row();left.addView(lr1,new LinearLayout.LayoutParams(-1,0,1f));
    lr1.addView(calcKey("shift"),new LinearLayout.LayoutParams(0,-1,1f));
    lr1.addView(calcKey("alpha"),new LinearLayout.LayoutParams(0,-1,1f));
    LinearLayout lr2=row();left.addView(lr2,new LinearLayout.LayoutParams(-1,0,1f));
    lr2.addView(calcKey("calc"),new LinearLayout.LayoutParams(0,-1,1f));
    lr2.addView(calcKey("integral"),new LinearLayout.LayoutParams(0,-1,1f));
    // D-pad: large wide round disc like the reference (fixed share of screen
    // width so neighbouring keys can never squeeze it thin again)
    LinearLayout dpad=col();
    int dpadBase=calcShade(calcKeyBg(),0.85f);
    GradientDrawable dShadow=new GradientDrawable();dShadow.setShape(GradientDrawable.OVAL);
    dShadow.setColor(0x80000000);
    GradientDrawable dEdge=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
      new int[]{calcShade(dpadBase,0.6f),calcShade(dpadBase,0.35f)});
    dEdge.setShape(GradientDrawable.OVAL);
    GradientDrawable dFace=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
      new int[]{calcShade(dpadBase,1.5f),calcShade(dpadBase,0.9f)});
    dFace.setShape(GradientDrawable.OVAL);
    dFace.setStroke(Math.max(1,dp(1)),Color.argb(110,255,255,255));
    LayerDrawable dLd=new LayerDrawable(new Drawable[]{dShadow,dEdge,dFace});
    dLd.setLayerInset(0,dp(2),dp(6),dp(2),0);
    dLd.setLayerInset(1,0,dp(4),0,0);
    dLd.setLayerInset(2,0,0,0,dp(4));
    dpad.setBackground(dLd);
    dpad.setElevation(dp(6));pad(dpad,10,8,10,10);
    int screenW=getResources().getDisplayMetrics().widthPixels;
    int dpadW=Math.max(dp(124),screenW*36/100);
    LinearLayout.LayoutParams dpp=new LinearLayout.LayoutParams(dpadW,-1);
    dpp.leftMargin=dp(5);dpp.rightMargin=dp(5);top.addView(dpad,dpp);
    String[][] dpRows={{"","▲","up"},{"◀","●","▶"},{"","▼","down"}};
    // build manually for actions
    LinearLayout dr1=row();dpad.addView(dr1,new LinearLayout.LayoutParams(-1,0,1f));
    dr1.addView(new View(this),new LinearLayout.LayoutParams(0,-1,1f));
    dr1.addView(calcArrow("▲","up"),new LinearLayout.LayoutParams(0,-1,1f));
    dr1.addView(new View(this),new LinearLayout.LayoutParams(0,-1,1f));
    LinearLayout dr2=row();dpad.addView(dr2,new LinearLayout.LayoutParams(-1,0,1f));
    dr2.addView(calcArrow("◀","left"),new LinearLayout.LayoutParams(0,-1,1f));
    dr2.addView(calcArrow("●","center"),new LinearLayout.LayoutParams(0,-1,1f));
    dr2.addView(calcArrow("▶","right"),new LinearLayout.LayoutParams(0,-1,1f));
    LinearLayout dr3=row();dpad.addView(dr3,new LinearLayout.LayoutParams(-1,0,1f));
    dr3.addView(new View(this),new LinearLayout.LayoutParams(0,-1,1f));
    dr3.addView(calcArrow("▼","down"),new LinearLayout.LayoutParams(0,-1,1f));
    dr3.addView(new View(this),new LinearLayout.LayoutParams(0,-1,1f));
    LinearLayout right=col();right.setMinimumWidth(0);top.addView(right,new LinearLayout.LayoutParams(0,-1,1f));
    LinearLayout rr1=row();right.addView(rr1,new LinearLayout.LayoutParams(-1,0,1f));
    rr1.addView(calcKey("mode"),new LinearLayout.LayoutParams(0,-1,1f));
    rr1.addView(calcKey("second"),new LinearLayout.LayoutParams(0,-1,1f));
    LinearLayout rr2=row();right.addView(rr2,new LinearLayout.LayoutParams(-1,0,1f));
    rr2.addView(calcKey("inv"),new LinearLayout.LayoutParams(0,-1,1f));
    rr2.addView(calcKey("logbase"),new LinearLayout.LayoutParams(0,-1,1f));
    // function rows (6 across)
    String[][] rows={
      {"frac","sqrt","x2","xy","log","ln"},
      {"neg","dms","hyp","sin","cos","tan"},
      {"rcl","eng","lparen","rparen","sd","mplus"}};
    for(String[] r:rows){
      LinearLayout kr=row();root.addView(kr,new LinearLayout.LayoutParams(-1,0,1.08f));
      for(String id:r)kr.addView(calcKey(id),new LinearLayout.LayoutParams(0,-1,1f));}
    // number rows (5 across)
    String[][] nrows={
      {"7","8","9","del","ac"},
      {"4","5","6","mul","div"},
      {"1","2","3","add","sub"},
      {"0","dot","exp","ans","eq"}};
    for(String[] r:nrows){
      LinearLayout kr=row();root.addView(kr,new LinearLayout.LayoutParams(-1,0,1.18f));
      for(String id:r)kr.addView(calcKey(id),new LinearLayout.LayoutParams(0,-1,1f));}
    setContentView(root);
    calcRefresh();
  }
  TextView calcArrow(String s,String id){
    TextView b=tv(s,id.equals("center")?17:20,id.equals("center")?0xFF5EEAD4:0xFFE5E7EB,true);
    b.setGravity(Gravity.CENTER);b.setContentDescription(s);
    b.setShadowLayer(dp(2),0,dp(1),0xAA000000);
    calcPressAnim(b);
    b.setOnClickListener(v->calcPress("dpad-"+id));return b;}
  // label, shift-label, alpha-label, kind: 0 fn 1 num 2 orange 3 shift 4 alpha
  String[] calcKeyInfo(String id){
    switch(id){
      case "shift":return new String[]{"SHIFT","","","3"};
      case "alpha":return new String[]{"ALPHA","","","4"};
      case "calc":return new String[]{"CALC","SOLVE =","","0"};
      case "integral":return new String[]{"∫dx","d/dx",";","0"};
      case "mode":return new String[]{"MODE","x!","","0"};
      case "second":return new String[]{"2nd","><=","","0"};
      case "inv":return new String[]{"x⁻¹","Σ","","0"};
      case "logbase":return new String[]{"Logₓy","Π","","0"};
      case "frac":return new String[]{"x/y","xʸ⁄z","+R","0"};
      case "sqrt":return new String[]{"√x","∛x","mod","0"};
      case "x2":return new String[]{"x²","x³","▭","0"};
      case "xy":return new String[]{"xʸ","ˣ√y","","0"};
      case "log":return new String[]{"Log","10ˣ","","0"};
      case "ln":return new String[]{"Ln","eˣ","t","0"};
      case "neg":return new String[]{"(−)","∠","a","0"};
      case "dms":return new String[]{"° ′ ″","FACT","b","0"};
      case "hyp":return new String[]{"hyp","|x|","c","0"};
      case "sin":return new String[]{calcHyp?"sinh":"Sin","Sin⁻¹","d","0"};
      case "cos":return new String[]{calcHyp?"cosh":"Cos","Cos⁻¹","e","0"};
      case "tan":return new String[]{calcHyp?"tanh":"Tan","Tan⁻¹","f","0"};
      case "rcl":return new String[]{"RCL","STO","CLRv","0"};
      case "eng":return new String[]{"ENG","CONV","SI","0"};
      case "lparen":return new String[]{"(","Limit","∞","0"};
      case "rparen":return new String[]{")","","","0"};
      case "sd":return new String[]{"S⇔D","x/y→","y","0"};
      case "mplus":return new String[]{"M+","M−","m","0"};
      case "7":return new String[]{"7","MATRIX","∷","1"};
      case "8":return new String[]{"8","VECTOR","","1"};
      case "9":return new String[]{"9","FUNC","HELP","1"};
      case "del":return new String[]{"⌫","nPr","GCD","2"};
      case "ac":return new String[]{"AC","nCr","LCM","2"};
      case "4":return new String[]{"4","STAT","","1"};
      case "5":return new String[]{"5","CMPLX","","1"};
      case "6":return new String[]{"6","DISTR","","1"};
      case "mul":return new String[]{"×","Pol","Ceil","1"};
      case "div":return new String[]{"÷","Rec","Floor","1"};
      case "1":return new String[]{"1","COPY","","1"};
      case "2":return new String[]{"2","Ran#","","1"};
      case "3":return new String[]{"3","π","","1"};
      case "add":return new String[]{"+","","PreAns","1"};
      case "sub":return new String[]{"−","","History","1"};
      case "0":return new String[]{"0","COPY","PASTE","1"};
      case "dot":return new String[]{".","Ran#","RanInt","1"};
      case "exp":return new String[]{"Exp","π","e","1"};
      case "ans":return new String[]{"Ans","","","1"};
      case "eq":return new String[]{"=","","History","1"};
    }
    return new String[]{id,"","","0"};
  }
  View calcKey(String id){
    String[] info=calcKeyInfo(id);
    LinearLayout cell=col();cell.setMinimumWidth(0);cell.setPadding(dp(3),dp(1),dp(3),dp(3));
    // small yellow (shift) / purple (alpha) labels above the key, like the reference
    LinearLayout lab=row();lab.setGravity(Gravity.CENTER);
    if(!info[1].isEmpty()){TextView s=tv(info[1],8.5f,0xFFFACC15,true);s.setSingleLine(true);lab.addView(s);}
    if(!info[2].isEmpty()){TextView a=tv(" "+info[2],8.5f,0xFFC4B5FD,true);a.setSingleLine(true);lab.addView(a);}
    cell.addView(lab,new LinearLayout.LayoutParams(-1,dp(13)));
    int kind=Integer.parseInt(info[3]);
    String label=info[0];
    if(calcShift&&!info[1].isEmpty()&&kind!=3)label=info[1];
    if(calcAlpha&&!info[2].isEmpty()&&kind!=4)label=info[2];
    int bg=calcKeyBgFor(id,info);
    int fg=kind==3?0xFF111827:Color.WHITE;
    TextView b=tv(label,kind==1?22:15.5f,fg,kind==1||kind==3||kind==4);
    b.setGravity(Gravity.CENTER);b.setSingleLine(true);b.setMinWidth(0);b.setMinimumWidth(0);
    b.setBackground(calcKeyFace(bg,kind==1?16:14));
    if(kind!=3)b.setShadowLayer(dp(2),0,dp(1),0x99000000);
    b.setContentDescription(label);calcPressAnim(cell);
    cell.addView(b,new LinearLayout.LayoutParams(-1,0,1f));
    calcKeyViews.put(id,b);calcKeyBgLast.put(id,bg);
    cell.setOnClickListener(v->calcPress(id));
    cell.setOnLongClickListener(v->{
      if(id.equals("ac")){calcClearAll();return true;}
      if(id.equals("del")){calcExpr="";calcCursor=0;calcResult="";calcRefresh();return true;}
      if(id.equals("ans")||id.equals("eq")){calcCopyResult();return true;}
      if(id.equals("rcl")){calcMem=0;toast("Memory মুছে গেছে");calcRefresh();return true;}
      return false;});
    return cell;
  }
  int calcKeyBgFor(String id,String[] info){
    int kind=Integer.parseInt(info[3]);
    boolean isOp=id.equals("mul")||id.equals("div")||id.equals("add")||id.equals("sub");
    int bg=kind==3?(calcShift?0xFFFDE047:0xFFF5C518):kind==4?(calcAlpha?0xFFC4B5FD:0xFF7C6CF0)
      :kind==2?0xFFF97316:id.equals("eq")?0xFF0D9488:isOp?0xFF3B4A7A
      :(id.equals("exp")||id.equals("ans"))?0xFF2E3A52:kind==1?calcNumBg():calcKeyBg();
    if((id.equals("hyp")&&calcHyp)||(id.equals("eng")&&calcEng)||(id.equals("sd")&&calcFrac))bg=0xFF0D9488;
    return bg;}
  // v8.6.2: update labels/colours in place. Rebuilding the whole calculator
  // screen (~70 layered keys) on every SHIFT/ALPHA/mode tap was the delay.
  void calcRelabel(){
    for(java.util.Map.Entry<String,TextView> e:calcKeyViews.entrySet()){
      String id=e.getKey();String[] info=calcKeyInfo(id);int kind=Integer.parseInt(info[3]);
      String label=info[0];
      if(calcShift&&!info[1].isEmpty()&&kind!=3)label=info[1];
      if(calcAlpha&&!info[2].isEmpty()&&kind!=4)label=info[2];
      TextView b=e.getValue();
      if(!label.equals(b.getText().toString())){b.setText(label);b.setContentDescription(label);}
      int nbg=calcKeyBgFor(id,info);
      Integer obg=calcKeyBgLast.get(id);
      if(obg==null||obg!=nbg){calcKeyBgLast.put(id,nbg);
        b.setBackground(calcKeyFace(nbg,kind==1?16:14));}}
    if(calcDegView!=null)calcDegView.setText(calcAngle==0?"DEG":calcAngle==1?"RAD":"GRAD");
    calcStatus();}
  void calcStatus(){
    if(calcStatusView==null)return;
    StringBuilder s=new StringBuilder();
    s.append(calcShift?"S ":"  ").append(calcAlpha?"A ":"  ");
    s.append(calcMem!=0?"STO ":"    ").append("RCL  FIX-5  MATH  ");
    s.append(calcAngle==0?"DEG":calcAngle==1?"RAD":"GRAD").append("I");
    if(calcHyp)s.append("  hyp");if(calcEng)s.append("  ENG");if(calcFrac)s.append("  a/b");
    calcStatusView.setText(s.toString());
  }
  void calcRefresh(){
    calcStatus();
    if(calcExprView==null)return;
    String shown=calcExpr.isEmpty()?"":calcExpr.substring(0,Math.min(calcCursor,calcExpr.length()))
      +"│"+calcExpr.substring(Math.min(calcCursor,calcExpr.length()));
    calcExprView.setText(shown.isEmpty()?"│":shown);
    calcExprView.setTextSize(calcExpr.length()>26?17:calcExpr.length()>16?21:26);
    String res=calcResult;
    if(res.isEmpty()&&!calcExpr.isEmpty()&&!calcJustEq){
      String key=calcExpr+"|"+calcAngle+"|"+calcEng+"|"+calcFrac;
      if(key.equals(calcLastEvalExpr))res=calcLastEvalRes;
      else{try{double v=evalExpr(autoClose(calcExpr));res="= "+fmtCalc(v);}catch(Exception e){res="";}
        calcLastEvalExpr=key;calcLastEvalRes=res;}}
    calcResView.setText(res);
    calcResView.setTextSize(res.length()>18?19:res.length()>12?24:30);
  }
  String autoClose(String s){
    int open=0;for(char c:s.toCharArray()){if(c=='(')open++;else if(c==')')open--;}
    StringBuilder b=new StringBuilder(s);for(int i=0;i<open;i++)b.append(')');
    return b.toString();}
  void calcInsert(String tok){
    boolean startsNew=tok.matches("[0-9.].*")||tok.endsWith("(")||tok.equals("π")||tok.equals("e")
      ||tok.matches("[A-FXYMT]")||tok.equals("Ans")||tok.equals("(-")||tok.equals("(");
    if(calcJustEq){if(startsNew){calcExpr="";calcCursor=0;}
      else if(calcExpr.isEmpty()){calcExpr="Ans";calcCursor=3;}
      calcJustEq=false;calcResult="";}
    calcExpr=calcExpr.substring(0,calcCursor)+tok+calcExpr.substring(calcCursor);
    calcCursor+=tok.length();calcHistIdx=-1;calcRefresh();
  }
  void calcDelete(){
    if(calcCursor<=0)return;
    String[] toks={"sinh⁻¹(","cosh⁻¹(","tanh⁻¹(","sin⁻¹(","cos⁻¹(","tan⁻¹(","sinh(","cosh(","tanh(",
      "sin(","cos(","tan(","cot(","log(","ln(","sqrt(","cbrt(","abs(","logb(","nPr(","nCr(","gcd(","lcm(",
      "mod(","root(","ceil(","floor(","Ans","×10^(","(-","π"};
    String before=calcExpr.substring(0,calcCursor);
    int cut=1;
    for(String t:toks)if(before.endsWith(t)){cut=t.length();break;}
    calcExpr=calcExpr.substring(0,calcCursor-cut)+calcExpr.substring(calcCursor);
    calcCursor-=cut;calcJustEq=false;calcResult="";calcRefresh();
  }
  void calcClearAll(){
    calcExpr="";calcCursor=0;calcResult="";calcMem=0;calcVars.clear();calcHist.clear();
    calcShift=false;calcAlpha=false;calcHyp=false;toast("সব মুছে গেছে (CLR ALL)");calcRelabel();calcRefresh();}
  void calcCopyResult(){
    String t=!calcResult.isEmpty()?calcResult.replace("= ",""):fmtCalc(calcAns);
    try{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
      cm.setPrimaryClip(android.content.ClipData.newPlainText("calc",t));toast("উত্তর কপি হয়েছে ✓ "+t);}
    catch(Exception e){}}
  String fmtCalc(double v){
    if(Double.isNaN(v)||Double.isInfinite(v))return "Math ERROR";
    if(calcFrac){String f=toFraction(v);if(f!=null)return f;}
    if(calcEng&&v!=0&&Math.abs(v)>=1000||calcEng&&v!=0&&Math.abs(v)<0.01){
      int e=(int)Math.floor(Math.log10(Math.abs(v)));int ee=e-(e%3+3)%3;
      double m=v/Math.pow(10,ee);
      return trimNum(m)+"×10^"+ee;}
    return trimNum(v);
  }
  String trimNum(double v){
    if(v==Math.rint(v)&&Math.abs(v)<1e15)return String.valueOf((long)v);
    String s=String.format(Locale.ENGLISH,"%.10g",v);
    if(s.contains("e")){String[] p=s.split("e");
      return trimZeros(p[0])+"×10^"+Integer.parseInt(p[1]);}
    return trimZeros(s);
  }
  String trimZeros(String s){
    if(s.contains(".")){s=s.replaceAll("0+$","").replaceAll("\\.$","");}
    return s.equals("-0")?"0":s;}
  String toFraction(double v){
    if(Math.abs(v)>1e9)return null;
    long sign=v<0?-1:1;double a=Math.abs(v);
    long whole=(long)a;double frac=a-whole;
    if(frac<1e-10)return String.valueOf(sign*whole);
    long n0=0,d0=1,n1=1,d1=0;double x=frac;
    for(int i=0;i<24;i++){
      long t=(long)Math.floor(x);long n2=t*n1+n0,d2=t*d1+d0;
      if(d2>100000)break;n0=n1;d0=d1;n1=n2;d1=d2;
      double err=Math.abs(frac-(double)n1/d1);
      if(err<1e-10)break;
      double rem=x-t;if(rem<1e-12)break;x=1/rem;}
    if(d1==0||Math.abs(frac-(double)n1/d1)>1e-9)return null;
    long num=whole*d1+n1;
    return (sign<0?"-":"")+num+"/"+d1+(whole>0?"  ("+(sign<0?"-":"")+whole+" "+n1+"/"+d1+")":"");
  }
  void calcEquals(){
    if(calcExpr.trim().isEmpty())return;
    try{
      double v=evalExpr(autoClose(calcExpr));
      calcPreAns=calcAns;calcAns=v;
      calcResult="= "+fmtCalc(v);calcJustEq=true;
      calcHist.add(0,calcExpr+" = "+fmtCalc(v));
      if(calcHist.size()>50)calcHist.remove(calcHist.size()-1);
      long nowMs=System.currentTimeMillis();if(nowMs-calcLastLog>60000){calcLastLog=nowMs;logActivity("calc");}
    }catch(Exception e){calcResult="Math ERROR";calcJustEq=false;}
    calcShift=false;calcAlpha=false;calcRefresh();
  }
  void calcTool(String id){
    switch(id){
      case "menu":calcMenu();break;
      case "pro":calcInfo("◆ নোটখাতা PRO ক্যালকুলেটর",
        "SHIFT চাপলে হলুদ লেখার কাজ, ALPHA চাপলে বেগুনি লেখার কাজ হয়।\n\n"
        +"• CALC: X-এর মান দিয়ে হিসাব  • SHIFT+CALC: SOLVE (সমীকরণের মূল)\n"
        +"• ∫dx: নির্দিষ্ট যোগজ  • SHIFT+∫dx: d/dx অন্তরজ\n"
        +"• MODE: DEG/RAD/GRAD  • SHIFT+MODE: x! ফ্যাক্টরিয়াল\n"
        +"• Σ / Π: যোগফল ও গুণফল  • S⇔D: দশমিক ⇄ ভগ্নাংশ\n"
        +"• ◀ ▶: কার্সর সরাও  • ▲ ▼: আগের হিসাব  • ●: History\n"
        +"• AC লম্বা চাপ: সব মোছো  • Ans লম্বা চাপ: উত্তর কপি\n\n"
        +"উদাহরণ: sin(30)  •  sqrt(2)^2  •  log(100)  •  5nCr(2) এর বদলে nCr(5,2)");break;
      case "theme":calcTheme=(calcTheme+1)%3;showCalculator();
        toast(calcTheme==0?"কালো থিম":calcTheme==1?"নীল থিম":"মেরুন থিম");break;
      case "hist":calcHistory();break;
      case "set":new AlertDialog.Builder(this).setTitle("⚙ ক্যালকুলেটর সেটিংস")
        .setItems(new String[]{"কোণ: DEG (ডিগ্রি)","কোণ: RAD (রেডিয়ান)","কোণ: GRAD","ENG notation চালু/বন্ধ",
          "ভগ্নাংশে উত্তর চালু/বন্ধ","Memory মুছো","History মুছো"},(d,w)->{
          if(w<3)calcAngle=w;else if(w==3)calcEng=!calcEng;else if(w==4)calcFrac=!calcFrac;
          else if(w==5)calcMem=0;else calcHist.clear();
          calcRelabel();calcRefresh();}).show();break;
      case "sd":calcFrac=!calcFrac;if(calcJustEq)calcResult="= "+fmtCalc(calcAns);calcRelabel();calcRefresh();break;
      case "share":{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT,calcExpr+(calcResult.isEmpty()?"":" "+calcResult));
        try{startActivity(Intent.createChooser(i,"হিসাব পাঠাও"));}catch(Exception e){}}break;
    }
  }
  void calcMenu(){
    new AlertDialog.Builder(this).setTitle("🧮 ক্যালকুলেটর")
      .setItems(new String[]{"← টুলসে ফিরে যাও","History","উত্তর কপি করো","ধ্রুবক (CONST)","একক রূপান্তর (CONV)","সব মুছো (CLR ALL)"},
        (d,w)->{if(w==0){tab=3;showHome();}else if(w==1)calcHistory();else if(w==2)calcCopyResult();
          else if(w==3)calcConstants();else if(w==4)calcConvert();else calcClearAll();}).show();}
  void calcHistory(){
    if(calcHist.isEmpty()){toast("এখনো কোনো হিসাব নেই — = চেপে হিসাব করো");return;}
    new AlertDialog.Builder(this).setTitle("History — চাপলে আবার বসবে")
      .setItems(calcHist.toArray(new String[0]),(d,w)->{
        String h=calcHist.get(w);int ix=h.lastIndexOf(" = ");
        calcExpr=ix>0?h.substring(0,ix):h;calcCursor=calcExpr.length();
        calcResult="";calcJustEq=false;calcRefresh();}).show();}
  void calcInfo(String title,String msg){
    new AlertDialog.Builder(this).setTitle(title).setMessage(msg)
      .setPositiveButton("ঠিক আছে",null).show();}
  void calcInput(String title,String[] labels,String[] defs,java.util.function.Consumer<String[]> ok){
    LinearLayout box=col();pad(box,20,8,20,0);
    EditText[] ets=new EditText[labels.length];
    for(int i=0;i<labels.length;i++){
      box.addView(tv(labels[i],13,MUT,true),lp(-1,-2,i==0?4:12));
      EditText e=new EditText(this);e.setText(defs[i]);e.setTextColor(inkC());e.setTextSize(16);
      e.setBackground(cardBg(cardC(),12));pad(e,14,10,14,10);box.addView(e,lp(-1,-2,4));ets[i]=e;}
    new AlertDialog.Builder(this).setTitle(title).setView(box)
      .setPositiveButton("হিসাব করো",(d,w)->{String[] v=new String[ets.length];
        for(int i=0;i<ets.length;i++)v[i]=ets[i].getText().toString().trim();ok.accept(v);})
      .setNegativeButton("বাদ",null).show();}
  double calcNum(String s,double def){try{return evalExpr(s);}catch(Exception e){return def;}}
  double calcAt(String f,double x)throws Exception{
    Double old=calcVars.get("x");calcVars.put("x",x);
    try{return evalExpr(autoClose(f));}
    finally{if(old==null)calcVars.remove("x");else calcVars.put("x",old);}}
  void calcShowResult(String label,double v){
    calcPreAns=calcAns;calcAns=v;calcResult="= "+fmtCalc(v);calcJustEq=true;
    calcHist.add(0,label+" = "+fmtCalc(v));calcRefresh();
    calcInfo(label,"= "+fmtCalc(v)+"\n\nAns-এ রাখা হয়েছে — Ans চেপে পরের হিসাবে ব্যবহার করো।");}
  void calcPress(String id){
    boolean sh=calcShift, al=calcAlpha;
    if(id.equals("shift")){calcShift=!calcShift;if(calcShift)calcAlpha=false;calcRelabel();calcRefresh();return;}
    if(id.equals("alpha")){calcAlpha=!calcAlpha;if(calcAlpha)calcShift=false;calcRelabel();calcRefresh();return;}
    if(id.startsWith("dpad-")){
      String d=id.substring(5);
      if(d.equals("left"))calcCursor=Math.max(0,calcCursor-1);
      else if(d.equals("right"))calcCursor=Math.min(calcExpr.length(),calcCursor+1);
      else if(d.equals("up")||d.equals("down")){
        if(calcHist.isEmpty()){toast("History খালি");return;}
        calcHistIdx=d.equals("up")?Math.min(calcHist.size()-1,calcHistIdx+1):Math.max(-1,calcHistIdx-1);
        if(calcHistIdx>=0){String h=calcHist.get(calcHistIdx);int ix=h.lastIndexOf(" = ");
          calcExpr=ix>0?h.substring(0,ix):h;calcCursor=calcExpr.length();calcResult="";calcJustEq=false;}
        else{calcExpr="";calcCursor=0;}}
      else calcHistory();
      calcRefresh();return;}
    calcShift=false;calcAlpha=false;
    // alpha letters / secondary alpha actions
    if(al){
      switch(id){
        case "neg":calcInsert("A");calcRelabel();calcRefresh();return;
        case "dms":calcInsert("B");calcRelabel();calcRefresh();return;
        case "hyp":calcInsert("C");calcRelabel();calcRefresh();return;
        case "sin":calcInsert("D");calcRelabel();calcRefresh();return;
        case "cos":calcInsert("E");calcRelabel();calcRefresh();return;
        case "tan":calcInsert("F");calcRelabel();calcRefresh();return;
        case "ln":calcInsert("T");calcRelabel();calcRefresh();return;
        case "sd":calcInsert("Y");calcRelabel();calcRefresh();return;
        case "mplus":calcInsert("M");calcRelabel();calcRefresh();return;
        case "exp":calcInsert("e");calcRelabel();calcRefresh();return;
        case "rcl":calcVars.clear();toast("সব variable মুছে গেছে (CLRv)");calcRelabel();calcRefresh();return;
        case "eng":calcSi();calcRelabel();calcRefresh();return;
        case "lparen":calcInsert("1×10^(308)");calcRelabel();calcRefresh();return;
        case "sqrt":calcInsert("mod(");calcRelabel();calcRefresh();return;
        case "frac":calcPolar();calcRelabel();calcRefresh();return;
        case "del":calcInsert("gcd(");calcRelabel();calcRefresh();return;
        case "ac":calcInsert("lcm(");calcRelabel();calcRefresh();return;
        case "mul":calcInsert("ceil(");calcRelabel();calcRefresh();return;
        case "div":calcInsert("floor(");calcRelabel();calcRefresh();return;
        case "add":calcInsert(fmtCalc(calcPreAns));calcRelabel();calcRefresh();return;
        case "sub":case "eq":calcHistory();calcRelabel();calcRefresh();return;
        case "0":{try{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
          CharSequence t=cm.getPrimaryClip().getItemAt(0).coerceToText(this);
          if(t!=null)calcInsert(t.toString().trim());}catch(Exception e){toast("Paste করার কিছু নেই");}
          calcRelabel();calcRefresh();return;}
        case "dot":calcInsert(String.valueOf(1+new Random().nextInt(999)));calcRelabel();calcRefresh();return;
        case "9":calcTool("pro");calcRelabel();calcRefresh();return;
      }
    }
    if(sh){
      switch(id){
        case "calc":calcSolve();calcRelabel();calcRefresh();return;
        case "integral":calcDeriv();calcRelabel();calcRefresh();return;
        case "mode":calcInsert("!");calcRelabel();calcRefresh();return;
        case "second":calcCompare();calcRelabel();calcRefresh();return;
        case "inv":calcSumProd(true);calcRelabel();calcRefresh();return;
        case "logbase":calcSumProd(false);calcRelabel();calcRefresh();return;
        case "frac":calcMixed();calcRelabel();calcRefresh();return;
        case "sqrt":calcInsert("cbrt(");calcRelabel();calcRefresh();return;
        case "x2":calcInsert("^3");calcRelabel();calcRefresh();return;
        case "xy":calcInsert("root(");calcRelabel();calcRefresh();return;
        case "log":calcInsert("10^(");calcRelabel();calcRefresh();return;
        case "ln":calcInsert("e^(");calcRelabel();calcRefresh();return;
        case "neg":calcAngleOf();calcRelabel();calcRefresh();return;
        case "dms":calcInsert("!");calcRelabel();calcRefresh();return;
        case "hyp":calcInsert("abs(");calcRelabel();calcRefresh();return;
        case "sin":calcInsert(calcHyp?"sinh⁻¹(":"sin⁻¹(");calcRelabel();calcRefresh();return;
        case "cos":calcInsert(calcHyp?"cosh⁻¹(":"cos⁻¹(");calcRelabel();calcRefresh();return;
        case "tan":calcInsert(calcHyp?"tanh⁻¹(":"tan⁻¹(");calcRelabel();calcRefresh();return;
        case "rcl":calcMem=calcAns;toast("STO: memory-তে রাখা হলো "+fmtCalc(calcMem));calcRelabel();calcRefresh();return;
        case "eng":calcConvert();calcRelabel();calcRefresh();return;
        case "lparen":calcLimit();calcRelabel();calcRefresh();return;
        case "sd":calcFrac=!calcFrac;if(calcJustEq)calcResult="= "+fmtCalc(calcAns);calcRelabel();calcRefresh();return;
        case "mplus":calcMem-=calcAns;toast("M− : memory এখন "+fmtCalc(calcMem));calcRelabel();calcRefresh();return;
        case "7":calcMatrix();calcRelabel();calcRefresh();return;
        case "8":calcVector();calcRelabel();calcRefresh();return;
        case "9":calcFuncTable();calcRelabel();calcRefresh();return;
        case "del":calcInsert("nPr(");calcRelabel();calcRefresh();return;
        case "ac":calcInsert("nCr(");calcRelabel();calcRefresh();return;
        case "4":calcStat();calcRelabel();calcRefresh();return;
        case "5":calcComplex();calcRelabel();calcRefresh();return;
        case "6":calcDistr();calcRelabel();calcRefresh();return;
        case "mul":calcPolar();calcRelabel();calcRefresh();return;
        case "div":calcRec();calcRelabel();calcRefresh();return;
        case "1":case "0":calcCopyResult();calcRelabel();calcRefresh();return;
        case "2":case "dot":calcInsert(trimNum(new Random().nextDouble()));calcRelabel();calcRefresh();return;
        case "3":case "exp":calcInsert("π");calcRelabel();calcRefresh();return;
      }
    }
    switch(id){
      case "mode":calcAngle=(calcAngle+1)%3;calcRelabel();calcRefresh();break;
      case "second":calcShift=true;calcRelabel();calcRefresh();break;
      case "calc":calcCalcX();break;
      case "integral":calcIntegral();break;
      case "inv":calcInsert("^(-1)");break;
      case "logbase":calcInsert("logb(");toast("logb(ভিত্তি, সংখ্যা) — যেমন logb(2,8) = 3");break;
      case "frac":calcInsert("(/)");calcCursor-=2;calcRefresh();break;
      case "sqrt":calcInsert("sqrt(");break;
      case "x2":calcInsert("^2");break;
      case "xy":calcInsert("^(");break;
      case "log":calcInsert("log(");break;
      case "ln":calcInsert("ln(");break;
      case "neg":calcInsert("(-");break;
      case "dms":calcDms();break;
      case "hyp":calcHyp=!calcHyp;calcRelabel();calcRefresh();break;
      case "sin":calcInsert(calcHyp?"sinh(":"sin(");break;
      case "cos":calcInsert(calcHyp?"cosh(":"cos(");break;
      case "tan":calcInsert(calcHyp?"tanh(":"tan(");break;
      case "rcl":calcInsert(trimNum(calcMem));break;
      case "eng":calcEng=!calcEng;if(calcJustEq)calcResult="= "+fmtCalc(calcAns);calcRelabel();calcRefresh();break;
      case "lparen":calcInsert("(");break;
      case "rparen":calcInsert(")");break;
      case "sd":calcFrac=!calcFrac;if(calcJustEq)calcResult="= "+fmtCalc(calcAns);calcRelabel();calcRefresh();break;
      case "mplus":calcMem+=calcAns;calcRefresh();break;
      case "del":calcDelete();break;
      case "ac":calcExpr="";calcCursor=0;calcResult="";calcJustEq=false;calcRefresh();break;
      case "mul":calcInsert("×");break;
      case "div":calcInsert("÷");break;
      case "add":calcInsert("+");break;
      case "sub":calcInsert("−");break;
      case "dot":calcInsert(".");break;
      case "exp":calcInsert("×10^(");break;
      case "ans":calcInsert("Ans");break;
      case "eq":calcEquals();break;
      default:calcInsert(id);break; // digits
    }
    if(sh||al)calcRelabel();calcRefresh();
  }
  void calcCalcX(){
    calcInput("CALC — X-এর মান দিয়ে হিসাব",
      new String[]{"রাশি f(X)","X-এর মান"},
      new String[]{calcExpr.isEmpty()?"X^2+2X+1":calcExpr,"3"},v->{
        try{double x=evalExpr(v[1]);calcVars.put("x",x);
          calcShowResult(v[0]+"  (X="+fmtCalc(x)+")",evalExpr(autoClose(v[0])));}
        catch(Exception e){toast("হিসাব হয়নি — রাশিটা দেখো");}});}
  void calcSolve(){
    calcInput("SOLVE — f(X)=0 এর মূল",
      new String[]{"সমীকরণ f(X)  ( =0 ধরে)","খোঁজার শুরু","খোঁজার শেষ"},
      new String[]{calcExpr.isEmpty()?"X^2-2":calcExpr,"-10","10"},v->{
        try{double a=calcNum(v[1],-10),b=calcNum(v[2],10);
          double fa=calcAt(v[0],a),prevX=a,prevF=fa;Double root=null;
          for(int i=1;i<=400&&root==null;i++){
            double x=a+(b-a)*i/400.0;double fx;
            try{fx=calcAt(v[0],x);}catch(Exception e){prevX=x;prevF=Double.NaN;continue;}
            if(fx==0)root=x;
            else if(!Double.isNaN(prevF)&&Math.signum(fx)!=Math.signum(prevF)){
              double lo=prevX,hi=x,flo=prevF;
              for(int k=0;k<80;k++){double mid=(lo+hi)/2,fm=calcAt(v[0],mid);
                if(Math.signum(fm)==Math.signum(flo)){lo=mid;flo=fm;}else hi=mid;}
              root=(lo+hi)/2;}
            prevX=x;prevF=fx;}
          if(root==null)calcInfo("SOLVE","এই সীমায় মূল পাওয়া যায়নি — সীমা বদলে আবার চেষ্টা করো।");
          else{calcVars.put("x",root);calcShowResult("SOLVE "+v[0]+"=0 → X",root);}}
        catch(Exception e){toast("সমীকরণটা ঠিকমতো লেখা হয়নি");}});}
  void calcIntegral(){
    calcInput("∫dx — নির্দিষ্ট যোগজ",
      new String[]{"f(X)","নিচের সীমা a","উপরের সীমা b"},
      new String[]{calcExpr.isEmpty()?"X^2":calcExpr,"0","1"},v->{
        try{double a=evalExpr(v[1]),b=evalExpr(v[2]);int n=400;double h=(b-a)/n,sum=0;
          for(int i=0;i<=n;i++){double x=a+i*h;double w=(i==0||i==n)?1:(i%2==1?4:2);
            sum+=w*calcAt(v[0],x);}
          calcShowResult("∫ "+v[0]+" dx ("+v[1]+"→"+v[2]+")",sum*h/3);}
        catch(Exception e){toast("যোগজ হয়নি — f(X) আর সীমা দেখো");}});}
  void calcDeriv(){
    calcInput("d/dx — অন্তরজ",
      new String[]{"f(X)","কোন X-এ"},
      new String[]{calcExpr.isEmpty()?"X^3":""+calcExpr,"2"},v->{
        try{double x=evalExpr(v[1]),h=1e-6;
          calcShowResult("d/dx ("+v[0]+") X="+fmtCalc(x),
            (calcAt(v[0],x+h)-calcAt(v[0],x-h))/(2*h));}
        catch(Exception e){toast("অন্তরজ হয়নি");}});}
  void calcSumProd(boolean sum){
    calcInput(sum?"Σ — যোগফল":"Π — গুণফল",
      new String[]{"f(X)","X শুরু","X শেষ"},
      new String[]{"X^2","1","10"},v->{
        try{long a=Math.round(evalExpr(v[1])),b=Math.round(evalExpr(v[2]));
          if(b-a>100000){toast("সীমা অনেক বড়");return;}
          double r=sum?0:1;
          for(long x=a;x<=b;x++){double fx=calcAt(v[0],x);r=sum?r+fx:r*fx;}
          calcShowResult((sum?"Σ ":"Π ")+v[0]+" (X="+a+".."+b+")",r);}
        catch(Exception e){toast("হিসাব হয়নি");}});}
  void calcCompare(){
    calcInput("><= — তুলনা",
      new String[]{"বাম পাশ","ডান পাশ"},new String[]{"2^10","1000"},v->{
        try{double a=evalExpr(v[0]),b=evalExpr(v[1]);
          calcInfo("তুলনা",v[0]+" = "+fmtCalc(a)+"\n"+v[1]+" = "+fmtCalc(b)+"\n\n"
            +(a>b?"বাম পাশ বড় (>)":a<b?"ডান পাশ বড় (<)":"দুই পাশ সমান (=)"));}
        catch(Exception e){toast("হিসাব হয়নি");}});}
  void calcMixed(){
    calcInput("মিশ্র ভগ্নাংশ ⇄ অপ্রকৃত ভগ্নাংশ",
      new String[]{"পূর্ণ অংশ","লব","হর"},new String[]{"1","1","2"},v->{
        try{double w=evalExpr(v[0]),n=evalExpr(v[1]),d=evalExpr(v[2]);
          calcShowResult(w+" "+n+"/"+d,w+n/d);}
        catch(Exception e){toast("হিসাব হয়নি");}});}
  void calcAngleOf(){
    calcInput("∠ — ভেক্টরের কোণ",
      new String[]{"x উপাংশ","y উপাংশ"},new String[]{"1","1"},v->{
        try{double x=evalExpr(v[0]),y=evalExpr(v[1]);
          double ang=Math.toDegrees(Math.atan2(y,x));
          calcInfo("∠ কোণ","মান r = "+fmtCalc(Math.hypot(x,y))
            +"\nকোণ θ = "+fmtCalc(ang)+"°  ("+fmtCalc(Math.toRadians(ang))+" rad)");}
        catch(Exception e){toast("হিসাব হয়নি");}});}
  void calcDms(){
    calcInput("° ′ ″ — ডিগ্রি-মিনিট-সেকেন্ড",
      new String[]{"দশমিক ডিগ্রি"},new String[]{calcJustEq?trimNum(calcAns):"30.5"},v->{
        try{double a=evalExpr(v[0]);double sgn=a<0?-1:1;a=Math.abs(a);
          long d=(long)a;double rem=(a-d)*60;long m=(long)rem;double s=(rem-m)*60;
          calcInfo("° ′ ″",(sgn<0?"-":"")+d+"° "+m+"′ "+trimNum(s)+"″"
            +"\nরেডিয়ানে: "+fmtCalc(Math.toRadians(sgn*a))+" rad");}
        catch(Exception e){toast("হিসাব হয়নি");}});}
  void calcLimit(){
    calcInput("Limit — সীমা",
      new String[]{"f(X)","X → কোন মানে"},new String[]{"sin(X)/X","0"},v->{
        try{double a=evalExpr(v[1]);
          double l=calcAt(v[0],a-1e-7),r=calcAt(v[0],a+1e-7);
          calcInfo("Limit","বাম দিক থেকে ≈ "+fmtCalc(l)+"\nডান দিক থেকে ≈ "+fmtCalc(r)
            +"\n\n"+(Math.abs(l-r)<1e-4?"সীমা ≈ "+fmtCalc((l+r)/2):"দুই দিক মিলছে না — সীমা নাও থাকতে পারে"));}
        catch(Exception e){toast("সীমা বের হয়নি");}});}
  void calcConstants(){
    String[][] cs={{"π (পাই)","3.141592653589793"},{"e (অয়লার)","2.718281828459045"},
      {"c — আলোর বেগ (m/s)","299792458"},{"g — অভিকর্ষ (m/s²)","9.80665"},
      {"h — প্ল্যাঙ্ক ধ্রুবক (J·s)","6.62607015e-34"},{"k — বোল্টজম্যান (J/K)","1.380649e-23"},
      {"R — গ্যাস ধ্রুবক (J/mol·K)","8.314462618"},{"Nᴀ — অ্যাভোগাড্রো","6.02214076e23"},
      {"√2","1.4142135623730951"},{"φ — সোনালি অনুপাত","1.618033988749895"}};
    String[] names=new String[cs.length];for(int i=0;i<cs.length;i++)names[i]=cs[i][0]+"  =  "+cs[i][1];
    new AlertDialog.Builder(this).setTitle("CONST — ধ্রুবক বসাও").setItems(names,(d,w)->{
      calcInsert("("+cs[w][1]+")");}).show();}
  void calcSi(){
    String[][] si={{"kilo (k) ×10³","×10^(3)"},{"mega (M) ×10⁶","×10^(6)"},{"giga (G) ×10⁹","×10^(9)"},
      {"milli (m) ×10⁻³","×10^(-3)"},{"micro (µ) ×10⁻⁶","×10^(-6)"},{"nano (n) ×10⁻⁹","×10^(-9)"},
      {"centi (c) ×10⁻²","×10^(-2)"},{"centi-এর উল্টো ÷100","÷100"}};
    String[] names=new String[si.length];for(int i=0;i<si.length;i++)names[i]=si[i][0];
    new AlertDialog.Builder(this).setTitle("SI উপসর্গ বসাও").setItems(names,(d,w)->calcInsert(si[w][1])).show();}
  void calcConvert(){
    calcInput("CONV — একক রূপান্তর",
      new String[]{"মান","কোন একক থেকে (km/m/cm/mm/inch/ft, kg/g, L/ml, C/F, deg/rad)"},
      new String[]{"1","km"},v->{
        try{double x=evalExpr(v[0]);String u=v[1].toLowerCase(Locale.ROOT).trim();
          String out;
          switch(u){
            case "km":out=fmtCalc(x*1000)+" m";break;
            case "m":out=fmtCalc(x/1000)+" km = "+fmtCalc(x*100)+" cm";break;
            case "cm":out=fmtCalc(x/100)+" m = "+fmtCalc(x/2.54)+" inch";break;
            case "mm":out=fmtCalc(x/10)+" cm";break;
            case "inch":out=fmtCalc(x*2.54)+" cm";break;
            case "ft":out=fmtCalc(x*0.3048)+" m";break;
            case "kg":out=fmtCalc(x*1000)+" g";break;
            case "g":out=fmtCalc(x/1000)+" kg";break;
            case "l":out=fmtCalc(x*1000)+" ml";break;
            case "ml":out=fmtCalc(x/1000)+" L";break;
            case "c":out=fmtCalc(x*9/5+32)+" °F = "+fmtCalc(x+273.15)+" K";break;
            case "f":out=fmtCalc((x-32)*5/9)+" °C";break;
            case "deg":out=fmtCalc(Math.toRadians(x))+" rad";break;
            case "rad":out=fmtCalc(Math.toDegrees(x))+"°";break;
            default:out="এই একক চিনি না — km/m/cm/mm/inch/ft, kg/g, L/ml, C/F, deg/rad দাও";}
          calcInfo("CONV",v[0]+" "+u+" = "+out);}
        catch(Exception e){toast("রূপান্তর হয়নি");}});}
  void calcMatrix(){
    calcInput("MATRIX — 2×2 ম্যাট্রিক্স [[a,b],[c,d]]",
      new String[]{"a","b","c","d"},new String[]{"1","2","3","4"},v->{
        try{double a=evalExpr(v[0]),b=evalExpr(v[1]),c=evalExpr(v[2]),d=evalExpr(v[3]);
          double det=a*d-b*c;
          String inv=det==0?"বিপরীত ম্যাট্রিক্স নেই (det = 0)"
            :"বিপরীত = [["+fmtCalc(d/det)+", "+fmtCalc(-b/det)+"], ["+fmtCalc(-c/det)+", "+fmtCalc(a/det)+"]]";
          calcInfo("MATRIX","det = "+fmtCalc(det)+"\nট্রেস = "+fmtCalc(a+d)+"\n"+inv);}
        catch(Exception e){toast("হিসাব হয়নি");}});}
  void calcVector(){
    calcInput("VECTOR — দুই ভেক্টর",
      new String[]{"A = (x, y) — x","A-এর y","B-এর x","B-এর y"},
      new String[]{"3","4","1","2"},v->{
        try{double ax=evalExpr(v[0]),ay=evalExpr(v[1]),bx=evalExpr(v[2]),by=evalExpr(v[3]);
          double dot=ax*bx+ay*by,ma=Math.hypot(ax,ay),mb=Math.hypot(bx,by);
          double ang=Math.toDegrees(Math.acos(Math.max(-1,Math.min(1,dot/(ma*mb)))));
          calcInfo("VECTOR","|A| = "+fmtCalc(ma)+"   |B| = "+fmtCalc(mb)
            +"\nডট গুণ A·B = "+fmtCalc(dot)+"\nক্রস (z) = "+fmtCalc(ax*by-ay*bx)
            +"\nমাঝের কোণ = "+fmtCalc(ang)+"°");}
        catch(Exception e){toast("হিসাব হয়নি");}});}
  void calcFuncTable(){
    calcInput("FUNC — f(X)-এর মানের তালিকা",
      new String[]{"f(X)","X শুরু","X শেষ","ধাপ"},
      new String[]{"X^2","0","5","1"},v->{
        try{double a=evalExpr(v[1]),b=evalExpr(v[2]),st=evalExpr(v[3]);
          if(st<=0||(b-a)/st>50){toast("ধাপ/সীমা ঠিক করো (সর্বোচ্চ ৫০ সারি)");return;}
          StringBuilder sb=new StringBuilder();
          for(double x=a;x<=b+1e-9;x+=st)
            sb.append("X=").append(fmtCalc(x)).append("  →  ").append(fmtCalc(calcAt(v[0],x))).append("\n");
          calcInfo("FUNC: "+v[0],sb.toString().trim());}
        catch(Exception e){toast("হিসাব হয়নি");}});}
  void calcStat(){
    calcInput("STAT — পরিসংখ্যান",
      new String[]{"সংখ্যাগুলো (কমা দিয়ে)"},new String[]{"5, 8, 8, 10, 12"},v->{
        try{String[] ps=v[0].split(",");double[] xs=new double[ps.length];double sum=0;
          for(int i=0;i<ps.length;i++){xs[i]=evalExpr(ps[i].trim());sum+=xs[i];}
          double mean=sum/xs.length,var=0;for(double x:xs)var+=(x-mean)*(x-mean);
          double[] sorted=xs.clone();java.util.Arrays.sort(sorted);
          double med=xs.length%2==1?sorted[xs.length/2]
            :(sorted[xs.length/2-1]+sorted[xs.length/2])/2;
          calcInfo("STAT","n = "+xs.length+"\nগড় = "+fmtCalc(mean)+"\nমধ্যক = "+fmtCalc(med)
            +"\nপরিসর = "+fmtCalc(sorted[0])+" … "+fmtCalc(sorted[xs.length-1])
            +"\nভেদাঙ্ক = "+fmtCalc(var/xs.length)+"\nমানক বিচ্যুতি = "+fmtCalc(Math.sqrt(var/xs.length)));}
        catch(Exception e){toast("সংখ্যাগুলো ঠিকমতো লেখো");}});}
  void calcComplex(){
    calcInput("CMPLX — জটিল সংখ্যা (a+bi) ও (c+di)",
      new String[]{"a","b","c","d"},new String[]{"3","4","1","-2"},v->{
        try{double a=evalExpr(v[0]),b=evalExpr(v[1]),c=evalExpr(v[2]),d=evalExpr(v[3]);
          double den=c*c+d*d;
          calcInfo("CMPLX","যোগ = "+fmtCalc(a+c)+" + "+fmtCalc(b+d)+"i"
            +"\nগুণ = "+fmtCalc(a*c-b*d)+" + "+fmtCalc(a*d+b*c)+"i"
            +(den==0?"":"\nভাগ = "+fmtCalc((a*c+b*d)/den)+" + "+fmtCalc((b*c-a*d)/den)+"i")
            +"\n|a+bi| = "+fmtCalc(Math.hypot(a,b))
            +"   কোণ = "+fmtCalc(Math.toDegrees(Math.atan2(b,a)))+"°");}
        catch(Exception e){toast("হিসাব হয়নি");}});}
  void calcDistr(){
    calcInput("DISTR — স্বাভাবিক বণ্টন N(μ, σ)",
      new String[]{"গড় μ","মানক বিচ্যুতি σ","X-এর মান"},new String[]{"0","1","1"},v->{
        try{double mu=evalExpr(v[0]),sd=evalExpr(v[1]),x=evalExpr(v[2]);
          double z=(x-mu)/sd;
          double pdf=Math.exp(-z*z/2)/(sd*Math.sqrt(2*Math.PI));
          // Abramowitz-Stegun erf approximation
          double t=1/(1+0.3275911*Math.abs(z)/Math.sqrt(2));
          double erf=1-((((1.061405429*t-1.453152027)*t+1.421413741)*t-0.284496736)*t+0.254829592)*t
            *Math.exp(-z*z/2);
          double cdf=0.5*(1+(z<0?-erf:erf));
          calcInfo("DISTR","z = "+fmtCalc(z)+"\nঘনত্ব f(X) = "+fmtCalc(pdf)
            +"\nP(X ≤ "+fmtCalc(x)+") ≈ "+fmtCalc(cdf));}
        catch(Exception e){toast("হিসাব হয়নি");}});}
  void calcPolar(){
    calcInput("Pol — কার্তেসীয় → পোলার",
      new String[]{"x","y"},new String[]{"3","4"},v->{
        try{double x=evalExpr(v[0]),y=evalExpr(v[1]);
          calcInfo("Pol","r = "+fmtCalc(Math.hypot(x,y))
            +"\nθ = "+fmtCalc(Math.toDegrees(Math.atan2(y,x)))+"°");}
        catch(Exception e){toast("হিসাব হয়নি");}});}
  void calcRec(){
    calcInput("Rec — পোলার → কার্তেসীয়",
      new String[]{"r","θ (ডিগ্রি)"},new String[]{"5","53.13"},v->{
        try{double r=evalExpr(v[0]),th=Math.toRadians(evalExpr(v[1]));
          calcInfo("Rec","x = "+fmtCalc(r*Math.cos(th))+"\ny = "+fmtCalc(r*Math.sin(th)));}
        catch(Exception e){toast("হিসাব হয়নি");}});}


  // ---------- v8.5.0: AI study assistant (user's own Gemini API key) ----------
  JSONObject aiNote=null; boolean aiBusy=false; String aiPresetQuestion=null;
  java.util.List<String[]> aiChat=new ArrayList<>(); // {role user/model, text}
  LinearLayout aiChatBox; EditText aiInput; Button aiSendBtn; TextView aiStatus;
  Bitmap aiPendingBmp=null; String aiDraft=""; View aiPhotoRow; TextView aiProgressView, aiStreamView;
  ScrollView aiSv; static final int REQ_AI_GALLERY=31, REQ_AI_CAMERA=32;
  String aiKey(){return prefs().getString("geminiKey","").trim();}
  // v8.5.1: "auto" = ask Google (ListModels) which models this key can use, then
  // try them in preference order. A stored gemini-2.5-flash is the old default and
  // new keys get 404 on it, so treat it as auto too.
  String aiModel(){String m=prefs().getString("geminiModel","auto").trim();
    if(m.startsWith("models/"))m=m.substring(7);
    if(m.isEmpty()||m.equalsIgnoreCase("gemini-2.5-flash"))return "auto";
    return m;}
  String aiModelLabel(){String m=aiModel();
    return m.equals("auto")?"auto (অ্যাপ নিজে চলতি model খুঁজে নেবে)":m;}
  void showAiAssistant(){showAiAssistant(null,"");}
  void showAiAssistant(JSONObject note,String preset){
    aiNote=note;
    ScrollView sv=new ScrollView(this);aiSv=sv;sv.setBackgroundColor(bgC());sv.setVerticalScrollBarEnabled(false);
    LinearLayout root=col();pad(root,20,24,20,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",24,NAVY,true);back.setGravity(Gravity.CENTER);
    back.setBackground(cardBg(cardC(),22));back.setContentDescription("ফিরে যাও");
    hr.addView(back,new LinearLayout.LayoutParams(dp(44),dp(44)));
    back.setOnClickListener(v->{if(aiNote!=null)showDetail(aiNote);else{tab=3;showHome();}});
    TextView t=tv("🤖 AI পড়ার সহকারী",23,NAVY,true);t.setPadding(dp(14),0,0,0);hr.addView(t);
    root.addView(tv("বাংলায় বুঝিয়ে দেবে, নোটের সারাংশ বানাবে, কুইজ নেবে — তোমার নিজের Gemini API key দিয়ে।",
      13.5f,MUT,false),lp(-1,-2,12));
    // key card
    LinearLayout kc=col();kc.setBackground(cardBg(cardC(),20));pad(kc,18,16,18,16);kc.setElevation(dp(1));
    root.addView(kc,lp(-1,-2,16));
    kc.addView(tv("🔑 তোমার Gemini API key",16,NAVY,true));
    aiStatus=tv("",13,MUT,false);kc.addView(aiStatus,lp(-1,-2,4));aiKeyStatus();
    EditText keyIn=new EditText(this);
    keyIn.setHint(aiKey().isEmpty()?"এখানে নিজের API key বসাও":"নতুন key বসালে আগেরটা বদলে যাবে");
    keyIn.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
    keyIn.setBackground(cardBg(cardC(),14));keyIn.setTextColor(inkC());keyIn.setHintTextColor(mutC());
    keyIn.setTextSize(14);keyIn.setSingleLine(true);pad(keyIn,14,12,14,12);
    kc.addView(keyIn,lp(-1,-2,12));
    LinearLayout krow=row();kc.addView(krow,lp(-1,-2,10));
    Button saveK=btn("💾 Key সেভ করো",PURPLE,Color.WHITE);saveK.setTextSize(13.5f);
    krow.addView(saveK,new LinearLayout.LayoutParams(0,-2,1.2f));
    saveK.setOnClickListener(v->{String k=keyIn.getText().toString().trim();
      if(k.length()<10){toast("Key-টা ঠিকমতো বসাও — অনেক লম্বা একটা লেখা হবে");return;}
      prefs().edit().putString("geminiKey",k).apply();keyIn.setText("");aiKeyStatus();
      toast("Key সেভ হয়েছে ✓ এখন প্রশ্ন করতে পারো");});
    View kg=new View(this);krow.addView(kg,new LinearLayout.LayoutParams(dp(8),1));
    Button testK=btn("✅ যাচাই",Color.WHITE,PURPLE);testK.setTextSize(13.5f);
    krow.addView(testK,new LinearLayout.LayoutParams(0,-2,1f));
    testK.setOnClickListener(v->{String k=keyIn.getText().toString().trim();
      if(k.length()>=10)prefs().edit().putString("geminiKey",k).apply();
      keyIn.setText("");aiKeyStatus();aiAsk("শুধু এই কথাটা বলো: ঠিক আছে, আমি তৈরি।",true);});
    LinearLayout krow2=row();kc.addView(krow2,lp(-1,-2,8));
    Button getK=btn("🌐 ফ্রি key কোথায় পাব",Color.WHITE,0xFF2563EB);getK.setTextSize(13);
    krow2.addView(getK,new LinearLayout.LayoutParams(0,-2,1.4f));
    getK.setOnClickListener(v->{
      try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://aistudio.google.com/apikey")));}
      catch(Exception e){toast("Browser খোলা গেল না — aistudio.google.com/apikey-তে যাও");}});
    View kg2=new View(this);krow2.addView(kg2,new LinearLayout.LayoutParams(dp(8),1));
    Button delK=btn("🗑️ Key মুছো",Color.WHITE,0xFFDC2626);delK.setTextSize(13);
    krow2.addView(delK,new LinearLayout.LayoutParams(0,-2,1f));
    delK.setOnClickListener(v->{prefs().edit().remove("geminiKey").apply();aiKeyStatus();
      toast("Key মুছে গেছে");});
    EditText modelIn=new EditText(this);modelIn.setText(aiModel());
    modelIn.setHint("Model: auto রাখো — অ্যাপ নিজে চলতি model খুঁজে নেবে");
    modelIn.setBackground(cardBg(cardC(),14));modelIn.setTextColor(inkC());modelIn.setHintTextColor(mutC());
    modelIn.setTextSize(13.5f);modelIn.setSingleLine(true);pad(modelIn,14,10,14,10);
    kc.addView(modelIn,lp(-1,-2,10));
    modelIn.setOnFocusChangeListener((v,has)->{if(!has){
      prefs().edit().putString("geminiModel",modelIn.getText().toString().trim()).apply();}});
    kc.addView(tv("সৎ কথা: key অ্যাপের ভেতরে বসানো নেই — তুমি নিজে বসাবে, শুধু তোমার ফোনেই থাকবে, "
      +"আর প্রশ্নের সময় সরাসরি Google-এর কাছে যাবে। key কারো সঙ্গে share কোরো না। "
      +"AI ব্যবহার করলে তোমার প্রশ্ন/নোটের লেখা (ছবির নোট হলে ছবিটা) Google-এর কাছে পাঠানো হয়। "
      +"AI ভুলও করতে পারে — বইয়ের সঙ্গে মিলিয়ে নিও।",12,MUT,false),lp(-1,-2,12));
    // note context
    LinearLayout nc=row();nc.setBackground(cardBg(cardC(),18));pad(nc,16,14,16,14);nc.setElevation(dp(1));
    root.addView(nc,lp(-1,-2,16));
    LinearLayout nt=col();nc.addView(nt,new LinearLayout.LayoutParams(0,-2,1));
    nt.addView(tv(aiNote==null?"📝 কোনো নোট বাছা নেই":"📝 নোট: "+aiNote.optString("title"),15,NAVY,true));
    nt.addView(tv(aiNote==null?"নোট বাছলে ব্যাখ্যা/সারাংশ/কুইজ সেই নোট থেকেই হবে"
      :aiNote.optString("subject")+" › "+aiNote.optString("topic"),12.5f,MUT,false),lp(-1,-2,2));
    Button pick=btn(aiNote==null?"নোট বাছো":"বদলাও",Color.WHITE,PURPLE);pick.setTextSize(13);
    nc.addView(pick);pick.setOnClickListener(v->aiPickNote());
    // quick actions
    root.addView(tv("এক চাপে",15,NAVY,true),lp(-1,-2,18));
    String[][] acts={{"💡 ব্যাখ্যা করো","explain"},{"📄 সারাংশ","summary"},{"❓ কুইজ নাও","quiz"},
      {"🧒 সহজ করে বলো","simple"},{"✍️ উদাহরণ দাও","example"},{"🎯 পরীক্ষার টিপস","exam"}};
    for(int i=0;i<acts.length;i+=3){
      LinearLayout ar=row();root.addView(ar,lp(-1,-2,8));
      for(int j=i;j<Math.min(i+3,acts.length);j++){
        final String act=acts[j][1];
        Button b=btn(acts[j][0],Color.WHITE,PURPLE);b.setTextSize(12.5f);
        ar.addView(b,new LinearLayout.LayoutParams(0,dp(48),1));
        if(j<Math.min(i+3,acts.length)-1){View g=new View(this);
          ar.addView(g,new LinearLayout.LayoutParams(dp(8),1));}
        b.setOnClickListener(v->aiAction(act));}}
    // chat
    aiChatBox=col();root.addView(aiChatBox,lp(-1,-2,16));
    aiRenderChat();
    // attached photo preview (camera/gallery) with remove
    if(aiPendingBmp!=null){
      LinearLayout pr=row();aiPhotoRow=pr;pr.setBackground(cardBg(cardC(),16));pad(pr,12,10,12,10);
      root.addView(pr,lp(-1,-2,14));
      ImageView pv=new ImageView(this);pv.setImageBitmap(aiPendingBmp);
      pv.setScaleType(ImageView.ScaleType.CENTER_CROP);
      pv.setContentDescription("যোগ করা ছবি");
      pr.addView(pv,new LinearLayout.LayoutParams(dp(64),dp(64)));
      TextView pl=tv("🖼️ ছবি যোগ হয়েছে\nপ্রশ্নের সঙ্গে AI-এর কাছে যাবে",13,NAVY,true);
      pl.setPadding(dp(12),0,0,0);pr.addView(pl,new LinearLayout.LayoutParams(0,-2,1));
      Button rm=btn("✕",Color.WHITE,0xFFDC2626);rm.setTextSize(15);
      pr.addView(rm,new LinearLayout.LayoutParams(dp(48),dp(48)));
      rm.setOnClickListener(v->{aiPendingBmp=null;aiDraft=aiInput.getText().toString();
        showAiAssistant(aiNote,"");});
    } else aiPhotoRow=null;
    // compact send row: 📷 camera  🖼️ gallery  [question]  ➤ small send
    LinearLayout srow=row();srow.setGravity(Gravity.BOTTOM);root.addView(srow,lp(-1,-2,14));
    Button camB=btn("📷",Color.WHITE,PURPLE);camB.setTextSize(19);
    camB.setContentDescription("ছবি তুলে পাঠাও");
    srow.addView(camB,new LinearLayout.LayoutParams(dp(52),dp(54)));
    camB.setOnClickListener(v->{aiDraft=aiInput.getText().toString();
      Intent i=new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
      try{File cf=new File(getFilesDir(),"camera_tmp.jpg");if(cf.exists())cf.delete();cf.createNewFile();
        Uri uri=Uri.parse("content://com.plabon.studynotes.share/camera_tmp.jpg");
        i.putExtra(MediaStore.EXTRA_OUTPUT,uri);
        i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivityForResult(i,REQ_AI_CAMERA);}catch(Exception e){toast("ক্যামেরা খোলা গেল না");}});
    View sg1=new View(this);srow.addView(sg1,new LinearLayout.LayoutParams(dp(6),1));
    Button galB=btn("🖼️",Color.WHITE,PURPLE);galB.setTextSize(18);
    galB.setContentDescription("গ্যালারি থেকে ছবি পাঠাও");
    srow.addView(galB,new LinearLayout.LayoutParams(dp(52),dp(54)));
    galB.setOnClickListener(v->{aiDraft=aiInput.getText().toString();
      Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("image/*");
      try{startActivityForResult(i,REQ_AI_GALLERY);}catch(Exception e){toast("গ্যালারি খোলা গেল না");}});
    View sg2=new View(this);srow.addView(sg2,new LinearLayout.LayoutParams(dp(6),1));
    aiInput=new EditText(this);aiInput.setHint("প্রশ্ন লিখো, বা ছবি পাঠাও…");
    aiInput.setBackground(cardBg(cardC(),16));aiInput.setTextColor(inkC());aiInput.setHintTextColor(mutC());
    aiInput.setTextSize(15);pad(aiInput,14,13,14,13);
    aiInput.setMinLines(1);aiInput.setMaxLines(4);aiInput.setGravity(Gravity.TOP);
    if(!aiDraft.isEmpty())aiInput.setText(aiDraft);
    srow.addView(aiInput,new LinearLayout.LayoutParams(0,-2,1));
    View sg3=new View(this);srow.addView(sg3,new LinearLayout.LayoutParams(dp(6),1));
    aiSendBtn=btn("➤",PURPLE,Color.WHITE);aiSendBtn.setTextSize(19);
    aiSendBtn.setContentDescription("AI-কে পাঠাও");
    srow.addView(aiSendBtn,new LinearLayout.LayoutParams(dp(56),dp(54)));
    aiSendBtn.setOnClickListener(v->{String q=aiInput.getText().toString().trim();
      if(q.isEmpty()&&aiPendingBmp!=null)q="এই ছবিটা পড়ে সহজ বাংলায় বুঝিয়ে দাও। ছবিতে প্রশ্ন থাকলে সমাধানও দাও।";
      if(q.isEmpty()){toast("আগে প্রশ্ন লিখো, বা 📷/🖼️ দিয়ে ছবি যোগ করো");return;}
      aiInput.setText("");aiDraft="";aiAsk(q,false);});
    aiProgressView=tv("",12.5f,MUT,false);root.addView(aiProgressView,lp(-1,-2,6));
    LinearLayout brow=row();root.addView(brow,lp(-1,-2,8));
    Button saveAns=btn("💾 শেষ উত্তর নোটে সেভ",Color.WHITE,0xFF059669);saveAns.setTextSize(12.5f);
    brow.addView(saveAns,new LinearLayout.LayoutParams(0,-2,1.3f));
    saveAns.setOnClickListener(v->aiSaveAnswer());
    View bg2=new View(this);brow.addView(bg2,new LinearLayout.LayoutParams(dp(8),1));
    Button clearC=btn("🧹 কথা মুছো",Color.WHITE,NAVY);clearC.setTextSize(12.5f);
    brow.addView(clearC,new LinearLayout.LayoutParams(0,-2,1f));
    clearC.setOnClickListener(v->{aiChat.clear();aiRenderChat();toast("কথা মুছে গেছে");});
    root.addView(tv("Internet লাগবে। ছবি পাঠালে ছবিটা Google-এর কাছে যায়।",12,MUT,false),lp(-1,-2,12));
    setContentView(sv);
    if(preset!=null&&!preset.isEmpty()){
      if(aiKey().isEmpty())toast("আগে নিজের Gemini API key বসাও, তারপর আবার চাপ দাও");
      else aiAction(preset);}
    else if(aiPresetQuestion!=null&&!aiPresetQuestion.isEmpty()){
      String q=aiPresetQuestion;aiPresetQuestion=null;
      if(aiKey().isEmpty()){aiInput.setText(q);
        toast("আগে নিজের Gemini API key বসাও, তারপর ➤ পাঠাও");}
      else aiAsk(q,false);}
  }
  void aiKeyStatus(){
    if(aiStatus==null)return;
    String k=aiKey();
    aiStatus.setText(k.isEmpty()?"এখনো key বসানো হয়নি — নিচে বসাও, ফ্রি key Google AI Studio থেকে পাওয়া যায়।"
      :"Key বসানো আছে ✓ (••••"+k.substring(Math.max(0,k.length()-4))+")  •  Model: "+aiModelLabel());
  }
  void aiPickNote(){
    java.util.List<JSONObject> ns=list();
    if(ns.isEmpty()){toast("আগে একটা নোট বানাও");return;}
    String[] names=new String[ns.size()+1];names[0]="— কোনো নোট নয় —";
    for(int i=0;i<ns.size();i++)names[i+1]=ns.get(i).optString("title")
      +"  ("+ns.get(i).optString("subject")+")";
    new AlertDialog.Builder(this).setTitle("কোন নোট নিয়ে কাজ করবে?")
      .setItems(names,(d,w)->{aiNote=w==0?null:ns.get(w-1);showAiAssistant(aiNote,"");}).show();}
  String aiNoteText(){
    if(aiNote==null)return "";
    StringBuilder sb=new StringBuilder();
    sb.append("বই: ").append(aiNote.optString("book"))
      .append("\nবিষয়: ").append(aiNote.optString("subject"))
      .append("\nটপিক: ").append(aiNote.optString("topic"))
      .append("\nশিরোনাম: ").append(aiNote.optString("title")).append("\n\n");
    String body=aiNote.optString("body"),ocr=aiNote.optString("ocrText");
    if(!body.isEmpty())sb.append(body).append("\n");
    if(!ocr.isEmpty())sb.append("\nছবি থেকে নেওয়া লেখা:\n").append(ocr);
    String s=sb.toString();
    return s.length()>6000?s.substring(0,6000):s;
  }
  void aiAction(String act){
    String note=aiNoteText();
    String base=note.isEmpty()?"":"আমার নোটটা হলো:\n"+note+"\n\n";
    String q;
    switch(act){
      case "explain":q=base+(note.isEmpty()
        ?"আমাকে একটা টপিক বুঝিয়ে দাও — আগে জিজ্ঞেস করো কোন টপিক, নাকি আমি নিচে লিখব। সহজ বাংলায় ধাপে ধাপে বুঝিও।"
        :"এই নোটটা সহজ বাংলায় ধাপে ধাপে বুঝিয়ে দাও। কঠিন শব্দের মানে বলো, মূল সূত্র/ধারণা আলাদা করে দেখাও, শেষে ৩ লাইনে মনে রাখার কৌশল দাও।");break;
      case "summary":q=base+(note.isEmpty()
        ?"আমি যে টপিক বলব তার ছোট সারাংশ বানিয়ে দেবে — আগে টপিকটা জিজ্ঞেস করো।"
        :"এই নোটের ছোট সারাংশ বানাও: মূল পয়েন্ট bullet-এ, দরকারি সূত্র/সংজ্ঞা, আর পরীক্ষায় আসতে পারে এমন জায়গা চিহ্নিত করো।");break;
      case "quiz":q=base+(note.isEmpty()
        ?"আমাকে কুইজ নাও — আগে কোন বিষয়/টপিক জিজ্ঞেস করো, তারপর একটা করে MCQ দাও, আমি উত্তর দিলে যাচাই করে পরেরটা দাও।"
        :"এই নোট থেকে আমাকে কুইজ নাও: একটা করে MCQ দাও (৪টা option), আমি উত্তর দিলে ঠিক/ভুল বলে ব্যাখ্যা দিয়ে পরের প্রশ্ন দাও। মোট ৫টা প্রশ্ন, শেষে score বলো। প্রথম প্রশ্নটা এখনই দাও।");break;
      case "simple":q=base+"এটা একদম সহজ ভাষায়, ছোট বাচ্চাকে বোঝানোর মতো করে, দৈনন্দিন জীবনের উদাহরণ দিয়ে বুঝিয়ে দাও।";break;
      case "example":q=base+"এই টপিকের ৩টা অনুশীলনী উদাহরণ ধাপে ধাপে সমাধানসহ দাও — সহজ থেকে কঠিন।";break;
      default:q=base+"পরীক্ষার জন্য এই টপিক থেকে কী কী আসতে পারে, কীভাবে উত্তর সাজালে নম্বর পাব, আর সাধারণ ভুলগুলো কী — বাংলায় টিপস দাও।";break;
    }
    aiAsk(q,false);
  }
  void aiRenderChat(){
    if(aiChatBox==null)return;
    aiChatBox.removeAllViews();
    if(aiChat.isEmpty()){
      aiChatBox.addView(tv("👋 প্রশ্ন করো, বা উপরের বোতামে নোটের ব্যাখ্যা/সারাংশ/কুইজ নাও।",
        13.5f,MUT,false),lp(-1,-2,4));return;}
    for(String[] m:aiChat){
      boolean me=m[0].equals("user");
      LinearLayout bubble=col();
      bubble.setBackground(me?grad(PURPLE,BLUE,18):cardBg(cardC(),18));
      pad(bubble,16,13,16,13);bubble.setElevation(dp(1));
      bubble.addView(tv(me?"🧑 তুমি":"🤖 AI সহকারী",12,me?0xFFE0E7FF:PURPLE,true));
      boolean placeholder=!me&&m[1].isEmpty();
      TextView body=tv(placeholder?"⏳ ভাবছে…":m[1],15,me?Color.WHITE:NAVY,false);
      if(placeholder)aiStreamView=body;
      bubble.addView(body,lp(-1,-2,5));
      if(!me&&!placeholder){
        LinearLayout br=row();bubble.addView(br,lp(-1,-2,10));
        Button cp=btn("📋 কপি",Color.WHITE,NAVY);cp.setTextSize(12);
        br.addView(cp,new LinearLayout.LayoutParams(0,-2,1));
        final String txt=m[1];
        cp.setOnClickListener(v->{android.content.ClipboardManager cm=
          (android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
          cm.setPrimaryClip(ClipData.newPlainText("ai",txt));toast("উত্তর কপি হয়েছে ✓");});
        View g=new View(this);br.addView(g,new LinearLayout.LayoutParams(dp(8),1));
        Button sp=btn("🔊 শুনো",Color.WHITE,0xFF059669);sp.setTextSize(12);
        br.addView(sp,new LinearLayout.LayoutParams(0,-2,1));
        sp.setOnClickListener(v->speakText(txt));}
      LinearLayout.LayoutParams bp=lp(-1,-2,10);
      if(me)bp.leftMargin=dp(36);else bp.rightMargin=dp(20);
      aiChatBox.addView(bubble,bp);}
  }
  void speakText(String t){
    try{
      if(tts==null){tts=new TextToSpeech(this,st->{ttsReady=st==TextToSpeech.SUCCESS;
        if(ttsReady){try{tts.setLanguage(new Locale("bn","BD"));}catch(Exception e){}
          tts.speak(t,TextToSpeech.QUEUE_FLUSH,null,"ai");}});}
      else if(ttsReady){try{tts.setLanguage(new Locale("bn","BD"));}catch(Exception e){}
        tts.speak(t,TextToSpeech.QUEUE_FLUSH,null,"ai");}
      else toast("ভয়েস তৈরি হচ্ছে — একটু পরে আবার চাপ দাও");
    }catch(Exception e){toast("শোনা গেল না");}
  }
  void aiSaveAnswer(){
    String last=null;
    for(int i=aiChat.size()-1;i>=0;i--)if(aiChat.get(i)[0].equals("model")){last=aiChat.get(i)[1];break;}
    if(last==null){toast("আগে AI-এর উত্তর নাও");return;}
    try{
      JSONObject o=new JSONObject();
      o.put("id",UUID.randomUUID().toString());
      o.put("book",aiNote!=null?aiNote.optString("book"):"AI সহকারী");
      o.put("subject",aiNote!=null?aiNote.optString("subject"):"AI");
      o.put("topic",aiNote!=null?aiNote.optString("topic"):"প্রশ্ন-উত্তর");
      o.put("title","🤖 "+(aiNote!=null?aiNote.optString("title")+" — AI উত্তর":"AI উত্তর"));
      o.put("body",last);o.put("img","");o.put("ts",System.currentTimeMillis());
      notes.put(o);save();logActivity("ai");
      toast("নোটে সেভ হয়েছে ✓");
      new AlertDialog.Builder(this).setTitle("💾 সেভ হয়েছে")
        .setMessage("AI-এর উত্তরটা নতুন নোট হিসেবে রাখা হয়েছে।")
        .setPositiveButton("নোটটা খুলো",(d,w)->showDetail(o))
        .setNegativeButton("এখানেই থাকো",null).show();
    }catch(Exception e){toast("সেভ হয়নি");}
  }

  // Preferred order: newest stable Flash first, then lite, then older Flash.
  // Anything Google lists for this key that is not here is appended after.
  // lite first: fastest answer for a student; heavier Flash only as fallback
  static final String[] AI_PREFERRED={
    "gemini-3.5-flash-lite","gemini-3.1-flash-lite","gemini-2.5-flash-lite",
    "gemini-3.8-flash","gemini-3.7-flash","gemini-3.6-flash","gemini-3.5-flash",
    "gemini-3-flash-preview","gemini-2.5-flash"};
  boolean aiModelUsable(String m){
    if(m==null||!m.startsWith("gemini-"))return false;
    String[] bad={"tts","live","image","imagen","veo","embedding","audio",
      "robotics","computer-use","aqa","native-audio"};
    for(String b:bad)if(m.contains(b))return false;
    return true;}
  // Ask Google which models this key can actually use (GET v1beta/models).
  // Returns candidates in try-order; falls back to the preferred list if the
  // list call itself fails (the generate call will then surface the real error).
  java.util.List<String> aiCandidates(String key,String chosen){
    java.util.List<String> out=new ArrayList<>();
    // model that already worked for this key: go straight to it, no ListModels
    // round-trip before every question (that was pure added delay)
    if(!chosen.equals("auto")&&aiModelUsable(chosen)){
      out.add(chosen);
      for(String m:AI_PREFERRED)if(!out.contains(m)&&out.size()<6)out.add(m);
      return out;}
    // cached candidate list for this key (24h)
    try{String ck=prefs().getString("aiCandKey","");
      long ct=prefs().getLong("aiCandAt",0);
      if(ck.equals(String.valueOf(key.hashCode()))
          &&System.currentTimeMillis()-ct<24L*3600*1000){
        String cached=prefs().getString("aiCandList","");
        if(!cached.isEmpty()){for(String m:cached.split(","))if(aiModelUsable(m))out.add(m);
          if(!out.isEmpty())return out;}}}catch(Exception ignored){}
    java.util.List<String> available=new ArrayList<>();
    try{
      URL u=new URL("https://generativelanguage.googleapis.com/v1beta/models?pageSize=1000");
      HttpURLConnection c=(HttpURLConnection)u.openConnection();
      c.setRequestMethod("GET");c.setConnectTimeout(6000);c.setReadTimeout(10000);
      c.setRequestProperty("x-goog-api-key",key);
      int code=c.getResponseCode();
      InputStream in=code>=200&&code<300?c.getInputStream():c.getErrorStream();
      String resp=in!=null?readAll(in):"";
      if(code>=200&&code<300){
        JSONArray ms=new JSONObject(resp).optJSONArray("models");
        if(ms!=null)for(int i=0;i<ms.length();i++){
          JSONObject mo=ms.getJSONObject(i);
          String name=mo.optString("name");
          if(name.startsWith("models/"))name=name.substring(7);
          JSONArray methods=mo.optJSONArray("supportedGenerationMethods");
          boolean gen=false;
          if(methods!=null)for(int j=0;j<methods.length();j++)
            if(methods.optString(j).equals("generateContent"))gen=true;
          if(gen&&aiModelUsable(name)&&!available.contains(name))available.add(name);}}
    }catch(Exception e){/* fall through to preferred list */}
    if(!chosen.equals("auto")&&aiModelUsable(chosen)
        &&(available.isEmpty()||available.contains(chosen)))out.add(chosen);
    if(available.isEmpty()){
      for(String m:AI_PREFERRED)if(!out.contains(m))out.add(m);
    }else{
      for(String m:AI_PREFERRED)
        if(available.contains(m)&&!out.contains(m))out.add(m);
      // then any other listed Flash (newest-looking first), then the rest
      java.util.List<String> rest=new ArrayList<>();
      for(String m:available)if(!out.contains(m))rest.add(m);
      Collections.sort(rest,(a,b)->{
        int fa=a.contains("flash")?0:1,fb=b.contains("flash")?0:1;
        if(fa!=fb)return fa-fb;
        int pa=a.contains("preview")?1:0,pb=b.contains("preview")?1:0;
        if(pa!=pb)return pa-pb;
        return b.compareTo(a);});
      for(String m:rest)out.add(m);
    }
    if(out.size()>6)out=new ArrayList<>(out.subList(0,6));
    try{StringBuilder cb=new StringBuilder();
      for(String m:out){if(cb.length()>0)cb.append(",");cb.append(m);}
      prefs().edit().putString("aiCandKey",String.valueOf(key.hashCode()))
        .putString("aiCandList",cb.toString())
        .putLong("aiCandAt",System.currentTimeMillis()).apply();}catch(Exception ignored){}
    return out;
  }

  // v8.5.2: transient Gemini errors (503 overloaded, 429, 5xx) must not kill
  // the request: try the next model, back off, then a second pass, and if all
  // fail show Google's real error message instead of a generic line.
  String aiErrDetail(String resp){
    try{JSONObject e=new JSONObject(resp).optJSONObject("error");
      if(e!=null){String m=e.optString("message").trim();String st=e.optString("status").trim();
        if(!m.isEmpty())return st.isEmpty()?m:m+" ("+st+")";}}catch(Exception ignored){}
    String t=resp==null?"":resp.trim();
    return t.length()>300?t.substring(0,300)+"…":t;}
  void aiProgress(String msg){runOnUiThread(()->{if(aiProgressView!=null)aiProgressView.setText(msg);});}
  void aiSleep(long ms){try{Thread.sleep(ms);}catch(InterruptedException e){Thread.currentThread().interrupt();}}
  void aiAsk(String question,boolean isTest){
    if(aiBusy){toast("আগের উত্তর আসছে — একটু অপেক্ষা করো");return;}
    String key=aiKey();
    if(key.isEmpty()){toast("আগে নিজের Gemini API key বসাও 🔑");return;}
    aiBusy=true;
    if(aiSendBtn!=null){aiSendBtn.setEnabled(false);aiSendBtn.setText("…");}
    if(aiProgressView!=null)aiProgressView.setText("⏳ AI ভাবছে…");
    final Bitmap attach=isTest?null:aiPendingBmp;
    if(attach!=null){aiPendingBmp=null;if(aiPhotoRow!=null)aiPhotoRow.setVisibility(View.GONE);}
    if(!isTest){aiChat.add(new String[]{"user",
        (attach!=null?"🖼️ ছবি পাঠানো হয়েছে\n":"")+question});
      aiChat.add(new String[]{"model",""});aiRenderChat();
      if(aiSv!=null)aiSv.post(()->aiSv.fullScroll(View.FOCUS_DOWN));}
    final String chosen=aiModel();
    final JSONObject note=aiNote;
    new Thread(()->{
      String answer=null,error=null,usedModel=null;
      StringBuilder tried=new StringBuilder();
      try{
        JSONObject payload=new JSONObject();
        JSONObject sys=new JSONObject();
        sys.put("parts",new JSONArray().put(new JSONObject().put("text",
          "বাংলাদেশের ছাত্রের পড়ার সহকারী (level: "+levelName()
          +")। সহজ বাংলায়, ধাপে ধাপে, ছোট করে উত্তর দাও। ছবি এলে পড়ে বুঝিয়ে দাও।")));
        payload.put("systemInstruction",sys);
        JSONArray contents=new JSONArray();
        if(isTest){
          JSONObject c=new JSONObject();c.put("role","user");
          c.put("parts",new JSONArray().put(new JSONObject().put("text",question)));
          contents.put(c);
        }else{
          // only recent turns, each trimmed: smaller prompt = faster first token
          int from=Math.max(0,aiChat.size()-7);
          for(int i=from;i<aiChat.size();i++){
            String[] m=aiChat.get(i);
            if(m[1].isEmpty())continue; // streaming placeholder
            int lim=(i==aiChat.size()-1||i==aiChat.size()-2)?7000:1200;
            String txt=m[1].length()>lim?m[1].substring(0,lim):m[1];
            JSONObject c=new JSONObject();c.put("role",m[0]);
            c.put("parts",new JSONArray().put(new JSONObject().put("text",txt)));
            contents.put(c);}
          // image: attached photo first, else the chosen note's first page.
          // Downscaled + compressed hard so upload is quick on mobile data.
          Bitmap imgBmp=attach;
          if(imgBmp==null&&note!=null){
            java.util.List<String> pgs=pages(note);
            if(!pgs.isEmpty()){File f=new File(getFilesDir(),pgs.get(0));
              if(f.exists())imgBmp=decodeSampled(f,768);}}
          if(imgBmp!=null&&contents.length()>0){
            Bitmap small=scale(imgBmp,768);
            ByteArrayOutputStream bos=new ByteArrayOutputStream();
            small.compress(Bitmap.CompressFormat.JPEG,62,bos);
            JSONObject inline=new JSONObject();
            inline.put("mimeType","image/jpeg");
            inline.put("data",Base64.encodeToString(bos.toByteArray(),Base64.NO_WRAP));
            for(int i=contents.length()-1;i>=0;i--){
              JSONObject c=contents.getJSONObject(i);
              if(c.optString("role").equals("user")){
                c.getJSONArray("parts").put(new JSONObject().put("inlineData",inline));
                break;}}}}
        payload.put("contents",contents);
        JSONObject gen=new JSONObject();
        gen.put("temperature",0.5);gen.put("maxOutputTokens",isTest?64:1200);
        payload.put("generationConfig",gen);
        // Try each candidate model. 404 = key cannot use it; 429/500/502/
        // 503/504 = quota or Google overloaded -> back off and try the NEXT
        // model (a different model is often not overloaded / has own quota),
        // then one second pass over the first few. Only key/auth and real
        // bad-request errors stop immediately. Real Google error is kept.
        java.util.List<String> cands=aiCandidates(key,chosen);
        String lastDetail="";int lastCode=0;boolean sawTransient=false,sawQuota=false;
        for(int pass=0;pass<2&&answer==null&&error==null;pass++){
          java.util.List<String> order=pass==0?cands
            :new ArrayList<>(cands.subList(0,Math.min(4,cands.size())));
          if(pass==1){
            if(!sawTransient&&!sawQuota)break;
            aiProgress("⏳ Google ব্যস্ত — আবার চেষ্টা করছি…");aiSleep(1200);}
          for(int mi=0;mi<order.size()&&answer==null&&error==null;mi++){
            String model=order.get(mi);
            if(pass==0){if(tried.length()>0)tried.append(", ");tried.append(model);}
            if(mi>0||pass>0)aiProgress("⏳ অন্য model চেষ্টা করছি ("+model+")…");
            int code=0;String resp="";long retryAfterMs=0;String streamed=null;
            try{
              // streaming: words appear as Google generates them, instead of
              // waiting for the whole answer
              URL url=new URL("https://generativelanguage.googleapis.com/v1beta/models/"
                +model+":streamGenerateContent?alt=sse");
              HttpURLConnection con=(HttpURLConnection)url.openConnection();
              con.setRequestMethod("POST");con.setConnectTimeout(8000);con.setReadTimeout(30000);
              con.setDoOutput(true);
              con.setRequestProperty("Content-Type","application/json");
              con.setRequestProperty("x-goog-api-key",key);
              OutputStream os=con.getOutputStream();
              os.write(payload.toString().getBytes("UTF-8"));os.close();
              code=con.getResponseCode();
              String ra=con.getHeaderField("Retry-After");
              if(ra!=null)try{retryAfterMs=Math.min(5000,
                Long.parseLong(ra.trim())*1000);}catch(Exception ignored){}
              if(code>=200&&code<300){
                StringBuilder sb=new StringBuilder();long lastUi=0;
                BufferedReader br=new BufferedReader(new InputStreamReader(
                  con.getInputStream(),"UTF-8"));
                String line;
                while((line=br.readLine())!=null){
                  if(!line.startsWith("data:"))continue;
                  String data=line.substring(5).trim();
                  if(data.isEmpty()||data.equals("[DONE]"))continue;
                  try{JSONArray cand=new JSONObject(data).optJSONArray("candidates");
                    if(cand!=null&&cand.length()>0){
                      JSONObject cont=cand.getJSONObject(0).optJSONObject("content");
                      JSONArray parts=cont!=null?cont.optJSONArray("parts"):null;
                      if(parts!=null)for(int i=0;i<parts.length();i++)
                        sb.append(parts.getJSONObject(i).optString("text"));}}
                  catch(Exception ignored){}
                  long nowUi=System.currentTimeMillis();
                  if(!isTest&&nowUi-lastUi>180){lastUi=nowUi;
                    final String partial=sb.toString();
                    runOnUiThread(()->{if(aiStreamView!=null)aiStreamView.setText(partial);
                      if(aiProgressView!=null)aiProgressView.setText("✍️ উত্তর আসছে…");
                      if(aiSv!=null)aiSv.post(()->aiSv.fullScroll(View.FOCUS_DOWN));});}}
                br.close();streamed=sb.toString().trim();resp=streamed;
              }else{
                InputStream in=con.getErrorStream();
                resp=in!=null?readAll(in):"";}
            }catch(java.net.UnknownHostException e){
              lastCode=0;lastDetail="Internet নেই / host পাওয়া যাচ্ছে না";
              if(mi==order.size()-1&&pass==1)error="Internet নেই — net চালু করে আবার চেষ্টা করো।";
              aiSleep(500L*(mi+1));continue;
            }catch(java.io.IOException e){
              // timeout / connection reset: transient, next model
              lastCode=0;lastDetail=e.getClass().getSimpleName()
                +(e.getMessage()!=null?": "+e.getMessage():"");
              sawTransient=true;aiSleep(500L*(mi+1));continue;
            }
            if(code>=200&&code<300&&streamed!=null&&!streamed.isEmpty()){
              answer=streamed;usedModel=model;
              prefs().edit().putString("geminiModel",model).apply();
            }else if(code>=200&&code<300){
              JSONObject r=new JSONObject(resp.isEmpty()?"{}":resp);
              JSONArray cand=r.optJSONArray("candidates");
              if(cand!=null&&cand.length()>0){
                JSONArray parts=cand.getJSONObject(0).optJSONObject("content")!=null
                  ?cand.getJSONObject(0).getJSONObject("content").optJSONArray("parts"):null;
                StringBuilder sb=new StringBuilder();
                if(parts!=null)for(int i=0;i<parts.length();i++)
                  sb.append(parts.getJSONObject(i).optString("text"));
                answer=sb.toString().trim();}
              if(answer!=null&&!answer.isEmpty()){
                usedModel=model;
                prefs().edit().putString("geminiModel",model).apply();
              }else{
                answer=null;lastCode=code;
                JSONObject pf=r.optJSONObject("promptFeedback");
                lastDetail=pf!=null?"promptFeedback: "+pf.toString():"খালি উত্তর";
                sawTransient=true; // another model may answer
              }
            }else{
              lastCode=code;lastDetail=aiErrDetail(resp);
              boolean notFound=code==404||(code==400&&(resp.contains("NOT_FOUND")
                ||resp.contains("not found")||resp.contains("is not supported")));
              if(notFound){
                // key cannot use this model: next, no wait
              }else if(code==429){
                sawQuota=true;
                aiSleep(retryAfterMs>0?retryAfterMs:Math.min(4000,600L*(mi+1)));
              }else if(code==500||code==502||code==503||code==504){
                sawTransient=true;
                aiSleep(retryAfterMs>0?retryAfterMs:Math.min(3000,500L*(mi+1)));
              }else if(code==401||code==403){
                error="API key কাজ করছে না ("+code+") — key-টা ঠিকমতো বসানো হয়েছে কিনা দেখো, "
                  +"দরকার হলে AI Studio থেকে নতুন key নাও।\n\nGoogle-এর আসল error: "+lastDetail;
              }else if(code==400){
                error="অনুরোধ ঠিক হয়নি (400) — প্রশ্নটা অন্যভাবে লিখে আবার চেষ্টা করো।"
                  +"\n\nGoogle-এর আসল error: "+lastDetail;
              }else{
                sawTransient=true;aiSleep(500L*(mi+1));
              }
            }
          }
        }
        if(answer==null&&error==null){
          if(sawQuota&&!sawTransient)
            error="সব model-এই ফ্রি quota শেষ / বেশি অনুরোধ (429) — কিছুক্ষণ পরে আবার চেষ্টা করো।";
          else if(sawTransient)
            error="Google-এর সার্ভার এখন ব্যস্ত ("+lastCode+") — সব model চেষ্টা করেও উত্তর এলো না। "
              +"এক-দুই মিনিট পরে আবার চেষ্টা করো, internet ঠিক থাকলেও এটা হতে পারে।";
          else
            error="তোমার key দিয়ে কোনো model-ই চলল না (404)। AI Studio থেকে নতুন key নিয়ে "
              +"আবার বসাও, আর model-এর ঘরে auto রাখো।";
          error+="\n\nচেষ্টা করা model: "+tried
            +(lastDetail.isEmpty()?"":"\n\nGoogle-এর আসল error ("+lastCode+"): "+lastDetail);
        }
      }catch(java.net.UnknownHostException e){error="Internet নেই — net চালু করে আবার চেষ্টা করো।";}
      catch(java.net.SocketTimeoutException e){error="সময় বেশি লাগছে — আবার চেষ্টা করো।";}
      catch(Exception e){error="কিছু একটা সমস্যা হয়েছে — আবার চেষ্টা করো।\n\nআসল error: "+e.getClass().getSimpleName()+(e.getMessage()!=null?": "+e.getMessage():"");}
      final String fa=answer,fe=error,fm=usedModel;
      runOnUiThread(()->{
        aiBusy=false;
        if(aiSendBtn!=null){aiSendBtn.setEnabled(true);aiSendBtn.setText("➤");}
        if(aiProgressView!=null)aiProgressView.setText("");
        aiKeyStatus();
        if(isTest){
          if(fa!=null)toast("✅ Key ঠিক আছে — AI তৈরি! Model: "+fm);
          else new AlertDialog.Builder(this).setTitle("Key যাচাই").setMessage(fe)
            .setPositiveButton("ঠিক আছে",null).show();
          return;}
        String fin=fa!=null?fa:"⚠️ "+fe;
        if(!aiChat.isEmpty()&&aiChat.get(aiChat.size()-1)[0].equals("model")
            &&aiChat.get(aiChat.size()-1)[1].isEmpty())
          aiChat.get(aiChat.size()-1)[1]=fin;
        else aiChat.add(new String[]{"model",fin});
        aiStreamView=null;aiRenderChat();logActivity("ai");
        if(aiSv!=null)aiSv.post(()->aiSv.fullScroll(View.FOCUS_DOWN));
      });
    }).start();
  }


  TextView rulerOut;
  class RulerView extends View{
    float m1=0.15f,m2=0.65f;int drag=-1;
    RulerView(){super(MainActivity.this);setContentDescription("স্কেল — দুই চিহ্ন টেনে দূরত্ব মাপো");}
    float pxCm(){return getResources().getDisplayMetrics().density*160f/2.54f;}
    protected void onDraw(Canvas c){super.onDraw(c);
      float w=getWidth(),x0=dp(16),x1=w-dp(16),top=dp(30),band=dp(120);
      c.drawRoundRect(x0,top,x1,top+band,dp(14),dp(14),fillPaint(dark()?0xFF292524:0xFFFEF3C7));
      c.drawRoundRect(x0,top,x1,top+band,dp(14),dp(14),paint(dark()?0xFF44403C:0xFFFDE68A,dp(1)));
      float cm=pxCm();int maxCm=(int)((x1-x0)/cm);
      for(int mm=0;mm<=maxCm*10;mm++){float x=x0+mm*cm/10f;if(x>x1)break;
        float len=mm%10==0?dp(34):mm%5==0?dp(24):dp(14);
        c.drawLine(x,top,x,top+len,paint(inkC(),mm%10==0?dp(2):dp(1)));
        if(mm%10==0)c.drawText(String.valueOf(mm/10),x-dp(4),top+dp(56),textPaint(inkC(),13,true));}
      c.drawText("cm",x1-dp(34),top+dp(56),textPaint(mutC(),12,true));
      float inch=cm*2.54f;int maxIn=(int)((x1-x0)/inch*8);
      for(int e=0;e<=maxIn;e++){float x=x0+e*inch/8f;if(x>x1)break;
        float len=e%8==0?dp(30):e%4==0?dp(22):dp(13);
        c.drawLine(x,top+band,x,top+band-len,paint(inkC(),e%8==0?dp(2):dp(1)));
        if(e%8==0)c.drawText(String.valueOf(e/8),x-dp(4),top+band-dp(40),textPaint(inkC(),13,true));}
      c.drawText("inch",x1-dp(44),top+band-dp(40),textPaint(mutC(),12,true));
      float[] ms={m1,m2};
      for(int i=0;i<2;i++){float x=x0+ms[i]*(x1-x0);
        c.drawLine(x,top-dp(14),x,top+band+dp(14),paint(i==0?PURPLE:0xFFDC2626,dp(3)));
        c.drawCircle(x,top-dp(20),dp(13),fillPaint(i==0?PURPLE:0xFFDC2626));
        Paint tp=textPaint(Color.WHITE,12,true);tp.setTextAlign(Paint.Align.CENTER);
        c.drawText(i==0?"A":"B",x,top-dp(15),tp);}
      double dist=Math.abs(m2-m1)*(x1-x0)/cm;
      if(rulerOut!=null)rulerOut.setText(String.format(Locale.ENGLISH,"A–B দূরত্ব: %.2f cm  =  %.2f inch  =  %.1f mm",dist,dist/2.54,dist*10));}
    public boolean onTouchEvent(MotionEvent e){
      float x0=dp(16),x1=getWidth()-dp(16);float f=(e.getX()-x0)/(x1-x0);f=Math.max(0,Math.min(1,f));
      if(e.getAction()==MotionEvent.ACTION_DOWN)drag=Math.abs(f-m1)<Math.abs(f-m2)?0:1;
      if(drag==0)m1=f;else if(drag==1)m2=f;
      if(e.getAction()==MotionEvent.ACTION_UP)drag=-1;
      invalidate();return true;}
  }
  void showRuler(){
    LinearLayout root=eduRoot("📏 স্কেল / রুলার","A আর B চিহ্ন দুটো টেনে যেকোনো জিনিসের দৈর্ঘ্য মাপো। ওপরে cm, নিচে inch।");
    rulerOut=tv("",17,NAVY,true);rulerOut.setBackground(cardBg(cardC(),18));pad(rulerOut,18,16,18,16);
    root.addView(rulerOut,lp(-1,-2,18));
    RulerView rv=new RulerView();root.addView(rv,lp(-1,dp(210),14));
    root.addView(tv("সৎ কথা: পর্দার মাপ ফোনের display density অনুযায়ী — বেশিরভাগ ফোনে ঠিক থাকে, তবে আসল স্কেলের সঙ্গে একবার মিলিয়ে নিলে নিশ্চিত হওয়া যায়।",12.5f,MUT,false),lp(-1,-2,14));
    eduDone();
  }

  TextView slideOut;
  class SlideRuleView extends View{
    double a=2,b=3;int drag=-1;float lastX=0;
    SlideRuleView(){super(MainActivity.this);setContentDescription("স্লাইড রুল — C স্কেল আর cursor টেনে গুণ করো");}
    float xFor(double v,float x0,float w){return x0+(float)(Math.log10(v))*w;}
    protected void onDraw(Canvas c){super.onDraw(c);
      float x0=dp(24),w=getWidth()-dp(48),dY=dp(56),cY=dp(150),band=dp(64);
      // D scale (fixed)
      c.drawRoundRect(x0-dp(8),dY,x0+w+dp(8),dY+band,dp(12),dp(12),fillPaint(cardC()));
      c.drawRoundRect(x0-dp(8),dY,x0+w+dp(8),dY+band,dp(12),dp(12),paint(dark()?0xFF2A2E3A:0xFFE9EBF1,dp(1)));
      c.drawText("D",x0-dp(2),dY+dp(22),textPaint(PURPLE,13,true));
      for(int i=10;i<=100;i++){double v=i/10.0;float x=xFor(v,x0,w);
        float len=i%10==0?dp(26):i%5==0?dp(18):dp(11);
        c.drawLine(x,dY+band,x,dY+band-len,paint(inkC(),i%10==0?dp(2):dp(1)));
        if(i%10==0){Paint tp=textPaint(inkC(),13,true);tp.setTextAlign(Paint.Align.CENTER);
          c.drawText(String.valueOf(i/10),x,dY+dp(24),tp);}}
      // C scale (slides by log a)
      float off=(float)Math.log10(a)*w;
      c.drawRoundRect(x0-dp(8),cY,x0+w+dp(8),cY+band,dp(12),dp(12),fillPaint(dark()?0xFF312E4A:0xFFEEF2FF));
      c.drawRoundRect(x0-dp(8),cY,x0+w+dp(8),cY+band,dp(12),dp(12),paint(PURPLE,dp(1)));
      c.drawText("C",x0-dp(2),cY+dp(22),textPaint(PURPLE,13,true));
      for(int i=10;i<=100;i++){double v=i/10.0;float x=xFor(v,x0,w)+off;
        if(x<x0-dp(6)||x>x0+w+dp(6))continue;
        float len=i%10==0?dp(26):i%5==0?dp(18):dp(11);
        c.drawLine(x,cY,x,cY+len,paint(inkC(),i%10==0?dp(2):dp(1)));
        if(i%10==0){Paint tp=textPaint(inkC(),13,true);tp.setTextAlign(Paint.Align.CENTER);
          c.drawText(String.valueOf(i/10),x,cY+band-dp(12),tp);}}
      // cursor at a*b position on D (wrap decade)
      double prod=a*b;double shown=prod>=10?prod/10:prod;
      float cx=xFor(shown,x0,w);
      c.drawLine(cx,dY-dp(16),cx,cY+band+dp(16),paint(0xFFDC2626,dp(3)));
      c.drawCircle(cx,dY-dp(22),dp(12),fillPaint(0xFFDC2626));
      if(slideOut!=null)slideOut.setText(String.format(Locale.ENGLISH,
        "%.2f × %.2f = %.3f%s\nC স্কেলের 1 আছে D-এর %.2f-তে, cursor আছে %.2f-তে (C-তে %.2f)",
        a,b,prod,prod>=10?"  (দশক সরিয়ে পড়তে হয়)":"",a,shown,b));}
    public boolean onTouchEvent(MotionEvent e){
      float x0=dp(24),w=getWidth()-dp(48);
      if(e.getAction()==MotionEvent.ACTION_DOWN){drag=e.getY()>dp(140)?0:1;lastX=e.getX();}
      else if(e.getAction()==MotionEvent.ACTION_MOVE){
        float dx=e.getX()-lastX;lastX=e.getX();
        if(drag==0){a*=Math.pow(10,dx/w);a=Math.max(1,Math.min(9.99,a));}
        else{b*=Math.pow(10,dx/w);b=Math.max(1,Math.min(9.99,b));}
        invalidate();}
      else if(e.getAction()==MotionEvent.ACTION_UP)drag=-1;
      return true;}
  }
  void showSlideRule(){
    LinearLayout root=eduRoot("🎚️ স্লাইড রুল","নিচের C স্কেল টানলে প্রথম সংখ্যা, ওপরের লাল cursor টানলে দ্বিতীয় সংখ্যা বদলায়। গুণফল D স্কেলে পড়া যায়।");
    slideOut=tv("",16,NAVY,true);slideOut.setBackground(cardBg(cardC(),18));pad(slideOut,18,16,18,16);
    root.addView(slideOut,lp(-1,-2,18));
    SlideRuleView sv2=new SlideRuleView();root.addView(sv2,lp(-1,dp(280),10));
    root.addView(tv("কীভাবে কাজ করে: দুই স্কেলই log অনুযায়ী সাজানো, তাই দূরত্ব যোগ মানেই সংখ্যা গুণ। ভাগ করতে হলে উল্টো দিকে সরাতে হয়। ক্যালকুলেটরের আগে এভাবেই হিসাব হতো!",13,MUT,false),lp(-1,-2,14));
    eduDone();
  }

  TextView vernierOut;
  class VernierView extends View{
    double pos=23.4; // mm
    VernierView(){super(MainActivity.this);setContentDescription("ভার্নিয়ার স্কেল — চোয়াল টেনে মাপ বদলাও");}
    protected void onDraw(Canvas c){super.onDraw(c);
      float x0=dp(28),w=getWidth()-dp(56);float mmPx=w/85f;
      float mainY=dp(70),vernY=dp(168);
      // fixed jaw + main scale
      c.drawRoundRect(x0-dp(14),dp(26),x0+w+dp(6),mainY+dp(58),dp(12),dp(12),fillPaint(cardC()));
      c.drawRoundRect(x0-dp(14),dp(26),x0+w+dp(6),mainY+dp(58),dp(12),dp(12),paint(dark()?0xFF2A2E3A:0xFFE9EBF1,dp(1)));
      c.drawRect(x0-dp(14),dp(26),x0,mainY+dp(92),fillPaint(PURPLE));
      for(int mm=0;mm<=85;mm++){float x=x0+mm*mmPx;if(x>x0+w)break;
        float len=mm%10==0?dp(30):mm%5==0?dp(21):dp(13);
        c.drawLine(x,mainY+dp(58),x,mainY+dp(58)-len,paint(inkC(),mm%10==0?dp(2):dp(1)));
        if(mm%10==0){Paint tp=textPaint(inkC(),12,true);tp.setTextAlign(Paint.Align.CENTER);
          c.drawText(String.valueOf(mm/10),x,mainY+dp(20),tp);}}
      c.drawText("cm",x0+w-dp(30),mainY+dp(20),textPaint(mutC(),12,true));
      // sliding jaw + vernier (10 div = 9 mm)
      float jx=x0+(float)pos*mmPx;
      c.drawRoundRect(jx-dp(4),vernY-dp(34),jx+10*mmPx+dp(14),vernY+dp(58),dp(12),dp(12),fillPaint(dark()?0xFF312E4A:0xFFEEF2FF));
      c.drawRoundRect(jx-dp(4),vernY-dp(34),jx+10*mmPx+dp(14),vernY+dp(58),dp(12),dp(12),paint(PURPLE,dp(1)));
      c.drawRect(jx-dp(4),vernY-dp(68),jx+dp(4),vernY-dp(30),fillPaint(0xFFDC2626));
      int main=(int)Math.floor(pos);int vdiv=(int)Math.round((pos-main)*10);
      if(vdiv==10){main++;vdiv=0;}
      for(int i=0;i<=10;i++){float x=jx+i*0.9f*mmPx;
        float len=i%5==0?dp(26):dp(16);
        int col=i==vdiv?0xFFDC2626:inkC();
        c.drawLine(x,vernY-dp(34),x,vernY-dp(34)+len,paint(col,i==vdiv?dp(3):dp(1)));
        if(i%5==0){Paint tp=textPaint(col,12,true);tp.setTextAlign(Paint.Align.CENTER);
          c.drawText(String.valueOf(i),x,vernY+dp(30),tp);}}
      // object being measured
      c.drawRoundRect(x0,mainY+dp(66),jx,mainY+dp(92),dp(8),dp(8),fillPaint(0xFFF59E0B));
      if(vernierOut!=null)vernierOut.setText(String.format(Locale.ENGLISH,
        "পাঠ: %d mm + %d × 0.1 mm = %.1f mm  =  %.2f cm\nমূল স্কেল %d mm, ভার্নিয়ারের %d নম্বর দাগ মিলেছে (লাল)",
        main,vdiv,main+vdiv/10.0,(main+vdiv/10.0)/10,main,vdiv));}
    public boolean onTouchEvent(MotionEvent e){
      float x0=dp(28),w=getWidth()-dp(56);float mmPx=w/85f;
      pos=(e.getX()-x0)/mmPx;pos=Math.max(0,Math.min(80,pos));
      pos=Math.round(pos*10)/10.0;invalidate();return true;}
  }
  void showVernier(){
    LinearLayout root=eduRoot("🔩 ভার্নিয়ার স্কেল","হলুদ বস্তুটা চোয়ালের মাঝে আছে — পর্দায় আঙুল টেনে চোয়াল সরাও, পাঠ নিজে নিজে হিসাব হবে।");
    vernierOut=tv("",16,NAVY,true);vernierOut.setBackground(cardBg(cardC(),18));pad(vernierOut,18,16,18,16);
    root.addView(vernierOut,lp(-1,-2,18));
    VernierView vv=new VernierView();root.addView(vv,lp(-1,dp(300),10));
    root.addView(tv("নিয়ম: ভার্নিয়ারের ১০ ভাগ = মূল স্কেলের ৯ mm, তাই ধ্রুবক (least count) = 0.1 mm। মূল স্কেলের পূর্ণ mm + মিলে-যাওয়া ভার্নিয়ার দাগ × 0.1 mm।",13,MUT,false),lp(-1,-2,14));
    eduDone();
  }

  TextView protOut;
  class ProtractorView extends View{
    double angle=45;
    ProtractorView(){super(MainActivity.this);setContentDescription("চাঁদা — বাহু টেনে কোণ বদলাও");}
    protected void onDraw(Canvas c){super.onDraw(c);
      float cx=getWidth()/2f,cy=dp(300),r=Math.min(cx-dp(24),dp(270));
      c.drawArc(cx-r,cy-r,cx+r,cy+r,180,180,true,fillPaint(dark()?0xFF312E4A:0xFFEEF2FF));
      c.drawArc(cx-r,cy-r,cx+r,cy+r,180,180,false,paint(PURPLE,dp(2)));
      for(int deg=0;deg<=180;deg+=5){double rad=Math.toRadians(180-deg);
        float len=deg%30==0?dp(26):deg%10==0?dp(18):dp(10);
        float x1=cx+(float)Math.cos(rad)*r,y1=cy-(float)Math.sin(rad)*r;
        float x2=cx+(float)Math.cos(rad)*(r-len),y2=cy-(float)Math.sin(rad)*(r-len);
        c.drawLine(x1,y1,x2,y2,paint(inkC(),deg%30==0?dp(2):dp(1)));
        if(deg%30==0){Paint tp=textPaint(inkC(),12,true);tp.setTextAlign(Paint.Align.CENTER);
          float tx=cx+(float)Math.cos(rad)*(r-dp(44)),ty=cy-(float)Math.sin(rad)*(r-dp(44));
          c.drawText(String.valueOf(deg),tx,ty+dp(4),tp);}}
      c.drawLine(cx-r,cy,cx+r,cy,paint(inkC(),dp(2)));
      double rad=Math.toRadians(180-angle);
      float ax=cx+(float)Math.cos(rad)*r,ay=cy-(float)Math.sin(rad)*r;
      c.drawLine(cx,cy,ax,ay,paint(0xFFDC2626,dp(4)));
      c.drawCircle(ax,ay,dp(14),fillPaint(0xFFDC2626));
      c.drawCircle(cx,cy,dp(8),fillPaint(PURPLE));
      if(protOut!=null)protOut.setText(String.format(Locale.ENGLISH,"কোণ: %.0f°  (%s)  •  সম্পূরক কোণ %.0f°",
        angle,angle<90?"সূক্ষ্মকোণ":angle==90?"সমকোণ":angle<180?"স্থূলকোণ":"সরলকোণ",180-angle));}
    public boolean onTouchEvent(MotionEvent e){
      float cx=getWidth()/2f,cy=dp(300);
      double deg=Math.toDegrees(Math.atan2(cy-e.getY(),e.getX()-cx));
      if(deg<0)deg=e.getX()<cx?180:0;
      angle=Math.round(Math.max(0,Math.min(180,deg)));invalidate();return true;}
  }
  void showProtractor(){
    LinearLayout root=eduRoot("📐 চাঁদা / প্রট্র্যাক্টর","লাল বাহুটা টেনে কোণ বদলাও — ডিগ্রি নিজে নিজে দেখাবে।");
    protOut=tv("",17,NAVY,true);protOut.setBackground(cardBg(cardC(),18));pad(protOut,18,16,18,16);
    root.addView(protOut,lp(-1,-2,18));
    ProtractorView pv=new ProtractorView();root.addView(pv,lp(-1,dp(340),10));
    eduDone();
  }

  double molarMass(String formula)throws Exception{
    java.util.Map<String,Double> mass=new java.util.HashMap<>();
    for(String[] e:ELEMENTS)try{mass.put(e[1],Double.parseDouble(e[4]));}catch(Exception ex){}
    int[] pos={0};double v=parseFormula(formula.replace(" ",""),pos,mass);
    if(pos[0]<formula.replace(" ","").length())throw new Exception("trailing");
    return v;}
  double parseFormula(String f,int[] pos,java.util.Map<String,Double> mass)throws Exception{
    double total=0;
    while(pos[0]<f.length()){
      char c=f.charAt(pos[0]);
      if(c==')')break;
      if(c=='('){pos[0]++;double inner=parseFormula(f,pos,mass);
        if(pos[0]>=f.length()||f.charAt(pos[0])!=')')throw new Exception("paren");
        pos[0]++;total+=inner*formulaNum(f,pos);}
      else if(Character.isUpperCase(c)){int st=pos[0]++;
        if(pos[0]<f.length()&&Character.isLowerCase(f.charAt(pos[0])))pos[0]++;
        String sym=f.substring(st,pos[0]);
        Double m=mass.get(sym);if(m==null)throw new Exception("unknown "+sym);
        total+=m*formulaNum(f,pos);}
      else throw new Exception("bad");}
    return total;}
  int formulaNum(String f,int[] pos){int st=pos[0];
    while(pos[0]<f.length()&&Character.isDigit(f.charAt(pos[0])))pos[0]++;
    return st==pos[0]?1:Integer.parseInt(f.substring(st,pos[0]));}
  EditText chemInput(LinearLayout root,String hint,String value){
    EditText e=new EditText(this);e.setHint(hint);e.setText(value);
    e.setBackground(cardBg(cardC(),16));e.setTextColor(inkC());e.setHintTextColor(mutC());
    e.setTextSize(16);pad(e,16,13,16,13);root.addView(e,lp(-1,-2,10));return e;}
  void showChemTools(){
    LinearLayout root=eduRoot("⚗️ রসায়নের টুল","মোলার ভর, pH, লঘুকরণ আর মোল — হিসাব এক জায়গায়।");
    section(root,"মোলার ভর","সংকেত লিখুন — যেমন H2SO4, Ca(OH)2, C6H12O6");
    EditText fIn=chemInput(root,"যেমন: H2SO4","H2SO4");
    TextView fOut=tv("",16,NAVY,true);fOut.setBackground(cardBg(cardC(),16));pad(fOut,16,14,16,14);
    root.addView(fOut,lp(-1,-2,10));
    Button fBtn=btn("মোলার ভর বের করো",PURPLE,Color.WHITE);root.addView(fBtn,lp(-1,dp(52),10));
    fBtn.setOnClickListener(v->{try{double m=molarMass(fIn.getText().toString());
        fOut.setText(String.format(Locale.ENGLISH,"%s-এর মোলার ভর = %.2f g/mol",fIn.getText().toString().trim(),m));
      }catch(Exception e){fOut.setText("সংকেতটা বোঝা গেল না — বড় হাতের অক্ষর দিয়ে মৌলের প্রতীক লিখুন, যেমন NaCl");}});
    section(root,"pH হিসাব","[H⁺] ঘনমাত্রা (mol/L) দিলে pH ও pOH");
    EditText hIn=chemInput(root,"যেমন: 0.001 বা 1e-3","0.001");
    TextView hOut=tv("",16,NAVY,true);hOut.setBackground(cardBg(cardC(),16));pad(hOut,16,14,16,14);
    root.addView(hOut,lp(-1,-2,10));
    Button hBtn=btn("pH বের করো",PURPLE,Color.WHITE);root.addView(hBtn,lp(-1,dp(52),10));
    hBtn.setOnClickListener(v->{try{double h=Double.parseDouble(hIn.getText().toString().trim());
        if(h<=0)throw new Exception("neg");
        double ph=-Math.log10(h);
        hOut.setText(String.format(Locale.ENGLISH,"pH = %.2f  •  pOH = %.2f  •  %s",ph,14-ph,
          ph<7?"অ্যাসিডিক":ph>7?"ক্ষারীয়":"নিরপেক্ষ"));
      }catch(Exception e){hOut.setText("ঘনমাত্রা সংখ্যায় লিখুন — যেমন 0.001");}});
    section(root,"লঘুকরণ (M₁V₁ = M₂V₂)","M1, V1 আর M2 দিলে V2 বের হবে");
    EditText m1=chemInput(root,"M1 (mol/L) — যেমন 2","2");
    EditText v1=chemInput(root,"V1 (mL) — যেমন 50","50");
    EditText m2=chemInput(root,"M2 (mol/L) — যেমন 0.5","0.5");
    TextView dOut=tv("",16,NAVY,true);dOut.setBackground(cardBg(cardC(),16));pad(dOut,16,14,16,14);
    root.addView(dOut,lp(-1,-2,10));
    Button dBtn=btn("V2 বের করো",PURPLE,Color.WHITE);root.addView(dBtn,lp(-1,dp(52),10));
    dBtn.setOnClickListener(v->{try{
        double a=Double.parseDouble(m1.getText().toString()),b=Double.parseDouble(v1.getText().toString()),
               c2=Double.parseDouble(m2.getText().toString());
        if(c2<=0)throw new Exception("neg");
        dOut.setText(String.format(Locale.ENGLISH,"V2 = %.2f mL  (পানি যোগ করতে হবে %.2f mL)",a*b/c2,a*b/c2-b));
      }catch(Exception e){dOut.setText("তিনটা ঘরেই সংখ্যা লিখুন");}});
    section(root,"মোল হিসাব","ভর (g) আর মোলার ভর (g/mol) দিলে মোল সংখ্যা");
    EditText massIn=chemInput(root,"ভর (g) — যেমন 18","18");
    EditText mmIn=chemInput(root,"মোলার ভর (g/mol) — যেমন 18 (পানি)","18");
    TextView moleOut=tv("",16,NAVY,true);moleOut.setBackground(cardBg(cardC(),16));pad(moleOut,16,14,16,14);
    root.addView(moleOut,lp(-1,-2,10));
    Button moleBtn=btn("মোল বের করো",PURPLE,Color.WHITE);root.addView(moleBtn,lp(-1,dp(52),10));
    moleBtn.setOnClickListener(v->{try{
        double g=Double.parseDouble(massIn.getText().toString()),mm=Double.parseDouble(mmIn.getText().toString());
        if(mm<=0)throw new Exception("neg");
        moleOut.setText(String.format(Locale.ENGLISH,"মোল = %.4f mol  •  অণু ≈ %.3g টি",g/mm,g/mm*6.022e23));
      }catch(Exception e){moleOut.setText("ভর আর মোলার ভর সংখ্যায় লিখুন");}});
    eduDone();
  }

  void showPeriodic(){
    LinearLayout root=eduRoot("🧪 পর্যায় সারণি","নাম, প্রতীক বা পারমাণবিক সংখ্যা দিয়ে খুঁজুন। কার্ডে চাপ দিলে তথ্য কপি হবে।");
    EditText search=new EditText(this);search.setHint("🔍  যেমন: Na, সোডিয়াম, 11");search.setText(periodicQuery);
    search.setBackground(cardBg(cardC(),18));search.setTextColor(inkC());search.setHintTextColor(mutC());
    search.setTextSize(15);search.setSingleLine(true);pad(search,16,14,16,14);
    root.addView(search,lp(-1,-2,16));
    LinearLayout list=col();root.addView(list);
    Runnable render=()->{list.removeAllViews();
      String q=periodicQuery.trim().toLowerCase(Locale.ROOT);int shown=0;
      java.util.List<View> tiles=new ArrayList<>();
      for(String[] e:ELEMENTS){
        String hay=(e[0]+" "+e[1]+" "+e[2]+" "+e[3]).toLowerCase(Locale.ROOT);
        if(!q.isEmpty()&&!hay.contains(q))continue;
        shown++;
        LinearLayout card=col();card.setBackground(cardBg(cardC(),18));pad(card,16,14,16,14);card.setElevation(dp(1));
        LinearLayout top=row();card.addView(top);
        TextView sym=tv(e[1],22,PURPLE,true);top.addView(sym,new LinearLayout.LayoutParams(0,-2,1));
        top.addView(tv(e[0],13,MUT,true));
        card.addView(tv(e[3],15,NAVY,true),lp(-1,-2,6));
        card.addView(tv(e[2]+"  •  "+e[4]+" u",12,MUT,false),lp(-1,-2,2));
        card.setContentDescription(e[3]+" কপি করো");
        card.setOnClickListener(v->{try{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
          cm.setPrimaryClip(android.content.ClipData.newPlainText("element",
            e[3]+" ("+e[1]+") — পারমাণবিক সংখ্যা "+e[0]+", পারমাণবিক ভর "+e[4]+" u"));
          toast(e[3]+" কপি হয়েছে ✓");}catch(Exception ex){}});
        tiles.add(card);}
      if(shown==0)list.addView(tv("এই খোঁজে কোনো মৌল পাওয়া যায়নি।",14,MUT,false),lp(-1,-2,16));
      else{list.addView(tv(shown+"টা মৌল",13,MUT,true),lp(-1,-2,4));addTiles(list,tiles);}};
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){periodicQuery=a.toString();render.run();}
      public void afterTextChanged(Editable a){}});
    render.run();
    eduDone();
  }

  // ---------- v3.3.0 local: GPA calculator + periodic table ----------
  String gpaMarks="", gpaFourth="", periodicQuery="";
  double gradePoint(double m){return m>=80?5:m>=70?4:m>=60?3.5:m>=50?3:m>=40?2:m>=33?1:0;}
  String gradeName(double m){return m>=80?"A+":m>=70?"A":m>=60?"A−":m>=50?"B":m>=40?"C":m>=33?"D":"F";}
  static final String[][] ELEMENTS={
   {"1","H","Hydrogen","হাইড্রোজেন","1.008"},{"2","He","Helium","হিলিয়াম","4.003"},{"3","Li","Lithium","লিথিয়াম","6.94"},
   {"4","Be","Beryllium","বেরিলিয়াম","9.012"},{"5","B","Boron","বোরন","10.81"},{"6","C","Carbon","কার্বন","12.011"},
   {"7","N","Nitrogen","নাইট্রোজেন","14.007"},{"8","O","Oxygen","অক্সিজেন","15.999"},{"9","F","Fluorine","ফ্লোরিন","18.998"},
   {"10","Ne","Neon","নিয়ন","20.180"},{"11","Na","Sodium","সোডিয়াম","22.990"},{"12","Mg","Magnesium","ম্যাগনেসিয়াম","24.305"},
   {"13","Al","Aluminium","অ্যালুমিনিয়াম","26.982"},{"14","Si","Silicon","সিলিকন","28.085"},{"15","P","Phosphorus","ফসফরাস","30.974"},
   {"16","S","Sulfur","সালফার","32.06"},{"17","Cl","Chlorine","ক্লোরিন","35.45"},{"18","Ar","Argon","আর্গন","39.948"},
   {"19","K","Potassium","পটাশিয়াম","39.098"},{"20","Ca","Calcium","ক্যালসিয়াম","40.078"},{"21","Sc","Scandium","স্ক্যান্ডিয়াম","44.956"},
   {"22","Ti","Titanium","টাইটানিয়াম","47.867"},{"23","V","Vanadium","ভ্যানাডিয়াম","50.942"},{"24","Cr","Chromium","ক্রোমিয়াম","51.996"},
   {"25","Mn","Manganese","ম্যাঙ্গানিজ","54.938"},{"26","Fe","Iron","আয়রন (লোহা)","55.845"},{"27","Co","Cobalt","কোবাল্ট","58.933"},
   {"28","Ni","Nickel","নিকেল","58.693"},{"29","Cu","Copper","কপার (তামা)","63.546"},{"30","Zn","Zinc","জিঙ্ক (দস্তা)","65.38"},
   {"31","Ga","Gallium","গ্যালিয়াম","69.723"},{"32","Ge","Germanium","জার্মেনিয়াম","72.630"},{"33","As","Arsenic","আর্সেনিক","74.922"},
   {"34","Se","Selenium","সেলেনিয়াম","78.971"},{"35","Br","Bromine","ব্রোমিন","79.904"},{"36","Kr","Krypton","ক্রিপ্টন","83.798"},
   {"47","Ag","Silver","সিলভার (রুপা)","107.87"},{"50","Sn","Tin","টিন","118.71"},{"53","I","Iodine","আয়োডিন","126.90"},
   {"56","Ba","Barium","বেরিয়াম","137.33"},{"79","Au","Gold","গোল্ড (সোনা)","196.97"},{"80","Hg","Mercury","মার্কারি (পারদ)","200.59"},
   {"82","Pb","Lead","লেড (সিসা)","207.2"},{"92","U","Uranium","ইউরেনিয়াম","238.03"}};
  void showGpaPeriodic(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🎓 GPA হিসাব",22,NAVY,true));
    root.addView(tv("SSC/HSC-র নিয়মে: ৮০+ A+ (5.00), ৭০+ A (4.00), ৬০+ A− (3.50), ৫০+ B (3.00), ৪০+ C (2.00), ৩৩+ D (1.00), ৩৩-এর কম F। ৪র্থ বিষয়ে 2.00-এর বেশি পয়েন্টটুকু বোনাস হিসেবে যোগ হয়, GPA সর্বোচ্চ 5.00।",13,MUT,false),lp(-1,-2,10));
    EditText marks=new EditText(this);marks.setHint("মূল বিষয়গুলোর নম্বর কমা দিয়ে — যেমন: 85, 78, 92, 66, 74, 81");
    marks.setText(gpaMarks);marks.setBackground(cardBg(cardC(),14));marks.setTextColor(inkC());
    marks.setHintTextColor(mutC());marks.setTextSize(15);pad(marks,16,12,16,12);
    root.addView(marks,lp(-1,-2,14));
    EditText fourth=new EditText(this);fourth.setHint("৪র্থ বিষয়ের নম্বর (না থাকলে খালি রাখো) — যেমন: 88");
    fourth.setText(gpaFourth);fourth.setBackground(cardBg(cardC(),14));fourth.setTextColor(inkC());
    fourth.setHintTextColor(mutC());fourth.setTextSize(15);pad(fourth,16,12,16,12);
    root.addView(fourth,lp(-1,-2,10));
    TextView result=tv("",15,NAVY,true);root.addView(result,lp(-1,-2,12));
    Button calc=btn("🧮 GPA হিসাব করো",PURPLE,Color.WHITE);
    root.addView(calc,lp(-1,dp(52),12));
    calc.setOnClickListener(v->{
      gpaMarks=marks.getText().toString();gpaFourth=fourth.getText().toString();
      try{
        String[] parts=gpaMarks.replace('।',',').split("[,\\s]+");
        double sum=0;int n=0;boolean fail=false;StringBuilder lines=new StringBuilder();
        for(String t:parts){if(t.trim().isEmpty())continue;
          double m=Double.parseDouble(t.trim());
          if(m<0||m>100)throw new Exception("range");
          n++;sum+=gradePoint(m);if(m<33)fail=true;
          lines.append("• ").append((int)m).append(" → ").append(gradeName(m))
               .append(" (").append(String.format(Locale.ROOT,"%.2f",gradePoint(m))).append(")\n");}
        if(n==0){result.setText("আগে মূল বিষয়গুলোর নম্বর লেখো।");return;}
        double bonus=0;String fLine="";
        if(!gpaFourth.trim().isEmpty()){
          double fm=Double.parseDouble(gpaFourth.trim());
          if(fm<0||fm>100)throw new Exception("range");
          bonus=Math.max(0,gradePoint(fm)-2);
          fLine="৪র্থ বিষয়: "+(int)fm+" → "+gradeName(fm)+" (বোনাস +"+String.format(Locale.ROOT,"%.2f",bonus)+")\n";}
        double gpa=Math.min(5.0,(sum+bonus)/n);
        result.setText(lines.toString()+fLine+"\n"+(fail?"⚠️ মূল বিষয়ে F আছে — বোর্ডের নিয়মে ফলাফল অকৃতকার্য ধরা হয়, তবু হিসাবটা দেখানো হলো।\n":"")
          +"🎓 তোমার GPA: "+String.format(Locale.ROOT,"%.2f",gpa)+"  ("+n+"টা মূল বিষয়)");
      }catch(Exception e){result.setText("নম্বর ঠিকমতো লেখো — প্রতিটা ০ থেকে ১০০-এর মধ্যে, কমা দিয়ে আলাদা করে।");}
    });
    root.addView(tv("⚛️ পর্যায় সারণি (দরকারি মৌল)",20,NAVY,true),lp(-1,-2,24));
    root.addView(tv("নাম, প্রতীক বা পারমাণবিক সংখ্যা দিয়ে খুঁজো। কার্ডে চাপ দিলে তথ্য কপি হবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍  যেমন: Fe, লোহা, 26, Oxygen");
    search.setText(periodicQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    LinearLayout listBox=col();root.addView(listBox,lp(-1,-2,4));
    Runnable render=()->{listBox.removeAllViews();int shown=0;
      String q=periodicQuery.trim().toLowerCase(Locale.ROOT);
      for(String[] e:ELEMENTS){
        String hay=(e[0]+" "+e[1]+" "+e[2]+" "+e[3]).toLowerCase(Locale.ROOT);
        if(!q.isEmpty()&&!hay.contains(q))continue;shown++;
        LinearLayout card=row();card.setBackground(cardBg(cardC(),16));pad(card,16,12,16,12);
        TextView sym=tv(e[1],22,PURPLE,true);sym.setMinWidth(dp(64));card.addView(sym);
        LinearLayout info=col();card.addView(info,new LinearLayout.LayoutParams(0,-2,1));
        info.addView(tv(e[2]+"  •  "+e[3],15,NAVY,true));
        info.addView(tv("পারমাণবিক সংখ্যা "+e[0]+"  •  পারমাণবিক ভর "+e[4],12,MUT,false),lp(-1,-2,3));
        listBox.addView(card,lp(-1,-2,8));
        card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(ClipData.newPlainText("element",e[1]+" — "+e[2]+" ("+e[3]+"), পারমাণবিক সংখ্যা "+e[0]+", ভর "+e[4]));toast("মৌলের তথ্য কপি হয়েছে ✓");});}
      if(shown==0)listBox.addView(tv("কিছু পাওয়া যায়নি — অন্য নামে খুঁজে দেখো।",14,MUT,false),lp(-1,-2,10));};
    render.run();
    search.addTextChangedListener(new TextWatcher(){
      public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){periodicQuery=a.toString();render.run();}
      public void afterTextChanged(Editable a){}});
    setContentView(sv);
  }
  void showInfo(){
    new AlertDialog.Builder(this).setTitle("নোটখাতা v8.4.0 — কীভাবে কাজ করে")
      .setMessage("• 🎓 প্রথমে level বাছতে হয় (প্রাথমিক/JSC/SSC/HSC/বিশ্ববিদ্যালয়/চাকরি) — ভেতরের বিষয় সেই অনুযায়ী সাজানো থাকে, হোম থেকে যেকোনো সময় বদলানো যায়, নোট মুছে যায় না\n"
        +"• নোট সাজানো থাকে: বই › বিষয় › টপিক\n"
        +"• টাইপ করে, ছবি তুলে বা গ্যালারি থেকে নোট রাখা যায়\n"
        +"• নোট ফোনেই সেভ থাকে — internet ছাড়াও পড়া যায়\n"
        +"• শেয়ার লিংক বানালে নোটটা compress করে ফ্রি cloud-এ ওঠে, লিংক পাঠালে অন্যরা দেখতে পায়\n"
        +"• নিজের Google Drive-এও রাখা যায় (15 GB ফ্রি)\n"
        +"• এক নোটে অনেক পৃষ্ঠা, বিষয় অনুযায়ী filter, dark mode (🌙) আর revision reminder আছে\n"
        +"• 🏷️ tag, ⭐ প্রিয় নোট আর 📊 পড়ার হিসাব আছে\n"
        +"• 🃏 Flashcard, ❓ Quiz, 🔥 streak আর home screen widget আছে\n"
        +"• ⏱️ Focus timer, পড়ার plan, exam countdown, ▶️ যেখানে ছেড়েছিলে, ✅ শেখা-অবস্থা আছে\n"
        +"• 🏆 প্রতিদিনের পড়ার লক্ষ্য, badge আর বিষয় অনুযায়ী শেখার অগ্রগতি আছে\n"
        +"• ছবি দেখার সময় ‹ আগের / পরের › দিয়ে পৃষ্ঠা বদলানো যায় (edit নিজে সেভ হয়); বোর্ডে 🖍️ হাইলাইট, 📏 সোজা লাইন, 🔤 লেখা বসানো যায়\n"
        +"• 🔤 OCR: ছবি Google Lens/Drive-এ পাঠিয়ে লেখা কপি করে নোটে বসানো যায় (বাংলা OCR ফোনের ভেতরে এখনো সম্ভব নয়, তাই এই পথ)\n"
        +"• 🧩 নোট বানানোর সময় তৈরি ছক (সূত্র/সংজ্ঞা/MCQ ভুল/অধ্যায় সারাংশ) বসানো যায়; 🔊 নোট শুনে পড়া যায় (ফোনে বাংলা voice থাকলে)\n"
        +"• 🎯 আজকের পড়া: due revision + শিখছি/প্রিয় + অনেকদিন না-পড়া নোট এক queue-তে; revision শেষ করলে পরেরটা নিজে নিজে ১→৩→৭→১৫→৩০→৬০ দিন পর সেট হয় (spaced repetition)\n"
        +"• 💾 Backup না নিলে বা ৭ দিনের বেশি পুরোনো হলে হোমে সতর্কতা দেখায়\n"
        +"• ⚡ দ্রুত নোট: হোম থেকে শিরোনাম+লেখা দিলেই সেভ; নোট খুললে 🔗 সম্পর্কিত নোট (একই টপিক/বিষয়/tag) আর তৈরি/বদল/পড়ার তারিখ দেখায়\n"
        +"• 📥 .txt/.md লেখা ফাইল থেকে নোট আনা যায়; 📤 সব নোট এক লেখা ফাইলে পাঠানো যায়; 📊 হিসাব থেকে সাপ্তাহিক report পাঠানো যায়\n"
        +"• 🗄️ Archive: পুরোনো নোট আলাদা রাখা যায়, হোম পরিষ্কার থাকে; 📖 পড়ার মোড: কাগজের রঙে বড় লেখা, screen জেগে থাকে\n"
        +"• 🧠 মুখস্থ পরীক্ষা: নোট খুলে নোট না দেখে মনে করে লিখলে মূল শব্দ মিলিয়ে score ও বাদ-পড়া শব্দ দেখায় (সেরা score মনে থাকে)\n"
        +"• 📅 পড়ার ক্যালেন্ডার: শেষ ৩৫ দিনের পড়া রঙে দেখা যায়; 🔔 প্রতিদিন একই সময়ে পড়ার reminder চালু করা যায়\n"
        +"• 🎨 রঙের label: নোটে লাল/কমলা/সবুজ/নীল/বেগুনি label দিয়ে হোমে রং অনুযায়ী filter করা যায় (কার্ডে চেপে ধরে বা নোট খুলে label দাও)\n"
        +"• নোট কার্ডে চেপে ধরে রাখলে (long-press) Pin/প্রিয়/বদলাও/কপি/Trash — দ্রুত কাজ করা যায়; নোট সেভ এখন সুরক্ষিত (হঠাৎ ফোন বন্ধ হলেও আগের কপি থেকে ফিরে আসে)\n\n"
        +"• 📕 PDF থেকে নোট: PDF ফাইল বেছে নিলেই প্রতিটা পৃষ্ঠা নোটের পৃষ্ঠা হয়ে যায় (একবারে সর্বোচ্চ ৩০ পৃষ্ঠা); zoom/edit/লেখা-স্পষ্ট সব চলবে\n"
        +"• 🧮 সূত্রের খাতা: HSC গণিত/পদার্থ/রসায়ন/ICT-র সূত্র এক জায়গায় — খোঁজা, কপি আর নোটে সেভ করা যায়; সঙ্গে একক রূপান্তর (km/m, kg/lb, °C/°F…)\n"
        +"• 📝 মক পরীক্ষা: নিজের নোট থেকে প্রশ্ন, সময় ধরে (২৫/৬০/১২০/১৮০ মিনিট) খাতায় লেখার অনুশীলন, শেষে কয়টা শেষ হলো হিসাব থাকে; সঙ্গে 🧮 বৈজ্ঞানিক ক্যালকুলেটর (sin/cos/tan ডিগ্রিতে, log, sqrt, pi…)\n"
        +"• 🗓️ ক্লাস রুটিন ও হোমওয়ার্ক: সপ্তাহের রুটিন দিন অনুযায়ী সাজানো (আজকের দিন আলাদা রঙে), হোমওয়ার্ক জমার তারিখসহ — মেয়াদ পেরোলে লাল দেখায়\n"
        +"• 🔤 English শব্দভাণ্ডার: HSC-র দরকারি শব্দের বাংলা অর্থ, synonym/antonym ও উদাহরণ — খোঁজা, কপি, নোটে সেভ আর এলোমেলো শব্দে নিজেকে যাচাই করা যায়\n"
        +"• 🎓 GPA হিসাব: মূল বিষয়ের নম্বর কমা দিয়ে লিখলেই SSC/HSC নিয়মে GPA (৪র্থ বিষয়ের বোনাসসহ); সঙ্গে ⚛️ পর্যায় সারণি — মৌল খুঁজে তথ্য কপি করা যায়\n"
        +"• 📚 HSC অধ্যায় checklist: বিষয় অনুযায়ী অধ্যায় শেষ হলে টিক দাও — মোট অগ্রগতি শতাংশে দেখায়, টিক ফোনে মনে থাকে\n"
        +"• 🧯 ভুলের খাতা: পরীক্ষা/অনুশীলনে কোথায়, কেন ভুল হলো আর সঠিক পদ্ধতি লিখে রাখো — বাকি/ঠিক-হয়ে-গেছে আলাদা দেখা, কারণ অনুযায়ী হিসাব, চাইলে নোটে সেভ করা যায়\n"
        +"• 💻 ICT টুল: binary/octal/decimal/hexadecimal রূপান্তর, 8-bit 2's complement আর AND/OR/NOT/NAND/NOR/XOR/XNOR গেটের truth table — ফল কপি ও নোটে সেভ করা যায়\n"
        +"• 📖 বাংলা ব্যাকরণ: ধ্বনি-বর্ণ, শব্দ, সমাস, কারক, সন্ধি, উপসর্গ, প্রত্যয় ও বাক্যের quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🧬 জীববিজ্ঞান: কোষ, জিনতত্ত্ব, মানবদেহ, উদ্ভিদ ও পরিবেশের quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• ⚗️ রসায়ন: মোল, দ্রবণ, pH, জারণ-বিজারণ ও জৈব রসায়নের quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🚀 পদার্থবিজ্ঞান: ভেক্টর, নিউটনীয় বলবিদ্যা, শক্তি, তড়িৎ, আলো ও আধুনিক পদার্থের quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 📐 উচ্চতর গণিত: ম্যাট্রিক্স, সরলরেখা, ত্রিকোণমিতি, অন্তরীকরণ, যোগজীকরণ ও জটিল সংখ্যার quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🌐 ICT: নেটওয়ার্ক, সংখ্যা পদ্ধতি, HTML, C প্রোগ্রামিং ও ডাটাবেসের quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• ✍️ English Grammar: Tense, Voice, Narration, Right form of verbs, Preposition, Article, Modifier ও Writing-এর quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 📚 বাংলা সাহিত্য: গদ্য, কবিতা, লালসালু উপন্যাস ও সিরাজউদ্দৌলা নাটকের quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🌍 সাধারণ জ্ঞান: বাংলাদেশের ইতিহাস, সংবিধান, ভূগোল, অর্থনীতি আর বিশ্বের দেশ, সংস্থা ও বিজ্ঞান-প্রযুক্তির quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায় (সাম্প্রতিক তথ্য বদলাতে পারে, হালনাগাদ সূত্রে মিলিয়ে নাও)\n"
        +"• 🗺️ ভূগোল ও পরিবেশ: পৃথিবীর গঠন, জলবায়ু, নদী, বাংলাদেশের ভূপ্রকৃতি, দুর্যোগ ও GIS-এর quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 💹 অর্থনীতি: চাহিদা-জোগান, বাজার, GDP, মুদ্রাস্ফীতি, ব্যাংক, বাজেট ও আন্তর্জাতিক বাণিজ্যের quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🏛️ পৌরনীতি ও সুশাসন: রাষ্ট্র, নাগরিক, সংবিধান, সরকার, নির্বাচন, স্থানীয় সরকার ও মৌলিক অধিকারের quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🏺 ইতিহাস: প্রাচীন বাংলা, ব্রিটিশ শাসন, ভাষা আন্দোলন, মুক্তিযুদ্ধ ও স্বাধীন বাংলাদেশের quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🧠 যুক্তিবিদ্যা: যুক্তি, পদ, অনুমান, আরোহ ও প্রতীকী যুক্তির quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🧾 হিসাববিজ্ঞান: হিসাব সমীকরণ, ডেবিট-ক্রেডিট, জাবেদা-খতিয়ান, রেওয়ামিল, অবচয় ও আর্থিক বিবরণীর quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 💼 ব্যবসায় সংগঠন ও ব্যবস্থাপনা: ব্যবসায়ের ধরন, উদ্যোক্তা, কোম্পানি গঠন, পরিকল্পনা, নেতৃত্ব ও প্রেষণার quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🏦 ফিন্যান্স, ব্যাংকিং ও বীমা: অর্থের সময়মূল্য, NPV-IRR, ব্যাংক আমানত-ঋণ, বাংলাদেশ ব্যাংক, শেয়ার বাজার ও বীমার quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 📣 বিপণন: বিপণন মিশ্রণ (4P), পণ্যের জীবনচক্র, মূল্য নির্ধারণ, বণ্টন প্রণালি, বিজ্ঞাপন-বিক্রয় প্রসার, ভোক্তা আচরণ ও বাজার বিভাজনের quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🧩 মনোবিজ্ঞান: মস্তিষ্ক ও আচরণ, শিখন, স্মৃতি, বুদ্ধি, ব্যক্তিত্ব, প্রেষণা, আবেগ ও মানসিক স্বাস্থ্যের quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 👥 সমাজবিজ্ঞান: সমাজ ও সংস্কৃতি, সামাজিকীকরণ, পরিবার, স্তরবিন্যাস, বিচ্যুতি ও সামাজিক পরিবর্তনের quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🕌 ইসলাম শিক্ষা: ঈমান ও ইসলামের ভিত্তি, কুরআন-হাদিস, নামাজ-রোজা-জাকাত-হজ, আখলাক ও নবী-রাসূলদের জীবনীর quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🤝 সমাজকর্ম: ব্যক্তি-দল-সমষ্টি পদ্ধতি, দারিদ্র্য-বেকারত্ব-মাদক-বাল্যবিবাহ, শিশু-নারী কল্যাণ, সামাজিক নিরাপত্তা ও ক্ষুদ্রঋণের quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🌾 কৃষি শিক্ষা: মাটি ও সার, ধান-গম-ভুট্টাসহ ফসল, সেচ, বালাই ব্যবস্থাপনা, পশু-মাছের খামার ও কৃষি অর্থনীতির quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🏠 গার্হস্থ্য বিজ্ঞান: খাদ্য ও পুষ্টি, শিশু বিকাশ, বস্ত্র-পোশাক, গৃহ ব্যবস্থাপনা ও পারিবারিক স্বাস্থ্যের quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 📊 পরিসংখ্যান: কেন্দ্রীয় প্রবণতা, বিস্তার, সম্ভাবনা, দ্বিপদ-পয়সন-পরিমিত বিন্যাস, সহসম্বন্ধ ও নমুনায়নের quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🏃 শারীরিক শিক্ষা ও ক্রীড়া: সক্ষমতা, ব্যায়াম ও পুষ্টি, খেলার নিয়ম, প্রশিক্ষণ, আঘাতের প্রাথমিক চিকিৎসা ও ক্রীড়া নৈতিকতার quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 🕌 আরবি শিক্ষা: বর্ণ ও উচ্চারণ, শব্দ ও ব্যাকরণ, বাক্য গঠন, সাহিত্য ও দৈনন্দিন আরবির quick revision — খোঁজা, কপি, নোটে সেভ আর এলোমেলো প্রশ্নে নিজেকে যাচাই করা যায়\n"
        +"• 📚 Revision Library: সব বিষয়ের quick revision ও পড়ার সরঞ্জাম এক জায়গায় — নাম/বিষয় দিয়ে খোঁজা, category filter, ⭐ প্রিয় মডিউল আর সাম্প্রতিক খোলা মডিউল মনে থাকে\n"
        +"• 🔎 সব খুঁজুন: এক search-এ নিজের নোট (শিরোনাম/বই/বিষয়/টপিক/tag/লেখা/OCR) আর সব পড়ার মডিউল একসাথে পাওয়া যায়; সাম্প্রতিক খোঁজাও মনে থাকে\n"
        +"• 🎲 এলোমেলো revision: due, কঠিন, গুরুত্বপূর্ণ ও অনেকদিন না-পড়া নোটকে বেশি সুযোগ দিয়ে একটা নোট আর একটা পড়ার মডিউল সাজিয়ে দেয়; আজ কয়টা এলোমেলো revision খুললে তাও মনে থাকে\n"
        +"• 🧭 পরীক্ষার প্রস্তুতি: বাকি অধ্যায়, বাকি ভুল, due revision আর কঠিন/গুরুত্বপূর্ণ নোট মিলিয়ে দিন অনুযায়ী revision plan বানানো যায় — plan নোটে সেভ বা কপি করা যায়; সঙ্গে পরীক্ষার হলের checklist\n"
        +"• 🗓️ সাপ্তাহিক পড়ার লক্ষ্য: ডায়েরিতে লেখা মিনিট থেকে এই সপ্তাহের (সোম–রবি) অগ্রগতি, বাকি দিনে প্রতিদিন কত মিনিট লাগবে আর শেষ ৭ দিনের হিসাব দেখায়\n"
        +"• 📈 মাসিক পড়ার report: শেষ ৩০ দিনের মোট মিনিট, সক্রিয় দিন, সবচেয়ে লম্বা ধারাবাহিকতা, বিষয় অনুযায়ী হিসাব ও ৩০ দিনের রঙিন ছক — report কপি, পাঠানো বা নোটে সেভ করা যায়\n"
        +"• 🩺 নোটের স্বাস্থ্য পরীক্ষা: হারানো ছবির পৃষ্ঠা, খালি/ডুপ্লিকেট/অসম্পূর্ণ নোট, tag ছাড়া ও অনেকদিন না-পড়া নোট, পুরোনো backup আর কোনো নোটে না-থাকা ছবির ফাইল একসাথে যাচাই — সমস্যার নোটে চাপ দিলেই খোলে, হারানো পৃষ্ঠার উল্লেখ ও অপ্রয়োজনীয় ফাইল নিশ্চিত করে পরিষ্কার করা যায়\n"
        +"• 🎤 মৌখিক পরীক্ষা: বিষয় বেছে সবচেয়ে দরকারি ১০টা নোট থেকে একটা করে প্রশ্ন — মুখে উত্তর বলে মূল লাইন মিলিয়ে নিজেকে ২/১/০ নম্বর দাও; শেষে score, সেরা score মনে থাকে, দুর্বল নোটে আগামীকালের reminder বসে, ফলাফল কপি বা নোটে সেভ করা যায়\n"
        +"• ✒️ CQ লেখার অনুশীলন: বিষয় বেছে দরকারি ৬টা নোট থেকে একটা করে উদ্দীপক-ভিত্তিক লেখা — ক (জ্ঞান ১) খ (অনুধাবন ২) গ (প্রয়োগ ৩) ঘ (উচ্চতর দক্ষতা ৪) checklist ধরে খসড়া লেখো, খসড়া ফোনে সেভ থাকে, checklist থেকেই ১০-এ নম্বর, দুর্বল নোটে আগামীকালের reminder বসে\n"
        +"• 🎯 লক্ষ্য অনুশীলন: বিষয় বেছে সবচেয়ে দরকারি ৮টা নোটের session — উত্তর লুকানো থাকে, জানি/জানি না দিলে শেষে ফলাফল সেভ হয়; জানি না নোটে আগামীকালের reminder ও শিখছি অবস্থা, জানি নোটে spaced revision তারিখ বসে, বিষয় অনুযায়ী সেরা score মনে থাকে\n"
        +"• 📄 এক পৃষ্ঠার সারাংশ: বিষয় বেছে সবচেয়ে দরকারি নোটগুলোর মূল লাইন এক পৃষ্ঠায় সাজিয়ে দেয় — যেটা লাগবে না বাদ দেওয়া যায়, সারাংশ কপি বা নোটে সেভ করা যায়\n"
        +"• ✍️ অনুশীলনী প্রশ্নপত্র: সবচেয়ে দরকারি নোট থেকে প্রশ্ন সাজিয়ে দেয় — আগে না দেখে উত্তর বলো/লেখো, তারপর উত্তর দেখো; পারলাম/পারলাম না হিসাব থাকে, প্রশ্নপত্র কপি বা নোটে সেভ করা যায়\n"
        +"• 🏃 ৭ দিনের revision sprint: due, শিখছি, প্রিয়/গুরুত্বপূর্ণ ও অনেকদিন না-পড়া নোট গুরুত্ব অনুযায়ী ৭ দিনে ভাগ করে দেয় — প্রতিদিনের নোটে চাপ দিলেই খোলে, পুরো sprint কপি বা নোটে সেভ করা যায়; বাকি হোমওয়ার্ক/ভুল ও পরীক্ষার countdown-ও উপরে মনে করিয়ে দেয়\n"
        +"• 🧭 আজকের স্মার্ট plan: due revision, বাকি হোমওয়ার্ক, ভুলের খাতা, সাপ্তাহিক লক্ষ্যের গতি আর পরীক্ষার countdown মিলিয়ে আজ কোনটার পর কোনটা পড়বে তার ক্রম সাজিয়ে দেয়, প্রতিটা ধাপে সরাসরি যাওয়ার বোতাম থাকে\n"
        +"• 📔 পড়ার ডায়েরি: আজ কী পড়লে, কত মিনিট, কেমন বুঝলে (😕/😐/😊) লিখে রাখা যায় — আজ/সপ্তাহের মোট মিনিট, বিষয় অনুযায়ী হিসাব, আগের লেখা মোছা আর ডায়েরি নোটে সেভ করা যায়\n"
        +"• 🎯 দুর্বল জায়গা: কোন বিষয়/টপিকে due, কঠিন, শিখছি ও অনেকদিন না-পড়া নোট জমেছে তা পয়েন্ট অনুযায়ী সাজিয়ে দেখায় — চাপ দিলেই সেই নোটগুলো পড়া যায়\n"
        +"• 🔐 অ্যাপ lock: ৪ সংখ্যার PIN বসালে অ্যাপ খুললেই PIN লাগবে (হোম থেকে বসানো/বদলানো/বন্ধ করা যায়)\n\n"
        +"সৎ সীমাবদ্ধতা:\n"
        +"• শুধু ফোনের storage দিয়ে লিংক হয় না — লিংকের জন্য cloud লাগেই\n"
        +"• ফ্রি cloud-এ জায়গা সীমিত (প্রায় 1 GB ≈ compress করা ৫,০০০ ছবি)\n"
        +"• অ্যাপ মুছে ফেললে ফোনের নোট যাবে, তাই গুরুত্বপূর্ণ নোট Drive-এ রেখে দাও")
      .setPositiveButton("ঠিক আছে",null).show();
  }
  // ---------- OCR assist ----------
  void showOcr(JSONObject o){
    List<String> pgs=pages(o);
    String[] names={"📤 ছবি Lens / Drive / OCR অ্যাপে পাঠাও",
      "📋 কপি করা লেখা নোটে বসাও","✏️ লেখা নিজে বসাও / বদলাও"};
    new AlertDialog.Builder(this).setTitle("🔤 ছবি থেকে লেখা (OCR)")
      .setMessage("সৎ কথা: বাংলা লেখা ফোনের ভেতরেই পড়ার (on-device OCR) সুবিধা এই অ্যাপে এখনো নেই। "
        +"ছবিটা Google Lens বা Drive-এ পাঠালে ওখানে লেখা বের হবে — সেটা কপি করে এখানে বসালেই লেখাটা নোটে থেকে যাবে, search-ও করা যাবে।")
      .setItems(names,(d,w)->{
        if(w==0){
          if(pgs.isEmpty()){toast("এই নোটে ছবি নেই");return;}
          if(pgs.size()==1)sharePageForOcr(pgs.get(0));
          else{String[] pn=new String[pgs.size()];
            for(int i=0;i<pgs.size();i++)pn[i]="পৃষ্ঠা "+(i+1);
            new AlertDialog.Builder(this).setTitle("কোন পৃষ্ঠা পাঠাবে?")
              .setItems(pn,(dd,ww)->sharePageForOcr(pgs.get(ww))).show();}
        }else if(w==1){
          try{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            CharSequence cs=cm.hasPrimaryClip()?cm.getPrimaryClip().getItemAt(0).coerceToText(this):null;
            String txt=cs==null?"":cs.toString().trim();
            if(txt.isEmpty()){toast("কপি করা লেখা পাওয়া যায়নি — আগে Lens/Drive থেকে কপি করো");return;}
            o.put("ocrText",txt);save();toast("OCR লেখা নোটে বসেছে ✓");showDetail(o);
          }catch(Exception e){toast("লেখা বসানো গেল না");}
        }else{
          EditText e=new EditText(this);e.setText(o.optString("ocrText"));
          e.setHint("ছবির লেখা এখানে বসাও…");e.setMinLines(5);e.setGravity(Gravity.TOP);pad(e,16,12,16,12);
          new AlertDialog.Builder(this).setTitle("🔤 OCR লেখা").setView(e)
            .setPositiveButton("সেভ করো",(dd,ww)->{try{o.put("ocrText",e.getText().toString().trim());
              save();toast("সেভ হয়েছে ✓");showDetail(o);}catch(Exception ex){}})
            .setNegativeButton("বাতিল",null).show();
        }
      }).setNegativeButton("বন্ধ",null).show();
  }
  void sharePageForOcr(String pf){
    try{Intent i=new Intent(Intent.ACTION_SEND);i.setType("image/jpeg");
      i.putExtra(Intent.EXTRA_STREAM,Uri.parse("content://com.plabon.studynotes.share/"+pf));
      i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
      startActivity(Intent.createChooser(i,"Google Lens / Drive বেছে নাও"));
      toast("লেখা বের হলে কপি করে ফিরে এসে ‘কপি করা লেখা নোটে বসাও’ চাপ দাও");
    }catch(Exception e){toast("পাঠানো গেল না");}
  }
  // ---------- v2.6.0: daily goal, badges, subject progress ----------
  int dailyGoal(){return Math.max(1,prefs().getInt("dailyGoal",5));}
  int todayPoints(){try{JSONObject act=new JSONObject(prefs().getString("activity","{}"));
      JSONObject d=act.optJSONObject(dayKey(System.currentTimeMillis()));if(d==null)return 0;
      int pts=d.optInt("open")+d.optInt("review")*2+d.optInt("create")+d.optInt("task")
        +d.optInt("flash")+d.optInt("quiz")+d.optInt("mastered")*2;
      String today=dayKey(System.currentTimeMillis());
      if(today.equals(prefs().getString("focusDay","")))pts+=prefs().getInt("focusToday",0)/15;
      return pts;}catch(Exception e){return 0;}}
  int totalReviewsAll(){int n=0;for(JSONObject o:list())n+=o.optInt("reviewCount");return n;}
  int masteredAll(){int n=0;for(JSONObject o:list())if("mastered".equals(o.optString("mastery")))n++;return n;}
  int pagesAll(){int n=0;for(JSONObject o:list())n+=pages(o).size();return n;}
  void showGoals(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setGravity(Gravity.CENTER);back.setContentDescription("ফিরে যাও");
    hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  🏆 লক্ষ্য ও অর্জন",22,NAVY,true));
    int pts=todayPoints(),goal=dailyGoal();
    LinearLayout gc=col();gc.setBackground(grad(PURPLE,BLUE,18));pad(gc,18,16,18,16);
    root.addView(gc,lp(-1,-2,16));
    gc.addView(tv(pts>=goal?"🎉 আজকের লক্ষ্য হয়ে গেছে!":"🎯 আজকের পড়ার লক্ষ্য",19,Color.WHITE,true));
    gc.addView(tv(pts+" / "+goal+" পয়েন্ট  •  নোট খোলা ১, revision ২, নতুন নোট ১, plan-এর কাজ ১, flashcard/quiz ১, শেখা শেষ ২, প্রতি ১৫ মিনিট focus ১",13,0xFFE0E7FF,false),lp(-1,-2,6));
    LinearLayout track=col();track.setBackground(cardBg(0xFF312E81,10));gc.addView(track,lp(-1,dp(16),12));
    View fill=new View(this);fill.setBackground(grad(AMBER,0xFFEA580C,10));
    track.addView(fill,new LinearLayout.LayoutParams(0,dp(16)));
    track.post(()->fill.setLayoutParams(new LinearLayout.LayoutParams(
      Math.max(dp(16),(int)(track.getWidth()*Math.min(1f,(float)pts/goal))),dp(16))));
    root.addView(tv("প্রতিদিনের লক্ষ্য বেছে নাও",15,PURPLE,true),lp(-1,-2,18));
    LinearLayout gr=row();root.addView(gr,lp(-1,-2,10));
    int[] goals={3,5,10,15};
    for(int i=0;i<goals.length;i++){final int g=goals[i];
      Button b=btn(g+" পয়েন্ট",goal==g?PURPLE:Color.WHITE,goal==g?Color.WHITE:NAVY);
      gr.addView(b,new LinearLayout.LayoutParams(0,-2,1));
      if(i<goals.length-1){View sp=new View(this);gr.addView(sp,new LinearLayout.LayoutParams(dp(8),1));}
      b.setOnClickListener(v->{prefs().edit().putInt("dailyGoal",g).apply();toast("লক্ষ্য: প্রতিদিন "+g+" পয়েন্ট 🎯");showGoals();});}
    root.addView(tv("🏅 অর্জন (badge)",17,PURPLE,true),lp(-1,-2,22));
    Object[][] badges={
      {"🌱","প্রথম নোট",list().size()>=1,"১টা নোট বানাও"},
      {"📚","নোট সংগ্রাহক",list().size()>=10,"১০টা নোট"},
      {"🗂️","বড় খাতা",list().size()>=50,"৫০টা নোট"},
      {"📄","পৃষ্ঠা মাস্টার",pagesAll()>=20,"মোট ২০ পৃষ্ঠা"},
      {"🔥","৩ দিনের streak",streakDays()>=3,"৩ দিন টানা পড়া"},
      {"⚡","৭ দিনের streak",streakDays()>=7,"৭ দিন টানা পড়া"},
      {"👑","৩০ দিনের streak",streakDays()>=30,"৩০ দিন টানা পড়া"},
      {"🔁","Revision শুরু",totalReviewsAll()>=10,"১০টা revision শেষ"},
      {"🧠","Revision মাস্টার",totalReviewsAll()>=50,"৫০টা revision শেষ"},
      {"✅","শেখা শুরু",masteredAll()>=5,"৫টা নোট শেখা শেষ"},
      {"🎓","বিষয় জয়ী",masteredAll()>=20,"২০টা নোট শেখা শেষ"},
      {"⏱️","Focus ১০০",prefs().getInt("focusMinutes",0)>=100,"মোট ১০০ মিনিট focus"}};
    int earned=0;for(Object[] b:badges)if((Boolean)b[2])earned++;
    root.addView(tv(earned+" / "+badges.length+"টা badge পেয়েছো",13,MUT,false),lp(-1,-2,6));
    for(Object[] b:badges){boolean got=(Boolean)b[2];
      LinearLayout r=row();r.setBackground(cardBg(Color.WHITE,14));pad(r,14,11,14,11);
      root.addView(r,lp(-1,-2,8));
      r.addView(tv(got?(String)b[0]:"🔒",24,NAVY,false));
      LinearLayout tx=col();tx.setPadding(dp(12),0,0,0);r.addView(tx,new LinearLayout.LayoutParams(0,-2,1));
      tx.addView(tv((String)b[1],15,got?NAVY:MUT,true));
      tx.addView(tv(got?"পেয়ে গেছো ✓":(String)b[3],12,MUT,false));}
    root.addView(tv("🎓 বিষয় অনুযায়ী শেখার অগ্রগতি",17,PURPLE,true),lp(-1,-2,22));
    Map<String,int[]> bySub=new LinkedHashMap<>();
    for(JSONObject o:list()){String sub=o.optString("subject").isEmpty()?"সাধারণ":o.optString("subject");
      int[] a=bySub.containsKey(sub)?bySub.get(sub):new int[3];
      a[0]++;if("mastered".equals(o.optString("mastery")))a[1]++;
      else if("learning".equals(o.optString("mastery")))a[2]++;bySub.put(sub,a);}
    if(bySub.isEmpty())root.addView(tv("এখনো নোট নেই।",14,MUT,false),lp(-1,-2,10));
    for(Map.Entry<String,int[]> en:bySub.entrySet()){int[] a=en.getValue();
      int pct=a[0]==0?0:(int)Math.round(100.0*a[1]/a[0]);
      LinearLayout card=col();card.setBackground(cardBg(Color.WHITE,14));pad(card,14,12,14,12);
      root.addView(card,lp(-1,-2,8));
      LinearLayout top=row();card.addView(top);
      top.addView(tv(en.getKey(),15,NAVY,true),new LinearLayout.LayoutParams(0,-2,1));
      top.addView(tv(pct+"%",15,0xFF059669,true));
      card.addView(tv("মোট "+a[0]+"  •  ✅ শেখা "+a[1]+"  •  📖 শিখছি "+a[2],12,MUT,false),lp(-1,-2,4));
      LinearLayout tr=col();tr.setBackground(cardBg(0xFFE2E8F0,8));card.addView(tr,lp(-1,dp(12),8));
      View f2=new View(this);f2.setBackground(grad(0xFF059669,BLUE,8));
      tr.addView(f2,new LinearLayout.LayoutParams(0,dp(12)));
      tr.post(()->f2.setLayoutParams(new LinearLayout.LayoutParams(
        Math.max(pct>0?dp(12):0,(int)(tr.getWidth()*pct/100.0)),dp(12))));}
    setContentView(sv);
  }

  // ---------- study stats ----------
  void showStats(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  📊 পড়ার হিসাব",22,NAVY,true));
    int totalPages=0,totalViews=0,totalReviews=0,due=0,pins=0;
    Map<String,Integer> bySubject=new LinkedHashMap<>();
    JSONObject most=null;
    long weekAgo=System.currentTimeMillis()-7L*24*3600*1000;int thisWeek=0;
    for(JSONObject o:list()){
      totalPages+=pages(o).size();totalViews+=o.optInt("views");
      totalReviews+=o.optInt("reviewCount");
      if(o.optLong("remindAt")>0&&o.optLong("remindAt")<=System.currentTimeMillis())due++;
      if(o.optBoolean("pin"))pins++;
      if(o.optLong("ts")>=weekAgo)thisWeek++;
      String sub=o.optString("subject");
      bySubject.put(sub,bySubject.containsKey(sub)?bySubject.get(sub)+1:1);
      if(most==null||o.optInt("views")>most.optInt("views"))most=o;
    }
    LinearLayout g1=row();root.addView(g1,lp(-1,-2,16));
    g1.addView(statCard("📝",list().size()+"","মোট নোট"),new LinearLayout.LayoutParams(0,-2,1));
    View s1=new View(this);g1.addView(s1,new LinearLayout.LayoutParams(dp(10),1));
    g1.addView(statCard("📄",totalPages+"","মোট পৃষ্ঠা"),new LinearLayout.LayoutParams(0,-2,1));
    View s2=new View(this);g1.addView(s2,new LinearLayout.LayoutParams(dp(10),1));
    g1.addView(statCard("⭐",favCount()+"","প্রিয় নোট"),new LinearLayout.LayoutParams(0,-2,1));
    LinearLayout g2=row();root.addView(g2,lp(-1,-2,10));
    g2.addView(statCard("👀",totalViews+"","নোট খোলা"),new LinearLayout.LayoutParams(0,-2,1));
    View s3=new View(this);g2.addView(s3,new LinearLayout.LayoutParams(dp(10),1));
    g2.addView(statCard("🔁",totalReviews+"","Revision শেষ"),new LinearLayout.LayoutParams(0,-2,1));
    View s4=new View(this);g2.addView(s4,new LinearLayout.LayoutParams(dp(10),1));
    g2.addView(statCard("⏰",due+"","আজ revision"),new LinearLayout.LayoutParams(0,-2,1));
    LinearLayout info=col();info.setBackground(cardBg(Color.WHITE,16));pad(info,16,14,16,14);
    root.addView(info,lp(-1,-2,14));
    info.addView(tv("📚 বই "+books().size()+"টা  •  🎓 বিষয় "+subjects().size()+"টা  •  🏷️ tag "+allTags().size()+"টা  •  📌 pin "+pins+"টা",14,NAVY,true));
    info.addView(tv("🗓️ গত ৭ দিনে নতুন নোট: "+thisWeek+"টা",14,MUT,false),lp(-1,-2,6));
    info.addView(tv("🔥 Streak: "+streakDays()+" দিন (সেরা "+prefs().getInt("bestStreak",streakDays())+" দিন)  •  🃏 Flashcard "+allCards().size()+"টা",14,MUT,false),lp(-1,-2,6));
    if(most!=null&&most.optInt("views")>0)
      info.addView(tv("🔥 সবচেয়ে বেশি খোলা: "+most.optString("title")+" ("+most.optInt("views")+" বার)",14,MUT,false),lp(-1,-2,6));
    root.addView(tv("📈 গত ৭ দিনের পড়া (নোট খোলা + revision)",15,PURPLE,true),lp(-1,-2,20));
    try{JSONObject act=new JSONObject(prefs().getString("activity","{}"));
      int[] vals=new int[7];String[] labels=new String[7];int max=1;
      for(int i=6;i>=0;i--){Calendar c=Calendar.getInstance();c.add(Calendar.DAY_OF_YEAR,-i);
        String day=new SimpleDateFormat("yyyy-MM-dd",Locale.ENGLISH).format(c.getTime());
        JSONObject d=act.optJSONObject(day);
        int v=d==null?0:d.optInt("open")+d.optInt("review");
        vals[6-i]=v;if(v>max)max=v;
        labels[6-i]=new SimpleDateFormat("EEE",Locale.ENGLISH).format(c.getTime());}
      LinearLayout bars=row();bars.setGravity(Gravity.BOTTOM);root.addView(bars,lp(-1,dp(130),12));
      for(int i=0;i<7;i++){LinearLayout col2=col();col2.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
        bars.addView(col2,new LinearLayout.LayoutParams(0,-1,1));
        col2.addView(tv(vals[i]+"",12,NAVY,true));
        View bar=new View(this);bar.setBackground(grad(PURPLE,BLUE,8));
        int bh=Math.max(dp(6),(int)(dp(84)*(float)vals[i]/max));
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(26),bh);bp.topMargin=dp(4);
        col2.addView(bar,bp);
        col2.addView(tv(i==6?"আজ":labels[i],11,MUT,false),lp(-2,-2,4));}
    }catch(Exception e){}
    root.addView(tv("🎓 বিষয় অনুযায়ী নোট",15,PURPLE,true),lp(-1,-2,20));
    int smax=1;for(int v:bySubject.values())if(v>smax)smax=v;
    for(Map.Entry<String,Integer> en:bySubject.entrySet()){
      LinearLayout r=row();root.addView(r,lp(-1,-2,10));
      r.addView(tv(en.getKey(),13,NAVY,true),new LinearLayout.LayoutParams(dp(120),-2));
      LinearLayout track=col();track.setBackground(cardBg(0xFFE2E8F0,8));
      View fill=new View(this);fill.setBackground(grad(0xFF059669,BLUE,8));
      track.addView(fill,new LinearLayout.LayoutParams(0,dp(14)));
      r.addView(track,new LinearLayout.LayoutParams(0,-2,1));
      final int frac=en.getValue(),fm=smax;
      track.post(()->{LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(
        Math.max(dp(14),(int)(track.getWidth()*(float)frac/fm)),dp(14));fill.setLayoutParams(fp);});
      r.addView(tv("  "+en.getValue(),13,MUT,true));
    }
    if(bySubject.isEmpty())root.addView(tv("এখনো নোট নেই।",14,MUT,false),lp(-1,-2,12));
    Button repB=btn("📤 সাপ্তাহিক report পাঠাও",PURPLE,Color.WHITE);
    root.addView(repB,lp(-1,dp(52),20));repB.setOnClickListener(v->shareWeeklyReport());
    setContentView(sv);
  }

  // ---------- streak / widget ----------
  String dayKey(long t){return new SimpleDateFormat("yyyy-MM-dd",Locale.ENGLISH).format(new Date(t));}
  void touchStreak(){try{
    String today=dayKey(System.currentTimeMillis());
    String last=prefs().getString("lastStudyDay","");
    int cur=prefs().getInt("streak",0);
    if(!today.equals(last)){
      String yesterday=dayKey(System.currentTimeMillis()-86400000L);
      cur=yesterday.equals(last)?cur+1:1;
      int best=Math.max(prefs().getInt("bestStreak",0),cur);
      prefs().edit().putString("lastStudyDay",today).putInt("streak",cur).putInt("bestStreak",best).apply();
    }}catch(Exception e){}}
  int streakDays(){touchStreak();return Math.max(1,prefs().getInt("streak",1));}
  void updateWidget(){try{
    android.appwidget.AppWidgetManager mgr=android.appwidget.AppWidgetManager.getInstance(this);
    int[] ids=mgr.getAppWidgetIds(new ComponentName(this,NoteWidgetProvider.class));
    if(ids.length>0){Intent i=new Intent(this,NoteWidgetProvider.class);
      i.setAction(android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE);
      i.putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_IDS,ids);sendBroadcast(i);}
  }catch(Exception e){}}

  // ---------- flashcards ----------
  JSONArray flashCards(){try{return new JSONArray(prefs().getString("flashcards","[]"));}catch(Exception e){return new JSONArray();}}
  void saveFlashCards(JSONArray a){prefs().edit().putString("flashcards",a.toString()).apply();}
  List<String[]> allCards(){
    List<String[]> r=new ArrayList<>();
    JSONArray a=flashCards();
    for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);
      if(o!=null)r.add(new String[]{o.optString("q"),o.optString("a"),o.optString("subject","আমার card")});}
    for(JSONObject o:list()){
      String body=o.optString("body").trim();
      if(body.isEmpty())continue;
      String back=body.length()>320?body.substring(0,320)+"…":body;
      r.add(new String[]{o.optString("title")+" — মনে আছে?",back,o.optString("subject")+" › "+o.optString("topic")});
    }
    return r;
  }
  void showFlashcards(){
    List<String[]> cards=allCards();
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  🃏 Flashcard",22,NAVY,true));
    root.addView(tv("Card-এ চাপ দিলে উত্তর দেখা যাবে। নিজের card বানাতে পারো, নোট থেকেও card তৈরি হয়।",13,MUT,false),lp(-1,-2,8));
    Button add=btn("＋ নিজের card বানাও",PURPLE,Color.WHITE);root.addView(add,lp(-1,dp(50),14));
    add.setOnClickListener(v->addFlashDialog());
    if(cards.isEmpty()){root.addView(tv("এখনো card নেই — নোটে লেখা যোগ করো বা নিজের card বানাও।",15,MUT,false),lp(-1,-2,24));setContentView(sv);return;}
    Button study=btn("▶️ পড়া শুরু করো ("+cards.size()+" card)",Color.WHITE,PURPLE);
    root.addView(study,lp(-1,dp(52),12));
    study.setOnClickListener(v->{List<String[]> sh=new ArrayList<>(cards);Collections.shuffle(sh);studyCard(sh,0,0);});
    for(String[] c:cards){
      LinearLayout card=col();card.setBackground(cardBg(Color.WHITE,16));pad(card,16,14,16,14);root.addView(card,lp(-1,-2,10));
      card.addView(tv(c[2],12,PURPLE,true));
      card.addView(tv(c[0],16,NAVY,true),lp(-1,-2,4));
    }
    setContentView(sv);
  }
  void addFlashDialog(){
    LinearLayout box=col();pad(box,18,8,18,4);
    EditText q=new EditText(this);q.setHint("প্রশ্ন, যেমন: ডট গুণের সূত্র কী?");box.addView(q);
    EditText a=new EditText(this);a.setHint("উত্তর");a.setMinLines(3);a.setGravity(Gravity.TOP);box.addView(a,lp(-1,-2,10));
    new AlertDialog.Builder(this).setTitle("🃏 নতুন Flashcard").setView(box)
      .setPositiveButton("সেভ করো",(d,w)->{
        String qq=q.getText().toString().trim(),aa=a.getText().toString().trim();
        if(qq.isEmpty()||aa.isEmpty()){toast("প্রশ্ন আর উত্তর দুটোই দাও");return;}
        try{JSONArray arr=flashCards();JSONObject o=new JSONObject();
          o.put("q",qq);o.put("a",aa);o.put("subject","আমার card");arr.put(o);saveFlashCards(arr);
          toast("Card সেভ হয়েছে ✓");showFlashcards();}catch(Exception e){}})
      .setNegativeButton("বাতিল",null).show();
  }
  void studyCard(List<String[]> cards,int idx,int known){
    if(idx>=cards.size()){
      logActivity("flash");touchStreak();updateWidget();
      new AlertDialog.Builder(this).setTitle("🎉 পড়া শেষ!")
        .setMessage(cards.size()+"টা card-এর মধ্যে "+known+"টা জানতে।\n🔥 Streak: "+streakDays()+" দিন")
        .setPositiveButton("ঠিক আছে",(d,w)->showFlashcards()).show();return;
    }
    String[] c=cards.get(idx);
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);hr.addView(back);back.setOnClickListener(v->showFlashcards());
    hr.addView(tv("  🃏 "+(idx+1)+" / "+cards.size(),16,NAVY,true));
    LinearLayout card=col();card.setBackground(grad(0xFF4C1D95,BLUE,22));pad(card,22,34,22,34);
    card.setGravity(Gravity.CENTER);root.addView(card,lp(-1,dp(300),20));
    card.addView(tv(c[2],13,0xFFDDD6FE,true));
    TextView main=tv(c[0],22,Color.WHITE,true);main.setGravity(Gravity.CENTER);card.addView(main,lp(-1,-2,14));
    TextView hint=tv("👆 চাপ দিলে উত্তর",13,0xFFDDD6FE,false);hint.setGravity(Gravity.CENTER);card.addView(hint,lp(-1,-2,18));
    boolean[] flipped={false};
    card.setOnClickListener(v->{if(!flipped[0]){flipped[0]=true;main.setText(c[1]);main.setTextSize(18);hint.setText("কেমন হলো? নিচে বলো 👇");}});
    LinearLayout r=row();root.addView(r,lp(-1,-2,18));
    Button no=btn("😅 জানি না",Color.WHITE,0xFFDC2626);r.addView(no,new LinearLayout.LayoutParams(0,dp(54),1));
    no.setOnClickListener(v->studyCard(cards,idx+1,known));
    View g=new View(this);r.addView(g,new LinearLayout.LayoutParams(dp(10),1));
    Button yes=btn("✅ জানি",PURPLE,Color.WHITE);r.addView(yes,new LinearLayout.LayoutParams(0,dp(54),1));
    yes.setOnClickListener(v->studyCard(cards,idx+1,known+1));
    setContentView(sv);
  }

  // ---------- quiz ----------
  void startQuiz(){
    List<JSONObject> ns=new ArrayList<>();
    for(JSONObject o:list())if(!o.optString("title").isEmpty())ns.add(o);
    if(ns.size()<2){toast("Quiz-এর জন্য অন্তত ২টা নোট লাগবে");return;}
    Collections.shuffle(ns);
    List<JSONObject> qs=ns.subList(0,Math.min(10,ns.size()));
    quizStep(new ArrayList<>(qs),0,0);
  }
  void quizStep(List<JSONObject> qs,int idx,int score){
    if(idx>=qs.size()){
      logActivity("quiz");touchStreak();updateWidget();
      String msg=score==qs.size()?"সব ঠিক! অসাধারণ 🏆":score>=qs.size()*0.6?"ভালো হয়েছে! 🎉":"আরেকটু পড়লেই হবে 💪";
      new AlertDialog.Builder(this).setTitle("❓ Quiz শেষ")
        .setMessage("Score: "+score+" / "+qs.size()+"\n"+msg+"\n🔥 Streak: "+streakDays()+" দিন")
        .setPositiveButton("আবার খেলো",(d,w)->startQuiz())
        .setNegativeButton("বাড়ি যাও",(d,w)->showHome()).show();return;
    }
    JSONObject o=qs.get(idx);
    boolean askSubject=new Random().nextBoolean();
    String correct=askSubject?o.optString("subject"):o.optString("topic");
    LinkedHashSet<String> opts=new LinkedHashSet<>();opts.add(correct);
    List<JSONObject> pool=list();Collections.shuffle(pool);
    for(JSONObject x:pool){String v=askSubject?x.optString("subject"):x.optString("topic");
      if(!v.isEmpty())opts.add(v);if(opts.size()>=4)break;}
    String[] fallbacks=askSubject?new String[]{"পদার্থবিজ্ঞান","রসায়ন","উচ্চতর গণিত","জীববিজ্ঞান"}
      :new String[]{"ভেক্টর","ম্যাট্রিক্স","পর্যায় সারণি","ক্যালকুলাস"};
    for(String f:fallbacks){if(opts.size()>=4)break;opts.add(f);}
    List<String> options=new ArrayList<>(opts);Collections.shuffle(options);
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  ❓ Quiz  "+(idx+1)+" / "+qs.size()+"   ⭐ "+score,16,NAVY,true));
    LinearLayout card=col();card.setBackground(grad(0xFF4C1D95,BLUE,20));pad(card,20,24,20,24);root.addView(card,lp(-1,-2,18));
    card.addView(tv("“"+o.optString("title")+"” নোটটা কোন "+(askSubject?"বিষয়ের":"টপিকের")+"?",20,Color.WHITE,true));
    if(!o.optString("body").isEmpty()){
      String hint=o.optString("body");if(hint.length()>110)hint=hint.substring(0,110)+"…";
      card.addView(tv("💡 "+hint,13,0xFFDDD6FE,false),lp(-1,-2,10));}
    boolean[] answered={false};
    for(String opt:options){
      Button b=btn(opt,Color.WHITE,NAVY);root.addView(b,lp(-1,dp(54),12));
      b.setOnClickListener(v->{if(answered[0])return;answered[0]=true;
        boolean ok=opt.equals(correct);
        b.setBackground(grad(ok?0xFF059669:0xFFDC2626,ok?0xFF10B981:0xFFF87171,14));b.setTextColor(Color.WHITE);
        b.setText((ok?"✅ ":"❌ ")+opt+(ok?"":"  (ঠিক: "+correct+")"));
        root.postDelayed(()->quizStep(qs,idx+1,score+(ok?1:0)),1100);});
    }
    setContentView(sv);
  }

  // ---------- focus timer / planner / exam countdown (v1.5.0) ----------
  android.os.Handler focusHandler=new android.os.Handler(android.os.Looper.getMainLooper());
  long focusEnd=0, focusLeftMs=25*60000L; boolean focusRunning=false; TextView focusTimeTv, focusStateTv; int focusPresetMin=25;
  Runnable focusTick=new Runnable(){public void run(){
    if(!focusRunning)return;
    focusLeftMs=focusEnd-System.currentTimeMillis();
    if(focusLeftMs<=0){focusLeftMs=0;focusRunning=false;focusDone();return;}
    updateFocusTv();focusHandler.postDelayed(this,250);}};
  void updateFocusTv(){if(focusTimeTv==null)return;long sec=(focusLeftMs+999)/1000;
    focusTimeTv.setText(String.format(Locale.ENGLISH,"%02d:%02d",sec/60,sec%60));
    if(focusStateTv!=null)focusStateTv.setText(focusRunning?"মন দিয়ে পড়ো… ফোন দূরে রাখো 📚":"বিরতি / প্রস্তুত"); }
  void focusDone(){updateFocusTv();
    int total=prefs().getInt("focusMinutes",0)+focusPresetMin;
    String today=dayKey(System.currentTimeMillis());
    int todayMin=today.equals(prefs().getString("focusDay",""))?prefs().getInt("focusToday",0):0;
    prefs().edit().putInt("focusMinutes",total).putString("focusDay",today).putInt("focusToday",todayMin+focusPresetMin).apply();
    logActivity("focus");touchStreak();updateWidget();
    try{android.os.Vibrator vib=(android.os.Vibrator)getSystemService(VIBRATOR_SERVICE);
      if(vib!=null)vib.vibrate(android.os.VibrationEffect.createWaveform(new long[]{0,400,200,400},-1));}catch(Exception e){}
    try{android.media.ToneGenerator tg=new android.media.ToneGenerator(android.media.AudioManager.STREAM_NOTIFICATION,90);
      tg.startTone(android.media.ToneGenerator.TONE_PROP_BEEP,700);}catch(Exception e){}
    new AlertDialog.Builder(this).setTitle("🎉 Focus শেষ!")
      .setMessage(focusPresetMin+" মিনিট পড়া হয়ে গেছে।\nআজ মোট focus: "+(todayMin+focusPresetMin)+" মিনিট\nসব মিলিয়ে: "+total+" মিনিট")
      .setPositiveButton("আরেকবার", (d,w)->showFocus())
      .setNegativeButton("বাড়ি যাও",(d,w)->showHome()).show();}
  void showFocus(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);hr.addView(back);
    back.setOnClickListener(v->{focusRunning=false;focusHandler.removeCallbacks(focusTick);showHome();});
    hr.addView(tv("  ⏱️ Focus timer",22,NAVY,true));
    root.addView(tv("Pomodoro পদ্ধতি: নির্দিষ্ট সময় শুধু পড়া, তারপর ছোট বিরতি। Timer চলার সময় অ্যাপ খোলা রাখো।",13,MUT,false),lp(-1,-2,10));
    LinearLayout card=col();card.setBackground(grad(0xFF065F46,0xFF059669,20));pad(card,20,28,20,28);card.setGravity(Gravity.CENTER);
    root.addView(card,lp(-1,-2,16));
    focusTimeTv=tv("25:00",64,Color.WHITE,true);focusTimeTv.setGravity(Gravity.CENTER);card.addView(focusTimeTv);
    focusStateTv=tv("বিরতি / প্রস্তুত",14,Color.WHITE,false);focusStateTv.setGravity(Gravity.CENTER);card.addView(focusStateTv,lp(-1,-2,6));
    LinearLayout pr=row();root.addView(pr,lp(-1,-2,16));
    int[] presets={15,25,50,90};
    for(int i=0;i<presets.length;i++){int m=presets[i];
      Button b=btn(m+" মি.",focusPresetMin==m?PURPLE:Color.WHITE,focusPresetMin==m?Color.WHITE:NAVY);
      pr.addView(b,new LinearLayout.LayoutParams(0,-2,1));
      if(i<presets.length-1){View g=new View(this);pr.addView(g,new LinearLayout.LayoutParams(dp(8),1));}
      b.setOnClickListener(v->{focusPresetMin=m;focusRunning=false;focusHandler.removeCallbacks(focusTick);focusLeftMs=m*60000L;showFocus();});}
    LinearLayout cr=row();root.addView(cr,lp(-1,-2,14));
    Button start=btn(focusRunning?"⏸️ থামাও":"▶️ শুরু করো",PURPLE,Color.WHITE);start.setTextSize(17);
    cr.addView(start,new LinearLayout.LayoutParams(0,dp(56),1));
    start.setOnClickListener(v->{
      if(focusRunning){focusRunning=false;focusLeftMs=Math.max(0,focusEnd-System.currentTimeMillis());focusHandler.removeCallbacks(focusTick);}
      else{if(focusLeftMs<=0)focusLeftMs=focusPresetMin*60000L;focusEnd=System.currentTimeMillis()+focusLeftMs;focusRunning=true;focusHandler.post(focusTick);}
      showFocus();});
    View cg=new View(this);cr.addView(cg,new LinearLayout.LayoutParams(dp(10),1));
    Button reset=btn("↺ আবার",Color.WHITE,NAVY);cr.addView(reset,new LinearLayout.LayoutParams(0,dp(56),1));
    reset.setOnClickListener(v->{focusRunning=false;focusHandler.removeCallbacks(focusTick);focusLeftMs=focusPresetMin*60000L;showFocus();});
    String today=dayKey(System.currentTimeMillis());
    int todayMin=today.equals(prefs().getString("focusDay",""))?prefs().getInt("focusToday",0):0;
    LinearLayout info=col();info.setBackground(cardBg(Color.WHITE,16));pad(info,16,16,16,16);root.addView(info,lp(-1,-2,16));
    info.addView(tv("📊 আজ focus: "+todayMin+" মিনিট",16,NAVY,true));
    info.addView(tv("সব মিলিয়ে focus: "+prefs().getInt("focusMinutes",0)+" মিনিট  •  🔥 Streak: "+streakDays()+" দিন",13,MUT,false),lp(-1,-2,6));
    updateFocusTv();setContentView(sv);}
  JSONArray planTasks(){try{return new JSONArray(prefs().getString("planTasks","[]"));}catch(Exception e){return new JSONArray();}}
  void savePlanTasks(JSONArray a){prefs().edit().putString("planTasks",a.toString()).apply();}
  void showPlanner(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  🗓️ পড়ার plan",22,NAVY,true));
    // exam countdown
    LinearLayout ec=col();ec.setBackground(grad(0xFFDC2626,AMBER,18));pad(ec,18,18,18,18);root.addView(ec,lp(-1,-2,16));
    long examAt=prefs().getLong("examAt",0);
    if(examAt>0){long days=(examAt-System.currentTimeMillis()+86399999L)/86400000L;
      ec.addView(tv("🎯 "+prefs().getString("examName","পরীক্ষা"),20,Color.WHITE,true));
      ec.addView(tv(days>=0?days+" দিন বাকি":"পরীক্ষা হয়ে গেছে",30,Color.WHITE,true),lp(-1,-2,4));
      ec.addView(tv(new SimpleDateFormat("d MMMM yyyy",Locale.ENGLISH).format(new Date(examAt)),13,Color.WHITE,false),lp(-1,-2,4));
    }else{
      ec.addView(tv("🎯 পরীক্ষার countdown",20,Color.WHITE,true));
      ec.addView(tv("পরীক্ষার তারিখ দিলে প্রতিদিন কত দিন বাকি দেখাবে।",13,Color.WHITE,false),lp(-1,-2,6));}
    Button setExam=btn(examAt>0?"✏️ পরীক্ষা বদলাও":"＋ পরীক্ষার তারিখ দাও",Color.WHITE,0xFFDC2626);
    root.addView(setExam,lp(-1,dp(50),12));
    setExam.setOnClickListener(v->{
      LinearLayout box=col();pad(box,20,10,20,0);
      EditText name=new EditText(this);name.setHint("পরীক্ষার নাম (যেমন: HSC 2027)");
      name.setText(prefs().getString("examName",""));box.addView(name);
      new AlertDialog.Builder(this).setTitle("🎯 পরীক্ষা").setView(box)
        .setPositiveButton("তারিখ বাছো",(d,w)->{
          String nm=name.getText().toString().trim();if(nm.isEmpty())nm="পরীক্ষা";
          Calendar cal=Calendar.getInstance();if(examAt>0)cal.setTimeInMillis(examAt);
          String fnm=nm;
          new DatePickerDialog(this,(dp2,y,mo,da)->{
            Calendar c=Calendar.getInstance();c.set(y,mo,da,9,0,0);c.set(Calendar.MILLISECOND,0);
            prefs().edit().putString("examName",fnm).putLong("examAt",c.getTimeInMillis()).apply();
            toast("Countdown চালু 🎯");showPlanner();
          },cal.get(Calendar.YEAR),cal.get(Calendar.MONTH),cal.get(Calendar.DAY_OF_MONTH)).show();})
        .setNeutralButton("মুছে ফেলো",(d,w)->{prefs().edit().remove("examAt").remove("examName").apply();showPlanner();})
        .setNegativeButton("বাতিল",null).show();});
    // tasks
    JSONArray tasks=planTasks();int doneN=0;
    for(int i=0;i<tasks.length();i++){JSONObject t=tasks.optJSONObject(i);if(t!=null&&t.optBoolean("done"))doneN++;}
    root.addView(tv("✅ আজকের কাজ ("+doneN+"/"+tasks.length()+")",17,NAVY,true),lp(-1,-2,20));
    if(tasks.length()==0)root.addView(tv("এখনো কাজ নেই। নিচে আজ কী পড়বে লিখে যোগ করো।",13,MUT,false),lp(-1,-2,8));
    for(int i=0;i<tasks.length();i++){JSONObject t=tasks.optJSONObject(i);if(t==null)continue;int idx=i;
      LinearLayout r=row();r.setBackground(cardBg(Color.WHITE,14));pad(r,14,12,14,12);root.addView(r,lp(-1,-2,8));
      TextView check=tv(t.optBoolean("done")?"✅":"⬜",20,NAVY,false);r.addView(check);
      TextView label=tv("  "+t.optString("text"),15,t.optBoolean("done")?MUT:NAVY,!t.optBoolean("done"));
      if(t.optBoolean("done"))label.setPaintFlags(label.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG);
      r.addView(label,new LinearLayout.LayoutParams(0,-2,1));
      TextView del=tv("🗑️",17,NAVY,false);r.addView(del);
      r.setOnClickListener(v->{try{t.put("done",!t.optBoolean("done"));savePlanTasks(tasks);
        if(t.optBoolean("done"))logActivity("task");showPlanner();}catch(Exception e){}});
      del.setOnClickListener(v->{JSONArray n=new JSONArray();
        for(int j=0;j<tasks.length();j++)if(j!=idx)n.put(tasks.optJSONObject(j));
        savePlanTasks(n);showPlanner();});}
    LinearLayout ar=row();root.addView(ar,lp(-1,-2,14));
    EditText input=new EditText(this);input.setHint("যেমন: পদার্থবিজ্ঞান অধ্যায় ৩ শেষ করা");
    input.setBackground(cardBg(cardC(),14));input.setTextColor(inkC());input.setHintTextColor(mutC());pad(input,14,12,14,12);
    ar.addView(input,new LinearLayout.LayoutParams(0,-2,1));
    View ag=new View(this);ar.addView(ag,new LinearLayout.LayoutParams(dp(8),1));
    Button add=btn("＋ যোগ",PURPLE,Color.WHITE);ar.addView(add);
    add.setOnClickListener(v->{String txt=input.getText().toString().trim();
      if(txt.isEmpty()){toast("কাজটা লেখো");return;}
      try{JSONObject t=new JSONObject();t.put("text",txt);t.put("done",false);t.put("ts",System.currentTimeMillis());
        tasks.put(t);savePlanTasks(tasks);showPlanner();}catch(Exception e){}});
    if(doneN>0){Button clear=btn("✅ হয়ে যাওয়া কাজ মুছো ("+doneN+")",Color.WHITE,0xFF059669);
      root.addView(clear,lp(-1,dp(48),12));
      clear.setOnClickListener(v->{JSONArray n=new JSONArray();
        for(int j=0;j<tasks.length();j++){JSONObject t=tasks.optJSONObject(j);if(t!=null&&!t.optBoolean("done"))n.put(t);}
        savePlanTasks(n);showPlanner();});}
    Button focus=btn("⏱️ Focus timer দিয়ে পড়া শুরু করো",PURPLE,Color.WHITE);
    root.addView(focus,lp(-1,dp(52),16));focus.setOnClickListener(v->showFocus());
    setContentView(sv);}

  // ---------- v3.4.0 local: class routine + homework diary ----------
  static final String[] DAYS_BN={"শনিবার","রবিবার","সোমবার","মঙ্গলবার","বুধবার","বৃহস্পতিবার","শুক্রবার"};
  int routineDay=-1;
  int todayIdx(){int d=Calendar.getInstance().get(Calendar.DAY_OF_WEEK); // Sun=1..Sat=7
    return d==7?0:d; } // Sat=0,Sun=1,...,Fri=6
  JSONArray prefArr(String k){try{return new JSONArray(prefs().getString(k,"[]"));}catch(Exception e){return new JSONArray();}}
  void savePrefArr(String k,JSONArray a){prefs().edit().putString(k,a.toString()).apply();}
  int homeworkPending(){int n=0;JSONArray a=prefArr("homeworkItems");
    for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&!o.optBoolean("done"))n++;}return n;}
  EditText inputField(String hint){EditText e=new EditText(this);e.setHint(hint);
    e.setBackground(cardBg(cardC(),14));e.setTextColor(inkC());e.setHintTextColor(mutC());
    e.setTextSize(15);pad(e,16,12,16,12);return e;}
  void showRoutineHomework(){
    if(routineDay<0)routineDay=todayIdx();
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🗓️ রুটিন ও হোমওয়ার্ক",22,NAVY,true));
    // ---- homework ----
    JSONArray hw=prefArr("homeworkItems");
    List<JSONObject> hwList=new ArrayList<>();
    for(int i=0;i<hw.length();i++){JSONObject o=hw.optJSONObject(i);if(o!=null)hwList.add(o);}
    Collections.sort(hwList,(a,b)->{int c=Boolean.compare(a.optBoolean("done"),b.optBoolean("done"));
      return c!=0?c:Long.compare(a.optLong("due"),b.optLong("due"));});
    root.addView(tv("📌 হোমওয়ার্ক ("+homeworkPending()+"টা বাকি)",18,NAVY,true),lp(-1,-2,18));
    long dayMs=86400000L; long todayStart=System.currentTimeMillis()/dayMs*dayMs;
    if(hwList.isEmpty())root.addView(tv("হোমওয়ার্ক নেই। নিচে কাজ আর বিষয় লিখে জমার দিন বেছে যোগ করো।",13,MUT,false),lp(-1,-2,8));
    for(JSONObject o:hwList){final JSONObject fo=o;
      boolean done=o.optBoolean("done"); long due=o.optLong("due");
      boolean over=!done&&due<todayStart; boolean dueToday=!done&&due>=todayStart&&due<todayStart+dayMs;
      LinearLayout r=row();r.setBackground(cardBg(cardC(),14));pad(r,14,12,14,12);root.addView(r,lp(-1,-2,8));
      TextView check=tv(done?"✅":"⬜",20,NAVY,false);r.addView(check);
      LinearLayout tx=col();r.addView(tx,new LinearLayout.LayoutParams(0,-2,1));
      TextView label=tv("  "+o.optString("text"),15,done?MUT:NAVY,!done);
      if(done)label.setPaintFlags(label.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG);
      tx.addView(label);
      String dueTxt=done?"হয়ে গেছে":over?"⚠️ মেয়াদ পেরিয়েছে ("+new SimpleDateFormat("d MMM",Locale.ENGLISH).format(new Date(due))+")"
        :dueToday?"⏰ আজই জমা দিতে হবে":"জমা: "+new SimpleDateFormat("d MMM yyyy",Locale.ENGLISH).format(new Date(due));
      tx.addView(tv("  "+o.optString("subject")+"  •  "+dueTxt,12,over||dueToday?0xFFDC2626:MUT,over||dueToday));
      TextView del=tv("🗑️",17,NAVY,false);del.setMinWidth(dp(44));del.setMinHeight(dp(44));del.setGravity(Gravity.CENTER);r.addView(del);
      r.setOnClickListener(v->{try{fo.put("done",!fo.optBoolean("done"));savePrefArr("homeworkItems",hw);
        if(fo.optBoolean("done"))logActivity("task");showRoutineHomework();}catch(Exception e){}});
      del.setOnClickListener(v->{JSONArray n=new JSONArray();
        for(int j=0;j<hw.length();j++){JSONObject x=hw.optJSONObject(j);if(x!=null&&x!=fo)n.put(x);}
        savePrefArr("homeworkItems",n);showRoutineHomework();});}
    EditText hwText=inputField("হোমওয়ার্ক — যেমন: গণিত অধ্যায় ৫-এর অঙ্ক ১–১০");
    root.addView(hwText,lp(-1,-2,14));
    EditText hwSubj=inputField("বিষয় — যেমন: উচ্চতর গণিত");
    root.addView(hwSubj,lp(-1,-2,10));
    LinearLayout dueRow=row();root.addView(dueRow,lp(-1,-2,10));
    String[] dueNames={"আজ জমা","কাল জমা","৩ দিন পর","৭ দিন পর"};int[] dueDays={0,1,3,7};
    for(int i=0;i<dueNames.length;i++){final int dd=dueDays[i];
      Button b=btn(dueNames[i],i==1?PURPLE:Color.WHITE,i==1?Color.WHITE:NAVY);b.setTextSize(13);
      dueRow.addView(b,new LinearLayout.LayoutParams(0,-2,1));
      if(i<dueNames.length-1){View g=new View(this);dueRow.addView(g,new LinearLayout.LayoutParams(dp(8),1));}
      b.setOnClickListener(v->{String t=hwText.getText().toString().trim();
        if(t.isEmpty()){toast("হোমওয়ার্কটা লেখো");return;}
        try{JSONObject o=new JSONObject();o.put("text",t);
          String sj=hwSubj.getText().toString().trim();o.put("subject",sj.isEmpty()?"সাধারণ":sj);
          Calendar c=Calendar.getInstance();c.add(Calendar.DAY_OF_YEAR,dd);
          c.set(Calendar.HOUR_OF_DAY,9);c.set(Calendar.MINUTE,0);c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);
          o.put("due",c.getTimeInMillis());o.put("done",false);hw.put(o);
          savePrefArr("homeworkItems",hw);toast("হোমওয়ার্ক যোগ হয়েছে 📌");showRoutineHomework();
        }catch(Exception e){}});}
    // ---- routine ----
    root.addView(tv("🗓️ ক্লাস রুটিন",18,NAVY,true),lp(-1,-2,26));
    root.addView(tv("আজ "+DAYS_BN[todayIdx()]+" — আজকের ক্লাস আলাদা রঙে দেখাচ্ছে।",13,MUT,false),lp(-1,-2,8));
    JSONArray rt=prefArr("routineItems");
    for(int d=0;d<7;d++){
      List<JSONObject> dayItems=new ArrayList<>();
      for(int i=0;i<rt.length();i++){JSONObject o=rt.optJSONObject(i);if(o!=null&&o.optInt("day",-1)==d)dayItems.add(o);}
      Collections.sort(dayItems,(a,b)->a.optString("time").compareTo(b.optString("time")));
      LinearLayout card=col();
      card.setBackground(d==todayIdx()?grad(PURPLE,BLUE,16):cardBg(cardC(),16));pad(card,16,12,16,12);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(DAYS_BN[d]+(d==todayIdx()?"  •  আজ":""),16,d==todayIdx()?Color.WHITE:NAVY,true));
      if(dayItems.isEmpty())card.addView(tv("ক্লাস নেই",13,d==todayIdx()?0xFFDDD6FE:MUT,false),lp(-1,-2,4));
      for(JSONObject o:dayItems){final JSONObject fo=o;
        LinearLayout r=row();card.addView(r,lp(-1,-2,6));
        r.addView(tv("🕐 "+o.optString("time")+"  ",14,d==todayIdx()?Color.WHITE:PURPLE,true));
        r.addView(tv(o.optString("subject"),15,d==todayIdx()?Color.WHITE:NAVY,false),new LinearLayout.LayoutParams(0,-2,1));
        TextView del=tv("🗑️",16,NAVY,false);del.setMinWidth(dp(44));del.setMinHeight(dp(44));del.setGravity(Gravity.CENTER);r.addView(del);
        del.setOnClickListener(v->{JSONArray n=new JSONArray();
          for(int j=0;j<rt.length();j++){JSONObject x=rt.optJSONObject(j);if(x!=null&&x!=fo)n.put(x);}
          savePrefArr("routineItems",n);showRoutineHomework();});}}
    root.addView(tv("＋ রুটিনে ক্লাস যোগ করো",16,NAVY,true),lp(-1,-2,22));
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,8,0,4);hs.addView(chips);root.addView(hs);
    for(int d=0;d<7;d++){final int dd=d;
      TextView c=tv(DAYS_BN[d],13,routineDay==d?Color.WHITE:NAVY,true);
      c.setBackground(routineDay==d?grad(PURPLE,BLUE,20):cardBg(cardC(),20));pad(c,16,9,16,9);
      c.setMinHeight(dp(44));c.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(c,cp);
      c.setOnClickListener(v->{routineDay=dd;showRoutineHomework();});}
    LinearLayout addRow=row();root.addView(addRow,lp(-1,-2,12));
    EditText timeIn=inputField("সময় 10:00");addRow.addView(timeIn,new LinearLayout.LayoutParams(0,-2,1));
    View ag=new View(this);addRow.addView(ag,new LinearLayout.LayoutParams(dp(8),1));
    EditText subjIn=inputField("বিষয় / ক্লাস");addRow.addView(subjIn,new LinearLayout.LayoutParams(0,-2,2));
    Button add=btn("＋ যোগ করো ("+DAYS_BN[routineDay]+")",PURPLE,Color.WHITE);
    root.addView(add,lp(-1,dp(52),12));
    add.setOnClickListener(v->{String tm=timeIn.getText().toString().trim(),sj=subjIn.getText().toString().trim();
      if(sj.isEmpty()){toast("বিষয়/ক্লাসের নাম লেখো");return;}
      try{JSONObject o=new JSONObject();o.put("day",routineDay);
        o.put("time",tm.isEmpty()?"—":tm);o.put("subject",sj);rt.put(o);
        savePrefArr("routineItems",rt);toast("রুটিনে যোগ হয়েছে 🗓️");showRoutineHomework();
      }catch(Exception e){}});
    setContentView(sv);
  }

  // ---------- v3.5.0: English vocabulary trainer ----------
  static final String[][] VOCAB={
   {"Abundant","প্রচুর","plentiful","scarce","Bangladesh has abundant rainfall."},
   {"Accurate","সঠিক / নির্ভুল","exact","wrong","The answer is accurate."},
   {"Achieve","অর্জন করা","attain","fail","You can achieve your goal."},
   {"Benefit","উপকার / সুবিধা","advantage","harm","Reading has many benefits."},
   {"Challenge","চ্যালেঞ্জ / কঠিন কাজ","difficulty","ease","Every challenge teaches us."},
   {"Contribute","অবদান রাখা","give / help","take","Students contribute to society."},
   {"Crucial","অত্যন্ত গুরুত্বপূর্ণ","vital","unimportant","Time is crucial in exams."},
   {"Develop","উন্নত করা / গড়ে ওঠা","improve","decline","Develop a reading habit."},
   {"Efficient","দক্ষ / কার্যকর","effective","wasteful","Use time efficiently."},
   {"Essential","অপরিহার্য","necessary","optional","Water is essential for life."},
   {"Expand","বিস্তৃত করা","extend","reduce","Expand your vocabulary daily."},
   {"Familiar","পরিচিত","known","strange","This word is familiar to me."},
   {"Generate","তৈরি করা","produce","destroy","Solar panels generate electricity."},
   {"Gradual","ধীরে ধীরে","slow / steady","sudden","Gradual progress is real progress."},
   {"Harmful","ক্ষতিকর","damaging","helpful","Smoking is harmful."},
   {"Improve","উন্নতি করা","better","worsen","Practice improves writing."},
   {"Increase","বৃদ্ধি পাওয়া","rise","decrease","Prices increase every year."},
   {"Knowledge","জ্ঞান","learning","ignorance","Knowledge is power."},
   {"Maintain","বজায় রাখা","keep","neglect","Maintain a regular routine."},
   {"Necessary","প্রয়োজনীয়","needed","unnecessary","Sleep is necessary."},
   {"Observe","লক্ষ্য করা","notice","ignore","Observe the question carefully."},
   {"Obtain","পাওয়া / অর্জন করা","get","lose","Obtain good marks by practice."},
   {"Opportunity","সুযোগ","chance","—","Grab every opportunity."},
   {"Prevent","প্রতিরোধ করা","stop","allow","Exercise prevents disease."},
   {"Primary","প্রধান / প্রাথমিক","main","secondary","Education is a primary need."},
   {"Reduce","কমানো","lessen","increase","Reduce screen time."},
   {"Regular","নিয়মিত","routine","irregular","Regular revision helps memory."},
   {"Require","প্রয়োজন হওয়া","need","—","Success requires patience."},
   {"Significant","গুরুত্বপূর্ণ","important","minor","A significant improvement."},
   {"Similar","একই রকম","alike","different","These two words are similar."},
   {"Solution","সমাধান","answer","problem","Find a solution calmly."},
   {"Sufficient","যথেষ্ট","enough","insufficient","Sufficient sleep is needed."},
   {"Support","সমর্থন / সাহায্য","help","oppose","Family support matters."},
   {"Various","বিভিন্ন","different","same","Various subjects, one goal."},
   {"Victory","জয়","win","defeat","Victory comes after effort."},
   {"Wisdom","প্রজ্ঞা","knowledge","folly","Wisdom grows with reading."}};
  String vocabQuery="";
  void showVocab(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🔤 English শব্দভাণ্ডার",22,NAVY,true));
    root.addView(tv("HSC-তে বারবার আসা "+VOCAB.length+"টা শব্দ — বাংলা অর্থ, synonym, antonym ও উদাহরণ। চাপ দিলে কপি, নোটে সেভও করা যায়।",13,MUT,false),lp(-1,-2,12));
    Button random=btn("🎲 এলোমেলো শব্দ — নিজেকে যাচাই করো",PURPLE,Color.WHITE);
    root.addView(random,lp(-1,dp(52),14));
    random.setOnClickListener(v->{String[] w=VOCAB[new Random().nextInt(VOCAB.length)];
      new AlertDialog.Builder(this).setTitle("🔤 "+w[0])
        .setMessage("অর্থটা মনে করে বলো, তারপর দেখো।")
        .setPositiveButton("অর্থ দেখো",(d,x)->new AlertDialog.Builder(this).setTitle(w[0]+" — "+w[1])
          .setMessage("Synonym: "+w[2]+"\nAntonym: "+w[3]+"\n\nউদাহরণ: "+w[4])
          .setPositiveButton("ঠিক আছে",null).show())
        .setNegativeButton("পরে",null).show();});
    EditText search=inputField("শব্দ বা অর্থ খোঁজো — যেমন: crucial / গুরুত্বপূর্ণ");
    search.setText(vocabQuery);root.addView(search,lp(-1,-2,14));
    LinearLayout listBox=col();root.addView(listBox);
    Runnable render=()->{listBox.removeAllViews();String q=vocabQuery.trim().toLowerCase(Locale.ENGLISH);int shown=0;
      for(String[] w:VOCAB){String hay=(w[0]+" "+w[1]+" "+w[2]+" "+w[3]).toLowerCase(Locale.ENGLISH);
        if(!q.isEmpty()&&!hay.contains(q))continue;shown++;
        LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,12,16,12);
        listBox.addView(card,lp(-1,-2,10));
        card.addView(tv(w[0]+"  —  "+w[1],17,NAVY,true));
        card.addView(tv("Synonym: "+w[2]+"   •   Antonym: "+w[3],13,PURPLE,false),lp(-1,-2,5));
        card.addView(tv(w[4],13,MUT,false),lp(-1,-2,4));
        LinearLayout br=row();card.addView(br,lp(-1,-2,10));
        Button copy=btn("📋 কপি",Color.WHITE,NAVY);copy.setTextSize(13);br.addView(copy,new LinearLayout.LayoutParams(0,-2,1));
        View g=new View(this);br.addView(g,new LinearLayout.LayoutParams(dp(8),1));
        Button saveB=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);saveB.setTextSize(13);br.addView(saveB,new LinearLayout.LayoutParams(0,-2,1));
        String txt=w[0]+" — "+w[1]+"\nSynonym: "+w[2]+"\nAntonym: "+w[3]+"\nExample: "+w[4];
        copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
          cm.setPrimaryClip(ClipData.newPlainText("vocab",txt));toast("কপি হয়েছে 📋");});
        saveB.setOnClickListener(v->{try{JSONObject o=new JSONObject();o.put("id",System.currentTimeMillis());
          o.put("book","English");o.put("subject","Vocabulary");o.put("topic","শব্দভাণ্ডার");
          o.put("title",w[0]+" — "+w[1]);o.put("body",txt);o.put("tags","vocabulary,english");
          o.put("ts",System.currentTimeMillis());o.put("createdAt",System.currentTimeMillis());
          notes.put(o);save();toast("নোটে সেভ হয়েছে 🔤");}catch(Exception e){toast("সেভ হয়নি");}});}
      if(shown==0)listBox.addView(tv("কোনো শব্দ মিলল না। অন্য শব্দ লিখে খোঁজো।",14,MUT,false),lp(-1,-2,16));};
    search.addTextChangedListener(new TextWatcher(){
      public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){vocabQuery=a.toString();render.run();}
      public void afterTextChanged(Editable a){}});
    render.run();setContentView(sv);
  }

  int ictBase=10; boolean ictA=true,ictB=false;
  void showIct(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  💻 ICT সংখ্যা পদ্ধতি",22,NAVY,true));
    root.addView(tv("HSC ICT অধ্যায় ৩ — সংখ্যা লিখে তার ভিত্তি (base) বেছে নাও, বাকি তিন পদ্ধতিতে রূপান্তর দেখাবে।",13,MUT,false),lp(-1,-2,12));
    EditText in=inputField("সংখ্যা লিখো — যেমন: 25 / 11001 / 1A");root.addView(in,lp(-1,-2,14));
    LinearLayout br=row();root.addView(br,lp(-1,-2,10));
    int[] bases={2,8,10,16};String[] bn={"Binary (2)","Octal (8)","Decimal (10)","Hex (16)"};
    for(int i=0;i<4;i++){final int b=bases[i];
      Button c=btn(bn[i],ictBase==b?PURPLE:Color.WHITE,ictBase==b?Color.WHITE:NAVY);c.setTextSize(12);
      br.addView(c,new LinearLayout.LayoutParams(0,dp(48),1));
      if(i<3){View g=new View(this);br.addView(g,new LinearLayout.LayoutParams(dp(6),1));}
      c.setOnClickListener(v->{ictBase=b;showIctKeep(in.getText().toString());});}
    TextView out=tv("",16,NAVY,false);out.setBackground(cardBg(cardC(),16));pad(out,16,14,16,14);
    root.addView(out,lp(-1,-2,12));
    final String[] last={""};
    Runnable calc=()->{String t=in.getText().toString().trim().toUpperCase(Locale.ENGLISH);
      if(t.isEmpty()){out.setText("সংখ্যা লিখলেই রূপান্তর দেখাবে।");last[0]="";return;}
      try{long v=Long.parseLong(t,ictBase);
        StringBuilder sb=new StringBuilder();
        sb.append("Binary (2):  ").append(Long.toString(v,2)).append("\n");
        sb.append("Octal (8):  ").append(Long.toString(v,8)).append("\n");
        sb.append("Decimal (10):  ").append(v).append("\n");
        sb.append("Hexadecimal (16):  ").append(Long.toString(v,16).toUpperCase(Locale.ENGLISH));
        if(v>=0&&v<=255){String bin=String.format("%8s",Long.toString(v,2)).replace(' ','0');
          StringBuilder inv=new StringBuilder();for(char ch:bin.toCharArray())inv.append(ch=='0'?'1':'0');
          sb.append("\n\n8-bit binary:  ").append(bin);
          sb.append("\n1's complement:  ").append(inv);
          sb.append("\n2's complement (−").append(v).append("):  ")
            .append(String.format("%8s",Long.toString((256-v)%256,2)).replace(' ','0'));}
        out.setText(sb.toString());last[0]=sb.toString();
      }catch(Exception e){out.setText("⚠️ এই সংখ্যাটা base "+ictBase+"-এ হয় না।\nBinary-তে শুধু 0/1, Octal-এ 0–7, Decimal-এ 0–9, Hex-এ 0–9 ও A–F থাকে।");last[0]="";}};
    in.addTextChangedListener(new TextWatcher(){
      public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){calc.run();}
      public void afterTextChanged(Editable a){}});
    if(ictKeep!=null&&!ictKeep.isEmpty()){in.setText(ictKeep);in.setSelection(ictKeep.length());}
    calc.run();
    LinearLayout ar=row();root.addView(ar,lp(-1,-2,12));
    Button copy=btn("📋 ফল কপি",Color.WHITE,NAVY);ar.addView(copy,new LinearLayout.LayoutParams(0,dp(50),1));
    View g2=new View(this);ar.addView(g2,new LinearLayout.LayoutParams(dp(8),1));
    Button saveB=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);ar.addView(saveB,new LinearLayout.LayoutParams(0,dp(50),1));
    copy.setOnClickListener(v->{if(last[0].isEmpty()){toast("আগে ঠিক সংখ্যা লিখো");return;}
      android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
      cm.setPrimaryClip(ClipData.newPlainText("ict",last[0]));toast("কপি হয়েছে 📋");});
    saveB.setOnClickListener(v->{if(last[0].isEmpty()){toast("আগে ঠিক সংখ্যা লিখো");return;}
      try{JSONObject o=new JSONObject();o.put("id",System.currentTimeMillis());
        o.put("book","ICT");o.put("subject","সংখ্যা পদ্ধতি");o.put("topic","রূপান্তর");
        o.put("title","রূপান্তর: "+in.getText().toString().trim()+" (base "+ictBase+")");
        o.put("body",last[0]);o.put("tags","ict,সংখ্যা পদ্ধতি");
        o.put("ts",System.currentTimeMillis());o.put("createdAt",System.currentTimeMillis());
        notes.put(o);save();toast("নোটে সেভ হয়েছে 💻");}catch(Exception e){toast("সেভ হয়নি");}});
    root.addView(tv("🔌 লজিক গেট — A আর B বদলে ফল দেখো",18,NAVY,true),lp(-1,-2,22));
    LinearLayout gr=row();root.addView(gr,lp(-1,-2,10));
    Button aB=btn("A = "+(ictA?1:0),ictA?PURPLE:Color.WHITE,ictA?Color.WHITE:NAVY);
    gr.addView(aB,new LinearLayout.LayoutParams(0,dp(54),1));
    View g3=new View(this);gr.addView(g3,new LinearLayout.LayoutParams(dp(8),1));
    Button bB=btn("B = "+(ictB?1:0),ictB?PURPLE:Color.WHITE,ictB?Color.WHITE:NAVY);
    gr.addView(bB,new LinearLayout.LayoutParams(0,dp(54),1));
    aB.setOnClickListener(v->{ictA=!ictA;ictKeep=in.getText().toString();showIct();});
    bB.setOnClickListener(v->{ictB=!ictB;ictKeep=in.getText().toString();showIct();});
    boolean and=ictA&&ictB,or=ictA||ictB,xor=ictA^ictB;
    String gates="AND (A·B) = "+(and?1:0)+"\nOR (A+B) = "+(or?1:0)
      +"\nNOT A (Ā) = "+(!ictA?1:0)+"    NOT B (B̄) = "+(!ictB?1:0)
      +"\nNAND = "+(!and?1:0)+"\nNOR = "+(!or?1:0)
      +"\nXOR (A⊕B) = "+(xor?1:0)+"\nXNOR = "+(!xor?1:0);
    TextView gt=tv(gates,16,NAVY,false);gt.setBackground(cardBg(cardC(),16));pad(gt,16,14,16,14);
    root.addView(gt,lp(-1,-2,12));
    root.addView(tv("মনে রাখো: NAND আর NOR হলো universal gate — শুধু এদের দিয়েই সব গেট বানানো যায়। XOR-এ দুটো input আলাদা হলেই ফল 1।",13,MUT,false),lp(-1,-2,12));
    setContentView(sv);
  }
  String ictKeep="";
  void showIctKeep(String t){ictKeep=t;showIct();}


  String sylSubject="পদার্থবিজ্ঞান";
  static final String[][] SYLLABUS={
    {"পদার্থবিজ্ঞান","ভৌত জগৎ ও পরিমাপ|ভেক্টর|গতিবিদ্যা|নিউটনীয় বলবিদ্যা|কাজ, শক্তি ও ক্ষমতা|মহাকর্ষ ও অভিকর্ষ|পদার্থের গাঠনিক ধর্ম|পর্যায়বৃত্ত গতি|তরঙ্গ|আদর্শ গ্যাস ও গ্যাসের গতিতত্ত্ব|তাপগতিবিদ্যা|স্থির তড়িৎ|চল তড়িৎ|তড়িৎ প্রবাহের চৌম্বক ক্রিয়া|তড়িৎচৌম্বকীয় আবেশ|জ্যামিতিক আলোকবিজ্ঞান|ভৌত আলোকবিজ্ঞান|আধুনিক পদার্থবিজ্ঞান|পরমাণুর মডেল ও নিউক্লিয়ার পদার্থবিজ্ঞান|সেমিকন্ডাক্টর ও ইলেকট্রনিক্স|জ্যোতির্বিজ্ঞান"},
    {"রসায়ন","ল্যাবরেটরির নিরাপদ ব্যবহার|গুণগত রসায়ন|মৌলের পর্যায়বৃত্ত ধর্ম ও রাসায়নিক বন্ধন|রাসায়নিক পরিবর্তন|কর্মমুখী রসায়ন|জৈব রসায়ন|পরিমাণগত রসায়ন|তড়িৎ রসায়ন|অর্থনৈতিক রসায়ন|পরিবেশ রসায়ন"},
    {"উচ্চতর গণিত","ম্যাট্রিক্স ও নির্ণায়ক|ভেক্টর|সরলরেখা|বৃত্ত|বিন্যাস ও সমাবেশ|ত্রিকোণমিতিক অনুপাত|সংযুক্ত কোণের ত্রিকোণমিতিক অনুপাত|ফাংশন ও ফাংশনের লেখচিত্র|অন্তরীকরণ|যোগজীকরণ|জটিল সংখ্যা|বহুপদী ও বহুপদী সমীকরণ|কণিক|বিপরীত ত্রিকোণমিতিক ফাংশন|স্থিতিবিদ্যা|সমতলে বস্তুকণার গতি|সম্ভাবনা"},
    {"জীববিজ্ঞান","কোষ ও এর গঠন|কোষ বিভাজন|কোষ রসায়ন|অণুজীব|শৈবাল ও ছত্রাক|ব্রায়োফাইটা ও টেরিডোফাইটা|নগ্নবীজী ও আবৃতবীজী উদ্ভিদ|টিস্যু ও টিস্যুতন্ত্র|উদ্ভিদ শারীরস্থান|উদ্ভিদ প্রজনন|জীবপ্রযুক্তি|জীবের পরিবেশ, বিস্তার ও সংরক্ষণ|মানব শারীরস্থান: সমন্বয় ও নিয়ন্ত্রণ|মানবদেহের প্রতিরক্ষা|জিনতত্ত্ব ও বিবর্তন"},
    {"ICT","তথ্য ও যোগাযোগ প্রযুক্তি: বিশ্ব ও বাংলাদেশ প্রেক্ষিত|কমিউনিকেশন সিস্টেমস ও নেটওয়ার্কিং|সংখ্যা পদ্ধতি ও ডিজিটাল ডিভাইস|ওয়েব ডিজাইন ও HTML|প্রোগ্রামিং ভাষা|ডেটাবেজ ম্যানেজমেন্ট সিস্টেম"},
    {"বাংলা","অপরিচিতা|বিলাসী|আমার পথ|মানব-কল্যাণ|মাসি-পিসি|বায়ান্নর দিনগুলো|রেইনকোট|মহাজাগতিক কিউরেটর|নেকলেস|সোনার তরী|বিদ্রোহী|প্রতিদান|তাহারেই পড়ে মনে|আঠারো বছর বয়স|ফেব্রুয়ারি ১৯৬৯|আমি কিংবদন্তির কথা বলছি|নূরলদীনের কথা মনে পড়ে যায়|লোক-লোকান্তর|সিরাজউদ্দৌলা|লালসালু|ব্যাকরণ ও নির্মিতি"},
    {"English","Reading comprehension|Vocabulary (synonym/antonym)|Grammar: right form of verbs|Preposition|Completing sentences|Narration|Modifiers|Connectors|Punctuation & capitalization|Paragraph writing|Completing story|Graph/chart description|Formal letter/email|Dialogue writing|Summary writing"}
  };
  java.util.Set<String> sylDone(){
    java.util.Set<String> set=new java.util.HashSet<>();
    String raw=prefs().getString("syllabusDone","");
    if(raw!=null&&!raw.isEmpty())for(String k:raw.split(";"))if(!k.isEmpty())set.add(k);
    return set;
  }
  void showSyllabus(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  📚 অধ্যায় checklist",22,NAVY,true));
    java.util.Set<String> done=sylDone();
    int total=0,finished=0;
    for(String[] sub:SYLLABUS){String[] ch=sub[1].split("\\|");total+=ch.length;
      for(String c:ch)if(done.contains(sub[0]+"|"+c))finished++;}
    int pct=total==0?0:finished*100/total;
    LinearLayout sum=col();sum.setBackground(grad(PURPLE,BLUE,16));pad(sum,16,14,16,14);
    root.addView(sum,lp(-1,-2,14));
    sum.addView(tv("মোট অগ্রগতি: "+finished+"/"+total+" অধ্যায়  •  "+pct+"%",18,Color.WHITE,true));
    sum.addView(tv(pct>=100?"🎉 সব অধ্যায় শেষ! এখন revision আর মক পরীক্ষা দাও।":pct>=50?"ভালো এগোচ্ছো — বাকি অধ্যায়গুলো একে একে শেষ করো।":"অধ্যায় পড়া শেষ হলেই টিক দাও, অগ্রগতি নিজে নিজে হিসাব হবে।",13,0xFFDDD6FE,false));
    // subject chips
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,14,0,4);hs.addView(chips);root.addView(hs);
    for(String[] sub:SYLLABUS){final String name=sub[0];
      String[] ch=sub[1].split("\\|");int d=0;for(String c:ch)if(done.contains(name+"|"+c))d++;
      TextView c=tv(name+" "+d+"/"+ch.length,13,name.equals(sylSubject)?Color.WHITE:NAVY,true);
      c.setBackground(name.equals(sylSubject)?grad(PURPLE,BLUE,20):cardBg(cardC(),20));pad(c,16,9,16,9);
      c.setMinHeight(dp(44));c.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(c,cp);
      c.setOnClickListener(v->{sylSubject=name;showSyllabus();});}
    String[] cur=null;for(String[] sub:SYLLABUS)if(sub[0].equals(sylSubject))cur=sub;
    if(cur!=null){String[] ch=cur[1].split("\\|");
      for(int i=0;i<ch.length;i++){final String key=cur[0]+"|"+ch[i];final boolean isDone=done.contains(key);
        LinearLayout rc=row();rc.setBackground(cardBg(cardC(),14));pad(rc,14,12,14,12);
        rc.addView(tv(isDone?"✅":"⬜",20,NAVY,false));
        TextView t=tv("  "+(i+1)+". "+ch[i],15,isDone?MUT:NAVY,!isDone);
        if(isDone)t.setPaintFlags(t.getPaintFlags()|android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        rc.addView(t,new LinearLayout.LayoutParams(0,-2,1));
        rc.setOnClickListener(v->{java.util.Set<String> d2=sylDone();
          if(d2.contains(key))d2.remove(key);else{d2.add(key);logActivity("task");}
          prefs().edit().putString("syllabusDone",String.join(";",d2)).apply();showSyllabus();});
        root.addView(rc,lp(-1,-2,8));}}
    root.addView(tv("সৎ কথা: অধ্যায়ের তালিকা HSC সিলেবাসের সাধারণ কাঠামো অনুযায়ী — বোর্ড/বছর অনুযায়ী ছোটখাটো বদল হতে পারে, কলেজের সিলেবাসের সঙ্গে মিলিয়ে নাও। টিক দিলে আজকের লক্ষ্যে ১ পয়েন্ট যোগ হয়।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v3.8.0: mistake notebook ----------
  String mistakeFilter="বাকি", mistakeReason="ধারণা বুঝিনি";
  static final String[] MISTAKE_REASONS={"ধারণা বুঝিনি","সূত্র ভুল","হিসাবের ভুল","অসাবধানতা","সময় কম ছিল","প্রশ্ন বুঝিনি"};
  int mistakeOpenCount(){int n=0;JSONArray a=prefArr("mistakeItems");
    for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);
      if(o!=null&&!o.optBoolean("resolved"))n++;}return n;}
  void showMistakes(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🧯 ভুলের খাতা",22,NAVY,true));
    JSONArray arr=prefArr("mistakeItems");
    List<JSONObject> all=new ArrayList<>();
    for(int i=0;i<arr.length();i++){JSONObject o=arr.optJSONObject(i);if(o!=null)all.add(o);}
    Collections.sort(all,(a,b)->{int c=Boolean.compare(a.optBoolean("resolved"),b.optBoolean("resolved"));
      return c!=0?c:Long.compare(b.optLong("ts"),a.optLong("ts"));});
    int open=0;Map<String,Integer> byReason=new LinkedHashMap<>(),bySubject=new LinkedHashMap<>();
    for(JSONObject o:all){if(!o.optBoolean("resolved"))open++;
      byReason.put(o.optString("reason","অন্যান্য"),byReason.getOrDefault(o.optString("reason","অন্যান্য"),0)+1);
      String sub=o.optString("subject","সাধারণ");
      bySubject.put(sub,bySubject.getOrDefault(sub,0)+1);}
    LinearLayout sum=col();sum.setBackground(grad(0xFFDC2626,AMBER,16));pad(sum,16,14,16,14);
    root.addView(sum,lp(-1,-2,14));
    sum.addView(tv(open==0?"🎉 বাকি ভুল নেই!":"বাকি ভুল: "+open+"টা",18,Color.WHITE,true));
    sum.addView(tv("মোট "+all.size()+"টা  •  ঠিক হয়ে গেছে "+(all.size()-open)+"টা — একই ভুল আবার না করাই আসল জয়।",13,0xFFFFE4E6,false));
    if(!all.isEmpty()){
      StringBuilder why=new StringBuilder();
      for(Map.Entry<String,Integer> e:byReason.entrySet()){
        if(why.length()>0)why.append("  •  ");why.append(e.getKey()).append(": ").append(e.getValue());}
      StringBuilder subs=new StringBuilder();
      for(Map.Entry<String,Integer> e:bySubject.entrySet()){
        if(subs.length()>0)subs.append("  •  ");subs.append(e.getKey()).append(": ").append(e.getValue());}
      LinearLayout insight=col();insight.setBackground(cardBg(cardC(),14));pad(insight,14,12,14,12);
      root.addView(insight,lp(-1,-2,10));
      insight.addView(tv("🔎 কেন ভুল হচ্ছে: "+why,13,NAVY,true));
      insight.addView(tv("🎓 কোন বিষয়ে বেশি: "+subs,13,MUT,false),lp(-1,-2,5));
    }
    root.addView(tv("＋ নতুন ভুল লিখে রাখো",18,NAVY,true),lp(-1,-2,18));
    EditText subject=inputField("বিষয় — যেমন: পদার্থবিজ্ঞান");root.addView(subject,lp(-1,-2,10));
    EditText topic=inputField("টপিক — যেমন: ভেক্টর");root.addView(topic,lp(-1,-2,10));
    EditText mistake=inputField("কোথায় ভুল করেছিলে?");mistake.setMinLines(2);mistake.setGravity(Gravity.TOP);
    root.addView(mistake,lp(-1,-2,10));
    EditText correct=inputField("সঠিক পদ্ধতি / মনে রাখার কৌশল");correct.setMinLines(2);correct.setGravity(Gravity.TOP);
    root.addView(correct,lp(-1,-2,10));
    root.addView(tv("ভুলের কারণ বেছে নাও:",13,MUT,true),lp(-1,-2,12));
    HorizontalScrollView rhs=new HorizontalScrollView(this);rhs.setHorizontalScrollBarEnabled(false);
    LinearLayout rchips=row();pad(rchips,0,8,0,4);rhs.addView(rchips);root.addView(rhs);
    List<TextView> reasonChips=new ArrayList<>();
    for(String r:MISTAKE_REASONS){TextView c=tv(r,13,r.equals(mistakeReason)?Color.WHITE:NAVY,true);
      c.setBackground(r.equals(mistakeReason)?grad(0xFFDC2626,AMBER,20):cardBg(cardC(),20));
      pad(c,14,9,14,9);c.setMinHeight(dp(44));c.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);rchips.addView(c,cp);
      reasonChips.add(c);
      c.setOnClickListener(v->{mistakeReason=r;
        for(TextView x:reasonChips){boolean on=r.equals(x.getText().toString());
          x.setTextColor(on?Color.WHITE:inkC());
          x.setBackground(on?grad(0xFFDC2626,AMBER,20):cardBg(cardC(),20));}});}
    Button add=btn("💾 ভুলের খাতায় সেভ করো",PURPLE,Color.WHITE);
    root.addView(add,lp(-1,dp(52),12));
    add.setOnClickListener(v->{
      String sub=subject.getText().toString().trim(),top=topic.getText().toString().trim();
      String mis=mistake.getText().toString().trim(),cor=correct.getText().toString().trim();
      if(mis.isEmpty()){toast("আগে ভুলটা লেখো");return;}
      try{JSONObject o=new JSONObject();o.put("id",UUID.randomUUID().toString());
        o.put("subject",sub.isEmpty()?"সাধারণ":sub);o.put("topic",top.isEmpty()?"সাধারণ":top);
        o.put("mistake",mis);o.put("correct",cor);o.put("reason",mistakeReason);
        o.put("resolved",false);o.put("ts",System.currentTimeMillis());
        JSONArray a=prefArr("mistakeItems");a.put(o);savePrefArr("mistakeItems",a);
        mistakeFilter="বাকি";toast("ভুলের খাতায় সেভ হয়েছে 🧯");showMistakes();
      }catch(Exception e){toast("সেভ হয়নি");}});
    // filters
    LinearLayout fr=row();root.addView(fr,lp(-1,-2,20));
    String[] filters={"বাকি","ঠিক হয়ে গেছে","সব"};
    for(int i=0;i<filters.length;i++){final String f=filters[i];
      Button b=btn(f,f.equals(mistakeFilter)?PURPLE:Color.WHITE,f.equals(mistakeFilter)?Color.WHITE:NAVY);
      b.setTextSize(13);fr.addView(b,new LinearLayout.LayoutParams(0,dp(48),1));
      if(i<filters.length-1){View g=new View(this);fr.addView(g,new LinearLayout.LayoutParams(dp(8),1));}
      b.setOnClickListener(v->{mistakeFilter=f;showMistakes();});}
    int shown=0;
    for(JSONObject o:all){
      boolean resolved=o.optBoolean("resolved");
      if("বাকি".equals(mistakeFilter)&&resolved)continue;
      if("ঠিক হয়ে গেছে".equals(mistakeFilter)&&!resolved)continue;
      shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv((resolved?"✅ ":"🧯 ")+o.optString("subject")+" › "+o.optString("topic"),16,NAVY,true));
      card.addView(tv("কারণ: "+o.optString("reason")+"  •  "+new SimpleDateFormat("d MMM yyyy",Locale.ENGLISH).format(new Date(o.optLong("ts"))),12,MUT,false),lp(-1,-2,4));
      card.addView(tv("❌ ভুল: "+o.optString("mistake"),14,0xFFDC2626,false),lp(-1,-2,8));
      if(!o.optString("correct").isEmpty())
        card.addView(tv("✅ সঠিক: "+o.optString("correct"),14,0xFF059669,false),lp(-1,-2,6));
      LinearLayout actions=row();card.addView(actions,lp(-1,-2,12));
      Button toggle=btn(resolved?"↩️ আবার বাকি রাখো":"✅ ঠিক হয়ে গেছে",resolved?Color.WHITE:PURPLE,resolved?NAVY:Color.WHITE);
      toggle.setTextSize(13);actions.addView(toggle,new LinearLayout.LayoutParams(0,dp(48),1));
      toggle.setOnClickListener(v->{try{
        JSONArray a=prefArr("mistakeItems");
        for(int i=0;i<a.length();i++){JSONObject x=a.optJSONObject(i);
          if(x!=null&&o.optString("id").equals(x.optString("id"))){
            x.put("resolved",!resolved);if(!resolved)logActivity("task");break;}}
        savePrefArr("mistakeItems",a);showMistakes();
      }catch(Exception e){toast("বদলানো গেল না");}});
      View ag=new View(this);actions.addView(ag,new LinearLayout.LayoutParams(dp(8),1));
      Button toNote=btn("📝 নোটে সেভ",Color.WHITE,PURPLE);toNote.setTextSize(13);
      actions.addView(toNote,new LinearLayout.LayoutParams(0,dp(48),1));
      toNote.setOnClickListener(v->{try{JSONObject n=new JSONObject();long now=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","ভুলের খাতা");
        n.put("subject",o.optString("subject"));n.put("topic",o.optString("topic"));
        n.put("title","ভুল: "+o.optString("topic"));
        n.put("body","❌ আমার ভুল:\n"+o.optString("mistake")
          +"\n\n✅ সঠিক পদ্ধতি:\n"+o.optString("correct")
          +"\n\n🔎 কারণ: "+o.optString("reason"));
        n.put("tags","ভুলের খাতা");n.put("img","");n.put("ts",now);n.put("createdAt",now);
        notes.put(n);logActivity("create");save();toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("নোটে সেভ হয়নি");}});
      Button del=btn("🗑️ এই ভুলটা মুছো",Color.WHITE,0xFFDC2626);del.setTextSize(13);
      card.addView(del,lp(-1,dp(46),8));
      del.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("ভুলটা মুছবে?")
        .setMessage("মুছে ফেললে এই ভুলের লেখা আর ফিরে আসবে না।")
        .setPositiveButton("মুছো",(d,w)->{
          JSONArray a=prefArr("mistakeItems"),keep=new JSONArray();
          for(int i=0;i<a.length();i++){JSONObject x=a.optJSONObject(i);
            if(x!=null&&!o.optString("id").equals(x.optString("id")))keep.put(x);}
          savePrefArr("mistakeItems",keep);toast("মুছে গেছে");showMistakes();})
        .setNegativeButton("থাক",null).show());
    }
    if(shown==0)root.addView(tv(all.isEmpty()
      ?"এখনো কোনো ভুল লেখা হয়নি। মক পরীক্ষা বা অনুশীলনে ভুল হলেই এখানে লিখে রাখো — পরেরবার একই ভুল হবে না।"
      :"এই তালিকায় এখন কিছু নেই।",14,MUT,false),lp(-1,-2,16));
    setContentView(sv);
  }


  // ---------- v3.9.0: exam readiness planner ----------
  int examPlanDays=7;
  String buildExamPlan(int days){
    java.util.Set<String> done=sylDone();
    List<String> remaining=new ArrayList<>();
    for(String[] sub:SYLLABUS)for(String c:sub[1].split("\\|"))
      if(!done.contains(sub[0]+"|"+c))remaining.add(sub[0]+" › "+c);
    List<JSONObject> due=new ArrayList<>(),hard=new ArrayList<>();
    long now=System.currentTimeMillis();
    for(JSONObject o:list()){
      if(o.optLong("remindAt")>0&&o.optLong("remindAt")<=now+86400000L)due.add(o);
      if(o.optInt("color")==1||o.optInt("color")==5||"learning".equals(o.optString("mastery")))hard.add(o);
    }
    StringBuilder b=new StringBuilder();
    b.append("🧭 ").append(days).append(" দিনের পরীক্ষার প্রস্তুতি plan\n");
    b.append("বাকি অধ্যায়: ").append(remaining.size()).append("টা  •  বাকি ভুল: ")
      .append(mistakeOpenCount()).append("টা  •  due revision: ").append(due.size())
      .append("টা  •  কঠিন/গুরুত্বপূর্ণ নোট: ").append(hard.size()).append("টা\n\n");
    int perDay=remaining.isEmpty()?0:(int)Math.ceil((double)remaining.size()/Math.max(1,days-1));
    for(int d=1;d<=days;d++){
      b.append("📅 দিন ").append(d).append(":\n");
      if(d==days){
        b.append("• হালকা revision: সূত্র, ভুলের খাতা আর কঠিন নোট শুধু চোখ বুলাও\n");
        b.append("• মক পরীক্ষার খাতা দেখো, নতুন কঠিন অধ্যায় শুরু কোরো না\n");
        b.append("• admit card, কলম, calculator (অনুমতি থাকলে) গুছিয়ে রাখো, তাড়াতাড়ি ঘুমাও\n");
      }else{
        int from=(d-1)*perDay,to=Math.min(remaining.size(),from+perDay);
        if(from<to)for(int i=from;i<to;i++)b.append("• অধ্যায়: ").append(remaining.get(i)).append("\n");
        else b.append("• বাকি অধ্যায় নেই — পুরোনো অধ্যায়ের MCQ/CQ অনুশীলন করো\n");
        if(!due.isEmpty())b.append("• Revision নোট: ").append(due.get((d-1)%due.size()).optString("title")).append("\n");
        if(!hard.isEmpty())b.append("• কঠিন নোট: ").append(hard.get((d-1)%hard.size()).optString("title")).append("\n");
        if(mistakeOpenCount()>0)b.append("• ভুলের খাতা থেকে ").append(Math.min(3,mistakeOpenCount())).append("টা ভুল ঠিক করে আবার অনুশীলন করো\n");
        b.append("• শেষে ২৫ মিনিট সময় ধরে MCQ বা একটি CQ লেখো\n");
      }
      b.append("\n");
    }
    b.append("মনে রাখো: plan-টা তোমার checklist, ভুলের খাতা আর নোটের অবস্থা থেকে বানানো — অধ্যায় শেষ হলে checklist-এ টিক দিলে পরের plan আরও ঠিক হবে।");
    return b.toString();
  }
  void showExamReady(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🧭 পরীক্ষার প্রস্তুতি",22,NAVY,true));
    java.util.Set<String> done=sylDone();int total=0,finished=0;
    for(String[] sub:SYLLABUS){String[] ch=sub[1].split("\\|");total+=ch.length;
      for(String c:ch)if(done.contains(sub[0]+"|"+c))finished++;}
    int due=0;long now=System.currentTimeMillis();
    for(JSONObject o:list())if(o.optLong("remindAt")>0&&o.optLong("remindAt")<=now+86400000L)due++;
    LinearLayout sum=col();sum.setBackground(grad(0xFFB45309,AMBER,16));pad(sum,16,14,16,14);
    root.addView(sum,lp(-1,-2,14));
    sum.addView(tv("অধ্যায় শেষ: "+finished+"/"+total+"  •  বাকি ভুল: "+mistakeOpenCount()+"  •  due revision: "+due,17,Color.WHITE,true));
    sum.addView(tv("কত দিনে প্রস্তুতি শেষ করতে চাও বেছে নাও — বাকি কাজ দিনে ভাগ করে plan বানিয়ে দিচ্ছি।",13,0xFFFFEDD5,false),lp(-1,-2,5));
    LinearLayout dr=row();root.addView(dr,lp(-1,-2,14));
    int[] dayOptions={3,7,14,30};
    for(int i=0;i<dayOptions.length;i++){final int d=dayOptions[i];
      Button b=btn(d+" দিন",examPlanDays==d?PURPLE:Color.WHITE,examPlanDays==d?Color.WHITE:NAVY);
      dr.addView(b,new LinearLayout.LayoutParams(0,dp(50),1));
      if(i<dayOptions.length-1){View g=new View(this);dr.addView(g,new LinearLayout.LayoutParams(dp(8),1));}
      b.setOnClickListener(v->{examPlanDays=d;showExamReady();});}
    String plan=buildExamPlan(examPlanDays);
    TextView planView=tv(plan,14,NAVY,false);planView.setBackground(cardBg(cardC(),16));pad(planView,16,14,16,14);
    planView.setTextIsSelectable(true);root.addView(planView,lp(-1,-2,14));
    LinearLayout actions=row();root.addView(actions,lp(-1,-2,12));
    Button savePlan=btn("📝 plan নোটে সেভ",PURPLE,Color.WHITE);savePlan.setTextSize(13);
    actions.addView(savePlan,new LinearLayout.LayoutParams(0,dp(52),1));
    savePlan.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
      n.put("id",UUID.randomUUID().toString());n.put("book","পরীক্ষার প্রস্তুতি");
      n.put("subject","সাধারণ");n.put("topic",examPlanDays+" দিনের plan");
      n.put("title","🧭 "+examPlanDays+" দিনের revision plan");n.put("body",plan);
      n.put("tags","পরীক্ষা,revision plan");n.put("img","");n.put("ts",t);n.put("createdAt",t);
      notes.put(n);logActivity("create");save();toast("plan নোটে সেভ হয়েছে 📝");showDetail(n);
    }catch(Exception e){toast("সেভ হয়নি");}});
    View ag=new View(this);actions.addView(ag,new LinearLayout.LayoutParams(dp(8),1));
    Button copyPlan=btn("📋 plan কপি",Color.WHITE,PURPLE);copyPlan.setTextSize(13);
    actions.addView(copyPlan,new LinearLayout.LayoutParams(0,dp(52),1));
    copyPlan.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
      cm.setPrimaryClip(ClipData.newPlainText("exam plan",plan));toast("plan কপি হয়েছে ✓");});
    root.addView(tv("🎒 পরীক্ষার হলের checklist",19,NAVY,true),lp(-1,-2,22));
    String[] checks={"Admit card / registration card","কালো কলম ২টা + পেনসিল, রাবার, স্কেল","Calculator — পরীক্ষায় অনুমতি থাকলেই","ঘড়ি দেখে সময় ভাগ করার plan","প্রশ্ন পেয়ে আগে পুরোটা পড়া, সহজটা আগে","OMR-এ রোল/রেজিস্ট্রেশন নম্বর মিলিয়ে ভরাট","শেষ ১০ মিনিট খাতা ও OMR আবার দেখা"};
    java.util.Set<String> checked=new java.util.HashSet<>();
    String raw=prefs().getString("examChecklist","");
    if(raw!=null&&!raw.isEmpty())for(String x:raw.split(";"))if(!x.isEmpty())checked.add(x);
    for(String item:checks){final boolean on=checked.contains(item);
      LinearLayout rc=row();rc.setBackground(cardBg(cardC(),14));pad(rc,14,12,14,12);
      rc.addView(tv(on?"✅":"⬜",20,NAVY,false));
      TextView t=tv("  "+item,15,on?MUT:NAVY,!on);
      if(on)t.setPaintFlags(t.getPaintFlags()|android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
      rc.addView(t,new LinearLayout.LayoutParams(0,-2,1));root.addView(rc,lp(-1,-2,8));
      rc.setOnClickListener(v->{java.util.Set<String> c2=new java.util.HashSet<>();
        String r2=prefs().getString("examChecklist","");
        if(r2!=null&&!r2.isEmpty())for(String x:r2.split(";"))if(!x.isEmpty())c2.add(x);
        if(c2.contains(item))c2.remove(item);else c2.add(item);
        prefs().edit().putString("examChecklist",String.join(";",c2)).apply();showExamReady();});}
    root.addView(tv("সৎ কথা: plan-টা তোমার দেওয়া তথ্যের ওপর দাঁড়িয়ে — checklist-এ টিক, ভুলের খাতা আর revision ঠিকমতো রাখলে plan ততই কাজের হবে। পরীক্ষার নিয়ম কলেজ/বোর্ডের নির্দেশনা অনুযায়ী মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }


  // ---------- v4.0.0: Bangla grammar quick revision ----------
  static final String[][] BANGLA_GRAMMAR={
    {"ধ্বনি ও বর্ণ","স্বরধ্বনি ও ব্যঞ্জনধ্বনি","বাংলায় মৌলিক স্বরধ্বনি ৭টি: অ, আ, ই, উ, এ, ও, অ্যা। বর্ণমালায় স্বরবর্ণ ১১টি ও ব্যঞ্জনবর্ণ ৩৯টি। মনে রাখো: ধ্বনি শোনা যায়, বর্ণ লেখা হয়।"},
    {"ধ্বনি ও বর্ণ","অঘোষ ও ঘোষ ধ্বনি","প্রতি বর্গের ১ম ও ২য় ধ্বনি অঘোষ (ক, খ), ৩য় ও ৪র্থ ঘোষ (গ, ঘ)। অল্পপ্রাণ: ১ম ও ৩য়; মহাপ্রাণ: ২য় ও ৪র্থ।"},
    {"ধ্বনি ও বর্ণ","ণ-ত্ব ও ষ-ত্ব বিধান","ঋ, র, ষ-এর পরে সাধারণত ণ হয় (কৃষ্ণ, বর্ণ)। ই/উ-কারের পর প্রত্যয়ের স সাধারণত ষ হয় (ভবিষ্যৎ)। বিদেশি শব্দে এই বিধান খাটে না (কোরআন)।"},
    {"শব্দ","তৎসম, তদ্ভব, দেশি, বিদেশি","তৎসম: সংস্কৃত থেকে অবিকৃত (চন্দ্র, সূর্য)। তদ্ভব: বদলে আসা (চাঁদ, হাত)। দেশি: এ দেশের (কুলা, ঢেঁকি)। বিদেশি: অন্য ভাষা থেকে (চেয়ার, কলম)।"},
    {"শব্দ","সাধু ও চলিত রীতি","সাধুতে ক্রিয়া-সর্বনামের পূর্ণ রূপ (করিতেছে, তাহার); চলিতে সংক্ষিপ্ত রূপ (করছে, তার)। এক লেখায় দুই রীতি মেশানো যাবে না।"},
    {"সমাস","সমাসের প্রকার","সমাস ৬ প্রকার: দ্বন্দ্ব, কর্মধারয়, তৎপুরুষ, বহুব্রীহি, দ্বিগু, অব্যয়ীভাব। ব্যাসবাক্য দিয়ে সমাস নির্ণয় করতে হয়।"},
    {"সমাস","দ্বন্দ্ব ও কর্মধারয়","দ্বন্দ্ব: দুই পদেরই অর্থ প্রধান (মা-বাবা, দেনা-পাওনা)। কর্মধারয়: বিশেষণ+বিশেষ্য বা উপমান-উপমেয় (নীল আকাশ = নীলাকাশ; চাঁদের মতো মুখ = চাঁদমুখ)।"},
    {"সমাস","তৎপুরুষ ও বহুব্রীহি","তৎপুরুষে পূর্বপদের বিভক্তি লোপ পায় (গাছ থেকে পড়া = গাছপড়া)। বহুব্রীহিতে অন্য অর্থ প্রধান (দশ আনন যার = দশানন)।"},
    {"সমাস","দ্বিগু ও অব্যয়ীভাব","দ্বিগু: সংখ্যাবাচক পূর্বপদ + সমাহার (ত্রিভুজ, সপ্তাহ)। অব্যয়ীভাব: অব্যয় পূর্বে থেকে নতুন অর্থ (উপকূল, প্রতিদিন)।"},
    {"কারক","কারক ও বিভক্তি","কারক ৬ প্রকার: কর্তা, কর্ম, করণ, সম্প্রদান, অপাদান, অধিকরণ। সম্বন্ধ ও সম্বোধন কারক নয়, পদ। কে/কার দ্বারা/কাকে/কোথা থেকে/কোথায় — প্রশ্নে কারক চেনা যায়।"},
    {"কারক","করণ ও অপাদান","করণ: যার দ্বারা কাজ হয় (কলম দিয়ে লিখি)। অপাদান: যা থেকে বিচ্যুতি/শুরু (গাছ থেকে ফল পড়ে)।"},
    {"কারক","সম্প্রদান ও অধিকরণ","সম্প্রদান: স্বত্ব ত্যাগ করে দান (ভিক্ষুককে ভিক্ষা দাও)। অধিকরণ: আধার/সময়/বিষয় (ঘরে থাকি, সকালে উঠি, গণিতে ভালো)।"},
    {"সন্ধি","স্বরসন্ধি","অ/আ + অ/আ = আ (বিদ্যা+আলয়=বিদ্যালয়); ই/ঈ + ই/ঈ = ঈ; উ/ঊ + উ/ঊ = ঊ; অ/আ + ই/ঈ = এ (দেব+ইন্দ্র=দেবেন্দ্র); অ/আ + উ/ঊ = ও।"},
    {"সন্ধি","ব্যঞ্জনসন্ধি","দিক্+অন্ত=দিগন্ত; সৎ+জন=সজ্জন; উৎ+চারণ=উচ্চারণ। নিয়ম: ক্,ট্,ত্,প্-এর পর ঘোষ ধ্বনি এলে তারা গ্,ড্,দ্,ব্ হয়।"},
    {"সন্ধি","বিসর্গসন্ধি","নিঃ+চয়=নিশ্চয়; দুঃ+খ=দুঃখ (বিসর্গ থাকে); মনঃ+যোগ=মনোযোগ। বিসর্গের পর ক/খ/প/ফ থাকলে বিসর্গ সাধারণত থাকে।"},
    {"উপসর্গ","বাংলা উপসর্গ","বাংলা উপসর্গ ২১টি: অ, আ, আন, আব, ইতি, উন, কদ, কু, নি, পাতি, বি, ভর, রাম, স, সা, সু, হা ইত্যাদি। যেমন: কু+কাজ=কুকাজ, সু+দিন=সুদিন।"},
    {"উপসর্গ","তৎসম উপসর্গ","তৎসম উপসর্গ ২০টি: প্র, পরা, অপ, সম্, নি, অনু, অব, নির্, দুর্, বি, অধি, সু, উৎ, পরি, প্রতি, অভি, অতি, অপি, উপ, আ। যেমন: প্র+হার=প্রহার, উপ+কার=উপকার।"},
    {"প্রত্যয়","কৃৎ ও তদ্ধিত প্রত্যয়","ধাতুর পরে কৃৎ প্রত্যয় (কর্+অনীয়=করণীয়); শব্দের পরে তদ্ধিত প্রত্যয় (বাংলা+আলি=বাঙালি)। প্রত্যয়ে নতুন শব্দ গঠিত হয়।"},
    {"বাক্য","বাক্যের প্রকার","অর্থ অনুযায়ী বাক্য ৫ প্রকার: বিবৃতিমূলক, প্রশ্নবাচক, অনুজ্ঞাবাচক, ইচ্ছাবাচক, বিস্ময়বাচক। গঠন অনুযায়ী: সরল, জটিল, যৌগিক।"},
    {"বাক্য","উদ্দেশ্য ও বিধেয়","বাক্যে যার সম্পর্কে বলা হয় = উদ্দেশ্য; উদ্দেশ্য সম্পর্কে যা বলা হয় = বিধেয়। ‘পাখি আকাশে ওড়ে’ — পাখি উদ্দেশ্য, আকাশে ওড়ে বিধেয়।"},
    {"বাক্য","শুদ্ধ বাক্য","একই অর্থের শব্দ দুবার নয় (সকল ছাত্ররা নয়, সকল ছাত্র); কর্তা-ক্রিয়ার মিল রাখতে হয়; সাধু-চলিত মেশানো যাবে না।"},
    {"শব্দভাণ্ডার","সমার্থক ও বিপরীত শব্দ","সমার্থক: আকাশ = গগন, অম্বর, ব্যোম। বিপরীত: আলো–অন্ধকার, সুখ–দুঃখ। পরীক্ষায় বাক্যে প্রয়োগসহ আসতে পারে।"},
    {"শব্দভাণ্ডার","পারিভাষিক শব্দ","Parliament = সংসদ, Constitution = সংবিধান, Democracy = গণতন্ত্র, University = বিশ্ববিদ্যালয়, Editor = সম্পাদক।"},
    {"শব্দভাণ্ডার","এক কথায় প্রকাশ","যা আগে দেখা যায়নি = অদৃষ্টপূর্ব; যার কোনো শত্রু নেই = অজাতশত্রু; যে উপকারীর উপকার স্বীকার করে = কৃতজ্ঞ।"}
  };
  String grammarCat="সব", grammarQuery=""; boolean grammarAnswer=false; int grammarQuiz=-1;
  void showBanglaGrammar(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  📖 বাংলা ব্যাকরণ",22,NAVY,true));
    root.addView(tv("HSC বাংলা ২য় পত্রের দরকারি নিয়ম এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 সমাস, কারক, সন্ধি… খুঁজুন");
    search.setText(grammarQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){grammarQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showBanglaGrammar());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:BANGLA_GRAMMAR)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(grammarCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(grammarCat)?grad(0xFF9D174D,PURPLE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{grammarCat=c;showBanglaGrammar();});}
    // self-check quiz
    LinearLayout q=col();q.setBackground(grad(0xFF9D174D,0xFF7C3AED,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(grammarQuiz>=0){String[] g=BANGLA_GRAMMAR[grammarQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — নিয়মটা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(grammarAnswer)q.addView(tv(g[2],14,0xFFFFE4E6,false),lp(-1,-2,8));
      Button ans=btn(grammarAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF9D174D);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{grammarAnswer=!grammarAnswer;showBanglaGrammar();});}
    Button rnd=btn(grammarQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF9D174D);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{grammarQuiz=new Random().nextInt(BANGLA_GRAMMAR.length);grammarAnswer=false;showBanglaGrammar();});
    int shown=0;
    for(String[] g:BANGLA_GRAMMAR){
      if(!grammarCat.equals("সব")&&!g[0].equals(grammarCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:grammarQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF9D174D,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","বাংলা ব্যাকরণ");
        n.put("subject","বাংলা");n.put("topic",g[0]);n.put("title","📖 "+g[1]);
        n.put("body",g[2]);n.put("tags","বাংলা,ব্যাকরণ,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF9D174D);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("bangla grammar",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("bangla grammar",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — বিস্তারিত ও ব্যতিক্রমের জন্য বোর্ড বই/ব্যাকরণ বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v4.1.0: Biology quick revision ----------
  static final String[][] BIOLOGY={
    {"কোষ","কোষ তত্ত্ব ও প্রকার","সব জীব কোষ দিয়ে তৈরি; নতুন কোষ পুরোনো কোষ থেকে আসে। প্রোক্যারিওটিক কোষে প্রকৃত নিউক্লিয়াস নেই (ব্যাকটেরিয়া); ইউক্যারিওটিক কোষে আবরণীঘেরা নিউক্লিয়াস থাকে।"},
    {"কোষ","মাইটোকন্ড্রিয়া ও ATP","মাইটোকন্ড্রিয়া শ্বসনে ATP তৈরি করে — কোষের শক্তিঘর। ATP ভাঙলে শক্তি মুক্ত হয়, যা কোষের কাজে লাগে।"},
    {"কোষ","রাইবোসোম ও প্রোটিন","রাইবোসোমে প্রোটিন সংশ্লেষণ হয়। DNA-র নির্দেশ mRNA হয়ে রাইবোসোমে পৌঁছায়; tRNA অ্যামিনো অ্যাসিড আনে।"},
    {"কোষ","ক্লোরোপ্লাস্ট ও সালোকসংশ্লেষণ","ক্লোরোপ্লাস্টে ক্লোরোফিল থাকে; সেখানে আলোক শক্তি দিয়ে CO₂ ও পানি থেকে গ্লুকোজ তৈরি হয়, O₂ নির্গত হয়।"},
    {"কোষ","মাইটোসিস ও মিয়োসিস","মাইটোসিসে এক কোষ থেকে একই ক্রোমোজোমসংখ্যার ২টি কোষ হয় (বৃদ্ধি/মেরামত)। মিয়োসিসে ক্রোমোজোম অর্ধেক হয়, ৪টি গ্যামেট তৈরি হয় (জনন)।"},
    {"কোষ","অভিস্রবণ (Osmosis)","অর্ধভেদ্য ঝিল্লি দিয়ে পানি কম ঘনত্বের দ্রবণ থেকে বেশি ঘনত্বের দিকে যায়। উদ্ভিদকোষে পানি ঢুকলে টার্জিড, বের হলে প্লাজমোলাইসিস হয়।"},
    {"জিনতত্ত্ব","DNA ও RNA","DNA দ্বি-সূত্রক, বেস A-T ও G-C; RNA এক-সূত্রক, T-এর বদলে U থাকে। DNA-তে বংশগতির তথ্য সংরক্ষিত থাকে।"},
    {"জিনতত্ত্ব","মেন্ডেলের সূত্র","পৃথকীকরণ: গ্যামেট তৈরিতে অ্যালিল আলাদা হয়। স্বাধীন বিন্যাস: ভিন্ন জিনের অ্যালিল স্বাধীনভাবে মেশে। একসংকর ক্রসে F₂ ফেনোটাইপ অনুপাত ৩:১।"},
    {"জিনতত্ত্ব","লিঙ্গ নির্ধারণ","মানুষের দেহকোষে ৪৬টি ক্রোমোজোম (২৩ জোড়া)। নারী XX, পুরুষ XY; সন্তানের লিঙ্গ নির্ধারণ করে বাবার শুক্রাণু (X বা Y)।"},
    {"জিনতত্ত্ব","প্রকট ও প্রচ্ছন্ন বৈশিষ্ট্য","প্রকট অ্যালিল একটি থাকলেই প্রকাশ পায় (A); প্রচ্ছন্ন প্রকাশ পেতে দুটিই লাগে (aa)। জিনোটাইপ = জিনের গঠন, ফেনোটাইপ = প্রকাশিত বৈশিষ্ট্য।"},
    {"মানবদেহ","হৃৎপিণ্ড ও রক্তসঞ্চালন","হৃৎপিণ্ডের ৪টি প্রকোষ্ঠ: ২ অলিন্দ, ২ নিলয়। বাম নিলয় থেকে অক্সিজেনসমৃদ্ধ রক্ত সারা দেহে যায়; ফুসফুসীয় ধমনি ব্যতিক্রম — CO₂সমৃদ্ধ রক্ত বহন করে।"},
    {"মানবদেহ","রক্তের উপাদান","রক্তে প্লাজমা ও রক্তকণিকা থাকে। লোহিত কণিকায় হিমোগ্লোবিন O₂ বহন করে; শ্বেত কণিকা প্রতিরোধে; অনুচক্রিকা রক্ত জমাট বাঁধতে সাহায্য করে।"},
    {"মানবদেহ","স্নায়ু ও প্রতিবর্ত ক্রিয়া","নিউরন স্নায়ু আবেগ বহন করে। প্রতিবর্ত ক্রিয়ায় উদ্দীপনা মেরুদণ্ড হয়ে দ্রুত সাড়া দেয় — মস্তিষ্কের সিদ্ধান্তের অপেক্ষা করে না।"},
    {"মানবদেহ","হরমোন: ইনসুলিন ও থাইরক্সিন","অগ্ন্যাশয়ের ইনসুলিন রক্তে গ্লুকোজ কমায়; কম হলে ডায়াবেটিস হয়। থাইরয়েডের থাইরক্সিন বিপাক নিয়ন্ত্রণ করে; আয়োডিনের অভাবে গলগণ্ড হতে পারে।"},
    {"মানবদেহ","কিডনি ও নেফ্রন","কিডনির গঠনমূলক একক নেফ্রন। পরিস্রাবণ ও পুনঃশোষণের মাধ্যমে ইউরিয়া ও অতিরিক্ত পানি মূত্র হিসেবে বের হয়; দরকারি গ্লুকোজ পুনঃশোষিত হয়।"},
    {"মানবদেহ","ফুসফুস ও গ্যাস বিনিময়","অ্যালভিওলাইয়ে গ্যাস বিনিময় হয় — O₂ রক্তে ঢোকে, CO₂ বের হয়। পাতলা প্রাচীর ও বিশাল পৃষ্ঠতল বিনিময় দ্রুত করে।"},
    {"উদ্ভিদ","সালোকসংশ্লেষণের সমীকরণ","6CO₂ + 12H₂O →(আলো, ক্লোরোফিল) C₆H₁₂O₆ + 6O₂ + 6H₂O। আলোক পর্যায়ে ATP/NADPH, অন্ধকার পর্যায়ে (ক্যালভিন চক্র) গ্লুকোজ তৈরি হয়।"},
    {"উদ্ভিদ","শ্বসন: সবাত ও অবাত","সবাত শ্বসনে O₂ দিয়ে গ্লুকোজ ভেঙে বেশি ATP পাওয়া যায়। অবাতে (গাঁজন) কম শক্তি মেলে; ঈস্টে অ্যালকোহল, পেশিতে ল্যাকটিক অ্যাসিড তৈরি হয়।"},
    {"উদ্ভিদ","জাইলেম ও ফ্লোয়েম","জাইলেম মূল থেকে পানি ও খনিজ লবণ পাতায় তোলে; ফ্লোয়েম পাতায় তৈরি খাদ্য সারা উদ্ভিদে পৌঁছায়।"},
    {"উদ্ভিদ","উদ্ভিদ হরমোন","অক্সিন বৃদ্ধি ও আলোর দিকে বাঁক নিয়ন্ত্রণ করে; জিব্বেরেলিন কাণ্ড লম্বা করে; অ্যাবসিসিক অ্যাসিড বৃদ্ধি রোধ ও পাতা ঝরায় ভূমিকা রাখে।"},
    {"পরিবেশ","খাদ্য শৃঙ্খল ও শক্তি","উৎপাদক → তৃণভোজী → মাংসাশী। প্রতি ধাপে প্রায় ৯০% শক্তি তাপ হিসেবে হারায়, মাত্র ~১০% পরের ধাপে যায় — তাই শৃঙ্খল লম্বা হয় না।"},
    {"পরিবেশ","বাস্তুতন্ত্র ও জীববৈচিত্র্য","বাস্তুতন্ত্র = জীবসম্প্রদায় + পরিবেশ। জীববৈচিত্র্য বেশি হলে বাস্তুতন্ত্র স্থিতিশীল থাকে; বাসস্থান ধ্বংস এর সবচেয়ে বড় হুমকি।"},
    {"রোগ ও প্রতিরোধ","অ্যান্টিজেন ও অ্যান্টিবডি","অ্যান্টিজেন বাইরের ক্ষতিকর উপাদান; শ্বেত কণিকা তার বিরুদ্ধে অ্যান্টিবডি তৈরি করে। টিকা দিলে স্মৃতিকোষ তৈরি হয়, পরে দ্রুত সাড়া মেলে।"},
    {"রোগ ও প্রতিরোধ","ভাইরাস ও ব্যাকটেরিয়া","ভাইরাস জীবন্ত কোষের বাইরে বংশবৃদ্ধি করতে পারে না, অ্যান্টিবায়োটিকে মরে না। ব্যাকটেরিয়া এককোষী জীব; অনেক ব্যাকটেরিয়ার রোগে অ্যান্টিবায়োটিক কাজ করে।"}
  };
  String bioCat="সব", bioQuery=""; boolean bioAnswer=false; int bioQuiz=-1;
  void showBiology(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🧬 জীববিজ্ঞান",22,NAVY,true));
    root.addView(tv("HSC জীববিজ্ঞানের দরকারি ধারণা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 কোষ, DNA, ইনসুলিন… খুঁজুন");
    search.setText(bioQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){bioQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showBiology());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:BIOLOGY)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(bioCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(bioCat)?grad(0xFF15803D,PURPLE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{bioCat=c;showBiology();});}
    LinearLayout q=col();q.setBackground(grad(0xFF15803D,0xFF0F766E,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(bioQuiz>=0){String[] g=BIOLOGY[bioQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — ধারণাটা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(bioAnswer)q.addView(tv(g[2],14,0xFFDCFCE7,false),lp(-1,-2,8));
      Button ans=btn(bioAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF15803D);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{bioAnswer=!bioAnswer;showBiology();});}
    Button rnd=btn(bioQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF15803D);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{bioQuiz=new Random().nextInt(BIOLOGY.length);bioAnswer=false;showBiology();});
    int shown=0;
    for(String[] g:BIOLOGY){
      if(!bioCat.equals("সব")&&!g[0].equals(bioCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:bioQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF15803D,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","জীববিজ্ঞান");
        n.put("subject","জীববিজ্ঞান");n.put("topic",g[0]);n.put("title","🧬 "+g[1]);
        n.put("body",g[2]);n.put("tags","জীববিজ্ঞান,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF15803D);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("biology",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("biology",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — চিত্র ও বিস্তারিতের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v4.2.0: Chemistry quick revision ----------
  static final String[][] CHEMISTRY={
    {"মোল ও স্টয়কিওমেট্রি","মোল ও অ্যাভোগাড্রো সংখ্যা","১ মোলে 6.022×10²³টি কণা থাকে (অ্যাভোগাড্রো সংখ্যা)। মোল সংখ্যা n = ভর (g) ÷ মোলার ভর (g/mol)। STP-তে ১ মোল গ্যাসের আয়তন 22.4 L।"},
    {"মোল ও স্টয়কিওমেট্রি","শতকরা সংযুতি ও স্থূল সংকেত","মৌলের শতকরা ভর = (মৌলের মোট ভর ÷ যৌগের মোলার ভর) × ১০০। স্থূল সংকেত মৌলের সরলতম পূর্ণসংখ্যা অনুপাত; আণবিক সংকেত = স্থূল সংকেত × n।"},
    {"মোল ও স্টয়কিওমেট্রি","সীমাবদ্ধ বিক্রিয়ক (Limiting reagent)","যে বিক্রিয়ক আগে শেষ হয়, সেটাই উৎপাদের পরিমাণ ঠিক করে। দুই বিক্রিয়কের মোল অনুপাত সমীকরণের সহগের সঙ্গে মিলিয়ে দেখতে হয়।"},
    {"পরমাণু ও পর্যায়","ইলেকট্রন বিন্যাস","ইলেকট্রন শক্তিস্তর অনুযায়ী বসে: 1s, 2s, 2p, 3s, 3p, 4s, 3d… (Aufbau)। s-এ ২, p-তে ৬, d-তে ১০, f-এ ১৪টি ইলেকট্রন ধরে। ব্যতিক্রম: Cr ও Cu-তে অর্ধপূর্ণ/পূর্ণ d স্থিতিশীল।"},
    {"পরমাণু ও পর্যায়","পর্যায়বৃত্ত ধর্ম","পর্যায়ে বাম থেকে ডানে পারমাণবিক আকার কমে, আয়নিকরণ শক্তি ও তড়িৎঋণাত্মকতা বাড়ে। গ্রুপে উপর থেকে নিচে আকার বাড়ে, আয়নিকরণ শক্তি কমে।"},
    {"পরমাণু ও পর্যায়","আইসোটোপ, আইসোবার, আইসোটোন","আইসোটোপ: প্রোটন সমান, নিউট্রন ভিন্ন (¹²C, ¹⁴C)। আইসোবার: ভরসংখ্যা সমান। আইসোটোন: নিউট্রন সংখ্যা সমান।"},
    {"বন্ধন","আয়নিক ও সমযোজী বন্ধন","ধাতু ইলেকট্রন দিয়ে আয়নিক বন্ধন গড়ে (NaCl) — উচ্চ গলনাঙ্ক, গলিত/দ্রবণে তড়িৎ পরিবহন করে। অধাতুরা ইলেকট্রন ভাগ করে সমযোজী বন্ধন গড়ে (H₂O, CO₂)।"},
    {"বন্ধন","হাইড্রোজেন বন্ধন","H যখন F, O বা N-এর সঙ্গে যুক্ত থাকে, তখন পাশের অণুর F/O/N-এর সঙ্গে দুর্বল আকর্ষণ হয়। এজন্যই পানির স্ফুটনাঙ্ক বেশি ও বরফ পানিতে ভাসে।"},
    {"দ্রবণ ও ঘনমাত্রা","মোলারিটি ও মোলালিটি","মোলারিটি M = দ্রাবের মোল ÷ দ্রবণের আয়তন (L)। মোলালিটি m = দ্রাবের মোল ÷ দ্রাবকের ভর (kg)। লঘুকরণে M₁V₁ = M₂V₂।"},
    {"দ্রবণ ও ঘনমাত্রা","ppm ও শতকরা ঘনমাত্রা","ppm = (দ্রাবের ভর ÷ দ্রবণের ভর) × 10⁶। ভর/আয়তন শতকরা = ১০০ mL দ্রবণে দ্রাবের গ্রাম। পানির কঠোরতা CaCO₃ হিসেবে ppm-এ প্রকাশ করা হয়।"},
    {"অম্ল-ক্ষার","pH ও pOH","pH = −log[H⁺]। ২৫°C-এ pH + pOH = 14। pH < 7 অম্লীয়, = 7 নিরপেক্ষ, > 7 ক্ষারীয়। pH ১ কমলে [H⁺] ১০ গুণ বাড়ে।"},
    {"অম্ল-ক্ষার","বাফার দ্রবণ","দুর্বল অম্ল ও তার লবণ (বা দুর্বল ক্ষার ও তার লবণ) মিলে বাফার হয় — অল্প অম্ল/ক্ষার যোগ করলেও pH প্রায় বদলায় না। রক্তের বাফার H₂CO₃/HCO₃⁻।"},
    {"অম্ল-ক্ষার","টাইট্রেশন ও নির্দেশক","জানা ঘনমাত্রার দ্রবণ দিয়ে অজানা ঘনমাত্রা বের করা হয়; সমাপ্তি বিন্দুতে নির্দেশকের রং বদলায়। শক্তিশালী অম্ল-ক্ষারে মিথাইল অরেঞ্জ/ফেনলফথ্যালিন, দুর্বল অম্লে ফেনলফথ্যালিন ভালো।"},
    {"জারণ-বিজারণ","জারণ সংখ্যা","মুক্ত মৌলের জারণ সংখ্যা ০; যৌগে O সাধারণত −2 (পারঅক্সাইডে −1), H সাধারণত +1 (ধাতব হাইড্রাইডে −1)। সব জারণ সংখ্যার যোগফল = যৌগ/আয়নের চার্জ।"},
    {"জারণ-বিজারণ","জারণ ও বিজারণ","জারণ = ইলেকট্রন হারানো (জারণ সংখ্যা বাড়ে); বিজারণ = ইলেকট্রন পাওয়া (কমে)। যে জারণ ঘটায় সে নিজে বিজারিত হয় (জারণক)। মনে রাখো: OIL RIG।"},
    {"তড়িৎ রসায়ন","গ্যালভানিক কোষ ও লবণ সেতু","অ্যানোডে জারণ, ক্যাথোডে বিজারণ হয়। ড্যানিয়েল কোষে Zn অ্যানোড, Cu ক্যাথোড, E°cell ≈ +1.10 V। লবণ সেতু আয়নের ভারসাম্য রাখে।"},
    {"তড়িৎ রসায়ন","ফ্যারাডের সূত্র","তড়িৎ বিশ্লেষণে জমা ভর w = (E × I × t) ÷ 96500, যেখানে E = তুল্যাংক ভর, 96500 C = ১ ফ্যারাডে (১ মোল ইলেকট্রনের চার্জ)।"},
    {"রাসায়নিক সাম্য","লা শাতালিয়ের নীতি","সাম্যাবস্থায় চাপ/তাপমাত্রা/ঘনমাত্রা বদলালে সিস্টেম সেই বদল কমানোর দিকে সরে। NH₃ তৈরিতে (হ্যাবার) উচ্চ চাপ ও মাঝারি তাপমাত্রা লাগে; বিক্রিয়াটি তাপোৎপাদী।"},
    {"রাসায়নিক সাম্য","Kc ও Kp","Kc = উৎপাদের ঘনমাত্রার গুণফল ÷ বিক্রিয়কের ঘনমাত্রার গুণফল (সহগ ঘাত হিসেবে)। Kp = Kc(RT)^Δn, Δn = গ্যাসীয় উৎপাদ − গ্যাসীয় বিক্রিয়কের মোল পার্থক্য।"},
    {"জৈব রসায়ন","কার্যকরী মূলক চেনা","−OH অ্যালকোহল, −CHO অ্যালডিহাইড, >C=O কিটোন, −COOH কার্বক্সিলিক এসিড, −NH₂ অ্যামিন, −COO− এস্টার। কার্যকরী মূলকই যৌগের রাসায়নিক ধর্ম ঠিক করে।"},
    {"জৈব রসায়ন","অ্যালকেন, অ্যালকিন, অ্যালকাইন","অ্যালকেন CₙH₂ₙ₊₂ (একক বন্ধন), অ্যালকিন CₙH₂ₙ (দ্বিবন্ধন), অ্যালকাইন CₙH₂ₙ₋₂ (ত্রিবন্ধন)। অ্যালকিন/অ্যালকাইন ব্রোমিন পানির রং মুছে দেয় (অসম্পৃক্ততার পরীক্ষা)।"},
    {"জৈব রসায়ন","সমাবয়বতা (Isomerism)","একই আণবিক সংকেত কিন্তু গঠন ভিন্ন হলে সমাবয়বী বলে। যেমন C₄H₁₀-এর n-বিউটেন ও আইসোবিউটেন; C₂H₆O-এর ইথানল ও ডাইমিথাইল ইথার।"},
    {"জৈব রসায়ন","এস্টার ও সাবান","এসিড + অ্যালকোহল → এস্টার + পানি (এস্টারিফিকেশন, সুগন্ধি)। তেল/চর্বি + NaOH → সাবান + গ্লিসারিন (সাবানীকরণ)।"},
    {"পরিমাণগত","গ্যাস সূত্র","বয়েল: P₁V₁ = P₂V₂ (T স্থির)। চার্লস: V₁/T₁ = V₂/T₂ (P স্থির, T কেলভিনে)। আদর্শ গ্যাস: PV = nRT, R = 0.0821 L·atm/(mol·K)।"}
  };
  String chemCat="সব", chemQuery=""; boolean chemAnswer=false; int chemQuiz=-1;
  void showChemistry(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  ⚗️ রসায়ন",22,NAVY,true));
    root.addView(tv("HSC রসায়নের দরকারি ধারণা ও সূত্র এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 মোল, pH, বাফার… খুঁজুন");
    search.setText(chemQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){chemQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showChemistry());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:CHEMISTRY)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(chemCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(chemCat)?grad(0xFF0369A1,PURPLE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{chemCat=c;showChemistry();});}
    LinearLayout q=col();q.setBackground(grad(0xFF0369A1,0xFF0F766E,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(chemQuiz>=0){String[] g=CHEMISTRY[chemQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — ধারণাটা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(chemAnswer)q.addView(tv(g[2],14,0xFFE0F2FE,false),lp(-1,-2,8));
      Button ans=btn(chemAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF0369A1);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{chemAnswer=!chemAnswer;showChemistry();});}
    Button rnd=btn(chemQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF0369A1);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{chemQuiz=new Random().nextInt(CHEMISTRY.length);chemAnswer=false;showChemistry();});
    int shown=0;
    for(String[] g:CHEMISTRY){
      if(!chemCat.equals("সব")&&!g[0].equals(chemCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:chemQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF0369A1,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","রসায়ন");
        n.put("subject","রসায়ন");n.put("topic",g[0]);n.put("title","⚗️ "+g[1]);
        n.put("body",g[2]);n.put("tags","রসায়ন,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF0369A1);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("chemistry",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("chemistry",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — হিসাবের ধাপ ও ব্যতিক্রমের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v4.3.0: Physics quick revision ----------
  static final String[][] PHYSICS={
    {"ভেক্টর","ভেক্টরের উপাংশ ও লব্ধি","ভেক্টর A-এর উপাংশ Ax = A cosθ, Ay = A sinθ। দুই ভেক্টরের লব্ধির মান R = √(A²+B²+2AB cosθ); একই দিকে θ=0 হলে R=A+B, বিপরীত দিকে R=|A−B|।"},
    {"ভেক্টর","ডট ও ক্রস গুণফল","ডট: A·B = AB cosθ (স্কেলার; লম্ব হলে ০)। ক্রস: |A×B| = AB sinθ, দিক ডান-হাত নিয়মে; সমান্তরাল হলে ০। কাজ W = F·s ডট গুণফল, টর্ক τ = r×F ক্রস গুণফল।"},
    {"নিউটনীয় বলবিদ্যা","নিউটনের সূত্র ও ভরবেগ","F = ma; ভরবেগ p = mv। বল = ভরবেগের পরিবর্তনের হার, ঘাত J = FΔt = Δp। বাইরের বল না থাকলে মোট ভরবেগ সংরক্ষিত থাকে (সংঘর্ষ/বিস্ফোরণ)।"},
    {"নিউটনীয় বলবিদ্যা","ঘর্ষণ বল","স্থির ঘর্ষণের সর্বোচ্চ মান fs(max) = μsN, গতীয় ঘর্ষণ fk = μkN; সাধারণত μs > μk। ঘর্ষণ সবসময় আপেক্ষিক গতির বিপরীতে কাজ করে, ক্ষেত্রফলের ওপর নির্ভর করে না।"},
    {"নিউটনীয় বলবিদ্যা","বৃত্তীয় গতি ও কেন্দ্রমুখী বল","কেন্দ্রমুখী ত্বরণ a = v²/r = ω²r, বল F = mv²/r — সবসময় কেন্দ্রের দিকে। ব্যাংকিং কোণ tanθ = v²/(rg)। কৌণিক বেগ ω = 2π/T = 2πf।"},
    {"কাজ, শক্তি ও ক্ষমতা","কাজ ও গতিশক্তি উপপাদ্য","কাজ W = Fs cosθ। গতিশক্তি Ek = ½mv², বিভবশক্তি Ep = mgh। মোট কাজ = গতিশক্তির পরিবর্তন। ক্ষমতা P = W/t = Fv।"},
    {"কাজ, শক্তি ও ক্ষমতা","শক্তির সংরক্ষণ ও সংঘর্ষ","ঘর্ষণ না থাকলে Ek+Ep ধ্রুব থাকে। স্থিতিস্থাপক সংঘর্ষে ভরবেগ ও গতিশক্তি দুটোই সংরক্ষিত; অস্থিতিস্থাপকে শুধু ভরবেগ সংরক্ষিত, কিছু শক্তি তাপ/শব্দে যায়।"},
    {"মহাকর্ষ ও অভিকর্ষ","মহাকর্ষ সূত্র ও g-এর পরিবর্তন","F = G m₁m₂/r², G = 6.67×10⁻¹¹ Nm²/kg²। উচ্চতায় g কমে: g' = g(R/(R+h))²; গভীরতায় g' = g(1−d/R)। মেরুতে g বেশি, বিষুবে কম।"},
    {"মহাকর্ষ ও অভিকর্ষ","মুক্তিবেগ ও কৃত্রিম উপগ্রহ","মুক্তিবেগ ve = √(2gR) ≈ 11.2 km/s (পৃথিবী)। নিকট কক্ষপথে উপগ্রহের বেগ v = √(gR) ≈ 7.9 km/s; কেপলারের সূত্র T² ∝ r³।"},
    {"পর্যায়বৃত্ত গতি","সরল ছন্দিত গতি (SHM)","সরণ x = A sin(ωt+φ), সর্বোচ্চ বেগ vmax = ωA, সর্বোচ্চ ত্বরণ amax = ω²A। সরল দোলকের পর্যায়কাল T = 2π√(L/g); স্প্রিংয়ের T = 2π√(m/k)।"},
    {"পর্যায়বৃত্ত গতি","তরঙ্গ ও শব্দ","v = fλ। শব্দের বেগ বাতাসে ≈ 332 m/s (0°C-এ), তাপমাত্রা বাড়লে বাড়ে। বিট কম্পাঙ্ক = দুই কম্পাঙ্কের পার্থক্য। ডপলার ক্রিয়ায় উৎস কাছে এলে কম্পাঙ্ক বাড়ে।"},
    {"তাপ ও গ্যাস","তাপগতিবিদ্যার প্রথম সূত্র","ΔQ = ΔU + ΔW — দেওয়া তাপ = অভ্যন্তরীণ শক্তির বৃদ্ধি + কৃত কাজ। সমোষ্ণ প্রক্রিয়ায় ΔU=0, রুদ্ধতাপীয় প্রক্রিয়ায় ΔQ=0। কার্নো দক্ষতা η = 1 − T₂/T₁ (কেলভিনে)।"},
    {"তাপ ও গ্যাস","গ্যাসের গতিতত্ত্ব","PV = nRT; অণুর গড় গতিশক্তি = (3/2)kT — শুধু তাপমাত্রার ওপর নির্ভর করে। rms বেগ vrms = √(3RT/M)। তাপমাত্রা অবশ্যই কেলভিনে নিতে হয়।"},
    {"স্থির তড়িৎ","কুলম্ব সূত্র ও তড়িৎ ক্ষেত্র","F = (1/4πε₀)·q₁q₂/r²। ক্ষেত্র প্রাবল্য E = F/q; বিন্দু চার্জের জন্য E = (1/4πε₀)·q/r²। বিভব V = (1/4πε₀)·q/r, আর E = −dV/dr।"},
    {"স্থির তড়িৎ","ধারক ও ধারকত্ব","C = Q/V; সমান্তরাল পাত ধারক C = ε₀A/d। সঞ্চিত শক্তি U = ½CV²। শ্রেণিতে 1/C = Σ1/Cᵢ, সমান্তরালে C = ΣCᵢ (রোধের ঠিক উল্টো)।"},
    {"চল তড়িৎ","ওহম সূত্র ও রোধ","V = IR; রোধ R = ρL/A। শ্রেণিতে R = ΣRᵢ (তড়িৎপ্রবাহ একই), সমান্তরালে 1/R = Σ1/Rᵢ (বিভব একই)। তাপশক্তি H = I²Rt, ক্ষমতা P = VI = I²R।"},
    {"চল তড়িৎ","কিরশফ সূত্র ও হুইটস্টোন ব্রিজ","সংযোগবিন্দুতে আগত প্রবাহের যোগফল = নির্গত প্রবাহের যোগফল; বদ্ধ লুপে বিভব পরিবর্তনের বীজগাণিতিক যোগফল শূন্য। ব্রিজে ভারসাম্যে P/Q = R/S, গ্যালভানোমিটারে প্রবাহ শূন্য।"},
    {"চুম্বক ও আবেশ","চৌম্বক বল ও লরেঞ্জ বল","চার্জের ওপর বল F = qvB sinθ, দিক v ও B দুটোরই লম্ব। তারের ওপর বল F = BIL sinθ। বৃত্তীয় পথের ব্যাসার্ধ r = mv/(qB)।"},
    {"চুম্বক ও আবেশ","ফ্যারাডে ও লেঞ্জের সূত্র","আবিষ্ট emf e = −N·ΔΦ/Δt; ঋণাত্মক চিহ্ন লেঞ্জের সূত্র — আবিষ্ট প্রবাহ চুম্বক ফ্লাক্সের পরিবর্তনকে বাধা দেয়। স্ব-আবেশে e = −L·dI/dt।"},
    {"জ্যামিতিক আলোকবিজ্ঞান","প্রতিসরণ ও পূর্ণ অভ্যন্তরীণ প্রতিফলন","স্নেলের সূত্র: n₁ sinθ₁ = n₂ sinθ₂। ঘন থেকে লঘু মাধ্যমে সংকট কোণ sinθc = n₂/n₁; আপতন কোণ এর বেশি হলে পূর্ণ অভ্যন্তরীণ প্রতিফলন (অপটিক্যাল ফাইবার)।"},
    {"জ্যামিতিক আলোকবিজ্ঞান","লেন্স ও ক্ষমতা","লেন্স সূত্র 1/f = 1/v − 1/u (চিহ্নের নিয়ম মেনে)। ক্ষমতা P = 1/f (মিটারে), একক ডায়োপ্টার। বিবর্ধন m = v/u। উত্তল লেন্সের f ধনাত্মক, অবতলের ঋণাত্মক।"},
    {"ভৌত আলোকবিজ্ঞান","ব্যতিচার ও অপবর্তন","ইয়ংয়ের দ্বি-চিরে ডোরা প্রস্থ β = λD/d। গঠনমূলক ব্যতিচারে পথ-পার্থক্য = nλ, ধ্বংসাত্মকে = (2n−1)λ/2। একক চিরে প্রথম সর্বনিম্ন: a sinθ = λ।"},
    {"আধুনিক পদার্থবিজ্ঞান","আলোক তড়িৎ ক্রিয়া ও ডি ব্রগলি","আইনস্টাইন: hf = φ + Ek(max); কম্পাঙ্ক থ্রেশহোল্ডের নিচে হলে তীব্রতা যতই হোক ইলেকট্রন বের হয় না। ডি ব্রগলি তরঙ্গদৈর্ঘ্য λ = h/(mv)।"},
    {"আধুনিক পদার্থবিজ্ঞান","পরমাণু, তেজস্ক্রিয়তা ও সেমিকন্ডাক্টর","হাইড্রোজেনের শক্তিস্তর En = −13.6/n² eV। অর্ধায়ুতে তেজস্ক্রিয় পরমাণু অর্ধেক হয়: N = N₀(½)^(t/T½)। p-n জাংশন একদিকে প্রবাহ দেয় (রেক্টিফায়ার); ট্রানজিস্টরে কারেন্ট গেইন β = Ic/Ib।"}
  };
  String physCat="সব", physQuery=""; boolean physAnswer=false; int physQuiz=-1;
  void showPhysics(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🚀 পদার্থবিজ্ঞান",22,NAVY,true));
    root.addView(tv("HSC পদার্থবিজ্ঞানের দরকারি ধারণা ও সূত্র এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 ভেক্টর, ভরবেগ, ওহম… খুঁজুন");
    search.setText(physQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){physQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showPhysics());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:PHYSICS)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(physCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(physCat)?grad(0xFF4338CA,PURPLE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{physCat=c;showPhysics();});}
    LinearLayout q=col();q.setBackground(grad(0xFF4338CA,0xFF6D28D9,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(physQuiz>=0){String[] g=PHYSICS[physQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — ধারণাটা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(physAnswer)q.addView(tv(g[2],14,0xFFE0E7FF,false),lp(-1,-2,8));
      Button ans=btn(physAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF4338CA);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{physAnswer=!physAnswer;showPhysics();});}
    Button rnd=btn(physQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF4338CA);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{physQuiz=new Random().nextInt(PHYSICS.length);physAnswer=false;showPhysics();});
    int shown=0;
    for(String[] g:PHYSICS){
      if(!physCat.equals("সব")&&!g[0].equals(physCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:physQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF4338CA,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","পদার্থবিজ্ঞান");
        n.put("subject","পদার্থবিজ্ঞান");n.put("topic",g[0]);n.put("title","🚀 "+g[1]);
        n.put("body",g[2]);n.put("tags","পদার্থবিজ্ঞান,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF4338CA);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("physics",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("physics",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — সূত্রের শর্ত ও চিহ্নের নিয়মের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }


  // ---------- v4.4.0: Higher Math quick revision ----------
  static final String[][] HIGHER_MATH={
    {"ম্যাট্রিক্স ও নির্ণায়ক","ম্যাট্রিক্স গুণ ও বিপরীত ম্যাট্রিক্স","AB-এর (i,j) উপাদান = A-এর i-তম সারি ও B-এর j-তম কলামের ডট গুণফল। সাধারণত AB ≠ BA। 2×2 ম্যাট্রিক্স [[a,b],[c,d]]-এর বিপরীত = 1/(ad−bc) [[d,−b],[−c,a]], যেখানে ad−bc ≠ 0।"},
    {"ম্যাট্রিক্স ও নির্ণায়ক","নির্ণায়কের ধর্ম","সারি/কলাম অদলবদল করলে চিহ্ন বদলায়; দুটি সারি একই হলে মান 0; একটি সারিকে k দিয়ে গুণ করলে নির্ণায়ক k গুণ হয়। |AB| = |A||B| এবং |A⁻¹| = 1/|A|।"},
    {"সরলরেখা ও বৃত্ত","সরলরেখার সমীকরণ ও দূরত্ব","ঢাল m, y-ছেদ c হলে y = mx+c। দুটি বিন্দু দিয়ে ঢাল m=(y₂−y₁)/(x₂−x₁)। ax+by+c=0 রেখা থেকে (x₁,y₁)-এর লম্ব দূরত্ব = |ax₁+by₁+c|/√(a²+b²)। সমান্তরাল রেখার ঢাল সমান, লম্ব হলে m₁m₂=−1।"},
    {"সরলরেখা ও বৃত্ত","বৃত্তের সমীকরণ ও স্পর্শক","কেন্দ্র (h,k), ব্যাসার্ধ r হলে (x−h)²+(y−k)²=r²। x²+y²+2gx+2fy+c=0-এর কেন্দ্র (−g,−f), ব্যাসার্ধ √(g²+f²−c)। বৃত্তের কোনো বিন্দুতে স্পর্শক ওই বিন্দুগামী ব্যাসার্ধের ওপর লম্ব।"},
    {"ত্রিকোণমিতি","মৌলিক অভেদ ও যৌগিক কোণ","sin²θ+cos²θ=1, 1+tan²θ=sec²θ, 1+cot²θ=cosec²θ। sin(A±B)=sinA cosB ± cosA sinB; cos(A±B)=cosA cosB ∓ sinA sinB; tan(A±B)=(tanA±tanB)/(1∓tanA tanB)।"},
    {"ত্রিকোণমিতি","দ্বিগুণ কোণ ও ত্রিভুজের সূত্র","sin2θ=2sinθcosθ, cos2θ=cos²θ−sin²θ=2cos²θ−1=1−2sin²θ, tan2θ=2tanθ/(1−tan²θ)। ত্রিভুজে a/sinA=b/sinB=c/sinC=2R এবং cosA=(b²+c²−a²)/(2bc)।"},
    {"অন্তরীকরণ","মৌলিক অন্তরজ ও chain rule","d/dx(xⁿ)=nxⁿ⁻¹, d/dx(eˣ)=eˣ, d/dx(ln x)=1/x, d/dx(sin x)=cos x, d/dx(cos x)=−sin x। যৌগিক ফাংশনে dy/dx=(dy/du)(du/dx); গুণফলে (uv)'=u'v+uv', ভাগফলে (u/v)'=(u'v−uv')/v²।"},
    {"অন্তরীকরণ","সর্বোচ্চ-সর্বনিম্ন ও স্পর্শকের ঢাল","বক্ররেখায় স্পর্শকের ঢাল dy/dx। স্থির বিন্দুতে dy/dx=0; d²y/dx²>0 হলে সর্বনিম্ন, <0 হলে সর্বোচ্চ। হার-সংক্রান্ত অঙ্কে আগে সম্পর্ক লিখে সময়ের সাপেক্ষে অন্তরীকরণ করো।"},
    {"যোগজীকরণ","মৌলিক যোগজ ও substitution","∫xⁿdx=xⁿ⁺¹/(n+1)+c (n≠−1), ∫1/x dx=ln|x|+c, ∫eˣdx=eˣ+c, ∫sin x dx=−cos x+c, ∫cos x dx=sin x+c। ভেতরের ফাংশনের অন্তরজ থাকলে u-substitution; ∫f'(x)/f(x)dx=ln|f(x)|+c।"},
    {"যোগজীকরণ","নির্দিষ্ট যোগজ, ক্ষেত্রফল ও by parts","∫ₐᵇ f(x)dx=F(b)−F(a)। x-অক্ষের ওপরে ক্ষেত্রফল ∫ₐᵇ y dx; অক্ষের নিচে থাকলে চিহ্ন খেয়াল করো। By parts: ∫u dv=uv−∫v du — সাধারণত ln, বহুপদী, ত্রিকোণমিতিক/সূচকীয়ের ক্রম ভেবে u বেছে নাও।"},
    {"জটিল সংখ্যা","মডুলাস, আর্গুমেন্ট ও পোলার রূপ","z=x+iy হলে |z|=√(x²+y²), arg z=tan⁻¹(y/x) (চতুর্ভাগ অনুযায়ী)। পোলার রূপ z=r(cosθ+i sinθ)=reⁱᶿ। গুণে মডুলাস গুণ হয় ও আর্গুমেন্ট যোগ হয়; অনুবন্ধী z̄=x−iy, z·z̄=|z|²।"},
    {"জটিল সংখ্যা","De Moivre ও এককের ঘনমূল","(cosθ+i sinθ)ⁿ=cos nθ+i sin nθ। এককের ঘনমূল 1, ω, ω²; যেখানে 1+ω+ω²=0 এবং ω³=1। i-এর ঘাত চক্রাকারে ঘোরে: i, −1, −i, 1।"},
    {"বহুপদী ও সমীকরণ","মূল ও সহগের সম্পর্ক","ax²+bx+c=0-এর মূল α,β হলে α+β=−b/a, αβ=c/a; নির্ণায়ক D=b²−4ac। D>0 হলে বাস্তব ও অসমান, D=0 হলে সমান, D<0 হলে জটিল মূল। ঘন সমীকরণে মূলত্রয়ের যোগফল=−(x²-এর সহগ)/(x³-এর সহগ)।"},
    {"বহুপদী ও সমীকরণ","ভাগশেষ ও উৎপাদক উপপাদ্য","f(x)-কে (x−a) দিয়ে ভাগ করলে ভাগশেষ f(a)। f(a)=0 হলে (x−a) একটি উৎপাদক। মূল বের করার সময় সম্ভাব্য পূর্ণসংখ্যা মূল ধরে synthetic division করলে দ্রুত হয়।"},
    {"কণিক","পরাবৃত্ত (Parabola)","y²=4ax-এর শীর্ষ (0,0), ফোকাস (a,0), নিয়ামক x=−a, অক্ষ y=0। x²=4ay হলে ফোকাস (0,a), নিয়ামক y=−a। ল্যাটাস রেক্টামের দৈর্ঘ্য 4a।"},
    {"কণিক","উপবৃত্ত ও অধিবৃত্ত","উপবৃত্ত x²/a²+y²/b²=1 (a>b): উৎকেন্দ্রিকতা e=√(1−b²/a²), ফোকাস (±ae,0)। অধিবৃত্ত x²/a²−y²/b²=1: e=√(1+b²/a²), অসীমতট y=±(b/a)x।"},
    {"বিন্যাস ও সমাবেশ","বিন্যাস, সমাবেশ ও দ্বিপদ বিস্তৃতি","ⁿPᵣ=n!/(n−r)!, ⁿCᵣ=n!/[r!(n−r)!]। (1+x)ⁿ-এর সাধারণ পদ Tᵣ₊₁=ⁿCᵣxʳ। ক্রম গুরুত্বপূর্ণ হলে বিন্যাস, শুধু বাছাই হলে সমাবেশ।"},
    {"সম্ভাবনা","সম্ভাবনার যোগ ও গুণ সূত্র","P(A∪B)=P(A)+P(B)−P(A∩B)। স্বাধীন ঘটনায় P(A∩B)=P(A)P(B)। শর্তাধীন সম্ভাবনা P(A|B)=P(A∩B)/P(B)। অন্তত একটি = 1 − একটিও নয়।"},
    {"স্থিতিবিদ্যা","বলের লব্ধি ও সাম্য","দুটি বল P,Q-এর মধ্যবর্তী কোণ θ হলে লব্ধি R=√(P²+Q²+2PQcosθ)। সাম্যে ΣFx=0, ΣFy=0 এবং মোট ভ্রামক শূন্য। ল্যামির উপপাদ্য: P/sinα=Q/sinβ=R/sinγ।"},
    {"গতিবিদ্যা","প্রাস ও আপেক্ষিক বেগ","প্রাসে অনুভূমিক বেগ ধ্রুব, উল্লম্ব ত্বরণ g নিচের দিকে। পাল্লা R=u²sin2θ/g (সর্বোচ্চ 45°-এ), সর্বোচ্চ উচ্চতা H=u²sin²θ/(2g), উড্ডয়নকাল T=2usinθ/g।"},
    {"ফাংশন ও সীমা","ডোমেইন, রেঞ্জ ও সীমা","ভগ্নাংশে হর ≠0, বর্গমূলে ভেতরের রাশি ≥0, ln-এর ভেতরে >0। lim(x→0) sin x/x=1, lim(x→0)(eˣ−1)/x=1, lim(x→0) ln(1+x)/x=1 (x রেডিয়ানে)।"},
    {"ফাংশন ও সীমা","অবিচ্ছিন্নতা ও বিপরীত ফাংশন","x=a-তে অবিচ্ছিন্ন হতে lim(x→a⁻)f(x)=lim(x→a⁺)f(x)=f(a) লাগবে। বিপরীত ফাংশন পেতে y=f(x)-এ x ও y বদলে x-এর জন্য সমাধান করো; ডোমেইন ও রেঞ্জ পরস্পর বদলে যায়।"},
    {"যোগজের প্রয়োগ","বক্ররেখার দৈর্ঘ্য ও ঘূর্ণন আয়তন","y=f(x)-এর চাপের দৈর্ঘ্য L=∫ₐᵇ√(1+(dy/dx)²)dx। x-অক্ষের চারদিকে ঘোরালে আয়তন V=π∫ₐᵇ y²dx; y-অক্ষের চারদিকে V=π∫ x²dy।"},
    {"অন্তরীকরণের প্রয়োগ","আনুমানিক মান ও পরিবর্তনের হার","ছোট পরিবর্তনে Δy≈(dy/dx)Δx। সম্পর্কিত হারের অঙ্কে চলকগুলোর সম্পর্ক লিখে t-এর সাপেক্ষে অন্তরীকরণ করে জানা মান বসাও; একক ও চিহ্ন (বাড়ছে/কমছে) যাচাই করো।"}
  };
  String mathCat="সব", mathQuery=""; boolean mathAnswer=false; int mathQuiz=-1;
  void showHigherMath(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  📐 উচ্চতর গণিত",22,NAVY,true));
    root.addView(tv("HSC উচ্চতর গণিতের দরকারি সূত্র ও ধারণা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 ম্যাট্রিক্স, যোগজ, জটিল সংখ্যা… খুঁজুন");
    search.setText(mathQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){mathQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showHigherMath());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:HIGHER_MATH)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(mathCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(mathCat)?grad(0xFFBE123C,PURPLE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{mathCat=c;showHigherMath();});}
    LinearLayout q=col();q.setBackground(grad(0xFFBE123C,0xFF9D174D,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(mathQuiz>=0){String[] g=HIGHER_MATH[mathQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — সূত্র/নিয়মটা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(mathAnswer)q.addView(tv(g[2],14,0xFFFFE4E6,false),lp(-1,-2,8));
      Button ans=btn(mathAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFFBE123C);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{mathAnswer=!mathAnswer;showHigherMath();});}
    Button rnd=btn(mathQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFFBE123C);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{mathQuiz=new Random().nextInt(HIGHER_MATH.length);mathAnswer=false;showHigherMath();});
    int shown=0;
    for(String[] g:HIGHER_MATH){
      if(!mathCat.equals("সব")&&!g[0].equals(mathCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:mathQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFFBE123C,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","উচ্চতর গণিত");
        n.put("subject","উচ্চতর গণিত");n.put("topic",g[0]);n.put("title","📐 "+g[1]);
        n.put("body",g[2]);n.put("tags","উচ্চতর গণিত,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFFBE123C);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("higher-math",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("higher-math",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — সূত্রের শর্ত, ডোমেইন ও ব্যতিক্রমের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v4.5.0: ICT quick revision ----------
  static final String[][] ICT_REVISION={
    {"বিশ্ব ও বাংলাদেশ","ভার্চুয়াল রিয়েলিটি ও AI","VR-এ কম্পিউটার-তৈরি ত্রিমাত্রিক পরিবেশে ব্যবহারকারী নিজেকে উপস্থিত মনে করে; AR বাস্তব দৃশ্যের ওপর ডিজিটাল তথ্য বসায়। AI মানুষের মতো শেখা, সিদ্ধান্ত ও ভাষা বোঝার কাজ অনুকরণ করে; রোবটিক্সে সেন্সর ও অ্যাকচুয়েটর দিয়ে যন্ত্র পরিবেশ বুঝে কাজ করে।"},
    {"বিশ্ব ও বাংলাদেশ","বায়োমেট্রিক্স ও বায়োইনফরমেটিক্স","বায়োমেট্রিক্সে ফিঙ্গারপ্রিন্ট, মুখ, আইরিস বা কণ্ঠের মতো শারীরিক বৈশিষ্ট্যে পরিচয় যাচাই হয়। বায়োইনফরমেটিক্সে DNA/প্রোটিনের বিশাল তথ্য কম্পিউটারে বিশ্লেষণ করা হয়; জিনোম সিকোয়েন্সিং ও ওষুধ আবিষ্কারে এটি কাজে লাগে।"},
    {"বিশ্ব ও বাংলাদেশ","ন্যানোটেকনোলজি ও ক্রায়োসার্জারি","ন্যানোটেকনোলজি ১–১০০ ন্যানোমিটার মাপের উপাদান নিয়ে কাজ করে—ইলেকট্রনিক্স, চিকিৎসা ও আবরণে ব্যবহার হয়। ক্রায়োসার্জারিতে অতিরিক্ত ঠান্ডায় (তরল নাইট্রোজেন) অস্বাভাবিক কোষ ধ্বংস করা হয়; এটি সব রোগের চিকিৎসা নয়, বিশেষ ক্ষেত্রে ব্যবহৃত হয়।"},
    {"বিশ্ব ও বাংলাদেশ","ই-কমার্স, ই-গভর্ন্যান্স ও ক্লাউড","ই-কমার্সে অনলাইনে কেনাবেচা, ই-গভর্ন্যান্সে সরকারি সেবা ডিজিটালভাবে পাওয়া যায়। ক্লাউড কম্পিউটিংয়ে ইন্টারনেটের মাধ্যমে সার্ভার, স্টোরেজ ও সফটওয়্যার ভাড়া/সেবা হিসেবে ব্যবহার হয়; নিজের যন্ত্রে সব রাখতে হয় না, তবে ইন্টারনেট ও নিরাপত্তা গুরুত্বপূর্ণ।"},
    {"কমিউনিকেশন ও নেটওয়ার্ক","ব্যান্ডউইথ ও ডেটা ট্রান্সমিশন","ব্যান্ডউইথ হলো প্রতি সেকেন্ডে পাঠানো যায় এমন সর্বোচ্চ ডেটার পরিমাণ (bps)। সিমপ্লেক্সে একদিকে, হাফ-ডুপ্লেক্সে দুদিকে কিন্তু একসময়ে একদিকে, ফুল-ডুপ্লেক্সে একইসঙ্গে দুদিকে ডেটা যায়। সিরিয়াল ট্রান্সমিশনে বিট একে একে, প্যারালালে একসঙ্গে অনেক বিট যায়।"},
    {"কমিউনিকেশন ও নেটওয়ার্ক","টপোলজি: বাস, স্টার, রিং, মেশ","বাসে একটি মূল কেবল; স্টারে সব নোড কেন্দ্রীয় সুইচ/হাবে যুক্ত—কেন্দ্র নষ্ট হলে নেটওয়ার্ক বন্ধ। রিংয়ে ডেটা বৃত্তাকারে ঘোরে; মেশে অনেক বিকল্প পথ থাকে বলে নির্ভরযোগ্য, তবে খরচ ও কেবল বেশি।"},
    {"কমিউনিকেশন ও নেটওয়ার্ক","LAN, MAN, WAN ও মাধ্যম","LAN ছোট এলাকায়, MAN শহরজুড়ে, WAN দেশ/বিশ্বজুড়ে। টুইস্টেড পেয়ার সস্তা, কো-অ্যাক্সিয়াল বেশি ব্যান্ডউইথ, অপটিক্যাল ফাইবার আলোর গতিতে দ্রুত ও নয়েজমুক্ত। বেতারে রেডিও, মাইক্রোওয়েভ, ইনফ্রারেড ও স্যাটেলাইট ব্যবহৃত হয়।"},
    {"কমিউনিকেশন ও নেটওয়ার্ক","মডেম, রাউটার, সুইচ ও IP","মডেম ডিজিটাল↔অ্যানালগ রূপান্তর করে; সুইচ একই LAN-এ MAC ঠিকানা দেখে ফ্রেম পাঠায়; রাউটার ভিন্ন নেটওয়ার্কের মধ্যে IP ঠিকানা দেখে পথ বেছে নেয়। IPv4 ৩২ বিট, IPv6 ১২৮ বিট। DNS ডোমেইন নামকে IP ঠিকানায় বদলায়।"},
    {"সংখ্যা পদ্ধতি ও ডিজিটাল ডিভাইস","বেস ও রূপান্তরের মূল নিয়ম","বাইনারি বেস ২ (0–1), অক্টাল ৮ (0–7), ডেসিমাল ১০ (0–9), হেক্সাডেসিমাল ১৬ (0–9, A–F)। অন্য বেস থেকে ডেসিমালে স্থানীয় মানের ঘাত দিয়ে যোগ; ডেসিমাল থেকে অন্য বেসে বারবার ভাগ করে ভাগশেষ উল্টো ক্রমে লেখা হয়।"},
    {"সংখ্যা পদ্ধতি ও ডিজিটাল ডিভাইস","বাইনারি যোগ ও 2's complement","বাইনারি যোগে 1+1=0, হাতে 1; 1+1+1=1, হাতে 1। ঋণাত্মক সংখ্যার 2's complement পেতে বিট উল্টে (1's complement) 1 যোগ করা হয়। 8-bit-এ −5 = 11111011; বিয়োগকে যোগে বদলে হিসাব করা যায়।"},
    {"সংখ্যা পদ্ধতি ও ডিজিটাল ডিভাইস","লজিক গেট ও বুলিয়ান সরলীকরণ","AND: দুটোই 1 হলে 1; OR: যেকোনো 1 হলে 1; NOT উল্টে দেয়; XOR: ভিন্ন হলে 1। NAND ও NOR universal gate—এগুলো দিয়েই সব গেট বানানো যায়। ডি মরগান: (A+B)'=A'B', (AB)'=A'+B'।"},
    {"সংখ্যা পদ্ধতি ও ডিজিটাল ডিভাইস","এনকোডার, ডিকোডার ও অ্যাডার","এনকোডার অনেক ইনপুটকে কম বিটের কোডে বদলায়; ডিকোডার কোড থেকে নির্দিষ্ট আউটপুট লাইন সক্রিয় করে। Half adder-এ Sum=A⊕B, Carry=AB; Full adder আগের Carry-ও নেয়। মাল্টিপ্লেক্সার অনেক ইনপুট থেকে একটি বেছে আউটপুটে দেয়।"},
    {"ওয়েব ডিজাইন ও HTML","HTML কাঠামো ও ট্যাগ","HTML ডকুমেন্ট শুরু হয় <!DOCTYPE html> দিয়ে; <html>-এর ভিতরে <head> (শিরোনাম/meta) ও <body> (দৃশ্যমান অংশ)। বেশিরভাগ ট্যাগ জোড়ায় থাকে <p>…</p>; <br>, <hr>, <img> empty tag। Attribute ট্যাগের বাড়তি তথ্য দেয়, যেমন <img src=\"a.jpg\" alt=\"ছবি\">।"},
    {"ওয়েব ডিজাইন ও HTML","লিংক, ছবি, তালিকা ও টেবিল","লিংক: <a href=\"URL\">লেখা</a>; ছবি: <img src=\"…\" alt=\"…\">। ক্রমযুক্ত তালিকা <ol><li>, অক্রম <ul><li>। টেবিলে <table>, সারি <tr>, শিরোনাম ঘর <th>, সাধারণ ঘর <td>; rowspan/colspan দিয়ে ঘর মেলানো যায়।"},
    {"ওয়েব ডিজাইন ও HTML","ফর্ম ও ইনপুট","ফর্ম <form action=\"…\" method=\"get/post\"> দিয়ে তথ্য পাঠানো হয়। <input type=\"text/password/email/number/date/radio/checkbox/submit\">; radio-তে একটাই, checkbox-এ অনেকগুলো বাছাই যায়। GET-এ তথ্য URL-এ দেখা যায়, POST-এ body-তে যায়—পাসওয়ার্ডে POST উপযুক্ত।"},
    {"ওয়েব ডিজাইন ও HTML","ওয়েবসাইট প্রকাশ ও ডোমেইন","ওয়েবপেজ সার্ভারে আপলোড (hosting) করে ডোমেইন নামের সঙ্গে যুক্ত করলে সবাই দেখতে পায়। URL-এ protocol (https), domain ও path থাকে। HTTPS এনক্রিপ্ট করা সংযোগ; HTTP সাধারণ। সার্চ ইঞ্জিন index করলে খুঁজে পাওয়া যায়, সময় লাগতে পারে।"},
    {"প্রোগ্রামিং ভাষা (C)","ভেরিয়েবল, ডেটা টাইপ ও অপারেটর","C-তে int পূর্ণসংখ্যা, float/double দশমিক, char একটি অক্ষর। printf দিয়ে আউটপুট, scanf দিয়ে ইনপুট (%d, %f, %c)। % ভাগশেষ দেয় (শুধু পূর্ণসংখ্যায়)। == তুলনা, = মান বসানো—গুলিয়ে ফেললে ভুল হয়।"},
    {"প্রোগ্রামিং ভাষা (C)","শর্ত: if-else ও switch","if (শর্ত) {…} else {…}—শর্ত সত্য (non-zero) হলে প্রথম অংশ চলে। একাধিক নির্দিষ্ট মান যাচাইয়ে switch-case সুবিধাজনক; প্রতিটি case-এর পর break না দিলে পরের case-ও চলবে। && মানে দুটোই, || মানে যেকোনো একটি, ! মানে উল্টো।"},
    {"প্রোগ্রামিং ভাষা (C)","লুপ: for, while, do-while","for (শুরু; শর্ত; পরিবর্তন) নির্দিষ্ট বার ঘোরে। while আগে শর্ত যাচাই করে—একবারও নাও চলতে পারে; do-while অন্তত একবার চলে। break লুপ থামায়, continue বাকি অংশ বাদ দিয়ে পরের ঘূর্ণনে যায়। অসীম লুপ এড়াতে পরিবর্তন নিশ্চিত করো।"},
    {"প্রোগ্রামিং ভাষা (C)","অ্যারে, ফাংশন ও অ্যালগরিদম","অ্যারে একই টাইপের অনেক মান রাখে, index শুরু 0 থেকে—int a[5]-এর শেষ উপাদান a[4]। ফাংশন কাজ ভাগ করে পুনঃব্যবহারযোগ্য করে; return দিয়ে মান ফেরত দেয়। অ্যালগরিদম ধাপে ধাপে সমাধান, ফ্লোচার্ট তার ছবি—শুরু/শেষ ডিম্বাকার, সিদ্ধান্ত রম্বস।"},
    {"ডাটাবেস ম্যানেজমেন্ট","ডাটাবেস, টেবিল, রেকর্ড ও ফিল্ড","ডাটাবেস সংগঠিত তথ্যের সংগ্রহ; টেবিলে সারি = রেকর্ড, কলাম = ফিল্ড। DBMS (যেমন MySQL, MS Access) তথ্য সংরক্ষণ, খোঁজা, হালনাগাদ ও নিরাপত্তা সামলায়। একই তথ্য বারবার রাখলে redundancy বাড়ে ও অসঙ্গতি হয়।"},
    {"ডাটাবেস ম্যানেজমেন্ট","Primary key, Foreign key ও সম্পর্ক","Primary key প্রতিটি রেকর্ডকে অনন্যভাবে চেনে—খালি (null) বা পুনরাবৃত্তি হয় না। Foreign key অন্য টেবিলের primary key-র দিকে নির্দেশ করে সম্পর্ক গড়ে। সম্পর্ক: one-to-one, one-to-many, many-to-many (মাঝের টেবিল লাগে)।"},
    {"ডাটাবেস ম্যানেজমেন্ট","SQL: SELECT, INSERT, UPDATE, DELETE","SELECT নাম FROM ছাত্র WHERE শ্রেণি=12; — শর্তে তথ্য আনা। INSERT INTO টেবিল VALUES(…); নতুন রেকর্ড; UPDATE … SET … WHERE …; বদলানো; DELETE FROM … WHERE …; মোছা। WHERE ছাড়া UPDATE/DELETE সব রেকর্ডে লাগবে—সাবধান।"},
    {"ডাটাবেস ম্যানেজমেন্ট","সর্ট, কুয়েরি, রিপোর্ট ও নিরাপত্তা","ORDER BY দিয়ে সাজানো, GROUP BY দিয়ে দলভিত্তিক হিসাব (COUNT, SUM, AVG)। কুয়েরি শর্তে তথ্য খোঁজে, রিপোর্ট ছাপানোর উপযোগী সাজায়, ফর্ম দিয়ে সহজে তথ্য ঢোকানো যায়। পাসওয়ার্ড, অনুমতি ও নিয়মিত backup ডাটাবেস নিরাপদ রাখে।"}
  };
  String ictCat="সব", ictQuery=""; boolean ictAnswer=false; int ictQuiz=-1;
  void showIctRevision(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🌐 ICT",22,NAVY,true));
    root.addView(tv("HSC ICT-র দরকারি ধারণা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 নেটওয়ার্ক, HTML, লুপ, SQL… খুঁজুন");
    search.setText(ictQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){ictQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showIctRevision());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:ICT_REVISION)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(ictCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(ictCat)?grad(0xFF0F766E,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{ictCat=c;showIctRevision();});}
    LinearLayout q=col();q.setBackground(grad(0xFF0F766E,0xFF0369A1,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(ictQuiz>=0){String[] g=ICT_REVISION[ictQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — নিয়মটা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(ictAnswer)q.addView(tv(g[2],14,0xFFCCFBF1,false),lp(-1,-2,8));
      Button ans=btn(ictAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF0F766E);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{ictAnswer=!ictAnswer;showIctRevision();});}
    Button rnd=btn(ictQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF0F766E);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{ictQuiz=new Random().nextInt(ICT_REVISION.length);ictAnswer=false;showIctRevision();});
    int shown=0;
    for(String[] g:ICT_REVISION){
      if(!ictCat.equals("সব")&&!g[0].equals(ictCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:ictQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF0F766E,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","ICT");
        n.put("subject","ICT");n.put("topic",g[0]);n.put("title","🌐 "+g[1]);
        n.put("body",g[2]);n.put("tags","ICT,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF0F766E);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("ict",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("ict",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — উদাহরণ ও ব্যতিক্রমের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v4.6.0: English Grammar quick revision ----------
  static final String[][] ENGLISH_GRAMMAR={
    {"Tense","Present simple ও continuous","অভ্যাস/সাধারণ সত্য: subject + base verb (he/she/it হলে verb+s/es) — He goes to college daily. এখন চলছে: am/is/are + verb-ing — He is going now. Always, usually, every day থাকলে সাধারণত present simple; now, at present, Look! থাকলে continuous."},
    {"Tense","Past simple ও continuous","অতীতের শেষ কাজ: verb-এর past form — I saw him yesterday. অতীতে চলছিল: was/were + verb-ing — I was reading at 9 pm. দুটি কাজের মধ্যে যেটি চলছিল সেটি past continuous, মাঝখানে ঘটা ছোট কাজটি past simple: While I was reading, he came."},
    {"Tense","Present perfect ও perfect continuous","কাজ শেষ কিন্তু ফল এখনো আছে/সময় নির্দিষ্ট নয়: have/has + past participle — I have finished the work. Since (শুরুর সময়) / for (সময়কাল) দিয়ে চলমান কাজ: have/has been + verb-ing — It has been raining since morning. Yesterday, ago থাকলে present perfect নয়, past simple."},
    {"Tense","Future: will, going to ও future perfect","তৎক্ষণাৎ সিদ্ধান্ত/প্রতিশ্রুতিতে will; আগে থেকে পরিকল্পনা/লক্ষণ দেখে going to — Look at the clouds! It is going to rain. নির্দিষ্ট ভবিষ্যৎ সময়ের আগে শেষ হবে: will have + past participle — By 2030, I will have completed my studies."},
    {"Voice ও Narration","Active থেকে Passive","Object-কে subject করে: be verb (tense অনুযায়ী) + past participle + by + agent. Present simple: is/are + pp; past simple: was/were + pp; perfect: has/have been + pp; modal: modal + be + pp. He wrote a letter → A letter was written by him. Agent অজানা/অপ্রয়োজনীয় হলে by অংশ বাদ যায়।"},
    {"Voice ও Narration","প্রশ্ন ও আদেশের passive","Yes/no প্রশ্ন: Be verb + subject + pp? — Was the work done? Wh-প্রশ্নে wh-word আগে থাকে: Who wrote it? → By whom was it written? আদেশ: Let + object + be + pp — Do it → Let it be done. নিষেধে Let not + object + be + pp।"},
    {"Voice ও Narration","Narration: statement ও tense বদল","Reporting verb past হলে reported speech-এর tense এক ধাপ পেছায়: present simple→past simple, present continuous→past continuous, present perfect/past simple→past perfect, will→would, can→could. Pronoun ও সময়ের শব্দও বদলায়: now→then, today→that day, tomorrow→the next day, here→there."},
    {"Voice ও Narration","Narration: প্রশ্ন, আদেশ ও বিস্ময়","Yes/no প্রশ্নে if/whether + subject + verb (প্রশ্নের ক্রম নয়): He asked if I was ready. Wh-প্রশ্নে wh-word + subject + verb. আদেশ/অনুরোধে told/asked + object + to + verb; নিষেধে not to. বিস্ময়ে exclaimed with joy/sorrow + that।"},
    {"Right form of verbs","Subject-verb agreement","Subject singular হলে verb singular: Each/Every/Either/Neither + singular noun + singular verb. Either…or / Neither…nor-এ কাছের subject অনুযায়ী verb. The number of + plural noun + singular verb, কিন্তু A number of + plural verb. News, mathematics দেখতে plural হলেও singular।"},
    {"Right form of verbs","Modal ও semi-modal","Can/could/may/might/must/should + base verb (to নয়): He can swim. বাধ্যবাধকতায় must/have to; অতীত বাধ্যবাধকতায় had to. পরামর্শে should/ought to. Used to + base verb অতীত অভ্যাস; be used to + verb-ing অভ্যস্ত হওয়া — দুটো গুলিয়ো না।"},
    {"Right form of verbs","Gerund, infinitive ও participle","Enjoy, avoid, finish, mind-এর পর verb-ing: I enjoy reading. Want, decide, hope-এর পর to + verb. Preposition-এর পর verb হলে ing: good at drawing. উদ্দেশ্য বোঝাতে to + verb: I went there to buy a book. Having + pp দিয়ে আগের কাজ বোঝায়।"},
    {"Right form of verbs","Conditional sentence","Zero: If + present, present (সাধারণ সত্য). First: If + present, will + verb (সম্ভাব্য ভবিষ্যৎ). Second: If + past, would + verb (অবাস্তব বর্তমান) — If I were a king… Third: If + past perfect, would have + pp (অতীতের আফসোস). If-অংশে will/would বসে না।"},
    {"Preposition ও Article","সময় ও স্থানের preposition","At নির্দিষ্ট সময়/বিন্দুতে (at 5 pm, at night), on দিন/তারিখে (on Monday), in মাস/বছর/ঋতুতে (in June, in 2026). স্থানে at ছোট জায়গা/ঠিকানা, in বড় এলাকার ভিতরে, on পৃষ্ঠের ওপর। যানবাহনে by bus/train, কিন্তু on foot।"},
    {"Preposition ও Article","Appropriate preposition (গুরুত্বপূর্ণ)","Good at, afraid of, interested in, depend on, suffer from, die of (রোগে)/die by (দুর্ঘটনায়), proud of, satisfied with, angry with (ব্যক্তি)/angry at (বিষয়), married to, accustomed to, capable of, different from. এগুলো মুখস্থ করে বাক্যে ব্যবহার করো।"},
    {"Preposition ও Article","A, an ও the-এর ব্যবহার","প্রথমবার/একটি বোঝাতে a/an (শব্দের ধ্বনি vowel হলে an: an hour, a university). নির্দিষ্ট/আগে বলা/একমাত্র জিনিসে the: the sun, the book I bought. সাধারণ অর্থে plural/uncountable noun-এর আগে article নয়: Honesty is the best policy (এখানে the superlative-এর জন্য)।"},
    {"Preposition ও Article","Linker ও connector","কারণ: because, since, as; ফল: so, therefore, as a result; বিপরীত: but, however, although/though (although-এর পর but নয়); যোগ: moreover, besides, in addition; ক্রম: first, then, finally; উদাহরণ: for example, such as। Paragraph-এ linker বদলে বদলে ব্যবহার করো।"},
    {"Sentence ও Modifier","Simple, complex ও compound","Simple: একটি independent clause. Compound: and/but/or দিয়ে দুটি স্বাধীন clause. Complex: because, when, if, who, which দিয়ে dependent clause. Because of + noun phrase দিয়ে simple করা যায়: Because he was ill → Because of his illness, he was absent।"},
    {"Sentence ও Modifier","Relative clause: who, which, that","মানুষের জন্য who, জিনিসের জন্য which, দুটোতেই that চলতে পারে। Whose মালিকানা, whom object, where স্থান, when সময় বোঝায়। The book which I bought is new. অপ্রয়োজনীয় বাড়তি তথ্যে comma দিয়ে non-defining clause: Dhaka, which is the capital, is crowded।"},
    {"Sentence ও Modifier","Modifier ও dangling modifier","Modifier (adjective/adverb/phrase) যাকে বর্ণনা করে তার কাছেই বসবে। Walking in the garden, I saw a snake — ঠিক; Walking in the garden, a snake was seen — ভুল (সাপ হাঁটছে মনে হয়)। Only, almost, nearly-এর অবস্থান অর্থ বদলে দেয়: I only eat rice ≠ I eat only rice।"},
    {"Sentence ও Modifier","Degree: comparative ও superlative","দুটির তুলনায় comparative + than: He is taller than I (am). তিন বা বেশি হলে the + superlative: the tallest. সমান বোঝাতে as…as; কম বোঝাতে less…than. Double comparative নয়: more better ভুল, শুধু better. Irregular: good–better–best, bad–worse–worst।"},
    {"Writing","Paragraph লেখার কাঠামো","Topic sentence দিয়ে শুরু, তারপর supporting sentence-এ ব্যাখ্যা/উদাহরণ, শেষে concluding sentence. একটি paragraph-এ একটি মূল ভাব। Linker ব্যবহার করো, একই শব্দ বারবার নয়—synonym/pronoun ব্যবহার করো। HSC-তে সাধারণত ১০–১৫ বাক্যে নির্দিষ্ট word limit মানো।"},
    {"Writing","Formal letter ও application","Sender-এর ঠিকানা ও তারিখ, receiver-এর পদ/প্রতিষ্ঠান, subject, Sir/Madam, ভদ্র ও সংক্ষিপ্ত body (কারণ + অনুরোধ), Yours faithfully/sincerely, নাম ও পরিচয়। Application-এ I beg most respectfully to state that… প্রচলিত। অনানুষ্ঠানিক চিঠিতে Dear friend, Yours ever।"},
    {"Writing","Summary ও story writing","Summary: মূল ভাব নিজের ভাষায়, উদাহরণ/পুনরাবৃত্তি বাদ, সাধারণত মূল লেখার এক-তৃতীয়াংশ, শিরোনাম দাও। Story: আকর্ষণীয় শুরু, ঘটনার ক্রম (past tense), সংলাপ মাঝে মাঝে, শেষে moral/সমাপ্তি। শিরোনাম অবশ্যই দেবে।"},
    {"Writing","Completing sentence ও punctuation","As soon as, no sooner…than, hardly…when, lest (পাছে) + should, so that + can/could, too…to, enough to — এগুলো completing sentence-এ বারবার আসে। Punctuation: বাক্যের শেষে full stop, প্রশ্নে ?, তালিকায় comma, সরাসরি উক্তিতে quotation mark, সংক্ষেপে apostrophe (don't)।"}
  };
  String engCat="সব", engQuery=""; boolean engAnswer=false; int engQuiz=-1;
  void showEnglishGrammar(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  ✍️ English Grammar",22,NAVY,true));
    root.addView(tv("HSC English Grammar-এর দরকারি নিয়ম এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 tense, voice, preposition, modifier… খুঁজুন");
    search.setText(engQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){engQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showEnglishGrammar());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:ENGLISH_GRAMMAR)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(engCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(engCat)?grad(0xFF6D28D9,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{engCat=c;showEnglishGrammar();});}
    LinearLayout q=col();q.setBackground(grad(0xFF6D28D9,0xFF4338CA,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(engQuiz>=0){String[] g=ENGLISH_GRAMMAR[engQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — নিয়মটা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(engAnswer)q.addView(tv(g[2],14,0xFFEDE9FE,false),lp(-1,-2,8));
      Button ans=btn(engAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF6D28D9);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{engAnswer=!engAnswer;showEnglishGrammar();});}
    Button rnd=btn(engQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF6D28D9);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{engQuiz=new Random().nextInt(ENGLISH_GRAMMAR.length);engAnswer=false;showEnglishGrammar();});
    int shown=0;
    for(String[] g:ENGLISH_GRAMMAR){
      if(!engCat.equals("সব")&&!g[0].equals(engCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:engQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF6D28D9,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","English Grammar");
        n.put("subject","English");n.put("topic",g[0]);n.put("title","✍️ "+g[1]);
        n.put("body",g[2]);n.put("tags","English,grammar,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF6D28D9);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("english-grammar",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("english-grammar",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — ব্যতিক্রম ও বিস্তারিতের জন্য grammar বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }


  // ---------- v4.7.0: বাংলা সাহিত্য quick revision ----------
  static final String[][] BANGLA_LITERATURE={
    {"গদ্য","অপরিচিতা — রবীন্দ্রনাথ ঠাকুর","কথক অনুপমের বিয়ে যৌতুকের দাবিতে ভেঙে যায়; পরে ট্রেনে কল্যাণীর সঙ্গে দেখা হলে সে বুঝতে পারে মেয়েটি নিজের মর্যাদায় প্রতিষ্ঠিত। মূল ভাব: যৌতুকপ্রথার বিরোধিতা, নারীর আত্মমর্যাদা ও পুরুষের দুর্বল, পরনির্ভর মানসিকতার সমালোচনা। অনুপম নিজেকে ‘অপরিচিতা’র কাছে অযোগ্য বলে উপলব্ধি করে।"},
    {"গদ্য","বিলাসী — শরৎচন্দ্র চট্টোপাধ্যায়","সাপুড়ের মেয়ে বিলাসী ও ব্রাহ্মণ মৃত্যুঞ্জয়ের প্রেম ও বিয়ে সমাজের জাতপাতের বাধায় ট্র্যাজেডিতে শেষ হয়। বিলাসীর সেবা, আত্মত্যাগ ও ভালোবাসা এবং সমাজের সংকীর্ণতার বিপরীতে মানবিকতার জয়ই গল্পের মূল কথা। কথক ন্যাড়া ঘটনার সাক্ষী।"},
    {"গদ্য","আমার পথ — কাজী নজরুল ইসলাম","আত্মশক্তি ও সত্যের পথে চলার ঘোষণা: ‘আমার কর্ণধার আমি’। ভয়, পরনির্ভরতা ও অন্ধ অনুকরণ ছেড়ে নিজের বিবেক ও সত্যকে গুরু মানতে হবে। মূল ভাব: আত্মবিশ্বাস, সত্যভাষণ ও মানবমুক্তি।"},
    {"গদ্য","মানবকল্যাণ — আবুল ফজল","মানবকল্যাণ মানে শুধু দান নয়; মানুষের মর্যাদা, অধিকার ও কল্যাণে সক্রিয় ভূমিকা। ধর্ম-বর্ণ নির্বিশেষে মানুষকে মানুষ হিসেবে দেখা, অন্যায়ের প্রতিবাদ ও সেবামূলক মনোভাবই প্রবন্ধের মূল বক্তব্য।"},
    {"গদ্য","মাসি-পিসি — মানিক বন্দ্যোপাধ্যায়","আহ্লাদিকে স্বামীর নির্যাতন থেকে বাঁচাতে মাসি-পিসির সংগ্রাম। দারিদ্র্য, পুরুষতান্ত্রিক নির্যাতন ও সমাজের উদাসীনতার মধ্যে নারীর প্রতিরোধ ও সংহতির গল্প। শেষে আহ্লাদির সন্তান জন্ম নেয়—জীবনের ধারাবাহিকতার প্রতীক।"},
    {"গদ্য","বায়ান্নর দিনগুলো — বঙ্গবন্ধু শেখ মুজিবুর রহমান","ভাষা আন্দোলনের সময় কারাগারে থাকা অবস্থায় অনশন ও ছাত্রদের আন্দোলনের স্মৃতিচারণা (অসমাপ্ত আত্মজীবনী থেকে)। মাতৃভাষার অধিকার, আত্মত্যাগ ও রাজনৈতিক চেতনার বিকাশই মূল ভাব।"},
    {"গদ্য","রেইনকোট — আখতারুজ্জামান ইলিয়াস","মুক্তিযুদ্ধের সময় ঢাকায় শিক্ষক নুরুল হুদার ভয় ও দ্বিধা; শ্যালক মিন্টুর রেইনকোট পরে বেরিয়ে পাকিস্তানি সৈন্যদের হাতে ধরা পড়ার পর তার ভেতরে প্রতিরোধের চেতনা জাগে। রেইনকোট মুক্তিযুদ্ধের চেতনার প্রতীক।"},
    {"গদ্য","মহাজাগতিক কিউরেটর — মুহম্মদ জাফর ইকবাল","বিজ্ঞান কল্পকাহিনি: ভিনগ্রহের কিউরেটর পৃথিবীর প্রাণী সংগ্রহ করে জাদুঘরে রাখতে চায়; মানুষের বুদ্ধি ও কৌতূহল দেখে সিদ্ধান্ত বদলায়। মূল ভাব: মানুষের সৃজনশীলতা, প্রকৃতি সংরক্ষণ ও মানবিক মূল্যবোধ।"},
    {"কবিতা","সোনার তরী — রবীন্দ্রনাথ ঠাকুর","জীবন-নদীতে কালের তরী শুধু কর্মফল (সোনার ধান) নিয়ে যায়, মানুষ নিজে জায়গা পায় না। রূপক: তরী = মহাকাল, ধান = সৃষ্টি/কর্ম, কৃষক = মানুষ। মূল ভাব: সৃষ্টিই অমর, ব্যক্তি ক্ষণস্থায়ী।"},
    {"কবিতা","বিদ্রোহী — কাজী নজরুল ইসলাম","অন্যায়, শোষণ ও পরাধীনতার বিরুদ্ধে বিদ্রোহের ঘোষণা। কবি নিজেকে ঝঞ্ঝা, ভূমিকম্প, ধ্বংস ও সৃষ্টির শক্তি হিসেবে দেখেন। মূল ভাব: মুক্তি, সাম্য ও আত্মশক্তির জাগরণ; ছন্দ ও অলংকারে প্রবল আবেগ।"},
    {"কবিতা","প্রতিদান — জসীমউদ্দীন","‘আমার এ ঘর ভাঙিয়াছে যেবা, আমি বাঁধি তার ঘর’—অপকারীর প্রতিও উপকার করার মানবিক দর্শন। প্রতিশোধ নয়, ভালোবাসা ও ক্ষমা দিয়েই মানুষ জয় করার কথা কবিতার মূল ভাব।"},
    {"কবিতা","তাহারেই পড়ে মনে — সুফিয়া কামাল","বসন্তের আগমনে প্রিয়জনের স্মৃতি ও বিরহবেদনা। প্রকৃতির সৌন্দর্য কবির মনে হারানো প্রিয়ের কথা জাগিয়ে তোলে। মূল ভাব: স্মৃতি, শোক ও প্রকৃতির সঙ্গে মনের সংযোগ।"},
    {"কবিতা","ফেব্রুয়ারি ১৯৬৯ — শামসুর রাহমান","ভাষা আন্দোলনের শহিদদের স্মরণ ও গণঅভ্যুত্থানের চেতনা। সালাম, বরকতদের রক্তে রাঙা ফেব্রুয়ারি বাঙালির আত্মপরিচয় ও প্রতিবাদের প্রতীক। মূল ভাব: মাতৃভাষার মর্যাদা ও মুক্তির আকাঙ্ক্ষা।"},
    {"কবিতা","আমি কিংবদন্তির কথা বলছি — আবু জাফর ওবায়দুল্লাহ","বাঙালির ইতিহাস, সংগ্রাম ও ঐতিহ্যের ধারাবাহিকতা: কিংবদন্তি মানে পূর্বপুরুষদের ত্যাগ ও সংস্কৃতি, যা বর্তমান প্রজন্মকে পথ দেখায়। মূল ভাব: ঐতিহ্যচেতনা ও আত্মপরিচয়।"},
    {"কবিতা","নূরলদীনের কথা মনে পড়ে যায় — সৈয়দ শামসুল হক","ব্রিটিশবিরোধী প্রজা বিদ্রোহের নেতা নূরলদীনের স্মরণে শোষণের বিরুদ্ধে প্রতিরোধের ডাক। ইতিহাস থেকে শিক্ষা নিয়ে বর্তমান অন্যায়ের বিরুদ্ধে দাঁড়ানোই মূল ভাব।"},
    {"কবিতা","লোক-লোকান্তর / বিভীষণের প্রতি মেঘনাদ","লোক-লোকান্তর (আল মাহমুদ): কবিতার জন্ম ও সৃষ্টির রহস্য, লোকজীবন থেকে কবির অনুভূতি। বিভীষণের প্রতি মেঘনাদ (মাইকেল মধুসূদন দত্ত): দেশপ্রেম ও আত্মমর্যাদা—মেঘনাদ বিভীষণকে দেশদ্রোহিতার জন্য তিরস্কার করে; অমিত্রাক্ষর ছন্দের নমুনা।"},
    {"উপন্যাস: লালসালু","লালসালু — সৈয়দ ওয়ালীউল্লাহ: পটভূমি","মহব্বতনগর গ্রামে মজিদ অজ্ঞাত কবরকে পিরের মাজার বলে লালসালু দিয়ে ঢেকে ধর্মব্যবসা ও ক্ষমতা গড়ে তোলে। ধর্মের অপব্যবহার, কুসংস্কার ও গ্রামীণ সমাজে প্রতারণার চিত্র উপন্যাসের কেন্দ্র।"},
    {"উপন্যাস: লালসালু","মজিদ চরিত্র","চতুর, ধূর্ত ও ক্ষমতালোভী; ধর্মভীরু মানুষের অজ্ঞতাকে কাজে লাগিয়ে সম্পদ ও প্রভাব বাড়ায়। ভেতরে ভয় ও অপরাধবোধ থাকলেও বাইরে কঠোর শাসক। সে ধর্মব্যবসায়ী শ্রেণির প্রতীক।"},
    {"উপন্যাস: লালসালু","রহিমা, জমিলা ও আক্কাস","রহিমা মজিদের প্রথম স্ত্রী—অনুগত ও নীরব; জমিলা দ্বিতীয় স্ত্রী—প্রতিবাদী, মজিদের ভণ্ডামি বুঝে প্রতিরোধ করে। আক্কাস শিক্ষিত যুবক, স্কুল প্রতিষ্ঠা করতে চাইলে মজিদ বাধা দেয়—শিক্ষা বনাম কুসংস্কারের দ্বন্দ্ব।"},
    {"উপন্যাস: লালসালু","লালসালুর প্রতীক ও মূলভাব","লালসালু ঢাকা কবর প্রতারণা ও অন্ধবিশ্বাসের প্রতীক। শস্যের মাঠে ঝড়ের শেষ দৃশ্যে প্রকৃতি ও সত্যের কাছে মজিদের অসহায়ত্ব ফুটে ওঠে। মূল ভাব: ধর্মের নামে ভণ্ডামির বিরোধিতা ও মানুষের মুক্তি।"},
    {"নাটক: সিরাজউদ্দৌলা","সিরাজউদ্দৌলা — সিকান্দার আবু জাফর: পটভূমি","পলাশীর যুদ্ধের (১৭৫৭) পটভূমিতে বাংলার শেষ স্বাধীন নবাব সিরাজউদ্দৌলার পতন। ইংরেজদের ষড়যন্ত্র ও দেশীয় বিশ্বাসঘাতকতাই নাটকের কেন্দ্রীয় বিষয়।"},
    {"নাটক: সিরাজউদ্দৌলা","সিরাজ চরিত্র","দেশপ্রেমী, আবেগপ্রবণ কিন্তু অনভিজ্ঞ শাসক; প্রজাদের ভালোবাসে, ইংরেজদের ষড়যন্ত্র বুঝলেও চারপাশের বিশ্বাসঘাতকতায় অসহায়। তার ট্র্যাজেডি বাংলার স্বাধীনতা হারানোর ট্র্যাজেডি।"},
    {"নাটক: সিরাজউদ্দৌলা","মীরজাফর, মোহনলাল ও মীরমদন","মীরজাফর বিশ্বাসঘাতক সেনাপতি—ক্ষমতার লোভে ইংরেজদের সঙ্গে হাত মেলায়। মোহনলাল ও মীরমদন অনুগত ও সাহসী সেনাপতি; মীরমদন যুদ্ধে প্রাণ দেন। আনুগত্য বনাম বিশ্বাসঘাতকতার দ্বন্দ্ব নাটকের প্রাণ।"},
    {"নাটক: সিরাজউদ্দৌলা","মূলভাব ও শিক্ষা","ঐক্যহীনতা ও বিশ্বাসঘাতকতায় স্বাধীনতা হারায়—এই সতর্কবার্তাই নাটকের মূল ভাব। দেশপ্রেম, সতর্কতা ও জাতীয় ঐক্যের গুরুত্ব আজও প্রাসঙ্গিক। বিখ্যাত সংলাপ ও ঐতিহাসিক চরিত্র পরীক্ষায় গুরুত্বপূর্ণ।"}
  };
  String litCat="সব", litQuery=""; boolean litAnswer=false; int litQuiz=-1;
  void showBanglaLiterature(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  📚 বাংলা সাহিত্য",22,NAVY,true));
    root.addView(tv("HSC বাংলা ১ম পত্রের গদ্য, কবিতা, উপন্যাস ও নাটকের মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 অপরিচিতা, বিদ্রোহী, লালসালু, সিরাজউদ্দৌলা… খুঁজুন");
    search.setText(litQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){litQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showBanglaLiterature());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:BANGLA_LITERATURE)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(litCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(litCat)?grad(0xFF9A3412,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{litCat=c;showBanglaLiterature();});}
    LinearLayout q=col();q.setBackground(grad(0xFF9A3412,0xFF7C2D12,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(litQuiz>=0){String[] g=BANGLA_LITERATURE[litQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(litAnswer)q.addView(tv(g[2],14,0xFFFFEDD5,false),lp(-1,-2,8));
      Button ans=btn(litAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF9A3412);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{litAnswer=!litAnswer;showBanglaLiterature();});}
    Button rnd=btn(litQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF9A3412);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{litQuiz=new Random().nextInt(BANGLA_LITERATURE.length);litAnswer=false;showBanglaLiterature();});
    int shown=0;
    for(String[] g:BANGLA_LITERATURE){
      if(!litCat.equals("সব")&&!g[0].equals(litCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:litQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF9A3412,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","বাংলা সাহিত্য");
        n.put("subject","বাংলা");n.put("topic",g[0]);n.put("title","📚 "+g[1]);
        n.put("body",g[2]);n.put("tags","বাংলা,সাহিত্য,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF9A3412);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("bangla-literature",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("bangla-literature",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — উদ্ধৃতি ও বিস্তারিতের জন্য মূল বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }


  // ---------- v4.8.0: সাধারণ জ্ঞান quick revision ----------
  static final String[][] GENERAL_KNOWLEDGE={
    {"বাংলাদেশ: ইতিহাস","ভাষা আন্দোলন ও একুশে ফেব্রুয়ারি","১৯৪৮-এ উর্দুকে রাষ্ট্রভাষা করার ঘোষণার বিরুদ্ধে আন্দোলন শুরু; ১৯৫২ সালের ২১ ফেব্রুয়ারি ঢাকায় ছাত্রদের মিছিলে গুলি, সালাম-বরকত-রফিক-জব্বারসহ শহিদ হন। ১৯৫৬-এর সংবিধানে বাংলা রাষ্ট্রভাষা হয়। UNESCO ১৯৯৯ সালে ২১ ফেব্রুয়ারিকে আন্তর্জাতিক মাতৃভাষা দিবস ঘোষণা করে, পালন শুরু ২০০০ সাল থেকে।"},
    {"বাংলাদেশ: ইতিহাস","মুক্তিযুদ্ধ: মূল তারিখ","৭ মার্চ ১৯৭১ বঙ্গবন্ধুর ঐতিহাসিক ভাষণ; ২৫ মার্চ রাতে অপারেশন সার্চলাইট; ২৬ মার্চ স্বাধীনতা ঘোষণা ও মুক্তিযুদ্ধ শুরু; ১০ এপ্রিল মুজিবনগর সরকার গঠন, ১৭ এপ্রিল শপথ; ১৬ ডিসেম্বর ১৯৭১ পাকিস্তানি বাহিনীর আত্মসমর্পণে বিজয়। নয় মাসের যুদ্ধে ৩০ লাখ শহিদ ও ২ লাখ মা-বোনের সম্ভ্রমহানির কথা জাতীয়ভাবে স্বীকৃত।"},
    {"বাংলাদেশ: ইতিহাস","বীরশ্রেষ্ঠ ও খেতাব","মুক্তিযুদ্ধের সর্বোচ্চ বীরত্বের খেতাব বীরশ্রেষ্ঠ — ৭ জন: মোহাম্মদ মোস্তফা কামাল, মোহাম্মদ রুহুল আমিন, হামিদুর রহমান, মোহাম্মদ মহিউদ্দিন জাহাঙ্গীর, মতিউর রহমান, নূর মোহাম্মদ শেখ ও মুন্সী আবদুর রউফ। এরপর বীরউত্তম, বীরবিক্রম ও বীরপ্রতীক খেতাব দেওয়া হয়।"},
    {"বাংলাদেশ: ইতিহাস","ছয় দফা ও গণঅভ্যুত্থান","১৯৬৬ সালে শেখ মুজিবুর রহমানের ছয় দফা ছিল বাঙালির স্বায়ত্তশাসনের দাবি — একে ‘বাঙালির মুক্তির সনদ’ বলা হয়। ১৯৬৯-এর গণঅভ্যুত্থানে আইয়ুব খানের পতন হয় ও শেখ মুজিব ‘বঙ্গবন্ধু’ উপাধি পান। ১৯৭০-এর নির্বাচনে আওয়ামী লীগ সংখ্যাগরিষ্ঠতা পায়।"},
    {"বাংলাদেশ: সংবিধান ও রাষ্ট্র","সংবিধান: মূল তথ্য","বাংলাদেশের সংবিধান গৃহীত হয় ৪ নভেম্বর ১৯৭২, কার্যকর ১৬ ডিসেম্বর ১৯৭২। রাষ্ট্রের মূলনীতি: জাতীয়তাবাদ, সমাজতন্ত্র, গণতন্ত্র ও ধর্মনিরপেক্ষতা। সংবিধানে ১১টি ভাগ ও ১৫৩টি অনুচ্ছেদ আছে। রাষ্ট্রপতি রাষ্ট্রপ্রধান, প্রধানমন্ত্রী সরকারপ্রধান; জাতীয় সংসদ এককক্ষবিশিষ্ট, মোট ৩৫০ আসন (৩০০ সাধারণ + ৫০ সংরক্ষিত নারী আসন)।"},
    {"বাংলাদেশ: সংবিধান ও রাষ্ট্র","জাতীয় প্রতীক ও দিবস","জাতীয় সংগীত ‘আমার সোনার বাংলা’ (রবীন্দ্রনাথ), রণসংগীত ‘চল্ চল্ চল্’ (নজরুল), জাতীয় ফুল শাপলা, ফল কাঁঠাল, পাখি দোয়েল, মাছ ইলিশ, পশু রয়েল বেঙ্গল টাইগার, গাছ আমগাছ, খেলা কাবাডি। স্বাধীনতা দিবস ২৬ মার্চ, বিজয় দিবস ১৬ ডিসেম্বর, শহিদ দিবস ২১ ফেব্রুয়ারি।"},
    {"বাংলাদেশ: ভূগোল","নদী, হাওর ও উপকূল","প্রধান নদী পদ্মা, মেঘনা, যমুনা, ব্রহ্মপুত্র, কর্ণফুলী ও সুরমা। বাংলাদেশ নদীমাতৃক দেশ; সবচেয়ে বড় হাওর হাকালুকি, চলন বিল বড় বিলগুলোর একটি। দক্ষিণে বঙ্গোপসাগর; উপকূলীয় ম্যানগ্রোভ বন সুন্দরবন বিশ্বের সবচেয়ে বড় ম্যানগ্রোভ বন ও UNESCO বিশ্ব ঐতিহ্য। কক্সবাজার বিশ্বের দীর্ঘতম অবিচ্ছিন্ন প্রাকৃতিক বালুকাময় সমুদ্রসৈকত হিসেবে পরিচিত।"},
    {"বাংলাদেশ: ভূগোল","বিভাগ, জেলা ও সীমানা","বাংলাদেশে ৮টি বিভাগ ও ৬৪টি জেলা। আয়তন প্রায় ১,৪৭,৫৭০ বর্গকিলোমিটার। প্রতিবেশী দেশ ভারত ও মিয়ানমার; তিন দিকেই ভারতের সঙ্গে সীমানা সবচেয়ে দীর্ঘ। সর্বোচ্চ শৃঙ্গ নিয়ে পরিমাপভেদে ভিন্ন মত আছে — সাধারণত কেওক্রাডং/তাজিংডং ও সাকা হাফং-এর নাম আসে, তাই পরীক্ষায় হালনাগাদ বই মিলিয়ে নাও।"},
    {"বাংলাদেশ: অর্থনীতি","পোশাক, প্রবাসী আয় ও কৃষি","তৈরি পোশাক (RMG) বাংলাদেশের প্রধান রপ্তানি খাত; প্রবাসীদের পাঠানো রেমিট্যান্স বৈদেশিক মুদ্রার বড় উৎস। প্রধান ফসল ধান; পাট একসময় ‘সোনালি আঁশ’ হিসেবে বিখ্যাত ছিল। কেন্দ্রীয় ব্যাংক বাংলাদেশ ব্যাংক (প্রতিষ্ঠা ১৯৭১)। মুদ্রা টাকা, মুদ্রার প্রতীক ৳।"},
    {"বাংলাদেশ: অর্থনীতি","পদ্মা সেতু ও বড় অবকাঠামো","পদ্মা সেতু (সড়ক ও রেল) মুন্সীগঞ্জের মাওয়া থেকে শরীয়তপুরের জাজিরা পর্যন্ত পদ্মা নদীর ওপর; উদ্বোধন ২৫ জুন ২০২২, দৈর্ঘ্য ৬.১৫ কিলোমিটার, নিজস্ব অর্থায়নে নির্মিত। বঙ্গবন্ধু সেতু যমুনা নদীর ওপর (১৯৯৮)। ঢাকার মেট্রোরেল (MRT-6) চালু হয় ২০২২ সালে।"},
    {"বাংলাদেশ: সংস্কৃতি ও পুরস্কার","নোবেল ও আন্তর্জাতিক স্বীকৃতি","ড. মুহাম্মদ ইউনূস ও গ্রামীণ ব্যাংক ২০০৬ সালে নোবেল শান্তি পুরস্কার পান (ক্ষুদ্রঋণ)। ফজলে হাসান আবেদ ব্র্যাক প্রতিষ্ঠা করেন। স্থপতি লুই কান-এর নকশায় জাতীয় সংসদ ভবন। ষাট গম্বুজ মসজিদ (বাগেরহাট) ও পাহাড়পুর বৌদ্ধবিহার UNESCO বিশ্ব ঐতিহ্য।"},
    {"বাংলাদেশ: সংস্কৃতি ও পুরস্কার","খেলাধুলা","ক্রিকেটে বাংলাদেশের প্রথম টেস্ট জয় ২০০৫ সালে জিম্বাবুয়ের বিপক্ষে; ODI-তে প্রথম জয় ১৯৯৮ সালে কেনিয়ার বিপক্ষে। সাকিব আল হাসান বিশ্বের অন্যতম সেরা অলরাউন্ডার হিসেবে পরিচিত। জাতীয় খেলা কাবাডি। ২০২২ সালে বাংলাদেশ নারী দল সাফ চ্যাম্পিয়নশিপ জেতে। সাম্প্রতিক ফল বদলায় — হালনাগাদ খবর দেখে নাও।"},
    {"বিশ্ব: দেশ ও রাজধানী","এশিয়ার রাজধানী","ভারত—নয়াদিল্লি, পাকিস্তান—ইসলামাবাদ, নেপাল—কাঠমান্ডু, ভুটান—থিম্পু, শ্রীলংকা—শ্রী জয়াবর্ধেনেপুরা কোট্টে (আইনসভা রাজধানী; কলম্বো বাণিজ্যিক), মিয়ানমার—নেপিদো, চীন—বেইজিং, জাপান—টোকিও, দক্ষিণ কোরিয়া—সিউল, থাইল্যান্ড—ব্যাংকক, মালয়েশিয়া—কুয়ালালামপুর, সিঙ্গাপুর—সিঙ্গাপুর, ইন্দোনেশিয়া—জাকার্তা (নতুন রাজধানী নুসানতারা গড়ে উঠছে)।"},
    {"বিশ্ব: দেশ ও রাজধানী","ইউরোপ ও আমেরিকার রাজধানী","যুক্তরাজ্য—লন্ডন, ফ্রান্স—প্যারিস, জার্মানি—বার্লিন, ইতালি—রোম, স্পেন—মাদ্রিদ, রাশিয়া—মস্কো, তুরস্ক—আঙ্কারা (ইস্তাম্বুল নয়)। যুক্তরাষ্ট্র—ওয়াশিংটন ডি.সি., কানাডা—অটোয়া, মেক্সিকো—মেক্সিকো সিটি, ব্রাজিল—ব্রাসিলিয়া, আর্জেন্টিনা—বুয়েনোস আইরেস। অস্ট্রেলিয়া—ক্যানবেরা (সিডনি নয়), নিউজিল্যান্ড—ওয়েলিংটন।"},
    {"বিশ্ব: সংস্থা","জাতিসংঘ (UN)","প্রতিষ্ঠা ২৪ অক্টোবর ১৯৪৫, সদর দপ্তর নিউইয়র্ক। নিরাপত্তা পরিষদের স্থায়ী সদস্য ৫টি: যুক্তরাষ্ট্র, যুক্তরাজ্য, ফ্রান্স, রাশিয়া ও চীন — এদের ভেটো ক্ষমতা আছে। মহাসচিব জাতিসংঘের প্রধান প্রশাসনিক কর্মকর্তা। বাংলাদেশ জাতিসংঘে যোগ দেয় ১৯৭৪ সালে ও শান্তিরক্ষা মিশনে বড় অবদান রাখে।"},
    {"বিশ্ব: সংস্থা","WHO, UNESCO, UNICEF, WTO, IMF","WHO — বিশ্ব স্বাস্থ্য সংস্থা, সদর দপ্তর জেনেভা। UNESCO — শিক্ষা, বিজ্ঞান ও সংস্কৃতি, সদর দপ্তর প্যারিস। UNICEF — শিশুদের জন্য, সদর দপ্তর নিউইয়র্ক। WTO — বিশ্ব বাণিজ্য সংস্থা, জেনেভা। IMF — আন্তর্জাতিক মুদ্রা তহবিল ও বিশ্বব্যাংক — দুটোরই সদর দপ্তর ওয়াশিংটন ডি.সি.।"},
    {"বিশ্ব: সংস্থা","SAARC, ASEAN, OIC, EU","SAARC — দক্ষিণ এশিয়ার আঞ্চলিক সংস্থা, প্রতিষ্ঠা ১৯৮৫ সালে ঢাকায়, সচিবালয় কাঠমান্ডু, সদস্য ৮টি। ASEAN — দক্ষিণ-পূর্ব এশিয়ার দেশগুলোর সংস্থা, সচিবালয় জাকার্তা। OIC — ইসলামি সহযোগিতা সংস্থা, সদর দপ্তর জেদ্দা। EU — ইউরোপীয় ইউনিয়ন, মুদ্রা ইউরো (সব সদস্য দেশে নয়)।"},
    {"বিশ্ব: ভূগোল","মহাদেশ, মহাসাগর, নদী, পর্বত","সবচেয়ে বড় মহাদেশ এশিয়া, সবচেয়ে ছোট ওশেনিয়া/অস্ট্রেলিয়া। সবচেয়ে বড় মহাসাগর প্রশান্ত। দীর্ঘতম নদী নীল (বিতর্ক থাকলেও সাধারণভাবে), আমাজন পানির প্রবাহে সবচেয়ে বড়। সর্বোচ্চ শৃঙ্গ মাউন্ট এভারেস্ট (হিমালয়, নেপাল-চীন সীমান্ত)। সবচেয়ে বড় মরুভূমি সাহারা (উষ্ণ মরুভূমি হিসেবে)।"},
    {"বিশ্ব: ভূগোল","প্রণালি, খাল ও দ্বীপ","মালাক্কা প্রণালি মালয়েশিয়া-ইন্দোনেশিয়ার মাঝে, জিব্রাল্টার প্রণালি ইউরোপ-আফ্রিকার মাঝে। সুয়েজ খাল মিসরে ভূমধ্যসাগর ও লোহিত সাগরকে, পানামা খাল আটলান্টিক ও প্রশান্ত মহাসাগরকে যুক্ত করে। সবচেয়ে বড় দ্বীপ গ্রিনল্যান্ড; সবচেয়ে বড় দেশ আয়তনে রাশিয়া, জনসংখ্যায় ভারত (২০২৩ থেকে চীনকে ছাড়িয়ে)।"},
    {"বিশ্ব: বিজ্ঞান ও প্রযুক্তি","মহাকাশ ও আবিষ্কার","প্রথম কৃত্রিম উপগ্রহ স্পুটনিক-১ (সোভিয়েত ইউনিয়ন, ১৯৫৭)। মহাকাশে প্রথম মানুষ ইউরি গ্যাগারিন (১৯৬১)। চাঁদে প্রথম পা রাখেন নীল আর্মস্ট্রং (অ্যাপোলো-১১, ২০ জুলাই ১৯৬৯)। বাংলাদেশের প্রথম স্যাটেলাইট বঙ্গবন্ধু-১ উৎক্ষেপণ ২০১৮ সালে।"},
    {"বিশ্ব: বিজ্ঞান ও প্রযুক্তি","কম্পিউটার ও ইন্টারনেটের ইতিহাস","আধুনিক কম্পিউটারের জনক বলা হয় চার্লস ব্যাবেজকে (অ্যানালিটিক্যাল ইঞ্জিনের ধারণা)। ওয়ার্ল্ড ওয়াইড ওয়েব (WWW) উদ্ভাবন করেন টিম বার্নার্স-লি (১৯৮৯, CERN)। প্রথম প্রোগ্রামার হিসেবে অ্যাডা লাভলেসের নাম আসে। ইন্টারনেটের পূর্বসূরি ARPANET।"},
    {"বিশ্ব: পুরস্কার","নোবেল পুরস্কার","আলফ্রেড নোবেলের উইল অনুযায়ী ১৯০১ সাল থেকে পদার্থ, রসায়ন, চিকিৎসা, সাহিত্য ও শান্তিতে নোবেল পুরস্কার দেওয়া হয়; অর্থনীতিতে পুরস্কার শুরু ১৯৬৯ সালে। রবীন্দ্রনাথ ঠাকুর ১৯১৩ সালে সাহিত্যে নোবেল পান (গীতাঞ্জলি) — প্রথম এশীয় নোবেলজয়ী। পুরস্কার ঘোষণা অক্টোবরে, প্রদান ১০ ডিসেম্বর।"},
    {"বিশ্ব: খেলাধুলা","অলিম্পিক ও বিশ্বকাপ","আধুনিক অলিম্পিক শুরু ১৮৯৬ সালে এথেন্সে; প্রতি ৪ বছর পরপর গ্রীষ্মকালীন অলিম্পিক। ফুটবল বিশ্বকাপও ৪ বছর পরপর, আয়োজক FIFA; সবচেয়ে বেশি শিরোপা ব্রাজিলের (৫ বার)। ক্রিকেট বিশ্বকাপ আয়োজক ICC। সাম্প্রতিক আসরের ফল বদলায় — হালনাগাদ তথ্য মিলিয়ে নাও।"},
    {"বাংলাদেশ: ইতিহাস","স্বাধীনতা-পরবর্তী মূল ঘটনা","১৯৭২ সালে সংবিধান প্রণয়ন ও বাংলাদেশ ব্যাংকসহ রাষ্ট্রীয় প্রতিষ্ঠান গঠন। ১৯৭৪ সালে জাতিসংঘের সদস্যপদ। ১৫ আগস্ট ১৯৭৫ বঙ্গবন্ধু শেখ মুজিবুর রহমান সপরিবারে নিহত হন — জাতীয় শোক দিবস। ১৯৯০-এর গণঅভ্যুত্থানের পর সংসদীয় গণতন্ত্র ফিরে আসে। সাম্প্রতিক রাজনৈতিক ঘটনা দ্রুত বদলায়, তাই এই কার্ডে শুধু প্রতিষ্ঠিত ইতিহাস রাখা হয়েছে।"}
  };
  String gkCat="সব", gkQuery=""; boolean gkAnswer=false; int gkQuiz=-1;
  void showGeneralKnowledge(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🌍 সাধারণ জ্ঞান",22,NAVY,true));
    root.addView(tv("বাংলাদেশ ও বিশ্বের দরকারি তথ্য এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 মুক্তিযুদ্ধ, সংবিধান, জাতিসংঘ, রাজধানী… খুঁজুন");
    search.setText(gkQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){gkQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showGeneralKnowledge());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:GENERAL_KNOWLEDGE)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(gkCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(gkCat)?grad(0xFF065F46,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{gkCat=c;showGeneralKnowledge();});}
    LinearLayout q=col();q.setBackground(grad(0xFF065F46,0xFF064E3B,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(gkQuiz>=0){String[] g=GENERAL_KNOWLEDGE[gkQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল তথ্য মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(gkAnswer)q.addView(tv(g[2],14,0xFFD1FAE5,false),lp(-1,-2,8));
      Button ans=btn(gkAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF065F46);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{gkAnswer=!gkAnswer;showGeneralKnowledge();});}
    Button rnd=btn(gkQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF065F46);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{gkQuiz=new Random().nextInt(GENERAL_KNOWLEDGE.length);gkAnswer=false;showGeneralKnowledge();});
    int shown=0;
    for(String[] g:GENERAL_KNOWLEDGE){
      if(!gkCat.equals("সব")&&!g[0].equals(gkCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:gkQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF065F46,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","সাধারণ জ্ঞান");
        n.put("subject","সাধারণ জ্ঞান");n.put("topic",g[0]);n.put("title","🌍 "+g[1]);
        n.put("body",g[2]);n.put("tags","সাধারণ জ্ঞান,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF065F46);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("general-knowledge",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("general-knowledge",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — সাম্প্রতিক তথ্য (খেলার ফল, জনসংখ্যা, নতুন সিদ্ধান্ত) বদলাতে পারে, হালনাগাদ সূত্রে মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }


  // ---------- v4.9.0: ভূগোল ও পরিবেশ quick revision ----------
  static final String[][] GEOGRAPHY={
    {"প্রাকৃতিক ভূগোল","পৃথিবীর অভ্যন্তরীণ গঠন","পৃথিবীর স্তর: ভূত্বক (সবচেয়ে পাতলা, মহাদেশীয় ও মহাসাগরীয়), ম্যান্টল (মাঝের স্তর, আংশিক গলিত অ্যাসথেনোস্ফিয়ারসহ) ও কেন্দ্র (বাইরের তরল ও ভেতরের কঠিন অংশ, মূলত লোহা-নিকেল)। ভূমিকম্পের তরঙ্গ বিশ্লেষণ করে এই গঠন জানা গেছে।"},
    {"প্রাকৃতিক ভূগোল","প্লেট টেকটোনিক ও ভূমিকম্প","লিথোস্ফিয়ার কয়েকটি প্লেটে বিভক্ত; প্লেট সরে গেলে সংঘর্ষে পর্বত, দূরে সরে গেলে ফাটল ও আগ্নেয়গিরি, পাশাপাশি ঘষায় ভূমিকম্প হয়। ভূমিকম্পের কেন্দ্র ভূগর্ভে, উপকেন্দ্র তার ঠিক ওপরে ভূপৃষ্ঠে। রিখটার স্কেলে মাত্রা মাপা হয়; প্রতি ১ মাত্রা বাড়লে শক্তি প্রায় ৩২ গুণ বাড়ে।"},
    {"প্রাকৃতিক ভূগোল","শিলা ও খনিজ","শিলা তিন প্রকার: আগ্নেয় (ম্যাগমা/লাভা ঠান্ডা হয়ে, যেমন গ্রানাইট, ব্যাসল্ট), পাললিক (স্তরে স্তরে জমে, যেমন বেলেপাথর, চুনাপাথর — জীবাশ্ম এখানেই থাকে) ও রূপান্তরিত (তাপ-চাপে বদলে, যেমন মার্বেল, স্লেট)। শিলাচক্রে এক শিলা অন্য শিলায় রূপ নেয়।"},
    {"প্রাকৃতিক ভূগোল","আবহাওয়া ও জলবায়ু","আবহাওয়া স্বল্পমেয়াদি অবস্থা, জলবায়ু দীর্ঘমেয়াদি (সাধারণত ৩০ বছরের) গড়। বায়ুমণ্ডলের স্তর: ট্রপোস্ফিয়ার (আবহাওয়া এখানেই), স্ট্র্যাটোস্ফিয়ার (ওজোন স্তর), মেসোস্ফিয়ার, থার্মোস্ফিয়ার। তাপমাত্রা, চাপ, আর্দ্রতা, বায়ু ও বৃষ্টিপাত আবহাওয়ার উপাদান।"},
    {"প্রাকৃতিক ভূগোল","মৌসুমি বায়ু ও বাংলাদেশের বৃষ্টি","গ্রীষ্মে স্থলভাগ গরম হলে নিম্নচাপ তৈরি হয়, বঙ্গোপসাগর থেকে আর্দ্র দক্ষিণ-পশ্চিম মৌসুমি বায়ু এসে প্রচুর বৃষ্টি দেয় (জুন–সেপ্টেম্বর বর্ষাকাল)। শীতে উত্তর-পূর্ব শুষ্ক বায়ুতে আবহাওয়া শুষ্ক থাকে। কালবৈশাখী গ্রীষ্মের শুরুতে বজ্রঝড়সহ ঝোড়ো হাওয়া।"},
    {"প্রাকৃতিক ভূগোল","নদী ও ভূমিরূপ","নদীর কাজ: ক্ষয়, বহন ও সঞ্চয়। উচ্চপ্রবাহে V-আকৃতির উপত্যকা ও জলপ্রপাত, মধ্যপ্রবাহে বাঁক (মিয়েন্ডার), নিম্নপ্রবাহে প্লাবনভূমি, বদ্বীপ ও অশ্বখুরাকৃতি হ্রদ গড়ে ওঠে। গঙ্গা-ব্রহ্মপুত্র-মেঘনার বদ্বীপ বিশ্বের সবচেয়ে বড় বদ্বীপগুলোর একটি।"},
    {"প্রাকৃতিক ভূগোল","মহাসাগর ও স্রোত","মহাসাগর পাঁচটি: প্রশান্ত (সবচেয়ে বড় ও গভীর), আটলান্টিক, ভারত, দক্ষিণ ও আর্কটিক। উষ্ণ ও শীতল সমুদ্রস্রোত উপকূলের জলবায়ু বদলে দেয় (যেমন উষ্ণ গালফ স্ট্রিম পশ্চিম ইউরোপকে উষ্ণ রাখে)। জোয়ার-ভাটা হয় চাঁদ ও সূর্যের মহাকর্ষে; ভরা কটাল পূর্ণিমা-অমাবস্যায়।"},
    {"মানব ভূগোল","জনসংখ্যা ও ঘনত্ব","জনসংখ্যার ঘনত্ব = মোট জনসংখ্যা ÷ আয়তন। জন্মহার ও মৃত্যুহারের পার্থক্যে স্বাভাবিক বৃদ্ধি; অভিবাসনও জনসংখ্যা বদলায়। জনসংখ্যা পিরামিডে বয়স-লিঙ্গ কাঠামো বোঝা যায় — প্রশস্ত ভিত্তি মানে তরুণ জনসংখ্যা বেশি। বাংলাদেশ বিশ্বের অন্যতম ঘনবসতিপূর্ণ দেশ।"},
    {"মানব ভূগোল","নগরায়ণ ও বসতি","গ্রাম থেকে শহরে মানুষের স্থানান্তর ও শহরের বৃদ্ধিই নগরায়ণ। কারণ: কর্মসংস্থান, শিক্ষা, সেবা। সমস্যা: বস্তি, যানজট, পানি-বিদ্যুৎ সংকট, দূষণ। বসতি ছড়ানো, গুচ্ছবদ্ধ বা রৈখিক (নদী/সড়কের পাশে) হতে পারে। ঢাকা বিশ্বের বড় মেগাসিটিগুলোর একটি।"},
    {"মানব ভূগোল","কৃষি ও খাদ্য","কৃষির ধরন: জীবিকানির্ভর (নিজের খাবারের জন্য), বাণিজ্যিক, বাগান কৃষি (চা, রাবার)। বাংলাদেশে প্রধান ফসল ধান; আমন বর্ষায়, বোরো শীতে সেচে, আউশ গ্রীষ্মে। শস্য নিবিড়তা = এক বছরে একই জমিতে কতবার ফসল। সেচ, সার ও উন্নত বীজে ফলন বাড়ে।"},
    {"মানব ভূগোল","শিল্প ও সম্পদ","শিল্পের অবস্থান নির্ভর করে কাঁচামাল, শ্রম, শক্তি, পরিবহন ও বাজারের ওপর। বাংলাদেশে তৈরি পোশাক প্রধান শিল্প; পাটশিল্প, চা, চামড়া, ওষুধ ও জাহাজভাঙা শিল্পও গুরুত্বপূর্ণ। সম্পদ নবায়নযোগ্য (সৌর, বায়ু, পানি) ও অনবায়নযোগ্য (কয়লা, তেল, গ্যাস) — টেকসই ব্যবহার জরুরি।"},
    {"মানব ভূগোল","পরিবহন ও যোগাযোগ","পরিবহন: সড়ক, রেল, নৌ ও আকাশপথ। নদীমাতৃক বাংলাদেশে নৌপথ সস্তা কিন্তু ধীর; সড়ক দ্রুত ও নমনীয়। পদ্মা সেতু দক্ষিণ-পশ্চিমাঞ্চলের সঙ্গে রাজধানীর সরাসরি সড়ক-রেল যোগাযোগ এনেছে। বন্দর: চট্টগ্রাম প্রধান সমুদ্রবন্দর, মোংলা ও পায়রা অন্য বন্দর।"},
    {"বাংলাদেশ","ভূপ্রকৃতি: তিন ভাগ","বাংলাদেশের ভূপ্রকৃতি তিন ভাগে ভাগ করা যায়: (১) টারশিয়ারি পাহাড় (চট্টগ্রাম, পার্বত্য চট্টগ্রাম, সিলেটের টিলা), (২) প্লাইস্টোসিন সোপান (বরেন্দ্র, মধুপুর, লালমাই — পুরোনো পলি, উঁচু), (৩) সাম্প্রতিক প্লাবনভূমি (নদীর পলিতে গঠিত, দেশের বেশিরভাগ)।"},
    {"বাংলাদেশ","নদী ব্যবস্থা","প্রধান নদীপ্রবাহ: গঙ্গা (পদ্মা), ব্রহ্মপুত্র (যমুনা) ও মেঘনা — তিনটি মিলে বঙ্গোপসাগরে পড়ে। পদ্মা-যমুনা মিলিত হয় গোয়ালন্দে, পরে মেঘনার সঙ্গে চাঁদপুরে। অন্য নদী: কর্ণফুলী, সুরমা-কুশিয়ারা, তিস্তা, ধরলা। নদীভাঙন ও পলি জমা দুটোই বাংলাদেশের বাস্তবতা।"},
    {"বাংলাদেশ","জলবায়ু ও ঋতু","বাংলাদেশের জলবায়ু ক্রান্তীয় মৌসুমি। ছয় ঋতু থাকলেও প্রধান তিনটি: গ্রীষ্ম, বর্ষা ও শীত। বার্ষিক বৃষ্টিপাতের বড় অংশ বর্ষায় হয়; সিলেট অঞ্চলে বৃষ্টি সবচেয়ে বেশি, পশ্চিমে (রাজশাহী) কম। শীতে উত্তরাঞ্চলে তাপমাত্রা বেশি কমে।"},
    {"বাংলাদেশ","মাটি ও বন","প্লাবনভূমির পলিমাটি উর্বর; বরেন্দ্র ও মধুপুরের লালমাটি তুলনামূলক কম উর্বর; উপকূলে লবণাক্ত মাটি। বন: সুন্দরবন (ম্যানগ্রোভ, সুন্দরী গাছ), পাহাড়ি চিরহরিৎ বন, শালবন (মধুপুর-ভাওয়াল) ও গ্রামীণ বন। বনভূমি বাড়ানো পরিবেশের জন্য জরুরি।"},
    {"পরিবেশ ও দুর্যোগ","বন্যা ও নদীভাঙন","বন্যার কারণ: অতিবৃষ্টি, উজানের পানি, নদীর নাব্যতা কমা, বাঁধ ভাঙা। বন্যা ফসল ও ঘরবাড়ি নষ্ট করে, তবে পলি জমিয়ে মাটি উর্বরও করে। নদীভাঙনে প্রতি বছর অনেক মানুষ ভিটেমাটি হারায়। সমাধান: বাঁধ, ড্রেজিং, আগাম সতর্কতা, বন্যাসহিষ্ণু ফসল।"},
    {"পরিবেশ ও দুর্যোগ","ঘূর্ণিঝড় ও জলোচ্ছ্বাস","বঙ্গোপসাগরে সৃষ্ট ঘূর্ণিঝড় উপকূলে আঘাত হানলে জলোচ্ছ্বাসে লবণাক্ত পানি ঢুকে পড়ে। ১৯৭০ ও ১৯৯১-এর ঘূর্ণিঝড়ে ব্যাপক প্রাণহানি হয়েছিল; সিডর (২০০৭) ও আম্ফান (২০২০) সাম্প্রতিক বড় ঝড়। সাইক্লোন শেল্টার, আগাম সতর্কতা ও উপকূলীয় বন প্রাণ বাঁচায়।"},
    {"পরিবেশ ও দুর্যোগ","জলবায়ু পরিবর্তন","গ্রিনহাউস গ্যাস (CO₂, মিথেন) বাড়ায় পৃথিবী উষ্ণ হচ্ছে: সমুদ্রপৃষ্ঠের উচ্চতা বৃদ্ধি, লবণাক্ততা, খরা-বন্যার তীব্রতা। নিচু বদ্বীপ হিসেবে বাংলাদেশ সবচেয়ে ঝুঁকিপূর্ণ দেশগুলোর একটি। সমাধান: নবায়নযোগ্য শক্তি, বনায়ন, জ্বালানি সাশ্রয় ও অভিযোজন।"},
    {"পরিবেশ ও দুর্যোগ","দূষণ ও বর্জ্য","বায়ুদূষণ (যানবাহন, ইটভাটা, শিল্প), পানিদূষণ (শিল্পবর্জ্য, পয়ঃনিষ্কাশন), শব্দ ও প্লাস্টিক দূষণ বড় সমস্যা। বুড়িগঙ্গাসহ ঢাকার নদীগুলো মারাত্মক দূষিত। সমাধান: বর্জ্য শোধন, প্লাস্টিক কমানো, গণপরিবহন, সবুজায়ন ও আইনের প্রয়োগ।"},
    {"পরিবেশ ও দুর্যোগ","খরা ও লবণাক্ততা","খরায় ফসল নষ্ট হয়, বিশেষ করে বরেন্দ্র অঞ্চলে ভূগর্ভস্থ পানি নেমে যাচ্ছে। উপকূলে সমুদ্রের লবণপানি ঢুকে মাটি-পানি লবণাক্ত হচ্ছে, ধান চাষ কঠিন হচ্ছে। লবণসহিষ্ণু ধানের জাত, বৃষ্টির পানি সংরক্ষণ ও পুকুর খনন অভিযোজনের উপায়।"},
    {"মানচিত্র ও GIS","অক্ষাংশ, দ্রাঘিমাংশ ও সময়","অক্ষাংশ নিরক্ষরেখা (০°) থেকে উত্তর-দক্ষিণে ৯০° পর্যন্ত; দ্রাঘিমাংশ মূল মধ্যরেখা (গ্রিনিচ, ০°) থেকে পূর্ব-পশ্চিমে ১৮০° পর্যন্ত। প্রতি ১৫° দ্রাঘিমায় সময়ের পার্থক্য ১ ঘণ্টা। বাংলাদেশের প্রমাণ সময় ৯০° পূর্ব দ্রাঘিমা অনুযায়ী GMT+6।"},
    {"মানচিত্র ও GIS","মানচিত্রের স্কেল ও প্রতীক","স্কেল মানে মানচিত্রের দূরত্ব ও ভূমির প্রকৃত দূরত্বের অনুপাত (যেমন ১:৫০,০০০)। বড় স্কেলে ছোট এলাকা বিস্তারিত, ছোট স্কেলে বড় এলাকা সংক্ষেপে দেখানো হয়। সমোন্নতি রেখা সমান উচ্চতার বিন্দু যুক্ত করে; কাছাকাছি রেখা মানে খাড়া ঢাল।"},
    {"মানচিত্র ও GIS","GIS, GPS ও রিমোট সেন্সিং","GIS (ভৌগোলিক তথ্য ব্যবস্থা) দিয়ে মানচিত্রের স্তরে স্তরে তথ্য বিশ্লেষণ করা যায় — বন্যা ঝুঁকি, নগর পরিকল্পনায় কাজে লাগে। GPS স্যাটেলাইট দিয়ে অবস্থান নির্ণয় করে। রিমোট সেন্সিংয়ে স্যাটেলাইট ছবি থেকে ভূমি, ফসল ও দুর্যোগের তথ্য পাওয়া যায়।"}
  };
  String geoCat="সব", geoQuery=""; boolean geoAnswer=false; int geoQuiz=-1;
  void showGeography(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🗺️ ভূগোল ও পরিবেশ",22,NAVY,true));
    root.addView(tv("পৃথিবী, জলবায়ু, বাংলাদেশ ও দুর্যোগের মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 নদী, মৌসুমি, বন্যা, ঘূর্ণিঝড়, GIS… খুঁজুন");
    search.setText(geoQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){geoQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showGeography());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:GEOGRAPHY)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(geoCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(geoCat)?grad(0xFF0E7490,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{geoCat=c;showGeography();});}
    LinearLayout q=col();q.setBackground(grad(0xFF0E7490,0xFF155E75,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(geoQuiz>=0){String[] g=GEOGRAPHY[geoQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(geoAnswer)q.addView(tv(g[2],14,0xFFCFFAFE,false),lp(-1,-2,8));
      Button ans=btn(geoAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF0E7490);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{geoAnswer=!geoAnswer;showGeography();});}
    Button rnd=btn(geoQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF0E7490);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{geoQuiz=new Random().nextInt(GEOGRAPHY.length);geoAnswer=false;showGeography();});
    int shown=0;
    for(String[] g:GEOGRAPHY){
      if(!geoCat.equals("সব")&&!g[0].equals(geoCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:geoQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF0E7490,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","ভূগোল ও পরিবেশ");
        n.put("subject","ভূগোল");n.put("topic",g[0]);n.put("title","🗺️ "+g[1]);
        n.put("body",g[2]);n.put("tags","ভূগোল,পরিবেশ,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF0E7490);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("geography",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("geography",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — মানচিত্র, চিত্র ও হালনাগাদ তথ্যের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }


  // ---------- v5.0.0: অর্থনীতি quick revision ----------
  static final String[][] ECONOMICS={
    {"মৌলিক ধারণা","অর্থনীতি ও দুষ্প্রাপ্যতা","মানুষের অভাব অসীম, কিন্তু সম্পদ সীমিত — এই দুষ্প্রাপ্যতা থেকেই পছন্দ ও বিকল্প ব্যয়ের প্রশ্ন আসে। অর্থনীতি সীমিত সম্পদ দিয়ে সর্বোচ্চ কল্যাণ পাওয়ার উপায় খোঁজে। ব্যষ্টিক অর্থনীতি ব্যক্তি/প্রতিষ্ঠান নিয়ে, সামষ্টিক অর্থনীতি পুরো দেশের আয়, কর্মসংস্থান ও মূল্যস্তর নিয়ে আলোচনা করে।"},
    {"মৌলিক ধারণা","সুযোগ ব্যয়","কোনো সিদ্ধান্ত নিলে যে সেরা বিকল্পটি ছেড়ে দিতে হয়, তার মূল্যই সুযোগ ব্যয়। যেমন পড়াশোনার সময় কাজ না করলে হারানো মজুরি পড়ার সুযোগ ব্যয়ের অংশ। প্রতিটি সিদ্ধান্তে প্রকৃত ব্যয়ের সঙ্গে সুযোগ ব্যয়ও ভাবতে হয়।"},
    {"মৌলিক ধারণা","চাহিদা ও চাহিদার সূত্র","অন্য সব স্থির থাকলে দাম বাড়লে চাহিদার পরিমাণ কমে, দাম কমলে বাড়ে — এটাই চাহিদার সূত্র, তাই চাহিদা রেখা নিম্নগামী। আয়, রুচি, বিকল্প পণ্যের দাম বদলালে পুরো চাহিদা রেখা সরে যায়।"},
    {"মৌলিক ধারণা","জোগান ও ভারসাম্য দাম","দাম বাড়লে উৎপাদক বেশি জোগান দিতে চায়, তাই জোগান রেখা ঊর্ধ্বগামী। যেখানে চাহিদা ও জোগান সমান, সেটাই ভারসাম্য দাম ও পরিমাণ। দাম ভারসাম্যের বেশি হলে উদ্বৃত্ত, কম হলে ঘাটতি তৈরি হয়।"},
    {"মৌলিক ধারণা","স্থিতিস্থাপকতা","দামের শতাংশ পরিবর্তনে চাহিদা কত শতাংশ বদলায়, তাই চাহিদার দাম-স্থিতিস্থাপকতা। প্রয়োজনীয় পণ্যে (লবণ, ওষুধ) এটি কম, বিলাসপণ্য ও বিকল্প বেশি থাকলে বেশি। স্থিতিস্থাপক চাহিদায় দাম কমালে মোট আয় বাড়তে পারে।"},
    {"বাজার ও প্রতিষ্ঠান","বাজারের ধরন","পূর্ণ প্রতিযোগিতায় অনেক ক্রেতা-বিক্রেতা, একই পণ্য, দাম বাজারেই ঠিক হয়। একচেটিয়া বাজারে একজন বিক্রেতা। অলিগোপলিতে অল্প কয়েকটি বড় প্রতিষ্ঠান, একচেটিয়া প্রতিযোগিতায় অনেক প্রতিষ্ঠান কিন্তু পণ্যে পার্থক্য থাকে।"},
    {"বাজার ও প্রতিষ্ঠান","উৎপাদন ব্যয় ও মুনাফা","স্থির ব্যয় উৎপাদন না হলেও থাকে (ভাড়া), পরিবর্তনশীল ব্যয় উৎপাদনের সঙ্গে বদলায় (কাঁচামাল)। মোট আয় থেকে সব ব্যয় বাদ দিলে মুনাফা; অর্থনৈতিক মুনাফায় সুযোগ ব্যয়ও বাদ যায়। প্রান্তিক ব্যয় = প্রান্তিক আয় হলে মুনাফা সর্বোচ্চের শর্ত পূরণ হয়।"},
    {"বাজার ও প্রতিষ্ঠান","বাজার ব্যর্থতা","বাহ্যিকতা (দূষণ), গণপণ্য (সড়কবাতি), একচেটিয়া ক্ষমতা ও তথ্যের অসমতায় বাজার নিজে থেকে দক্ষ ফল দিতে পারে না। তখন সরকার কর, ভর্তুকি, নিয়ন্ত্রণ বা নিজে সেবা দিয়ে হস্তক্ষেপ করে।"},
    {"জাতীয় আয়","GDP ও GNP","GDP হলো নির্দিষ্ট সময়ে দেশের ভেতরে উৎপাদিত সব চূড়ান্ত পণ্য ও সেবার বাজারমূল্য। GNP-তে দেশের নাগরিকদের বিদেশের আয় যোগ, বিদেশিদের এ দেশের আয় বাদ যায়। মাথাপিছু আয় = জাতীয় আয় ÷ জনসংখ্যা।"},
    {"জাতীয় আয়","নামমাত্র ও প্রকৃত GDP","নামমাত্র GDP চলতি দামে হিসাব হয়, তাই মূল্যস্ফীতিতেও বাড়ে। প্রকৃত GDP ভিত্তি বছরের দামে হিসাব হয় বলে আসল উৎপাদন বৃদ্ধি বোঝা যায়। GDP ডিফ্লেটর = নামমাত্র ÷ প্রকৃত × ১০০।"},
    {"জাতীয় আয়","বেকারত্ব","কাজ করতে সক্ষম ও ইচ্ছুক হয়েও কাজ না পেলে বেকার। ধরন: ঘর্ষণজনিত (কাজ বদলের মাঝে), কাঠামোগত (দক্ষতা মেলে না), চক্রজনিত (মন্দায়), মৌসুমি ও ছদ্ম বেকারত্ব (কৃষিতে প্রয়োজনের বেশি লোক)।"},
    {"মুদ্রা ও ব্যাংক","মুদ্রাস্ফীতি","সাধারণ মূল্যস্তর ক্রমাগত বাড়লে মুদ্রাস্ফীতি; টাকার ক্রয়ক্ষমতা কমে। কারণ: চাহিদা বেশি (demand-pull), ব্যয় বেড়ে যাওয়া (cost-push), অতিরিক্ত মুদ্রা সরবরাহ। ভোক্তা মূল্য সূচক (CPI) দিয়ে মাপা হয়। সঞ্চয়কারী ক্ষতিগ্রস্ত, ঋণগ্রহীতা লাভবান হতে পারে।"},
    {"মুদ্রা ও ব্যাংক","কেন্দ্রীয় ব্যাংক ও মুদ্রানীতি","বাংলাদেশ ব্যাংক দেশের কেন্দ্রীয় ব্যাংক: মুদ্রা ছাপে, ব্যাংক নিয়ন্ত্রণ করে, মুদ্রাস্ফীতি নিয়ন্ত্রণে নীতি সুদহার (repo rate) বাড়ায়-কমায়। সুদহার বাড়ালে ঋণ ব্যয়বহুল হয়ে চাহিদা ও মূল্যস্ফীতি কমে; কমালে অর্থনীতি চাঙা হয়।"},
    {"মুদ্রা ও ব্যাংক","বাণিজ্যিক ব্যাংক ও ঋণ সৃষ্টি","বাণিজ্যিক ব্যাংক আমানত নেয় ও ঋণ দেয়। আমানতের একটি অংশ রিজার্ভ রেখে বাকি ঋণ দিলে ব্যাংক ব্যবস্থায় মোট আমানত ও মুদ্রা সরবরাহ বাড়ে — একেই ঋণ সৃষ্টি বলে। সুদের ব্যবধান ব্যাংকের আয়ের প্রধান উৎস।"},
    {"মুদ্রা ও ব্যাংক","সুদ ও বিনিয়োগ","সুদ হলো টাকা ব্যবহারের দাম। সুদহার বেশি হলে সঞ্চয় আকর্ষণীয় হয় কিন্তু ঋণ নিয়ে বিনিয়োগ কমে; সুদহার কম হলে উল্টোটা। প্রকৃত সুদহার ≈ নামমাত্র সুদহার − মুদ্রাস্ফীতির হার।"},
    {"সরকারি অর্থ","বাজেট ও রাজস্ব নীতি","সরকারের এক বছরের আয়-ব্যয়ের পরিকল্পনাই বাজেট। আয়ের প্রধান উৎস কর (আয়কর, ভ্যাট, শুল্ক)। ব্যয় আয়ের বেশি হলে বাজেট ঘাটতি, যা ঋণ নিয়ে পূরণ হয়। কর কমানো/ব্যয় বাড়ানো সম্প্রসারণমূলক, উল্টোটা সংকোচনমূলক রাজস্ব নীতি।"},
    {"সরকারি অর্থ","করের ধরন","প্রত্যক্ষ কর সরাসরি আয়/সম্পদে (আয়কর), পরোক্ষ কর পণ্য-সেবা কেনার সময় (ভ্যাট)। প্রগতিশীল করে আয় বাড়লে হার বাড়ে, সমানুপাতিক করে হার একই থাকে। কর ফাঁকি অবৈধ, কর এড়ানো আইনের ফাঁক ব্যবহার করা।"},
    {"বাংলাদেশের অর্থনীতি","প্রধান খাত ও রপ্তানি","বাংলাদেশের অর্থনীতির প্রধান খাত কৃষি, শিল্প ও সেবা; সেবা খাতের অবদান সবচেয়ে বড়। তৈরি পোশাক প্রধান রপ্তানি পণ্য। প্রবাসী আয় (রেমিট্যান্স) বৈদেশিক মুদ্রার বড় উৎস এবং গ্রামীণ অর্থনীতিতে বড় ভূমিকা রাখে।"},
    {"বাংলাদেশের অর্থনীতি","দারিদ্র্য ও মানব উন্নয়ন","শুধু আয় নয়, শিক্ষা, স্বাস্থ্য ও জীবনমান মিলিয়ে মানব উন্নয়ন সূচক (HDI) তৈরি। দারিদ্র্য কমাতে শিক্ষা, স্বাস্থ্যসেবা, ক্ষুদ্রঋণ, সামাজিক নিরাপত্তা (ভাতা) ও কর্মসংস্থান জরুরি। ক্ষুদ্রঋণে গ্রামীণ ব্যাংকের ভূমিকা বিশ্বখ্যাত।"},
    {"বাংলাদেশের অর্থনীতি","কৃষি ও খাদ্য নিরাপত্তা","ধান প্রধান ফসল; সেচ, উন্নত বীজ ও সারে উৎপাদন বেড়েছে। খাদ্য নিরাপত্তা মানে সবার জন্য পর্যাপ্ত, পুষ্টিকর খাবারের সহজলভ্যতা ও কেনার সামর্থ্য। জলবায়ু পরিবর্তন, লবণাক্ততা ও জমি কমা কৃষির বড় চ্যালেঞ্জ।"},
    {"আন্তর্জাতিক বাণিজ্য","তুলনামূলক সুবিধা","যে দেশ তুলনামূলক কম সুযোগ ব্যয়ে পণ্য বানাতে পারে, সেই পণ্যে বিশেষায়িত হয়ে বাণিজ্য করলে দুই দেশই লাভবান হয় — এটাই তুলনামূলক সুবিধার তত্ত্ব (রিকার্ডো)। তাই বাণিজ্যে দুই পক্ষেরই জয় সম্ভব।"},
    {"আন্তর্জাতিক বাণিজ্য","বাণিজ্য ভারসাম্য ও লেনদেন ভারসাম্য","রপ্তানি − আমদানি = বাণিজ্য ভারসাম্য; রপ্তানি বেশি হলে উদ্বৃত্ত, আমদানি বেশি হলে ঘাটতি। লেনদেন ভারসাম্যে পণ্যের সঙ্গে সেবা, রেমিট্যান্স ও মূলধন প্রবাহও থাকে। চলতি হিসাবের ঘাটতি দীর্ঘদিন থাকলে বৈদেশিক মুদ্রার রিজার্ভে চাপ পড়ে।"},
    {"আন্তর্জাতিক বাণিজ্য","বিনিময় হার","এক মুদ্রার বিপরীতে অন্য মুদ্রার দামই বিনিময় হার। টাকার মান কমলে (অবমূল্যায়ন) রপ্তানি সস্তা হয়ে বাড়তে পারে, কিন্তু আমদানি ব্যয়বহুল হয়। ভাসমান হারে বাজারই দাম ঠিক করে, কেন্দ্রীয় ব্যাংক মাঝে মাঝে হস্তক্ষেপ করে।"},
    {"আন্তর্জাতিক বাণিজ্য","বিশ্বায়ন ও সংস্থা","বিশ্বায়নে পণ্য, মূলধন, প্রযুক্তি ও মানুষের চলাচল বাড়ে — সুযোগের সঙ্গে প্রতিযোগিতা ও ঝুঁকিও বাড়ে। WTO বাণিজ্যের নিয়ম দেখে, IMF আর্থিক স্থিতিশীলতায় ঋণ দেয়, বিশ্বব্যাংক উন্নয়ন প্রকল্পে ঋণ ও সহায়তা দেয়।"}
  };
  String ecoCat="সব", ecoQuery=""; boolean ecoAnswer=false; int ecoQuiz=-1;
  void showEconomics(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  💹 অর্থনীতি",22,NAVY,true));
    root.addView(tv("চাহিদা-জোগান, বাজার, ব্যাংক, বাজেট ও বাণিজ্যের মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 চাহিদা, GDP, মুদ্রাস্ফীতি, বাজেট, রেমিট্যান্স… খুঁজুন");
    search.setText(ecoQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){ecoQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showEconomics());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:ECONOMICS)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(ecoCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(ecoCat)?grad(0xFF166534,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{ecoCat=c;showEconomics();});}
    LinearLayout q=col();q.setBackground(grad(0xFF166534,0xFF14532D,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(ecoQuiz>=0){String[] g=ECONOMICS[ecoQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(ecoAnswer)q.addView(tv(g[2],14,0xFFDCFCE7,false),lp(-1,-2,8));
      Button ans=btn(ecoAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF166534);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{ecoAnswer=!ecoAnswer;showEconomics();});}
    Button rnd=btn(ecoQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF166534);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{ecoQuiz=new Random().nextInt(ECONOMICS.length);ecoAnswer=false;showEconomics();});
    int shown=0;
    for(String[] g:ECONOMICS){
      if(!ecoCat.equals("সব")&&!g[0].equals(ecoCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:ecoQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF166534,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","অর্থনীতি");
        n.put("subject","অর্থনীতি");n.put("topic",g[0]);n.put("title","💹 "+g[1]);
        n.put("body",g[2]);n.put("tags","অর্থনীতি,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF166534);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("economics",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("economics",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — হালনাগাদ পরিসংখ্যান ও বিস্তারিতের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }


  // ---------- v5.1.0: পৌরনীতি ও সুশাসন quick revision ----------
  static final String[][] CIVICS={
    {"রাষ্ট্র ও নাগরিক","রাষ্ট্রের উপাদান","রাষ্ট্রের চারটি মৌলিক উপাদান জনসমষ্টি, নির্দিষ্ট ভূখণ্ড, সরকার ও সার্বভৌমত্ব। সার্বভৌমত্ব মানে রাষ্ট্রের ভেতরে সর্বোচ্চ ক্ষমতা এবং বাইরের শক্তির অধীন না থাকা। সরকার রাষ্ট্রের ইচ্ছা বাস্তবায়নের মাধ্যম, তাই সরকার বদলালেও রাষ্ট্র টিকে থাকে।"},
    {"রাষ্ট্র ও নাগরিক","নাগরিক ও অধিবাসী","নাগরিক রাষ্ট্রের রাজনৈতিক অধিকার ভোগ করে এবং রাষ্ট্রের প্রতি আনুগত্য ও দায়িত্ব পালন করে। অধিবাসী কোনো দেশে বসবাস করলেও সব রাজনৈতিক অধিকার নাও পেতে পারে। জন্মসূত্র, বংশসূত্র বা আইনি প্রক্রিয়ায় নাগরিকত্ব পাওয়া যায়।"},
    {"রাষ্ট্র ও নাগরিক","নাগরিকের অধিকার ও কর্তব্য","ভোট দেওয়া, মতপ্রকাশ, শিক্ষা, নিরাপত্তা ও আইনের আশ্রয় পাওয়া নাগরিকের গুরুত্বপূর্ণ অধিকার। আইন মানা, কর দেওয়া, ভোট দেওয়া, সম্পদ রক্ষা ও অন্যের অধিকারকে সম্মান করা কর্তব্য। অধিকার ও কর্তব্য একে অপরের পরিপূরক।"},
    {"রাষ্ট্র ও নাগরিক","আইন ও নৈতিকতা","আইন রাষ্ট্র কর্তৃক প্রণীত ও বলবৎযোগ্য নিয়ম; ভাঙলে শাস্তি হতে পারে। নৈতিকতা সমাজের উচিত-অনুচিত বোধ থেকে আসে এবং বিবেক দ্বারা পরিচালিত হয়। সব নৈতিক নিয়ম আইন নয়, আবার সব আইনের ভিত্তিও নৈতিক হতে পারে।"},
    {"রাষ্ট্র ও নাগরিক","স্বাধীনতা ও সাম্য","স্বাধীনতা মানে আইনের সীমার মধ্যে নিজের মত ও কাজের সুযোগ; অন্যের অধিকার ক্ষুণ্ন করা স্বাধীনতা নয়। সাম্য মানে আইনের চোখে সমান মর্যাদা ও সুযোগ। স্বাধীনতা ও সাম্য একসঙ্গে থাকলেই গণতন্ত্র অর্থবহ হয়।"},
    {"সংবিধান ও সরকার","সংবিধান","সংবিধান রাষ্ট্র পরিচালনার সর্বোচ্চ আইন। এতে সরকারের গঠন, ক্ষমতার বণ্টন, নাগরিকের মৌলিক অধিকার ও রাষ্ট্র পরিচালনার মূলনীতি থাকে। কোনো আইন সংবিধানের সঙ্গে সাংঘর্ষিক হলে তা বাতিল হতে পারে।"},
    {"সংবিধান ও সরকার","বাংলাদেশের সংবিধানের মূলনীতি","বাংলাদেশের রাষ্ট্র পরিচালনার মূলনীতি জাতীয়তাবাদ, সমাজতন্ত্র, গণতন্ত্র ও ধর্মনিরপেক্ষতা। সংবিধান জনগণের সার্বভৌমত্ব, মৌলিক মানবাধিকার, আইনের শাসন ও বিচার বিভাগের স্বাধীনতার কথা বলে। রাষ্ট্রভাষা বাংলা এবং জাতীয় সংগীত ও পতাকার বিধানও এতে আছে।"},
    {"সংবিধান ও সরকার","ক্ষমতার পৃথকীকরণ","আইন প্রণয়ন, শাসন পরিচালনা ও বিচার—এই তিন ক্ষমতা আলাদা বিভাগে থাকলে ক্ষমতার অপব্যবহার কমে। আইন বিভাগ আইন করে, নির্বাহী বিভাগ তা বাস্তবায়ন করে এবং বিচার বিভাগ আইনের ব্যাখ্যা ও বিরোধ নিষ্পত্তি করে। পারস্পরিক নিয়ন্ত্রণ ও ভারসাম্যও জরুরি।"},
    {"সংবিধান ও সরকার","সংসদীয় সরকার","সংসদীয় ব্যবস্থায় নির্বাহী বিভাগ আইনসভার কাছে দায়বদ্ধ থাকে। প্রধানমন্ত্রী ও মন্ত্রিসভা সংসদের আস্থা হারালে ক্ষমতায় থাকতে পারে না। রাষ্ট্রপতি রাষ্ট্রপ্রধান, কিন্তু প্রকৃত শাসনক্ষমতা প্রধানমন্ত্রীর নেতৃত্বাধীন মন্ত্রিসভার হাতে থাকে।"},
    {"সংবিধান ও সরকার","জাতীয় সংসদ","বাংলাদেশের জাতীয় সংসদ এককক্ষবিশিষ্ট আইনসভা। সংসদ আইন প্রণয়ন, বাজেট অনুমোদন, সরকারের জবাবদিহি নিশ্চিত করা ও জনগণের প্রতিনিধিত্বের কাজ করে। সংসদ সদস্যরা সাধারণত প্রত্যক্ষ ভোটে নির্বাচিত হন, সংরক্ষিত নারী আসনের বিধানও আছে।"},
    {"গণতন্ত্র ও নির্বাচন","গণতন্ত্র","গণতন্ত্রে জনগণই ক্ষমতার উৎস এবং প্রতিনিধি নির্বাচনের মাধ্যমে শাসনে অংশ নেয়। অবাধ নির্বাচন, মতপ্রকাশের স্বাধীনতা, বিরোধী মতের প্রতি সহনশীলতা ও আইনের শাসন গণতন্ত্রের ভিত্তি। সংখ্যাগরিষ্ঠের সিদ্ধান্তের পাশাপাশি সংখ্যালঘুর অধিকার রক্ষাও জরুরি।"},
    {"গণতন্ত্র ও নির্বাচন","নির্বাচন ও ভোটাধিকার","নির্বাচন জনগণের মত প্রকাশ ও প্রতিনিধি বেছে নেওয়ার প্রধান মাধ্যম। প্রাপ্তবয়স্ক নাগরিকের ভোটাধিকার গণতন্ত্রকে সর্বজনীন করে। অবাধ, সুষ্ঠু ও নিরপেক্ষ নির্বাচনের জন্য স্বাধীন নির্বাচন কমিশন, সঠিক ভোটার তালিকা ও ভোটের গোপনীয়তা দরকার।"},
    {"গণতন্ত্র ও নির্বাচন","রাজনৈতিক দল","রাজনৈতিক দল একই রাজনৈতিক মতাদর্শের মানুষের সংগঠন, যা ক্ষমতায় গিয়ে কর্মসূচি বাস্তবায়ন করতে চায়। দল জনমত গঠন, প্রার্থী মনোনয়ন, সরকার গঠন ও বিরোধী দল হিসেবে জবাবদিহি নিশ্চিত করে। দলের ভেতরেও গণতান্ত্রিক চর্চা থাকা উচিত।"},
    {"গণতন্ত্র ও নির্বাচন","জনমত ও গণমাধ্যম","জনমত হলো কোনো বিষয়ে জনগণের সম্মিলিত মত। সংবাদপত্র, টেলিভিশন ও সামাজিক মাধ্যম জনমত গঠন ও সরকারের কাজের সমালোচনায় ভূমিকা রাখে। গণমাধ্যমের স্বাধীনতার সঙ্গে সত্যনিষ্ঠা ও দায়িত্বশীলতাও জরুরি।"},
    {"গণতন্ত্র ও নির্বাচন","সুশাসন","সুশাসন মানে স্বচ্ছ, জবাবদিহিমূলক, অংশগ্রহণমূলক ও আইনভিত্তিক শাসন। দুর্নীতি কমানো, সেবা সহজ করা, তথ্য পাওয়ার অধিকার ও নাগরিকের মতামতকে গুরুত্ব দেওয়া সুশাসনের লক্ষণ। দক্ষ প্রশাসন ও সচেতন নাগরিক দুটোই দরকার।"},
    {"স্থানীয় সরকার ও প্রশাসন","স্থানীয় সরকার","স্থানীয় সরকার স্থানীয় জনগণের নির্বাচিত প্রতিনিধিদের মাধ্যমে এলাকার সেবা ও উন্নয়ন পরিচালনা করে। ইউনিয়ন পরিষদ, উপজেলা পরিষদ, জেলা পরিষদ, পৌরসভা ও সিটি করপোরেশন এর উদাহরণ। ক্ষমতা বিকেন্দ্রীকরণে স্থানীয় সমস্যা দ্রুত সমাধান সহজ হয়।"},
    {"স্থানীয় সরকার ও প্রশাসন","ইউনিয়ন পরিষদ","ইউনিয়ন পরিষদ গ্রামীণ স্থানীয় সরকারের সবচেয়ে কাছের স্তর। চেয়ারম্যান ও সদস্যরা নির্বাচিত হন। জন্ম-মৃত্যু নিবন্ধন, রাস্তা ও পানি, সামাজিক নিরাপত্তা কর্মসূচি এবং স্থানীয় বিরোধ মীমাংসায় এর ভূমিকা আছে।"},
    {"স্থানীয় সরকার ও প্রশাসন","প্রশাসন ও আমলাতন্ত্র","প্রশাসন সরকারের নীতি বাস্তবায়ন করে; সরকারি কর্মকর্তা-কর্মচারীরা এই কাজ করেন। আমলাতন্ত্রে নিয়ম, ধাপ ও বিশেষজ্ঞতার গুরুত্ব বেশি। দক্ষতা বাড়লেও লালফিতার দৌরাত্ম্য ও জবাবদিহির অভাব সমস্যা তৈরি করতে পারে।"},
    {"স্থানীয় সরকার ও প্রশাসন","ই-গভর্ন্যান্স","তথ্যপ্রযুক্তি ব্যবহার করে সরকারি সেবা দেওয়াই ই-গভর্ন্যান্স। অনলাইনে আবেদন, তথ্য ও সেবা পেলে সময়, খরচ ও হয়রানি কমে এবং স্বচ্ছতা বাড়ে। তবে ডিজিটাল বিভাজন দূর করা ও তথ্যের নিরাপত্তা নিশ্চিত করা জরুরি।"},
    {"অধিকার ও সুশাসন","মৌলিক অধিকার","জীবন ও ব্যক্তিস্বাধীনতা, আইনের আশ্রয়, চলাফেরা, সমাবেশ, সংগঠন, মতপ্রকাশ, পেশা ও ধর্ম পালনের স্বাধীনতা মৌলিক অধিকারের অন্তর্ভুক্ত। এসব অধিকার সংবিধান দ্বারা সুরক্ষিত। জনশৃঙ্খলা ও অন্যের অধিকারের স্বার্থে আইন দ্বারা যুক্তিসংগত সীমা থাকতে পারে।"},
    {"অধিকার ও সুশাসন","মানবাধিকার","মানবাধিকার মানুষ হিসেবে জন্মগত মর্যাদা ও অধিকার—জীবন, স্বাধীনতা, শিক্ষা, স্বাস্থ্য, মতপ্রকাশ ও বৈষম্যহীনতা এর অংশ। জাতিসংঘের মানবাধিকারের সার্বজনীন ঘোষণা ১৯৪৮ সালে গৃহীত হয়। রাষ্ট্র ও সমাজ উভয়ের দায়িত্ব মানবাধিকার রক্ষা করা।"},
    {"অধিকার ও সুশাসন","আইনের শাসন","আইনের শাসন মানে সবাই আইনের অধীন এবং আইনের চোখে সমান। ক্ষমতাবান ব্যক্তিও আইনের ঊর্ধ্বে নয়। স্বাধীন বিচার বিভাগ, ন্যায্য বিচার ও আইন প্রয়োগে বৈষম্যহীনতা আইনের শাসনের শর্ত।"},
    {"অধিকার ও সুশাসন","দুর্নীতি ও প্রতিরোধ","ব্যক্তিগত লাভের জন্য ক্ষমতার অপব্যবহারই দুর্নীতি। এটি সেবা, ন্যায়বিচার ও উন্নয়নকে ক্ষতিগ্রস্ত করে। স্বচ্ছতা, জবাবদিহি, তথ্য অধিকার, কার্যকর আইন প্রয়োগ ও নাগরিক সচেতনতা দুর্নীতি কমাতে সাহায্য করে।"},
    {"অধিকার ও সুশাসন","তথ্য অধিকার ও জবাবদিহি","নাগরিকের সরকারি তথ্য জানার অধিকার প্রশাসনকে স্বচ্ছ ও জবাবদিহিমূলক করে। তথ্য পেলে সিদ্ধান্ত ও ব্যয় যাচাই করা যায়। তবে জাতীয় নিরাপত্তা ও ব্যক্তিগত গোপনীয়তার মতো ক্ষেত্রে আইনি সীমা থাকতে পারে।"}
  };
  String civCat="সব", civQuery=""; boolean civAnswer=false; int civQuiz=-1;
  void showCivics(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🏛️ পৌরনীতি ও সুশাসন",22,NAVY,true));
    root.addView(tv("রাষ্ট্র, সংবিধান, গণতন্ত্র, স্থানীয় সরকার ও অধিকারের মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 সংবিধান, গণতন্ত্র, ভোট, অধিকার, সুশাসন… খুঁজুন");
    search.setText(civQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){civQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showCivics());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:CIVICS)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(civCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(civCat)?grad(0xFF7C2D12,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{civCat=c;showCivics();});}
    LinearLayout q=col();q.setBackground(grad(0xFF7C2D12,0xFF431407,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(civQuiz>=0){String[] g=CIVICS[civQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(civAnswer)q.addView(tv(g[2],14,0xFFFFEDD5,false),lp(-1,-2,8));
      Button ans=btn(civAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF7C2D12);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{civAnswer=!civAnswer;showCivics();});}
    Button rnd=btn(civQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF7C2D12);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{civQuiz=new Random().nextInt(CIVICS.length);civAnswer=false;showCivics();});
    int shown=0;
    for(String[] g:CIVICS){
      if(!civCat.equals("সব")&&!g[0].equals(civCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:civQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF7C2D12,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","পৌরনীতি ও সুশাসন");
        n.put("subject","পৌরনীতি ও সুশাসন");n.put("topic",g[0]);n.put("title","🏛️ "+g[1]);
        n.put("body",g[2]);n.put("tags","পৌরনীতি ও সুশাসন,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF7C2D12);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("economics",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("economics",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — সংবিধানের হালনাগাদ বিধান ও বিস্তারিতের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }




  // ---------- v5.2.0: ইতিহাস quick revision ----------
  static final String[][] HISTORY={
    {"প্রাচীন ও মধ্যযুগের বাংলা","বাংলার প্রাচীন জনপদ","প্রাচীন বাংলায় বঙ্গ, গৌড়, পুণ্ড্র, রাঢ়, সমতট ও হরিকেলের মতো জনপদ ছিল। নদী, উর্বর জমি ও বাণিজ্যপথের কারণে এসব অঞ্চলে কৃষি ও নগর গড়ে ওঠে। পরবর্তীকালে বিভিন্ন রাজবংশ এসব জনপদকে এক রাজনৈতিক কাঠামোয় আনার চেষ্টা করে।"},
    {"প্রাচীন ও মধ্যযুগের বাংলা","পাল ও সেন যুগ","পাল রাজারা বৌদ্ধ ধর্মের পৃষ্ঠপোষকতা করেন এবং শিক্ষা ও শিল্পের বিকাশ ঘটান; ধর্মপাল বিক্রমশীলা মহাবিহার প্রতিষ্ঠা করেন। সেন যুগে হিন্দু ধর্ম ও সংস্কৃত সাহিত্যের প্রসার ঘটে, লক্ষ্মণ সেনের দরবারে জয়দেব ছিলেন। দুই যুগেই বাংলা ধীরে ধীরে একটি সাংস্কৃতিক অঞ্চল হিসেবে পরিচিত হয়।"},
    {"প্রাচীন ও মধ্যযুগের বাংলা","মুসলিম শাসনের সূচনা","১২০৪ সালে বখতিয়ার খলজি বাংলায় মুসলিম শাসনের সূচনা করেন। পরে সুলতানি আমলে বাংলা স্বাধীন সুলতানদের অধীনে ছিল; হুসেন শাহের আমলে সাহিত্য, স্থাপত্য ও বাণিজ্যের বিকাশ ঘটে। এই সময়ে বাংলা ভাষা ও স্থানীয় সংস্কৃতির সঙ্গে ইসলামি সংস্কৃতির মিশ্রণ ঘটে।"},
    {"প্রাচীন ও মধ্যযুগের বাংলা","মুঘল আমল ও বাংলার সম্পদ","মুঘল আমলে বাংলা ছিল সাম্রাজ্যের অন্যতম ধনী প্রদেশ — মসলিন, রেশম, চিনি ও কৃষিপণ্যের জন্য বিখ্যাত। ঢাকা বাণিজ্য ও প্রশাসনের গুরুত্বপূর্ণ কেন্দ্র হয়ে ওঠে। ইউরোপীয় বণিকরা বাংলার সম্পদের টানে এখানে বাণিজ্যকুঠি স্থাপন করে।"},
    {"প্রাচীন ও মধ্যযুগের বাংলা","নবাবি আমল ও পলাশীর যুদ্ধ","মুর্শিদকুলি খানের পর বাংলা কার্যত স্বাধীন নবাবদের অধীনে চলে যায়। ১৭৫৭ সালের ২৩ জুন পলাশীর যুদ্ধে মীর জাফরের বিশ্বাসঘাতকতায় নবাব সিরাজউদ্দৌলা ইংরেজদের কাছে পরাজিত হন। এই যুদ্ধ বাংলায় ব্রিটিশ আধিপত্যের পথ খুলে দেয়।"},
    {"ব্রিটিশ শাসন ও আন্দোলন","কোম্পানি শাসন ও চিরস্থায়ী বন্দোবস্ত","১৭৬৫ সালে ইস্ট ইন্ডিয়া কোম্পানি বাংলার দেওয়ানি লাভ করে রাজস্ব আদায়ের ক্ষমতা পায়। ১৭৯৩ সালে লর্ড কর্নওয়ালিস চিরস্থায়ী বন্দোবস্ত চালু করেন — জমিদাররা নির্দিষ্ট খাজনার বিনিময়ে জমির মালিক হন, কিন্তু কৃষকদের ওপর চাপ বাড়ে। কোম্পানির শোষণে বাংলার অর্থনীতি দুর্বল হয়ে পড়ে।"},
    {"ব্রিটিশ শাসন ও আন্দোলন","সিপাহি বিদ্রোহ ১৮৫৭","১৮৫৭ সালের সিপাহি বিদ্রোহ ছিল ব্রিটিশ শাসনের বিরুদ্ধে প্রথম বড় সশস্ত্র প্রতিরোধ। বিদ্রোহ দমনের পর কোম্পানি শাসন শেষ হয়ে ভারত সরাসরি ব্রিটিশ রানির অধীনে যায়। বাংলায় এই বিদ্রোহের প্রভাব সীমিত হলেও স্বাধীনতার চেতনা ছড়িয়ে পড়ে।"},
    {"ব্রিটিশ শাসন ও আন্দোলন","বঙ্গভঙ্গ ও স্বদেশি আন্দোলন","১৯০৫ সালে লর্ড কার্জন প্রশাসনিক সুবিধার অজুহাতে বাংলা ভাগ করেন; প্রকৃত উদ্দেশ্য ছিল জাতীয়তাবাদী আন্দোলন দুর্বল করা। এর প্রতিবাদে স্বদেশি আন্দোলন শুরু হয় — বিদেশি পণ্য বর্জন ও দেশি পণ্য ব্যবহারের ডাক দেওয়া হয়। আন্দোলনের চাপে ১৯১১ সালে বঙ্গভঙ্গ রদ হয়।"},
    {"ব্রিটিশ শাসন ও আন্দোলন","অসহযোগ ও খিলাফত আন্দোলন","১৯২০-এর দশকে গান্ধীজির অসহযোগ আন্দোলন ও মুসলমানদের খিলাফত আন্দোলন একসঙ্গে ব্রিটিশ শাসনের বিরুদ্ধে গণআন্দোলন গড়ে তোলে। বাংলায় চিত্তরঞ্জন দাশ ও সুভাষচন্দ্র বসুর মতো নেতারা গুরুত্বপূর্ণ ভূমিকা রাখেন। আন্দোলন থামলেও রাজনৈতিক সচেতনতা অনেক বেড়ে যায়।"},
    {"ব্রিটিশ শাসন ও আন্দোলন","ভারত ছাড়ো ও দেশভাগ ১৯৪৭","১৯৪২ সালের ভারত ছাড়ো আন্দোলনে ব্রিটিশদের ভারত ত্যাগের দাবি জোরালো হয়। দ্বিতীয় বিশ্বযুদ্ধের পর ব্রিটিশরা ভারত ছাড়তে বাধ্য হয়। ১৯৪৭ সালে ধর্মের ভিত্তিতে ভারত ও পাকিস্তান নামে দুটি রাষ্ট্র হয়; বাংলা ভাগ হয়ে পূর্ব বাংলা পাকিস্তানের অংশ হয়।"},
    {"পাকিস্তান আমল ও ভাষা আন্দোলন","পাকিস্তান আমলে বৈষম্য","পাকিস্তানের সংখ্যাগরিষ্ঠ জনগণ পূর্ব বাংলায় থাকলেও রাজনৈতিক ও অর্থনৈতিক ক্ষমতা ছিল পশ্চিম পাকিস্তানের হাতে। রাজস্ব, চাকরি, উন্নয়ন ও সেনাবাহিনীতে পূর্ব বাংলা বৈষম্যের শিকার হয়। এই বৈষম্যই বাঙালির স্বাধিকার আন্দোলনের মূল কারণ হয়ে ওঠে।"},
    {"পাকিস্তান আমল ও ভাষা আন্দোলন","ভাষা আন্দোলনের সূচনা","১৯৪৮ সালে পাকিস্তানের গভর্নর জেনারেল মোহাম্মদ আলী জিন্নাহ ঘোষণা করেন উর্দুই হবে একমাত্র রাষ্ট্রভাষা। বাঙালি ছাত্র-জনতা এর প্রতিবাদ করে বাংলাকে রাষ্ট্রভাষা করার দাবি তোলে। রাষ্ট্রভাষা সংগ্রাম পরিষদ গঠিত হয় এবং আন্দোলন ছড়িয়ে পড়ে।"},
    {"পাকিস্তান আমল ও ভাষা আন্দোলন","একুশে ফেব্রুয়ারি ১৯৫২","১৯৫২ সালের ২১ ফেব্রুয়ারি ঢাকায় ছাত্ররা ১৪৪ ধারা ভেঙে মিছিল বের করলে পুলিশ গুলি চালায়। সালাম, বরকত, রফিক, জব্বারসহ অনেকে শহীদ হন। এই আত্মত্যাগের ফলে ১৯৫৬ সালের সংবিধানে বাংলা রাষ্ট্রভাষার মর্যাদা পায়; ২১ ফেব্রুয়ারি এখন আন্তর্জাতিক মাতৃভাষা দিবস।"},
    {"পাকিস্তান আমল ও ভাষা আন্দোলন","যুক্তফ্রন্ট ও ছয় দফা","১৯৫৪ সালের নির্বাচনে যুক্তফ্রন্ট পূর্ব বাংলায় বিপুল জয় পায়, যা বাঙালির রাজনৈতিক শক্তি প্রমাণ করে। ১৯৬৬ সালে বঙ্গবন্ধু শেখ মুজিবুর রহমান ছয় দফা দাবি পেশ করেন — পূর্ব বাংলার স্বায়ত্তশাসনের কর্মসূচি। ছয় দফাকে বাঙালির মুক্তির সনদ বলা হয়।"},
    {"পাকিস্তান আমল ও ভাষা আন্দোলন","ঊনসত্তরের গণঅভ্যুত্থান","১৯৬৯ সালে ছাত্র-জনতার গণঅভ্যুত্থানে স্বৈরশাসক আইয়ুব খান ক্ষমতা ছাড়তে বাধ্য হন। আগরতলা ষড়যন্ত্র মামলা প্রত্যাহার হয় এবং শেখ মুজিবুর রহমান মুক্তি পেয়ে বঙ্গবন্ধু উপাধি পান। এই অভ্যুত্থান স্বাধীনতা আন্দোলনকে আরও এগিয়ে নেয়।"},
    {"মুক্তিযুদ্ধ","সত্তরের নির্বাচন ও অসহযোগ","১৯৭০ সালের সাধারণ নির্বাচনে আওয়ামী লীগ বিপুল সংখ্যাগরিষ্ঠতা পায়, কিন্তু পাকিস্তানি শাসকরা ক্ষমতা হস্তান্তর করতে অস্বীকার করে। ১৯৭১ সালের ৭ মার্চ বঙ্গবন্ধু ঐতিহাসিক ভাষণে স্বাধীনতার প্রস্তুতির ডাক দেন। মার্চজুড়ে পূর্ব বাংলায় অসহযোগ আন্দোলন চলে।"},
    {"মুক্তিযুদ্ধ","২৫ মার্চ ও স্বাধীনতার ঘোষণা","১৯৭১ সালের ২৫ মার্চ রাতে পাকিস্তানি সেনাবাহিনী অপারেশন সার্চলাইট চালিয়ে নিরস্ত্র বাঙালির ওপর গণহত্যা শুরু করে। ২৬ মার্চ বাংলাদেশের স্বাধীনতা ঘোষণা করা হয়। বঙ্গবন্ধুকে গ্রেপ্তার করে পশ্চিম পাকিস্তানে নিয়ে যাওয়া হয়, কিন্তু মুক্তিযুদ্ধ শুরু হয়ে যায়।"},
    {"মুক্তিযুদ্ধ","মুজিবনগর সরকার ও মুক্তিবাহিনী","১৯৭১ সালের ১০ এপ্রিল মুজিবনগরে অস্থায়ী সরকার গঠিত হয়; শেখ মুজিবুর রহমান রাষ্ট্রপতি ও তাজউদ্দীন আহমদ প্রধানমন্ত্রী হন। মুক্তিবাহিনী সারা দেশে গেরিলা যুদ্ধ চালায় এবং সাধারণ মানুষ তাদের আশ্রয় ও সাহায্য দেয়। প্রায় এক কোটি শরণার্থী ভারতে আশ্রয় নেয়।"},
    {"মুক্তিযুদ্ধ","মুক্তিযুদ্ধে বিশ্ব জনমত","মুক্তিযুদ্ধের সময় ভারত শরণার্থীদের আশ্রয় ও মুক্তিবাহিনীকে প্রশিক্ষণ ও অস্ত্র দিয়ে সাহায্য করে। বিশ্বের বিভিন্ন দেশের জনগণ ও গণমাধ্যম বাঙালির পক্ষে জনমত গড়ে তোলে। ডিসেম্বরে ভারত সরাসরি যুদ্ধে যোগ দিলে পাকিস্তানি বাহিনীর পরাজয় ত্বরান্বিত হয়।"},
    {"মুক্তিযুদ্ধ","বিজয় ১৬ ডিসেম্বর","১৯৭১ সালের ১৬ ডিসেম্বর ঢাকার রেসকোর্স ময়দানে পাকিস্তানি বাহিনী যৌথ বাহিনীর কাছে আত্মসমর্পণ করে। নয় মাসের যুদ্ধে প্রায় ত্রিশ লাখ মানুষ শহীদ হন। এই দিনটি বিজয় দিবস হিসেবে পালিত হয় এবং স্বাধীন সার্বভৌম বাংলাদেশের জন্ম হয়।"},
    {"স্বাধীন বাংলাদেশ ও বিশ্ব","স্বাধীন বাংলাদেশের সূচনা","১৯৭২ সালে বঙ্গবন্ধু দেশে ফিরে সরকার গঠন করেন এবং একই বছর বাংলাদেশের সংবিধান প্রণীত হয়। যুদ্ধবিধ্বস্ত দেশ পুনর্গঠন, শরণার্থীদের পুনর্বাসন ও প্রশাসন গড়ে তোলা ছিল বড় চ্যালেঞ্জ। ১৯৭৫ সালের ১৫ আগস্ট বঙ্গবন্ধু সপরিবারে নিহত হন।"},
    {"স্বাধীন বাংলাদেশ ও বিশ্ব","গণতন্ত্রের পথে বাংলাদেশ","স্বাধীনতার পর বাংলাদেশ নানা রাজনৈতিক উত্থান-পতনের মধ্য দিয়ে গেছে। ১৯৯০ সালের গণঅভ্যুত্থানে স্বৈরশাসনের অবসান ঘটে এবং সংসদীয় গণতন্ত্র ফিরে আসে। অর্থনীতি, শিক্ষা, নারীর ক্ষমতায়ন ও তথ্যপ্রযুক্তিতে দেশ উল্লেখযোগ্য অগ্রগতি করেছে।"},
    {"স্বাধীন বাংলাদেশ ও বিশ্ব","বিশ্বযুদ্ধ দুটি","প্রথম বিশ্বযুদ্ধ (১৯১৪–১৯১৮) ও দ্বিতীয় বিশ্বযুদ্ধ (১৯৩৯–১৯৪৫) বিশ্ব রাজনীতি বদলে দেয়। দ্বিতীয় বিশ্বযুদ্ধের পর জাতিসংঘ প্রতিষ্ঠিত হয় এবং অনেক উপনিবেশ স্বাধীনতা পায়। যুদ্ধের ভয়াবহতা থেকে শান্তি ও মানবাধিকারের গুরুত্ব বিশ্বজুড়ে স্বীকৃতি পায়।"},
    {"স্বাধীন বাংলাদেশ ও বিশ্ব","জাতিসংঘ ও বিশ্ব শান্তি","১৯৪৫ সালে প্রতিষ্ঠিত জাতিসংঘের উদ্দেশ্য বিশ্ব শান্তি, নিরাপত্তা ও মানবাধিকার রক্ষা। নিরাপত্তা পরিষদ, সাধারণ পরিষদ ও বিভিন্ন বিশেষায়িত সংস্থা এর মাধ্যমে কাজ করে। বাংলাদেশ জাতিসংঘ শান্তিরক্ষা মিশনে বড় অবদান রাখে।"}
  };
  String histCat="সব", histQuery=""; boolean histAnswer=false; int histQuiz=-1;
  void showHistory(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🏺 ইতিহাস",22,NAVY,true));
    root.addView(tv("প্রাচীন বাংলা থেকে মুক্তিযুদ্ধ ও স্বাধীন বাংলাদেশের মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 পলাশী, ভাষা আন্দোলন, ছয় দফা, মুক্তিযুদ্ধ… খুঁজুন");
    search.setText(histQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){histQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showHistory());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:HISTORY)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(histCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(histCat)?grad(0xFF92400E,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{histCat=c;showHistory();});}
    LinearLayout q=col();q.setBackground(grad(0xFF92400E,0xFF451A03,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(histQuiz>=0){String[] g=HISTORY[histQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(histAnswer)q.addView(tv(g[2],14,0xFFFEF3C7,false),lp(-1,-2,8));
      Button ans=btn(histAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF92400E);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{histAnswer=!histAnswer;showHistory();});}
    Button rnd=btn(histQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF92400E);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{histQuiz=new Random().nextInt(HISTORY.length);histAnswer=false;showHistory();});
    int shown=0;
    for(String[] g:HISTORY){
      if(!histCat.equals("সব")&&!g[0].equals(histCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:histQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF92400E,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","ইতিহাস");
        n.put("subject","ইতিহাস");n.put("topic",g[0]);n.put("title","🏺 "+g[1]);
        n.put("body",g[2]);n.put("tags","ইতিহাস,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF92400E);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("history",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("history",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — তারিখ ও বিস্তারিতের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }


  // ---------- v5.3.0: যুক্তিবিদ্যা quick revision ----------
  static final String[][] LOGIC={
    {"পরিচিতি ও যুক্তি","যুক্তিবিদ্যা কাকে বলে","যুক্তিবিদ্যা হলো সঠিক চিন্তা ও যুক্তির নিয়ম নিয়ে আলোচনা করা শাস্ত্র। এর জনক অ্যারিস্টটল। যুক্তিবিদ্যা আমাদের শেখায় কীভাবে সিদ্ধান্তে পৌঁছাতে হয়, কোন যুক্তি বৈধ আর কোনটি অবৈধ। এটি বিজ্ঞান ও কলা দুটোই — নিয়মের দিক থেকে বিজ্ঞান, প্রয়োগের দিক থেকে কলা।"},
    {"পরিচিতি ও যুক্তি","যুক্তি কাকে বলে","এক বা একাধিক বাক্য (আশ্রয়বাক্য) থেকে আরেকটি বাক্য (সিদ্ধান্ত) অনুমান করার মানসিক প্রক্রিয়াই যুক্তি। আশ্রয়বাক্য সিদ্ধান্তের ভিত্তি বা প্রমাণ হিসেবে কাজ করে। যুক্তির মূল্যায়ন হয় বৈধতা দিয়ে, সত্যতা দিয়ে নয় — বৈধ যুক্তির আশ্রয়বাক্য সত্য হলে সিদ্ধান্ত মিথ্যা হতে পারে না।"},
    {"পরিচিতি ও যুক্তি","অবরোহ ও আরোহ যুক্তি","অবরোহ যুক্তিতে সিদ্ধান্ত আশ্রয়বাক্য থেকে অনিবার্যভাবে আসে — সিদ্ধান্ত আশ্রয়বাক্যের চেয়ে বেশি কিছু বলে না, যেমন সকল মানুষ মরণশীল, রহিম মানুষ, অতএব রহিম মরণশীল। আরোহ যুক্তিতে বিশেষ ঘটনা থেকে সাধারণ সিদ্ধান্তে যাওয়া হয় — সিদ্ধান্ত সম্ভাব্য হয়, নিশ্চিত নয়।"},
    {"পরিচিতি ও যুক্তি","বৈধতা ও সত্যতা","বৈধতা যুক্তির আকারের ধর্ম, সত্যতা বাক্যের ধর্ম। আশ্রয়বাক্য মিথ্যা হলেও যুক্তি বৈধ হতে পারে, আবার সব বাক্য সত্য হলেও যুক্তি অবৈধ হতে পারে। অবরোহ যুক্তির ক্ষেত্রে বৈধ/অবৈধ, আরোহ যুক্তির ক্ষেত্রে শক্তিশালী/দুর্বল বলা হয়।"},
    {"পরিচিতি ও যুক্তি","আকারগত ও বস্তুগত সত্যতা","যুক্তির আকার বা গঠন ঠিক থাকলে আকারগত সত্যতা থাকে; বাস্তব ঘটনার সঙ্গে মিল থাকলে বস্তুগত সত্যতা থাকে। যুক্তিবিদ্যার প্রধান আলোচ্য আকারগত সত্যতা — কারণ একই আকারের যুক্তি বিষয় বদলালেও বৈধ থাকে।"},
    {"পদ ও যুক্তিবাক্য","পদ কাকে বলে","যুক্তিবাক্যের উদ্দেশ্য বা বিধেয় হিসেবে ব্যবহৃত শব্দ বা শব্দসমষ্টিকে পদ বলে। প্রতিটি যুক্তিবাক্যে দুটি পদ থাকে — উদ্দেশ্য পদ ও বিধেয় পদ। পদ হতে হলে শব্দকে যুক্তিবাক্যের অংশ হতে হবে; একা শব্দ পদ নয়।"},
    {"পদ ও যুক্তিবাক্য","পদের ব্যাপ্যতা ও অব্যাপ্যতা","কোনো পদ তার নির্দেশিত সব বস্তুকে বোঝালে ব্যাপ্য, আংশিক বোঝালে অব্যাপ্য। A বাক্যে উদ্দেশ্য ব্যাপ্য, বিধেয় অব্যাপ্য; E বাক্যে দুটোই ব্যাপ্য; I বাক্যে দুটোই অব্যাপ্য; O বাক্যে বিধেয় ব্যাপ্য, উদ্দেশ্য অব্যাপ্য। এই নিয়ম অনুমানের বৈধতা যাচাইয়ে কাজে লাগে।"},
    {"পদ ও যুক্তিবাক্য","যুক্তিবাক্যের শ্রেণিবিভাগ","পরিমাণ অনুযায়ী যুক্তিবাক্য সার্বিক ও বিশেষ; গুণ অনুযায়ী সদর্থক ও নঞর্থক। মিলিয়ে চার প্রকার: A (সার্বিক সদর্থক), E (সার্বিক নঞর্থক), I (বিশেষ সদর্থক), O (বিশেষ নঞর্থক)। যেমন ‘সকল ছাত্র মেধাবী’ A বাক্য, ‘কোনো ছাত্র অলস নয়’ E বাক্য।"},
    {"পদ ও যুক্তিবাক্য","বাক্যকে যুক্তিবাক্যে রূপান্তর","সাধারণ বাক্যকে A/E/I/O আকারে আনতে হয় — পরিমাণ ও গুণ স্পষ্ট করে, উদ্দেশ্য-বিধেয় ঠিক করে। যেমন ‘কেবল মেধাবীরাই সফল হয়’ মানে ‘সকল সফল ব্যক্তি মেধাবী’ (A)। ‘অধিকাংশ’ থাকলে বিশেষ বাক্য হয়।"},
    {"পদ ও যুক্তিবাক্য","বিরোধিতা: চতুষ্কোণ","একই উদ্দেশ্য-বিধেয়ের A, E, I, O বাক্যের পারস্পরিক সম্পর্ককে বাক্যের বিরোধিতা বলে। A ও O, E ও I পরস্পর বিরুদ্ধ — একটি সত্য হলে অন্যটি মিথ্যা। A ও E বিপরীত, I ও O অধীন-বিপরীত, A থেকে I ও E থেকে O অধীনতা সম্পর্কে আসে।"},
    {"অনুমান","অমাধ্যম অনুমান","একটি মাত্র আশ্রয়বাক্য থেকে সরাসরি সিদ্ধান্ত টানাকে অমাধ্যম অনুমান বলে। এর প্রকার: আবর্তন, প্রতিবর্তন, বিরোধানুমান ইত্যাদি। যেমন E বাক্যের আবর্তন E-ই হয়: ‘কোনো মানুষ অমর নয়’ → ‘কোনো অমর মানুষ নয়’।"},
    {"অনুমান","আবর্তন ও প্রতিবর্তন","আবর্তনে উদ্দেশ্য-বিধেয় জায়গা বদলায়, গুণ একই থাকে; A বাক্যের আবর্তন I হয়, O বাক্যের আবর্তন হয় না। প্রতিবর্তনে গুণ বদলায় ও বিধেয়ের বিরুদ্ধ পদ আসে, পরিমাণ একই থাকে — যেমন ‘সকল মানুষ মরণশীল’ → ‘কোনো মানুষ অমরণশীল নয়’।"},
    {"অনুমান","মাধ্যম অনুমান ও ন্যায়","দুটি আশ্রয়বাক্য থেকে মধ্যম পদের সাহায্যে সিদ্ধান্ত টানাকে মাধ্যম অনুমান বলে; এর প্রধান রূপ ন্যায় বা সহানুমান। ন্যায়ে তিনটি বাক্য ও তিনটি পদ থাকে — প্রধান, অপ্রধান ও মধ্যম পদ। মধ্যম পদ দুটি আশ্রয়বাক্যেই থাকে, সিদ্ধান্তে থাকে না।"},
    {"অনুমান","ন্যায়ের নিয়ম","ন্যায় বৈধ হতে হলে: তিনটি পদই থাকতে হবে, মধ্যম পদ অন্তত একবার ব্যাপ্য হতে হবে, আশ্রয়বাক্যে অব্যাপ্য পদ সিদ্ধান্তে ব্যাপ্য হতে পারবে না, দুটি নঞর্থক আশ্রয়বাক্য থেকে সিদ্ধান্ত আসবে না, একটি নঞর্থক হলে সিদ্ধান্ত নঞর্থক হবে। নিয়ম ভাঙলেই নির্দিষ্ট অনুপপত্তি ঘটে।"},
    {"অনুমান","অনুপপত্তি বা হেত্বাভাস","যুক্তির ত্রুটিকে অনুপপত্তি বলে। যেমন অব্যাপ্য মধ্যম অনুপপত্তি (মধ্যম পদ একবারও ব্যাপ্য না হলে), চার পদ অনুপপত্তি (একই শব্দ দুই অর্থে ব্যবহৃত হলে), অবৈধ প্রধান/অপ্রধান অনুপপত্তি। পরীক্ষায় যুক্তি দিয়ে অনুপপত্তির নাম শনাক্ত করতে হয়।"},
    {"আরোহ ও বৈজ্ঞানিক পদ্ধতি","আরোহ অনুমানের ভিত্তি","আরোহ যুক্তি দুটি ভিত্তির ওপর দাঁড়ায়: প্রকৃতির একরূপতা নীতি (প্রকৃতি একই অবস্থায় একই আচরণ করে) ও কার্যকারণ নীতি (প্রতিটি ঘটনার কারণ আছে)। এই দুই নীতি ছাড়া বিশেষ থেকে সাধারণে যাওয়া যেত না।"},
    {"আরোহ ও বৈজ্ঞানিক পদ্ধতি","মিলের পদ্ধতিসমূহ","জন স্টুয়ার্ট মিল কারণ আবিষ্কারের পাঁচটি পদ্ধতি দেন: অন্বয়ী, ব্যতিরেকী, অন্বয়ী-ব্যতিরেকী, সহপরিবর্তন ও পরিশেষ পদ্ধতি। ব্যতিরেকী পদ্ধতি সবচেয়ে নির্ভরযোগ্য বলে ধরা হয়, কারণ এতে একটিমাত্র পার্থক্য রেখে পরীক্ষা করা হয়।"},
    {"আরোহ ও বৈজ্ঞানিক পদ্ধতি","প্রকল্প","কোনো ঘটনার সম্ভাব্য ব্যাখ্যা হিসেবে সাময়িকভাবে ধরে নেওয়া ধারণাই প্রকল্প। ভালো প্রকল্প হতে হবে প্রাসঙ্গিক, পরীক্ষণযোগ্য, সরল এবং প্রতিষ্ঠিত সত্যের সঙ্গে সামঞ্জস্যপূর্ণ। প্রকল্প যাচাইয়ে মিললে তা তত্ত্ব বা সূত্রের মর্যাদা পায়।"},
    {"আরোহ ও বৈজ্ঞানিক পদ্ধতি","ব্যাখ্যা ও শ্রেণিকরণ","ব্যাখ্যা হলো কোনো ঘটনাকে সাধারণ সূত্রের অধীনে এনে বোধগম্য করা। শ্রেণিকরণ হলো সাদৃশ্য অনুযায়ী বস্তুকে দলে সাজানো — ভালো শ্রেণিকরণে একটি মাত্র ভিত্তি থাকবে, দলগুলো পরস্পর বিচ্ছিন্ন হবে এবং সব বস্তু কোনো না কোনো দলে পড়বে।"},
    {"প্রতীকী যুক্তি","প্রতীকী যুক্তি ও বচন","প্রতীকী যুক্তিতে বাক্যকে p, q, r প্রতীক দিয়ে প্রকাশ করা হয়। সরল বচনকে যোজক দিয়ে জুড়ে যৌগিক বচন হয়: নিষেধ (~p), সংযোজন (p·q), বিকল্প (p∨q), প্রাকল্পিক (p⊃q) ও দ্বিপ্রাকল্পিক (p≡q)।"},
    {"প্রতীকী যুক্তি","সত্য সারণি","সত্য সারণিতে p, q-এর সব সম্ভাব্য সত্য-মিথ্যা মান বসিয়ে যৌগিক বচনের মান বের করা হয়। সব সারিতে সত্য হলে স্বতঃসত্য (tautology), সব মিথ্যা হলে স্ববিরোধী, মিশ্র হলে আপতিক বচন। যুক্তির বৈধতাও সত্য সারণি দিয়ে যাচাই করা যায়।"},
    {"প্রতীকী যুক্তি","প্রাকল্পিক বচন","‘যদি p তবে q’ (p⊃q) শুধু তখনই মিথ্যা হয় যখন p সত্য কিন্তু q মিথ্যা; বাকি সব ক্ষেত্রে সত্য। p-কে পূর্বগ, q-কে অনুগ বলে। পূর্বগ সত্য ও প্রাকল্পিক সত্য হলে অনুগ সত্য হবেই — এটাই modus ponens।"},
    {"প্রতীকী যুক্তি","বৈধ যুক্তির আকার","পরিচিত বৈধ আকার: modus ponens (p⊃q, p ∴ q), modus tollens (p⊃q, ~q ∴ ~p), hypothetical syllogism (p⊃q, q⊃r ∴ p⊃r), disjunctive syllogism (p∨q, ~p ∴ q)। এগুলো চিনলে প্রতীকী যুক্তির প্রশ্ন দ্রুত মেলে।"},
    {"প্রতীকী যুক্তি","পরিমাণক: সকল ও কোনো কোনো","‘সকল’ বোঝাতে সার্বিক পরিমাণক (∀x) আর ‘কোনো কোনো/অন্তত একজন’ বোঝাতে অস্তিত্বমূলক পরিমাণক (∃x) ব্যবহৃত হয়। যেমন ‘সকল মানুষ মরণশীল’ = ∀x(Hx⊃Mx); ‘কোনো কোনো ছাত্র মেধাবী’ = ∃x(Sx·Mx)।"}
  };
  String logicCat="সব", logicQuery=""; boolean logicAnswer=false; int logicQuiz=-1;
  void showLogic(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🧠 যুক্তিবিদ্যা",22,NAVY,true));
    root.addView(tv("যুক্তি, পদ, অনুমান, আরোহ ও প্রতীকী যুক্তির মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 বৈধতা, আবর্তন, ন্যায়, সত্য সারণি… খুঁজুন");
    search.setText(logicQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){logicQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showLogic());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:LOGIC)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(logicCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(logicCat)?grad(0xFF155E75,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{logicCat=c;showLogic();});}
    LinearLayout q=col();q.setBackground(grad(0xFF155E75,0xFF082F49,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(logicQuiz>=0){String[] g=LOGIC[logicQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(logicAnswer)q.addView(tv(g[2],14,0xFFFEF3C7,false),lp(-1,-2,8));
      Button ans=btn(logicAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF155E75);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{logicAnswer=!logicAnswer;showLogic();});}
    Button rnd=btn(logicQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF155E75);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{logicQuiz=new Random().nextInt(LOGIC.length);logicAnswer=false;showLogic();});
    int shown=0;
    for(String[] g:LOGIC){
      if(!logicCat.equals("সব")&&!g[0].equals(logicCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:logicQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF155E75,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","যুক্তিবিদ্যা");
        n.put("subject","যুক্তিবিদ্যা");n.put("topic",g[0]);n.put("title","🧠 "+g[1]);
        n.put("body",g[2]);n.put("tags","যুক্তিবিদ্যা,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF155E75);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("logic",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("logic",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — নিয়মের ব্যতিক্রম ও বিস্তারিতের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }



  // ---------- v5.4.0: হিসাববিজ্ঞান quick revision ----------
  static final String[][] ACCOUNTING={
    {"মৌলিক ধারণা","হিসাববিজ্ঞান কাকে বলে","ব্যবসায়ের আর্থিক লেনদেন চিহ্নিত, লিপিবদ্ধ, শ্রেণিবদ্ধ ও সারসংক্ষেপ করে আর্থিক বিবরণীর মাধ্যমে তথ্য ব্যবহারকারীদের কাছে পৌঁছে দেওয়ার প্রক্রিয়াই হিসাববিজ্ঞান। একে ব্যবসায়ের ভাষা বলা হয়। হিসাববিজ্ঞানের জনক লুকা প্যাসিওলি, যিনি ১৪৯৪ সালে দুই তরফা দাখিলা পদ্ধতি বর্ণনা করেন।"},
    {"মৌলিক ধারণা","হিসাব সমীকরণ","সম্পদ = দায় + মালিকানা স্বত্ব (A = L + E)। প্রতিটি লেনদেনে এই সমীকরণের দুই পাশ সমান থাকে। মালিকানা স্বত্ব = মূলধন + আয় − ব্যয় − উত্তোলন। যেমন নগদে পণ্য কিনলে এক সম্পদ (নগদ) কমে, আরেক সম্পদ (মজুদ) বাড়ে — সমীকরণ ঠিক থাকে।"},
    {"মৌলিক ধারণা","লেনদেন ও ঘটনা","অর্থের মাপকাঠিতে পরিমাপযোগ্য এবং আর্থিক অবস্থার পরিবর্তন ঘটায় এমন ঘটনাই লেনদেন। সব লেনদেনই ঘটনা, কিন্তু সব ঘটনা লেনদেন নয় — যেমন কর্মচারী নিয়োগ ঘটনা, কিন্তু বেতন দেওয়া লেনদেন। লেনদেন হতে হলে অর্থমূল্য ও দুটি পক্ষ থাকতে হয়।"},
    {"মৌলিক ধারণা","হিসাবের ধারণা ও প্রথা","চলমান প্রতিষ্ঠান ধারণা: ব্যবসা অনির্দিষ্টকাল চলবে। হিসাবকাল ধারণা: জীবনকে নির্দিষ্ট সময়ে ভাগ করা হয়। অর্থ পরিমাপ ধারণা: শুধু অর্থে মাপা যায় এমন তথ্য লেখা হয়। রক্ষণশীলতা প্রথা: সম্ভাব্য ক্ষতি আগে, লাভ নিশ্চিত হলে ধরা হয়। সামঞ্জস্যতা: একই পদ্ধতি বছর বছর ব্যবহার।"},
    {"মৌলিক ধারণা","আয়, ব্যয়, সম্পদ, দায়","আয়: পণ্য/সেবা বিক্রি থেকে অর্জিত অর্থ, মালিকানা স্বত্ব বাড়ায়। ব্যয়: আয় অর্জনে খরচ, স্বত্ব কমায়। সম্পদ: ভবিষ্যৎ সুবিধা দেবে এমন সম্পদ (নগদ, দেনাদার, যন্ত্রপাতি)। দায়: অন্যের কাছে দেনা (পাওনাদার, ঋণ)। মূলধন মালিকের দাবি, উত্তোলন তার বিপরীত।"},
    {"দুই তরফা দাখিলা","দুই তরফা দাখিলা পদ্ধতি","প্রতিটি লেনদেনের দুটি দিক থাকে — এক হিসাব ডেবিট, অন্য হিসাব ক্রেডিট, এবং দুই পাশের পরিমাণ সমান। এতে হিসাবের নির্ভুলতা যাচাই হয় রেওয়ামিল দিয়ে। এটাই আধুনিক হিসাববিজ্ঞানের ভিত্তি; এক তরফা পদ্ধতি অসম্পূর্ণ ও ত্রুটিপূর্ণ।"},
    {"দুই তরফা দাখিলা","ডেবিট-ক্রেডিটের নিয়ম","ব্যক্তিগত হিসাব: গ্রহীতা ডেবিট, দাতা ক্রেডিট। সম্পত্তি হিসাব: যা আসে ডেবিট, যা যায় ক্রেডিট। নামিক হিসাব: ব্যয় ও ক্ষতি ডেবিট, আয় ও লাভ ক্রেডিট। আধুনিক নিয়মে সম্পদ/ব্যয় বাড়লে ডেবিট, দায়/মূলধন/আয় বাড়লে ক্রেডিট।"},
    {"দুই তরফা দাখিলা","হিসাবের শ্রেণিবিভাগ","সনাতন পদ্ধতিতে হিসাব তিন প্রকার: ব্যক্তিগত (ব্যক্তি/প্রতিষ্ঠান), সম্পত্তিগত (সম্পদ) ও নামিক (আয়-ব্যয়)। আধুনিক পদ্ধতিতে পাঁচ প্রকার: সম্পদ, দায়, মালিকানা স্বত্ব, আয় ও ব্যয়। কোন হিসাব কোন শ্রেণির তা চিনলেই ডেবিট-ক্রেডিট সহজ হয়।"},
    {"দুই তরফা দাখিলা","জাবেদা ও খতিয়ান","জাবেদা হলো লেনদেনের তারিখ অনুযায়ী প্রাথমিক লিপিবদ্ধকরণ — কোন হিসাব ডেবিট, কোনটি ক্রেডিট, সংক্ষিপ্ত ব্যাখ্যাসহ। খতিয়ান হলো প্রতিটি হিসাবের আলাদা পৃষ্ঠায় সব লেনদেনের স্থায়ী হিসাব; জাবেদা থেকে খতিয়ানে স্থানান্তরকে পোস্টিং বলে। খতিয়ানকে হিসাবের রাজা বলা হয়।"},
    {"দুই তরফা দাখিলা","সহায়ক বই","একই ধরনের লেনদেন বেশি হলে আলাদা বই রাখা হয়: ক্রয় বই (বাকিতে ক্রয়), বিক্রয় বই (বাকিতে বিক্রয়), ক্রয় ফেরত ও বিক্রয় ফেরত বই, নগদান বই, প্রাপ্য বিল ও প্রদেয় বিল বই। নগদে ক্রয়-বিক্রয় ক্রয়/বিক্রয় বইতে যায় না, নগদান বইতে যায়।"},
    {"নগদান ও ব্যাংক","নগদান বই","নগদ প্রাপ্তি ও প্রদানের হিসাব নগদান বইতে থাকে — একঘরা (শুধু নগদ), দুইঘরা (নগদ+ব্যাংক) ও তিনঘরা (নগদ+ব্যাংক+বাট্টা)। নগদান বই জাবেদা ও খতিয়ান দুটোই। বিপরীত দাখিলা (contra) হয় নগদ ব্যাংকে জমা বা ব্যাংক থেকে উত্তোলনে, দুইঘরা/তিনঘরা বইতে দুই পাশেই লেখা হয়।"},
    {"নগদান ও ব্যাংক","ব্যাংক সমন্বয় বিবরণী","নগদান বইয়ের ব্যাংক জের ও ব্যাংক বিবরণীর জেরের পার্থক্যের কারণ মিলিয়ে তৈরি বিবরণী। পার্থক্যের কারণ: জমা দেওয়া চেক এখনো জমা হয়নি, ইস্যু করা চেক উপস্থাপিত হয়নি, ব্যাংক চার্জ/সুদ সরাসরি কেটেছে, গ্রাহকের সরাসরি জমা, ভুল লেখা। উদ্দেশ্য প্রকৃত ব্যাংক জের জানা ও ভুল ধরা।"},
    {"নগদান ও ব্যাংক","বাট্টা: ব্যবসায়িক ও নগদ","ব্যবসায়িক বাট্টা তালিকা মূল্য থেকে ছাড় — হিসাবে লেখা হয় না, নিট মূল্যে দাখিলা হয়। নগদ বাট্টা দ্রুত পরিশোধের জন্য ছাড় — হিসাবে লেখা হয়: প্রাপ্ত বাট্টা আয় (ক্রেডিট), প্রদত্ত বাট্টা ব্যয় (ডেবিট)। তিনঘরা নগদান বইতে বাট্টার ঘর থাকে, তার জের টানা হয় না, যোগফল খতিয়ানে যায়।"},
    {"নগদান ও ব্যাংক","ক্ষুদ্র নগদান বই","ছোটখাটো খরচের (চা, রিকশা ভাড়া, ডাক খরচ) জন্য নির্দিষ্ট পরিমাণ অগ্রিম দিয়ে ক্ষুদ্র নগদান বই রাখা হয়। নির্দিষ্ট সময় শেষে খরচের সমপরিমাণ আবার পূরণ করা হয় — একে ইমপ্রেস্ট পদ্ধতি বলে। এতে প্রধান নগদান বইতে ছোট খরচের ভিড় কমে।"},
    {"রেওয়ামিল ও ভুল","রেওয়ামিল","খতিয়ানের সব হিসাবের ডেবিট ও ক্রেডিট জেরের তালিকাই রেওয়ামিল। দুই পাশ মিললে গাণিতিক নির্ভুলতার প্রমাণ মেলে, তবে সব ভুল ধরা পড়ে না। রেওয়ামিল আর্থিক বিবরণী তৈরির ভিত্তি; এটি কোনো হিসাব নয়, একটি বিবরণী মাত্র।"},
    {"রেওয়ামিল ও ভুল","রেওয়ামিলে ধরা পড়ে না এমন ভুল","বাদ পড়া ভুল (লেনদেন একেবারে লেখা হয়নি), নীতিগত ভুল (মূলধন ব্যয়কে মুনাফা ব্যয় ধরা), ক্ষতিপূরণমূলক ভুল (এক ভুল অন্য ভুলে কেটে যাওয়া), লেখার ভুলে দুই পাশেই সমান ভুল — এগুলোতে রেওয়ামিল মিলে যায়। তাই রেওয়ামিল মিললেই হিসাব সম্পূর্ণ নির্ভুল নয়।"},
    {"রেওয়ামিল ও ভুল","ভুল সংশোধনী দাখিলা","ভুল ধরা পড়লে জাবেদার মাধ্যমে সংশোধনী দাখিলা দেওয়া হয়। রেওয়ামিল মেলেনি এমন ভুলে অনিশ্চিত হিসাব (suspense account) খোলা হয়; ভুল সংশোধন হলে তা বন্ধ হয়ে যায়। মূলধন ও মুনাফা ব্যয়ের ভুল লাভে প্রভাব ফেলে বলে বিশেষ যত্নে সংশোধন করতে হয়।"},
    {"অবচয় ও সমন্বয়","অবচয়","স্থায়ী সম্পদের ব্যবহার ও সময়ের কারণে মূল্য হ্রাসই অবচয়। সরলরৈখিক পদ্ধতিতে প্রতি বছর সমান: (ক্রয়মূল্য − ভগ্নাবশেষ মূল্য) ÷ আয়ুষ্কাল। ক্রমহ্রাসমান জের পদ্ধতিতে বইমূল্যের ওপর নির্দিষ্ট হারে — প্রথম দিকে বেশি, পরে কম। অবচয় নগদ ব্যয় নয়, কিন্তু লাভ কমায়।"},
    {"অবচয় ও সমন্বয়","সমন্বয় দাখিলা","হিসাবকাল শেষে বকেয়া খরচ, অগ্রিম খরচ, অনাদায়ী আয় ও অগ্রিম আয়ের সমন্বয় করা হয় যাতে সঠিক লাভ জানা যায়। বকেয়া খরচ: খরচ ডেবিট, বকেয়া দায় ক্রেডিট। অগ্রিম খরচ সম্পদ, অগ্রিম আয় দায়। মজুদ পণ্যের সমাপনী মূল্যায়নও সমন্বয়ের অংশ।"},
    {"অবচয় ও সমন্বয়","কুঋণ ও সঞ্চিতি","দেনাদারের কাছ থেকে আদায় অসম্ভব হলে তা কুঋণ — ব্যয় হিসেবে ডেবিট, দেনাদার ক্রেডিট। ভবিষ্যৎ সম্ভাব্য কুঋণের জন্য দেনাদারের ওপর নির্দিষ্ট হারে কুঋণ সঞ্চিতি রাখা হয়। সঞ্চিতি বাড়লে লাভ কমে, কমলে লাভ বাড়ে। সঞ্চয় (reserve) লাভের বণ্টন, সঞ্চিতি (provision) লাভের ওপর চার্জ।"},
    {"আর্থিক বিবরণী","ক্রয়-বিক্রয় ও মোট লাভ","বিক্রীত পণ্যের ব্যয় = প্রারম্ভিক মজুদ + ক্রয় + প্রত্যক্ষ খরচ − সমাপনী মজুদ। মোট লাভ = নিট বিক্রয় − বিক্রীত পণ্যের ব্যয়। ক্রয়-বিক্রয় হিসাব থেকে মোট লাভ/ক্ষতি, লাভ-ক্ষতি হিসাব থেকে নিট লাভ/ক্ষতি বের হয়। প্রত্যক্ষ খরচ পণ্য আনা/তৈরির সঙ্গে সরাসরি জড়িত (মজুরি, বহন খরচ)।"},
    {"আর্থিক বিবরণী","আর্থিক অবস্থার বিবরণী","নির্দিষ্ট তারিখে প্রতিষ্ঠানের সম্পদ, দায় ও মালিকানা স্বত্বের চিত্রই আর্থিক অবস্থার বিবরণী (উদ্বৃত্তপত্র)। চলতি সম্পদ এক বছরের মধ্যে নগদে রূপান্তরযোগ্য (নগদ, দেনাদার, মজুদ); স্থায়ী সম্পদ দীর্ঘমেয়াদি। চলতি দায় এক বছরের মধ্যে পরিশোধযোগ্য। দুই পাশ সবসময় সমান থাকে।"},
    {"আর্থিক বিবরণী","অনুপাত বিশ্লেষণ","চলতি অনুপাত = চলতি সম্পদ ÷ চলতি দায় (আদর্শ ২:১)। তরল/অ্যাসিড টেস্ট অনুপাত = (চলতি সম্পদ − মজুদ) ÷ চলতি দায় (আদর্শ ১:১)। মোট লাভের হার = মোট লাভ ÷ বিক্রয় × ১০০। অনুপাত দিয়ে তারল্য, লাভজনকতা ও দক্ষতা বিচার করা হয়, তবে একক অনুপাতে সিদ্ধান্ত নয়।"},
    {"আর্থিক বিবরণী","অংশীদারি ও কোম্পানি","অংশীদারি ব্যবসায় লাভ-ক্ষতি চুক্তি অনুযায়ী ভাগ হয়; মূলধনের সুদ, বেতন, কমিশন লাভ বণ্টন হিসাবের মাধ্যমে দেওয়া হয়। কোম্পানিতে শেয়ার মূলধন, ঋণপত্র, সঞ্চিতি ও লভ্যাংশ থাকে। শেয়ার বাজেয়াপ্ত ও পুনঃবিলি, ঋণপত্রের সুদ — HSC-তে গুরুত্বপূর্ণ অধ্যায়।"}
  };
  String acctCat="সব", acctQuery=""; boolean acctAnswer=false; int acctQuiz=-1;
  void showAccounting(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🧾 হিসাববিজ্ঞান",22,NAVY,true));
    root.addView(tv("হিসাব সমীকরণ, ডেবিট-ক্রেডিট, রেওয়ামিল, অবচয় ও আর্থিক বিবরণীর মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 ডেবিট, রেওয়ামিল, অবচয়, বাট্টা… খুঁজুন");
    search.setText(acctQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){acctQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showAccounting());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:ACCOUNTING)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(acctCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(acctCat)?grad(0xFF0F766E,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{acctCat=c;showAccounting();});}
    LinearLayout q=col();q.setBackground(grad(0xFF0F766E,0xFF042F2E,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(acctQuiz>=0){String[] g=ACCOUNTING[acctQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(acctAnswer)q.addView(tv(g[2],14,0xFFFEF3C7,false),lp(-1,-2,8));
      Button ans=btn(acctAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF0F766E);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{acctAnswer=!acctAnswer;showAccounting();});}
    Button rnd=btn(acctQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF0F766E);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{acctQuiz=new Random().nextInt(ACCOUNTING.length);acctAnswer=false;showAccounting();});
    int shown=0;
    for(String[] g:ACCOUNTING){
      if(!acctCat.equals("সব")&&!g[0].equals(acctCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:acctQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF0F766E,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","হিসাববিজ্ঞান");
        n.put("subject","হিসাববিজ্ঞান");n.put("topic",g[0]);n.put("title","🧾 "+g[1]);
        n.put("body",g[2]);n.put("tags","হিসাববিজ্ঞান,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF0F766E);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("accounting",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("accounting",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — হিসাবের ধাপ ও ব্যতিক্রমের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }





  // ---------- v5.5.0: ব্যবসায় সংগঠন ও ব্যবস্থাপনা quick revision ----------
  static final String[][] BUSINESS={
    {"মৌলিক ধারণা","ব্যবসায় কাকে বলে","মুনাফা অর্জনের উদ্দেশ্যে পণ্য ও সেবা উৎপাদন, ক্রয়-বিক্রয় ও বণ্টন সংক্রান্ত অর্থনৈতিক কার্যক্রমই ব্যবসায়। এর বৈশিষ্ট্য: অর্থনৈতিক কার্যক্রম, ঝুঁকি ও অনিশ্চয়তা, মুনাফার উদ্দেশ্য, ভোক্তার চাহিদা পূরণ এবং নিয়মিত লেনদেন। শুধু মুনাফা নয়, সামাজিক দায়িত্ব পালনও আধুনিক ব্যবসায়ের অংশ।"},
    {"মৌলিক ধারণা","শিল্প, বাণিজ্য ও প্রত্যক্ষ সেবা","শিল্প পণ্য উৎপাদন করে (প্রজনন, নিষ্কাশন, নির্মাণ, সেবা শিল্প)। বাণিজ্য পণ্য ভোক্তার কাছে পৌঁছে দেয় — ক্রয়-বিক্রয় ও সহায়ক কার্যক্রম (পরিবহন, গুদামজাতকরণ, ব্যাংক, বিমা, বিজ্ঞাপন)। প্রত্যক্ষ সেবা সরাসরি মানুষের প্রয়োজন মেটায়, যেমন ডাক্তার, আইনজীবী, শিক্ষকের সেবা।"},
    {"মৌলিক ধারণা","ব্যবসায় পরিবেশ","ব্যবসায়কে ঘিরে থাকা অভ্যন্তরীণ ও বাহ্যিক শক্তির সমষ্টিই ব্যবসায় পরিবেশ। অভ্যন্তরীণ: মূলধন, জনবল, প্রযুক্তি, ব্যবস্থাপনা। বাহ্যিক: অর্থনৈতিক, সামাজিক, রাজনৈতিক, আইনগত, প্রাকৃতিক ও প্রযুক্তিগত পরিবেশ। পরিবেশের পরিবর্তনের সঙ্গে খাপ খাওয়াতে না পারলে ব্যবসায় টিকে থাকতে পারে না।"},
    {"মৌলিক ধারণা","ব্যবসায়ের সামাজিক দায়বদ্ধতা","সমাজের প্রতি ব্যবসায়ের দায়িত্বই সামাজিক দায়বদ্ধতা (CSR): ন্যায্য দামে মানসম্মত পণ্য, কর্মীদের ন্যায্য মজুরি ও নিরাপত্তা, পরিবেশ রক্ষা, সরকারকে কর দেওয়া এবং সমাজকল্যাণে অংশগ্রহণ। এতে প্রতিষ্ঠানের সুনাম বাড়ে, দীর্ঘমেয়াদে মুনাফাও টেকসই হয়।"},
    {"উদ্যোগ ও আইন","উদ্যোক্তা ও উদ্যোগ","নতুন ব্যবসায়ের ধারণা নিয়ে ঝুঁকি গ্রহণ করে প্রতিষ্ঠান গড়ে তোলেন যিনি, তিনি উদ্যোক্তা; তাঁর এই প্রক্রিয়াই উদ্যোগ। উদ্যোক্তার গুণ: সৃজনশীলতা, ঝুঁকি নেওয়ার সাহস, নেতৃত্ব, ধৈর্য, সিদ্ধান্ত নেওয়ার ক্ষমতা ও সুযোগ চেনার দৃষ্টি। উদ্যোক্তা কর্মসংস্থান সৃষ্টি করে অর্থনীতিকে এগিয়ে নেন।"},
    {"উদ্যোগ ও আইন","ট্রেড লাইসেন্স ও নিবন্ধন","ব্যবসা শুরু করতে স্থানীয় সরকার (সিটি কর্পোরেশন/পৌরসভা/ইউনিয়ন পরিষদ) থেকে ট্রেড লাইসেন্স নিতে হয় এবং প্রতি বছর নবায়ন করতে হয়। এছাড়া TIN (কর শনাক্তকরণ নম্বর), প্রয়োজনে VAT নিবন্ধন ও ব্যাংক হিসাব লাগে। লাইসেন্স ছাড়া ব্যবসা আইনত বৈধ নয়।"},
    {"উদ্যোগ ও আইন","কোম্পানি গঠন ও নিবন্ধন","যৌথ মূলধনী কোম্পানি গঠনে প্রথমে উদ্যোক্তা, তারপর স্মারকলিপি (Memorandum) ও পরিমেল নিয়মাবলি (Articles) তৈরি করে RJSC (যৌথ মূলধন কোম্পানি ও ফার্মসমূহের পরিদপ্তর) থেকে নিবন্ধন সনদ নিতে হয়। পাবলিক কোম্পানির ক্ষেত্রে মূলধন সংগ্রহে বিবরণপত্র (Prospectus) প্রকাশ করতে হয়। নিবন্ধনের পর কোম্পানি পৃথক আইনগত সত্তা পায়।"},
    {"উদ্যোগ ও আইন","মেধাস্বত্ব: ট্রেডমার্ক, পেটেন্ট, কপিরাইট","ট্রেডমার্ক পণ্য/সেবার স্বতন্ত্র চিহ্ন বা নামের অধিকার রক্ষা করে। পেটেন্ট নতুন আবিষ্কারের ওপর নির্দিষ্ট মেয়াদে একচেটিয়া অধিকার দেয়। কপিরাইট সাহিত্য, শিল্প ও সৃজনশীল কাজের অধিকার রক্ষা করে। বাংলাদেশে এগুলো যথাক্রমে পেটেন্ট, ডিজাইন ও ট্রেডমার্ক অধিদপ্তর এবং কপিরাইট অফিস থেকে নিবন্ধন করা যায়।"},
    {"ব্যবসায়ের ধরন","একমালিকানা ব্যবসায়","একজন মালিকের মালিকানা ও নিয়ন্ত্রণে পরিচালিত ব্যবসাই একমালিকানা। সুবিধা: সহজে গঠন, দ্রুত সিদ্ধান্ত, সব মুনাফা মালিকের, গোপনীয়তা। অসুবিধা: সীমিত মূলধন, অসীম দায় (ব্যক্তিগত সম্পত্তিও ঝুঁকিতে), মালিকের অনুপস্থিতিতে ব্যবসা বন্ধের ঝুঁকি। ছোট ব্যবসার জন্য উপযুক্ত।"},
    {"ব্যবসায়ের ধরন","অংশীদারি ব্যবসায়","দুই বা ততোধিক ব্যক্তি চুক্তির ভিত্তিতে মুনাফা ভাগের উদ্দেশ্যে যে ব্যবসা করেন তা অংশীদারি। বাংলাদেশে অংশীদারি আইন ১৯৩২ অনুযায়ী সর্বোচ্চ সদস্য ২০ জন (ব্যাংকিংয়ে ১০ জন)। সুবিধা: বেশি মূলধন ও দক্ষতা; অসুবিধা: অসীম দায়, মতবিরোধের ঝুঁকি, সিদ্ধান্তে দেরি। চুক্তিপত্র লিখিত থাকা ভালো।"},
    {"ব্যবসায়ের ধরন","যৌথ মূলধনী কোম্পানি","শেয়ার বিক্রির মাধ্যমে মূলধন সংগ্রহ করে গঠিত প্রতিষ্ঠানই যৌথ মূলধনী কোম্পানি। প্রাইভেট কোম্পানিতে সদস্য ২–৫০ জন, শেয়ার হস্তান্তরে বাধা থাকে; পাবলিক কোম্পানিতে সদস্য কমপক্ষে ৭ জন, সর্বোচ্চ সীমা নেই, শেয়ার অবাধে হস্তান্তরযোগ্য। সুবিধা: সীমিত দায়, বিপুল মূলধন, স্থায়িত্ব; অসুবিধা: গঠনে জটিলতা ও খরচ, সিদ্ধান্তে দেরি।"},
    {"ব্যবসায়ের ধরন","সমবায় সমিতি","সদস্যদের পারস্পরিক কল্যাণের উদ্দেশ্যে গণতান্ত্রিকভাবে পরিচালিত প্রতিষ্ঠানই সমবায় সমিতি। মূলনীতি: স্বেচ্ছায় যোগদান, এক সদস্য এক ভোট, মুনাফার ন্যায্য বণ্টন, সদস্যদের শিক্ষা। বাংলাদেশে সমবায় সমিতি আইন ২০০১ অনুযায়ী নিবন্ধন করতে হয়; কমপক্ষে ২০ জন সদস্য লাগে। কৃষি, ঋণ ও ভোক্তা সমবায় পরিচিত ধরন।"},
    {"ব্যবস্থাপনার ধারণা","ব্যবস্থাপনা ও এর স্তর","অন্যের মাধ্যমে কাজ করিয়ে প্রতিষ্ঠানের লক্ষ্য অর্জনের প্রক্রিয়াই ব্যবস্থাপনা। স্তর তিনটি: উচ্চ স্তর (নীতি ও পরিকল্পনা — চেয়ারম্যান, ব্যবস্থাপনা পরিচালক), মধ্য স্তর (বিভাগীয় প্রধান, বাস্তবায়ন তদারকি) এবং নিম্ন স্তর (সুপারভাইজার, সরাসরি কাজের তদারকি)। ব্যবস্থাপনাকে কলা ও বিজ্ঞান দুটোই বলা হয়।"},
    {"ব্যবস্থাপনার ধারণা","ফেয়লের ১৪টি নীতি","হেনরি ফেয়লের ব্যবস্থাপনার নীতির মধ্যে গুরুত্বপূর্ণ: শ্রম বিভাজন, কর্তৃত্ব ও দায়িত্বের ভারসাম্য, শৃঙ্খলা, আদেশের ঐক্য (একজন অধীনস্থ একজন ঊর্ধ্বতনের কাছ থেকে আদেশ পাবেন), নির্দেশনার ঐক্য, সামগ্রিক স্বার্থকে প্রাধান্য, ন্যায্য পারিশ্রমিক, কেন্দ্রীকরণ, পদসোপান, সমতা, দলীয় চেতনা (Esprit de corps) ইত্যাদি।"},
    {"ব্যবস্থাপনার ধারণা","টেলরের বৈজ্ঞানিক ব্যবস্থাপনা","ফ্রেডারিক ডব্লিউ. টেলরকে বৈজ্ঞানিক ব্যবস্থাপনার জনক বলা হয়। মূল কথা: অনুমানের বদলে বৈজ্ঞানিক পদ্ধতিতে কাজ বিশ্লেষণ, সময় ও গতি সমীক্ষা, যোগ্য কর্মী নির্বাচন ও প্রশিক্ষণ, মানসম্মত সরঞ্জাম, এবং কাজ অনুযায়ী মজুরি। এতে উৎপাদনশীলতা বাড়ে, তবে শ্রমিকের মানবিক দিক উপেক্ষার সমালোচনা আছে।"},
    {"ব্যবস্থাপনার ধারণা","ব্যবস্থাপনার কাজ","ব্যবস্থাপনার প্রধান কাজ: পরিকল্পনা (কী করা হবে), সংগঠন (কাঠামো ও দায়িত্ব ভাগ), কর্মী সংস্থান (নিয়োগ ও প্রশিক্ষণ), নির্দেশনা/নেতৃত্ব, প্রেষণা, সমন্বয় (সব বিভাগের কাজ মেলানো) এবং নিয়ন্ত্রণ (পরিকল্পনা অনুযায়ী হচ্ছে কিনা যাচাই ও সংশোধন)। এগুলো পরস্পর সম্পর্কিত ও চক্রাকারে চলে।"},
    {"পরিকল্পনা ও সংগঠন","পরিকল্পনা","ভবিষ্যতে কী করা হবে, কীভাবে, কখন ও কে করবে — আগে থেকে সিদ্ধান্ত নেওয়াই পরিকল্পনা। ধাপ: লক্ষ্য নির্ধারণ, বিকল্প খোঁজা, মূল্যায়ন, সেরা বিকল্প বাছাই, বাস্তবায়ন ও অনুসরণ। পরিকল্পনা অনিশ্চয়তা কমায় ও সম্পদের সঠিক ব্যবহার নিশ্চিত করে; তবে ভবিষ্যৎ অনিশ্চিত বলে পরিকল্পনা নমনীয় রাখতে হয়।"},
    {"পরিকল্পনা ও সংগঠন","সিদ্ধান্ত গ্রহণ","একাধিক বিকল্প থেকে সেরাটি বেছে নেওয়াই সিদ্ধান্ত গ্রহণ। ধাপ: সমস্যা চিহ্নিতকরণ, তথ্য সংগ্রহ, বিকল্প তৈরি, বিকল্প মূল্যায়ন, সিদ্ধান্ত নির্বাচন, বাস্তবায়ন ও মূল্যায়ন। সিদ্ধান্ত প্রোগ্রামড (রুটিন সমস্যায়) ও নন-প্রোগ্রামড (নতুন/জটিল সমস্যায়) হতে পারে। ভালো সিদ্ধান্তের ভিত্তি সঠিক তথ্য।"},
    {"পরিকল্পনা ও সংগঠন","সংগঠন কাঠামো: কেন্দ্রীকরণ ও বিকেন্দ্রীকরণ","প্রতিষ্ঠানে দায়িত্ব ও কর্তৃত্বের বিন্যাসই সংগঠন কাঠামো। কেন্দ্রীকরণে সিদ্ধান্তের ক্ষমতা উচ্চ স্তরে থাকে — নিয়ন্ত্রণ সহজ, কিন্তু সিদ্ধান্তে দেরি। বিকেন্দ্রীকরণে ক্ষমতা নিচের স্তরে ভাগ হয় — দ্রুত সিদ্ধান্ত ও কর্মীর দক্ষতা বাড়ে, তবে সমন্বয় কঠিন হতে পারে। প্রতিষ্ঠানের আকার অনুযায়ী ভারসাম্য দরকার।"},
    {"পরিকল্পনা ও সংগঠন","কর্তৃত্ব, দায়িত্ব ও জবাবদিহিতা","কর্তৃত্ব হলো আদেশ দেওয়ার অধিকার, দায়িত্ব হলো কাজ সম্পন্নের বাধ্যবাধকতা, আর জবাবদিহিতা হলো কাজের জন্য ঊর্ধ্বতনের কাছে উত্তর দেওয়ার দায়। কর্তৃত্ব ও দায়িত্ব সমান হওয়া উচিত — দায়িত্ব বেশি কিন্তু কর্তৃত্ব কম হলে কাজ ব্যাহত হয়। কর্তৃত্ব অর্পণ (delegation) করা যায়, জবাবদিহিতা অর্পণ করা যায় না।"},
    {"নেতৃত্ব ও নিয়ন্ত্রণ","নেতৃত্বের ধরন","অন্যদের প্রভাবিত করে লক্ষ্যের দিকে এগিয়ে নেওয়ার ক্ষমতাই নেতৃত্ব। ধরন: স্বৈরতান্ত্রিক (নেতা একাই সিদ্ধান্ত নেন), গণতান্ত্রিক (আলোচনা করে সিদ্ধান্ত), মুক্ত/লেসে-ফেয়ার (অধীনস্থদের পূর্ণ স্বাধীনতা)। পরিস্থিতি ও কর্মীদের দক্ষতা অনুযায়ী ধরন বাছতে হয়; সাধারণত গণতান্ত্রিক নেতৃত্বে কর্মী সন্তুষ্টি বেশি।"},
    {"নেতৃত্ব ও নিয়ন্ত্রণ","প্রেষণা ও মাসলোর চাহিদা সোপান","কর্মীকে কাজে উৎসাহিত করার প্রক্রিয়াই প্রেষণা। মাসলোর চাহিদা সোপান পাঁচ স্তরের: শারীরবৃত্তীয় (খাদ্য, বাসস্থান), নিরাপত্তা, সামাজিক (ভালোবাসা, অন্তর্ভুক্তি), আত্মসম্মান এবং আত্ম-উপলব্ধি। নিচের স্তরের চাহিদা পূরণ হলে মানুষ উপরের স্তরের দিকে এগোয়। আর্থিক (বেতন, বোনাস) ও অনার্থিক (প্রশংসা, পদোন্নতি) দুই ধরনের প্রেষণাই কাজ করে।"},
    {"নেতৃত্ব ও নিয়ন্ত্রণ","যোগাযোগ","একজনের কাছ থেকে অন্যের কাছে তথ্য ও ভাব পৌঁছে দেওয়ার প্রক্রিয়াই যোগাযোগ। উপাদান: প্রেরক, বার্তা, মাধ্যম, গ্রাহক ও প্রতিক্রিয়া (feedback)। ঊর্ধ্বমুখী, নিম্নমুখী ও সমান্তরাল — তিন দিকে যোগাযোগ হয়। বাধা: ভাষাগত জটিলতা, শব্দ/কোলাহল, মনোযোগের অভাব, অবিশ্বাস। কার্যকর যোগাযোগে বার্তা স্পষ্ট ও প্রতিক্রিয়া নিশ্চিত করতে হয়।"},
    {"নেতৃত্ব ও নিয়ন্ত্রণ","সমন্বয় ও নিয়ন্ত্রণ","সমন্বয় হলো সব বিভাগ ও কর্মীর কাজকে এক লক্ষ্যের দিকে মিলিয়ে নেওয়া — একে ব্যবস্থাপনার সার বলা হয়। নিয়ন্ত্রণ হলো প্রকৃত কাজ পরিকল্পনার সঙ্গে মিলিয়ে দেখা, বিচ্যুতি খুঁজে সংশোধন করা। ধাপ: মান নির্ধারণ, প্রকৃত ফল পরিমাপ, তুলনা, সংশোধনমূলক ব্যবস্থা। পরিকল্পনা ছাড়া নিয়ন্ত্রণ অর্থহীন, নিয়ন্ত্রণ ছাড়া পরিকল্পনা অসম্পূর্ণ।"}
  };
  String bizCat="সব", bizQuery=""; boolean bizAnswer=false; int bizQuiz=-1;
  void showBusiness(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  💼 ব্যবসায় সংগঠন ও ব্যবস্থাপনা",22,NAVY,true));
    root.addView(tv("ব্যবসায়ের ধরন, উদ্যোক্তা, কোম্পানি গঠন, পরিকল্পনা, নেতৃত্ব ও প্রেষণার মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 উদ্যোক্তা, কোম্পানি, নেতৃত্ব, প্রেষণা… খুঁজুন");
    search.setText(bizQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){bizQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showBusiness());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:BUSINESS)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(bizCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(bizCat)?grad(0xFF7C2D12,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{bizCat=c;showBusiness();});}
    LinearLayout q=col();q.setBackground(grad(0xFF7C2D12,0xFF431407,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(bizQuiz>=0){String[] g=BUSINESS[bizQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(bizAnswer)q.addView(tv(g[2],14,0xFFFEF3C7,false),lp(-1,-2,8));
      Button ans=btn(bizAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF7C2D12);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{bizAnswer=!bizAnswer;showBusiness();});}
    Button rnd=btn(bizQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF7C2D12);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{bizQuiz=new Random().nextInt(BUSINESS.length);bizAnswer=false;showBusiness();});
    int shown=0;
    for(String[] g:BUSINESS){
      if(!bizCat.equals("সব")&&!g[0].equals(bizCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:bizQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF7C2D12,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","ব্যবসায় সংগঠন ও ব্যবস্থাপনা");
        n.put("subject","ব্যবসায় সংগঠন ও ব্যবস্থাপনা");n.put("topic",g[0]);n.put("title","💼 "+g[1]);
        n.put("body",g[2]);n.put("tags","ব্যবসায় সংগঠন ও ব্যবস্থাপনা,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF7C2D12);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("business",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("business",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — আইন ও বিস্তারিতের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v5.6.0: ফিন্যান্স, ব্যাংকিং ও বীমা quick revision ----------
  static final String[][] FINANCE={
    {"অর্থায়নের মৌলিক ধারণা","অর্থায়ন কাকে বলে","তহবিল সংগ্রহ ও তার দক্ষ ব্যবহারের প্রক্রিয়াই অর্থায়ন। ব্যক্তি, ব্যবসায় ও সরকার — সবারই অর্থায়ন লাগে। ব্যবসায় অর্থায়নের মূল কাজ: প্রয়োজনীয় মূলধন কোথা থেকে, কত খরচে সংগ্রহ করা হবে এবং কোথায় বিনিয়োগ করলে সর্বোচ্চ লাভ হবে, তা নির্ধারণ করা।"},
    {"অর্থায়নের মৌলিক ধারণা","মুনাফা বনাম সম্পদ সর্বাধিকরণ","অর্থায়নের দুটি লক্ষ্য আলোচিত: মুনাফা সর্বাধিকরণ ও সম্পদ সর্বাধিকরণ। আধুনিক অর্থায়নে সম্পদ সর্বাধিকরণই প্রধান লক্ষ্য, কারণ এতে অর্থের সময়মূল্য ও ঝুঁকি বিবেচনা করা হয় এবং শেয়ারহোল্ডারদের সম্পদের বাজারমূল্য বাড়ে। শুধু মুনাফা দেখলে ঝুঁকি ও সময় উপেক্ষিত হয়।"},
    {"অর্থায়নের মৌলিক ধারণা","অর্থায়নের তিনটি সিদ্ধান্ত","১) বিনিয়োগ সিদ্ধান্ত: কোন প্রকল্পে/সম্পদে অর্থ খাটানো হবে। ২) অর্থসংস্থান সিদ্ধান্ত: মূলধন ঋণ নাকি শেয়ার থেকে আসবে, অনুপাত কত হবে। ৩) লভ্যাংশ সিদ্ধান্ত: মুনাফার কত অংশ শেয়ারহোল্ডারকে দেওয়া হবে, কতটা প্রতিষ্ঠানে রাখা হবে। তিনটি সিদ্ধান্তই পরস্পর সম্পর্কিত।"},
    {"অর্থায়নের মৌলিক ধারণা","তহবিলের উৎস","মেয়াদ অনুযায়ী তহবিল তিন ধরনের: স্বল্পমেয়াদি (১ বছরের কম — ব্যাংক ঋণ, বাণিজ্যিক ঋণ/বাকি), মধ্যমেয়াদি (১–৫ বছর — ব্যাংক ঋণ, লিজ) ও দীর্ঘমেয়াদি (৫ বছরের বেশি — শেয়ার, ঋণপত্র/ডিবেঞ্চার, দীর্ঘমেয়াদি ঋণ)। মালিকানা অনুযায়ী নিজস্ব তহবিল (শেয়ার, সংরক্ষিত মুনাফা) ও ঋণকৃত তহবিল।"},
    {"অর্থের সময়মূল্য","বর্তমান মূল্য (PV)","আজকের ১ টাকা ভবিষ্যতের ১ টাকার চেয়ে বেশি মূল্যবান — এটাই অর্থের সময়মূল্য। ভবিষ্যৎ অর্থের বর্তমান মূল্য: PV = FV ÷ (1+r)^n, যেখানে FV ভবিষ্যৎ মূল্য, r সুদ/বাট্টার হার, n বছর। বাট্টার হার বা সময় বাড়লে বর্তমান মূল্য কমে।"},
    {"অর্থের সময়মূল্য","ভবিষ্যৎ মূল্য (FV)","আজকের অর্থ সুদসহ ভবিষ্যতে কত হবে তাই ভবিষ্যৎ মূল্য: FV = PV × (1+r)^n। যেমন ১০,০০০ টাকা ১০% চক্রবৃদ্ধি সুদে ২ বছর পর ১২,১০০ টাকা। সরল সুদে সুদ শুধু আসলের ওপর, চক্রবৃদ্ধিতে আসল+সুদের ওপর সুদ হয় বলে অর্থ দ্রুত বাড়ে।"},
    {"অর্থের সময়মূল্য","বার্ষিক বৃত্তি (Annuity)","সমান পরিমাণ অর্থ নির্দিষ্ট সময় পরপর পাওয়া বা দেওয়াই বার্ষিক বৃত্তি — যেমন DPS-এর কিস্তি, ঋণের কিস্তি, পেনশন। মেয়াদ শেষে পেলে সাধারণ বৃত্তি, মেয়াদের শুরুতে পেলে অগ্রিম বৃত্তি (annuity due)। বৃত্তির বর্তমান ও ভবিষ্যৎ মূল্য দুটোই হিসাব করা যায়।"},
    {"অর্থের সময়মূল্য","কার্যকর সুদের হার","বছরে একাধিকবার চক্রবৃদ্ধি হলে প্রকৃত সুদের হার নামিক হারের চেয়ে বেশি হয়। কার্যকর হার = (1 + r/m)^m − 1, যেখানে r নামিক বার্ষিক হার, m বছরে চক্রবৃদ্ধির সংখ্যা। ঋণ বা আমানত তুলনা করতে কার্যকর হার দেখতে হয় — মাসিক চক্রবৃদ্ধিতে কার্যকর হার বেশি।"},
    {"মূলধন বাজেটিং ও ঝুঁকি","মূলধন বাজেটিং","দীর্ঘমেয়াদি বিনিয়োগ প্রকল্প বাছাইয়ের প্রক্রিয়াই মূলধন বাজেটিং। ধাপ: প্রকল্প চিহ্নিতকরণ, নগদ প্রবাহ অনুমান, মূল্যায়ন (NPV/IRR/পে-ব্যাক), সেরা প্রকল্প নির্বাচন, বাস্তবায়ন ও পর্যালোচনা। ভুল সিদ্ধান্তে বড় অর্থ দীর্ঘদিন আটকে যায় বলে এটি অর্থায়নের সবচেয়ে গুরুত্বপূর্ণ সিদ্ধান্ত।"},
    {"মূলধন বাজেটিং ও ঝুঁকি","নিট বর্তমান মূল্য (NPV)","প্রকল্পের ভবিষ্যৎ নগদ প্রবাহের বর্তমান মূল্য থেকে প্রাথমিক বিনিয়োগ বাদ দিলে NPV পাওয়া যায়। NPV ধনাত্মক হলে প্রকল্প গ্রহণযোগ্য, ঋণাত্মক হলে বর্জনীয়, শূন্য হলে উদাসীন। NPV অর্থের সময়মূল্য বিবেচনা করে বলে প্রকল্প মূল্যায়নের সবচেয়ে নির্ভরযোগ্য পদ্ধতি ধরা হয়।"},
    {"মূলধন বাজেটিং ও ঝুঁকি","অভ্যন্তরীণ আয়ের হার (IRR)","যে বাট্টার হারে প্রকল্পের NPV শূন্য হয়, তাই IRR। IRR প্রয়োজনীয় আয়ের হার (মূলধন ব্যয়) থেকে বেশি হলে প্রকল্প গ্রহণ করা হয়। একাধিক প্রকল্পে বেশি IRR-এর প্রকল্প আগে। তবে প্রকল্পের আকার ভিন্ন হলে IRR বিভ্রান্তিকর হতে পারে — তখন NPV-ই ভালো।"},
    {"মূলধন বাজেটিং ও ঝুঁকি","ঝুঁকি ও আয়ের সম্পর্ক","বিনিয়োগে প্রত্যাশিত আয় ও ঝুঁকির মধ্যে ধনাত্মক সম্পর্ক: বেশি আয় চাইলে বেশি ঝুঁকি নিতে হয়। ঝুঁকি দুই ধরনের — পদ্ধতিগত (বাজার/অর্থনীতিজনিত, এড়ানো যায় না) ও অপদ্ধতিগত (প্রতিষ্ঠান-নির্দিষ্ট, বৈচিত্র্যকরণে কমানো যায়)। পে-ব্যাক পদ্ধতিতে প্রাথমিক বিনিয়োগ কত বছরে ফেরত আসবে তা দেখা হয় — সহজ, কিন্তু সময়মূল্য ধরে না।"},
    {"ব্যাংকিং","ব্যাংক ও এর কার্যাবলি","ব্যাংক জনগণের আমানত গ্রহণ করে এবং ঋণ দেয় — আমানতকারী ও ঋণগ্রহীতার মধ্যে মধ্যস্থতাকারী। প্রধান কাজ: আমানত সংগ্রহ, ঋণ প্রদান, অর্থ স্থানান্তর, চেক নিকাশ, বৈদেশিক মুদ্রা লেনদেন, এলসি খোলা ও আধুনিক ই-ব্যাংকিং সেবা। ব্যাংক ঋণ সৃষ্টির মাধ্যমে অর্থ সরবরাহ বাড়াতেও ভূমিকা রাখে।"},
    {"ব্যাংকিং","আমানতের ধরন","চলতি হিসাব: ব্যবসায়ীদের জন্য, যতবার খুশি টাকা তোলা যায়, সাধারণত সুদ নেই। সঞ্চয়ী হিসাব: সাধারণ মানুষের সঞ্চয়ের জন্য, সুদ আছে, তোলায় কিছু সীমা থাকে। স্থায়ী আমানত (FDR): নির্দিষ্ট মেয়াদে জমা, সুদ বেশি, মেয়াদের আগে তুললে সুদ কমে। DPS: প্রতি মাসে নির্দিষ্ট কিস্তি জমা দিয়ে মেয়াদ শেষে সুদসহ অর্থ পাওয়া।"},
    {"ব্যাংকিং","চেক ও নিকাশ","চেক হলো ব্যাংককে নির্দিষ্ট ব্যক্তিকে নির্দিষ্ট পরিমাণ অর্থ দেওয়ার লিখিত আদেশ। পক্ষ: আদেষ্টা (যিনি চেক দেন), আদিষ্ট ব্যাংক ও প্রাপক। হিসেবে পর্যাপ্ত টাকা না থাকলে চেক অসম্মানিত (dishonour) হয় — এটি শাস্তিযোগ্য অপরাধ। বিভিন্ন ব্যাংকের চেকের হিসাব মেলানোই নিকাশ (clearing); এখন BACH-এর মাধ্যমে ইলেকট্রনিক নিকাশ হয়।"},
    {"ব্যাংকিং","ঋণ ও অগ্রিম","ব্যাংক ঋণের ধরন: মেয়াদি ঋণ (নির্দিষ্ট মেয়াদে কিস্তিতে শোধ), চলতি মূলধন ঋণ/ক্যাশ ক্রেডিট, ওভারড্রাফট (হিসেবে টাকার বেশি তোলা), ভোক্তা ঋণ, গৃহঋণ, কৃষি ঋণ ও SME ঋণ। ঋণ দেওয়ার আগে ব্যাংক ঋণগ্রহীতার পরিশোধ ক্ষমতা, জামানত ও উদ্দেশ্য যাচাই করে। সুদের হার বাংলাদেশ ব্যাংকের নীতির সঙ্গে সম্পর্কিত।"},
    {"কেন্দ্রীয় ব্যাংক ও আর্থিক বাজার","বাংলাদেশ ব্যাংকের কার্যাবলি","বাংলাদেশ ব্যাংক দেশের কেন্দ্রীয় ব্যাংক (প্রতিষ্ঠা ১৯৭১)। কাজ: নোট প্রচলন, মুদ্রানীতি প্রণয়ন, ব্যাংকগুলোর তত্ত্বাবধান ও লাইসেন্স, সরকারের ব্যাংকার, বৈদেশিক মুদ্রার রিজার্ভ সংরক্ষণ, মুদ্রার মান নিয়ন্ত্রণ এবং ব্যাংকগুলোর শেষ আশ্রয়স্থল হিসেবে ঋণ দেওয়া। গভর্নর এর প্রধান।"},
    {"কেন্দ্রীয় ব্যাংক ও আর্থিক বাজার","মুদ্রানীতি ও নিয়ন্ত্রণ উপকরণ","অর্থ সরবরাহ ও সুদের হার নিয়ন্ত্রণ করে মূল্যস্ফীতি ও প্রবৃদ্ধির ভারসাম্য রাখাই মুদ্রানীতি। উপকরণ: নীতি সুদের হার (repo rate), নগদ জমা অনুপাত (CRR), বিধিবদ্ধ তারল্য অনুপাত (SLR), খোলা বাজার কার্যক্রম (সরকারি সিকিউরিটিজ কেনাবেচা)। মূল্যস্ফীতি বাড়লে সুদের হার বাড়িয়ে অর্থ সরবরাহ কমানো হয়।"},
    {"কেন্দ্রীয় ব্যাংক ও আর্থিক বাজার","অর্থবাজার বনাম মূলধন বাজার","অর্থবাজারে স্বল্পমেয়াদি (১ বছরের কম) তহবিলের লেনদেন হয় — ট্রেজারি বিল, কল মানি, বাণিজ্যিক পত্র। মূলধন বাজারে দীর্ঘমেয়াদি তহবিলের লেনদেন হয় — শেয়ার ও ঋণপত্র। অর্থবাজার তারল্যের ঘাটতি মেটায়, মূলধন বাজার শিল্পায়ন ও দীর্ঘমেয়াদি বিনিয়োগের অর্থ জোগায়।"},
    {"কেন্দ্রীয় ব্যাংক ও আর্থিক বাজার","শেয়ার বাজার ও IPO","শেয়ার বাজারে কোম্পানির শেয়ার কেনাবেচা হয়। প্রাথমিক বাজারে কোম্পানি প্রথমবার শেয়ার ছাড়ে (IPO), মাধ্যমিক বাজারে সেই শেয়ার বিনিয়োগকারীদের মধ্যে লেনদেন হয়। বাংলাদেশে ঢাকা স্টক এক্সচেঞ্জ (DSE) ও চট্টগ্রাম স্টক এক্সচেঞ্জ (CSE) আছে; নিয়ন্ত্রক সংস্থা BSEC। শেয়ারে লাভের সম্ভাবনার সঙ্গে মূল্য ওঠানামার ঝুঁকিও থাকে।"},
    {"বীমা","বীমার মূলনীতি","বীমা হলো ঝুঁকি ভাগ করে নেওয়ার চুক্তি — অনেকের প্রিমিয়াম থেকে ক্ষতিগ্রস্তের ক্ষতিপূরণ দেওয়া হয়। মূলনীতি: সর্বোচ্চ সদ্বিশ্বাস (সব তথ্য সত্য বলা), বীমাযোগ্য স্বার্থ (ক্ষতিতে আর্থিক ক্ষতি হওয়ার সম্পর্ক), ক্ষতিপূরণ (প্রকৃত ক্ষতির বেশি পাওয়া যায় না — জীবন বীমায় প্রযোজ্য নয়), নিকটতম কারণ ও প্রতিস্থাপন (subrogation)।"},
    {"বীমা","জীবন বীমা","বীমাগ্রহীতার মৃত্যু বা মেয়াদ পূর্তিতে নির্দিষ্ট অর্থ প্রদানের চুক্তিই জীবন বীমা। এতে সুরক্ষা ও সঞ্চয় দুটোই থাকে — মেয়াদ শেষে বেঁচে থাকলে অর্থ ফেরত পাওয়া যায়। ধরন: মেয়াদি, আজীবন, এনডাউমেন্ট/মেয়াদি সঞ্চয়ী বীমা। জীবন বীমায় ক্ষতিপূরণ নীতি প্রযোজ্য নয়, কারণ জীবনের মূল্য টাকায় মাপা যায় না।"},
    {"বীমা","অগ্নি বীমা","আগুনে সম্পত্তির ক্ষতির বিরুদ্ধে সুরক্ষাই অগ্নি বীমা। বীমাকৃত সম্পত্তির প্রকৃত ক্ষতি পর্যন্ত ক্ষতিপূরণ দেওয়া হয়, বীমার অঙ্কের বেশি নয়। প্রিমিয়াম নির্ভর করে সম্পত্তির ধরন, অবস্থান ও ঝুঁকির ওপর। ক্ষতি হলে দ্রুত বীমা কোম্পানিকে জানাতে হয় এবং ক্ষতির প্রমাণ দিতে হয়।"},
    {"বীমা","নৌ বীমা ও অন্যান্য বীমা","সমুদ্রপথে জাহাজ ও পণ্যের ঝুঁকির বীমাই নৌ/সামুদ্রিক বীমা — জাহাজ বীমা, পণ্য বীমা ও ভাড়া বীমা এর ধরন। এছাড়া আছে মোটর বীমা, স্বাস্থ্য বীমা, শস্য বীমা, দায় বীমা ইত্যাদি। বাংলাদেশে বীমা খাত নিয়ন্ত্রণ করে বীমা উন্নয়ন ও নিয়ন্ত্রণ কর্তৃপক্ষ (IDRA)।"}
  };
  String finCat="সব", finQuery=""; boolean finAnswer=false; int finQuiz=-1;
  void showFinance(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🏦 ফিন্যান্স, ব্যাংকিং ও বীমা",22,NAVY,true));
    root.addView(tv("অর্থের সময়মূল্য, NPV-IRR, ব্যাংক, কেন্দ্রীয় ব্যাংক ও বীমার মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 NPV, সুদ, চেক, বীমা, শেয়ার… খুঁজুন");
    search.setText(finQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){finQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showFinance());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:FINANCE)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(finCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(finCat)?grad(0xFF065F46,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{finCat=c;showFinance();});}
    LinearLayout q=col();q.setBackground(grad(0xFF065F46,0xFF022C22,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(finQuiz>=0){String[] g=FINANCE[finQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(finAnswer)q.addView(tv(g[2],14,0xFFFEF3C7,false),lp(-1,-2,8));
      Button ans=btn(finAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF065F46);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{finAnswer=!finAnswer;showFinance();});}
    Button rnd=btn(finQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF065F46);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{finQuiz=new Random().nextInt(FINANCE.length);finAnswer=false;showFinance();});
    int shown=0;
    for(String[] g:FINANCE){
      if(!finCat.equals("সব")&&!g[0].equals(finCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:finQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF065F46,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","ফিন্যান্স, ব্যাংকিং ও বীমা");
        n.put("subject","ফিন্যান্স, ব্যাংকিং ও বীমা");n.put("topic",g[0]);n.put("title","🏦 "+g[1]);
        n.put("body",g[2]);n.put("tags","ফিন্যান্স, ব্যাংকিং ও বীমা,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF065F46);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("finance",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("finance",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — সূত্রের শর্ত ও হিসাবের ধাপের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v5.7.0: বিপণন quick revision ----------
  static final String[][] MARKETING={
    {"বিপণনের মৌলিক ধারণা","বিপণন কাকে বলে","ভোক্তার প্রয়োজন ও চাহিদা চিহ্নিত করে তা মেটানোর মাধ্যমে মুনাফাসহ প্রতিষ্ঠান ও সমাজের লক্ষ্য অর্জনের প্রক্রিয়াই বিপণন। আধুনিক বিপণন শুধু বিক্রি নয় — পণ্য তৈরি থেকে ভোক্তার সন্তুষ্টি পর্যন্ত সব কাজই এর আওতায়। বিপণন উৎপাদনকারী ও ভোক্তার মধ্যে সেতু হিসেবে কাজ করে।"},
    {"বিপণনের মৌলিক ধারণা","প্রয়োজন, চাহিদা ও অভাব","প্রয়োজন হলো মানুষের মৌলিক ঘাটতি (খাদ্য, বস্ত্র, বাসস্থান)। চাহিদা হলো ক্রয়ক্ষমতা দ্বারা সমর্থিত প্রয়োজন — টাকা থাকলে প্রয়োজন চাহিদায় রূপ নেয়। অভাব হলো নির্দিষ্ট পণ্যের প্রতি আকাঙ্ক্ষা, যা সংস্কৃতি ও ব্যক্তিত্ব দ্বারা গঠিত। বিপণনকারী অভাব তৈরি করতে পারে, কিন্তু মৌলিক প্রয়োজন তৈরি করতে পারে না।"},
    {"বিপণনের মৌলিক ধারণা","বিপণন মিশ্রণ (4P)","বিপণনের প্রধান চারটি উপাদান: পণ্য (Product), মূল্য (Price), বণ্টন/স্থান (Place) ও প্রসার (Promotion)। এগুলোকে নিয়ন্ত্রণযোগ্য চলক বলা হয়, কারণ প্রতিষ্ঠান এগুলো নিজে ঠিক করতে পারে। সেবার ক্ষেত্রে আরও তিনটি P যোগ হয় — People (মানুষ), Process (প্রক্রিয়া) ও Physical evidence (ভৌত প্রমাণ)।"},
    {"বিপণনের মৌলিক ধারণা","বিপণন ধারণার বিবর্তন","বিপণন ধারণা ধাপে ধাপে বদলেছে: উৎপাদন ধারণা (বেশি উৎপাদন ও কম দাম), পণ্য ধারণা (মানের ওপর জোর), বিক্রয় ধারণা (আক্রমণাত্মক প্রচার), বিপণন ধারণা (ভোক্তার প্রয়োজন আগে) ও সামাজিক বিপণন ধারণা (ভোক্তা ও সমাজের কল্যাণ একসঙ্গে)। আধুনিক প্রতিষ্ঠান ভোক্তাকেন্দ্রিক ও সামাজিক ধারণা অনুসরণ করে।"},
    {"পণ্য ও সেবা","পণ্যের স্তর","পণ্যের তিনটি স্তর: মূল পণ্য (ভোক্তা আসলে যে সুবিধা কেনে — যেমন মোবাইলে যোগাযোগ), প্রকৃত পণ্য (নকশা, মান, ব্র্যান্ড, প্যাকেজিং) ও বর্ধিত পণ্য (ওয়ারেন্টি, বিক্রয়োত্তর সেবা, হোম ডেলিভারি)। ভোক্তা শুধু পণ্য নয়, পুরো অভিজ্ঞতাটাই কেনে বলে বর্ধিত পণ্য প্রতিযোগিতায় এগিয়ে রাখে।"},
    {"পণ্য ও সেবা","ভোগ্যপণ্যের শ্রেণিবিভাগ","ভোগ্যপণ্য চার ধরনের: সুবিধাজনক পণ্য (ঘন ঘন, কম চিন্তায় কেনা — সাবান, চাল), কেনাকাটার পণ্য (তুলনা করে কেনা — পোশাক, আসবাব), বিশেষ পণ্য (ব্র্যান্ডের জন্য বিশেষ চেষ্টা — দামি ঘড়ি) ও অযাচিত পণ্য (সাধারণত খোঁজে না — বীমা, বিশ্বকোষ)। প্রতিটি ধরনের বিপণন কৌশল আলাদা।"},
    {"পণ্য ও সেবা","পণ্যের জীবনচক্র","পণ্যের জীবনচক্রের চার ধাপ: সূচনা (বিক্রি কম, খরচ বেশি, প্রচারে জোর), প্রবৃদ্ধি (বিক্রি দ্রুত বাড়ে, প্রতিযোগী আসে), পরিপক্বতা (বিক্রি সর্বোচ্চ কিন্তু বৃদ্ধি ধীর, প্রতিযোগিতা তীব্র) ও পতন (বিক্রি কমে, পণ্য প্রত্যাহারের সিদ্ধান্ত)। প্রতিটি ধাপে মূল্য, প্রচার ও বণ্টনের কৌশল বদলাতে হয়।"},
    {"পণ্য ও সেবা","ব্র্যান্ড ও প্যাকেজিং","ব্র্যান্ড হলো নাম, প্রতীক বা নকশা যা পণ্যকে প্রতিযোগীর থেকে আলাদা করে ও ভোক্তার মনে আস্থা তৈরি করে। প্যাকেজিংয়ের কাজ: পণ্য রক্ষা করা, তথ্য দেওয়া, আকর্ষণ বাড়ানো ও ব্যবহার সহজ করা। লেবেলে পণ্যের নাম, উপাদান, ওজন, উৎপাদন ও মেয়াদ শেষের তারিখ, মূল্য ও প্রস্তুতকারকের তথ্য থাকা জরুরি।"},
    {"মূল্য নির্ধারণ","মূল্য নির্ধারণের বিবেচ্য বিষয়","মূল্য নির্ধারণে ভেতরের বিষয় (খরচ, বিপণন উদ্দেশ্য, প্রতিষ্ঠানের কৌশল) ও বাইরের বিষয় (চাহিদা, প্রতিযোগীর দাম, অর্থনৈতিক অবস্থা, সরকারি নীতি) বিবেচনা করতে হয়। দাম বেশি হলে বিক্রি কমতে পারে, কম হলে লাভ কমে — তাই খরচের ওপর ভিত্তি করে ভোক্তার মূল্যবোধ অনুযায়ী দাম ঠিক করা ভালো।"},
    {"মূল্য নির্ধারণ","ব্যয়ভিত্তিক মূল্য নির্ধারণ","পণ্যের মোট ব্যয়ের সঙ্গে নির্দিষ্ট মুনাফা যোগ করে দাম ঠিক করাই ব্যয় যোগ পদ্ধতি (cost-plus)। সহজ হলেও এতে চাহিদা ও প্রতিযোগীর দাম বিবেচনা হয় না। সমচ্ছেদ বিশ্লেষণে (break-even) দেখা হয় কত একক বিক্রি করলে মোট আয় ও মোট ব্যয় সমান হবে — তার বেশি বিক্রিতেই লাভ।"},
    {"মূল্য নির্ধারণ","নতুন পণ্যের মূল্য কৌশল","দুটি প্রধান কৌশল: বাজার দখল মূল্য (market skimming) — শুরুতে বেশি দাম, ধীরে ধীরে কমানো (নতুন প্রযুক্তির পণ্যে); বাজার প্রবেশ মূল্য (penetration) — শুরুতে কম দাম দিয়ে দ্রুত বাজার দখল করা। কোনটি নেওয়া হবে তা নির্ভর করে প্রতিযোগিতা, চাহিদার স্থিতিস্থাপকতা ও পণ্যের নতুনত্বের ওপর।"},
    {"মূল্য নির্ধারণ","ছাড় ও মূল্য সমন্বয়","বিভিন্ন ছাড়: নগদ ছাড় (দ্রুত পরিশোধে), পরিমাণ ছাড় (বেশি কিনলে), মৌসুমি ছাড় (অফ-সিজনে), বাণিজ্যিক ছাড় (মধ্যস্থতাকারীদের)। মনস্তাত্ত্বিক মূল্য যেমন ৯৯৯ টাকা ভোক্তার কাছে কম মনে হয়। প্রচারমূলক মূল্য সাময়িকভাবে বিক্রি বাড়ালেও অতিরিক্ত ব্যবহারে ব্র্যান্ডের ভাবমূর্তি ক্ষতিগ্রস্ত হতে পারে।"},
    {"বণ্টন প্রণালি","বণ্টন প্রণালির ধরন","উৎপাদনকারী থেকে ভোক্তার কাছে পণ্য পৌঁছানোর পথই বণ্টন প্রণালি। প্রত্যক্ষ প্রণালি: উৎপাদনকারী সরাসরি ভোক্তাকে বিক্রি করে (নিজস্ব শোরুম, অনলাইন)। পরোক্ষ প্রণালি: পাইকার ও খুচরা বিক্রেতার মাধ্যমে। মধ্যস্থতাকারী তথ্য, মজুত, পরিবহন ও ঝুঁকি বহনের কাজ করে বলে প্রণালি কার্যকর হয়।"},
    {"বণ্টন প্রণালি","পাইকারি ও খুচরা বিক্রয়","পাইকারি বিক্রেতা উৎপাদনকারীর কাছ থেকে বেশি পরিমাণে কিনে খুচরা বিক্রেতাকে বিক্রি করে। খুচরা বিক্রেতা সরাসরি চূড়ান্ত ভোক্তাকে বিক্রি করে — দোকান, সুপারশপ, অনলাইন শপ এর উদাহরণ। খুচরা বিক্রেতা ভোক্তার কাছাকাছি থাকে বলে তাদের মতামত উৎপাদনকারীর জন্য গুরুত্বপূর্ণ তথ্য।"},
    {"বণ্টন প্রণালি","বণ্টনের তীব্রতা","তিন ধরনের: নিবিড় বণ্টন (যত বেশি দোকানে সম্ভব — সাবান, পানীয়), নির্বাচিত বণ্টন (কিছু নির্দিষ্ট দোকানে — পোশাক, ইলেকট্রনিক্স) ও একচেটিয়া বণ্টন (একটি এলাকায় একজনই বিক্রেতা — দামি গাড়ি, বিলাসবহুল ব্র্যান্ড)। পণ্যের ধরন ও ভোক্তার কেনাকাটার অভ্যাস অনুযায়ী তীব্রতা বাছতে হয়।"},
    {"বণ্টন প্রণালি","সরবরাহ শৃঙ্খল ও লজিস্টিকস","কাঁচামাল সংগ্রহ থেকে ভোক্তার হাতে পৌঁছানো পর্যন্ত পুরো প্রক্রিয়াই সরবরাহ শৃঙ্খল (supply chain)। লজিস্টিকসের কাজ: পরিবহন, গুদামজাতকরণ, মজুত নিয়ন্ত্রণ ও অর্ডার প্রক্রিয়াকরণ। দক্ষ লজিস্টিকসে খরচ কমে, পণ্য সময়মতো পৌঁছায় ও ভোক্তার সন্তুষ্টি বাড়ে — ই-কমার্সে এটি বিশেষ গুরুত্বপূর্ণ।"},
    {"প্রসার ও প্রচার","প্রসার মিশ্রণ","প্রসারের প্রধান উপায়: বিজ্ঞাপন (অর্থের বিনিময়ে গণমাধ্যমে প্রচার), ব্যক্তিগত বিক্রয় (বিক্রয়কর্মীর সরাসরি উপস্থাপন), বিক্রয় প্রসার (স্বল্পমেয়াদি প্রণোদনা — ছাড়, উপহার, কুপন), জনসংযোগ (ভালো ভাবমূর্তি গড়া) ও প্রত্যক্ষ বিপণন (ইমেইল, SMS, সোশ্যাল মিডিয়া)। লক্ষ্য অনুযায়ী এগুলোর মিশ্রণ ঠিক করা হয়।"},
    {"প্রসার ও প্রচার","বিজ্ঞাপনের কাজ ও মাধ্যম","বিজ্ঞাপনের কাজ: তথ্য জানানো, প্ররোচিত করা ও মনে করিয়ে দেওয়া। মাধ্যম: টেলিভিশন, সংবাদপত্র, রেডিও, বিলবোর্ড ও ডিজিটাল (ফেসবুক, ইউটিউব)। মাধ্যম বাছতে লক্ষ্য ভোক্তা, খরচ ও পৌঁছানোর পরিধি বিবেচনা করতে হয়। বিভ্রান্তিকর বা অতিরঞ্জিত বিজ্ঞাপন আইনত ও নৈতিকভাবে অনুচিত।"},
    {"প্রসার ও প্রচার","ব্যক্তিগত বিক্রয়","বিক্রয়কর্মী ভোক্তার সঙ্গে মুখোমুখি কথা বলে পণ্য উপস্থাপন ও বিক্রি করাই ব্যক্তিগত বিক্রয়। ধাপ: সম্ভাব্য ক্রেতা খোঁজা, প্রস্তুতি, উপস্থাপন, আপত্তি মোকাবিলা, বিক্রি সম্পন্ন ও বিক্রয়োত্তর অনুসরণ। দামি ও জটিল পণ্যে (গাড়ি, বীমা, যন্ত্রপাতি) এটি সবচেয়ে কার্যকর, তবে খরচ তুলনামূলক বেশি।"},
    {"প্রসার ও প্রচার","ডিজিটাল ও সোশ্যাল মিডিয়া বিপণন","ইন্টারনেটভিত্তিক বিপণনই ডিজিটাল বিপণন — ফেসবুক পেজ, ইউটিউব, ওয়েবসাইট, ইমেইল ও সার্চ ইঞ্জিন এর মাধ্যম। সুবিধা: কম খরচে নির্দিষ্ট ভোক্তার কাছে পৌঁছানো, ফলাফল মাপা যায়, দ্বিমুখী যোগাযোগ। বাংলাদেশে মোবাইল ইন্টারনেটের প্রসারে ছোট ব্যবসায়ও ফেসবুক পেজ দিয়ে সারা দেশে বিক্রি করছে।"},
    {"ভোক্তা আচরণ ও বাজার","ভোক্তা ক্রয় সিদ্ধান্তের ধাপ","ক্রয়ের পাঁচ ধাপ: প্রয়োজন অনুভব, তথ্য অনুসন্ধান, বিকল্প মূল্যায়ন, ক্রয় সিদ্ধান্ত ও ক্রয়োত্তর আচরণ। ক্রয়ের পর সন্তুষ্ট হলে আবার কেনে ও অন্যকে বলে; অসন্তুষ্ট হলে অভিযোগ করে বা ব্র্যান্ড বদলে ফেলে। দামি পণ্যে ধাপগুলো দীর্ঘ হয়, দৈনন্দিন পণ্যে প্রায় অভ্যাসবশত কেনা হয়।"},
    {"ভোক্তা আচরণ ও বাজার","ক্রয় আচরণে প্রভাব বিস্তারকারী বিষয়","চার ধরনের বিষয় প্রভাব ফেলে: সাংস্কৃতিক (সংস্কৃতি, ধর্ম, সামাজিক শ্রেণি), সামাজিক (পরিবার, বন্ধু, মতামত নেতা), ব্যক্তিগত (বয়স, পেশা, আয়, জীবনধারা) ও মনস্তাত্ত্বিক (প্রেরণা, ধারণা, শিখন, মনোভাব)। বিপণনকারী এগুলো বুঝে পণ্য ও প্রচার সাজায়।"},
    {"ভোক্তা আচরণ ও বাজার","বাজার বিভাজন","সমগ্র বাজারকে সমধর্মী ছোট ছোট দলে ভাগ করাই বাজার বিভাজন। ভিত্তি: ভৌগোলিক (এলাকা, শহর-গ্রাম), জনসংখ্যাগত (বয়স, লিঙ্গ, আয়, পেশা), মনস্তাত্ত্বিক (জীবনধারা, ব্যক্তিত্ব) ও আচরণগত (ব্যবহারের হার, ব্র্যান্ড আনুগত্য)। বিভাজনের পর লক্ষ্য বাজার বেছে সেখানে অবস্থান (positioning) ঠিক করা হয়।"},
    {"ভোক্তা আচরণ ও বাজার","বিপণন গবেষণা ও নৈতিকতা","বিপণন গবেষণায় তথ্য সংগ্রহ ও বিশ্লেষণ করে সিদ্ধান্ত নেওয়া হয় — জরিপ, সাক্ষাৎকার, পর্যবেক্ষণ এর পদ্ধতি। বিপণনে নৈতিকতা জরুরি: ভেজাল, ওজনে কম দেওয়া, মিথ্যা বিজ্ঞাপন ও অতিরিক্ত দাম অন্যায়। ভোক্তা অধিকার সংরক্ষণ আইন, ২০০৯ অনুযায়ী প্রতারিত ভোক্তা অভিযোগ করে প্রতিকার পেতে পারে।"}
  };
  String mktCat="সব", mktQuery=""; boolean mktAnswer=false; int mktQuiz=-1;
  void showMarketing(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  📣 বিপণন",22,NAVY,true));
    root.addView(tv("বিপণন মিশ্রণ, পণ্যের জীবনচক্র, মূল্য, বণ্টন, প্রচার ও ভোক্তা আচরণের মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 4P, ব্র্যান্ড, ছাড়, বিজ্ঞাপন, ভোক্তা… খুঁজুন");
    search.setText(mktQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){mktQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showMarketing());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:MARKETING)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(mktCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(mktCat)?grad(0xFF9D174D,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{mktCat=c;showMarketing();});}
    LinearLayout q=col();q.setBackground(grad(0xFF9D174D,0xFF500724,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(mktQuiz>=0){String[] g=MARKETING[mktQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(mktAnswer)q.addView(tv(g[2],14,0xFFFEF3C7,false),lp(-1,-2,8));
      Button ans=btn(mktAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF9D174D);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{mktAnswer=!mktAnswer;showMarketing();});}
    Button rnd=btn(mktQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF9D174D);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{mktQuiz=new Random().nextInt(MARKETING.length);mktAnswer=false;showMarketing();});
    int shown=0;
    for(String[] g:MARKETING){
      if(!mktCat.equals("সব")&&!g[0].equals(mktCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:mktQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF9D174D,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","বিপণন");
        n.put("subject","বিপণন");n.put("topic",g[0]);n.put("title","📣 "+g[1]);
        n.put("body",g[2]);n.put("tags","বিপণন,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF9D174D);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("marketing",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("marketing",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — বিস্তারিত ও উদাহরণের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v5.8.0: মনোবিজ্ঞান quick revision ----------
  static final String[][] PSYCHOLOGY={
    {"মনোবিজ্ঞানের ভিত্তি", "মনোবিজ্ঞান কাকে বলে", "মনোবিজ্ঞান হলো মানুষ ও অন্যান্য প্রাণীর আচরণ এবং মানসিক প্রক্রিয়ার বৈজ্ঞানিক অধ্যয়ন। এর লক্ষ্য আচরণ বর্ণনা, ব্যাখ্যা, পূর্বাভাস ও প্রয়োজনে নিয়ন্ত্রণ বা পরিবর্তনে সাহায্য করা। শুধু মন পড়া নয় — পর্যবেক্ষণ, পরীক্ষা ও তথ্যের ভিত্তিতে সিদ্ধান্ত নেওয়াই মনোবিজ্ঞানের বৈশিষ্ট্য।"},
    {"মনোবিজ্ঞানের ভিত্তি", "মনোবিজ্ঞানের প্রধান শাখা", "পরীক্ষামূলক, বিকাশমূলক, ব্যক্তিত্ব, সামাজিক, শিক্ষা, শিল্প-সাংগঠনিক, ক্লিনিক্যাল ও কাউন্সেলিং মনোবিজ্ঞান প্রধান শাখা। ক্লিনিক্যাল মনোবিজ্ঞানী মানসিক সমস্যার মূল্যায়ন ও মনোচিকিৎসায় কাজ করেন; মনোরোগ বিশেষজ্ঞ চিকিৎসক হিসেবে ওষুধও দিতে পারেন।"},
    {"মনোবিজ্ঞানের ভিত্তি", "গবেষণা পদ্ধতি", "বর্ণনামূলক পদ্ধতিতে পর্যবেক্ষণ, জরিপ ও কেস স্টাডি থাকে। সহসম্বন্ধ গবেষণায় দুটি চলকের সম্পর্ক দেখা হয়, কিন্তু সম্পর্ক থাকলেই কারণ প্রমাণ হয় না। পরীক্ষণে স্বাধীন চলক বদলে নির্ভরশীল চলকের প্রভাব মাপা হয়; নিয়ন্ত্রণ দল ও এলোমেলো বণ্টন কারণ-ফল বুঝতে সাহায্য করে।"},
    {"মনোবিজ্ঞানের ভিত্তি", "গবেষণার নৈতিকতা", "অংশগ্রহণকারীর অবহিত সম্মতি, গোপনীয়তা, ক্ষতি থেকে সুরক্ষা ও মাঝপথে সরে যাওয়ার অধিকার নিশ্চিত করতে হয়। প্রতারণা ব্যবহার হলে পরে প্রকৃত উদ্দেশ্য জানাতে হয়। মানুষ বা প্রাণী—কারও ওপর অপ্রয়োজনীয় কষ্ট দেওয়া যায় না।"},
    {"মস্তিষ্ক ও আচরণ", "নিউরন ও স্নায়ুসংকেত", "নিউরন স্নায়ুতন্ত্রের মৌলিক একক। ডেনড্রাইট সংকেত গ্রহণ করে, কোষদেহ প্রক্রিয়া করে এবং অ্যাক্সন দিয়ে সংকেত এগিয়ে যায়। দুই নিউরনের সংযোগস্থল সিন্যাপসে নিউরোট্রান্সমিটার রাসায়নিক বার্তা পৌঁছে দেয়; ডোপামিন, সেরোটোনিন ও অ্যাসিটাইলকোলিন এর উদাহরণ।"},
    {"মস্তিষ্ক ও আচরণ", "মস্তিষ্কের প্রধান অংশ", "সেরিব্রাম চিন্তা, স্মৃতি, ভাষা ও সচেতন কাজের কেন্দ্র। সেরিবেলাম ভারসাম্য ও সূক্ষ্ম নড়াচড়া সমন্বয় করে। ব্রেনস্টেম শ্বাস, হৃৎস্পন্দনসহ মৌলিক কাজ নিয়ন্ত্রণে ভূমিকা রাখে। লিম্বিক ব্যবস্থা আবেগ ও স্মৃতির সঙ্গে, হাইপোথ্যালামাস ক্ষুধা-তৃষ্ণা ও দেহের ভারসাম্যের সঙ্গে যুক্ত।"},
    {"মস্তিষ্ক ও আচরণ", "স্নায়ু ও অন্তঃক্ষরা তন্ত্র", "কেন্দ্রীয় স্নায়ুতন্ত্রে মস্তিষ্ক ও সুষুম্নাকাণ্ড থাকে; প্রান্তীয় তন্ত্র দেহের বাকি অংশে বার্তা পৌঁছায়। সহানুভূতিশীল তন্ত্র বিপদে দেহকে সক্রিয় করে, প্যারাসিমপ্যাথেটিক তন্ত্র শান্ত অবস্থায় ফেরাতে সাহায্য করে। অন্তঃক্ষরা গ্রন্থির হরমোন রক্তের মাধ্যমে ধীর কিন্তু দীর্ঘস্থায়ী প্রভাব ফেলে।"},
    {"মস্তিষ্ক ও আচরণ", "সংবেদন ও প্রত্যক্ষণ", "সংবেদন হলো ইন্দ্রিয় দিয়ে উদ্দীপকের প্রাথমিক তথ্য পাওয়া; প্রত্যক্ষণ হলো মস্তিষ্কের সেই তথ্য সাজিয়ে অর্থ দেওয়া। একই উদ্দীপক অভিজ্ঞতা, প্রত্যাশা ও প্রসঙ্গ অনুযায়ী ভিন্নভাবে প্রত্যক্ষ হতে পারে। গেস্টাল্ট নীতি বলে, আমরা অংশগুলোকে আলাদা না দেখে অর্থপূর্ণ সমগ্র হিসেবে দেখি।"},
    {"শিখন ও স্মৃতি", "শাস্ত্রীয় অনুবর্তন", "প্যাভলভের পরীক্ষায় খাবারের সঙ্গে ঘণ্টা বারবার জুড়ে দেওয়ায় পরে শুধু ঘণ্টা শুনেই কুকুরের লালা ঝরেছিল। এখানে নিরপেক্ষ উদ্দীপক অনুবর্তিত উদ্দীপকে পরিণত হয়। বিলুপ্তি ঘটে যখন অনুবর্তিত উদ্দীপক বারবার পুরস্কার ছাড়া আসে; সাধারণীকরণে কাছাকাছি উদ্দীপকেও একই প্রতিক্রিয়া হয়।"},
    {"শিখন ও স্মৃতি", "ক্রিয়ামূলক অনুবর্তন", "স্কিনারের মতে আচরণের পরিণতি ভবিষ্যতে সেই আচরণের সম্ভাবনা বদলে দেয়। ইতিবাচক বলবর্ধন পছন্দের কিছু যোগ করে, নেতিবাচক বলবর্ধন অপছন্দের কিছু সরিয়ে আচরণ বাড়ায়। শাস্তি আচরণ কমাতে চায়, তবে বলবর্ধন সাধারণত শেখানোর বেশি কার্যকর উপায়।"},
    {"শিখন ও স্মৃতি", "পর্যবেক্ষণমূলক শিখন", "অন্যের আচরণ ও তার ফল দেখে শেখাই পর্যবেক্ষণমূলক বা সামাজিক শিখন। বান্দুরার বোবো ডল পরীক্ষা দেখায় শিশুরা আগ্রাসী আচরণ অনুকরণ করতে পারে। মনোযোগ, স্মরণ, পুনরুৎপাদন ও প্রেষণা—এই চার ধাপ অনুকরণে গুরুত্বপূর্ণ।"},
    {"শিখন ও স্মৃতি", "স্মৃতির ধাপ ও বিস্মৃতি", "স্মৃতির তিন ধাপ: সাংকেতিকরণ, সংরক্ষণ ও পুনরুদ্ধার। সংবেদনশীল স্মৃতি খুব ক্ষণস্থায়ী, স্বল্পমেয়াদি বা কার্যকরী স্মৃতি সীমিত, দীর্ঘমেয়াদি স্মৃতির ধারণক্ষমতা অনেক বড়। পুনরাবৃত্তি, অর্থপূর্ণ সংযোগ ও নিজেকে পরীক্ষা করা মনে রাখতে সাহায্য করে; হস্তক্ষেপ ও পুনরুদ্ধার-সংকেতের অভাব বিস্মৃতি বাড়ায়।"},
    {"বুদ্ধি ও ব্যক্তিত্ব", "বুদ্ধি ও IQ", "বুদ্ধি হলো শেখা, যুক্তি করা, সমস্যা সমাধান ও নতুন পরিস্থিতিতে খাপ খাওয়ানোর ক্ষমতা। IQ পরীক্ষা নির্দিষ্ট বয়সদলের তুলনায় ফল দেখায়; গড় সাধারণত 100 ধরা হয়। IQ একমাত্র মাপ নয়—সংস্কৃতি, শিক্ষা, ভাষা ও পরীক্ষার পরিবেশ ফলকে প্রভাবিত করতে পারে।"},
    {"বুদ্ধি ও ব্যক্তিত্ব", "বুদ্ধির তত্ত্ব", "স্পিয়ারম্যান সাধারণ বুদ্ধি বা g-এর কথা বলেন। গার্ডনারের বহুমুখী বুদ্ধি তত্ত্বে ভাষাগত, যুক্তি-গাণিতিক, স্থানিক, সংগীত, দৈহিক, আন্তঃব্যক্তিক ও অন্তর্ব্যক্তিকসহ নানা ধরনের ক্ষমতার কথা আছে। স্টার্নবার্গ বিশ্লেষণী, সৃজনশীল ও ব্যবহারিক বুদ্ধিকে আলাদা করেন।"},
    {"বুদ্ধি ও ব্যক্তিত্ব", "ব্যক্তিত্ব ও পঞ্চমুখী মডেল", "ব্যক্তিত্ব হলো চিন্তা, অনুভূতি ও আচরণের তুলনামূলক স্থায়ী ধরন। Big Five মডেলের পাঁচ বৈশিষ্ট্য: উন্মুক্ততা, বিবেকবানতা, বহির্মুখিতা, সহমতিতা ও স্নায়বিক অস্থিরতা। মানুষ একটিমাত্র ধরনে আটকে থাকে না—প্রতিটি বৈশিষ্ট্যে মাত্রা ভিন্ন হতে পারে।"},
    {"বুদ্ধি ও ব্যক্তিত্ব", "ব্যক্তিত্ব মূল্যায়ন", "প্রশ্নাবলি, সাক্ষাৎকার, পর্যবেক্ষণ ও প্রজেক্টিভ পরীক্ষা দিয়ে ব্যক্তিত্ব মূল্যায়ন করা হয়। ভালো পরীক্ষার নির্ভরযোগ্যতা ও বৈধতা থাকতে হয়—অর্থাৎ ফল স্থির হবে এবং যা মাপার কথা তাই মাপবে। একটি মাত্র পরীক্ষার ফল দিয়ে মানুষকে চূড়ান্তভাবে বিচার করা ঠিক নয়।"},
    {"প্রেষণা ও আবেগ", "প্রেষণা কাকে বলে", "প্রেষণা হলো আচরণ শুরু, পরিচালিত ও টিকিয়ে রাখার ভেতরের প্রক্রিয়া। জৈবিক চাহিদা, লক্ষ্য, প্রত্যাশা ও পুরস্কার প্রেষণাকে প্রভাবিত করে। অভ্যন্তরীণ প্রেষণা আগ্রহ থেকে আসে; বাহ্যিক প্রেষণা নম্বর, টাকা বা প্রশংসার মতো বাইরের ফলের ওপর নির্ভর করে।"},
    {"প্রেষণা ও আবেগ", "ম্যাসলোর চাহিদার স্তর", "ম্যাসলোর মতে চাহিদার স্তর নিচ থেকে ওপরে: শারীরবৃত্তীয়, নিরাপত্তা, ভালোবাসা ও অন্তর্ভুক্তি, সম্মান এবং আত্ম-বাস্তবায়ন। নিচের মৌলিক চাহিদা গুরুতরভাবে অপূর্ণ থাকলে ওপরের লক্ষ্যে মনোযোগ কঠিন হয়, তবে সব মানুষের ক্ষেত্রে ধাপ সবসময় একই ক্রমে কাজ করে না।"},
    {"প্রেষণা ও আবেগ", "আবেগের উপাদান", "আবেগে শারীরিক উত্তেজনা, মানসিক মূল্যায়ন ও প্রকাশভঙ্গি একসঙ্গে থাকে। জেমস-ল্যাং তত্ত্বে শারীরিক প্রতিক্রিয়া থেকে আবেগের অনুভূতি আসে; ক্যানন-বার্ড তত্ত্বে শারীরিক প্রতিক্রিয়া ও অনুভূতি একসঙ্গে ঘটে। শ্যাখটার-সিঙ্গার তত্ত্বে উত্তেজনার ব্যাখ্যা বা লেবেল আবেগ নির্ধারণে গুরুত্বপূর্ণ।"},
    {"প্রেষণা ও আবেগ", "মানসিক চাপ ও মোকাবিলা", "চাপ তৈরি হয় যখন পরিস্থিতির দাবি নিজের সামর্থ্যের চেয়ে বেশি মনে হয়। সমস্যাকেন্দ্রিক মোকাবিলায় কারণ বদলানোর চেষ্টা করা হয়; আবেগকেন্দ্রিক মোকাবিলায় অনুভূতি সামলানো হয়। ঘুম, ব্যায়াম, পরিকল্পনা ও বিশ্বস্ত মানুষের সহায়তা চাপ কমাতে সাহায্য করে; দীর্ঘস্থায়ী চাপ শরীর ও মন দুটোকেই ক্ষতিগ্রস্ত করতে পারে।"},
    {"বিকাশ ও মানসিক স্বাস্থ্য", "মানব বিকাশের ধাপ", "বিকাশ শৈশব, বাল্যকাল, কৈশোর, প্রাপ্তবয়স্কতা ও বার্ধক্যজুড়ে চলতে থাকে। পিয়াজের জ্ঞানীয় বিকাশের ধাপ: সংবেদন-চালক, প্রাক-ক্রিয়ামূলক, মূর্ত ক্রিয়ামূলক ও আনুষ্ঠানিক ক্রিয়ামূলক। এরিকসনের মতে প্রতিটি বয়সে আলাদা মনোসামাজিক সংকট মোকাবিলা করতে হয়।"},
    {"বিকাশ ও মানসিক স্বাস্থ্য", "কৈশোরের বিকাশ", "কৈশোরে দৈহিক পরিবর্তন, বিমূর্ত চিন্তা, পরিচয় গঠন ও সমবয়সীদের প্রভাব বাড়ে। স্বাধীনতা চাওয়া স্বাভাবিক, তবে ঝুঁকিপূর্ণ আচরণও বাড়তে পারে। পরিবার ও শিক্ষকের সহায়ক যোগাযোগ, ঘুম ও পড়ার ভারসাম্য এবং নিরাপদ বন্ধুত্ব সুস্থ বিকাশে সাহায্য করে।"},
    {"বিকাশ ও মানসিক স্বাস্থ্য", "মানসিক স্বাস্থ্য ও ব্যাধি", "মানসিক স্বাস্থ্য মানে শুধু রোগ না থাকা নয়; চিন্তা, অনুভূতি, সম্পর্ক ও দৈনন্দিন কাজ সামলাতে পারা। উদ্বেগ, বিষণ্ণতা বা অন্য সমস্যা দীর্ঘদিন ধরে পড়াশোনা, ঘুম ও কাজে বাধা দিলে পেশাদার মূল্যায়ন দরকার। লক্ষণ দেখে নিজে রোগ নির্ণয় করা ঠিক নয়।"},
    {"বিকাশ ও মানসিক স্বাস্থ্য", "কাউন্সেলিং ও সাহায্য নেওয়া", "কাউন্সেলিংয়ে প্রশিক্ষিত ব্যক্তি মনোযোগ দিয়ে শোনেন, সমস্যা বুঝতে ও মোকাবিলার দক্ষতা গড়তে সাহায্য করেন। সাহায্য নেওয়া দুর্বলতা নয়। নিজের বা অন্যের ক্ষতির তাৎক্ষণিক ঝুঁকি থাকলে বিশ্বস্ত প্রাপ্তবয়স্ক, জরুরি সেবা বা নিকটস্থ হাসপাতালের সাহায্য নিতে হয়।"}
  };
  String psyCat="সব", psyQuery=""; boolean psyAnswer=false; int psyQuiz=-1;
  void showPsychology(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🧩 মনোবিজ্ঞান",22,NAVY,true));
    root.addView(tv("মস্তিষ্ক ও আচরণ, শিখন, স্মৃতি, বুদ্ধি, ব্যক্তিত্ব, প্রেষণা ও মানসিক স্বাস্থ্যের মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 স্মৃতি, শিখন, IQ, আবেগ, চাপ… খুঁজুন");
    search.setText(psyQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){psyQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showPsychology());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:PSYCHOLOGY)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(psyCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(psyCat)?grad(0xFF7E22CE,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{psyCat=c;showPsychology();});}
    LinearLayout q=col();q.setBackground(grad(0xFF7E22CE,0xFF3B0764,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(psyQuiz>=0){String[] g=PSYCHOLOGY[psyQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(psyAnswer)q.addView(tv(g[2],14,0xFFFEF3C7,false),lp(-1,-2,8));
      Button ans=btn(psyAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF7E22CE);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{psyAnswer=!psyAnswer;showPsychology();});}
    Button rnd=btn(psyQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF7E22CE);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{psyQuiz=new Random().nextInt(PSYCHOLOGY.length);psyAnswer=false;showPsychology();});
    int shown=0;
    for(String[] g:PSYCHOLOGY){
      if(!psyCat.equals("সব")&&!g[0].equals(psyCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:psyQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF7E22CE,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","মনোবিজ্ঞান");
        n.put("subject","মনোবিজ্ঞান");n.put("topic",g[0]);n.put("title","🧩 "+g[1]);
        n.put("body",g[2]);n.put("tags","মনোবিজ্ঞান,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF7E22CE);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("psychology",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("psychology",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — বিস্তারিতের জন্য বোর্ড বই মিলিয়ে নাও; মানসিক সমস্যায় নিজে রোগ নির্ণয় না করে পেশাদার সাহায্য নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }


  // ---------- v5.9.0: সমাজবিজ্ঞান quick revision ----------
  static final String[][] SOCIOLOGY={
    {"সমাজবিজ্ঞানের ভিত্তি", "সমাজবিজ্ঞান কাকে বলে", "সমাজবিজ্ঞান হলো সমাজ, সামাজিক সম্পর্ক, প্রতিষ্ঠান ও মানুষের দলবদ্ধ আচরণের বৈজ্ঞানিক অধ্যয়ন। এটি ব্যক্তিকে শুধু একা না দেখে পরিবার, শিক্ষা, ধর্ম, অর্থনীতি ও রাষ্ট্রের সঙ্গে তার সম্পর্ক বুঝতে চেষ্টা করে। অগাস্ট কোঁতকে সমাজবিজ্ঞানের জনক বলা হয়।"},
    {"সমাজবিজ্ঞানের ভিত্তি", "সমাজ ও সম্প্রদায়", "সমাজ হলো পারস্পরিক সম্পর্ক ও প্রতিষ্ঠান দিয়ে গড়া বৃহৎ সামাজিক ব্যবস্থা। সম্প্রদায় তুলনামূলক ছোট, যেখানে সদস্যদের মধ্যে ঘনিষ্ঠ পরিচয় ও যৌথ জীবনের অনুভূতি থাকে। গ্রাম সম্প্রদায়ের উদাহরণ হতে পারে, আর সমাজ তার চেয়ে অনেক বিস্তৃত।"},
    {"সমাজবিজ্ঞানের ভিত্তি", "সামাজিক প্রতিষ্ঠান", "পরিবার, শিক্ষা, ধর্ম, অর্থনীতি ও রাষ্ট্র প্রধান সামাজিক প্রতিষ্ঠান। প্রতিটি প্রতিষ্ঠান সমাজের নির্দিষ্ট প্রয়োজন মেটায় এবং মানুষের আচরণের নিয়ম তৈরি করে। প্রতিষ্ঠানগুলো পরস্পরের ওপর প্রভাব ফেলে; যেমন শিক্ষা অর্থনৈতিক সুযোগ ও সামাজিক মর্যাদা বদলাতে পারে।"},
    {"সমাজবিজ্ঞানের ভিত্তি", "গবেষণা পদ্ধতি", "সমাজবিজ্ঞানে জরিপ, সাক্ষাৎকার, পর্যবেক্ষণ, কেস স্টাডি ও পরিসংখ্যান বিশ্লেষণ ব্যবহার হয়। নমুনা প্রতিনিধিত্বমূলক না হলে ফল পুরো জনগোষ্ঠীর ক্ষেত্রে প্রয়োগ করা যায় না। গবেষকের নিজের পক্ষপাত কমাতে প্রশ্ন ও তথ্য সংগ্রহে নিরপেক্ষতা জরুরি।"},
    {"সংস্কৃতি ও সামাজিকীকরণ", "সংস্কৃতি কাকে বলে", "সংস্কৃতি হলো একটি সমাজের মানুষের শেখা জ্ঞান, বিশ্বাস, মূল্যবোধ, রীতিনীতি, ভাষা, শিল্প ও জীবনযাপনের ধরনের সমষ্টি। বস্তুগত সংস্কৃতিতে ঘরবাড়ি, পোশাক ও প্রযুক্তি থাকে; অবস্তুগত সংস্কৃতিতে থাকে ধারণা, মূল্যবোধ ও আচরণের নিয়ম।"},
    {"সংস্কৃতি ও সামাজিকীকরণ", "মূল্যবোধ, রীতিনীতি ও আইন", "মূল্যবোধ বলে কোনটা ভালো বা কাম্য; রীতিনীতি দৈনন্দিন আচরণের প্রত্যাশিত ধরন। লোকাচার ভাঙলে সাধারণত হালকা সামাজিক প্রতিক্রিয়া হয়, কিন্তু নৈতিক বিধি বা আইন ভাঙলে গুরুতর শাস্তি হতে পারে। আইন রাষ্ট্রের আনুষ্ঠানিকভাবে বলবৎ করা নিয়ম।"},
    {"সংস্কৃতি ও সামাজিকীকরণ", "সামাজিকীকরণ", "জন্ম থেকে মানুষ যে প্রক্রিয়ায় সমাজের ভাষা, মূল্যবোধ ও আচরণ শেখে তাকে সামাজিকীকরণ বলে। পরিবার প্রথম ও সবচেয়ে গুরুত্বপূর্ণ মাধ্যম; পরে শিক্ষাপ্রতিষ্ঠান, বন্ধুদল, ধর্ম, কর্মক্ষেত্র ও গণমাধ্যম ভূমিকা রাখে। এটি সারাজীবন চলতে থাকে।"},
    {"সংস্কৃতি ও সামাজিকীকরণ", "সংস্কৃতায়ন ও সাংস্কৃতিক বিস্তার", "এক সংস্কৃতির উপাদান অন্য সমাজে ছড়িয়ে পড়া সাংস্কৃতিক বিস্তার। ভিন্ন সংস্কৃতির সংস্পর্শে এসে মানুষের জীবনধারা বদলানো সংস্কৃতায়ন। প্রযুক্তি দ্রুত ছড়ালেও মূল্যবোধ ও অভ্যাস বদলাতে সময় লাগতে পারে, ফলে সাংস্কৃতিক ব্যবধান তৈরি হয়।"},
    {"পরিবার ও আত্মীয়তা", "পরিবারের ধরন", "একক পরিবারে সাধারণত স্বামী-স্ত্রী ও সন্তান থাকে। যৌথ পরিবারে একাধিক প্রজন্ম বা বিবাহিত সন্তান একসঙ্গে বাস করে। শহরায়ণ, চাকরি ও শিক্ষার কারণে বাংলাদেশেও একক পরিবারের প্রবণতা বেড়েছে, যদিও আত্মীয়তার বন্ধন এখনো গুরুত্বপূর্ণ।"},
    {"পরিবার ও আত্মীয়তা", "পরিবারের কার্যাবলি", "পরিবার সন্তান জন্ম ও লালন, সামাজিকীকরণ, অর্থনৈতিক সহযোগিতা, আবেগিক নিরাপত্তা এবং মর্যাদা প্রদানে ভূমিকা রাখে। আধুনিক সমাজে শিক্ষা ও সেবার কিছু কাজ বিদ্যালয়, হাসপাতাল ও রাষ্ট্র নিলেও পরিবারের আবেগিক ভূমিকা কমেনি।"},
    {"পরিবার ও আত্মীয়তা", "বিবাহ ও আত্মীয়তা", "বিবাহ সামাজিক ও আইনগতভাবে স্বীকৃত সম্পর্ক, যা নতুন পরিবার ও আত্মীয়তার বন্ধন তৈরি করে। রক্তের সম্পর্কে গড়া আত্মীয়তা জন্মসূত্রে, আর বিবাহসূত্রে আত্মীয়তা বৈবাহিক সম্পর্ক থেকে হয়। বংশধারা পিতৃসূত্রীয়, মাতৃসূত্রীয় বা উভয়সূত্রীয় হতে পারে।"},
    {"পরিবার ও আত্মীয়তা", "নারী ও পরিবার", "শিক্ষা, কর্মসংস্থান ও আইনি অধিকার নারীর পারিবারিক ও সামাজিক অবস্থান বদলেছে। তবু গৃহকাজের অসম বণ্টন, বাল্যবিবাহ, যৌতুক ও সহিংসতা অনেক ক্ষেত্রে সমস্যা হিসেবে রয়ে গেছে। নারীর ক্ষমতায়ন পরিবার ও সমাজ দুটোর উন্নয়নেই গুরুত্বপূর্ণ।"},
    {"স্তরবিন্যাস ও ক্ষমতা", "সামাজিক স্তরবিন্যাস", "সমাজে সম্পদ, ক্ষমতা ও মর্যাদার ভিত্তিতে মানুষের স্তরে স্তরে বিভক্ত হওয়াই সামাজিক স্তরবিন্যাস। এর প্রধান রূপ দাসপ্রথা, বর্ণপ্রথা, এস্টেট ও শ্রেণি। আধুনিক সমাজে শ্রেণি তুলনামূলক উন্মুক্ত, শিক্ষা ও পেশা বদলে অবস্থান পরিবর্তন সম্ভব।"},
    {"স্তরবিন্যাস ও ক্ষমতা", "শ্রেণি, মর্যাদা ও ক্ষমতা", "ম্যাক্স ওয়েবারের মতে স্তরবিন্যাসের তিন মাত্রা: অর্থনৈতিক শ্রেণি, সামাজিক মর্যাদা ও রাজনৈতিক ক্ষমতা। কার্ল মার্ক্স উৎপাদনের উপায়ের মালিকানা দিয়ে বুর্জোয়া ও সর্বহারা শ্রেণির দ্বন্দ্ব ব্যাখ্যা করেন। এক মাত্রায় এগিয়ে থাকলেই অন্য মাত্রায় এগিয়ে থাকা নিশ্চিত নয়।"},
    {"স্তরবিন্যাস ও ক্ষমতা", "সামাজিক গতিশীলতা", "এক সামাজিক অবস্থান থেকে অন্য অবস্থানে যাওয়া সামাজিক গতিশীলতা। ঊর্ধ্বমুখী গতিশীলতায় মর্যাদা বাড়ে, নিম্নমুখীতে কমে। শিক্ষা, পেশা, আয় ও বিবাহ গতিশীলতার মাধ্যম হতে পারে; প্রজন্মের মধ্যে বদল আন্তঃপ্রজন্ম, একই জীবনে বদল অন্তঃপ্রজন্ম গতিশীলতা।"},
    {"স্তরবিন্যাস ও ক্ষমতা", "দারিদ্র্য ও বৈষম্য", "মৌলিক চাহিদা মেটানোর সামর্থ্য না থাকা দারিদ্র্য; অন্যের তুলনায় পিছিয়ে থাকা আপেক্ষিক দারিদ্র্য। আয়, শিক্ষা, স্বাস্থ্য ও সুযোগের বৈষম্য সামাজিক অস্থিরতা বাড়াতে পারে। সামাজিক নিরাপত্তা, মানসম্মত শিক্ষা ও কর্মসংস্থান বৈষম্য কমানোর গুরুত্বপূর্ণ উপায়।"},
    {"বিচ্যুতি ও সামাজিক নিয়ন্ত্রণ", "বিচ্যুত আচরণ", "সমাজের গৃহীত নিয়ম ভাঙা আচরণকে বিচ্যুতি বলে; সব বিচ্যুতিই অপরাধ নয়, কারণ সব নিয়ম আইন নয়। কোন আচরণ বিচ্যুত বলে গণ্য হবে তা সমাজ, সময় ও প্রসঙ্গ অনুযায়ী বদলাতে পারে। অপরাধ হলো আইন ভঙ্গ করা আচরণ।"},
    {"বিচ্যুতি ও সামাজিক নিয়ন্ত্রণ", "লেবেলিং তত্ত্ব", "লেবেলিং তত্ত্ব বলে, সমাজ কাউকে অপরাধী বা বিচ্যুত বলে চিহ্নিত করলে সে সেই পরিচয় নিজের মধ্যে গ্রহণ করে আরও বিচ্যুত আচরণে জড়াতে পারে। তাই শাস্তির পাশাপাশি পুনর্বাসন ও সমাজে ফিরিয়ে আনার সুযোগ গুরুত্বপূর্ণ।"},
    {"বিচ্যুতি ও সামাজিক নিয়ন্ত্রণ", "সামাজিক নিয়ন্ত্রণ", "মানুষকে নিয়ম মেনে চলতে প্রভাবিত করার প্রক্রিয়া সামাজিক নিয়ন্ত্রণ। পরিবার, বন্ধু ও ধর্মের মাধ্যমে অনানুষ্ঠানিক নিয়ন্ত্রণ হয়; আইন, পুলিশ ও আদালতের মাধ্যমে আনুষ্ঠানিক নিয়ন্ত্রণ হয়। পুরস্কার ও শাস্তি—দুই ধরনের অনুমোদনই এতে কাজ করে।"},
    {"বিচ্যুতি ও সামাজিক নিয়ন্ত্রণ", "মাদক ও কিশোর অপরাধ", "মাদকাসক্তি ব্যক্তি, পরিবার ও সমাজের জন্য ক্ষতিকর; কৌতূহল, বন্ধুর চাপ ও হতাশা এর কারণ হতে পারে। কিশোর অপরাধে পরিবারিক অবহেলা, দারিদ্র্য ও খারাপ সঙ্গ ভূমিকা রাখতে পারে। প্রতিরোধে শিক্ষা, খেলাধুলা, কাউন্সেলিং ও আইন প্রয়োগ একসঙ্গে দরকার।"},
    {"সামাজিক পরিবর্তন ও বাংলাদেশ", "সামাজিক পরিবর্তনের কারণ", "প্রযুক্তি, শিক্ষা, অর্থনীতি, জনসংখ্যা, নগরায়ণ, রাজনীতি ও সাংস্কৃতিক সংস্পর্শ সামাজিক পরিবর্তনের প্রধান কারণ। পরিবর্তন ধীরে বা হঠাৎ হতে পারে এবং সব ক্ষেত্রে একই গতিতে হয় না। পরিবর্তন মানেই সবসময় উন্নতি নয়—এর ইতিবাচক ও নেতিবাচক দুই দিকই থাকতে পারে।"},
    {"সামাজিক পরিবর্তন ও বাংলাদেশ", "নগরায়ণ", "গ্রাম থেকে শহরে মানুষের স্থানান্তর ও শহুরে জীবনধারার বিস্তার নগরায়ণ। এটি কর্মসংস্থান ও সেবার সুযোগ বাড়ালেও বস্তি, যানজট, দূষণ ও আবাসন সংকট তৈরি করতে পারে। পরিকল্পিত নগর ব্যবস্থাপনা ছাড়া এসব সমস্যা বাড়ে।"},
    {"সামাজিক পরিবর্তন ও বাংলাদেশ", "বাংলাদেশের সমাজের পরিবর্তন", "স্বাধীনতার পর বাংলাদেশে শিক্ষা, নারীর কর্মসংস্থান, স্বাস্থ্যসেবা, যোগাযোগ ও প্রযুক্তির ব্যবহার বেড়েছে। একই সঙ্গে শহরায়ণ, প্রবাসী আয় ও ডিজিটাল মাধ্যম পরিবার ও সামাজিক সম্পর্কের ধরন বদলে দিচ্ছে। গ্রামীণ ঐতিহ্য ও আধুনিক জীবনধারা পাশাপাশি বিদ্যমান।"},
    {"সামাজিক পরিবর্তন ও বাংলাদেশ", "বিশ্বায়ন ও গণমাধ্যম", "বিশ্বায়নে দেশগুলোর অর্থনীতি, সংস্কৃতি ও তথ্যপ্রবাহ পরস্পর যুক্ত হয়ে পড়ে। সামাজিক যোগাযোগমাধ্যম মতপ্রকাশ ও শিক্ষার সুযোগ বাড়ালেও ভুয়া তথ্য, আসক্তি ও গোপনীয়তার ঝুঁকি তৈরি করে। তথ্য যাচাই ও দায়িত্বশীল ব্যবহার তাই জরুরি।"}
  };
  String socCat="সব", socQuery=""; boolean socAnswer=false; int socQuiz=-1;
  void showSociology(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  👥 সমাজবিজ্ঞান",22,NAVY,true));
    root.addView(tv("সমাজ, সংস্কৃতি, সামাজিকীকরণ, পরিবার, স্তরবিন্যাস, বিচ্যুতি ও সামাজিক পরিবর্তনের মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 সংস্কৃতি, পরিবার, শ্রেণি, নগরায়ণ… খুঁজুন");
    search.setText(socQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){socQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showSociology());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:SOCIOLOGY)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(socCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(socCat)?grad(0xFF9A3412,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{socCat=c;showSociology();});}
    LinearLayout q=col();q.setBackground(grad(0xFF9A3412,0xFF431407,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(socQuiz>=0){String[] g=SOCIOLOGY[socQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(socAnswer)q.addView(tv(g[2],14,0xFFFEF3C7,false),lp(-1,-2,8));
      Button ans=btn(socAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF9A3412);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{socAnswer=!socAnswer;showSociology();});}
    Button rnd=btn(socQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF9A3412);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{socQuiz=new Random().nextInt(SOCIOLOGY.length);socAnswer=false;showSociology();});
    int shown=0;
    for(String[] g:SOCIOLOGY){
      if(!socCat.equals("সব")&&!g[0].equals(socCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:socQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF9A3412,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","সমাজবিজ্ঞান");
        n.put("subject","সমাজবিজ্ঞান");n.put("topic",g[0]);n.put("title","👥 "+g[1]);
        n.put("body",g[2]);n.put("tags","সমাজবিজ্ঞান,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF9A3412);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("sociology",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("sociology",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — বিস্তারিত ও উদাহরণের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }


  // ---------- v6.0.0: ইসলাম শিক্ষা quick revision ----------
  static final String[][] ISLAM={
    {"ঈমান ও ইসলামের ভিত্তি", "ইসলাম ও ঈমান", "ইসলাম অর্থ আত্মসমর্পণ ও শান্তি। ঈমান হলো অন্তরে বিশ্বাস, মুখে স্বীকার এবং কাজে তার প্রকাশ। ঈমানের মূল বিষয়: আল্লাহ, ফেরেশতা, আসমানি কিতাব, নবী-রাসূল, আখিরাত এবং তাকদিরের ভালো-মন্দে বিশ্বাস।"},
    {"ঈমান ও ইসলামের ভিত্তি", "ইসলামের পাঁচ স্তম্ভ", "ইসলামের পাঁচটি ভিত্তি হলো কালিমা, নামাজ, জাকাত, রোজা ও হজ। কালিমা বিশ্বাসের ঘোষণা; নামাজ ও রোজা শারীরিক ইবাদত, জাকাত আর্থিক ইবাদত এবং হজ শারীরিক ও আর্থিক উভয় ধরনের ইবাদত।"},
    {"ঈমান ও ইসলামের ভিত্তি", "তাওহিদ ও শিরক", "তাওহিদ হলো আল্লাহকে এক ও অদ্বিতীয় হিসেবে বিশ্বাস করা এবং ইবাদত শুধু তাঁর জন্য করা। আল্লাহর সঙ্গে কাউকে শরিক করা শিরক। সূরা ইখলাসে আল্লাহর একত্ব ও অমুখাপেক্ষিতার কথা সংক্ষেপে বলা হয়েছে।"},
    {"ঈমান ও ইসলামের ভিত্তি", "রিসালাত ও আখিরাত", "রিসালাত হলো আল্লাহর পক্ষ থেকে নবী-রাসূলদের মাধ্যমে মানুষের কাছে হিদায়াত পৌঁছানো। আখিরাতে বিশ্বাসের মধ্যে মৃত্যু, কবর, পুনরুত্থান, হিসাব, জান্নাত ও জাহান্নাম রয়েছে। এই বিশ্বাস মানুষকে দায়িত্বশীল জীবনযাপনে উদ্বুদ্ধ করে।"},
    {"কুরআন ও হাদিস", "কুরআনের পরিচয়", "কুরআন আল্লাহর সর্বশেষ আসমানি কিতাব, যা হজরত মুহাম্মদ (সা.)-এর ওপর জিবরাইল (আ.)-এর মাধ্যমে ২৩ বছরে নাজিল হয়। এতে ১১৪টি সূরা আছে; মক্কায় নাজিল হওয়া সূরাকে মাক্কি ও মদিনায় নাজিল হওয়া সূরাকে মাদানি বলা হয়।"},
    {"কুরআন ও হাদিস", "ওহি ও প্রথম নাজিল", "হেরা গুহায় ধ্যানের সময় রাসূলুল্লাহ (সা.)-এর ওপর প্রথম ওহি নাজিল হয়। সূরা আলাকের প্রথম আয়াতগুলোতে পড়ার নির্দেশ ও কলমের মাধ্যমে শিক্ষার কথা আছে। ওহি হলো আল্লাহর পক্ষ থেকে নবীদের কাছে পাঠানো বার্তা।"},
    {"কুরআন ও হাদিস", "হাদিস ও সুন্নাহ", "রাসূলুল্লাহ (সা.)-এর কথা, কাজ ও অনুমোদনকে হাদিস বলা হয়; তাঁর জীবনপদ্ধতি সুন্নাহ। সহিহ বুখারি ও সহিহ মুসলিমসহ সিহাহ সিত্তাহ ছয়টি প্রসিদ্ধ হাদিসগ্রন্থ। হাদিস কুরআনের ব্যাখ্যা ও বাস্তব প্রয়োগ বুঝতে সাহায্য করে।"},
    {"কুরআন ও হাদিস", "কুরআন তিলাওয়াতের আদব", "কুরআন তিলাওয়াতের আগে অজু করা, মনোযোগ দেওয়া এবং শুদ্ধ উচ্চারণে ধীরে পড়া উত্তম। তাজবিদ হলো কুরআনের অক্ষর ও শব্দ সঠিকভাবে উচ্চারণের নিয়ম। অর্থ বুঝে পড়লে শিক্ষা জীবনে প্রয়োগ করা সহজ হয়।"},
    {"ইবাদত", "নামাজ", "প্রাপ্তবয়স্ক মুসলমানের ওপর প্রতিদিন পাঁচ ওয়াক্ত নামাজ ফরজ: ফজর, জোহর, আসর, মাগরিব ও এশা। নামাজের আগে অজু, পবিত্র পোশাক ও জায়গা, কিবলামুখী হওয়া এবং ওয়াক্ত হওয়া শর্ত। জামাতে নামাজ পড়লে পারস্পরিক সম্পর্ক ও শৃঙ্খলা বাড়ে।"},
    {"ইবাদত", "রোজা", "রমজান মাসে ফজর থেকে মাগরিব পর্যন্ত পানাহার ও রোজা ভঙ্গকারী কাজ থেকে বিরত থাকা রোজা। সেহরি ও ইফতার রোজার গুরুত্বপূর্ণ অংশ। রোজা আত্মসংযম, ধৈর্য ও দরিদ্রের কষ্ট অনুভব করতে শেখায়; অসুস্থ ও মুসাফিরের জন্য শরিয়তে ছাড়ের বিধান আছে।"},
    {"ইবাদত", "জাকাত", "নিসাব পরিমাণ সম্পদ এক বছর থাকলে নির্দিষ্ট হারে জাকাত দিতে হয়। সাধারণত নগদ অর্থ ও বাণিজ্যিক সম্পদের জাকাতের হার ২.৫ শতাংশ। জাকাতের খাত কুরআনে নির্দিষ্ট; এর উদ্দেশ্য সম্পদের পবিত্রতা ও দরিদ্রের অধিকার প্রতিষ্ঠা।"},
    {"ইবাদত", "হজ ও উমরা", "সামর্থ্যবান মুসলমানের জীবনে একবার হজ ফরজ। জিলহজ মাসে নির্দিষ্ট দিনে মক্কায় ইহরাম, আরাফাতে অবস্থান, তাওয়াফ, সায়ি ও অন্যান্য কাজ সম্পন্ন করতে হয়। উমরা বছরের যেকোনো সময় করা যায় এবং হজের তুলনায় এর কাজ কম।"},
    {"আখলাক ও সমাজ", "সত্যবাদিতা ও আমানত", "সত্য কথা বলা ও আমানত রক্ষা উত্তম আখলাকের অংশ। মিথ্যা, প্রতারণা ও খিয়ানত মানুষের আস্থা নষ্ট করে। রাসূলুল্লাহ (সা.) সত্যবাদিতা ও আমানতদারির জন্য ‘আল-আমিন’ উপাধি পেয়েছিলেন।"},
    {"আখলাক ও সমাজ", "পিতা-মাতা ও আত্মীয়ের অধিকার", "পিতা-মাতার সঙ্গে সদ্ব্যবহার, তাঁদের সেবা ও দোয়া করা সন্তানের দায়িত্ব। আত্মীয়তার সম্পর্ক রক্ষা এবং প্রতিবেশীর খোঁজ নেওয়া ইসলামি আখলাকের অংশ। বড়দের সম্মান ও ছোটদের স্নেহ করাও গুরুত্বপূর্ণ শিক্ষা।"},
    {"আখলাক ও সমাজ", "ন্যায় ও মানবাধিকার", "ইসলামে ন্যায়বিচার, মানুষের জীবন ও সম্পদের নিরাপত্তা এবং অন্যের অধিকার রক্ষার ওপর গুরুত্ব দেওয়া হয়েছে। ধর্ম, বর্ণ বা সম্পদের কারণে অন্যায় করা যায় না। বিদায় হজের ভাষণে মানুষের জীবন ও সম্পদের পবিত্রতার কথা বলা হয়েছে।"},
    {"আখলাক ও সমাজ", "পরিষ্কার-পরিচ্ছন্নতা ও পরিবেশ", "পবিত্রতা ঈমানের অংশ হিসেবে বর্ণিত হয়েছে। অজু, গোসল, পোশাক ও পরিবেশ পরিষ্কার রাখা সুস্থ জীবনের জন্য জরুরি। পানি অপচয় না করা, গাছ লাগানো এবং প্রাণীর প্রতি দয়া করাও উত্তম কাজ।"},
    {"নবী-রাসূল ও ইতিহাস", "হজরত আদম (আ.) ও নূহ (আ.)", "হজরত আদম (আ.) প্রথম মানুষ ও প্রথম নবী। হজরত নূহ (আ.) দীর্ঘদিন তাঁর জাতিকে আল্লাহর দিকে আহ্বান করেন; অবিশ্বাসীদের ওপর মহাপ্লাবন আসে এবং বিশ্বাসীরা নৌকায় রক্ষা পান। তাঁদের জীবন থেকে ধৈর্য ও আনুগত্যের শিক্ষা পাওয়া যায়।"},
    {"নবী-রাসূল ও ইতিহাস", "হজরত ইবরাহিম (আ.)", "হজরত ইবরাহিম (আ.) তাওহিদের দাওয়াত দেন এবং মূর্তিপূজার বিরোধিতা করেন। তিনি পুত্র ইসমাইল (আ.)-সহ কাবা ঘর নির্মাণ করেন। কুরবানির ঘটনা আল্লাহর নির্দেশের প্রতি তাঁর আনুগত্যের স্মরণ বহন করে।"},
    {"নবী-রাসূল ও ইতিহাস", "হজরত মুসা (আ.) ও ঈসা (আ.)", "হজরত মুসা (আ.)-এর ওপর তাওরাত নাজিল হয় এবং তিনি বনী ইসরাইলকে ফেরাউনের অত্যাচার থেকে মুক্তির পথে নেতৃত্ব দেন। হজরত ঈসা (আ.)-এর ওপর ইনজিল নাজিল হয়; তিনি মানুষকে আল্লাহর ইবাদত ও সৎকাজের দিকে আহ্বান করেন।"},
    {"নবী-রাসূল ও ইতিহাস", "রাসূলুল্লাহ (সা.)-এর জীবন", "হজরত মুহাম্মদ (সা.) ৫৭০ খ্রিস্টাব্দে মক্কায় জন্মগ্রহণ করেন এবং ৪০ বছর বয়সে নবুয়ত লাভ করেন। ৬২২ খ্রিস্টাব্দে মদিনায় হিজরতের মাধ্যমে হিজরি সনের সূচনা হয়। তাঁর জীবন সততা, দয়া, ধৈর্য ও নেতৃত্বের আদর্শ।"},
    {"মুসলিম জীবন ও বাংলাদেশ", "মসজিদ ও জুমা", "মসজিদ মুসলমানদের নামাজ ও সামাজিক মিলনের কেন্দ্র। শুক্রবার জোহরের সময় জুমার নামাজ জামাতে আদায় করা হয় এবং তার আগে খুতবা দেওয়া হয়। মসজিদে পরিষ্কার-পরিচ্ছন্নতা ও শৃঙ্খলা রক্ষা করা সবার দায়িত্ব।"},
    {"মুসলিম জীবন ও বাংলাদেশ", "ঈদুল ফিতর ও ঈদুল আজহা", "রমজানের রোজা শেষে শাওয়ালের ১ তারিখে ঈদুল ফিতর পালিত হয়; এর আগে সামর্থ্যবানদের ফিতরা দিতে হয়। জিলহজের ১০ তারিখে ঈদুল আজহা; সামর্থ্যবানরা কুরবানি করেন এবং মাংস আত্মীয় ও দরিদ্রদের মধ্যে ভাগ করে দেন।"},
    {"মুসলিম জীবন ও বাংলাদেশ", "বাংলাদেশে ইসলাম", "বাংলাদেশের অধিকাংশ মানুষ মুসলমান। আরব বণিক, সুফি-সাধক ও স্থানীয় প্রচেষ্টার মাধ্যমে এ অঞ্চলে ইসলাম বিস্তার লাভ করে। মসজিদ, মাদরাসা ও ইসলামি শিক্ষা প্রতিষ্ঠান ধর্মীয় শিক্ষা ও সমাজসেবায় ভূমিকা রাখে।"},
    {"মুসলিম জীবন ও বাংলাদেশ", "সহনশীলতা ও সম্প্রীতি", "ভিন্ন ধর্মের মানুষের সঙ্গে সদ্ব্যবহার, তাদের উপাসনালয়ের নিরাপত্তা এবং সামাজিক সম্প্রীতি রক্ষা করা গুরুত্বপূর্ণ। জোর করে ধর্ম চাপিয়ে দেওয়া ইসলামের শিক্ষা নয়। পারস্পরিক সম্মান ও ন্যায়ের ভিত্তিতে শান্তিপূর্ণ সহাবস্থান গড়ে ওঠে।"}
  };
  String islCat="সব", islQuery=""; boolean islAnswer=false; int islQuiz=-1;
  void showIslam(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🕌 ইসলাম শিক্ষা",22,NAVY,true));
    root.addView(tv("ঈমান, কুরআন-হাদিস, ইবাদত, আখলাক, নবী-রাসূলদের জীবনী ও মুসলিম জীবনের মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 ঈমান, নামাজ, জাকাত, আখলাক… খুঁজুন");
    search.setText(islQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){islQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showIslam());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:ISLAM)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(islCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(islCat)?grad(0xFF166534,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{islCat=c;showIslam();});}
    LinearLayout q=col();q.setBackground(grad(0xFF166534,0xFF052E16,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(islQuiz>=0){String[] g=ISLAM[islQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(islAnswer)q.addView(tv(g[2],14,0xFFFEF3C7,false),lp(-1,-2,8));
      Button ans=btn(islAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF166534);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{islAnswer=!islAnswer;showIslam();});}
    Button rnd=btn(islQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF166534);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{islQuiz=new Random().nextInt(ISLAM.length);islAnswer=false;showIslam();});
    int shown=0;
    for(String[] g:ISLAM){
      if(!islCat.equals("সব")&&!g[0].equals(islCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:islQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF166534,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","ইসলাম শিক্ষা");
        n.put("subject","ইসলাম শিক্ষা");n.put("topic",g[0]);n.put("title","🕌 "+g[1]);
        n.put("body",g[2]);n.put("tags","ইসলাম শিক্ষা,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF166534);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("islam",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("islam",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — বিস্তারিত ও উদাহরণের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }
  // ---------- v6.1.0: সমাজকর্ম quick revision ----------
  static final String[][] SOCWORK={
    {"সমাজকর্মের ভিত্তি", "সমাজকর্ম কাকে বলে", "সমাজকর্ম হলো বৈজ্ঞানিক জ্ঞান, দক্ষতা ও মূল্যবোধের ভিত্তিতে ব্যক্তি, দল ও সমষ্টিকে তাদের সমস্যা সমাধান ও সামাজিক কার্যকারিতা বাড়াতে সাহায্য করার পেশাদার কাজ। এর লক্ষ্য শুধু সাহায্য দেওয়া নয়, মানুষকে নিজের সমস্যা মোকাবিলায় সক্ষম করা।"},
    {"সমাজকর্মের ভিত্তি", "সমাজকল্যাণ ও সমাজসেবা", "সমাজকল্যাণ হলো মানুষের জীবনমান উন্নয়নের জন্য রাষ্ট্র ও সমাজের সংগঠিত প্রচেষ্টা। সমাজসেবা তার বাস্তব কর্মসূচি, যেমন শিক্ষা, স্বাস্থ্য ও পুনর্বাসন সেবা। সমাজকর্ম পেশাদার পদ্ধতিতে এসব সেবা পৌঁছে দেয়।"},
    {"সমাজকর্মের ভিত্তি", "সমাজকর্মের মূল্যবোধ", "মানবমর্যাদা, আত্মনিয়ন্ত্রণের অধিকার, গোপনীয়তা, অ-বিচারমূলক মনোভাব ও ব্যক্তিস্বাতন্ত্র্যের স্বীকৃতি সমাজকর্মের মূল মূল্যবোধ। সাহায্যপ্রার্থীকে সম্মান দিয়ে তার নিজের সিদ্ধান্ত নেওয়ার সুযোগ রাখা পেশাদার আচরণের অংশ।"},
    {"সমাজকর্মের ভিত্তি", "পেশা হিসেবে সমাজকর্ম", "বিশেষ জ্ঞানভাণ্ডার, প্রশিক্ষণ, নৈতিক বিধি, পেশাদার সংগঠন ও সমাজের স্বীকৃতি থাকলে একটি কাজ পেশা হয়। সমাজকর্মে বিশ্ববিদ্যালয় শিক্ষা ও মাঠপর্যায়ের প্রশিক্ষণ গুরুত্বপূর্ণ; স্বেচ্ছাসেবা আর পেশাদার সমাজকর্ম এক নয়।"},
    {"পদ্ধতি ও প্রক্রিয়া", "ব্যক্তি সমাজকর্ম (Case Work)", "ব্যক্তি সমাজকর্মে একজন সাহায্যপ্রার্থীর সমস্যা গভীরভাবে বুঝে ধাপে ধাপে সাহায্য করা হয়: অধ্যয়ন, নির্ণয়, পরিকল্পনা, হস্তক্ষেপ ও মূল্যায়ন। সাক্ষাৎকার, পর্যবেক্ষণ ও নথি থেকে তথ্য সংগ্রহ করে সমস্যার কারণ খোঁজা হয়।"},
    {"পদ্ধতি ও প্রক্রিয়া", "দল সমাজকর্ম (Group Work)", "দল সমাজকর্মে ছোট দলের সদস্যরা পারস্পরিক মিথস্ক্রিয়ার মাধ্যমে শেখে ও বদলায়। দলনেতা সদস্যদের অংশগ্রহণ, নেতৃত্ব ও সহযোগিতা বাড়াতে সাহায্য করেন। কিশোর দল, মা-দল বা পুনর্বাসন দলে এই পদ্ধতি কাজে লাগে।"},
    {"পদ্ধতি ও প্রক্রিয়া", "সমষ্টি সংগঠন", "সমষ্টি সংগঠনে এলাকার মানুষ নিজেদের প্রয়োজন চিহ্নিত করে সম্পদ জোগাড় ও কর্মসূচি বাস্তবায়ন করে। সমাজকর্মী এখানে সহায়ক ও সংগঠকের ভূমিকা পালন করেন, সিদ্ধান্ত চাপিয়ে দেন না। পানি, রাস্তা বা স্বাস্থ্যকেন্দ্রের দাবিতে সমষ্টির ঐক্য উদাহরণ।"},
    {"পদ্ধতি ও প্রক্রিয়া", "গবেষণা, প্রশাসন ও তত্ত্বাবধান", "সমাজকর্ম গবেষণায় সমস্যার কারণ ও কর্মসূচির কার্যকারিতা যাচাই হয়। প্রশাসনে পরিকল্পনা, বাজেট, কর্মী ও সমন্বয় পরিচালনা করা হয়। তত্ত্বাবধানে অভিজ্ঞ কর্মী নতুন কর্মীকে পথ দেখান, কাজের মান ও নৈতিকতা নিশ্চিত করেন।"},
    {"সামাজিক সমস্যা", "দারিদ্র্য", "দারিদ্র্য হলো মৌলিক চাহিদা মেটানোর মতো আয় ও সম্পদের অভাব। বেকারত্ব, কম শিক্ষা, অসুস্থতা ও প্রাকৃতিক দুর্যোগ দারিদ্র্য বাড়ায়। কর্মসংস্থান, শিক্ষা, ক্ষুদ্রঋণ ও সামাজিক নিরাপত্তা কর্মসূচি দারিদ্র্য কমাতে সাহায্য করে।"},
    {"সামাজিক সমস্যা", "বেকারত্ব", "কাজের যোগ্যতা ও ইচ্ছা থাকা সত্ত্বেও কাজ না পাওয়া বেকারত্ব। শিক্ষিত বেকারত্বে ডিগ্রি থাকলেও উপযুক্ত কাজ মেলে না; মৌসুমি বেকারত্ব কৃষির মতো মৌসুমনির্ভর কাজে দেখা যায়। কারিগরি শিক্ষা ও উদ্যোগ সৃষ্টি এর প্রতিকার।"},
    {"সামাজিক সমস্যা", "মাদকাসক্তি", "মাদকের ওপর শারীরিক ও মানসিক নির্ভরতা মাদকাসক্তি। কৌতূহল, বন্ধুর চাপ, পারিবারিক অশান্তি ও সহজলভ্যতা এর কারণ হতে পারে। প্রতিরোধে সচেতনতা, চিকিৎসা ও পুনর্বাসন এবং পরিবারের সমর্থন জরুরি; শুধু শাস্তিতে সমস্যা মেটে না।"},
    {"সামাজিক সমস্যা", "বাল্যবিবাহ ও যৌতুক", "আইনি বয়সের আগে বিয়ে বাল্যবিবাহ; এটি মেয়েদের শিক্ষা, স্বাস্থ্য ও ভবিষ্যৎ ক্ষতিগ্রস্ত করে। বিয়ের শর্ত হিসেবে অর্থ-সম্পদ দাবি যৌতুক, যা আইনে দণ্ডনীয়। শিক্ষা, সচেতনতা ও আইন প্রয়োগ দুটোই কমাতে প্রয়োজন।"},
    {"শিশু, নারী ও পরিবার", "শিশু অধিকার", "প্রতিটি শিশুর বেঁচে থাকা, শিক্ষা, স্বাস্থ্য, সুরক্ষা ও মত প্রকাশের অধিকার আছে। শিশুশ্রম, নির্যাতন ও পাচার থেকে শিশুকে রক্ষা করা রাষ্ট্র ও সমাজের দায়িত্ব। জাতিসংঘের শিশু অধিকার সনদে এসব অধিকার স্বীকৃত।"},
    {"শিশু, নারী ও পরিবার", "নারীর ক্ষমতায়ন", "নারীর ক্ষমতায়ন মানে শিক্ষা, অর্থনৈতিক সুযোগ, সিদ্ধান্ত গ্রহণ ও আইনি অধিকারে নারীর সক্ষমতা বাড়ানো। ঋণ, প্রশিক্ষণ ও সম্পত্তির অধিকার নারীকে স্বনির্ভর করে। ক্ষমতায়ন পরিবার ও সমাজ দুটোরই উন্নয়ন আনে।"},
    {"শিশু, নারী ও পরিবার", "পরিবার পরিকল্পনা", "পরিবার পরিকল্পনা হলো সচেতনভাবে সন্তানের সংখ্যা ও জন্মব্যবধান ঠিক করা। এতে মা ও শিশুর স্বাস্থ্য ভালো থাকে এবং পরিবারের সম্পদ সঠিকভাবে ব্যবহার হয়। স্বাস্থ্যকর্মীর পরামর্শে উপযুক্ত পদ্ধতি বেছে নেওয়া উচিত।"},
    {"শিশু, নারী ও পরিবার", "প্রবীণ ও প্রতিবন্ধী কল্যাণ", "বয়স্কদের আয়, স্বাস্থ্যসেবা ও সম্মানজনক জীবন নিশ্চিত করা প্রবীণ কল্যাণের লক্ষ্য। প্রতিবন্ধী ব্যক্তিদের শিক্ষা, চলাচল ও কর্মসংস্থানে সমান সুযোগ দিতে বাধাহীন পরিবেশ দরকার। দুই ক্ষেত্রেই পরিবার ও রাষ্ট্রের যৌথ ভূমিকা আছে।"},
    {"সামাজিক নিরাপত্তা ও বাংলাদেশ", "সামাজিক নিরাপত্তা বেষ্টনী", "দরিদ্র ও ঝুঁকিপূর্ণ মানুষকে আয় ও সেবা সহায়তা দেওয়ার কর্মসূচিগুলো সামাজিক নিরাপত্তা বেষ্টনী। বয়স্ক ভাতা, বিধবা ভাতা, প্রতিবন্ধী ভাতা ও খাদ্য সহায়তা এর উদাহরণ। সঠিক উপকারভোগী নির্বাচন কর্মসূচির সাফল্যের শর্ত।"},
    {"সামাজিক নিরাপত্তা ও বাংলাদেশ", "ক্ষুদ্রঋণ", "জামানত ছাড়া ছোট অঙ্কের ঋণ দরিদ্র মানুষকে আয়মূলক কাজে ব্যবহারের সুযোগ দেয় — এটাই ক্ষুদ্রঋণ। গ্রামীণ ব্যাংক এই ধারণাকে বিশ্বে পরিচিত করেছে। ঋণের সঙ্গে প্রশিক্ষণ ও সঞ্চয়ের অভ্যাস থাকলে উপকার বেশি হয়।"},
    {"সামাজিক নিরাপত্তা ও বাংলাদেশ", "এনজিও ও স্বেচ্ছাসেবী সংস্থা", "বেসরকারি উন্নয়ন সংস্থা (এনজিও) শিক্ষা, স্বাস্থ্য, ক্ষুদ্রঋণ ও দুর্যোগ ত্রাণে কাজ করে। সরকারি কর্মসূচির পাশাপাশি তারা তৃণমূলে সেবা পৌঁছায়। স্বচ্ছতা ও জবাবদিহি না থাকলে এনজিওর কাজ প্রশ্নের মুখে পড়ে।"},
    {"সামাজিক নিরাপত্তা ও বাংলাদেশ", "দুর্যোগ ব্যবস্থাপনা", "বন্যা, ঘূর্ণিঝড় ও নদীভাঙনের দেশে দুর্যোগ ব্যবস্থাপনার ধাপ হলো প্রস্তুতি, সতর্কতা, উদ্ধার-ত্রাণ ও পুনর্বাসন। আশ্রয়কেন্দ্র, আগাম সতর্কবার্তা ও স্বেচ্ছাসেবী দল প্রাণহানি কমায়। দুর্যোগের পর জীবিকা ফিরিয়ে দেওয়া পুনর্বাসনের মূল কাজ।"},
    {"আইন ও প্রতিষ্ঠান", "সমাজসেবা অধিদপ্তর", "সমাজসেবা অধিদপ্তর সরকারের পক্ষে ভাতা, পুনর্বাসন, শিশু সুরক্ষা ও বিভিন্ন কল্যাণ কর্মসূচি বাস্তবায়ন করে। উপজেলা সমাজসেবা কার্যালয় থেকে মাঠপর্যায়ে সেবা দেওয়া হয়। উপকারভোগীর তালিকা ও যাচাই এই কাজের গুরুত্বপূর্ণ অংশ।"},
    {"আইন ও প্রতিষ্ঠান", "প্রবেশন ও সংশোধন", "অপরাধীকে কারাগারের বদলে তত্ত্বাবধানে সমাজে থেকে সংশোধনের সুযোগ দেওয়া প্রবেশন। বিশেষ করে কিশোর অপরাধীদের ক্ষেত্রে শাস্তির চেয়ে সংশোধন ও পুনর্বাসন গুরুত্বপূর্ণ। প্রবেশন কর্মকর্তা আচরণ পর্যবেক্ষণ ও পরামর্শ দেন।"},
    {"আইন ও প্রতিষ্ঠান", "মানবপাচার প্রতিরোধ", "প্রতারণা বা জোর করে মানুষকে শোষণের উদ্দেশ্যে স্থানান্তর করা মানবপাচার। বিদেশে চাকরির প্রলোভন এর সাধারণ কৌশল। সচেতনতা, নিরাপদ অভিবাসন ও আইন প্রয়োগ পাচার রোধে জরুরি; ভুক্তভোগীর পুনর্বাসনও দরকার।"},
    {"আইন ও প্রতিষ্ঠান", "সামাজিক উন্নয়ন ও অংশগ্রহণ", "সামাজিক উন্নয়ন মানে মানুষের জীবনমান, শিক্ষা, স্বাস্থ্য ও সুযোগের সার্বিক উন্নতি। উন্নয়ন কর্মসূচিতে জনগণের অংশগ্রহণ থাকলে তা টেকসই হয়, কারণ মানুষ নিজের প্রয়োজন নিজেই সবচেয়ে ভালো বোঝে।"}
  };
  String swCat="সব", swQuery=""; boolean swAnswer=false; int swQuiz=-1;
  void showSocialWork(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🤝 সমাজকর্ম",22,NAVY,true));
    root.addView(tv("সমাজকর্মের পদ্ধতি, সামাজিক সমস্যা, শিশু-নারী কল্যাণ, সামাজিক নিরাপত্তা ও বাংলাদেশের কল্যাণ কর্মসূচির মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 দারিদ্র্য, বাল্যবিবাহ, ক্ষুদ্রঋণ, প্রবেশন… খুঁজুন");
    search.setText(swQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){swQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showSocialWork());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:SOCWORK)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(swCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(swCat)?grad(0xFF0F766E,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{swCat=c;showSocialWork();});}
    LinearLayout q=col();q.setBackground(grad(0xFF0F766E,0xFF042F2E,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(swQuiz>=0){String[] g=SOCWORK[swQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(swAnswer)q.addView(tv(g[2],14,0xFFFEF3C7,false),lp(-1,-2,8));
      Button ans=btn(swAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF0F766E);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{swAnswer=!swAnswer;showSocialWork();});}
    Button rnd=btn(swQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF0F766E);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{swQuiz=new Random().nextInt(SOCWORK.length);swAnswer=false;showSocialWork();});
    int shown=0;
    for(String[] g:SOCWORK){
      if(!swCat.equals("সব")&&!g[0].equals(swCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:swQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF0F766E,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","সমাজকর্ম");
        n.put("subject","সমাজকর্ম");n.put("topic",g[0]);n.put("title","🤝 "+g[1]);
        n.put("body",g[2]);n.put("tags","সমাজকর্ম,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF0F766E);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("socwork",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("socwork",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — বিস্তারিত ও উদাহরণের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }


  // ---------- v6.3.0: কৃষি শিক্ষা quick revision ----------
  static final String[][] AGRICULTURE={
    {"কৃষির ভিত্তি", "কৃষি কাকে বলে", "কৃষি হলো জমি চাষ করে ফসল উৎপাদন এবং পশুপালন, মৎস্য ও বনজ সম্পদ ব্যবস্থাপনার মাধ্যমে খাদ্য ও কাঁচামাল জোগানের কাজ। বাংলাদেশের অর্থনীতি ও কর্মসংস্থানে কৃষির ভূমিকা বড়; খাদ্যনিরাপত্তা এর ওপর নির্ভর করে।"},
    {"কৃষির ভিত্তি", "ফসলের শ্রেণিবিভাগ", "ব্যবহার অনুযায়ী ফসল খাদ্যশস্য (ধান, গম), ডাল, তেলবীজ, সবজি, ফল, আঁশজাতীয় (পাট, তুলা) ও অর্থকরী ফসলে ভাগ করা হয়। মৌসুম অনুযায়ী রবি (শীতকালীন), খরিফ-১ ও খরিফ-২ (বর্ষাকালীন) ফসল হয়।"},
    {"কৃষির ভিত্তি", "বীজ ও বীজতলা", "ভালো বীজের গুণ হলো উচ্চ অঙ্কুরোদগম, বিশুদ্ধতা ও রোগমুক্ত থাকা। বীজতলায় চারা তৈরি করে মূল জমিতে রোপণ করলে চারা বাছাই ও যত্ন সহজ হয়। বীজ শোধন করলে বীজবাহিত রোগ কমে।"},
    {"কৃষির ভিত্তি", "জমি তৈরি ও বপন", "লাঙল-মই দিয়ে জমি ঝুরঝুরে করে আগাছা পরিষ্কার করাই জমি তৈরি। সারিতে বপন বা রোপণ করলে সার, সেচ ও আগাছা দমন সহজ হয় এবং গাছ সমান আলো-বাতাস পায়। সঠিক দূরত্বে গাছ থাকলে ফলন বাড়ে।"},
    {"মাটি ও সার", "মাটির উপাদান ও pH", "মাটিতে খনিজ কণা, জৈব পদার্থ, পানি ও বাতাস থাকে। pH ৭ হলে মাটি নিরপেক্ষ, কম হলে অম্লীয়, বেশি হলে ক্ষারীয়। বেশিরভাগ ফসল সামান্য অম্লীয় থেকে নিরপেক্ষ মাটিতে ভালো হয়; অম্লীয় মাটিতে চুন দেওয়া হয়।"},
    {"মাটি ও সার", "জৈব সার ও কম্পোস্ট", "গোবর, আবর্জনা ও উদ্ভিদের অবশেষ পচিয়ে তৈরি সার জৈব সার। এটি মাটির গঠন ও পানি ধারণক্ষমতা বাড়ায় এবং ধীরে ধীরে পুষ্টি দেয়। কম্পোস্ট তৈরিতে আর্দ্রতা ও বাতাস চলাচল ঠিক রাখতে হয়।"},
    {"মাটি ও সার", "রাসায়নিক সার: N, P, K", "ইউরিয়া নাইট্রোজেন (পাতা ও বৃদ্ধি), টিএসপি ফসফরাস (শিকড় ও ফুল-ফল) এবং এমওপি পটাশ (রোগ প্রতিরোধ ও দানা ভরাট) জোগায়। মাটি পরীক্ষা করে মাত্রা ঠিক করলে খরচ ও পরিবেশ দূষণ দুটোই কমে।"},
    {"মাটি ও সার", "সুষম সার ও মাটি ক্ষয়", "গাছের প্রয়োজন অনুযায়ী সব পুষ্টি উপাদান সঠিক অনুপাতে দেওয়াই সুষম সার প্রয়োগ। পানি ও বাতাসে উপরের উর্বর মাটি ধুয়ে যাওয়া মাটি ক্ষয়; আচ্ছাদন ফসল, ধাপ চাষ ও গাছ লাগিয়ে ক্ষয় রোধ করা যায়।"},
    {"ফসল উৎপাদন", "ধান চাষ", "বাংলাদেশের প্রধান খাদ্যশস্য ধান — আউশ, আমন ও বোরো মৌসুমে হয়। বোরোতে সেচ লাগে বেশি, আমন বৃষ্টিনির্ভর। সঠিক বয়সের চারা, সারিতে রোপণ, সময়মতো সার ও পানি ব্যবস্থাপনায় ফলন বাড়ে।"},
    {"ফসল উৎপাদন", "গম ও ভুট্টা", "গম রবি মৌসুমের ফসল, ঠান্ডা আবহাওয়া ও সেচ পেলে ভালো হয়। ভুট্টা খাদ্য ও পশুখাদ্য দুটোতেই ব্যবহৃত হয় এবং ধানের চেয়ে কম পানিতে হয়। দুটোতেই আগাছা দমন ও সঠিক সার মাত্রা জরুরি।"},
    {"ফসল উৎপাদন", "সবজি ও ফল চাষ", "সবজি দ্রুত ফলন দেয় ও পুষ্টির ভালো উৎস; বসতবাড়ির আঙিনায়ও চাষ করা যায়। ফল গাছে কলম করলে মাতৃগাছের গুণ বজায় থাকে ও তাড়াতাড়ি ফল আসে। ছাঁটাই ও সঠিক দূরত্বে রোপণ ফলনে সাহায্য করে।"},
    {"ফসল উৎপাদন", "বালাই ও সমন্বিত ব্যবস্থাপনা (IPM)", "পোকা, রোগ ও আগাছা মিলে বালাই। IPM-এ প্রথমে প্রতিরোধী জাত, ফাঁদ, উপকারী পোকা ও যান্ত্রিক উপায় ব্যবহার করে শেষ উপায় হিসেবে সঠিক মাত্রায় কীটনাশক দেওয়া হয় — এতে খরচ ও দূষণ কমে।"},
    {"পানি ও সেচ", "সেচের পদ্ধতি", "জমিতে কৃত্রিমভাবে পানি দেওয়াই সেচ। প্লাবন সেচে পানি বেশি লাগে; ফোঁটা সেচ (ড্রিপ) ও ছিটানো সেচে (স্প্রিংকলার) পানি সাশ্রয় হয়। ফসলের ধাপ অনুযায়ী পানি দিলে অপচয় কমে।"},
    {"পানি ও সেচ", "নিষ্কাশন ও জলাবদ্ধতা", "অতিরিক্ত পানি জমি থেকে বের করে দেওয়া নিষ্কাশন। জলাবদ্ধতায় শিকড়ে বাতাস পৌঁছায় না, গাছ হলুদ হয়ে ফলন কমে। নালা ও বাঁধ ঠিক রাখলে বর্ষায় ক্ষতি কম হয়।"},
    {"পানি ও সেচ", "খরা ও লবণাক্ততা", "খরায় মাটির আর্দ্রতা ধরে রাখতে আচ্ছাদন (মালচিং) ও খরা-সহনশীল জাত কাজে লাগে। উপকূলে লবণাক্ত মাটিতে লবণ-সহনশীল ধানের জাত ও মিঠা পানির সেচ ব্যবহার হয়। বৃষ্টির পানি সংরক্ষণ দুই সমস্যাতেই সাহায্য করে।"},
    {"পানি ও সেচ", "আবহাওয়া ও কৃষি", "বৃষ্টি, তাপমাত্রা ও আর্দ্রতা ফসলের বৃদ্ধি ও রোগের প্রকোপ ঠিক করে। আবহাওয়ার পূর্বাভাস দেখে বপন, সার ও কীটনাশক প্রয়োগের সময় ঠিক করলে ক্ষতি কমে। ঘূর্ণিঝড়-বন্যার সতর্কতায় ফসল আগাম কাটা যায়।"},
    {"পশু, মাছ ও খামার", "গবাদি পশু পালন", "গরু-ছাগল পালনে সুষম খাদ্য (সবুজ ঘাস, খড়, দানাদার), পরিষ্কার বাসস্থান ও নিয়মিত টিকা জরুরি। কৃত্রিম প্রজননে উন্নত জাতের বাছুর পাওয়া যায়। অসুস্থ পশু আলাদা রেখে পশুচিকিৎসকের পরামর্শ নিতে হয়।"},
    {"পশু, মাছ ও খামার", "হাঁস-মুরগি পালন", "মুরগি পালনে তাপ, আলো, বায়ু চলাচল ও টিকার সময়সূচি গুরুত্বপূর্ণ। ডিমের জন্য লেয়ার ও মাংসের জন্য ব্রয়লার জাত পালন করা হয়। খামারে জীবাণুমুক্ত পরিবেশ রোগ ছড়ানো রোধ করে।"},
    {"পশু, মাছ ও খামার", "মৎস্য চাষ", "পুকুরে রুই, কাতলা, মৃগেল একসঙ্গে চাষ করলে পানির বিভিন্ন স্তরের খাবার ব্যবহৃত হয়। পুকুরে চুন ও সার দিয়ে প্রাকৃতিক খাদ্য বাড়ানো হয়। পানির অক্সিজেন কমলে মাছ ভেসে ওঠে — তখন পানি বদল বা বাতাস দিতে হয়।"},
    {"পশু, মাছ ও খামার", "সমন্বিত খামার", "একই জমিতে ফসল, পশু, মাছ ও হাঁস-মুরগি মিলিয়ে চাষ করাই সমন্বিত খামার। এক অংশের বর্জ্য অন্য অংশের উপকরণ হয় — যেমন গোবর সার, পুকুরের পানি সেচে। এতে আয় বাড়ে ও ঝুঁকি কমে।"},
    {"কৃষি অর্থনীতি ও বাংলাদেশ", "কৃষি ঋণ ও ভর্তুকি", "বীজ, সার ও যন্ত্র কেনার জন্য কৃষক ব্যাংক ও এনজিও থেকে কৃষি ঋণ পান। সার ও সেচে সরকারি ভর্তুকি উৎপাদন খরচ কমায়। ঋণ সঠিক কাজে ব্যবহার ও সময়মতো পরিশোধ করা জরুরি।"},
    {"কৃষি অর্থনীতি ও বাংলাদেশ", "ফসল সংরক্ষণ ও বিপণন", "কাটার পর শুকিয়ে আর্দ্রতা কমালে ধান-ডাল গুদামে ভালো থাকে। হিমাগারে আলু ও সবজি সংরক্ষণ করা যায়। সমবায়ের মাধ্যমে বিক্রি করলে মধ্যস্বত্বভোগীর হাতে লাভ কম যায়, কৃষক ন্যায্য দাম পান।"},
    {"কৃষি অর্থনীতি ও বাংলাদেশ", "কৃষি সম্প্রসারণ ও গবেষণা", "কৃষি সম্প্রসারণ কর্মীরা নতুন জাত ও প্রযুক্তি কৃষকের কাছে পৌঁছে দেন। ধান গবেষণা ইনস্টিটিউট (BRRI) ও কৃষি গবেষণা ইনস্টিটিউট (BARI) উন্নত জাত উদ্ভাবন করে। মাঠ দিবস ও প্রদর্শনী প্লটে কৃষক সরাসরি শেখেন।"},
    {"কৃষি অর্থনীতি ও বাংলাদেশ", "জলবায়ু-সহনশীল কৃষি", "বন্যা, খরা ও লবণাক্ততা সহনশীল জাত, ভাসমান বেডে সবজি চাষ ও আগাম ফসল কাটা জলবায়ু অভিযোজনের উপায়। ফসলের বৈচিত্র্য বাড়ালে এক ফসল নষ্ট হলেও আয় পুরোপুরি বন্ধ হয় না।"}
  };
  String agCat="সব", agQuery=""; boolean agAnswer=false; int agQuiz=-1;
  void showAgriculture(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🌾 কৃষি শিক্ষা",22,NAVY,true));
    root.addView(tv("মাটি ও সার, ফসল উৎপাদন, সেচ, পশু-মাছের খামার ও কৃষি অর্থনীতির মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 ধান, সার, সেচ, বালাই, মৎস্য… খুঁজুন");
    search.setText(agQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){agQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showAgriculture());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:AGRICULTURE)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(agCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(agCat)?grad(0xFF15803D,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{agCat=c;showAgriculture();});}
    LinearLayout q=col();q.setBackground(grad(0xFF15803D,0xFF052E16,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(agQuiz>=0){String[] g=AGRICULTURE[agQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(agAnswer)q.addView(tv(g[2],14,0xFFFEF3C7,false),lp(-1,-2,8));
      Button ans=btn(agAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF15803D);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{agAnswer=!agAnswer;showAgriculture();});}
    Button rnd=btn(agQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF15803D);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{agQuiz=new Random().nextInt(AGRICULTURE.length);agAnswer=false;showAgriculture();});
    int shown=0;
    for(String[] g:AGRICULTURE){
      if(!agCat.equals("সব")&&!g[0].equals(agCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:agQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF15803D,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","কৃষি শিক্ষা");
        n.put("subject","কৃষি শিক্ষা");n.put("topic",g[0]);n.put("title","🌾 "+g[1]);
        n.put("body",g[2]);n.put("tags","কৃষি শিক্ষা,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF15803D);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("agriculture",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("agriculture",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — বিস্তারিত ও উদাহরণের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }
  // ---------- v6.3.0: গার্হস্থ্য বিজ্ঞান quick revision ----------
  static final String[][] HOMESCIENCE={
    {"গার্হস্থ্য বিজ্ঞানের ভিত্তি", "গার্হস্থ্য বিজ্ঞান কাকে বলে", "গার্হস্থ্য বিজ্ঞান হলো পরিবার ও গৃহজীবনকে সুস্থ, সুশৃঙ্খল ও সুখী করার জন্য খাদ্য, পোশাক, বাসস্থান, শিশু যত্ন ও সম্পদ ব্যবস্থাপনার বিজ্ঞানসম্মত জ্ঞান। এর লক্ষ্য পরিবারের প্রতিটি সদস্যের জীবনমান উন্নত করা।"},
    {"গার্হস্থ্য বিজ্ঞানের ভিত্তি", "গার্হস্থ্য বিজ্ঞানের শাখা", "খাদ্য ও পুষ্টি, শিশু বিকাশ ও পারিবারিক সম্পর্ক, বস্ত্র ও পোশাক, গৃহ ব্যবস্থাপনা এবং গৃহ অর্থনীতি এর প্রধান শাখা। প্রতিটি শাখা দৈনন্দিন জীবনের আলাদা প্রয়োজন মেটাতে সাহায্য করে।"},
    {"গার্হস্থ্য বিজ্ঞানের ভিত্তি", "পরিবারের কাজ", "পরিবার সদস্যদের খাদ্য, আশ্রয়, নিরাপত্তা, স্নেহ ও সামাজিকীকরণের ব্যবস্থা করে। শিশুর প্রথম শিক্ষা পরিবারেই হয়; মূল্যবোধ, আচরণ ও দায়িত্ববোধ এখান থেকে গড়ে ওঠে।"},
    {"গার্হস্থ্য বিজ্ঞানের ভিত্তি", "মানবসম্পদ ও বস্তুসম্পদ", "মানবসম্পদ হলো জ্ঞান, দক্ষতা, সময় ও শক্তি; বস্তুসম্পদ হলো অর্থ, জমি, ঘর ও যন্ত্রপাতি। দুই ধরনের সম্পদ পরিকল্পনা করে ব্যবহার করলেই পরিবারের লক্ষ্য সহজে পূরণ হয়।"},
    {"খাদ্য ও পুষ্টি", "সুষম খাদ্য", "যে খাদ্যে শরীরের প্রয়োজনীয় সব পুষ্টি উপাদান সঠিক অনুপাতে থাকে তাকে সুষম খাদ্য বলে। ভাত-রুটি, ডাল-মাছ-মাংস-ডিম, শাকসবজি, ফল ও দুধ মিলিয়ে প্রতিদিনের খাবার সাজালে সুষম হয়।"},
    {"খাদ্য ও পুষ্টি", "শর্করা, প্রোটিন ও স্নেহ", "শর্করা শক্তি দেয় (ভাত, রুটি, আলু); প্রোটিন দেহ গঠন ও ক্ষয়পূরণ করে (মাছ, মাংস, ডিম, ডাল, দুধ); স্নেহ শক্তি সঞ্চয় ও শরীর উষ্ণ রাখে (তেল, ঘি, বাদাম)। কোনোটিই অতিরিক্ত খাওয়া ঠিক নয়।"},
    {"খাদ্য ও পুষ্টি", "ভিটামিন ও খনিজ লবণ", "ভিটামিন A চোখ, C রোগ প্রতিরোধ, D হাড়ের জন্য দরকারি। আয়রন রক্ত তৈরিতে, ক্যালসিয়াম হাড়-দাঁতে, আয়োডিন থাইরয়েডের কাজে লাগে। রঙিন শাকসবজি ও ফল এসবের ভালো উৎস।"},
    {"খাদ্য ও পুষ্টি", "খাদ্য সংরক্ষণ ও নিরাপত্তা", "খাবার ঢেকে রাখা, রান্নার আগে হাত ধোয়া, কাঁচা ও রান্না করা খাবার আলাদা রাখা খাদ্য নিরাপত্তার মূল নিয়ম। ফ্রিজে রাখা, শুকানো, আচার ও লবণ দেওয়া সংরক্ষণের প্রচলিত উপায়; বাসি খাবার ভালো করে গরম করে খেতে হয়।"},
    {"শিশু বিকাশ ও পরিবার", "শিশুর বৃদ্ধি ও বিকাশ", "বৃদ্ধি হলো আকার-ওজনের পরিমাণগত বাড়তি, বিকাশ হলো দক্ষতা ও আচরণের গুণগত পরিবর্তন। শারীরিক, মানসিক, সামাজিক ও ভাষাগত — সব দিক একসঙ্গে এগিয়ে যায়; খেলা শিশুর বিকাশের প্রধান মাধ্যম।"},
    {"শিশু বিকাশ ও পরিবার", "মায়ের দুধ ও পরিপূরক খাবার", "জন্মের প্রথম ৬ মাস শুধু মায়ের দুধই শিশুর জন্য যথেষ্ট ও সবচেয়ে নিরাপদ। ৬ মাস পর থেকে মায়ের দুধের পাশাপাশি নরম পরিপূরক খাবার (খিচুড়ি, ডিম, ফল) ধীরে ধীরে শুরু করতে হয়।"},
    {"শিশু বিকাশ ও পরিবার", "টিকা ও শিশু স্বাস্থ্য", "যক্ষ্মা, পোলিও, হামসহ প্রতিরোধযোগ্য রোগের টিকা নির্দিষ্ট সময়ে দিলে শিশু সুরক্ষিত থাকে। টিকার কার্ড যত্নে রাখা ও তারিখ মনে রাখা অভিভাবকের দায়িত্ব; অসুস্থ হলে চিকিৎসকের পরামর্শ নিতে হয়।"},
    {"শিশু বিকাশ ও পরিবার", "কৈশোরের পরিবর্তন", "কৈশোরে শারীরিক বৃদ্ধি দ্রুত হয়, হরমোনের পরিবর্তনে মেজাজ ও আচরণে বদল আসে। এই সময়ে পুষ্টিকর খাবার, পর্যাপ্ত ঘুম, খেলাধুলা ও পরিবারের বোঝাপড়া কিশোর-কিশোরীর সুস্থ বিকাশে সাহায্য করে।"},
    {"বস্ত্র ও পোশাক", "প্রাকৃতিক ও কৃত্রিম তন্তু", "তুলা, পাট, রেশম ও পশম প্রাকৃতিক তন্তু; পলিয়েস্টার, নাইলন কৃত্রিম তন্তু। তুলার কাপড় ঘাম শোষণ করে গরমে আরামদায়ক, কৃত্রিম তন্তুর কাপড় টেকসই ও কম কুঁচকায় কিন্তু গরমে অস্বস্তিকর হতে পারে।"},
    {"বস্ত্র ও পোশাক", "বুনন ও কাপড়ের যত্ন", "তাঁতে সুতা আড়াআড়ি বুনে কাপড় তৈরি হয়; বুননের ধরনে কাপড়ের মজবুতি ও চেহারা বদলায়। রঙিন কাপড় আলাদা ধোয়া, রোদে উল্টে শুকানো ও ভাঁজ করে রাখলে কাপড় বেশিদিন ভালো থাকে।"},
    {"বস্ত্র ও পোশাক", "পোশাক নির্বাচন", "ঋতু, বয়স, পেশা, শারীরিক গঠন ও অনুষ্ঠান অনুযায়ী পোশাক বাছাই করতে হয়। গরমে হালকা রঙের ঢিলেঢালা সুতি, শীতে গাঢ় ও মোটা কাপড় উপযোগী। আরাম ও শালীনতা দুটোই বিবেচনায় রাখা উচিত।"},
    {"বস্ত্র ও পোশাক", "সেলাই ও মাপ", "সেলাইয়ের আগে শরীরের সঠিক মাপ নিয়ে কাগজে নকশা (প্যাটার্ন) কাটলে কাপড় নষ্ট কম হয়। সোজা সেলাই, বখেয়া ও হেম সেলাই মৌলিক ধরন; ছেঁড়া কাপড় রিপু করে ব্যবহার করলে সাশ্রয় হয়।"},
    {"গৃহ ব্যবস্থাপনা", "গৃহ ব্যবস্থাপনার ধাপ", "পরিকল্পনা, সংগঠন, বাস্তবায়ন ও মূল্যায়ন — এই চার ধাপে গৃহ ব্যবস্থাপনা চলে। কাজের তালিকা করে সময় ভাগ করলে ঘরের কাজ সহজ হয় এবং বিশ্রাম ও পড়ার সময়ও পাওয়া যায়।"},
    {"গৃহ ব্যবস্থাপনা", "পারিবারিক বাজেট", "আয় অনুযায়ী খরচের পরিকল্পনাই পারিবারিক বাজেট। খাদ্য, বাসস্থান, শিক্ষা, চিকিৎসা ও সঞ্চয়ে ভাগ করে খরচ করলে মাসের শেষে টান পড়ে না। আয়ের একটি অংশ নিয়মিত সঞ্চয় করা বুদ্ধিমানের কাজ।"},
    {"গৃহ ব্যবস্থাপনা", "বাসস্থান ও পরিবেশ", "ভালো বাসস্থানে আলো-বাতাস চলাচল, নিরাপদ পানি ও পয়ঃনিষ্কাশনের ব্যবস্থা থাকা জরুরি। ঘর পরিষ্কার রাখা, আবর্জনা নির্দিষ্ট জায়গায় ফেলা ও গাছ লাগানো সুস্থ পরিবেশের অংশ।"},
    {"গৃহ ব্যবস্থাপনা", "শ্রম ও সময় সাশ্রয়", "কাজের সঠিক পদ্ধতি ও যন্ত্রপাতির ব্যবহারে শ্রম ও সময় দুটোই বাঁচে — যেমন রান্নাঘরে জিনিসপত্র হাতের কাছে সাজানো। পরিবারের সবাই কাজ ভাগ করে নিলে একজনের ওপর চাপ কমে।"},
    {"স্বাস্থ্য ও নিরাপত্তা", "ব্যক্তিগত পরিচ্ছন্নতা", "প্রতিদিন গোসল, দাঁত মাজা, খাবারের আগে ও টয়লেটের পরে সাবানে হাত ধোয়া রোগ প্রতিরোধের সহজ উপায়। পরিষ্কার পোশাক ও নখ কাটা রাখাও পরিচ্ছন্নতার অংশ।"},
    {"স্বাস্থ্য ও নিরাপত্তা", "পুষ্টিহীনতা ও রক্তস্বল্পতা", "পর্যাপ্ত পুষ্টি না পেলে শিশুর বৃদ্ধি থেমে যায় ও রোগ প্রতিরোধ ক্ষমতা কমে। আয়রনের অভাবে রক্তস্বল্পতা হয় — কলিজা, ডিম, সবুজ শাক ও ডাল আয়রনের ভালো উৎস, সঙ্গে ভিটামিন C থাকলে শোষণ বাড়ে।"},
    {"স্বাস্থ্য ও নিরাপত্তা", "প্রাথমিক চিকিৎসা", "কাটা-ছেঁড়ায় পরিষ্কার কাপড়ে চাপ দিয়ে রক্ত বন্ধ করা, পোড়ায় ঠান্ডা পানি ঢালা, জ্বরে ভেজা কাপড়ে গা মোছা প্রাথমিক চিকিৎসার অংশ। গুরুতর অবস্থায় দ্রুত হাসপাতালে নিতে হয়, নিজে ওষুধ দেওয়া ঠিক নয়।"},
    {"স্বাস্থ্য ও নিরাপত্তা", "গৃহ নিরাপত্তা", "রান্নাঘরে আগুন ও গ্যাস সাবধানে ব্যবহার, ওষুধ ও বিষাক্ত জিনিস শিশুদের নাগালের বাইরে রাখা, ভেজা হাতে বৈদ্যুতিক সুইচ না ধরা গৃহ নিরাপত্তার মূল নিয়ম। ধারালো জিনিস নিরাপদ জায়গায় রাখতে হয়।"}
  };
  String hsCat="সব", hsQuery=""; boolean hsAnswer=false; int hsQuiz=-1;
  void showHomeScience(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🏠 গার্হস্থ্য বিজ্ঞান",22,NAVY,true));
    root.addView(tv("খাদ্য ও পুষ্টি, শিশু বিকাশ, বস্ত্র-পোশাক, গৃহ ব্যবস্থাপনা ও পারিবারিক স্বাস্থ্যের মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 পুষ্টি, শিশু, পোশাক, বাজেট, স্বাস্থ্য… খুঁজুন");
    search.setText(hsQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){hsQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showHomeScience());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:HOMESCIENCE)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(hsCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(hsCat)?grad(0xFFBE185D,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{hsCat=c;showHomeScience();});}
    LinearLayout q=col();q.setBackground(grad(0xFFBE185D,0xFF500724,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(hsQuiz>=0){String[] g=HOMESCIENCE[hsQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(hsAnswer)q.addView(tv(g[2],14,0xFFFEF3C7,false),lp(-1,-2,8));
      Button ans=btn(hsAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFFBE185D);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{hsAnswer=!hsAnswer;showHomeScience();});}
    Button rnd=btn(hsQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFFBE185D);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{hsQuiz=new Random().nextInt(HOMESCIENCE.length);hsAnswer=false;showHomeScience();});
    int shown=0;
    for(String[] g:HOMESCIENCE){
      if(!hsCat.equals("সব")&&!g[0].equals(hsCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:hsQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFFBE185D,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","গার্হস্থ্য বিজ্ঞান");
        n.put("subject","গার্হস্থ্য বিজ্ঞান");n.put("topic",g[0]);n.put("title","🏠 "+g[1]);
        n.put("body",g[2]);n.put("tags","গার্হস্থ্য বিজ্ঞান,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFFBE185D);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("homescience",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("homescience",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — বিস্তারিত ও উদাহরণের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }


  // ---------- v6.4.0: পরিসংখ্যান quick revision ----------
  static final String[][] STATISTICS={
    {"ভিত্তি ও তথ্য", "পরিসংখ্যান কাকে বলে", "তথ্য সংগ্রহ, সাজানো, বিশ্লেষণ ও ব্যাখ্যা করে সিদ্ধান্ত নেওয়ার বিজ্ঞানই পরিসংখ্যান। বর্ণনামূলক পরিসংখ্যান তথ্যের সারসংক্ষেপ দেয়, আর অনুমানমূলক পরিসংখ্যান নমুনা থেকে সমগ্রক সম্পর্কে ধারণা দেয়।"},
    {"ভিত্তি ও তথ্য", "চলক ও তার ধরন", "যে বৈশিষ্ট্য এক ব্যক্তি/বস্তু থেকে অন্যটিতে বদলায় তাকে চলক বলে। গুণগত চলক (রক্তের গ্রুপ, পছন্দের বিষয়) শ্রেণিতে মাপা হয়; পরিমাণগত চলক সংখ্যায় মাপা হয় — বিচ্ছিন্ন (শিক্ষার্থী সংখ্যা) ও অবিচ্ছিন্ন (উচ্চতা, ওজন)।"},
    {"ভিত্তি ও তথ্য", "সমগ্রক ও নমুনা", "যাদের সম্পর্কে জানতে চাই তাদের পুরো দল সমগ্রক, আর সেখান থেকে বেছে নেওয়া অংশ নমুনা। নমুনা প্রতিনিধিত্বশীল না হলে ফল পক্ষপাতদুষ্ট হয়; বড় ও এলোমেলো নমুনা সাধারণত বেশি নির্ভরযোগ্য।"},
    {"ভিত্তি ও তথ্য", "তথ্য সাজানো: সারণি ও লেখচিত্র", "গণসংখ্যা সারণিতে শ্রেণি অনুযায়ী তথ্য সাজানো হয়। দণ্ডচিত্র শ্রেণিভিত্তিক তুলনায়, হিস্টোগ্রাম অবিচ্ছিন্ন তথ্যের বিন্যাসে, বৃত্তচিত্র অংশের অনুপাতে আর রেখাচিত্র সময়ের পরিবর্তন দেখাতে ভালো।"},
    {"কেন্দ্রীয় প্রবণতা", "গাণিতিক গড়", "সব মানের যোগফলকে মানের সংখ্যা দিয়ে ভাগ করলে গাণিতিক গড় পাওয়া যায়: x̄ = Σx/n। গড় সব মান ব্যবহার করে, কিন্তু একটি চরম বড়/ছোট মান (outlier) গড়কে জোরে টেনে নিতে পারে।"},
    {"কেন্দ্রীয় প্রবণতা", "মধ্যক (Median)", "মানগুলো ছোট থেকে বড় সাজালে মাঝখানের মান মধ্যক; জোড় সংখ্যক মান থাকলে মাঝের দুটির গড়। চরম মানের প্রভাব মধ্যকে কম পড়ে, তাই আয়-জাতীয় বাঁকা তথ্যে মধ্যক বেশি উপযোগী।"},
    {"কেন্দ্রীয় প্রবণতা", "প্রচুরক (Mode)", "যে মান সবচেয়ে বেশিবার আসে সেটি প্রচুরক। একাধিক প্রচুরক থাকতে পারে, আবার নাও থাকতে পারে। পোশাকের আকার বা জনপ্রিয় পছন্দের মতো গুণগত তথ্যেও প্রচুরক ব্যবহার করা যায়।"},
    {"কেন্দ্রীয় প্রবণতা", "ভারযুক্ত গড়", "সব মানের গুরুত্ব সমান না হলে ভারযুক্ত গড় = Σ(wx)/Σw, যেখানে w হলো ভার। GPA হিসাব, পরীক্ষার বিভিন্ন অংশের ওজন বা মূল্যসূচকে ভারযুক্ত গড় কাজে লাগে।"},
    {"বিস্তার", "পরিসর (Range)", "সর্বোচ্চ মান − সর্বনিম্ন মান = পরিসর। হিসাব সহজ, কিন্তু শুধু দুটি চরম মানের ওপর নির্ভর করে বলে তথ্যের ভেতরের ছড়ানো সম্পর্কে পুরো ধারণা দেয় না।"},
    {"বিস্তার", "গড় বিচ্যুতি", "প্রতিটি মান গড়/মধ্যক থেকে গড়ে কত দূরে, তার পরম মানের গড়ই গড় বিচ্যুতি। পরম মান নেওয়ায় ধনাত্মক-ঋণাত্মক বিচ্যুতি কাটাকাটি হয় না; একক মূল তথ্যের এককেই থাকে।"},
    {"বিস্তার", "ভেদাঙ্ক ও পরিমিত ব্যবধান", "ভেদাঙ্ক হলো গড় থেকে বিচ্যুতির বর্গের গড়; তার বর্গমূল পরিমিত ব্যবধান (σ)। σ বড় মানে মানগুলো বেশি ছড়ানো, σ ছোট মানে গড়ের কাছাকাছি জড়ো। নমুনার ক্ষেত্রে সাধারণত n−1 দিয়ে ভাগ করা হয়।"},
    {"বিস্তার", "ভেদাঙ্ক সহগ (CV)", "CV = (পরিমিত ব্যবধান/গড়) × 100%। ভিন্ন একক বা ভিন্ন গড়ের দুটি তথ্যদলের আপেক্ষিক ছড়ানো তুলনা করতে CV ব্যবহার হয়; CV কম মানে তুলনামূলকভাবে বেশি সামঞ্জস্যপূর্ণ।"},
    {"সম্ভাবনা", "সম্ভাবনার মূল ধারণা", "সম্ভাবনা P(A) = অনুকূল ফলাফল/মোট সমসম্ভাব্য ফলাফল; মান সবসময় 0 থেকে 1-এর মধ্যে। নিশ্চিত ঘটনার সম্ভাবনা 1, অসম্ভব ঘটনার 0, আর P(A নয়) = 1 − P(A)।"},
    {"সম্ভাবনা", "যোগ ও গুণ সূত্র", "P(A বা B) = P(A)+P(B)−P(A ও B)। স্বাধীন ঘটনায় P(A ও B)=P(A)×P(B) — একটির ফল অন্যটিকে প্রভাবিত করে না। পরস্পর বর্জনশীল ঘটনায় একসঙ্গে দুটোই ঘটতে পারে না।"},
    {"সম্ভাবনা", "শর্তাধীন সম্ভাবনা", "B ঘটেছে জানা থাকলে A-এর সম্ভাবনা P(A|B)=P(A ও B)/P(B), যেখানে P(B)>0। নতুন তথ্য পেলে সম্ভাবনা বদলে যায় — এটাই শর্তাধীন সম্ভাবনার মূল কথা।"},
    {"সম্ভাবনা", "বিন্যাস-সমাবেশের ব্যবহার", "ক্রম গুরুত্বপূর্ণ হলে বিন্যাস nPr = n!/(n−r)!, ক্রম গুরুত্বপূর্ণ না হলে সমাবেশ nCr = n!/(r!(n−r)!)। সম্ভাবনার অঙ্কে মোট ও অনুকূল ফলাফল গুনতে এই দুটি সবচেয়ে বেশি লাগে।"},
    {"সম্ভাবনা বিন্যাস", "দ্বিপদ বিন্যাস", "নির্দিষ্ট n বার স্বাধীন চেষ্টা, প্রতিবার সাফল্যের সম্ভাবনা p একই থাকলে সাফল্যের সংখ্যা দ্বিপদ বিন্যাস মানে: P(X=r)=nCr·p^r·(1−p)^(n−r)। গড় np, ভেদাঙ্ক np(1−p)।"},
    {"সম্ভাবনা বিন্যাস", "পয়সন বিন্যাস", "নির্দিষ্ট সময়/জায়গায় বিরল ঘটনা কতবার ঘটে তা পয়সন বিন্যাসে মাপা হয়: P(X=r)=e^(−λ)·λ^r/r!, যেখানে λ গড় ঘটনাসংখ্যা। এখানে গড় ও ভেদাঙ্ক দুটোই λ।"},
    {"সম্ভাবনা বিন্যাস", "পরিমিত বিন্যাস", "ঘণ্টা-আকৃতির, গড়ের দুই পাশে প্রতিসম বিন্যাসই পরিমিত (normal) বিন্যাস। প্রায় 68% মান গড়±1σ, 95% গড়±2σ আর 99.7% গড়±3σ-এর মধ্যে থাকে — এটাই empirical rule।"},
    {"সম্ভাবনা বিন্যাস", "প্রমিত স্কোর (z-score)", "z = (x − গড়)/σ — একটি মান গড় থেকে কত পরিমিত ব্যবধান দূরে তা বলে। z ধনাত্মক মানে গড়ের ওপরে, ঋণাত্মক মানে নিচে; ভিন্ন পরীক্ষার ফল তুলনা করতে z-score কাজে লাগে।"},
    {"সহসম্বন্ধ ও নমুনায়ন", "সহসম্বন্ধ (Correlation)", "দুটি চলক একসঙ্গে বাড়ে/কমে কিনা তা সহসম্বন্ধ সহগ r দিয়ে মাপা হয়; r-এর মান −1 থেকে +1। r ধনাত্মক হলে একই দিকে, ঋণাত্মক হলে বিপরীত দিকে সম্পর্ক; কিন্তু সহসম্বন্ধ মানেই কারণ-ফল নয়।"},
    {"সহসম্বন্ধ ও নমুনায়ন", "নির্ভরণ (Regression)", "একটি চলক থেকে অন্যটির মান অনুমান করতে নির্ভরণ রেখা ব্যবহার হয়, যেমন ŷ = a + bx। ঢাল b বলে x এক একক বাড়লে y গড়ে কত বদলায়; তথ্যের সীমার বাইরে অনুমান (extrapolation) ঝুঁকিপূর্ণ।"},
    {"সহসম্বন্ধ ও নমুনায়ন", "নমুনায়ন পদ্ধতি", "সরল এলোমেলো নমুনায় সবার সমান সুযোগ থাকে; স্তরিত নমুনায় দল ভাগ করে প্রতিটি থেকে নেওয়া হয়; গুচ্ছ নমুনায় পুরো দল বেছে নেওয়া হয়। সুবিধামতো নমুনা সহজ হলেও পক্ষপাতের ঝুঁকি বেশি।"},
    {"সহসম্বন্ধ ও নমুনায়ন", "প্রকল্প যাচাই ও p-value", "শূন্য প্রকল্প ধরে নিয়ে পর্যবেক্ষিত ফল বা তার চেয়ে চরম ফল পাওয়ার সম্ভাবনাই p-value। p ছোট (সাধারণত 0.05-এর কম) হলে ফল তাৎপর্যপূর্ণ বলা হয়; তবে p-value প্রকল্প সত্য হওয়ার সম্ভাবনা নয়।"}
  };
  String statCat="সব", statQuery=""; boolean statAnswer=false; int statQuiz=-1;
  void showStatistics(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  📊 পরিসংখ্যান",22,NAVY,true));
    root.addView(tv("কেন্দ্রীয় প্রবণতা, বিস্তার, সম্ভাবনা, বিন্যাস, সহসম্বন্ধ ও নমুনায়নের মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 গড়, মধ্যক, সম্ভাবনা, দ্বিপদ, সহসম্বন্ধ… খুঁজুন");
    search.setText(statQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){statQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showStatistics());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:STATISTICS)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(statCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(statCat)?grad(0xFF1D4ED8,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{statCat=c;showStatistics();});}
    LinearLayout q=col();q.setBackground(grad(0xFF1D4ED8,0xFF172554,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(statQuiz>=0){String[] g=STATISTICS[statQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(statAnswer)q.addView(tv(g[2],14,0xFFDBEAFE,false),lp(-1,-2,8));
      Button ans=btn(statAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF1D4ED8);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{statAnswer=!statAnswer;showStatistics();});}
    Button rnd=btn(statQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF1D4ED8);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{statQuiz=new Random().nextInt(STATISTICS.length);statAnswer=false;showStatistics();});
    int shown=0;
    for(String[] g:STATISTICS){
      if(!statCat.equals("সব")&&!g[0].equals(statCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:statQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF1D4ED8,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","পরিসংখ্যান");
        n.put("subject","পরিসংখ্যান");n.put("topic",g[0]);n.put("title","📊 "+g[1]);
        n.put("body",g[2]);n.put("tags","পরিসংখ্যান,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF1D4ED8);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("statistics",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("statistics",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — সূত্রের শর্ত ও হিসাবের ধাপের জন্য বোর্ড বই মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }




  // ---------- v6.5.0: শারীরিক শিক্ষা ও ক্রীড়া quick revision ----------
  static final String[][] PHYSICAL_ED={
    {"ভিত্তি ও স্বাস্থ্য", "শারীরিক শিক্ষা কাকে বলে", "শরীরকে সুস্থ, সবল ও কর্মক্ষম রাখতে পরিকল্পিত শারীরিক কার্যক্রমের মাধ্যমে জ্ঞান, দক্ষতা ও অভ্যাস গড়ে তোলাই শারীরিক শিক্ষা। এর লক্ষ্য শুধু খেলা নয় — শারীরিক, মানসিক ও সামাজিক বিকাশ একসঙ্গে।"},
    {"ভিত্তি ও স্বাস্থ্য", "শারীরিক সক্ষমতার উপাদান", "স্বাস্থ্য-সম্পর্কিত সক্ষমতার পাঁচ উপাদান: হৃদ্‌-শ্বসন সহনশীলতা, পেশির শক্তি, পেশির সহনশীলতা, নমনীয়তা ও দেহের গঠন। দক্ষতা-সম্পর্কিত উপাদানে আছে গতি, ক্ষিপ্রতা, ভারসাম্য, সমন্বয় ও প্রতিক্রিয়া সময়।"},
    {"ভিত্তি ও স্বাস্থ্য", "ব্যায়ামের উপকারিতা", "নিয়মিত ব্যায়ামে হৃদ্‌যন্ত্র ও ফুসফুস শক্তিশালী হয়, ওজন নিয়ন্ত্রণে থাকে, হাড়-পেশি মজবুত হয়, ঘুম ও মন ভালো থাকে এবং ডায়াবেটিস-উচ্চ রক্তচাপের ঝুঁকি কমে। কিশোরদের জন্য প্রতিদিন অন্তত ৬০ মিনিট সক্রিয় থাকা ভালো।"},
    {"ভিত্তি ও স্বাস্থ্য", "ওয়ার্ম-আপ ও কুল-ডাউন", "খেলা/ব্যায়ামের আগে হালকা দৌড় ও স্ট্রেচিংয়ে শরীর গরম করলে আঘাতের ঝুঁকি কমে ও কর্মক্ষমতা বাড়ে। শেষে ধীরে গতি কমিয়ে স্ট্রেচিং করলে পেশির ব্যথা ও শক্তভাব কম হয় — এটাই কুল-ডাউন।"},
    {"শরীর ও পুষ্টি", "পেশি ও হাড়ের কাজ", "হাড় শরীরের কাঠামো ধরে রাখে ও ভেতরের অঙ্গ রক্ষা করে; পেশির সংকোচন-প্রসারণে নড়াচড়া হয়। নিয়মিত ব্যায়ামে হাড়ের ঘনত্ব ও পেশির শক্তি দুটোই বাড়ে, বয়সে হাড় ক্ষয়ের ঝুঁকি কমে।"},
    {"শরীর ও পুষ্টি", "হৃদ্‌স্পন্দন ও ব্যায়ামের মাত্রা", "ব্যায়ামের সময় হৃদ্‌স্পন্দন বেড়ে পেশিতে বেশি অক্সিজেন পৌঁছায়। সর্বোচ্চ হৃদ্‌স্পন্দনের আনুমানিক হিসাব ২২০ − বয়স; মাঝারি মাত্রার ব্যায়ামে এর প্রায় ৫০–৭০% লক্ষ্য রাখা হয়। বুকে ব্যথা/মাথা ঘুরলে থামতে হবে।"},
    {"শরীর ও পুষ্টি", "খেলোয়াড়ের খাদ্য", "শক্তির জন্য শর্করা (ভাত, রুটি), পেশি গঠনে প্রোটিন (ডিম, মাছ, ডাল, দুধ), সঙ্গে শাকসবজি-ফল ও পর্যাপ্ত পানি দরকার। খেলার আগে ভারী খাবার নয়; ঘামে হারানো পানি ও লবণ পূরণে পানি পান জরুরি।"},
    {"শরীর ও পুষ্টি", "পানিশূন্যতা ও সতর্কতা", "ঘামে শরীরের পানি কমলে ক্লান্তি, মাথাব্যথা ও পেশিতে টান ধরে; গুরুতর হলে হিট স্ট্রোক হতে পারে। গরমে খেললে ছায়ায় বিরতি ও অল্প অল্প করে পানি খেতে হবে, তৃষ্ণা পাওয়ার আগেই পান করা ভালো।"},
    {"খেলাধুলার নিয়ম", "ফুটবলের মূল নিয়ম", "প্রতি দলে ১১ জন; হাত দিয়ে বল ধরা শুধু গোলরক্ষকের কাজ (নিজের বক্সে)। অফসাইড, ফাউল, পেনাল্টি, কর্নার ও থ্রো-ইন খেলার মূল নিয়ম; ম্যাচ সাধারণত ৪৫ মিনিটের দুই অর্ধে হয়।"},
    {"খেলাধুলার নিয়ম", "ক্রিকেটের মূল নিয়ম", "প্রতি দলে ১১ জন; এক ওভারে ৬টি বৈধ বল। ব্যাটসম্যান আউট হয় বোল্ড, ক্যাচ, LBW, রান আউট ইত্যাদিতে; নো-বল ও ওয়াইডে অতিরিক্ত রান হয়। ফরম্যাট অনুযায়ী টেস্ট, ওয়ানডে (৫০ ওভার) ও টি-টোয়েন্টি (২০ ওভার) হয়।"},
    {"খেলাধুলার নিয়ম", "ভলিবল ও ব্যাডমিন্টন", "ভলিবলে প্রতি দলে ৬ জন, বল মাটিতে পড়ার আগেই সর্বোচ্চ তিন ছোঁয়ায় প্রতিপক্ষের কোর্টে পাঠাতে হয়। ব্যাডমিন্টনে শাটল নেটের ওপর দিয়ে প্রতিপক্ষের কোর্টে ফেলতে হয়; একক ও দ্বৈত দুইভাবেই খেলা হয়।"},
    {"খেলাধুলার নিয়ম", "অ্যাথলেটিকসের ইভেন্ট", "দৌড় (স্প্রিন্ট, মধ্য ও দীর্ঘ দূরত্ব, হার্ডলস, রিলে), লাফ (লং জাম্প, হাই জাম্প, ট্রিপল জাম্প) ও নিক্ষেপ (শট পুট, ডিসকাস, জ্যাভেলিন) — এই তিন ভাগে অ্যাথলেটিকসের ইভেন্টগুলো পড়ে।"},
    {"প্রশিক্ষণ ও দক্ষতা", "প্রশিক্ষণের নীতি", "ধীরে ধীরে ভার বাড়ানো (overload), নির্দিষ্ট দক্ষতার জন্য নির্দিষ্ট অনুশীলন, বিশ্রাম ও পুনরুদ্ধার, আর নিয়মিততা — এই নীতিগুলো মেনে প্রশিক্ষণ দিলে উন্নতি হয় ও আঘাত কমে। হঠাৎ অতিরিক্ত চাপ দিলে ক্ষতি হয়।"},
    {"প্রশিক্ষণ ও দক্ষতা", "সহনশীলতা বাড়ানো", "লম্বা সময় ধরে মাঝারি গতির দৌড়, সাইক্লিং বা সাঁতারে হৃদ্‌-শ্বসন সহনশীলতা বাড়ে। সপ্তাহে ধীরে ধীরে সময়/দূরত্ব বাড়াতে হয়; একদিন ভারী হলে পরদিন হালকা বা বিশ্রাম রাখা ভালো।"},
    {"প্রশিক্ষণ ও দক্ষতা", "শক্তি ও নমনীয়তা", "নিজের শরীরের ওজন (পুশ-আপ, স্কোয়াট) বা ওজন তুলে পেশির শক্তি বাড়ে; সঠিক ভঙ্গি জরুরি। স্ট্রেচিংয়ে নমনীয়তা বাড়ে — পেশি টানটান করে ১৫–৩০ সেকেন্ড ধরে রাখতে হয়, ঝাঁকুনি দেওয়া যাবে না।"},
    {"প্রশিক্ষণ ও দক্ষতা", "দক্ষতা শেখার ধাপ", "প্রথমে দেখে-শুনে বোঝা, তারপর ধীরে অনুশীলন, ভুল শুধরে বারবার চর্চা, শেষে খেলার চাপের মধ্যে প্রয়োগ — এভাবেই দক্ষতা পাকা হয়। ছোট ছোট অংশে ভাগ করে শিখলে কঠিন দক্ষতাও সহজ হয়।"},
    {"আঘাত ও প্রাথমিক চিকিৎসা", "মচকানো ও টান (RICE)", "মচকানো/পেশিতে টান লাগলে RICE: বিশ্রাম (Rest), বরফ (Ice), চাপ দিয়ে বাঁধা (Compression) ও উঁচু করে রাখা (Elevation)। প্রথম ২৪–৪৮ ঘণ্টা গরম সেঁক বা মালিশ নয়; ব্যথা বেশি হলে চিকিৎসকের কাছে যেতে হবে।"},
    {"আঘাত ও প্রাথমিক চিকিৎসা", "রক্তপাত ও ক্ষত", "ক্ষত থেকে রক্ত পড়লে পরিষ্কার কাপড়ে সরাসরি চাপ দিয়ে ধরে রাখতে হবে, আহত অংশ উঁচুতে রাখলে রক্ত কমে। ক্ষত পরিষ্কার পানিতে ধুয়ে ঢেকে দিতে হয়; গভীর ক্ষত বা রক্ত না থামলে হাসপাতালে নিতে হবে।"},
    {"আঘাত ও প্রাথমিক চিকিৎসা", "অজ্ঞান ও CPR-এর ধারণা", "কেউ অজ্ঞান হলে নিরাপদ জায়গায় শুইয়ে শ্বাস-প্রশ্বাস দেখতে হয়, জোরে সাহায্য ডাকতে হয়। শ্বাস না থাকলে প্রশিক্ষিত ব্যক্তির CPR (বুকে চাপ) জীবন বাঁচাতে পারে — এজন্য প্রশিক্ষণ নেওয়া জরুরি।"},
    {"আঘাত ও প্রাথমিক চিকিৎসা", "খেলায় নিরাপত্তা", "সঠিক জুতা ও সুরক্ষা সরঞ্জাম, সমান ও পরিষ্কার মাঠ, নিয়ম মেনে খেলা এবং নিজের সামর্থ্য বুঝে চাপ নেওয়া — এগুলো আঘাত কমায়। অসুস্থ শরীরে বা প্রচণ্ড গরমে জোর করে খেলা ঠিক নয়।"},
    {"খেলাধুলা ও সমাজ", "খেলাধুলার সামাজিক মূল্য", "দলগত খেলায় সহযোগিতা, নেতৃত্ব, শৃঙ্খলা ও হার-জিত মেনে নেওয়ার মানসিকতা গড়ে ওঠে। খেলাধুলা বিভিন্ন সম্প্রদায়ের মানুষকে এক করে এবং মাদক ও অপরাধ থেকে তরুণদের দূরে রাখতে সাহায্য করে।"},
    {"খেলাধুলা ও সমাজ", "ফেয়ার প্লে ও ক্রীড়া নৈতিকতা", "নিয়ম মেনে, প্রতিপক্ষকে সম্মান করে ও প্রতারণা ছাড়া খেলাই ফেয়ার প্লে। ডোপিং (নিষিদ্ধ ওষুধে শক্তি বাড়ানো) ক্রীড়া নৈতিকতার বিরুদ্ধে এবং স্বাস্থ্যের জন্য ক্ষতিকর; ধরা পড়লে নিষেধাজ্ঞা হয়।"},
    {"খেলাধুলা ও সমাজ", "অলিম্পিক ও বড় আসর", "আধুনিক অলিম্পিক প্রতি চার বছরে হয়; পাঁচটি বলয় পাঁচ মহাদেশের ঐক্য বোঝায়। ফুটবল বিশ্বকাপ, ক্রিকেট বিশ্বকাপ ও এশিয়ান গেমসও বড় আন্তর্জাতিক আসর; বাংলাদেশ ক্রিকেটসহ নানা খেলায় অংশ নেয়।"},
    {"খেলাধুলা ও সমাজ", "নারী ও প্রতিবন্ধী ক্রীড়া", "নারীদের খেলাধুলায় অংশগ্রহণ বাড়ছে এবং তা স্বাস্থ্য ও আত্মবিশ্বাস দুটোই বাড়ায়। প্রতিবন্ধী ক্রীড়াবিদদের জন্য প্যারালিম্পিক হয় — সবার জন্য খেলার সুযোগই অন্তর্ভুক্তিমূলক ক্রীড়ার মূল কথা।"}
  };
  String peCat="সব", peQuery=""; boolean peAnswer=false; int peQuiz=-1;
  void showPhysicalEd(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🏃 শারীরিক শিক্ষা ও ক্রীড়া",22,NAVY,true));
    root.addView(tv("সক্ষমতা, ব্যায়াম, খেলার নিয়ম, প্রশিক্ষণ, আঘাতের প্রাথমিক চিকিৎসা ও ক্রীড়া নৈতিকতার মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 ব্যায়াম, ফুটবল, RICE, অলিম্পিক… খুঁজুন");
    search.setText(peQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){peQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showPhysicalEd());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:PHYSICAL_ED)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(peCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(peCat)?grad(0xFFEA580C,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{peCat=c;showPhysicalEd();});}
    LinearLayout q=col();q.setBackground(grad(0xFFEA580C,0xFF7C2D12,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(peQuiz>=0){String[] g=PHYSICAL_ED[peQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(peAnswer)q.addView(tv(g[2],14,0xFFFFEDD5,false),lp(-1,-2,8));
      Button ans=btn(peAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFFEA580C);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{peAnswer=!peAnswer;showPhysicalEd();});}
    Button rnd=btn(peQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFFEA580C);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{peQuiz=new Random().nextInt(PHYSICAL_ED.length);peAnswer=false;showPhysicalEd();});
    int shown=0;
    for(String[] g:PHYSICAL_ED){
      if(!peCat.equals("সব")&&!g[0].equals(peCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:peQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFFEA580C,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","শারীরিক শিক্ষা ও ক্রীড়া");
        n.put("subject","শারীরিক শিক্ষা ও ক্রীড়া");n.put("topic",g[0]);n.put("title","🏃 "+g[1]);
        n.put("body",g[2]);n.put("tags","শারীরিক শিক্ষা,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFFEA580C);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("physicaled",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("physicaled",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — নিয়ম ও বিস্তারিতের জন্য বোর্ড বই মিলিয়ে নাও; আঘাত গুরুতর হলে চিকিৎসকের কাছে যাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }


  // ---------- v6.6.0: আরবি শিক্ষা quick revision ----------
  static final String[][] ARABIC={
    {"ভাষা ও বর্ণ", "আরবি বর্ণমালা", "আরবি বর্ণ ২৮টি, লেখা হয় ডান থেকে বামে। বেশিরভাগ বর্ণ শব্দের শুরু, মাঝ ও শেষে রূপ বদলায়; আলিফ, দাল, জাল, রা, জা ও ওয়াও — এই ছয়টি বর্ণ পরের বর্ণের সঙ্গে যুক্ত হয় না।"},
    {"ভাষা ও বর্ণ", "হরকত ও তানউইন", "ফাতহা (আ), কাসরা (ই) ও দাম্মা (উ) হলো স্বরচিহ্ন বা হরকত। শব্দের শেষে দুই ফাতহা, দুই কাসরা বা দুই দাম্মা থাকলে তানউইন হয়, উচ্চারণে ‘ন’ ধ্বনি যোগ হয় — যেমন কিতাবুন (একটি বই)।"},
    {"ভাষা ও বর্ণ", "শামসি ও কামারি হরফ", "আল-এর পর শামসি হরফ এলে লাম উচ্চারিত হয় না ও পরের বর্ণে তাশদিদ হয় — আশ-শামস। কামারি হরফে লাম স্পষ্ট পড়া হয় — আল-কামার। শামসি হরফ ১৪টি, বাকি ১৪টি কামারি।"},
    {"ভাষা ও বর্ণ", "মাদ ও দীর্ঘ স্বর", "আলিফ, ওয়াও ও ইয়া দীর্ঘ স্বর তৈরি করে — বা (বা), বু (বুউ), বি (বিই)। সঠিক মাদ না টানলে অর্থ বদলে যেতে পারে, তাই কুরআন তিলাওয়াতে মাদের পরিমাণ শেখা জরুরি।"},
    {"শব্দ ও ব্যাকরণ", "ইসম, ফিইল ও হরফ", "আরবি শব্দ তিন প্রকার: ইসম (বিশেষ্য/সর্বনাম), ফিইল (ক্রিয়া) ও হরফ (অব্যয়)। বাক্যের অর্থ বুঝতে প্রথমে প্রতিটি শব্দ কোন প্রকার তা চেনা ব্যাকরণের ভিত্তি।"},
    {"শব্দ ও ব্যাকরণ", "মুজাক্কার ও মুআন্নাস", "পুংলিঙ্গকে মুজাক্কার ও স্ত্রীলিঙ্গকে মুআন্নাস বলে। অনেক স্ত্রীলিঙ্গ শব্দের শেষে তা মারবুতা (ة) থাকে — মাদরাসা, সাইয়ারা। বিশেষণ ও ক্রিয়া লিঙ্গ অনুযায়ী মিলিয়ে বসে।"},
    {"শব্দ ও ব্যাকরণ", "একবচন, দ্বিবচন, বহুবচন", "আরবিতে একবচন, দ্বিবচন (দুটি) ও বহুবচন আলাদা। দ্বিবচনে শেষে আনি/আইনি যোগ হয় — কিতাবানি (দুটি বই)। বহুবচন সুস্থ (নিয়মিত) ও ভাঙা (অনিয়মিত) দুই ধরনের হয়।"},
    {"শব্দ ও ব্যাকরণ", "সর্বনাম (দামির)", "আনা (আমি), আনতা (তুমি-পুং), আনতি (তুমি-স্ত্রী), হুয়া (সে-পুং), হিয়া (সে-স্ত্রী), নাহনু (আমরা), হুম (তারা)। ক্রিয়ার শেষেও সর্বনাম যুক্ত হয়ে আসে, তাই আলাদা সর্বনাম না থাকলেও কর্তা বোঝা যায়।"},
    {"বাক্য গঠন", "ইসমিয়া ও ফিইলিয়া বাক্য", "বিশেষ্য দিয়ে শুরু বাক্য জুমলা ইসমিয়া — আল-কিতাবু জাদিদুন (বইটি নতুন)। ক্রিয়া দিয়ে শুরু বাক্য জুমলা ফিইলিয়া — কাতাবা আত-তালিবু (ছাত্রটি লিখল)। দুই ধরনের গঠন চেনা জরুরি।"},
    {"বাক্য গঠন", "মুবতাদা ও খবর", "ইসমিয়া বাক্যে প্রথম অংশ মুবতাদা (যার সম্পর্কে বলা হচ্ছে) ও দ্বিতীয় অংশ খবর (যা বলা হচ্ছে)। দুটোতেই সাধারণত দাম্মা থাকে এবং লিঙ্গ-বচনে মিল থাকে।"},
    {"বাক্য গঠন", "ইদাফা (সম্বন্ধ)", "দুটি বিশেষ্যের সম্বন্ধকে ইদাফা বলে — কিতাবুত-তালিবি (ছাত্রের বই)। প্রথম শব্দে আল- ও তানউইন থাকে না, দ্বিতীয় শব্দে কাসরা হয়। বাংলা ‘এর’ দিয়ে অনুবাদ হয়।"},
    {"বাক্য গঠন", "অতীত ও বর্তমান ক্রিয়া", "মাদি (অতীত): কাতাবা = সে লিখল। মুদারি (বর্তমান/ভবিষ্যৎ): ইয়াকতুবু = সে লেখে/লিখবে। মুদারির শুরুতে আ, তা, ইয়া, নুন — এই চার হরফের একটি বসে।"},
    {"ক্রিয়া ও রূপ", "আমর ও নাহি", "আদেশ বোঝাতে ফিইল আমর — উকতুব (লেখো), ইকরা (পড়ো)। নিষেধে লা + মুদারি — লা তাকতুব (লিখো না)। আমর সাধারণত মুদারি থেকে তৈরি হয়।"},
    {"ক্রিয়া ও রূপ", "মাসদার ও ইসমে ফায়িল", "মাসদার ক্রিয়ার মূল অর্থবাচক বিশেষ্য — কিতাবা (লেখা), কিরাআ (পড়া)। ইসমে ফায়িল কর্তা বোঝায় — কাতিব (লেখক), কারি (পাঠক)। একই মূল ধাতু থেকে অনেক শব্দ তৈরি হয়।"},
    {"ক্রিয়া ও রূপ", "মূল ধাতু (জজর)", "বেশিরভাগ আরবি শব্দ তিন অক্ষরের মূল থেকে তৈরি — ক-ত-ব থেকে কিতাব, কাতিব, মাকতাবা, মাকতুব। মূল চিনলে অপরিচিত শব্দের অর্থ আন্দাজ করা সহজ হয়।"},
    {"ক্রিয়া ও রূপ", "না-বোধক ও প্রশ্ন", "অতীতে না বোঝাতে মা, বর্তমানে লা, ভবিষ্যতে লান ব্যবহার হয়। প্রশ্নে হাল/আ (কি), মান (কে), মা (কী), আইনা (কোথায়), মাতা (কখন), কাইফা (কেমন) বসে।"},
    {"সাহিত্য ও ইতিহাস", "আরবি ভাষার বিস্তার", "আরবি সেমিটিক ভাষা পরিবারের, বিশ্বের বহু দেশের সরকারি ভাষা এবং জাতিসংঘের ছয়টি সরকারি ভাষার একটি। কুরআনের ভাষা হওয়ায় মুসলিম বিশ্বে এর বিশেষ গুরুত্ব রয়েছে।"},
    {"সাহিত্য ও ইতিহাস", "ফুসহা ও আঞ্চলিক আরবি", "বই-সংবাদ-শিক্ষার প্রমিত আরবিকে ফুসহা বলে; দৈনন্দিন কথায় অঞ্চলভেদে মিশরি, শামি, খালিজি ইত্যাদি উপভাষা চলে। পড়াশোনা ও পরীক্ষায় ফুসহাই শেখা হয়।"},
    {"সাহিত্য ও ইতিহাস", "আরবি সাহিত্যের ধারা", "প্রাচীন কবিতা (মুআল্লাকাত) থেকে আধুনিক উপন্যাস পর্যন্ত আরবি সাহিত্য সমৃদ্ধ। ইমরুল কায়স প্রাচীন কবি, নজিব মাহফুজ নোবেলজয়ী ঔপন্যাসিক। বাংলা ভাষায়ও বহু আরবি শব্দ এসেছে।"},
    {"সাহিত্য ও ইতিহাস", "বাংলায় আরবি শব্দ", "কিতাব, কলম, দুনিয়া, খবর, হিসাব, তারিখ, আইন, আদালত — এমন শত শত আরবি শব্দ বাংলায় মিশে গেছে। এগুলো চিনলে আরবি শব্দভাণ্ডার শেখা সহজ হয়।"},
    {"দৈনন্দিন আরবি", "সালাম ও পরিচয়", "আসসালামু আলাইকুম (আপনার ওপর শান্তি বর্ষিত হোক), জবাবে ওয়া আলাইকুমুস সালাম। মা ইসমুকা? (তোমার নাম কী?), ইস্মি… (আমার নাম…), কাইফা হালুকা? (কেমন আছো?), আনা বিখাইর (আমি ভালো আছি)।"},
    {"দৈনন্দিন আরবি", "সংখ্যা", "ওয়াহিদ ১, ইসনান ২, সালাসা ৩, আরবাআ ৪, খামসা ৫, সিত্তা ৬, সাবআ ৭, সামানিয়া ৮, তিসআ ৯, আশারা ১০। আরবি সংখ্যা লেখায় এখন বিশ্বজুড়ে প্রচলিত অঙ্কগুলোই ব্যবহৃত হয়।"},
    {"দৈনন্দিন আরবি", "দিন ও সময়", "আল-ইয়াওম (আজ), গাদান (আগামীকাল), আমস (গতকাল)। সপ্তাহের দিন: আস-সাবত (শনিবার) থেকে আল-জুমুআ (শুক্রবার)। কামিস-সাআ? মানে কয়টা বাজে?"},
    {"দৈনন্দিন আরবি", "কৃতজ্ঞতা ও বিদায়", "শুকরান (ধন্যবাদ), আফওয়ান (মাফ করবেন/স্বাগতম), মিন ফাদলিক (অনুগ্রহ করে), মাআস সালামা (বিদায়), ইলা লিকা (আবার দেখা হবে), ইনশাআল্লাহ (আল্লাহ চাইলে)।"}
  };
  String arCat="সব", arQuery=""; boolean arAnswer=false; int arQuiz=-1;
  void showArabic(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));hr.addView(back);
    back.setOnClickListener(v->showHome());
    hr.addView(tv("  🕌 আরবি শিক্ষা",22,NAVY,true));
    root.addView(tv("বর্ণ ও উচ্চারণ, শব্দ ও ব্যাকরণ, বাক্য গঠন, সাহিত্য ও দৈনন্দিন আরবির মূল কথা এক জায়গায় — কার্ডে চাপ দিলে কপি, ‘নোটে সেভ’ দিলে নিজের খাতায় যাবে।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 বর্ণ, ইদাফা, সর্বনাম, সংখ্যা… খুঁজুন");
    search.setText(arQuery);search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());
    search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){arQuery=a.toString();}
      public void afterTextChanged(Editable a){}});
    Button go=btn("খুঁজুন",PURPLE,Color.WHITE);root.addView(go,lp(-1,dp(48),8));
    go.setOnClickListener(v->showArabic());
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    java.util.Set<String> cats=new java.util.LinkedHashSet<>();cats.add("সব");
    for(String[] g:ARABIC)cats.add(g[0]);
    for(String c:cats){TextView chip=tv(c,13,c.equals(arCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(arCat)?grad(0xFF0E7490,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{arCat=c;showArabic();});}
    LinearLayout q=col();q.setBackground(grad(0xFF0E7490,0xFF164E63,16));pad(q,16,14,16,14);
    root.addView(q,lp(-1,-2,14));
    q.addView(tv("🎲 নিজেকে যাচাই",17,Color.WHITE,true));
    if(arQuiz>=0){String[] g=ARABIC[arQuiz];
      q.addView(tv(g[0]+" › "+g[1]+" — মূল কথা মনে করে বলো, তারপর উত্তর দেখো।",14,Color.WHITE,false),lp(-1,-2,6));
      if(arAnswer)q.addView(tv(g[2],14,0xFFCFFAFE,false),lp(-1,-2,8));
      Button ans=btn(arAnswer?"উত্তর লুকাও":"উত্তর দেখো",Color.WHITE,0xFF0E7490);
      q.addView(ans,lp(-1,dp(48),10));
      ans.setOnClickListener(v->{arAnswer=!arAnswer;showArabic();});}
    Button rnd=btn(arQuiz>=0?"🎲 আরেকটা প্রশ্ন":"🎲 এলোমেলো প্রশ্ন নাও",Color.WHITE,0xFF0E7490);
    q.addView(rnd,lp(-1,dp(48),8));
    rnd.setOnClickListener(v->{arQuiz=new Random().nextInt(ARABIC.length);arAnswer=false;showArabic();});
    int shown=0;
    for(String[] g:ARABIC){
      if(!arCat.equals("সব")&&!g[0].equals(arCat))continue;
      String hay=(g[0]+" "+g[1]+" "+g[2]).toLowerCase();
      boolean ok=true;
      for(String w:arQuery.trim().toLowerCase().split("\\s+"))if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(!ok)continue;shown++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(g[0],12,0xFF0E7490,true));
      card.addView(tv(g[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(g[2],14,MUT,false),lp(-1,-2,5));
      LinearLayout act=row();card.addView(act,lp(-1,-2,10));
      Button save=btn("📝 নোটে সেভ",PURPLE,Color.WHITE);save.setTextSize(13);
      act.addView(save,new LinearLayout.LayoutParams(0,dp(48),1));
      save.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
        n.put("id",UUID.randomUUID().toString());n.put("book","আরবি শিক্ষা");
        n.put("subject","আরবি শিক্ষা");n.put("topic",g[0]);n.put("title","🕌 "+g[1]);
        n.put("body",g[2]);n.put("tags","আরবি শিক্ষা,"+g[0]);n.put("img","");
        n.put("ts",t);n.put("createdAt",t);notes.put(n);logActivity("create");save();
        toast("নোটে সেভ হয়েছে 📝");showDetail(n);
      }catch(Exception e){toast("সেভ হয়নি");}});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(8),1));
      Button copy=btn("📋 কপি",Color.WHITE,0xFF0E7490);copy.setTextSize(13);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(48),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("arabic",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
      card.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("arabic",g[0]+" › "+g[1]+"\n"+g[2]));toast("কপি হয়েছে ✓");});
    }
    if(shown==0)root.addView(tv("এই খোঁজে কিছু পাওয়া যায়নি — অন্য শব্দে খুঁজে দেখো।",15,MUT,false),lp(-1,-2,18));
    root.addView(tv("সৎ কথা: এটা quick revision-এর সারসংক্ষেপ — উচ্চারণ ও বিস্তারিতের জন্য বোর্ড বই ও শিক্ষকের কাছে মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }



  // ---------- v6.7.0: Revision Library (all study modules in one searchable place) ----------
  String libQuery="", libCat="সব";
  Object[][] revisionModules(){
    java.util.List<Object[]> r=new ArrayList<>();
    for(Object[] m:allRevisionModules())if(levelShows((String)m[0]))r.add(m);
    return r.toArray(new Object[0][]);
  }
  Object[][] allRevisionModules(){return new Object[][]{
    {"ai-assistant","🤖 AI পড়ার সহকারী","বাংলায় ব্যাখ্যা, নোটের সারাংশ ও কুইজ — নিজের Gemini API key দিয়ে","পড়ার সরঞ্জাম",0xFF7C3AED,(Runnable)this::showAiAssistant},
    {"calculator","🧮 ক্যালকুলেটর","বৈজ্ঞানিক হিসাব — sin/cos/tan, log, sqrt, pi","শিক্ষা সরঞ্জাম",0xFF4F46E5,(Runnable)this::showCalculator},
    {"ruler","📏 স্কেল / রুলার","পর্দায় cm ও inch স্কেল, দুই চিহ্নের দূরত্ব মাপা","শিক্ষা সরঞ্জাম",0xFF0D9488,(Runnable)this::showRuler},
    {"slide-rule","🎚️ স্লাইড রুল","C/D log স্কেল টেনে গুণ-ভাগ অনুশীলন","শিক্ষা সরঞ্জাম",0xFFB45309,(Runnable)this::showSlideRule},
    {"vernier","🔩 ভার্নিয়ার স্কেল","ভার্নিয়ার ক্যালিপার্সে 0.1 mm পর্যন্ত পাঠ","শিক্ষা সরঞ্জাম",0xFF0369A1,(Runnable)this::showVernier},
    {"protractor","📐 চাঁদা / প্রট্র্যাক্টর","বাহু টেনে কোণ মাপা","শিক্ষা সরঞ্জাম",0xFF7C3AED,(Runnable)this::showProtractor},
    {"chem-tools","⚗️ রসায়নের টুল","মোলার ভর, pH/pOH, লঘুকরণ ও মোল হিসাব","শিক্ষা সরঞ্জাম",0xFF059669,(Runnable)this::showChemTools},
    {"periodic-table","🧪 পর্যায় সারণি","মৌলের প্রতীক, নাম ও পারমাণবিক ভর খোঁজা","শিক্ষা সরঞ্জাম",0xFF0F766E,(Runnable)this::showPeriodic},
    {"global-search","🔎 সব খুঁজুন","নিজের নোট আর সব পড়ার মডিউল এক search-এ","পড়ার সরঞ্জাম",0xFF0F766E,(Runnable)this::showGlobalSearch},
    {"random-revision","🎲 এলোমেলো revision","Due/কঠিন/গুরুত্বপূর্ণ নোট ও মডিউল থেকে একটা করে","পড়ার সরঞ্জাম",0xFFBE123C,(Runnable)this::showRandomRevision},
    {"weak-spots","🎯 দুর্বল জায়গা","কোন বিষয়/টপিকে due, কঠিন ও শিখছি নোট জমেছে","পড়ার সরঞ্জাম",0xFF9A3412,(Runnable)this::showWeakSpots},
    {"study-diary","📔 পড়ার ডায়েরি","প্রতিদিনের পড়া, মিনিট ও আত্মবিশ্বাসের হিসাব","পড়ার সরঞ্জাম",0xFF0E7490,(Runnable)this::showStudyDiary},
    {"weekly-goal","🗓️ সাপ্তাহিক পড়ার লক্ষ্য","ডায়েরির মিনিট থেকে সপ্তাহের লক্ষ্য ও প্রতিদিন কত বাকি","পড়ার সরঞ্জাম",0xFF155E75,(Runnable)this::showWeeklyGoal},
    {"monthly-report","📈 মাসিক পড়ার report","শেষ ৩০ দিনের মিনিট, ধারাবাহিকতা ও বিষয় অনুযায়ী হিসাব","পড়ার সরঞ্জাম",0xFF0369A1,(Runnable)this::showMonthlyReport},
    {"note-health","🩺 নোটের স্বাস্থ্য পরীক্ষা","হারানো ছবি, খালি/ডুপ্লিকেট নোট, পুরোনো backup ও অপ্রয়োজনীয় ফাইল যাচাই","পড়ার সরঞ্জাম",0xFF0F766E,(Runnable)this::showNoteHealth},
    {"smart-plan","🧭 আজকের স্মার্ট plan","Due revision, হোমওয়ার্ক, ভুল ও সাপ্তাহিক লক্ষ্য মিলিয়ে আজকের ক্রম","পড়ার সরঞ্জাম",0xFF1D4ED8,(Runnable)this::showSmartPlan},
    {"revision-sprint","🏃 ৭ দিনের revision sprint","Due/শিখছি/পুরোনো নোট ৭ দিনে ভাগ করে দিনভিত্তিক plan","পড়ার সরঞ্জাম",0xFF7C2D12,(Runnable)this::showRevisionSprint},
    {"practice-sheet","✍️ অনুশীলনী প্রশ্নপত্র","নিজের নোট থেকে প্রশ্ন, উত্তর লুকানো, পারলাম/পারলাম না হিসাব","পড়ার সরঞ্জাম",0xFF065F46,(Runnable)this::showPracticeSheet},
    {"one-page-summary","📄 এক পৃষ্ঠার সারাংশ","বিষয় বেছে দরকারি নোটের মূল লাইন এক পৃষ্ঠায়, কপি/সেভ","পড়ার সরঞ্জাম",0xFF7C2D12,(Runnable)this::showOnePageSummary},
    {"viva","🎤 মৌখিক পরীক্ষা","একটা করে প্রশ্ন, মুখে উত্তর, ২/১/০ নম্বর ও দুর্বল নোটে reminder","পড়ার সরঞ্জাম",0xFFBE123C,(Runnable)this::showViva},
    {"cq-practice","✒️ CQ লেখার অনুশীলন","ক/খ/গ/ঘ কাঠামো, খসড়া লেখা, checklist থেকে ১০-এ নম্বর ও দুর্বল নোটে reminder","পড়ার সরঞ্জাম",0xFF0F766E,(Runnable)this::showCqPractice},
    {"target-practice","🎯 লক্ষ্য অনুশীলন","বিষয় বেছে ৮টা নোটের session, ফলাফল থেকে reminder ও সেরা score","পড়ার সরঞ্জাম",0xFF7C3AED,(Runnable)this::showTargetPractice},
    {"today","🎯 আজকের পড়া","Due revision, শিখছি/প্রিয় ও অনেকদিন না-পড়া নোটের queue","পড়ার সরঞ্জাম",PURPLE,(Runnable)this::showTodayQueue},
    {"flashcard","🃏 Flashcard","নোট থেকে auto card ও নিজের প্রশ্ন-উত্তর card","পড়ার সরঞ্জাম",PURPLE,(Runnable)this::showFlashcards},
    {"quiz","❓ Quiz","নিজের নোট থেকে MCQ অনুশীলন ও score","পড়ার সরঞ্জাম",PURPLE,(Runnable)this::startQuiz},
    {"focus","⏱️ Focus timer","15/25/50/90 মিনিট মনোযোগ দিয়ে পড়া","পড়ার সরঞ্জাম",0xFF059669,(Runnable)this::showFocus},
    {"planner","🗓️ পড়ার plan","আজকের কাজ ও পরীক্ষার countdown","পড়ার সরঞ্জাম",PURPLE,(Runnable)this::showPlanner},
    {"goals","🏆 লক্ষ্য ও অর্জন","আজকের পয়েন্ট, badge ও বিষয়ের অগ্রগতি","পড়ার সরঞ্জাম",0xFF7C3AED,(Runnable)this::showGoals},
    {"stats","📊 পড়ার হিসাব","Streak, revision, নোট খোলা ও সাপ্তাহিক activity","পড়ার সরঞ্জাম",BLUE,(Runnable)this::showStats},
    {"calendar","📅 পড়ার ক্যালেন্ডার","পড়ার দিন ও দৈনিক reminder","পড়ার সরঞ্জাম",0xFF059669,(Runnable)this::showCalendar},
    {"routine","🗓️ ক্লাস রুটিন ও হোমওয়ার্ক","সাপ্তাহিক রুটিন ও বাকি হোমওয়ার্ক","পড়ার সরঞ্জাম",0xFF7C3AED,(Runnable)this::showRoutineHomework},
    {"formula","🧮 সূত্রের খাতা ও একক রূপান্তর","HSC সূত্র ও দরকারি unit conversion","বিজ্ঞান",0xFF0F766E,(Runnable)this::showFormulas},
    {"mock","📝 মক পরীক্ষা ও ক্যালকুলেটর","সময় ধরে পরীক্ষার অনুশীলন ও calculator","পড়ার সরঞ্জাম",0xFFDC2626,(Runnable)this::showMockCalc},
    {"gpa","🎓 GPA হিসাব ও পর্যায় সারণি","SSC/HSC grade point ও মৌলের তথ্য","বিজ্ঞান",0xFF0F766E,(Runnable)this::showGpaPeriodic},
    {"ict-tools","💻 ICT সংখ্যা পদ্ধতি ও লজিক গেট","Binary/octal/hex রূপান্তর ও truth table","বিজ্ঞান",0xFF0F766E,(Runnable)this::showIct},
    {"syllabus","📚 HSC অধ্যায় checklist","কোন অধ্যায় শেষ, কতটুকু বাকি","পড়ার সরঞ্জাম",0xFF7C3AED,(Runnable)this::showSyllabus},
    {"mistakes","🧯 ভুলের খাতা","পরীক্ষা ও অনুশীলনের ভুল ধরে ঠিক করা","পড়ার সরঞ্জাম",0xFFDC2626,(Runnable)this::showMistakes},
    {"exam-ready","🧭 পরীক্ষার প্রস্তুতি","বাকি অধ্যায়, ভুল ও revision মিলিয়ে plan","পড়ার সরঞ্জাম",0xFFB45309,(Runnable)this::showExamReady},
    {"bangla-grammar","📖 বাংলা ব্যাকরণ","সমাস, কারক, সন্ধি, উপসর্গ ও বাক্য","ভাষা",0xFF9D174D,(Runnable)this::showBanglaGrammar},
    {"bangla-literature","📚 বাংলা সাহিত্য","গদ্য, কবিতা, লালসালু ও সিরাজউদ্দৌলা","ভাষা",0xFF9A3412,(Runnable)this::showBanglaLiterature},
    {"english-vocab","🔤 English শব্দভাণ্ডার","HSC দরকারি শব্দ, অর্থ, synonym ও উদাহরণ","ভাষা",0xFF2563EB,(Runnable)this::showVocab},
    {"english-grammar","✍️ English Grammar","Tense, voice, narration, modifier ও writing","ভাষা",0xFF6D28D9,(Runnable)this::showEnglishGrammar},
    {"arabic","🕌 আরবি শিক্ষা","বর্ণ, ব্যাকরণ, বাক্য, সাহিত্য ও দৈনন্দিন আরবি","ভাষা",0xFF0E7490,(Runnable)this::showArabic},
    {"biology","🧬 জীববিজ্ঞান","কোষ, জিন, মানবদেহ, উদ্ভিদ ও পরিবেশ","বিজ্ঞান",0xFF15803D,(Runnable)this::showBiology},
    {"chemistry","⚗️ রসায়ন","মোল, pH, জারণ-বিজারণ ও জৈব রসায়ন","বিজ্ঞান",0xFF0369A1,(Runnable)this::showChemistry},
    {"physics","🚀 পদার্থবিজ্ঞান","ভেক্টর, বল, শক্তি, তড়িৎ ও আলো","বিজ্ঞান",0xFF4338CA,(Runnable)this::showPhysics},
    {"higher-math","📐 উচ্চতর গণিত","ম্যাট্রিক্স, ক্যালকুলাস ও জটিল সংখ্যা","বিজ্ঞান",0xFFBE123C,(Runnable)this::showHigherMath},
    {"ict-revision","🌐 ICT","নেটওয়ার্ক, HTML, C প্রোগ্রামিং ও ডাটাবেস","বিজ্ঞান",0xFF0F766E,(Runnable)this::showIctRevision},
    {"statistics","📊 পরিসংখ্যান","গড়, বিস্তার, সম্ভাবনা ও বিন্যাস","বিজ্ঞান",0xFF1D4ED8,(Runnable)this::showStatistics},
    {"agriculture","🌾 কৃষি শিক্ষা","মাটি, ফসল, সেচ ও খামার","বিজ্ঞান",0xFF15803D,(Runnable)this::showAgriculture},
    {"home-science","🏠 গার্হস্থ্য বিজ্ঞান","খাদ্য, পুষ্টি, শিশু বিকাশ ও গৃহ","বিজ্ঞান",0xFFBE185D,(Runnable)this::showHomeScience},
    {"physical-ed","🏃 শারীরিক শিক্ষা ও ক্রীড়া","ব্যায়াম, খেলার নিয়ম, প্রশিক্ষণ ও প্রাথমিক চিকিৎসা","বিজ্ঞান",0xFFEA580C,(Runnable)this::showPhysicalEd},
    {"general-knowledge","🌍 সাধারণ জ্ঞান","বাংলাদেশ ও বিশ্বের দরকারি তথ্য","মানবিক",0xFF065F46,(Runnable)this::showGeneralKnowledge},
    {"geography","🗺️ ভূগোল ও পরিবেশ","পৃথিবী, জলবায়ু, বাংলাদেশ ও দুর্যোগ","মানবিক",0xFF0E7490,(Runnable)this::showGeography},
    {"civics","🏛️ পৌরনীতি ও সুশাসন","রাষ্ট্র, সংবিধান, গণতন্ত্র ও অধিকার","মানবিক",0xFF7C2D12,(Runnable)this::showCivics},
    {"history","🏺 ইতিহাস","বাংলা, ভাষা আন্দোলন ও মুক্তিযুদ্ধ","মানবিক",0xFF92400E,(Runnable)this::showHistory},
    {"logic","🧠 যুক্তিবিদ্যা","যুক্তি, অনুমান ও সত্য সারণি","মানবিক",0xFF155E75,(Runnable)this::showLogic},
    {"psychology","🧩 মনোবিজ্ঞান","মন, শিখন, স্মৃতি ও ব্যক্তিত্ব","মানবিক",0xFF7E22CE,(Runnable)this::showPsychology},
    {"sociology","👥 সমাজবিজ্ঞান","সমাজ, সংস্কৃতি, পরিবার ও পরিবর্তন","মানবিক",0xFF9A3412,(Runnable)this::showSociology},
    {"islam","🕌 ইসলাম শিক্ষা","ঈমান, ইবাদত, আখলাক ও ইতিহাস","মানবিক",0xFF166534,(Runnable)this::showIslam},
    {"social-work","🤝 সমাজকর্ম","পদ্ধতি, সামাজিক সমস্যা, কল্যাণ ও নিরাপত্তা","মানবিক",0xFF0F766E,(Runnable)this::showSocialWork},
    {"economics","💹 অর্থনীতি","বাজার, ব্যাংক, মুদ্রাস্ফীতি ও বাজেট","ব্যবসায়",0xFF166534,(Runnable)this::showEconomics},
    {"accounting","🧾 হিসাববিজ্ঞান","ডেবিট-ক্রেডিট, রেওয়ামিল ও আর্থিক বিবরণী","ব্যবসায়",0xFF0F766E,(Runnable)this::showAccounting},
    {"business","💼 ব্যবসায় সংগঠন ও ব্যবস্থাপনা","উদ্যোক্তা, কোম্পানি, পরিকল্পনা ও নেতৃত্ব","ব্যবসায়",0xFF7C2D12,(Runnable)this::showBusiness},
    {"finance","🏦 ফিন্যান্স, ব্যাংকিং ও বীমা","সময়মূল্য, NPV, ব্যাংক ও বীমা","ব্যবসায়",0xFF065F46,(Runnable)this::showFinance},
    {"marketing","📣 বিপণন","পণ্য, মূল্য, বণ্টন ও প্রচার","ব্যবসায়",0xFF9D174D,(Runnable)this::showMarketing}
  };}
  Set<String> libFavorites(){return new LinkedHashSet<>(prefs().getStringSet("libraryFavorites",new LinkedHashSet<>()));}
  List<String> libRecent(){List<String> r=new ArrayList<>();try{JSONArray a=new JSONArray(prefs().getString("libraryRecent","[]"));
    for(int i=0;i<a.length();i++){String id=a.optString(i);if(!id.isEmpty()&&!r.contains(id))r.add(id);}}catch(Exception e){}return r;}
  void openLibraryModule(Object[] m){
    List<String> recent=libRecent();recent.remove((String)m[0]);recent.add(0,(String)m[0]);
    while(recent.size()>8)recent.remove(recent.size()-1);
    prefs().edit().putString("libraryRecent",new JSONArray(recent).toString()).apply();
    ((Runnable)m[5]).run();
  }
  void showRevisionLibrary(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setContentDescription("হোমে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  📚 Revision Library",22,NAVY,true));
    root.addView(tv(levelName()+" level-এর বিষয় ও পড়ার সরঞ্জাম এক জায়গায়। নাম বা বিষয় লিখে খুঁজুন, ⭐ দিয়ে প্রিয় মডিউল রাখুন — সাম্প্রতিক খোলাগুলোও মনে থাকবে।",13,MUT,false),lp(-1,-2,8));
    LinearLayout summary=row();summary.setBackground(grad(PURPLE,BLUE,16));pad(summary,16,14,16,14);
    root.addView(summary,lp(-1,-2,14));
    summary.addView(tv("📚 "+levelName()+" • "+revisionModules().length+"টা মডিউল",16,Color.WHITE,true),new LinearLayout.LayoutParams(0,-2,1));
    summary.addView(tv("⭐ "+libFavorites().size()+"  •  🕘 "+libRecent().size(),14,Color.WHITE,true));
    EditText search=new EditText(this);search.setHint("🔍 পদার্থ, ব্যাকরণ, হিসাব, quiz… খুঁজুন");
    search.setText(libQuery);search.setSelection(search.getText().length());
    search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());search.setHintTextColor(mutC());
    search.setTextSize(15);pad(search,16,12,16,12);root.addView(search,lp(-1,-2,12));
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,12,0,4);hs.addView(chips);root.addView(hs);
    String[] cats={"সব","⭐ প্রিয়","🕘 সাম্প্রতিক","পড়ার সরঞ্জাম","বিজ্ঞান","মানবিক","ব্যবসায়","ভাষা"};
    for(String c:cats){TextView chip=tv(c,13,c.equals(libCat)?Color.WHITE:NAVY,true);
      chip.setBackground(c.equals(libCat)?grad(PURPLE,BLUE,20):cardBg(cardC(),20));
      pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(chip,cp);
      chip.setOnClickListener(v->{libCat=c;showRevisionLibrary();});}
    LinearLayout listBox=col();root.addView(listBox);
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){libQuery=a.toString();renderLibraryModules(listBox);}
      public void afterTextChanged(Editable a){}});
    renderLibraryModules(listBox);
    setContentView(sv);
  }
  void renderLibraryModules(LinearLayout listBox){
    listBox.removeAllViews();
    Set<String> favs=libFavorites();List<String> recent=libRecent();
    List<Object[]> shown=new ArrayList<>();
    for(Object[] m:revisionModules()){
      String id=(String)m[0],title=(String)m[1],desc=(String)m[2],cat=(String)m[3];
      if(libCat.equals("⭐ প্রিয়")&&!favs.contains(id))continue;
      if(libCat.equals("🕘 সাম্প্রতিক")&&!recent.contains(id))continue;
      if(!libCat.equals("সব")&&!libCat.equals("⭐ প্রিয়")&&!libCat.equals("🕘 সাম্প্রতিক")&&!libCat.equals(cat))continue;
      String hay=(title+" "+desc+" "+cat).toLowerCase(Locale.ROOT);boolean ok=true;
      for(String w:libQuery.trim().toLowerCase(Locale.ROOT).split("\\s+"))
        if(!w.isEmpty()&&!hay.contains(w)){ok=false;break;}
      if(ok)shown.add(m);
    }
    if(libCat.equals("🕘 সাম্প্রতিক"))
      Collections.sort(shown,(a,b)->Integer.compare(recent.indexOf((String)a[0]),recent.indexOf((String)b[0])));
    else Collections.sort(shown,(a,b)->{
      boolean fa=favs.contains((String)a[0]),fb=favs.contains((String)b[0]);
      if(fa!=fb)return fa?-1:1;return ((String)a[1]).compareToIgnoreCase((String)b[1]);});
    listBox.addView(tv(shown.size()+"টা মডিউল দেখাচ্ছে"+(libCat.equals("সব")?"":"  •  "+libCat),13,MUT,true),lp(-1,-2,14));
    if(shown.isEmpty()){
      LinearLayout empty=col();empty.setBackground(cardBg(cardC(),16));pad(empty,18,18,18,18);
      listBox.addView(empty,lp(-1,-2,10));
      empty.addView(tv(libCat.equals("⭐ প্রিয়")?"এখনো কোনো প্রিয় মডিউল নেই":libCat.equals("🕘 সাম্প্রতিক")?"এখনো Library থেকে কিছু খোলা হয়নি":"এই খোঁজে কিছু পাওয়া যায়নি",16,NAVY,true));
      empty.addView(tv("অন্য শব্দে খুঁজুন অথবা সব মডিউল দেখুন।",13,MUT,false),lp(-1,-2,5));
      Button clear=btn("সব মডিউল দেখাও",PURPLE,Color.WHITE);empty.addView(clear,lp(-1,dp(48),12));
      clear.setOnClickListener(v->{libQuery="";libCat="সব";showRevisionLibrary();});
      return;
    }
    for(Object[] m:shown){
      String id=(String)m[0];int color=(Integer)m[4];boolean fav=favs.contains(id);
      LinearLayout card=row();card.setBackground(cardBg(cardC(),16));pad(card,16,14,10,14);
      listBox.addView(card,lp(-1,-2,10));
      LinearLayout text=col();card.addView(text,new LinearLayout.LayoutParams(0,-2,1));
      text.addView(tv((String)m[3]+(recent.contains(id)?"  •  🕘 সাম্প্রতিক":""),12,color,true));
      text.addView(tv((String)m[1],17,NAVY,true),lp(-1,-2,3));
      text.addView(tv((String)m[2],13,MUT,false),lp(-1,-2,4));
      Button star=btn(fav?"⭐":"☆",Color.WHITE,fav?0xFFD97706:MUT);
      star.setTextSize(20);star.setMinWidth(dp(52));star.setMinHeight(dp(52));
      star.setContentDescription(fav?"প্রিয় থেকে সরাও":"প্রিয় করো");card.addView(star);
      star.setOnClickListener(v->{Set<String> f=libFavorites();
        if(f.contains(id)){f.remove(id);toast("প্রিয় থেকে সরানো হয়েছে");}
        else{f.add(id);toast("প্রিয় মডিউলে যোগ হয়েছে ⭐");}
        prefs().edit().putStringSet("libraryFavorites",f).apply();renderLibraryModules(listBox);});
      card.setOnClickListener(v->openLibraryModule(m));
      text.setOnClickListener(v->openLibraryModule(m));
    }
  }

  // ---------- v6.8.0: Global search (notes + study modules together) ----------
  String globalQuery="";
  boolean globalMatch(String hay,String q){
    String h=hay.toLowerCase(Locale.ROOT);
    for(String w:q.trim().toLowerCase(Locale.ROOT).split("\\s+"))
      if(!w.isEmpty()&&!h.contains(w))return false;
    return true;
  }
  String globalSnippet(JSONObject o,String q){
    String body=(o.optString("body")+" "+o.optString("ocrText")).replaceAll("\\s+"," ").trim();
    if(body.isEmpty())return o.optString("book")+" › "+o.optString("subject")+" › "+o.optString("topic");
    String low=body.toLowerCase(Locale.ROOT);int at=-1;
    for(String w:q.trim().toLowerCase(Locale.ROOT).split("\\s+"))
      if(!w.isEmpty()){at=low.indexOf(w);if(at>=0)break;}
    if(at<0)return body.length()>110?body.substring(0,110)+"…":body;
    int a=Math.max(0,at-45),b=Math.min(body.length(),at+85);
    return (a>0?"…":"")+body.substring(a,b)+(b<body.length()?"…":"");
  }
  void rememberGlobalQuery(String q){
    q=q.trim();if(q.length()<2)return;
    List<String> r=new ArrayList<>();
    try{JSONArray a=new JSONArray(prefs().getString("globalRecentQueries","[]"));
      for(int i=0;i<a.length();i++){String x=a.optString(i);
        if(!x.isEmpty()&&!x.equalsIgnoreCase(q)&&!r.contains(x))r.add(x);}}catch(Exception e){}
    r.add(0,q);while(r.size()>8)r.remove(r.size()-1);
    prefs().edit().putString("globalRecentQueries",new JSONArray(r).toString()).apply();
  }
  void showGlobalSearch(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setContentDescription("হোমে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  🔎 সব খুঁজুন",22,NAVY,true));
    root.addView(tv("নিজের নোট আর সব পড়ার মডিউল একসাথে খুঁজুন — শিরোনাম, বই, বিষয়, টপিক, tag, নোটের লেখা ও OCR লেখা সব ধরা হয়।",13,MUT,false),lp(-1,-2,8));
    EditText search=new EditText(this);search.setHint("🔍 ভেক্টর, সমাস, pH, quiz, হিসাব…");
    search.setText(globalQuery);search.setSelection(search.getText().length());
    search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());search.setHintTextColor(mutC());
    search.setTextSize(15);search.setSingleLine(true);pad(search,16,12,16,12);
    root.addView(search,lp(-1,-2,12));
    LinearLayout recentBox=col();root.addView(recentBox);
    LinearLayout listBox=col();root.addView(listBox);
    Runnable renderRecent=()->{
      recentBox.removeAllViews();
      List<String> recent=new ArrayList<>();
      try{JSONArray a=new JSONArray(prefs().getString("globalRecentQueries","[]"));
        for(int i=0;i<a.length();i++)if(!a.optString(i).isEmpty())recent.add(a.optString(i));}catch(Exception e){}
      if(recent.isEmpty()||!globalQuery.trim().isEmpty())return;
      recentBox.addView(tv("🕘 সাম্প্রতিক খোঁজা",13,MUT,true),lp(-1,-2,12));
      HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
      LinearLayout chips=row();pad(chips,0,8,0,2);hs.addView(chips);recentBox.addView(hs);
      for(String q:recent){TextView chip=tv(q,13,NAVY,true);chip.setBackground(cardBg(cardC(),20));
        pad(chip,16,9,16,9);chip.setMinHeight(dp(44));chip.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);
        chips.addView(chip,cp);
        chip.setOnClickListener(v->{globalQuery=q;showGlobalSearch();});}
    };
    search.addTextChangedListener(new TextWatcher(){
      public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){
        globalQuery=a.toString();renderRecent.run();renderGlobalResults(listBox);}
      public void afterTextChanged(Editable a){}});
    search.setOnEditorActionListener((v,actionId,event)->{
      rememberGlobalQuery(globalQuery);renderRecent.run();return false;});
    renderRecent.run();renderGlobalResults(listBox);
    setContentView(sv);
  }
  void renderGlobalResults(LinearLayout listBox){
    listBox.removeAllViews();
    String q=globalQuery.trim();
    List<JSONObject> noteHits=new ArrayList<>();
    if(!q.isEmpty())for(JSONObject o:list()){
      String hay=o.optString("title")+" "+o.optString("book")+" "+o.optString("subject")+" "
        +o.optString("topic")+" "+o.optString("tags")+" "+o.optString("body")+" "+o.optString("ocrText");
      if(globalMatch(hay,q))noteHits.add(o);
      if(noteHits.size()>=30)break;
    }
    List<Object[]> moduleHits=new ArrayList<>();
    if(!q.isEmpty())for(Object[] m:revisionModules()){
      if("global-search".equals(m[0]))continue;
      if(globalMatch(m[1]+" "+m[2]+" "+m[3],q))moduleHits.add(m);
    }
    if(q.isEmpty()){
      LinearLayout empty=col();empty.setBackground(cardBg(cardC(),16));pad(empty,18,18,18,18);
      listBox.addView(empty,lp(-1,-2,14));
      empty.addView(tv("কী খুঁজছেন লিখুন",16,NAVY,true));
      empty.addView(tv(list().size()+"টা নোট আর "+(revisionModules().length-1)+"টা পড়ার মডিউল থেকে একসাথে খোঁজা হবে।",13,MUT,false),lp(-1,-2,5));
      return;
    }
    listBox.addView(tv("📝 নোট — "+noteHits.size()+"টা"+(noteHits.size()>=30?" (প্রথম ৩০টা)":""),15,NAVY,true),lp(-1,-2,16));
    if(noteHits.isEmpty())listBox.addView(tv("এই খোঁজে কোনো নোট মেলেনি।",13,MUT,false),lp(-1,-2,6));
    for(JSONObject o:noteHits){
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      listBox.addView(card,lp(-1,-2,10));
      card.addView(tv(o.optString("book")+" › "+o.optString("subject")+" › "+o.optString("topic"),12,PURPLE,true));
      card.addView(tv(o.optString("title").isEmpty()?"(শিরোনাম নেই)":o.optString("title"),17,NAVY,true),lp(-1,-2,3));
      card.addView(tv(globalSnippet(o,q),13,MUT,false),lp(-1,-2,4));
      card.setOnClickListener(v->{rememberGlobalQuery(q);showDetail(o);});
    }
    listBox.addView(tv("📚 পড়ার মডিউল — "+moduleHits.size()+"টা",15,NAVY,true),lp(-1,-2,18));
    if(moduleHits.isEmpty())listBox.addView(tv("এই খোঁজে কোনো মডিউল মেলেনি।",13,MUT,false),lp(-1,-2,6));
    for(Object[] m:moduleHits){
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      listBox.addView(card,lp(-1,-2,10));
      card.addView(tv((String)m[3],12,(Integer)m[4],true));
      card.addView(tv((String)m[1],17,NAVY,true),lp(-1,-2,3));
      card.addView(tv((String)m[2],13,MUT,false),lp(-1,-2,4));
      card.setOnClickListener(v->{rememberGlobalQuery(q);openLibraryModule(m);});
    }
  }

  // ---------- v6.9.0: Random revision (weak notes first, plus a module) ----------
  int randomWeight(JSONObject o){
    int w=1;long now=System.currentTimeMillis();
    if(o.optLong("remindAt")>0&&o.optLong("remindAt")<=now)w+=5;
    int c=o.optInt("color");if(c==1||c==2||c==5)w+=3;if(c==4)w+=2;
    if(o.optBoolean("fav")||o.optBoolean("pin"))w+=2;
    if("learning".equals(o.optString("mastery")))w+=3;
    if("mastered".equals(o.optString("mastery")))w=1;
    long last=o.optLong("lastOpened");if(last==0||now-last>7L*86400000L)w+=2;
    return w;
  }
  String randomWhy(JSONObject o){
    long now=System.currentTimeMillis();List<String> why=new ArrayList<>();
    if(o.optLong("remindAt")>0&&o.optLong("remindAt")<=now)why.add("⏰ revision due");
    int c=o.optInt("color");if(c>0&&c<LABEL_NAMES.length)why.add(LABEL_NAMES[c]);
    if("learning".equals(o.optString("mastery")))why.add("📖 শিখছি");
    if(o.optBoolean("fav"))why.add("⭐ প্রিয়");
    long last=o.optLong("lastOpened");
    if(last==0)why.add("এখনো খোলা হয়নি");
    else if(now-last>7L*86400000L)why.add("অনেকদিন পড়া হয়নি");
    return why.isEmpty()?"এলোমেলো বাছাই":String.join("  •  ",why);
  }
  void showRandomRevision(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setContentDescription("হোমে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  🎲 এলোমেলো revision",22,NAVY,true));
    String today=new SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(new Date());
    int done=today.equals(prefs().getString("randomRevisionDate",""))?prefs().getInt("randomRevisionCount",0):0;
    root.addView(tv("কী পড়বে ঠিক করতে না পারলে এখান থেকে শুরু করো। Due, কঠিন, গুরুত্বপূর্ণ আর অনেকদিন না-পড়া নোটের আসার সুযোগ বেশি। আজ এলোমেলো revision খুলেছো: "+done+"টা।",13,MUT,false),lp(-1,-2,8));
    List<JSONObject> pool=new ArrayList<>();
    for(JSONObject o:list())for(int i=0;i<randomWeight(o);i++)pool.add(o);
    java.util.Random rnd=new java.util.Random();
    if(pool.isEmpty()){
      LinearLayout empty=col();empty.setBackground(cardBg(cardC(),16));pad(empty,18,18,18,18);
      root.addView(empty,lp(-1,-2,14));
      empty.addView(tv("এখনো কোনো নোট নেই",16,NAVY,true));
      empty.addView(tv("নোট বানালে এখানে এলোমেলো revision আসবে। ততক্ষণ নিচের মডিউলটা পড়তে পারো।",13,MUT,false),lp(-1,-2,5));
    }else{
      JSONObject o=pool.get(rnd.nextInt(pool.size()));
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,18,16,18,16);
      root.addView(card,lp(-1,-2,14));
      card.addView(tv("📝 আজকের এলোমেলো নোট",13,0xFFBE123C,true));
      card.addView(tv(o.optString("book")+" › "+o.optString("subject")+" › "+o.optString("topic"),12,PURPLE,true),lp(-1,-2,8));
      card.addView(tv(o.optString("title").isEmpty()?"(শিরোনাম নেই)":o.optString("title"),20,NAVY,true),lp(-1,-2,4));
      card.addView(tv(randomWhy(o),13,MUT,false),lp(-1,-2,6));
      String body=o.optString("body").replaceAll("\\s+"," ").trim();
      if(!body.isEmpty())card.addView(tv(body.length()>160?body.substring(0,160)+"…":body,13,MUT,false),lp(-1,-2,8));
      Button open=btn("নোটটা পড়ো →",PURPLE,Color.WHITE);card.addView(open,lp(-1,dp(52),14));
      open.setOnClickListener(v->{
        prefs().edit().putString("randomRevisionDate",today)
          .putInt("randomRevisionCount",done+1).apply();showDetail(o);});
    }
    List<Object[]> mods=new ArrayList<>();
    for(Object[] m:revisionModules())
      if(!"random-revision".equals(m[0])&&!"global-search".equals(m[0]))mods.add(m);
    Object[] m=mods.get(rnd.nextInt(mods.size()));
    LinearLayout mc=col();mc.setBackground(cardBg(cardC(),16));pad(mc,18,16,18,16);
    root.addView(mc,lp(-1,-2,12));
    mc.addView(tv("📚 সঙ্গে এই মডিউলটা",13,(Integer)m[4],true));
    mc.addView(tv((String)m[1],18,NAVY,true),lp(-1,-2,6));
    mc.addView(tv((String)m[2]+"  •  "+m[3],13,MUT,false),lp(-1,-2,5));
    Button openM=btn("মডিউল খোলো →",Color.WHITE,(Integer)m[4]);mc.addView(openM,lp(-1,dp(50),12));
    openM.setOnClickListener(v->openLibraryModule(m));
    Button again=btn("🎲 আরেকটা দাও",0xFFBE123C,Color.WHITE);
    root.addView(again,lp(-1,dp(54),14));again.setOnClickListener(v->showRandomRevision());
    setContentView(sv);
  }

  // ---------- v7.0.0: Weak spots (where to focus next) ----------
  int weakScore(JSONObject o){
    int sc=0;long now=System.currentTimeMillis();
    if(o.optLong("remindAt")>0&&o.optLong("remindAt")<=now)sc+=5;
    int c=o.optInt("color");if(c==5)sc+=4;if(c==1)sc+=3;if(c==2)sc+=2;if(c==4)sc+=1;
    if("learning".equals(o.optString("mastery")))sc+=3;
    if("mastered".equals(o.optString("mastery")))sc-=4;
    long last=o.optLong("lastOpened");
    if(last==0)sc+=2;else if(now-last>14L*86400000L)sc+=3;else if(now-last>7L*86400000L)sc+=2;
    return Math.max(0,sc);
  }
  void showWeakSpots(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setContentDescription("হোমে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  🎯 দুর্বল জায়গা",22,NAVY,true));
    root.addView(tv("কোন বিষয় আর টপিকে বেশি মনোযোগ দরকার, নিজের নোট থেকেই হিসাব করা। Due revision, কঠিন/গুরুত্বপূর্ণ label, শিখছি অবস্থা আর অনেকদিন না-পড়া নোটে পয়েন্ট বেশি; শেখা হয়ে গেলে পয়েন্ট কমে।",13,MUT,false),lp(-1,-2,8));
    // aggregate subject -> [score,notes,due,hard,learning,stale]
    Map<String,int[]> bySubject=new LinkedHashMap<>(),byTopic=new LinkedHashMap<>();
    Map<String,List<JSONObject>> topicNotes=new LinkedHashMap<>();
    int totalScore=0,weakNotes=0;
    for(JSONObject o:list()){
      int sc=weakScore(o);if(sc<=0)continue;
      weakNotes++;totalScore+=sc;
      String subj=o.optString("subject").isEmpty()?"(বিষয় নেই)":o.optString("subject");
      String topic=subj+" › "+(o.optString("topic").isEmpty()?"(টপিক নেই)":o.optString("topic"));
      long now=System.currentTimeMillis();
      for(Map.Entry<String,int[]> e:new Map.Entry[]{
          new AbstractMap.SimpleEntry<>(subj,bySubject.computeIfAbsent(subj,k->new int[6])),
          new AbstractMap.SimpleEntry<>(topic,byTopic.computeIfAbsent(topic,k->new int[6]))}){
        int[] a=e.getValue();a[0]+=sc;a[1]++;
        if(o.optLong("remindAt")>0&&o.optLong("remindAt")<=now)a[2]++;
        if(o.optInt("color")==5||o.optInt("color")==1)a[3]++;
        if("learning".equals(o.optString("mastery")))a[4]++;
        long last=o.optLong("lastOpened");
        if(last==0||now-last>7L*86400000L)a[5]++;
      }
      topicNotes.computeIfAbsent(topic,k->new ArrayList<>()).add(o);
    }
    LinearLayout summary=row();summary.setBackground(grad(0xFF9A3412,0xFFBE123C,16));pad(summary,16,14,16,14);
    root.addView(summary,lp(-1,-2,14));
    summary.addView(tv("🎯 "+weakNotes+"টা নোটে মনোযোগ দরকার",16,Color.WHITE,true),new LinearLayout.LayoutParams(0,-2,1));
    summary.addView(tv(totalScore+" পয়েন্ট",14,Color.WHITE,true));
    if(weakNotes==0){
      LinearLayout empty=col();empty.setBackground(cardBg(cardC(),16));pad(empty,18,18,18,18);
      root.addView(empty,lp(-1,-2,12));
      empty.addView(tv(list().isEmpty()?"এখনো কোনো নোট নেই":"🎉 দুর্বল জায়গা নেই",16,NAVY,true));
      empty.addView(tv(list().isEmpty()?"নোট বানালে এখানে হিসাব আসবে।":"সব নোট শেখা/হালনাগাদ আছে। এলোমেলো revision দিয়ে ঝালিয়ে নিতে পারো।",13,MUT,false),lp(-1,-2,5));
      Button go=btn(list().isEmpty()?"হোমে যাও":"🎲 এলোমেলো revision",PURPLE,Color.WHITE);
      empty.addView(go,lp(-1,dp(50),12));
      go.setOnClickListener(v->{if(list().isEmpty())showHome();else showRandomRevision();});
      setContentView(sv);return;
    }
    root.addView(tv("📚 বিষয় অনুযায়ী",16,NAVY,true),lp(-1,-2,18));
    List<Map.Entry<String,int[]>> subs=new ArrayList<>(bySubject.entrySet());
    Collections.sort(subs,(a,b)->Integer.compare(b.getValue()[0],a.getValue()[0]));
    int maxSub=subs.get(0).getValue()[0];
    for(Map.Entry<String,int[]> e:subs){
      int[] a=e.getValue();
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      LinearLayout top=row();card.addView(top);
      top.addView(tv(e.getKey(),17,NAVY,true),new LinearLayout.LayoutParams(0,-2,1));
      top.addView(tv(a[0]+" পয়েন্ট",14,0xFFBE123C,true));
      // bar
      LinearLayout barBg=row();barBg.setBackground(cardBg(0xFFE5E7EB,8));pad(barBg,0,0,0,0);
      card.addView(barBg,lp(-1,dp(10),10));
      View fill=new View(this);fill.setBackground(grad(0xFFF59E0B,0xFFBE123C,8));
      barBg.addView(fill,new LinearLayout.LayoutParams(0,dp(10),Math.max(1,a[0]*100/Math.max(1,maxSub))));
      barBg.addView(new View(this),new LinearLayout.LayoutParams(0,dp(10),Math.max(0,100-a[0]*100/Math.max(1,maxSub))));
      card.addView(tv(a[1]+"টা নোট  •  ⏰ due "+a[2]+"  •  🔴 কঠিন/গুরুত্বপূর্ণ "+a[3]+"  •  📖 শিখছি "+a[4]+"  •  🕘 অনেকদিন পড়া হয়নি "+a[5],12,MUT,false),lp(-1,-2,8));
    }
    root.addView(tv("🎯 টপিক অনুযায়ী — চাপ দিলে নোট পড়ো",16,NAVY,true),lp(-1,-2,18));
    List<Map.Entry<String,int[]>> tops=new ArrayList<>(byTopic.entrySet());
    Collections.sort(tops,(a,b)->Integer.compare(b.getValue()[0],a.getValue()[0]));
    int shown=0;
    for(Map.Entry<String,int[]> e:tops){
      if(shown++>=12)break;
      int[] a=e.getValue();
      List<JSONObject> ns=new ArrayList<>(topicNotes.get(e.getKey()));
      Collections.sort(ns,(x,y)->Integer.compare(weakScore(y),weakScore(x)));
      JSONObject first=ns.get(0);
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      LinearLayout top=row();card.addView(top);
      top.addView(tv(shown+". "+e.getKey(),16,NAVY,true),new LinearLayout.LayoutParams(0,-2,1));
      top.addView(tv(a[0]+" পয়েন্ট",13,0xFFBE123C,true));
      card.addView(tv(a[1]+"টা নোট  •  ⏰ due "+a[2]+"  •  📖 শিখছি "+a[4]+"  •  সবচেয়ে দুর্বল: "+(first.optString("title").isEmpty()?"(শিরোনাম নেই)":first.optString("title")),12,MUT,false),lp(-1,-2,6));
      Button open=btn("সবচেয়ে দুর্বল নোটটা পড়ো →",Color.WHITE,0xFF9A3412);
      card.addView(open,lp(-1,dp(48),10));open.setOnClickListener(v->showDetail(first));
      card.setOnClickListener(v->showDetail(first));
    }
    Button today=btn("🎯 আজকের পড়া queue খোলো",PURPLE,Color.WHITE);
    root.addView(today,lp(-1,dp(52),14));today.setOnClickListener(v->showTodayQueue());
    setContentView(sv);
  }


  // ---------- v7.1.0: Study diary ----------
  JSONArray diaryEntries(){try{return new JSONArray(prefs().getString("studyDiary","[]"));}catch(Exception e){return new JSONArray();}}
  void saveDiary(JSONArray a){prefs().edit().putString("studyDiary",a.toString()).apply();}
  void showStudyDiary(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setContentDescription("হোমে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  📔 পড়ার ডায়েরি",22,NAVY,true));
    root.addView(tv("পড়া শেষে এক লাইনে লিখে রাখো — কী পড়লে, কত মিনিট, কেমন বুঝলে। কয়েকদিন পরেই দেখতে পাবে কোন বিষয়ে সময় কম যাচ্ছে।",13,MUT,false),lp(-1,-2,8));
    JSONArray entries=diaryEntries();
    long now=System.currentTimeMillis();int todayMin=0,weekMin=0;
    Map<String,Integer> bySubj=new LinkedHashMap<>();
    for(int i=0;i<entries.length();i++){JSONObject e=entries.optJSONObject(i);if(e==null)continue;
      int m=e.optInt("minutes");long t=e.optLong("ts");
      if(now-t<86400000L)todayMin+=m;
      if(now-t<7L*86400000L){weekMin+=m;String sb=e.optString("subject").isEmpty()?"(বিষয় নেই)":e.optString("subject");
        bySubj.put(sb,bySubj.getOrDefault(sb,0)+m);}}
    LinearLayout summary=row();summary.setBackground(grad(0xFF0E7490,0xFF155E75,16));pad(summary,16,14,16,14);
    root.addView(summary,lp(-1,-2,14));
    summary.addView(tv("📔 আজ "+todayMin+" মিনিট",16,Color.WHITE,true),new LinearLayout.LayoutParams(0,-2,1));
    summary.addView(tv("সপ্তাহে "+weekMin+" মিনিট",14,Color.WHITE,true));
    LinearLayout form=col();form.setBackground(cardBg(cardC(),16));pad(form,16,16,16,16);
    root.addView(form,lp(-1,-2,12));
    form.addView(tv("✍️ আজকের পড়া লেখো",16,NAVY,true));
    EditText subj=new EditText(this);subj.setHint("বিষয় (যেমন: পদার্থবিজ্ঞান)");form.addView(subj,lp(-1,dp(52),10));
    EditText what=new EditText(this);what.setHint("কী পড়লে (যেমন: ভেক্টরের অঙ্ক)");form.addView(what,lp(-1,dp(52),8));
    LinearLayout mr=row();form.addView(mr,lp(-1,-2,8));
    final int[] mins={25};
    TextView minTv=tv("⏱️ 25 মিনিট",15,NAVY,true);mr.addView(minTv,new LinearLayout.LayoutParams(0,-2,1));
    for(int mm:new int[]{15,25,45,60,90}){Button b=btn(mm+"",Color.WHITE,0xFF0E7490);
      mr.addView(b);b.setOnClickListener(v->{mins[0]=mm;minTv.setText("⏱️ "+mm+" মিনিট");});}
    final int[] conf={2};
    LinearLayout cr=row();form.addView(cr,lp(-1,-2,10));
    String[] faces={"😕 কঠিন লেগেছে","😐 মোটামুটি","😊 ভালো বুঝেছি"};
    Button[] cbs=new Button[3];
    for(int i=0;i<3;i++){final int idx=i;cbs[i]=btn(faces[i],Color.WHITE,NAVY);
      cr.addView(cbs[i],new LinearLayout.LayoutParams(0,dp(50),1));
      cbs[i].setOnClickListener(v->{conf[0]=idx+1;
        for(int j=0;j<3;j++)cbs[j].setBackground(cardBg(j==idx?0xFFCFFAFE:cardC(),12));});}
    cbs[1].setBackground(cardBg(0xFFCFFAFE,12));
    Button add=btn("📔 ডায়েরিতে রাখো",0xFF0E7490,Color.WHITE);
    form.addView(add,lp(-1,dp(52),12));
    add.setOnClickListener(v->{
      String w=what.getText().toString().trim();
      if(w.isEmpty()){toast("কী পড়লে সেটা লেখো");return;}
      try{JSONObject e=new JSONObject();e.put("subject",subj.getText().toString().trim());
        e.put("what",w);e.put("minutes",mins[0]);e.put("conf",conf[0]);e.put("ts",System.currentTimeMillis());
        JSONArray a=diaryEntries();JSONArray na=new JSONArray();na.put(e);
        for(int i=0;i<a.length()&&i<199;i++)na.put(a.optJSONObject(i));
        saveDiary(na);toast("ডায়েরিতে রাখা হয়েছে 📔");showStudyDiary();
      }catch(Exception ex){toast("রাখা যায়নি");}
    });
    if(!bySubj.isEmpty()){
      root.addView(tv("📊 এই সপ্তাহে বিষয় অনুযায়ী",16,NAVY,true),lp(-1,-2,18));
      List<Map.Entry<String,Integer>> ss=new ArrayList<>(bySubj.entrySet());
      Collections.sort(ss,(a,b)->Integer.compare(b.getValue(),a.getValue()));
      int max=ss.get(0).getValue();
      for(Map.Entry<String,Integer> e:ss){
        LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,12,16,12);
        root.addView(card,lp(-1,-2,8));
        LinearLayout top=row();card.addView(top);
        top.addView(tv(e.getKey(),15,NAVY,true),new LinearLayout.LayoutParams(0,-2,1));
        top.addView(tv(e.getValue()+" মিনিট",13,0xFF0E7490,true));
        LinearLayout barBg=row();barBg.setBackground(cardBg(0xFFE5E7EB,8));card.addView(barBg,lp(-1,dp(10),8));
        View fill=new View(this);fill.setBackground(grad(0xFF22D3EE,0xFF0E7490,8));
        int pct=Math.max(2,e.getValue()*100/Math.max(1,max));
        barBg.addView(fill,new LinearLayout.LayoutParams(0,dp(10),pct));
        barBg.addView(new View(this),new LinearLayout.LayoutParams(0,dp(10),Math.max(0,100-pct)));
      }
    }
    root.addView(tv("🕘 আগের লেখা",16,NAVY,true),lp(-1,-2,18));
    if(entries.length()==0){
      LinearLayout empty=col();empty.setBackground(cardBg(cardC(),16));pad(empty,18,18,18,18);
      root.addView(empty,lp(-1,-2,10));
      empty.addView(tv("এখনো ডায়েরিতে কিছু নেই",15,NAVY,true));
      empty.addView(tv("আজকের পড়াটা উপরে লিখে রাখো।",13,MUT,false),lp(-1,-2,5));
    }
    java.text.SimpleDateFormat fmt=new java.text.SimpleDateFormat("d MMM, h:mm a",java.util.Locale.ENGLISH);
    for(int i=0;i<entries.length()&&i<30;i++){JSONObject e=entries.optJSONObject(i);if(e==null)continue;
      final int idx=i;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,12,16,12);
      root.addView(card,lp(-1,-2,8));
      String face=e.optInt("conf")==1?"😕":e.optInt("conf")==3?"😊":"😐";
      card.addView(tv(face+" "+e.optString("what"),15,NAVY,true));
      card.addView(tv((e.optString("subject").isEmpty()?"":e.optString("subject")+"  •  ")
        +"⏱️ "+e.optInt("minutes")+" মিনিট  •  "+fmt.format(new java.util.Date(e.optLong("ts"))),12,MUT,false),lp(-1,-2,5));
      Button del=btn("মুছে ফেলো",Color.WHITE,0xFFDC2626);
      card.addView(del,lp(-1,dp(44),8));
      del.setOnClickListener(v->{JSONArray a=diaryEntries();JSONArray na=new JSONArray();
        for(int j=0;j<a.length();j++)if(j!=idx)na.put(a.optJSONObject(j));
        saveDiary(na);showStudyDiary();});
    }
    if(entries.length()>0){
      Button saveNote=btn("📝 ডায়েরি নোটে সেভ করো",PURPLE,Color.WHITE);
      root.addView(saveNote,lp(-1,dp(52),14));
      saveNote.setOnClickListener(v->{
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<entries.length();i++){JSONObject e=entries.optJSONObject(i);if(e==null)continue;
          sb.append("• ").append(fmt.format(new java.util.Date(e.optLong("ts")))).append(" — ")
            .append(e.optString("subject")).append(": ").append(e.optString("what"))
            .append(" (").append(e.optInt("minutes")).append(" মিনিট)\n");}
        try{JSONObject o=new JSONObject();o.put("id",UUID.randomUUID().toString());
          o.put("book","আমার বই");o.put("subject","পড়ার ডায়েরি");o.put("topic","ডায়েরি");
          o.put("title","📔 পড়ার ডায়েরি");o.put("tags","ডায়েরি");o.put("body",sb.toString());
          o.put("ts",System.currentTimeMillis());o.put("createdAt",System.currentTimeMillis());
          notes.put(o);save();logActivity("create");toast("নোটে সেভ হয়েছে ✓");showDetail(o);
        }catch(Exception ex){toast("সেভ করা গেল না");}
      });
    }
    setContentView(sv);
  }


  // ---------- v7.2.0: Weekly study goal (from diary minutes) ----------
  void showWeeklyGoal(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setContentDescription("হোমে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  🗓️ সাপ্তাহিক পড়ার লক্ষ্য",22,NAVY,true));
    root.addView(tv("পড়ার ডায়েরিতে লেখা মিনিট থেকেই হিসাব — আলাদা করে কিছু লিখতে হয় না। সপ্তাহ ধরা হয় সোমবার থেকে রবিবার।",13,MUT,false),lp(-1,-2,8));
    int goal=Math.max(60,prefs().getInt("weeklyGoalMin",600));
    java.util.Calendar cal=java.util.Calendar.getInstance();
    cal.set(java.util.Calendar.HOUR_OF_DAY,0);cal.set(java.util.Calendar.MINUTE,0);
    cal.set(java.util.Calendar.SECOND,0);cal.set(java.util.Calendar.MILLISECOND,0);
    int dow=cal.get(java.util.Calendar.DAY_OF_WEEK); // Sun=1..Sat=7
    int sinceMon=(dow+5)%7; // Mon=0
    long todayStart=cal.getTimeInMillis();
    long weekStart=todayStart-sinceMon*86400000L;
    long weekEnd=weekStart+7L*86400000L;
    int[] perDay=new int[7];int weekMin=0;
    JSONArray entries=diaryEntries();
    for(int i=0;i<entries.length();i++){JSONObject e=entries.optJSONObject(i);if(e==null)continue;
      long t=e.optLong("ts");int m=e.optInt("minutes");
      if(t>=weekStart&&t<weekEnd){int d=(int)((t-weekStart)/86400000L);
        if(d>=0&&d<7){perDay[d]+=m;weekMin+=m;}}}
    int pct=Math.min(100,weekMin*100/Math.max(1,goal));
    int daysLeft=7-sinceMon; // including today
    int remain=Math.max(0,goal-weekMin);
    int perDayNeed=remain==0?0:(int)Math.ceil((double)remain/Math.max(1,daysLeft));
    LinearLayout summary=col();summary.setBackground(grad(0xFF155E75,0xFF0E7490,16));pad(summary,16,14,16,14);
    root.addView(summary,lp(-1,-2,14));
    summary.addView(tv(remain==0?"🎉 এই সপ্তাহের লক্ষ্য হয়ে গেছে!":"🗓️ এই সপ্তাহে "+weekMin+" / "+goal+" মিনিট",17,Color.WHITE,true));
    summary.addView(tv(pct+"% শেষ  •  বাকি "+remain+" মিনিট  •  সপ্তাহের বাকি "+daysLeft+" দিনে প্রতিদিন প্রায় "+perDayNeed+" মিনিট",13,0xFFCFFAFE,false),lp(-1,-2,5));
    LinearLayout barBg=row();barBg.setBackground(cardBg(0xFF164E63,8));
    summary.addView(barBg,lp(-1,dp(12),10));
    View fill=new View(this);fill.setBackground(grad(0xFF22D3EE,0xFFA5F3FC,8));
    barBg.addView(fill,new LinearLayout.LayoutParams(0,dp(12),Math.max(1,pct)));
    barBg.addView(new View(this),new LinearLayout.LayoutParams(0,dp(12),Math.max(0,100-pct)));
    root.addView(tv("সাপ্তাহিক লক্ষ্য বেছে নাও",15,PURPLE,true),lp(-1,-2,18));
    LinearLayout gr=row();root.addView(gr,lp(-1,-2,8));
    for(int g:new int[]{300,600,900,1200}){final int gg=g;
      Button b=btn(g+" মি.",goal==g?0xFF0E7490:Color.WHITE,goal==g?Color.WHITE:NAVY);
      gr.addView(b,new LinearLayout.LayoutParams(0,dp(50),1));
      b.setOnClickListener(v->{prefs().edit().putInt("weeklyGoalMin",gg).apply();
        toast("সাপ্তাহিক লক্ষ্য: "+gg+" মিনিট 🗓️");showWeeklyGoal();});}
    root.addView(tv("📅 এই সপ্তাহের দিন অনুযায়ী",16,NAVY,true),lp(-1,-2,18));
    String[] dayNames={"সোমবার","মঙ্গলবার","বুধবার","বৃহস্পতিবার","শুক্রবার","শনিবার","রবিবার"};
    int maxDay=1;for(int m:perDay)maxDay=Math.max(maxDay,m);
    for(int d=0;d<7;d++){
      LinearLayout card=col();card.setBackground(cardBg(d==sinceMon?0xFFCFFAFE:cardC(),14));pad(card,16,10,16,10);
      root.addView(card,lp(-1,-2,8));
      LinearLayout top=row();card.addView(top);
      top.addView(tv(dayNames[d]+(d==sinceMon?"  •  আজ":""),15,NAVY,d==sinceMon),new LinearLayout.LayoutParams(0,-2,1));
      top.addView(tv(perDay[d]+" মিনিট",13,0xFF0E7490,true));
      LinearLayout bb=row();bb.setBackground(cardBg(0xFFE5E7EB,8));card.addView(bb,lp(-1,dp(8),7));
      View f=new View(this);f.setBackground(grad(0xFF22D3EE,0xFF0E7490,8));
      int pp=perDay[d]==0?0:Math.max(3,perDay[d]*100/maxDay);
      bb.addView(f,new LinearLayout.LayoutParams(0,dp(8),pp));
      bb.addView(new View(this),new LinearLayout.LayoutParams(0,dp(8),Math.max(0,100-pp)));
    }
    if(entries.length()==0){
      LinearLayout empty=col();empty.setBackground(cardBg(cardC(),16));pad(empty,18,18,18,18);
      root.addView(empty,lp(-1,-2,12));
      empty.addView(tv("ডায়েরিতে এখনো পড়ার হিসাব নেই",15,NAVY,true));
      empty.addView(tv("পড়া শেষে ডায়েরিতে মিনিট লিখলেই এখানে সপ্তাহের অগ্রগতি দেখা যাবে।",13,MUT,false),lp(-1,-2,5));
    }
    Button diary=btn("📔 পড়ার ডায়েরিতে আজকের পড়া লেখো",0xFF0E7490,Color.WHITE);
    root.addView(diary,lp(-1,dp(52),14));diary.setOnClickListener(v->showStudyDiary());
    setContentView(sv);
  }



  // ---------- v7.3.0: Monthly study report (last 30 days from diary) ----------
  void showMonthlyReport(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setContentDescription("হোমে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  📈 মাসিক পড়ার report",22,NAVY,true));
    root.addView(tv("শেষ ৩০ দিনের হিসাব পড়ার ডায়েরি থেকেই তৈরি — কোন দিন পড়া হয়েছে, কোন বিষয়ে সময় বেশি গেছে আর ধারাবাহিকতা কেমন, এক নজরে দেখো।",13,MUT,false),lp(-1,-2,8));
    java.util.Calendar cal=java.util.Calendar.getInstance();
    cal.set(java.util.Calendar.HOUR_OF_DAY,0);cal.set(java.util.Calendar.MINUTE,0);
    cal.set(java.util.Calendar.SECOND,0);cal.set(java.util.Calendar.MILLISECOND,0);
    long todayStart=cal.getTimeInMillis();
    long start=todayStart-29L*86400000L;
    int[] perDay=new int[30];
    int total=0,sessions=0,confSum=0,confCount=0;
    Map<String,Integer> bySubj=new LinkedHashMap<>();
    JSONArray entries=diaryEntries();
    for(int i=0;i<entries.length();i++){JSONObject e=entries.optJSONObject(i);if(e==null)continue;
      long t=e.optLong("ts");int m=Math.max(0,e.optInt("minutes"));
      if(t>=start&&t<todayStart+86400000L){
        int d=(int)((t-start)/86400000L);
        if(d>=0&&d<30){perDay[d]+=m;total+=m;sessions++;
          int c=e.optInt("conf");if(c>=1&&c<=3){confSum+=c;confCount++;}
          String sb=e.optString("subject").trim();if(sb.isEmpty())sb="(বিষয় নেই)";
          bySubj.put(sb,bySubj.getOrDefault(sb,0)+m);}}}
    int active=0,bestDay=0,bestIdx=-1,run=0,longest=0;
    for(int d=0;d<30;d++){
      if(perDay[d]>0){active++;run++;longest=Math.max(longest,run);}
      else run=0;
      if(perDay[d]>bestDay){bestDay=perDay[d];bestIdx=d;}}
    int avgActive=active==0?0:total/active;
    String confText=confCount==0?"—":String.format(java.util.Locale.ENGLISH,"%.1f/3",(double)confSum/confCount);
    java.text.SimpleDateFormat df=new java.text.SimpleDateFormat("d MMM",java.util.Locale.ENGLISH);
    String bestText=bestIdx<0?"—":df.format(new java.util.Date(start+bestIdx*86400000L))+" ("+bestDay+" মিনিট)";
    LinearLayout summary=col();summary.setBackground(grad(0xFF0369A1,0xFF0E7490,16));pad(summary,16,14,16,14);
    root.addView(summary,lp(-1,-2,14));
    summary.addView(tv("📈 শেষ ৩০ দিনে "+total+" মিনিট",18,Color.WHITE,true));
    summary.addView(tv("সক্রিয় দিন "+active+"/30  •  পড়ার session "+sessions+"টা  •  সক্রিয় দিনে গড়ে "+avgActive+" মিনিট",13,0xFFE0F2FE,false),lp(-1,-2,5));
    summary.addView(tv("🔥 সবচেয়ে লম্বা ধারাবাহিকতা "+longest+" দিন  •  সেরা দিন "+bestText+"  •  গড় আত্মবিশ্বাস "+confText,13,0xFFE0F2FE,false),lp(-1,-2,4));
    root.addView(tv("🗓️ ৩০ দিনের ছক (বাম থেকে ডানে, আজ শেষ ঘরে)",16,NAVY,true),lp(-1,-2,18));
    root.addView(tv("হালকা = কম পড়া, গাঢ় নীল = বেশি পড়া, ধূসর = ডায়েরিতে হিসাব নেই। ঘরের সংখ্যা ওই দিনের মিনিট।",12,MUT,false),lp(-1,-2,6));
    int maxDay=Math.max(1,bestDay);
    for(int r=0;r<5;r++){
      LinearLayout rowL=row();root.addView(rowL,lp(-1,-2,6));
      for(int c=0;c<6;c++){
        int d=r*6+c;int m=perDay[d];
        int color=m==0?0xFFE5E7EB:(m*100/maxDay<34?0xFFBAE6FD:(m*100/maxDay<67?0xFF38BDF8:0xFF0369A1));
        TextView cell=tv(m==0?"·":String.valueOf(m),11,m*100/maxDay>=67?Color.WHITE:NAVY,true);
        cell.setGravity(android.view.Gravity.CENTER);
        cell.setBackground(cardBg(color,10));
        cell.setContentDescription(df.format(new java.util.Date(start+d*86400000L))+": "+m+" মিনিট");
        rowL.addView(cell,new LinearLayout.LayoutParams(0,dp(44),1));
        if(c<5){View gap=new View(this);rowL.addView(gap,new LinearLayout.LayoutParams(dp(6),1));}
      }
    }
    List<Map.Entry<String,Integer>> ss=new ArrayList<>(bySubj.entrySet());
    Collections.sort(ss,(a,b)->Integer.compare(b.getValue(),a.getValue()));
    StringBuilder report=new StringBuilder();
    report.append("📈 নোটখাতা — মাসিক পড়ার report (শেষ ৩০ দিন)\n");
    report.append("মোট: ").append(total).append(" মিনিট\n");
    report.append("সক্রিয় দিন: ").append(active).append("/30\n");
    report.append("পড়ার session: ").append(sessions).append("টা\n");
    report.append("সক্রিয় দিনে গড়: ").append(avgActive).append(" মিনিট\n");
    report.append("সবচেয়ে লম্বা ধারাবাহিকতা: ").append(longest).append(" দিন\n");
    report.append("সেরা দিন: ").append(bestText).append("\n");
    report.append("গড় আত্মবিশ্বাস: ").append(confText).append("\n");
    if(!ss.isEmpty()){
      root.addView(tv("📊 বিষয় অনুযায়ী সময়",16,NAVY,true),lp(-1,-2,18));
      report.append("\nবিষয় অনুযায়ী:\n");
      int maxSubj=Math.max(1,ss.get(0).getValue());
      for(Map.Entry<String,Integer> e:ss){
        int pct=e.getValue()*100/Math.max(1,total);
        report.append("• ").append(e.getKey()).append(": ").append(e.getValue())
          .append(" মিনিট (").append(pct).append("%)\n");
        LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,12,16,12);
        root.addView(card,lp(-1,-2,8));
        LinearLayout top=row();card.addView(top);
        top.addView(tv(e.getKey(),15,NAVY,true),new LinearLayout.LayoutParams(0,-2,1));
        top.addView(tv(e.getValue()+" মিনিট • "+pct+"%",13,0xFF0369A1,true));
        LinearLayout barBg=row();barBg.setBackground(cardBg(0xFFE5E7EB,8));card.addView(barBg,lp(-1,dp(10),8));
        View fill=new View(this);fill.setBackground(grad(0xFF38BDF8,0xFF0369A1,8));
        int pp=Math.max(2,e.getValue()*100/maxSubj);
        barBg.addView(fill,new LinearLayout.LayoutParams(0,dp(10),pp));
        barBg.addView(new View(this),new LinearLayout.LayoutParams(0,dp(10),Math.max(0,100-pp)));
      }
    }
    if(total==0){
      LinearLayout empty=col();empty.setBackground(cardBg(cardC(),16));pad(empty,18,18,18,18);
      root.addView(empty,lp(-1,-2,14));
      empty.addView(tv("শেষ ৩০ দিনে ডায়েরিতে পড়ার হিসাব নেই",15,NAVY,true));
      empty.addView(tv("আজ পড়া শেষে ডায়েরিতে মিনিট লিখলেই এখানে report তৈরি হতে থাকবে।",13,MUT,false),lp(-1,-2,5));
    }else{
      LinearLayout act=row();root.addView(act,lp(-1,-2,16));
      Button copy=btn("📋 Report কপি",Color.WHITE,0xFF0369A1);
      act.addView(copy,new LinearLayout.LayoutParams(0,dp(52),1));
      copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("monthly-report",report.toString()));toast("Report কপি হয়েছে ✓");});
      View gap=new View(this);act.addView(gap,new LinearLayout.LayoutParams(dp(10),1));
      Button share=btn("📤 Report পাঠাও",0xFF0369A1,Color.WHITE);
      act.addView(share,new LinearLayout.LayoutParams(0,dp(52),1));
      share.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT,"মাসিক পড়ার report");i.putExtra(Intent.EXTRA_TEXT,report.toString());
        startActivity(Intent.createChooser(i,"Report পাঠাও"));});
      Button saveNote=btn("📝 Report নোটে সেভ করো",PURPLE,Color.WHITE);
      root.addView(saveNote,lp(-1,dp(52),10));
      saveNote.setOnClickListener(v->{
        try{JSONObject o=new JSONObject();long t=System.currentTimeMillis();
          o.put("id",UUID.randomUUID().toString());o.put("book","আমার বই");
          o.put("subject","পড়ার ডায়েরি");o.put("topic","মাসিক report");
          o.put("title","📈 মাসিক পড়ার report");o.put("tags","ডায়েরি,report");
          o.put("body",report.toString());o.put("ts",t);o.put("createdAt",t);
          notes.put(o);save();logActivity("create");toast("নোটে সেভ হয়েছে ✓");showDetail(o);
        }catch(Exception ex){toast("সেভ করা গেল না");}
      });
    }
    Button diary=btn("📔 পড়ার ডায়েরিতে আজকের পড়া লেখো",0xFF0E7490,Color.WHITE);
    root.addView(diary,lp(-1,dp(52),14));diary.setOnClickListener(v->showStudyDiary());
    setContentView(sv);
  }

  // ---------- v7.4.0: Note health check (missing pages, empty/duplicate notes, backup, orphan files) ----------
  List<JSONObject> healthNotes(){List<JSONObject> r=new ArrayList<>();
    for(int i=0;i<notes.length();i++){JSONObject o=notes.optJSONObject(i);
      if(o!=null&&!o.optBoolean("trash"))r.add(o);}return r;}
  List<String> missingPages(JSONObject o){List<String> r=new ArrayList<>();
    for(String f:pages(o)){File pf=new File(getFilesDir(),f);
      if(!pf.exists()||pf.length()==0)r.add(f);}return r;}
  long notePageBytes(JSONObject o){long t=0;
    for(String f:pages(o)){File pf=new File(getFilesDir(),f);if(pf.exists())t+=pf.length();}return t;}
  List<File> orphanFiles(){Set<String> used=new HashSet<>();
    for(int i=0;i<notes.length();i++){JSONObject o=notes.optJSONObject(i);
      if(o!=null)used.addAll(pages(o));}
    List<File> r=new ArrayList<>();File[] fs=getFilesDir().listFiles();
    if(fs!=null)for(File f:fs){String n=f.getName();
      if(f.isFile()&&n.startsWith("img_")&&n.endsWith(".jpg")&&!used.contains(n))r.add(f);}
    return r;}
  String fmtBytes(long b){if(b<1024)return b+" B";
    if(b<1024*1024)return Math.max(1,b/1024)+" KB";
    return String.format(Locale.ENGLISH,"%.1f MB",b/1048576.0);}
  void healthSection(LinearLayout root,String title,String desc,int color,List<JSONObject> items){
    root.addView(tv(title+" — "+items.size()+"টা",16,NAVY,true),lp(-1,-2,18));
    root.addView(tv(desc,12,MUT,false),lp(-1,-2,4));
    if(items.isEmpty()){
      LinearLayout ok=col();ok.setBackground(cardBg(cardC(),16));pad(ok,16,12,16,12);
      root.addView(ok,lp(-1,-2,8));ok.addView(tv("✅ এই সমস্যা নেই",14,0xFF059669,true));return;}
    int shown=Math.min(items.size(),20);
    for(int i=0;i<shown;i++){final JSONObject o=items.get(i);
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,12,16,12);
      root.addView(card,lp(-1,-2,8));
      String t=o.optString("title").trim();
      card.addView(tv(t.isEmpty()?"(শিরোনাম নেই)":t,15,NAVY,true));
      String meta=(o.optString("book")+" › "+o.optString("subject")+" › "+o.optString("topic")).trim();
      card.addView(tv(meta+(o.optBoolean("archived")?"  •  🗄️ Archive":"")
        +(pages(o).isEmpty()?"":"  •  "+pages(o).size()+" পৃষ্ঠা"),12,color,false),lp(-1,-2,4));
      card.setContentDescription("নোট খুলুন: "+t);
      card.setOnClickListener(v->showDetail(o));}
    if(items.size()>shown)root.addView(tv("…আরও "+(items.size()-shown)+"টা আছে — আগে এগুলো ঠিক করো।",12,MUT,false),lp(-1,-2,6));
  }
  void showNoteHealth(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setContentDescription("হোমে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  🩺 নোটের স্বাস্থ্য পরীক্ষা",22,NAVY,true));
    root.addView(tv("নোট হারানো বা অগোছালো হওয়ার আগেই সমস্যাগুলো ধরে দিচ্ছি। কোনো নোটে চাপ দিলেই সেটা খুলবে — ঠিক করে আবার এখানে এসে যাচাই করো।",13,MUT,false),lp(-1,-2,8));
    List<JSONObject> all=healthNotes();
    long now=System.currentTimeMillis();
    List<JSONObject> missing=new ArrayList<>(),empty=new ArrayList<>(),incomplete=new ArrayList<>(),
      noTag=new ArrayList<>(),stale=new ArrayList<>(),due=new ArrayList<>(),large=new ArrayList<>(),
      duplicate=new ArrayList<>();
    int missingCount=0;long pageBytes=0;
    Map<String,List<JSONObject>> byTitle=new LinkedHashMap<>();
    for(JSONObject o:all){
      List<String> mp=missingPages(o);missingCount+=mp.size();
      if(!mp.isEmpty())missing.add(o);
      pageBytes+=notePageBytes(o);
      boolean hasText=!(o.optString("body").trim()+" "+o.optString("ocrText").trim()).trim().isEmpty();
      int validPages=pages(o).size()-mp.size();
      if(!hasText&&validPages<=0)empty.add(o);
      if(o.optString("book").trim().isEmpty()||o.optString("subject").trim().isEmpty()
        ||o.optString("topic").trim().isEmpty()||o.optString("title").trim().isEmpty())incomplete.add(o);
      if(tagsOf(o).isEmpty()&&!o.optBoolean("sample"))noTag.add(o);
      long last=Math.max(o.optLong("lastOpened"),o.optLong("lastReviewed"));
      if(last==0)last=Math.max(o.optLong("createdAt"),o.optLong("ts"));
      if(!"mastered".equals(o.optString("mastery"))&&last>0&&now-last>30L*86400000L)stale.add(o);
      if(o.optLong("remindAt")>0&&o.optLong("remindAt")<=now)due.add(o);
      if(notePageBytes(o)>5L*1024*1024)large.add(o);
      String key=(o.optString("subject").trim().toLowerCase(Locale.ROOT)+"|"
        +o.optString("title").trim().toLowerCase(Locale.ROOT));
      if(!o.optString("title").trim().isEmpty()){
        List<JSONObject> g=byTitle.get(key);if(g==null){g=new ArrayList<>();byTitle.put(key,g);}g.add(o);}
    }
    for(List<JSONObject> g:byTitle.values())if(g.size()>1)duplicate.addAll(g);
    List<File> orphans=orphanFiles();long orphanBytes=0;
    for(File f:orphans)orphanBytes+=f.length();
    long lastBackup=prefs().getLong("lastBackupAt",0);
    boolean backupBad=all.size()>=3&&(lastBackup==0||now-lastBackup>7L*86400000L);
    int score=all.isEmpty()?100:100
      -Math.min(35,missing.size()*12)-Math.min(15,empty.size()*5)
      -Math.min(10,duplicate.size()*2)-Math.min(10,incomplete.size()*3)
      -Math.min(5,noTag.size())-Math.min(10,stale.size()*2)
      -Math.min(10,due.size()*2)-Math.min(5,large.size()*2)
      -(backupBad?8:0)-Math.min(7,orphans.size());
    if(score<0)score=0;if(score>100)score=100;
    String verdict=all.isEmpty()?"এখনো কোনো নোট নেই — প্রথম নোটটা বানাও।"
      :score>=90?"খুব ভালো অবস্থা — খাতা গোছানো আছে।"
      :score>=70?"মোটামুটি ভালো — নিচের ছোট সমস্যাগুলো ঠিক করলেই হবে।"
      :score>=45?"মনোযোগ দরকার — গুরুত্বপূর্ণ সমস্যাগুলো আগে ঠিক করো।"
      :"ঝুঁকি আছে — আগে হারানো ছবি আর Backup ঠিক করো।";
    LinearLayout summary=col();
    summary.setBackground(grad(score>=70?0xFF0F766E:(score>=45?0xFFB45309:0xFFDC2626),BLUE,16));
    pad(summary,16,14,16,14);root.addView(summary,lp(-1,-2,14));
    summary.addView(tv("🩺 স্বাস্থ্য score: "+score+"/100",19,Color.WHITE,true));
    summary.addView(tv(verdict,13,Color.WHITE,false),lp(-1,-2,5));
    summary.addView(tv("নোট "+all.size()+"টা  •  ছবির জায়গা "+fmtBytes(pageBytes)
      +"  •  মোট অ্যাপের জায়গা "+storageText(),12,0xFFE0F2FE,false),lp(-1,-2,5));
    summary.addView(tv("💾 Backup: "+(lastBackup==0?"কখনো নেওয়া হয়নি"
      :new SimpleDateFormat("d MMM yyyy, h:mm a",Locale.ENGLISH).format(new Date(lastBackup))
        +(backupBad?"  ⚠️ পুরোনো":"  ✅")),12,0xFFE0F2FE,false),lp(-1,-2,4));
    summary.addView(tv("🧹 কোনো নোটে নেই এমন ছবির ফাইল: "+orphans.size()+"টা ("+fmtBytes(orphanBytes)+")",12,0xFFE0F2FE,false),lp(-1,-2,4));
    final String report="🩺 নোটখাতা — স্বাস্থ্য পরীক্ষা\nScore: "+score+"/100\n"
      +"নোট: "+all.size()+"টা\nহারানো ছবির পৃষ্ঠা: "+missingCount+"টা ("+missing.size()+" নোটে)\n"
      +"খালি নোট: "+empty.size()+"টা\nডুপ্লিকেট মনে হচ্ছে: "+duplicate.size()+"টা\n"
      +"অসম্পূর্ণ সাজানো: "+incomplete.size()+"টা\nTag ছাড়া: "+noTag.size()+"টা\n"
      +"৩০ দিনের বেশি না-পড়া: "+stale.size()+"টা\nDue revision: "+due.size()+"টা\n"
      +"বড় নোট (৫ MB+): "+large.size()+"টা\nঅপ্রয়োজনীয় ছবির ফাইল: "+orphans.size()
      +"টা ("+fmtBytes(orphanBytes)+")\nBackup: "+(lastBackup==0?"কখনো নেওয়া হয়নি"
        :new SimpleDateFormat("d MMM yyyy, h:mm a",Locale.ENGLISH).format(new Date(lastBackup)))+"\n";
    LinearLayout act=row();root.addView(act,lp(-1,-2,14));
    Button copy=btn("📋 Report কপি",Color.WHITE,0xFF0F766E);
    act.addView(copy,new LinearLayout.LayoutParams(0,dp(52),1));
    copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
      cm.setPrimaryClip(ClipData.newPlainText("note-health",report));toast("Report কপি হয়েছে ✓");});
    View ag=new View(this);act.addView(ag,new LinearLayout.LayoutParams(dp(10),1));
    Button backup=btn("💾 Backup নাও",0xFF0F766E,Color.WHITE);
    act.addView(backup,new LinearLayout.LayoutParams(0,dp(52),1));
    backup.setOnClickListener(v->exportBackup());
    if(missingCount>0){
      Button fix=btn("🛠️ হারানো পৃষ্ঠার উল্লেখ সরাও ("+missingCount+"টা)",Color.WHITE,0xFFDC2626);
      root.addView(fix,lp(-1,dp(52),10));
      fix.setOnClickListener(v->new AlertDialog.Builder(this)
        .setTitle("হারানো পৃষ্ঠা সরাবে?")
        .setMessage("যে ছবির ফাইল ফোনে আর নেই, শুধু তার উল্লেখ নোট থেকে সরবে। নোটের লেখা ও বাকি পৃষ্ঠা থাকবে। হারানো ছবি ফিরে আসবে না — Backup থাকলে সেখান থেকে ফেরানো যাবে।")
        .setPositiveButton("সরাও",(d,w)->{int removed=0;
          try{for(JSONObject o:healthNotes()){List<String> mp=missingPages(o);
            if(mp.isEmpty())continue;List<String> keep=new ArrayList<>();
            for(String f:pages(o))if(!mp.contains(f))keep.add(f);
            removed+=mp.size();setPages(o,keep);}save();}catch(Exception e){}
          toast(removed+"টা হারানো পৃষ্ঠার উল্লেখ সরেছে ✓");showNoteHealth();})
        .setNegativeButton("থাক",null).show());
    }
    if(!orphans.isEmpty()){
      final List<File> orphanCopy=new ArrayList<>(orphans);final long orphanBytesFinal=orphanBytes;
      Button clean=btn("🧹 অপ্রয়োজনীয় ছবির ফাইল মুছো ("+orphans.size()+"টা • "+fmtBytes(orphanBytes)+")",Color.WHITE,0xFFB45309);
      root.addView(clean,lp(-1,dp(52),10));
      clean.setOnClickListener(v->new AlertDialog.Builder(this)
        .setTitle("অপ্রয়োজনীয় ফাইল মুছবে?")
        .setMessage("এই ছবিগুলো কোনো নোটেই (Trash-এর নোটসহ) ব্যবহার হচ্ছে না। মুছলে "+fmtBytes(orphanBytesFinal)+" জায়গা ফাঁকা হবে। নোটের ছবি মুছবে না।")
        .setPositiveButton("মুছো",(d,w)->{int n=0;long freed=0;
          Set<String> stillUsed=new HashSet<>();
          for(int i=0;i<notes.length();i++){JSONObject o=notes.optJSONObject(i);
            if(o!=null)stillUsed.addAll(pages(o));}
          for(File f:orphanCopy)if(!stillUsed.contains(f.getName())){
            long len=f.length();if(f.delete()){n++;freed+=len;}}
          toast(n+"টা ফাইল মুছেছে, "+fmtBytes(freed)+" ফাঁকা হয়েছে ✓");showNoteHealth();})
        .setNegativeButton("থাক",null).show());
    }
    healthSection(root,"🖼️ হারানো ছবির পৃষ্ঠা","নোটে পৃষ্ঠা আছে লেখা, কিন্তু ছবির ফাইল ফোনে নেই। Backup থেকে ফেরানো না গেলে পৃষ্ঠা আবার তুলতে হবে।",0xFFDC2626,missing);
    healthSection(root,"📭 খালি নোট","লেখাও নেই, পড়ার মতো পৃষ্ঠাও নেই — লিখে রাখো বা Trash-এ পাঠাও।",0xFFB45309,empty);
    healthSection(root,"👯 ডুপ্লিকেট মনে হচ্ছে","একই বিষয়ে একই শিরোনামের নোট — সত্যিই আলাদা হলে শিরোনাম বদলে দাও।",0xFF7C3AED,duplicate);
    healthSection(root,"🧩 অসম্পূর্ণ সাজানো","বই/বিষয়/টপিক/শিরোনামের কোনোটা খালি — সাজালে খুঁজে পাওয়া সহজ হবে।",0xFF0369A1,incomplete);
    healthSection(root,"⏰ Due revision","Revision-এর সময় পেরিয়ে গেছে — আজকের পড়ায় আগে এগুলো।",0xFFDC2626,due);
    healthSection(root,"🕘 ৩০ দিনের বেশি না-পড়া","শেখা শেষ হয়নি, অনেকদিন খোলা হয়নি — ভুলে যাওয়ার আগেই একবার দেখো।",0xFF9A3412,stale);
    healthSection(root,"🏷️ Tag ছাড়া নোট","Tag দিলে পরে খুঁজে পাওয়া আর সাজানো সহজ হয়।",MUT,noTag);
    healthSection(root,"🐘 বড় নোট (৫ MB-এর বেশি)","ছবির জায়গা বেশি নিচ্ছে — দরকার না হলে পুরোনো পৃষ্ঠা কমাও, Backup-ও বড় হবে।",0xFFB45309,large);
    root.addView(tv("সৎ কথা: score শুধু সাজানো ও নিরাপত্তার হিসাব — পড়া কেমন হচ্ছে তা নয়। কোনো নোট নিজে থেকে মোছা হয় না; পরিষ্কারের কাজ দুটোতেই আগে তোমার নিশ্চিত করা লাগে।",12,MUT,false),lp(-1,-2,18));
    setContentView(sv);
  }

  // ---------- v7.5.0: Today's smart plan (due, homework, mistakes, weekly pace, exam) ----------
  void planStep(LinearLayout root,int n,String title,String desc,int color,Runnable go){
    LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
    root.addView(card,lp(-1,-2,10));
    card.addView(tv(n+". "+title,16,NAVY,true));
    card.addView(tv(desc,13,MUT,false),lp(-1,-2,4));
    Button b=btn("এখনই শুরু করো →",color,Color.WHITE);
    card.addView(b,lp(-1,dp(48),10));b.setOnClickListener(v->go.run());
  }
  void showSmartPlan(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setContentDescription("হোমে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  🧭 আজকের স্মার্ট plan",22,NAVY,true));
    root.addView(tv("তোমার নিজের তথ্য থেকেই সাজানো: যা মেয়াদ পেরিয়েছে তা আগে, তারপর বাকি কাজ, শেষে লক্ষ্যের গতি। কোনো ধাপই বাধ্যতামূলক নয় — যেটা এখন মানায় সেটা থেকে শুরু করো।",13,MUT,false),lp(-1,-2,8));
    long now=System.currentTimeMillis();
    int due=0,learning=0,stale=0;
    for(JSONObject o:list()){
      long r=o.optLong("remindAt");if(r>0&&r<=now)due++;
      if(o.optInt("learnState")==1)learning++;
      long last=Math.max(o.optLong("lastOpened"),o.optLong("ts"));
      if(o.optInt("learnState")!=2&&last>0&&now-last>30L*86400000L)stale++;}
    int hw=homeworkPending(),mistakes=mistakeOpenCount();
    JSONArray entries=diaryEntries();int todayMin=0,weekMin=0;
    java.util.Calendar cal=java.util.Calendar.getInstance();
    cal.set(java.util.Calendar.HOUR_OF_DAY,0);cal.set(java.util.Calendar.MINUTE,0);
    cal.set(java.util.Calendar.SECOND,0);cal.set(java.util.Calendar.MILLISECOND,0);
    long dayStart=cal.getTimeInMillis();
    int dow=(cal.get(java.util.Calendar.DAY_OF_WEEK)+5)%7; // Mon=0
    long weekStart=dayStart-dow*86400000L;
    for(int i=0;i<entries.length();i++){JSONObject e=entries.optJSONObject(i);if(e==null)continue;
      long t=e.optLong("ts");int m=e.optInt("minutes");
      if(t>=dayStart)todayMin+=m;
      if(t>=weekStart)weekMin+=m;}
    int goal=Math.max(60,prefs().getInt("weeklyGoalMin",600));
    int daysLeft=7-dow;int need=Math.max(0,goal-weekMin);
    int perDay=daysLeft>0?(need+daysLeft-1)/daysLeft:need;
    long examAt=prefs().getLong("examAt",0);
    String examLine=examAt>0?prefs().getString("examName","পরীক্ষা")+" — "
      +Math.max(0,(examAt-now+86399999L)/86400000L)+" দিন বাকি":"পরীক্ষার তারিখ set করা নেই";
    LinearLayout sum=col();sum.setBackground(grad(0xFF1D4ED8,0xFF0E7490,16));pad(sum,16,14,16,14);
    root.addView(sum,lp(-1,-2,14));
    sum.addView(tv("🎯 "+examLine,16,Color.WHITE,true));
    sum.addView(tv("আজ পড়েছো "+todayMin+" মিনিট • এই সপ্তাহে "+weekMin+"/"+goal+" মিনিট"
      +(need>0?" • লক্ষ্যে পৌঁছাতে বাকি "+daysLeft+" দিনে প্রতিদিন প্রায় "+perDay+" মিনিট":" • সাপ্তাহিক লক্ষ্য হয়ে গেছে ✓"),13,Color.WHITE,false),lp(-1,-2,4));
    int n=0;
    if(due>0)planStep(root,++n,"⏰ Due revision শেষ করো ("+due+"টা)",
      "সময় পেরিয়ে যাওয়া revision আগে — আজকের পড়ার queue-তে সবার আগে এগুলোই আছে।",0xFFDC2626,this::showTodayQueue);
    if(hw>0)planStep(root,++n,"📌 বাকি হোমওয়ার্ক ("+hw+"টা)",
      "জমা দেওয়ার কাজ ফেলে রাখলে চাপ বাড়ে — রুটিন ও হোমওয়ার্ক থেকে শেষ করে টিক দাও।",0xFF7C3AED,this::showRoutineHomework);
    if(mistakes>0)planStep(root,++n,"🧯 ভুলের খাতা ঠিক করো ("+mistakes+"টা বাকি)",
      "একই ভুল আবার না করতে সঠিক পদ্ধতিটা একবার দেখে নাও।",0xFFB45309,this::showMistakes);
    if(learning>0)planStep(root,++n,"📖 শিখছি নোট এগিয়ে নাও ("+learning+"টা)",
      "মাঝপথে থাকা নোট শেষ করলে শেখা সম্পূর্ণ হয় — দুর্বল জায়গা থেকে বেছে নাও।",0xFF9A3412,this::showWeakSpots);
    if(stale>0)planStep(root,++n,"🕘 অনেকদিন না-পড়া নোট ঝালাই ("+stale+"টা)",
      "৩০ দিনের বেশি খোলা হয়নি — ভুলে যাওয়ার আগে এলোমেলো revision-এ একটা করে দেখো।",0xFFBE123C,this::showRandomRevision);
    if(need>0)planStep(root,++n,"⏱️ আজ অন্তত "+Math.min(perDay,90)+" মিনিট মনোযোগে পড়ো",
      "সাপ্তাহিক লক্ষ্যের গতিতে থাকতে Focus timer দিয়ে একটা session শেষ করো, তারপর ডায়েরিতে লিখে রাখো।",0xFF059669,this::showFocus);
    if(n==0){
      LinearLayout ok=col();ok.setBackground(cardBg(cardC(),16));pad(ok,16,14,16,14);
      root.addView(ok,lp(-1,-2,12));
      ok.addView(tv("🎉 আজকের জন্য জরুরি কিছু বাকি নেই",16,0xFF059669,true));
      ok.addView(tv("Due revision, হোমওয়ার্ক আর ভুলের খাতা — সব পরিষ্কার। চাইলে নতুন অধ্যায়ের নোট বানাও বা Flashcard দিয়ে ঝালাই করো।",13,MUT,false),lp(-1,-2,4));
      Button fc=btn("🃏 Flashcard দিয়ে ঝালাই করো",PURPLE,Color.WHITE);
      ok.addView(fc,lp(-1,dp(50),10));fc.setOnClickListener(v->showFlashcards());
    }
    Button diary=btn("📔 পড়া শেষে ডায়েরিতে লিখে রাখো",0xFF0E7490,Color.WHITE);
    root.addView(diary,lp(-1,dp(52),14));diary.setOnClickListener(v->showStudyDiary());
    root.addView(tv("সৎ কথা: এই plan শুধু অ্যাপে থাকা তথ্য (revision, হোমওয়ার্ক, ভুল, ডায়েরি, লক্ষ্য, পরীক্ষার তারিখ) থেকে সাজানো — বাইরের কাজ বা ক্লাসের চাপ এতে নেই, নিজের অবস্থা বুঝে ক্রম বদলে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v7.6.0: 7-day revision sprint ----------
  int sprintScore(JSONObject o,long now){
    int sc=0;long r=o.optLong("remindAt");
    if(r>0&&r<=now)sc+=50;else if(r>0&&r<=now+7L*86400000L)sc+=25;
    if("learning".equals(o.optString("mastery")))sc+=30;
    if("mastered".equals(o.optString("mastery")))sc-=40;
    if(o.optBoolean("fav"))sc+=12;
    if(o.optBoolean("pin"))sc+=10;
    if(o.optInt("color")==1||o.optInt("color")==5)sc+=10;
    long last=Math.max(o.optLong("lastOpened"),o.optLong("ts"));
    if(last>0){long days=(now-last)/86400000L;sc+=(int)Math.min(30,Math.max(0,days));}
    if(o.optInt("reviewCount")==0)sc+=8;
    return sc;
  }
  void showRevisionSprint(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setContentDescription("হোমে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  🏃 ৭ দিনের revision sprint",21,NAVY,true));
    long now=System.currentTimeMillis();
    java.util.ArrayList<JSONObject> ranked=new java.util.ArrayList<>();
    for(JSONObject o:list())if(!o.optBoolean("archived"))ranked.add(o);
    java.util.Collections.sort(ranked,(a,b)->Integer.compare(sprintScore(b,now),sprintScore(a,now)));
    int take=Math.min(ranked.size(),35);
    long examAt=prefs().getLong("examAt",0);
    String examLine=examAt>0?prefs().getString("examName","পরীক্ষা")+" — "
      +Math.max(0,(examAt-now+86399999L)/86400000L)+" দিন বাকি":"পরীক্ষার তারিখ set করা নেই";
    LinearLayout sum=col();sum.setBackground(grad(0xFF7C2D12,0xFFB45309,16));pad(sum,16,14,16,14);
    root.addView(sum,lp(-1,-2,14));
    sum.addView(tv("🎯 "+examLine,16,Color.WHITE,true));
    sum.addView(tv("সবচেয়ে দরকারি "+take+"টা নোট ৭ দিনে ভাগ করা হয়েছে (প্রতিদিন সর্বোচ্চ ৫টা)। বাকি হোমওয়ার্ক "+homeworkPending()+"টা • ভুলের খাতায় বাকি "+mistakeOpenCount()+"টা — এগুলো sprint-এর পাশাপাশি শেষ করো।",13,Color.WHITE,false),lp(-1,-2,4));
    StringBuilder plan=new StringBuilder("🏃 ৭ দিনের revision sprint\n"+examLine+"\n");
    String[] dayNames={"আজ","কাল","৩য় দিন","৪র্থ দিন","৫ম দিন","৬ষ্ঠ দিন","৭ম দিন"};
    java.text.SimpleDateFormat df=new java.text.SimpleDateFormat("d MMM, EEEE",new java.util.Locale("bn","BD"));
    if(take==0){
      LinearLayout ok=col();ok.setBackground(cardBg(cardC(),16));pad(ok,16,14,16,14);
      root.addView(ok,lp(-1,-2,12));
      ok.addView(tv("এখনো কোনো নোট নেই",16,NAVY,true));
      ok.addView(tv("আগে কয়েকটা নোট বানাও — তারপর due/শিখছি/পুরোনো নোট থেকে sprint সাজানো যাবে।",13,MUT,false),lp(-1,-2,4));
      plan.append("\nএখনো কোনো নোট নেই।\n");
    }
    for(int d=0;d<7&&d*5<take;d++){
      String date=df.format(new java.util.Date(now+d*86400000L));
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv("📅 "+dayNames[d]+" — "+date,16,0xFF7C2D12,true));
      plan.append("\n📅 ").append(dayNames[d]).append(" — ").append(date).append("\n");
      for(int i=d*5;i<Math.min(take,(d+1)*5);i++){
        final JSONObject o=ranked.get(i);
        String why=o.optLong("remindAt")>0&&o.optLong("remindAt")<=now?"⏰ due":
          ("learning".equals(o.optString("mastery"))?"📖 শিখছি":
          ("mastered".equals(o.optString("mastery"))?"✅ ঝালাই":"🕘 ঝালাই"));
        String line=why+"  "+o.optString("title")+"  ("+o.optString("subject")+" › "+o.optString("topic")+")";
        Button nb=btn(line,Color.WHITE,NAVY);nb.setTextSize(13);
        card.addView(nb,lp(-1,dp(50),8));nb.setOnClickListener(v->showDetail(o));
        plan.append("• ").append(line).append("\n");
      }
      card.addView(tv("শেষে ১০ মিনিট: আজকের নোটগুলো না দেখে মনে করে বলো/লেখো, ভুল হলে ভুলের খাতায় তোলো।",12,MUT,false),lp(-1,-2,8));
      plan.append("• শেষে ১০ মিনিট না দেখে মনে করে যাচাই, ভুল হলে ভুলের খাতায় তোলো।\n");
    }
    final String planText=plan.toString();
    LinearLayout actions=row();root.addView(actions,lp(-1,-2,14));
    Button saveB=btn("📝 sprint নোটে সেভ",0xFF7C2D12,Color.WHITE);saveB.setTextSize(13);
    actions.addView(saveB,new LinearLayout.LayoutParams(0,dp(52),1));
    saveB.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
      n.put("id",UUID.randomUUID().toString());n.put("book","পরীক্ষার প্রস্তুতি");
      n.put("subject","সাধারণ");n.put("topic","৭ দিনের sprint");
      n.put("title","🏃 ৭ দিনের revision sprint");n.put("body",planText);
      n.put("tags","revision,sprint,পরীক্ষা");n.put("img","");n.put("ts",t);n.put("createdAt",t);
      notes.put(n);logActivity("create");save();toast("sprint নোটে সেভ হয়েছে 📝");showDetail(n);
    }catch(Exception e){toast("সেভ হয়নি");}});
    View ag=new View(this);actions.addView(ag,new LinearLayout.LayoutParams(dp(8),1));
    Button copyB=btn("📋 sprint কপি",Color.WHITE,0xFF7C2D12);copyB.setTextSize(13);
    actions.addView(copyB,new LinearLayout.LayoutParams(0,dp(52),1));
    copyB.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
      cm.setPrimaryClip(ClipData.newPlainText("revision sprint",planText));toast("sprint কপি হয়েছে ✓");});
    root.addView(tv("সৎ কথা: sprint শুধু অ্যাপে থাকা নোটের অবস্থা (due, শিখছি/শেখা, প্রিয়, শেষ খোলা) থেকে সাজানো — নতুন অধ্যায় শেখা বা ক্লাসের কাজ এতে ধরা নেই। কোনো দিন বাদ গেলে পরের দিন থেকে আবার শুরু করো, পুরো plan ভেঙে ফেলার দরকার নেই।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v7.7.0: practice sheet from own notes ----------
  String practiceHint(JSONObject o){
    String t=(o.optString("body")+" "+o.optString("ocr")).trim().replaceAll("\\s+"," ");
    if(t.isEmpty())return "এই নোটে লেখা নেই — ছবির পৃষ্ঠা খুলে মিলিয়ে নাও।";
    return t.length()>420?t.substring(0,420)+"…":t;
  }
  void showPracticeSheet(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setContentDescription("হোমে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  ✍️ অনুশীলনী প্রশ্নপত্র",21,NAVY,true));
    long now=System.currentTimeMillis();
    java.util.ArrayList<JSONObject> ranked=new java.util.ArrayList<>();
    for(JSONObject o:list())if(!o.optString("title").trim().isEmpty())ranked.add(o);
    java.util.Collections.sort(ranked,(a,b)->Integer.compare(sprintScore(b,now),sprintScore(a,now)));
    if(ranked.size()>10)ranked=new java.util.ArrayList<>(ranked.subList(0,10));
    if(practiceSeed!=0)java.util.Collections.shuffle(ranked,new java.util.Random(practiceSeed));
    int done=0;for(JSONObject o:ranked){String id=o.optString("id");
      if(practiceKnown.contains(id)||practiceUnknown.contains(id))done++;}
    LinearLayout sum=col();sum.setBackground(grad(0xFF065F46,0xFF059669,16));pad(sum,16,14,16,14);
    root.addView(sum,lp(-1,-2,14));
    sum.addView(tv("🎯 "+ranked.size()+"টা প্রশ্ন  •  শেষ "+done+"টা  •  পারলাম "+practiceKnown.size()+"  •  পারলাম না "+practiceUnknown.size(),16,Color.WHITE,true));
    sum.addView(tv("আগে নোট না দেখে মুখে বলো বা খাতায় লেখো, তারপর উত্তর দেখে মিলিয়ে নাও। পারলাম না হলে সেই নোটটা আজই আবার পড়ো।",13,Color.WHITE,false),lp(-1,-2,4));
    StringBuilder sheet=new StringBuilder("✍️ অনুশীলনী প্রশ্নপত্র\nতারিখ: "
      +new java.text.SimpleDateFormat("d MMM yyyy",new java.util.Locale("bn","BD")).format(new java.util.Date(now))+"\n");
    StringBuilder answers=new StringBuilder("\n\n— উত্তর মিলিয়ে দেখো —\n");
    if(ranked.isEmpty()){
      LinearLayout ok=col();ok.setBackground(cardBg(cardC(),16));pad(ok,16,14,16,14);
      root.addView(ok,lp(-1,-2,12));
      ok.addView(tv("এখনো প্রশ্ন বানানোর মতো নোট নেই",16,NAVY,true));
      ok.addView(tv("শিরোনামসহ কয়েকটা নোট বানাও — due, শিখছি আর পুরোনো নোট আগে আসবে।",13,MUT,false),lp(-1,-2,4));
      sheet.append("\nএখনো কোনো নোট নেই।\n");
    }
    String[] stems={"নিজের ভাষায় ব্যাখ্যা করো: ","মূল পয়েন্টগুলো সাজিয়ে লেখো: ",
      "উদাহরণসহ বুঝিয়ে বলো: ","পরীক্ষায় এলে কীভাবে উত্তর শুরু করবে: "};
    for(int i=0;i<ranked.size();i++){
      final JSONObject o=ranked.get(i);final String id=o.optString("id");
      String q=stems[i%stems.length]+o.optString("title");
      String meta=o.optString("subject")+" › "+o.optString("topic");
      sheet.append("\n").append(i+1).append(". ").append(q).append("  (").append(meta).append(")\n");
      answers.append(i+1).append(". ").append(o.optString("title")).append(": ")
        .append(practiceHint(o)).append("\n");
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      String mark=practiceKnown.contains(id)?"  ✅ পারলাম":practiceUnknown.contains(id)?"  ❌ পারলাম না":"";
      card.addView(tv((i+1)+". "+q+mark,16,NAVY,true));
      card.addView(tv(meta,12,MUT,false),lp(-1,-2,3));
      if(practiceRevealed.contains(id)){
        LinearLayout hint=col();hint.setBackground(cardBg(dark()?0xFF0F2E24:0xFFECFDF5,12));pad(hint,12,10,12,10);
        card.addView(hint,lp(-1,-2,8));
        hint.addView(tv("💡 উত্তর মিলিয়ে দেখো",13,0xFF065F46,true));
        hint.addView(tv(practiceHint(o),13,NAVY,false),lp(-1,-2,3));
      }
      LinearLayout row1=row();card.addView(row1,lp(-1,-2,8));
      Button reveal=btn(practiceRevealed.contains(id)?"🙈 উত্তর লুকাও":"👁️ উত্তর দেখো",Color.WHITE,0xFF065F46);
      reveal.setTextSize(13);row1.addView(reveal,new LinearLayout.LayoutParams(0,dp(48),1));
      reveal.setOnClickListener(v->{if(practiceRevealed.contains(id))practiceRevealed.remove(id);
        else practiceRevealed.add(id);showPracticeSheet();});
      View g1=new View(this);row1.addView(g1,new LinearLayout.LayoutParams(dp(8),1));
      Button open=btn("📖 নোট খুলো",Color.WHITE,NAVY);open.setTextSize(13);
      row1.addView(open,new LinearLayout.LayoutParams(0,dp(48),1));
      open.setOnClickListener(v->showDetail(o));
      LinearLayout row2=row();card.addView(row2,lp(-1,-2,8));
      Button yes=btn("✅ পারলাম",0xFF059669,Color.WHITE);yes.setTextSize(13);
      row2.addView(yes,new LinearLayout.LayoutParams(0,dp(48),1));
      yes.setOnClickListener(v->{practiceKnown.add(id);practiceUnknown.remove(id);
        logActivity("practice");touchStreak();showPracticeSheet();});
      View g2=new View(this);row2.addView(g2,new LinearLayout.LayoutParams(dp(8),1));
      Button no=btn("❌ পারলাম না",Color.WHITE,0xFFDC2626);no.setTextSize(13);
      row2.addView(no,new LinearLayout.LayoutParams(0,dp(48),1));
      no.setOnClickListener(v->{practiceUnknown.add(id);practiceKnown.remove(id);
        practiceRevealed.add(id);logActivity("practice");touchStreak();showPracticeSheet();});
    }
    final String sheetText=sheet.toString()+answers.toString();
    LinearLayout actions=row();root.addView(actions,lp(-1,-2,14));
    Button shuffle=btn("🔀 এলোমেলো সাজাও",Color.WHITE,0xFF065F46);shuffle.setTextSize(13);
    actions.addView(shuffle,new LinearLayout.LayoutParams(0,dp(52),1));
    shuffle.setOnClickListener(v->{practiceSeed=System.nanoTime();showPracticeSheet();});
    View ag=new View(this);actions.addView(ag,new LinearLayout.LayoutParams(dp(8),1));
    Button reset=btn("↺ হিসাব মুছো",Color.WHITE,NAVY);reset.setTextSize(13);
    actions.addView(reset,new LinearLayout.LayoutParams(0,dp(52),1));
    reset.setOnClickListener(v->{practiceKnown.clear();practiceUnknown.clear();
      practiceRevealed.clear();practiceSeed=0;showPracticeSheet();});
    LinearLayout actions2=row();root.addView(actions2,lp(-1,-2,8));
    Button saveB=btn("📝 প্রশ্নপত্র নোটে সেভ",0xFF065F46,Color.WHITE);saveB.setTextSize(13);
    actions2.addView(saveB,new LinearLayout.LayoutParams(0,dp(52),1));
    saveB.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
      n.put("id",UUID.randomUUID().toString());n.put("book","পরীক্ষার প্রস্তুতি");
      n.put("subject","সাধারণ");n.put("topic","অনুশীলনী প্রশ্নপত্র");
      n.put("title","✍️ অনুশীলনী প্রশ্নপত্র");n.put("body",sheetText);
      n.put("tags","practice,প্রশ্নপত্র,পরীক্ষা");n.put("img","");n.put("ts",t);n.put("createdAt",t);
      notes.put(n);logActivity("create");save();toast("প্রশ্নপত্র নোটে সেভ হয়েছে 📝");showDetail(n);
    }catch(Exception e){toast("সেভ হয়নি");}});
    View ag2=new View(this);actions2.addView(ag2,new LinearLayout.LayoutParams(dp(8),1));
    Button copyB=btn("📋 প্রশ্নপত্র কপি",Color.WHITE,0xFF065F46);copyB.setTextSize(13);
    actions2.addView(copyB,new LinearLayout.LayoutParams(0,dp(52),1));
    copyB.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
      cm.setPrimaryClip(ClipData.newPlainText("practice sheet",sheetText));toast("প্রশ্নপত্র কপি হয়েছে ✓");});
    root.addView(tv("সৎ কথা: প্রশ্নগুলো তোমার নোটের শিরোনাম থেকে সাজানো অনুশীলন — বোর্ডের আসল প্রশ্ন নয়। ছবির নোটের উত্তর লেখায় না থাকলে নোট খুলে ছবি দেখে মিলিয়ে নাও।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v7.8.0: one-page summary ----------
  String summaryKeyLine(JSONObject o){
    String t=(o.optString("body")+" "+o.optString("ocr")).trim().replaceAll("\\s+"," ");
    if(t.isEmpty())return "লেখা নেই — ছবির পৃষ্ঠা খুলে দেখো।";
    String[] parts=t.split("(?<=[।.!?])\\s+|\\n+");
    String best="";
    for(String part:parts){String x=part.trim().replaceFirst("^[•\\-\\d.)\\s]+","");
      if(x.length()>=18&&x.length()<=220){best=x;break;}}
    if(best.isEmpty())best=t;
    return best.length()>200?best.substring(0,200)+"…":best;
  }
  void showOnePageSummary(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setContentDescription("হোমে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  📄 এক পৃষ্ঠার সারাংশ",21,NAVY,true));
    long now=System.currentTimeMillis();
    java.util.TreeSet<String> subjects=new java.util.TreeSet<>();
    for(JSONObject o:list()){String sub=o.optString("subject").trim();if(!sub.isEmpty())subjects.add(sub);}
    if(!summarySubject.equals("সব বিষয়")&&!subjects.contains(summarySubject))summarySubject="সব বিষয়";
    LinearLayout chips=row();root.addView(chips,lp(-1,-2,14));
    java.util.ArrayList<String> chipNames=new java.util.ArrayList<>();chipNames.add("সব বিষয়");chipNames.addAll(subjects);
    HorizontalScrollView hsv=new HorizontalScrollView(this);hsv.setHorizontalScrollBarEnabled(false);
    LinearLayout chipRow=row();hsv.addView(chipRow);chips.addView(hsv);
    for(String name:chipNames){final String nm=name;boolean on=nm.equals(summarySubject);
      Button c=btn(nm,on?0xFF7C2D12:Color.WHITE,on?Color.WHITE:0xFF7C2D12);c.setTextSize(13);
      chipRow.addView(c,lp(-2,dp(44),0));c.setOnClickListener(v->{summarySubject=nm;showOnePageSummary();});
      View sp=new View(this);chipRow.addView(sp,new LinearLayout.LayoutParams(dp(8),1));}
    java.util.ArrayList<JSONObject> ranked=new java.util.ArrayList<>();
    for(JSONObject o:list())if(!o.optString("title").trim().isEmpty()
      &&(summarySubject.equals("সব বিষয়")||summarySubject.equals(o.optString("subject").trim())))ranked.add(o);
    java.util.Collections.sort(ranked,(a,b)->Integer.compare(sprintScore(b,now),sprintScore(a,now)));
    if(ranked.size()>15)ranked=new java.util.ArrayList<>(ranked.subList(0,15));
    int included=0;for(JSONObject o:ranked)if(!summaryOff.contains(o.optString("id")))included++;
    LinearLayout sum=col();sum.setBackground(grad(0xFF7C2D12,0xFFB45309,16));pad(sum,16,14,16,14);
    root.addView(sum,lp(-1,-2,12));
    sum.addView(tv("🎯 "+summarySubject+"  •  "+included+"/"+ranked.size()+"টা নোট সারাংশে আছে",16,Color.WHITE,true));
    sum.addView(tv("পরীক্ষার আগের রাতে শুধু এই পৃষ্ঠাটা পড়লেই মূল পয়েন্টগুলো মনে পড়বে। যেটা লাগবে না, “বাদ দাও” চাপো।",13,Color.WHITE,false),lp(-1,-2,4));
    StringBuilder text=new StringBuilder("📄 এক পৃষ্ঠার সারাংশ — "+summarySubject+"\nতারিখ: "
      +new java.text.SimpleDateFormat("d MMM yyyy",new java.util.Locale("bn","BD")).format(new java.util.Date(now))+"\n");
    if(ranked.isEmpty()){
      LinearLayout ok=col();ok.setBackground(cardBg(cardC(),16));pad(ok,16,14,16,14);
      root.addView(ok,lp(-1,-2,12));
      ok.addView(tv("এই বিষয়ে এখনো নোট নেই",16,NAVY,true));
      ok.addView(tv("শিরোনাম আর দুই-এক লাইন লেখাসহ নোট বানাও — সারাংশ নিজে নিজে সাজবে।",13,MUT,false),lp(-1,-2,4));
      text.append("\nএখনো কোনো নোট নেই।\n");
    }
    int no=0;
    for(JSONObject o:ranked){
      final String id=o.optString("id");boolean off=summaryOff.contains(id);
      String line=summaryKeyLine(o);
      if(!off){no++;text.append("\n").append(no).append(". ").append(o.optString("title"))
        .append(" (").append(o.optString("subject")).append(" › ").append(o.optString("topic")).append(")\n   ")
        .append(line).append("\n");}
      LinearLayout card=col();card.setBackground(cardBg(off?(dark()?0xFF111827:0xFFF1F5F9):cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv((off?"🚫 ":"")+o.optString("title"),16,off?MUT:NAVY,true));
      card.addView(tv(o.optString("subject")+" › "+o.optString("topic"),12,MUT,false),lp(-1,-2,3));
      if(!off)card.addView(tv(line,14,NAVY,false),lp(-1,-2,6));
      LinearLayout row1=row();card.addView(row1,lp(-1,-2,8));
      Button toggle=btn(off?"↩️ আবার রাখো":"🚫 বাদ দাও",Color.WHITE,off?0xFF059669:0xFFDC2626);
      toggle.setTextSize(13);row1.addView(toggle,new LinearLayout.LayoutParams(0,dp(48),1));
      toggle.setOnClickListener(v->{if(summaryOff.contains(id))summaryOff.remove(id);else summaryOff.add(id);showOnePageSummary();});
      View g=new View(this);row1.addView(g,new LinearLayout.LayoutParams(dp(8),1));
      Button open=btn("📖 নোট খুলো",Color.WHITE,NAVY);open.setTextSize(13);
      row1.addView(open,new LinearLayout.LayoutParams(0,dp(48),1));
      open.setOnClickListener(v->showDetail(o));
    }
    final String summaryText=text.toString();
    LinearLayout actions=row();root.addView(actions,lp(-1,-2,14));
    Button saveB=btn("📝 সারাংশ নোটে সেভ",0xFF7C2D12,Color.WHITE);saveB.setTextSize(13);
    actions.addView(saveB,new LinearLayout.LayoutParams(0,dp(52),1));
    saveB.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
      n.put("id",UUID.randomUUID().toString());n.put("book","পরীক্ষার প্রস্তুতি");
      n.put("subject",summarySubject.equals("সব বিষয়")?"সাধারণ":summarySubject);n.put("topic","এক পৃষ্ঠার সারাংশ");
      n.put("title","📄 এক পৃষ্ঠার সারাংশ — "+summarySubject);n.put("body",summaryText);
      n.put("tags","summary,সারাংশ,পরীক্ষা");n.put("img","");n.put("ts",t);n.put("createdAt",t);
      notes.put(n);logActivity("create");save();toast("সারাংশ নোটে সেভ হয়েছে 📝");showDetail(n);
    }catch(Exception e){toast("সেভ হয়নি");}});
    View ag=new View(this);actions.addView(ag,new LinearLayout.LayoutParams(dp(8),1));
    Button copyB=btn("📋 সারাংশ কপি",Color.WHITE,0xFF7C2D12);copyB.setTextSize(13);
    actions.addView(copyB,new LinearLayout.LayoutParams(0,dp(52),1));
    copyB.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
      cm.setPrimaryClip(ClipData.newPlainText("one page summary",summaryText));toast("সারাংশ কপি হয়েছে ✓");});
    root.addView(tv("সৎ কথা: সারাংশের মূল লাইন তোমার নোটের লেখা থেকেই বেছে নেওয়া — ছবির নোটে লেখা না থাকলে সেই নোট খুলে ছবি দেখতে হবে। এটা শেষ মুহূর্তের ঝালাই, পুরো পড়ার বদলি নয়।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v7.9.0: target practice (subject session with consequences) ----------
  void showTargetPractice(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setContentDescription("হোমে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  🎯 লক্ষ্য অনুশীলন",21,NAVY,true));
    long now=System.currentTimeMillis();
    java.util.TreeSet<String> subjects=new java.util.TreeSet<>();
    for(JSONObject o:list()){String sub=o.optString("subject").trim();if(!sub.isEmpty())subjects.add(sub);}
    if(!targetSubject.equals("সব বিষয়")&&!subjects.contains(targetSubject))targetSubject="সব বিষয়";
    LinearLayout chips=row();root.addView(chips,lp(-1,-2,14));
    java.util.ArrayList<String> chipNames=new java.util.ArrayList<>();chipNames.add("সব বিষয়");chipNames.addAll(subjects);
    HorizontalScrollView hsv=new HorizontalScrollView(this);hsv.setHorizontalScrollBarEnabled(false);
    LinearLayout chipRow=row();hsv.addView(chipRow);chips.addView(hsv);
    for(String name:chipNames){final String nm=name;boolean on=nm.equals(targetSubject);
      Button c=btn(nm,on?0xFF7C3AED:Color.WHITE,on?Color.WHITE:0xFF7C3AED);c.setTextSize(13);
      chipRow.addView(c,lp(-2,dp(44),0));
      c.setOnClickListener(v->{targetSubject=nm;targetKnown.clear();targetUnknown.clear();
        targetRevealed.clear();targetApplied=false;showTargetPractice();});
      View sp=new View(this);chipRow.addView(sp,new LinearLayout.LayoutParams(dp(8),1));}
    java.util.ArrayList<JSONObject> ranked=new java.util.ArrayList<>();
    for(JSONObject o:list())if(!o.optString("title").trim().isEmpty()
      &&(targetSubject.equals("সব বিষয়")||targetSubject.equals(o.optString("subject").trim())))ranked.add(o);
    java.util.Collections.sort(ranked,(a,b)->Integer.compare(sprintScore(b,now),sprintScore(a,now)));
    final java.util.ArrayList<JSONObject> session=ranked.size()>8?
      new java.util.ArrayList<>(ranked.subList(0,8)):ranked;
    int done=0;for(JSONObject o:session){String id=o.optString("id");
      if(targetKnown.contains(id)||targetUnknown.contains(id))done++;}
    int pct=session.isEmpty()?0:(int)Math.round(100.0*targetKnown.size()/session.size());
    int best=prefs().getInt("targetBest_"+targetSubject,-1);
    LinearLayout sum=col();sum.setBackground(grad(0xFF7C3AED,0xFF2563EB,16));pad(sum,16,14,16,14);
    root.addView(sum,lp(-1,-2,12));
    sum.addView(tv("🎯 "+targetSubject+"  •  "+session.size()+"টা নোট  •  শেষ "+done+"টা  •  জানি "+targetKnown.size()+"  •  জানি না "+targetUnknown.size(),16,Color.WHITE,true));
    sum.addView(tv("আগে না দেখে মনে করে বলো, তারপর উত্তর মিলিয়ে জানি/জানি না দাও। সব শেষে “ফলাফল সেভ” চাপলে জানি না নোটে আগামীকালের reminder, জানি নোটে spaced revision তারিখ বসবে।"
      +(best>=0?" এই বিষয়ে সেরা score: "+best+"%":""),13,Color.WHITE,false),lp(-1,-2,4));
    if(targetApplied)sum.addView(tv("✅ এই session-এর ফলাফল সেভ হয়ে গেছে — আবার করতে “নতুন session” চাপো।",13,Color.WHITE,true),lp(-1,-2,4));
    StringBuilder text=new StringBuilder("🎯 লক্ষ্য অনুশীলন — "+targetSubject+"\nতারিখ: "
      +new java.text.SimpleDateFormat("d MMM yyyy",new java.util.Locale("bn","BD")).format(new java.util.Date(now))
      +"\nScore: "+targetKnown.size()+"/"+session.size()+" ("+pct+"%)\n");
    if(session.isEmpty()){
      LinearLayout ok=col();ok.setBackground(cardBg(cardC(),16));pad(ok,16,14,16,14);
      root.addView(ok,lp(-1,-2,12));
      ok.addView(tv("এই বিষয়ে এখনো নোট নেই",16,NAVY,true));
      ok.addView(tv("শিরোনামসহ কয়েকটা নোট বানাও — due, শিখছি আর পুরোনো নোট আগে আসবে।",13,MUT,false),lp(-1,-2,4));
      text.append("\nএখনো কোনো নোট নেই।\n");
    }
    for(int i=0;i<session.size();i++){
      final JSONObject o=session.get(i);final String id=o.optString("id");
      String mark=targetKnown.contains(id)?"  ✅ জানি":targetUnknown.contains(id)?"  ❌ জানি না":"";
      text.append("\n").append(i+1).append(". ").append(o.optString("title"))
        .append(" (").append(o.optString("subject")).append(" › ").append(o.optString("topic")).append(")")
        .append(mark.isEmpty()?"  — উত্তর দেওয়া হয়নি":mark).append("\n   ")
        .append(summaryKeyLine(o)).append("\n");
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv((i+1)+". "+o.optString("title")+mark,16,NAVY,true));
      card.addView(tv(o.optString("subject")+" › "+o.optString("topic"),12,MUT,false),lp(-1,-2,3));
      if(targetRevealed.contains(id)){
        LinearLayout hint=col();hint.setBackground(cardBg(dark()?0xFF221A3F:0xFFF5F3FF,12));pad(hint,12,10,12,10);
        card.addView(hint,lp(-1,-2,8));
        hint.addView(tv("💡 মূল লাইন মিলিয়ে দেখো",13,0xFF7C3AED,true));
        hint.addView(tv(summaryKeyLine(o),13,NAVY,false),lp(-1,-2,3));
      }
      LinearLayout row1=row();card.addView(row1,lp(-1,-2,8));
      Button reveal=btn(targetRevealed.contains(id)?"🙈 উত্তর লুকাও":"👁️ উত্তর দেখো",Color.WHITE,0xFF7C3AED);
      reveal.setTextSize(13);row1.addView(reveal,new LinearLayout.LayoutParams(0,dp(48),1));
      reveal.setOnClickListener(v->{if(targetRevealed.contains(id))targetRevealed.remove(id);
        else targetRevealed.add(id);showTargetPractice();});
      View g1=new View(this);row1.addView(g1,new LinearLayout.LayoutParams(dp(8),1));
      Button open=btn("📖 নোট খুলো",Color.WHITE,NAVY);open.setTextSize(13);
      row1.addView(open,new LinearLayout.LayoutParams(0,dp(48),1));
      open.setOnClickListener(v->showDetail(o));
      LinearLayout row2=row();card.addView(row2,lp(-1,-2,8));
      Button yes=btn("✅ জানি",0xFF059669,Color.WHITE);yes.setTextSize(13);
      row2.addView(yes,new LinearLayout.LayoutParams(0,dp(48),1));
      yes.setOnClickListener(v->{if(targetApplied){toast("ফলাফল সেভ হয়ে গেছে — নতুন session শুরু করো");return;}
        targetKnown.add(id);targetUnknown.remove(id);showTargetPractice();});
      View g2=new View(this);row2.addView(g2,new LinearLayout.LayoutParams(dp(8),1));
      Button no=btn("❌ জানি না",Color.WHITE,0xFFDC2626);no.setTextSize(13);
      row2.addView(no,new LinearLayout.LayoutParams(0,dp(48),1));
      no.setOnClickListener(v->{if(targetApplied){toast("ফলাফল সেভ হয়ে গেছে — নতুন session শুরু করো");return;}
        targetUnknown.add(id);targetKnown.remove(id);targetRevealed.add(id);showTargetPractice();});
    }
    final String resultText=text.toString();final int doneCount=done;final int scorePct=pct;
    LinearLayout actions=row();root.addView(actions,lp(-1,-2,14));
    Button finish=btn(targetApplied?"✅ ফলাফল সেভ হয়েছে":"🏁 ফলাফল সেভ করো",0xFF7C3AED,Color.WHITE);
    finish.setTextSize(13);actions.addView(finish,new LinearLayout.LayoutParams(0,dp(52),1));
    finish.setOnClickListener(v->{
      if(session.isEmpty()){toast("আগে এই বিষয়ে নোট বানাও");return;}
      if(targetApplied){toast("ফলাফল আগেই সেভ হয়েছে");return;}
      if(doneCount<session.size()){toast("আগে সবগুলোর জানি/জানি না দাও ("+doneCount+"/"+session.size()+")");return;}
      try{Calendar cal=Calendar.getInstance();cal.add(Calendar.DAY_OF_YEAR,1);
        cal.set(Calendar.HOUR_OF_DAY,9);cal.set(Calendar.MINUTE,0);cal.set(Calendar.SECOND,0);
        for(JSONObject o:session){String id=o.optString("id");
          if(targetUnknown.contains(id)){o.put("mastery","learning");
            o.put("remindAt",cal.getTimeInMillis());}
          else{int c=o.optInt("reviewCount")+1;o.put("reviewCount",c);
            o.put("lastReviewed",System.currentTimeMillis());
            o.put("remindAt",System.currentTimeMillis()+nextReviewDays(c)*86400000L);}
          scheduleReminder(o);}
        int oldBest=prefs().getInt("targetBest_"+targetSubject,-1);
        if(scorePct>oldBest)prefs().edit().putInt("targetBest_"+targetSubject,scorePct).apply();
        targetApplied=true;logActivity("practice");touchStreak();updateWidget();save();
        askNotifPermission();toast("ফলাফল সেভ হয়েছে 🎯 Score "+scorePct+"%");
        showTargetPractice();
      }catch(Exception e){toast("ফলাফল সেভ হয়নি");}});
    View ag=new View(this);actions.addView(ag,new LinearLayout.LayoutParams(dp(8),1));
    Button reset=btn("↺ নতুন session",Color.WHITE,NAVY);reset.setTextSize(13);
    actions.addView(reset,new LinearLayout.LayoutParams(0,dp(52),1));
    reset.setOnClickListener(v->{targetKnown.clear();targetUnknown.clear();
      targetRevealed.clear();targetApplied=false;showTargetPractice();});
    LinearLayout actions2=row();root.addView(actions2,lp(-1,-2,8));
    Button saveB=btn("📝 ফলাফল নোটে সেভ",0xFF7C3AED,Color.WHITE);saveB.setTextSize(13);
    actions2.addView(saveB,new LinearLayout.LayoutParams(0,dp(52),1));
    saveB.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
      n.put("id",UUID.randomUUID().toString());n.put("book","পরীক্ষার প্রস্তুতি");
      n.put("subject",targetSubject.equals("সব বিষয়")?"সাধারণ":targetSubject);n.put("topic","লক্ষ্য অনুশীলন");
      n.put("title","🎯 লক্ষ্য অনুশীলন — "+targetSubject);n.put("body",resultText);
      n.put("tags","target,অনুশীলন,পরীক্ষা");n.put("img","");n.put("ts",t);n.put("createdAt",t);
      notes.put(n);logActivity("create");save();toast("ফলাফল নোটে সেভ হয়েছে 📝");showDetail(n);
    }catch(Exception e){toast("সেভ হয়নি");}});
    View ag2=new View(this);actions2.addView(ag2,new LinearLayout.LayoutParams(dp(8),1));
    Button copyB=btn("📋 ফলাফল কপি",Color.WHITE,0xFF7C3AED);copyB.setTextSize(13);
    actions2.addView(copyB,new LinearLayout.LayoutParams(0,dp(52),1));
    copyB.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
      cm.setPrimaryClip(ClipData.newPlainText("target practice",resultText));toast("ফলাফল কপি হয়েছে ✓");});
    root.addView(tv("সৎ কথা: মূল লাইন তোমার নোটের লেখা থেকেই নেওয়া — ছবির নোটে লেখা না থাকলে নোট খুলে ছবি দেখে মিলিয়ে নাও। জানি/জানি না সৎভাবে দিলেই reminder কাজে লাগবে।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v8.0.0: viva (oral exam, one question at a time) ----------
  void showViva(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setContentDescription("হোমে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  🎤 মৌখিক পরীক্ষা",21,NAVY,true));
    long now=System.currentTimeMillis();
    java.util.TreeSet<String> subjects=new java.util.TreeSet<>();
    for(JSONObject o:list()){String sub=o.optString("subject").trim();if(!sub.isEmpty())subjects.add(sub);}
    if(!vivaSubject.equals("সব বিষয়")&&!subjects.contains(vivaSubject))vivaSubject="সব বিষয়";
    HorizontalScrollView hsv=new HorizontalScrollView(this);hsv.setHorizontalScrollBarEnabled(false);
    LinearLayout chipRow=row();hsv.addView(chipRow);root.addView(hsv,lp(-1,-2,14));
    java.util.ArrayList<String> chipNames=new java.util.ArrayList<>();chipNames.add("সব বিষয়");chipNames.addAll(subjects);
    for(String name:chipNames){final String nm=name;boolean on=nm.equals(vivaSubject);
      Button c=btn(nm,on?0xFFBE123C:Color.WHITE,on?Color.WHITE:0xFFBE123C);c.setTextSize(13);
      chipRow.addView(c,lp(-2,dp(44),0));
      c.setOnClickListener(v->{vivaSubject=nm;vivaIdx=0;vivaScore=0;vivaDone.clear();vivaWeak.clear();
        vivaRevealed=false;vivaApplied=false;showViva();});
      View sp=new View(this);chipRow.addView(sp,new LinearLayout.LayoutParams(dp(8),1));}
    java.util.ArrayList<JSONObject> ranked=new java.util.ArrayList<>();
    for(JSONObject o:list())if(!o.optString("title").trim().isEmpty()
      &&(vivaSubject.equals("সব বিষয়")||vivaSubject.equals(o.optString("subject").trim())))ranked.add(o);
    java.util.Collections.sort(ranked,(a,b)->Integer.compare(sprintScore(b,now),sprintScore(a,now)));
    final java.util.ArrayList<JSONObject> session=ranked.size()>10?
      new java.util.ArrayList<>(ranked.subList(0,10)):ranked;
    if(vivaSeed!=0)java.util.Collections.shuffle(session,new java.util.Random(vivaSeed));
    int max=session.size()*2;
    int pct=max==0?0:(int)Math.round(100.0*vivaScore/max);
    int best=prefs().getInt("vivaBest_"+vivaSubject,-1);
    LinearLayout sum=col();sum.setBackground(grad(0xFFBE123C,0xFF7C3AED,16));pad(sum,16,14,16,14);
    root.addView(sum,lp(-1,-2,12));
    sum.addView(tv("🎤 "+vivaSubject+"  •  প্রশ্ন "+Math.min(vivaIdx+1,Math.max(session.size(),1))+"/"+session.size()
      +"  •  নম্বর "+vivaScore+"/"+max+(vivaDone.size()==session.size()&&!session.isEmpty()?" ("+pct+"%)":""),16,Color.WHITE,true));
    sum.addView(tv("প্রশ্নটা পড়ে মুখে উত্তর বলো (মনে মনে নয়), তারপর মূল লাইন মিলিয়ে সৎভাবে নম্বর দাও: পুরো পারলে ২, আংশিক ১, না পারলে ০।"
      +(best>=0?" এই বিষয়ে সেরা: "+best+"%":""),13,Color.WHITE,false),lp(-1,-2,4));
    StringBuilder text=new StringBuilder("🎤 মৌখিক পরীক্ষা — "+vivaSubject+"\nতারিখ: "
      +new java.text.SimpleDateFormat("d MMM yyyy",new java.util.Locale("bn","BD")).format(new java.util.Date(now))
      +"\nনম্বর: "+vivaScore+"/"+max+" ("+pct+"%)\n");
    for(JSONObject o:session)text.append("\n• ").append(o.optString("title"))
      .append(vivaWeak.contains(o.optString("id"))?"  — দুর্বল (কাল আবার)":vivaDone.contains(o.optString("id"))?"  — উত্তর হয়েছে":"  — বাকি")
      .append("\n   ").append(summaryKeyLine(o)).append("\n");
    if(session.isEmpty()){
      LinearLayout ok=col();ok.setBackground(cardBg(cardC(),16));pad(ok,16,14,16,14);
      root.addView(ok,lp(-1,-2,12));
      ok.addView(tv("এই বিষয়ে এখনো নোট নেই",16,NAVY,true));
      ok.addView(tv("শিরোনামসহ কয়েকটা নোট বানাও — due, শিখছি আর পুরোনো নোট আগে প্রশ্ন হবে।",13,MUT,false),lp(-1,-2,4));
    } else if(vivaIdx>=session.size()){
      LinearLayout done=col();done.setBackground(cardBg(cardC(),16));pad(done,18,16,18,16);
      root.addView(done,lp(-1,-2,12));
      done.addView(tv(pct>=80?"🏆 দারুণ! "+pct+"%":pct>=50?"👍 ভালো, আরেকটু ঝালাই দরকার — "+pct+"%":"💪 এখন দুর্বল জায়গা জানা গেল — "+pct+"%",19,NAVY,true));
      done.addView(tv("দুর্বল নোট: "+vivaWeak.size()+"টা। “ফলাফল সেভ” চাপলে দুর্বল নোটে আগামীকাল সকাল ৯টার reminder ও শিখছি অবস্থা বসবে, বাকিগুলোতে review হিসাব যোগ হবে।",13,MUT,false),lp(-1,-2,6));
      Button finish=btn(vivaApplied?"✅ ফলাফল সেভ হয়েছে":"🏁 ফলাফল সেভ করো",0xFFBE123C,Color.WHITE);
      done.addView(finish,lp(-1,dp(52),12));
      final int scorePct=pct;
      finish.setOnClickListener(v->{if(vivaApplied){toast("ফলাফল আগেই সেভ হয়েছে");return;}
        try{Calendar cal=Calendar.getInstance();cal.add(Calendar.DAY_OF_YEAR,1);
          cal.set(Calendar.HOUR_OF_DAY,9);cal.set(Calendar.MINUTE,0);cal.set(Calendar.SECOND,0);
          for(JSONObject o:session){String id=o.optString("id");
            if(vivaWeak.contains(id)){o.put("mastery","learning");o.put("remindAt",cal.getTimeInMillis());}
            else{int c=o.optInt("reviewCount")+1;o.put("reviewCount",c);
              o.put("lastReviewed",System.currentTimeMillis());
              o.put("remindAt",System.currentTimeMillis()+nextReviewDays(c)*86400000L);}
            scheduleReminder(o);}
          int old=prefs().getInt("vivaBest_"+vivaSubject,-1);
          if(scorePct>old)prefs().edit().putInt("vivaBest_"+vivaSubject,scorePct).apply();
          vivaApplied=true;logActivity("practice");touchStreak();updateWidget();save();
          askNotifPermission();toast("মৌখিক পরীক্ষার ফলাফল সেভ হয়েছে 🎤 "+scorePct+"%");showViva();
        }catch(Exception e){toast("ফলাফল সেভ হয়নি");}});
    } else {
      final JSONObject o=session.get(vivaIdx);final String id=o.optString("id");
      LinearLayout card=col();card.setBackground(cardBg(cardC(),18));pad(card,18,18,18,18);
      root.addView(card,lp(-1,-2,12));
      card.addView(tv("প্রশ্ন "+(vivaIdx+1)+"  •  "+o.optString("subject")+" › "+o.optString("topic"),12,0xFFBE123C,true));
      card.addView(tv("“"+o.optString("title")+"” — এটা মুখে বুঝিয়ে বলো।",19,NAVY,true),lp(-1,-2,8));
      if(vivaRevealed){
        LinearLayout hint=col();hint.setBackground(cardBg(dark()?0xFF2A1020:0xFFFFF1F2,12));pad(hint,12,10,12,10);
        card.addView(hint,lp(-1,-2,10));
        hint.addView(tv("💡 মূল লাইন মিলিয়ে দেখো",13,0xFFBE123C,true));
        hint.addView(tv(summaryKeyLine(o),14,NAVY,false),lp(-1,-2,3));
      }
      LinearLayout row1=row();card.addView(row1,lp(-1,-2,12));
      Button reveal=btn(vivaRevealed?"🙈 উত্তর লুকাও":"👁️ উত্তর মিলিয়ে দেখো",Color.WHITE,0xFFBE123C);
      reveal.setTextSize(13);row1.addView(reveal,new LinearLayout.LayoutParams(0,dp(50),1));
      reveal.setOnClickListener(v->{vivaRevealed=!vivaRevealed;showViva();});
      View g1=new View(this);row1.addView(g1,new LinearLayout.LayoutParams(dp(8),1));
      Button open=btn("📖 নোট খুলো",Color.WHITE,NAVY);open.setTextSize(13);
      row1.addView(open,new LinearLayout.LayoutParams(0,dp(50),1));
      open.setOnClickListener(v->showDetail(o));
      LinearLayout row2=row();card.addView(row2,lp(-1,-2,8));
      int[] marks={2,1,0};String[] labels={"✅ পুরো পারলাম (২)","😐 আংশিক (১)","❌ পারলাম না (০)"};
      int[] colors={0xFF059669,0xFFD97706,0xFFDC2626};
      for(int i=0;i<3;i++){final int m=marks[i];
        Button b=btn(labels[i],i==1?Color.WHITE:colors[i],i==1?colors[i]:Color.WHITE);b.setTextSize(12);
        row2.addView(b,new LinearLayout.LayoutParams(0,dp(52),1));
        b.setOnClickListener(v->{vivaScore+=m;vivaDone.add(id);
          if(m<2)vivaWeak.add(id);vivaIdx++;vivaRevealed=false;showViva();});
        if(i<2){View g=new View(this);row2.addView(g,new LinearLayout.LayoutParams(dp(6),1));}}
      if(vivaIdx>0){Button undo=btn("↩️ আগের প্রশ্নে ফিরো (নম্বর আবার দিতে হবে)",Color.WHITE,MUT);
        undo.setTextSize(12);card.addView(undo,lp(-1,dp(44),8));
        undo.setOnClickListener(v->{toast("সৎভাবে আবার শুরু করতে নতুন session চাপো");});}
    }
    final String resultText=text.toString();
    LinearLayout actions=row();root.addView(actions,lp(-1,-2,14));
    Button reset=btn("🔀 নতুন session (এলোমেলো)",0xFFBE123C,Color.WHITE);reset.setTextSize(13);
    actions.addView(reset,new LinearLayout.LayoutParams(0,dp(52),1));
    reset.setOnClickListener(v->{vivaIdx=0;vivaScore=0;vivaDone.clear();vivaWeak.clear();
      vivaRevealed=false;vivaApplied=false;vivaSeed=System.nanoTime();showViva();});
    View ag=new View(this);actions.addView(ag,new LinearLayout.LayoutParams(dp(8),1));
    Button copyB=btn("📋 ফলাফল কপি",Color.WHITE,0xFFBE123C);copyB.setTextSize(13);
    actions.addView(copyB,new LinearLayout.LayoutParams(0,dp(52),1));
    copyB.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
      cm.setPrimaryClip(ClipData.newPlainText("viva",resultText));toast("ফলাফল কপি হয়েছে ✓");});
    Button saveB=btn("📝 ফলাফল নোটে সেভ",Color.WHITE,NAVY);saveB.setTextSize(13);
    root.addView(saveB,lp(-1,dp(50),8));
    saveB.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
      n.put("id",UUID.randomUUID().toString());n.put("book","পরীক্ষার প্রস্তুতি");
      n.put("subject",vivaSubject.equals("সব বিষয়")?"সাধারণ":vivaSubject);n.put("topic","মৌখিক পরীক্ষা");
      n.put("title","🎤 মৌখিক পরীক্ষা — "+vivaSubject);n.put("body",resultText);
      n.put("tags","viva,মৌখিক,পরীক্ষা");n.put("img","");n.put("ts",t);n.put("createdAt",t);
      notes.put(n);logActivity("create");save();toast("ফলাফল নোটে সেভ হয়েছে 📝");showDetail(n);
    }catch(Exception e){toast("সেভ হয়নি");}});
    root.addView(tv("সৎ কথা: প্রশ্ন তোমার নোটের শিরোনাম থেকে, মূল লাইন নোটের লেখা থেকে — ছবির নোটে লেখা না থাকলে নোট খুলে ছবি দেখে মিলিয়ে নাও। নিজেকে বেশি নম্বর দিলে দুর্বল জায়গা ধরা পড়বে না।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v8.1.0: CQ (creative question) writing practice ----------
  void showCqPractice(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);back.setMinWidth(dp(48));back.setMinHeight(dp(48));
    back.setContentDescription("হোমে ফিরে যাও");hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  ✒️ CQ লেখার অনুশীলন",21,NAVY,true));
    long now=System.currentTimeMillis();
    java.util.TreeSet<String> subjects=new java.util.TreeSet<>();
    for(JSONObject o:list()){String sub=o.optString("subject").trim();if(!sub.isEmpty())subjects.add(sub);}
    if(!cqSubject.equals("সব বিষয়")&&!subjects.contains(cqSubject))cqSubject="সব বিষয়";
    HorizontalScrollView hsv=new HorizontalScrollView(this);hsv.setHorizontalScrollBarEnabled(false);
    LinearLayout chipRow=row();hsv.addView(chipRow);root.addView(hsv,lp(-1,-2,14));
    java.util.ArrayList<String> chipNames=new java.util.ArrayList<>();chipNames.add("সব বিষয়");chipNames.addAll(subjects);
    for(String name:chipNames){final String nm=name;boolean on=nm.equals(cqSubject);
      Button c=btn(nm,on?0xFF0F766E:Color.WHITE,on?Color.WHITE:0xFF0F766E);c.setTextSize(13);
      chipRow.addView(c,lp(-2,dp(44),0));
      c.setOnClickListener(v->{cqSubject=nm;cqIdx=0;cqChecks.clear();cqDone.clear();cqMarks.clear();
        cqRevealed=false;cqApplied=false;showCqPractice();});
      View sp=new View(this);chipRow.addView(sp,new LinearLayout.LayoutParams(dp(8),1));}
    java.util.ArrayList<JSONObject> ranked=new java.util.ArrayList<>();
    for(JSONObject o:list())if(!o.optString("title").trim().isEmpty()
      &&(cqSubject.equals("সব বিষয়")||cqSubject.equals(o.optString("subject").trim())))ranked.add(o);
    java.util.Collections.sort(ranked,(a,b)->Integer.compare(sprintScore(b,now),sprintScore(a,now)));
    final java.util.ArrayList<JSONObject> session=ranked.size()>6?
      new java.util.ArrayList<>(ranked.subList(0,6)):ranked;
    if(cqSeed!=0)java.util.Collections.shuffle(session,new java.util.Random(cqSeed));
    int total=0;for(int m:cqMarks.values())total+=m;
    int max=session.size()*10;
    int pct=max==0?0:(int)Math.round(100.0*total/max);
    int best=prefs().getInt("cqBest_"+cqSubject,-1);
    LinearLayout sum=col();sum.setBackground(grad(0xFF0F766E,0xFF1D4ED8,16));pad(sum,16,14,16,14);
    root.addView(sum,lp(-1,-2,12));
    sum.addView(tv("✒️ "+cqSubject+"  •  প্রশ্ন "+Math.min(cqIdx+1,Math.max(session.size(),1))+"/"+session.size()
      +"  •  নম্বর "+total+"/"+max+(cqDone.size()==session.size()&&!session.isEmpty()?" ("+pct+"%)":""),16,Color.WHITE,true));
    sum.addView(tv("নোটের শিরোনামটাকে উদ্দীপকের বিষয় ধরে খাতায় বা নিচের খসড়ায় লেখো। তারপর ক/খ/গ/ঘ — কোন অংশ সত্যিই লিখেছ, শুধু সেটাতেই টিক দাও; টিক থেকেই নম্বর হবে (১+২+৩+৪=১০)।"
      +(best>=0?" এই বিষয়ে সেরা: "+best+"%":""),13,Color.WHITE,false),lp(-1,-2,4));
    String[] partNames={"ক — জ্ঞান (সংজ্ঞা/তথ্য)","খ — অনুধাবন (কেন/কীভাবে বুঝিয়ে)","গ — প্রয়োগ (উদ্দীপকে বসিয়ে)","ঘ — উচ্চতর দক্ষতা (বিশ্লেষণ/মূল্যায়ন)"};
    int[] partMarks={1,2,3,4};
    StringBuilder text=new StringBuilder("✒️ CQ লেখার অনুশীলন — "+cqSubject+"\nতারিখ: "
      +new java.text.SimpleDateFormat("d MMM yyyy",new java.util.Locale("bn","BD")).format(new java.util.Date(now))
      +"\nনম্বর: "+total+"/"+max+" ("+pct+"%)\n");
    for(JSONObject o:session){String id=o.optString("id");
      text.append("\n• ").append(o.optString("title"))
        .append(cqDone.contains(id)?"  — "+cqMarks.getOrDefault(id,0)+"/10"+(cqMarks.getOrDefault(id,0)<6?" (দুর্বল, কাল আবার)":""):"  — বাকি")
        .append("\n   ").append(summaryKeyLine(o)).append("\n");}
    if(session.isEmpty()){
      LinearLayout ok=col();ok.setBackground(cardBg(cardC(),16));pad(ok,16,14,16,14);
      root.addView(ok,lp(-1,-2,12));
      ok.addView(tv("এই বিষয়ে এখনো নোট নেই",16,NAVY,true));
      ok.addView(tv("শিরোনামসহ কয়েকটা নোট বানাও — due, শিখছি আর পুরোনো নোট আগে প্রশ্ন হবে।",13,MUT,false),lp(-1,-2,4));
    } else if(cqIdx>=session.size()){
      int weak=0;for(JSONObject o:session)if(cqMarks.getOrDefault(o.optString("id"),0)<6)weak++;
      LinearLayout done=col();done.setBackground(cardBg(cardC(),16));pad(done,18,16,18,16);
      root.addView(done,lp(-1,-2,12));
      done.addView(tv(pct>=80?"🏆 দারুণ লেখা! "+pct+"%":pct>=50?"👍 ভালো, কাঠামো আরেকটু পাকা করো — "+pct+"%":"💪 এখন জানা গেল কোন অংশে আটকায় — "+pct+"%",19,NAVY,true));
      done.addView(tv("দুর্বল (৬-এর কম) নোট: "+weak+"টা। “ফলাফল সেভ” চাপলে দুর্বল নোটে আগামীকাল সকাল ৯টার reminder ও শিখছি অবস্থা বসবে, বাকিগুলোতে review হিসাব যোগ হবে। খসড়াগুলো ফোনে সেভ থাকবে।",13,MUT,false),lp(-1,-2,6));
      Button finish=btn(cqApplied?"✅ ফলাফল সেভ হয়েছে":"🏁 ফলাফল সেভ করো",0xFF0F766E,Color.WHITE);
      done.addView(finish,lp(-1,dp(52),12));
      final int scorePct=pct;
      finish.setOnClickListener(v->{if(cqApplied){toast("ফলাফল আগেই সেভ হয়েছে");return;}
        try{Calendar cal=Calendar.getInstance();cal.add(Calendar.DAY_OF_YEAR,1);
          cal.set(Calendar.HOUR_OF_DAY,9);cal.set(Calendar.MINUTE,0);cal.set(Calendar.SECOND,0);
          for(JSONObject o:session){String id=o.optString("id");
            if(cqMarks.getOrDefault(id,0)<6){o.put("mastery","learning");o.put("remindAt",cal.getTimeInMillis());}
            else{int c=o.optInt("reviewCount")+1;o.put("reviewCount",c);
              o.put("lastReviewed",System.currentTimeMillis());
              o.put("remindAt",System.currentTimeMillis()+nextReviewDays(c)*86400000L);}
            scheduleReminder(o);}
          int old=prefs().getInt("cqBest_"+cqSubject,-1);
          if(scorePct>old)prefs().edit().putInt("cqBest_"+cqSubject,scorePct).apply();
          cqApplied=true;logActivity("practice");touchStreak();updateWidget();save();
          askNotifPermission();toast("CQ অনুশীলনের ফলাফল সেভ হয়েছে ✒️ "+scorePct+"%");showCqPractice();
        }catch(Exception e){toast("ফলাফল সেভ হয়নি");}});
    } else {
      final JSONObject o=session.get(cqIdx);final String id=o.optString("id");
      LinearLayout card=col();card.setBackground(cardBg(cardC(),18));pad(card,18,18,18,18);
      root.addView(card,lp(-1,-2,12));
      card.addView(tv("প্রশ্ন "+(cqIdx+1)+"  •  "+o.optString("subject")+" › "+o.optString("topic"),12,0xFF0F766E,true));
      card.addView(tv("উদ্দীপক ধরে “"+o.optString("title")+"” নিয়ে ক, খ, গ, ঘ — চার অংশে উত্তর লেখো।",18,NAVY,true),lp(-1,-2,8));
      card.addView(tv("⏱️ পরীক্ষার হলে একটা CQ-তে প্রায় ২০ মিনিট — ঘড়ি ধরে লিখলে গতি বাড়বে।",13,MUT,false),lp(-1,-2,8));
      final EditText draft=new EditText(this);
      draft.setHint("খসড়া এখানে লেখো…\nক) …\nখ) …\nগ) …\nঘ) …");
      draft.setText(prefs().getString("cqDraft_"+id,""));draft.setTextSize(15);
      draft.setTextColor(inkC());draft.setHintTextColor(mutC());
      draft.setBackground(cardBg(dark()?0xFF0B1120:0xFFF0FDF9,12));pad(draft,14,12,14,12);
      draft.setMinLines(6);draft.setGravity(Gravity.TOP);
      card.addView(draft,lp(-1,-2,10));
      String saved=prefs().getString("cqDraft_"+id,"");
      int words=saved.trim().isEmpty()?0:saved.trim().split("\\s+").length;
      card.addView(tv("💾 সেভ করা খসড়া: "+words+" শব্দ"+(words>0?" (আবার এলে এখানেই পাবে)":""),12,MUT,false),lp(-1,-2,8));
      Runnable saveDraft=()->prefs().edit().putString("cqDraft_"+id,draft.getText().toString()).apply();
      int mark=0;for(int i=0;i<4;i++)if(cqChecks.contains(id+":"+i))mark+=partMarks[i];
      for(int i=0;i<4;i++){final int pi=i;boolean on=cqChecks.contains(id+":"+pi);
        Button b=btn((on?"✅ ":"⬜ ")+partNames[pi]+"  ("+partMarks[pi]+" নম্বর)",
          on?0xFF0F766E:Color.WHITE,on?Color.WHITE:0xFF0F766E);
        b.setTextSize(13);b.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        card.addView(b,lp(-1,dp(50),6));
        b.setOnClickListener(v->{saveDraft.run();
          if(cqChecks.contains(id+":"+pi))cqChecks.remove(id+":"+pi);else cqChecks.add(id+":"+pi);
          showCqPractice();});}
      if(cqRevealed){
        LinearLayout hint=col();hint.setBackground(cardBg(dark()?0xFF06281F:0xFFF0FDF9,12));pad(hint,12,10,12,10);
        card.addView(hint,lp(-1,-2,10));
        hint.addView(tv("💡 মূল লাইন মিলিয়ে দেখো — গ/ঘ-তে এই ধারণাটাই উদ্দীপকে বসাতে হবে",13,0xFF0F766E,true));
        hint.addView(tv(summaryKeyLine(o),14,NAVY,false),lp(-1,-2,3));
      }
      LinearLayout row1=row();card.addView(row1,lp(-1,-2,12));
      Button reveal=btn(cqRevealed?"🙈 মূল লাইন লুকাও":"👁️ মূল লাইন দেখো",Color.WHITE,0xFF0F766E);
      reveal.setTextSize(13);row1.addView(reveal,new LinearLayout.LayoutParams(0,dp(50),1));
      reveal.setOnClickListener(v->{saveDraft.run();cqRevealed=!cqRevealed;showCqPractice();});
      View g1=new View(this);row1.addView(g1,new LinearLayout.LayoutParams(dp(8),1));
      Button open=btn("📖 নোট খুলো",Color.WHITE,NAVY);open.setTextSize(13);
      row1.addView(open,new LinearLayout.LayoutParams(0,dp(50),1));
      open.setOnClickListener(v->{saveDraft.run();showDetail(o);});
      final int finalMark=mark;
      Button next=btn("➡️ খসড়া সেভ করে পরের প্রশ্ন ("+finalMark+"/10)",0xFF0F766E,Color.WHITE);
      card.addView(next,lp(-1,dp(54),10));
      next.setOnClickListener(v->{saveDraft.run();cqMarks.put(id,finalMark);cqDone.add(id);
        cqIdx++;cqRevealed=false;toast("নম্বর "+finalMark+"/10 সেভ হয়েছে");showCqPractice();});
      Button saveOnly=btn("💾 শুধু খসড়া সেভ করো",Color.WHITE,MUT);saveOnly.setTextSize(12);
      card.addView(saveOnly,lp(-1,dp(44),8));
      saveOnly.setOnClickListener(v->{saveDraft.run();toast("খসড়া সেভ হয়েছে 💾");showCqPractice();});
    }
    final String resultText=text.toString();
    LinearLayout actions=row();root.addView(actions,lp(-1,-2,14));
    Button reset=btn("🔀 নতুন session (এলোমেলো)",0xFF0F766E,Color.WHITE);reset.setTextSize(13);
    actions.addView(reset,new LinearLayout.LayoutParams(0,dp(52),1));
    reset.setOnClickListener(v->{cqIdx=0;cqChecks.clear();cqDone.clear();cqMarks.clear();
      cqRevealed=false;cqApplied=false;cqSeed=System.nanoTime();showCqPractice();});
    View ag=new View(this);actions.addView(ag,new LinearLayout.LayoutParams(dp(8),1));
    Button copyB=btn("📋 ফলাফল কপি",Color.WHITE,0xFF0F766E);copyB.setTextSize(13);
    actions.addView(copyB,new LinearLayout.LayoutParams(0,dp(52),1));
    copyB.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
      cm.setPrimaryClip(ClipData.newPlainText("cq practice",resultText));toast("ফলাফল কপি হয়েছে ✓");});
    Button saveB=btn("📝 ফলাফল নোটে সেভ",Color.WHITE,NAVY);saveB.setTextSize(13);
    root.addView(saveB,lp(-1,dp(50),8));
    saveB.setOnClickListener(v->{try{JSONObject n=new JSONObject();long t=System.currentTimeMillis();
      n.put("id",UUID.randomUUID().toString());n.put("book","পরীক্ষার প্রস্তুতি");
      n.put("subject",cqSubject.equals("সব বিষয়")?"সাধারণ":cqSubject);n.put("topic","CQ অনুশীলন");
      n.put("title","✒️ CQ লেখার অনুশীলন — "+cqSubject);n.put("body",resultText);
      n.put("tags","cq,সৃজনশীল,লেখা");n.put("img","");n.put("ts",t);n.put("createdAt",t);
      notes.put(n);logActivity("create");save();toast("ফলাফল নোটে সেভ হয়েছে 📝");showDetail(n);
    }catch(Exception e){toast("সেভ হয়নি");}});
    root.addView(tv("সৎ কথা: এটা বোর্ডের আসল উদ্দীপক নয় — তোমার নোটের শিরোনামকে বিষয় ধরে ক/খ/গ/ঘ কাঠামো অনুশীলন। টিক সৎভাবে দিলেই দুর্বল অংশ ধরা পড়বে; ছবির নোটে লেখা না থাকলে নোট খুলে ছবি দেখে লেখো।",12,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- v8.7.0: Infinite Notebook + Layers + Time Travel ----------
  // World-coordinate strokes: pan/zoom forever, writing stays where it was.
  static class InfStroke{String layer;int color;float width;boolean text;
    String txt; java.util.List<float[]> pts=new ArrayList<>();}
  static class InfLayer{String id,name;boolean visible=true,locked=false;int opacity=255;}
  java.util.List<InfStroke> infStrokes=new ArrayList<>(), infRedo=new ArrayList<>();
  java.util.List<InfLayer> infLayers=new ArrayList<>();
  String infActiveLayer=null, infMode="draw"; int infColor=0xFF111827; float infWidth=5f;
  float infCamX=0,infCamY=0,infScale=1f; boolean infLoaded=false;
  TextView infZoomTv, infLayerTv;
  File infFile(){return new File(getFilesDir(),"infinite.json");}
  InfLayer infLayerById(String id){for(InfLayer l:infLayers)if(l.id.equals(id))return l;
    return infLayers.isEmpty()?null:infLayers.get(0);}
  InfLayer infActive(){InfLayer l=infLayerById(infActiveLayer);
    if(l!=null)infActiveLayer=l.id;return l;}
  void infLoad(){
    if(infLoaded)return;infLoaded=true;
    try{File f=infFile();
      if(f.exists()){JSONObject o=new JSONObject(readAll(new FileInputStream(f)));
        JSONArray ls=o.optJSONArray("layers");
        if(ls!=null)for(int i=0;i<ls.length();i++){JSONObject x=ls.getJSONObject(i);
          InfLayer l=new InfLayer();l.id=x.optString("id",UUID.randomUUID().toString());
          l.name=x.optString("name","Layer "+(i+1));l.visible=x.optBoolean("visible",true);
          l.locked=x.optBoolean("locked",false);l.opacity=x.optInt("opacity",255);
          infLayers.add(l);}
        JSONArray ss=o.optJSONArray("strokes");
        if(ss!=null)for(int i=0;i<ss.length();i++){JSONObject x=ss.getJSONObject(i);
          InfStroke st=new InfStroke();st.layer=x.optString("layer");
          st.color=x.optInt("color",0xFF111827);st.width=(float)x.optDouble("width",5);
          st.text=x.optBoolean("text",false);st.txt=x.optString("txt","");
          JSONArray ps=x.optJSONArray("pts");
          if(ps!=null)for(int j=0;j<ps.length();j++){JSONArray pt=ps.getJSONArray(j);
            st.pts.add(new float[]{(float)pt.optDouble(0),(float)pt.optDouble(1)});}
          if(!st.pts.isEmpty())infStrokes.add(st);}
        infCamX=(float)o.optDouble("camX",0);infCamY=(float)o.optDouble("camY",0);
        infScale=(float)o.optDouble("scale",1);
        infActiveLayer=o.optString("active",null);}
    }catch(Exception e){}
    if(infLayers.isEmpty()){
      String[][] def={{"✏️ লেখা"},{"🎨 আঁকা"},{"⭐ গুরুত্বপূর্ণ"}};
      for(String[] d:def){InfLayer l=new InfLayer();
        l.id=UUID.randomUUID().toString();l.name=d[0];infLayers.add(l);}
      infActiveLayer=infLayers.get(0).id;}
    if(infActive()==null)infActiveLayer=infLayers.get(0).id;
    if(infScale<0.05f||infScale>20f)infScale=1f;
  }
  JSONObject infToJson()throws Exception{
    JSONObject o=new JSONObject();JSONArray ls=new JSONArray();
    for(InfLayer l:infLayers){JSONObject x=new JSONObject();
      x.put("id",l.id);x.put("name",l.name);x.put("visible",l.visible);
      x.put("locked",l.locked);x.put("opacity",l.opacity);ls.put(x);}
    o.put("layers",ls);JSONArray ss=new JSONArray();
    for(InfStroke st:infStrokes){JSONObject x=new JSONObject();
      x.put("layer",st.layer);x.put("color",st.color);x.put("width",st.width);
      x.put("text",st.text);x.put("txt",st.txt==null?"":st.txt);
      JSONArray ps=new JSONArray();
      for(float[] pt:st.pts){JSONArray a=new JSONArray();
        a.put(Math.round(pt[0]*10)/10.0);a.put(Math.round(pt[1]*10)/10.0);ps.put(a);}
      x.put("pts",ps);ss.put(x);}
    o.put("strokes",ss);o.put("camX",infCamX);o.put("camY",infCamY);
    o.put("scale",infScale);o.put("active",infActiveLayer);return o;}
  void infSave(){
    new Thread(()->{try{String data=infToJson().toString();
      File tmp=new File(getFilesDir(),"infinite.json.tmp");
      FileOutputStream out=new FileOutputStream(tmp);
      out.write(data.getBytes("UTF-8"));out.flush();out.getFD().sync();out.close();
      if(!tmp.renameTo(infFile())){FileOutputStream o2=new FileOutputStream(infFile());
        o2.write(data.getBytes("UTF-8"));o2.close();tmp.delete();}
    }catch(Exception e){}}).start();}
  void infFromJson(JSONObject o)throws Exception{
    infLayers.clear();infStrokes.clear();infRedo.clear();
    JSONArray ls=o.optJSONArray("layers");
    if(ls!=null)for(int i=0;i<ls.length();i++){JSONObject x=ls.getJSONObject(i);
      InfLayer l=new InfLayer();l.id=x.optString("id",UUID.randomUUID().toString());
      l.name=x.optString("name","Layer");l.visible=x.optBoolean("visible",true);
      l.locked=x.optBoolean("locked",false);l.opacity=x.optInt("opacity",255);infLayers.add(l);}
    JSONArray ss=o.optJSONArray("strokes");
    if(ss!=null)for(int i=0;i<ss.length();i++){JSONObject x=ss.getJSONObject(i);
      InfStroke st=new InfStroke();st.layer=x.optString("layer");
      st.color=x.optInt("color",0xFF111827);st.width=(float)x.optDouble("width",5);
      st.text=x.optBoolean("text",false);st.txt=x.optString("txt","");
      JSONArray ps=x.optJSONArray("pts");
      if(ps!=null)for(int j=0;j<ps.length();j++){JSONArray pt=ps.getJSONArray(j);
        st.pts.add(new float[]{(float)pt.optDouble(0),(float)pt.optDouble(1)});}
      if(!st.pts.isEmpty())infStrokes.add(st);}
    if(infLayers.isEmpty()){InfLayer l=new InfLayer();
      l.id=UUID.randomUUID().toString();l.name="✏️ লেখা";infLayers.add(l);}
    infActiveLayer=o.optString("active",infLayers.get(0).id);
    infCamX=(float)o.optDouble("camX",0);infCamY=(float)o.optDouble("camY",0);
    infScale=(float)o.optDouble("scale",1);if(infScale<0.05f)infScale=1f;}

  class InfiniteView extends View{
    ScaleGestureDetector sgd; InfStroke cur=null;
    float lastX,lastY,downX,downY; boolean panning=false,moved=false;
    Paint gridP=new Paint(),axisP=new Paint(),strokeP=new Paint(Paint.ANTI_ALIAS_FLAG);
    InfiniteView(Context c){super(c);setBackgroundColor(0xFFFBFCFE);
      gridP.setColor(0xFFE3E8F2);gridP.setStrokeWidth(1);
      axisP.setColor(0xFFFCA5A5);axisP.setStrokeWidth(2);
      strokeP.setStyle(Paint.Style.STROKE);strokeP.setStrokeCap(Paint.Cap.ROUND);
      strokeP.setStrokeJoin(Paint.Join.ROUND);
      sgd=new ScaleGestureDetector(c,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
        public boolean onScale(ScaleGestureDetector d){
          float ns=Math.max(0.05f,Math.min(20f,infScale*d.getScaleFactor()));
          // keep the world point under the fingers fixed while zooming
          float wx=(d.getFocusX()-infCamX)/infScale, wy=(d.getFocusY()-infCamY)/infScale;
          infScale=ns;infCamX=d.getFocusX()-wx*infScale;infCamY=d.getFocusY()-wy*infScale;
          infZoomLabel();invalidate();return true;}});
    }
    float wx(float sx){return (sx-infCamX)/infScale;}
    float wy(float sy){return (sy-infCamY)/infScale;}
    protected void onDraw(Canvas cv){super.onDraw(cv);
      // dotted grid that follows the world at any zoom
      float step=50f;while(step*infScale<28)step*=2;while(step*infScale>112)step/=2;
      float x0=wx(0),x1=wx(getWidth()),y0=wy(0),y1=wy(getHeight());
      Paint dot=new Paint(Paint.ANTI_ALIAS_FLAG);dot.setColor(0xFFC7D2E8);
      for(float gx=(float)Math.floor(x0/step)*step;gx<=x1;gx+=step)
        for(float gy=(float)Math.floor(y0/step)*step;gy<=y1;gy+=step)
          cv.drawCircle(gx*infScale+infCamX,gy*infScale+infCamY,2.2f,dot);
      cv.drawLine(infCamX,0,infCamX,getHeight(),axisP);
      cv.drawLine(0,infCamY,getWidth(),infCamY,axisP);
      for(InfLayer l:infLayers){
        if(!l.visible)continue;
        for(InfStroke st:infStrokes){
          if(!l.id.equals(st.layer))continue;
          drawStroke(cv,st,l.opacity);}
        if(cur!=null&&l.id.equals(cur.layer))drawStroke(cv,cur,l.opacity);}
    }
    void drawStroke(Canvas cv,InfStroke st,int opacity){
      if(st.pts.isEmpty())return;
      float[] p0=st.pts.get(0);
      if(st.text){Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(st.color);tp.setAlpha(opacity);
        tp.setTextSize(Math.max(6f,22f*infScale));
        cv.drawText(st.txt==null?"":st.txt,p0[0]*infScale+infCamX,p0[1]*infScale+infCamY,tp);
        return;}
      strokeP.setColor(st.color);strokeP.setAlpha(opacity);
      strokeP.setStrokeWidth(Math.max(1f,st.width*infScale));
      if(st.pts.size()==1){cv.drawPoint(p0[0]*infScale+infCamX,p0[1]*infScale+infCamY,strokeP);return;}
      Path path=new Path();
      path.moveTo(p0[0]*infScale+infCamX,p0[1]*infScale+infCamY);
      for(int i=1;i<st.pts.size();i++){float[] pt=st.pts.get(i);
        path.lineTo(pt[0]*infScale+infCamX,pt[1]*infScale+infCamY);}
      cv.drawPath(path,strokeP);}
    public boolean onTouchEvent(MotionEvent ev){
      sgd.onTouchEvent(ev);
      int a=ev.getActionMasked();
      if(ev.getPointerCount()>1){ // two fingers: pinch zoom + pan, never draw
        if(cur!=null&&cur.pts.size()>1){infStrokes.add(cur);infRedo.clear();}
        cur=null;panning=true;
        if(a==MotionEvent.ACTION_MOVE){
          float cx=(ev.getX(0)+ev.getX(1))/2,cy=(ev.getY(0)+ev.getY(1))/2;
          if(lastX!=0||lastY!=0){infCamX+=cx-lastX;infCamY+=cy-lastY;}
          lastX=cx;lastY=cy;invalidate();}
        if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL){
          panning=false;lastX=lastY=0;infSave();}
        return true;}
      float x=ev.getX(),y=ev.getY();
      if(a==MotionEvent.ACTION_DOWN){downX=x;downY=y;moved=false;lastX=x;lastY=y;
        InfLayer act=infActive();
        if(infMode.equals("draw")&&act!=null&&!act.locked){
          cur=new InfStroke();cur.layer=act.id;cur.color=infColor;cur.width=infWidth;
          cur.pts.add(new float[]{wx(x),wy(y)});}
        else if(infMode.equals("erase"))infEraseAt(wx(x),wy(y));
        return true;}
      if(a==MotionEvent.ACTION_MOVE){
        if(Math.abs(x-downX)>dp(4)||Math.abs(y-downY)>dp(4))moved=true;
        if(infMode.equals("pan")||panning){
          infCamX+=x-lastX;infCamY+=y-lastY;invalidate();}
        else if(cur!=null){
          float[] last=cur.pts.get(cur.pts.size()-1);
          float nx=wx(x),ny=wy(y);
          if(Math.hypot(nx-last[0],ny-last[1])>1.2f/infScale+0.4f){
            cur.pts.add(new float[]{nx,ny});invalidate();}}
        else if(infMode.equals("erase"))infEraseAt(wx(x),wy(y));
        lastX=x;lastY=y;return true;}
      if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL){
        if(cur!=null){infStrokes.add(cur);infRedo.clear();cur=null;infSave();}
        else if(infMode.equals("text")&&!moved)infAskText(wx(x),wy(y));
        else infSave();
        invalidate();return true;}
      return true;}
  }
  void infEraseAt(float x,float y){
    InfLayer act=infActive();if(act==null||act.locked)return;
    float r=14f/infScale;boolean changed=false;
    for(int i=infStrokes.size()-1;i>=0;i--){InfStroke st=infStrokes.get(i);
      if(!act.id.equals(st.layer))continue;
      for(float[] pt:st.pts)if(Math.hypot(pt[0]-x,pt[1]-y)<r){
        infStrokes.remove(i);changed=true;break;}}
    if(changed)infSave();
  }
  void infAskText(float x,float y){
    InfLayer act=infActive();if(act==null||act.locked){toast("Layer lock করা আছে 🔒");return;}
    EditText e=inputField("লেখা বসাও…");
    new AlertDialog.Builder(this).setTitle("🔤 লেখা বসাও").setView(e)
      .setPositiveButton("বসাও",(d,w)->{String t=e.getText().toString().trim();
        if(t.isEmpty())return;InfStroke st=new InfStroke();
        st.layer=act.id;st.color=infColor;st.width=infWidth;st.text=true;st.txt=t;
        st.pts.add(new float[]{x,y});infStrokes.add(st);infRedo.clear();infSave();
        showInfinite();})
      .setNegativeButton("বাদ",null).show();}
  void infZoomLabel(){if(infZoomTv!=null)
    infZoomTv.setText(Math.round(infScale*100)+"%");}
  Button infTool(String label,String desc,Runnable r){
    Button b=btn(label,Color.WHITE,NAVY);b.setTextSize(14);
    b.setContentDescription(desc);b.setOnClickListener(v->r.run());return b;}
  void showInfinite(){
    infLoad();
    LinearLayout root=col();root.setBackgroundColor(0xFFFBFCFE);
    LinearLayout hr=row();pad(hr,12,10,12,6);root.addView(hr);
    Button back=infTool("←","ফিরে যাও",()->{infSave();tab=3;showHome();});
    hr.addView(back,new LinearLayout.LayoutParams(dp(48),dp(46)));
    LinearLayout ht=col();ht.setPadding(dp(10),0,0,0);
    hr.addView(ht,new LinearLayout.LayoutParams(0,-2,1));
    ht.addView(tv("♾️ Infinite Notebook",18,NAVY,true));
    infLayerTv=tv("",12,MUT,false);ht.addView(infLayerTv);
    InfLayer act=infActive();
    infLayerTv.setText("Layer: "+(act==null?"—":act.name)
      +(act!=null&&act.locked?" 🔒":"")+"  •  দুই আঙুলে zoom/pan");
    infZoomTv=tv("",13,PURPLE,true);hr.addView(infZoomTv);infZoomLabel();
    HorizontalScrollView hsv=new HorizontalScrollView(this);
    hsv.setHorizontalScrollBarEnabled(false);root.addView(hsv,lp(-1,dp(54),2));
    LinearLayout bar=row();pad(bar,10,4,10,4);hsv.addView(bar);
    String[][] modes={{"✏️ লেখো","draw"},{"✋ সরাও","pan"},{"🧽 মুছো","erase"},{"🔤 লেখা","text"}};
    for(String[] m:modes){final String md=m[1];
      Button b=btn(m[0],infMode.equals(md)?PURPLE:Color.WHITE,infMode.equals(md)?Color.WHITE:NAVY);
      b.setTextSize(13);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,dp(44));
      bp.rightMargin=dp(6);bar.addView(b,bp);
      b.setOnClickListener(v->{infMode=md;showInfinite();});}
    int[] colors={0xFF111827,0xFF2563EB,0xFFDC2626,0xFF059669,0xFF7C3AED,0xFFF59E0B};
    String[] cnames={"কালো","নীল","লাল","সবুজ","বেগুনি","কমলা"};
    for(int i=0;i<colors.length;i++){final int c=colors[i];
      TextView dot=tv(infColor==c?"✓":"",13,Color.WHITE,true);dot.setGravity(Gravity.CENTER);
      GradientDrawable g=new GradientDrawable();g.setShape(GradientDrawable.OVAL);g.setColor(c);
      if(infColor==c)g.setStroke(dp(3),0xFF111827);
      dot.setBackground(g);dot.setContentDescription(cnames[i]+" রং");
      LinearLayout.LayoutParams dp2=new LinearLayout.LayoutParams(dp(40),dp(40));
      dp2.rightMargin=dp(6);bar.addView(dot,dp2);
      dot.setOnClickListener(v->{infColor=c;if(infMode.equals("erase")||infMode.equals("pan"))infMode="draw";showInfinite();});}
    float[] widths={2.5f,5f,9f,16f};String[] wnames={"চিকন","সাধারণ","মোটা","হাইলাইট"};
    for(int i=0;i<widths.length;i++){final float w=widths[i];
      Button b=btn(wnames[i],infWidth==w?PURPLE:Color.WHITE,infWidth==w?Color.WHITE:NAVY);
      b.setTextSize(12.5f);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,dp(44));
      bp.rightMargin=dp(6);bar.addView(b,bp);
      b.setOnClickListener(v->{infWidth=w;showInfinite();});}
    Object[][] acts={
      {"↩️","Undo",(Runnable)()->{if(!infStrokes.isEmpty()){
        infRedo.add(infStrokes.remove(infStrokes.size()-1));infSave();showInfinite();}
        else toast("Undo করার কিছু নেই");}},
      {"↪️","Redo",(Runnable)()->{if(!infRedo.isEmpty()){
        infStrokes.add(infRedo.remove(infRedo.size()-1));infSave();showInfinite();}
        else toast("Redo করার কিছু নেই");}},
      {"🗂️ Layer","Layer system",(Runnable)this::showLayers},
      {"⏳ Snapshot","Time Travel snapshot",(Runnable)()->infSnapshot(true)},
      {"🕰️ Versions","আগের version",(Runnable)this::showInfVersions},
      {"🎯 কেন্দ্র","মাঝখানে ফিরো",(Runnable)()->{infCamX=0;infCamY=0;infScale=1;infSave();showInfinite();}},
      {"💾 নোটে সেভ","ছবি নোট বানাও",(Runnable)this::infExportNote},
      {"🗑️ সব মুছো","সব মোছো",(Runnable)()->new AlertDialog.Builder(this)
        .setTitle("সব লেখা মুছবে?")
        .setMessage("আগে একটা snapshot রেখে দেওয়া হবে — Versions থেকে ফেরত আনা যাবে।")
        .setPositiveButton("মুছো",(d,w)->{infSnapshot(false);infStrokes.clear();
          infRedo.clear();infSave();showInfinite();toast("মুছে গেছে — snapshot আছে ⏳");})
        .setNegativeButton("না",null).show()}};
    for(Object[] a:acts){Button b=infTool((String)a[0],(String)a[1],(Runnable)a[2]);
      LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,dp(44));
      bp.rightMargin=dp(6);bar.addView(b,bp);}
    InfiniteView view=new InfiniteView(this);
    root.addView(view,new LinearLayout.LayoutParams(-1,0,1));
    setContentView(root);
  }
  Bitmap infRender(){
    float minX=1e9f,minY=1e9f,maxX=-1e9f,maxY=-1e9f;boolean any=false;
    for(InfLayer l:infLayers){if(!l.visible)continue;
      for(InfStroke st:infStrokes){if(!l.id.equals(st.layer))continue;
        for(float[] pt:st.pts){any=true;
          minX=Math.min(minX,pt[0]);minY=Math.min(minY,pt[1]);
          maxX=Math.max(maxX,pt[0]);maxY=Math.max(maxY,pt[1]);}
        if(st.text){maxX=Math.max(maxX,st.pts.get(0)[0]+(st.txt==null?0:st.txt.length()*14));
          maxY=Math.max(maxY,st.pts.get(0)[1]+10);}}}
    if(!any)return null;
    float padW=40;minX-=padW;minY-=padW;maxX+=padW;maxY+=padW;
    float w=Math.max(200,maxX-minX),h=Math.max(200,maxY-minY);
    float sc=Math.min(1600f/w,1600f/h);if(sc>2)sc=2;
    Bitmap bmp=Bitmap.createBitmap(Math.max(2,(int)(w*sc)),Math.max(2,(int)(h*sc)),
      Bitmap.Config.ARGB_8888);
    Canvas cv=new Canvas(bmp);cv.drawColor(Color.WHITE);
    float oldCamX=infCamX,oldCamY=infCamY,oldScale=infScale;
    infScale=sc;infCamX=-minX*sc;infCamY=-minY*sc;
    InfiniteView tmp=new InfiniteView(this);
    for(InfLayer l:infLayers){if(!l.visible)continue;
      for(InfStroke st:infStrokes)if(l.id.equals(st.layer))tmp.drawStroke(cv,st,l.opacity);}
    infCamX=oldCamX;infCamY=oldCamY;infScale=oldScale;
    return bmp;}
  void infExportNote(){
    infLoad();Bitmap bmp=infRender();
    if(bmp==null){toast("আগে কিছু লেখো ✏️");return;}
    try{JSONObject o=new JSONObject();o.put("id",UUID.randomUUID().toString());
      o.put("book","Infinite Notebook");o.put("subject","হাতে লেখা");o.put("topic","অসীম পাতা");
      o.put("title","♾️ Infinite নোট "+new SimpleDateFormat("d MMM, h:mm a",Locale.ENGLISH).format(new Date()));
      o.put("body","");o.put("tags","infinite,handwriting");o.put("img","");
      long now=System.currentTimeMillis();o.put("ts",now);o.put("createdAt",now);
      String name=writePage(o,bmp);setPages(o,Arrays.asList(name));
      notes.put(o);save();infSnapshot(false);
      toast("নোটে সেভ হয়েছে ✓");showDetail(o);
    }catch(Exception e){toast("সেভ হয়নি");}}

  // ---------- Layer system ----------
  void showLayers(){
    infLoad();
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);hr.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));
    back.setOnClickListener(v->showInfinite());
    hr.addView(tv("  🗂️ Layer System",22,NAVY,true));
    root.addView(tv("উপরের layer উপরে আঁকা হয়। 👁️ দেখাও/লুকাও, 🔒 lock করলে ওই layer-এ লেখা যাবে না, "
      +"স্বচ্ছতা কমালে নিচের লেখা দেখা যাবে — trace করার জন্য কাজের।",13,MUT,false),lp(-1,-2,12));
    Button add=btn("＋ নতুন Layer",PURPLE,Color.WHITE);
    root.addView(add,lp(-1,dp(52),14));
    add.setOnClickListener(v->{EditText e=inputField("Layer-এর নাম — যেমন: সূত্র");
      new AlertDialog.Builder(this).setTitle("নতুন Layer").setView(e)
        .setPositiveButton("বানাও",(d,w)->{InfLayer l=new InfLayer();
          l.id=UUID.randomUUID().toString();
          String n=e.getText().toString().trim();
          l.name=n.isEmpty()?"Layer "+(infLayers.size()+1):n;
          infLayers.add(l);infActiveLayer=l.id;infSave();showLayers();})
        .setNegativeButton("বাদ",null).show();});
    for(int i=infLayers.size()-1;i>=0;i--){
      final int idx=i;final InfLayer l=infLayers.get(i);
      boolean active=l.id.equals(infActiveLayer);
      int count=0;for(InfStroke st:infStrokes)if(l.id.equals(st.layer))count++;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),18));pad(card,16,14,16,14);
      card.setElevation(dp(1));root.addView(card,lp(-1,-2,12));
      LinearLayout tr=row();card.addView(tr);
      TextView name=tv((active?"● ":"○ ")+l.name,16.5f,active?PURPLE:NAVY,true);
      tr.addView(name,new LinearLayout.LayoutParams(0,-2,1));
      tr.addView(tv(count+"টা দাগ",12,MUT,false));
      card.setOnClickListener(v->{infActiveLayer=l.id;infSave();showLayers();});
      LinearLayout br=row();card.addView(br,lp(-1,-2,10));
      Object[][] btns={
        {l.visible?"👁️ দেখা যাচ্ছে":"🙈 লুকানো",(Runnable)()->{l.visible=!l.visible;infSave();showLayers();}},
        {l.locked?"🔒 Lock":"🔓 খোলা",(Runnable)()->{l.locked=!l.locked;infSave();showLayers();}},
        {"⬆️",(Runnable)()->{if(idx<infLayers.size()-1){
          Collections.swap(infLayers,idx,idx+1);infSave();showLayers();}}},
        {"⬇️",(Runnable)()->{if(idx>0){
          Collections.swap(infLayers,idx,idx-1);infSave();showLayers();}}},
        {"✏️ নাম",(Runnable)()->{EditText e=inputField("নতুন নাম");e.setText(l.name);
          new AlertDialog.Builder(this).setTitle("Layer-এর নাম").setView(e)
            .setPositiveButton("ঠিক আছে",(d,w)->{String n=e.getText().toString().trim();
              if(!n.isEmpty())l.name=n;infSave();showLayers();})
            .setNegativeButton("বাদ",null).show();}},
        {"🗑️",(Runnable)()->{if(infLayers.size()<=1){toast("শেষ layer মোছা যাবে না");return;}
          new AlertDialog.Builder(this).setTitle("“"+l.name+"” মুছবে?")
            .setMessage("এই layer-এর সব দাগ মুছে যাবে। আগে snapshot রেখে দেওয়া হবে।")
            .setPositiveButton("মুছো",(d,w)->{infSnapshot(false);
              infStrokes.removeIf(st->l.id.equals(st.layer));
              infLayers.remove(l);
              if(l.id.equals(infActiveLayer))infActiveLayer=infLayers.get(0).id;
              infSave();showLayers();})
            .setNegativeButton("না",null).show();}}};
      for(Object[] bb:btns){Button b=btn((String)bb[0],Color.WHITE,NAVY);b.setTextSize(12);
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,dp(44),1);
        bp.rightMargin=dp(5);br.addView(b,bp);
        final Runnable r=(Runnable)bb[1];b.setOnClickListener(v->r.run());}
      LinearLayout orow=row();card.addView(orow,lp(-1,-2,8));
      orow.addView(tv("স্বচ্ছতা",12.5f,MUT,true));
      SeekBar seek=new SeekBar(this);seek.setMax(255);seek.setProgress(l.opacity);
      orow.addView(seek,new LinearLayout.LayoutParams(0,-2,1));
      TextView pct=tv(Math.round(l.opacity*100/255f)+"%",12.5f,PURPLE,true);
      orow.addView(pct);
      seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
        public void onProgressChanged(SeekBar sb,int prog,boolean fromUser){
          l.opacity=Math.max(25,prog);pct.setText(Math.round(l.opacity*100/255f)+"%");}
        public void onStartTrackingTouch(SeekBar sb){}
        public void onStopTrackingTouch(SeekBar sb){infSave();}});
    }
    Button open=btn("♾️ Infinite Notebook-এ ফিরো",PURPLE,Color.WHITE);
    root.addView(open,lp(-1,dp(52),16));open.setOnClickListener(v->showInfinite());
    setContentView(sv);
  }

  // ---------- Time Travel: versions ----------
  File versionsFile(){return new File(getFilesDir(),"versions.json");}
  JSONObject loadVersions(){try{File f=versionsFile();
    if(f.exists())return new JSONObject(readAll(new FileInputStream(f)));}catch(Exception e){}
    return new JSONObject();}
  void saveVersions(JSONObject v){try{File tmp=new File(getFilesDir(),"versions.json.tmp");
    FileOutputStream out=new FileOutputStream(tmp);
    out.write(v.toString().getBytes("UTF-8"));out.flush();out.getFD().sync();out.close();
    if(!tmp.renameTo(versionsFile())){FileOutputStream o2=new FileOutputStream(versionsFile());
      o2.write(v.toString().getBytes("UTF-8"));o2.close();tmp.delete();}}catch(Exception e){}}
  void pushVersion(String key,JSONObject snap){
    try{JSONObject all=loadVersions();JSONArray arr=all.optJSONArray(key);
      if(arr==null)arr=new JSONArray();
      snap.put("vts",System.currentTimeMillis());
      JSONArray out=new JSONArray();out.put(snap);
      for(int i=0;i<arr.length()&&out.length()<30;i++)out.put(arr.get(i));
      all.put(key,out);saveVersions(all);}catch(Exception e){}}
  JSONArray versionsOf(String key){JSONArray a=loadVersions().optJSONArray(key);
    return a==null?new JSONArray():a;}
  void infSnapshot(boolean tell){
    infLoad();try{pushVersion("infinite",infToJson());
      if(tell)toast("⏳ Snapshot রাখা হয়েছে — Versions থেকে ফেরত আনা যাবে");
    }catch(Exception e){if(tell)toast("Snapshot হয়নি");}}
  void showInfVersions(){
    infLoad();JSONArray arr=versionsOf("infinite");
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);hr.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));
    back.setOnClickListener(v->showInfinite());
    hr.addView(tv("  🕰️ Time Travel",22,NAVY,true));
    root.addView(tv("Infinite Notebook-এর আগের অবস্থা — যেকোনোটায় ফিরে যাওয়া যায়। "
      +"ফেরার আগে এখনকার অবস্থারও snapshot রাখা হয়, তাই কিছু হারায় না।",13,MUT,false),lp(-1,-2,12));
    Button now=btn("⏳ এখনকার Snapshot রাখো",PURPLE,Color.WHITE);
    root.addView(now,lp(-1,dp(52),14));
    now.setOnClickListener(v->{infSnapshot(true);showInfVersions();});
    if(arr.length()==0)root.addView(tv("এখনো কোনো snapshot নেই — উপরের বোতামে প্রথমটা রাখো।",
      14,MUT,false),lp(-1,-2,16));
    for(int i=0;i<arr.length();i++){final JSONObject snap=arr.optJSONObject(i);
      if(snap==null)continue;
      int strokes=snap.optJSONArray("strokes")==null?0:snap.optJSONArray("strokes").length();
      int layers=snap.optJSONArray("layers")==null?0:snap.optJSONArray("layers").length();
      LinearLayout card=col();card.setBackground(cardBg(cardC(),18));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,12));
      card.addView(tv("🕰️ "+dateText(snap.optLong("vts")),16,NAVY,true));
      card.addView(tv(strokes+"টা দাগ  •  "+layers+"টা layer",13,MUT,false),lp(-1,-2,4));
      Button restore=btn("এই অবস্থায় ফিরো",Color.WHITE,PURPLE);
      card.addView(restore,lp(-1,dp(48),10));
      restore.setOnClickListener(v->new AlertDialog.Builder(this)
        .setTitle("আগের অবস্থায় ফিরবে?")
        .setMessage(dateText(snap.optLong("vts"))+"-এর অবস্থা ফিরবে। এখনকারটার snapshot রাখা হবে।")
        .setPositiveButton("ফিরো",(d,w)->{try{infSnapshot(false);
          infFromJson(new JSONObject(snap.toString()));infSave();
          toast("🕰️ ফিরে গেছো");showInfinite();}
          catch(Exception e){toast("ফেরা গেল না");}})
        .setNegativeButton("না",null).show());}
    setContentView(sv);
  }
  void noteSnapshot(JSONObject o){
    try{JSONObject snap=new JSONObject();
      for(String k:new String[]{"book","subject","topic","title","body","tags","ocrText"})
        snap.put(k,o.optString(k));
      JSONArray ps=new JSONArray();for(String pf:pages(o))ps.put(pf);
      snap.put("pages",ps);
      pushVersion("note:"+o.optString("id"),snap);}catch(Exception e){}}
  void showNoteVersions(JSONObject o){
    JSONArray arr=versionsOf("note:"+o.optString("id"));
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);hr.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));
    back.setOnClickListener(v->showDetail(o));
    hr.addView(tv("  🕰️ Time Travel",22,NAVY,true));
    root.addView(tv("“"+o.optString("title")+"”-এর আগের version। নোট বদলানোর আগে নিজে থেকেই "
      +"snapshot থাকে। ফেরার আগেও এখনকারটা রাখা হয়।",13,MUT,false),lp(-1,-2,12));
    Button now=btn("⏳ এখনকার Snapshot রাখো",PURPLE,Color.WHITE);
    root.addView(now,lp(-1,dp(52),14));
    now.setOnClickListener(v->{noteSnapshot(o);toast("Snapshot রাখা হয়েছে ⏳");showNoteVersions(o);});
    if(arr.length()==0)root.addView(tv("এখনো কোনো আগের version নেই — নোট বদলালে বা snapshot রাখলে এখানে আসবে।",
      14,MUT,false),lp(-1,-2,16));
    for(int i=0;i<arr.length();i++){final JSONObject snap=arr.optJSONObject(i);
      if(snap==null)continue;
      LinearLayout card=col();card.setBackground(cardBg(cardC(),18));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,12));
      card.addView(tv("🕰️ "+dateText(snap.optLong("vts")),15.5f,NAVY,true));
      card.addView(tv(snap.optString("title"),15,NAVY,true),lp(-1,-2,6));
      String body=snap.optString("body");
      card.addView(tv(body.isEmpty()?"(ছবির নোট)":
        body.length()>180?body.substring(0,180)+"…":body,13,MUT,false),lp(-1,-2,4));
      int pg=snap.optJSONArray("pages")==null?0:snap.optJSONArray("pages").length();
      card.addView(tv(snap.optString("book")+" › "+snap.optString("subject")
        +" › "+snap.optString("topic")+"  •  "+pg+" পৃষ্ঠা",12,PURPLE,false),lp(-1,-2,6));
      Button restore=btn("এই version-এ ফিরো",Color.WHITE,PURPLE);
      card.addView(restore,lp(-1,dp(48),10));
      restore.setOnClickListener(v->new AlertDialog.Builder(this)
        .setTitle("আগের version-এ ফিরবে?")
        .setMessage("এখনকার অবস্থার snapshot রাখা হবে, তারপর "+dateText(snap.optLong("vts"))+"-এরটা ফিরবে।")
        .setPositiveButton("ফিরো",(d,w)->{try{noteSnapshot(o);
          for(String k:new String[]{"book","subject","topic","title","body","tags","ocrText"})
            o.put(k,snap.optString(k));
          List<String> ps=new ArrayList<>();JSONArray pa=snap.optJSONArray("pages");
          if(pa!=null)for(int j=0;j<pa.length();j++){
            String pf=pa.optString(j);
            if(new File(getFilesDir(),pf).exists())ps.add(pf);}
          setPages(o,ps);o.put("ts",System.currentTimeMillis());save();
          toast("🕰️ আগের version ফিরেছে");showDetail(o);}
          catch(Exception e){toast("ফেরা গেল না");}})
        .setNegativeButton("না",null).show());}
    setContentView(sv);
  }
  void showTimeTravelHome(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);hr.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));
    back.setOnClickListener(v->{tab=3;showHome();});
    hr.addView(tv("  🕰️ Time Travel",22,NAVY,true));
    root.addView(tv("নোট আর Infinite Notebook-এর আগের অবস্থায় ফিরে যাও।",13,MUT,false),lp(-1,-2,12));
    root.addView(wideCard("♾️","Infinite Notebook versions",
      versionsOf("infinite").length()+"টা snapshot",PURPLE,()->showInfVersions()),lp(-1,-2,14));
    section(root,"নোট বেছে নাও",null);
    for(JSONObject o:list()){
      final JSONObject note=o;
      int n=versionsOf("note:"+o.optString("id")).length();
      root.addView(wideCard("📝",o.optString("title"),
        o.optString("subject")+" › "+o.optString("topic")+"  •  "+n+"টা version",
        0xFF2563EB,()->showNoteVersions(note)),lp(-1,-2,10));}
    setContentView(sv);
  }

  // ---------- Note Relationship Map ----------
  class MapView extends View{
    java.util.List<JSONObject> nodes=new ArrayList<>();
    java.util.List<float[]> pos=new ArrayList<>(); // world x,y,r
    java.util.List<int[]> edges=new ArrayList<>(); // i,j,weight
    float camX=0,camY=0,scale=1f,lastX,lastY,downX,downY;boolean moved=false;
    ScaleGestureDetector sgd;
    MapView(Context c){super(c);setBackgroundColor(dark()?0xFF0F1115:0xFFF8FAFF);
      build();
      sgd=new ScaleGestureDetector(c,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
        public boolean onScale(ScaleGestureDetector d){
          float ns=Math.max(0.25f,Math.min(5f,scale*d.getScaleFactor()));
          float wx=(d.getFocusX()-camX)/scale,wy=(d.getFocusY()-camY)/scale;
          scale=ns;camX=d.getFocusX()-wx*scale;camY=d.getFocusY()-wy*scale;
          invalidate();return true;}});}
    void build(){
      java.util.List<JSONObject> all=list();
      if(all.size()>60)all=new ArrayList<>(all.subList(0,60));
      nodes=all;
      // group by subject: each subject gets a cluster centre on a big circle
      LinkedHashMap<String,java.util.List<Integer>> bySub=new LinkedHashMap<>();
      for(int i=0;i<nodes.size();i++){
        String sub=nodes.get(i).optString("subject","সাধারণ");
        if(!bySub.containsKey(sub))bySub.put(sub,new ArrayList<>());
        bySub.get(sub).add(i);}
      float cx=0,cy=0;int gi=0,gn=Math.max(1,bySub.size());
      for(java.util.Map.Entry<String,java.util.List<Integer>> e:bySub.entrySet()){
        double ang=2*Math.PI*gi/gn;
        float gx=gn==1?cx:cx+(float)(Math.cos(ang)*340);
        float gy=gn==1?cy:cy+(float)(Math.sin(ang)*340);
        java.util.List<Integer> idx=e.getValue();
        for(int k=0;k<idx.size();k++){
          while(pos.size()<=idx.get(k))pos.add(new float[]{0,0,26});
          double a2=2*Math.PI*k/Math.max(1,idx.size());
          float rr=idx.size()==1?0:70+26*(k/8);
          pos.set(idx.get(k),new float[]{gx+(float)(Math.cos(a2)*rr),
            gy+(float)(Math.sin(a2)*rr),24+Math.min(14,pages(nodes.get(idx.get(k))).size()*3)});
        }
        gi++;}
      for(int i=0;i<nodes.size();i++)for(int j=i+1;j<nodes.size();j++){
        JSONObject a=nodes.get(i),b=nodes.get(j);int w=0;
        if(a.optString("subject").equals(b.optString("subject")))w+=2;
        if(a.optString("topic").equals(b.optString("topic")))w+=3;
        if(a.optString("book").equals(b.optString("book")))w+=1;
        for(String t:tagsOf(a))if(tagsOf(b).contains(t))w+=2;
        if(w>=2)edges.add(new int[]{i,j,w});}
    }
    protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);
      if(camX==0&&camY==0){camX=w/2f;camY=h/2f;
        scale=Math.min(w,h)/950f;if(scale<0.35f)scale=0.35f;if(scale>1f)scale=1f;}}
    protected void onDraw(Canvas cv){super.onDraw(cv);
      Paint ep=new Paint(Paint.ANTI_ALIAS_FLAG);ep.setStyle(Paint.Style.STROKE);
      for(int[] e:edges){float[] a=pos.get(e[0]),b=pos.get(e[1]);
        ep.setColor(e[2]>=5?0xFF7C6CF0:e[2]>=3?0xFF93A5D8:0xFFCBD5E1);
        ep.setAlpha(e[2]>=5?190:120);ep.setStrokeWidth(Math.min(5,e[2])*scale);
        cv.drawLine(a[0]*scale+camX,a[1]*scale+camY,b[0]*scale+camX,b[1]*scale+camY,ep);}
      int[] palette={0xFF4F46E5,0xFF0D9488,0xFFDC2626,0xFFD97706,0xFF7C3AED,0xFF2563EB,0xFF059669,0xFFBE185D};
      LinkedHashMap<String,Integer> subColor=new LinkedHashMap<>();
      Paint np=new Paint(Paint.ANTI_ALIAS_FLAG);
      Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setTextAlign(Paint.Align.CENTER);
      for(int i=0;i<nodes.size();i++){
        JSONObject o=nodes.get(i);float[] p=pos.get(i);
        String sub=o.optString("subject","সাধারণ");
        if(!subColor.containsKey(sub))subColor.put(sub,palette[subColor.size()%palette.length]);
        float x=p[0]*scale+camX,y=p[1]*scale+camY,r=Math.max(10,p[2]*scale);
        np.setColor(0x33000000);cv.drawCircle(x,y+3,r,np);
        np.setColor(subColor.get(sub));cv.drawCircle(x,y,r,np);
        np.setColor(0xFFFFFFFF);np.setStyle(Paint.Style.STROKE);np.setStrokeWidth(2.5f);
        cv.drawCircle(x,y,r,np);np.setStyle(Paint.Style.FILL);
        tp.setColor(0xFFFFFFFF);tp.setTextSize(Math.max(11,r*0.72f));
        tp.setTypeface(Typeface.DEFAULT_BOLD);
        String ini=o.optString("title","?").trim();
        cv.drawText(ini.isEmpty()?"?":ini.substring(0,1),x,y+r*0.26f,tp);
        if(scale>0.45f){tp.setColor(dark()?0xFFF1F5F9:0xFF111827);
          tp.setTextSize(12.5f);tp.setTypeface(Typeface.DEFAULT_BOLD);
          String title=o.optString("title");
          if(title.length()>18)title=title.substring(0,18)+"…";
          cv.drawText(title,x,y+r+16,tp);
          tp.setColor(dark()?0xFF94A3B8:0xFF6B7280);tp.setTextSize(10.5f);
          tp.setTypeface(Typeface.DEFAULT);
          cv.drawText(sub+" › "+o.optString("topic"),x,y+r+30,tp);}}
    }
    public boolean onTouchEvent(MotionEvent ev){
      sgd.onTouchEvent(ev);int a=ev.getActionMasked();
      if(ev.getPointerCount()>1){
        if(a==MotionEvent.ACTION_MOVE){
          float cx=(ev.getX(0)+ev.getX(1))/2,cy=(ev.getY(0)+ev.getY(1))/2;
          if(lastX!=0||lastY!=0){camX+=cx-lastX;camY+=cy-lastY;}
          lastX=cx;lastY=cy;invalidate();}
        if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL)lastX=lastY=0;
        moved=true;return true;}
      float x=ev.getX(),y=ev.getY();
      if(a==MotionEvent.ACTION_DOWN){downX=x;downY=y;lastX=x;lastY=y;moved=false;return true;}
      if(a==MotionEvent.ACTION_MOVE){
        if(Math.abs(x-downX)>dp(5)||Math.abs(y-downY)>dp(5))moved=true;
        if(moved){camX+=x-lastX;camY+=y-lastY;invalidate();}
        lastX=x;lastY=y;return true;}
      if(a==MotionEvent.ACTION_UP&&!moved){
        float wx=(x-camX)/scale,wy=(y-camY)/scale;
        int best=-1;double bd=1e18;
        for(int i=0;i<pos.size();i++){float[] p=pos.get(i);
          double d=Math.hypot(p[0]-wx,p[1]-wy);
          if(d<Math.max(p[2]+14,34/scale)&&d<bd){bd=d;best=i;}}
        if(best>=0)showDetail(nodes.get(best));
        return true;}
      return true;}
  }
  void showRelationshipMap(){
    LinearLayout root=col();root.setBackgroundColor(bgC());
    LinearLayout hr=row();pad(hr,14,14,14,8);root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);hr.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));
    back.setOnClickListener(v->{tab=3;showHome();});
    LinearLayout ht=col();ht.setPadding(dp(12),0,0,0);
    hr.addView(ht,new LinearLayout.LayoutParams(0,-2,1));
    ht.addView(tv("🕸️ Note Relationship Map",20,NAVY,true));
    ht.addView(tv("একই বিষয়/টপিক/tag-এর নোট লাইনে যুক্ত • রং = বিষয় • নোটে চাপ দিলে খুলবে • দুই আঙুলে zoom",
      12,MUT,false),lp(-1,-2,3));
    if(list().isEmpty()){
      root.addView(tv("আগে কয়েকটা নোট বানাও — তারপর তাদের সম্পর্কের মানচিত্র দেখা যাবে।",
        14.5f,MUT,false),lp(-1,-2,18));
      Button mk=btn("＋ নতুন নোট",PURPLE,Color.WHITE);
      LinearLayout.LayoutParams mp=lp(-1,dp(52),14);mp.leftMargin=dp(18);mp.rightMargin=dp(18);
      root.addView(mk,mp);mk.setOnClickListener(v->showEditor(null));
    }else{
      MapView mv=new MapView(this);
      root.addView(mv,new LinearLayout.LayoutParams(-1,0,1));
      root.addView(tv("  "+Math.min(60,list().size())+"টা নোট  •  মোটা বেগুনি লাইন = একই টপিকের কাছের সম্পর্ক",
        12,MUT,false),lp(-1,-2,6));
    }
    setContentView(root);
  }

  // ---------- Floating Study Window ----------
  boolean floatingOn(){return prefs().getBoolean("floatingOn",false);}
  void showFloatingSetup(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);hr.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));
    back.setOnClickListener(v->{tab=3;showHome();});
    hr.addView(tv("  🪟 Floating Study Window",21,NAVY,true));
    boolean can=Build.VERSION.SDK_INT<23||android.provider.Settings.canDrawOverlays(this);
    root.addView(tv("অন্য app-এর উপরেও ভেসে থাকা ছোট 📓 বোতাম। টেনে সরানো যায়, চাপ দিলে "
      +"দ্রুত নোট আর Focus timer-এর ছোট জানালা খোলে — পড়ার সময় অন্য app-এ গেলেও নোট হারায় না।",
      14,MUT,false),lp(-1,-2,14));
    LinearLayout card=col();card.setBackground(cardBg(cardC(),18));pad(card,16,16,16,16);
    root.addView(card,lp(-1,-2,16));
    card.addView(tv(can?"✅ অনুমতি দেওয়া আছে":"⚠️ অনুমতি লাগবে",16,NAVY,true));
    card.addView(tv(can?"এখন চালু করা যাবে।"
      :"Android-এর নিয়মে “অন্য app-এর উপরে দেখাও” অনুমতি নিজে দিতে হয়। "
      +"নিচের বোতামে গিয়ে নোটখাতার জন্য চালু করে ফিরে এসো।",13,MUT,false),lp(-1,-2,6));
    if(!can){
      Button perm=btn("⚙️ অনুমতি দিতে যাও",PURPLE,Color.WHITE);
      root.addView(perm,lp(-1,dp(54),16));
      perm.setOnClickListener(v->{try{
        Intent i=new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
          Uri.parse("package:"+getPackageName()));
        startActivity(i);}catch(Exception e){
        try{startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION));}
        catch(Exception e2){toast("Settings খোলা গেল না");}}});
    }
    Button toggle=btn(floatingOn()?"⏹️ Floating Window বন্ধ করো":"▶️ Floating Window চালু করো",
      PURPLE,Color.WHITE);
    root.addView(toggle,lp(-1,dp(56),16));
    toggle.setOnClickListener(v->{
      if(floatingOn()){
        stopService(new Intent(this,FloatingService.class));
        prefs().edit().putBoolean("floatingOn",false).apply();
        toast("Floating Window বন্ধ");showFloatingSetup();return;}
      if(Build.VERSION.SDK_INT>=23&&!android.provider.Settings.canDrawOverlays(this)){
        toast("আগে অনুমতি দাও ⚙️");return;}
      startService(new Intent(this,FloatingService.class));
      prefs().edit().putBoolean("floatingOn",true).apply();
      toast("📓 ভাসমান বোতাম চালু — Home চেপে দেখো");
      showFloatingSetup();});
    root.addView(tv("সৎ কথা: জানালাটা বন্ধ করতে ভাসমান প্যানেলের ✕ বা এখান থেকে বন্ধ করো। "
      +"ফোন restart হলে আবার চালু করতে হবে। দ্রুত নোট সরাসরি তোমার নোটের তালিকায় সেভ হয়।",
      12.5f,MUT,false),lp(-1,-2,14));
    setContentView(sv);
  }

  // ---------- Dictionary EN<->BN: offline common words + online/AI fallback ----------
  static final String DICT_DATA=
    "time=সময়;day=দিন;night=রাত;morning=সকাল;evening=সন্ধ্যা;today=আজ;tomorrow=আগামীকাল;yesterday=গতকাল;"+
    "week=সপ্তাহ;month=মাস;year=বছর;hour=ঘণ্টা;minute=মিনিট;second=সেকেন্ড;now=এখন;always=সবসময়;"+
    "never=কখনো না;often=প্রায়ই;sometimes=মাঝে মাঝে;early=তাড়াতাড়ি;late=দেরি;soon=শীঘ্রই;before=আগে;after=পরে;"+
    "again=আবার;already=ইতিমধ্যে;still=এখনো;every=প্রতিটি;each=প্রত্যেক;man=মানুষ/পুরুষ;woman=নারী;boy=ছেলে;"+
    "girl=মেয়ে;child=শিশু;friend=বন্ধু;father=বাবা;mother=মা;brother=ভাই;sister=বোন;family=পরিবার;"+
    "people=মানুষজন;teacher=শিক্ষক;student=ছাত্র;doctor=ডাক্তার;farmer=কৃষক;worker=শ্রমিক;leader=নেতা;king=রাজা;"+
    "queen=রানি;baby=শিশু;husband=স্বামী;wife=স্ত্রী;son=ছেলে/পুত্র;daughter=মেয়ে/কন্যা;uncle=চাচা/মামা;aunt=চাচি/খালা;"+
    "grandfather=দাদা/নানা;grandmother=দাদি/নানি;neighbour=প্রতিবেশী;guest=অতিথি;enemy=শত্রু;person=ব্যক্তি;human=মানব;head=মাথা;"+
    "eye=চোখ;ear=কান;nose=নাক;mouth=মুখ;tooth=দাঁত;tongue=জিভ;hand=হাত;finger=আঙুল;"+
    "leg=পা;foot=পায়ের পাতা;hair=চুল;face=মুখমণ্ডল;neck=ঘাড়/গলা;shoulder=কাঁধ;arm=বাহু;chest=বুক;"+
    "heart=হৃদয়;blood=রক্ত;bone=হাড়;skin=ত্বক;brain=মস্তিষ্ক;body=শরীর;stomach=পেট;back=পিঠ;"+
    "knee=হাঁটু;water=পানি;food=খাবার;rice=ভাত/চাল;bread=রুটি;milk=দুধ;egg=ডিম;fish=মাছ;"+
    "meat=মাংস;fruit=ফল;vegetable=সবজি;tea=চা;sugar=চিনি;salt=লবণ;oil=তেল;banana=কলা;"+
    "apple=আপেল;mango=আম;orange=কমলা;potato=আলু;onion=পেঁয়াজ;breakfast=নাশতা;lunch=দুপুরের খাবার;dinner=রাতের খাবার;"+
    "hungry=ক্ষুধার্ত;thirsty=তৃষ্ণার্ত;taste=স্বাদ;sweet=মিষ্টি;sour=টক;bitter=তিতা;hot=গরম;cold=ঠান্ডা;"+
    "house=বাড়ি;home=বাসা;room=ঘর;door=দরজা;window=জানালা;wall=দেয়াল;roof=ছাদ;floor=মেঝে;"+
    "bed=বিছানা;chair=চেয়ার;table=টেবিল;kitchen=রান্নাঘর;bathroom=বাথরুম;garden=বাগান;village=গ্রাম;city=শহর;"+
    "road=রাস্তা;bridge=সেতু;market=বাজার;shop=দোকান;school=বিদ্যালয়;college=কলেজ;university=বিশ্ববিদ্যালয়;hospital=হাসপাতাল;"+
    "mosque=মসজিদ;office=অফিস;bank=ব্যাংক;station=স্টেশন;airport=বিমানবন্দর;field=মাঠ/ক্ষেত;river=নদী;sea=সমুদ্র;"+
    "mountain=পাহাড়;forest=বন;tree=গাছ;flower=ফুল;grass=ঘাস;sky=আকাশ;sun=সূর্য;moon=চাঁদ;"+
    "star=তারা;rain=বৃষ্টি;wind=বাতাস;cloud=মেঘ;fire=আগুন;earth=পৃথিবী/মাটি;air=বাতাস/হাওয়া;light=আলো;"+
    "dark=অন্ধকার;weather=আবহাওয়া;season=ঋতু;winter=শীত;summer=গ্রীষ্ম;spring=বসন্ত;book=বই;pen=কলম;"+
    "pencil=পেনসিল;paper=কাগজ;notebook=খাতা;letter=চিঠি/অক্ষর;word=শব্দ;sentence=বাক্য;language=ভাষা;question=প্রশ্ন;"+
    "answer=উত্তর;exam=পরীক্ষা;result=ফলাফল;class=শ্রেণি;lesson=পাঠ;subject=বিষয়;history=ইতিহাস;geography=ভূগোল;"+
    "science=বিজ্ঞান;mathematics=গণিত;english=ইংরেজি;bangla=বাংলা;knowledge=জ্ঞান;education=শিক্ষা;library=গ্রন্থাগার;dictionary=অভিধান;"+
    "page=পৃষ্ঠা;chapter=অধ্যায়;example=উদাহরণ;practice=অনুশীলন;homework=বাড়ির কাজ;mistake=ভুল;correct=সঠিক;wrong=ভুল;"+
    "easy=সহজ;difficult=কঠিন;important=গুরুত্বপূর্ণ;necessary=প্রয়োজনীয়;possible=সম্ভব;impossible=অসম্ভব;go=যাওয়া;come=আসা;"+
    "eat=খাওয়া;drink=পান করা;sleep=ঘুমানো;wake=জাগা;read=পড়া;write=লেখা;speak=বলা;listen=শোনা;"+
    "see=দেখা;look=তাকানো;hear=শুনতে পাওয়া;walk=হাঁটা;run=দৌড়ানো;sit=বসা;stand=দাঁড়ানো;give=দেওয়া;"+
    "take=নেওয়া;buy=কেনা;sell=বিক্রি করা;make=তৈরি করা;do=করা;work=কাজ করা;play=খেলা;sing=গান গাওয়া;"+
    "dance=নাচা;laugh=হাসা;cry=কাঁদা;love=ভালোবাসা;like=পছন্দ করা;want=চাওয়া;need=প্রয়োজন;know=জানা;"+
    "think=ভাবা;believe=বিশ্বাস করা;remember=মনে রাখা;forget=ভুলে যাওয়া;understand=বোঝা;learn=শেখা;teach=শেখানো;help=সাহায্য করা;"+
    "ask=জিজ্ঞাসা করা;tell=বলা;show=দেখানো;find=খুঁজে পাওয়া;lose=হারানো;win=জেতা;start=শুরু করা;finish=শেষ করা;"+
    "open=খোলা;close=বন্ধ করা;bring=আনা;send=পাঠানো;receive=পাওয়া;wait=অপেক্ষা করা;meet=দেখা করা;live=বাস করা;"+
    "die=মারা যাওয়া;grow=বেড়ে ওঠা;change=বদলানো;keep=রাখা;put=রাখা;cut=কাটা;break=ভাঙা;build=নির্মাণ করা;"+
    "clean=পরিষ্কার করা;cook=রান্না করা;wash=ধোয়া;wear=পরা;travel=ভ্রমণ করা;drive=চালানো;fly=ওড়া;swim=সাঁতার কাটা;"+
    "climb=ওঠা;fall=পড়ে যাওয়া;push=ঠেলা;pull=টানা;carry=বহন করা;catch=ধরা;throw=ছোড়া;kick=লাথি মারা;"+
    "hit=আঘাত করা;kill=হত্যা করা;save=বাঁচানো/সঞ্চয়;spend=খরচ করা;pay=পরিশোধ করা;earn=উপার্জন করা;hope=আশা করা;wish=ইচ্ছা করা;"+
    "try=চেষ্টা করা;use=ব্যবহার করা;call=ডাকা/ফোন করা;talk=কথা বলা;smile=মুচকি হাসা;stop=থামা;move=নড়া/সরা;stay=থাকা;"+
    "leave=ছেড়ে যাওয়া;arrive=পৌঁছানো;return=ফিরে আসা;choose=বেছে নেওয়া;decide=সিদ্ধান্ত নেওয়া;agree=একমত হওয়া;allow=অনুমতি দেওয়া;follow=অনুসরণ করা;"+
    "lead=নেতৃত্ব দেওয়া;join=যোগ দেওয়া;share=ভাগ করা;prepare=প্রস্তুত করা;check=যাচাই করা;count=গণনা করা;draw=আঁকা;paint=রং করা;"+
    "collect=সংগ্রহ করা;protect=রক্ষা করা;support=সমর্থন করা;improve=উন্নতি করা;develop=উন্নত করা;increase=বাড়ানো;reduce=কমানো;produce=উৎপাদন করা;"+
    "create=সৃষ্টি করা;discover=আবিষ্কার করা;invent=উদ্ভাবন করা;good=ভালো;bad=খারাপ;big=বড়;small=ছোট;long=লম্বা;"+
    "short=খাটো/ছোট;high=উঁচু;low=নিচু;new=নতুন;old=পুরোনো/বৃদ্ধ;young=তরুণ;beautiful=সুন্দর;ugly=কুৎসিত;"+
    "happy=খুশি;sad=দুঃখী;angry=রাগী;afraid=ভীত;brave=সাহসী;strong=শক্তিশালী;weak=দুর্বল;rich=ধনী;"+
    "poor=গরিব;busy=ব্যস্ত;free=মুক্ত/খালি;ready=প্রস্তুত;sure=নিশ্চিত;true=সত্য;false=মিথ্যা;right=ঠিক/ডান;"+
    "left=বাম;fast=দ্রুত;slow=ধীর;hard=শক্ত/কঠিন;soft=নরম;heavy=ভারী;lightweight=হালকা;full=ভরা;"+
    "empty=খালি;dirty=ময়লা;safe=নিরাপদ;dangerous=বিপজ্জনক;healthy=সুস্থ;sick=অসুস্থ;tired=ক্লান্ত;careful=সতর্ক;"+
    "kind=দয়ালু;honest=সৎ;wise=জ্ঞানী;foolish=বোকা;famous=বিখ্যাত;common=সাধারণ;special=বিশেষ;different=আলাদা;"+
    "same=একই;similar=একই রকম;main=প্রধান;whole=পুরো;half=অর্ধেক;first=প্রথম;last=শেষ;next=পরের;"+
    "other=অন্য;own=নিজের;public=জনসাধারণের;private=ব্যক্তিগত;national=জাতীয়;local=স্থানীয়;modern=আধুনিক;ancient=প্রাচীন;"+
    "natural=প্রাকৃতিক;human-made=মানবনির্মিত;money=টাকা;price=দাম;cost=খরচ;job=চাকরি/কাজ;business=ব্যবসা;factory=কারখানা;"+
    "product=পণ্য;customer=ক্রেতা;gold=সোনা;silver=রুপা;iron=লোহা;cloth=কাপড়;shirt=শার্ট;shoe=জুতা;"+
    "bag=ব্যাগ;key=চাবি;phone=ফোন;computer=কম্পিউটার;car=গাড়ি;bus=বাস;train=ট্রেন;boat=নৌকা;"+
    "bicycle=সাইকেল;plane=বিমান;wheel=চাকা;machine=যন্ত্র;electricity=বিদ্যুৎ;power=শক্তি/ক্ষমতা;energy=শক্তি;speed=গতি;"+
    "distance=দূরত্ব;size=আকার;weight=ওজন;height=উচ্চতা;number=সংখ্যা;amount=পরিমাণ;part=অংশ;piece=টুকরো;"+
    "group=দল;type=প্রকার;way=উপায়/পথ;place=জায়গা;thing=জিনিস;idea=ধারণা;problem=সমস্যা;solution=সমাধান;"+
    "reason=কারণ;purpose=উদ্দেশ্য;plan=পরিকল্পনা;rule=নিয়ম;law=আইন;government=সরকার;country=দেশ;world=বিশ্ব;"+
    "life=জীবন;death=মৃত্যু;health=স্বাস্থ্য;disease=রোগ;medicine=ওষুধ;pain=ব্যথা;fever=জ্বর;danger=বিপদ;"+
    "peace=শান্তি;war=যুদ্ধ;freedom=স্বাধীনতা;justice=ন্যায়বিচার;truth=সত্য;beauty=সৌন্দর্য;hate=ঘৃণা;fear=ভয়;"+
    "anger=রাগ;joy=আনন্দ;sorrow=দুঃখ;dream=স্বপ্ন;memory=স্মৃতি;mind=মন;thought=চিন্তা;voice=কণ্ঠ;"+
    "sound=শব্দ/আওয়াজ;music=সংগীত;song=গান;story=গল্প;news=খবর;picture=ছবি;photo=ছবি;colour=রং;"+
    "color=রং;red=লাল;green=সবুজ;blue=নীল;yellow=হলুদ;black=কালো;white=সাদা;brown=বাদামি;"+
    "pink=গোলাপি;purple=বেগুনি;grey=ধূসর;one=এক;two=দুই;three=তিন;four=চার;five=পাঁচ;"+
    "six=ছয়;seven=সাত;eight=আট;nine=নয়;ten=দশ;hundred=শত;thousand=হাজার;million=দশ লক্ষ;"+
    "many=অনেক;much=অনেক;few=কয়েকটি;little=অল্প;more=আরো;less=কম;most=সবচেয়ে বেশি;all=সব;"+
    "some=কিছু;any=যেকোনো;none=কোনোটিই নয়;both=উভয়;enough=যথেষ্ট;very=খুব;too=অতিরিক্ত/ও;also=ও;"+
    "only=শুধু;just=মাত্র;really=সত্যিই;probably=সম্ভবত;maybe=হয়তো;perhaps=হয়তো;certainly=অবশ্যই;especially=বিশেষ করে;"+
    "usually=সাধারণত;generally=সাধারণভাবে;finally=অবশেষে;recently=সম্প্রতি;suddenly=হঠাৎ;quickly=দ্রুত;slowly=ধীরে;carefully=সাবধানে;"+
    "easily=সহজে;happily=খুশি মনে;together=একসাথে;alone=একা;here=এখানে;there=সেখানে;where=কোথায়;when=কখন;"+
    "why=কেন;how=কীভাবে;what=কী;who=কে;which=কোনটি;whose=কার;whom=কাকে;cat=বিড়াল;"+
    "dog=কুকুর;cow=গরু;goat=ছাগল;horse=ঘোড়া;elephant=হাতি;tiger=বাঘ;lion=সিংহ;monkey=বানর;"+
    "snake=সাপ;bird=পাখি;duck=হাঁস;chicken=মুরগি;ant=পিঁপড়া;bee=মৌমাছি;butterfly=প্রজাপতি;spider=মাকড়সা;"+
    "frog=ব্যাঙ;deer=হরিণ;bear=ভালুক;fox=শিয়াল;rabbit=খরগোশ;mouse=ইঁদুর;rat=ইঁদুর;monday=সোমবার;"+
    "tuesday=মঙ্গলবার;wednesday=বুধবার;thursday=বৃহস্পতিবার;friday=শুক্রবার;saturday=শনিবার;sunday=রবিবার;january=জানুয়ারি;february=ফেব্রুয়ারি;"+
    "march=মার্চ;april=এপ্রিল;may=মে/হতে পারে;june=জুন;july=জুলাই;august=আগস্ট;september=সেপ্টেম্বর;october=অক্টোবর;"+
    "november=নভেম্বর;december=ডিসেম্বর;north=উত্তর;south=দক্ষিণ;east=পূর্ব;west=পশ্চিম;front=সামনে;behind=পেছনে;"+
    "above=উপরে;below=নিচে;inside=ভেতরে;outside=বাইরে;between=মাঝে;near=কাছে;far=দূরে;around=চারপাশে;"+
    "through=মধ্য দিয়ে;across=আড়াআড়ি;along=বরাবর;towards=দিকে;against=বিরুদ্ধে;without=ছাড়া;within=মধ্যে;during=সময়কালে;"+
    "until=পর্যন্ত;since=থেকে;because=কারণ;although=যদিও;however=তবে;therefore=সুতরাং;instead=পরিবর্তে;besides=ছাড়াও;"+
    "moreover=তাছাড়া;meanwhile=ইতিমধ্যে;otherwise=নইলে;unless=যদি না;whether=কিনা;either=যেকোনো একটি;neither=কোনোটিই নয়;able=সক্ষম;"+
    "accept=গ্রহণ করা;achieve=অর্জন করা;act=কাজ করা/অভিনয়;add=যোগ করা;admit=স্বীকার করা;advise=পরামর্শ দেওয়া;affect=প্রভাব ফেলা;afford=সামর্থ্য থাকা;"+
    "appear=দেখা দেওয়া;apply=আবেদন করা;argue=তর্ক করা;avoid=এড়ানো;beat=হারানো/পেটানো;become=হয়ে ওঠা;begin=শুরু করা;belong=অন্তর্ভুক্ত হওয়া;"+
    "borrow=ধার নেওয়া;breathe=শ্বাস নেওয়া;burn=পোড়া;cancell=বাতিল করা;cancel=বাতিল করা;celebrate=উদ্‌যাপন করা;compare=তুলনা করা;complete=সম্পূর্ণ করা;"+
    "consider=বিবেচনা করা;contain=ধারণ করা;continue=চালিয়ে যাওয়া;control=নিয়ন্ত্রণ করা;copy=অনুলিপি;cover=ঢাকা;describe=বর্ণনা করা;destroy=ধ্বংস করা;"+
    "disagree=অসম্মত হওয়া;discuss=আলোচনা করা;divide=ভাগ করা;encourage=উৎসাহ দেওয়া;enter=প্রবেশ করা;escape=পালানো;explain=ব্যাখ্যা করা;express=প্রকাশ করা;"+
    "fail=ব্যর্থ হওয়া;fill=পূর্ণ করা;fit=মানানসই;fix=ঠিক করা;gather=জড়ো করা;guess=অনুমান করা;happen=ঘটা;imagine=কল্পনা করা;"+
    "include=অন্তর্ভুক্ত করা;introduce=পরিচয় করানো;invite=আমন্ত্রণ জানানো;judge=বিচার করা;lend=ধার দেওয়া;manage=পরিচালনা করা;measure=মাপা;mention=উল্লেখ করা;"+
    "miss=মিস করা/হারানো;mix=মেশানো;notice=লক্ষ্য করা;offer=প্রস্তাব দেওয়া;order=আদেশ/অর্ডার;organize=সংগঠিত করা;pass=পাস করা/অতিক্রম;perform=সম্পাদন করা;"+
    "pick=তোলা/বাছা;prefer=পছন্দ করা;prevent=প্রতিরোধ করা;promise=প্রতিশ্রুতি দেওয়া;prove=প্রমাণ করা;provide=সরবরাহ করা;publish=প্রকাশ করা;raise=তোলা;"+
    "reach=পৌঁছানো;realize=উপলব্ধি করা;recognize=চিনতে পারা;record=রেকর্ড করা;refuse=অস্বীকার করা;relax=বিশ্রাম নেওয়া;release=মুক্ত করা;remain=থেকে যাওয়া;"+
    "remove=সরানো;repeat=পুনরাবৃত্তি করা;replace=বদলানো;reply=উত্তর দেওয়া;report=প্রতিবেদন;request=অনুরোধ করা;require=প্রয়োজন হওয়া;respect=সম্মান করা;"+
    "rest=বিশ্রাম;rise=ওঠা;risk=ঝুঁকি;search=খোঁজা;seem=মনে হওয়া;separate=আলাদা করা;serve=সেবা করা;set=স্থাপন করা;"+
    "shake=ঝাঁকানো;shout=চিৎকার করা;sign=স্বাক্ষর/চিহ্ন;solve=সমাধান করা;sort=সাজানো;spread=ছড়ানো;suffer=কষ্ট পাওয়া;suggest=পরামর্শ দেওয়া;"+
    "supply=সরবরাহ;surprise=অবাক করা;survive=বেঁচে থাকা;thank=ধন্যবাদ দেওয়া;touch=স্পর্শ করা;translate=অনুবাদ করা;treat=চিকিৎসা/ব্যবহার;trust=আস্থা;"+
    "turn=ঘোরা;value=মূল্য;visit=পরিদর্শন করা;vote=ভোট দেওয়া;warn=সতর্ক করা;waste=অপচয় করা;watch=দেখা;welcome=স্বাগতম;"+
    "wonder=অবাক হওয়া;worry=চিন্তা করা;ability=সামর্থ্য;absence=অনুপস্থিতি;accident=দুর্ঘটনা;account=হিসাব;activity=কার্যক্রম;advantage=সুবিধা;"+
    "advice=পরামর্শ;age=বয়স;agreement=চুক্তি;analysis=বিশ্লেষণ;animal=প্রাণী;area=এলাকা;army=সেনাবাহিনী;article=প্রবন্ধ;"+
    "artist=শিল্পী;attention=মনোযোগ;attitude=মনোভাব;author=লেখক;average=গড়;award=পুরস্কার;background=পটভূমি;balance=ভারসাম্য;"+
    "base=ভিত্তি;battle=যুদ্ধ;behaviour=আচরণ;belief=বিশ্বাস;benefit=উপকার;birth=জন্ম;board=বোর্ড;bottom=তলা;"+
    "branch=শাখা;breath=শ্বাস;building=ভবন;camera=ক্যামেরা;capital=রাজধানী/মূলধন;career=পেশাজীবন;cause=কারণ;centre=কেন্দ্র;"+
    "century=শতাব্দী;chance=সুযোগ;character=চরিত্র;choice=পছন্দ;circle=বৃত্ত;citizen=নাগরিক;climate=জলবায়ু;clothes=পোশাক;"+
    "coach=প্রশিক্ষক;coast=উপকূল;code=সংকেত;collection=সংগ্রহ;combination=সম্মিলন;comfort=আরাম;command=আদেশ;comment=মন্তব্য;"+
    "community=সম্প্রদায়;company=কোম্পানি;competition=প্রতিযোগিতা;complaint=অভিযোগ;condition=অবস্থা;confidence=আত্মবিশ্বাস;conflict=দ্বন্দ্ব;connection=সংযোগ;"+
    "consequence=পরিণতি;construction=নির্মাণ;content=বিষয়বস্তু;context=প্রসঙ্গ;contract=চুক্তি;conversation=কথোপকথন;corner=কোণ;couple=দম্পতি/জোড়া;"+
    "course=কোর্স;court=আদালত;culture=সংস্কৃতি;current=বর্তমান/স্রোত;damage=ক্ষতি;debate=বিতর্ক;decision=সিদ্ধান্ত;degree=ডিগ্রি/মাত্রা;"+
    "demand=চাহিদা;department=বিভাগ;design=নকশা;detail=বিস্তারিত;development=উন্নয়ন;device=যন্ত্র;difference=পার্থক্য;direction=দিক;"+
    "director=পরিচালক;disaster=বিপর্যয়;discovery=আবিষ্কার;discussion=আলোচনা;document=নথি;doubt=সন্দেহ;duty=কর্তব্য;economy=অর্থনীতি;"+
    "edge=কিনারা;effect=প্রভাব;effort=প্রচেষ্টা;election=নির্বাচন;element=উপাদান;emotion=আবেগ;employee=কর্মচারী;employer=নিয়োগকর্তা;"+
    "engine=ইঞ্জিন;environment=পরিবেশ;equipment=সরঞ্জাম;error=ত্রুটি;event=ঘটনা;evidence=প্রমাণ;exchange=বিনিময়;exercise=ব্যায়াম/অনুশীলন;"+
    "experience=অভিজ্ঞতা;experiment=পরীক্ষা-নিরীক্ষা;expert=বিশেষজ্ঞ;explanation=ব্যাখ্যা;expression=অভিব্যক্তি;factor=উপাদান;failure=ব্যর্থতা;faith=বিশ্বাস;"+
    "feature=বৈশিষ্ট্য;feeling=অনুভূতি;festival=উৎসব;fiction=কল্পকাহিনি;figure=চিত্র/সংখ্যা;film=চলচ্চিত্র;final=চূড়ান্ত;finance=অর্থায়ন;"+
    "flight=উড়ান;focus=মনোযোগ;force=বল;foreign=বিদেশি;form=রূপ/ফরম;friendship=বন্ধুত্ব;function=কার্য;future=ভবিষ্যৎ;"+
    "generation=প্রজন্ম;goal=লক্ষ্য;growth=বৃদ্ধি;guide=পথপ্রদর্শক;habit=অভ্যাস;hall=হল;happiness=সুখ;heat=তাপ;"+
    "holiday=ছুটি;honour=সম্মান;hotel=হোটেল;identity=পরিচয়;image=ছবি;imagination=কল্পনা;importance=গুরুত্ব;improvement=উন্নতি;"+
    "income=আয়;industry=শিল্প;information=তথ্য;injury=আঘাত;instruction=নির্দেশ;instrument=যন্ত্র;insurance=বীমা;intelligence=বুদ্ধিমত্তা;"+
    "interest=আগ্রহ/সুদ;internet=ইন্টারনেট;introduction=ভূমিকা;invention=উদ্ভাবন;island=দ্বীপ;issue=সমস্যা/বিষয়;item=বস্তু;journey=যাত্রা;"+
    "labour=শ্রম;lack=অভাব;lake=হ্রদ;land=জমি;layer=স্তর;leaf=পাতা;length=দৈর্ঘ্য;level=স্তর;"+
    "limit=সীমা;line=রেখা;list=তালিকা;literature=সাহিত্য;location=অবস্থান;loss=ক্ষতি;magazine=পত্রিকা;mail=ডাক;"+
    "management=ব্যবস্থাপনা;manager=ব্যবস্থাপক;manner=রীতি;map=মানচিত্র;marriage=বিবাহ;material=উপকরণ;matter=বিষয়;meaning=অর্থ;"+
    "media=গণমাধ্যম;meeting=সভা;member=সদস্য;message=বার্তা;metal=ধাতু;method=পদ্ধতি;middle=মাঝখান;model=নমুনা;"+
    "moment=মুহূর্ত;movement=আন্দোলন;movie=সিনেমা;nation=জাতি;nature=প্রকৃতি;network=নেটওয়ার্ক;newspaper=সংবাদপত্র;noise=শব্দ;"+
    "note=নোট;novel=উপন্যাস;object=বস্তু;occasion=উপলক্ষ;ocean=মহাসাগর;officer=কর্মকর্তা;opinion=মতামত;opportunity=সুযোগ;"+
    "option=বিকল্প;organization=সংগঠন;origin=উৎস;owner=মালিক;painting=চিত্রকর্ম;parent=অভিভাবক;park=উদ্যান;partner=অংশীদার;"+
    "party=দল/অনুষ্ঠান;passage=অনুচ্ছেদ;passenger=যাত্রী;past=অতীত;path=পথ;patient=রোগী;pattern=নমুনা;performance=পরিবেশনা;"+
    "period=সময়কাল;permission=অনুমতি;physics=পদার্থবিজ্ঞান;planet=গ্রহ;plant=উদ্ভিদ;plastic=প্লাস্টিক;platform=মঞ্চ;player=খেলোয়াড়;"+
    "pleasure=আনন্দ;poem=কবিতা;poet=কবি;point=বিন্দু;police=পুলিশ;policy=নীতি;politics=রাজনীতি;pollution=দূষণ;"+
    "population=জনসংখ্যা;position=অবস্থান;possibility=সম্ভাবনা;post=পদ/ডাক;present=বর্তমান;president=রাষ্ট্রপতি;pressure=চাপ;pride=গর্ব;"+
    "principle=নীতি;print=ছাপা;prison=কারাগার;prize=পুরস্কার;process=প্রক্রিয়া;profession=পেশা;professor=অধ্যাপক;program=কার্যক্রম;"+
    "progress=অগ্রগতি;project=প্রকল্প;proof=প্রমাণ;property=সম্পত্তি;proposal=প্রস্তাব;protection=সুরক্ষা;quality=মান;quantity=পরিমাণ;"+
    "race=জাতি/দৌড়;radio=রেডিও;range=পরিসর;rate=হার;region=অঞ্চল;relation=সম্পর্ক;relationship=সম্পর্ক;religion=ধর্ম;"+
    "research=গবেষণা;resource=সম্পদ;response=সাড়া;responsibility=দায়িত্ব;review=পর্যালোচনা;reward=পুরস্কার;rock=পাথর;role=ভূমিকা;"+
    "root=শিকড়;safety=নিরাপত্তা;sale=বিক্রি;sample=নমুনা;sand=বালি;scientist=বিজ্ঞানী;score=স্কোর;screen=পর্দা;"+
    "seat=আসন;secret=গোপন;section=অংশ;security=নিরাপত্তা;seed=বীজ;selection=নির্বাচন;self=নিজ;series=ধারাবাহিক;"+
    "service=সেবা;shadow=ছায়া;shape=আকৃতি;ship=জাহাজ;shore=তীর;side=পাশ;silence=নীরবতা;similarity=সাদৃশ্য;"+
    "singer=গায়ক;situation=পরিস্থিতি;skill=দক্ষতা;smoke=ধোঁয়া;snow=তুষার;society=সমাজ;software=সফটওয়্যার;soil=মাটি;"+
    "soldier=সৈনিক;source=উৎস;space=মহাকাশ/জায়গা;speaker=বক্তা;specialist=বিশেষজ্ঞ;speech=বক্তৃতা;spirit=আত্মা;sport=খেলাধুলা;"+
    "spot=স্থান;square=বর্গ;stage=মঞ্চ;stair=সিঁড়ি;standard=মান;state=রাষ্ট্র/অবস্থা;statement=বিবৃতি;status=অবস্থা;"+
    "steel=ইস্পাত;step=ধাপ;stick=লাঠি;stone=পাথর;store=দোকান;storm=ঝড়;stranger=অপরিচিত;strategy=কৌশল;"+
    "stream=স্রোত;street=রাস্তা;strength=শক্তি;stress=চাপ;structure=কাঠামো;studio=স্টুডিও;study=অধ্যয়ন;style=শৈলী;"+
    "success=সাফল্য;suggestion=পরামর্শ;surface=পৃষ্ঠ;survey=জরিপ;symbol=প্রতীক;system=ব্যবস্থা;talent=প্রতিভা;target=লক্ষ্য;"+
    "task=কাজ;tax=কর;team=দল;technology=প্রযুক্তি;temperature=তাপমাত্রা;term=শব্দ/মেয়াদ;test=পরীক্ষা;text=পাঠ্য;"+
    "theatre=নাট্যশালা;theme=বিষয়বস্তু;theory=তত্ত্ব;threat=হুমকি;ticket=টিকিট;tide=জোয়ার;title=শিরোনাম;tool=সরঞ্জাম;"+
    "top=শীর্ষ;topic=বিষয়;tour=ভ্রমণ;tower=মিনার;town=শহর;toy=খেলনা;trade=বাণিজ্য;tradition=ঐতিহ্য;"+
    "traffic=যান চলাচল;training=প্রশিক্ষণ;transport=পরিবহন;treaty=চুক্তি;trend=প্রবণতা;trial=বিচার;trip=ভ্রমণ;trouble=সমস্যা;"+
    "truck=ট্রাক;tube=নল;union=সংঘ;unit=একক;universe=মহাবিশ্ব;user=ব্যবহারকারী;variety=বৈচিত্র্য;vehicle=যানবাহন;"+
    "version=সংস্করণ;victory=জয়;video=ভিডিও;view=দৃশ্য;violence=সহিংসতা;virus=ভাইরাস;vision=দৃষ্টি;visitor=দর্শনার্থী;"+
    "volume=আয়তন;voyage=সমুদ্রযাত্রা;warning=সতর্কতা;wave=ঢেউ;wealth=সম্পদ;weapon=অস্ত্র;website=ওয়েবসাইট;wedding=বিয়ে;"+
    "while=যখন;whisper=ফিসফিস;wild=বন্য;will=ইচ্ছা;wine=মদ;wing=ডানা;winner=বিজয়ী;wisdom=প্রজ্ঞা;"+
    "witness=সাক্ষী;wood=কাঠ;writer=লেখক;writing=লেখা;youth=যৌবন;zone=অঞ্চল;";
  java.util.Map<String,String> dictMap=null;
  java.util.Map<String,String> dict(){
    if(dictMap!=null)return dictMap;
    dictMap=new LinkedHashMap<>();
    for(String p:DICT_DATA.split(";")){int i=p.indexOf('=');
      if(i>0)dictMap.put(p.substring(0,i),p.substring(i+1));}
    for(String[] w:VOCAB)if(!dictMap.containsKey(w[0].toLowerCase(Locale.ENGLISH)))
      dictMap.put(w[0].toLowerCase(Locale.ENGLISH),w[1]);
    return dictMap;}
  boolean isBangla(String s){for(char c:s.toCharArray())
    if(c>='\u0980'&&c<='\u09FF')return true;return false;}
  String dictStem(String w){
    String[] suf={"ing","ed","es","s","ly","er","est"};
    for(String x:suf)if(w.endsWith(x)&&w.length()>x.length()+2){
      String base=w.substring(0,w.length()-x.length());
      if(dict().containsKey(base))return base;
      if(dict().containsKey(base+"e"))return base+"e";
      if(base.length()>2&&base.charAt(base.length()-1)==base.charAt(base.length()-2)
        &&dict().containsKey(base.substring(0,base.length()-1)))
        return base.substring(0,base.length()-1);}
    return null;}
  String dictQuery=""; int dictDir=0; // 0 auto 1 EN->BN 2 BN->EN
  void showDictionary(){showDictionary("");}
  void showDictionary(String preset){
    if(preset!=null&&!preset.isEmpty())dictQuery=preset;
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);hr.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));
    back.setOnClickListener(v->{tab=3;showHome();});
    hr.addView(tv("  📖 Dictionary",22,NAVY,true));
    root.addView(tv("English ⇄ বাংলা — "+dict().size()+"টা সাধারণ শব্দ ফোনেই আছে, internet ছাড়াই চলবে। "
      +"না পেলে online/AI দিয়ে খোঁজা যাবে।",13,MUT,false),lp(-1,-2,12));
    LinearLayout drow=row();root.addView(drow,lp(-1,-2,14));
    String[] dirs={"Auto","EN → বাংলা","বাংলা → EN"};
    for(int i=0;i<3;i++){final int di=i;
      Button b=btn(dirs[i],dictDir==di?PURPLE:Color.WHITE,dictDir==di?Color.WHITE:NAVY);
      b.setTextSize(13);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,dp(46),1);
      bp.rightMargin=dp(6);drow.addView(b,bp);
      b.setOnClickListener(v->{dictDir=di;showDictionary();});}
    LinearLayout srow=row();root.addView(srow,lp(-1,-2,10));
    EditText search=inputField("শব্দ লিখো — যেমন: knowledge / জ্ঞান");
    search.setText(dictQuery);search.setSingleLine(true);
    srow.addView(search,new LinearLayout.LayoutParams(0,-2,1));
    View sg=new View(this);srow.addView(sg,new LinearLayout.LayoutParams(dp(8),1));
    Button go=btn("🔍",PURPLE,Color.WHITE);go.setTextSize(17);
    go.setContentDescription("খোঁজো");
    srow.addView(go,new LinearLayout.LayoutParams(dp(56),dp(52)));
    LinearLayout results=col();root.addView(results);
    Runnable render=()->dictRender(results,dictQuery.trim());
    go.setOnClickListener(v->{dictQuery=search.getText().toString();render.run();
      dictRemember(dictQuery.trim());});
    search.addTextChangedListener(new TextWatcher(){
      public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){
        dictQuery=a.toString();render.run();}
      public void afterTextChanged(Editable a){}});
    // recent words
    String recent=prefs().getString("dictRecent","");
    if(!recent.isEmpty()){
      root.addView(tv("সাম্প্রতিক",14,NAVY,true),lp(-1,-2,16));
      HorizontalScrollView hsv=new HorizontalScrollView(this);
      hsv.setHorizontalScrollBarEnabled(false);root.addView(hsv,lp(-1,-2,8));
      LinearLayout chips=row();hsv.addView(chips);
      for(String w:recent.split(",")){if(w.isEmpty())continue;
        Button chip=btn(w,Color.WHITE,PURPLE);chip.setTextSize(13);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,dp(42));
        cp.rightMargin=dp(6);chips.addView(chip,cp);
        chip.setOnClickListener(v->showDictionary(w));}}
    render.run();
    setContentView(sv);
  }
  void dictRemember(String w){
    if(w.isEmpty()||w.length()>40)return;
    String old=prefs().getString("dictRecent","");
    java.util.List<String> list=new ArrayList<>();
    list.add(w);
    for(String x:old.split(","))if(!x.isEmpty()&&!x.equals(w)&&list.size()<12)list.add(x);
    prefs().edit().putString("dictRecent",String.join(",",list)).apply();}
  void dictCard(LinearLayout box,String en,String bn,String note){
    LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,16,13,16,13);
    card.setElevation(dp(1));box.addView(card,lp(-1,-2,10));
    card.addView(tv(en+"  —  "+bn,17.5f,NAVY,true));
    if(note!=null&&!note.isEmpty())card.addView(tv(note,12.5f,MUT,false),lp(-1,-2,4));
    LinearLayout br=row();card.addView(br,lp(-1,-2,10));
    Object[][] acts={{"🔊 শুনো",(Runnable)()->speakEnglish(en)},
      {"📋 কপি",(Runnable)()->{android.content.ClipboardManager cm=
        (android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("dict",en+" — "+bn));
        toast("কপি হয়েছে 📋");}},
      {"📝 নোটে সেভ",(Runnable)()->{try{JSONObject o=new JSONObject();
        o.put("id",UUID.randomUUID().toString());o.put("book","English");
        o.put("subject","Dictionary");o.put("topic","শব্দার্থ");
        o.put("title",en+" — "+bn);o.put("body",en+" — "+bn);
        o.put("tags","dictionary,english");o.put("img","");
        long now=System.currentTimeMillis();o.put("ts",now);o.put("createdAt",now);
        notes.put(o);save();toast("নোটে সেভ হয়েছে 📖");}catch(Exception e){}}}};
    for(Object[] a:acts){Button b=btn((String)a[0],Color.WHITE,NAVY);b.setTextSize(12.5f);
      LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,dp(44),1);
      bp.rightMargin=dp(6);br.addView(b,bp);
      final Runnable r=(Runnable)a[1];b.setOnClickListener(v->r.run());}}
  void speakEnglish(String t){
    try{if(tts==null){tts=new TextToSpeech(this,st->{ttsReady=st==TextToSpeech.SUCCESS;
        if(ttsReady){try{tts.setLanguage(Locale.ENGLISH);}catch(Exception e){}
          tts.speak(t,TextToSpeech.QUEUE_FLUSH,null,"dict");}});}
      else if(ttsReady){try{tts.setLanguage(Locale.ENGLISH);}catch(Exception e){}
        tts.speak(t,TextToSpeech.QUEUE_FLUSH,null,"dict");}
      else toast("ভয়েস তৈরি হচ্ছে — একটু পরে আবার চাপ দাও");
    }catch(Exception e){toast("শোনা গেল না");}}
  void dictRender(LinearLayout box,String q){
    box.removeAllViews();
    if(q.isEmpty()){
      box.addView(tv("শব্দ লিখলেই অর্থ আসবে। উদাহরণ:",13.5f,MUT,false),lp(-1,-2,14));
      String[] ex={"knowledge","জ্ঞান","পরিচিত"};
      for(String w:new String[]{"knowledge","জ্ঞান","beautiful","সুন্দর","exam","পরীক্ষা"}){
        Button chip=btn(w,Color.WHITE,PURPLE);chip.setTextSize(13.5f);
        box.addView(chip,lp(-1,dp(46),8));
        chip.setOnClickListener(v->showDictionary(w));}
      return;}
    boolean bn=isBangla(q);
    int dir=dictDir==0?(bn?2:1):dictDir;
    String low=q.toLowerCase(Locale.ENGLISH);
    int shown=0;
    if(dir==1){
      String exact=dict().get(low);
      String stem=exact==null?dictStem(low):null;
      if(exact!=null){dictCard(box,low,exact,"offline ✓");shown++;}
      else if(stem!=null){dictCard(box,stem,dict().get(stem),
        "“"+q+"”-এর মূল শব্দ থেকে • offline ✓");shown++;}
      // prefix suggestions
      for(java.util.Map.Entry<String,String> e:dict().entrySet()){
        if(shown>=25)break;
        if(e.getKey().equals(low)||e.getKey().equals(stem))continue;
        if(e.getKey().startsWith(low)){dictCard(box,e.getKey(),e.getValue(),"offline");shown++;}}
      if(shown<8)for(java.util.Map.Entry<String,String> e:dict().entrySet()){
        if(shown>=25)break;
        if(e.getKey().contains(low)&&!e.getKey().startsWith(low)){
          dictCard(box,e.getKey(),e.getValue(),"offline");shown++;}}
    }else{
      for(java.util.Map.Entry<String,String> e:dict().entrySet()){
        if(shown>=25)break;
        String[] parts=e.getValue().split("/");
        boolean hit=false,exactHit=false;
        for(String part:parts){String pp=part.trim();
          if(pp.equals(q))exactHit=true;
          if(pp.contains(q))hit=true;}
        if(exactHit){dictCard(box,e.getKey(),e.getValue(),"offline ✓");shown++;}
        else if(hit&&shown<25){dictCard(box,e.getKey(),e.getValue(),"offline");shown++;}}
    }
    if(shown==0)
      box.addView(tv("offline তালিকায় “"+q+"” পাওয়া যায়নি।",14.5f,NAVY,true),lp(-1,-2,16));
    // online + AI fallback always available
    Button online=btn("🌐 Online-এ খোঁজো (internet লাগবে)",Color.WHITE,0xFF2563EB);
    box.addView(online,lp(-1,dp(52),14));
    LinearLayout onlineBox=col();box.addView(onlineBox);
    online.setOnClickListener(v->dictOnline(q,dir,online,onlineBox));
    Button ai=btn("🤖 AI দিয়ে অর্থ ও উদাহরণ",Color.WHITE,0xFF7C3AED);
    box.addView(ai,lp(-1,dp(52),10));
    ai.setOnClickListener(v->{aiPresetQuestion=
      "“"+q+"” শব্দটার অর্থ বলো: বাংলা অর্থ, English অর্থ, উচ্চারণ, synonym, antonym, "
      +"আর বাংলা অনুবাদসহ ২টা উদাহরণ বাক্য দাও।";
      showAiAssistant();});
  }
  void dictOnline(String q,int dir,Button btn,LinearLayout box){
    btn.setEnabled(false);btn.setText("⏳ Online-এ খুঁজছি…");
    new Thread(()->{String result=null,extra="";
      try{String pair=dir==1?"en|bn":"bn|en";
        String url="https://api.mymemory.translated.net/get?q="
          +java.net.URLEncoder.encode(q,"UTF-8")+"&langpair="+pair;
        JSONObject r=new JSONObject(http(url,"GET",null));
        JSONObject rd=r.optJSONObject("responseData");
        if(rd!=null)result=rd.optString("translatedText","").trim();
        if(dir==1){try{String d=http(
          "https://api.dictionaryapi.dev/api/v2/entries/en/"
          +java.net.URLEncoder.encode(q.toLowerCase(Locale.ENGLISH),"UTF-8"),"GET",null);
          JSONArray arr=new JSONArray(d);
          if(arr.length()>0){JSONObject e0=arr.getJSONObject(0);
            String ph=e0.optString("phonetic","");
            JSONArray meanings=e0.optJSONArray("meanings");
            StringBuilder sb=new StringBuilder();
            if(!ph.isEmpty())sb.append("উচ্চারণ: ").append(ph).append("\n");
            if(meanings!=null)for(int i=0;i<Math.min(3,meanings.length());i++){
              JSONObject m=meanings.getJSONObject(i);
              JSONArray defs=m.optJSONArray("definitions");
              if(defs!=null&&defs.length()>0){
                sb.append(m.optString("partOfSpeech")).append(": ")
                  .append(defs.getJSONObject(0).optString("definition")).append("\n");
                String ex=defs.getJSONObject(0).optString("example","");
                if(!ex.isEmpty())sb.append("উদাহরণ: ").append(ex).append("\n");}}
            extra=sb.toString().trim();}}catch(Exception ignored){}}
      }catch(Exception e){}
      final String fr=result,fe=extra;
      runOnUiThread(()->{btn.setEnabled(true);btn.setText("🌐 Online-এ খোঁজো (internet লাগবে)");
        box.removeAllViews();
        if(fr!=null&&!fr.isEmpty()&&!fr.equalsIgnoreCase(q)){
          if(dir==1)dictCard(box,q,fr,"online 🌐"+(fe.isEmpty()?"":"\n"+fe));
          else dictCard(box,fr,q,"online 🌐");
          dictRemember(q);
        }else{
          box.addView(tv("Online-এও পাওয়া যায়নি — internet দেখো, বা 🤖 AI দিয়ে চেষ্টা করো।",
            13.5f,MUT,false),lp(-1,-2,10));}});
    }).start();}

  // ---------- Smart Board: drawing, equations, graphs, diagrams, collab ----------
  static class SbItem{String id=UUID.randomUUID().toString(),type,text="",expr="";
    float x,y,x2,y2,width=4f;int color=0xFF111827;
    java.util.List<float[]> pts=new ArrayList<>();}
  java.util.List<SbItem> sbItems=new ArrayList<>(), sbRedo=new ArrayList<>();
  String sbMode="draw", sbRoom=""; int sbColor=0xFF111827; float sbWidth=4f;
  float sbCamX=0,sbCamY=0,sbScale=1f; boolean sbLoaded=false,sbSyncing=false;
  TextView sbStatus; Handler sbHandler=new Handler(Looper.getMainLooper());
  Runnable sbPoll;
  File sbFile(){return new File(getFilesDir(),"smartboard.json");}
  JSONObject sbToJson()throws Exception{
    JSONObject o=new JSONObject();JSONArray arr=new JSONArray();
    for(SbItem it:sbItems){JSONObject x=new JSONObject();
      x.put("id",it.id);x.put("type",it.type);x.put("text",it.text);x.put("expr",it.expr);
      x.put("x",it.x);x.put("y",it.y);x.put("x2",it.x2);x.put("y2",it.y2);
      x.put("color",it.color);x.put("width",it.width);
      JSONArray ps=new JSONArray();
      for(float[] pt:it.pts){JSONArray a=new JSONArray();
        a.put(Math.round(pt[0]*10)/10.0);a.put(Math.round(pt[1]*10)/10.0);ps.put(a);}
      x.put("pts",ps);arr.put(x);}
    o.put("items",arr);o.put("app","notekhata-smartboard");return o;}
  void sbFromJson(JSONObject o,boolean merge){
    JSONArray arr=o.optJSONArray("items");if(arr==null)return;
    java.util.Set<String> have=new java.util.HashSet<>();
    if(merge)for(SbItem it:sbItems)have.add(it.id);else sbItems.clear();
    for(int i=0;i<arr.length();i++){JSONObject x=arr.optJSONObject(i);if(x==null)continue;
      String id=x.optString("id",UUID.randomUUID().toString());
      if(merge&&have.contains(id))continue;
      SbItem it=new SbItem();it.id=id;it.type=x.optString("type","stroke");
      it.text=x.optString("text","");it.expr=x.optString("expr","");
      it.x=(float)x.optDouble("x");it.y=(float)x.optDouble("y");
      it.x2=(float)x.optDouble("x2");it.y2=(float)x.optDouble("y2");
      it.color=x.optInt("color",0xFF111827);it.width=(float)x.optDouble("width",4);
      JSONArray ps=x.optJSONArray("pts");
      if(ps!=null)for(int j=0;j<ps.length();j++){JSONArray pt=ps.optJSONArray(j);
        if(pt!=null)it.pts.add(new float[]{(float)pt.optDouble(0),(float)pt.optDouble(1)});}
      sbItems.add(it);}}
  void sbLoad(){if(sbLoaded)return;sbLoaded=true;
    try{File f=sbFile();if(f.exists())
      sbFromJson(new JSONObject(readAll(new FileInputStream(f))),false);}catch(Exception e){}}
  void sbSave(){
    new Thread(()->{try{String data=sbToJson().toString();
      File tmp=new File(getFilesDir(),"smartboard.json.tmp");
      FileOutputStream out=new FileOutputStream(tmp);
      out.write(data.getBytes("UTF-8"));out.flush();out.getFD().sync();out.close();
      if(!tmp.renameTo(sbFile())){FileOutputStream o2=new FileOutputStream(sbFile());
        o2.write(data.getBytes("UTF-8"));o2.close();tmp.delete();}
    }catch(Exception e){}}).start();
    if(!sbRoom.isEmpty())sbPush();}
  void sbChanged(){sbRedo.clear();sbSave();}
  String prettyEq(String e){
    return e.replace("sqrt","√").replace("pi","π").replace("*","×").replace("/","÷")
      .replace("^2","²").replace("^3","³").replace("!=","≠").replace("<=","≤")
      .replace(">=","≥").replace("->","→").replace("theta","θ").replace("alpha","α")
      .replace("beta","β").replace("delta","Δ").replace("lambda","λ");}
  class SmartBoardView extends View{
    ScaleGestureDetector sgd;SbItem cur=null,drag=null;
    float lastX,lastY,downX,downY,dragDx,dragDy;boolean moved=false;
    SmartBoardView(Context c){super(c);setBackgroundColor(0xFFFFFFFF);
      sgd=new ScaleGestureDetector(c,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
        public boolean onScale(ScaleGestureDetector d){
          float ns=Math.max(0.2f,Math.min(8f,sbScale*d.getScaleFactor()));
          float wx=(d.getFocusX()-sbCamX)/sbScale,wy=(d.getFocusY()-sbCamY)/sbScale;
          sbScale=ns;sbCamX=d.getFocusX()-wx*sbScale;sbCamY=d.getFocusY()-wy*sbScale;
          invalidate();return true;}});}
    float wx(float sx){return (sx-sbCamX)/sbScale;}
    float wy(float sy){return (sy-sbCamY)/sbScale;}
    float sx(float x){return x*sbScale+sbCamX;}
    float sy(float y){return y*sbScale+sbCamY;}
    protected void onDraw(Canvas cv){super.onDraw(cv);
      Paint grid=new Paint();grid.setColor(0xFFE8EDF7);grid.setStrokeWidth(1);
      float step=40;while(step*sbScale<24)step*=2;while(step*sbScale>96)step/=2;
      for(float gx=(float)Math.floor(wx(0)/step)*step;gx<=wx(getWidth());gx+=step)
        cv.drawLine(sx(gx),0,sx(gx),getHeight(),grid);
      for(float gy=(float)Math.floor(wy(0)/step)*step;gy<=wy(getHeight());gy+=step)
        cv.drawLine(0,sy(gy),getWidth(),sy(gy),grid);
      for(SbItem it:sbItems)drawItem(cv,it);
      if(cur!=null)drawItem(cv,cur);}
    void drawItem(Canvas cv,SbItem it){
      Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
      p.setColor(it.color);p.setStyle(Paint.Style.STROKE);
      p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
      p.setStrokeWidth(Math.max(1f,it.width*sbScale));
      float x1=sx(Math.min(it.x,it.x2)),y1=sy(Math.min(it.y,it.y2));
      float x2=sx(Math.max(it.x,it.x2)),y2=sy(Math.max(it.y,it.y2));
      switch(it.type){
        case "stroke":{
          if(it.pts.size()==1)cv.drawPoint(sx(it.pts.get(0)[0]),sy(it.pts.get(0)[1]),p);
          else if(it.pts.size()>1){Path path=new Path();
            path.moveTo(sx(it.pts.get(0)[0]),sy(it.pts.get(0)[1]));
            for(int i=1;i<it.pts.size();i++)path.lineTo(sx(it.pts.get(i)[0]),sy(it.pts.get(i)[1]));
            cv.drawPath(path,p);}break;}
        case "line":cv.drawLine(sx(it.x),sy(it.y),sx(it.x2),sy(it.y2),p);break;
        case "arrow":{cv.drawLine(sx(it.x),sy(it.y),sx(it.x2),sy(it.y2),p);
          double ang=Math.atan2(sy(it.y2)-sy(it.y),sx(it.x2)-sx(it.x));
          float ah=14*sbScale+6;
          cv.drawLine(sx(it.x2),sy(it.y2),
            sx(it.x2)-(float)(Math.cos(ang-0.45)*ah),sy(it.y2)-(float)(Math.sin(ang-0.45)*ah),p);
          cv.drawLine(sx(it.x2),sy(it.y2),
            sx(it.x2)-(float)(Math.cos(ang+0.45)*ah),sy(it.y2)-(float)(Math.sin(ang+0.45)*ah),p);
          break;}
        case "rect":{Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);
          fill.setColor(it.color);fill.setAlpha(28);fill.setStyle(Paint.Style.FILL);
          RectF r=new RectF(x1,y1,x2,y2);cv.drawRoundRect(r,14*sbScale,14*sbScale,fill);
          cv.drawRoundRect(r,14*sbScale,14*sbScale,p);
          drawLabel(cv,it,(x1+x2)/2,(y1+y2)/2,Math.max(20,(x2-x1)-16));break;}
        case "circle":{Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);
          fill.setColor(it.color);fill.setAlpha(28);fill.setStyle(Paint.Style.FILL);
          RectF r=new RectF(x1,y1,x2,y2);cv.drawOval(r,fill);cv.drawOval(r,p);
          drawLabel(cv,it,(x1+x2)/2,(y1+y2)/2,Math.max(20,(x2-x1)-20));break;}
        case "triangle":{Path path=new Path();
          path.moveTo((x1+x2)/2,y1);path.lineTo(x2,y2);path.lineTo(x1,y2);path.close();
          Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);
          fill.setColor(it.color);fill.setAlpha(28);fill.setStyle(Paint.Style.FILL);
          cv.drawPath(path,fill);cv.drawPath(path,p);
          drawLabel(cv,it,(x1+x2)/2,(y1+2*y2)/3,Math.max(20,(x2-x1)-30));break;}
        case "text":case "equation":{
          Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setColor(it.color);
          tp.setTextSize((it.type.equals("equation")?24:20)*sbScale);
          if(it.type.equals("equation"))tp.setTypeface(Typeface.DEFAULT_BOLD);
          String[] lines=it.text.split("\n");
          for(int i=0;i<lines.length;i++)
            cv.drawText(lines[i],sx(it.x),sy(it.y)+i*26*sbScale,tp);
          break;}
        case "sticky":{Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);
          fill.setColor(0xFFFFF3C4);fill.setStyle(Paint.Style.FILL);
          RectF r=new RectF(x1,y1,x2,y2);cv.drawRoundRect(r,10,10,fill);
          Paint bd=new Paint(Paint.ANTI_ALIAS_FLAG);bd.setColor(it.color);
          bd.setStyle(Paint.Style.STROKE);bd.setStrokeWidth(2);
          cv.drawRoundRect(r,10,10,bd);
          drawLabel(cv,it,(x1+x2)/2,(y1+y2)/2,Math.max(30,(x2-x1)-18));break;}
        case "poll":{Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);
          fill.setColor(0xFFF5F7FF);fill.setStyle(Paint.Style.FILL);
          RectF r=new RectF(x1,y1,x2,y2);cv.drawRoundRect(r,14,14,fill);
          cv.drawRoundRect(r,14,14,p);
          String[] parts=it.text.split("\\|");
          Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setColor(0xFF111827);
          tp.setTypeface(Typeface.DEFAULT_BOLD);tp.setTextSize(16*sbScale+3);
          if(parts.length>0)cv.drawText("📊 "+parts[0],x1+14,y1+28,tp);
          int total=0;int[] counts=new int[Math.max(0,parts.length-1)];
          for(int i=1;i<parts.length;i++){String[] oc=parts[i].split(":");
            try{counts[i-1]=Integer.parseInt(oc.length>1?oc[1]:"0");}catch(Exception e){}
            total+=counts[i-1];}
          for(int i=1;i<parts.length;i++){String[] oc=parts[i].split(":");
            float by=y1+44+(i-1)*42*sbScale;
            Paint bar=new Paint(Paint.ANTI_ALIAS_FLAG);bar.setColor(it.color);
            bar.setAlpha(70);bar.setStyle(Paint.Style.FILL);
            float bw=total==0?0:(x2-x1-28)*counts[i-1]/total;
            cv.drawRoundRect(new RectF(x1+14,by,x1+14+Math.max(4,bw),by+26*sbScale),8,8,bar);
            tp.setTextSize(14*sbScale+2);
            cv.drawText((oc.length>0?oc[0]:"")+"  "+counts[i-1],x1+20,by+19*sbScale,tp);}
          break;}
        case "check":{Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);
          fill.setColor(0xFFF0FDF6);fill.setStyle(Paint.Style.FILL);
          RectF r=new RectF(x1,y1,x2,y2);cv.drawRoundRect(r,14,14,fill);
          cv.drawRoundRect(r,14,14,p);
          Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setColor(0xFF111827);
          tp.setTextSize(16*sbScale+3);
          String[] lines=it.text.split("\n");
          for(int i=0;i<lines.length;i++)
            cv.drawText(lines[i],x1+16,y1+34+i*38*sbScale,tp);
          break;}
        case "dice":{Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);
          fill.setColor(0xFFFFFFFF);fill.setStyle(Paint.Style.FILL);
          RectF r=new RectF(x1,y1,x2,y2);cv.drawRoundRect(r,18,18,fill);
          cv.drawRoundRect(r,18,18,p);
          Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setColor(it.color);
          tp.setTextAlign(Paint.Align.CENTER);tp.setTypeface(Typeface.DEFAULT_BOLD);
          tp.setTextSize((y2-y1)*0.55f);
          cv.drawText(it.text.isEmpty()?"🎲":it.text,(x1+x2)/2,(y1+y2)/2+(y2-y1)*0.19f,tp);
          break;}
        case "timer":{Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);
          fill.setColor(0xFFECFEFF);fill.setStyle(Paint.Style.FILL);
          RectF r=new RectF(x1,y1,x2,y2);cv.drawRoundRect(r,16,16,fill);
          cv.drawRoundRect(r,16,16,p);
          long end=0;try{end=Long.parseLong(it.expr);}catch(Exception e){}
          long left=end-System.currentTimeMillis();
          String label=left>0?String.format(Locale.ENGLISH,"⏱️ %d:%02d",left/60000,(left/1000)%60)
            :(end>0?"✅ শেষ":"⏱️ 5:00");
          Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setColor(0xFF0F766E);
          tp.setTextAlign(Paint.Align.CENTER);tp.setTypeface(Typeface.DEFAULT_BOLD);
          tp.setTextSize(30*sbScale+6);
          cv.drawText(label,(x1+x2)/2,(y1+y2)/2+12,tp);
          if(left>0)postInvalidateDelayed(500);
          break;}
        case "counter":{Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);
          fill.setColor(0xFFEFF6FF);fill.setStyle(Paint.Style.FILL);
          RectF r=new RectF(x1,y1,x2,y2);cv.drawRoundRect(r,16,16,fill);
          cv.drawRoundRect(r,16,16,p);
          Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setColor(it.color);
          tp.setTextAlign(Paint.Align.CENTER);tp.setTypeface(Typeface.DEFAULT_BOLD);
          tp.setTextSize(34*sbScale+6);
          cv.drawText("🔢 "+it.text,(x1+x2)/2,(y1+y2)/2+13,tp);
          break;}
        case "graph":drawGraph(cv,it,x1,y1,x2,y2);break;
      }}
    void drawLabel(Canvas cv,SbItem it,float cx,float cy,float maxW){
      if(it.text==null||it.text.isEmpty())return;
      Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setColor(0xFF111827);
      tp.setTextAlign(Paint.Align.CENTER);tp.setTypeface(Typeface.DEFAULT_BOLD);
      float size=16*sbScale;tp.setTextSize(size);
      String[] words=it.text.split("\\s+");
      java.util.List<String> lines=new ArrayList<>();String curLine="";
      for(String w:words){String t=curLine.isEmpty()?w:curLine+" "+w;
        if(tp.measureText(t)>maxW&&!curLine.isEmpty()){lines.add(curLine);curLine=w;}
        else curLine=t;}
      if(!curLine.isEmpty())lines.add(curLine);
      float startY=cy-(lines.size()-1)*size*0.62f+size*0.35f;
      for(int i=0;i<lines.size();i++)cv.drawText(lines.get(i),cx,startY+i*size*1.25f,tp);}
    void drawGraph(Canvas cv,SbItem it,float x1,float y1,float x2,float y2){
      Paint box=new Paint(Paint.ANTI_ALIAS_FLAG);box.setColor(0xFF111827);
      box.setStyle(Paint.Style.STROKE);box.setStrokeWidth(1.6f);
      Paint fill=new Paint();fill.setColor(0xFFFBFCFE);fill.setStyle(Paint.Style.FILL);
      cv.drawRect(x1,y1,x2,y2,fill);cv.drawRect(x1,y1,x2,y2,box);
      float cx=(x1+x2)/2,cy=(y1+y2)/2,unit=Math.min(x2-x1,y2-y1)/12f;
      if(unit<=0)return;
      Paint grid=new Paint();grid.setColor(0xFFE3E8F2);grid.setStrokeWidth(1);
      for(float gx=cx;gx<x2;gx+=unit)cv.drawLine(gx,y1,gx,y2,grid);
      for(float gx=cx;gx>x1;gx-=unit)cv.drawLine(gx,y1,gx,y2,grid);
      for(float gy=cy;gy<y2;gy+=unit)cv.drawLine(x1,gy,x2,gy,grid);
      for(float gy=cy;gy>y1;gy-=unit)cv.drawLine(x1,gy,x2,gy,grid);
      Paint axis=new Paint(Paint.ANTI_ALIAS_FLAG);axis.setColor(0xFF111827);
      axis.setStrokeWidth(2);cv.drawLine(x1,cy,x2,cy,axis);cv.drawLine(cx,y1,cx,y2,axis);
      Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setColor(it.color);
      tp.setTextSize(15*sbScale+4);tp.setTypeface(Typeface.DEFAULT_BOLD);
      cv.drawText("y = "+prettyEq(it.expr),x1+10,y1+22,tp);
      tp.setColor(0xFF6B7280);tp.setTextSize(11);
      cv.drawText("x",x2-14,cy-6,tp);cv.drawText("y",cx+6,y1+14,tp);
      Paint curve=new Paint(Paint.ANTI_ALIAS_FLAG);curve.setColor(it.color);
      curve.setStyle(Paint.Style.STROKE);curve.setStrokeWidth(3);
      curve.setStrokeCap(Paint.Cap.ROUND);
      cv.save();cv.clipRect(x1,y1,x2,y2);
      Path path=new Path();boolean started=false;
      Double oldX=calcVars.get("x");
      for(float px=x1;px<=x2;px+=3){
        double xv=(px-cx)/unit;calcVars.put("x",xv);
        try{double yv=evalExpr(it.expr.replace("X","x"));
          float py=(float)(cy-yv*unit);
          if(py<y1-400||py>y2+400){started=false;continue;}
          if(!started){path.moveTo(px,py);started=true;}else path.lineTo(px,py);
        }catch(Exception e){started=false;}}
      if(oldX==null)calcVars.remove("x");else calcVars.put("x",oldX);
      cv.drawPath(path,curve);cv.restore();}
    SbItem hit(float x,float y){
      for(int i=sbItems.size()-1;i>=0;i--){SbItem it=sbItems.get(i);
        if(it.type.equals("stroke")){
          for(float[] pt:it.pts)if(Math.hypot(pt[0]-x,pt[1]-y)<16/sbScale)return it;}
        else if(it.type.equals("text")||it.type.equals("equation")){
          if(x>=it.x-8&&x<=it.x+Math.max(90,it.text.length()*13)&&y>=it.y-30&&y<=it.y+16)return it;}
        else{
          float minX=Math.min(it.x,it.x2)-8,maxX=Math.max(it.x,it.x2)+8;
          float minY=Math.min(it.y,it.y2)-8,maxY=Math.max(it.y,it.y2)+8;
          if(x>=minX&&x<=maxX&&y>=minY&&y<=maxY)return it;}}
      return null;}
    public boolean onTouchEvent(MotionEvent ev){
      sgd.onTouchEvent(ev);int a=ev.getActionMasked();
      if(ev.getPointerCount()>1){
        if(a==MotionEvent.ACTION_MOVE){
          float cx=(ev.getX(0)+ev.getX(1))/2,cy=(ev.getY(0)+ev.getY(1))/2;
          if(lastX!=0||lastY!=0){sbCamX+=cx-lastX;sbCamY+=cy-lastY;}
          lastX=cx;lastY=cy;invalidate();}
        if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL)lastX=lastY=0;
        cur=null;drag=null;moved=true;return true;}
      float x=ev.getX(),y=ev.getY(),X=wx(x),Y=wy(y);
      if(a==MotionEvent.ACTION_DOWN){downX=x;downY=y;lastX=x;lastY=y;moved=false;
        if(sbMode.equals("draw")){cur=new SbItem();cur.type="stroke";
          cur.color=sbColor;cur.width=sbWidth;cur.x=X;cur.y=Y;
          cur.pts.add(new float[]{X,Y});}
        else if(sbMode.equals("line")||sbMode.equals("arrow")||sbMode.equals("rect")
            ||sbMode.equals("circle")||sbMode.equals("triangle")){
          cur=new SbItem();cur.type=sbMode;cur.color=sbColor;cur.width=sbWidth;
          cur.x=X;cur.y=Y;cur.x2=X;cur.y2=Y;}
        else if(sbMode.equals("move")){drag=hit(X,Y);
          if(drag!=null){dragDx=X-drag.x;dragDy=Y-drag.y;}}
        else if(sbMode.equals("erase")){SbItem h=hit(X,Y);
          if(h!=null){sbItems.remove(h);sbChanged();invalidate();}}
        return true;}
      if(a==MotionEvent.ACTION_MOVE){
        if(Math.abs(x-downX)>dp(4)||Math.abs(y-downY)>dp(4))moved=true;
        if(sbMode.equals("pan")){sbCamX+=x-lastX;sbCamY+=y-lastY;}
        else if(cur!=null&&cur.type.equals("stroke")){
          float[] last=cur.pts.get(cur.pts.size()-1);
          if(Math.hypot(X-last[0],Y-last[1])>1.2f/sbScale+0.4f)cur.pts.add(new float[]{X,Y});}
        else if(cur!=null){cur.x2=X;cur.y2=Y;}
        else if(drag!=null){
          float nx=X-dragDx,ny=Y-dragDy,dx=nx-drag.x,dy=ny-drag.y;
          drag.x=nx;drag.y=ny;drag.x2+=dx;drag.y2+=dy;
          for(float[] pt:drag.pts){pt[0]+=dx;pt[1]+=dy;}}
        lastX=x;lastY=y;invalidate();return true;}
      if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL){
        if(cur!=null){
          boolean tiny=!cur.type.equals("stroke")
            &&Math.abs(cur.x2-cur.x)<8&&Math.abs(cur.y2-cur.y)<8;
          if(tiny&&(cur.type.equals("rect")||cur.type.equals("circle")||cur.type.equals("triangle"))){
            cur.x2=cur.x+150;cur.y2=cur.y+90;}
          if(!tiny||cur.type.equals("rect")||cur.type.equals("circle")||cur.type.equals("triangle")){
            sbItems.add(cur);
            if(cur.type.equals("rect")||cur.type.equals("circle")||cur.type.equals("triangle"))
              sbAskLabel(cur);
          }
          cur=null;sbChanged();}
        else if(drag!=null){SbItem tapped=drag;drag=null;
          if(!moved&&sbMode.equals("move")){
            if(tapped.type.equals("counter")){
              String[] opts={"+1","−1","0 করো"};
              new AlertDialog.Builder(MainActivity.this).setTitle("🔢 Counter: "+tapped.text)
                .setItems(opts,(dd,ww)->{int n=0;
                  try{n=Integer.parseInt(tapped.text);}catch(Exception e){}
                  tapped.text=String.valueOf(ww==0?n+1:ww==1?n-1:0);
                  sbChanged();showSmartBoard();}).show();}
            else sbInteract(tapped);}
          else sbChanged();}
        else if(!moved&&(sbMode.equals("text")||sbMode.equals("equation")))
          sbAskText(X,Y,sbMode.equals("equation"));
        else if(!moved&&sbMode.equals("label")){SbItem h=hit(X,Y);
          if(h!=null)sbAskLabel(h);else toast("আকৃতিটার উপর চাপ দাও");}
        invalidate();return true;}
      return true;}
  }
  void sbAskLabel(SbItem it){
    EditText e=inputField("নাম/লেখা — যেমন: শুরু");e.setText(it.text);
    new AlertDialog.Builder(this).setTitle("🏷️ লেখা বসাও").setView(e)
      .setPositiveButton("বসাও",(d,w)->{it.text=e.getText().toString().trim();
        sbChanged();showSmartBoard();})
      .setNegativeButton("বাদ",null).show();}
  void sbAskText(float x,float y,boolean equation){
    EditText e=inputField(equation?"সমীকরণ — যেমন: x^2+2x+1=0 / sin(30)":"লেখা বসাও…");
    new AlertDialog.Builder(this)
      .setTitle(equation?"∑ Equation":"🔤 লেখা").setView(e)
      .setPositiveButton("বসাও",(d,w)->{String t=e.getText().toString().trim();
        if(t.isEmpty())return;SbItem it=new SbItem();
        it.type=equation?"equation":"text";it.x=x;it.y=y;it.color=sbColor;
        if(equation){it.expr=t;String shown=prettyEq(t);
          try{double v=evalExpr(autoClose(t.replace("=","-(")+")"));
            shown=shown+"\n= "+fmtCalc(v);}catch(Exception ex){
            try{double v=evalExpr(autoClose(t));shown=shown+" = "+fmtCalc(v);}
            catch(Exception ignored){}}
          it.text=shown;}
        else it.text=t;
        sbItems.add(it);sbChanged();showSmartBoard();})
      .setNegativeButton("বাদ",null).show();}
  void sbAskGraph(){
    EditText e=inputField("f(x) — যেমন: x^2 / sin(x) / 2x+1");
    new AlertDialog.Builder(this).setTitle("📈 Graph: y = f(x)").setView(e)
      .setPositiveButton("আঁকো",(d,w)->{String t=e.getText().toString().trim();
        if(t.isEmpty())return;
        try{calcVars.put("x",1.0);evalExpr(t.replace("X","x"));}
        catch(Exception ex){toast("সমীকরণটা বোঝা গেল না — যেমন x^2 লিখো");return;}
        SbItem it=new SbItem();it.type="graph";it.expr=t;it.color=sbColor;
        it.x=40-sbCamX/sbScale;it.y=40-sbCamY/sbScale;
        it.x2=it.x+340;it.y2=it.y+260;
        sbItems.add(it);sbChanged();showSmartBoard();})
      .setNegativeButton("বাদ",null).show();}
  SbItem sbShape(String type,float x,float y,float w,float h,String label,int color){
    SbItem it=new SbItem();it.type=type;it.x=x;it.y=y;it.x2=x+w;it.y2=y+h;
    it.text=label;it.color=color;it.width=3.5f;sbItems.add(it);return it;}
  void sbArrow(float x1,float y1,float x2,float y2){
    SbItem it=new SbItem();it.type="arrow";it.x=x1;it.y=y1;it.x2=x2;it.y2=y2;
    it.color=0xFF111827;it.width=3f;sbItems.add(it);}
  void sbDiagramTemplate(){
    String[] names={"🔀 Flowchart (ধাপে ধাপে)","🧠 Mind Map","🔄 Cycle","⭕ Venn Diagram",
      "📊 তুলনার ছক (Table)","🌳 গাছের মতো ভাগ (Tree)"};
    new AlertDialog.Builder(this).setTitle("📐 Diagram বেছে নাও").setItems(names,(d,w)->{
      float ox=60-sbCamX/sbScale,oy=60-sbCamY/sbScale;
      int[] pal={0xFF4F46E5,0xFF0D9488,0xFFD97706,0xFFDC2626,0xFF7C3AED};
      if(w==0){String[] steps={"শুরু","তথ্য নাও","হিসাব করো","সিদ্ধান্ত","শেষ"};
        for(int i=0;i<steps.length;i++){
          sbShape(i==0||i==steps.length-1?"circle":"rect",ox,oy+i*105,190,72,steps[i],pal[i%pal.length]);
          if(i>0)sbArrow(ox+95,oy+(i-1)*105+72,ox+95,oy+i*105);}}
      else if(w==1){sbShape("circle",ox+170,oy+170,170,110,"মূল বিষয়",pal[0]);
        String[] branches={"ধারণা ১","ধারণা ২","ধারণা ৩","ধারণা ৪"};
        float[][] pts={{ox,oy},{ox+360,oy},{ox,oy+340},{ox+360,oy+340}};
        for(int i=0;i<4;i++){sbShape("rect",pts[i][0],pts[i][1],160,70,branches[i],pal[(i+1)%pal.length]);
          sbArrow(ox+255,oy+225,pts[i][0]+80,pts[i][1]+35);}}
      else if(w==2){String[] steps={"পরিকল্পনা","কাজ","যাচাই","উন্নতি"};
        float[][] pts={{ox+150,oy},{ox+320,oy+170},{ox+150,oy+340},{ox-20,oy+170}};
        for(int i=0;i<4;i++)sbShape("circle",pts[i][0],pts[i][1],150,80,steps[i],pal[i]);
        for(int i=0;i<4;i++){float[] a=pts[i],b=pts[(i+1)%4];
          sbArrow(a[0]+75,a[1]+40,b[0]+75,b[1]+40);}}
      else if(w==3){sbShape("circle",ox,oy+40,280,280,"দল A",pal[0]);
        sbShape("circle",ox+190,oy+40,280,280,"দল B",pal[3]);
        SbItem t=new SbItem();t.type="text";t.x=ox+205;t.y=oy+190;
        t.text="দুইটাই";t.color=0xFF111827;sbItems.add(t);}
      else if(w==4){String[][] cells={{"বিষয়","A","B"},{"সংজ্ঞা","",""},{"উদাহরণ","",""},{"পার্থক্য","",""}};
        for(int r=0;r<4;r++)for(int c=0;c<3;c++)
          sbShape("rect",ox+c*150,oy+r*64,150,64,cells[r][c],r==0?pal[0]:0xFF64748B);}
      else{sbShape("rect",ox+170,oy,180,70,"মূল",pal[0]);
        String[] kids={"ভাগ ১","ভাগ ২","ভাগ ৩"};
        for(int i=0;i<3;i++){float kx=ox+i*190;
          sbShape("rect",kx,oy+170,160,70,kids[i],pal[(i+1)%pal.length]);
          sbArrow(ox+260,oy+70,kx+80,oy+170);
          sbShape("rect",kx,oy+320,160,60,"উদাহরণ",0xFF64748B);
          sbArrow(kx+80,oy+240,kx+80,oy+320);}}
      sbChanged();showSmartBoard();
      toast("Diagram বসেছে — 🏷️ mode-এ চাপ দিয়ে নাম বদলাও");}).show();}
  // AI Diagram Maker: describe it, AI returns nodes/edges JSON, board draws it.
  // No key / AI fails -> offline flowchart from the description's own steps.
  void sbAiDiagram(){
    EditText e=inputField("বর্ণনা দাও — যেমন: পানিচক্রের ধাপগুলো / photosynthesis কীভাবে হয়");
    e.setMinLines(2);
    new AlertDialog.Builder(this).setTitle("🤖 AI Diagram Maker").setView(e)
      .setMessage(aiKey().isEmpty()
        ?"Gemini key বসানো নেই — তবু বর্ণনার ধাপ দিয়ে offline flowchart বানিয়ে দেব।"
        :"বর্ণনা থেকে AI diagram বানিয়ে বোর্ডে বসাবে।")
      .setPositiveButton("বানাও",(d,w)->{String desc=e.getText().toString().trim();
        if(desc.isEmpty()){toast("আগে বর্ণনা দাও");return;}
        if(aiKey().isEmpty()){sbOfflineDiagram(desc);return;}
        toast("🤖 AI diagram বানাচ্ছে…");
        new Thread(()->{String json=sbAiDiagramJson(desc);
          runOnUiThread(()->{
            if(json!=null&&sbPlaceAiDiagram(desc,json))toast("🤖 AI Diagram তৈরি ✓");
            else{sbOfflineDiagram(desc);
              toast("AI থেকে হয়নি — offline ছক বানিয়ে দিলাম");}});}).start();})
      .setNegativeButton("বাদ",null).show();}
  String sbAiDiagramJson(String desc){
    try{String key=aiKey();if(key.isEmpty())return null;
      JSONObject payload=new JSONObject();
      JSONObject c=new JSONObject();c.put("role","user");
      c.put("parts",new JSONArray().put(new JSONObject().put("text",
        "Make a simple diagram for a Bangladeshi student about: "+desc
        +"\nReply ONLY with JSON, no markdown: {\"title\":\"...\",\"nodes\":[{\"id\":\"1\",\"label\":\"short label\"}],"
        +"\"edges\":[{\"from\":\"1\",\"to\":\"2\",\"label\":\"\"}]}"
        +"\nMax 10 nodes. Labels short, in the same language as the description.")));
      payload.put("contents",new JSONArray().put(c));
      JSONObject gen=new JSONObject();gen.put("temperature",0.4);
      gen.put("maxOutputTokens",900);payload.put("generationConfig",gen);
      for(String model:aiCandidates(key,aiModel())){
        try{URL url=new URL("https://generativelanguage.googleapis.com/v1beta/models/"
            +model+":generateContent");
          HttpURLConnection con=(HttpURLConnection)url.openConnection();
          con.setRequestMethod("POST");con.setConnectTimeout(8000);con.setReadTimeout(30000);
          con.setDoOutput(true);con.setRequestProperty("Content-Type","application/json");
          con.setRequestProperty("x-goog-api-key",key);
          OutputStream os=con.getOutputStream();
          os.write(payload.toString().getBytes("UTF-8"));os.close();
          int code=con.getResponseCode();
          InputStream in=code>=200&&code<300?con.getInputStream():con.getErrorStream();
          String resp=in!=null?readAll(in):"";
          if(code<200||code>=300)continue;
          JSONArray cand=new JSONObject(resp).optJSONArray("candidates");
          if(cand==null||cand.length()==0)continue;
          JSONObject cont=cand.getJSONObject(0).optJSONObject("content");
          JSONArray parts=cont!=null?cont.optJSONArray("parts"):null;
          StringBuilder sb=new StringBuilder();
          if(parts!=null)for(int i=0;i<parts.length();i++)
            sb.append(parts.getJSONObject(i).optString("text"));
          String txt=sb.toString();
          int a=txt.indexOf('{'),b=txt.lastIndexOf('}');
          if(a>=0&&b>a)return txt.substring(a,b+1);
        }catch(Exception ignored){}}
    }catch(Exception e){}
    return null;}
  boolean sbPlaceAiDiagram(String desc,String json){
    try{JSONObject o=new JSONObject(json);
      JSONArray nodes=o.optJSONArray("nodes"),edges=o.optJSONArray("edges");
      if(nodes==null||nodes.length()==0)return false;
      java.util.Map<String,Integer> level=new LinkedHashMap<>();
      java.util.List<String[]> ns=new ArrayList<>();
      for(int i=0;i<Math.min(12,nodes.length());i++){JSONObject n=nodes.getJSONObject(i);
        ns.add(new String[]{n.optString("id",String.valueOf(i+1)),n.optString("label","")});
        level.put(ns.get(i)[0],0);}
      java.util.List<String[]> es=new ArrayList<>();
      if(edges!=null)for(int i=0;i<edges.length();i++){JSONObject e=edges.getJSONObject(i);
        es.add(new String[]{e.optString("from"),e.optString("to"),e.optString("label","")});}
      for(int pass=0;pass<ns.size();pass++)
        for(String[] e:es)if(level.containsKey(e[0])&&level.containsKey(e[1]))
          level.put(e[1],Math.max(level.get(e[1]),level.get(e[0])+1));
      java.util.Map<Integer,Integer> perLevel=new HashMap<>();
      java.util.Map<String,float[]> at=new HashMap<>();
      float ox=60-sbCamX/sbScale,oy=70-sbCamY/sbScale;
      int[] pal={0xFF4F46E5,0xFF0D9488,0xFFD97706,0xFFDC2626,0xFF7C3AED,0xFF2563EB};
      String title=o.optString("title",desc);
      SbItem tt=new SbItem();tt.type="text";tt.x=ox;tt.y=oy-24;
      tt.text="🤖 "+title;tt.color=0xFF111827;sbItems.add(tt);
      for(String[] n:ns){int lv=level.get(n[0]);
        int col=perLevel.containsKey(lv)?perLevel.get(lv):0;perLevel.put(lv,col+1);
        float x=ox+col*215,y=oy+lv*125;
        at.put(n[0],new float[]{x,y});
        sbShape(lv==0?"circle":"rect",x,y,185,76,n[1],pal[lv%pal.length]);}
      for(String[] e:es){float[] a=at.get(e[0]),b=at.get(e[1]);
        if(a==null||b==null)continue;
        sbArrow(a[0]+92,a[1]+76,b[0]+92,b[1]);
        if(!e[2].isEmpty()){SbItem lt=new SbItem();lt.type="text";
          lt.x=(a[0]+b[0])/2+100;lt.y=(a[1]+b[1])/2+44;lt.text=e[2];
          lt.color=0xFF475569;sbItems.add(lt);}}
      sbChanged();showSmartBoard();return true;
    }catch(Exception e){return false;}}
  void sbOfflineDiagram(String desc){
    String[] parts=desc.split("->|→|;|।|\\n|,");
    java.util.List<String> steps=new ArrayList<>();
    for(String p:parts){String t=p.trim();if(t.length()>1)steps.add(t);}
    if(steps.size()<2){steps.clear();
      steps.add(desc);steps.add("কীভাবে হয়");steps.add("উদাহরণ");steps.add("মনে রাখো");}
    float ox=60-sbCamX/sbScale,oy=70-sbCamY/sbScale;
    int[] pal={0xFF4F46E5,0xFF0D9488,0xFFD97706,0xFFDC2626,0xFF7C3AED};
    for(int i=0;i<Math.min(10,steps.size());i++){
      String label=steps.get(i);
      if(label.length()>42)label=label.substring(0,42)+"…";
      sbShape(i==0?"circle":"rect",ox,oy+i*118,240,80,label,pal[i%pal.length]);
      if(i>0)sbArrow(ox+120,oy+(i-1)*118+80,ox+120,oy+i*118);}
    sbChanged();showSmartBoard();}
  // Collaborative board: room code, push on change, poll-merge others' items.
  String sbRoomUrl(String code)throws Exception{return fbUrl("board-"+code);}
  void sbPush(){
    if(sbRoom.isEmpty()||sbSyncing)return;
    final String room=sbRoom;
    new Thread(()->{try{JSONObject rec=new JSONObject();
      rec.put("m",sbToJson().toString());rec.put("ts",System.currentTimeMillis());
      http(sbRoomUrl(room),"PUT",rec.toString());
      runOnUiThread(()->sbStatusText("🟢 Room "+room+" • sync হয়েছে"));
    }catch(Exception e){runOnUiThread(()->sbStatusText("🟠 Room "+room+" • sync হয়নি, আবার হবে"));}}).start();}
  void sbPull(){
    if(sbRoom.isEmpty())return;final String room=sbRoom;
    new Thread(()->{try{String r=http(sbRoomUrl(room),"GET",null);
      if(r==null||r.equals("null"))return;
      JSONObject rec=new JSONObject(r);
      JSONObject board=new JSONObject(rec.optString("m","{}"));
      int before=sbItems.size();
      runOnUiThread(()->{sbFromJson(board,true);
        if(sbItems.size()!=before){sbSaveLocalOnly();showSmartBoard();
          toast("👥 অন্যের বদল এসেছে ("+(sbItems.size()-before)+"টা নতুন)");}
        sbStatusText("🟢 Room "+room+" • সবাই মিলে আঁকছো");});
    }catch(Exception e){}}).start();}
  void sbSaveLocalOnly(){
    new Thread(()->{try{String data=sbToJson().toString();
      FileOutputStream out=new FileOutputStream(sbFile());
      out.write(data.getBytes("UTF-8"));out.close();}catch(Exception e){}}).start();}
  void sbStatusText(String t){if(sbStatus!=null)sbStatus.setText(t);}
  void sbStartPolling(){
    if(sbPoll!=null)sbHandler.removeCallbacks(sbPoll);
    sbPoll=new Runnable(){public void run(){
      if(!sbRoom.isEmpty()){sbPull();sbHandler.postDelayed(this,3000);}}};
    sbHandler.postDelayed(sbPoll,3000);}
  void sbShare(){
    String[] names={sbRoom.isEmpty()?"👥 Collaborative Room বানাও":"👥 Room: "+sbRoom+" (code পাঠাও)",
      "🔑 Code দিয়ে Room-এ যোগ দাও","🔗 Board-এর code পাঠাও (একবারের)",
      "📥 Code দিয়ে Board আনো",sbRoom.isEmpty()?"":"⏹️ Room থেকে বের হও"};
    java.util.List<String> opts=new ArrayList<>();
    for(String n:names)if(!n.isEmpty())opts.add(n);
    new AlertDialog.Builder(this).setTitle("👥 Collaborative Board")
      .setMessage("Room code যাদের দেবে, তারা একই বোর্ডে আঁকতে পারবে — বদল কয়েক সেকেন্ডে সবার কাছে যাবে।")
      .setItems(opts.toArray(new String[0]),(d,w)->{
        String pick=opts.get(w);
        if(pick.startsWith("👥 Collaborative")){
          String alphabet="ABCDEFGHJKMNPQRSTUVWXYZ23456789";
          StringBuilder cb=new StringBuilder();Random rnd=new Random();
          for(int i=0;i<6;i++)cb.append(alphabet.charAt(rnd.nextInt(alphabet.length())));
          sbRoom=cb.toString();sbPush();sbStartPolling();showSmartBoard();
          sbShareCode(sbRoom);}
        else if(pick.startsWith("👥 Room:"))sbShareCode(sbRoom);
        else if(pick.startsWith("🔑")||pick.startsWith("📥")){
          boolean join=pick.startsWith("🔑");
          EditText e=inputField("৬ অক্ষরের code");
          new AlertDialog.Builder(this).setTitle(join?"Room-এ যোগ দাও":"Board আনো").setView(e)
            .setPositiveButton("ঠিক আছে",(dd,ww)->{
              String code=e.getText().toString().trim().toUpperCase(Locale.ENGLISH);
              if(code.contains(":"))code=code.substring(code.lastIndexOf(':')+1).trim();
              if(code.length()>6)code=code.substring(0,6);
              final String fc=code;
              new Thread(()->{try{String r=http(sbRoomUrl(fc),"GET",null);
                JSONObject rec=new JSONObject(r);
                JSONObject board=new JSONObject(rec.optString("m","{}"));
                runOnUiThread(()->{sbFromJson(board,true);sbSaveLocalOnly();
                  if(join){sbRoom=fc;sbStartPolling();}
                  showSmartBoard();toast(join?"👥 Room-এ যোগ দিয়েছো":"📥 Board এসেছে ✓");});
              }catch(Exception ex){runOnUiThread(()->toast("Board পাওয়া গেল না — code দেখো"));}}).start();})
            .setNegativeButton("বাদ",null).show();}
        else if(pick.startsWith("🔗")){
          String alphabet="ABCDEFGHJKMNPQRSTUVWXYZ23456789";
          StringBuilder cb=new StringBuilder();Random rnd=new Random();
          for(int i=0;i<6;i++)cb.append(alphabet.charAt(rnd.nextInt(alphabet.length())));
          final String code=cb.toString();
          new Thread(()->{try{JSONObject rec=new JSONObject();
            rec.put("m",sbToJson().toString());
            http(sbRoomUrl(code),"PUT",rec.toString());
            runOnUiThread(()->sbShareCode(code));
          }catch(Exception ex){runOnUiThread(()->toast("পাঠানো গেল না — internet দেখো"));}}).start();}
        else if(pick.startsWith("⏹️")){sbRoom="";
          if(sbPoll!=null)sbHandler.removeCallbacks(sbPoll);
          showSmartBoard();toast("Room থেকে বের হয়েছো");}
      }).show();}
  void sbShareCode(String code){
    new AlertDialog.Builder(this).setTitle("👥 Board code: "+code)
      .setMessage("বন্ধুকে এই code দাও। সে Smart Board → 👥 Share → “Code দিয়ে Room-এ যোগ দাও”-তে বসালেই একই বোর্ডে আঁকতে পারবে।")
      .setPositiveButton("পাঠাও",(d,w)->{Intent i=new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT,"🧑‍🏫 নোটখাতা Smart Board-এ একসাথে আঁকি! Room code: "+code);
        startActivity(Intent.createChooser(i,"Code পাঠাও"));})
      .setNeutralButton("কপি করো",(d,w)->{
        android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("board",code));toast("Code কপি হয়েছে ✓");})
      .setNegativeButton("বন্ধ",null).show();}
  void sbExportNote(){
    if(sbItems.isEmpty()){toast("আগে বোর্ডে কিছু আঁকো");return;}
    float minX=1e9f,minY=1e9f,maxX=-1e9f,maxY=-1e9f;
    for(SbItem it:sbItems){
      if(it.type.equals("stroke"))for(float[] pt:it.pts){
        minX=Math.min(minX,pt[0]);minY=Math.min(minY,pt[1]);
        maxX=Math.max(maxX,pt[0]);maxY=Math.max(maxY,pt[1]);}
      else{minX=Math.min(minX,Math.min(it.x,it.x2));minY=Math.min(minY,Math.min(it.y,it.y2));
        maxX=Math.max(maxX,Math.max(it.x,it.x2)+120);maxY=Math.max(maxY,Math.max(it.y,it.y2)+40);}}
    float padW=40;minX-=padW;minY-=padW;maxX+=padW;maxY+=padW;
    float w=Math.max(300,maxX-minX),h=Math.max(300,maxY-minY);
    float sc=Math.min(1600f/w,1600f/h);if(sc>2)sc=2;
    Bitmap bmp=Bitmap.createBitmap(Math.max(2,(int)(w*sc)),Math.max(2,(int)(h*sc)),
      Bitmap.Config.ARGB_8888);
    Canvas cv=new Canvas(bmp);cv.drawColor(Color.WHITE);
    float ocx=sbCamX,ocy=sbCamY,os=sbScale;
    sbScale=sc;sbCamX=-minX*sc;sbCamY=-minY*sc;
    SmartBoardView tmp=new SmartBoardView(this);
    for(SbItem it:sbItems)tmp.drawItem(cv,it);
    sbCamX=ocx;sbCamY=ocy;sbScale=os;
    try{JSONObject o=new JSONObject();o.put("id",UUID.randomUUID().toString());
      o.put("book","Smart Board");o.put("subject","বোর্ড");o.put("topic","Diagram / Graph");
      o.put("title","🧑‍🏫 Smart Board "+new SimpleDateFormat("d MMM, h:mm a",Locale.ENGLISH).format(new Date()));
      o.put("body","");o.put("tags","smartboard,diagram");o.put("img","");
      long now=System.currentTimeMillis();o.put("ts",now);o.put("createdAt",now);
      String name=writePage(o,bmp);setPages(o,Arrays.asList(name));
      notes.put(o);save();toast("নোটে সেভ হয়েছে ✓");showDetail(o);
    }catch(Exception e){toast("সেভ হয়নি");}}
  void showSmartBoard(){
    sbLoad();
    LinearLayout root=col();root.setBackgroundColor(Color.WHITE);
    LinearLayout hr=row();pad(hr,12,10,12,6);root.addView(hr);
    Button back=infTool("←","ফিরে যাও",()->{sbSave();tab=3;showHome();});
    hr.addView(back,new LinearLayout.LayoutParams(dp(48),dp(46)));
    LinearLayout ht=col();ht.setPadding(dp(10),0,0,0);
    hr.addView(ht,new LinearLayout.LayoutParams(0,-2,1));
    ht.addView(tv("🧑‍🏫 Smart Board",18,NAVY,true));
    sbStatus=tv(sbRoom.isEmpty()?"আঁকা • equation • graph • diagram • একসাথে আঁকা"
      :"🟢 Room "+sbRoom+" • সবাই মিলে আঁকছো",12,MUT,false);
    ht.addView(sbStatus);
    HorizontalScrollView hsv=new HorizontalScrollView(this);
    hsv.setHorizontalScrollBarEnabled(false);root.addView(hsv,lp(-1,dp(54),2));
    LinearLayout bar=row();pad(bar,10,4,10,4);hsv.addView(bar);
    String[][] modes={{"✏️ আঁকো","draw"},{"✋ সরাও","pan"},{"🖐️ নাড়াও","move"},
      {"➖ লাইন","line"},{"➡️ তীর","arrow"},{"⬜ বাক্স","rect"},{"⭕ বৃত্ত","circle"},
      {"🔺 ত্রিভুজ","triangle"},{"🔤 লেখা","text"},{"🏷️ নাম","label"},{"🧽 মুছো","erase"}};
    for(String[] m:modes){final String md=m[1];
      Button b=btn(m[0],sbMode.equals(md)?PURPLE:Color.WHITE,sbMode.equals(md)?Color.WHITE:NAVY);
      b.setTextSize(12.5f);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,dp(44));
      bp.rightMargin=dp(6);bar.addView(b,bp);
      b.setOnClickListener(v->{sbMode=md;showSmartBoard();});}
    Object[][] acts={
      {"∑ Equation",(Runnable)()->sbAskText(60-sbCamX/sbScale,90-sbCamY/sbScale,true)},
      {"📈 Graph",(Runnable)this::sbAskGraph},
      {"📐 Diagram",(Runnable)this::sbDiagramTemplate},
      {"🤖 AI Diagram",(Runnable)this::sbAiDiagram},
      {"🎮 Interactive",(Runnable)this::sbInteractiveMenu},
      {"✍️ Math চেনো",(Runnable)this::showMathRecognition},
      {"👥 Share / Room",(Runnable)this::sbShare},
      {"↩️",(Runnable)()->{if(!sbItems.isEmpty()){
        sbRedo.add(sbItems.remove(sbItems.size()-1));sbSave();showSmartBoard();}
        else toast("Undo করার কিছু নেই");}},
      {"↪️",(Runnable)()->{if(!sbRedo.isEmpty()){
        sbItems.add(sbRedo.remove(sbRedo.size()-1));sbSave();showSmartBoard();}
        else toast("Redo করার কিছু নেই");}},
      {"💾 নোটে সেভ",(Runnable)this::sbExportNote},
      {"🎯 কেন্দ্র",(Runnable)()->{sbCamX=0;sbCamY=0;sbScale=1;showSmartBoard();}},
      {"🗑️ সব মুছো",(Runnable)()->new AlertDialog.Builder(this)
        .setTitle("বোর্ডের সব মুছবে?")
        .setPositiveButton("মুছো",(d,w)->{sbItems.clear();sbRedo.clear();
          sbChanged();showSmartBoard();})
        .setNegativeButton("না",null).show()}};
    for(Object[] a:acts){Button b=infTool((String)a[0],(String)a[0],(Runnable)a[1]);
      LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,dp(44));
      bp.rightMargin=dp(6);bar.addView(b,bp);}
    int[] colors={0xFF111827,0xFF2563EB,0xFFDC2626,0xFF059669,0xFF7C3AED,0xFFF59E0B};
    String[] cnames={"কালো","নীল","লাল","সবুজ","বেগুনি","কমলা"};
    LinearLayout crow=row();pad(crow,12,2,12,6);root.addView(crow);
    for(int i=0;i<colors.length;i++){final int c=colors[i];
      TextView dot=tv(sbColor==c?"✓":"",12,Color.WHITE,true);dot.setGravity(Gravity.CENTER);
      GradientDrawable g=new GradientDrawable();g.setShape(GradientDrawable.OVAL);g.setColor(c);
      if(sbColor==c)g.setStroke(dp(3),0xFF111827);
      dot.setBackground(g);dot.setContentDescription(cnames[i]+" রং");
      LinearLayout.LayoutParams dp2=new LinearLayout.LayoutParams(dp(36),dp(36));
      dp2.rightMargin=dp(8);crow.addView(dot,dp2);
      dot.setOnClickListener(v->{sbColor=c;showSmartBoard();});}
    float[] widths={2.5f,4f,8f};String[] wnames={"চিকন","সাধারণ","মোটা"};
    for(int i=0;i<widths.length;i++){final float w=widths[i];
      Button b=btn(wnames[i],sbWidth==w?PURPLE:Color.WHITE,sbWidth==w?Color.WHITE:NAVY);
      b.setTextSize(12);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,dp(38));
      bp.rightMargin=dp(6);crow.addView(b,bp);
      b.setOnClickListener(v->{sbWidth=w;showSmartBoard();});}
    SmartBoardView view=new SmartBoardView(this);
    root.addView(view,new LinearLayout.LayoutParams(-1,0,1));
    setContentView(root);
    if(!sbRoom.isEmpty())sbStartPolling();
  }

  // ---------- Interactive Board items + Smart Math Recognition ----------
  void sbInteract(SbItem it){
    if(it.type.equals("poll")){
      String[] parts=it.text.split("\\|");
      if(parts.length<2)return;
      String[] names=new String[parts.length-1];
      for(int i=1;i<parts.length;i++){String[] oc=parts[i].split(":");
        names[i-1]=(oc.length>0?oc[0]:"")+"  —  "+(oc.length>1?oc[1]:"0")+" ভোট";}
      new AlertDialog.Builder(this).setTitle("📊 "+parts[0]).setItems(names,(d,w)->{
        String[] p2=it.text.split("\\|");
        String[] oc=p2[w+1].split(":");
        int n=0;try{n=Integer.parseInt(oc.length>1?oc[1]:"0");}catch(Exception e){}
        p2[w+1]=oc[0]+":"+(n+1);it.text=String.join("|",p2);
        sbChanged();showSmartBoard();toast("ভোট দেওয়া হয়েছে ✓");}).show();
      return;}
    if(it.type.equals("check")){
      String[] lines=it.text.split("\n");
      new AlertDialog.Builder(this).setTitle("✅ Checklist").setItems(lines,(d,w)->{
        lines[w]=lines[w].startsWith("☑")?"☐"+lines[w].substring(1)
          :"☑"+lines[w].substring(1);
        it.text=String.join("\n",lines);sbChanged();showSmartBoard();}).show();
      return;}
    if(it.type.equals("dice")){
      it.text=String.valueOf(1+new Random().nextInt(6));
      sbChanged();showSmartBoard();toast("🎲 "+it.text);return;}
    if(it.type.equals("timer")){
      long end=0;try{end=Long.parseLong(it.expr);}catch(Exception e){}
      if(end>System.currentTimeMillis()){it.expr="0";toast("Timer থামল");}
      else{it.expr=String.valueOf(System.currentTimeMillis()+5*60*1000L);
        toast("⏱️ ৫ মিনিটের timer শুরু");}
      sbChanged();showSmartBoard();return;}
    // generic selected-item actions
    String[] names={"✏️ লেখা বদলাও","➕ বড় করো","➖ ছোট করো","📄 কপি বানাও",
      "⬆️ সবার উপরে আনো","🗑️ মুছো"};
    new AlertDialog.Builder(this).setTitle("বেছে নেওয়া জিনিস").setItems(names,(d,w)->{
      if(w==0)sbAskLabel(it);
      else if(w==1||w==2){float f=w==1?1.25f:0.8f;
        float cx=(it.x+it.x2)/2,cy=(it.y+it.y2)/2;
        it.x=cx+(it.x-cx)*f;it.x2=cx+(it.x2-cx)*f;
        it.y=cy+(it.y-cy)*f;it.y2=cy+(it.y2-cy)*f;
        for(float[] pt:it.pts){pt[0]=cx+(pt[0]-cx)*f;pt[1]=cy+(pt[1]-cy)*f;}
        sbChanged();showSmartBoard();}
      else if(w==3){try{SbItem c=new SbItem();
        JSONObject o=new JSONObject();JSONArray arr=new JSONArray();
        // round-trip through JSON for a deep copy
        java.util.List<SbItem> keep=new ArrayList<>(sbItems);
        sbItems.clear();sbItems.add(it);
        String js=sbToJson().toString();sbItems.clear();sbItems.addAll(keep);
        sbFromJson(new JSONObject(js),true);
        SbItem copy=sbItems.get(sbItems.size()-1);
        copy.id=UUID.randomUUID().toString();
        copy.x+=28;copy.y+=28;copy.x2+=28;copy.y2+=28;
        for(float[] pt:copy.pts){pt[0]+=28;pt[1]+=28;}
        sbChanged();showSmartBoard();}catch(Exception e){toast("কপি হয়নি");}}
      else if(w==4){sbItems.remove(it);sbItems.add(it);sbChanged();showSmartBoard();}
      else{sbItems.remove(it);sbChanged();showSmartBoard();}
    }).show();}
  void sbInteractiveMenu(){
    String[] names={"🟨 Sticky Note","📊 Poll (ভোট)","✅ Checklist","🎲 Dice (ছক্কা)",
      "⏱️ Timer (৫ মিনিট)","❤️ Reaction stamp","🎡 এলোমেলো বেছে নাও","🔢 Counter (+/−)"};
    new AlertDialog.Builder(this).setTitle("🎮 Interactive জিনিস বসাও").setItems(names,(d,w)->{
      float ox=80-sbCamX/sbScale,oy=90-sbCamY/sbScale;
      if(w==0){EditText e=inputField("Sticky note-এর লেখা");
        new AlertDialog.Builder(this).setTitle("🟨 Sticky Note").setView(e)
          .setPositiveButton("বসাও",(dd,ww)->{SbItem it=new SbItem();
            it.type="sticky";it.x=ox;it.y=oy;it.x2=ox+190;it.y2=oy+150;
            it.text=e.getText().toString().trim();it.color=0xFFF59E0B;
            sbItems.add(it);sbChanged();showSmartBoard();})
          .setNegativeButton("বাদ",null).show();return;}
      if(w==1){EditText e=inputField("প্রশ্ন | option1 | option2 | option3");
        e.setText("কোনটা ভালো? | A | B | C");
        new AlertDialog.Builder(this).setTitle("📊 Poll").setView(e)
          .setPositiveButton("বসাও",(dd,ww)->{String[] parts=e.getText().toString().split("\\|");
            if(parts.length<3){toast("প্রশ্ন আর অন্তত ২টা option দাও (| দিয়ে আলাদা)");return;}
            StringBuilder sb=new StringBuilder(parts[0].trim());
            for(int i=1;i<parts.length;i++)sb.append("|").append(parts[i].trim()).append(":0");
            SbItem it=new SbItem();it.type="poll";it.x=ox;it.y=oy;
            it.x2=ox+300;it.y2=oy+70+parts.length*42;it.text=sb.toString();
            it.color=0xFF4F46E5;sbItems.add(it);sbChanged();showSmartBoard();
            toast("Poll বসেছে — 🖐️ mode-এ চাপ দিয়ে ভোট দাও");})
          .setNegativeButton("বাদ",null).show();return;}
      if(w==2){EditText e=inputField("প্রতিটা কাজ আলাদা লাইনে");e.setMinLines(3);
        e.setText("পড়া শেষ\nঅঙ্ক অনুশীলন\nRevision");
        new AlertDialog.Builder(this).setTitle("✅ Checklist").setView(e)
          .setPositiveButton("বসাও",(dd,ww)->{StringBuilder sb=new StringBuilder();
            for(String line:e.getText().toString().split("\n")){
              String t=line.trim();if(t.isEmpty())continue;
              if(sb.length()>0)sb.append("\n");sb.append("☐ ").append(t);}
            SbItem it=new SbItem();it.type="check";it.x=ox;it.y=oy;
            it.x2=ox+280;it.y2=oy+60+sb.toString().split("\n").length*38;
            it.text=sb.toString();it.color=0xFF059669;
            sbItems.add(it);sbChanged();showSmartBoard();})
          .setNegativeButton("বাদ",null).show();return;}
      if(w==3){SbItem it=new SbItem();it.type="dice";it.x=ox;it.y=oy;
        it.x2=ox+110;it.y2=oy+110;it.text="6";it.color=0xFFDC2626;
        sbItems.add(it);sbChanged();showSmartBoard();
        toast("🎲 🖐️ mode-এ চাপ দিলে ছক্কা ঘুরবে");return;}
      if(w==4){SbItem it=new SbItem();it.type="timer";it.x=ox;it.y=oy;
        it.x2=ox+210;it.y2=oy+100;it.text="Timer";it.expr="0";it.color=0xFF0D9488;
        sbItems.add(it);sbChanged();showSmartBoard();
        toast("⏱️ 🖐️ mode-এ চাপ দিলে শুরু/থামবে");return;}
      if(w==5){String[] stamps={"❤️","👍","⭐","🎉","💡","❓"};
        new AlertDialog.Builder(this).setTitle("Reaction বেছে নাও").setItems(stamps,(dd,ww)->{
          SbItem it=new SbItem();it.type="text";it.x=ox;it.y=oy+50;
          it.text=stamps[ww];it.color=0xFF111827;
          sbItems.add(it);sbChanged();showSmartBoard();}).show();return;}
      if(w==6){EditText e=inputField("নামগুলো কমা দিয়ে — যেমন: রফিক, সাকিব, তানিয়া");
        new AlertDialog.Builder(this).setTitle("🎡 এলোমেলো বেছে নাও").setView(e)
          .setPositiveButton("ঘোরাও",(dd,ww)->{String[] ns=e.getText().toString().split(",");
            java.util.List<String> list=new ArrayList<>();
            for(String n:ns)if(!n.trim().isEmpty())list.add(n.trim());
            if(list.isEmpty()){toast("নাম দাও");return;}
            String pick=list.get(new Random().nextInt(list.size()));
            SbItem it=new SbItem();it.type="sticky";it.x=ox;it.y=oy;
            it.x2=ox+230;it.y2=oy+110;it.text="🎡 "+pick;it.color=0xFF7C3AED;
            sbItems.add(it);sbChanged();showSmartBoard();
            toast("🎡 বেছে নেওয়া হয়েছে: "+pick);})
          .setNegativeButton("বাদ",null).show();return;}
      if(w==7){SbItem it=new SbItem();it.type="counter";it.x=ox;it.y=oy;
        it.x2=ox+210;it.y2=oy+110;it.text="0";it.color=0xFF2563EB;
        sbItems.add(it);sbChanged();showSmartBoard();
        toast("🔢 🖐️ mode-এ চাপ দিলে +1, লম্বা চাপে −1 (dialog থেকে)");}
    }).show();}

  // Smart Math Recognition: handwriting -> expression (offline template match,
  // AI vision fallback with the user's Gemini key)
  java.util.List<java.util.List<float[]>> mathStrokes=new ArrayList<>();
  String mathResult="";
  class MathView extends View{
    java.util.List<float[]> cur=null;
    MathView(Context c){super(c);setBackgroundColor(Color.WHITE);}
    protected void onDraw(Canvas cv){super.onDraw(cv);
      Paint grid=new Paint();grid.setColor(0xFFE8EDF7);grid.setStrokeWidth(1);
      for(int x=0;x<getWidth();x+=44)cv.drawLine(x,0,x,getHeight(),grid);
      for(int y=0;y<getHeight();y+=44)cv.drawLine(0,y,getWidth(),y,grid);
      Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(0xFF111827);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(6);
      p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
      java.util.List<java.util.List<float[]>> all=new ArrayList<>(mathStrokes);
      if(cur!=null)all.add(cur);
      for(java.util.List<float[]> st:all){
        if(st.size()==1)cv.drawPoint(st.get(0)[0],st.get(0)[1],p);
        else if(st.size()>1){Path path=new Path();
          path.moveTo(st.get(0)[0],st.get(0)[1]);
          for(int i=1;i<st.size();i++)path.lineTo(st.get(i)[0],st.get(i)[1]);
          cv.drawPath(path,p);}}
      if(all.isEmpty()){Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(0xFF94A3B8);tp.setTextSize(19);tp.setTextAlign(Paint.Align.CENTER);
        cv.drawText("এখানে অঙ্ক লেখো — যেমন 12+7×3",getWidth()/2f,getHeight()/2f,tp);}}
    public boolean onTouchEvent(MotionEvent ev){
      int a=ev.getActionMasked();float x=ev.getX(),y=ev.getY();
      if(a==MotionEvent.ACTION_DOWN){cur=new ArrayList<>();
        cur.add(new float[]{x,y});return true;}
      if(a==MotionEvent.ACTION_MOVE&&cur!=null){
        float[] last=cur.get(cur.size()-1);
        if(Math.hypot(x-last[0],y-last[1])>3)cur.add(new float[]{x,y});
        invalidate();return true;}
      if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL){
        if(cur!=null&&!cur.isEmpty())mathStrokes.add(cur);
        cur=null;invalidate();return true;}
      return true;}
  }
  // template polylines in a 0..1 box for digits and operators
  java.util.Map<String,float[][]> mathTemplates(){
    java.util.Map<String,float[][]> m=new LinkedHashMap<>();
    m.put("0",new float[][]{{0.5f,0},{0.85f,0.15f},{0.9f,0.5f},{0.85f,0.85f},{0.5f,1},{0.15f,0.85f},{0.1f,0.5f},{0.15f,0.15f},{0.5f,0}});
    m.put("1",new float[][]{{0.3f,0.25f},{0.55f,0},{0.55f,1}});
    m.put("2",new float[][]{{0.15f,0.3f},{0.4f,0.02f},{0.8f,0.1f},{0.85f,0.4f},{0.15f,0.95f},{0.9f,0.95f}});
    m.put("3",new float[][]{{0.15f,0.12f},{0.6f,0.02f},{0.85f,0.25f},{0.55f,0.48f},{0.85f,0.65f},{0.7f,0.95f},{0.15f,0.9f}});
    m.put("4",new float[][]{{0.65f,1},{0.65f,0},{0.1f,0.65f},{0.95f,0.65f}});
    m.put("5",new float[][]{{0.85f,0.02f},{0.2f,0.02f},{0.18f,0.42f},{0.65f,0.38f},{0.88f,0.62f},{0.7f,0.95f},{0.15f,0.92f}});
    m.put("6",new float[][]{{0.8f,0.12f},{0.35f,0.35f},{0.15f,0.65f},{0.3f,0.95f},{0.7f,0.95f},{0.88f,0.68f},{0.65f,0.45f},{0.2f,0.55f}});
    m.put("7",new float[][]{{0.08f,0.02f},{0.92f,0.02f},{0.45f,1}});
    m.put("8",new float[][]{{0.5f,0.45f},{0.2f,0.25f},{0.35f,0.02f},{0.7f,0.05f},{0.82f,0.3f},{0.5f,0.5f},{0.15f,0.72f},{0.35f,0.98f},{0.72f,0.95f},{0.85f,0.7f},{0.5f,0.45f}});
    m.put("9",new float[][]{{0.2f,0.85f},{0.65f,0.6f},{0.88f,0.35f},{0.7f,0.05f},{0.3f,0.05f},{0.12f,0.32f},{0.35f,0.55f},{0.85f,0.45f}});
    m.put("+",new float[][]{{0.5f,0.05f},{0.5f,0.95f},{0.5f,0.5f},{0.05f,0.5f},{0.95f,0.5f}});
    m.put("-",new float[][]{{0.05f,0.5f},{0.95f,0.5f}});
    m.put("×",new float[][]{{0.1f,0.1f},{0.9f,0.9f},{0.5f,0.5f},{0.9f,0.1f},{0.1f,0.9f}});
    m.put("=",new float[][]{{0.05f,0.32f},{0.95f,0.32f},{0.05f,0.68f},{0.95f,0.68f}});
    m.put("(",new float[][]{{0.75f,0},{0.3f,0.25f},{0.22f,0.5f},{0.3f,0.75f},{0.75f,1}});
    m.put(")",new float[][]{{0.25f,0},{0.7f,0.25f},{0.78f,0.5f},{0.7f,0.75f},{0.25f,1}});
    m.put("x",new float[][]{{0.12f,0.15f},{0.88f,0.85f},{0.5f,0.5f},{0.88f,0.15f},{0.12f,0.85f}});
    m.put("/",new float[][]{{0.85f,0},{0.15f,1}});
    m.put(".",new float[][]{{0.5f,0.5f}});
    return m;}
  java.util.List<float[]> resamplePts(java.util.List<float[]> pts,int n){
    java.util.List<float[]> out=new ArrayList<>();
    if(pts.isEmpty())return out;
    double total=0;for(int i=1;i<pts.size();i++)
      total+=Math.hypot(pts.get(i)[0]-pts.get(i-1)[0],pts.get(i)[1]-pts.get(i-1)[1]);
    if(total<1e-6){for(int i=0;i<n;i++)out.add(pts.get(0));return out;}
    double step=total/(n-1),acc=0;out.add(pts.get(0));
    float[] prev=pts.get(0);
    for(int i=1;i<pts.size()&&out.size()<n;i++){
      float[] curP=pts.get(i);
      double d=Math.hypot(curP[0]-prev[0],curP[1]-prev[1]);
      while(acc+d>=step&&out.size()<n){
        double t=d==0?0:(step-acc)/d;
        float[] np=new float[]{(float)(prev[0]+t*(curP[0]-prev[0])),
          (float)(prev[1]+t*(curP[1]-prev[1]))};
        out.add(np);prev=np;d=Math.hypot(curP[0]-prev[0],curP[1]-prev[1]);acc=0;}
      acc+=d;prev=curP;}
    while(out.size()<n)out.add(pts.get(pts.size()-1));
    return out;}
  String recognizeMath(){
    if(mathStrokes.isEmpty())return "";
    // group strokes into symbols by horizontal overlap / small gaps
    java.util.List<java.util.List<float[]>> strokes=new ArrayList<>(mathStrokes);
    strokes.sort((a,b)->Float.compare(minX(a),minX(b)));
    java.util.List<java.util.List<java.util.List<float[]>>> groups=new ArrayList<>();
    for(java.util.List<float[]> st:strokes){
      float sx=minX(st),ex=maxX(st);
      java.util.List<java.util.List<float[]>> target=null;
      for(java.util.List<java.util.List<float[]>> g:groups){
        float gx1=1e9f,gx2=-1e9f,gy1=1e9f,gy2=-1e9f;
        for(java.util.List<float[]> s2:g){
          gx1=Math.min(gx1,minX(s2));gx2=Math.max(gx2,maxX(s2));
          gy1=Math.min(gy1,minY(s2));gy2=Math.max(gy2,maxY(s2));}
        float gap=Math.max(sx-gx2,gx1-ex);
        float h=Math.max(30,gy2-gy1);
        if(gap<h*0.22f){target=g;break;}}
      if(target==null){target=new ArrayList<>();groups.add(target);}
      target.add(st);}
    groups.sort((a,b)->Float.compare(groupMinX(a),groupMinX(b)));
    StringBuilder expr=new StringBuilder();
    float prevBottom=-1,prevH=0;
    for(java.util.List<java.util.List<float[]>> g:groups){
      java.util.List<float[]> all=new ArrayList<>();
      for(java.util.List<float[]> st:g)all.addAll(st);
      float x1=minX(all),x2=maxX(all),y1=minY(all),y2=maxY(all);
      float w=Math.max(1,x2-x1),h=Math.max(1,y2-y1);
      String sym;
      if(w<14&&h<14)sym=".";
      else if(g.size()==2&&w>h*1.4f)sym="=";
      else if(w>h*2.6f)sym="-";
      else{
        java.util.List<float[]> norm=new ArrayList<>();
        for(float[] pt:all)norm.add(new float[]{(pt[0]-x1)/w,(pt[1]-y1)/h});
        java.util.List<float[]> rs=resamplePts(norm,24);
        double best=1e18;sym="?";
        for(java.util.Map.Entry<String,float[][]> e:mathTemplates().entrySet()){
          java.util.List<float[]> tp=new ArrayList<>();
          for(float[] pt:e.getValue())tp.add(pt);
          java.util.List<float[]> trs=resamplePts(tp,24);
          double d=0;for(int i=0;i<24;i++)
            d+=Math.hypot(rs.get(i)[0]-trs.get(i)[0],rs.get(i)[1]-trs.get(i)[1]);
          // aspect hint: 1 and ( ) are tall, - is flat
          double aspect=w/h;
          if(e.getKey().equals("1")&&aspect>0.75)d+=2;
          if(e.getKey().equals("-")&&aspect<1.6)d+=2;
          if(d<best){best=d;sym=e.getKey();}}}
      // superscript: small and raised compared with previous symbol
      boolean sup=prevH>0&&h<prevH*0.62f&&y2<prevBottom-prevH*0.25f;
      if(sup)expr.append("^(").append(sym).append(")");
      else expr.append(sym);
      if(!sup){prevBottom=y2;prevH=h;}}
    return expr.toString();}
  float minX(java.util.List<float[]> pts){float m=1e9f;for(float[] p:pts)m=Math.min(m,p[0]);return m;}
  float maxX(java.util.List<float[]> pts){float m=-1e9f;for(float[] p:pts)m=Math.max(m,p[0]);return m;}
  float minY(java.util.List<float[]> pts){float m=1e9f;for(float[] p:pts)m=Math.min(m,p[1]);return m;}
  float maxY(java.util.List<float[]> pts){float m=-1e9f;for(float[] p:pts)m=Math.max(m,p[1]);return m;}
  float groupMinX(java.util.List<java.util.List<float[]>> g){
    float m=1e9f;for(java.util.List<float[]> s:g)m=Math.min(m,minX(s));return m;}
  void showMathRecognition(){
    LinearLayout root=col();root.setBackgroundColor(bgC());
    LinearLayout hr=row();pad(hr,14,14,14,8);root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);hr.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));
    back.setOnClickListener(v->{tab=3;showHome();});
    LinearLayout ht=col();ht.setPadding(dp(12),0,0,0);
    hr.addView(ht,new LinearLayout.LayoutParams(0,-2,1));
    ht.addView(tv("✍️ Smart Math Recognition",20,NAVY,true));
    ht.addView(tv("হাতে অঙ্ক লেখো — app চিনে হিসাব করে দেবে (0–9, + − × ÷ = ( ) x)",12,MUT,false),lp(-1,-2,3));
    MathView mv=new MathView(this);
    LinearLayout.LayoutParams mvp=new LinearLayout.LayoutParams(-1,0,1);
    mvp.leftMargin=dp(14);mvp.rightMargin=dp(14);root.addView(mv,mvp);
    TextView out=tv(mathResult.isEmpty()?"লিখে “চিনো” চাপ দাও":mathResult,17,NAVY,true);
    pad(out,16,12,16,4);root.addView(out);
    LinearLayout br=row();pad(br,12,6,12,8);root.addView(br);
    Object[][] acts={
      {"🔍 চিনো",(Runnable)()->{
        String expr=recognizeMath();
        if(expr.isEmpty()){toast("আগে অঙ্ক লেখো");return;}
        String shown=expr;String answer="";
        try{String calc=expr.replace("×","*").replace("÷","/");
          if(calc.contains("=")){String[] sides=calc.split("=");
            double l=evalExpr(autoClose(sides[0]));
            answer="\nবাম পাশ = "+fmtCalc(l);
            if(sides.length>1&&!sides[1].trim().isEmpty()){
              double r=evalExpr(autoClose(sides[1]));
              answer+="  •  ডান পাশ = "+fmtCalc(r)
                +(Math.abs(l-r)<1e-9?"  ✅ সমান":"  ❌ সমান নয়");}}
          else if(calc.contains("x"))answer="\nx-এর মান বসালে graph আঁকা যাবে";
          else answer="\n= "+fmtCalc(evalExpr(autoClose(calc)));
        }catch(Exception e){answer="\n(হিসাব করা গেল না — লেখাটা আরেকটু স্পষ্ট করো, বা 🤖 AI দিয়ে চিনো)";}
        mathResult="চেনা গেছে: "+shown+answer;
        out.setText(mathResult);}},
      {"🤖 AI দিয়ে চিনো",(Runnable)()->mathAiRecognize(out)},
      {"🧹 মুছো",(Runnable)()->{mathStrokes.clear();mathResult="";
        showMathRecognition();}}};
    for(Object[] a:acts){Button b=btn((String)a[0],Color.WHITE,PURPLE);b.setTextSize(13);
      LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,dp(50),1);
      bp.rightMargin=dp(6);br.addView(b,bp);
      final Runnable r=(Runnable)a[1];b.setOnClickListener(v->r.run());}
    LinearLayout br2=row();pad(br2,12,2,12,16);root.addView(br2);
    Button toBoard=btn("🧑‍🏫 Smart Board-এ বসাও",PURPLE,Color.WHITE);
    br2.addView(toBoard,new LinearLayout.LayoutParams(0,dp(52),1));
    toBoard.setOnClickListener(v->{String expr=recognizeMath();
      if(expr.isEmpty()){toast("আগে অঙ্ক লেখো");return;}
      sbLoad();SbItem it=new SbItem();it.type="equation";
      it.x=70-sbCamX/sbScale;it.y=110-sbCamY/sbScale;it.expr=expr;
      String shown=prettyEq(expr);
      try{shown=shown+" = "+fmtCalc(evalExpr(autoClose(expr.replace("×","*"))));}
      catch(Exception ignored){}
      it.text=shown;it.color=0xFF111827;sbItems.add(it);sbChanged();
      showSmartBoard();});
    View g2=new View(this);br2.addView(g2,new LinearLayout.LayoutParams(dp(8),1));
    Button graph=btn("📈 Graph আঁকো",Color.WHITE,PURPLE);
    br2.addView(graph,new LinearLayout.LayoutParams(0,dp(52),1));
    graph.setOnClickListener(v->{String expr=recognizeMath().replace("×","*");
      if(!expr.contains("x")){toast("Graph-এর জন্য x-সহ সমীকরণ লেখো — যেমন x^2");return;}
      sbLoad();SbItem it=new SbItem();it.type="graph";
      it.expr=expr.replace("y=","").replace("=","");
      it.x=40-sbCamX/sbScale;it.y=40-sbCamY/sbScale;
      it.x2=it.x+340;it.y2=it.y+260;it.color=0xFF2563EB;
      sbItems.add(it);sbChanged();showSmartBoard();});
    setContentView(root);
  }
  void mathAiRecognize(TextView out){
    if(mathStrokes.isEmpty()){toast("আগে অঙ্ক লেখো");return;}
    if(aiKey().isEmpty()){
      new AlertDialog.Builder(this).setTitle("🤖 AI দিয়ে চেনা")
        .setMessage("Gemini key বসানো নেই। AI সহকারীতে নিজের ফ্রি key বসালে হাতের লেখা ছবি থেকে AI পড়তে পারবে। offline চেনা এখনো কাজ করবে।")
        .setPositiveButton("AI সহকারী খুলো",(d,w)->showAiAssistant())
        .setNegativeButton("বাদ",null).show();return;}
    out.setText("🤖 AI পড়ছে…");
    // render strokes to a small image for Gemini vision
    float x1=1e9f,y1=1e9f,x2=-1e9f,y2=-1e9f;
    for(java.util.List<float[]> st:mathStrokes)for(float[] pt:st){
      x1=Math.min(x1,pt[0]);y1=Math.min(y1,pt[1]);
      x2=Math.max(x2,pt[0]);y2=Math.max(y2,pt[1]);}
    int W=Math.max(80,(int)(x2-x1)+60),H=Math.max(80,(int)(y2-y1)+60);
    Bitmap bmp=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888);
    Canvas cv=new Canvas(bmp);cv.drawColor(Color.WHITE);
    Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(0xFF111827);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(6);
    p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
    for(java.util.List<float[]> st:mathStrokes){
      if(st.size()>1){Path path=new Path();
        path.moveTo(st.get(0)[0]-x1+30,st.get(0)[1]-y1+30);
        for(int i=1;i<st.size();i++)path.lineTo(st.get(i)[0]-x1+30,st.get(i)[1]-y1+30);
        cv.drawPath(path,p);}}
    Bitmap small=scale(bmp,768);
    ByteArrayOutputStream bos=new ByteArrayOutputStream();
    small.compress(Bitmap.CompressFormat.JPEG,70,bos);
    final String b64=Base64.encodeToString(bos.toByteArray(),Base64.NO_WRAP);
    new Thread(()->{String answer=null;
      try{String key=aiKey();
        JSONObject payload=new JSONObject();
        JSONObject c=new JSONObject();c.put("role","user");
        JSONArray parts=new JSONArray();
        parts.put(new JSONObject().put("text",
          "Read this handwritten math. Reply in Bengali with: 1) the expression exactly, "
          +"2) the solved answer step by step, short."));
        JSONObject inline=new JSONObject();inline.put("mimeType","image/jpeg");
        inline.put("data",b64);
        parts.put(new JSONObject().put("inlineData",inline));
        c.put("parts",parts);payload.put("contents",new JSONArray().put(c));
        JSONObject gen=new JSONObject();gen.put("temperature",0.3);
        gen.put("maxOutputTokens",700);payload.put("generationConfig",gen);
        for(String model:aiCandidates(key,aiModel())){
          try{URL url=new URL("https://generativelanguage.googleapis.com/v1beta/models/"
              +model+":generateContent");
            HttpURLConnection con=(HttpURLConnection)url.openConnection();
            con.setRequestMethod("POST");con.setConnectTimeout(8000);con.setReadTimeout(30000);
            con.setDoOutput(true);con.setRequestProperty("Content-Type","application/json");
            con.setRequestProperty("x-goog-api-key",key);
            OutputStream os=con.getOutputStream();
            os.write(payload.toString().getBytes("UTF-8"));os.close();
            int code=con.getResponseCode();
            InputStream in=code>=200&&code<300?con.getInputStream():con.getErrorStream();
            String resp=in!=null?readAll(in):"";
            if(code<200||code>=300)continue;
            JSONArray cand=new JSONObject(resp).optJSONArray("candidates");
            if(cand==null||cand.length()==0)continue;
            JSONObject cont=cand.getJSONObject(0).optJSONObject("content");
            JSONArray ps=cont!=null?cont.optJSONArray("parts"):null;
            StringBuilder sb=new StringBuilder();
            if(ps!=null)for(int i=0;i<ps.length();i++)
              sb.append(ps.getJSONObject(i).optString("text"));
            if(sb.length()>0){answer=sb.toString().trim();break;}
          }catch(Exception ignored){}}
      }catch(Exception e){}
      final String fa=answer;
      runOnUiThread(()->{mathResult=fa!=null?"🤖 AI পড়েছে:\n"+fa
        :"AI থেকে পড়া গেল না — offline “চিনো” চেষ্টা করো";
        out.setText(mathResult);});
    }).start();}

  // ---------- Career & Admission Center ----------
  LinearLayout careerRoot(String title,String sub){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);hr.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));
    back.setOnClickListener(v->showCareerCenter());
    hr.addView(tv("  "+title,21,NAVY,true));
    if(sub!=null&&!sub.isEmpty())root.addView(tv(sub,13,MUT,false),lp(-1,-2,12));
    root.setTag(sv);return root;}
  void careerDone(LinearLayout root){setContentView((ScrollView)root.getTag());}
  void careerCard(LinearLayout root,String title,String body){
    LinearLayout card=col();card.setBackground(cardBg(cardC(),18));pad(card,16,14,16,14);
    card.setElevation(dp(1));root.addView(card,lp(-1,-2,12));
    card.addView(tv(title,16,NAVY,true));
    card.addView(tv(body,13.5f,MUT,false),lp(-1,-2,6));}
  void careerSaveNote(String title,String body,String topic){
    try{JSONObject o=new JSONObject();o.put("id",UUID.randomUUID().toString());
      o.put("book","Career & Admission");o.put("subject","ক্যারিয়ার");o.put("topic",topic);
      o.put("title",title);o.put("body",body);o.put("tags","career,admission");o.put("img","");
      long now=System.currentTimeMillis();o.put("ts",now);o.put("createdAt",now);
      notes.put(o);save();toast("নোটে সেভ হয়েছে ✓");showDetail(o);
    }catch(Exception e){toast("সেভ হয়নি");}}
  void showCareerCenter(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);hr.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));
    back.setOnClickListener(v->{tab=3;showHome();});
    hr.addView(tv("  🎯 Career & Admission",21,NAVY,true));
    root.addView(tv("ক্যারিয়ার বাছাই থেকে ভর্তি, CV, interview, চাকরি — সব এক জায়গায়। "
      +"ভর্তির তারিখ/শর্ত প্রতি বছর বদলায়, তাই আবেদনের আগে অফিসিয়াল circular অবশ্যই দেখো।",
      13,MUT,false),lp(-1,-2,12));
    java.util.List<View> tiles=new ArrayList<>();
    tiles.add(tile("🧭","Career Quiz","আগ্রহ থেকে পেশা সাজেশন",0xFF4F46E5,()->showCareerQuiz()));
    tiles.add(tile("🎓","Admission Guide","ভর্তির ধাপ ও প্রস্তুতি",0xFF2563EB,()->showAdmissionGuide()));
    tiles.add(tile("✅","Eligibility Checker","GPA দিয়ে যোগ্যতা যাচাই",0xFF059669,()->showEligibility()));
    tiles.add(tile("📅","Deadline Tracker","নিজের তারিখ মনে রাখো",0xFFDC2626,()->showDeadlines()));
    tiles.add(tile("🛣️","Career Roadmap","লক্ষ্য থেকে ধাপে ধাপে plan",0xFF7C3AED,()->showRoadmap()));
    tiles.add(tile("📄","CV Builder","CV বানিয়ে সেভ/পাঠাও",0xFF0D9488,()->showCvBuilder()));
    tiles.add(tile("🎤","Interview Prep","প্রশ্ন ও উত্তর অনুশীলন",0xFFB45309,()->showInterview()));
    tiles.add(tile("🏛️","BCS ও সরকারি চাকরি","প্রস্তুতির ছক",0xFF9A3412,()->showBcsJob()));
    tiles.add(tile("💼","চাকরি ও Skill","ভবিষ্যতের দক্ষতা",0xFF0369A1,()->showSkillsFuture()));
    tiles.add(tile("🎁","Scholarship","বৃত্তির খোঁজ ও checklist",0xFFBE185D,()->showScholarship()));
    tiles.add(tile("✈️","Study Abroad","বিদেশে পড়ার ধাপ",0xFF155E75,()->showStudyAbroad()));
    tiles.add(tile("🔬","বিভাগ বাছাই","বিজ্ঞান/ব্যবসায়/মানবিক",0xFF4338CA,()->showStreamGuide()));
    addTiles(root,tiles);
    careerCard(root,"📌 আজ থেকে শুরু করো",
      "১) Career Quiz দিয়ে নিজের আগ্রহ চেনো\n২) Roadmap-এ একটা লক্ষ্য ঠিক করো\n"
      +"৩) Deadline Tracker-এ গুরুত্বপূর্ণ তারিখ বসাও\n৪) প্রতি সপ্তাহে একটা skill অনুশীলন করো");
    setContentView(sv);
  }
  int careerQuizStep=0; int[] careerScore=new int[6];
  void showCareerQuiz(){
    String[][] qs={
      {"কোন কাজটা সবচেয়ে ভালো লাগে?","অঙ্ক/যুক্তি মেলাতে","মানুষকে সাহায্য করতে","আঁকতে/বানাতে","ব্যবসা/নেতৃত্ব দিতে","প্রকৃতি/প্রাণী নিয়ে","লিখতে/বলতে"},
      {"স্কুলে প্রিয় বিষয়?","গণিত/ICT","জীববিজ্ঞান","শিল্প/কারুকাজ","হিসাব/ব্যবসায়","ভূগোল/কৃষি","বাংলা/English"},
      {"বড় হয়ে কেমন কাজ চাও?","Computer/Engineering","Doctor/Nurse/Teacher","Designer/Artist","Entrepreneur/Manager","Researcher/Farmer","Writer/Journalist/Lawyer"},
      {"তোমার শক্তি কোনটা?","সমস্যা সমাধান","ধৈর্য ও যত্ন","সৃজনশীলতা","যোগাযোগ ও সাহস","পর্যবেক্ষণ","ভাষা ও উপস্থাপনা"},
      {"কাজের পরিবেশ?","Lab/Office, screen-এর সামনে","Hospital/School","Studio/নিজের জায়গা","Market/Team নিয়ে","মাঠ/প্রকৃতিতে","Media/Court/Office"}};
    String[] careers={"💻 প্রযুক্তি ও Engineering","🩺 স্বাস্থ্য ও শিক্ষা","🎨 সৃজনশীল ও Design",
      "💼 ব্যবসা ও ব্যবস্থাপনা","🌾 বিজ্ঞান, কৃষি ও পরিবেশ","✍️ ভাষা, মিডিয়া ও আইন"};
    String[] detail={
      "CSE, EEE, Mechanical, Civil, Data Science, Software — গণিত ও ICT শক্ত করো, programming শেখো।",
      "MBBS, Nursing, Pharmacy, শিক্ষকতা, Psychology — জীববিজ্ঞান ও রসায়নে জোর দাও।",
      "Graphic Design, Architecture, Animation, Fashion, UI/UX — portfolio বানাও, আঁকা অনুশীলন করো।",
      "BBA, Marketing, Finance, নিজের ব্যবসা — হিসাব, English ও যোগাযোগের দক্ষতা গড়ো।",
      "কৃষি, পরিবেশ বিজ্ঞান, Fisheries, Veterinary, গবেষণা — বিজ্ঞান ও মাঠের অভিজ্ঞতা নাও।",
      "সাংবাদিকতা, আইন, বাংলা/English সাহিত্য, প্রশাসন — পড়া, লেখা ও বক্তৃতা অনুশীলন করো।"};
    LinearLayout root=careerRoot("🧭 Career Quiz","৫টা প্রশ্ন — আগ্রহ অনুযায়ী সাজেশন");
    if(careerQuizStep>=qs.length){
      int best=0;for(int i=1;i<6;i++)if(careerScore[i]>careerScore[best])best=i;
      int second=-1;for(int i=0;i<6;i++)if(i!=best&&(second<0||careerScore[i]>careerScore[second]))second=i;
      careerCard(root,"তোমার জন্য মানানসই: "+careers[best],detail[best]);
      if(second>=0)careerCard(root,"দ্বিতীয় পছন্দ: "+careers[second],detail[second]);
      careerCard(root,"মনে রাখো","এটা শুধু দিশা — আসল সিদ্ধান্ত আগ্রহ, সামর্থ্য আর সুযোগ মিলিয়ে নাও। "
        +"Roadmap-এ লক্ষ্য বসিয়ে ধাপ ঠিক করো।");
      Button save=btn("📝 ফলাফল নোটে সেভ",PURPLE,Color.WHITE);
      root.addView(save,lp(-1,dp(52),14));
      final int fb=best,fs=second;
      save.setOnClickListener(v->careerSaveNote("🧭 Career Quiz ফলাফল",
        careers[fb]+"\n"+detail[fb]+(fs>=0?"\n\nদ্বিতীয়: "+careers[fs]+"\n"+detail[fs]:""),"Career Quiz"));
      Button again=btn("🔄 আবার দাও",Color.WHITE,PURPLE);
      root.addView(again,lp(-1,dp(52),10));
      again.setOnClickListener(v->{careerQuizStep=0;careerScore=new int[6];showCareerQuiz();});
      careerDone(root);return;}
    root.addView(tv("প্রশ্ন "+(careerQuizStep+1)+" / "+qs.length,13,PURPLE,true),lp(-1,-2,14));
    root.addView(tv(qs[careerQuizStep][0],19,NAVY,true),lp(-1,-2,10));
    for(int i=0;i<6;i++){final int ix=i;
      Button b=btn(qs[careerQuizStep][i+1],Color.WHITE,NAVY);
      root.addView(b,lp(-1,dp(54),10));
      b.setOnClickListener(v->{careerScore[ix]++;careerQuizStep++;showCareerQuiz();});}
    if(careerQuizStep>0){Button restart=btn("🔄 শুরু থেকে",Color.WHITE,MUT);
      root.addView(restart,lp(-1,dp(48),14));
      restart.setOnClickListener(v->{careerQuizStep=0;careerScore=new int[6];showCareerQuiz();});}
    careerDone(root);
  }
  void showAdmissionGuide(){
    LinearLayout root=careerRoot("🎓 Admission Guide","সাধারণ ধাপ — অফিসিয়াল circular-ই শেষ কথা");
    String[][] cards={
      {"১) নিজের যোগ্যতা জানো","SSC/HSC GPA, বিভাগ আর বিষয় অনুযায়ী কোন বিশ্ববিদ্যালয়/বিষয়ে আবেদন করা যাবে তা circular-এ থাকে। Eligibility Checker দিয়ে ধারণা নাও।"},
      {"২) Circular সংগ্রহ","প্রতিটি বিশ্ববিদ্যালয়ের অফিসিয়াল website/Facebook page থেকে circular নাও। তারিখ Deadline Tracker-এ বসাও।"},
      {"৩) আবেদন","Online আবেদন, ছবি ও তথ্য ঠিকমতো দাও, fee পরিশোধ করে admit card download করে print রাখো।"},
      {"৪) ভর্তি পরীক্ষা","সাধারণত বাংলা, English, ICT/সাধারণ জ্ঞান আর বিভাগের বিষয় থাকে — বিশ্ববিদ্যালয়ভেদে আলাদা। আগের বছরের প্রশ্ন অনুশীলন করো।"},
      {"৫) ফল ও ভর্তি","Merit list, subject choice, কাগজপত্র যাচাই ও ভর্তি fee — প্রতিটা ধাপের তারিখ মিস কোরো না।"},
      {"৬) বিকল্প plan","একটাই জায়গায় আটকে থেকো না — জাতীয় বিশ্ববিদ্যালয়, প্রাইভেট, পলিটেকনিক, উন্মুক্ত বিশ্ববিদ্যালয়সহ বিকল্প রাখো।"},
      {"⚠️ সতর্কতা","ভর্তির নামে টাকার লেনদেন/ভুয়া page থেকে সাবধান। টাকা শুধু অফিসিয়াল মাধ্যমে দাও।"}};
    for(String[] c:cards)careerCard(root,c[0],c[1]);
    Button ai=btn("🤖 AI-কে ভর্তি নিয়ে জিজ্ঞেস করো",Color.WHITE,0xFF7C3AED);
    root.addView(ai,lp(-1,dp(52),14));
    ai.setOnClickListener(v->{aiPresetQuestion=
      "বাংলাদেশে বিশ্ববিদ্যালয় ভর্তির প্রস্তুতি কীভাবে নেব? ধাপে ধাপে plan দাও।";
      showAiAssistant();});
    careerDone(root);}
  void showEligibility(){
    LinearLayout root=careerRoot("✅ Eligibility Checker",
      "সাধারণ ধারণা মাত্র — প্রতিষ্ঠানভেদে শর্ত বদলায়, circular দেখো");
    EditText ssc=inputField("SSC GPA — যেমন 5.00");root.addView(ssc,lp(-1,-2,14));
    EditText hsc=inputField("HSC GPA — যেমন 4.50");root.addView(hsc,lp(-1,-2,10));
    String[] streams={"বিজ্ঞান","ব্যবসায় শিক্ষা","মানবিক"};
    final int[] stream={0};
    LinearLayout srow=row();root.addView(srow,lp(-1,-2,10));
    for(int i=0;i<3;i++){final int ix=i;
      Button b=btn(streams[i],Color.WHITE,NAVY);b.setTextSize(13);
      LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,dp(48),1);
      bp.rightMargin=dp(6);srow.addView(b,bp);
      b.setOnClickListener(v->{stream[0]=ix;
        toast("বিভাগ: "+streams[ix]);});}
    LinearLayout out=col();root.addView(out);
    Button check=btn("✅ যাচাই করো",PURPLE,Color.WHITE);
    root.addView(check,lp(-1,dp(54),14));
    check.setOnClickListener(v->{out.removeAllViews();
      double s,h;
      try{s=Double.parseDouble(ssc.getText().toString().trim());
        h=Double.parseDouble(hsc.getText().toString().trim());}
      catch(Exception e){toast("GPA ঠিকমতো লিখো — যেমন 4.50");return;}
      double total=s+h;
      careerCard(out,"তোমার মোট GPA: "+String.format(Locale.ENGLISH,"%.2f",total),
        "SSC "+s+" + HSC "+h+" • বিভাগ: "+streams[stream[0]]);
      if(total>=9)careerCard(out,"🌟 শক্ত অবস্থান",
        "সাধারণত মেডিকেল/বুয়েট/ঢাবিসহ প্রতিযোগিতামূলক জায়গায় আবেদনের সুযোগ থাকে (বিষয়ভিত্তিক শর্তও থাকে)।");
      else if(total>=8)careerCard(out,"💪 ভালো অবস্থান",
        "বেশিরভাগ পাবলিক বিশ্ববিদ্যালয়ে আবেদনের সুযোগ সাধারণত থাকে।");
      else if(total>=7)careerCard(out,"📚 সুযোগ আছে",
        "অনেক বিশ্ববিদ্যালয়/বিষয়ে আবেদন করা যায়; জাতীয় বিশ্ববিদ্যালয় ও প্রাইভেটও ভালো বিকল্প।");
      else if(total>=6)careerCard(out,"🌱 বিকল্প ভাবো",
        "জাতীয় বিশ্ববিদ্যালয়, পলিটেকনিক, প্রাইভেট ও দক্ষতাভিত্তিক কোর্সে সুযোগ থাকে।");
      else careerCard(out,"💡 হাল ছেড়ো না",
        "উন্মুক্ত বিশ্ববিদ্যালয়, কারিগরি শিক্ষা ও skill-ভিত্তিক পথে এগোনো যায়।");
      if(stream[0]==0)careerCard(out,"বিজ্ঞান বিভাগের পথ",
        "মেডিকেল, ইঞ্জিনিয়ারিং, কৃষি, বিজ্ঞান অনুষদ — গণিত/জীববিজ্ঞানে আলাদা শর্ত থাকতে পারে।");
      else if(stream[0]==1)careerCard(out,"ব্যবসায় বিভাগের পথ",
        "BBA, হিসাববিজ্ঞান, ফিন্যান্স, মার্কেটিং — অনেক জায়গায় বিভাগ বদলেও আবেদন হয়।");
      else careerCard(out,"মানবিক বিভাগের পথ",
        "আইন, বাংলা, ইতিহাস, রাষ্ট্রবিজ্ঞান, সমাজবিজ্ঞান, সাংবাদিকতা।");
      careerCard(out,"⚠️ মনে রাখো","এটা সাধারণ ধারণা। আসল শর্ত প্রতিষ্ঠানের circular-এ — আবেদনের আগে মিলিয়ে নাও।");});
    careerDone(root);}
  void showDeadlines(){
    LinearLayout root=careerRoot("📅 Deadline Tracker","ভর্তি/চাকরি/বৃত্তির তারিখ নিজে বসাও");
    EditText title=inputField("কীসের তারিখ — যেমন: ঢাবি আবেদন শেষ");
    root.addView(title,lp(-1,-2,14));
    EditText date=inputField("তারিখ — যেমন 2027-01-15");
    root.addView(date,lp(-1,-2,10));
    Button add=btn("＋ যোগ করো",PURPLE,Color.WHITE);
    root.addView(add,lp(-1,dp(52),12));
    add.setOnClickListener(v->{String t=title.getText().toString().trim();
      String d=date.getText().toString().trim();
      if(t.isEmpty()||d.isEmpty()){toast("নাম আর তারিখ দাও");return;}
      try{new SimpleDateFormat("yyyy-MM-dd",Locale.ENGLISH).parse(d);}
      catch(Exception e){toast("তারিখ yyyy-MM-dd আকারে দাও");return;}
      String old=prefs().getString("deadlines","");
      prefs().edit().putString("deadlines",old+(old.isEmpty()?"":"\n")+d+"|"+t).apply();
      showDeadlines();});
    String data=prefs().getString("deadlines","");
    java.util.List<String[]> items=new ArrayList<>();
    for(String line:data.split("\n")){String[] p=line.split("\\|",2);
      if(p.length==2)items.add(p);}
    items.sort((a,b)->a[0].compareTo(b[0]));
    if(items.isEmpty())careerCard(root,"এখনো তারিখ নেই","উপরে প্রথম deadline বসাও।");
    for(String[] it:items){
      long days=-9999;
      try{Date d=new SimpleDateFormat("yyyy-MM-dd",Locale.ENGLISH).parse(it[0]);
        days=(d.getTime()-System.currentTimeMillis())/86400000L;}catch(Exception e){}
      LinearLayout card=col();card.setBackground(cardBg(cardC(),18));pad(card,16,14,16,14);
      root.addView(card,lp(-1,-2,12));
      card.addView(tv("📅 "+it[1],16,NAVY,true));
      card.addView(tv(it[0]+"  •  "+(days<0?"সময় পার হয়ে গেছে":days==0?"আজই!":days+" দিন বাকি"),
        13.5f,days>=0&&days<=7?0xFFDC2626:MUT,false),lp(-1,-2,5));
      Button del=btn("🗑️ মুছো",Color.WHITE,0xFFDC2626);del.setTextSize(12.5f);
      card.addView(del,lp(-1,dp(44),10));
      del.setOnClickListener(v->{StringBuilder sb=new StringBuilder();
        for(String[] x:items){if(x==it)continue;
          if(sb.length()>0)sb.append("\n");sb.append(x[0]).append("|").append(x[1]);}
        prefs().edit().putString("deadlines",sb.toString()).apply();showDeadlines();});}
    careerDone(root);}
  void showRoadmap(){
    LinearLayout root=careerRoot("🛣️ Career Roadmap","লক্ষ্য দাও, ধাপে ধাপে plan বানাও");
    EditText goal=inputField("লক্ষ্য — যেমন: Software Engineer / ডাক্তার / BCS ক্যাডার");
    root.addView(goal,lp(-1,-2,14));
    EditText years=inputField("কত বছরে — যেমন 4");root.addView(years,lp(-1,-2,10));
    LinearLayout out=col();root.addView(out);
    Button make=btn("🛣️ Roadmap বানাও",PURPLE,Color.WHITE);
    root.addView(make,lp(-1,dp(54),14));
    make.setOnClickListener(v->{out.removeAllViews();
      String g=goal.getText().toString().trim();
      if(g.isEmpty()){toast("আগে লক্ষ্য লিখো");return;}
      int y=4;try{y=Math.max(1,Math.min(10,Integer.parseInt(years.getText().toString().trim())));}
      catch(Exception e){}
      StringBuilder plan=new StringBuilder("লক্ষ্য: "+g+" ("+y+" বছর)\n\n");
      String[][] phases={
        {"ভিত্তি গড়ো","দরকারি বিষয়ে শক্ত হও, English ও computer skill শেখো, প্রতিদিন পড়ার অভ্যাস করো।"},
        {"দক্ষতা বাড়াও","লক্ষ্যের মূল skill অনুশীলন, ছোট project/কাজের অভিজ্ঞতা, mentor খোঁজো।"},
        {"প্রমাণ তৈরি করো","Certificate, portfolio, ফলাফল — যা দেখিয়ে সুযোগ পাওয়া যায়।"},
        {"সুযোগ ধরো","আবেদন, interview প্রস্তুতি, networking — Deadline Tracker ব্যবহার করো।"}};
      for(int i=0;i<phases.length;i++){
        String head="ধাপ "+(i+1)+" ("+Math.max(1,y*(i+1)/4)+" বছরের মধ্যে): "+phases[i][0];
        careerCard(out,head,phases[i][1]);
        plan.append(head).append("\n").append(phases[i][1]).append("\n\n");}
      plan.append("প্রতি সপ্তাহে: লক্ষ্যের জন্য অন্তত ৫ ঘণ্টা। প্রতি মাসে অগ্রগতি যাচাই।");
      final int fy=y;
      Button save=btn("📝 Roadmap নোটে সেভ",Color.WHITE,PURPLE);
      out.addView(save,lp(-1,dp(52),12));
      save.setOnClickListener(vv->careerSaveNote("🛣️ Roadmap: "+g,plan.toString(),"Roadmap"));
      Button ai=btn("🤖 AI দিয়ে বিস্তারিত plan",Color.WHITE,0xFF7C3AED);
      out.addView(ai,lp(-1,dp(52),10));
      ai.setOnClickListener(vv->{aiPresetQuestion=
        "আমার লক্ষ্য "+g+", সময় "+fy+" বছর। বাংলাদেশের প্রেক্ষাপটে মাসভিত্তিক বিস্তারিত roadmap দাও।";
        showAiAssistant();});});
    careerDone(root);}
  void showCvBuilder(){
    LinearLayout root=careerRoot("📄 CV Builder","তথ্য দাও, CV তৈরি");
    String[] labels={"নাম","মোবাইল / Email","ঠিকানা","শিক্ষা (প্রতিষ্ঠান, সাল, ফল)",
      "দক্ষতা (কমা দিয়ে)","অভিজ্ঞতা / কাজ","ভাষা","শখ / আগ্রহ"};
    EditText[] fields=new EditText[labels.length];
    for(int i=0;i<labels.length;i++){
      fields[i]=inputField(labels[i]);
      if(i>=3)fields[i].setMinLines(2);
      root.addView(fields[i],lp(-1,-2,i==0?14:10));}
    LinearLayout out=col();root.addView(out);
    Button make=btn("📄 CV বানাও",PURPLE,Color.WHITE);
    root.addView(make,lp(-1,dp(54),14));
    make.setOnClickListener(v->{out.removeAllViews();
      String name=fields[0].getText().toString().trim();
      if(name.isEmpty()){toast("আগে নাম দাও");return;}
      StringBuilder cv=new StringBuilder();
      cv.append(name.toUpperCase(Locale.ENGLISH)).append("\n");
      if(!fields[1].getText().toString().trim().isEmpty())
        cv.append(fields[1].getText().toString().trim()).append("\n");
      if(!fields[2].getText().toString().trim().isEmpty())
        cv.append(fields[2].getText().toString().trim()).append("\n");
      String[] heads={"শিক্ষা","দক্ষতা","অভিজ্ঞতা","ভাষা","শখ ও আগ্রহ"};
      for(int i=0;i<heads.length;i++){
        String val=fields[i+3].getText().toString().trim();
        if(!val.isEmpty())cv.append("\n").append(heads[i]).append("\n")
          .append("—".repeat(24)).append("\n").append(val).append("\n");}
      careerCard(out,"তোমার CV",cv.toString());
      Button save=btn("📝 নোটে সেভ",Color.WHITE,PURPLE);
      out.addView(save,lp(-1,dp(52),12));
      save.setOnClickListener(vv->careerSaveNote("📄 CV: "+name,cv.toString(),"CV"));
      Button share=btn("📤 CV পাঠাও",Color.WHITE,0xFF059669);
      out.addView(share,lp(-1,dp(52),10));
      share.setOnClickListener(vv->{Intent i=new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,cv.toString());
        startActivity(Intent.createChooser(i,"CV পাঠাও"));});});
    careerDone(root);}
  void showInterview(){
    LinearLayout root=careerRoot("🎤 Interview Prep","চাপ দিয়ে উত্তর সাজানোর কৌশল দেখো");
    String[][] qa={
      {"নিজের সম্পর্কে বলুন","নাম, শিক্ষা, দক্ষতা আর লক্ষ্য — ১ মিনিটে। শেষে এই কাজের সঙ্গে নিজের মিলটা বলো।"},
      {"আমাদের এখানে কেন কাজ করতে চান?","প্রতিষ্ঠান সম্পর্কে আগে জেনে নাও, তারপর নিজের দক্ষতা কীভাবে কাজে লাগবে বলো।"},
      {"আপনার শক্তি কী?","একটা শক্তি + বাস্তব উদাহরণ। যেমন: দ্রুত শিখি — উদাহরণ দাও।"},
      {"আপনার দুর্বলতা কী?","সত্যি কিন্তু উন্নতির চেষ্টাসহ বলো। কাজের জন্য মারাত্মক দুর্বলতা বোলো না।"},
      {"৫ বছর পর নিজেকে কোথায় দেখেন?","এই পথেই বেড়ে ওঠার plan বলো, অবাস্তব কথা নয়।"},
      {"বেতন কত আশা করেন?","বাজারের ধারণা নিয়ে পরিসর বলো, বা বলো: দায়িত্ব অনুযায়ী আলোচনা করা যাবে।"},
      {"কোনো প্রশ্ন আছে?","অবশ্যই একটা প্রশ্ন করো — কাজ, দল বা শেখার সুযোগ নিয়ে।"},
      {"পোশাক ও আচরণ","পরিষ্কার পোশাক, সময়ের আগে পৌঁছাও, চোখে চোখ রেখে হাসিমুখে কথা বলো, ফোন silent রাখো।"}};
    for(String[] q:qa){
      Button b=btn("❓ "+q[0],Color.WHITE,NAVY);
      root.addView(b,lp(-1,dp(54),10));
      b.setOnClickListener(v->new AlertDialog.Builder(this).setTitle(q[0])
        .setMessage(q[1]).setPositiveButton("বুঝেছি",null).show());}
    Button ai=btn("🤖 AI দিয়ে Mock Interview",Color.WHITE,0xFF7C3AED);
    root.addView(ai,lp(-1,dp(52),14));
    ai.setOnClickListener(v->{aiPresetQuestion=
      "আমার mock interview নাও: একটা করে প্রশ্ন করো, আমি উত্তর দিলে মতামত দিয়ে পরের প্রশ্ন করো।";
      showAiAssistant();});
    careerDone(root);}
  void showBcsJob(){
    LinearLayout root=careerRoot("🏛️ BCS ও সরকারি চাকরি","প্রস্তুতির সাধারণ ছক");
    String[][] cards={
      {"Preliminary (MCQ)","বাংলা, English, গণিত, সাধারণ জ্ঞান, বিজ্ঞান, ICT, মানসিক দক্ষতা — প্রতিদিন MCQ অনুশীলন।"},
      {"Written","বাংলা, English, বাংলাদেশ ও আন্তর্জাতিক বিষয়, গণিত ও মানসিক দক্ষতা, বিজ্ঞান ও প্রযুক্তি — লেখার অনুশীলন জরুরি।"},
      {"Viva","নিজের বিষয়, মুক্তিযুদ্ধ, সংবিধান, সাম্প্রতিক ঘটনা — আত্মবিশ্বাসের সঙ্গে স্পষ্ট উত্তর।"},
      {"প্রতিদিনের routine","সকালে গণিত, দুপুরে English, বিকেলে সাধারণ জ্ঞান, রাতে revision + আগের প্রশ্ন।"},
      {"অন্যান্য সরকারি চাকরি","ব্যাংক, প্রাইমারি শিক্ষক, পুলিশ, রেলওয়ে, মন্ত্রণালয় — circular Deadline Tracker-এ রাখো।"},
      {"সতর্কতা","চাকরির নামে টাকা চাইলে সেটা প্রতারণা। আবেদন শুধু অফিসিয়াল website-এ।"}};
    for(String[] c:cards)careerCard(root,c[0],c[1]);
    careerDone(root);}
  void showSkillsFuture(){
    LinearLayout root=careerRoot("💼 চাকরি ও Skill","ভবিষ্যতে যে দক্ষতা কাজে লাগবে");
    String[][] cards={
      {"💻 Computer ও ICT","Typing, Word/Excel, internet, email — সব চাকরির ভিত্তি।"},
      {"🗣️ English","কথা বলা ও লেখা — ভালো চাকরি আর বিদেশের সুযোগের চাবি।"},
      {"🧑‍💻 Programming","Python/JavaScript দিয়ে শুরু — ফ্রি online course আছে।"},
      {"🎨 Design","Canva, Photoshop, video editing — freelancing-এ চাহিদা বেশি।"},
      {"📊 Data ও AI","Excel, data analysis, AI tool ব্যবহার — আগামীর সবচেয়ে বড় সুযোগ।"},
      {"🤝 Soft Skill","যোগাযোগ, দলগত কাজ, সময় ব্যবস্থাপনা, সমস্যা সমাধান।"},
      {"🌐 Freelancing","Fiverr/Upwork-এ skill বিক্রি — আগে একটা skill ভালো করে শেখো, portfolio বানাও।"}};
    for(String[] c:cards)careerCard(root,c[0],c[1]);
    Button ai=btn("🤖 AI দিয়ে শেখার plan",Color.WHITE,0xFF7C3AED);
    root.addView(ai,lp(-1,dp(52),14));
    ai.setOnClickListener(v->{aiPresetQuestion=
      "আমি কোন skill শিখলে ভালো চাকরি/freelancing পাব? আমার জন্য ৩ মাসের শেখার plan দাও।";
      showAiAssistant();});
    careerDone(root);}
  void showScholarship(){
    LinearLayout root=careerRoot("🎁 Scholarship","বৃত্তির ধরন ও প্রস্তুতি");
    String[][] cards={
      {"সরকারি বৃত্তি","SSC/HSC বোর্ড বৃত্তি, উপবৃত্তি — প্রতিষ্ঠান ও শিক্ষা বোর্ডের notice দেখো।"},
      {"বিশ্ববিদ্যালয় বৃত্তি","মেধা বৃত্তি, ফি মওকুফ — ভর্তির সময়ই খোঁজ নাও।"},
      {"বিদেশি বৃত্তি","Chevening, Fulbright, MEXT, Erasmus, CSC — English দক্ষতা ও ভালো ফল লাগে।"},
      {"প্রস্তুতি checklist","✓ ভালো ফলাফল  ✓ English (IELTS)  ✓ SOP/প্রবন্ধ  ✓ Recommendation letter  ✓ Passport  ✓ Deadline Tracker-এ তারিখ"},
      {"সতর্কতা","বৃত্তির নামে আগাম টাকা চাইলে প্রতারণা। অফিসিয়াল website ছাড়া আবেদন নয়।"}};
    for(String[] c:cards)careerCard(root,c[0],c[1]);
    careerDone(root);}
  void showStudyAbroad(){
    LinearLayout root=careerRoot("✈️ Study Abroad","বিদেশে পড়ার ধাপ");
    String[][] cards={
      {"১) দেশ ও বিষয় বাছাই","খরচ, ভাষা, কাজের সুযোগ, বৃত্তি — সব মিলিয়ে সিদ্ধান্ত নাও।"},
      {"২) English পরীক্ষা","IELTS/TOEFL/Duolingo — আগেভাগে প্রস্তুতি শুরু করো।"},
      {"৩) আবেদন","Transcript, certificate, SOP, recommendation — deadline মিস কোরো না।"},
      {"৪) Visa","Offer letter, ব্যাংক statement, interview — সব কাগজ সত্যি ও গোছানো রাখো।"},
      {"৫) যাওয়ার আগে","থাকা-খাওয়ার খরচ, part-time কাজের নিয়ম, দেশের আইন জেনে নাও।"}};
    for(String[] c:cards)careerCard(root,c[0],c[1]);
    careerDone(root);}
  void showStreamGuide(){
    LinearLayout root=careerRoot("🔬 বিভাগ বাছাই","SSC-র পর কোন বিভাগ?");
    String[][] cards={
      {"🔬 বিজ্ঞান","গণিত/বিজ্ঞান ভালো লাগলে। পথ: মেডিকেল, ইঞ্জিনিয়ারিং, কৃষি, বিজ্ঞান। পরে বিভাগ বদলানো সহজ।"},
      {"💼 ব্যবসায় শিক্ষা","হিসাব/ব্যবসায় আগ্রহ থাকলে। পথ: BBA, ব্যাংক, হিসাববিজ্ঞান, উদ্যোক্তা।"},
      {"📚 মানবিক","ভাষা/সমাজ/ইতিহাস ভালো লাগলে। পথ: আইন, প্রশাসন, সাংবাদিকতা, শিক্ষকতা।"},
      {"💡 সিদ্ধান্তের কৌশল","বন্ধু/পরিবারের চাপে নয় — নিজের আগ্রহ আর সামর্থ্য দেখো। Career Quiz দিয়ে শুরু করো।"}};
    for(String[] c:cards)careerCard(root,c[0],c[1]);
    Button quiz=btn("🧭 Career Quiz দাও",PURPLE,Color.WHITE);
    root.addView(quiz,lp(-1,dp(52),14));
    quiz.setOnClickListener(v->{careerQuizStep=0;careerScore=new int[6];showCareerQuiz();});
    careerDone(root);}

  // ---------- Cross-Note Intelligence: related notes ----------
  java.util.Set<String> noteWords(JSONObject o){
    String text=(o.optString("title")+" "+o.optString("topic")+" "
      +o.optString("subject")+" "+o.optString("tags")+" "
      +o.optString("body")+" "+o.optString("ocrText")).toLowerCase(Locale.ENGLISH);
    java.util.Set<String> stop=new java.util.HashSet<>(Arrays.asList(
      "the","and","for","with","that","this","from","are","was","were","will",
      "এবং","হলো","করে","থেকে","জন্য","একটি","করা","হয়","আছে","নোট"));
    java.util.Set<String> out=new java.util.HashSet<>();
    for(String w:text.split("[^\\p{L}\\p{N}]+")){
      if(w.length()>=3&&!stop.contains(w))out.add(w);}
    return out;}
  java.util.Set<String> manualLinks(String id){
    java.util.Set<String> out=new java.util.HashSet<>();
    try{JSONObject all=new JSONObject(prefs().getString("noteLinks","{}"));
      JSONArray a=all.optJSONArray(id);
      if(a!=null)for(int i=0;i<a.length();i++)out.add(a.optString(i));}catch(Exception e){}
    return out;}
  void setManualLink(String a,String b,boolean add){
    try{JSONObject all=new JSONObject(prefs().getString("noteLinks","{}"));
      for(String[] pair:new String[][]{{a,b},{b,a}}){
        JSONArray arr=all.optJSONArray(pair[0]);
        if(arr==null)arr=new JSONArray();
        JSONArray out=new JSONArray();boolean found=false;
        for(int i=0;i<arr.length();i++){String x=arr.optString(i);
          if(x.equals(pair[1])){found=true;if(!add)continue;}
          out.put(x);}
        if(add&&!found)out.put(pair[1]);
        all.put(pair[0],out);}
      prefs().edit().putString("noteLinks",all.toString()).apply();
    }catch(Exception e){}}
  static class Related{JSONObject note;int score;String why;}
  java.util.List<Related> relatedNotes(JSONObject o,int limit){
    java.util.List<Related> out=new ArrayList<>();
    java.util.Set<String> words=noteWords(o);
    java.util.Set<String> links=manualLinks(o.optString("id"));
    for(JSONObject n:list()){
      if(n.optString("id").equals(o.optString("id")))continue;
      int score=0;java.util.List<String> why=new ArrayList<>();
      if(links.contains(n.optString("id"))){score+=60;why.add("তুমি link করেছো");}
      if(!o.optString("topic").isEmpty()
          &&o.optString("topic").equals(n.optString("topic"))){score+=30;why.add("একই টপিক");}
      if(o.optString("subject").equals(n.optString("subject"))){score+=18;why.add("একই বিষয়");}
      if(o.optString("book").equals(n.optString("book"))){score+=8;why.add("একই বই");}
      int tagHit=0;for(String t:tagsOf(o))if(tagsOf(n).contains(t))tagHit++;
      if(tagHit>0){score+=tagHit*12;why.add(tagHit+"টা একই tag");}
      java.util.Set<String> nw=noteWords(n);
      int common=0;java.util.List<String> sample=new ArrayList<>();
      for(String w:words)if(nw.contains(w)){common++;
        if(sample.size()<3&&w.length()>3)sample.add(w);}
      int denom=Math.max(8,Math.min(words.size(),nw.size()));
      int wordScore=Math.min(35,common*35/denom);
      if(common>=3){score+=wordScore;
        why.add(common+"টা একই শব্দ"+(sample.isEmpty()?"":" ("+String.join(", ",sample)+")"));}
      if(score>=18){Related r=new Related();r.note=n;
        r.score=Math.min(99,score);r.why=String.join(" • ",why);out.add(r);}}
    Collections.sort(out,(a,b)->Integer.compare(b.score,a.score));
    return out.size()>limit?new ArrayList<>(out.subList(0,limit)):out;}
  void showRelatedSection(LinearLayout root,JSONObject o){
    java.util.List<Related> rel=relatedNotes(o,5);
    root.addView(tv("🧠 সম্পর্কিত নোট (Cross-Note Intelligence)",16,NAVY,true),lp(-1,-2,20));
    if(rel.isEmpty())
      root.addView(tv("এখনো কাছের সম্পর্কের নোট পাওয়া যায়নি — একই বিষয়/টপিক/tag-এর নোট বাড়লে এখানে আসবে।",
        13,MUT,false),lp(-1,-2,8));
    for(Related r:rel){
      LinearLayout card=row();card.setBackground(cardBg(cardC(),16));pad(card,14,12,14,12);
      root.addView(card,lp(-1,-2,10));
      LinearLayout ct=col();card.addView(ct,new LinearLayout.LayoutParams(0,-2,1));
      ct.addView(tv(r.note.optString("title"),15,NAVY,true));
      ct.addView(tv(r.note.optString("subject")+" › "+r.note.optString("topic")
        +"\n"+r.why,12,MUT,false),lp(-1,-2,3));
      TextView badge=tv(r.score+"%",14,PURPLE,true);badge.setGravity(Gravity.CENTER);
      badge.setBackground(cardBg(tint(PURPLE),999));pad(badge,10,6,10,6);
      card.addView(badge);
      card.setOnClickListener(v->showDetail(r.note));}
    LinearLayout br=row();root.addView(br,lp(-1,-2,12));
    Button link=btn("🔗 নোট link করো",Color.WHITE,PURPLE);link.setTextSize(13);
    br.addView(link,new LinearLayout.LayoutParams(0,dp(50),1));
    link.setOnClickListener(v->showLinkPicker(o));
    View g=new View(this);br.addView(g,new LinearLayout.LayoutParams(dp(8),1));
    Button ai=btn("🤖 AI দিয়ে মিলিয়ে পড়ো",Color.WHITE,0xFF7C3AED);ai.setTextSize(13);
    br.addView(ai,new LinearLayout.LayoutParams(0,dp(50),1));
    ai.setOnClickListener(v->{
      StringBuilder sb=new StringBuilder();
      sb.append("আমার এই নোটগুলো মিলিয়ে পড়াও: মূল ধারণা, মিল, পার্থক্য আর পরীক্ষার জন্য সারসংক্ষেপ দাও।\n\n");
      sb.append("নোট ১: ").append(o.optString("title")).append("\n")
        .append(truncate(o.optString("body"),900)).append("\n\n");
      int i=2;
      for(Related r:rel){if(i>4)break;
        sb.append("নোট ").append(i++).append(": ").append(r.note.optString("title"))
          .append("\n").append(truncate(r.note.optString("body"),900)).append("\n\n");}
      aiPresetQuestion=sb.toString();showAiAssistant(o,"");});
  }
  String truncate(String s,int n){return s==null?"":s.length()>n?s.substring(0,n)+"…":s;}
  void showLinkPicker(JSONObject o){
    java.util.List<JSONObject> others=new ArrayList<>();
    for(JSONObject n:list())if(!n.optString("id").equals(o.optString("id")))others.add(n);
    if(others.isEmpty()){toast("link করার মতো অন্য নোট নেই");return;}
    java.util.Set<String> links=manualLinks(o.optString("id"));
    String[] names=new String[others.size()];
    for(int i=0;i<others.size();i++)
      names[i]=(links.contains(others.get(i).optString("id"))?"🔗 ":"○ ")
        +others.get(i).optString("title")+"  ("+others.get(i).optString("subject")+")";
    new AlertDialog.Builder(this).setTitle("কোন নোটের সঙ্গে link করবে?")
      .setItems(names,(d,w)->{JSONObject n=others.get(w);
        boolean add=!links.contains(n.optString("id"));
        setManualLink(o.optString("id"),n.optString("id"),add);
        toast(add?"🔗 Link হয়েছে":"Link খুলে গেছে");showDetail(o);}).show();}
  void showCrossNote(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    Button back=btn("←",Color.WHITE,NAVY);hr.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));
    back.setOnClickListener(v->{tab=3;showHome();});
    hr.addView(tv("  🧠 Cross-Note Intelligence",20,NAVY,true));
    root.addView(tv("তোমার নোটগুলোর মধ্যে সম্পর্ক খুঁজে বের করে — একই টপিক, tag আর শব্দ মিলিয়ে।",
      13,MUT,false),lp(-1,-2,12));
    java.util.List<JSONObject> all=list();
    if(all.isEmpty()){careerCard(root,"আগে নোট বানাও","নোট বাড়লে সম্পর্কের বুদ্ধি কাজ করবে।");
      setContentView(sv);return;}
    // strongest connections
    section(root,"সবচেয়ে শক্ত সম্পর্ক",null);
    java.util.List<Object[]> pairs=new ArrayList<>();
    java.util.Set<String> seen=new java.util.HashSet<>();
    for(JSONObject o:all)for(Related r:relatedNotes(o,3)){
      String key=o.optString("id")+"|"+r.note.optString("id");
      String rev=r.note.optString("id")+"|"+o.optString("id");
      if(seen.contains(rev))continue;seen.add(key);
      pairs.add(new Object[]{o,r});}
    Collections.sort(pairs,(a,b)->Integer.compare(((Related)b[1]).score,((Related)a[1]).score));
    if(pairs.isEmpty())careerCard(root,"এখনো শক্ত সম্পর্ক নেই",
      "একই বিষয়/টপিকের আরো নোট বানাও, বা নোটে tag দাও।");
    for(int i=0;i<Math.min(8,pairs.size());i++){
      JSONObject o=(JSONObject)pairs.get(i)[0];Related r=(Related)pairs.get(i)[1];
      LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,15,13,15,13);
      root.addView(card,lp(-1,-2,10));
      card.addView(tv(o.optString("title")+"  ⇄  "+r.note.optString("title"),15,NAVY,true));
      card.addView(tv(r.score+"% মিল • "+r.why,12.5f,PURPLE,false),lp(-1,-2,4));
      card.setOnClickListener(v->showDetail(o));}
    // duplicates / near duplicates
    section(root,"প্রায় একই নোট (duplicate?)",null);
    int dupShown=0;
    for(Object[] pr:pairs){Related r=(Related)pr[1];
      if(r.score>=82&&dupShown<5){JSONObject o=(JSONObject)pr[0];dupShown++;
        LinearLayout card=col();card.setBackground(cardBg(cardC(),16));pad(card,15,13,15,13);
        root.addView(card,lp(-1,-2,10));
        card.addView(tv("⚠️ "+o.optString("title")+"  ≈  "+r.note.optString("title"),14.5f,NAVY,true));
        card.addView(tv(r.score+"% মিল — দুটোই দরকার কিনা দেখো, একটা Archive করতে পারো।",
          12.5f,MUT,false),lp(-1,-2,4));
        card.setOnClickListener(v->showDetail(o));}}
    if(dupShown==0)careerCard(root,"✅ Duplicate নেই","প্রায় একই নোট পাওয়া যায়নি।");
    // orphans
    section(root,"একা পড়ে থাকা নোট",null);
    int orphan=0;
    for(JSONObject o:all){
      if(relatedNotes(o,1).isEmpty()&&orphan<6){orphan++;
        root.addView(wideCard("🌱",o.optString("title"),
          o.optString("subject")+" › "+o.optString("topic")+" — সম্পর্কিত নোট নেই, tag/link দাও",
          0xFF059669,()->showDetail(o)),lp(-1,-2,10));}}
    if(orphan==0)careerCard(root,"✅ সব নোট যুক্ত","প্রতিটা নোটেরই সম্পর্কিত নোট আছে।");
    // smart collections by keyword
    section(root,"Smart Collection (শব্দ ধরে)",null);
    java.util.Map<String,Integer> freq=new HashMap<>();
    for(JSONObject o:all)for(String w:noteWords(o))
      if(w.length()>3)freq.put(w,freq.containsKey(w)?freq.get(w)+1:1);
    java.util.List<java.util.Map.Entry<String,Integer>> top=new ArrayList<>(freq.entrySet());
    Collections.sort(top,(a,b)->Integer.compare(b.getValue(),a.getValue()));
    int shown=0;
    for(java.util.Map.Entry<String,Integer> e:top){
      if(e.getValue()<2||shown>=8)break;shown++;
      final String word=e.getKey();
      root.addView(wideCard("🏷️","“"+word+"” — "+e.getValue()+"টা নোটে",
        "চাপ দিলে ওই নোটগুলো",PURPLE,()->{
          query=word;tab=1;showHome();}),lp(-1,-2,10));}
    if(shown==0)careerCard(root,"আরো নোট লাগবে","একই শব্দ একাধিক নোটে এলে collection হবে।");
    Button map=btn("🕸️ Relationship Map দেখো",PURPLE,Color.WHITE);
    root.addView(map,lp(-1,dp(54),16));
    map.setOnClickListener(v->showRelationshipMap());
    setContentView(sv);
  }

  void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
