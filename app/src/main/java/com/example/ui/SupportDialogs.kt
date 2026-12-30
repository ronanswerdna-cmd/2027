package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.CryptoMGConfig

private const val PAGE_URL = "https://www.facebook.com/profile.php?id=61586812282195"

@Composable
fun FollowPageDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Soutenez le créateur") },
        text = { Text("Abonnez-vous à la page pour soutenir le créateur.") },
        confirmButton = {
            Button(onClick = {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PAGE_URL))) }
                onDismiss()
            }) { Text("S’abonner") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Plus tard") } }
    )
}

@Composable
fun DonationDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    fun copy(number: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Numéro", number))
        Toast.makeText(context, "Numéro copié", Toast.LENGTH_SHORT).show()
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Soutenez le créateur") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Raha naha afapo anao ilay Bot tsika dia mba manaova Don kely na 1000ar fotsiny aza ho an mpamorona")
                OutlinedButton(onClick = { copy(CryptoMGConfig.AIRTEL_NUMBER) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Airtel Money : ${CryptoMGConfig.AIRTEL_NUMBER}\n${CryptoMGConfig.AIRTEL_NAME}\nToucher pour copier")
                }
                OutlinedButton(onClick = { copy(CryptoMGConfig.MVOLA_NUMBER) }, modifier = Modifier.fillMaxWidth()) {
                    Text("MVola : ${CryptoMGConfig.MVOLA_NUMBER}\n${CryptoMGConfig.MVOLA_NAME}\nToucher pour copier")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fermer") } }
    )
}
