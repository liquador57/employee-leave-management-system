package com.example.employeeleavemanagementsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState

// App theme colors, reused across all screens for consistent branding.
val NavyBlue = Color(0xFF1B3A5C)
val AccentBlue = Color(0xFF3B82F6)

// Entry point of the app. Decides whether to show the Login screen
// or the main app (with bottom navigation) based on login state.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // Currently logged-in user; null means nobody is logged in yet.
                var loggedInAccount by remember { mutableStateOf<Account?>(null) }

                // These two lists are declared here (not inside MainScreen) so that
                // their data survives even when the user logs out and logs back in
                // as a different account during the same app session.
                val applications = remember { mutableStateListOf<LeaveApplication>() }
                val notifications = remember { mutableStateListOf<AppNotification>() }

                if (loggedInAccount == null) {
                    LoginScreen(onLoginSuccess = { account -> loggedInAccount = account })
                } else {
                    MainScreen(
                        account = loggedInAccount!!,
                        applications = applications,
                        notifications = notifications,
                        onLogout = { loggedInAccount = null }
                    )
                }
            }
        }
    }
}

// The Login screen. Validates entered email/password against the predefined
// ACCOUNTS list and calls onLoginSuccess() if a match is found.
@Composable
fun LoginScreen(onLoginSuccess: (Account) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) } // toggles the eye icon

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBlue)
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))

        // App logo + title
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.elmslogo),
                contentDescription = "App Logo",
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.width(8.dp))
            Text("LeaveTrack", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Text("Employee Leave Management", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
        Spacer(Modifier.height(24.dp))

        // Sign-in card
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Sign In", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Enter your credentials to continue", fontSize = 13.sp, color = Color.Gray)
                Spacer(Modifier.height(16.dp))

                Text("Email Address", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = { Text("you@acme.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                Text("Password", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("••••••••") },
                    singleLine = true,
                    // Show plain text only when the eye icon has been tapped on
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (error.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(error, color = Color.Red, fontSize = 12.sp)
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        // Validate credentials against the predefined account list
                        val match = ACCOUNTS.find { it.email == email && it.password == password }
                        if (match != null) {
                            error = ""
                            onLoginSuccess(match)
                        } else {
                            error = "Invalid email or password."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Sign In")
                }

                // Quick-fill demo account tiles, grouped by role, for easy testing/demo
                Spacer(Modifier.height(16.dp))
                Text("Employees", fontSize = 12.sp, color = Color.Gray)
                Spacer(Modifier.height(8.dp))

                ACCOUNTS.filter { it.role == Role.EMPLOYEE }.forEach { acc ->
                    DemoTile(acc) { email = acc.email; password = acc.password }
                    Spacer(Modifier.height(8.dp))
                }

                Spacer(Modifier.height(8.dp))
                Text("Management", fontSize = 12.sp, color = Color.Gray)
                Spacer(Modifier.height(8.dp))

                ACCOUNTS.filter { it.role != Role.EMPLOYEE }.forEach { acc ->
                    DemoTile(acc) { email = acc.email; password = acc.password }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

// A single tappable row representing one demo account on the Login screen.
// Tapping it autofill the email/password fields above (acc passed via onClick).
@Composable
fun DemoTile(acc: Account, onClick: () -> Unit) {
    // Pick a badge color/label depending on the account's role
    val (badgeColor, badgeText) = when (acc.role) {
        Role.EMPLOYEE -> Color(0xFFDCEAFE) to "Employee"
        Role.MANAGER -> Color(0xFFE9D9FB) to "Manager"
        Role.HR -> Color(0xFFD6F5E0) to "HR"
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFF3F4F6),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${acc.name} · ${acc.department}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                Text(acc.email, fontSize = 11.sp, color = Color.Gray, maxLines = 1)
            }
            Spacer(Modifier.width(8.dp))
            Surface(shape = RoundedCornerShape(50), color = badgeColor) {
                Text(
                    badgeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

// The dashboard shown right after login. Displays a greeting, quick stats
// (pending/approved counts), and a summary of the user's leave balances.
@Composable
fun HomeScreen(account: Account, applications: List<LeaveApplication>, onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
    ) {
        // Top header bar: logo, app name, and logout button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyBlue)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.elmslogo),
                    contentDescription = "App Logo",
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.width(8.dp))
                Text("LeaveTrack", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = onLogout) {
                Text("Logout", color = Color.White)
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            // Greeting card showing who's logged in
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = NavyBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Good morning,", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                    Text(account.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${account.role.name.lowercase().replaceFirstChar { it.uppercase() }} · ${account.employeeId}",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Quick stat tiles (currently static placeholders, not wired to real counts yet)
            // Calculate real counts from this employee's own applications
            val myApplications = applications.filter { it.employeeId == account.employeeId }
            val pendingCount = myApplications.count { it.status == "Pending" }
            val approvedCount = myApplications.count { it.status == "Approved" }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(label = "Pending", value = "$pendingCount", sub = "applications", modifier = Modifier.weight(1f))
                StatTile(label = "Approved", value = "$approvedCount", sub = "this year", modifier = Modifier.weight(1f))
            }

            Spacer(Modifier.height(12.dp))

            // Leave balance summary card with progress bars per leave type
            // Leave balance summary card with progress bars per leave type, using real data
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Leave Balance 2026", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(Modifier.height(12.dp))

                    val annualTotal = LEAVE_ALLOWANCES["Annual Leave"] ?: 0
                    val annualUsed = annualTotal - remainingBalance(account.employeeId, "Annual Leave", applications)
                    LeaveBalanceRow("Annual Leave", annualUsed, annualTotal, Color(0xFFF59E0B))

                    Spacer(Modifier.height(10.dp))
                    val medicalTotal = LEAVE_ALLOWANCES["Medical Leave"] ?: 0
                    val medicalUsed = medicalTotal - remainingBalance(account.employeeId, "Medical Leave", applications)
                    LeaveBalanceRow("Medical Leave", medicalUsed, medicalTotal, Color(0xFF10B981))

                    Spacer(Modifier.height(10.dp))
                    val emergencyTotal = LEAVE_ALLOWANCES["Emergency Leave"] ?: 0
                    val emergencyUsed = emergencyTotal - remainingBalance(account.employeeId, "Emergency Leave", applications)
                    LeaveBalanceRow("Emergency Leave", emergencyUsed, emergencyTotal, Color(0xFF3B82F6))
                }
            }
        }
    }
}

// Holds the bottom navigation bar and switches between the app's main screens.
// Approvals and Reports tabs are only shown to Manager/HR accounts.
@Composable
fun MainScreen(
    account: Account,
    applications: MutableList<LeaveApplication>,
    notifications: MutableList<AppNotification>,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("home") }
    val isApprover = account.role == Role.MANAGER || account.role == Role.HR

    val unreadCount = notifications.count {
        !it.read && (it.targetUserId == account.employeeId || (isApprover && it.targetUserId == "managers"))
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == "home",
                    onClick = { selectedTab = "home" },
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == "apply",
                    onClick = { selectedTab = "apply" },
                    icon = { Icon(Icons.Filled.Description, contentDescription = "Apply") },
                    label = { Text("Apply") }
                )
                if (isApprover) {
                    NavigationBarItem(
                        selected = selectedTab == "approvals",
                        onClick = { selectedTab = "approvals" },
                        icon = { Icon(Icons.Filled.CheckCircle, contentDescription = "Approvals") },
                        label = { Text("Approvals") }
                    )
                }
                if (isApprover) {
                    NavigationBarItem(
                        selected = selectedTab == "reports",
                        onClick = { selectedTab = "reports" },
                        icon = { Icon(Icons.Filled.BarChart, contentDescription = "Reports") },
                        label = { Text("Reports") }
                    )
                }
                NavigationBarItem(
                    selected = selectedTab == "notifications",
                    onClick = { selectedTab = "notifications" },
                    icon = {
                        BadgedBox(badge = {
                            if (unreadCount > 0) Badge { Text("$unreadCount") }
                        }) {
                            Icon(Icons.Filled.Notifications, contentDescription = "Notifications")
                        }
                    },
                    label = { Text("Notifications") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                "home" -> HomeScreen(account = account, applications = applications, onLogout = onLogout)
                "apply" -> ApplyLeaveScreen(account = account, applications = applications, notifications = notifications)
                "approvals" -> ApprovalsScreen(account = account, applications = applications, notifications = notifications)
                "notifications" -> NotificationsScreen(account = account, notifications = notifications)
                "reports" -> ReportsScreen(applications = applications)
            }
        }
    }
}

// A small reusable card showing one labeled statistic (e.g. "Pending: 0").
@Composable
fun StatTile(label: String, value: String, sub: String, modifier: Modifier = Modifier) {
    Card(shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(sub, fontSize = 11.sp, color = Color.Gray)
        }
    }
}

// A single row in the Leave Balance card: shows the leave type, remaining days,
// and a colored progress bar representing days used vs. total allowance.
@Composable
fun LeaveBalanceRow(type: String, used: Int, total: Int, barColor: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(type, fontSize = 13.sp)
            Text("$used/${total}d left", fontSize = 12.sp, color = Color.Gray)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { used.toFloat() / total.toFloat() },
            color = barColor,
            trackColor = Color(0xFFE5E7EB),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}

// MODULE 1: Apply Leave.
// Shows the employee's own list of applications, or the application form
// when "+ Apply" is tapped. Submitting adds the request and notifies managers/HR.
@Composable
fun ApplyLeaveScreen(account: Account, applications: MutableList<LeaveApplication>, notifications: MutableList<AppNotification>) {
    var showForm by remember { mutableStateOf(false) }

    if (showForm) {
        ApplyLeaveForm(
            account = account,
            applications = applications,
            onCancel = { showForm = false },
            onSubmit = { app ->
                applications.add(0, app)
                // Notify all managers/HR that a new request needs review
                notifications.add(0, AppNotification(
                    id = "N-${System.currentTimeMillis()}",
                    targetUserId = "managers",
                    title = "New Leave Request",
                    message = "${account.name} applied for ${app.type} (${app.days} day(s))"
                ))
                showForm = false
            }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("My Leave Applications", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Button(onClick = { showForm = true }) {
                Text("+ Apply")
            }
        }
        Spacer(Modifier.height(16.dp))

        val myApplications = applications.filter { it.employeeId == account.employeeId }

        if (myApplications.isEmpty()) {
            Text("No applications yet. Tap Apply to submit one.", fontSize = 13.sp, color = Color.Gray)
        } else {
            myApplications.forEach { app ->
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(app.type, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(app.status, fontSize = 12.sp, color = AccentBlue)
                        }
                        Text("${app.startDate} to ${app.endDate} (${app.days} day(s))", fontSize = 12.sp)
                        Text(app.reason, fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

// The "New Leave Application" form: collects leave type, dates, and reason,
// validates them, then builds a LeaveApplication and passes it back via onSubmit.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplyLeaveForm(account: Account, applications: List<LeaveApplication>, onCancel: () -> Unit, onSubmit: (LeaveApplication) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var leaveType by remember { mutableStateOf(LEAVE_TYPES.first()) }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("New Leave Application", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        // Dropdown to pick the leave type
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value = leaveType,
                onValueChange = {},
                readOnly = true,
                label = { Text("Leave Type") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                LEAVE_TYPES.forEach { type ->
                    DropdownMenuItem(text = { Text(type) }, onClick = { leaveType = type; expanded = false })
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = startDate,
            onValueChange = { startDate = it },
            label = { Text("Start Date (dd/MM/yyyy)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = endDate,
            onValueChange = { endDate = it },
            label = { Text("End Date (dd/MM/yyyy)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = reason,
            onValueChange = { reason = it },
            label = { Text("Reason") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        if (error.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(error, color = Color.Red, fontSize = 12.sp)
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    // --- Validation chain: each check stops submission early if it fails ---
                    if (startDate.isBlank() || endDate.isBlank() || reason.isBlank()) {
                        error = "Please fill in all fields."
                        return@Button
                    }
                    val days = countBusinessDays(startDate, endDate)
                    if (days == null) {
                        error = "Please enter valid dates in dd/MM/yyyy format."
                        return@Button
                    }
                    if (days == -1) {
                        error = "End date must be on or after start date."
                        return@Button
                    }
                    if (days == 0) {
                        error = "Selected range contains no business days (weekend only)."
                        return@Button
                    }
                    val remaining = remainingBalance(account.employeeId, leaveType, applications)
                    if (leaveType != "Unpaid Leave" && days > remaining) {
                        error = "This exceeds your remaining balance of $remaining day(s) for $leaveType."
                        return@Button
                    }
                    // All checks passed - build and submit the application
                    val app = LeaveApplication(
                        id = "LA-${System.currentTimeMillis()}",
                        employeeId = account.employeeId,
                        type = leaveType,
                        startDate = startDate,
                        endDate = endDate,
                        reason = reason,
                        days = days
                    )
                    onSubmit(app)
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Submit")
            }
        }
    }
}

// MODULE 2: Approvals.
// Visible only to Manager/HR. Lists all pending requests (from any employee)
// and lets the approver Approve or Reject each one, which also notifies the employee.
@Composable
fun ApprovalsScreen(account: Account, applications: MutableList<LeaveApplication>, notifications: MutableList<AppNotification>) {
    val pending = applications.filter { it.status == "Pending" }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Pending Approvals", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        if (pending.isEmpty()) {
            Text("No pending requests.", fontSize = 13.sp, color = Color.Gray)
        } else {
            pending.forEach { app ->
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(app.type, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("${app.startDate} to ${app.endDate} (${app.days} day(s))", fontSize = 12.sp)
                        Text(app.reason, fontSize = 12.sp, color = Color.Gray)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val index = applications.indexOf(app)
                                    if (index != -1) applications[index] = app.copy(status = "Approved")
                                    // Notify the specific employee who submitted this request
                                    notifications.add(0, AppNotification(
                                        id = "N-${System.currentTimeMillis()}",
                                        targetUserId = app.employeeId,
                                        title = "Leave Approved",
                                        message = "${account.name} approved your ${app.type} request"
                                    ))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                            ) {
                                Text("Approve")
                            }
                            Button(
                                onClick = {
                                    val index = applications.indexOf(app)
                                    if (index != -1) applications[index] = app.copy(status = "Rejected")
                                    notifications.add(0, AppNotification(
                                        id = "N-${System.currentTimeMillis()}",
                                        targetUserId = app.employeeId,
                                        title = "Leave Rejected",
                                        message = "${account.name} rejected your ${app.type} request"
                                    ))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                            ) {
                                Text("Reject")
                            }
                        }
                    }
                }
            }
        }
    }
}

// MODULE 3: Reports.
// Visible only to Manager/HR. Aggregates all applications into KPIs
// (total, approval rate, pending, rejected) and a breakdown by leave type.
@Composable
fun ReportsScreen(applications: List<LeaveApplication>) {
    val context = LocalContext.current
    val total = applications.size
    val approved = applications.count { it.status == "Approved" }
    val rejected = applications.count { it.status == "Rejected" }
    val pending = applications.count { it.status == "Pending" }
    val approvalRate = if (total > 0) (approved * 100 / total) else 0

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Leave Reports", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Organisation-wide overview", fontSize = 13.sp, color = Color.Gray)
            }
            OutlinedButton(onClick = {
                // Build a plain-text summary of the report
                val typeBreakdown = LEAVE_TYPES.joinToString("\n") { type ->
                    val count = applications.count { it.type == type }
                    "  - $type: $count"
                }
                val reportText = """
                LeaveTrack — Leave Report Summary
                
                Total Applications: $total
                Approved: $approved
                Rejected: $rejected
                Pending: $pending
                Approval Rate: $approvalRate%
                
                Applications by Leave Type:
                $typeBreakdown
            """.trimIndent()

                // Launch Android's share sheet (WhatsApp, Email, Save to Drive, Print, etc.)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "LeaveTrack Report")
                    putExtra(Intent.EXTRA_TEXT, reportText)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Report"))
            }) {
                Text("Share")
            }
        }
        Spacer(Modifier.height(16.dp))

        // KPI row
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ReportTile("Total", "$total", modifier = Modifier.weight(1f))
            ReportTile("Approval Rate", "$approvalRate%", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ReportTile("Pending", "$pending", modifier = Modifier.weight(1f))
            ReportTile("Rejected", "$rejected", modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Applications by Leave Type", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                LEAVE_TYPES.forEach { type ->
                    val count = applications.count { it.type == type }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(type, fontSize = 13.sp)
                        Text("$count", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

// A small reusable card for one KPI number on the Reports screen.
@Composable
fun ReportTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// MODULE 4: Notifications.
// Shows alerts relevant to the logged-in user: employees see updates about
// their own applications; managers/HR also see new request alerts.
// Tapping a notification (or "Mark all read") marks it as read.
@Composable
fun NotificationsScreen(account: Account, notifications: MutableList<AppNotification>) {
    val isApprover = account.role == Role.MANAGER || account.role == Role.HR
    val myNotifications = notifications.filter {
        it.targetUserId == account.employeeId || (isApprover && it.targetUserId == "managers")
    }
    val unreadCount = myNotifications.count { !it.read }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Notifications", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("$unreadCount unread", fontSize = 12.sp, color = Color.Gray)
            }
            TextButton(onClick = {
                myNotifications.forEach { notif ->
                    val index = notifications.indexOf(notif)
                    if (index != -1) notifications[index] = notif.copy(read = true)
                }
            }) {
                Text("Mark all read")
            }
        }
        Spacer(Modifier.height(16.dp))

        if (myNotifications.isEmpty()) {
            Text("No notifications yet.", fontSize = 13.sp, color = Color.Gray)
        } else {
            myNotifications.forEach { notif ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clickable {
                            val index = notifications.indexOf(notif)
                            if (index != -1) notifications[index] = notif.copy(read = true)
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (notif.read) Color.White else Color(0xFFEFF6FF)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(notif.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(notif.message, fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}