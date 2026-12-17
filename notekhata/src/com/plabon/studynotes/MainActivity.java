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
import android.media.ExifInterface;
import android.text.*;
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
  static final int PURPLE=0xFF7C3AED, BLUE=0xFF2563EB, NAVY=0xFF0F172A, BG=0xFFF4F6FB, MUT=0xFF64748B, AMBER=0xFFF59E0B;
  JSONArray notes=new JSONArray();
  String filterBook="সব বই", filterSubject="সব বিষয়", filterTag="সব tag", query=""; boolean favOnly=false;
  JSONObject editing=null, current=null;
  Bitmap pendingBmp=null; boolean pendingDirty=false; java.util.List<Bitmap> pendingBmps=new ArrayList<>(); TextView fPageInfo; String viewerPageFile=null; boolean boardAddPage=false;
  EditText fBook,fSubject,fTopic,fTitle,fBody,fTags; ImageView fPreview;
  static final int REQ_GALLERY=11, REQ_CAMERA=12;
  TextToSpeech tts=null; boolean ttsReady=false, speaking=false;
  boolean atHome=false; long lastBack=0; boolean viewerOpen=false, boardNew=false, editorOpen=false, returnToEditor=false; String editorSnapshot="", savedEditorSnapshot=""; String[] savedEditorValues=null; java.util.List<Bitmap> savedPending=null; Bitmap boardSavedBmp=null; JSONObject viewerNote=null; Bitmap viewerBmp=null, viewerOrig=null; ZoomView zoomView; TextView zoomPct, viewerPageLabel; int viewerPageIdx=-1;

  int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
  GradientDrawable grad(int a,int b,float r){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b});g.setCornerRadius(dp((int)r));return g;}
  boolean dark(){return prefs().getBoolean("dark",false);}
  int bgC(){return dark()?0xFF0B1120:BG;}
  int cardC(){return dark()?0xFF1E293B:Color.WHITE;}
  int inkC(){return dark()?0xFFF1F5F9:NAVY;}
  int mutC(){return dark()?0xFF94A3B8:MUT;}
  GradientDrawable cardBg(int c,float r){GradientDrawable g=new GradientDrawable();g.setColor(c==Color.WHITE?cardC():c);g.setCornerRadius(dp((int)r));g.setStroke(dp(1),dark()?0xFF334155:0xFFE2E8F0);return g;}
  TextView tv(String s,float sp,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);t.setTextColor(color==NAVY?inkC():color==MUT?mutC():color);if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);t.setLineSpacing(0,1.25f);return t;}
  Button btn(String s,int bg,int fg){Button b=new Button(this);b.setText(s);b.setTextColor(fg==NAVY?inkC():fg);b.setTextSize(15);b.setTypeface(Typeface.DEFAULT_BOLD);b.setAllCaps(false);b.setBackground(bg==PURPLE?grad(PURPLE,BLUE,14):cardBg(bg,14));b.setPadding(dp(16),dp(10),dp(16),dp(10));return b;}
  LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
  LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
  void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
  LinearLayout.LayoutParams lp(int w,int h,int mt){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w,h);p.topMargin=dp(mt);return p;}

  @Override protected void onCreate(Bundle s){super.onCreate(s);load();touchStreak();updateWidget();
    Uri data=getIntent().getData();
    for(JSONObject o:list())if(o.optLong("remindAt")>System.currentTimeMillis())scheduleReminder(o);
    if(data!=null && data.getQueryParameter("n")!=null){showHome();importCode(data.getQueryParameter("n"));}
    else showHome();
  }
  @Override public void setContentView(View v){stopSpeech();super.setContentView(v);atHome=false;}
  @Override protected void onDestroy(){stopSpeech();if(tts!=null){tts.shutdown();tts=null;}super.onDestroy();}
  @Override public void onBackPressed(){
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
    box.addView(tv("সেভ হবে: আমার বই › সাধারণ › দ্রুত নোট — পরে বদলে সাজানো যাবে।",12,MUT,false),lp(-1,-2,8));
    new AlertDialog.Builder(this).setTitle("⚡ দ্রুত নোট").setView(box)
      .setPositiveButton("💾 সেভ করো",(d,w)->{String title=t.getText().toString().trim();
        String body=b.getText().toString().trim();
        if(title.isEmpty()&&body.isEmpty()){toast("কিছু লেখো আগে");return;}
        if(title.isEmpty())title=body.length()>40?body.substring(0,40)+"…":body;
        try{JSONObject o=new JSONObject();long now=System.currentTimeMillis();
          o.put("id",UUID.randomUUID().toString());o.put("book","আমার বই");
          o.put("subject","সাধারণ");o.put("topic","দ্রুত নোট");o.put("title",title);
          o.put("body",body);o.put("tags","দ্রুত নোট");o.put("img","");
          o.put("ts",now);o.put("createdAt",now);
          notes.put(o);logActivity("create");save();toast("দ্রুত নোট সেভ হয়েছে ✓");showDetail(o);
        }catch(Exception e){toast("সেভ হয়নি");}})
      .setNegativeButton("বাতিল",null).show();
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
  void showHome(){editorOpen=false;
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(bgC());
    LinearLayout root=col();sv.addView(root);
    // header
    LinearLayout head=col();head.setBackground(grad(0xFF4C1D95,BLUE,0));pad(head,20,26,20,22);root.addView(head);
    LinearLayout hr=row();head.addView(hr);
    TextView logo=tv("📓",30,Color.WHITE,false);hr.addView(logo);
    LinearLayout ht=col();ht.setPadding(dp(10),0,0,0);hr.addView(ht);
    ht.addView(tv("নোটখাতা",27,Color.WHITE,true));
    ht.addView(tv("বই › বিষয় › টপিক — সব নোট সাজানো",13,0xFFDDD6FE,false));
    TextView info=tv("ⓘ",22,Color.WHITE,true);info.setPadding(dp(14),dp(10),dp(6),dp(10));
    info.setContentDescription("নোটখাতা সম্পর্কে");info.setMinWidth(dp(48));info.setMinHeight(dp(48));info.setGravity(Gravity.CENTER);
    TextView darkT=tv(dark()?"☀️":"🌙",20,Color.WHITE,true);darkT.setPadding(dp(14),dp(10),dp(6),dp(10));
    darkT.setContentDescription(dark()?"হালকা মোড":"রাতের মোড");darkT.setMinWidth(dp(48));darkT.setMinHeight(dp(48));darkT.setGravity(Gravity.CENTER);
    darkT.setOnClickListener(v->{prefs().edit().putBoolean("dark",!dark()).apply();showHome();});
    LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-2,-2);ip.weight=1;View sp=new View(this);hr.addView(sp,ip);hr.addView(darkT);hr.addView(info);
    info.setOnClickListener(v->showInfo());
    EditText search=new EditText(this);search.setHint("🔍  নোট, টপিক বা বিষয় খুঁজুন…");search.setText(query);
    search.setBackground(cardBg(cardC(),14));search.setTextColor(inkC());search.setHintTextColor(mutC());search.setTextSize(15);pad(search,16,12,16,12);
    head.addView(search,lp(-1,-2,16));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){query=a.toString();renderList();}
      public void afterTextChanged(Editable a){}});

    LinearLayout body=col();pad(body,16,16,16,110);root.addView(body);
    // stats
    LinearLayout stats=row();body.addView(stats);
    stats.addView(statCard("📚",books().size()+"","বই"),new LinearLayout.LayoutParams(0,-2,1));
    View g1=new View(this);stats.addView(g1,new LinearLayout.LayoutParams(dp(10),1));
    stats.addView(statCard("📝",list().size()+"","নোট"),new LinearLayout.LayoutParams(0,-2,1));
    View g2=new View(this);stats.addView(g2,new LinearLayout.LayoutParams(dp(10),1));
    stats.addView(statCard("💾",storageText(),"ফোনে জায়গা"),new LinearLayout.LayoutParams(0,-2,1));

    // streak + study tools
    LinearLayout streakCard=row();streakCard.setBackground(grad(0xFFEA580C,AMBER,16));pad(streakCard,16,14,16,14);
    body.addView(streakCard,lp(-1,-2,12));
    streakCard.addView(tv("🔥",30,Color.WHITE,false));
    LinearLayout stx=col();stx.setPadding(dp(10),0,0,0);streakCard.addView(stx,new LinearLayout.LayoutParams(0,-2,1));
    stx.addView(tv(streakDays()+" দিনের streak!",18,Color.WHITE,true));
    stx.addView(tv("সেরা: "+prefs().getInt("bestStreak",streakDays())+" দিন  •  প্রতিদিন একটু পড়লেই streak বাড়বে",12,Color.WHITE,false));
    LinearLayout studyRow=row();body.addView(studyRow,lp(-1,-2,10));
    Button flashB=btn("🃏 Flashcard",PURPLE,Color.WHITE);studyRow.addView(flashB,new LinearLayout.LayoutParams(0,-2,1));
    flashB.setOnClickListener(v->showFlashcards());
    View sg=new View(this);studyRow.addView(sg,new LinearLayout.LayoutParams(dp(10),1));
    Button quizB=btn("❓ Quiz খেলো",Color.WHITE,PURPLE);studyRow.addView(quizB,new LinearLayout.LayoutParams(0,-2,1));
    quizB.setOnClickListener(v->startQuiz());
    LinearLayout planRow=row();body.addView(planRow,lp(-1,-2,10));
    Button focusB=btn("⏱️ Focus timer",Color.WHITE,0xFF059669);planRow.addView(focusB,new LinearLayout.LayoutParams(0,-2,1));
    focusB.setOnClickListener(v->showFocus());
    View pg=new View(this);planRow.addView(pg,new LinearLayout.LayoutParams(dp(10),1));
    Button planB=btn("🗓️ পড়ার plan",Color.WHITE,PURPLE);planRow.addView(planB,new LinearLayout.LayoutParams(0,-2,1));
    planB.setOnClickListener(v->showPlanner());
    long examAt=prefs().getLong("examAt",0);
    if(examAt>0){long days=(examAt-System.currentTimeMillis()+86399999L)/86400000L;
      LinearLayout ec=row();ec.setBackground(grad(0xFFDC2626,AMBER,16));pad(ec,16,14,16,14);body.addView(ec,lp(-1,-2,10));
      ec.addView(tv("🎯",28,Color.WHITE,false));
      LinearLayout et=col();et.setPadding(dp(10),0,0,0);ec.addView(et);
      et.addView(tv(prefs().getString("examName","পরীক্ষা")+" — "+(days>=0?days+" দিন বাকি":"হয়ে গেছে"),17,Color.WHITE,true));
      et.addView(tv(new SimpleDateFormat("d MMMM yyyy",Locale.ENGLISH).format(new Date(examAt))+"  •  চাপ দিয়ে বদলাও",12,Color.WHITE,false));
      ec.setOnClickListener(v->showPlanner());}

    Button todayB=btn("🎯 আজকের পড়া — একসাথে সাজানো revision queue",PURPLE,Color.WHITE);
    body.addView(todayB,lp(-1,dp(50),10));todayB.setOnClickListener(v->showTodayQueue());
    Button quickB=btn("⚡ দ্রুত নোট — শিরোনাম আর লেখা দিলেই সেভ",Color.WHITE,0xFFD97706);
    body.addView(quickB,lp(-1,dp(50),10));quickB.setOnClickListener(v->showQuickNote());
    Button goalB=btn("🏆 আজকের লক্ষ্য "+Math.min(todayPoints(),dailyGoal())+"/"+dailyGoal()+" পয়েন্ট  •  অর্জন ও বিষয়ের অগ্রগতি",Color.WHITE,0xFF7C3AED);
    body.addView(goalB,lp(-1,dp(50),10));goalB.setOnClickListener(v->showGoals());
    long lastBackup=prefs().getLong("lastBackupAt",0);
    if(list().size()>=3&&(lastBackup==0||System.currentTimeMillis()-lastBackup>7*86400000L)){
      LinearLayout bc=row();bc.setBackground(grad(0xFFB45309,AMBER,16));pad(bc,16,14,16,14);body.addView(bc,lp(-1,-2,10));
      bc.addView(tv("💾",26,Color.WHITE,false));
      LinearLayout bt=col();bt.setPadding(dp(10),0,0,0);bc.addView(bt,new LinearLayout.LayoutParams(0,-2,1));
      bt.addView(tv(lastBackup==0?"এখনো Backup নেওয়া হয়নি":"Backup পুরোনো হয়ে গেছে",16,Color.WHITE,true));
      bt.addView(tv("ফোন হারালে/নষ্ট হলে নোট যাবে — চাপ দিয়ে Drive-এ Backup রাখো",12,Color.WHITE,false));
      bc.setOnClickListener(v->exportBackup());}
    // continue reading: most recently opened note
    JSONObject recent=null;
    for(JSONObject o:list())if(o.optLong("lastOpened")>0&&(recent==null||o.optLong("lastOpened")>recent.optLong("lastOpened")))recent=o;
    if(recent!=null){final JSONObject ro=recent;
      LinearLayout rc2=row();rc2.setBackground(grad(0xFF059669,BLUE,16));pad(rc2,16,14,16,14);body.addView(rc2,lp(-1,-2,12));
      rc2.addView(tv("▶️",26,Color.WHITE,false));
      LinearLayout rt2=col();rt2.setPadding(dp(10),0,0,0);rc2.addView(rt2,new LinearLayout.LayoutParams(0,-2,1));
      rt2.addView(tv("যেখানে ছেড়েছিলে",12,0xFFD1FAE5,true));
      rt2.addView(tv(ro.optString("title"),16,Color.WHITE,true));
      rt2.addView(tv(ro.optString("subject")+" › "+ro.optString("topic")+(pages(ro).size()>0?"  •  "+pages(ro).size()+" পৃষ্ঠা":""),12,0xFFD1FAE5,false));
      rc2.setOnClickListener(v->showDetail(ro));}

    // book chips
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,16,0,4);hs.addView(chips);body.addView(hs);
    List<String> all=new ArrayList<>();all.add("সব বই");all.addAll(books());
    for(String b:all){TextView c=tv(b,13,b.equals(filterBook)?Color.WHITE:NAVY,true);
      c.setBackground(b.equals(filterBook)?grad(PURPLE,BLUE,20):cardBg(Color.WHITE,20));pad(c,16,9,16,9);c.setMinHeight(dp(44));c.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(c,cp);
      c.setOnClickListener(v->{filterBook=b;showHome();});}

    // subject filter chips
    body.addView(tv("🎓 বিষয় অনুযায়ী",13,PURPLE,true),lp(-1,-2,14));
    HorizontalScrollView hs2=new HorizontalScrollView(this);hs2.setHorizontalScrollBarEnabled(false);
    LinearLayout schips=row();pad(schips,0,8,0,4);hs2.addView(schips);body.addView(hs2);
    List<String> sall=new ArrayList<>();sall.add("সব বিষয়");sall.addAll(subjects());
    for(String b:sall){TextView c=tv(b,13,b.equals(filterSubject)?Color.WHITE:NAVY,true);
      c.setBackground(b.equals(filterSubject)?grad(0xFF059669,BLUE,20):cardBg(cardC(),20));pad(c,16,9,16,9);c.setMinHeight(dp(44));c.setGravity(Gravity.CENTER);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);schips.addView(c,cp);
      c.setOnClickListener(v->{filterSubject=b;showHome();});}
    LinearLayout frow=row();body.addView(frow,lp(-1,-2,14));
    Button favB=btn(favOnly?"⭐ প্রিয় নোট ("+favCount()+") ✓":"⭐ প্রিয় নোট ("+favCount()+")",favOnly?PURPLE:Color.WHITE,favOnly?Color.WHITE:NAVY);
    frow.addView(favB,new LinearLayout.LayoutParams(0,-2,1));
    favB.setOnClickListener(v->{favOnly=!favOnly;showHome();});
    View fg=new View(this);frow.addView(fg,new LinearLayout.LayoutParams(dp(10),1));
    Button statsB=btn("📊 পড়ার হিসাব",Color.WHITE,PURPLE);frow.addView(statsB,new LinearLayout.LayoutParams(0,-2,1));
    statsB.setOnClickListener(v->showStats());
    if(!allTags().isEmpty()){
      body.addView(tv("🏷️ Tag অনুযায়ী",13,PURPLE,true),lp(-1,-2,14));
      HorizontalScrollView hs3=new HorizontalScrollView(this);hs3.setHorizontalScrollBarEnabled(false);
      LinearLayout tchips=row();pad(tchips,0,8,0,4);hs3.addView(tchips);body.addView(hs3);
      List<String> tall=new ArrayList<>();tall.add("সব tag");tall.addAll(allTags());
      for(String b:tall){String label=b.equals("সব tag")?b:"#"+b;
        TextView c=tv(label,13,b.equals(filterTag)?Color.WHITE:NAVY,true);
        c.setBackground(b.equals(filterTag)?grad(AMBER,0xFFEA580C,20):cardBg(cardC(),20));pad(c,16,9,16,9);c.setMinHeight(dp(44));c.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);tchips.addView(c,cp);
        c.setOnClickListener(v->{filterTag=b;showHome();});}
    }
    // revision due / upcoming
    List<JSONObject> rev=new ArrayList<>();
    for(JSONObject o:list())if(o.optLong("remindAt")>0)rev.add(o);
    Collections.sort(rev,(a,b)->Long.compare(a.optLong("remindAt"),b.optLong("remindAt")));
    if(!rev.isEmpty()){
      body.addView(tv("🔔 Revision",15,PURPLE,true),lp(-1,-2,16));
      int shown=0;
      for(JSONObject o:rev){if(shown>=5)break;shown++;
        boolean due=o.optLong("remindAt")<=System.currentTimeMillis();
        LinearLayout rc=row();rc.setBackground(cardBg(cardC(),16));pad(rc,14,12,14,12);
        LinearLayout rt=col();rc.addView(rt,new LinearLayout.LayoutParams(0,-2,1));
        rt.addView(tv((due?"⏰ আজ পড়ো: ":"🔔 ")+o.optString("title"),15,NAVY,true));
        rt.addView(tv(o.optString("subject")+" › "+o.optString("topic")+"  •  "+remindText(o),12,MUT,false));
        Button done=btn("হয়ে গেছে ✓",Color.WHITE,0xFF059669);done.setTextSize(12);rc.addView(done);
        done.setOnClickListener(v->{completeReview(o);showHome();});
        rc.setOnClickListener(v->showDetail(o));
        body.addView(rc,lp(-1,-2,8));}
    }
    LinearLayout actions=row();body.addView(actions,lp(-1,-2,10));
    Button imp=btn("🔗 কোড দিয়ে নোট আনুন",Color.WHITE,NAVY);actions.addView(imp,new LinearLayout.LayoutParams(0,-2,1));
    imp.setOnClickListener(v->askImport());
    View g3=new View(this);actions.addView(g3,new LinearLayout.LayoutParams(dp(10),1));
    Button drive=btn("☁️ Google Drive",Color.WHITE,NAVY);actions.addView(drive,new LinearLayout.LayoutParams(0,-2,1));
    drive.setOnClickListener(v->showDrive());
    Button board=btn("🎨 আঁকার বোর্ড — আঙুল দিয়ে লেখো / আঁকো",Color.WHITE,PURPLE);
    body.addView(board,lp(-1,dp(50),10));
    board.setOnClickListener(v->showBoard(null,false));
    LinearLayout brow=row();body.addView(brow,lp(-1,-2,10));
    Button bk=btn("💾 Backup নাও",Color.WHITE,NAVY);brow.addView(bk,new LinearLayout.LayoutParams(0,-2,1));
    bk.setOnClickListener(v->exportBackup());
    View bgap=new View(this);brow.addView(bgap,new LinearLayout.LayoutParams(dp(10),1));
    Button rs=btn("♻️ Backup ফেরাও",Color.WHITE,NAVY);brow.addView(rs,new LinearLayout.LayoutParams(0,-2,1));
    rs.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("*/*");
      try{startActivityForResult(i,13);}catch(Exception e){toast("ফাইল বেছে নেওয়া গেল না");}});

    LinearLayout irow=row();body.addView(irow,lp(-1,-2,10));
    Button impTxt=btn("📥 লেখা ফাইল আনো",Color.WHITE,NAVY);irow.addView(impTxt,new LinearLayout.LayoutParams(0,-2,1));
    impTxt.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("text/*");
      i.addCategory(Intent.CATEGORY_OPENABLE);
      try{startActivityForResult(i,25);}catch(Exception e){toast("ফাইল বেছে নেওয়া গেল না");}});
    View igap=new View(this);irow.addView(igap,new LinearLayout.LayoutParams(dp(10),1));
    Button expTxt=btn("📤 সব নোট লেখায় পাঠাও",Color.WHITE,NAVY);irow.addView(expTxt,new LinearLayout.LayoutParams(0,-2,1));
    expTxt.setOnClickListener(v->exportAllText());

    LinearLayout xrow=row();body.addView(xrow,lp(-1,-2,10));
    Button sortB=btn("↕️ সাজানো",Color.WHITE,NAVY);xrow.addView(sortB,new LinearLayout.LayoutParams(0,-2,1));
    sortB.setOnClickListener(v->showSort());
    View xgap=new View(this);xrow.addView(xgap,new LinearLayout.LayoutParams(dp(10),1));
    Button trashB=btn("🗑️ Trash ("+trashList().size()+")",Color.WHITE,NAVY);xrow.addView(trashB,new LinearLayout.LayoutParams(0,-2,1));
    trashB.setOnClickListener(v->showTrash());
    Button archB=btn("🗄️ Archive ("+archiveList().size()+") — পুরোনো নোট আলাদা রাখো",Color.WHITE,PURPLE);
    body.addView(archB,lp(-1,dp(50),10));archB.setOnClickListener(v->showArchive());
    listBox=col();body.addView(listBox);
    renderList();

    FrameLayout frame=new FrameLayout(this);frame.addView(sv);
    Button fab=btn("＋  নতুন নোট",PURPLE,Color.WHITE);fab.setTextSize(16);
    FrameLayout.LayoutParams fp=new FrameLayout.LayoutParams(-2,dp(56));fp.gravity=Gravity.BOTTOM|Gravity.END;fp.setMargins(0,0,dp(18),dp(22));
    frame.addView(fab,fp);fab.setOnClickListener(v->showEditor(null));
    setContentView(frame);atHome=true;
  }
  LinearLayout listBox;
  View statCard(String icon,String big,String small){LinearLayout c=col();c.setBackground(cardBg(Color.WHITE,16));pad(c,14,14,14,14);c.setGravity(Gravity.CENTER);
    c.addView(tv(icon,20,NAVY,false));c.addView(tv(big,20,NAVY,true));c.addView(tv(small,12,MUT,false));return c;}

  void renderList(){if(listBox==null)return;listBox.removeAllViews();
    Map<String,List<JSONObject>> groups=new LinkedHashMap<>();
    for(JSONObject o:list()){
      if(!filterBook.equals("সব বই")&&!o.optString("book").equals(filterBook))continue;
      if(!filterSubject.equals("সব বিষয়")&&!o.optString("subject").equals(filterSubject))continue;
      if(favOnly&&!o.optBoolean("fav"))continue;
      if(!filterTag.equals("সব tag")&&!tagsOf(o).contains(filterTag))continue;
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
      ||!filterSubject.equals("সব বিষয়")||!filterTag.equals("সব tag");
    LinearLayout rh=row();listBox.addView(rh,lp(-1,-2,16));
    rh.addView(tv("📝 "+found+"টা নোট"+(filtered?" (filter করা)":""),15,NAVY,true),
      new LinearLayout.LayoutParams(0,-2,1));
    if(filtered){Button clr=btn("✕ সব filter মুছো",Color.WHITE,0xFFDC2626);clr.setTextSize(12);
      clr.setContentDescription("সব filter মুছে ফেলো");rh.addView(clr);
      clr.setOnClickListener(v->{query="";favOnly=false;filterBook="সব বই";
        filterSubject="সব বিষয়";filterTag="সব tag";showHome();});}
    if(groups.isEmpty()){TextView e=tv(filtered?"এই খোঁজে কোনো নোট পাওয়া যায়নি।\nওপরের ✕ চাপ দিয়ে সব নোট দেখো।"
        :"কোনো নোট পাওয়া যায়নি।\n＋ নতুন নোট চাপ দিয়ে প্রথম নোট বানাও।",15,MUT,false);
      e.setGravity(Gravity.CENTER);pad(e,20,40,20,20);listBox.addView(e);return;}
    for(Map.Entry<String,List<JSONObject>> en:groups.entrySet()){
      TextView h=tv("📖  "+en.getKey(),14,PURPLE,true);listBox.addView(h,lp(-1,-2,18));
      for(JSONObject o:en.getValue())listBox.addView(noteCard(o),lp(-1,-2,10));
    }
  }
  View noteCard(JSONObject o){LinearLayout c=row();c.setBackground(cardBg(Color.WHITE,16));pad(c,14,14,14,14);
    String img=o.optString("img");
    if(!img.isEmpty()){File f=new File(getFilesDir(),img);
      if(f.exists()){ImageView iv=new ImageView(this);iv.setImageBitmap(decodeSampled(f,192));iv.setContentDescription(o.optString("title"));
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);iv.setBackground(cardBg(0xFFF1F5F9,10));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(64),dp(64));p.rightMargin=dp(12);c.addView(iv,p);}}
    LinearLayout t=col();c.addView(t,new LinearLayout.LayoutParams(0,-2,1));
    t.addView(tv((o.optBoolean("pin")?"📌 ":"")+(o.optBoolean("fav")?"⭐ ":"")+("mastered".equals(o.optString("mastery"))?"✅ ":"")+o.optString("title"),16,NAVY,true));
    String body=o.optString("body");if(body.length()>90)body=body.substring(0,90)+"…";
    if(!body.isEmpty())t.addView(tv(body,13,MUT,false));
    String date=new SimpleDateFormat("d MMM yyyy",Locale.ENGLISH).format(new Date(o.optLong("ts")));
    int pc=pages(o).size();
    if(!tagsOf(o).isEmpty()){StringBuilder tb=new StringBuilder();
      for(String tg:tagsOf(o))tb.append("#").append(tg).append("  ");
      t.addView(tv(tb.toString().trim(),12,0xFFD97706,true));}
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
      "✏️ বদলাও","📄 কপি বানাও","🗄️ Archive-এ রাখো","🗑️ Trash-এ পাঠাও"};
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
        else if(w==4){o.put("archived",true);save();toast("Archive-এ গেছে 🗄️");showHome();}
        else{o.put("trash",true);save();toast("Trash-এ গেছে");showHome();}
      }catch(Exception e){toast("হয়নি");}})
      .setNegativeButton("বাতিল",null).show();
  }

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
    root.addView(tv("বই, বিষয় আর টপিক দিলে নোটটা নিজে থেকেই সাজানো জায়গায় থাকবে।",13,MUT,false),lp(-1,-2,8));
    fBook=field(root,"📚 বই","যেমন: HSC পদার্থবিজ্ঞান ১ম পত্র",o==null?"":o.optString("book"),false);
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
    if(req==13&&data!=null&&data.getData()!=null){importBackup(data.getData());return;}
    if(req==25&&data!=null&&data.getData()!=null){importTextFile(data.getData());return;}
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
    Button share=btn("🔗  শেয়ার লিংক বানাও",PURPLE,Color.WHITE);share.setTextSize(16);
    root.addView(share,lp(-1,dp(54),18));share.setOnClickListener(v->shareLink(o,share));
    root.addView(tv("লিংক পাঠালে অন্যরা এই নোটটাই দেখতে পাবে। ছবি compress করে পাঠানো হয়, তাই ফ্রি storage-এ অনেক নোট ধরে।",12,MUT,false),lp(-1,-2,8));
    LinearLayout r2=row();root.addView(r2,lp(-1,-2,14));
    Button drive=btn("☁️ Drive-এ রাখো",Color.WHITE,NAVY);r2.addView(drive,new LinearLayout.LayoutParams(0,-2,1));
    drive.setOnClickListener(v->shareToDrive(o));
    View gg=new View(this);r2.addView(gg,new LinearLayout.LayoutParams(dp(10),1));
    Button edit=btn("✏️ বদলাও",Color.WHITE,NAVY);r2.addView(edit,new LinearLayout.LayoutParams(0,-2,1));
    edit.setOnClickListener(v->showEditor(o));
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
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    setContentView(sv);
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
  void showInfo(){
    new AlertDialog.Builder(this).setTitle("নোটখাতা v2.4.0 — কীভাবে কাজ করে")
      .setMessage("• নোট সাজানো থাকে: বই › বিষয় › টপিক\n"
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
        +"• নোট কার্ডে চেপে ধরে রাখলে (long-press) Pin/প্রিয়/বদলাও/কপি/Trash — দ্রুত কাজ করা যায়; নোট সেভ এখন সুরক্ষিত (হঠাৎ ফোন বন্ধ হলেও আগের কপি থেকে ফিরে আসে)\n\n"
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
  // ---------- v2.5.0: daily goal, badges, subject progress ----------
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

  void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
