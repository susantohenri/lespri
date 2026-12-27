package com.lespri.app.ui

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import com.lespri.app.domain.TutorOption
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lespri.app.domain.Formats
import java.time.LocalDate

private val LightColors = lightColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF1F5C4A),
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = androidx.compose.ui.graphics.Color(0xFFB9EEDA),
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF06251B),
    secondary = androidx.compose.ui.graphics.Color(0xFF4B6358),
    secondaryContainer = androidx.compose.ui.graphics.Color(0xFFCDE9DA),
    background = androidx.compose.ui.graphics.Color(0xFFFBFDF9),
    surface = androidx.compose.ui.graphics.Color(0xFFFBFDF9),
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFFEDF1EC),
    error = androidx.compose.ui.graphics.Color(0xFFB3261E)
)

@Composable
fun LespriTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}

@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    titleColor: Color = Color.Unspecified,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = titleColor)
            Spacer(Modifier.height(6.dp))
            content()
        }
    }
}

/**
 * Kartu bagian dengan header yang bisa dilipat (accordion eksklusif: hanya satu terbuka).
 * Header menampilkan [summary] agar struktur halaman tetap terlihat saat semuanya tertutup.
 */
@Composable
fun AccordionCard(
    title: String,
    summary: String? = null,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .clickable(onClick = onToggle, role = Role.Button)
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (summary != null) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Sembunyikan $title" else "Tampilkan $title",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (expanded) {
                HorizontalDivider()
                Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), content = content)
            }
        }
    }
}

/**
 * State accordion eksklusif: hanya satu bagian terbuka; mengetuk bagian yang terbuka menutupnya.
 * Buat lewat [rememberAccordionState] agar state tersimpan saat rotasi dan kembali dari dialog.
 */
@Stable
class AccordionState(initialIndex: Int = 0) {
    var openIndex by mutableStateOf(initialIndex)
        private set

    fun isOpen(index: Int): Boolean = openIndex == index

    fun toggle(index: Int) {
        openIndex = if (openIndex == index) -1 else index
    }
}

/**
 * Menyimpan state accordion untuk satu layar. [key] adalah identitas entitas (mis. id murid/jadwal);
 * saat nilainya berubah, state kembali ke bagian pertama.
 */
@Composable
fun rememberAccordionState(key: Any? = Unit, firstIndex: Int = 0): AccordionState =
    rememberSaveable(
        key,
        saver = Saver(save = { it.openIndex }, restore = { AccordionState(it) })
    ) { AccordionState(firstIndex) }

enum class InfoTone { Neutral, Info, Warning, Error }

/** Kotak catatan kecil: ikon + teks, latar tonal sesuai [tone]. Tidak memakai garis pemisah. */
@Composable
fun InfoNote(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    tone: InfoTone = InfoTone.Info,
    icon: ImageVector? = null,
    action: (@Composable () -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    val container = when (tone) {
        InfoTone.Neutral -> scheme.surfaceVariant
        InfoTone.Info -> scheme.secondaryContainer
        InfoTone.Warning -> scheme.tertiaryContainer
        InfoTone.Error -> scheme.errorContainer
    }
    val content = when (tone) {
        InfoTone.Neutral -> scheme.onSurfaceVariant
        InfoTone.Info -> scheme.onSecondaryContainer
        InfoTone.Warning -> scheme.onTertiaryContainer
        InfoTone.Error -> scheme.onErrorContainer
    }
    val iconVector = icon ?: when (tone) {
        InfoTone.Neutral, InfoTone.Info -> Icons.Default.Info
        InfoTone.Warning, InfoTone.Error -> Icons.Default.Warning
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = container,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Icon(iconVector, contentDescription = null, tint = content, modifier = Modifier.size(18.dp).padding(top = 1.dp))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                if (title != null) {
                    Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = content)
                    Spacer(Modifier.height(2.dp))
                }
                Text(text, style = MaterialTheme.typography.bodySmall, color = content)
                if (action != null) {
                    Spacer(Modifier.height(6.dp))
                    action()
                }
            }
        }
    }
}

/** Blok ringkasan berlatarkan tonal, dipakai di akhir daftar (mis. total tagihan/pembayaran). */
@Composable
fun SummaryBlock(title: String? = null, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth().padding(top = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
    ) {
        Column(Modifier.padding(12.dp)) {
            if (title != null) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
            }
            content()
        }
    }
}

/** Label sub-bagian di dalam kartu atau dialog, tanpa garis. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

/**
 * Membangun [AnnotatedString] dari daftar pasangan (teks, disorotMerah).
 * Penanda merah ditentukan dari kondisi data, bukan pencocokan string.
 */
@Composable
fun segmentedErrorText(vararg parts: Pair<String, Boolean>): AnnotatedString {
    val errorColor = MaterialTheme.colorScheme.error
    return buildAnnotatedString {
        for ((text, isError) in parts) {
            if (text.isEmpty()) continue
            if (isError) {
                val start = length
                append(text)
                addStyle(SpanStyle(color = errorColor), start, length)
            } else {
                append(text)
            }
        }
    }
}

/** Banner error/peringatan/info dengan ikon dan aksi opsional. */
@Composable
fun AlertBanner(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    tone: InfoTone = InfoTone.Error,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    InfoNote(
        text = text,
        modifier = modifier,
        title = title,
        tone = tone,
        icon = icon,
        action = if (actionLabel != null && onAction != null) {
            { OutlinedButton(onClick = onAction) { Text(actionLabel) } }
        } else null
    )
}

/** Kartu pengingat kecil: ikon, judul, dan daftar baris pengingat. */
@Composable
fun ReminderCard(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            content()
        }
    }
}

/** Label nilai dengan opsi warna nilai (mis. merah untuk status penting). */
@Composable
fun LabelValue(
    label: String,
    value: String,
    valueColor: Color = Color.Unspecified,
    modifier: Modifier = Modifier
) {
    Row(modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, modifier = Modifier.width(130.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value.ifBlank { "-" }, style = MaterialTheme.typography.bodyMedium, color = valueColor, modifier = Modifier.weight(1f))
    }
}

@Composable
fun EmptyNotice(text: String) {
    Text(
        text,
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun AppTextField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    required: Boolean = false,
    singleLine: Boolean = true,
    numeric: Boolean = false,
    phone: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    clearable: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions? = null,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        enabled = enabled,
        label = { Text(if (required) "$label *" else label) },
        singleLine = singleLine,
        maxLines = maxLines,
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        keyboardOptions = keyboardOptions ?: when {
            numeric -> KeyboardOptions(keyboardType = KeyboardType.Number)
            phone -> KeyboardOptions(keyboardType = KeyboardType.Phone)
            else -> KeyboardOptions.Default
        },
        keyboardActions = keyboardActions,
        supportingText = supportingText?.let { { Text(it) } },
        trailingIcon = if (clearable && value.isNotEmpty() && enabled) {
            {
                IconButton(onClick = { onChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Hapus teks")
                }
            }
        } else null
    )
}

@Composable
fun DropdownField(
    label: String,
    options: List<Pair<String, String>>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    required: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.find { it.first == selectedId }?.second ?: options.firstOrNull()?.second ?: "-"
    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(if (required) "$label *" else label) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(enabled = enabled) { expanded = true },
            trailingIcon = { Text("▼", fontSize = 12.sp) }
        )
        if (enabled) {
            Box(Modifier.matchParentSize().clickable { expanded = true })
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.heightIn(max = 320.dp)) {
            options.forEach { (id, text) ->
                DropdownMenuItem(text = { Text(text, maxLines = 2, overflow = TextOverflow.Ellipsis) }, onClick = {
                    expanded = false
                    onSelect(id)
                })
            }
        }
    }
}

@Composable
fun SearchableDropdownField(
    label: String,
    options: List<Pair<String, String>>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    required: Boolean = false
) {
    var open by remember { mutableStateOf(false) }
    val selectedLabel = options.find { it.first == selectedId }?.second ?: options.firstOrNull()?.second ?: "-"
    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(if (required) "$label *" else label) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(enabled = enabled) { open = true },
            trailingIcon = { Text("▼", fontSize = 12.sp) }
        )
        if (enabled) {
            Box(Modifier.matchParentSize().clickable { open = true })
        }
    }
    if (open) {
        var query by remember { mutableStateOf("") }
        val filtered = options.filter { it.second.contains(query.trim(), ignoreCase = true) }
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text(if (required) "$label *" else label) },
            text = {
                Column {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("Cari") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())) {
                        if (filtered.isEmpty()) Text("Tidak ditemukan.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        filtered.forEach { (id, text) ->
                            TextButton(
                                onClick = {
                                    open = false
                                    onSelect(id)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text((if (id == selectedId) "✓ " else "") + text, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { open = false }) { Text("Tutup") } }
        )
    }
}

@Composable
fun DateField(label: String, iso: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val openPicker = {
        val initial = try { LocalDate.parse(iso) } catch (e: Exception) { LocalDate.now() }
        DatePickerDialog(
            context,
            { _, y, m, d -> onChange(LocalDate.of(y, m + 1, d).toString()) },
            initial.year, initial.monthValue - 1, initial.dayOfMonth
        ).show()
    }
    Box(modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        OutlinedTextField(
            value = if (iso.isBlank()) "" else Formats.tanggalIndonesia(iso),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text("Pilih tanggal") },
            modifier = Modifier.fillMaxWidth()
        )
        // Lapisan klik di atas field: klik pada area field membuka dialog tanggal.
        Box(Modifier.matchParentSize().clickable { openPicker() })
        if (iso.isNotBlank()) {
            IconButton(
                onClick = { onChange("") },
                modifier = Modifier.align(Alignment.CenterEnd).size(48.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Kosongkan tanggal")
            }
        }
    }
}

@Composable
fun DangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
            disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.12f),
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        )
    ) { Text(text) }
}

@Composable
fun DangerOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.error,
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        )
    ) { Text(text) }
}

/** Label jenjang + kelas: "SD Kelas 4". Bagian yang kosong atau "-" dilewati; kosong jika keduanya tidak ada. */
fun jenjangKelasLabel(jenjang: String, kelas: String): String {
    val j = jenjang.trim().takeIf { it.isNotEmpty() && it != "-" }
    val k = kelas.trim().takeIf { it.isNotEmpty() }
    return when {
        j != null && k != null -> "$j Kelas $k"
        j != null -> j
        k != null -> "Kelas $k"
        else -> ""
    }
}

/** Tambah satu jam dari string "HH:mm" 24 jam. Null jika format salah atau lewat tengah malam. */
fun addOneHour(time: String): String? {
    val parsed = Formats.parseTime(time) ?: return null
    val end = parsed.plusHours(1)
    if (!end.isAfter(parsed)) return null
    return "%02d:%02d".format(end.hour, end.minute)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    required: Boolean = false,
    error: String? = null
) {
    var showPicker by remember { mutableStateOf(false) }
    Box(modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        OutlinedTextField(
            value = Formats.jam(value),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(if (required) "$label *" else label) },
            placeholder = { Text("Pilih jam") },
            isError = error != null,
            supportingText = { Text(error ?: "Format 24 jam, mis. 15:30") },
            modifier = Modifier.fillMaxWidth()
        )
        // Lapisan klik di atas field: klik pada area field membuka dialog jam.
        if (enabled) Box(Modifier.matchParentSize().clickable { showPicker = true })
    }
    if (showPicker) {
        val parsed = Formats.parseTime(value)
        val state: TimePickerState = rememberTimePickerState(
            initialHour = parsed?.hour ?: 16,
            initialMinute = parsed?.minute ?: 0,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text(label) },
            text = { TimeInput(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    onChange("%02d:%02d".format(state.hour, state.minute))
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Batal") } }
        )
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String = "Ya",
    dismissLabel: String = "Batal",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            Button(
                onClick = { onDismiss(); onConfirm() },
                colors = if (destructive) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                } else {
                    ButtonDefaults.buttonColors()
                }
            ) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismissLabel) } }
    )
}

@Composable
fun ChipRow(items: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (chunk in items.chunked(3)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                for ((id, label) in chunk) {
                    val isSelected = id == selected
                    if (isSelected) {
                        Button(onClick = { onSelect(id) }, modifier = Modifier.weight(1f), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 4.dp), shape = RoundedCornerShape(16.dp)) {
                            Text(label, fontSize = 12.sp, maxLines = 1)
                        }
                    } else {
                        OutlinedButton(onClick = { onSelect(id) }, modifier = Modifier.weight(1f), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 4.dp), shape = RoundedCornerShape(16.dp)) {
                            Text(label, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
                if (chunk.size < 3) repeat(3 - chunk.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun RowItem(
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    subtitleExtra: (@Composable () -> Unit)? = null,
    titleAnnotated: AnnotatedString? = null,
    subtitleAnnotated: AnnotatedString? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(Modifier.padding(10.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                if (titleAnnotated != null) {
                    Text(titleAnnotated, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                } else {
                    Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                }
                if (subtitleAnnotated != null) {
                    if (subtitleAnnotated.isNotBlank()) Text(subtitleAnnotated, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else if (subtitle.isNotBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (subtitleExtra != null) subtitleExtra()
            }
            if (trailing != null) trailing()
        }
    }
}

@Composable
fun ScreenColumn(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp)) { content() }
}

/** Layar daftar dengan tombol tambah bulat (floating action button) di kanan bawah. */
@Composable
fun ScreenWithFab(fabLabel: String, onFabClick: () -> Unit, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        ScreenColumn {
            content()
            Spacer(Modifier.height(64.dp))
        }
        FloatingActionButton(
            onClick = onFabClick,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = fabLabel)
        }
    }
}

fun parseMarkdownToAnnotatedString(markdown: String): AnnotatedString {
    val builder = AnnotatedString.Builder()
    val lines = markdown.lines()
    var inCodeBlock = false

    for ((index, rawLine) in lines.withIndex()) {
        val trimmed = rawLine.trim()
        if (trimmed.startsWith("```")) {
            inCodeBlock = !inCodeBlock
            continue
        }
        if (inCodeBlock) {
            builder.append(rawLine)
            if (index < lines.lastIndex) builder.append("\n")
            continue
        }

        if (trimmed.isBlank()) {
            if (index < lines.lastIndex && builder.length > 0 && !builder.toAnnotatedString().text.endsWith("\n\n")) {
                builder.append("\n\n")
            }
            continue
        }

        if (trimmed.startsWith("|") && (trimmed.contains("---") || trimmed.contains(":---"))) {
            continue
        }

        var line = trimmed

        if (line.startsWith("|") && line.endsWith("|")) {
            val cols = line.split("|").map { it.trim() }.filter { it.isNotEmpty() }
            line = cols.joinToString("  •  ")
        }

        var isHeader = false
        if (line.startsWith("#")) {
            line = line.replace(Regex("^#+\\s*"), "").trim()
            isHeader = true
        }

        if (line.startsWith("> ")) {
            line = line.removePrefix("> ").trim()
        }

        if (line.startsWith("- ") || line.startsWith("* ")) {
            line = "• " + line.substring(2).trim()
        }

        line = line.replace(Regex("\\[([^\\]]+)\\]\\([^\\)]+\\)"), "$1")
        line = line.replace("`", "")

        val lineStart = builder.length
        appendInlineFormattedText(builder, line)

        if (isHeader) {
            builder.addStyle(
                SpanStyle(fontWeight = FontWeight.Bold),
                lineStart,
                builder.length
            )
        }

        if (index < lines.lastIndex && lines[index + 1].trim().isNotBlank()) {
            builder.append("\n")
        }
    }
    return builder.toAnnotatedString()
}

/** Dialog pemilih tutor dengan status layak/nonaktif beserta alasannya. */
@Composable
fun TutorPickerDialog(
    title: String = "Pilih Tutor",
    options: List<TutorOption>,
    selectedTutorId: String,
    emptyHint: String,
    topOptionLabel: String? = null,
    topOptionAnnotated: AnnotatedString? = null,
    topOptionEnabled: Boolean = true,
    topOptionReason: String = "",
    headerNote: String? = null,
    onSelect: (tutorId: String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                if (topOptionAnnotated != null || topOptionLabel != null) {
                    val selectedTop = selectedTutorId.isBlank()
                    val suffix = (if (topOptionReason.isNotBlank()) " — $topOptionReason" else "") +
                        (if (selectedTop) " ✓" else "")
                    TextButton(
                        onClick = { onSelect(""); onDismiss() },
                        enabled = topOptionEnabled,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (topOptionAnnotated != null) {
                            Text(
                                buildAnnotatedString {
                                    append(topOptionAnnotated)
                                    append(suffix)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Text(
                                (topOptionLabel ?: "") + suffix,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                if (!headerNote.isNullOrBlank()) {
                    Text(headerNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                }
                if (options.isEmpty()) {
                    Text(emptyHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                for (opt in options) {
                    val selected = opt.tutorId == selectedTutorId
                    TextButton(
                        onClick = { onSelect(opt.tutorId); onDismiss() },
                        enabled = opt.tersedia,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            opt.nama + (if (opt.alasan.isNotBlank()) " — ${opt.alasan}" else "") + (if (selected) " ✓" else ""),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } }
    )
}

private fun appendInlineFormattedText(builder: AnnotatedString.Builder, text: String) {
    var i = 0
    val len = text.length
    while (i < len) {
        if ((i + 1 < len && text[i] == '*' && text[i + 1] == '*') ||
            (i + 1 < len && text[i] == '_' && text[i + 1] == '_')
        ) {
            val delim = text.substring(i, i + 2)
            val end = text.indexOf(delim, i + 2)
            if (end != -1) {
                val content = text.substring(i + 2, end)
                val start = builder.length
                appendInlineFormattedText(builder, content)
                builder.addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, builder.length)
                i = end + 2
                continue
            }
        }
        if ((text[i] == '*' || text[i] == '_') &&
            (i == 0 || text[i - 1] != text[i]) &&
            (i + 1 < len && text[i + 1] != text[i])
        ) {
            val delim = text[i]
            val end = text.indexOf(delim, i + 1)
            if (end != -1 && (end + 1 >= len || text[end + 1] != delim)) {
                val content = text.substring(i + 1, end)
                val start = builder.length
                builder.append(content)
                builder.addStyle(SpanStyle(fontStyle = FontStyle.Italic), start, builder.length)
                i = end + 1
                continue
            }
        }
        builder.append(text[i])
        i++
    }
}
