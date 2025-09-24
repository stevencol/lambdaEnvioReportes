package com.psv.dto;


import java.math.BigDecimal;
import java.util.List;

public class ReporteDto {
    private int totalPrestamos;
    private BigDecimal valorTotalPrestamos;
    private List<UserDto> users;

    public List<UserDto> getUsers() {
        return users;
    }

    public void setUsers(List<UserDto> users) {
        this.users = users;
    }

    public int getTotalPrestamos() {
        return totalPrestamos;
    }

    public void setTotalPrestamos(int totalPrestamos) {
        this.totalPrestamos = totalPrestamos;
    }

    public BigDecimal getValorTotalPrestamos() {
        return valorTotalPrestamos;
    }

    public void setValorTotalPrestamos(BigDecimal valorTotalPrestamos) {
        this.valorTotalPrestamos = valorTotalPrestamos;
    }
}
