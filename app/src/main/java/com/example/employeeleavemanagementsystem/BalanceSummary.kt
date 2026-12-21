package com.example.employeeleavemanagementsystem

/** A read-only snapshot for one paid leave category in the current session. */
internal data class BalanceSummary(
    val allowance: Int,
    val available: Int,
    val pending: Int,
    val approved: Int
) {
    val availableLabel: String get() = "$available/$allowance days left"
    val detailLabel: String get() = "Pending: $pending days   •   Approved: $approved days"
    val committedFraction: Float
        get() = if (allowance <= 0) 0f
                else ((allowance - available).toFloat() / allowance).coerceIn(0f, 1f)
}

/** Delegate entitlement to the same function as ApplyLeaveForm. */
internal fun balanceSummary(
    employeeId: String,
    type: String,
    applications: List<LeaveApplication>
): BalanceSummary {
    val matching = applications.filter { it.employeeId == employeeId && it.type == type }
    return BalanceSummary(
        allowance = LEAVE_ALLOWANCES[type] ?: 0,
        available = remainingBalance(employeeId, type, matching),
        pending = matching.filter { it.status == "Pending" }.sumOf { it.days },
        approved = matching.filter { it.status == "Approved" }.sumOf { it.days }
    )
}
