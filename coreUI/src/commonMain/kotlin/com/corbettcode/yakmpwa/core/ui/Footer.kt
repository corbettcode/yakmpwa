package com.corbettcode.yakmpwa.core.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink

private const val OPEN_METEO_URL = "https://open-meteo.com/"

/** Credits and the Open-Meteo attribution, shown at the end of every weather screen. */
@Composable
fun Footer() = Column(
    modifier = Modifier.fillMaxWidth()
    , horizontalAlignment = Alignment.CenterHorizontally
) {
    val color = LocalContentColor.current.copy(alpha = 0.7f)
    Text(
        text = "Developed by corbettcode using Claude"
        , style = MaterialTheme.typography.bodySmall
        , color = color
    )
    Text(
        text = buildAnnotatedString {
            append("Weather data provided by ")
            withLink(
                LinkAnnotation.Url(
                    url = OPEN_METEO_URL
                    , styles = TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline))
                )
            ) {
                append(OPEN_METEO_URL)
            }
        }
        , style = MaterialTheme.typography.bodySmall
        , color = color
        , textAlign = TextAlign.Center
    )
}
