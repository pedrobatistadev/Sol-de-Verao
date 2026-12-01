package com.projeto.sol_de_verao.services;

import com.projeto.sol_de_verao.controllers.InventoryController;
import com.projeto.sol_de_verao.controllers.ProductController;
import com.projeto.sol_de_verao.dto.EmployeeDTO;
import com.projeto.sol_de_verao.dto.InventoryDTO;
import com.projeto.sol_de_verao.dto.ProductDTO;
import com.projeto.sol_de_verao.dto.createDTO.InventoryCreateDTO;
import com.projeto.sol_de_verao.dto.createDTO.ProductCreateDTO;
import com.projeto.sol_de_verao.exception.DatabaseIntegrationException;
import com.projeto.sol_de_verao.exception.FileStorageException;
import com.projeto.sol_de_verao.file.exporter.contract.ProductExporter;
import com.projeto.sol_de_verao.file.exporter.factory.FileExporterFactory;
import com.projeto.sol_de_verao.file.importer.contract.ProductImporter;
import com.projeto.sol_de_verao.file.importer.factory.FileImporterFactory;
import com.projeto.sol_de_verao.mapper.ObjectMapper;
import com.projeto.sol_de_verao.model.*;
import com.projeto.sol_de_verao.model.enums.Actions;
import com.projeto.sol_de_verao.repository.CategoryRepository;
import com.projeto.sol_de_verao.repository.InventoryRepository;
import com.projeto.sol_de_verao.repository.ProductLogRepository;
import com.projeto.sol_de_verao.repository.ProductRepository;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.apache.coyote.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Service
public class ProductService {

    Logger logger = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepository repository;

    @Autowired
    private CategoryRepository repositoryCategory;

    @Autowired
    private InventoryRepository repositoryInventory;

    @Autowired
    private ProductLogRepository repositoryLog;

    @Autowired
    private FileExporterFactory exporter;

    @Autowired
    private FileImporterFactory importer;

    @Autowired
    public PagedResourcesAssembler assembler;


    public ProductDTO create(ProductCreateDTO productCreateDTO) {

        logger.warn("Creating Product!");

        Category category = repositoryCategory.findByName(productCreateDTO.getCategory()).orElseThrow(() -> new EntityNotFoundException("Category Not Found"));
        Inventory inventory = repositoryInventory.findByName(productCreateDTO.getInventory()).orElseThrow(() -> new EntityNotFoundException("Inventory Not Found"));

        Product product = ObjectMapper.parseObject(productCreateDTO, Product.class);
        product.setCategory(category);
        product.setInventory(inventory);
        product.setEnabled(true);
        product.setCreationDate(new Date());

        Product saved = repository.save(product);

        repositoryLog.save(new Product_Log(saved, Actions.CREATE, saved.getName() + " successfully created !", new Date()));

        var result = ObjectMapper.parseObject(saved, ProductDTO.class);

        Hateoas(result);

        return result;

    }

    public ProductDTO update(Long id, ProductCreateDTO productCreateDTO) {

        logger.warn("Updating Product!");

        Product product = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("ID field not found"));

        Product oldProduct = new Product(product.getName(), product.getCategory(), product.getUnitPrice(),product.getQuantity(), product.getInventory());

        product.setName(productCreateDTO.getName());

        Category category = repositoryCategory.findByName(productCreateDTO.getCategory()).orElseThrow(() -> new EntityNotFoundException("Category Not Found"));
        product.setCategory(category);

        product.setUnitPrice(productCreateDTO.getUnitPrice());
        product.setQuantity(productCreateDTO.getQuantity());

        Inventory inventory = repositoryInventory.findByName(productCreateDTO.getInventory()).orElseThrow(() -> new EntityNotFoundException("Inventory Not Found"));
        product.setInventory(inventory);

        Product newProduct = new Product(product.getName(), product.getCategory(), product.getUnitPrice(),product.getQuantity(), product.getInventory());


        if (!oldProduct.getName().equals(newProduct.getName())) {
            repositoryLog.save(new Product_Log(product, Actions.UPDATE, "Name changed from " + oldProduct.getName() + " to " + newProduct.getName(), new Date()));
        }

        if (!oldProduct.getCategory().equals(newProduct.getCategory())) {
            repositoryLog.save(new Product_Log(product, Actions.UPDATE, "Category changed from " + oldProduct.getCategory().getDescription() + " to " + newProduct.getCategory().getDescription(), new Date()));
        }

        if (!oldProduct.getUnitPrice().equals(newProduct.getUnitPrice())) {
            repositoryLog.save(new Product_Log(product, Actions.UPDATE, "Unit Price changed from " + oldProduct.getUnitPrice() + " to " + newProduct.getUnitPrice(), new Date()));
        }

        if (!oldProduct.getQuantity().equals(newProduct.getQuantity())) {
            repositoryLog.save(new Product_Log(product, Actions.UPDATE, "Quantity changed from " + oldProduct.getQuantity() + " to " + newProduct.getQuantity(), new Date()));
        }

        if (!oldProduct.getInventory().equals(newProduct.getInventory())) {
            repositoryLog.save(new Product_Log(product, Actions.UPDATE, "Inventory changed from " + oldProduct.getInventory().getDescription() + " to " + newProduct.getInventory().getDescription(), new Date()));
        }

        var result = ObjectMapper.parseObject(repository.save(product), ProductDTO.class);

        Hateoas(result);

        return result;
    }

    public Resource exportFile(Pageable page, String acceptHeader) {
        logger.warn("Exporting Products!");

        var products = repository.findAll(page);
        var productsDTO = products.map((prod) -> ObjectMapper.parseObject(prod, ProductDTO.class)).getContent();

        try {
            ProductExporter exporter = this.exporter.getExporter(acceptHeader);
            return exporter.exportProduct(productsDTO);
        } catch (Exception e) {
            throw new RuntimeException("Error during file export!", e);
        }
    }

    public List<ProductDTO> massCreation(MultipartFile file) throws IOException {
        logger.warn("Importing Products from file!");

        if(file.isEmpty()) throw new BadRequestException("Please set a valid File!");

        try(InputStream inputStream = file.getInputStream()) {
             String filename = Optional.ofNullable(file.getOriginalFilename()).orElseThrow(() -> new BadRequestException("File name cannot be null"));
             ProductImporter importer = this.importer.getImporter(filename);

             List<Product> entities = importer.importFile(inputStream).stream()
                     .map((prod) -> repository.save(ObjectMapper.parseObject(prod, Product.class))).toList();

             return entities.stream().map((prod) -> {
                 ProductDTO dto = ObjectMapper.parseObject(prod, ProductDTO.class);
                 Hateoas(dto);
                 return dto;
             }).toList();
        } catch(Exception e) {
            throw new FileStorageException("Error processing the file!");
        }
    }

    @Transactional
    public ProductDTO disable(Long id) {

        logger.warn("Disabling Product!");

        repository.findById(id).orElseThrow(() -> new EntityNotFoundException("ID field not found"));

        repository.disable(id);

        Product product = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("ID field not found"));

        repositoryLog.save(new Product_Log(product,Actions.PATCH, "Disable product " + product.getName(),new Date()));

        var result = ObjectMapper.parseObject(product, ProductDTO.class);

        Hateoas(result);

        return result;
    }

    public ProductDTO findById(Long id) {

        logger.warn("Finding Product!");

        var result = ObjectMapper.parseObject(repository.findById(id).orElseThrow(() -> new EntityNotFoundException("ID field not found")), ProductDTO.class);

        Hateoas(result);

        return result;
    }

    public PagedModel<EntityModel<ProductDTO>> findAll(Pageable pageable) {

        logger.warn("Finding All Products!");

        Page<Product> products = repository.findAll(pageable);

        Page<ProductDTO> result = products.map((product) -> {
            var dto = ObjectMapper.parseObject(product, ProductDTO.class);
            Hateoas(dto);
            return dto;
        });

        return assembler.toModel(result);
    }

    public void delete(Long id) {

        logger.warn("Deleting Product!");

        Product product = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("ID field not found"));

        try {
            repository.delete(product);
        } catch(Exception e) {
            throw new DatabaseIntegrationException("This action is not possible because this product is currently in use.");
        }

        repositoryLog.save(new Product_Log(product,Actions.DELETE, "Product " + product.getName() + " delected successful", new Date()));
    }

    private void Hateoas(ProductDTO productDTO) {
        productDTO.add(linkTo(methodOn(ProductController.class).create(ObjectMapper.parseObject(productDTO, ProductCreateDTO.class)))
                .withRel("create").withType("POST"));
        productDTO.add(linkTo(methodOn(ProductController.class).update(productDTO.getId(),ObjectMapper.parseObject(productDTO, ProductCreateDTO.class)))
                .withRel("update").withType("PUT"));
        productDTO.add(linkTo(methodOn(ProductController.class))
                .withRel("disable").withType("PATCH"));
        productDTO.add(linkTo(methodOn(ProductController.class).findById(productDTO.getId()))
                .withSelfRel().withType(" GET"));
        productDTO.add(linkTo(methodOn(ProductController.class).findAll(0,12,"asc"))
                .withRel("findAll").withType("GET"));
        productDTO.add(linkTo(methodOn(ProductController.class).delete(productDTO.getId()))
                .withRel("delete").withType("DELETE"));
    }
}
