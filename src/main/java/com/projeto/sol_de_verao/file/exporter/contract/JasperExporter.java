package com.projeto.sol_de_verao.file.exporter.contract;

import net.sf.jasperreports.engine.JRException;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.util.List;

public interface JasperExporter<T> {

    Resource exportSingle(T data, List<?> dataSubReport) throws IOException, JRException;

    Resource exportSingle(T data) throws IOException, JRException;
}
