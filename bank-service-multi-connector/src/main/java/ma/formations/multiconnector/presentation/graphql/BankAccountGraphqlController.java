package ma.formations.multiconnector.presentation.graphql;

import ma.formations.multiconnector.dtos.BankDtos.*;
import ma.formations.multiconnector.service.*;
import org.springframework.graphql.data.method.annotation.*;
import org.springframework.stereotype.Controller;
import java.util.*;
import java.math.BigDecimal;
@Controller
public class BankAccountGraphqlController {
    private final IBankAccountService service;
    public BankAccountGraphqlController(IBankAccountService s){service=s;}
    @QueryMapping public List<BankAccountDto> bankAccounts(){return service.getAllBankAccounts();}
    @QueryMapping public BankAccountDto bankAccountByRib(@Argument("rib") String r){return service.getBankAccountByRib(r);}
    @MutationMapping public BankAccountResponse addBankAccount(@Argument("dto") Map<String,Object> d){return service.saveBankAccount(new AddBankAccountRequest((String)d.get("rib"),new BigDecimal(d.get("amount").toString()),(String)d.get("customerIdentityRef")));}
}
