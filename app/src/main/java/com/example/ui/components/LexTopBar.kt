package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.legal.LegalEngine
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.ChromeBorderBright
import com.example.ui.theme.ChromeSilverBright
import com.example.ui.theme.ChromeSilverMuted
import com.example.ui.theme.ChromeSilverSatin
import com.example.ui.theme.NavyDarkSurface
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurfaceContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LexTopBar(
    onInfoClick: () -> Unit,
    onHomeClick: (() -> Unit)? = null,
    onChatClick: (() -> Unit)? = null,
    onHistoryClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        modifier = modifier
            .testTag("lex_top_bar")
            .border(0.5.dp, ChromeBorder, RoundedCornerShape(0.dp)),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = NavyDarkSurface,
            titleContentColor = ChromeSilverBright,
            actionIconContentColor = ChromeSilverBright,
            navigationIconContentColor = ChromeSilverBright
        ),
        navigationIcon = {
            if (onHomeClick != null) {
                IconButton(onClick = onHomeClick, modifier = Modifier.testTag("btn_top_home")) {
                    Icon(imageVector = Icons.Default.GridView, contentDescription = "Panel de Facultades", tint = ChromeSilverBright)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NavyPrimary,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(36.dp)
                        .border(1.dp, ChromeSilverSatin, RoundedCornerShape(8.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Balance,
                        contentDescription = "Escudo Lex IA",
                        tint = ChromeSilverBright,
                        modifier = Modifier.padding(6.dp)
                    )
                }
            }
        },
        title = {
            Column(modifier = Modifier.padding(start = 4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "LEX IA",
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        letterSpacing = 1.sp,
                        color = ChromeSilverBright
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = NavySurfaceContainer,
                        modifier = Modifier.border(0.5.dp, ChromeBorderBright, RoundedCornerShape(4.dp))
                    ) {
                        Text(
                            text = "PARAGUAY",
                            color = ChromeSilverBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = "Marco Legal Nacional • Ley 1376/88 & 213/93",
                    fontSize = 10.sp,
                    color = ChromeSilverMuted
                )
            }
        },
        actions = {
            // Pill showing official minimum daily wage
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NavySurfaceContainer,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, ChromeBorder, RoundedCornerShape(16.dp))
                    .padding(end = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = "Estado CSJ",
                        tint = ChromeSilverBright,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = LegalEngine.formatGuaranies(LegalEngine.CURRENT_JORNAL_MINIMO),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ChromeSilverBright
                    )
                }
            }

            if (onHistoryClick != null) {
                IconButton(onClick = onHistoryClick, modifier = Modifier.testTag("btn_top_history")) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Historial de Cálculos",
                        tint = ChromeSilverBright
                    )
                }
            }

            if (onChatClick != null) {
                IconButton(onClick = onChatClick, modifier = Modifier.testTag("btn_top_chat")) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "LexiaChat",
                        tint = ChromeSilverBright
                    )
                }
            }

            IconButton(
                onClick = onInfoClick,
                modifier = Modifier.testTag("btn_info_dialog")
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Información del Ecosistema",
                    tint = ChromeSilverBright
                )
            }
        }
    )
}
