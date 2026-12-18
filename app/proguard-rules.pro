# Regras do R8 para o build de release.

# Mantém números de linha nos relatórios do Crashlytics.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Gson lê os campos dos DTOs por reflexão: não podem ser renomeados nem removidos.
-keepattributes Signature, *Annotation*, InnerClasses, EnclosingMethod
-keep class br.com.encontreinashopee.data.remote.dto.** { *; }
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class * extends com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken

# Retrofit: interfaces de API e funções suspensas.
-keep,allowobfuscation interface br.com.encontreinashopee.data.remote.AchadinhosApi
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**
