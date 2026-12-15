package com.prismcrew.prismPortal.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.prismcrew.prismPortal.ui.messages.DmComingSoonCard
import com.prismcrew.prismPortal.ui.messages.MessagesTopBar

@Composable
fun MessagesScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        MessagesTopBar(onBack = onBack)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            DmComingSoonCard(onBack = onBack)
        }
    }
}
