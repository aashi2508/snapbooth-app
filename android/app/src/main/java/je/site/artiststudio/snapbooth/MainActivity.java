package je.site.artiststudio.snapbooth;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Color;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.core.content.FileProvider;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.getcapacitor.BridgeActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class MainActivity extends BridgeActivity {

    private long lastBackPressedMs = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Clean pastel status bar with dark icons to match SnapBooth header
        try {
            Window window = getWindow();
            window.setStatusBarColor(Color.parseColor("#FFF8FB"));
            window.setNavigationBarColor(Color.parseColor("#FFFFFF"));
            WindowInsetsControllerCompat controller =
                    WindowCompat.getInsetsController(window, window.getDecorView());
            if (controller != null) {
                controller.setAppearanceLightStatusBars(true);
                controller.setAppearanceLightNavigationBars(true);
            }
        } catch (Exception ignored) {}

        // Configure native-feeling WebView settings & JS bridges
        WebView webView = getBridge() != null ? getBridge().getWebView() : null;
        if (webView != null) {
            WebSettings settings = webView.getSettings();
            settings.setDomStorageEnabled(true);
            settings.setDatabaseEnabled(true);
            settings.setMediaPlaybackRequiresUserGesture(false);
            settings.setSupportZoom(false);
            settings.setBuiltInZoomControls(false);
            settings.setDisplayZoomControls(false);
            webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
            webView.setVerticalScrollBarEnabled(false);
            webView.setHorizontalScrollBarEnabled(false);
            webView.addJavascriptInterface(new GalleryBridge(), "AndroidGallery");
        }

        // Proper native Android Back-Button & Back-Gesture handling
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                WebView wv = getBridge() != null ? getBridge().getWebView() : null;
                if (wv != null) {
                    String currentUrl = wv.getUrl() != null ? wv.getUrl().toLowerCase() : "";
                    boolean isHome = currentUrl.endsWith("artiststudio.site.je/")
                            || currentUrl.endsWith("/index.php")
                            || currentUrl.contains("/public/index.html");

                    if (!isHome && wv.canGoBack()) {
                        wv.goBack();
                        return;
                    }
                    if (!isHome) {
                        wv.loadUrl("https://artiststudio.site.je/index.php");
                        return;
                    }
                }

                long now = System.currentTimeMillis();
                if (now - lastBackPressedMs < 2200L) {
                    finish();
                } else {
                    lastBackPressedMs = now;
                    Toast.makeText(MainActivity.this, "Press back again to exit SNAPBOOTH", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    public class GalleryBridge {

        @JavascriptInterface
        public boolean saveImage(String base64Data, String filename, String mimeType) {
            try {
                if (base64Data == null || base64Data.isEmpty()) return false;
                String cleanB64 = base64Data.contains(",") ? base64Data.substring(base64Data.indexOf(",") + 1) : base64Data;
                byte[] bytes = Base64.decode(cleanB64, Base64.DEFAULT);
                String safeName = (filename == null || filename.isEmpty())
                        ? ("snapbooth-" + System.currentTimeMillis() + ".png")
                        : filename;
                String mime = (mimeType == null || mimeType.isEmpty()) ? "image/png" : mimeType;

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Images.Media.DISPLAY_NAME, safeName);
                    values.put(MediaStore.Images.Media.MIME_TYPE, mime);
                    values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SNAPBOOTH");
                    values.put(MediaStore.Images.Media.IS_PENDING, 1);

                    Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                    if (uri == null) return false;
                    try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                        if (out == null) return false;
                        out.write(bytes);
                        out.flush();
                    }
                    values.clear();
                    values.put(MediaStore.Images.Media.IS_PENDING, 0);
                    getContentResolver().update(uri, values, null, null);
                } else {
                    File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "SNAPBOOTH");
                    if (!dir.exists()) dir.mkdirs();
                    File outFile = new File(dir, safeName);
                    try (FileOutputStream fos = new FileOutputStream(outFile)) {
                        fos.write(bytes);
                        fos.flush();
                    }
                    MediaScannerConnection.scanFile(
                            MainActivity.this,
                            new String[]{outFile.getAbsolutePath()},
                            new String[]{mime},
                            null
                    );
                }

                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Saved to Gallery (Pictures/SNAPBOOTH)!", Toast.LENGTH_SHORT).show());
                return true;
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Could not save: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                return false;
            }
        }

        @JavascriptInterface
        public boolean saveVideo(String base64Data, String filename, String mimeType) {
            try {
                if (base64Data == null || base64Data.isEmpty()) return false;
                String cleanB64 = base64Data.contains(",") ? base64Data.substring(base64Data.indexOf(",") + 1) : base64Data;
                byte[] bytes = Base64.decode(cleanB64, Base64.DEFAULT);
                String safeName = (filename == null || filename.isEmpty())
                        ? ("snapbooth-clip-" + System.currentTimeMillis() + ".webm")
                        : filename;
                String mime = (mimeType == null || mimeType.isEmpty()) ? "video/webm" : mimeType;

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Video.Media.DISPLAY_NAME, safeName);
                    values.put(MediaStore.Video.Media.MIME_TYPE, mime);
                    values.put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/SNAPBOOTH");
                    values.put(MediaStore.Video.Media.IS_PENDING, 1);

                    Uri uri = getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
                    if (uri == null) return false;
                    try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                        if (out == null) return false;
                        out.write(bytes);
                        out.flush();
                    }
                    values.clear();
                    values.put(MediaStore.Video.Media.IS_PENDING, 0);
                    getContentResolver().update(uri, values, null, null);
                } else {
                    File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "SNAPBOOTH");
                    if (!dir.exists()) dir.mkdirs();
                    File outFile = new File(dir, safeName);
                    try (FileOutputStream fos = new FileOutputStream(outFile)) {
                        fos.write(bytes);
                        fos.flush();
                    }
                    MediaScannerConnection.scanFile(
                            MainActivity.this,
                            new String[]{outFile.getAbsolutePath()},
                            new String[]{mime},
                            null
                    );
                }

                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Video saved to Movies/SNAPBOOTH!", Toast.LENGTH_SHORT).show());
                return true;
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Could not save video: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                return false;
            }
        }

        @JavascriptInterface
        public boolean shareImage(String base64Data, String filename, String title) {
            try {
                if (base64Data == null || base64Data.isEmpty()) return false;
                String cleanB64 = base64Data.contains(",") ? base64Data.substring(base64Data.indexOf(",") + 1) : base64Data;
                byte[] bytes = Base64.decode(cleanB64, Base64.DEFAULT);
                File shareDir = new File(getCacheDir(), "shared");
                if (!shareDir.exists()) shareDir.mkdirs();
                String safeName = (filename == null || filename.isEmpty())
                        ? ("snapbooth-share-" + System.currentTimeMillis() + ".png")
                        : filename;
                File shareFile = new File(shareDir, safeName);
                try (FileOutputStream fos = new FileOutputStream(shareFile)) {
                    fos.write(bytes);
                    fos.flush();
                }
                Uri contentUri = FileProvider.getUriForFile(
                        MainActivity.this,
                        getPackageName() + ".fileprovider",
                        shareFile
                );
                String mime = safeName.toLowerCase().endsWith(".jpg") || safeName.toLowerCase().endsWith(".jpeg")
                        ? "image/jpeg" : "image/png";
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType(mime);
                shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                runOnUiThread(() -> startActivity(Intent.createChooser(shareIntent, title != null && !title.isEmpty() ? title : "Share Photo Strip")));
                return true;
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Could not share: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                return false;
            }
        }

        @JavascriptInterface
        public String getAppVersion() {
            return "2.0.0";
        }
    }
}
