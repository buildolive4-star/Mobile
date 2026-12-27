package com.example.engineer.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engineer.model.EngineerUiState
import com.example.engineer.ui.theme.BorderSoft
import com.example.engineer.ui.theme.InkDark
import com.example.engineer.ui.theme.MistText
import com.example.engineer.ui.theme.PureWhite
import com.example.engineer.ui.theme.SlateMuted
import com.example.engineer.ui.theme.UcBlack
import com.example.engineer.ui.theme.UcGreen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private const val TOTAL_BREAK_DAYS_ALLOWANCE = 45

private data class CalendarCell(
    val dayNumber: Int,
    val dateKey: String,
    val displayLabel: String,
    val inCurrentMonth: Boolean,
    val isPast: Boolean,
    val isToday: Boolean
)

@Composable
fun EngineerCalendarTab(
    state: EngineerUiState,
    onToggleBreakDate: (dateKey: String, displayLabel: String) -> Unit
) {
    val todayCal = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    val keyFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH) }
    val monthFmt = remember { SimpleDateFormat("MMMM yyyy", Locale.ENGLISH) }
    val labelFmt = remember { SimpleDateFormat("d MMM yyyy", Locale.ENGLISH) }
    val todayKey = remember { keyFmt.format(todayCal.time) }

    var displayedYear by remember { mutableStateOf(todayCal.get(Calendar.YEAR)) }
    var displayedMonth by remember { mutableStateOf(todayCal.get(Calendar.MONTH)) }
    var selectedDateKey by remember { mutableStateOf(todayKey) }
    var glossaryExpanded by remember { mutableStateOf(false) }

    val breakDateSet = remember(state.profile?.breakDates) {
        state.profile?.breakDates?.toSet().orEmpty()
    }
    val usedBreakDays = remember(breakDateSet, displayedYear) {
        breakDateSet.count { it.startsWith("$displayedYear-") }
    }
    val remainingBreakDays = (TOTAL_BREAK_DAYS_ALLOWANCE - usedBreakDays).coerceAtLeast(0)

    val monthTitle = remember(displayedYear, displayedMonth) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, displayedYear)
            set(Calendar.MONTH, displayedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }.let { monthFmt.format(it.time) }
    }

    val cells = remember(displayedYear, displayedMonth) {
        buildMonthCells(displayedYear, displayedMonth, todayCal, keyFmt, labelFmt)
    }
    val selectedCell = remember(cells, selectedDateKey) {
        cells.firstOrNull { it.dateKey == selectedDateKey }
    }
    val chevronRotation by animateFloatAsState(
        targetValue = if (glossaryExpanded) 180f else 0f,
        label = "glossary_chevron"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Header with "Today" button pill matching Urban Company Partner calendar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Work Calendar",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = InkDark,
                        fontWeight = FontWeight.Bold
                    )
                )
                OutlinedButton(
                    onClick = {
                        displayedYear = todayCal.get(Calendar.YEAR)
                        displayedMonth = todayCal.get(Calendar.MONTH)
                        selectedDateKey = todayKey
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderSoft),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("calendar_today_button")
                ) {
                    Text(
                        text = "Today",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = InkDark,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }

        // Month switcher row (<  December 2026  >)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = PureWhite,
                    border = BorderStroke(1.dp, BorderSoft),
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (displayedMonth == 0) {
                                displayedMonth = 11
                                displayedYear -= 1
                            } else {
                                displayedMonth -= 1
                            }
                        },
                        modifier = Modifier.testTag("calendar_prev_month")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Previous month",
                            tint = InkDark
                        )
                    }
                }
                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = InkDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                )
                Surface(
                    shape = CircleShape,
                    color = PureWhite,
                    border = BorderStroke(1.dp, BorderSoft),
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (displayedMonth == 11) {
                                displayedMonth = 0
                                displayedYear += 1
                            } else {
                                displayedMonth += 1
                            }
                        },
                        modifier = Modifier.testTag("calendar_next_month")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Next month",
                            tint = InkDark
                        )
                    }
                }
            }
        }

        // Weekday headers (S M T W T F S)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach { day ->
                    Text(
                        text = day,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = InkDark,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Month grid (rows of 7)
        item {
            val weeks = cells.chunked(7)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                weeks.forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        week.forEach { cell ->
                            val isBreak = breakDateSet.contains(cell.dateKey)
                            val isSelected = cell.dateKey == selectedDateKey
                            val textColor = when {
                                !cell.inCurrentMonth -> Color(0xFFD4D4D8)
                                cell.isPast -> Color(0xFF71717A)
                                else -> InkDark
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected && cell.inCurrentMonth) Color(0xFFF1F1F3) else Color.Transparent)
                                    .clickable(enabled = cell.inCurrentMonth) {
                                        selectedDateKey = cell.dateKey
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = cell.dayNumber.toString(),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = textColor,
                                        fontWeight = if (cell.isToday || isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                                Spacer(Modifier.height(3.dp))
                                when {
                                    isBreak -> {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Break day",
                                            tint = if (cell.inCurrentMonth) Color(0xFFD97706) else Color(0xFFD4D4D8),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    cell.isPast && !cell.isToday -> {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Past day",
                                            tint = if (cell.inCurrentMonth) Color(0xFFA1A1AA) else Color(0xFFE4E4E7),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    else -> {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Available",
                                            tint = if (cell.inCurrentMonth) UcGreen else UcGreen.copy(alpha = 0.25f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected Date action card (toggle Available <-> Break Day)
        if (selectedCell != null && !selectedCell.isPast) {
            val isBreak = breakDateSet.contains(selectedCell.dateKey)
            item {
                Surface(
                    color = Color(0xFFF7F7F8),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderSoft),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedCell.displayLabel,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = InkDark,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = if (isBreak) "Marked as Break Day (No jobs)" else "Marked Available for doorstep jobs",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (isBreak) Color(0xFFB45309) else UcGreen
                                )
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = { onToggleBreakDate(selectedCell.dateKey, selectedCell.displayLabel) },
                            enabled = !state.isBusy,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isBreak) UcGreen else UcBlack
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("calendar_toggle_break_button")
                        ) {
                            Text(
                                text = if (isBreak) "Set Available" else "Mark Break",
                                color = PureWhite,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        } else {
            item { Spacer(Modifier.height(16.dp)) }
        }

        // Expandable Glossary section (matching Screenshot 5)
        item {
            HorizontalDivider(thickness = 1.dp, color = BorderSoft)
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { glossaryExpanded = !glossaryExpanded }
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Glossary",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = InkDark,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Expand glossary",
                        tint = InkDark,
                        modifier = Modifier.rotate(chevronRotation)
                    )
                }
                AnimatedVisibility(visible = glossaryExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = UcGreen, modifier = Modifier.size(16.dp))
                            Text("Available for Admin-assigned doorstep jobs", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Remove, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
                            Text("Break Day — paused for the day", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Remove, contentDescription = null, tint = SlateMuted, modifier = Modifier.size(16.dp))
                            Text("Past date — view only", style = MaterialTheme.typography.bodySmall.copy(color = MistText))
                        }
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = BorderSoft)
        }

        // Break Days Available counter section (matching Screenshot 5)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Break Days Available",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = InkDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                )
                Text(
                    text = remainingBreakDays.toString(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = InkDark,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "Break days",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MistText)
                )
            }
        }
    }
}

private fun buildMonthCells(
    year: Int,
    month: Int,
    todayCal: Calendar,
    keyFmt: SimpleDateFormat,
    labelFmt: SimpleDateFormat
): List<CalendarCell> {
    val firstDay = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val startOffset = firstDay.get(Calendar.DAY_OF_WEEK) - 1 // Sunday = 0
    val daysInMonth = firstDay.getActualMaximum(Calendar.DAY_OF_MONTH)
    val totalSlots = ((startOffset + daysInMonth + 6) / 7) * 7
    val todayMillis = todayCal.timeInMillis

    return (0 until totalSlots).map { idx ->
        val c = (firstDay.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, idx - startOffset)
        }
        val inMonth = c.get(Calendar.MONTH) == month && c.get(Calendar.YEAR) == year
        val isToday = c.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
            c.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR)
        val isPast = c.timeInMillis < todayMillis
        CalendarCell(
            dayNumber = c.get(Calendar.DAY_OF_MONTH),
            dateKey = keyFmt.format(c.time),
            displayLabel = if (isToday) "Today, ${labelFmt.format(c.time)}" else labelFmt.format(c.time),
            inCurrentMonth = inMonth,
            isPast = isPast,
            isToday = isToday
        )
    }
}
