# Keep JavascriptInterface bridge methods
-keepclassmembers class com.example.FinbooJsBridge {
    @android.webkit.JavascriptInterface <methods>;
}
