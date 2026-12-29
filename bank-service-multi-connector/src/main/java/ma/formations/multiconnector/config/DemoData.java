package ma.formations.multiconnector.config;

import ma.formations.multiconnector.dao.*;
import ma.formations.multiconnector.entities.*;
import ma.formations.multiconnector.dtos.BankDtos.*;
import ma.formations.multiconnector.service.BankService;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
@Configuration
public class DemoData {
    @Bean CommandLineRunner initData(BankService service,UserRepository users,BankAccountRepository accounts){
        return args->{
            if(users.count()>0)return;
            service.createCustomer(new AddCustomerRequest("amina","CIN001","Amina","Alami"));
            service.createCustomer(new AddCustomerRequest("youssef","CIN002","Youssef","Bennani"));
            User agent=new User();agent.username="agent";agent.firstname="Agent";agent.lastname="Banque";users.save(agent);
            service.saveBankAccount(new AddBankAccountRequest("RIB001",new BigDecimal("5000.00"),"CIN001"));
            service.saveBankAccount(new AddBankAccountRequest("RIB002",new BigDecimal("2000.00"),"CIN002"));
            service.saveBankAccount(new AddBankAccountRequest("RIB003",new BigDecimal("1000.00"),"CIN002"));
            BankAccount blocked=accounts.findByRib("RIB003").orElseThrow();blocked.accountStatus=AccountStatus.BLOCKED;accounts.save(blocked);
        };
    }
}
