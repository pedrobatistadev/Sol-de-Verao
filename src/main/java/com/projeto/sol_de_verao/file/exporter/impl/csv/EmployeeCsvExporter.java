package com.projeto.sol_de_verao.file.exporter.impl.csv;

import com.projeto.sol_de_verao.dto.EmployeeDTO;
import com.projeto.sol_de_verao.dto.ProductDTO;
import com.projeto.sol_de_verao.file.exporter.contract.Exporter;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class EmployeeCsvExporter implements Exporter<EmployeeDTO> {

    @Override
    public Resource export(List<EmployeeDTO> employees) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);

        CSVFormat csvFormat = CSVFormat.Builder.create()
                .setHeader("ID","Name","Enabled","Creation Date")
                .setSkipHeaderRecord(false)
                .build();

        try (CSVPrinter csvPrinter = new CSVPrinter(writer,csvFormat)) {
            for(EmployeeDTO employee : employees) {
                csvPrinter.printRecord(employee.getId(),
                        employee.getName(),
                        employee.getEnabled(),
                        employee.getCreationDate()
                );
            }
        }

        return new ByteArrayResource(outputStream.toByteArray());

    }
}
