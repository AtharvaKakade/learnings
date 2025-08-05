package com.fusion.Controllers;

import com.fusion.Repository.BusinessClientRepository;
import com.fusion.Repository.ClientRepository;
import com.fusion.Repository.IndividualClientRepository;
import com.fusion.Security.JwtUtils;
import com.fusion.Services.ClientService;
import com.fusion.Services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comm")
public class CommonController {

    @Autowired
    private ClientService clientService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private IndividualClientRepository individualClientRepository;

    @Autowired
    private BusinessClientRepository businessClientRepository;


    @GetMapping("/client-info")
    public ResponseEntity<?> getSingleClient(@RequestHeader("Authorization") String token,
                                              @RequestParam(required = false) String mobile){
        token = token.substring(7);
        String mobile1 = jwtUtils.extractMobile(token);
        if(clientRepository.findByMobile(mobile1).isPresent()) return clientService.getParticularClient(mobile1);
        return clientService.getParticularClient(mobile);
    }

    @GetMapping("/get-invoice")
    public ResponseEntity<?> getInvoice(@RequestHeader("Authorization") String token,
                                        @RequestParam(required = false) String clientMobile){
        String mobile=null;
        if(clientMobile==null) {
            token = token.substring(7);
            mobile = jwtUtils.extractMobile(token);
        }
        else mobile=clientMobile;
        return userService.getInvoice(mobile);
    }
}
