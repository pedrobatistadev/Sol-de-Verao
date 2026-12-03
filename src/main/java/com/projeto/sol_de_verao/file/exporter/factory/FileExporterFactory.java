package com.projeto.sol_de_verao.file.exporter.factory;

import com.projeto.sol_de_verao.file.MediaTypes;
import com.projeto.sol_de_verao.file.exporter.contract.ProductExporter;
import com.projeto.sol_de_verao.file.exporter.impl.CsvExporter;
import com.projeto.sol_de_verao.file.exporter.impl.XlsxExporter;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class FileExporterFactory {

    @Autowired
    private ApplicationContext applicationContext;

    public ProductExporter getExporter(String acceptHeader) throws BadRequestException {
        if (acceptHeader.equals(MediaTypes.APPLICATION_XLSX_VALUE)) {
            return applicationContext.getBean(XlsxExporter.class);
        } else if(acceptHeader.equals(MediaTypes.APPLICATION_CSV_VALUE)) {
            return applicationContext.getBean(CsvExporter.class);
        } else {
            throw new BadRequestException("Invalid File Format!");
        }
    }
}
