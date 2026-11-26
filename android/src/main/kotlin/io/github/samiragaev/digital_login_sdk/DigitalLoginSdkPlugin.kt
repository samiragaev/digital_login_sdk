package io.github.samiragaev.digital_login_sdk

import android.app.Activity
import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.browser.customtabs.CustomTabsIntent
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.embedding.engine.plugins.activity.ActivityAware
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel

class DigitalLoginSdkPlugin : FlutterPlugin, MethodChannel.MethodCallHandler, ActivityAware {
    private var channel: MethodChannel? = null
    private var activity: Activity? = null

    override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel = MethodChannel(binding.binaryMessenger, CHANNEL).also {
            it.setMethodCallHandler(this)
        }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel?.setMethodCallHandler(null)
        channel = null
    }

    override fun onAttachedToActivity(binding: ActivityPluginBinding) = attach(binding.activity)

    override fun onReattachedToActivityForConfigChanges(binding: ActivityPluginBinding) =
        attach(binding.activity)

    override fun onDetachedFromActivityForConfigChanges() = detach()

    override fun onDetachedFromActivity() = detach()

    private fun attach(activity: Activity) {
        this.activity = activity
        hostActivityClass = activity.javaClass
        activity.application.registerActivityLifecycleCallbacks(lifecycle)
    }

    private fun detach() {
        activity?.application?.unregisterActivityLifecycleCallbacks(lifecycle)
        activity = null
    }

    override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        when (call.method) {
            "authorize" -> authorize(call, result)
            "cancel" -> {
                finish { it.error(CANCELED, CANCELED_MESSAGE, null) }
                result.success(null)
            }
            else -> result.notImplemented()
        }
    }

    private fun authorize(call: MethodCall, result: MethodChannel.Result) {
        if (pending != null) {
            result.error("IN_PROGRESS", "An authorization is already in progress.", null)
            return
        }
        val url = call.argument<String>("url")?.let(Uri::parse)
        val redirect = call.argument<String>("redirectUri")?.let(Uri::parse)
        if (url == null || redirect?.scheme == null) {
            result.error("INVALID_ARGUMENTS", "url and redirectUri are required.", null)
            return
        }
        val host = activity
        if (host == null) {
            result.error("NO_ACTIVITY", "DigitalLogin needs a foreground activity.", null)
            return
        }

        pending = Pending(result, redirect)
        tabOpened = false
        try {
            CustomTabsIntent.Builder()
                .setShowTitle(true)
                .setShareState(CustomTabsIntent.SHARE_STATE_OFF)
                .build()
                .launchUrl(host, url)
        } catch (error: ActivityNotFoundException) {
            finish { it.error("NO_BROWSER", "No browser is available to open DigitalLogin.", null) }
        } catch (error: SecurityException) {
            finish { it.error("NO_BROWSER", "The selected browser cannot be opened.", error.message) }
        }
    }

    private val lifecycle = object : Application.ActivityLifecycleCallbacks {
        override fun onActivityPaused(activity: Activity) {
            if (activity === this@DigitalLoginSdkPlugin.activity && pending != null) tabOpened = true
        }

        override fun onActivityResumed(activity: Activity) {
            if (activity !== this@DigitalLoginSdkPlugin.activity || !tabOpened) return
            tabOpened = false
            mainHandler.post { finish { it.error(CANCELED, CANCELED_MESSAGE, null) } }
        }

        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
        override fun onActivityStarted(activity: Activity) = Unit
        override fun onActivityStopped(activity: Activity) = Unit
        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
        override fun onActivityDestroyed(activity: Activity) = Unit
    }

    private class Pending(val result: MethodChannel.Result, val redirect: Uri)

    companion object {
        private const val CHANNEL = "digital_login_sdk"
        private const val CANCELED = "CANCELED"
        private const val CANCELED_MESSAGE = "The user cancelled the login."

        private val mainHandler = Handler(Looper.getMainLooper())
        private var pending: Pending? = null
        private var tabOpened = false
        private var hostActivityClass: Class<out Activity>? = null

        private fun finish(complete: (MethodChannel.Result) -> Unit) {
            val current = pending ?: return
            pending = null
            tabOpened = false
            complete(current.result)
        }

        internal fun handleRedirect(uri: Uri?) {
            val current = pending ?: return
            if (uri == null || !matches(uri, current.redirect)) return
            finish { it.success(uri.toString()) }
        }

        internal fun returnIntent(context: Context): Intent? {
            val intent = hostActivityClass?.let { Intent(context, it) }
                ?: context.packageManager.getLaunchIntentForPackage(context.packageName)
                ?: return null
            return intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP,
            )
        }

        private fun matches(uri: Uri, redirect: Uri): Boolean {
            fun path(value: Uri) = (value.path ?: "").trimEnd('/')
            return uri.scheme.equals(redirect.scheme, ignoreCase = true) &&
                (uri.host ?: "").equals(redirect.host ?: "", ignoreCase = true) &&
                path(uri) == path(redirect)
        }
    }
}
