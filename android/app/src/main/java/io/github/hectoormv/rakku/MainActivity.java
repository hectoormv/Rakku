package io.github.hectoormv.rakku;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.webkit.WebViewAssetLoader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Muestra el juego a pantalla completa y descarga sus versiones nuevas. */
public class MainActivity extends Activity {
    private static final String SITIO = "appassets.androidplatform.net";
    private static final String DESCARGAS = "https://github.com/hectoormv/Rakku/releases/download/v";
    private WebView web;
    private SharedPreferences datos;
    /** Versión descargada en uso, o null si se usa la que viene en el APK. */
    private volatile WebViewAssetLoader.PathHandler descargada;
    private volatile boolean descargando;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 28) {
            getWindow().getAttributes().layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        datos = getSharedPreferences("juego", MODE_PRIVATE);
        elegirVersion();
        WebViewAssetLoader.PathHandler incluida = new WebViewAssetLoader.AssetsPathHandler(this);
        WebViewAssetLoader archivos = new WebViewAssetLoader.Builder()
                .addPathHandler("/juego/", ruta -> {
                    WebViewAssetLoader.PathHandler d = descargada;
                    return d != null ? d.handle(ruta) : incluida.handle("juego/" + ruta);
                })
                .build();
        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#4a2f82"));
        WebSettings ajustes = web.getSettings();
        ajustes.setJavaScriptEnabled(true);
        ajustes.setDomStorageEnabled(true);
        ajustes.setAllowFileAccess(false);
        ajustes.setAllowContentAccess(false);
        ajustes.setTextZoom(100);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest p) {
                return archivos.shouldInterceptRequest(p.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest p) {
                if (SITIO.equals(p.getUrl().getHost())) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, p.getUrl()));
                } catch (ActivityNotFoundException sinNavegador) {
                    // No hay navegador instalado: el juego sigue igual.
                }
                return true;
            }
        });
        web.addJavascriptInterface(new Puente(), "RakkuApp");
        setContentView(web);
        abrir();
    }

    private void abrir() {
        web.loadUrl("https://" + SITIO + "/juego/index.html?t=" + System.currentTimeMillis());
    }

    private File carpeta(int numero) {
        return new File(getFilesDir(), "juego-" + numero);
    }

    /** Usa la versión descargada si es más nueva que la del APK y la última vez arrancó bien. */
    private void elegirVersion() {
        int numero = datos.getInt("numero", 0);
        boolean sinTerminar = datos.getBoolean("probando", false);
        if (numero > 0 && (sinTerminar || numero <= BuildConfig.VERSION_CODE
                || !new File(carpeta(numero), "index.html").isFile())) {
            borrar(carpeta(numero));
            datos.edit().remove("numero").remove("probando").commit();
            numero = 0;
        }
        descargada = numero > 0
                ? new WebViewAssetLoader.InternalStoragePathHandler(this, carpeta(numero)) : null;
    }

    private static void borrar(File f) {
        File[] dentro = f.listFiles();
        if (dentro != null) for (File d : dentro) borrar(d);
        f.delete();
    }

    /** Lo que el juego puede pedirle a la app. */
    private class Puente {
        @JavascriptInterface
        public void listo() {
            datos.edit().remove("probando").apply();
        }

        @JavascriptInterface
        public void actualizar(String version) {
            if (descargando || version == null || !version.matches("1\\.[0-9]{1,6}")) return;
            descargando = true;
            new Thread(() -> {
                int numero = Integer.parseInt(version.substring(2));
                File destino = carpeta(numero);
                try {
                    bajar(DESCARGAS + version + "/juego.zip", destino);
                    int anterior = datos.getInt("numero", 0);
                    datos.edit().putInt("numero", numero).putBoolean("probando", true).commit();
                    runOnUiThread(() -> {
                        descargada = new WebViewAssetLoader.InternalStoragePathHandler(
                                MainActivity.this, destino);
                        abrir();
                    });
                    if (anterior > 0 && anterior != numero) borrar(carpeta(anterior));
                } catch (IOException | RuntimeException e) {
                    borrar(destino);
                    avisar("window.falloAct && falloAct()");
                } finally {
                    descargando = false;
                }
            }).start();
        }
    }

    private void avisar(String js) {
        runOnUiThread(() -> web.evaluateJavascript(js, null));
    }

    private void bajar(String direccion, File destino) throws IOException {
        File zip = new File(getCacheDir(), "juego.zip");
        HttpURLConnection c = (HttpURLConnection) new URL(direccion).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        try {
            if (c.getResponseCode() != 200) throw new IOException("HTTP " + c.getResponseCode());
            long total = c.getContentLength(), hecho = 0;
            int ultimo = -1;
            try (InputStream in = c.getInputStream(); FileOutputStream out = new FileOutputStream(zip)) {
                byte[] b = new byte[16384];
                for (int n; (n = in.read(b)) > 0; ) {
                    out.write(b, 0, n);
                    hecho += n;
                    int p = total > 0 ? (int) (hecho * 100 / total) : 50;
                    if (p != ultimo) {
                        ultimo = p;
                        avisar("window.progreso && progreso(" + p + ")");
                    }
                }
            }
            if (total > 0 && hecho != total) throw new IOException("Descarga incompleta");
        } finally {
            c.disconnect();
        }
        borrar(destino);
        String raiz = destino.getCanonicalPath() + File.separator;
        try (ZipInputStream z = new ZipInputStream(new java.io.FileInputStream(zip))) {
            byte[] b = new byte[16384];
            for (ZipEntry e; (e = z.getNextEntry()) != null; ) {
                File f = new File(destino, e.getName());
                if (!(f.getCanonicalPath() + File.separator).startsWith(raiz)) throw new IOException("Ruta no válida");
                if (e.isDirectory()) {
                    f.mkdirs();
                    continue;
                }
                f.getParentFile().mkdirs();
                try (FileOutputStream out = new FileOutputStream(f)) {
                    for (int n; (n = z.read(b)) > 0; ) out.write(b, 0, n);
                }
            }
        }
        zip.delete();
        if (!new File(destino, "index.html").isFile()) throw new IOException("Falta el juego");
    }

    @Override
    public void onWindowFocusChanged(boolean foco) {
        super.onWindowFocusChanged(foco);
        if (foco) {
            web.setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("!!(window.atras && atras())", r -> {
            if (!"true".equals(r)) finish();
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}
