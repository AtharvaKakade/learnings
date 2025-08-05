package com.fusion.Controllers;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fusion.Dtos.AddUserDTO;
import com.fusion.Global.ResponseUtil;
import com.fusion.Services.ClientService;
import com.fusion.Services.UserService;
import com.fusion.enums.ClientStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private ClientService clientService;

    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtpForUserRegistration(@RequestParam String mobile) throws JsonProcessingException {
        return userService.sendOtpForUserRegistration(mobile);
    }
    @PostMapping("/validate")
    public ResponseEntity<?> validateOtp(@RequestParam String otp, @RequestParam String mobile){
        return userService.validateOtp(otp, mobile);
    }

    @PostMapping("/add-user")
    public ResponseEntity<?> addUser(@RequestBody AddUserDTO userDTO) {
        return userService.addUser(userDTO);
    }


    @GetMapping("/individuals-list")
    public ResponseEntity<?> getIndividualClientsListByStatus(@RequestParam(defaultValue = "0") int pageNo,
                                                              @RequestParam(defaultValue = "10") int pageSize,
                                                              @RequestParam (required = false)ClientStatus clientStatus) {

        return clientService.getIndividualClientsListByStatus(pageNo,pageSize,clientStatus);

    }


    }
