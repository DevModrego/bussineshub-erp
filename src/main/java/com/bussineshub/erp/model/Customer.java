package com.bussineshub.erp.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Entidad que representa un cliente
 */
@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String name;

    @NotBlank(message = "El documento es obligatorio")
    @Size(max = 20)
    @Column(unique = true, nullable = false, length = 20)
    private String documentNumber; // NIF/CIF/DNI

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType documentType = DocumentType.DNI;

    @Email(message = "Email inválido")
    @Column(length = 100)
    private String email;

    @Size(max = 20)
    @Column(length = 20)
    private String phone;

    @Size(max = 20)
    @Column(length = 20)
    private String mobile;

    @Column(length = 500)
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 10)
    private String postalCode;

    @Column(length = 100)
    private String country = "España";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CustomerType customerType = CustomerType.INDIVIDUAL;

    @Column(length = 1000)
    private String notes;

    @Column(nullable = false)
    private Boolean active = true;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Tipos de documento
     */
    public enum DocumentType {
        DNI,    // Documento Nacional de Identidad
        NIE,    // Número de Identidad de Extranjero
        CIF,    // Código de Identificación Fiscal (empresas)
        NIF,    // Número de Identificación Fiscal
        PASSPORT
    }

    /**
     * Tipos de cliente
     */
    public enum CustomerType {
        INDIVIDUAL,     // Persona física
        BUSINESS        // Empresa
    }
}