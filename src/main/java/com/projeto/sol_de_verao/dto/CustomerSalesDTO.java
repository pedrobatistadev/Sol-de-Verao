package com.projeto.sol_de_verao.dto;

import com.projeto.sol_de_verao.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

public class CustomerSalesDTO {

    private Long id;
    private String name;
    private PaymentMethod paymentMethod;
    private BigDecimal totalValue;
    private Integer numberOfInstallment;
    private Date creationDate;

    public CustomerSalesDTO() {
    }

    public CustomerSalesDTO(Long id, String name, PaymentMethod paymentMethod, BigDecimal totalValue, Integer numberOfInstallment, Date creationDate) {
        this.id = id;
        this.name = name;
        this.paymentMethod = paymentMethod;
        this.totalValue = totalValue;
        this.numberOfInstallment = numberOfInstallment;
        this.creationDate = creationDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }

    public Integer getNumberOfInstallment() {
        return numberOfInstallment;
    }

    public void setNumberOfInstallment(Integer numberOfInstallment) {
        this.numberOfInstallment = numberOfInstallment;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof CustomerSalesDTO that)) return false;
        return Objects.equals(id, that.id) && Objects.equals(name, that.name) && Objects.equals(paymentMethod, that.paymentMethod) && Objects.equals(totalValue, that.totalValue) && Objects.equals(numberOfInstallment, that.numberOfInstallment) && Objects.equals(creationDate, that.creationDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, paymentMethod, totalValue, numberOfInstallment, creationDate);
    }
}
