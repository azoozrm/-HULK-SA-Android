package sa.hulksa.player.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri

/**
 * Opens a provider trailer with whatever handler the device exposes (YouTube app, browser or an
 * external player). A missing handler is reported to the viewer instead of crashing Details.
 */
internal fun launchTrailer(context: Context, url: String): Boolean {
    val opened = runCatching {
        val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
    if (!opened) {
        Toast.makeText(context, "لا يوجد تطبيق يشغل التريلر على هذا الجهاز", Toast.LENGTH_SHORT).show()
    }
    return opened
}
