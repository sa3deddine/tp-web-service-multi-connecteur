package ma.formations.multiconnector.config;

import ma.formations.multiconnector.presentation.soap.BankSoapController;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.context.annotation.*;
@Configuration
public class CxfConfig {
    @Bean(destroyMethod="stop") public EndpointImpl bankWSEndpoint(Bus bus,BankSoapController controller){
        EndpointImpl e=new EndpointImpl(bus,controller);e.publish("/BankService");return e;
    }
}
