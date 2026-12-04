package com.nexpay.auth_service.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.nexpay.auth_service.auth.dto.AuthResponse;
import com.nexpay.auth_service.auth.dto.ChangePasswordRequest;
import com.nexpay.auth_service.auth.dto.ForgotPasswordRequest;
import com.nexpay.auth_service.auth.dto.LoginRequest;
import com.nexpay.auth_service.auth.dto.MessageResponse;
import com.nexpay.auth_service.auth.dto.RegisterRequest;
import com.nexpay.auth_service.auth.dto.ResetPasswordRequest;
import com.nexpay.auth_service.exception.custom.CpfAlreadyExistsException;
import com.nexpay.auth_service.exception.custom.EmailAlreadyExistsException;
import com.nexpay.auth_service.exception.custom.InactiveUserException;
import com.nexpay.auth_service.exception.custom.InvalidCredentialsException;
import com.nexpay.auth_service.security.JwtService;
import com.nexpay.auth_service.user.mapper.UserMapper;
import com.nexpay.auth_service.user.model.User;
import com.nexpay.auth_service.user.repository.UserRepository;
import com.nexpay.auth_service.security.CustomUserDetails;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService implements InterfaceAuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByCpf(request.cpf())) {
            throw new CpfAlreadyExistsException("CPF já cadastrado");
        }

        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new EmailAlreadyExistsException("E-mail já cadastrado");
        }

        String encodedPassword = passwordEncoder.encode(request.password());

        User user = userMapper.toEntity(request, encodedPassword);

        userRepository.save(user);

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                "Bearer");
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        User user = userRepository
                .findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new InvalidCredentialsException("E-mail ou senha inválidos"));

        if (!user.getActive()) {
            throw new InactiveUserException("Usuário está inativo");
        }

        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword())) {

            throw new InvalidCredentialsException("E-mail ou senha inválidos");
        }

        user.registerLogin();

        userRepository.save(user);

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                "Bearer");
    }

    @Override
    public MessageResponse changePassword(
            ChangePasswordRequest request) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        User user = userDetails.getUser();

        if (!passwordEncoder.matches(
                request.currentPassword(),
                user.getPassword())) {

            throw new InvalidCredentialsException(
                    "Senha atual inválida");
        }

        String encodedPassword = passwordEncoder.encode(request.newPassword());

        user.changePassword(encodedPassword);

        userRepository.save(user);

        return new MessageResponse(
        "Senha alterada com sucesso");
    }

    @Override
    public MessageResponse requestPasswordRecovery(
            ForgotPasswordRequest request) {

        throw new UnsupportedOperationException(
                "Unimplemented method 'requestPasswordRecovery'");
    }

    @Override
    public MessageResponse resetPassword(
            ResetPasswordRequest request) {

        throw new UnsupportedOperationException(
                "Unimplemented method 'resetPassword'");
    }
}