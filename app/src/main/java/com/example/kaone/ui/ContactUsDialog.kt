package com.example.kaone.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ContactUsDialog(
    userId: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val currentUser = FirebaseAuth.getInstance().currentUser

    val categories = listOf(
        "💡 功能建議與回饋",
        "⚠️ 申訴與交易糾紛",
        "🛠️ 系統錯誤回報",
        "👤 帳號與實名認證問題",
        "❓ 其他客服詢問"
    )

    var selectedCategory by remember { mutableStateOf(categories[0]) }
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var contactEmail by remember { mutableStateOf(currentUser?.email ?: "") }
    var isSubmitting by remember { mutableStateOf(false) }

    val isFormValid = subject.isNotBlank() && description.isNotBlank() && contactEmail.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("聯絡我們與申訴管道", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                Spacer(Modifier.height(4.dp))
                Text("我們重視您的每一則意見與回饋", fontSize = 12.sp, color = Color.Gray)
            }
        },
        text = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp)
            ) {
                Text("問題分類：", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))

                Column(Modifier.selectableGroup()) {
                    categories.forEach { category ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .selectable(
                                    selected = (selectedCategory == category),
                                    onClick = { selectedCategory = category },
                                    role = Role.RadioButton
                                )
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (selectedCategory == category),
                                onClick = null
                            )
                            Text(
                                text = category,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("問題主旨 (必填)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("詳細說明 / 建議內容 (必填)") },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 5
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = contactEmail,
                    onValueChange = { contactEmail = it },
                    label = { Text("您的聯絡信箱 (必填)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(Modifier.height(12.dp))
                Text(
                    "💡 您也可以直接發送電子郵件至：support@kaone.app",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:support@kaone.app")
                            putExtra(Intent.EXTRA_SUBJECT, "[${selectedCategory}] $subject")
                            putExtra(Intent.EXTRA_TEXT, "使用者 ID: $userId\n聯絡信箱: $contactEmail\n\n$description")
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "找不到可用的電子郵件應用程式", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Email, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("使用郵件 App", fontSize = 13.sp)
                }

                Button(
                    enabled = isFormValid && !isSubmitting,
                    onClick = {
                        if (ProfanityFilter.containsProfanity(subject) || ProfanityFilter.containsProfanity(description)) {
                            Toast.makeText(context, "內容包含違禁詞，請修正後再送出", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (userId.isEmpty()) {
                            Toast.makeText(context, "請先登入後再提交表單", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        isSubmitting = true
                        val ticketData = hashMapOf(
                            "userId" to userId,
                            "userEmail" to contactEmail,
                            "category" to selectedCategory,
                            "subject" to subject,
                            "description" to description,
                            "timestamp" to Timestamp.now(),
                            "status" to "pending"
                        )

                        db.collection("support_tickets").add(ticketData)
                            .addOnSuccessListener {
                                isSubmitting = false
                                Toast.makeText(context, "客服表單已送出！我們將盡快為您處理 ✨", Toast.LENGTH_LONG).show()
                                onDismiss()
                            }
                            .addOnFailureListener {
                                isSubmitting = false
                                Toast.makeText(context, "送出失敗，請稍後再試", Toast.LENGTH_SHORT).show()
                            }
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text("送出表單", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("取消", color = Color.Gray)
            }
        }
    )
}
