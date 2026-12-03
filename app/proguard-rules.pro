# Linkside release R8 / ProGuard rules
# Keep enough for Moshi Kotlin reflection + Retrofit; let R8 obfuscate the rest.

# ---- Moshi (KotlinJsonAdapterFactory uses reflection on model constructors) ----
-keep class com.squareup.moshi.** { *; }
-keep @com.squareup.moshi.JsonClass class * { *; }
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}
-keep class kotlin.Metadata { *; }
-keepclassmembers class kotlin.Metadata {
    public <methods>;
}
-keep class com.linkside.app.data.model.** { *; }
-keepclassmembers class com.linkside.app.data.model.** {
    <init>(...);
    <fields>;
}

# ---- Retrofit / OkHttp ----
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepattributes AnnotationDefault
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-dontwarn javax.annotation.**

# Keep API interface method signatures (Retrofit service)
-keep interface com.linkside.app.data.api.LinksideApi { *; }

# ---- Firebase Messaging ----
-keep class com.google.firebase.** { *; }
-keep class com.linkside.app.push.LinksideFirebaseMessagingService { *; }
-dontwarn com.google.firebase.**

# ---- Google / Credentials sign-in ----
-keep class com.google.android.gms.** { *; }
-keep class com.google.android.libraries.identity.** { *; }
-dontwarn com.google.android.gms.**

# ---- Stripe PaymentSheet ----
-keep class com.stripe.** { *; }
-dontwarn com.stripe.**

# ---- ML Kit pose ----
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**

# ---- Coil / ZXing ----
-dontwarn coil.**
-keep class com.google.zxing.** { *; }

# ---- Enums used in JSON / UI ----
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ---- Kotlin / coroutines ----
-dontwarn kotlinx.coroutines.**
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
