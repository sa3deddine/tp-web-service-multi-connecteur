package ma.formations.multiconnector.service;

import java.util.List;
import ma.formations.multiconnector.dtos.BankDtos.*;
public interface IBankAccountService {
List<BankAccountDto> getAllBankAccounts();
BankAccountDto getBankAccountByRib(String rib);
BankAccountResponse saveBankAccount(AddBankAccountRequest dto);
}
