package com.paseape.apipaseape.application.service;

import com.paseape.apipaseape.application.repository.INotificacionRepository;
import com.paseape.apipaseape.application.repository.ITipoPenalidadRepository;
import com.paseape.apipaseape.application.repository.IUsuarioPenalidadRepository;
import com.paseape.apipaseape.domain.entity.Notificacion;
import com.paseape.apipaseape.domain.entity.SolicitudPaseo;
import com.paseape.apipaseape.domain.entity.TipoNotificacion;
import com.paseape.apipaseape.domain.entity.TipoPenalidad;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.domain.entity.UsuarioPenalidad;
import com.paseape.apipaseape.domain.entity.UsuarioSancion;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PenalidadService {

    private final ITipoPenalidadRepository tipoPenalidadRepository;
    private final IUsuarioPenalidadRepository usuarioPenalidadRepository;
    private final INotificacionRepository notificacionRepository;
    private final SancionService sancionService;

    private final Logger logger = LoggerFactory.getLogger(PenalidadService.class);

    @Transactional(rollbackFor = Exception.class)
    public UsuarioPenalidad registrarPenalidad(
            Usuario usuario,
            String codigoPenalidad,
            SolicitudPaseo solicitud,
            String origenDeteccion,
            String detalleEvidencia
    ) {
        if (usuario == null || codigoPenalidad == null || codigoPenalidad.trim().isEmpty()) {
            return null;
        }

        TipoPenalidad tipo = tipoPenalidadRepository.findByCodigo(codigoPenalidad.trim().toUpperCase());
        if (tipo == null || (tipo.getEstado() != null && tipo.getEstado() != Constant.ESTADO_LOGICO_ACTIVO)) {
            logger.warn("Tipo de penalidad {} no encontrado o inactivo.", codigoPenalidad);
            return null;
        }

        if (solicitud != null && usuarioPenalidadRepository.existsBySolicitudPaseoIdAndUsuarioIdAndTipoPenalidadId(
                solicitud.getId(), usuario.getId(), tipo.getId())) {
            logger.debug("Penalidad {} ya registrada previamente para solicitud {} y usuario {}",
                    codigoPenalidad, solicitud.getId(), usuario.getId());
            return null;
        }

        LocalDateTime ahoraUtc = LocalDateTime.now(ZoneOffset.UTC);
        int diasVigencia = tipo.getDiasVigenciaPuntos() != null ? tipo.getDiasVigenciaPuntos() : 30;

        UsuarioPenalidad nueva = UsuarioPenalidad.builder()
                .uuid(UUID.randomUUID().toString())
                .usuario(usuario)
                .tipoPenalidad(tipo)
                .solicitudPaseo(solicitud)
                .puntosAplicados(tipo.getPuntos())
                .fechaExpiracionPuntos(ahoraUtc.plusDays(diasVigencia))
                .origenDeteccion(origenDeteccion != null ? origenDeteccion : Constant.ORIGEN_DETECCION_CANCELACION)
                .detalleEvidencia(detalleEvidencia)
                .anulada(Boolean.FALSE)
                .estado(Constant.ESTADO_LOGICO_ACTIVO)
                .build();

        UsuarioPenalidad guardada = usuarioPenalidadRepository.save(nueva);

        Notificacion notif = Notificacion.builder()
                .uuid(UUID.randomUUID().toString())
                .destinatarioUsuario(usuario)
                .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_PENALIDAD_APLICADA))
                .titulo(Constant.TITULO_NOTIF_PENALIDAD_APLICADA)
                .mensaje("Se registraron " + tipo.getPuntos() + " punto(s) de penalidad por: " + tipo.getDescripcion()
                        + (solicitud != null ? " (Reserva " + solicitud.getCodigoReserva() + ")." : "."))
                .referenciaId(guardada.getId())
                .referenciaTipo(Constant.REFERENCIA_TIPO_USUARIO_PENALIDAD)
                .leido(false)
                .estado(Constant.ESTADO_LOGICO_ACTIVO)
                .build();
        notificacionRepository.save(notif);

        int puntosVigentes = usuarioPenalidadRepository.sumPuntosVigentesByUsuarioId(usuario.getId(), ahoraUtc);

        UsuarioSancion sancionGenerada = null;
        if (Boolean.TRUE.equals(tipo.getDisparaSancionInmediata()) || puntosVigentes >= Constant.UMBRAL_PUNTOS_SUSPENSION_30D) {
            int horas = (tipo.getHorasSuspensionInmediata() != null && tipo.getHorasSuspensionInmediata() > 0)
                    ? tipo.getHorasSuspensionInmediata()
                    : Constant.HORAS_SUSPENSION_NIVEL_3;
            sancionGenerada = sancionService.aplicarSancionAutomatica(
                    usuario,
                    horas,
                    "Suspensión preventiva por alcanzar " + puntosVigentes + " puntos vigentes o falta crítica (" + tipo.getCodigo() + ").",
                    true
            );
        } else if (puntosVigentes >= Constant.UMBRAL_PUNTOS_SUSPENSION_7D) {
            sancionGenerada = sancionService.aplicarSancionAutomatica(
                    usuario,
                    Constant.HORAS_SUSPENSION_NIVEL_2,
                    "Suspensión automática de 7 días por acumular " + puntosVigentes + " puntos de penalidad vigentes.",
                    false
            );
        } else if (puntosVigentes >= Constant.UMBRAL_PUNTOS_SUSPENSION_24H) {
            sancionGenerada = sancionService.aplicarSancionAutomatica(
                    usuario,
                    Constant.HORAS_SUSPENSION_NIVEL_1,
                    "Suspensión automática de 24 horas por acumular " + puntosVigentes + " puntos de penalidad vigentes.",
                    false
            );
        }

        if (sancionGenerada != null) {
            guardada.setUsuarioSancion(sancionGenerada);
            guardada = usuarioPenalidadRepository.save(guardada);
        }

        logger.info("Penalidad {} (+{} pts, total vigente={}) aplicada a usuario {}",
                tipo.getCodigo(), tipo.getPuntos(), puntosVigentes, usuario.getUuid());
        return guardada;
    }
}
