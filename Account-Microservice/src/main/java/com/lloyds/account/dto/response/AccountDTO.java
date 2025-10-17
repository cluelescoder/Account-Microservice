package com.lloyds.account.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.lloyds.account.entity.Account;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AccountDTO {
    private Long id;
    private Long customerId;
    private String accountProduct;
    private String accountNumber;
    private double balance;
    private String primaryHolder;
    private String jointHolder;
    private Double interestRate;
    private Double interestAccrued;
    private String accountType;
    private Integer rewardPoints;
    private String maturityDate;
    private Integer depositTerm;
    public AccountDTO(Account account, CustomerDTO customerDTO) {
        this.id = account.getId();
        this.accountProduct = account.getAccountProduct();
        this.accountNumber = account.getAccountNumber();
        this.primaryHolder = String.join(" ",
                customerDTO.getFirstName(),
                customerDTO.getLastName()).trim();
        this.jointHolder = account.getJointHolder();
        this.accountType = account.getAccountType().getTypeName();
        this.rewardPoints = account.getRewardPoints();
        this.balance = account.getBalance();
        this.customerId = account.getCustomerId();
        
        if ("Savings".equalsIgnoreCase(account.getAccountType().getTypeName())) {
            this.interestRate = account.getInterestRate();
            this.interestAccrued = account.getInterestAccrued();

        }
        else {
            if ("Fixed Deposit".equalsIgnoreCase(account.getAccountType().getTypeName())) {
                this.interestRate = account.getInterestRate();
                this.maturityDate = account.getMaturityDate();
                this.depositTerm = account.getDepositTerm();
            }
        }
    }
}
