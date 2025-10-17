package com.lloyds.account.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @Column(name = "account_product", nullable = false, length = 50)
    private String accountProduct;

    @Column(name = "joint_holder")
    private String jointHolder;

    private Double interestRate;

    private Double interestAccrued;

    @Column(name = "reward_points")
    private Integer rewardPoints;

    @ManyToOne
    @JoinColumn(name = "account_type_id", nullable = false)
    @JsonBackReference
    private AccountType accountType;

    @Column(nullable = false, unique = true)
    private String accountNumber;

    @Column(nullable = false)
    private double balance;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createDate;

    @Column(nullable = false, updatable = true)
    private LocalDateTime updateDate;

    @Column(nullable = false)
    private Boolean isDeleted = false;

    private String maturityDate;

    private Integer depositTerm;

}
