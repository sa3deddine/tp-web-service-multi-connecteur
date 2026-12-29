package ma.formations.multiconnector.presentation.rest;

import ma.formations.multiconnector.dtos.BankDtos.*;
import ma.formations.multiconnector.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.util.List;
@RestController
@RequestMapping("/api/rest/customer")
@CrossOrigin("http://localhost:3000")
public class CustomerRestController {
    private final ICustomerService service;
    public CustomerRestController(ICustomerService s){service=s;}
    @GetMapping("/all") public List<CustomerDto> customers(){return service.getAllCustomers();}
    @GetMapping public CustomerDto customerByIdentity(@RequestParam("identity") String i){return service.getCustomByIdentity(i);}
    @PostMapping("/create") @ResponseStatus(HttpStatus.CREATED) public CustomerResponse createCustomer(@Valid @RequestBody AddCustomerRequest d){return service.createCustomer(d);}
    @PutMapping("/update/{identityRef}") public CustomerResponse updateCustomer(@PathVariable("identityRef") String i,@Valid @RequestBody UpdateCustomerRequest d){return service.updateCustomer(i,d);}
    @DeleteMapping("/delete/{identityRef}") public String deleteCustomer(@PathVariable("identityRef") String i){return service.deleteCustomerByIdentityRef(i);}
}
