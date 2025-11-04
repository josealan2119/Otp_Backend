package org.uv.ApiPracticaSeguridad.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.uv.ApiPracticaSeguridad.Models.User;
import org.uv.ApiPracticaSeguridad.Services.OtpService;
import org.uv.ApiPracticaSeguridad.Services.UserService;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private OtpService otpService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> data) {
        String nombre = data.get("nombre");
        String apellidoPaterno = data.get("apellidoPaterno");
        String apellidoMaterno = data.get("apellidoMaterno");
        String email = data.get("email");
        String password = data.get("password");

        if (userService.findByEmail(email).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "El correo ya está registrado."));
        }

        User user = new User();
        user.setName(nombre);
        user.setLastname(apellidoPaterno + " " + apellidoMaterno);
        user.setEmail(email);
        user.setPassword(password);
        
        userService.register(user);
        return ResponseEntity.ok(Map.of("message", "Registro exitoso. Ahora inicia sesión."));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> data) {
        String correo = data.get("correo");
        String contraseña = data.get("contraseña");

        Optional<User> userOpt = userService.findByEmail(correo);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "Usuario no encontrado."));
        }

        User user = userOpt.get();
        if (!userService.checkPassword(user, contraseña)) {
            return ResponseEntity.status(401).body(Map.of("message", "Contraseña incorrecta."));
        }

        otpService.generateOtp(user, "web-app");
        return ResponseEntity.ok(Map.of(
                "message", "OTP enviado a tu correo electrónico.",
                "email", correo
        ));
    }

    @PostMapping("/validate-otp")
    public ResponseEntity<?> validateOtp(@RequestBody Map<String, String> data) {
        String correo = data.get("email");
        String otp = data.get("otp");

        Optional<User> userOpt = userService.findByEmail(correo);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "Usuario no encontrado."));
        }

        boolean valido = otpService.validateOtp(userOpt.get(), otp);
        if (!valido) {
            return ResponseEntity.status(401).body(Map.of("message", "Código OTP inválido o expirado."));
        }

        return ResponseEntity.ok(Map.of("message", "Acceso exitoso."));
    }
}
