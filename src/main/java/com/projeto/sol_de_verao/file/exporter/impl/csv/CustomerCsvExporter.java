package com.projeto.sol_de_verao.file.exporter.impl.csv;

import com.projeto.sol_de_verao.dto.CustomerDTO;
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
public class CustomerCsvExporter implements Exporter<CustomerDTO> {

    @Override
    public Resource export(List<CustomerDTO> customers) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);

        CSVFormat csvFormat = CSVFormat.Builder.create()
                .setHeader("ID","Name","Credit","Type","Enabled","Creation Date")
                .setSkipHeaderRecord(false)
                .build();

        try (CSVPrinter csvPrinter = new CSVPrinter(writer,csvFormat)) {
            for(CustomerDTO customer : customers) {
                csvPrinter.printRecord(customer.getId(),
                        customer.getName(),
                        customer.getCredit(),
                        customer.getType(),
                        customer.getEnabled(),
                        customer.getCreationDate()
                );
            }
        }

        return new ByteArrayResource(outputStream.toByteArray());

    }
}
