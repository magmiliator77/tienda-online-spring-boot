package com.torres.tienda.service;

import java.util.HashSet;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.torres.tienda.dto.RegistrationForm;
import com.torres.tienda.exception.OperationNotAllowedException;
import com.torres.tienda.exception.ResourceNotFoundException;
import com.torres.tienda.model.AppUser;
import com.torres.tienda.model.Role;
import com.torres.tienda.repository.AppUserRepository;
import com.torres.tienda.repository.RoleRepository;

@Service
public class UserService {

    private final AppUserRepository appUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository appUserRepository, RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<AppUser> findAll() {
        return appUserRepository.findAllByOrderByUsernameAsc();
    }

    public AppUser findById(Long id) {
        return appUserRepository.findWithRolesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario " + id + " no encontrado"));
    }

    public AppUser findByUsername(String username) {
        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario " + username + " no encontrado"));
    }

    public List<Role> findAllRoles() {
        return roleRepository.findAllByOrderByNameAsc();
    }

    public boolean usernameExists(String username) {
        return appUserRepository.existsByUsername(username);
    }

    public boolean emailExists(String email) {
        return appUserRepository.existsByEmail(email);
    }

    // Alta desde /registro: siempre con rol CLIENTE y la contraseña cifrada con BCrypt
    @Transactional
    public AppUser register(RegistrationForm form) {
        Role clientRole = roleRepository.findByName("CLIENTE")
                .orElseThrow(() -> new ResourceNotFoundException("No existe el rol CLIENTE"));

        AppUser user = new AppUser();
        user.setUsername(form.getUsername().trim());
        user.setEmail(form.getEmail().trim());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setEnabled(true);
        user.getRoles().add(clientRole);
        return appUserRepository.save(user);
    }

    // currentUser es el administrador que hace el cambio: no puede quitarse a sí mismo el rol ADMIN
    @Transactional
    public void updateRoles(Long userId, List<Long> roleIds, AppUser currentUser) {
        AppUser user = findById(userId);
        if (roleIds == null || roleIds.isEmpty()) {
            throw new OperationNotAllowedException("El usuario " + user.getUsername() + " tiene que tener al menos un rol");
        }
        List<Role> roles = roleRepository.findAllById(roleIds);

        boolean keepsAdmin = false;
        for (Role role : roles) {
            if (role.getName().equals("ADMIN")) {
                keepsAdmin = true;
            }
        }
        if (user.getId().equals(currentUser.getId()) && !keepsAdmin) {
            throw new OperationNotAllowedException("No puedes quitarte a ti mismo el rol ADMIN");
        }

        user.setRoles(new HashSet<>(roles));
        appUserRepository.save(user);
    }

    // Activa la cuenta si estaba desactivada y al revés. Devuelve el usuario para el mensaje de la vista
    @Transactional
    public AppUser toggleEnabled(Long userId, AppUser currentUser) {
        AppUser user = findById(userId);
        if (user.getId().equals(currentUser.getId())) {
            throw new OperationNotAllowedException("No puedes desactivar tu propia cuenta");
        }
        user.setEnabled(!user.isEnabled());
        return appUserRepository.save(user);
    }
}
