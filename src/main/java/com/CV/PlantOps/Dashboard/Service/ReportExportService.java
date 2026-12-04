package com.CV.PlantOps.Dashboard.Service;

import com.CV.PlantOps.Dashboard.Dto.BatchTrafficLightResponse;
import com.CV.PlantOps.Dashboard.Dto.DashboardProperties;
import com.CV.PlantOps.Dashboard.Dto.DashboardResponse;
import com.CV.PlantOps.Dashboard.Dto.SiteStockResponse;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ReportExportService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final DashboardService dashboardService;
    private final DashboardProperties props;

    // ================= PDF =================
    public byte[] exportPdf() {
        DashboardResponse d = dashboardService.getDashboard();

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4);
            PdfWriter.getInstance(doc, out);
            doc.open();

            doc.add(new Paragraph(props.companyName() + " · Panel Ejecutivo",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            doc.add(new Paragraph("Generado: " + LocalDateTime.now().format(FMT)));
            doc.add(new Paragraph(" "));

            // KPIs
            PdfPTable kpis = new PdfPTable(2);
            kpis.setWidthPercentage(100);
            addKpi(kpis, "Stock total activo", d.kpis().totalActiveStock().toPlainString());
            addKpi(kpis, "Lotes próximos a vencer", String.valueOf(d.kpis().expiringBatches()));
            addKpi(kpis, "Lotes retenidos", String.valueOf(d.kpis().retainedBatches()));
            addKpi(kpis, "Despachos en ruta", String.valueOf(d.kpis().activeDispatches()));
            addKpi(kpis, "Alertas activas", String.valueOf(d.kpis().activeAlerts()));
            doc.add(kpis);
            doc.add(new Paragraph(" "));

            // Inventario por sede
            doc.add(new Paragraph("Inventario disponible por sede",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)));
            PdfPTable sites = new PdfPTable(new float[]{3, 1});
            sites.setWidthPercentage(100);
            sites.addCell(headerCell("Sede"));
            sites.addCell(headerCell("Disponible"));
            for (SiteStockResponse s : d.stockBySite()) {
                sites.addCell(s.locationName());
                sites.addCell(s.availableQuantity().toPlainString());
            }
            doc.add(sites);
            doc.add(new Paragraph(" "));

            // Semáforo FEFO
            doc.add(new Paragraph("Control de lotes · Semáforo de vencimientos",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)));
            PdfPTable batches = new PdfPTable(new float[]{2, 3, 1, 1});
            batches.setWidthPercentage(100);
            batches.addCell(headerCell("Lote"));
            batches.addCell(headerCell("Producto"));
            batches.addCell(headerCell("Días"));
            batches.addCell(headerCell("Estado"));
            for (BatchTrafficLightResponse b : d.batches()) {
                batches.addCell(b.batchCode());
                batches.addCell(Objects.toString(b.productName(), "-"));
                batches.addCell(Objects.toString(b.daysToExpire(), "-"));
                batches.addCell(b.fefoStatus() != null ? b.fefoStatus().name() : "-");
            }
            doc.add(batches);

            doc.close();
            return out.toByteArray();
        } catch (DocumentException | IOException e) {
            throw new IllegalStateException("No se pudo generar el PDF", e);
        }
    }

    private void addKpi(PdfPTable table, String label, String value) {
        table.addCell(label);
        PdfPCell cell = new PdfPCell(new Paragraph(value, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
        table.addCell(cell);
    }

    private PdfPCell headerCell(String text) {
        return new PdfPCell(new Paragraph(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
    }

    // ================= EXCEL =================
    public byte[] exportExcel() {
        DashboardResponse d = dashboardService.getDashboard();

        try (XSSFWorkbook wb = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            var boldFont = wb.createFont();
            boldFont.setBold(true);
            CellStyle header = wb.createCellStyle();
            header.setFont(boldFont);

            // Hoja 1: KPIs
            Sheet kpiSheet = wb.createSheet("Resumen");
            int r = 0;
            writeRow(kpiSheet.createRow(r++), header, "Indicador", "Valor");
            writeRow(kpiSheet.createRow(r++), null, "Stock total activo", d.kpis().totalActiveStock());
            writeRow(kpiSheet.createRow(r++), null, "Lotes próximos a vencer", d.kpis().expiringBatches());
            writeRow(kpiSheet.createRow(r++), null, "Lotes retenidos", d.kpis().retainedBatches());
            writeRow(kpiSheet.createRow(r++), null, "Despachos en ruta", d.kpis().activeDispatches());
            writeRow(kpiSheet.createRow(r), null, "Alertas activas", d.kpis().activeAlerts());
            kpiSheet.setColumnWidth(0, 30 * 256);

            // Hoja 2: Stock por sede
            Sheet siteSheet = wb.createSheet("Stock por sede");
            r = 0;
            writeRow(siteSheet.createRow(r++), header, "Sede", "Disponible");
            for (SiteStockResponse s : d.stockBySite()) {
                writeRow(siteSheet.createRow(r++), null, s.locationName(), s.availableQuantity());
            }
            siteSheet.setColumnWidth(0, 30 * 256);

            // Hoja 3: Semáforo FEFO
            Sheet batchSheet = wb.createSheet("Semáforo FEFO");
            r = 0;
            writeRow(batchSheet.createRow(r++), header, "Lote", "Producto", "Vencimiento", "Días", "Estado");
            for (BatchTrafficLightResponse b : d.batches()) {
                writeRow(batchSheet.createRow(r++), null,
                        b.batchCode(), b.productName(), b.expirationDate(), b.daysToExpire(), b.fefoStatus());
            }
            for (int i = 0; i < 5; i++) batchSheet.autoSizeColumn(i);

            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo generar el Excel", e);
        }
    }

    private void writeRow(Row row, CellStyle style, Object... values) {
        for (int i = 0; i < values.length; i++) {
            Cell cell = row.createCell(i);
            Object v = values[i];
            if (v == null) {
                cell.setCellValue("-");
            } else if (v instanceof java.math.BigDecimal bd) {
                cell.setCellValue(bd.doubleValue());
            } else if (v instanceof Number n) {
                cell.setCellValue(n.doubleValue());
            } else {
                cell.setCellValue(v.toString());
            }
            if (style != null) cell.setCellStyle(style);
        }
    }
}
