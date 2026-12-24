package com.a.server.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString

@Composable
fun maskedText(
    visible: Boolean,
    text: String,
    maskChar: Char = '●'
): AnnotatedString {
    return remember(visible, text, maskChar) {
        buildAnnotatedString {
            if (visible) {
                append(text)
            } else {
                append(maskChar.toString().repeat(text.length))
            }
        }
    }
}

fun filterIpInput(input: String): String {
    return input.filter { char ->
        char in '0'..'9' || char == '.'
    }
}
fun filterPortInput(input: String): String {
    return input.filter { char ->
        char in '0'..'9'
    }
}

fun filterNumberInput(input: String): String {
    return input.filter { char ->
        char in '0'..'9'
    }
}