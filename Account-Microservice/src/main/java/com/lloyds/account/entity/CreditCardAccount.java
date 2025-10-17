package com.lloyds.account.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class CreditCardAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(nullable = false)
    private Double totalCreditLimit;

    @Column(nullable = false)
    private Double amountSpent;

    @Column(nullable = false)
    private Double availableCreditLimit;

    @Column(nullable = false)
    private Double minimumAmountDue;

    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private Date paymentDueDate;

    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private Date billDate;

    @Column(nullable = false)
    private Integer rewardPoints = 0;

    @Column(nullable = false)
    private String creditCardNumber;

}
