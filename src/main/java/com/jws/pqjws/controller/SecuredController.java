package com.jws.pqjws.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/secure")
public class SecuredController {

    @GetMapping("/helloWorld")
    public ResponseEntity<secureResponse> helloWorld(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return ResponseEntity.ok(
                new secureResponse(
                        "Hello PQC!",
                        (String) authentication.getPrincipal(),
                        authentication.getAuthorities().stream().collect(Collectors.toUnmodifiableList())
                )
        );
    }

    public record secureResponse(
            String msg,
            String username,
            List<GrantedAuthority> grantedAuthorities
    ){}
}
