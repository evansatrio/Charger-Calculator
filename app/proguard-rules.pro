# Keep WebView JS interface methods intact in case they are added later.
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
