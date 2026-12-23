package com.projeto.sol_de_verao.file.exporter.factory;

import com.projeto.sol_de_verao.dto.CustomerDTO;
import com.projeto.sol_de_verao.dto.ProductDTO;
import com.projeto.sol_de_verao.file.MediaTypes;
import com.projeto.sol_de_verao.file.exporter.contract.Exporter;
import com.projeto.sol_de_verao.file.exporter.impl.csv.CustomerCsvExporter;
import com.projeto.sol_de_verao.file.exporter.impl.csv.ProductCsvExporter;
import com.projeto.sol_de_verao.file.exporter.impl.xlsx.CustomerXlsxExporter;
import com.projeto.sol_de_verao.file.exporter.impl.xlsx.ProductXlsxExporter;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class CustomerExporterFactory {

    @Autowired
    private ApplicationContext applicationContext;

    public Exporter<CustomerDTO> getExporter(String acceptHeader) throws BadRequestException {
        if (acceptHeader.equals(MediaTypes.APPLICATION_XLSX_VALUE)) {
            return applicationContext.getBean(CustomerXlsxExporter.class);
        } else if(acceptHeader.equals(MediaTypes.APPLICATION_CSV_VALUE)) {
            return applicationContext.getBean(CustomerCsvExporter.class);
        } else {
            throw new BadRequestException("Invalid File Format!");
        }
    }
}
