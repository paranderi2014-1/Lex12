package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.legal.LegalEngine
import com.example.data.model.LegalFaculty
import com.example.ui.theme.ChromeBlueAccent
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.ChromeBorderBright
import com.example.ui.theme.ChromeSilverBright
import com.example.ui.theme.ChromeSilverMuted
import com.example.ui.theme.ChromeSilverSatin
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeepBackground
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurfaceContainer
import com.example.viewmodel.LexUiState
import com.example.viewmodel.LexViewModel

@Composable
fun HomeScreenGrid(
    uiState: LexUiState,
    viewModel: LexViewModel,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier
            .fillMaxSize()
            .background(NavyDeepBackground)
            .testTag("home_screen_grid"),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Card: LexiaChat Prominent Access (Navy & Chrome)
        item(span = { GridItemSpan(2) }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = NavySurfaceContainer),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, ChromeBorderBright, RoundedCornerShape(16.dp))
                    .clickable { viewModel.openLexiaChat() }
                    .testTag("card_launch_lexiachat")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NavyPrimary,
                        modifier = Modifier
                            .size(48.dp)
                            .border(1.dp, ChromeSilverBright, RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "LexiaChat",
                            tint = ChromeSilverBright,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "LexiaChat",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = ChromeSilverBright
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = NavyPrimary,
                                modifier = Modifier.border(0.5.dp, ChromeBorder, RoundedCornerShape(4.dp))
                            ) {
                                Text(
                                    text = "SDK GEMINI",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChromeSilverBright,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = "Asistente con contexto en tiempo real de BACN y CSJ",
                            fontSize = 11.sp,
                            color = ChromeSilverSatin,
                            lineHeight = 15.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Abrir Chat",
                        tint = ChromeSilverBright,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Section Title: 12 Facultades Legales
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LAS 12 FACULTADES LEGALES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChromeSilverSatin,
                    letterSpacing = 1.sp
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NavySurfaceContainer,
                    modifier = Modifier
                        .border(0.5.dp, ChromeBorder, RoundedCornerShape(12.dp))
                        .clickable { viewModel.openCalculationHistory() }
                        .testTag("btn_grid_open_history")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Historial",
                            tint = ChromeSilverBright,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Historial Room",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ChromeSilverBright
                        )
                    }
                }
            }
        }

        // 12 Faculty Cards in 2 Columns
        items(LegalFaculty.entries, key = { it.code }) { faculty ->
            FacultyGridItem(
                faculty = faculty,
                onClick = { viewModel.openFaculty(faculty) }
            )
        }
    }
}

@Composable
private fun FacultyGridItem(
    faculty: LegalFaculty,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ChromeBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag("grid_faculty_${faculty.code}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = NavySurfaceContainer,
                    modifier = Modifier
                        .size(38.dp)
                        .border(1.dp, ChromeBorderBright, RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = faculty.icon,
                        contentDescription = faculty.title,
                        tint = ChromeSilverBright,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                if (faculty.badge.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = NavySurfaceContainer,
                        modifier = Modifier.border(0.5.dp, ChromeBorder, RoundedCornerShape(4.dp))
                    ) {
                        Text(
                            text = faculty.badge,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ChromeSilverSatin,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = faculty.title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = ChromeSilverBright
            )

            Text(
                text = faculty.subtitle,
                fontSize = 11.sp,
                color = ChromeSilverSatin,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = faculty.normReference,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = ChromeBlueAccent,
                maxLines = 1
            )
        }
    }
}
