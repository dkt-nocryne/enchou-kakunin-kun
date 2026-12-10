package com.bix.bixcalculator.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.text.DecimalFormat

class ThousandSeparatorVisualTransformation : VisualTransformation {
    private val formatter = DecimalFormat("#,###")

    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text.replace(",", "")
        if (originalText.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }

        val formattedText = try {
            formatter.format(originalText.toLong())
        } catch (_: NumberFormatException) {
            return TransformedText(AnnotatedString(originalText), OffsetMapping.Identity)
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val commasBefore = formattedText.take(offset + (formattedText.length - originalText.length)).count { it == ',' }
                return offset + commasBefore
            }

            override fun transformedToOriginal(offset: Int): Int {
                val commasBefore = formattedText.take(offset).count { it == ',' }
                return offset - commasBefore
            }
        }

        return TransformedText(AnnotatedString(formattedText), offsetMapping)
    }
}
