package rahulstech.android.expensetracker.backuprestore.model

import androidx.work.Data
import androidx.work.workDataOf
import rahulstech.android.expensetracker.backuprestore.Constants

data class Progress(
    val current: Int,
    val max: Int,
    val message: String?,
) {
    companion object {

        fun unbounded(current: Int, message: String? = null): Progress = Progress(current,-1,message)

        fun infinite( message: String? = null): Progress = Progress(-1,-1,message)
    }

    val isInFinite: Boolean get() = current < 0 && max < 0

    val isUnbounded: Boolean get() = current >= 0 && max < 0

    fun toWorkData(): Data = workDataOf(
        Constants.DATA_PROGRESS_MESSAGE to message,
        Constants.DATA_PROGRESS_CURRENT to current,
        Constants.DATA_PROGRESS_MAX to max
    )
}