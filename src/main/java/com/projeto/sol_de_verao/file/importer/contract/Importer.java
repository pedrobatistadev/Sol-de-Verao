package com.projeto.sol_de_verao.file.importer.contract;

import com.projeto.sol_de_verao.dto.ProductDTO;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public interface Importer<T> {

    List<T> importFile(InputStream inputStream) throws IOException;
}
