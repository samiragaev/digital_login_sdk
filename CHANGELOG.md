## 0.3.1

- Migrates the Android plugin to built-in Kotlin, so apps on Android Gradle
  Plugin 9 build without the "plugins that apply KGP" warning, and keep
  building in future Flutter versions. Apps on AGP 8 keep working.
- Updates the minimum supported SDK version to Flutter 3.44/Dart 3.12.
- Builds Android code with Java 17.
- Tested with Flutter 3.50.
- The published package no longer contains Android build outputs.

## 0.3.0

- **Fix (Android):** the DigitalLogin page no longer stays blank until the
  user reloads it. Android now opens the page in a plain Custom Tab through
  the SDK's own native plugin instead of `flutter_web_auth_2`, which used
  Chrome Auth Tabs even on browsers that do not support them.
- Redirects from the mygov app are still caught on Android.
- **Breaking (Android):** replace `com.linusu.flutter_web_auth_2.CallbackActivity`
  in `AndroidManifest.xml` with
  `io.github.samiragaev.digital_login_sdk.DigitalLoginRedirectActivity`
  (see step 3 of the README).
- Removed the `flutter_web_auth_2` dependency.

## 0.2.2

- Added a banner and screenshots to the README and pub.dev.


## 0.2.0

- **Fix (iOS):** signing in through the mygov app now completes. The redirect
  that mygov opens through the system is caught by the SDK's own iOS plugin
  (app delegate and `UIScene` delegate), the login sheet is closed and
  `authorize()` returns. Previously the sheet stayed open and nothing
  happened.
- The iOS implementation is now a native plugin, with CocoaPods and Swift
  Package Manager support. Android keeps using `flutter_web_auth_2`.
- **Breaking:** requires Flutter 3.38 / Dart 3.10 or newer.
- iOS apps must register the redirect URI scheme in `CFBundleURLTypes`.

## 0.1.0

Initial release.

- `DigitalLogin.authorize()` runs the OAuth 2.0 authorization code flow in
  `ASWebAuthenticationSession` (iOS) and Custom Tabs (Android).
- Production and test environments, plus custom endpoints.
- Mandatory `state` validation with constant-time comparison.
- Optional PKCE (S256) and OpenID Connect `nonce`.
- Strict callback validation: redirect URI match, duplicate parameter and
  oversized code rejection.
- Sealed `DigitalLoginException` hierarchy.
- `DigitalLoginButton` widget.
