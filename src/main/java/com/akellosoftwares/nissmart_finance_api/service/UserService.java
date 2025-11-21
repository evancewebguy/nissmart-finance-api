package com.akellosoftwares.nissmart_finance_api.service;

import com.akellosoftwares.nissmart_finance_api.dto.CreateUserRequest;
import com.akellosoftwares.nissmart_finance_api.dto.UserDetailsDto;
import com.akellosoftwares.nissmart_finance_api.entity.User;
import com.akellosoftwares.nissmart_finance_api.entity.Wallet;
import com.akellosoftwares.nissmart_finance_api.repository.UserRepository;
import com.akellosoftwares.nissmart_finance_api.repository.WalletRepository;
import com.akellosoftwares.nissmart_finance_api.utils.AccountNumberGenerator;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;

 
    @Transactional
    public UserDetailsDto createUser(CreateUserRequest request) {

        // Generate unique account number
        String accountNumber;
        do {
            accountNumber = AccountNumberGenerator.generate();
        } while (userRepository.existsByAccountNo(accountNumber));

        // Save user
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .accountNo(accountNumber)
                .build();

        User savedUser = userRepository.save(user);

        // Create a default wallet for the user
        Wallet wallet = Wallet.builder()
                .user(savedUser)
                .currency("KES")
                .cachedBalance(BigDecimal.ZERO)
                .build();
        Wallet savedWallet = walletRepository.save(wallet);

        // Optionally, set the wallet in user for DTO convenience
        savedUser.setWallet(savedWallet);

        // Build UserDetailsDto
        return UserDetailsDto.builder()
                .id(savedUser.getId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .accountNo(savedUser.getAccountNo())
                .walletBalance(savedWallet.getCachedBalance())
                .build();
    }


    public UserDetailsDto getUserDetails(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        BigDecimal balance = user.getWallet() != null
                ? user.getWallet().getCachedBalance()
                : BigDecimal.ZERO;


        return UserDetailsDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .accountNo(user.getAccountNo())
                .walletBalance(balance)
                .build();
    }


    @Transactional(readOnly = true)
    public List<UserDetailsDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> {
                    BigDecimal balance = user.getWallet() != null
                        ? user.getWallet().getCachedBalance()
                        : BigDecimal.ZERO;


                    return UserDetailsDto.builder()
                            .id(user.getId())
                            .name(user.getName())
                            .email(user.getEmail())
                            .accountNo(user.getAccountNo())
                            .walletBalance(balance)
                            .build();
                })
                .collect(Collectors.toList());
    }


}
