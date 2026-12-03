package com.bank.skpaymentbank.security;

import com.bank.skpaymentbank.entity.AdminUser;
import com.bank.skpaymentbank.entity.Customer;
import com.bank.skpaymentbank.repository.AdminUserRepository;
import com.bank.skpaymentbank.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final CustomerRepository customerRepository;
    private final AdminUserRepository adminUserRepository;

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        // First check Customer by Customer Number (e.g. SKB102938475610) / Mobile / Email
        Optional<Customer> customerOpt = customerRepository.findByCustomerNumber(identifier)
                .or(() -> customerRepository.findByMobile(identifier))
                .or(() -> customerRepository.findByEmail(identifier));

        if (customerOpt.isPresent()) {
            Customer c = customerOpt.get();
            return new CustomUserDetails(
                    c.getId(),
                    c.getCustomerNumber() != null ? c.getCustomerNumber() : c.getMobile(),
                    c.getPasswordHash(),
                    "ROLE_CUSTOMER",
                    c.getCustomerNumber(),
                    c.getFullName()
            );
        }

        // Check AdminUser by Username / Email
        Optional<AdminUser> adminOpt = adminUserRepository.findByUsername(identifier)
                .or(() -> adminUserRepository.findByEmail(identifier));

        if (adminOpt.isPresent()) {
            AdminUser a = adminOpt.get();
            return new CustomUserDetails(
                    a.getId(),
                    a.getUsername(),
                    a.getPasswordHash(),
                    a.getRole(),
                    "ADMIN",
                    a.getFullName()
            );
        }

        throw new UsernameNotFoundException("User not found with identifier: " + identifier);
    }
}
