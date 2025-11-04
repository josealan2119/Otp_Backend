/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package org.uv.ApiPracticaSeguridad.Repositorys;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.uv.ApiPracticaSeguridad.Models.OtpCode;
import org.uv.ApiPracticaSeguridad.Models.User;

/**
 *
 * @author josealanth
 */
@Repository
public interface OtpRepository extends JpaRepository<OtpCode,Long> {
    Optional<OtpCode> findByUserAndCodeAndUsedFalse(User user, String code);
}
