package com.khan.journalapplication.presentation.components

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.LocalTextStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)


@Composable
fun JournalInputText(
    modifier: Modifier = Modifier,
    text:String,
    label: String? = null,
    placeholder: String? = null,
    textStyle: TextStyle = LocalTextStyle.current,
    minLines: Int = 1,
    enabled: Boolean = true,
    readOnly: Boolean  = true,
    onTextChange:(String)->Unit,
    onImeAction:()->Unit={}
)
{
    val keyboardController = LocalSoftwareKeyboardController.current
    val textColor = colorResource(com.khan.journalapplication.R.color.app_text)
    val labelContent: (@Composable () -> Unit)? = label?.let { value ->
        { Text(text = value) }
    }
    val placeholderContent: (@Composable () -> Unit)? = placeholder?.let { value ->
        { Text(text = value, style = textStyle) }
    }


    OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        enabled = enabled,
        readOnly = readOnly,
        label = labelContent,
        placeholder = placeholderContent,
        textStyle = textStyle,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                onImeAction()
                keyboardController?.hide()
            }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = textColor,
            unfocusedTextColor = textColor,
            disabledTextColor = textColor,
            errorTextColor = textColor,
            cursorColor = textColor,
            focusedLabelColor = textColor,
            unfocusedLabelColor = textColor,
            disabledLabelColor = textColor,
            focusedPlaceholderColor = textColor.copy(alpha = 0.65f),
            unfocusedPlaceholderColor = textColor.copy(alpha = 0.65f),
            disabledPlaceholderColor = textColor.copy(alpha = 0.65f),
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            disabledBorderColor = Color.Transparent,
            errorBorderColor = Color.Transparent
        ),
        modifier = modifier
    )
}
