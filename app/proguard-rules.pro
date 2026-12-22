# NOVA UI ProGuard / R8 Rules
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature
-keepattributes *Annotation*

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Keep DataStore protobuf / preferences
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# AppWidget host & launcher models
-keep class com.novanex.novaui.domain.models.** { *; }
-keep class com.novanex.novaui.data.database.** { *; }
