package com.eventhub.backend.repository;

import com.eventhub.backend.exception.AdminException;
import com.eventhub.backend.service.AdminReportFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class AdminReportRepository {
    private final NamedParameterJdbcTemplate jdbc;
    public record Table(String name, List<String> headers, List<List<Object>> rows, Set<Integer> moneyColumns) {}
    public static final int MAX_ROWS = 50_000;

    public List<Table> load(AdminReportFilter f) {
        Map<String, Object> args = new HashMap<>();
        args.put("start", f.startUtc()); args.put("end", f.endUtc());
        args.put("status", f.status()); args.put("eventId", f.eventId());
        return switch (f.type()) {
            case "overview" -> overview(args);
            case "withdrawals" -> List.of(withdrawals(f, args));
            case "refunds" -> List.of(refunds(f, args));
            default -> throw new IllegalArgumentException("Unknown report");
        };
    }

    private List<Table> overview(Map<String, Object> args) {
        // Separate payment/refund aggregates prevent fan-out and use their own transaction dates.
        String ledger = """
            with paid as (
                select p.id, p.bookings_id, b.events_id, p.paid_at, p.amount,
                       case when not coalesce(pf.reversed,true) then pf.platform_fee else 0 end as fee
                from payments p join bookings b on b.id=p.bookings_id
                left join payment_finances pf on pf.payments_id=p.id
                where p.status='SUCCESS' and p.paid_at>=:start and p.paid_at<:end
            ), returned as (
                select b.events_id, r.refunded_at, r.amount
                from refunds r join payments p on p.id=r.payments_id join bookings b on b.id=p.bookings_id
                where r.status='COMPLETED' and r.refunded_at>=:start and r.refunded_at<:end
            )
            """;
        Table summary = query("Tổng quan", ledger + """
            select (select coalesce(sum(amount),0) from paid) as "Tiền thanh toán trong kỳ",
                   (select coalesce(sum(amount),0) from returned) as "Tiền hoàn trong kỳ",
                   (select coalesce(sum(fee),0) from paid) as "Phí nền tảng chưa đảo của thanh toán trong kỳ",
                   (select count(*) from paid) as "Giao dịch thành công trong kỳ",
                   (select count(*) from events) as "Sự kiện hiện tại",
                   (select count(*) from users) as "Người dùng hiện tại",
                   (select coalesce(sum(cast(quantity as bigint)-remaining_quantity-reserved_quantity),0) from ticket_types) as "Vé đã bán hiện tại",
                   coalesce(sum(pending_balance),0) as "Số dư chờ hiện tại",
                   coalesce(sum(available_balance),0) as "Số dư khả dụng hiện tại",
                   coalesce(sum(withdrawal_pending_balance),0) as "Số dư chờ rút hiện tại",
                   coalesce(sum(total_withdrawn),0) as "Tổng đã rút hiện tại"
            from organizer_wallets
            """, args, Set.of(0,1,2,7,8,9,10));
        Table monthly = query("Theo tháng", ledger + """
            select to_char(m,'YYYY-MM') as "Tháng",
                (select count(*) from paid where date_trunc('month',paid_at+interval '7 hours')=m) as "Giao dịch",
                (select coalesce(sum(amount),0) from paid where date_trunc('month',paid_at+interval '7 hours')=m) as "Tiền thanh toán",
                (select coalesce(sum(amount),0) from returned where date_trunc('month',refunded_at+interval '7 hours')=m) as "Tiền hoàn",
                (select coalesce(sum(fee),0) from paid where date_trunc('month',paid_at+interval '7 hours')=m) as "Phí nền tảng chưa đảo"
            from generate_series(date_trunc('month',cast(:start as timestamp)+interval '7 hours'),
                date_trunc('month',cast(:end as timestamp)+interval '7 hours'-interval '1 microsecond'), interval '1 month') m
            order by m
            """, args, Set.of(2,3,4));
        Table categories = query("Theo danh mục", ledger + """
            select c.name as "Danh mục", count(distinct e.id) as "Sự kiện hiện tại",
                count(distinct p.bookings_id) as "Đơn thanh toán trong kỳ", coalesce(sum(p.amount),0) as "Tiền thanh toán",
                coalesce(sum(p.fee),0) as "Phí nền tảng chưa đảo"
            from categories c left join events e on e.categories_id=c.id left join paid p on p.events_id=e.id
            group by c.id,c.name order by c.id
            """, args, Set.of(3,4));
        Table events = query("Theo sự kiện", ledger + """
            select e.id as "Mã sự kiện", e.name as "Sự kiện", u.full_name as "Nhà tổ chức",
                e.status as "Trạng thái hiện tại", coalesce(p.n,0) as "Giao dịch trong kỳ",
                coalesce(p.amount,0) as "Tiền thanh toán", coalesce(r.amount,0) as "Tiền hoàn trong kỳ",
                coalesce(p.fee,0) as "Phí nền tảng chưa đảo"
            from events e join users u on u.id=e.organizer_id
            left join (select events_id,count(*) n,sum(amount) amount,sum(fee) fee from paid group by events_id) p on p.events_id=e.id
            left join (select events_id,sum(amount) amount from returned group by events_id) r on r.events_id=e.id
            where p.events_id is not null or r.events_id is not null order by e.id
            """, args, Set.of(5,6,7));
        Table statuses = query("Trạng thái sự kiện", """
            select status as "Trạng thái hiện tại",count(*) as "Số sự kiện"
            from events group by status order by status
            """, args, Set.of());
        return List.of(summary,monthly,categories,events,statuses);
    }

    private Table withdrawals(AdminReportFilter f, Map<String,Object> args) {
        return query("Yêu cầu rút tiền", """
            select w.id as "Mã yêu cầu",u.full_name as "Nhà tổ chức",u.email as "Email",
                w.amount as "Số tiền",w.bank_name as "Ngân hàng",
                case when length(w.account_number)>4 then '****'||right(w.account_number,4) else '****' end as "Tài khoản đã che",
                w.status as "Trạng thái yêu cầu",x.status as "Trạng thái chuyển tiền gần nhất",
                w.requested_at as "Ngày yêu cầu",w.processed_at as "Ngày xử lý",
                w.processed_by as "Mã người xử lý",w.transaction_code as "Mã giao dịch",
                w.reject_reason as "Lý do từ chối",x.failure_reason as "Lỗi chuyển tiền"
            from withdrawal_requests w join organizer_wallets ow on ow.id=w.organizer_wallets_id
            join users u on u.id=ow.organizer_id
            left join lateral (select status,failure_reason from payout_transactions
                where withdrawal_requests_id=w.id order by initiated_at desc,id desc limit 1) x on true
            where w.requested_at>=:start and w.requested_at<:end
            """ + (f.status()==null ? "" : " and w.status=:status") + " order by w.requested_at,w.id", args, Set.of(3));
    }

    private Table refunds(AdminReportFilter f, Map<String,Object> args) {
        if (f.eventId()!=null && !Boolean.TRUE.equals(jdbc.queryForObject(
                "select exists(select 1 from events where id=:eventId and status='CANCELED')", args, Boolean.class)))
            throw new AdminException(HttpStatus.NOT_FOUND,"CANCELED_EVENT_NOT_FOUND","Không tìm thấy sự kiện đã hủy");
        return query("Đối soát hoàn tiền", """
            select e.id as "Mã sự kiện",e.name as "Sự kiện",p.id as "Mã thanh toán",
                b.id as "Mã đơn",u.full_name as "Khách hàng",p.transaction_id as "Mã giao dịch",
                p.amount as "Tiền thanh toán",p.paid_at as "Ngày thanh toán",
                r.id as "Mã hoàn",r.amount as "Số tiền yêu cầu hoàn",
                case when r.status='COMPLETED' then r.amount else 0 end as "Tiền đã hoàn",
                coalesce(r.status,'NOT_CREATED') as "Trạng thái hoàn",coalesce(r.retry_count,0) as "Lần thử lại",
                r.refunded_at as "Ngày hoàn",r.last_error as "Lỗi gần nhất"
            from events e join bookings b on b.events_id=e.id join users u on u.id=b.users_id
            join payments p on p.bookings_id=b.id and p.status='SUCCESS'
            left join refunds r on r.payments_id=p.id
            where e.status='CANCELED' and p.paid_at>=:start and p.paid_at<:end
            """ + (f.eventId()==null ? "" : " and e.id=:eventId")
                + (f.status()==null ? "" : " and coalesce(r.status,'NOT_CREATED')=:status")
                + " order by e.id,p.paid_at,p.id", args, Set.of(6,9,10));
    }

    private Table query(String name, String sql, Map<String,Object> args, Set<Integer> money) {
        return jdbc.query(sql + " limit " + (MAX_ROWS+1), args, rs -> {
            List<String> headers = new ArrayList<>();
            for (int i=1;i<=rs.getMetaData().getColumnCount();i++) headers.add(rs.getMetaData().getColumnLabel(i));
            List<List<Object>> rows = new ArrayList<>();
            while(rs.next()) {
                if(rows.size()==MAX_ROWS) throw new AdminException(HttpStatus.BAD_REQUEST,"REPORT_TOO_LARGE",
                    "Báo cáo vượt 50.000 dòng. Hãy thu hẹp khoảng ngày hoặc bộ lọc");
                List<Object> row = new ArrayList<>();
                for(int i=1;i<=headers.size();i++) row.add(rs.getObject(i));
                rows.add(row);
            }
            return new Table(name, headers, rows, money);
        });
    }
}
