
package com.example.logsanalyzer.dto;

import com.example.logsanalyzer.entity.User;

public record UserDto(
        Long id,
        String email,
        String role,
        boolean enabled
) {
    public static UserDto din(User user) {
        return new UserDto(
                user.getId(),
                user.getEmail(),
                user.getRole().name(),
                user.isEnabled()
        );
    }
}
