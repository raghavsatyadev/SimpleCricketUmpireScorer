# Release R8 rules. Room, Koin, kotlinx.serialization, Ktor and Coil ship their own consumer
# rules; add keeps here only for code reached by name that those rules miss.

-renamesourcefileattribute SourceFile

-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
