# Digi Wear OS release shrinking rules

# On-watch watch face validator: internals are obfuscated and may use reflection, so keep as-is
-keep class com.google.android.wearable.watchface.validator.** { *; }
-dontwarn com.google.android.wearable.watchface.validator.**

# APK signing (apksig)
-keep class com.android.apksig.** { *; }
-dontwarn com.android.apksig.**

# Referenced by the validator but unused on the watch
-dontwarn javax.annotation.**
-dontwarn org.checkerframework.**
-dontwarn com.google.errorprone.**
-dontwarn com.google.j2objc.**
-dontwarn org.slf4j.**
-dontwarn java.lang.management.**
-dontwarn javax.xml.**
-dontwarn org.w3c.dom.**
-dontwarn org.xml.sax.**
-dontwarn javax.lang.model.**
-dontwarn org.eclipse.wst.xml.xpath2.**

# The validator loads XML parsers by name (DocumentBuilderFactory etc.) -> must not be removed
-keep class org.apache.xerces.** { *; }
-keep class org.apache.xml.** { *; }
-keep class org.apache.xpath.** { *; }
-keep class org.eclipse.wst.** { *; }
-dontwarn org.apache.**

# XML standard interfaces bundled with Xerces (org.w3c.dom etc.) must keep the same names as the built-in system classes -> no renaming
-keep class org.w3c.** { *; }
-keep class org.xml.** { *; }
-keep class javax.xml.** { *; }
