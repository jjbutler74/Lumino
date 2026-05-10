package com.lumino.app.ui.gratitude

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lumino.app.LuminoApp
import com.lumino.app.data.db.GratitudeEntryEntity
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GratitudeScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: GratitudeViewModel = viewModel(
        factory = GratitudeViewModel.factory(
            (LocalContext.current.applicationContext as LuminoApp).container
        )
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Draft text for today's editor, seeded once when today's entry loads.
    var draftText by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(state.todayEntry) {
        if (state.todayEntry != null && draftText.isEmpty()) {
            draftText = state.todayEntry!!.text
        }
    }

    // Collect the one-shot saved event and show a snackbar.
    LaunchedEffect(viewModel.savedEvent) {
        viewModel.savedEvent.collect {
            scope.launch { snackbarHostState.showSnackbar("Saved") }
        }
    }

    val today = LocalDate.now().toString()
    val pastEntries = state.entries.filter { it.date != today }
    val hasChanges = draftText.trim() != (state.todayEntry?.text ?: "")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Gratitude",
                        style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 0.sp),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { shareGratitudeCsv(context, state.entries) },
                        enabled = state.entries.isNotEmpty(),
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Export CSV")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary,
                    actionIconContentColor = MaterialTheme.colorScheme.primary,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 32.dp),
        ) {
            // Today's editor
            item("editor") {
                TodayEditorSection(
                    text = draftText,
                    onTextChange = { draftText = it },
                    onSave = { viewModel.save(draftText) },
                    hasUnsavedChanges = hasChanges && draftText.isNotBlank(),
                )
            }

            // History
            if (pastEntries.isNotEmpty()) {
                item("history_header") {
                    SectionLabel(
                        text = "PREVIOUS ENTRIES",
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                    )
                }
                items(items = pastEntries, key = { it.id }) { entry ->
                    GratitudeEntryRow(entry)
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TodayEditorSection(
    text: String,
    onTextChange: (String) -> Unit,
    onSave: () -> Unit,
    hasUnsavedChanges: Boolean,
) {
    Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionLabel(text = "TODAY")

        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            placeholder = {
                Text(
                    text = "What are you grateful for today?",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 8,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                cursorColor = MaterialTheme.colorScheme.secondary,
            ),
        )

        AnimatedVisibility(visible = hasUnsavedChanges) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(
                    onClick = onSave,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                ) {
                    Text("Save")
                }
            }
        }
    }
}

@Composable
private fun GratitudeEntryRow(entry: GratitudeEntryEntity) {
    Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
        SectionLabel(text = formatEntryDate(entry.date))
        Spacer(Modifier.height(6.dp))
        Text(
            text = entry.text,
            style = MaterialTheme.typography.bodyLarge.copy(letterSpacing = 0.sp),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

private val ENTRY_DATE_FORMATTER = DateTimeFormatter.ofPattern("MMMM d")

private fun formatEntryDate(isoDate: String): String =
    LocalDate.parse(isoDate).format(ENTRY_DATE_FORMATTER).uppercase()
