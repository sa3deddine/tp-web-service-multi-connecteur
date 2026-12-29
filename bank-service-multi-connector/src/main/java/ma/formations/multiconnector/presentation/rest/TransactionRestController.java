package ma.formations.multiconnector.presentation.rest;

import ma.formations.multiconnector.dtos.BankDtos.*;
import ma.formations.multiconnector.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.util.List;
@RestController
@RequestMapping("/api/rest/transaction")
@CrossOrigin("http://localhost:3000")
public class TransactionRestController {
    private final ITransactionService service;
    public TransactionRestController(ITransactionService s){service=s;}
    @PostMapping("/create") @ResponseStatus(HttpStatus.CREATED) public TransferResponse addWirerTransfer(@Valid @RequestBody AddWirerTransferRequest d){return service.wiredTransfer(d);}
    @GetMapping public List<TransactionDto> getTransactions(@RequestParam("rib") String r,@RequestParam(value="dateFrom",required=false) String f,@RequestParam(value="dateTo",required=false) String t){return service.getTransactions(new GetTransactionListRequest(r,f,t));}
}
