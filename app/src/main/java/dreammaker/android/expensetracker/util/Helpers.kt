package dreammaker.android.expensetracker.util

import android.content.Context
import androidx.core.content.pm.PackageInfoCompat

object Helpers {

    fun getAppVersion(context: Context): Pair<String, Long> {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        val name = info.versionName ?: throw IllegalStateException("fail to retrieve app version name")
        val code = PackageInfoCompat.getLongVersionCode(info)
        return name to code
    }
}