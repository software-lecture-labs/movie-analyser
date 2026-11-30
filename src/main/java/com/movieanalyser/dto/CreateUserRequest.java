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
        @NotBlank(message = "boş olamaz")
        @Size(min = User.MIN_USERNAME_LENGTH, max = User.MAX_USERNAME_LENGTH,
                message = "en az {min}, en fazla {max} karakter olabilir")
        @Pattern(regexp = "^[A-Za-z0-9._-]+$",
                message = "yalnızca İngilizce harf, rakam, nokta, alt çizgi ve tire içerebilir")
        String username,

        @NotBlank(message = "boş olamaz")
        @Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$",
                message = "geçerli bir e-posta adresi olmalı")
        String email,

        @NotBlank(message = "boş olamaz")
        @Size(min = 8, max = 100, message = "en az {min}, en fazla {max} karakter olabilir")
        String password) {
}
