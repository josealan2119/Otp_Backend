/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.uv.ApiPracticaSeguridad.Services;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.uv.ApiPracticaSeguridad.Models.OtpCode;
import org.uv.ApiPracticaSeguridad.Models.User;
import org.uv.ApiPracticaSeguridad.Repositorys.OtpRepository;

/**
 *
 * @author josealanth
 */
@Service
public class OtpService {
    @Autowired
    private OtpRepository otpRepository;

    @Autowired
    private MailService mailService;

    public String generateOtp(User user, String machine) {
        String code = String.format("%04d", new Random().nextInt(10000));

        OtpCode otp = new OtpCode();
        otp.setUser(user);
        otp.setCode(code);
        otp.setCreationDate(LocalDateTime.now());
        otp.setExpDate(LocalDateTime.now().plusMinutes(5));
        otp.setUsed(false);
        otp.setMachine(machine);

        otpRepository.save(otp);
        mailService.sendOtpEmail(user.getEmail(), code);

        return code;
    }

    public boolean validateOtp(User user, String code) {
        Optional<OtpCode> otpOpt = otpRepository.findByUserAndCodeAndUsedFalse(user, code);
        if (otpOpt.isPresent()) {
            OtpCode otp = otpOpt.get();
            if (otp.getExpDate().isAfter(LocalDateTime.now())) {
                otp.setUsed(true);
                otpRepository.save(otp);
                return true;
            }
        }
        return false;
    }
}
