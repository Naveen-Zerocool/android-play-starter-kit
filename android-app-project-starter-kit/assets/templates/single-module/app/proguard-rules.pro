# Project-specific R8 / ProGuard rules.
# Most libraries (Retrofit 3, OkHttp, kotlinx.serialization, Room, Hilt) ship their own consumer rules.
# Add rules here only when needed, and explain why next to each one.

# Keep line numbers for readable crash stack traces (upload mapping.txt to Play Console).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
