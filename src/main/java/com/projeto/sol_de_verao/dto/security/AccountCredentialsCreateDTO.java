package com.projeto.sol_de_verao.dto.security;

import java.util.Objects;

public class AccountCredentialsCreateDTO {

    private String username;
    private String password;
    private Long employee;

    public AccountCredentialsCreateDTO() {
    }

    public AccountCredentialsCreateDTO(String username, String password, Long employee) {
        this.username = username;
        this.password = password;
        this.employee = employee;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Long getEmployee() {
        return employee;
    }

    public void setEmployee(Long employee) {
        this.employee = employee;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof AccountCredentialsCreateDTO that)) return false;
        return Objects.equals(username, that.username) && Objects.equals(password, that.password) && Objects.equals(employee, that.employee);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username, password, employee);
    }
}
