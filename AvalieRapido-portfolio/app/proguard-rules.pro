# Keep HostApduService, Quick Settings Tile, and NFC components intact
-keep class com.avalierapido.app.nfc.** { *; }
-keep class com.avalierapido.app.QuickCardTileService { *; }
-keep class com.avalierapido.app.model.** { *; }

# Keep Android Credential Manager & Google Identity classes
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Keep Firebase Auth & Firestore model/reflection entrypoints
-keepattributes Signature, InnerClasses, EnclosingMethod
-dontwarn com.google.errorprone.annotations.**
