package com.projeto.sol_de_verao.file.importer.factory;

import com.projeto.sol_de_verao.file.importer.contract.ProductImporter;
import com.projeto.sol_de_verao.file.importer.impl.CsvImporter;
import com.projeto.sol_de_verao.file.importer.impl.XlsxImporter;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class FileImporterFactory {

    @Autowired
    private ApplicationContext applicationContext;

    public ProductImporter getImporter(String fileName) throws BadRequestException {
        if(fileName.endsWith(".xlsx")) {
            return applicationContext.getBean(XlsxImporter.class);
        } else if(fileName.endsWith(".csv")) {
            return applicationContext.getBean(CsvImporter.class);
        } else {
            throw new BadRequestException("Invalid File Format!");
        }
    }
}
