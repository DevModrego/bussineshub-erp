package com.bussineshub.erp.service;

import com.bussineshub.erp.dto.CustomerDTO;
import com.bussineshub.erp.dto.CustomerRequest;
import com.bussineshub.erp.model.Customer;
import com.bussineshub.erp.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de lógica de negocio para Clientes
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);
    private final CustomerRepository customerRepository;

    /**
     * Crea un nuevo cliente
     */
    public CustomerDTO createCustomer(CustomerRequest request) {
        log.info("Creando cliente: {}", request.getName());

        // Validar que el documento no exista
        if (customerRepository.existsByDocumentNumber(request.getDocumentNumber())) {
            throw new RuntimeException("Ya existe un cliente con el documento: " + request.getDocumentNumber());
        }

        Customer customer = new Customer();
        mapRequestToEntity(request, customer);

        customer = customerRepository.save(customer);
        log.info("Cliente creado exitosamente con ID: {}", customer.getId());
        return CustomerDTO.fromEntity(customer);
    }

    /**
     * Actualiza un cliente existente
     */
    public CustomerDTO updateCustomer(Long id, CustomerRequest request) {
        log.info("Actualizando cliente ID: {}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con id: " + id));

        // Validar documento único si cambió
        if (!customer.getDocumentNumber().equals(request.getDocumentNumber()) &&
                customerRepository.existsByDocumentNumber(request.getDocumentNumber())) {
            throw new RuntimeException("Ya existe un cliente con el documento: " + request.getDocumentNumber());
        }

        mapRequestToEntity(request, customer);
        customer = customerRepository.save(customer);
        log.info("Cliente actualizado exitosamente: {}", customer.getId());
        return CustomerDTO.fromEntity(customer);
    }

    /**
     * Obtiene un cliente por ID
     */
    @Transactional(readOnly = true)
    public CustomerDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con id: " + id));
        return CustomerDTO.fromEntity(customer);
    }

    /**
     * Obtiene un cliente por número de documento
     */
    @Transactional(readOnly = true)
    public CustomerDTO getCustomerByDocument(String documentNumber) {
        Customer customer = customerRepository.findByDocumentNumber(documentNumber)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con documento: " + documentNumber));
        return CustomerDTO.fromEntity(customer);
    }

    /**
     * Lista todos los clientes activos
     */
    @Transactional(readOnly = true)
    public List<CustomerDTO> getAllActiveCustomers() {
        return customerRepository.findByActiveTrue().stream()
                .map(CustomerDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Lista todos los clientes
     */
    @Transactional(readOnly = true)
    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(CustomerDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Busca clientes por nombre
     */
    @Transactional(readOnly = true)
    public List<CustomerDTO> searchCustomersByName(String name) {
        return customerRepository.findByNameContainingIgnoreCase(name).stream()
                .map(CustomerDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene clientes por tipo
     */
    @Transactional(readOnly = true)
    public List<CustomerDTO> getCustomersByType(Customer.CustomerType type) {
        return customerRepository.findByActiveTrueAndCustomerType(type).stream()
                .map(CustomerDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene clientes por ciudad
     */
    @Transactional(readOnly = true)
    public List<CustomerDTO> getCustomersByCity(String city) {
        return customerRepository.findByCity(city).stream()
                .map(CustomerDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene todas las ciudades únicas
     */
    @Transactional(readOnly = true)
    public List<String> getAllCities() {
        return customerRepository.findAllCities();
    }

    /**
     * Desactiva un cliente (soft delete)
     */
    public void deactivateCustomer(Long id) {
        log.info("Desactivando cliente ID: {}", id);
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con id: " + id));
        customer.setActive(false);
        customerRepository.save(customer);
        log.info("Cliente desactivado: {}", id);
    }

    /**
     * Elimina un cliente permanentemente
     */
    public void deleteCustomer(Long id) {
        log.info("Eliminando cliente permanentemente ID: {}", id);
        if (!customerRepository.existsById(id)) {
            throw new RuntimeException("Cliente no encontrado con id: " + id);
        }
        customerRepository.deleteById(id);
        log.info("Cliente eliminado: {}", id);
    }

    /**
     * Cuenta clientes activos
     */
    @Transactional(readOnly = true)
    public long countActiveCustomers() {
        return customerRepository.countByActiveTrue();
    }

    /**
     * Cuenta clientes por tipo
     */
    @Transactional(readOnly = true)
    public long countCustomersByType(Customer.CustomerType type) {
        return customerRepository.countByCustomerType(type);
    }

    /**
     * Mapea los datos del request a la entidad
     */
    private void mapRequestToEntity(CustomerRequest request, Customer customer) {
        customer.setName(request.getName());
        customer.setDocumentNumber(request.getDocumentNumber());
        customer.setDocumentType(request.getDocumentType());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setMobile(request.getMobile());
        customer.setAddress(request.getAddress());
        customer.setCity(request.getCity());
        customer.setPostalCode(request.getPostalCode());
        customer.setCountry(request.getCountry());
        customer.setCustomerType(request.getCustomerType());
        customer.setNotes(request.getNotes());
        customer.setActive(request.getActive());
    }
}