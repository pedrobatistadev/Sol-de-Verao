package com.projeto.sol_de_verao.repository;

import com.projeto.sol_de_verao.dto.CustomerSalesDTO;
import com.projeto.sol_de_verao.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Customer as c SET c.enabled = false WHERE c.id = :id")
    void disable(@Param("id") Long id);

    @Query("SELECT new com.projeto.sol_de_verao.dto.CustomerSalesDTO(sl.id," +
            " ep.name," +
            " sl.paymentMethod," +
            " sum(ps.totalValue) as total_value," +
            " sl.numberOfInstallment," +
            " sl.creationDate)" +
            " FROM Sale as sl" +
            " INNER JOIN Employee as ep ON ep.id = sl.employee.id" +
            " INNER JOIN ProductSale as ps ON sl.id = ps.sale.id" +
            " INNER JOIN Customer as ct ON ct.id = sl.customer.id" +
            " WHERE sl.customer.id = :id" +
            " GROUP BY sl.id")
    List<CustomerSalesDTO> customerSales(@Param("id") Long id);
}
