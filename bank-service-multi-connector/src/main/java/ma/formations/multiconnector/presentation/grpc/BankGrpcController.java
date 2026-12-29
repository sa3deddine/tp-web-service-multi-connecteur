package ma.formations.multiconnector.presentation.grpc;

import ma.formations.multiconnector.grpc.stub.Bank;
import ma.formations.multiconnector.grpc.stub.BankServiceGrpc;
import ma.formations.multiconnector.dtos.BankDtos.*;
import ma.formations.multiconnector.service.BankService;
import ma.formations.multiconnector.service.exception.BusinessException;
import java.math.BigDecimal;
import java.util.function.Supplier;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Component;
@Component
public class BankGrpcController extends BankServiceGrpc.BankServiceImplBase {
    private final BankService service;
    public BankGrpcController(BankService s){service=s;}
    private <T> void send(StreamObserver<T> o,Supplier<T> action){
        try{o.onNext(action.get());o.onCompleted();}
        catch(BusinessException|IllegalArgumentException e){o.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());}
        catch(Exception e){o.onError(Status.INTERNAL.withDescription("Erreur du service").asRuntimeException());}
    }
    private Bank.CustomerDTO customer(CustomerDto d){return Bank.CustomerDTO.newBuilder().setId(d.id).setUsername(d.username).setIdentityRef(d.identityRef).setFirstname(d.firstname).setLastname(d.lastname).build();}
    private Bank.BankAccountDto account(BankAccountDto d){return Bank.BankAccountDto.newBuilder().setId(d.id).setRib(d.rib).setAmount(d.amount.doubleValue()).setCreatedAt(d.createdAt).setAccountStatus(d.accountStatus).setCustomer(customer(d.customer)).build();}
    private Bank.UserDto user(UserDto d){return Bank.UserDto.newBuilder().setUsername(d.username).setFirstname(d.firstname).setLastname(d.lastname).build();}
    private Bank.TransactionDto transaction(TransactionDto d){return Bank.TransactionDto.newBuilder().setCreatedAt(d.createdAt).setTransactionType(d.transactionType).setAmount(d.amount.doubleValue()).setBankAccount(account(d.bankAccount)).setUser(user(d.user)).build();}
    @Override public void customers(Bank.CustomersRequest r,StreamObserver<Bank.CustomersResponse> o){send(o,()->Bank.CustomersResponse.newBuilder().addAllCustomers(service.getAllCustomers().stream().map(this::customer).toList()).build());}
    @Override public void customerByIdentity(Bank.CustomerByIdentityRequest r,StreamObserver<Bank.CustomerByIdentityResponse> o){send(o,()->Bank.CustomerByIdentityResponse.newBuilder().setCustomer(customer(service.getCustomByIdentity(r.getIdentityRef()))).build());}
    @Override public void createCustomer(Bank.CreateCustomerRequest r,StreamObserver<Bank.CreateCustomerResponse> o){send(o,()->{var d=service.createCustomer(new AddCustomerRequest(r.getUsername(),r.getIdentityRef(),r.getFirstname(),r.getLastname()));return Bank.CreateCustomerResponse.newBuilder().setMessage(d.message).setCustomer(customer(d.customer)).build();});}
    @Override public void updateCustomer(Bank.UpdateCustomerRequest r,StreamObserver<Bank.UpdateCustomerResponse> o){send(o,()->{var x=r.getUpdatedCustomer();var d=service.updateCustomer(r.getIdentityRef(),new UpdateCustomerRequest(x.getUsername(),x.getFirstname(),x.getLastname()));return Bank.UpdateCustomerResponse.newBuilder().setMessage(d.message).setCustomer(customer(d.customer)).build();});}
    @Override public void deleteCustomer(Bank.DeleteCustomerRequest r,StreamObserver<Bank.DeleteCustomerResponse> o){send(o,()->Bank.DeleteCustomerResponse.newBuilder().setMessage(service.deleteCustomerByIdentityRef(r.getIdentityRef())).build());}
    @Override public void bankAccounts(Bank.BankAccountsRequest r,StreamObserver<Bank.BankAccountsResponse> o){send(o,()->Bank.BankAccountsResponse.newBuilder().addAllBankAccount(service.getAllBankAccounts().stream().map(this::account).toList()).build());}
    @Override public void bankAccountByRib(Bank.BankAccountByRibRequest r,StreamObserver<Bank.BankAccountByRibResponse> o){send(o,()->Bank.BankAccountByRibResponse.newBuilder().setBankAccount(account(service.getBankAccountByRib(r.getRib()))).build());}
    @Override public void addBankAccount(Bank.AddBankAccountRequest r,StreamObserver<Bank.AddBankAccountResponse> o){send(o,()->{var d=service.saveBankAccount(new AddBankAccountRequest(r.getRib(),BigDecimal.valueOf(r.getAmount()),r.getCustomerIdentityRef()));return Bank.AddBankAccountResponse.newBuilder().setMessage(d.message).setBankAccount(account(d.bankAccount)).build();});}
    @Override public void addWirerTransfer(Bank.AddWirerTransferRequest r,StreamObserver<Bank.AddWirerTransferResponse> o){send(o,()->{var d=service.wiredTransfer(new AddWirerTransferRequest(r.getRibFrom(),r.getRibTo(),BigDecimal.valueOf(r.getAmount()),r.getUsername()));return Bank.AddWirerTransferResponse.newBuilder().setMessage(d.message).setTransactionFrom(transaction(d.transactionFrom)).setTransactionTo(transaction(d.transactionTo)).build();});}
    @Override public void getTransactions(Bank.GetTransactionsRequest r,StreamObserver<Bank.GetTransactionsResponse> o){send(o,()->Bank.GetTransactionsResponse.newBuilder().addAllTransaction(service.getTransactions(new GetTransactionListRequest(r.getRib(),r.getDateFrom(),r.getDateTo())).stream().map(this::transaction).toList()).build());}
}
