package util;

import model.StockTransaction;
import model.TransactionDetail;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Exports a stock transaction as a printable A4 PDF document. */
public final class TransactionPdfExporter {
    private static final float LEFT = 38;
    private static final float RIGHT = 557;
    private static final float BOTTOM = 135;
    private static final float ROW_HEIGHT = 23;
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DecimalFormat NUMBER = new DecimalFormat("#,##0.##",
            DecimalFormatSymbols.getInstance(Locale.GERMANY));

    private TransactionPdfExporter() {
    }

    public static void export(StockTransaction transaction, Path destination) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDFont regular = loadFont(document, false);
            PDFont bold = loadFont(document, true);
            Page page = new Page(document, transaction, regular, bold);
            BigDecimal total = BigDecimal.ZERO;
            List<TransactionDetail> details = transaction.details() == null ? List.of() : transaction.details();
            int lineNo = 0;
            for (TransactionDetail detail : details) {
                BigDecimal amount = detail.unitPrice().multiply(BigDecimal.valueOf(detail.quantity()));
                total = total.add(amount);
                if (page.y < BOTTOM + ROW_HEIGHT) {
                    page.close();
                    page = new Page(document, transaction, regular, bold);
                }
                page.drawDetail(++lineNo, detail, amount);
            }
            if (page.y < BOTTOM + 65) {
                page.close();
                page = new Page(document, transaction, regular, bold);
            }
            page.drawTotal(total);
            page.drawSignatures();
            document.save(destination.toFile());
        }
    }

    private static PDFont loadFont(PDDocument document, boolean bold) throws IOException {
        String[] candidates = bold
                ? new String[]{"C:/Windows/Fonts/arialbd.ttf", "C:/Windows/Fonts/segoeuib.ttf"}
                : new String[]{"C:/Windows/Fonts/arial.ttf", "C:/Windows/Fonts/segoeui.ttf"};
        for (String candidate : candidates) {
            java.io.File file = new java.io.File(candidate);
            if (file.isFile()) return PDType0Font.load(document, file);
        }
        throw new IOException("Không tìm thấy phông chữ Arial/Segoe UI để xuất tiếng Việt. "
                + "Hãy cài một trong các phông chữ này rồi thử lại.");
    }

    private static String amount(BigDecimal value) {
        return NUMBER.format(value);
    }

    private static String safe(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private static final class Page {
        private final PDPageContentStream stream;
        private final StockTransaction transaction;
        private final PDFont regular;
        private final PDFont bold;
        private float y;

        private Page(PDDocument document, StockTransaction transaction, PDFont regular, PDFont bold)
                throws IOException {
            this.transaction = transaction;
            this.regular = regular;
            this.bold = bold;
            PDPage pdfPage = new PDPage(PDRectangle.A4);
            document.addPage(pdfPage);
            stream = new PDPageContentStream(document, pdfPage);
            drawHeader();
        }

        private void drawHeader() throws IOException {
            text("PHIẾU " + StockTransaction.typeLabel(transaction.type()).toUpperCase(Locale.ROOT),
                    LEFT, 804, 17, bold);
            text("Mã phiếu: " + safe(transaction.code()), LEFT, 777, 11, bold);
            text("Ngày lập: " + (transaction.date() == null ? "-" : transaction.date().format(DATE_TIME)),
                    335, 777, 10, regular);
            text("Kho: " + safe(transaction.warehouseName()), LEFT, 758, 10, regular);
            String party = transaction.supplierName() != null ? "Nhà cung cấp: " + transaction.supplierName()
                    : "Người nhận: " + safe(transaction.recipientName());
            text(party, LEFT, 741, 10, regular);
            text("Trạng thái: " + StockTransaction.statusLabel(transaction.status()), 335, 741, 10, regular);
            if (transaction.note() != null && !transaction.note().isBlank()) {
                text("Ghi chú: " + transaction.note(), LEFT, 724, 9, regular);
            }
            float headerY = 690;
            float[] x = {LEFT, 60, 135, 285, 325, 365, 435, 500};
            String[] labels = {"STT", "Mã hàng", "Tên hàng", "ĐVT", "Số lượng", "Đơn giá", "Thành tiền", "Ghi chú"};
            line(LEFT, headerY + 11, RIGHT, headerY + 11);
            for (int i = 0; i < labels.length; i++) text(labels[i], x[i] + 2, headerY, 8, bold);
            line(LEFT, headerY - 7, RIGHT, headerY - 7);
            y = headerY - 25;
        }

        private void drawDetail(int lineNo, TransactionDetail detail, BigDecimal amount) throws IOException {
            float[] x = {LEFT, 60, 135, 285, 325, 365, 435, 500};
            float[] widths = {20, 73, 148, 38, 38, 68, 63, 55};
            String[] values = {Integer.toString(lineNo), safe(detail.sku()),
                    safe(detail.productName()), safe(detail.unit()), Integer.toString(detail.quantity()),
                    amount(detail.unitPrice()), amount(amount), safe(detail.lineNote())};
            for (int i = 0; i < values.length; i++) {
                text(fit(values[i], regular, 8, widths[i]), x[i] + 2, y, 8, regular);
            }
            line(LEFT, y - 6, RIGHT, y - 6);
            y -= ROW_HEIGHT;
        }

        private void drawTotal(BigDecimal total) throws IOException {
            text("Tổng tiền: " + amount(total), 418, y - 1, 10, bold);
            y -= 50;
        }

        private void drawSignatures() throws IOException {
            float left = LEFT;
            float width = (RIGHT - LEFT) / 3;
            String[] labels = {"Người lập phiếu", "Thủ kho", "Người giao / nhận"};
            for (int i = 0; i < labels.length; i++) {
                String label = labels[i];
                float textWidth = bold.getStringWidth(label) / 1000 * 9;
                text(label, left + i * width + (width - textWidth) / 2, y, 9, bold);
                String hint = "(Ký, ghi rõ họ tên)";
                float hintWidth = regular.getStringWidth(hint) / 1000 * 8;
                text(hint, left + i * width + (width - hintWidth) / 2, y - 15, 8, regular);
            }
            close();
        }

        private void close() throws IOException {
            stream.close();
        }

        private void text(String value, float x, float baseline, float size, PDFont font) throws IOException {
            stream.beginText();
            stream.setFont(font, size);
            stream.newLineAtOffset(x, baseline);
            stream.showText(value);
            stream.endText();
        }

        private void line(float x1, float y1, float x2, float y2) throws IOException {
            stream.moveTo(x1, y1);
            stream.lineTo(x2, y2);
            stream.stroke();
        }
    }

    private static String fit(String value, PDFont font, float size, float maxWidth) throws IOException {
        String result = value;
        while (!result.isEmpty() && font.getStringWidth(result) / 1000 * size > maxWidth) {
            result = result.substring(0, result.length() - 1);
        }
        if (!result.equals(value) && result.length() > 2) result = result.substring(0, result.length() - 2) + "…";
        return result;
    }
}
