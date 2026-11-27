package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.testTag
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.time.format.DateTimeFormatter

/**
 * A1. Карточка владельца: ФИО, организация, срок действия, лимит проходов.
 * Подробности и теги — в README.md и в техническом задании.
 */
@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    val date = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    val time = DateTimeFormatter.ofPattern("HH:mm")
    val sameDay = pass.validFrom.toLocalDate() == pass.validTo.toLocalDate()
    val organization = pass.visitor.organization
    val period = if (sameDay) {
        stringResource(
            R.string.pass_valid_same_day,
            pass.validFrom.format(date),
            pass.validFrom.format(time),
            pass.validTo.format(time),
        )
    } else {
        stringResource(
            R.string.pass_valid_range,
            pass.validFrom.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")),
            pass.validTo.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")),
        )
    }
    Card(modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(pass.visitor.fullName, modifier = Modifier.testTag(TestIds.PASS_HOLDER))
            if (!organization.isNullOrBlank()) {
                Text(organization, modifier = Modifier.testTag(TestIds.PASS_ORGANIZATION))
            }
            Text(period, modifier = Modifier.testTag(TestIds.PASS_VALID_PERIOD))
            Text(
                if (pass.maxEntries == 1) stringResource(R.string.pass_single_entry)
                else stringResource(entriesString(pass.maxEntries), pass.maxEntries),
                modifier = Modifier.testTag(TestIds.PASS_ENTRIES_LIMIT),
            )
        }
    }
}

private fun entriesString(value: Int): Int = when {
    value % 100 in 11..14 -> R.string.pass_entries_limit_many
    value % 10 == 1 -> R.string.pass_entries_limit_one
    value % 10 in 2..4 -> R.string.pass_entries_limit_few
    else -> R.string.pass_entries_limit_many
}
