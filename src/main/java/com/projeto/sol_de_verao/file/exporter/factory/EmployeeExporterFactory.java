package com.projeto.sol_de_verao.file.exporter.factory;

import com.projeto.sol_de_verao.dto.EmployeeDTO;
import com.projeto.sol_de_verao.dto.ProductDTO;
import com.projeto.sol_de_verao.file.MediaTypes;
import com.projeto.sol_de_verao.file.exporter.contract.Exporter;
import com.projeto.sol_de_verao.file.exporter.impl.csv.EmployeeCsvExporter;
import com.projeto.sol_de_verao.file.exporter.impl.csv.ProductCsvExporter;
import com.projeto.sol_de_verao.file.exporter.impl.xlsx.EmployeeXlsxExporter;
import com.projeto.sol_de_verao.file.exporter.impl.xlsx.ProductXlsxExporter;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class EmployeeExporterFactory {

    @Autowired
    private ApplicationContext applicationContext;

    public Exporter<EmployeeDTO> getExporter(String acceptHeader) throws BadRequestException {
        if (acceptHeader.equals(MediaTypes.APPLICATION_XLSX_VALUE)) {
            return applicationContext.getBean(EmployeeXlsxExporter.class);
        } else if(acceptHeader.equals(MediaTypes.APPLICATION_CSV_VALUE)) {
            return applicationContext.getBean(EmployeeCsvExporter.class);
        } else {
            throw new BadRequestException("Invalid File Format!");
        }
    }
}
