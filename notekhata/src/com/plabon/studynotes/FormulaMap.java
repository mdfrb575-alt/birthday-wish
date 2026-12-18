package com.plabon.studynotes;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;
// v11.47.0: Formula Dependency Map — কোন সূত্র কোন সূত্রের উপর দাঁড়িয়ে,
// আর কোন সূত্র কোথায় কাজে লাগে। মানচিত্রে টেনে সরানো/zoom করা যায়।
final class FormulaMap {
  // {id, নাম, সূত্র, বিষয়, নির্ভর করে (id, কমা দিয়ে)}
  static final String[][] NODES={
    {"vel","বেগ","v = s/t","পদার্থ",""},
    {"acc","ত্বরণ","a = (v-u)/t","পদার্থ","vel"},
    {"motion1","গতির ১ম সমীকরণ","v = u + at","পদার্থ","vel,acc"},
    {"motion2","গতির ২য় সমীকরণ","s = ut + ½at²","পদার্থ","vel,acc"},
    {"motion3","গতির ৩য় সমীকরণ","v² = u² + 2as","পদার্থ","vel,acc,motion1"},
    {"force","বল","F = ma","পদার্থ","acc"},
    {"weight","ওজন","W = mg","পদার্থ","force"},
    {"work","কাজ","W = Fs cosθ","পদার্থ","force"},
    {"ke","গতিশক্তি","Ek = ½mv²","পদার্থ","vel,work"},
    {"pe","বিভবশক্তি","Ep = mgh","পদার্থ","weight,work"},
    {"power","ক্ষমতা","P = W/t = Fv","পদার্থ","work,vel"},
    {"momentum","ভরবেগ","p = mv","পদার্থ","vel,force"},
    {"pressure","চাপ","P = F/A","পদার্থ","force"},
    {"density","ঘনত্ব","ρ = m/V","পদার্থ",""},
    {"ohm","ওহমের সূত্র","V = IR","পদার্থ",""},
    {"epower","তড়িৎ ক্ষমতা","P = VI = I²R","পদার্থ","ohm"},
    {"eenergy","তড়িৎ শক্তি","E = Pt = VIt","পদার্থ","epower"},
    {"wave","তরঙ্গ","v = fλ","পদার্থ","vel"},
    {"lens","লেন্স","1/f = 1/v + 1/u","পদার্থ",""},
    {"mole","মোল","n = m/M","রসায়ন",""},
    {"conc","ঘনমাত্রা","C = n/V","রসায়ন","mole"},
    {"ph","pH","pH = -log[H⁺]","রসায়ন","conc"},
    {"gas","গ্যাস সমীকরণ","PV = nRT","রসায়ন","pressure,mole"},
    {"quad","দ্বিঘাত সমীকরণ","x = (-b±√(b²-4ac))/2a","গণিত",""},
    {"trig","ত্রিকোণমিতি","sin²θ + cos²θ = 1","গণিত",""},
    {"pyth","পিথাগোরাস","c² = a² + b²","গণিত","trig"},
    {"area","বৃত্তের ক্ষেত্রফল","A = πr²","গণিত",""},
    {"deriv","অন্তরজ","d/dx (xⁿ) = nxⁿ⁻¹","গণিত",""},
    {"integ","যোগজ","∫xⁿdx = xⁿ⁺¹/(n+1) + c","গণিত","deriv"},
  };
  static String[] node(String id){for(String[] n:NODES)if(n[0].equals(id))return n;return null;}
  static List<String> deps(String id){
    List<String> r=new ArrayList<>();String[] n=node(id);
    if(n!=null&&!n[4].isEmpty())for(String d:n[4].split(","))r.add(d);return r;}
  static List<String> usedIn(String id){
    List<String> r=new ArrayList<>();
    for(String[] n:NODES)if(deps(n[0]).contains(id))r.add(n[0]);return r;}
  static int depth(String id){int d=0;for(String x:deps(id))d=Math.max(d,depth(x)+1);return d;}
  static View tile(MainActivity a){
    return a.tile("🕸️","Formula Dependency Map","কোন সূত্র কার উপর দাঁড়িয়ে",
      0xFF7C3AED,()->show(a));}
  static String filter="সব";
  static void show(MainActivity a){
    ScrollView sv=new ScrollView(a);sv.setBackgroundColor(a.bgC());
    LinearLayout root=a.col();a.pad(root,18,22,18,40);sv.addView(root);
    LinearLayout hr=a.row();root.addView(hr);
    Button back=a.btn("←",Color.WHITE,MainActivity.NAVY);
    back.setMinWidth(a.dp(48));back.setMinHeight(a.dp(48));
    back.setContentDescription("ফিরে যাও");hr.addView(back);
    back.setOnClickListener(v->a.showHome());
    hr.addView(a.tv("  🕸️ Formula Dependency Map",20,MainActivity.NAVY,true));
    root.addView(a.tv("তীর মানে “এর উপর নির্ভর করে”। মানচিত্রে দুই আঙুলে zoom, "
      +"টেনে সরাও, সূত্রে চাপ দিলে বিস্তারিত। নিচের তালিকা থেকেও খোলা যায়।",
      13,MainActivity.MUT,false),a.lp(-1,-2,8));
    LinearLayout chips=a.row();root.addView(chips,a.lp(-1,-2,12));
    for(String f:new String[]{"সব","পদার্থ","রসায়ন","গণিত"}){
      Button b=a.btn(f,filter.equals(f)?MainActivity.PURPLE:Color.WHITE,
        filter.equals(f)?Color.WHITE:MainActivity.NAVY);
      b.setTextSize(13);
      LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,a.dp(48),1);
      bp.rightMargin=a.dp(6);chips.addView(b,bp);
      b.setOnClickListener(v->{filter=f;show(a);});}
    MapView map=new MapView(a);
    root.addView(map,new LinearLayout.LayoutParams(-1,a.dp(430)));
    a.section(root,"সূত্রের তালিকা","চাপ দিলে নির্ভরতা ও ব্যবহার");
    for(String[] n:NODES){
      if(!filter.equals("সব")&&!filter.equals(n[3]))continue;
      final String id=n[0];
      String sub=n[2]+"  •  নির্ভর: "+deps(id).size()+"টা  •  কাজে লাগে: "+usedIn(id).size()+"টায়";
      root.addView(a.wideCard("🧮",n[1]+" ("+n[3]+")",sub,0xFF7C3AED,
        ()->detail(a,id)),a.lp(-1,-2,10));
    }
    a.setContentView(sv);
  }
  static void detail(MainActivity a,String id){
    String[] n=node(id);if(n==null)return;
    StringBuilder b=new StringBuilder();
    b.append(n[2]).append("\nবিষয়: ").append(n[3]).append("\n\n");
    List<String> d=deps(id),u=usedIn(id);
    b.append("⬇️ এর উপর নির্ভর করে:\n");
    if(d.isEmpty())b.append("• কিছু না — এটা ভিত্তি সূত্র\n");
    for(String x:d){String[] m=node(x);b.append("• ").append(m[1]).append(" — ").append(m[2]).append("\n");}
    b.append("\n⬆️ এটা কাজে লাগে:\n");
    if(u.isEmpty())b.append("• সরাসরি অন্য সূত্রে নয়\n");
    for(String x:u){String[] m=node(x);b.append("• ").append(m[1]).append(" — ").append(m[2]).append("\n");}
    // শেখার ক্রম: আগে নির্ভরগুলো
    List<String> order=new ArrayList<>();collect(id,order,new HashSet<>());
    b.append("\n📚 শেখার ক্রম: ");
    for(int i=0;i<order.size();i++){if(i>0)b.append(" → ");b.append(node(order.get(i))[1]);}
    new AlertDialog.Builder(a).setTitle("🧮 "+n[1]).setMessage(b.toString())
      .setPositiveButton("ঠিক আছে",null)
      .setNeutralButton("🤖 AI ব্যাখ্যা",(dd,w)->{
        a.aiPresetQuestion="“"+n[1]+"” সূত্রটা ("+n[2]+") সহজ বাংলায় বুঝিয়ে দাও, "
          +"কোন ধারণার উপর দাঁড়িয়ে আর কোথায় কাজে লাগে উদাহরণসহ বলো।";
        a.showAiAssistant();}).show();
  }
  static void collect(String id,List<String> out,Set<String> seen){
    if(seen.contains(id))return;seen.add(id);
    for(String d:deps(id))collect(d,out,seen);
    out.add(id);}
  static class MapView extends View{
    MainActivity a;float camX=30,camY=30,scale=1f;
    boolean pinching=false;float pinchCx,pinchCy,pinchSpan,lastX,lastY,downX,downY;
    Map<String,float[]> pos=new HashMap<>();
    MapView(MainActivity act){super(act);a=act;setBackgroundColor(0xFFFBFCFE);layout();}
    void layout(){
      pos.clear();
      Map<Integer,Integer> row=new HashMap<>();
      for(String[] n:NODES){
        if(!filter.equals("সব")&&!filter.equals(n[3]))continue;
        int d=depth(n[0]);int r=row.containsKey(d)?row.get(d):0;row.put(d,r+1);
        pos.put(n[0],new float[]{40+d*230,40+r*86});}}
    float sx(float x){return x*scale+camX;} float sy(float y){return y*scale+camY;}
    protected void onDraw(Canvas cv){super.onDraw(cv);
      Paint line=new Paint(Paint.ANTI_ALIAS_FLAG);line.setColor(0xFFB7C3E8);
      line.setStrokeWidth(2);line.setStyle(Paint.Style.STROKE);
      for(String[] n:NODES){if(!pos.containsKey(n[0]))continue;
        for(String d:deps(n[0])){if(!pos.containsKey(d))continue;
          float[] p1=pos.get(d),p2=pos.get(n[0]);
          float x1=sx(p1[0]+150),y1=sy(p1[1]+26),x2=sx(p2[0]),y2=sy(p2[1]+26);
          cv.drawLine(x1,y1,x2,y2,line);
          double ang=Math.atan2(y2-y1,x2-x1);
          cv.drawLine(x2,y2,x2-(float)(Math.cos(ang-0.45)*12),y2-(float)(Math.sin(ang-0.45)*12),line);
          cv.drawLine(x2,y2,x2-(float)(Math.cos(ang+0.45)*12),y2-(float)(Math.sin(ang+0.45)*12),line);}}
      for(String[] n:NODES){if(!pos.containsKey(n[0]))continue;
        float[] p=pos.get(n[0]);
        Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);fill.setStyle(Paint.Style.FILL);
        fill.setColor(n[3].equals("পদার্থ")?0xFFEEF2FF:n[3].equals("রসায়ন")?0xFFECFDF5:0xFFFFF1F2);
        Paint bd=new Paint(Paint.ANTI_ALIAS_FLAG);bd.setStyle(Paint.Style.STROKE);
        bd.setStrokeWidth(2);
        bd.setColor(n[3].equals("পদার্থ")?0xFF4338CA:n[3].equals("রসায়ন")?0xFF059669:0xFFBE123C);
        RectF r=new RectF(sx(p[0]),sy(p[1]),sx(p[0]+150),sy(p[1]+52));
        cv.drawRoundRect(r,14*scale,14*scale,fill);cv.drawRoundRect(r,14*scale,14*scale,bd);
        Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setColor(0xFF111827);
        tp.setTextAlign(Paint.Align.CENTER);tp.setTypeface(Typeface.DEFAULT_BOLD);
        tp.setTextSize(Math.max(9,14*scale));
        cv.drawText(n[1],sx(p[0]+75),sy(p[1]+24),tp);
        tp.setTypeface(Typeface.DEFAULT);tp.setTextSize(Math.max(8,11.5f*scale));
        tp.setColor(0xFF4B5563);
        cv.drawText(n[2],sx(p[0]+75),sy(p[1]+43),tp);}}
    float[] centroid(MotionEvent ev){float cx=0,cy=0;int n=ev.getPointerCount();
      for(int i=0;i<n;i++){cx+=ev.getX(i);cy+=ev.getY(i);}return new float[]{cx/n,cy/n};}
    float span(MotionEvent ev){return ev.getPointerCount()<2?0
      :(float)Math.hypot(ev.getX(0)-ev.getX(1),ev.getY(0)-ev.getY(1));}
    public boolean onTouchEvent(MotionEvent ev){
      int act=ev.getActionMasked();
      if(act==MotionEvent.ACTION_DOWN){
        if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
        downX=lastX=ev.getX();downY=lastY=ev.getY();return true;}
      if(act==MotionEvent.ACTION_POINTER_DOWN){pinching=true;
        float[] c=centroid(ev);pinchCx=c[0];pinchCy=c[1];pinchSpan=span(ev);return true;}
      if(pinching){
        if(act==MotionEvent.ACTION_MOVE&&ev.getPointerCount()>=2){
          float[] c=centroid(ev);float sp=span(ev);
          if(pinchSpan>10&&sp>10){
            float ns=Math.max(0.25f,Math.min(4f,scale*sp/pinchSpan));
            float wX=(pinchCx-camX)/scale,wY=(pinchCy-camY)/scale;
            scale=ns;camX=c[0]-wX*scale;camY=c[1]-wY*scale;}
          else{camX+=c[0]-pinchCx;camY+=c[1]-pinchCy;}
          pinchCx=c[0];pinchCy=c[1];pinchSpan=sp;invalidate();}
        else if(act==MotionEvent.ACTION_UP||act==MotionEvent.ACTION_CANCEL)pinching=false;
        return true;}
      if(act==MotionEvent.ACTION_MOVE){
        camX+=ev.getX()-lastX;camY+=ev.getY()-lastY;
        lastX=ev.getX();lastY=ev.getY();invalidate();return true;}
      if(act==MotionEvent.ACTION_UP){
        if(Math.hypot(ev.getX()-downX,ev.getY()-downY)<a.dp(8)){
          float wx=(ev.getX()-camX)/scale,wy=(ev.getY()-camY)/scale;
          for(String[] n:NODES){float[] p=pos.get(n[0]);if(p==null)continue;
            if(wx>=p[0]&&wx<=p[0]+150&&wy>=p[1]&&wy<=p[1]+52){detail(a,n[0]);break;}}}
        return true;}
      return true;}
  }
}
