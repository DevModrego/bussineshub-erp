package com.bussineshub.erp.dto;

import com.bussineshub.erp.model.Customer;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para crear/actualizar cliente
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 200)
    private String name;

    @NotBlank(message = "El documento es obligatorio")
    @Size(max = 20)
    private String documentNumber;

    private Customer.DocumentType documentType = Customer.DocumentType.DNI;

    @Email(message = "Email inválido")
    private String email;

    @Size(max = 20)
    private String phone;

    @Size(max = 20)
    private String mobile;

    @Size(max = 500)
    private String address;

    @Size(max = 100)
    private String city;

    @Size(max = 10)
    private String postalCode;

    private String country = "España";

    private Customer.CustomerType customerType = Customer.CustomerType.INDIVIDUAL;

    @Size(max = 1000)
    private String notes;

    private Boolean active = true;
}