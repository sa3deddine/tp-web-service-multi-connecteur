package ma.formations.multiconnector.service;

import java.util.List;
import ma.formations.multiconnector.dtos.BankDtos.*;
public interface ITransactionService {
TransferResponse wiredTransfer(AddWirerTransferRequest dto);
List<TransactionDto> getTransactions(GetTransactionListRequest dto);
}
