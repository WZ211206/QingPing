package io.github.wz211206.qingping;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.provider.Settings;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.webkit.*;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public final class MainActivity extends Activity {
    private WebView web;
    private boolean loaded;
    private static final String[] HOSTS={"dns.adguard-dns.com","base.dns.mullvad.net"};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xffc5e3ff);
        getWindow().setNavigationBarColor(0xfff5f8fe);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        web = new WebView(this);
        web.setBackgroundColor(0xffc5e3ff);
        android.widget.FrameLayout frame = new android.widget.FrameLayout(this);
        frame.addView(web);
        if (Build.VERSION.SDK_INT>=35) {
            frame.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    android.graphics.Insets safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    v.setPadding(safe.left,safe.top,safe.right,safe.bottom);
                    return WindowInsets.CONSUMED;
                }
            });
        }
        setContentView(frame);
        WebSettings s=web.getSettings();
        s.setBlockNetworkLoads(true);
        s.setAllowContentAccess(false);
        s.setAllowFileAccess(false);
        s.setJavaScriptEnabled(true);
        s.setGeolocationEnabled(false);
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r){return true;}
            @Override public void onPageFinished(WebView v, String url){loaded=true; update();}
        });
        web.addJavascriptInterface(new Tools(),"QingPing");
        // Only the packaged document is loaded. No URLs or code from intents.
        try(InputStream in=getAssets().open("index.html"); ByteArrayOutputStream buf=new ByteArrayOutputStream()){
            byte[] block=new byte[8192]; int n;
            while ((n=in.read(block))!=-1) buf.write(block,0,n);
            web.loadDataWithBaseURL("https://qingping.invalid/",new String(buf.toByteArray(),StandardCharsets.UTF_8),"text/html","UTF-8",null);
        } catch(java.io.IOException ex){finish();}
    }

    public final class Tools {
        @JavascriptInterface public boolean copyHost(int index) {
            if(index<0 || index>=HOSTS.length)return false;
            try{
                ClipboardManager cm=getSystemService(ClipboardManager.class);
                cm.setPrimaryClip(ClipData.newPlainText("Private DNS",HOSTS[index]));
                return true;
            } catch(RuntimeException ex){return false;}
        }
        @JavascriptInterface public boolean settings(){
            for(String a:new String[]{Settings.ACTION_WIRELESS_SETTINGS,Settings.ACTION_SETTINGS}) {
                try {startActivity(new Intent(a)); return true;}
                catch(RuntimeException ignored){}
            }
            return false;
        }
        @JavascriptInterface public void refresh(){
            runOnUiThread(new Runnable(){public void run(){update();}});
        }
    }

    private void update(){
        if(!loaded || web==null)return;
        boolean net=false,active=false,valid=false,vpn=false;
        int index=-1;
        try{
            ConnectivityManager cm=getSystemService(ConnectivityManager.class);
            Network n=cm.getActiveNetwork();
            if(n!=null){
                LinkProperties props=cm.getLinkProperties(n);
                NetworkCapabilities caps=cm.getNetworkCapabilities(n);
                if(props!=null && caps!=null){
                    net=true;
                    active=props.isPrivateDnsActive();
                    String host=props.getPrivateDnsServerName();
                    for(int i=0;i<HOSTS.length;i++)if(HOSTS[i].equalsIgnoreCase(host))index=i;
                    valid=caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
                    vpn=caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
                }
            }
        }catch(RuntimeException unavailable){net=false;}
        web.evaluateJavascript("window.receive && receive("+net+","+active+","+index+","+valid+","+vpn+")",null);
    }
    @Override protected void onResume(){super.onResume();update();}
    @Override public void onBackPressed(){
        web.evaluateJavascript("window.closePanel && closePanel()",new ValueCallback<String>(){
            public void onReceiveValue(String result){if(!"true".equals(result))finish();}
        });
    }
    @Override protected void onDestroy(){
        loaded=false;
        if(web!=null){web.removeJavascriptInterface("QingPing");web.destroy();web=null;}
        super.onDestroy();
    }
}
