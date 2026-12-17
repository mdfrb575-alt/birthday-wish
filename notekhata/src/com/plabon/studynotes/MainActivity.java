package com.plabon.studynotes;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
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
  String filterBook="সব বই", query="";
  JSONObject editing=null, current=null;
  Bitmap pendingBmp=null; boolean pendingDirty=false;
  EditText fBook,fSubject,fTopic,fTitle,fBody; ImageView fPreview;
  static final int REQ_GALLERY=11, REQ_CAMERA=12;

  int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
  GradientDrawable grad(int a,int b,float r){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b});g.setCornerRadius(dp((int)r));return g;}
  GradientDrawable cardBg(int c,float r){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp((int)r));g.setStroke(dp(1),0xFFE2E8F0);return g;}
  TextView tv(String s,float sp,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);t.setLineSpacing(0,1.25f);return t;}
  Button btn(String s,int bg,int fg){Button b=new Button(this);b.setText(s);b.setTextColor(fg);b.setTextSize(15);b.setTypeface(Typeface.DEFAULT_BOLD);b.setAllCaps(false);b.setBackground(bg==PURPLE?grad(PURPLE,BLUE,14):cardBg(bg,14));b.setPadding(dp(16),dp(10),dp(16),dp(10));return b;}
  LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
  LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
  void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
  LinearLayout.LayoutParams lp(int w,int h,int mt){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w,h);p.topMargin=dp(mt);return p;}

  @Override protected void onCreate(Bundle s){super.onCreate(s);load();
    Uri data=getIntent().getData();
    if(data!=null && data.getQueryParameter("n")!=null){showHome();importCode(data.getQueryParameter("n"));}
    else showHome();
  }
  @Override public void onBackPressed(){showHome();}

  // ---------- storage ----------
  File notesFile(){return new File(getFilesDir(),"notes.json");}
  void load(){try{File f=notesFile();
    if(f.exists()){notes=new JSONArray(readAll(new FileInputStream(f)));}
    else{seed();save();}
  }catch(Exception e){notes=new JSONArray();}}
  void save(){try{FileOutputStream o=new FileOutputStream(notesFile());o.write(notes.toString().getBytes("UTF-8"));o.close();}catch(Exception e){}}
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
  List<JSONObject> list(){List<JSONObject> r=new ArrayList<>();for(int i=0;i<notes.length();i++)r.add(notes.optJSONObject(i));
    Collections.sort(r,(a,b)->Long.compare(b.optLong("ts"),a.optLong("ts")));return r;}
  Set<String> books(){LinkedHashSet<String> s=new LinkedHashSet<>();for(JSONObject o:list())s.add(o.optString("book"));return s;}

  // ---------- home ----------
  void showHome(){
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(BG);
    LinearLayout root=col();sv.addView(root);
    // header
    LinearLayout head=col();head.setBackground(grad(0xFF4C1D95,BLUE,0));pad(head,20,26,20,22);root.addView(head);
    LinearLayout hr=row();head.addView(hr);
    TextView logo=tv("📓",30,Color.WHITE,false);hr.addView(logo);
    LinearLayout ht=col();ht.setPadding(dp(10),0,0,0);hr.addView(ht);
    ht.addView(tv("নোটখাতা",27,Color.WHITE,true));
    ht.addView(tv("বই › বিষয় › টপিক — সব নোট সাজানো",13,0xFFDDD6FE,false));
    TextView info=tv("ⓘ",22,Color.WHITE,true);info.setPadding(dp(14),0,0,0);
    LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-2,-2);ip.weight=1;View sp=new View(this);hr.addView(sp,ip);hr.addView(info);
    info.setOnClickListener(v->showInfo());
    EditText search=new EditText(this);search.setHint("🔍  নোট, টপিক বা বিষয় খুঁজুন…");search.setText(query);
    search.setBackground(cardBg(Color.WHITE,14));search.setTextSize(15);pad(search,16,12,16,12);
    head.addView(search,lp(-1,-2,16));
    search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}
      public void onTextChanged(CharSequence a,int b,int c,int d){query=a.toString();renderList();}
      public void afterTextChanged(Editable a){}});

    LinearLayout body=col();pad(body,16,16,16,110);root.addView(body);
    // stats
    LinearLayout stats=row();body.addView(stats);
    stats.addView(statCard("📚",books().size()+"","বই"),new LinearLayout.LayoutParams(0,-2,1));
    View g1=new View(this);stats.addView(g1,new LinearLayout.LayoutParams(dp(10),1));
    stats.addView(statCard("📝",notes.length()+"","নোট"),new LinearLayout.LayoutParams(0,-2,1));
    View g2=new View(this);stats.addView(g2,new LinearLayout.LayoutParams(dp(10),1));
    stats.addView(statCard("☁️","ফ্রি","শেয়ার লিংক"),new LinearLayout.LayoutParams(0,-2,1));

    // book chips
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);
    LinearLayout chips=row();pad(chips,0,16,0,4);hs.addView(chips);body.addView(hs);
    List<String> all=new ArrayList<>();all.add("সব বই");all.addAll(books());
    for(String b:all){TextView c=tv(b,13,b.equals(filterBook)?Color.WHITE:NAVY,true);
      c.setBackground(b.equals(filterBook)?grad(PURPLE,BLUE,20):cardBg(Color.WHITE,20));pad(c,16,9,16,9);
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2);cp.rightMargin=dp(8);chips.addView(c,cp);
      c.setOnClickListener(v->{filterBook=b;showHome();});}

    LinearLayout actions=row();body.addView(actions,lp(-1,-2,10));
    Button imp=btn("🔗 কোড দিয়ে নোট আনুন",Color.WHITE,NAVY);actions.addView(imp,new LinearLayout.LayoutParams(0,-2,1));
    imp.setOnClickListener(v->askImport());
    View g3=new View(this);actions.addView(g3,new LinearLayout.LayoutParams(dp(10),1));
    Button drive=btn("☁️ Google Drive",Color.WHITE,NAVY);actions.addView(drive,new LinearLayout.LayoutParams(0,-2,1));
    drive.setOnClickListener(v->showDrive());

    listBox=col();body.addView(listBox);
    renderList();

    FrameLayout frame=new FrameLayout(this);frame.addView(sv);
    Button fab=btn("＋  নতুন নোট",PURPLE,Color.WHITE);fab.setTextSize(16);
    FrameLayout.LayoutParams fp=new FrameLayout.LayoutParams(-2,dp(56));fp.gravity=Gravity.BOTTOM|Gravity.END;fp.setMargins(0,0,dp(18),dp(22));
    frame.addView(fab,fp);fab.setOnClickListener(v->showEditor(null));
    setContentView(frame);
  }
  LinearLayout listBox;
  View statCard(String icon,String big,String small){LinearLayout c=col();c.setBackground(cardBg(Color.WHITE,16));pad(c,14,14,14,14);c.setGravity(Gravity.CENTER);
    c.addView(tv(icon,20,NAVY,false));c.addView(tv(big,20,NAVY,true));c.addView(tv(small,12,MUT,false));return c;}

  void renderList(){if(listBox==null)return;listBox.removeAllViews();
    Map<String,List<JSONObject>> groups=new LinkedHashMap<>();
    for(JSONObject o:list()){
      if(!filterBook.equals("সব বই")&&!o.optString("book").equals(filterBook))continue;
      String hay=(o.optString("book")+" "+o.optString("subject")+" "+o.optString("topic")+" "+o.optString("title")+" "+o.optString("body")).toLowerCase();
      if(!query.trim().isEmpty()&&!hay.contains(query.trim().toLowerCase()))continue;
      String key=o.optString("book")+"  ›  "+o.optString("subject")+"  ›  "+o.optString("topic");
      if(!groups.containsKey(key))groups.put(key,new ArrayList<>());
      groups.get(key).add(o);
    }
    if(groups.isEmpty()){TextView e=tv("কোনো নোট পাওয়া যায়নি।\n＋ নতুন নোট চাপ দিয়ে প্রথম নোট বানাও।",15,MUT,false);
      e.setGravity(Gravity.CENTER);pad(e,20,40,20,20);listBox.addView(e);return;}
    for(Map.Entry<String,List<JSONObject>> en:groups.entrySet()){
      TextView h=tv("📖  "+en.getKey(),14,PURPLE,true);listBox.addView(h,lp(-1,-2,18));
      for(JSONObject o:en.getValue())listBox.addView(noteCard(o),lp(-1,-2,10));
    }
  }
  View noteCard(JSONObject o){LinearLayout c=row();c.setBackground(cardBg(Color.WHITE,16));pad(c,14,14,14,14);
    String img=o.optString("img");
    if(!img.isEmpty()){File f=new File(getFilesDir(),img);
      if(f.exists()){ImageView iv=new ImageView(this);iv.setImageBitmap(BitmapFactory.decodeFile(f.getAbsolutePath()));
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);iv.setBackground(cardBg(0xFFF1F5F9,10));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(64),dp(64));p.rightMargin=dp(12);c.addView(iv,p);}}
    LinearLayout t=col();c.addView(t,new LinearLayout.LayoutParams(0,-2,1));
    t.addView(tv(o.optString("title"),16,NAVY,true));
    String body=o.optString("body");if(body.length()>90)body=body.substring(0,90)+"…";
    if(!body.isEmpty())t.addView(tv(body,13,MUT,false));
    String date=new SimpleDateFormat("d MMM yyyy",Locale.ENGLISH).format(new Date(o.optLong("ts")));
    t.addView(tv((img.isEmpty()?"✍️ টাইপ করা নোট":"📷 ছবির নোট")+"  •  "+date+(o.optBoolean("sample")?"  •  উদাহরণ":""),11,0xFF94A3B8,false));
    c.addView(tv("›",24,MUT,true));
    c.setOnClickListener(v->showDetail(o));return c;
  }

  // ---------- editor ----------
  EditText field(LinearLayout parent,String label,String hint,String val,boolean multi){
    parent.addView(tv(label,13,PURPLE,true),lp(-1,-2,14));
    EditText e=new EditText(this);e.setHint(hint);e.setText(val);e.setTextSize(15);e.setBackground(cardBg(Color.WHITE,12));pad(e,14,12,14,12);
    if(multi){e.setMinLines(6);e.setGravity(Gravity.TOP);}
    parent.addView(e,lp(-1,-2,6));return e;
  }
  void showEditor(JSONObject o){
    editing=o;pendingBmp=null;pendingDirty=false;
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(BG);
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);hr.addView(back);back.setOnClickListener(v->showHome());
    TextView title=tv(o==null?"  নতুন নোট":"  নোট বদলাও",22,NAVY,true);hr.addView(title);
    root.addView(tv("বই, বিষয় আর টপিক দিলে নোটটা নিজে থেকেই সাজানো জায়গায় থাকবে।",13,MUT,false),lp(-1,-2,8));
    fBook=field(root,"📚 বই","যেমন: HSC পদার্থবিজ্ঞান ১ম পত্র",o==null?"":o.optString("book"),false);
    fSubject=field(root,"🎓 বিষয়","যেমন: পদার্থবিজ্ঞান",o==null?"":o.optString("subject"),false);
    fTopic=field(root,"🏷️ টপিক / অধ্যায়","যেমন: ভেক্টর",o==null?"":o.optString("topic"),false);
    fTitle=field(root,"✏️ নোটের শিরোনাম","যেমন: ভেক্টরের মূল সূত্র",o==null?"":o.optString("title"),false);
    fBody=field(root,"📝 নোট লেখো (টাইপ করে)","এখানে তোমার নোট লেখো…",o==null?"":o.optString("body"),true);
    root.addView(tv("📷 ছবি / স্ক্যান যোগ করো",13,PURPLE,true),lp(-1,-2,18));
    LinearLayout pr=row();root.addView(pr,lp(-1,-2,8));
    Button cam=btn("📸 ছবি তোলো",Color.WHITE,NAVY);pr.addView(cam,new LinearLayout.LayoutParams(0,-2,1));
    cam.setOnClickListener(v->{Intent i=new Intent(MediaStore.ACTION_IMAGE_CAPTURE);try{startActivityForResult(i,REQ_CAMERA);}catch(Exception e){toast("ক্যামেরা খোলা গেল না");}});
    View gg=new View(this);pr.addView(gg,new LinearLayout.LayoutParams(dp(10),1));
    Button gal=btn("🖼️ গ্যালারি থেকে",Color.WHITE,NAVY);pr.addView(gal,new LinearLayout.LayoutParams(0,-2,1));
    gal.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("image/*");startActivityForResult(i,REQ_GALLERY);});
    fPreview=new ImageView(this);fPreview.setAdjustViewBounds(true);fPreview.setBackground(cardBg(0xFFF1F5F9,14));
    root.addView(fPreview,lp(-1,-2,12));
    if(o!=null&&!o.optString("img").isEmpty()){File f=new File(getFilesDir(),o.optString("img"));
      if(f.exists())fPreview.setImageBitmap(BitmapFactory.decodeFile(f.getAbsolutePath()));}
    Button saveB=btn("💾  নোট সেভ করো",PURPLE,Color.WHITE);saveB.setTextSize(16);
    root.addView(saveB,lp(-1,dp(54),22));saveB.setOnClickListener(v->saveNote());
    setContentView(sv);
  }
  @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);
    if(res!=RESULT_OK||data==null)return;
    try{Bitmap b=null;
      if(req==REQ_CAMERA&&data.getExtras()!=null)b=(Bitmap)data.getExtras().get("data");
      else if(req==REQ_GALLERY&&data.getData()!=null)b=MediaStore.Images.Media.getBitmap(getContentResolver(),data.getData());
      if(b!=null){pendingBmp=scale(b,1200);pendingDirty=true;if(fPreview!=null)fPreview.setImageBitmap(pendingBmp);toast("ছবি যোগ হয়েছে ✓");}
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
      o.put("book",book);o.put("subject",sub);o.put("topic",topic);o.put("title",title);o.put("body",body);
      o.put("ts",System.currentTimeMillis());o.remove("sample");
      if(pendingDirty&&pendingBmp!=null){String name="img_"+o.optString("id")+".jpg";
        FileOutputStream out=new FileOutputStream(new File(getFilesDir(),name));
        pendingBmp.compress(Bitmap.CompressFormat.JPEG,72,out);out.close();o.put("img",name);}
      save();toast("নোট সেভ হয়েছে ✓");showDetail(o);
    }catch(Exception e){toast("সেভ হয়নি");}
  }

  // ---------- detail ----------
  void showDetail(JSONObject o){current=o;
    ScrollView sv=new ScrollView(this);sv.setBackgroundColor(BG);
    LinearLayout root=col();pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=row();root.addView(hr);
    TextView back=tv("←",26,NAVY,true);hr.addView(back);back.setOnClickListener(v->showHome());
    hr.addView(tv("  "+o.optString("book")+" › "+o.optString("subject")+" › "+o.optString("topic"),12,PURPLE,true));
    LinearLayout card=col();card.setBackground(cardBg(Color.WHITE,18));pad(card,18,18,18,18);root.addView(card,lp(-1,-2,14));
    card.addView(tv(o.optString("title"),22,NAVY,true));
    if(!o.optString("img").isEmpty()){File f=new File(getFilesDir(),o.optString("img"));
      if(f.exists()){ImageView iv=new ImageView(this);iv.setAdjustViewBounds(true);
        iv.setImageBitmap(BitmapFactory.decodeFile(f.getAbsolutePath()));card.addView(iv,lp(-1,-2,14));}}
    if(!o.optString("body").isEmpty())card.addView(tv(o.optString("body"),16,0xFF334155,false),lp(-1,-2,14));
    Button share=btn("🔗  শেয়ার লিংক বানাও",PURPLE,Color.WHITE);share.setTextSize(16);
    root.addView(share,lp(-1,dp(54),18));share.setOnClickListener(v->shareLink(o,share));
    root.addView(tv("লিংক পাঠালে অন্যরা এই নোটটাই দেখতে পাবে। ছবি compress করে পাঠানো হয়, তাই ফ্রি storage-এ অনেক নোট ধরে।",12,MUT,false),lp(-1,-2,8));
    LinearLayout r2=row();root.addView(r2,lp(-1,-2,14));
    Button drive=btn("☁️ Drive-এ রাখো",Color.WHITE,NAVY);r2.addView(drive,new LinearLayout.LayoutParams(0,-2,1));
    drive.setOnClickListener(v->shareToDrive(o));
    View gg=new View(this);r2.addView(gg,new LinearLayout.LayoutParams(dp(10),1));
    Button edit=btn("✏️ বদলাও",Color.WHITE,NAVY);r2.addView(edit,new LinearLayout.LayoutParams(0,-2,1));
    edit.setOnClickListener(v->showEditor(o));
    Button del=btn("🗑️ মুছে ফেলো",Color.WHITE,0xFFDC2626);root.addView(del,lp(-1,-2,12));
    del.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("মুছে ফেলবে?")
      .setMessage("এই নোটটা ফোন থেকে মুছে যাবে। শেয়ার করা লিংক থাকলে সেটা আলাদা থেকে যাবে।")
      .setPositiveButton("মুছো",(d,w)->{deleteNote(o);showHome();}).setNegativeButton("না",null).show());
    setContentView(sv);
  }
  void deleteNote(JSONObject o){JSONArray n=new JSONArray();
    for(int i=0;i<notes.length();i++){JSONObject x=notes.optJSONObject(i);
      if(!x.optString("id").equals(o.optString("id")))n.put(x);}
    notes=n;save();
    if(!o.optString("img").isEmpty())new File(getFilesDir(),o.optString("img")).delete();
    toast("মুছে ফেলা হয়েছে");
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
      d.put("title",o.optString("title"));d.put("body",o.optString("body"));
      if(!o.optString("img").isEmpty()){File f=new File(getFilesDir(),o.optString("img"));
        if(f.exists()){Bitmap b=scale(BitmapFactory.decodeFile(f.getAbsolutePath()),900);
          ByteArrayOutputStream bos=new ByteArrayOutputStream();b.compress(Bitmap.CompressFormat.JPEG,55,bos);
          d.put("img","data:image/jpeg;base64,"+Base64.encodeToString(bos.toByteArray(),Base64.NO_WRAP));}}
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
      o.put("body",d.optString("body"));o.put("ts",System.currentTimeMillis());o.put("img","");
      String img=d.optString("img");
      if(img.startsWith("data:image")){String b64=img.substring(img.indexOf(",")+1);
        byte[] bytes=Base64.decode(b64,Base64.DEFAULT);
        String name="img_"+o.optString("id")+".jpg";
        FileOutputStream out=new FileOutputStream(new File(getFilesDir(),name));out.write(bytes);out.close();o.put("img",name);}
      notes.put(o);save();
      runOnUiThread(()->{toast("নোট এসেছে ✓");showDetail(o);});
    }catch(Exception e){runOnUiThread(()->toast("নোট পাওয়া গেল না — কোডটা দেখো"));}
    }).start();
  }

  // ---------- Drive / info ----------
  void shareToDrive(JSONObject o){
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
    new AlertDialog.Builder(this).setTitle("নোটখাতা — কীভাবে কাজ করে")
      .setMessage("• নোট সাজানো থাকে: বই › বিষয় › টপিক\n"
        +"• টাইপ করে, ছবি তুলে বা গ্যালারি থেকে নোট রাখা যায়\n"
        +"• নোট ফোনেই সেভ থাকে — internet ছাড়াও পড়া যায়\n"
        +"• শেয়ার লিংক বানালে নোটটা compress করে ফ্রি cloud-এ ওঠে, লিংক পাঠালে অন্যরা দেখতে পায়\n"
        +"• নিজের Google Drive-এও রাখা যায় (15 GB ফ্রি)\n\n"
        +"সৎ সীমাবদ্ধতা:\n"
        +"• শুধু ফোনের storage দিয়ে লিংক হয় না — লিংকের জন্য cloud লাগেই\n"
        +"• ফ্রি cloud-এ জায়গা সীমিত (প্রায় 1 GB ≈ compress করা ৫,০০০ ছবি)\n"
        +"• অ্যাপ মুছে ফেললে ফোনের নোট যাবে, তাই গুরুত্বপূর্ণ নোট Drive-এ রেখে দাও")
      .setPositiveButton("ঠিক আছে",null).show();
  }
  void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
