package com.projeto.sol_de_verao.file.importer.impl;

import com.projeto.sol_de_verao.dto.CategoryDTO;
import com.projeto.sol_de_verao.dto.ProductDTO;
import com.projeto.sol_de_verao.file.importer.contract.ProductImporter;
import com.projeto.sol_de_verao.mapper.ObjectMapper;
import com.projeto.sol_de_verao.model.Category;
import com.projeto.sol_de_verao.repository.CategoryRepository;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class XlsxImporter implements ProductImporter {

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public List<ProductDTO> importFile(InputStream inputStream) throws IOException {

        try(XSSFWorkbook workbook = new XSSFWorkbook(inputStream)) {
            XSSFSheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();

            if(rowIterator.hasNext()) rowIterator.next();

            return parseRowsToProductDtoList(rowIterator);
        }
    }

    private List<ProductDTO> parseRowsToProductDtoList(Iterator<Row> rowIterator) {
        List<ProductDTO> products = new ArrayList<>();

        while(rowIterator.hasNext()) {
            Row row = rowIterator.next();
            if (isRowValid(row)) {
                products.add(parseRowsToProductDto(row));
            }
        }
        return products;
    }

    private ProductDTO parseRowsToProductDto(Row row) {
        ProductDTO product = new ProductDTO();
        product.setName(row.getCell(0).getStringCellValue());

        var category = categoryRepository.findByName(row.getCell(1).getStringCellValue());

        product.setCategory(ObjectMapper.parseObject(category.get(), CategoryDTO.class));
        product.setUnitPrice(row.getCell(2).getNumericCellValue());
        product.setQuantity(row.getCell(3).getColumnIndex());
        product.setEnabled(true);

        return product;
    }

    private boolean isRowValid(Row row) {
        return row.getCell(0) != null && row.getCell(0).getCellType() != CellType.BLANK;
    }
}
