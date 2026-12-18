package com.projeto.sol_de_verao.file.exporter.impl.pdf;

import com.projeto.sol_de_verao.dto.CustomerDTO;
import com.projeto.sol_de_verao.file.exporter.contract.Exporter;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomerSalePdfExporter implements Exporter<CustomerDTO> {

    @Override
    public Resource exportSingle(CustomerDTO data) throws IOException, JRException {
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

        JRBeanCollectionDataSource subReportDataSource = new JRBeanCollectionDataSource(null);

        Map<String, Object> parameter = new HashMap<>();
        parameter.put("SUB_REPORT_DATA_SOURCE", subReportDataSource);
        parameter.put("SALE_SUB_REPORT", subReport);

        JRBeanCollectionDataSource mainDataSource = new JRBeanCollectionDataSource(null);

        JasperPrint jasperPrint = JasperFillManager.fillReport(mainReport, parameter, mainDataSource);
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);
            return new ByteArrayResource(outputStream.toByteArray());
        }
    }

    @Override
    public Resource export(List<CustomerDTO> data) throws IOException {
        return null;
    }
}
