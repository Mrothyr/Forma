/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaInputStyle
import net.meekorah.forma.LocalCardRoundness
import net.meekorah.forma.LocalFormaInputStyle
import net.meekorah.forma.shape.formaCornerDp

/**
 * Forma-styled text field that respects [LocalFormaInputStyle] to render
 * either a filled (M3 [TextField]) or outlined (M3 [OutlinedTextField]) variant.
 * Shape scales with [LocalCardRoundness] via [formaCornerDp].
 */
@Composable
fun FormaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    val inputStyle = LocalFormaInputStyle.current
    val roundness = LocalCardRoundness.current
    val shape = RoundedCornerShape(formaCornerDp(12, roundness))

    val labelContent: (@Composable () -> Unit)? = label?.let {
        { Text(text = it) }
    }
    val placeholderContent: (@Composable () -> Unit)? = placeholder?.let {
        { Text(text = it) }
    }
    val supportingContent: (@Composable () -> Unit)? = supportingText?.let {
        { Text(text = it) }
    }
    val leadingContent: (@Composable () -> Unit)? = leadingIcon?.let {
        { Icon(imageVector = it, contentDescription = null) }
    }

    val resolvedModifier = if (modifier === Modifier) Modifier.fillMaxWidth() else modifier

    when (inputStyle) {
        FormaInputStyle.Filled -> {
            TextField(
                value = value,
                onValueChange = onValueChange,
                modifier = resolvedModifier,
                label = labelContent,
                placeholder = placeholderContent,
                supportingText = supportingContent,
                leadingIcon = leadingContent,
                trailingIcon = trailingIcon,
                isError = isError,
                enabled = enabled,
                readOnly = readOnly,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                visualTransformation = visualTransformation,
                shape = shape,
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            )
        }
        FormaInputStyle.Outlined -> {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = resolvedModifier,
                label = labelContent,
                placeholder = placeholderContent,
                supportingText = supportingContent,
                leadingIcon = leadingContent,
                trailingIcon = trailingIcon,
                isError = isError,
                enabled = enabled,
                readOnly = readOnly,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                visualTransformation = visualTransformation,
                shape = shape
            )
        }
    }
}

/**
 * List-item variant of [FormaTextField] for settings-style layouts.
 * Shows headline and optional supporting text on the left with a compact
 * text field on the right.
 */
@Composable
fun FormaTextFieldListItem(
    headline: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = FormaListItemDefaults.HorizontalPadding,
                vertical = FormaListItemDefaults.VerticalPadding
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            FormaLeadingIconTile(icon = leadingIcon)
            Spacer(modifier = Modifier.width(FormaListItemDefaults.Spacing))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = headline,
                style = FormaListItemDefaults.headlineStyle(),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (supporting != null) {
                Text(
                    text = supporting,
                    style = FormaListItemDefaults.supportingStyle(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.width(FormaListItemDefaults.TrailingSpacing))
        FormaTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.widthIn(max = 160.dp),
            enabled = enabled,
            singleLine = singleLine,
            isError = isError,
            keyboardOptions = keyboardOptions
        )
    }
}
