package ru.nto.guestmanagement.mobile.task.a2

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.data.TimeProvider
import ru.nto.guestmanagement.mobile.model.PassStatus
import ru.nto.guestmanagement.mobile.model.PassData
import ru.nto.guestmanagement.mobile.ui.PassQr
import ru.nto.guestmanagement.mobile.ui.TestIds
import ru.nto.guestmanagement.mobile.ui.statusColor

/** A2. Метка статуса и QR-код (или заглушка «QR-код недоступен»). */
@Composable
fun PassAccessPanel(data: PassData, timeProvider: TimeProvider, modifier: Modifier = Modifier) {
    val status = calculatePassStatus(data.pass, data.scans, timeProvider.now())
    val (text, color) = when (status) {
        PassStatus.ACTIVE -> R.string.pass_status_active to R.color.status_active
        PassStatus.NOT_STARTED -> R.string.pass_status_not_started to R.color.status_not_started
        PassStatus.EXPIRED -> R.string.pass_status_expired to R.color.status_expired
        PassStatus.EXHAUSTED -> R.string.pass_status_exhausted to R.color.status_exhausted
        PassStatus.BLOCKED -> R.string.pass_status_blocked to R.color.status_blocked
    }
    Column(modifier.padding(16.dp)) {
        Text(
            stringResource(text),
            modifier = Modifier.testTag(TestIds.PASS_STATUS).statusColor(colorResource(color)),
            color = colorResource(color),
        )
        if (status == PassStatus.ACTIVE) PassQr(data.pass.qrCode)
        else Text(stringResource(R.string.qr_unavailable), modifier = Modifier.testTag(TestIds.PASS_QR_HIDDEN))
    }
}
