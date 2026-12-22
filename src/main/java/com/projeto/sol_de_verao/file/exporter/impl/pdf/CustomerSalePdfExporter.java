package com.projeto.sol_de_verao.file.exporter.impl.pdf;

import com.projeto.sol_de_verao.dto.CustomerDTO;
import com.projeto.sol_de_verao.file.exporter.contract.JasperExporter;
import com.projeto.sol_de_verao.model.enums.PaymentMethod;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Component
public class CustomerSalePdfExporter implements JasperExporter<CustomerDTO> {

    @Override
    public Resource exportSingle(CustomerDTO data, List<?> dataSubReport) throws IOException, JRException {
        InputStream mainTemplateStream = getClass().getResourceAsStream("/templates/customerSales.jrxml");
        if(mainTemplateStream == null) {
            throw new RuntimeException("Template file not found: /templates/customerSales.jrxml");
        }

        InputStream subReportStream = getClass().getResourceAsStream("/templates/sales.jrxml");
        if(subReportStream == null) {
            throw new RuntimeException("Template file not found: /templates/sales.jrxml");
        }

        JasperReport mainReport = JasperCompileManager.compileReport(mainTemplateStream);
        JasperReport subReport = JasperCompileManager.compileReport(subReportStream);

        JRBeanCollectionDataSource subReportDataSource = new JRBeanCollectionDataSource(dataSubReport);

        Map<String, Object> parameter = new HashMap<>();
        parameter.put("SUB_REPORT_DATA_SOURCE", subReportDataSource);
        parameter.put("SALE_SUB_REPORT", subReport);

        JRBeanCollectionDataSource mainDataSource = new JRBeanCollectionDataSource(Collections.singleton(data));

        JasperPrint jasperPrint = JasperFillManager.fillReport(mainReport, parameter, mainDataSource);
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);
            return new ByteArrayResource(outputStream.toByteArray());
        }
    }

    @Override
    public Resource exportSingle(CustomerDTO data) throws IOException, JRException {
        return null;
    }

}
