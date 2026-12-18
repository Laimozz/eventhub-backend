package com.eventhub.backend.service;

import com.eventhub.backend.exception.AdminException;
import com.eventhub.backend.repository.AdminReportRepository;
import com.eventhub.backend.repository.AdminReportRepository.Table;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminReportServiceTest {
    final AdminReportRepository repository=mock(AdminReportRepository.class);
    final AdminReportService service=new AdminReportService(repository);
    final LocalDate date=LocalDate.of(2026,1,15);

    @Test void datesUseVietnamMidnightAndInclusiveEndDate() {
        var f=AdminReportFilter.of("overview",date,date,null,null);
        assertThat(f.startUtc()).isEqualTo(LocalDateTime.of(2026,1,14,17,0));
        assertThat(f.endUtc()).isEqualTo(LocalDateTime.of(2026,1,15,17,0));
        assertThat(AdminReportFilter.of("refunds",null,null,"  WAITING  ",1).status()).isEqualTo("WAITING");
    }
    @Test void rejectsInvalidDatesTypesStatusesAndEventFilters() {
        assertThatThrownBy(()->AdminReportFilter.of("users",date,date,null,null)).isInstanceOf(AdminException.class);
        assertThatThrownBy(()->AdminReportFilter.of("overview",date.plusDays(1),date,null,null)).isInstanceOf(AdminException.class);
        assertThatThrownBy(()->AdminReportFilter.of("overview",date.minusDays(366),date,null,null)).isInstanceOf(AdminException.class);
        assertThatThrownBy(()->AdminReportFilter.of("overview",null,LocalDate.now(AdminReportFilter.ZONE).plusDays(1),null,null)).isInstanceOf(AdminException.class);
        assertThatThrownBy(()->AdminReportFilter.of("withdrawals",date,date,"COMPLETED",null)).isInstanceOf(AdminException.class);
        assertThatThrownBy(()->AdminReportFilter.of("overview",date,date,null,1)).isInstanceOf(AdminException.class);
        assertThatThrownBy(()->AdminReportFilter.of("refunds",date,date,null,-1)).isInstanceOf(AdminException.class);
    }
    @Test void workbookPreservesTextNumbersDatesTotalsAndFilters() throws Exception {
        var f=AdminReportFilter.of("withdrawals",date,date,null,null);
        var rows=List.of(
            List.<Object>of("=HYPERLINK(\"https://example.invalid\")", new BigDecimal("100000.25"), Timestamp.valueOf("2026-01-15 00:30:00"), "00001234"),
            List.<Object>of("Khách hàng", new BigDecimal("200000.75"), Timestamp.valueOf("2026-01-15 02:30:00"), "00005678"));
        when(repository.load(f)).thenReturn(List.of(new Table("Rút tiền",List.of("Tên","Số tiền","Ngày","Mã giao dịch"),rows,Set.of(1))));
        try(var book=new XSSFWorkbook(new ByteArrayInputStream(service.export(f)))) {
            var sheet=book.getSheetAt(0);
            assertThat(sheet.getRow(6).getCell(0).getCellType()).isEqualTo(CellType.STRING);
            assertThat(sheet.getRow(6).getCell(0).getStringCellValue()).startsWith("=HYPERLINK");
            assertThat(sheet.getRow(6).getCell(1).getNumericCellValue()).isEqualTo(100000.25);
            assertThat(sheet.getRow(6).getCell(2).getLocalDateTimeCellValue()).isEqualTo(LocalDateTime.of(2026,1,15,7,30));
            assertThat(sheet.getRow(6).getCell(3).getStringCellValue()).isEqualTo("00001234");
            assertThat(sheet.getRow(8).getCell(1).getNumericCellValue()).isEqualTo(300001);
            assertThat(sheet.getPaneInformation().getHorizontalSplitPosition()).isEqualTo((short)6);
            assertThat(sheet.getCTWorksheet().getAutoFilter().getRef()).isEqualTo("A6:D8");
        }
    }
    @Test void overviewIncludesAllFiveSheetsEvenWhenNoTransactionsExist() throws Exception {
        var f=AdminReportFilter.of("overview",date,date,null,null);
        when(repository.load(f)).thenReturn(List.of("Tổng quan","Theo tháng","Theo danh mục","Theo sự kiện","Trạng thái sự kiện")
            .stream().map(name->new Table(name,List.of("Số liệu"),List.of(),Set.of())).toList());
        try(var book=new XSSFWorkbook(new ByteArrayInputStream(service.export(f)))) {
            assertThat(book.getNumberOfSheets()).isEqualTo(5);
            assertThat(book.getSheet("Theo sự kiện").getRow(6).getCell(0).getStringCellValue()).contains("Không có dữ liệu");
        }
    }
    @Test void emptyDetailReportReturnsBusinessErrorInsteadOfEmptyDownload() {
        var f=AdminReportFilter.of("refunds",date,date,null,null);
        when(repository.load(f)).thenReturn(List.of(new Table("Hoàn",List.of("Mã"),List.of(),Set.of())));
        assertThatThrownBy(()->service.export(f)).isInstanceOfSatisfying(AdminException.class,
            e->assertThat(e.getCode()).isEqualTo("REPORT_EMPTY"));
    }
}
