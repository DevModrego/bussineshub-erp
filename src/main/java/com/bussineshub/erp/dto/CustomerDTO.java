package com.bussineshub.erp.dto;

import com.bussineshub.erp.model.Customer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para mostrar información de cliente
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDTO {

    private Long id;
    private String name;
    private String documentNumber;
    private Customer.DocumentType documentType;
    private String email;
    private String phone;
    private String mobile;
    private String address;
    private String city;
    private String postalCode;
    private String country;
    private Customer.CustomerType customerType;
    private String notes;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Convierte una entidad Customer a CustomerDTO
     */
    public static CustomerDTO fromEntity(Customer customer) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setDocumentNumber(customer.getDocumentNumber());
        dto.setDocumentType(customer.getDocumentType());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        dto.setMobile(customer.getMobile());
        dto.setAddress(customer.getAddress());
        dto.setCity(customer.getCity());
        dto.setPostalCode(customer.getPostalCode());
        dto.setCountry(customer.getCountry());
        dto.setCustomerType(customer.getCustomerType());
        dto.setNotes(customer.getNotes());
        dto.setActive(customer.getActive());
        dto.setCreatedAt(customer.getCreatedAt());
        dto.setUpdatedAt(customer.getUpdatedAt());
        return dto;
    }
}