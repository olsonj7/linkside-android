package com.linkside.app.ui.tournaments

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.model.TournamentParticipant
import com.linkside.app.data.model.cartSignPages
import com.linkside.app.data.model.hasCartSigns
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors
import java.io.File
import java.io.FileOutputStream
import android.content.Intent
import android.graphics.Color as AndroidColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartSignsScreen(
    tournament: Tournament,
    participants: List<TournamentParticipant>,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var includeTeam by remember { mutableStateOf(true) }
    var includeGroup by remember { mutableStateOf(true) }
    val ready = hasCartSigns(participants)
    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Cart Signs", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Team name", modifier = Modifier.weight(1f), color = LinksideColors.TextPrimary)
                Switch(checked = includeTeam, onCheckedChange = { includeTeam = it })
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Group name", modifier = Modifier.weight(1f), color = LinksideColors.TextPrimary)
                Switch(checked = includeGroup, onCheckedChange = { includeGroup = it })
            }
            Text(
                "One US Letter page per cart. Starting hole prints in the footer — cart numbers stay off the sign.",
                style = MaterialTheme.typography.bodySmall,
                color = LinksideColors.TextSecondary,
            )
            if (!ready) {
                Text(
                    "Assign players to teams & carts first…",
                    color = LinksideColors.Terracotta,
                    fontWeight = FontWeight.Medium,
                )
            }
            PrimaryButton(
                title = "Print / Share Cart Signs",
                onClick = {
                    val file = writeCartSignsPdf(context, tournament, participants, includeTeam, includeGroup)
                    if (file == null) {
                        Toast.makeText(context, "Couldn’t build cart signs.", Toast.LENGTH_SHORT).show()
                    } else {
                        sharePdf(context, file)
                    }
                },
                enabled = ready,
            )
        }
    }
}

private fun writeCartSignsPdf(
    context: Context,
    tournament: Tournament,
    participants: List<TournamentParticipant>,
    includeTeamName: Boolean,
    includeGroupName: Boolean,
): File? {
    val pages = cartSignPages(participants)
    if (pages.isEmpty()) return null
    val pageWidth = 612
    val pageHeight = 792
    val margin = 54f
    val doc = PdfDocument()
    val titlePaint = Paint().apply {
        color = AndroidColor.DKGRAY
        textSize = 22f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }
    val teamPaint = Paint().apply {
        color = AndroidColor.BLACK
        textSize = 40f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }
    val groupPaint = Paint().apply {
        color = AndroidColor.DKGRAY
        textSize = 24f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }
    val footerPaint = Paint().apply {
        color = AndroidColor.GRAY
        textSize = 15f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        isAntiAlias = true
    }
    pages.forEachIndexed { index, page ->
        val info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
        val pdfPage = doc.startPage(info)
        val canvas = pdfPage.canvas
        val cx = pageWidth / 2f
        canvas.drawText(tournament.name, cx, margin + 22f, titlePaint)
        var y = margin + 70f
        if (includeTeamName && !page.teamName.isNullOrBlank()) {
            canvas.drawText(page.teamName, cx, y, teamPaint)
            y += 48f
        }
        if (includeGroupName && !page.groupName.isNullOrBlank()) {
            canvas.drawText(page.groupName, cx, y, groupPaint)
            y += 36f
        }
        val namePaint = Paint().apply {
            color = AndroidColor.BLACK
            textSize = if (page.players.size > 2) 48f else 64f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        var nameY = maxOf(y + 40f, pageHeight / 2f)
        page.players.forEach { name ->
            canvas.drawText(name, cx, nameY, namePaint)
            nameY += namePaint.textSize + 16f
        }
        val footerY = pageHeight - margin
        page.startingHole?.let { canvas.drawText("Starting Hole $it", margin, footerY, footerPaint) }
        footerPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Linkside", pageWidth - margin, footerY, footerPaint)
        footerPaint.textAlign = Paint.Align.LEFT
        doc.finishPage(pdfPage)
    }
    val dir = File(context.cacheDir, "share").apply { mkdirs() }
    val file = File(dir, "CartSigns-${tournament.id}.pdf")
    return try {
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        file
    } catch (_: Exception) {
        doc.close()
        null
    }
}

private fun sharePdf(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Print / Share Cart Signs"))
}
