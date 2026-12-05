package dreammaker.android.expensetracker.ui.model

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.component.MessageDialog
import dreammaker.android.expensetracker.core.ui.component.ProgressDialog
import dreammaker.android.expensetracker.core.ui.component.YesNoDialog

sealed interface UiDialog {

    data object None: UiDialog

    data object PendingDelete: UiDialog {
        @Composable
        fun Dialog(body: String = stringResource(R.string.message_delete_progress)) {
            ProgressDialog(
                body = body,
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        }
    }

    data class DeleteError(val cause: Throwable): UiDialog {

        @Composable
        fun Dialog(
            body: String,
            onDismiss: () -> Unit
        ) {
            MessageDialog(
                body = body,
                onDismiss = onDismiss
            )
        }
    }

    data object PendingSave: UiDialog {

        @Composable
        fun Dialog(body: String = stringResource(R.string.message_save_progress)) {
            ProgressDialog(
                body = body,
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        }
    }

    data class SaveError(val cause: Throwable): UiDialog {

        @Composable
        fun Dialog(
            body: String,
            onDismiss: ()-> Unit,
        ) {
            MessageDialog(
                body = body,
                onDismiss = onDismiss
            )
        }
    }

    data object AddMore: UiDialog {
        @Composable
        fun Dialog(
            onAddMore: ()-> Unit,
            onDismiss: () -> Unit,
            header: String = stringResource(R.string.label_add_more),
            body: String = ""
        ) {
            YesNoDialog(
                header = header,
                body = body,
                onYes = onAddMore,
                onNo = onDismiss
            )
        }
    }

    data class ConfirmDelete(val data: Any? = null): UiDialog {
        @Composable
        fun Dialog(
            body: String,
            onConfirm: ()-> Unit,
            onDismiss: () -> Unit,
            header: String = "",
        ) {
            YesNoDialog(
                header = header,
                body = body,
                yesText = stringResource(R.string.label_no),
                noText = stringResource(R.string.label_yes),
                onYes = onDismiss,
                onNo = onConfirm
            )
        }
    }
}