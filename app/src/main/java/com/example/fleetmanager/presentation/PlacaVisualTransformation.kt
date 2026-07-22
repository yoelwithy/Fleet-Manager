package com.example.fleetmanager.presentation

import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.AnnotatedString

class PlacaVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = text.text.take(7).uppercase()
        var out = ""
        for (i in trimmed.indices) {
            out += trimmed[i]
            if (i == 2) out += "-" // Inserta el guion después del 3er carácter
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 3) return offset
                return offset + 1
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 3) return offset
                return offset - 1
            }
        }

        return TransformedText(AnnotatedString(out), offsetMapping)
    }
}