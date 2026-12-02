package com.projeto.sol_de_verao.file.importer.impl;

import com.projeto.sol_de_verao.dto.CategoryDTO;
import com.projeto.sol_de_verao.dto.InventoryDTO;
import com.projeto.sol_de_verao.dto.ProductDTO;
import com.projeto.sol_de_verao.file.importer.contract.ProductImporter;
import com.projeto.sol_de_verao.mapper.ObjectMapper;
import com.projeto.sol_de_verao.model.Category;
import com.projeto.sol_de_verao.repository.CategoryRepository;
import com.projeto.sol_de_verao.repository.InventoryRepository;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

@Component
public class XlsxImporter implements ProductImporter {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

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
        product.setUnitPrice(BigDecimal.valueOf(row.getCell(2).getNumericCellValue()));
        product.setQuantity((int)row.getCell(3).getNumericCellValue());

        var inventory = inventoryRepository.findByName(row.getCell(4).getStringCellValue());

        product.setInventory(ObjectMapper.parseObject(inventory.get(), InventoryDTO.class));
        product.setEnabled(true);
        product.setCreationDate(new Date());

        return product;
    }

    private boolean isRowValid(Row row) {
        return row.getCell(0) != null && row.getCell(0).getCellType() != CellType.BLANK;
    }
}
