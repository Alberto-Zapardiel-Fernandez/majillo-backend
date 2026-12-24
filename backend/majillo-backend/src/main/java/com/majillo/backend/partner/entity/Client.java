package com.majillo.backend.partner.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Cliente de Majillo.
 */
@Entity
@Table(name = "clients")
public class Client {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "company_name", length = 200)
    private String companyName;

    @Column(name = "tax_identifier", length = 30)
    private String taxIdentifier;

    @Column(length = 50)
    private String phone;

    @Column(length = 320)
    private String email;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false)
    private boolean active = true;

    protected Client() {
    }

    /**
     * Crea un cliente activo.
     *
     * @param name nombre del cliente
     */
    public Client(String name) {
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getTaxIdentifier() {
        return taxIdentifier;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public String getNotes() {
        return notes;
    }

    public boolean isActive() {
        return active;
    }

    public void update(
        String name,
        String companyName,
        String taxIdentifier,
        String phone,
        String email,
        String address,
        String notes
    ) {
        this.name = name;
        this.companyName = companyName;
        this.taxIdentifier = taxIdentifier;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.notes = notes;
    }

    public void deactivate() {
        this.active = false;
    }
}
