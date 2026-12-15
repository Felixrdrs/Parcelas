package com.daw.parcelas.security;


import com.daw.parcelas.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Puente entre Spring Security y nuestra tabla de usuarios.
 *
 * Cuando alguien envía el formulario de login, el AuthenticationManager llama a
 * loadUserByUsername(); con el UserDetails devuelto, el PasswordEncoder compara
 * la contraseña tecleada con el hash guardado. Nosotros nunca comparamos contraseñas.
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {
    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return usuarioRepository.findByUsername(username)
                .map(UsuarioPrincipal::new)
                // El mensaje no llega al usuario: Spring muestra siempre "credenciales incorrectas"
                // para no revelar si el usuario existe o no.
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
    }
}