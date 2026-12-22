package com.projeto.sol_de_verao.file.exporter.factory;

import com.projeto.sol_de_verao.dto.CustomerDTO;
import com.projeto.sol_de_verao.dto.ProductDTO;
import com.projeto.sol_de_verao.file.MediaTypes;
import com.projeto.sol_de_verao.file.exporter.contract.Exporter;
import com.projeto.sol_de_verao.file.exporter.contract.JasperExporter;
import com.projeto.sol_de_verao.file.exporter.impl.csv.ProductCsvExporter;
import com.projeto.sol_de_verao.file.exporter.impl.pdf.CustomerSalePdfExporter;
import com.projeto.sol_de_verao.file.exporter.impl.xlsx.ProductXlsxExporter;
import net.sf.jasperreports.engine.JasperReport;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class CustomerSaleExporterFactory {

    @Autowired
    private ApplicationContext applicationContext;

    public JasperExporter<CustomerDTO> getExporter(String acceptHeader) throws BadRequestException {
        if (acceptHeader.equals(MediaTypes.APPLICATION_PDF_VALUE)) {
            return applicationContext.getBean(CustomerSalePdfExporter.class);
        } else {
            throw new BadRequestException("Invalid File Format!");
        }
    }
}
