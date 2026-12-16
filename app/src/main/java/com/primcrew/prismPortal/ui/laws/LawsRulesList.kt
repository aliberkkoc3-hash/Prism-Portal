package com.prismcrew.prismPortal.ui.laws

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.ui.PrismTheme
import org.json.JSONArray

data class PrismLawItem(val title: String, val desc: String)
data class PrismLawChapter(val chapter: String, val rules: List<PrismLawItem>)

private fun loadChaptersFromAssets(context: Context): List<PrismLawChapter> {
    return try {
        val jsonStr = context.assets.open("prism_laws.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(jsonStr)
        val chapters = mutableListOf<PrismLawChapter>()

        for (i in 0 until arr.length()) {
            val chObj = arr.getJSONObject(i)
            val chTitle = chObj.optString("chapter", "BÖLÜM ${i + 1}")
            val rulesArr = chObj.optJSONArray("rules")
            val ruleList = mutableListOf<PrismLawItem>()

            if (rulesArr != null) {
                for (j in 0 until rulesArr.length()) {
                    val rObj = rulesArr.getJSONObject(j)
                    ruleList.add(
                        PrismLawItem(
                            title = rObj.optString("title", ""),
                            desc = rObj.optString("desc", "")
                        )
                    )
                }
            }
            chapters.add(PrismLawChapter(chapter = chTitle, rules = ruleList))
        }
        chapters
    } catch (_: Exception) {
        emptyList()
    }
}

@Composable
fun ColumnScope.LawsRulesList(onReachedBottom: () -> Unit) {
    val context = LocalContext.current
    val chapters = remember { loadChaptersFromAssets(context) }
    val listState = rememberLazyListState()

    val isAtBottom by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisible >= totalItems - 1
        }
    }

    LaunchedEffect(isAtBottom) {
        if (isAtBottom) onReachedBottom()
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        chapters.forEach { chapter ->
            item {
                Text(
                    text = chapter.chapter,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    color = PrismTheme.AccentPink,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 2.dp)
                        .background(PrismTheme.AccentPink.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            items(chapter.rules) { law ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
                    border = BorderStroke(1.dp, PrismTheme.BorderGlow)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = law.title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrismTheme.AccentCyan
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = law.desc,
                            fontSize = 12.sp,
                            color = Color(0xFFE0E4F5),
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }

        item {
            LawsSanctionsCard()
        }
    }
}
