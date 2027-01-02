package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.i18n.LocalizationManager
import com.example.data.model.AppLanguage
import com.example.data.model.PdfReportMode
import com.example.pdf.PdfReportGenerator
import java.io.File

@Composable
fun PdfExportCustomizerDialog(
    lang: AppLanguage,
    bilingual: Boolean,
    onBilingualChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (PdfReportMode) -> Unit
) {
    var selectedMode by remember { mutableStateOf(PdfReportMode.FULL_BOOK) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                LocalizationManager.t(lang, "export_pdf"),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Choose report format for plain-language \"Aam Bhasha\" export:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ModeOptionCard(
                    selected = selectedMode == PdfReportMode.COMPACT_3_PAGE,
                    title = LocalizationManager.t(lang, "pdf_compact"),
                    subtitle = "Cover, D1/D9 charts, planets, 4 meters, Yogas, Mangal Bhang, remedies & Sade Sati.",
                    isBook = false,
                    onClick = { selectedMode = PdfReportMode.COMPACT_3_PAGE },
                    modifier = Modifier.testTag("pdf_mode_compact")
                )
                ModeOptionCard(
                    selected = selectedMode == PdfReportMode.FULL_BOOK,
                    title = LocalizationManager.t(lang, "pdf_full_book"),
                    subtitle = "10-page consultation book: Cover & TOC, 4 charts, SAV 337, all 12 houses, all 9 planets, Sade Sati 2027–2037 & Dasha roadmap.",
                    isBook = true,
                    onClick = { selectedMode = PdfReportMode.FULL_BOOK },
                    modifier = Modifier.testTag("pdf_mode_full")
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = bilingual,
                        onCheckedChange = onBilingualChange,
                        modifier = Modifier.testTag("pdf_bilingual_checkbox")
                    )
                    Text(
                        LocalizationManager.t(lang, "bilingual_checkbox_label"),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedMode) },
                modifier = Modifier.testTag("pdf_generate_confirm_btn")
            ) {
                Text(LocalizationManager.t(lang, "generate_pdf"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(LocalizationManager.t(lang, "cancel")) }
        }
    )
}

@Composable
private fun ModeOptionCard(
    selected: Boolean,
    title: String,
    subtitle: String,
    isBook: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (isBook) Icons.Rounded.AutoStories else Icons.Rounded.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun PdfReadyDialog(
    file: File,
    subject: String,
    lang: AppLanguage,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Rounded.CheckCircle,
                contentDescription = "PDF ready",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )
        },
        title = {
            Text(
                LocalizationManager.t(lang, "pdf_ready"),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "$subject\nSaved cleanly on your device (${file.name}).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        val ok = PdfReportGenerator.openPdfFile(context, file)
                        if (!ok) {
                            Toast.makeText(context, "No PDF viewer app found — try Share or Print.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pdf_ready_open_btn")
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(LocalizationManager.t(lang, "open_pdf"))
                }
                OutlinedButton(
                    onClick = {
                        PdfReportGenerator.sharePdfFile(context, file, directWhatsApp = true, subject = subject)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pdf_ready_whatsapp_btn")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(LocalizationManager.t(lang, "share_whatsapp"), maxLines = 1)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            PdfReportGenerator.sharePdfFile(context, file, directWhatsApp = false, subject = subject)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("pdf_ready_share_btn")
                    ) {
                        Text(LocalizationManager.t(lang, "share"), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            PdfReportGenerator.printPdfFile(context, file, subject)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("pdf_ready_print_btn")
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(LocalizationManager.t(lang, "print_pdf"), maxLines = 1)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(LocalizationManager.t(lang, "done")) }
        }
    )
}
