package ma.formations.multiconnector.service;

import ma.formations.multiconnector.dao.*;
import ma.formations.multiconnector.entities.*;
import ma.formations.multiconnector.dtos.BankDtos.*;
import ma.formations.multiconnector.service.exception.BusinessException;
import jakarta.validation.Validator;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BankService implements ICustomerService,IBankAccountService,ITransactionService {
    private final CustomerRepository customers; private final UserRepository users;
    private final BankAccountRepository accounts; private final TransactionRepository transactions;
    private final Validator validator;
    public BankService(CustomerRepository c,UserRepository u,BankAccountRepository a,TransactionRepository t,Validator v){
        customers=c;users=u;accounts=a;transactions=t;validator=v;
    }
    private void validate(Object dto){
        if(dto==null) throw new BusinessException("Requête manquante");
        var errors=validator.validate(dto);
        if(!errors.isEmpty()) throw new BusinessException(errors.iterator().next().getPropertyPath()+": "+errors.iterator().next().getMessage());
    }
    private Customer customer(String i){return customers.findByIdentityRef(i).orElseThrow(()->new BusinessException("Client introuvable : "+i));}
    private BankAccount account(String r){return accounts.findByRib(r).orElseThrow(()->new BusinessException("Compte introuvable : "+r));}
    private CustomerDto dto(Customer c){CustomerDto d=new CustomerDto();d.id=c.id;d.identityRef=c.identityRef;d.username=c.username;d.firstname=c.firstname;d.lastname=c.lastname;return d;}
    private UserDto dto(User u){UserDto d=new UserDto();d.username=u.username;d.firstname=u.firstname;d.lastname=u.lastname;return d;}
    private BankAccountDto dto(BankAccount a){BankAccountDto d=new BankAccountDto();d.id=a.id;d.rib=a.rib;d.amount=a.amount;d.createdAt=a.createdAt.toString();d.accountStatus=a.accountStatus.name();d.customer=dto(a.customer);return d;}
    private TransactionDto dto(BankAccountTransaction t){TransactionDto d=new TransactionDto();d.createdAt=t.createdAt.toString();d.transactionType=t.transactionType.name();d.amount=t.amount;d.bankAccount=dto(t.bankAccount);d.user=dto(t.user);return d;}
    @Transactional(readOnly=true) public List<CustomerDto> getAllCustomers(){return customers.findAll().stream().map(this::dto).toList();}
    @Transactional(readOnly=true) public CustomerDto getCustomByIdentity(String i){return dto(customer(i));}
    public CustomerResponse createCustomer(AddCustomerRequest d){
        validate(d);
        if(customers.findByIdentityRef(d.identityRef).isPresent()) throw new BusinessException("Identité déjà utilisée");
        if(users.findByUsername(d.username).isPresent()) throw new BusinessException("Username déjà utilisé");
        Customer c=new Customer();c.identityRef=d.identityRef;c.username=d.username;c.firstname=d.firstname;c.lastname=d.lastname;
        return new CustomerResponse("Client créé",dto(customers.save(c)));
    }
    public CustomerResponse updateCustomer(String identity,UpdateCustomerRequest d){
        validate(d);Customer c=customer(identity);
        users.findByUsername(d.username).filter(u->!u.id.equals(c.id)).ifPresent(u->{throw new BusinessException("Username déjà utilisé");});
        c.username=d.username;c.firstname=d.firstname;c.lastname=d.lastname;
        return new CustomerResponse("Client modifié",dto(c));
    }
    public String deleteCustomerByIdentityRef(String identity){
        Customer c=customer(identity);
        if(accounts.existsByCustomer_Id(c.id)||transactions.existsByUser_Id(c.id)) throw new BusinessException("Client lié à un compte ou une transaction");
        customers.delete(c);return "Client supprimé : "+identity;
    }
    @Transactional(readOnly=true) public List<BankAccountDto> getAllBankAccounts(){return accounts.findAll().stream().map(this::dto).toList();}
    @Transactional(readOnly=true) public BankAccountDto getBankAccountByRib(String r){return dto(account(r));}
    public BankAccountResponse saveBankAccount(AddBankAccountRequest d){
        validate(d);
        if(accounts.findByRib(d.rib).isPresent()) throw new BusinessException("RIB déjà utilisé");
        BankAccount a=new BankAccount();a.rib=d.rib;a.amount=d.amount.setScale(2);a.createdAt=LocalDateTime.now();a.accountStatus=AccountStatus.OPENED;a.customer=customer(d.customerIdentityRef);
        return new BankAccountResponse("Compte créé",dto(accounts.save(a)));
    }
    private BankAccount locked(String rib){return accounts.lockByRib(rib).orElseThrow(()->new BusinessException("Compte introuvable : "+rib));}
    public TransferResponse wiredTransfer(AddWirerTransferRequest d){
        validate(d);
        if(d.ribFrom.equals(d.ribTo)) throw new BusinessException("Les comptes doivent être différents");
        String first=d.ribFrom.compareTo(d.ribTo)<0?d.ribFrom:d.ribTo;
        String second=first.equals(d.ribFrom)?d.ribTo:d.ribFrom;
        BankAccount a=locked(first), b=locked(second);
        BankAccount from=a.rib.equals(d.ribFrom)?a:b, to=from==a?b:a;
        if(from.accountStatus!=AccountStatus.OPENED||to.accountStatus!=AccountStatus.OPENED) throw new BusinessException("Compte fermé ou bloqué");
        if(from.amount.compareTo(d.amount)<=0) throw new BusinessException("Solde insuffisant");
        User user=users.findByUsername(d.username).orElseThrow(()->new BusinessException("Utilisateur introuvable"));
        from.amount=from.amount.subtract(d.amount);to.amount=to.amount.add(d.amount);
        var debit=transaction(from,user,d.amount,TransactionType.DEBIT);
        var credit=transaction(to,user,d.amount,TransactionType.CREDIT);
        return new TransferResponse("Virement effectué",dto(debit),dto(credit));
    }
    private BankAccountTransaction transaction(BankAccount a,User u,BigDecimal amount,TransactionType type){
        BankAccountTransaction t=new BankAccountTransaction();t.bankAccount=a;t.user=u;t.amount=amount;t.transactionType=type;t.createdAt=LocalDateTime.now();return transactions.save(t);
    }
    private LocalDateTime date(String s,boolean end){
        if(s==null||s.isBlank())return null;
        try {return s.length()==10?(end?LocalDate.parse(s).atTime(LocalTime.MAX):LocalDate.parse(s).atStartOfDay()):LocalDateTime.parse(s);}
        catch(java.time.format.DateTimeParseException e){throw new BusinessException("Date invalide : utiliser AAAA-MM-JJ ou ISO local");}
    }
    @Transactional(readOnly=true) public List<TransactionDto> getTransactions(GetTransactionListRequest d){
        validate(d);account(d.rib);
        LocalDateTime from=date(d.dateFrom,false),to=date(d.dateTo,true);
        if(from!=null&&to!=null&&from.isAfter(to))throw new BusinessException("Intervalle de dates invalide");
        return transactions.findByBankAccount_RibOrderByCreatedAtAsc(d.rib).stream().filter(t->(from==null||!t.createdAt.isBefore(from))&&(to==null||!t.createdAt.isAfter(to))).map(this::dto).toList();
    }
}
