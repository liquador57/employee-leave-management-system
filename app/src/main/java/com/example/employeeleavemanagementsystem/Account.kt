package com.example.employeeleavemanagementsystem

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Defines the three types of users who can log into the system.
// Each role sees a different set of tabs/modules (e.g. only Manager/HR see Approvals & Reports).
enum class Role { EMPLOYEE, MANAGER, HR }

// Represents one user account in the system.
// In a real-world app this would come from a database; here it's hardcoded for demo purposes.
data class Account(
    val email: String,
    val password: String,
    val role: Role,
    val name: String,
    val employeeId: String,
    val department: String
)

// Predefined demo accounts used for login testing.
val ACCOUNTS = listOf(
    Account("jane.doe@acme.com", "employee123", Role.EMPLOYEE, "Jane Doe", "EMP-001", "Operations"),
    Account("john.smith@acme.com", "employee456", Role.EMPLOYEE, "John Smith", "EMP-002", "Marketing"),
    Account("aisha.rahman@acme.com", "employee789", Role.EMPLOYEE, "Aisha Rahman", "EMP-003", "Finance"),
    Account("michael.tan@acme.com", "manager123", Role.MANAGER, "Michael Tan", "MGR-001", "Engineering"),
    Account("sarah.lim@acme.com", "hr123", Role.HR, "Sarah Lim", "HR-001", "Human Resources")
)

// Represents a single leave application submitted by an employee.
// "status" changes from Pending -> Approved/Rejected once a manager/HR reviews it.
data class LeaveApplication(
    val id: String,
    val employeeId: String, // links this application back to the employee who submitted it
    val type: String,
    val startDate: String,
    val endDate: String,
    val reason: String,
    val days: Int, // number of working (business) days requested
    var status: String = "Pending"
)

// Represents an in-app notification (e.g. "Leave Approved", "New Leave Request").
// "targetUserId" determines who should see it - either a specific employee ID,
// or the special value "managers" which is visible to all Manager/HR accounts.
data class AppNotification(
    val id: String,
    val targetUserId: String,
    val title: String,
    val message: String,
    var read: Boolean = false
)

// The leave categories employees can choose from when applying.
val LEAVE_TYPES = listOf("Annual Leave", "Medical Leave", "Emergency Leave", "Unpaid Leave")

// Calculates the number of business days (Monday-Friday only) between two dates.
// Used to determine how many days a leave application actually costs against the balance.
// Returns:
//   null -> dates couldn't be parsed (invalid format)
//   -1   -> end date is before start date (invalid range)
//   0+   -> actual number of business days in the range
fun countBusinessDays(startText: String, endText: String): Int? {
    val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    format.isLenient = false

    val start: Date = try { format.parse(startText) ?: return null } catch (e: Exception) { return null }
    val end: Date = try { format.parse(endText) ?: return null } catch (e: Exception) { return null }

    if (end.before(start)) return -1 // signal "invalid range"

    var count = 0
    val cal = Calendar.getInstance()
    cal.time = start

    // Walk day-by-day from start to end, only counting weekdays
    while (!cal.time.after(end)) {
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        if (dayOfWeek != Calendar.SATURDAY && dayOfWeek != Calendar.SUNDAY) {
            count++
        }
        cal.add(Calendar.DAY_OF_MONTH, 1)
    }
    return count
}

// Maximum number of days allowed per leave type, per year.
// Unpaid Leave is effectively unlimited (999 used as a high cap).
val LEAVE_ALLOWANCES = mapOf(
    "Annual Leave" to 14,
    "Medical Leave" to 14,
    "Emergency Leave" to 3,
    "Unpaid Leave" to 999
)

// Calculates how many days of a given leave type an employee has left,
// based on their allowance minus days already used (excluding rejected applications).
fun remainingBalance(employeeId: String, type: String, applications: List<LeaveApplication>): Int {
    val allowance = LEAVE_ALLOWANCES[type] ?: 0
    val used = applications
        .filter { it.employeeId == employeeId && it.type == type && it.status != "Rejected" }
        .sumOf { it.days }
    return (allowance - used).coerceAtLeast(0)
}