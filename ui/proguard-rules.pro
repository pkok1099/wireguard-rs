# androidx.window:window-layout references the optional platform extension APIs
# (androidx.window.sidecar.* and androidx.window.extensions.*), but those
# artifacts are not on the classpath, so R8 fails the release build with
# "Missing class" errors. The app never calls those paths at runtime, so
# silence those warnings instead of shipping the extra artifacts.
-dontwarn androidx.window.**
