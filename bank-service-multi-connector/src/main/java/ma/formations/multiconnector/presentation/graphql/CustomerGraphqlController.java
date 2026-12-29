package ma.formations.multiconnector.presentation.graphql;

import ma.formations.multiconnector.dtos.BankDtos.*;
import ma.formations.multiconnector.service.*;
import org.springframework.graphql.data.method.annotation.*;
import org.springframework.stereotype.Controller;
import java.util.*;
import java.math.BigDecimal;
@Controller
public class CustomerGraphqlController {
    private final ICustomerService service;
    public CustomerGraphqlController(ICustomerService s){service=s;}
    @QueryMapping public List<CustomerDto> customers(){return service.getAllCustomers();}
    @QueryMapping public CustomerDto customerByIdentity(@Argument("identityRef") String i){return service.getCustomByIdentity(i);}
    @MutationMapping public CustomerResponse createCustomer(@Argument("dto") Map<String,Object> d){return service.createCustomer(new AddCustomerRequest((String)d.get("username"),(String)d.get("identityRef"),(String)d.get("firstname"),(String)d.get("lastname")));}
    @MutationMapping public CustomerResponse updateCustomer(@Argument("identityRef") String i,@Argument("dto") Map<String,Object> d){return service.updateCustomer(i,new UpdateCustomerRequest((String)d.get("username"),(String)d.get("firstname"),(String)d.get("lastname")));}
    @MutationMapping public String deleteCustomer(@Argument("identityRef") String i){return service.deleteCustomerByIdentityRef(i);}
}
