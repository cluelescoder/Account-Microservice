package com.lloyds.account.dto.response;

import com.lloyds.account.entity.Account;
import com.lloyds.account.entity.CreditCardAccount;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreditCardAccountDTO {
    private String accountNumber;
    private String accountHolderName;
    private Double totalCreditLimit;
    private Double amountSpent;
    private Double availableCreditLimit;
    private Double minimumAmountDue;
    private Date paymentDueDate;
    private Integer rewardPoints;
    private String creditCardNumber;
    private  Date billDate;
    private Long customerId;

    public CreditCardAccountDTO(Account account, CustomerDTO customerDTO, CreditCardAccount creditCardAccount){
        this.accountNumber=account.getAccountNumber();
        this.accountHolderName=String.join(" ",
                customerDTO.getFirstName(),
                customerDTO.getLastName()
        ).trim();
        this.totalCreditLimit=creditCardAccount.getTotalCreditLimit();
        this.amountSpent=creditCardAccount.getAmountSpent();
        this.availableCreditLimit=creditCardAccount.getAvailableCreditLimit();
        this.minimumAmountDue=creditCardAccount.getMinimumAmountDue();
        this.paymentDueDate=creditCardAccount.getPaymentDueDate();
        this.rewardPoints=creditCardAccount.getRewardPoints();
        this.creditCardNumber=creditCardAccount.getCreditCardNumber();
        this.billDate=creditCardAccount.getBillDate();
        this.customerId = account.getCustomerId();
    }
}

