package com.plabon.studynotes;

import android.app.AlertDialog;
import android.content.ClipData;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Random;
import org.json.JSONObject;

// v11.4.0: Chemistry Constants পর্দা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class ChemConstantsScreen {
  // {দল, কার্ড (ধ্রুবক → মান), কুইজ প্রশ্ন, ঠিক মান, সূত্র/কোথায় লাগে, বাংলা মানে, টিপস, ভুল বিকল্প ১, ২, ৩}
  static String[][] CHEM_CONSTANTS; // v11.4.0: lazy, static init সীমা এড়াতে
  static String[][] chemConstants(){if(CHEM_CONSTANTS==null)CHEM_CONSTANTS=chemConstantsData();return CHEM_CONSTANTS;} // v11.4.0: নিজের data method-ই ডাকে
  static String[][] chemConstantsData(){return ChemConstantsData.data();} // v11.4.0: ডেটা আলাদা ক্লাসে
  static String chemConstantsQuery=""; // v11.4.0
  static int chemConstantsCount(String g){int n=0;for(String[] t:chemConstants())if(t[0].equals(g))n++;return n;} // v11.4.0
  static View tile(MainActivity a){return a.tile("🧪",ChemConstantsData.t(25),ChemConstantsData.t(10),0xFF0F766E,()->show(a));} // v11.4.0
  static Button formulaEntry(MainActivity a){int best=a.prefs().getInt(ChemConstantsData.t(7),0); // v11.4.0
    Button b=a.btn(ChemConstantsData.t(11)+(best>0?" (কুইজে সেরা "+best+"/৫)":""),Color.WHITE,0xFF0F766E); // v11.4.0
    b.setTextSize(13); // v11.4.0
    b.setContentDescription(ChemConstantsData.t(12)+(best>0?", কুইজে সেরা ফল পাঁচে "+best:"")); // v11.4.0
    b.setOnClickListener(v->show(a));return b;} // v11.4.0
  static void showQuiz(MainActivity a){showQuiz(a,1,0,new java.util.LinkedHashSet<>(),new ArrayList<>());} // v11.4.0
  static void showQuiz(MainActivity a,int qNo,int score,java.util.Set<String> used,java.util.List<String[]> wrong){ // v11.4.0
    int total=Math.min(5,chemConstants().length); // v11.4.0
    if(qNo>total){int best=Math.max(score,a.prefs().getInt(ChemConstantsData.t(7),0)); // v11.4.0
      a.prefs().edit().putInt(ChemConstantsData.t(7),best).apply(); // v11.4.0
      StringBuilder msg=new StringBuilder(score==total?ChemConstantsData.t(2) // v11.4.0
        :score>=3?"ভালো হয়েছে — ভুলগুলো নিচে আছে, কার্ডের টিপসটা আবার দেখো।" // v11.4.0
        :ChemConstantsData.t(3)); // v11.4.0
      for(String[] t:wrong)msg.append("\n• ").append(t[2]) // v11.4.0
        .append("\n  → ").append(t[3]).append(" — ").append(t[1]); // v11.4.0
      new AlertDialog.Builder(a).setTitle(ChemConstantsData.t(15)+score+"/"+total) // v11.4.0
        .setMessage(msg+"\n\n🏆 সেরা ফল: "+best+"/"+total) // v11.4.0
        .setPositiveButton("👉 আবার খেলো",(d,x)->showQuiz(a)) // v11.4.0
        .setNegativeButton("তালিকায় ফিরো",(d,x)->show(a)).show();return;} // v11.4.0
    java.util.List<String[]> pool=new ArrayList<>(); // v11.4.0
    for(String[] t:chemConstants())if(!used.contains(t[2]))pool.add(t); // v11.4.0
    if(pool.isEmpty()){showQuiz(a,total+1,score,used,wrong);return;} // v11.4.0
    String[] t=pool.get(new Random().nextInt(pool.size()));used.add(t[2]); // v11.4.0
    java.util.List<String> opts=new ArrayList<>(java.util.Arrays.asList(t[3],t[7],t[8],t[9])); // v11.4.0
    java.util.Collections.shuffle(opts); // v11.4.0
    CharSequence[] items=opts.toArray(new CharSequence[0]); // v11.4.0
    new AlertDialog.Builder(a) // v11.4.0
      .setTitle("👉 প্রশ্ন "+qNo+"/"+total+"  •  স্কোর "+score) // v11.4.0
      .setMessage(t[2]) // v11.4.0
      .setItems(items,(d,which)->{boolean ok=opts.get(which).equals(t[3]); // v11.4.0
        if(!ok)wrong.add(t); // v11.4.0
        new AlertDialog.Builder(a) // v11.4.0
          .setTitle(ok?"✅ ঠিক!":"❌ হয়নি") // v11.4.0
          .setMessage((ok?"":"তুমি বেছেছিলে: "+opts.get(which)+"\n\n") // v11.4.0
            +"ঠিক মান: "+t[3]+"\nকার্ড: "+t[1]+"\nসূত্র: "+t[4]+"\nমানে: "+t[5]+"\nটিপস: "+t[6]) // v11.4.0
          .setPositiveButton(qNo>=total?"🏁 ফল দেখো":"পরের প্রশ্ন ▶", // v11.4.0
            (d2,x2)->showQuiz(a,qNo+1,score+(ok?1:0),used,wrong)) // v11.4.0
          .setNegativeButton("বন্ধ",(d2,x2)->show(a)).show();}) // v11.4.0
      .setNegativeButton("বন্ধ",(d,x)->show(a)).show();} // v11.4.0
  static void show(MainActivity a){ // v11.4.0
    chemConstantsQuery=a.prefs().getString(ChemConstantsData.t(8),chemConstantsQuery); // v11.4.0
    int dFilter=a.prefs().getInt(ChemConstantsData.t(9),0);if(dFilter<0||dFilter>3)dFilter=0; // v11.4.0
    final int filterF=dFilter; // v11.4.0
    ScrollView sv=new ScrollView(a);sv.setBackgroundColor(a.bgC()); // v11.4.0
    LinearLayout root=a.col();a.pad(root,18,22,18,40);sv.addView(root); // v11.4.0
    LinearLayout hr=a.row();root.addView(hr); // v11.4.0
    Button back=a.btn("←",Color.WHITE,MainActivity.NAVY);back.setMinWidth(a.dp(48));back.setMinHeight(a.dp(48)); // v11.4.0
    back.setContentDescription("ফিরে যাও");hr.addView(back); // v11.4.0
    back.setOnClickListener(v->a.showHome()); // v11.4.0
    hr.addView(a.tv(ChemConstantsData.t(16),22,MainActivity.NAVY,true)); // v11.4.0
    root.addView(a.tv(ChemConstantsData.t(1),13,MainActivity.MUT,false),a.lp(-1,-2,10)); // v11.4.0
    int quizBest=a.prefs().getInt(ChemConstantsData.t(7),0); // v11.4.0
    Button quiz=a.btn(ChemConstantsData.t(17)+(quizBest>0?" (সেরা "+quizBest+"/৫)":""),0xFF0F766E,Color.WHITE); // v11.4.0
    quiz.setTextSize(14); // v11.4.0
    quiz.setContentDescription(ChemConstantsData.t(18)+(quizBest>0?", সেরা ফল পাঁচে "+quizBest:"")); // v11.4.0
    root.addView(quiz,a.lp(-1,a.dp(52),14)); // v11.4.0
    quiz.setOnClickListener(v->showQuiz(a)); // v11.4.0
    LinearLayout goRow=a.row();root.addView(goRow,a.lp(-1,-2,10)); // v11.4.0
    Button toChem=a.btn("⚗️ রসায়নের টুলে যাও",Color.WHITE,0xFF059669);toChem.setTextSize(13); // v11.4.0
    toChem.setContentDescription("রসায়নের টুলে যাও, মোলার ভর ও pH হিসাব করো"); // v11.4.0
    goRow.addView(toChem,new LinearLayout.LayoutParams(0,a.dp(48),1)); // v11.4.0
    toChem.setOnClickListener(v->a.showChemTools()); // v11.4.0
    View goGap=new View(a);goRow.addView(goGap,new LinearLayout.LayoutParams(a.dp(8),1)); // v11.4.0
    Button toPhys=a.btn("🔬 Physics Constants",Color.WHITE,0xFF4338CA);toPhys.setTextSize(13); // v11.4.0
    toPhys.setContentDescription("Physics Constants-এ যাও, ভৌত ধ্রুবকের মান শেখো"); // v11.4.0
    goRow.addView(toPhys,new LinearLayout.LayoutParams(0,a.dp(48),1)); // v11.4.0
    toPhys.setOnClickListener(v->a.showConstants()); // v11.4.0
    Button toPer=a.btn("🧪 পর্যায় সারণিতে যাও",Color.WHITE,0xFF0369A1);toPer.setTextSize(13); // v11.4.0
    toPer.setContentDescription("পর্যায় সারণিতে যাও, মৌল ও প্রতীক শেখো"); // v11.4.0
    root.addView(toPer,a.lp(-1,a.dp(48),10)); // v11.4.0
    toPer.setOnClickListener(v->a.showPeriodic()); // v11.4.0
    String[] fl={"সব",ChemConstantsData.t(4),ChemConstantsData.t(5),ChemConstantsData.t(6)}; // v11.4.0
    int[] fc={chemConstants().length,chemConstantsCount(ChemConstantsData.t(4)),chemConstantsCount(ChemConstantsData.t(5)),chemConstantsCount(ChemConstantsData.t(6))}; // v11.4.0
    LinearLayout chips=a.row();root.addView(chips,a.lp(-1,-2,14)); // v11.4.0
    for(int i=0;i<4;i++){final int fi=i; // v11.4.0
      TextView c=a.chipView(fl[i]+" ("+fc[i]+")",filterF==i);c.setTextSize(9); // v11.4.0
      c.setContentDescription(fl[i]+" কার্ড দেখাও, "+fc[i]+"টা"+(filterF==i?", বাছা আছে":"")); // v11.4.0
      LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1); // v11.4.0
      if(i<3)cp.rightMargin=a.dp(8);chips.addView(c,cp); // v11.4.0
      c.setOnClickListener(v->{a.prefs().edit().putInt(ChemConstantsData.t(9),fi).apply();show(a);});} // v11.4.0
    EditText search=a.inputField(ChemConstantsData.t(19)); // v11.4.0
    search.setText(chemConstantsQuery);root.addView(search,a.lp(-1,-2,12)); // v11.4.0
    TextView count=a.tv("",12,MainActivity.MUT,false);root.addView(count,a.lp(-1,-2,8)); // v11.4.0
    Button clear=a.btn("✕ খোঁজা ও filter ছেড়ে সব দেখাও",Color.WHITE,MainActivity.PURPLE);clear.setTextSize(13); // v11.4.0
    clear.setContentDescription(ChemConstantsData.t(20));clear.setVisibility(View.GONE); // v11.4.0
    root.addView(clear,a.lp(-1,a.dp(48),8)); // v11.4.0
    clear.setOnClickListener(v->{chemConstantsQuery=""; // v11.4.0
      a.prefs().edit().putString(ChemConstantsData.t(8),"").putInt(ChemConstantsData.t(9),0).apply();show(a);}); // v11.4.0
    String[] shownTxt={""};int[] shownN={0}; // v11.4.0
    Button copyShown=a.btn("📋 দেখানো তালিকা কপি করো",Color.WHITE,MainActivity.PURPLE); // v11.4.0
    copyShown.setTextSize(13);copyShown.setVisibility(View.GONE); // v11.4.0
    copyShown.setContentDescription(ChemConstantsData.t(21)); // v11.4.0
    root.addView(copyShown,a.lp(-1,a.dp(48),8)); // v11.4.0
    copyShown.setOnClickListener(v->{if(shownTxt[0].isEmpty()){a.toast("কপি করার মতো কিছু নেই");return;} // v11.4.0
      android.content.ClipboardManager cm=(android.content.ClipboardManager)a.getSystemService(a.CLIPBOARD_SERVICE); // v11.4.0
      cm.setPrimaryClip(ClipData.newPlainText(ChemConstantsData.t(27), // v11.4.0
        ChemConstantsData.t(22)+shownN[0]+"টা\n\n"+shownTxt[0])); // v11.4.0
      a.toast(shownN[0]+"টার তালিকা কপি হয়েছে 📋");}); // v11.4.0
    LinearLayout listBox=a.col();root.addView(listBox); // v11.4.0
    Runnable[] renderBox=new Runnable[1]; // v11.4.0
    Runnable render=()->{listBox.removeAllViews();String q=chemConstantsQuery.trim();int shown=0; // v11.4.0
      StringBuilder sb=new StringBuilder(); // v11.4.0
      for(String[] t:chemConstants()){ // v11.4.0
        if(filterF>0&&!fl[filterF].equals(t[0]))continue; // v11.4.0
        if(!a.matchesNorm(t[0]+" "+t[1]+" "+t[2]+" "+t[3]+" "+t[4]+" "+t[5]+" "+t[6],q))continue; // v11.4.0
        shown++; // v11.4.0
        sb.append(shown).append(". ").append(t[0]).append(" — ").append(t[1]) // v11.4.0
          .append("\n   ").append(t[4]) // v11.4.0
          .append("\n   টিপস: ").append(t[6]).append("\n\n"); // v11.4.0
        LinearLayout card=a.col();card.setBackground(a.cardBg(a.cardC(),16));a.pad(card,16,12,16,12); // v11.4.0
        listBox.addView(card,a.lp(-1,-2,10)); // v11.4.0
        card.addView(a.tv(t[1],16,MainActivity.NAVY,true)); // v11.4.0
        card.addView(a.tv(t[0]+"  •  কুইজের ঠিক মান: "+t[3],13,0xFF0F766E,true),a.lp(-1,-2,5)); // v11.4.0
        card.addView(a.tv("সূত্র: "+t[4],14,MainActivity.MUT,false),a.lp(-1,-2,4)); // v11.4.0
        card.addView(a.tv("মানে: "+t[5]+"  টিপস: "+t[6],13,MainActivity.MUT,false),a.lp(-1,-2,4)); // v11.4.0
        LinearLayout br=a.row();card.addView(br,a.lp(-1,-2,10)); // v11.4.0
        String txt=ChemConstantsData.t(23)+t[0]+"): "+t[1]+"\nসূত্র: "+t[4]+"\nঠিক মান: "+t[3]+"\nমানে: "+t[5]+"\nটিপস: "+t[6]; // v11.4.0
        String title=ChemConstantsData.t(24)+t[1]; // v11.4.0
        Button copy=a.btn("📋 কপি",Color.WHITE,MainActivity.NAVY);copy.setTextSize(13); // v11.4.0
        copy.setContentDescription(title+" কপি করো"); // v11.4.0
        br.addView(copy,new LinearLayout.LayoutParams(0,-2,1)); // v11.4.0
        View g=new View(a);br.addView(g,new LinearLayout.LayoutParams(a.dp(8),1)); // v11.4.0
        boolean already=a.vocabSaved(title); // v11.4.0
        Button saveB=a.btn(already?"✓ নোটে আছে":"📝 নোটে সেভ",already?0xFF059669:MainActivity.PURPLE,Color.WHITE);saveB.setTextSize(13); // v11.4.0
        saveB.setContentDescription(already?title+" আগেই নোটে আছে":title+" নোটে সেভ করো"); // v11.4.0
        br.addView(saveB,new LinearLayout.LayoutParams(0,-2,1)); // v11.4.0
        copy.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)a.getSystemService(a.CLIPBOARD_SERVICE); // v11.4.0
          cm.setPrimaryClip(ClipData.newPlainText(ChemConstantsData.t(28),txt));a.toast("কপি হয়েছে 📋");}); // v11.4.0
        saveB.setOnClickListener(v->{if(a.vocabSaved(title)){a.toast("এটা আগেই নোটে আছে ✓");return;} // v11.4.0
          try{JSONObject o=new JSONObject();o.put("id",System.currentTimeMillis()); // v11.4.0
          o.put("book","বিজ্ঞান");o.put("subject","রসায়ন");o.put("topic",ChemConstantsData.t(25)); // v11.4.0
          o.put("title",title);o.put("body",txt);o.put("tags",ChemConstantsData.t(29)); // v11.4.0
          o.put("ts",System.currentTimeMillis());o.put("createdAt",System.currentTimeMillis()); // v11.4.0
          a.notes.put(o);a.save();a.toast(ChemConstantsData.t(26));renderBox[0].run();}catch(Exception e){a.toast("সেভ হয়নি");}});} // v11.4.0
      count.setText(shown+" / "+chemConstants().length+"টা দেখাচ্ছে"+(filterF!=0?" — filter: "+fl[filterF]:"") // v11.4.0
        +(q.isEmpty()?"":" — খোঁজা: “"+chemConstantsQuery.trim()+"”")); // v11.4.0
      clear.setVisibility((!q.isEmpty()||filterF!=0)?View.VISIBLE:View.GONE); // v11.4.0
      shownTxt[0]=sb.toString().trim();shownN[0]=shown; // v11.4.0
      copyShown.setVisibility(shown>0?View.VISIBLE:View.GONE); // v11.4.0
      copyShown.setText("📋 দেখানো "+shown+"টার তালিকা কপি করো"); // v11.4.0
      if(shown==0)listBox.addView(a.tv("কিছু মিলল না। অন্য শব্দ লিখে খোঁজো — বা ✕ চেপে সব দেখাও।",14,MainActivity.MUT,false),a.lp(-1,-2,16));}; // v11.4.0
    renderBox[0]=render; // v11.4.0
    search.addTextChangedListener(new TextWatcher(){ // v11.4.0
      public void beforeTextChanged(CharSequence a,int b,int c,int d){} // v11.4.0
      public void onTextChanged(CharSequence cs,int b,int c,int d){chemConstantsQuery=cs.toString(); // v11.4.0
        a.prefs().edit().putString(ChemConstantsData.t(8),chemConstantsQuery).apply();render.run();} // v11.4.0
      public void afterTextChanged(Editable a){}}); // v11.4.0
    render.run();a.setContentView(sv);} // v11.4.0
}
