package com.krishi360.beta;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.view.KeyEvent;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<android.net.Uri[]> fileCallback;

    private String mime(String p){
        if(p.endsWith(".html")) return "text/html";
        if(p.endsWith(".js")) return "application/javascript";
        if(p.endsWith(".css")) return "text/css";
        if(p.endsWith(".png")) return "image/png";
        if(p.endsWith(".svg")) return "image/svg+xml";
        if(p.endsWith(".json")||p.endsWith(".webmanifest")) return "application/json";
        return "application/octet-stream";
    }
    private WebResourceResponse serve(String assetPath){
        try{
            InputStream in = getAssets().open(assetPath);
            Map<String,String> h = new HashMap<>();
            h.put("Cache-Control","no-cache");
            return new WebResourceResponse(mime(assetPath),"UTF-8",200,"OK",h,in);
        }catch(Exception e){ return null; }
    }
    private WebResourceResponse route(android.net.Uri u){
        String host = u.getHost(); if(host==null) return null;
        String path = u.getPath(); if(path==null||path.isEmpty()) path="/";
        if(host.equals("krishi360.local")){
            return serve("index.html"); // chooser
        }
        if(host.equals("final.krishi360.local")){
            if(path.equals("/")||path.equals("/index.html")) return serve("app1/index.html");
            WebResourceResponse r = serve("app1"+path);
            return r!=null ? r : serve("app1/index.html");
        }
        if(host.equals("classic.krishi360.local")){
            if(path.equals("/")||path.equals("/index.html")) return serve("app2/index.html");
            WebResourceResponse r = serve("app2"+path);
            return r!=null ? r : serve("app2/index.html"); // SPA fallback for /dashboard etc.
        }
        return null; // real internet (weather etc.) passes through
    }

    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.setWebViewClient(new WebViewClient(){
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest req){
                android.net.Uri u = req.getUrl();
                if(u!=null && "https".equals(u.getScheme())){
                    WebResourceResponse r = route(u);
                    if(r!=null) return r;
                }
                return super.shouldInterceptRequest(v,req);
            }
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<android.net.Uri[]> cb, FileChooserParams p){
                if(fileCallback!=null) fileCallback.onReceiveValue(null);
                fileCallback = cb;
                try{ startActivityForResult(p.createIntent(), 1001); return true; }
                catch(Exception e){ fileCallback=null; return false; }
            }
        });
        setContentView(web);
        if(b!=null) web.restoreState(b); else web.loadUrl("https://krishi360.local/");
    }
    @Override protected void onActivityResult(int req,int res,android.content.Intent data){
        super.onActivityResult(req,res,data);
        if(req==1001 && fileCallback!=null){
            android.net.Uri[] r=null;
            if(res==RESULT_OK && data!=null && data.getData()!=null) r=new android.net.Uri[]{data.getData()};
            fileCallback.onReceiveValue(r); fileCallback=null;
        }
    }
    @Override protected void onSaveInstanceState(Bundle out){ super.onSaveInstanceState(out); web.saveState(out); }
    @Override public boolean onKeyDown(int code, KeyEvent e){
        if(code==KeyEvent.KEYCODE_BACK && web.canGoBack()){ web.goBack(); return true; }
        return super.onKeyDown(code,e);
    }
}
