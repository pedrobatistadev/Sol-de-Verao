package com.projeto.sol_de_verao.file.exporter.contract;

import net.sf.jasperreports.engine.JRException;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.util.List;

public interface Exporter<T> {

    Resource export(List<T> data) throws IOException;

    Resource exportSingle(T data) throws IOException, JRException;
}
