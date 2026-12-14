package bd.orgs.tasbihonline.app.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

/** Standard destructive or multi-choice confirmation dialog with clear accessible actions. */
@Composable
fun ConfirmationDialog(
    title: String,
    body: String,
    confirmText: String,
    dismissText: String,
    secondaryText: String? = null,
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onSecondary: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(text = body, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    )
                } else {
                    ButtonDefaults.buttonColors()
                },
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            if (secondaryText != null && onSecondary != null) {
                OutlinedButton(onClick = onSecondary) {
                    Text(secondaryText)
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text(dismissText)
                }
            }
        },
    )
}
