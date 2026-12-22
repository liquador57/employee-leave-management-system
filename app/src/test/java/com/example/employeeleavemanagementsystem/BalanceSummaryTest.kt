package com.example.employeeleavemanagementsystem

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Automated regression tests for CR-001.
 * Verifies leave balance calculations and status transitions.
 */
class BalanceSummaryTest {

    private val employeeId = "EMP-001"
    private val annualLeave = "Annual Leave"

    // Creates sample leave applications for testing.
    private fun createRequest(
        days: Int,
        status: String = "Pending",
        owner: String = employeeId,
        type: String = annualLeave
    ) = LeaveApplication(
        id = "$owner-$status-$type-$days",
        employeeId = owner,
        type = type,
        startDate = "14/12/2026",
        endDate = "15/12/2026",
        reason = "Regression testing",
        days = days,
        status = status
    )

    // TC01: Verify initial annual leave entitlement.
    @Test
    fun freshAccountShowsFullAllowance() {
        val result = balanceSummary(
            employeeId, annualLeave, emptyList()
        )

        assertEquals(14, result.allowance)
        assertEquals(14, result.available)
        assertEquals(0, result.pending)
        assertEquals(0, result.approved)
        assertEquals("14/14 days left", result.availableLabel)
        assertEquals(0f, result.committedFraction, 0.0001f)
    }

    // TC02: Pending applications reserve leave days.
    @Test
    fun pendingApplicationReducesBalance() {
        val applications = listOf(createRequest(2))

        val result = balanceSummary(
            employeeId, annualLeave, applications
        )

        assertEquals(12, result.available)
        assertEquals(2, result.pending)
        assertEquals(0, result.approved)
        assertEquals("12/14 days left", result.availableLabel)
        assertEquals(2f / 14f, result.committedFraction, 0.0001f)
    }

    // TC03: Approval must not deduct leave twice.
    @Test
    fun approvalDoesNotDeductTwice() {
        val request = createRequest(2)

        val before = balanceSummary(
            employeeId, annualLeave, listOf(request)
        )

        val approved = request.copy(status = "Approved")

        val after = balanceSummary(
            employeeId, annualLeave, listOf(approved)
        )

        assertEquals(12, before.available)
        assertEquals(before.available, after.available)
        assertEquals(0, after.pending)
        assertEquals(2, after.approved)
        assertEquals(2f / 14f, after.committedFraction, 0.0001f)
    }

    // TC04: Rejection restores reserved leave days.
    @Test
    fun rejectionRestoresBalance() {
        val request = createRequest(2)

        val before = balanceSummary(
            employeeId, annualLeave, listOf(request)
        )

        val rejected = request.copy(status = "Rejected")

        val after = balanceSummary(
            employeeId, annualLeave, listOf(rejected)
        )

        assertEquals(12, before.available)
        assertEquals(14, after.available)
        assertEquals(0, after.pending)
        assertEquals(0, after.approved)
        assertEquals(0f, after.committedFraction, 0.0001f)
    }

    // TC05: Leave must be calculated by days, not request count.
    @Test
    fun multipleApplicationsCalculateCorrectly() {
        val applications = listOf(
            createRequest(2, "Pending"),
            createRequest(3, "Approved"),
            createRequest(4, "Rejected")
        )

        val result = balanceSummary(
            employeeId, annualLeave, applications
        )

        assertEquals(9, result.available)
        assertEquals(2, result.pending)
        assertEquals(3, result.approved)
        assertEquals(5f / 14f, result.committedFraction, 0.0001f)
    }

    // TC06: Other employees and leave types remain independent.
    @Test
    fun employeeAndCategoryAreIsolated() {
        val applications = listOf(
            createRequest(2),
            createRequest(5, owner = "EMP-002"),
            createRequest(3, type = "Medical Leave")
        )

        val result = balanceSummary(
            employeeId, annualLeave, applications
        )

        assertEquals(12, result.available)
        assertEquals(2, result.pending)
        assertEquals(0, result.approved)

        val medical = balanceSummary(
            employeeId, "Medical Leave", applications
        )

        assertEquals(11, medical.available)
        assertEquals(3, medical.pending)
    }

    // TC07: Full utilisation of emergency leave.
    @Test
    fun fullEmergencyLeaveShowsZeroBalance() {
        val applications = listOf(
            createRequest(3, "Approved", type = "Emergency Leave")
        )

        val result = balanceSummary(
            employeeId, "Emergency Leave", applications
        )

        assertEquals(3, result.allowance)
        assertEquals(0, result.available)
        assertEquals(3, result.approved)
        assertEquals("0/3 days left", result.availableLabel)
        assertEquals(1f, result.committedFraction, 0.0001f)
    }

    // TC08: Invalid excessive records must not produce negative balances.
    @Test
    fun excessiveLeaveDoesNotProduceNegativeBalance() {
        val applications = listOf(
            createRequest(20, "Approved")
        )

        val result = balanceSummary(
            employeeId, annualLeave, applications
        )

        assertEquals(0, result.available)
        assertEquals(1f, result.committedFraction, 0.0001f)
    }

    // TC09: Unknown leave categories must not cause division by zero.
    @Test
    fun unknownLeaveTypeHandlesZeroAllowance() {
        val result = balanceSummary(
            employeeId, "Unknown Leave", emptyList()
        )

        assertEquals(0, result.allowance)
        assertEquals(0, result.available)
        assertEquals(0f, result.committedFraction, 0.0001f)
    }

    // TC10: Verify consistency with the existing entitlement rule.
    @Test
    fun summaryMatchesExistingBalanceCalculation() {
        val applications = listOf(
            createRequest(2, "Pending"),
            createRequest(4, "Approved"),
            createRequest(3, "Rejected")
        )

        val originalData = applications.map { it.copy() }

        val expected = remainingBalance(
            employeeId, annualLeave, applications
        )

        val result = balanceSummary(
            employeeId, annualLeave, applications
        )

        assertEquals(8, result.available)
        assertEquals(expected, result.available)
        assertEquals(originalData, applications)
    }
}