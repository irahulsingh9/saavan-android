# R8 release rules for Saavan.
# App code uses Android framework classes and org.json; Media3 AARs contribute
# their own consumer ProGuard rules automatically (verified by assembleRelease).

# Keep line numbers hidden for security and size.
-renamesourcefileattribute SourceFile
-keepattributes SourceFile,LineNumberTable
