package ma.formations.multiconnector.presentation.graphql;

import ma.formations.multiconnector.dtos.BankDtos.*;
import ma.formations.multiconnector.service.*;
import org.springframework.graphql.data.method.annotation.*;
import org.springframework.stereotype.Controller;
import java.util.*;
import java.math.BigDecimal;
@Controller
public class TransactionGraphqlController {
    private final ITransactionService service;
    public TransactionGraphqlController(ITransactionService s){service=s;}
    @QueryMapping public List<TransactionDto> getTransactions(@Argument("dto") Map<String,Object> d){return service.getTransactions(new GetTransactionListRequest((String)d.get("rib"),(String)d.get("dateFrom"),(String)d.get("dateTo")));}
    @MutationMapping public TransferResponse addWirerTransfer(@Argument("dto") Map<String,Object> d){return service.wiredTransfer(new AddWirerTransferRequest((String)d.get("ribFrom"),(String)d.get("ribTo"),new BigDecimal(d.get("amount").toString()),(String)d.get("username")));}
}
