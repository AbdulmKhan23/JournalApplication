package com.khan.journalapplication.presentation.JournalScreen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.khan.journalapplication.R
import com.khan.journalapplication.presentation.components.JournalInputText

@Composable
fun JournalScreen(
    isOnline: Boolean,
    offlineModeEnabled: Boolean,
    onBackClick: () -> Unit,
    onSaved: (String) -> Unit
) {
    val viewModel: JournalViewModel = hiltViewModel()

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val canSave by viewModel.canSave.collectAsState()
    val savedJournalId by viewModel.savedJournalId.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(error) {
        error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(savedJournalId) {
        savedJournalId?.let(onSaved)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .background(colorResource(R.color.app_background))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                enabled = !isLoading
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = colorResource(R.color.app_text)
                )
            }

            Text(
                text = "New journal",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                color = colorResource(R.color.app_text)
            )

            TextButton(
                onClick = {
                    when {
                        offlineModeEnabled -> viewModel.saveWithoutAnalysis(
                            title = title,
                            content = content,
                            isDraft = false
                        )

                        isOnline -> viewModel.saveJournal(
                            title = title,
                            content = content
                        )

                        else -> viewModel.saveWithoutAnalysis(
                            title = title,
                            content = content,
                            isDraft = true
                        )
                    }
                },
                enabled = !isLoading &&
                    canSave &&
                    title.isNotBlank() &&
                    content.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = colorResource(R.color.app_text),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Save",
                        color = colorResource(R.color.app_text)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            JournalInputText(
                text = title,
                placeholder = "Title",
                textStyle = MaterialTheme.typography.headlineSmall,
                enabled = true,
                readOnly = false,
                onTextChange = {
                    title = it
                    viewModel.onJournalChanged(title, content)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            )

            JournalInputText(
                text = content,
                placeholder = "Content",
                minLines = 12,
                enabled = true,
                readOnly = false,
                onTextChange = {
                    content = it
                    viewModel.onJournalChanged(title, content)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            )
        }
    }
}
