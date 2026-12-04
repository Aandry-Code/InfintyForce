package com.infiniteforce.gym.service;

import com.infiniteforce.gym.dto.NutricionDtos;
import com.infiniteforce.gym.entity.Usuario;
import com.infiniteforce.gym.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NutricionService {

    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public NutricionDtos.BiometriaResponse getBiometria(Integer userId) {
        Usuario usuario = usuarioRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado."));

        return NutricionDtos.BiometriaResponse.builder()
                .success(true)
                .peso(usuario.getPeso())
                .altura(usuario.getAltura())
                .edad(usuario.getEdad())
                .genero(usuario.getGenero())
                .build();
    }

    @Transactional
    public NutricionDtos.BiometriaResponse actualizarBiometria(
            Integer userId,
            NutricionDtos.ActualizarBiometriaRequest request
    ) {
        Usuario usuario = usuarioRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado."));

        usuario.setPeso(request.getPeso());
        usuario.setAltura(request.getAltura());
        usuario.setEdad(request.getEdad());
        usuario.setGenero(request.getGenero().trim());

        Usuario updated = usuarioRepository.save(usuario);

        return NutricionDtos.BiometriaResponse.builder()
                .success(true)
                .message("Datos biométricos actualizados correctamente en MySQL.")
                .peso(updated.getPeso())
                .altura(updated.getAltura())
                .edad(updated.getEdad())
                .genero(updated.getGenero())
                .build();
    }
}
