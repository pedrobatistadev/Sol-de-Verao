package com.projeto.sol_de_verao.file.importer.factory;

import com.projeto.sol_de_verao.dto.ProductDTO;
import com.projeto.sol_de_verao.file.importer.contract.Importer;
import com.projeto.sol_de_verao.file.importer.impl.csv.ProductCsvImporter;
import com.projeto.sol_de_verao.file.importer.impl.xlsx.ProductXlsxImporter;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class ProductImporterFactory {

    @Autowired
    private ApplicationContext applicationContext;

    public Importer<ProductDTO> getImporter(String fileName) throws BadRequestException {
        if(fileName.endsWith(".xlsx")) {
            return applicationContext.getBean(ProductXlsxImporter.class);
        } else if(fileName.endsWith(".csv")) {
            return applicationContext.getBean(ProductCsvImporter.class);
        } else {
            throw new BadRequestException("Invalid File Format!");
        }
    }
}
