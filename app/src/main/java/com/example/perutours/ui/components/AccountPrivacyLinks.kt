package com.example.perutours.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler

private const val SUPPORT_URL = "https://peru-tours-bc8f8.web.app"
private const val SUPPORT_EMAIL = "msanchezosorio88@gmail.com"

@Composable
internal fun AccountPrivacyLinks(
    modifier: Modifier = Modifier,
    showDeletion: Boolean = false
) {
    val uriHandler = LocalUriHandler.current
    var showOpenError by remember { mutableStateOf(false) }

    fun openLink(path: String) {
        showOpenError = try {
            uriHandler.openUri("$SUPPORT_URL/$path/")
            false
        } catch (_: IllegalArgumentException) {
            true
        }
    }

    Column(modifier = modifier) {
        TextButton(onClick = { openLink("privacidad") }) {
            Text("Política de privacidad")
        }
        if (showDeletion) {
            TextButton(onClick = { openLink("eliminar-cuenta") }) {
                Text("Solicitar eliminación de cuenta")
            }
        }
        if (showOpenError) {
            Text(
                text = "No pudimos abrir el enlace. Escríbenos a $SUPPORT_EMAIL.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
