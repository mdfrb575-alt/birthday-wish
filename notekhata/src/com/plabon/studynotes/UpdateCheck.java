package com.plabon.studynotes;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.view.View;
import org.json.*;
import java.io.*;
import java.net.*;
// v11.47.0: in-app update (Secret Hangout-এর মতো) — GitHub-এ version দেখে,
// নতুন থাকলে app-এর ভেতরেই APK download করে install-এর পর্দা খোলে।
// Version তথ্য: repo-র notekhata/version.json (apkUrl-এ release asset-এর link);
// সেটা না মিললে GitHub Releases-এর সর্বশেষ .apk asset দেখে।
final class UpdateCheck {
  static final String VERSION_URL=
    "https://raw.githubusercontent.com/mdfrb575-alt/birthday-wish/main/notekhata/version.json";
  static final String RELEASES_URL=
    "https://api.github.com/repos/mdfrb575-alt/birthday-wish/releases?per_page=10";
  static View tile(MainActivity a){
    return a.tile("⬆️","Update চেক করো","নতুন version আছে কিনা দেখো",
      0xFF059669,()->check(a));}
  static View wide(MainActivity a){
    return a.wideCard("⬆️","App Update","GitHub থেকে নতুন version চেক করো",
      0xFF059669,()->check(a));}
  static long curCode(MainActivity a){
    try{return a.getPackageManager().getPackageInfo(a.getPackageName(),0)
      .getLongVersionCode();}catch(Exception e){return 0;}}
  static String curName(MainActivity a){
    try{return a.getPackageManager().getPackageInfo(a.getPackageName(),0)
      .versionName;}catch(Exception e){return "?";}}
  static String get(String url)throws Exception{
    HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
    c.setConnectTimeout(12000);c.setReadTimeout(20000);
    c.setRequestProperty("User-Agent","Notekhata-UpdateCheck");
    c.setRequestProperty("Accept","application/json");
    if(c.getResponseCode()!=200)throw new Exception("HTTP "+c.getResponseCode());
    ByteArrayOutputStream b=new ByteArrayOutputStream();
    InputStream in=c.getInputStream();byte[] buf=new byte[8192];int n;
    while((n=in.read(buf))>0)b.write(buf,0,n);
    in.close();return b.toString("UTF-8");}
  // returns {versionCode, versionName, apkUrl, notes} or null
  static String[] fetchLatest(){
    try{JSONObject o=new JSONObject(get(VERSION_URL));
      String url=o.optString("apkUrl","");
      if(o.optLong("versionCode",0)>0&&!url.isEmpty())
        return new String[]{String.valueOf(o.optLong("versionCode")),
          o.optString("versionName",""),url,o.optString("notes","")};
    }catch(Exception ignored){}
    try{JSONArray rels=new JSONArray(get(RELEASES_URL));
      for(int i=0;i<rels.length();i++){JSONObject r=rels.getJSONObject(i);
        String tag=r.optString("tag_name","");
        if(!tag.toLowerCase().contains("notekhata"))continue;
        JSONArray assets=r.optJSONArray("assets");
        if(assets==null)continue;
        for(int j=0;j<assets.length();j++){JSONObject as=assets.getJSONObject(j);
          String name=as.optString("name","");
          if(name.toLowerCase().endsWith(".apk")){
            // tag: notekhata-v11.47.0-333  (শেষের সংখ্যা = versionCode)
            long code=0;String vn=tag;
            java.util.regex.Matcher m=java.util.regex.Pattern
              .compile("(\\d+)\\.(\\d+)\\.(\\d+)(?:-(\\d+))?").matcher(tag);
            if(m.find()){vn=m.group(1)+"."+m.group(2)+"."+m.group(3);
              if(m.group(4)!=null)code=Long.parseLong(m.group(4));}
            return new String[]{String.valueOf(code),vn,
              as.optString("browser_download_url",""),r.optString("body","")};}
        }
      }
    }catch(Exception ignored){}
    return null;}
  static void check(MainActivity a){
    AlertDialog wait=new AlertDialog.Builder(a).setTitle("⬆️ Update চেক")
      .setMessage("GitHub-এ নতুন version খুঁজছি…\nতোমার version: v"+curName(a))
      .setCancelable(false).show();
    new Thread(()->{
      String[] latest=fetchLatest();
      a.runOnUiThread(()->{
        wait.dismiss();
        if(latest==null){
          new AlertDialog.Builder(a).setTitle("⬆️ Update")
            .setMessage("Update-এর তথ্য পাওয়া গেল না — internet দেখে আবার চেষ্টা করো।\n"
              +"তোমার version: v"+curName(a))
            .setPositiveButton("ঠিক আছে",null).show();return;}
        long code=0;try{code=Long.parseLong(latest[0]);}catch(Exception ignored){}
        boolean newer=code>curCode(a)
          ||(code==0&&!latest[1].isEmpty()&&!latest[1].equals(curName(a)));
        if(!newer){
          new AlertDialog.Builder(a).setTitle("✅ সবচেয়ে নতুনটাই আছে")
            .setMessage("তোমার version v"+curName(a)+" — নতুন update নেই।")
            .setPositiveButton("ঠিক আছে",null).show();return;}
        String msg="নতুন version: v"+latest[1]+"\nতোমার version: v"+curName(a)
          +(latest[3].isEmpty()?"":"\n\n"+latest[3])
          +"\n\nDownload করে install করবে? নোট ও সেটিংস থেকে যাবে।";
        new AlertDialog.Builder(a).setTitle("⬆️ নতুন Update আছে!")
          .setMessage(msg)
          .setPositiveButton("⬇️ Download ও Install",(d,w)->download(a,latest[2]))
          .setNegativeButton("পরে",null).show();
      });}).start();
  }
  static void download(MainActivity a,String url){
    if(url==null||url.isEmpty()){a.toast("Download link নেই");return;}
    AlertDialog[] dlg=new AlertDialog[1];
    dlg[0]=new AlertDialog.Builder(a).setTitle("⬇️ Download হচ্ছে")
      .setMessage("0%").setCancelable(false).show();
    new Thread(()->{
      try{
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
        c.setConnectTimeout(15000);c.setReadTimeout(60000);
        c.setRequestProperty("User-Agent","Notekhata-UpdateCheck");
        c.setInstanceFollowRedirects(true);
        if(c.getResponseCode()!=200)throw new Exception("HTTP "+c.getResponseCode());
        long total=c.getContentLengthLong();
        File out=new File(a.getFilesDir(),"notekhata-update.apk");
        File tmp=new File(a.getFilesDir(),"notekhata-update.apk.tmp");
        InputStream in=c.getInputStream();
        FileOutputStream fos=new FileOutputStream(tmp);
        byte[] buf=new byte[16384];int n;long done=0;int lastPct=-1;
        while((n=in.read(buf))>0){fos.write(buf,0,n);done+=n;
          if(total>0){int pct=(int)(done*100/total);
            if(pct!=lastPct){lastPct=pct;final int p=pct;final long dn=done;
              a.runOnUiThread(()->dlg[0].setMessage(p+"%  ("
                +(dn/1024)+" KB / "+(total/1024)+" KB)"));}}}
        fos.flush();fos.getFD().sync();fos.close();in.close();
        if(done<100000)throw new Exception("ফাইলটা খুব ছোট — download ঠিক হয়নি");
        if(out.exists())out.delete();
        if(!tmp.renameTo(out))throw new Exception("ফাইল রাখা গেল না");
        a.runOnUiThread(()->{dlg[0].dismiss();install(a,out);});
      }catch(Exception e){
        a.runOnUiThread(()->{dlg[0].dismiss();
          new AlertDialog.Builder(a).setTitle("⬇️ Download হয়নি")
            .setMessage(String.valueOf(e.getMessage())+"\nInternet দেখে আবার চেষ্টা করো।")
            .setPositiveButton("ঠিক আছে",null).show();});}
    }).start();
  }
  static void install(MainActivity a,File apk){
    if(Build.VERSION.SDK_INT>=26&&!a.getPackageManager().canRequestPackageInstalls()){
      new AlertDialog.Builder(a).setTitle("⬆️ Install-এর অনুমতি লাগবে")
        .setMessage("নোটখাতা থেকে update install করতে Android-এর অনুমতি দিতে হবে। "
          +"Settings-এ গিয়ে “Allow from this source” চালু করে ফিরে এসে আবার Update চেক করো।")
        .setPositiveButton("Settings খোলো",(d,w)->{
          try{a.startActivity(new Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:"+a.getPackageName())));}catch(Exception ignored){}})
        .setNegativeButton("বাদ",null).show();
      return;}
    try{
      Uri uri=Uri.parse("content://com.plabon.studynotes.share/notekhata-update.apk");
      Intent i=new Intent(Intent.ACTION_VIEW);
      i.setDataAndType(uri,"application/vnd.android.package-archive");
      i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_ACTIVITY_NEW_TASK);
      a.startActivity(i);
    }catch(Exception e){a.toast("Install খোলা গেল না — "+e.getMessage());}
  }
}
