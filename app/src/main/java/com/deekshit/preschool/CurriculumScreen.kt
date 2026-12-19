package com.deekshit.preschool

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Parents choose the learning level per subject (or leave it to follow the child's age). */
@Composable
fun CurriculumScreen(s: AppState) {
    val c = s.current ?: return
    s.tick
    val lang = s.lang
    Column(Modifier.fillMaxSize()) {
        TopBar(s, "📚 " + s.t(S.curriculum))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
            Text(s.t(S.curriculumNote), fontSize = 15.sp, color = Ink)
            Spacer(Modifier.height(6.dp))
            Text(String.format(S.recommendedFor.get(lang), c.age, LEVEL_NAMES[levelForAge(c.age) - 1].get(lang)),
                fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Indigo)
            Subject.entries.forEach { sub ->
                Spacer(Modifier.height(12.dp))
                Card {
                    Text(sub.emoji + " " + sub.label.get(lang), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Row(Modifier.horizontalScroll(rememberScrollState())) {
                        Chip(s.t(S.autoAge), sub.key !in c.levels) { c.levels.remove(sub.key); s.save() }
                        LEVEL_NAMES.forEachIndexed { i, name ->
                            Chip(name.get(lang), sub.key in c.levels && c.levels[sub.key] == i + 1) {
                                c.levels[sub.key] = i + 1; s.save()
                            }
                        }
                    }
                    val lv = c.level(sub)
                    Text(LEVEL_NAMES[lv - 1].get(lang) + ": " + sub.levels[lv - 1].get(lang),
                        fontSize = 15.sp, color = Ink, modifier = Modifier.padding(top = 6.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
            BigButton("↺ " + s.t(S.resetAll), color = Color.Gray, modifier = Modifier.fillMaxWidth()) {
                c.levels.clear(); s.save()
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
