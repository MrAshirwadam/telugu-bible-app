package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.QuizCategory
import com.example.data.model.QuizResultEntity
import com.example.ui.QuizUiState
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.AntiqueGoldSoft
import com.example.ui.theme.RoseError
import com.example.ui.theme.RoseErrorContainer
import com.example.ui.theme.SageSuccess
import com.example.ui.theme.SageSuccessContainer
import com.example.ui.theme.SanctuaryTealDeep
import com.example.ui.theme.TeluguSerifFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(
  quizState: QuizUiState,
  history: List<QuizResultEntity>,
  onStartQuiz: (QuizCategory) -> Unit,
  onSelectOption: (Int) -> Unit,
  onNextQuestion: () -> Unit,
  onReadReference: (bookId: Int, chapter: Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    contentAlignment = Alignment.TopCenter,
    modifier = modifier.fillMaxSize(),
  ) {
    LazyColumn(
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
    ) {
      // Header Banner
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(modifier = Modifier.fillMaxWidth()) {
            Image(
              painter = painterResource(id = R.drawable.img_quiz_banner),
              contentDescription = stringResource(R.string.cd_quiz_banner),
              contentScale = ContentScale.Crop,
              modifier = Modifier.matchParentSize(),
            )
            Box(
              modifier = Modifier
                .matchParentSize()
                .background(
                  Brush.horizontalGradient(
                    colors = listOf(
                      SanctuaryTealDeep.copy(alpha = 0.88f),
                      SanctuaryTealDeep.copy(alpha = 0.48f),
                    )
                  )
                ),
            )
            Column(modifier = Modifier.padding(20.dp)) {
              Text(
                text = "తెలుగు బైబిల్ క్విజ్",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
              )
              Text(
                text = "ప్రతి రోజు వాక్య జ్ఞానాన్ని ఆనందంగా పరీక్షించుకోండి",
                style = MaterialTheme.typography.bodySmall,
                color = AntiqueGoldSoft,
              )
            }
          }
        }
      }

      // Category Filter Chips
      item {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          QuizCategory.entries.forEach { category ->
            FilterChip(
              selected = quizState.category == category && quizState.questions.isNotEmpty(),
              onClick = { onStartQuiz(category) },
              label = { Text(category.labelTe) },
              modifier = Modifier.testTag("quiz_cat_${category.name.lowercase()}"),
            )
          }
        }
      }

      if (quizState.questions.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.padding(24.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = AntiqueGold,
                modifier = Modifier.size(48.dp),
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "నేటి ఛాలెంజ్ ప్రారంభించండి",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "5 ఎంపిక చేసిన తెలుగు బైబిల్ ప్రశ్నలకు సమాధానాలు ఇచ్చి ప్రతి సమాధానానికి సంబంధించిన వాక్య ఆధారాన్ని తెలుసుకోండి.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(18.dp))
              Button(
                onClick = { onStartQuiz(QuizCategory.DAILY) },
                modifier = Modifier.testTag("start_quiz_button"),
              ) {
                Text("క్విజ్ ప్రారంభించండి")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      } else if (quizState.isFinished) {
        val total = quizState.questions.size
        val percent = if (total > 0) (quizState.score * 100) / total else 0
        val praise = when {
          percent >= 80 -> "అద్భుతం! దేవునికి స్తోత్రము!"
          percent >= 60 -> "చాలా బాగుంది! ఇంకా కొంచెం సాధన చేయండి."
          else -> "మంచి ప్రయత్నం! ప్రతిరోజూ వాక్యాన్ని ధ్యానించండి."
        }
        item {
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, AntiqueGold.copy(alpha = 0.5f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("quiz_result_card"),
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.padding(24.dp),
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                  .size(84.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.secondaryContainer),
              ) {
                Text(
                  text = "${quizState.score}/$total",
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = praise,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
              )
              Text(
                text = "ఖచ్చితత్వం: $percent% • ${quizState.category.labelTe}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(18.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                  onClick = { onStartQuiz(quizState.category) },
                  modifier = Modifier.testTag("quiz_replay_button"),
                ) {
                  Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("మళ్ళీ ఆడండి")
                }
                OutlinedButton(onClick = { onStartQuiz(QuizCategory.ALL) }) {
                  Text("అన్ని అంశాలు")
                }
              }
            }
          }
        }
      } else {
        val question = quizState.currentQuestion
        if (question != null) {
          item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "ప్రశ్న ${quizState.currentIndex + 1} / ${quizState.questions.size}",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                  Text(
                    text = "స్కోరు: ${quizState.score}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                  )
                }
              }

              LinearProgressIndicator(
                progress = { (quizState.currentIndex + 1).toFloat() / quizState.questions.size.toFloat() },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(7.dp)
                  .clip(RoundedCornerShape(999.dp)),
                color = AntiqueGold,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
              )

              Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = question.questionTe,
                  style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = TeluguSerifFontFamily,
                    lineHeight = 30.sp,
                  ),
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(20.dp),
                )
              }

              question.optionsTe.forEachIndexed { index, optionText ->
                val isSelected = quizState.selectedOptionIndex == index
                val isCorrect = index == question.correctIndex
                val bgColor by animateColorAsState(
                  targetValue = when {
                    !quizState.isAnswered -> MaterialTheme.colorScheme.surface
                    isCorrect -> SageSuccessContainer
                    isSelected && !isCorrect -> RoseErrorContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                  },
                  label = "opt_bg",
                )
                val borderColor by animateColorAsState(
                  targetValue = when {
                    !quizState.isAnswered -> MaterialTheme.colorScheme.outline
                    isCorrect -> SageSuccess
                    isSelected && !isCorrect -> RoseError
                    else -> MaterialTheme.colorScheme.outlineVariant
                  },
                  label = "opt_border",
                )

                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = bgColor,
                  border = BorderStroke(if (quizState.isAnswered && (isCorrect || isSelected)) 2.dp else 1.dp, borderColor),
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !quizState.isAnswered) { onSelectOption(index) }
                    .testTag("quiz_option_$index"),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                  ) {
                    val letter = ('A' + index).toString()
                    Box(
                      contentAlignment = Alignment.Center,
                      modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                          if (quizState.isAnswered && isCorrect) SageSuccess
                          else if (quizState.isAnswered && isSelected) RoseError
                          else MaterialTheme.colorScheme.primaryContainer
                        ),
                    ) {
                      Text(
                        text = letter,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (quizState.isAnswered && (isCorrect || isSelected)) Color.White
                        else MaterialTheme.colorScheme.onPrimaryContainer,
                      )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                      text = optionText,
                      style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                      color = Color(0xFF1D1B18).takeIf { quizState.isAnswered && (isCorrect || isSelected) }
                        ?: MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.weight(1f),
                    )
                    if (quizState.isAnswered && isCorrect) {
                      Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = SageSuccess)
                    } else if (quizState.isAnswered && isSelected && !isCorrect) {
                      Icon(Icons.Rounded.Cancel, contentDescription = "Wrong", tint = RoseError)
                    }
                  }
                }
              }

              // Explanation & Scripture Link
              AnimatedVisibility(visible = quizState.isAnswered) {
                Surface(
                  shape = RoundedCornerShape(18.dp),
                  color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                      text = "వాక్య ఆధారం: ${question.referenceTe}",
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = question.explanationTe,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      OutlinedButton(
                        onClick = { onReadReference(question.bookId, question.chapter) },
                      ) {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("చదవండి")
                      }
                      Button(
                        onClick = onNextQuestion,
                        modifier = Modifier.testTag("quiz_next_button"),
                      ) {
                        Text(
                          if (quizState.currentIndex + 1 == quizState.questions.size) "ఫలితం చూడండి"
                          else "తదుపరి ప్రశ్న"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Recent Quiz History
      if (history.isNotEmpty()) {
        item {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.History,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "మీ గత ఫలితాలు",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
        items(history.take(5), key = { it.id }) { result ->
          val dateText = SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(Date(result.takenAt))
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = result.categoryName,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = dateText,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
              ) {
                Text(
                  text = "${result.score}/${result.totalQuestions}",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}
