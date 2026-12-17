package ir.opal.app;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.content.*;
import android.net.Uri;
import java.io.*;
import java.nio.charset.StandardCharsets;
public class MainActivity extends Activity {
 WebView web; ValueCallback<Uri[]> chooser; String pending;
 public void onCreate(Bundle b){super.onCreate(b); web=new WebView(this); setContentView(web); web.getSettings().setJavaScriptEnabled(true); web.getSettings().setDomStorageEnabled(true); web.getSettings().setAllowFileAccess(true); web.getSettings().setAllowContentAccess(true);
 web.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});
 web.setWebChromeClient(new WebChromeClient(){public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(chooser!=null)chooser.onReceiveValue(null);chooser=cb;try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/json").addCategory(Intent.CATEGORY_OPENABLE),1);}catch(Exception e){chooser.onReceiveValue(null);chooser=null;}return true;}});
 web.addJavascriptInterface(new Object(){@JavascriptInterface public void exportJson(String s){runOnUiThread(()->{pending=s;try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/json").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,"opal-backup.json"),2);}catch(Exception ignored){}});}},"OpalNative"); web.loadUrl("file:///android_asset/index.html"); }
 protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req==1&&chooser!=null){chooser.onReceiveValue(res==RESULT_OK&&data!=null&&data.getData()!=null?new Uri[]{data.getData()}:null);chooser=null;}if(req==2&&res==RESULT_OK&&data!=null&&data.getData()!=null&&pending!=null){try(OutputStream o=getContentResolver().openOutputStream(data.getData())){o.write(pending.getBytes(StandardCharsets.UTF_8));}catch(Exception e){android.widget.Toast.makeText(this,"خطا در ذخیره",0).show();}}}
 public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
