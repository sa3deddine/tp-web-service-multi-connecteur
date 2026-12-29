package ma.formations.multiconnector.presentation.rest;

import ma.formations.multiconnector.dtos.BankDtos.*;
import ma.formations.multiconnector.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.util.List;
@RestController
@RequestMapping("/api/rest/bank")
@CrossOrigin("http://localhost:3000")
public class BankAccountRestController {
    private final IBankAccountService service;
    public BankAccountRestController(IBankAccountService s){service=s;}
    @GetMapping("/all") public List<BankAccountDto> bankAccounts(){return service.getAllBankAccounts();}
    @GetMapping public BankAccountDto bankAccountByRib(@RequestParam("rib") String r){return service.getBankAccountByRib(r);}
    @PostMapping("/create") @ResponseStatus(HttpStatus.CREATED) public BankAccountResponse addBankAccount(@Valid @RequestBody AddBankAccountRequest d){return service.saveBankAccount(d);}
}
