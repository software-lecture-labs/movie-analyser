package com.movieanalyser.dto;

import com.movieanalyser.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Yeni kullanıcı kaydı. Biçim kuralları burada (400 ve alan adıyla hata mesajı),
 * kullanıcı adı ve e-postanın daha önce alınıp alınmadığı serviste kontrol edilir.
 * Desenler {@link User#create} ile aynıdır; ikisi ayrı ayrı değişirse kayıt ya reddedilir
 * ya da serviste ikinci kez hata verir.
 */
public record CreateUserRequest(
        @NotBlank
        @Size(min = User.MIN_USERNAME_LENGTH, max = User.MAX_USERNAME_LENGTH)
        @Pattern(regexp = "^[A-Za-z0-9._-]+$")
        String username,

        @NotBlank
        @Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
        String email,

        @NotBlank
        @Size(min = 8, max = 100, message = "parola en az 8, en fazla 100 karakter olmalı")
        String password) {
}
