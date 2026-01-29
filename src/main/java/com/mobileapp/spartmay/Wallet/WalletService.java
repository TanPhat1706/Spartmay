package com.mobileapp.spartmay.Wallet;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.mobileapp.spartmay.User.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WalletService {
    private final WalletRepository walletRepository;

    public WalletResponse createWallet(WalletRequest request, User user) {
        if (walletRepository.existsByNameAndUser(request.getName(), user)) {
            throw new RuntimeException("Ví với tên này đã tồn tại");
        }

        Wallet wallet = Wallet.builder()
                .name(request.getName())
                .balance(request.getBalance())
                .type(request.getType())
                .includeInTotal(request.isIncludeInTotal())
                .user(user)
                .build();

        Wallet savedWallet = walletRepository.save(wallet);
        return mapToResponse(savedWallet);
    }

    public List<WalletResponse> getWallets(User user) {
        return walletRepository.findAllByUser(user).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public WalletResponse getWalletById(Long id, User user) {
        Wallet wallet = walletRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ví"));
        return mapToResponse(wallet);
    }

    public WalletResponse updateWallet(Long id, WalletRequest request, User user) {
        Wallet wallet = walletRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ví"));

        // Check if new name exists (if name changed)
        if (!wallet.getName().equals(request.getName()) && 
            walletRepository.existsByNameAndUser(request.getName(), user)) {
            throw new RuntimeException("Ví với tên này đã tồn tại");
        }

        wallet.setName(request.getName());
        wallet.setBalance(request.getBalance());
        wallet.setType(request.getType());
        wallet.setIncludeInTotal(request.isIncludeInTotal());

        Wallet updatedWallet = walletRepository.save(wallet);
        return mapToResponse(updatedWallet);
    }

    public void deleteWallet(Long id, User user) {
        Wallet wallet = walletRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ví"));
        walletRepository.delete(wallet);
    }

    private WalletResponse mapToResponse(Wallet wallet) {
        return WalletResponse.builder()
                .id(wallet.getId())
                .name(wallet.getName())
                .balance(wallet.getBalance())
                .type(wallet.getType())
                .includeInTotal(wallet.isIncludeInTotal())
                .build();
    }
}

