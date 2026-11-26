package io.github.samiragaev.digital_login_sdk

import android.app.Activity
import android.os.Bundle

class DigitalLoginRedirectActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DigitalLoginSdkPlugin.handleRedirect(intent?.data)
        DigitalLoginSdkPlugin.returnIntent(this)?.let(::startActivity)
        finish()
    }
}
