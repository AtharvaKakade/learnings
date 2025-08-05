//package com.fusion.Security;
//
//
//
//import com.fusion.Entity.Users;
//import com.fusion.Reposiratories.UserRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.Optional;
//
//
//@Service
//public class CustomUserDetailsService implements UserDetailsService {
//
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Override
//    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//        Optional<Users> usero = userRepository.findByMobile(username);
//        if(usero.isEmpty())
//        {
//               throw new UsernameNotFoundException("User not found with username: " + username);
//        }
//        Users user=usero.get();
//        return new org.springframework.security.core.userdetails.User(
//                user.getUsername(),
//                user.getPassword(),
//                List.of(new SimpleGrantedAuthority(user.getRole().getName()))
//        );
//
//
//    }
//}
//


package com.fusion.Security;

import com.fusion.Entity.Client;
import com.fusion.Entity.Users;
import com.fusion.Repository.ClientRepository;
import com.fusion.Repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Override
    public UserDetails loadUserByUsername(String mobile) throws UsernameNotFoundException {
        Users user = userRepository.findByMobile(mobile)
                .orElse(null);

        if(user==null)
        {
            Client client = clientRepository.findByMobile(mobile)
                    .orElseThrow(() -> new UsernameNotFoundException("Client not found with mobile: " + mobile));

            System.out.println("Clientttt In loadClientByMobile"+client);

            return new org.springframework.security.core.userdetails.User(
                    client.getMobile(),
                    client.getPassword(),
                    List.of(new SimpleGrantedAuthority("ROLE_CLIENT"))
            );
        }
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().getRole()))
        );
    }

    public UserDetails loadClientByMobile(String mobile) throws UsernameNotFoundException {
        Client client = clientRepository.findByMobile(mobile)
                .orElseThrow(() -> new UsernameNotFoundException("Client not found with mobile: " + mobile));

        System.out.println("Clientttt In loadClientByMobile"+client);

        return new org.springframework.security.core.userdetails.User(
                client.getMobile(),
                client.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_CLIENT"))
        );
    }
}