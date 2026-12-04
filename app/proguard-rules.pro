# Keep WebView JavaScript bridge methods intact under R8/ProGuard
-keepattributes JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keepclassmembers class com.example.bridge.ConnectXBridge {
    public *;
}
