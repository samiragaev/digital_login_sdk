import 'package:meta/meta.dart';

import '../../domain/exceptions/digital_login_exception.dart';

/// Opens the login page in a secure system browser session and waits for the
/// redirect back to the app.
@internal
abstract interface class WebAuthDataSource {
  /// Opens [url] and completes with the full callback URL.
  ///
  /// Throws [DigitalLoginCancelledException] if the user closes the page and
  /// [DigitalLoginPlatformException] for other platform failures.
  Future<String> authenticate({
    required Uri url,
    required Uri redirectUri,
    required bool preferEphemeral,
  });
}
