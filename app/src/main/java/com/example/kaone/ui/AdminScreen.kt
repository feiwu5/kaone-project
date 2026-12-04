package com.example.kaone.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(onBack: () -> Unit) {
    val db = FirebaseFirestore.getInstance()
    var userCount by remember { mutableIntStateOf(0) }
    var cardCount by remember { mutableIntStateOf(0) }
    var reportCount by remember { mutableIntStateOf(0) }
    var supportTicketCount by remember { mutableIntStateOf(0) }
    var currentView by remember { mutableStateOf("menu") } // "menu", "users", "reports", "announcements", "support"

    LaunchedEffect(Unit) {
        db.collection("users").get().addOnSuccessListener { userCount = it.size() }
        db.collection("cards").get().addOnSuccessListener { cardCount = it.size() }
        db.collection("reports").whereEqualTo("status", "pending").addSnapshotListener { s, _ ->
            reportCount = s?.size() ?: 0
        }
        db.collection("support_tickets").whereEqualTo("status", "pending").addSnapshotListener { s, _ ->
            supportTicketCount = s?.size() ?: 0
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (currentView) {
                            "users" -> "用戶權限管理"
                            "reports" -> "檢舉內容處理"
                            "announcements" -> "公告發布系統"
                            "support" -> "客服表單與申訴處理"
                            else -> "管理員後台"
                        },
                        fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = { if (currentView == "menu") onBack() else currentView = "menu" }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (currentView) {
                "menu" -> AdminMenuView(userCount, cardCount, reportCount, supportTicketCount,
                    onNavigateToUsers = { currentView = "users" },
                    onNavigateToReports = { currentView = "reports" },
                    onNavigateToAnnouncements = { currentView = "announcements" },
                    onNavigateToSupport = { currentView = "support" }
                )
                "users" -> AdminUserListView()
                "reports" -> AdminReportListView()
                "announcements" -> AdminAnnouncementView()
                "support" -> AdminSupportTicketListView()
            }
        }
    }
}

@Composable
fun AdminMenuView(userCount: Int, cardCount: Int, reportCount: Int, supportTicketCount: Int, onNavigateToUsers: () -> Unit, onNavigateToReports: () -> Unit, onNavigateToAnnouncements: () -> Unit, onNavigateToSupport: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AdminStatCard("用戶總數", userCount.toString(), Modifier.weight(1f), Icons.Default.People)
            AdminStatCard("未處理檢舉", reportCount.toString(), Modifier.weight(1f), Icons.Default.Report, if (reportCount > 0) Color.Red else Color.Gray)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 0.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AdminStatCard("未處理客服", supportTicketCount.toString(), Modifier.weight(1f), Icons.Default.Email, if (supportTicketCount > 0) Color.Red else Color.Gray)
            Spacer(modifier = Modifier.weight(1f))
        }

        Text(
            "快速管理項目",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )

        Card(
            modifier = Modifier.padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column {
                AdminMenuItem("用戶權限管理", "封鎖違規用戶或調整權限", Icons.Default.People) { onNavigateToUsers() }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                AdminMenuItem("檢舉內容處理", if (reportCount > 0) "有 $reportCount 則待處理檢舉" else "查看用戶檢舉的小卡或用戶", Icons.Default.Report) { onNavigateToReports() }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                AdminMenuItem("客服表單與申訴處理", if (supportTicketCount > 0) "有 $supportTicketCount 則待處理客服表單" else "查看用戶提交的建議與申訴", Icons.Default.Email) { onNavigateToSupport() }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                AdminMenuItem("公告發布系統", "發布全系統廣播通知", Icons.Default.Campaign) { onNavigateToAnnouncements() }
            }
        }
    }
}

@Composable
fun AdminAnnouncementView() {
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("發布新公告", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("此公告將會推送到所有用戶的通知中心", fontSize = 14.sp, color = Color.Gray)
        
        Spacer(Modifier.height(24.dp))
        
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("公告標題") },
            placeholder = { Text("例如：系統維護通知") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(Modifier.height(16.dp))
        
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("公告內容") },
            placeholder = { Text("請輸入詳細的公告內容...") },
            modifier = Modifier.fillMaxWidth().height(200.dp),
            maxLines = 10
        )
        
        Spacer(Modifier.height(32.dp))
        
        Button(
            onClick = {
                if (title.isBlank() || content.isBlank()) {
                    Toast.makeText(context, "標題與內容不能為空", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                
                isSending = true
                // 1. 獲取所有用戶 UID
                db.collection("users").get().addOnSuccessListener { querySnapshot ->
                    val userIds = querySnapshot.documents.map { it.id }
                    val batch = db.batch()
                    
                    // 2. 批量寫入通知 (限制為 500 筆，若用戶過多需拆分)
                    userIds.forEach { uid ->
                        val docRef = db.collection("notifications").document()
                        val notification = hashMapOf(
                            "userId" to uid,
                            "type" to "system",
                            "title" to title,
                            "content" to content,
                            "timestamp" to Timestamp.now(),
                            "isRead" to false,
                            "relatedId" to "system",
                            "relatedImage" to ""
                        )
                        batch.set(docRef, notification)
                    }
                    
                    batch.commit().addOnSuccessListener {
                        Toast.makeText(context, "公告已發布，所有用戶皆會收到通知", Toast.LENGTH_LONG).show()
                        title = ""
                        content = ""
                        isSending = false
                    }.addOnFailureListener {
                        Toast.makeText(context, "發布失敗: ${it.message}", Toast.LENGTH_SHORT).show()
                        isSending = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            enabled = !isSending,
            shape = RoundedCornerShape(12.dp)
        ) {
            if (isSending) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Icon(Icons.Default.Send, null)
                Spacer(Modifier.width(8.dp))
                Text("立即發布全體廣播", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AdminUserListView() {
    val db = FirebaseFirestore.getInstance()
    var userList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        db.collection("users").addSnapshotListener { snapshot, _ ->
            userList = snapshot?.documents?.map { it.data?.plus("id" to it.id) ?: emptyMap() } ?: emptyList()
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().background(Color.White)) {
        items(userList) { user ->
            val userId = user["id"] as String
            val nickname = user["nickname"] as? String ?: "未知用戶"
            val email = user["email"] as? String ?: ""
            val isBanned = user["isBanned"] as? Boolean ?: false
            val profileUrl = user["profileImageUrl"] as? String ?: ""

            ListItem(
                headlineContent = { Text(nickname, fontWeight = FontWeight.Bold) },
                supportingContent = { Text(email, fontSize = 12.sp, color = Color.Gray) },
                leadingContent = {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(Color.LightGray)) {
                        if (profileUrl.isNotEmpty()) {
                            AsyncImage(model = profileUrl, contentDescription = null, contentScale = ContentScale.Crop)
                        }
                    }
                },
                trailingContent = {
                    TextButton(
                        onClick = {
                            val userEmail = email.trim().lowercase()
                            val userIdHash = (user["idHash"] as? String ?: "").trim()
                            val newBannedState = !isBanned

                            db.collection("users").document(userId).update("isBanned", newBannedState)
                                .addOnSuccessListener {
                                    if (newBannedState) {
                                        if (userEmail.isNotEmpty()) {
                                            db.collection("bannedEmails").document(userEmail).set(
                                                mapOf("bannedAt" to FieldValue.serverTimestamp(), "reason" to "管理員封鎖")
                                            )
                                        }
                                        if (userIdHash.isNotEmpty()) {
                                            db.collection("bannedIdentities").document(userIdHash).set(
                                                mapOf("bannedAt" to FieldValue.serverTimestamp(), "reason" to "管理員封鎖")
                                            )
                                        }
                                    } else {
                                        if (userEmail.isNotEmpty()) {
                                            db.collection("bannedEmails").document(userEmail).delete()
                                        }
                                        if (userIdHash.isNotEmpty()) {
                                            db.collection("bannedIdentities").document(userIdHash).delete()
                                        }
                                    }
                                    Toast.makeText(context, if (newBannedState) "已封鎖用戶並同步存入黑名單" else "已解除封鎖與黑名單", Toast.LENGTH_SHORT).show()
                                }
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = if (isBanned) Color.Green else Color.Red)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (isBanned) Icons.Default.CheckCircle else Icons.Default.Block, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isBanned) "解封" else "封鎖")
                        }
                    }
                }
            )
            HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFEEEEEE))
        }
    }
}

@Composable
fun AdminReportListView() {
    val db = FirebaseFirestore.getInstance()
    var reportList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var userNicknames by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var targetNames by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    val context = LocalContext.current
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    var inspectingCardId by remember { mutableStateOf<String?>(null) }
    var inspectingCardData by remember { mutableStateOf<KpopCard?>(null) }
    var punishReporterTarget by remember { mutableStateOf<Triple<String, String, String>?>(null) }

    LaunchedEffect(Unit) {
        db.collection("reports")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                reportList = snapshot?.documents?.map { it.data?.plus("id" to it.id) ?: emptyMap() } ?: emptyList()
            }
    }

    LaunchedEffect(reportList) {
        if (reportList.isNotEmpty()) {
            reportList.forEach { report ->
                val rId = report["reporterId"] as? String ?: ""
                val tId = report["targetId"] as? String ?: ""
                val tType = report["targetType"] as? String ?: ""

                if (rId.isNotEmpty() && !userNicknames.containsKey(rId)) {
                    db.collection("users").document(rId).get().addOnSuccessListener { doc ->
                        val nick = doc.getString("nickname") ?: doc.getString("name") ?: "未知用戶"
                        userNicknames = userNicknames + (rId to nick)
                    }
                }

                if (tId.isNotEmpty() && !targetNames.containsKey(tId)) {
                    if (tType == "user") {
                        db.collection("users").document(tId).get().addOnSuccessListener { doc ->
                            val nick = doc.getString("nickname") ?: doc.getString("name") ?: "未知用戶"
                            targetNames = targetNames + (tId to "用戶: $nick")
                        }
                    } else if (tType == "card") {
                        db.collection("cards").document(tId).get().addOnSuccessListener { doc ->
                            val rawName = doc.getString("memberName") ?: "未命名小卡"
                            val cardName = rawName.split("|").first().trim()
                            val ownerNick = doc.getString("ownerNickname") ?: doc.getString("ownerName") ?: "未知用戶"
                            targetNames = targetNames + (tId to "用戶: $ownerNick (小卡: $cardName)")
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(inspectingCardId) {
        if (inspectingCardId != null) {
            db.collection("cards").document(inspectingCardId!!).get().addOnSuccessListener { doc ->
                inspectingCardData = doc.toKpopCard()
            }
        } else {
            inspectingCardData = null
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().background(Color.White)) {
        if (reportList.isEmpty()) {
            item {
                Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                    Text("目前沒有檢舉記錄", color = Color.Gray)
                }
            }
        }
        items(reportList) { report ->
            val reportId = report["id"] as String
            val targetType = report["targetType"] as? String ?: ""
            val reason = report["reason"] as? String ?: ""
            val status = report["status"] as? String ?: "pending"
            val timestamp = report["timestamp"] as? Timestamp
            val targetId = report["targetId"] as? String ?: ""
            val reporterId = report["reporterId"] as? String ?: ""

            // 取得名稱顯示
            val targetNameDisplay = targetNames[targetId] ?: if (targetId.isEmpty()) "無" else "載入中..."
            val reporterNameDisplay = if (reporterId.isEmpty()) "匿名/未知" else (userNicknames[reporterId] ?: "載入中...")

            // 計算與統計：同目標檢舉數、同目標獨立檢舉用戶數、同檢舉者發起的總檢舉數
            val sameTargetReports = reportList.filter { (it["targetId"] as? String) == targetId }
            val uniqueReporters = sameTargetReports.mapNotNull { it["reporterId"] as? String }.filter { it.isNotEmpty() }.distinct()
            val sameReporterTotalCount = if (reporterId.isNotEmpty()) reportList.count { (it["reporterId"] as? String) == reporterId } else 0

            val isSingleUserSpam = sameTargetReports.size > 1 && uniqueReporters.size == 1
            val isMultiUserReport = sameTargetReports.size > 1 && uniqueReporters.size > 1
            val isFrequentReporter = sameReporterTotalCount >= 3

            Card(
                modifier = Modifier.padding(8.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSingleUserSpam && status == "pending") Color(0xFFFFEBEE) else if (status == "pending") Color(0xFFFFF9C4) else Color(0xFFF5F5F5)
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = if (targetType == "user") Color.Blue else Color.Magenta,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                if (targetType == "user") "用戶" else "小卡",
                                color = Color.White,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("狀態: ${if (status == "pending") "待處理" else "已結案"}", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                        if (isSingleUserSpam) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = Color(0xFFD32F2F),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    "⚠️ 疑惡意刷檢舉 (${sameTargetReports.size}則全來自同一人)",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        } else if (isMultiUserReport) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = Color(0xFFE65100),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    "👥 累計 ${sameTargetReports.size} 則檢舉 (${uniqueReporters.size} 位用戶)",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(Modifier.weight(1f))
                        Text(timestamp?.let { sdf.format(it.toDate()) } ?: "", fontSize = 12.sp, color = Color.Gray)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("原因: $reason", fontWeight = FontWeight.Medium)
                    Text("目標: $targetNameDisplay (${if (targetId.length > 8) targetId.take(8) + "..." else targetId})", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        "檢舉人: $reporterNameDisplay (${if (reporterId.isEmpty()) "無ID" else if (reporterId.length > 8) reporterId.take(8) + "..." else reporterId})${if (isFrequentReporter) " ⚠️ (該帳號累計檢舉 $sameReporterTotalCount 次)" else ""}",
                        fontSize = 11.sp,
                        color = if (isFrequentReporter) Color(0xFFD32F2F) else Color.Gray,
                        fontWeight = if (isFrequentReporter) FontWeight.Bold else FontWeight.Normal
                    )
                    
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (targetType == "card") {
                            FilledTonalButton(
                                onClick = { inspectingCardId = targetId },
                                modifier = Modifier.height(32.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Default.Visibility, null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("查看內容", fontSize = 11.sp)
                            }
                        }

                        if (status == "pending") {
                            Spacer(Modifier.weight(1f))

                            if (reporterId.isNotEmpty()) {
                                TextButton(
                                    onClick = {
                                        punishReporterTarget = Triple(reporterId, reporterNameDisplay, reportId)
                                    },
                                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD32F2F)),
                                    modifier = Modifier.height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                ) {
                                    Icon(Icons.Default.Warning, null, Modifier.size(14.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text("懲處惡意者", fontSize = 11.sp)
                                }
                            }

                            TextButton(onClick = {
                                db.collection("reports").document(reportId).update("status", "resolved")
                                    .addOnSuccessListener { Toast.makeText(context, "已標記為已處理", Toast.LENGTH_SHORT).show() }
                            }, modifier = Modifier.height(32.dp), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)) {
                                Icon(Icons.Default.CheckCircle, null, Modifier.size(14.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("忽略", fontSize = 11.sp)
                            }
                            
                            if (targetType == "card") {
                                TextButton(
                                    onClick = {
                                        db.collection("cards").document(targetId).delete()
                                            .addOnSuccessListener {
                                                db.collection("reports").document(reportId).update("status", "resolved_deleted")
                                                Toast.makeText(context, "已刪除該內容", Toast.LENGTH_SHORT).show()
                                            }
                                            .addOnFailureListener {
                                                Toast.makeText(context, "刪除失敗", Toast.LENGTH_SHORT).show()
                                            }
                                    },
                                    colors = ButtonDefaults.textButtonColors(contentColor = Color.Red),
                                    modifier = Modifier.height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                ) {
                                    Icon(Icons.Default.Delete, null, Modifier.size(14.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text("刪除卡片", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (punishReporterTarget != null) {
        val (repId, repName, repReportId) = punishReporterTarget!!
        AlertDialog(
            onDismissRequest = { punishReporterTarget = null },
            title = { Text("懲處惡意檢舉者", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("檢舉人：$repName", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("請選擇對該檢舉人的懲處處置手段：", fontSize = 12.sp, color = Color.Gray)

                    OutlinedButton(
                        onClick = {
                            sendNotification(
                                repId,
                                "system",
                                "檢舉規範警告通知",
                                "您近期提交的檢舉已被判定為無效或惡意檢舉。請遵守社區規範，切勿濫用檢舉功能。",
                                repReportId
                            )
                            db.collection("reports").document(repReportId).update("status", "resolved_malicious")
                            Toast.makeText(context, "已發送警告通知並結案該檢舉", Toast.LENGTH_SHORT).show()
                            punishReporterTarget = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("發送警告通知", fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            val cal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_MONTH, 7) }
                            val banUntil = com.google.firebase.Timestamp(cal.time)
                            db.collection("users").document(repId).update("reportBannedUntil", banUntil)
                            sendNotification(
                                repId,
                                "system",
                                "檢舉功能停權通知",
                                "因您惡意/濫用檢舉功能，您的檢舉權限已被暫停 7 天。",
                                repReportId
                            )
                            db.collection("reports").document(repReportId).update("status", "resolved_malicious")
                            Toast.makeText(context, "已暫停該用戶檢舉權限 7 天", Toast.LENGTH_SHORT).show()
                            punishReporterTarget = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE65100))
                    ) {
                        Text("暫停檢舉權限 7 天", fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            db.collection("users").document(repId).update("isBanned", true)
                            sendNotification(
                                repId,
                                "system",
                                "帳號停權通知",
                                "您的帳號因多次惡意濫用系統檢舉功能，已被管理員全站停權。",
                                repReportId
                            )
                            db.collection("reports").document(repReportId).update("status", "resolved_malicious")
                            Toast.makeText(context, "已全站封鎖該惡意帳號", Toast.LENGTH_SHORT).show()
                            punishReporterTarget = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("直接封鎖該帳號", color = Color.White, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { punishReporterTarget = null }) { Text("取消") }
            }
        )
    }

    if (inspectingCardData != null) {
        val card = inspectingCardData!!
        Dialog(onDismissRequest = { inspectingCardId = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Card(modifier = Modifier.fillMaxWidth(0.9f).wrapContentHeight().padding(vertical = 20.dp), shape = RoundedCornerShape(28.dp)) {
                Box(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("小卡詳細資訊", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { inspectingCardId = null }) { Icon(Icons.Default.Close, null) }
                        }
                        
                        Spacer(Modifier.height(12.dp))
                        Box(Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(16.dp)).background(Color.White), contentAlignment = Alignment.Center) {
                            AsyncImage(model = card.imageUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                        }
                        
                        Spacer(Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = Color(0xFF586795), shape = RoundedCornerShape(8.dp)) {
                                Text(card.groupName.split("|").first(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(card.memberName.split("|").first(), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                        
                        if (card.cardType.isNotEmpty()) {
                            Text(card.cardType, fontSize = 14.sp, color = Color.Gray)
                        }

                        Spacer(Modifier.height(16.dp))
                        AdminDetailSection(label = "許願清單", icon = Icons.Default.Favorite) {
                            Text(card.wishlist, fontSize = 14.sp)
                            if (card.wishlistImageUrls.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(card.wishlistImageUrls) { url ->
                                        AsyncImage(model = url, contentDescription = null, modifier = Modifier.size(80.dp, 110.dp).clip(RoundedCornerShape(8.dp)).background(Color.White), contentScale = ContentScale.Crop)
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        AdminDetailSection(label = "備註說明", icon = Icons.AutoMirrored.Filled.Notes) {
                            Text(card.remarks.ifBlank { "無備註" }, fontSize = 14.sp)
                        }

                        Spacer(Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Event, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                            Text(" 上架時間: ${card.createdAt?.let { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()).format(it.toDate()) } ?: "未知"}", fontSize = 12.sp, color = Color.Gray)
                        }
                        Text("上傳用戶 ID: ${card.userId}", fontSize = 10.sp, color = Color.Gray)
                        Spacer(Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun AdminDetailSection(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.Black.copy(0.05f)).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Color(0xFF586795), modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.6.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF586795))
        }
        Spacer(Modifier.height(6.6.dp))
        content()
    }
}

@Composable
fun AdminStatCard(title: String, value: String, modifier: Modifier, icon: androidx.compose.ui.graphics.vector.ImageVector, valueColor: Color = Color.Unspecified) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = if (valueColor != Color.Unspecified) valueColor else MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text(title, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = if (valueColor != Color.Unspecified) valueColor else Color.Black)
        }
    }
}

@Composable
fun AdminMenuItem(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        leadingContent = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) },
        headlineContent = { Text(title, fontWeight = FontWeight.Bold) },
        supportingContent = { Text(subtitle, fontSize = 12.sp) },
        trailingContent = { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.rotate(180f)) }
    )
}

@Composable
fun AdminSupportTicketListView() {
    val db = FirebaseFirestore.getInstance()
    var ticketList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    val context = LocalContext.current
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    LaunchedEffect(Unit) {
        db.collection("support_tickets")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                ticketList = snapshot?.documents?.map { it.data?.plus("id" to it.id) ?: emptyMap() } ?: emptyList()
            }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().background(Color.White)) {
        if (ticketList.isEmpty()) {
            item {
                Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                    Text("目前沒有客服表單記錄", color = Color.Gray)
                }
            }
        }
        items(ticketList) { ticket ->
            val ticketId = ticket["id"] as String
            val category = ticket["category"] as? String ?: "其他"
            val subject = ticket["subject"] as? String ?: ""
            val description = ticket["description"] as? String ?: ""
            val userEmail = ticket["userEmail"] as? String ?: ""
            val userId = ticket["userId"] as? String ?: ""
            val status = ticket["status"] as? String ?: "pending"
            val timestamp = ticket["timestamp"] as? Timestamp

            Card(
                modifier = Modifier.padding(8.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (status == "pending") Color(0xFFFFF9C4) else Color(0xFFF5F5F5)
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                category,
                                color = Color.White,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("狀態: ${if (status == "pending") "待處理" else "已結案"}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text(timestamp?.let { sdf.format(it.toDate()) } ?: "", fontSize = 12.sp, color = Color.Gray)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("主旨: $subject", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("內容: $description", fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("聯絡信箱: $userEmail (用戶ID: ${userId.take(8)}...)", fontSize = 11.sp, color = Color.Gray)

                    Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        if (status == "pending") {
                            TextButton(
                                onClick = {
                                    db.collection("support_tickets").document(ticketId).update("status", "resolved")
                                        .addOnSuccessListener { Toast.makeText(context, "已標記為已處理", Toast.LENGTH_SHORT).show() }
                                },
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, null, Modifier.size(14.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("標記已處理", fontSize = 11.sp)
                            }
                        }
                        TextButton(
                            onClick = {
                                db.collection("support_tickets").document(ticketId).delete()
                                    .addOnSuccessListener { Toast.makeText(context, "已刪除表單", Toast.LENGTH_SHORT).show() }
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.Red),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(Icons.Default.Delete, null, Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("刪除", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
