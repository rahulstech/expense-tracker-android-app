package dreammaker.android.expensetracker.ui.navigation

import android.net.Uri
import androidx.navigation.NavType
import androidx.savedstate.SavedState
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val HistoryListViewModeNavType = object: NavType<AppDestination.HistoryList.Mode>(false) {
    override fun put(
        bundle: SavedState,
        key: String,
        value: AppDestination.HistoryList.Mode
    ) {
        bundle.putString(key,Json.encodeToString(value))
    }

    override fun get(
        bundle: SavedState,
        key: String
    ): AppDestination.HistoryList.Mode? {
        return bundle.getString(key)?.let { value ->
            Json.decodeFromString<AppDestination.HistoryList.Mode>(value)
        }
    }

    override fun parseValue(value: String): AppDestination.HistoryList.Mode {
        return Json.decodeFromString<AppDestination.HistoryList.Mode>(Uri.decode(value))
    }

    override fun serializeAsValue(value: AppDestination.HistoryList.Mode): String {
        return Uri.encode(Json.encodeToString(value))
    }
}

val HistoryInputModeNavType = object: NavType<AppDestination.HistoryInput.Mode>(false) {

    override fun put(
        bundle: SavedState,
        key: String,
        value: AppDestination.HistoryInput.Mode
    ) {
        bundle.putString(key,Json.encodeToString(value))
    }

    override fun get(
        bundle: SavedState,
        key: String
    ): AppDestination.HistoryInput.Mode? {
        return bundle.getString(key)?.let { value ->
            Json.decodeFromString<AppDestination.HistoryInput.Mode>(value)
        }
    }

    override fun parseValue(value: String): AppDestination.HistoryInput.Mode {
        return Json.decodeFromString<AppDestination.HistoryInput.Mode>(Uri.decode(value))
    }

    override fun serializeAsValue(value: AppDestination.HistoryInput.Mode): String {
        return Uri.encode(Json.encodeToString(value))
    }
}