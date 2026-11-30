package com.projeto.sol_de_verao.file.importer.factory;

import com.projeto.sol_de_verao.file.importer.contract.ProductImporter;
import com.projeto.sol_de_verao.file.importer.impl.XlsxImporter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

public class FileImporterFactory {

    @Autowired
    private ApplicationContext applicationContext;

    public ProductImporter getImporter(String fileName){
        if(fileName.endsWith(".xlsx")) {
            return applicationContext.getBean(XlsxImporter.class);
        }
        return null;
    }
}
