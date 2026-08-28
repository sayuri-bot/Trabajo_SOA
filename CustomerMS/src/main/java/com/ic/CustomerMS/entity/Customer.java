package com.ic.CustomerMS.entity;

import com.ic.CustomerMS.enums.CustomerType;
import com.ic.CustomerMS.enums.DocumentType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DocumentType documentType;

    @Column(nullable = false, unique = true, length = 15)
    private String documentNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CustomerType customerType;

    // Solo para persona natural
    @Column(length = 100)
    private String firstName;

    @Column(length = 100)
    private String lastName;

    // Solo para persona jurídica
    @Column(length = 200)
    private String companyName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(length = 15)
    private String phone;

    @Column(nullable = false, length = 300)
    private String deliveryAddress;

    @Column(nullable = false)
    private Boolean active;
}
