package com.corbettcode.yakmpwa.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class WeatherDetail(
    val label: String
    , val value: String
)

/** Labelled figures in a two-column grid of translucent tiles. */
@Composable
fun DetailGrid(
    details: List<WeatherDetail>
) = Column(
    modifier = Modifier.fillMaxWidth()
    , verticalArrangement = Arrangement.spacedBy(12.dp)
) {
    details
        .chunked(2)
        .forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth()
                , horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { detail ->
                    DetailTile(detail, Modifier.weight(1f))
                }
            }
        }
}

@Composable
private fun DetailTile(
    detail: WeatherDetail
    , modifier: Modifier = Modifier
) = Column(
    modifier = modifier
        .clip(RoundedCornerShape(16.dp))
        .background(Color.White.copy(alpha = 0.15f))
        .padding(16.dp)
) {
    Text(
        text = detail.label.uppercase()
        , style = MaterialTheme.typography.labelMedium
        , color = LocalContentColor.current.copy(alpha = 0.75f)
    )
    Spacer(Modifier.height(4.dp))
    Text(
        text = detail.value
        , style = MaterialTheme.typography.titleLarge
    )
}
