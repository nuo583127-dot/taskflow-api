package com.chennuo.taskflow.security;

import com.chennuo.taskflow.entity.AppUser;
import com.chennuo.taskflow.exception.UnauthorizedException;
import com.chennuo.taskflow.repository.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final AppUserRepository appUserRepository;

    public CurrentUserService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public AppUser requireCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CurrentUserPrincipal principal)) {
            throw new UnauthorizedException();
        }
        return appUserRepository.findById(principal.getId())
                .orElseThrow(UnauthorizedException::new);
    }
}
