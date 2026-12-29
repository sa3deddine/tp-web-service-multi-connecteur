package ma.formations.multiconnector.dtos;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public final class BankDtos {
    private BankDtos() {}
    public static class CustomerDto {
        public Long id; public String username, identityRef, firstname, lastname;
        public CustomerDto() {}
    }
    public static class UserDto {
        public String username, firstname, lastname;
        public UserDto() {}
    }
    public static class BankAccountDto {
        public Long id; public String rib, createdAt, accountStatus; public BigDecimal amount;
        public CustomerDto customer;
        public BankAccountDto() {}
    }
    public static class TransactionDto {
        public String createdAt, transactionType; public BigDecimal amount;
        public BankAccountDto bankAccount; public UserDto user;
        public TransactionDto() {}
    }
    public static class AddCustomerRequest {
        @NotBlank public String username;
        @NotBlank public String identityRef;
        @NotBlank public String firstname;
        @NotBlank public String lastname;
        public AddCustomerRequest() {}
        public AddCustomerRequest(String u,String i,String f,String l){username=u;identityRef=i;firstname=f;lastname=l;}
    }
    public static class UpdateCustomerRequest {
        @NotBlank public String username;
        @NotBlank public String firstname;
        @NotBlank public String lastname;
        public UpdateCustomerRequest() {}
        public UpdateCustomerRequest(String u,String f,String l){username=u;firstname=f;lastname=l;}
    }
    public static class AddBankAccountRequest {
        @NotBlank public String rib;
        @NotNull @DecimalMin("0.00") @Digits(integer=17,fraction=2) public BigDecimal amount;
        @NotBlank public String customerIdentityRef;
        public AddBankAccountRequest() {}
        public AddBankAccountRequest(String r,BigDecimal a,String c){rib=r;amount=a;customerIdentityRef=c;}
    }
    public static class AddWirerTransferRequest {
        @NotBlank public String ribFrom;
        @NotBlank public String ribTo;
        @NotNull @DecimalMin("0.01") @Digits(integer=17,fraction=2) public BigDecimal amount;
        @NotBlank public String username;
        public AddWirerTransferRequest() {}
        public AddWirerTransferRequest(String f,String t,BigDecimal a,String u){ribFrom=f;ribTo=t;amount=a;username=u;}
    }
    public static class GetTransactionListRequest {
        @NotBlank public String rib; public String dateFrom,dateTo;
        public GetTransactionListRequest() {}
        public GetTransactionListRequest(String r,String f,String t){rib=r;dateFrom=f;dateTo=t;}
    }
    public static class CustomerResponse {
        public String message; public CustomerDto customer;
        public CustomerResponse() {}
        public CustomerResponse(String m,CustomerDto c){message=m;customer=c;}
    }
    public static class BankAccountResponse {
        public String message; public BankAccountDto bankAccount;
        public BankAccountResponse() {}
        public BankAccountResponse(String m,BankAccountDto a){message=m;bankAccount=a;}
    }
    public static class TransferResponse {
        public String message; public TransactionDto transactionFrom,transactionTo;
        public TransferResponse() {}
        public TransferResponse(String m,TransactionDto f,TransactionDto t){message=m;transactionFrom=f;transactionTo=t;}
    }
}
