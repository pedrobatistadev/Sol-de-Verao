package com.projeto.sol_de_verao.file.importer.impl.csv;

import com.projeto.sol_de_verao.dto.CategoryDTO;
import com.projeto.sol_de_verao.dto.InventoryDTO;
import com.projeto.sol_de_verao.dto.ProductDTO;
import com.projeto.sol_de_verao.file.importer.contract.Importer;
import com.projeto.sol_de_verao.mapper.ObjectMapper;
import com.projeto.sol_de_verao.repository.CategoryRepository;
import com.projeto.sol_de_verao.repository.InventoryRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class ProductCsvImporter implements Importer<ProductDTO> {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private InventoryRepository inventoryRepository;


    @Override
    public List<ProductDTO> importFile(InputStream inputStream) throws IOException {
        CSVFormat format = CSVFormat.Builder.create()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .build();

        Iterable<CSVRecord> record = format.parse(new InputStreamReader(inputStream));

        return parseRecordsToPersonDTOs(record);
    }

    private List<ProductDTO> parseRecordsToPersonDTOs(Iterable<CSVRecord> records) {
        List<ProductDTO> dto = new ArrayList<>();

        for(CSVRecord record : records) {
            ProductDTO product = new ProductDTO();
            product.setName(record.get("Name"));

            var category = ObjectMapper.parseObject(categoryRepository.findByName(record.get("Category")).get(), CategoryDTO.class);

            product.setCategory(category);
            product.setUnitPrice(new BigDecimal(record.get("Unit Price")));
            product.setQuantity(Integer.valueOf(record.get("Quantity")));

            var inventory = ObjectMapper.parseObject(inventoryRepository.findByName(record.get("Inventory")).get(), InventoryDTO.class);

            product.setInventory(inventory);
            product.setEnabled(true);
            product.setCreationDate(new Date());
            dto.add(product);
        }

        return dto;
    }
}
