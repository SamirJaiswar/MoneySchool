package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.TutorialCatalog
import com.example.model.TutorialStep
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorialGuidebookDialog(
    onDismiss: () -> Unit,
    onStartInteractiveTour: (() -> Unit)? = null
) {
    val categories = listOf("All", "Basics", "City & Map", "Income & Living", "Banking & Debt", "Investing & Wealth", "Month-End Loop")
    var selectedCategory by remember { mutableStateOf("All") }
    var expandedStepId by remember { mutableStateOf<String?>(null) }

    val filteredSteps = remember(selectedCategory) {
        if (selectedCategory == "All") TutorialCatalog.steps
        else TutorialCatalog.steps.filter { it.category == selectedCategory }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = NavyCard),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .border(1.5.dp, GoldLight, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = GoldLight)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("📘 Game Tutorial & Guidebook", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 17.sp)
                            Text("Complete mechanics guide for every game feature", fontSize = 11.sp, color = TextMuted)
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextLight)
                    }
                }

                if (onStartInteractiveTour != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onStartInteractiveTour,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🎯 Launch Interactive Step-by-Step Tour", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Category Filter Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = (selectedCategory == cat)
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.Black,
                                containerColor = NavySurface,
                                labelColor = TextLight
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Steps list
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredSteps) { step ->
                        val isExpanded = (expandedStepId == step.id)

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isExpanded) NavySurface else NavyCard
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isExpanded) 1.5.dp else 1.dp,
                                    color = if (isExpanded) EmeraldLight else NavyBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    expandedStepId = if (isExpanded) null else step.id
                                }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(step.iconSymbol, fontSize = 22.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(step.title, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                                            Text(step.summary, fontSize = 12.sp, color = EmeraldLight)
                                        }
                                    }
                                    Icon(
                                        if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = TextMuted
                                    )
                                }

                                AnimatedVisibility(visible = isExpanded) {
                                    Column(modifier = Modifier.padding(top = 12.dp)) {
                                        Text(step.description, fontSize = 13.sp, color = TextLight, lineHeight = 18.sp)

                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text("Key Mechanics:", fontWeight = FontWeight.Bold, color = GoldLight, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        step.mechanics.forEach { m ->
                                            Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                                Text("• ", color = EmeraldLight, fontWeight = FontWeight.Bold)
                                                Text(m, fontSize = 12.sp, color = TextLight, lineHeight = 16.sp)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFF281C08))
                                                .padding(8.dp)
                                        ) {
                                            Text("💡 Pro Tip: ${step.proTip}", fontSize = 11.sp, color = GoldLight, lineHeight = 15.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
