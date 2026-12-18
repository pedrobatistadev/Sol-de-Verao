package com.projeto.sol_de_verao.file.exporter.impl.xlsx;

import com.projeto.sol_de_verao.dto.ProductDTO;
import com.projeto.sol_de_verao.file.exporter.contract.Exporter;
import net.sf.jasperreports.engine.JRException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

@Component
public class ProductXlsxExporter implements Exporter<ProductDTO> {

    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    @Override
    public Resource export(List<ProductDTO> products) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Products");

            Row headerRow = sheet.createRow(0);
            String[] header = {"ID","Name","Category","Unit Price","Quantity","Inventory","Enabled","Creation Date"};
            for (int i = 0; i < header.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(header[i]);
                cell.setCellStyle(createHeaderCellStyle(workbook));
            }

            int rowIndex = 1;
            for (ProductDTO product : products) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(product.getId());
                row.createCell(1).setCellValue(product.getName());
                row.createCell(2).setCellValue(product.getCategory().getDescription());
                row.createCell(3).setCellValue(product.getUnitPrice().doubleValue());
                row.createCell(4).setCellValue(product.getQuantity());
                row.createCell(5).setCellValue(product.getInventory().getDescription());
                row.createCell(6).setCellValue(product.getEnabled() != null && product.getEnabled() == true ? "Yes" : "No");
                row.createCell(7).setCellValue(sdf.format(product.getCreationDate()));
            }

            for (int i = 0; i < header.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);

            return new ByteArrayResource(outputStream.toByteArray());
        }
    }

    @Override
    public Resource exportSingle(ProductDTO data) throws IOException, JRException {
        return null;
    }

    private CellStyle createHeaderCellStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);

        return style;
    }
}
