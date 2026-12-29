package ma.formations.multiconnector.presentation.soap;

import jakarta.jws.*;
import ma.formations.multiconnector.dtos.BankDtos.*;
import ma.formations.multiconnector.service.BankService;
import java.util.List;
import org.springframework.stereotype.Component;
@Component
@WebService(serviceName="BankWS",targetNamespace="http://soap.multiconnector.formations.ma/")
public class BankSoapController {
    private final BankService service;
    public BankSoapController(BankService s){service=s;}
    @WebMethod @WebResult(name="Customer") public List<CustomerDto> customers(){return service.getAllCustomers();}
    @WebMethod @WebResult(name="Customer") public CustomerDto customerByIdentity(@WebParam(name="identity") String i){return service.getCustomByIdentity(i);}
    @WebMethod @WebResult(name="Customer") public CustomerResponse createCustomer(@WebParam(name="Customer") AddCustomerRequest d){return service.createCustomer(d);}
    @WebMethod @WebResult(name="Customer") public CustomerResponse changeCustomer(@WebParam(name="identityRef") String i,@WebParam(name="dto") UpdateCustomerRequest d){return service.updateCustomer(i,d);}
    @WebMethod public String deleteCustomer(@WebParam(name="identityRef") String i){return service.deleteCustomerByIdentityRef(i);}
    @WebMethod @WebResult(name="BankAccount") public List<BankAccountDto> bankAccounts(){return service.getAllBankAccounts();}
    @WebMethod @WebResult(name="BankAccount") public BankAccountDto bankAccountByRib(@WebParam(name="rib") String r){return service.getBankAccountByRib(r);}
    @WebMethod @WebResult(name="BankAccount") public BankAccountResponse createBankAccount(@WebParam(name="bankAccountRequest") AddBankAccountRequest d){return service.saveBankAccount(d);}
    @WebMethod @WebResult(name="Transaction") public TransferResponse createWirerTransfer(@WebParam(name="wirerTransferRequest") AddWirerTransferRequest d){return service.wiredTransfer(d);}
    @WebMethod @WebResult(name="Transaction") public List<TransactionDto> getTransactions(@WebParam(name="dto") GetTransactionListRequest d){return service.getTransactions(d);}
}
