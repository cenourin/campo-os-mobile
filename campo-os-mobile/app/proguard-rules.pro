# Add project specific ProGuard rules here.
# https://developer.android.com/studio/build/shrink-code

# Keep JNI-facing methods (called by name from src/main/cpp/integrity_checker.cpp)
-keepclasseswithmembers class com.portfolio.campoos.integrity.IntegrityChecker {
    native <methods>;
}
