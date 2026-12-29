package ma.formations.multiconnector.service;

import java.util.List;
import ma.formations.multiconnector.dtos.BankDtos.*;
public interface ICustomerService {
List<CustomerDto> getAllCustomers();
CustomerDto getCustomByIdentity(String identity);
CustomerResponse createCustomer(AddCustomerRequest dto);
CustomerResponse updateCustomer(String identity, UpdateCustomerRequest dto);
String deleteCustomerByIdentityRef(String identity);
}
