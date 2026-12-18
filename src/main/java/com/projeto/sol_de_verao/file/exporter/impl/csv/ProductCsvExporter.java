package com.projeto.sol_de_verao.file.exporter.impl.csv;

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
public class ProductCsvExporter implements Exporter<ProductDTO> {

    @Override
    public Resource export(List<ProductDTO> products) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);

        CSVFormat csvFormat = CSVFormat.Builder.create()
                .setHeader("ID","Name","Category","Unit Price","Quantity","Inventory","Enabled","Creation Date")
                .setSkipHeaderRecord(false)
                .build();

        try (CSVPrinter csvPrinter = new CSVPrinter(writer,csvFormat)) {
            for(ProductDTO product : products) {
                csvPrinter.printRecord(product.getId(),
                        product.getName(),
                        product.getCategory().getDescription(),
                        product.getUnitPrice(),
                        product.getQuantity(),
                        product.getInventory().getDescription(),
                        product.getEnabled(),
                        product.getCreationDate()
                );
            }
        }

        return new ByteArrayResource(outputStream.toByteArray());

    }

    @Override
    public Resource exportSingle(ProductDTO data) throws IOException {
        return null;
    }
}
