# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

# Room (KSP handles most, keep entities for runtime)
-keep class com.yuzubaby.app.data.db.entity.** { *; }
