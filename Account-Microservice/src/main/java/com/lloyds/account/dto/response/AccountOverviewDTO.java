package com.lloyds.account.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.lloyds.account.entity.Account;
import com.lloyds.account.entity.CreditCardAccount;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AccountOverviewDTO {
    private String accountNumber;
    private Double balance;
    private Double availableCreditLimit;
    private String accountType;
    private Long id;

    public AccountOverviewDTO(Account account){
        this.accountNumber = account.getAccountNumber();
        this.balance = account.getBalance();
        this.accountType = account.getAccountType().getTypeName();
        this.id=account.getId();
    }

    public AccountOverviewDTO(Account account, CreditCardAccount creditCardAccount){
        this.accountNumber = account.getAccountNumber();
        this.balance=creditCardAccount.getAvailableCreditLimit();
        this.accountType = account.getAccountType().getTypeName();
        this.id=account.getId();
    }

}
