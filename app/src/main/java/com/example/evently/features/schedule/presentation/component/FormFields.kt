package com.example.evently.presentation.timeline.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evently.presentation.timeline.presentation.ui.theme.EventlyColors

private val FieldShape = RoundedCornerShape(16.dp)

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = "$text*",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = EventlyColors.Ink,
    )
}

@Composable
private fun FieldError(message: String?) {
    if (message != null) {
        Text(
            text = message,
            fontSize = 12.sp,
            color = EventlyColors.Red,
            modifier = Modifier.padding(start = 4.dp, top = 6.dp),
        )
    }
}

/** Field teks wajib isi dengan label, pesan error, dan ikon opsional di kanan. */
@Composable
fun FormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    error: String? = null,
    trailingIcon: ImageVector? = null,
    maxLength: Int? = null,
    imeAction: ImeAction = ImeAction.Next,
) {
    Column(modifier) {
        FieldLabel(label)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = { if (maxLength == null || it.length <= maxLength) onValueChange(it) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, color = EventlyColors.Muted.copy(alpha = 0.7f)) },
            trailingIcon = if (trailingIcon != null) {
                { Icon(trailingIcon, contentDescription = null, tint = EventlyColors.Ink) }
            } else {
                null
            },
            isError = error != null,
            singleLine = true,
            shape = FieldShape,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = imeAction,
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                errorContainerColor = Color.White,
                focusedBorderColor = EventlyColors.Amber,
                unfocusedBorderColor = EventlyColors.Border,
                errorBorderColor = EventlyColors.Red,
                cursorColor = EventlyColors.Amber,
            ),
        )
        FieldError(error)
    }
}

/**
 * Field yang tampil seperti input tetapi hanya bisa diketuk (untuk membuka picker tanggal / jam).
 * [valueText] = null berarti belum dipilih dan [placeholder] yang tampil.
 */
@Composable
fun FormSelectField(
    label: String,
    valueText: String?,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    trailingIcon: ImageVector? = null,
) {
    Column(modifier) {
        FieldLabel(label)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(FieldShape)
                .background(Color.White)
                .border(
                    width = if (error != null) 2.dp else 1.dp,
                    color = if (error != null) EventlyColors.Red else EventlyColors.Border,
                    shape = FieldShape,
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = valueText ?: placeholder,
                fontSize = 16.sp,
                color = if (valueText != null) EventlyColors.Ink else EventlyColors.Muted.copy(alpha = 0.7f),
                modifier = Modifier.weight(1f),
            )
            if (trailingIcon != null) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = EventlyColors.Ink,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        FieldError(error)
    }
}
