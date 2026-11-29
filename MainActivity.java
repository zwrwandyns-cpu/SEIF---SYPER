package com.seifcyber.app;

import android.Manifest;
import android.app.Activity;
import android.os.Bundle;
import android.content.pm.PackageManager;
import android.webkit.*;
import android.view.*;
import android.widget.*;
import android.content.Intent;
import android.net.Uri;

public class MainActivity extends Activity {
  private WebView web;
  private static final int CAMERA_REQUEST = 41;
  private PermissionRequest pendingPermission;
  private final String HOME = "https://zwrwandyns-cpu.github.io/SEIF---SYPER/";
  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().setStatusBarColor(0xFF07112B); getWindow().setNavigationBarColor(0xFF030817);
    web = new WebView(this); setContentView(web);
    WebSettings st=web.getSettings(); st.setJavaScriptEnabled(true); st.setDomStorageEnabled(true); st.setDatabaseEnabled(true); st.setMediaPlaybackRequiresUserGesture(false); st.setAllowFileAccess(false); st.setAllowContentAccess(true); st.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
    web.setWebViewClient(new WebViewClient(){
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r){ Uri u=r.getUrl(); if("https".equals(u.getScheme()) || "http".equals(u.getScheme())) return false; try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){} return true; }
      @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e){ if(r.isForMainFrame()) v.loadDataWithBaseURL(null,"<meta name='viewport' content='width=device-width,initial-scale=1'><body style='margin:0;background:#07112b;color:white;font-family:Arial;text-align:center;padding:35px;direction:rtl'><h2>انقطع الاتصال بالإنترنت</h2><p>اتصل بالإنترنت ثم حاول مرة أخرى.</p><button onclick='location.href=\\\""+HOME+"\\\"' style='padding:14px 25px;border:0;border-radius:12px;background:#19cde7;font-weight:bold'>إعادة المحاولة</button></body>","text/html","UTF-8",null); }
    });
    web.setWebChromeClient(new WebChromeClient(){
      @Override public void onPermissionRequest(PermissionRequest request){
        boolean wantsCamera=false; for(String r:request.getResources()) if(PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(r)) wantsCamera=true;
        if(wantsCamera && checkSelfPermission(Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED){pendingPermission=request; requestPermissions(new String[]{Manifest.permission.CAMERA},CAMERA_REQUEST);}
        else runOnUiThread(()->request.grant(request.getResources()));
      }
      @Override public void onPermissionRequestCanceled(PermissionRequest request){pendingPermission=null;}
    });
    web.setDownloadListener((url,ua,cd,mime,len)->{try{Intent i=new Intent(Intent.ACTION_VIEW,Uri.parse(url));startActivity(i);}catch(Exception ignored){}});
    if(checkSelfPermission(Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{Manifest.permission.CAMERA},CAMERA_REQUEST);
    web.loadUrl(HOME);
  }
  @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] results){super.onRequestPermissionsResult(requestCode,permissions,results);if(requestCode==CAMERA_REQUEST && pendingPermission!=null){if(results.length>0 && results[0]==PackageManager.PERMISSION_GRANTED) pendingPermission.grant(pendingPermission.getResources()); else pendingPermission.deny();pendingPermission=null;}}
  @Override public void onBackPressed(){if(web!=null && web.canGoBack()) web.goBack(); else super.onBackPressed();}
}
