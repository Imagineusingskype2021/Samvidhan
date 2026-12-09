package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.TricolorGreen
import com.example.ui.theme.TricolorSaffron
import com.example.ui.theme.TricolorWhite

@Composable
fun TricolorStrip(
    modifier: Modifier = Modifier,
    height: Dp = 3.dp
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(height)
                .background(TricolorSaffron)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(height)
                .background(TricolorWhite.copy(alpha = 0.85f))
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(height)
                .background(TricolorGreen)
        )
    }
}
