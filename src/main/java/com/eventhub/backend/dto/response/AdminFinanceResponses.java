package com.eventhub.backend.dto.response;

import com.eventhub.backend.entity.*;
import com.eventhub.backend.dto.response.AdminResponses.OrganizerResponse;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class AdminFinanceResponses {
    private AdminFinanceResponses() {}
    public record OverviewResponse(long totalEvents, long totalUsers, long totalTicketsSold,
            BigDecimal pendingBalance, BigDecimal availableBalance, BigDecimal withdrawalPendingBalance,
            BigDecimal totalWithdrawn, BigDecimal grossRevenue, BigDecimal netRevenue, String revenueUnavailableReason,
            BigDecimal totalRefunded) {}
    public record PayoutResponse(Integer id, BigDecimal amount, String status, String transactionCode,
            String failureReason, LocalDateTime initiatedAt, LocalDateTime completedAt) {
        public static PayoutResponse from(PayoutTransaction p) {
            return new PayoutResponse(p.getId(), p.getAmount(), p.getStatus(), p.getTransactionCode(),
                    p.getFailureReason(), p.getInitiatedAt(), p.getCompletedAt());
        }
    }
    public record WithdrawalResponse(Integer id, OrganizerResponse organizer, BigDecimal amount, String bankName,
            String accountNumber, String status, LocalDateTime requestedAt, Integer processedBy,
            LocalDateTime processedAt, String rejectReason, String transactionCode, List<PayoutResponse> payouts) {
        public static WithdrawalResponse from(WithdrawalRequest r, boolean detail, List<PayoutResponse> payouts) {
            return new WithdrawalResponse(r.getId(), OrganizerResponse.from(r.getOrganizerWallet().getOrganizer()),
                    r.getAmount(), r.getBankName(), detail ? r.getAccountNumber() : null, r.getStatus(), r.getRequestedAt(),
                    r.getProcessedBy() == null ? null : r.getProcessedBy().getId(), r.getProcessedAt(),
                    r.getRejectReason(), transactionCode(r, payouts), payouts);
        }

        // Mã chuyển khoản lấy từ giao dịch chi trả. Có danh sách payout vừa đọc thì dùng luôn
        // (đúng cả khi vừa duyệt xong trong cùng request), không thì dùng giá trị entity đọc từ DB.
        private static String transactionCode(WithdrawalRequest r, List<PayoutResponse> payouts) {
            for (int i = payouts.size() - 1; i >= 0; i--) {
                if ("COMPLETED".equals(payouts.get(i).status())) return payouts.get(i).transactionCode();
            }
            return r.getTransactionCode();
        }
    }
    public record CanceledEventResponse(Integer id, String name, OrganizerResponse organizer, String cancelReason) {}
    public record RefundPaymentResponse(Integer id, Integer bookingId, String customerName, BigDecimal paidAmount,
            String paymentStatus, LocalDateTime paidAt, Integer refundId, BigDecimal refundAmount,
            String refundStatus, Integer retryCount, LocalDateTime refundedAt) {}
    public record RefundDetailResponse(Integer eventId, String eventName, String cancelReason,
            AdminResponses.PageResponse<RefundPaymentResponse> payments, boolean canRefund, String unavailableReason) {}

    public record AdminMonthlyTrendResponse(
            String monthKey,
            String monthLabel,
            long totalTransactions,
            BigDecimal grossRevenue,
            BigDecimal netRevenue,
            String formattedGrossRevenue,
            String formattedNetRevenue
    ) {}

    public record AdminStatusBreakdownResponse(
            String status,
            String statusLabel,
            long totalEvents,
            double percentage
    ) {}

    public record AdminCategoryRevenueResponse(
            Integer categoryId,
            String categoryName,
            long totalEvents,
            long totalOrders,
            BigDecimal grossRevenue,
            String formattedGrossRevenue
    ) {}

    public record RefundReconciliationResponse(
            Integer eventId,
            String eventName,
            long totalPayments,
            BigDecimal totalAmount,
            String formattedTotalAmount,
            long refundedCount,
            BigDecimal refundedAmount,
            String formattedRefundedAmount,
            long pendingRefundCount,
            long retryNeededCount
    ) {}
}

