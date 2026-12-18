package com.plabon.studynotes;
import android.content.*;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;
public class ShareProvider extends ContentProvider {
  public boolean onCreate(){return true;}
  private File fileFor(Uri uri) throws FileNotFoundException {
    String name = uri.getLastPathSegment();
    // only files the app itself shares; notes.json/prefs must never leave via this provider
    if (name == null || name.contains("/") || name.contains("..")
        || !(name.endsWith(".jpg") || name.endsWith(".pdf") || name.endsWith(".txt")
             || (name.startsWith("notekhata-backup") && name.endsWith(".json"))
             || name.equals("notekhata-update.apk")))
      throw new FileNotFoundException("not shareable");
    return new File(getContext().getFilesDir(), name);
  }
  public ParcelFileDescriptor openFile(Uri uri,String mode) throws FileNotFoundException {
    int m=ParcelFileDescriptor.MODE_READ_ONLY;
    if(mode!=null&&mode.contains("w"))m=ParcelFileDescriptor.MODE_READ_WRITE|ParcelFileDescriptor.MODE_CREATE|ParcelFileDescriptor.MODE_TRUNCATE;
    return ParcelFileDescriptor.open(fileFor(uri), m);
  }
  public Cursor query(Uri uri,String[] proj,String s,String[] a,String o){
    File f; try{ f=fileFor(uri); }catch(Exception e){ return new MatrixCursor(new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}); } MatrixCursor c=new MatrixCursor(new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE});
    c.addRow(new Object[]{f.getName(), f.length()}); return c;
  }
  public String getType(Uri uri){ String u=uri.toString();return u.endsWith(".txt")?"text/plain":u.endsWith(".pdf")?"application/pdf":u.endsWith(".json")?"application/json":u.endsWith(".apk")?"application/vnd.android.package-archive":"image/jpeg"; }
  public Uri insert(Uri u,ContentValues v){return null;}
  public int delete(Uri u,String s,String[] a){return 0;}
  public int update(Uri u,ContentValues v,String s,String[] a){return 0;}
}
