package com.example.BankManagementSystem.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "account_number_sequence")
public class AccountNumberSequence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}