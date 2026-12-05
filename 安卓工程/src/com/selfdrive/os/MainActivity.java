package com.selfdrive.os;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.view.WindowInsets;
import android.graphics.drawable.ColorDrawable;
import android.webkit.GeolocationPermissions;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.File;

public class MainActivity extends Activity {

    private static final int REQ_FILE = 1001;
    private static final int REQ_PERM = 1002;

    private WebView web;
    private ValueCallback<Uri[]> pending;
    private Uri cameraUri;
    /** 当前主题的画布底色（浅色 #EDF1F8 / 深色 #060911），onResume 时重新刷 window + WebView 背景消除闪屏 */
    private int bootBg;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setupEdgeToEdge();
        // 开屏底色跟随上次主题（NativeUI.setDark 持久化）：直接用页面画布色，
        // 序列为「画布色 → 页面（同色）」，彻底消除白屏/浅蓝/主题色之间的跳变闪烁。
        // 首次安装（无记录）默认浅色画布。
        boolean darkBg = getSharedPreferences("reminders", MODE_PRIVATE).getBoolean("darkBg", false);
        bootBg = darkBg ? 0xFF060911 : 0xFFEDF1F8;
        getWindow().setBackgroundDrawable(new ColorDrawable(bootBg));

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        // 允许 file:// 页面跨域访问 https 接口（一言金句 / 版本检查 / 更新包下载），否则 fetch 会被静默拦截
        s.setAllowFileAccessFromFileURLs(true);
        s.setAllowUniversalAccessFromFileURLs(true);
        s.setAllowContentAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setGeolocationEnabled(true);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        if (Build.VERSION.SDK_INT >= 21) {
            s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }
        // WebView 底色层无法删除（引擎机制），设为本次主题的画布色，与窗口背景一致
        web.setBackgroundColor(bootBg);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.addJavascriptInterface(new NativeUI(this), "NativeUI");

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin,
                    GeolocationPermissions.Callback cb) {
                if (!hasLoc()) requestPerms();
                cb.invoke(origin, true, false);
            }

            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb,
                    FileChooserParams params) {
                if (pending != null) pending.onReceiveValue(null);
                pending = cb;

                // 根据前端 accept 区分：JSON 文件走系统文件选择器，图片走拍照+相册
                boolean wantJson = false;
                try {
                    String[] accepts = params.getAcceptTypes();
                    if (accepts != null) {
                        for (String a : accepts) {
                            if (a != null && (a.contains("json") || a.endsWith(".json"))) { wantJson = true; break; }
                        }
                    }
                } catch (Exception ignored) {}

                if (wantJson) {
                    Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
                    pick.setType("application/json");
                    pick.addCategory(Intent.CATEGORY_OPENABLE);
                    Intent chooser = Intent.createChooser(pick, "选择备份文件");
                    try {
                        startActivityForResult(chooser, REQ_FILE);
                    } catch (Exception e) {
                        pending = null; return false;
                    }
                    return true;
                }

                Intent cam = null;
                if (hasCam()) {
                    File f = new File(getCacheDir(), "shot_" + System.currentTimeMillis() + ".jpg");
                    try { if (!f.exists()) f.createNewFile(); } catch (Exception ignored) { }
                    cameraUri = FileProviderLite.uriFor(f);
                    cam = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    cam.putExtra(MediaStore.EXTRA_OUTPUT, cameraUri);
                    cam.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                            | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                }

                Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
                pick.setType("image/*");
                Intent chooser = new Intent(Intent.ACTION_CHOOSER);
                chooser.putExtra(Intent.EXTRA_INTENT, pick);
                chooser.putExtra(Intent.EXTRA_TITLE, "拍照或选择照片");
                if (cam != null) {
                    chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{cam});
                }
                try {
                    startActivityForResult(chooser, REQ_FILE);
                } catch (Exception e) {
                    pending = null;
                    return false;
                }
                return true;
            }
        });

        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView v, String url) {
                pushInsets(lastTop, lastBottom, true);   // 页面就绪后把系统栏高度注入 CSS 变量
            }

            private boolean openExternal(String url) {
                if (url == null) return false;
                // 下载安装包交给系统浏览器/下载管理器（前端下载链路，不走原生安装）
                if (url.toLowerCase().contains(".apk")) {
                    try {
                        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                    } catch (Exception ignored) {}
                    return true;
                }
                return false;
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, String url) {
                return openExternal(url);
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, android.webkit.WebResourceRequest req) {
                try {
                    return openExternal(req.getUrl() == null ? null : req.getUrl().toString());
                } catch (Exception e) {
                    return false;
                }
            }
        });
        setContentView(web);
        // 不再注入 --kbd：Manifest 已用 adjustResize，WebView 视口会自动缩到键盘上方，
        // fixed 的 tabbar 自然贴键盘上沿。若再单独注入键盘高度并算进 --safeB，
        // 同一高度被扣两次 → tab 顶起、留白、滑动时空白越来越大。
        web.loadUrl("file:///android_asset/index.html");
        applySystemBars(false);

        if (!hasCam() || !hasLoc()) requestPerms();
    }

    /* ===== 沉浸式：状态栏 / 导航栏透明，页面铺到刘海与小白条下方（主流 App 做法） ===== */
    /* 软键盘完全交给 Manifest 的 adjustResize：视口自动缩到键盘上方，
       fixed 的 tabbar / 聊天输入框自然贴键盘上沿，无空白、不随滑动漂移。
       早期版本曾额外把键盘高度注入 --kbd 并计入 --safeB，导致同一高度被扣两次，
       出现「tab 上移留白、越滑空白越大、聊天记录无法滚动」，已移除。 */
    private int lastTop = -1, lastBottom = -1;

    private void setupEdgeToEdge() {
        getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
        getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 28) {
            // 允许内容绘制进刘海区域（否则竖屏时顶部仍会留出一条色带）
            getWindow().getAttributes().layoutInDisplayCutoutMode =
                    android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
        getWindow().getDecorView().setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int top, bottom;
                if (Build.VERSION.SDK_INT >= 30) {
                    // 关键：getSystemWindowInsetBottom() 在 Android 11+ 同样会把软键盘算进去
                    //（systemWindowInsets = 系统栏 ∪ 刘海 ∪ IME）。键盘由 Manifest 的 adjustResize
                    // 处理，这里只取系统栏+刘海，明确排除 IME，否则键盘弹出时 --sab 被撑大 →
                    // tab 被顶起、与键盘之间留出空白、且随 insets 重复派发不断上漂。
                    android.graphics.Insets sys = insets.getInsets(
                            WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    top = sys.top;
                    bottom = sys.bottom;
                } else {
                    top = insets.getSystemWindowInsetTop();
                    bottom = insets.getSystemWindowInsetBottom();
                    // Android 11 以下拿不到 ime() 拆分：键盘帧（bottom 超过屏幕 25%）跳过，
                    // 沿用上一次的导航栏高度
                    if (bottom > getResources().getDisplayMetrics().heightPixels * 0.25) {
                        if (lastBottom >= 0) pushInsets(top, lastBottom, false);
                        return insets;
                    }
                }
                pushInsets(top, bottom, false);
                return insets;
            }
        });
    }

    /** 把状态栏 / 导航栏高度（换算为 CSS px）写入网页根节点的 --sat / --sab，供 CSS 留白。 */
    private void pushInsets(int topPx, int bottomPx, boolean force) {
        if (topPx < 0) return;
        if (!force && topPx == lastTop && bottomPx == lastBottom) return;
        lastTop = topPx;
        lastBottom = bottomPx;
        if (web == null) return;
        float d = getResources().getDisplayMetrics().density;
        String js = "document.documentElement.style.setProperty('--sat','" + (topPx / d)
                + "px');document.documentElement.style.setProperty('--sab','" + (bottomPx / d) + "px');";
        web.evaluateJavascript(js, null);
    }

    /** 深浅色切换时：① 系统栏图标明暗 ② window 背景 ③ WebView 底色 全链路同色 */
    void applySystemBars(boolean dark) {
        if (Build.VERSION.SDK_INT >= 30) {
            android.view.WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                int light = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                c.setSystemBarsAppearance(dark ? 0 : light, light);
            }
        } else if (Build.VERSION.SDK_INT >= 23) {
            View dv = getWindow().getDecorView();
            int flags = dv.getSystemUiVisibility();
            if (dark) flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            else flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) {
                if (dark) flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                else flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            dv.setSystemUiVisibility(flags);
        }
        // 同时更新 bootBg 成员 + 刷 window 背景 + WebView 底色，确保主题切换后全链路同色
        bootBg = dark ? 0xFF060911 : 0xFFEDF1F8;
        getWindow().setBackgroundDrawable(new ColorDrawable(bootBg));
        if (web != null) web.setBackgroundColor(bootBg);
    }

    private boolean hasCam() {
        return checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasLoc() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPerms() {
        requestPermissions(new String[]{
                Manifest.permission.CAMERA,
                Manifest.permission.ACCESS_FINE_LOCATION}, REQ_PERM);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == REQ_FILE) {
            Uri[] out = null;
            if (res == RESULT_OK) {
                Uri u = null;
                if (data != null && data.getData() != null) {
                    u = data.getData();
                } else if (cameraUri != null) {
                    u = cameraUri;
                }
                if (u != null) out = new Uri[]{u};
            }
            if (pending != null) {
                pending.onReceiveValue(out);
                pending = null;
            }
            return;
        }
        super.onActivityResult(req, res, data);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 关键：系统恢复 Activity 时会短暂显示 windowBackground（styles.xml），
        // 先把它刷成 bootBg，跟 WebView 底色/HTML 画布完全同色 → 这一瞬间不再有色差。
        getWindow().setBackgroundDrawable(new ColorDrawable(bootBg));
        if (web != null) {
            web.setBackgroundColor(bootBg);
            web.onResume();
            web.resumeTimers();
            web.requestFocus();
            // 强制立即重绘，不等下一次 VSync
            web.postInvalidate();
            web.requestLayout();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (web != null) {
            web.onPause();
            web.pauseTimers();
        }
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
