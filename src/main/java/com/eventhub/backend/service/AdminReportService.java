package com.eventhub.backend.service;

import com.eventhub.backend.repository.AdminReportRepository;
import com.eventhub.backend.repository.AdminReportRepository.Table;
import com.eventhub.backend.exception.AdminException;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.io.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminReportService {
    private final AdminReportRepository reports;
    @Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
    public byte[] export(AdminReportFilter filter) throws IOException {
        List<Table> tables = reports.load(filter);
        if (!filter.type().equals("overview") && tables.stream().allMatch(t -> t.rows().isEmpty()))
            throw new AdminException(HttpStatus.NOT_FOUND,"REPORT_EMPTY","Không có dữ liệu phù hợp với bộ lọc");
        try (SXSSFWorkbook book = new SXSSFWorkbook(100); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            book.setCompressTempFiles(true);
            CellStyle header = book.createCellStyle();
            Font font = book.createFont(); font.setBold(true); font.setColor(IndexedColors.WHITE.getIndex());
            header.setFont(font); header.setFillForegroundColor(IndexedColors.SEA_GREEN.getIndex());
            header.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            CellStyle money = book.createCellStyle(); money.setDataFormat(book.createDataFormat().getFormat("#,##0.00\" ₫\""));
            CellStyle date = book.createCellStyle(); date.setDataFormat(book.createDataFormat().getFormat("dd/mm/yyyy hh:mm:ss"));
            String generated = LocalDateTime.now(AdminReportFilter.ZONE).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
            for (Table table:tables) {
                Sheet sheet = book.createSheet(table.name());
                text(sheet,0,"EventHub · " + table.name());
                text(sheet,1,"Kỳ báo cáo: " + filter.from() + " đến " + filter.to() + " · Xuất lúc: " + generated + " GMT+7");
                text(sheet,2,"Bộ lọc: " + (filter.status()==null ? "Tất cả trạng thái" : filter.status())
                    + (filter.eventId()==null ? "" : " · Sự kiện #" + filter.eventId()));
                text(sheet,3,filter.type().equals("withdrawals") ? "Lọc theo ngày yêu cầu rút tiền. Trạng thái tại lúc xuất."
                    : filter.type().equals("refunds") ? "Lọc theo ngày thanh toán. Trạng thái hoàn tại lúc xuất; chỉ sự kiện đã hủy."
                    : "Thanh toán theo ngày trả tiền; hoàn theo ngày hoàn tất. Phí chưa đảo của thanh toán trong kỳ, tại lúc xuất. Số dư/số lượng/trạng thái hiện tại.");
                Row title = sheet.createRow(5);
                for(int c=0;c<table.headers().size();c++) {
                    Cell cell=title.createCell(c); cell.setCellValue(table.headers().get(c)); cell.setCellStyle(header);
                    sheet.setColumnWidth(c, Math.min(48,Math.max(20,table.headers().get(c).length()+2))*256);
                }
                Map<Integer,BigDecimal> totals = new HashMap<>();
                int r=6;
                for(List<Object> values:table.rows()) {
                    Row row=sheet.createRow(r++);
                    for(int c=0;c<values.size();c++) {
                        Object value=values.get(c); Cell cell=row.createCell(c);
                        if(value==null) continue;
                        if(value instanceof Number number) {
                            cell.setCellValue(number.doubleValue());
                            if(table.moneyColumns().contains(c)) {
                                cell.setCellStyle(money);
                                totals.merge(c,new BigDecimal(number.toString()),BigDecimal::add);
                            }
                        } else if(value instanceof Timestamp timestamp) {
                            cell.setCellValue(timestamp.toLocalDateTime().atOffset(ZoneOffset.UTC)
                                .atZoneSameInstant(AdminReportFilter.ZONE).toLocalDateTime()); cell.setCellStyle(date);
                        } else {
                            // Explicit string cells keep transaction codes and user text from becoming formulas.
                            cell.setCellValue(value.toString());
                        }
                    }
                }
                if(table.rows().isEmpty()) text(sheet,r,"Không có dữ liệu trong kỳ");
                else if(!totals.isEmpty() && !table.name().equals("Tổng quan")) {
                    Row total=sheet.createRow(r); total.createCell(0).setCellValue("TỔNG");
                    for(var entry:totals.entrySet()) {
                        Cell cell=total.createCell(entry.getKey()); cell.setCellValue(entry.getValue().doubleValue()); cell.setCellStyle(money);
                    }
                }
                sheet.createFreezePane(0,6);
                sheet.setAutoFilter(new CellRangeAddress(5,Math.max(5,r-1),0,table.headers().size()-1));
            }
            book.write(output);
            return output.toByteArray();
        }
    }
    private void text(Sheet sheet,int row,String text) { sheet.createRow(row).createCell(0).setCellValue(text); }
}
