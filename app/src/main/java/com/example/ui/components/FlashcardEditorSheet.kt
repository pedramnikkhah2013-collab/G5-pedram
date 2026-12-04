package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.FlashcardEntity
import com.example.ui.theme.SaffronGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardEditorSheet(
    editingCard: FlashcardEntity?,
    isTutorialCreateCard: Boolean = false,
    onAddSampleCards: (() -> Unit)? = null,
    onSkipTutorial: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (question: String, answer: String, addAnother: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var question by remember(editingCard) { mutableStateOf(editingCard?.question ?: "") }
    var answer by remember(editingCard) { mutableStateOf(editingCard?.answer ?: "") }
    var showError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isTutorialCreateCard) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SaffronGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.2.dp, SaffronGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tutorial_editor_librarian_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LibrarianBookwormAvatar(modifier = Modifier.size(46.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "کتابدار ✨",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = SaffronGold
                                )
                                Text(
                                    text = "هر کارت یه سؤال و یه جواب داره که خودت می‌نویسی! یا می‌تونی ۳ کارت نمونه اضافه کنی تا سریع امتحانش کنی ✍️",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (onSkipTutorial != null) {
                                TextButton(onClick = onSkipTutorial) {
                                    Text("رد کردن")
                                }
                            }
                        }

                        if (onAddSampleCards != null) {
                            OutlinedButton(
                                onClick = onAddSampleCards,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("add_sample_cards_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "افزودن چند کارت نمونه (۳ کارت آماده)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = if (editingCard == null) "ساخت فلش‌کارت جدید" else "ویرایش فلش‌کارت",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = if (editingCard == null) {
                    "کارت جدید بلافاصله آماده مرور است و پس از پاسخ، زمان مرور بعدی آن به‌طور خودکار تنظیم می‌شود."
                } else {
                    "متن پرسش یا پاسخ کارت را ویرایش کنید."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = question,
                onValueChange = {
                    question = it
                    if (showError) showError = false
                },
                label = { Text("پرسش (روی کارت)") },
                placeholder = { Text("سؤال: پایتخت ایران؟") },
                minLines = 2,
                maxLines = 5,
                isError = showError && question.isBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("question_input")
            )

            OutlinedTextField(
                value = answer,
                onValueChange = {
                    answer = it
                    if (showError) showError = false
                },
                label = { Text("پاسخ (پشت کارت)") },
                placeholder = { Text("جواب: تهران") },
                minLines = 2,
                maxLines = 6,
                isError = showError && answer.isBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("answer_input")
            )

            if (showError) {
                Text(
                    text = "لطفاً هم پرسش و هم پاسخ را وارد کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (editingCard == null && !isTutorialCreateCard) {
                    OutlinedButton(
                        onClick = {
                            if (question.isBlank() || answer.isBlank()) {
                                showError = true
                            } else {
                                onSave(question, answer, true)
                                question = ""
                                answer = ""
                                showError = false
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("save_and_next_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                        Text("ذخیره و بعدی")
                    }
                }

                Button(
                    onClick = {
                        if (question.isBlank() || answer.isBlank()) {
                            showError = true
                        } else {
                            onSave(question, answer, false)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_card_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                    Text(if (editingCard == null) "ذخیره کارت" else "ذخیره تغییرات")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

