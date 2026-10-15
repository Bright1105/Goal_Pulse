# Keep Kotlinx Serialization models
-keep @kotlinx.serialization.Serializable class * { *; }

# Keep Enum values used in Serialization
-keepclassmembers enum * {
    **[] $VALUES;
    public *;
}

# Preserve the names of your data classes to prevent JSON parsing errors in Release mode
-keepnames class app.goal.goalpulse.data.model.** { *; }