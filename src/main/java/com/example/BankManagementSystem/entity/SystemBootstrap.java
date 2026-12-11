
package com.example.BankManagementSystem.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "system_bootstrap")
public class SystemBootstrap {

    @Id
    private Long id;

    @Column(name = "bootstrap_completed", nullable = false)
    private boolean bootstrapCompleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean isBootstrapCompleted() {
        return bootstrapCompleted;
    }

    public void setBootstrapCompleted(boolean bootstrapCompleted) {
        this.bootstrapCompleted = bootstrapCompleted;
    }
}
