package com.plabon.studynotes;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.widget.*;
import org.json.*;
import java.io.*;
public class NoteWidgetProvider extends AppWidgetProvider {
  public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids){
    SharedPreferences p=ctx.getSharedPreferences("notekhata",Context.MODE_PRIVATE);
    int streak=Math.max(1,p.getInt("streak",1));
    int total=0,due=0;
    try{File f=new File(ctx.getFilesDir(),"notes.json");
      if(f.exists()){ByteArrayOutputStream b=new ByteArrayOutputStream();
        FileInputStream in=new FileInputStream(f);byte[] buf=new byte[8192];int n;
        while((n=in.read(buf))>0)b.write(buf,0,n);in.close();
        JSONArray a=new JSONArray(b.toString("UTF-8"));
        for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);
          if(o!=null&&!o.optBoolean("trash")){total++;
            if(o.optLong("remindAt")>0&&o.optLong("remindAt")<=System.currentTimeMillis())due++;}}}
    }catch(Exception e){}
    for(int id:ids){
      RemoteViews rv=new RemoteViews(ctx.getPackageName(),R.layout.widget);
      rv.setTextViewText(R.id.widget_streak,"🔥 "+streak+" দিনের streak");
      rv.setTextViewText(R.id.widget_info,"📓 "+total+"টা নোট"+(due>0?"  •  ⏰ "+due+"টা revision আজ":"  •  আজ একটু পড়ো"));
      Intent i=new Intent(ctx,MainActivity.class);
      PendingIntent pi=PendingIntent.getActivity(ctx,0,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
      rv.setOnClickPendingIntent(R.id.widget_root,pi);
      mgr.updateAppWidget(id,rv);
    }
  }
}
