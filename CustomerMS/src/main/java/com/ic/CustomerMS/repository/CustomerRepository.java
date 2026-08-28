package com.ic.CustomerMS.repository;

import com.ic.CustomerMS.entity.Customer;
import com.ic.CustomerMS.enums.CustomerType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByDocumentNumber(String documentNumber);

    boolean existsByDocumentNumber(String documentNumber);

    boolean existsByEmail(String email);

    Optional<Customer> findByEmail(String email);

    List<Customer> findByCustomerType(CustomerType customerType);

    List<Customer> findByActiveTrue();
}
