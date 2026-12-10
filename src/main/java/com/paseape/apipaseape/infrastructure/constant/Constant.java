package com.paseape.apipaseape.infrastructure.constant;

import java.math.BigDecimal;

public class Constant {

    //TIPO DE USUARIO
    public static final int ID_CLIENTE = 1;
    public static final int ID_PASEADOR = 2;
    public static final int ID_ADMINISTRADOR = 3;

    public static final String ROL_CLIENTE = "CLIENTE";
    public static final String ROL_PASEADOR = "PASEADOR";
    public static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";

    //USUARIO ESTADO
    public static final int ID_ACTIVO = 1;
    public static final int ID_INACTIVO = 2;
    public static final int ID_PENDIENTE_ACTIVACION = 3;
    public static final int ID_SUSPENDIDO = 4;
    public static final int ID_BLOQUEADO = 5;

    public static final String ESTADO_ACTIVO = "ACTIVO";
    public static final String ESTADO_INACTIVO = "INACTIVO";
    public static final String ESTADO_PENDIENTE_ACTIVACION = "PENDIENTE_ACTIVACION";
    public static final String ESTADO_SUSPENDIDO = "SUSPENDIDO";
    public static final String ESTADO_BLOQUEADO = "BLOQUEADO";

    //TIPO PROVEEDOR AUTH
    public static final int ID_LOCAL = 1;
    public static final int ID_GOOGLE = 2;

    public static final String PROVEEDOR_LOCAL = "LOCAL";
    public static final String PROVEEDOR_GOOGLE = "GOOGLE";

    //TIPO DOCUMENTO
    public static final int ID_DNI = 1;
    public static final int ID_CARNET_EXTRANJERIA = 2;
    public static final int ID_PASAPORTE = 3;

    public static final String DOC_DNI = "DNI";
    public static final String DOC_CARNET_EXTRANJERIA = "CARNET_EXTRANJERIA";
    public static final String DOC_PASAPORTE = "PASAPORTE";

    public static final int LONGITUD_DNI = 8;
    public static final int LONGITUD_CARNET_EXTRANJERIA = 9;
    public static final int LONGITUD_PASAPORTE = 9;

    public static final String REGEX_DNI = "^[0-9]{8}$";
    public static final String REGEX_CARNET_EXTRANJERIA = "^[0-9]{9}$";
    public static final String REGEX_PASAPORTE = "^[A-Z0-9]{9}$";

    //PASEADOR ESTADO VERIFICACION
    public static final int ID_PENDIENTE = 1;
    public static final int ID_EN_REVISION = 2;
    public static final int ID_APROBADO = 3;
    public static final int ID_RECHAZADO = 4;
    public static final int ID_OBSERVADO = 5;

    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_EN_REVISION = "EN_REVISION";
    public static final String ESTADO_APROBADO = "APROBADO";
    public static final String ESTADO_RECHAZADO = "RECHAZADO";
    public static final String ESTADO_OBSERVADO = "OBSERVADO";

    //DISTRITO LIMA
    public static final int ID_LIMA = 1;
    public static final int ID_BARRANCO = 4;
    public static final int ID_JESUS_MARIA = 13;
    public static final int ID_LA_MOLINA = 14;
    public static final int ID_LINCE = 16;
    public static final int ID_MAGDALENA_DEL_MAR = 20;
    public static final int ID_MIRAFLORES = 21;
    public static final int ID_PUEBLO_LIBRE = 24;
    public static final int ID_SAN_BORJA = 30;
    public static final int ID_SAN_ISIDRO = 31;
    public static final int ID_SAN_MIGUEL = 36;
    public static final int ID_SANTIAGO_DE_SURCO = 40;
    public static final int ID_SURQUILLO = 41;

    public static final String UBIGEO_LIMA = "150101";
    public static final String UBIGEO_BARRANCO = "150104";
    public static final String UBIGEO_JESUS_MARIA = "150113";
    public static final String UBIGEO_LA_MOLINA = "150114";
    public static final String UBIGEO_LINCE = "150116";
    public static final String UBIGEO_MAGDALENA_DEL_MAR = "150120";
    public static final String UBIGEO_MIRAFLORES = "150121";
    public static final String UBIGEO_PUEBLO_LIBRE = "150124";
    public static final String UBIGEO_SAN_BORJA = "150130";
    public static final String UBIGEO_SAN_ISIDRO = "150131";
    public static final String UBIGEO_SAN_MIGUEL = "150136";
    public static final String UBIGEO_SANTIAGO_DE_SURCO = "150140";
    public static final String UBIGEO_SURQUILLO = "150141";

    //TIPO MASCOTA
    public static final int ID_PERRO = 1;
    public static final int ID_GATO = 2;

    public static final String MASCOTA_PERRO = "PERRO";
    public static final String MASCOTA_GATO = "GATO";

    //TIPO TAMAÑO MASCOTA
    public static final int ID_TOY = 1;
    public static final int ID_PEQUENO = 2;
    public static final int ID_MEDIANO = 3;
    public static final int ID_GRANDE = 4;
    public static final int ID_GIGANTE = 5;

    //TIPO NIVEL ENERGIA
    public static final int ID_BAJO = 1;
    public static final int ID_MODERADO = 2;
    public static final int ID_ALTO = 3;
    public static final int ID_MUY_ALTO = 4;

    //TIPO GENERO MASCOTA
    public static final int ID_MACHO = 1;
    public static final int ID_HEMBRA = 2;

    //TIPO RAZA
    // Caninos
    public static final int ID_CANINO_MESTIZO = 1;
    public static final int ID_PERRO_SIN_PELO = 2;
    public static final int ID_LABRADOR_RETRIEVER = 3;
    public static final int ID_GOLDEN_RETRIEVER = 4;
    public static final int ID_PASTOR_ALEMAN = 5;
    public static final int ID_BULLDOG_FRANCES = 6;
    public static final int ID_BULLDOG_INGLES = 7;
    public static final int ID_BEAGLE = 8;
    public static final int ID_POODLE = 9;
    public static final int ID_SCHNAUZER = 10;
    public static final int ID_PUG = 11;
    public static final int ID_BOXER = 12;
    public static final int ID_ROTTWEILER = 13;
    public static final int ID_SIBERIAN_HUSKY = 14;
    public static final int ID_BORDER_COLLIE = 15;
    public static final int ID_SHIH_TZU = 16;
    public static final int ID_YORKSHIRE_TERRIER = 17;
    public static final int ID_CHIHUAHUA = 18;
    public static final int ID_DACHSHUND = 19;
    public static final int ID_AMERICAN_PIT_BULL_TERRIER = 20;
    public static final int ID_AMERICAN_BULLY = 21;
    public static final int ID_COCKER_SPANIEL = 22;
    public static final int ID_DOBERMAN = 23;
    public static final int ID_SAMOYEDO = 24;
    public static final int ID_CHOW_CHOW = 25;
    public static final int ID_JACK_RUSSELL_TERRIER = 26;
    public static final int ID_BULL_TERRIER = 27;
    public static final int ID_DALMATA = 28;
    public static final int ID_OTRA_RAZA_CANINA = 29;

    // Felinos
    public static final int ID_FELINO_MESTIZO = 30;
    public static final int ID_SIAMES = 31;
    public static final int ID_PERSA = 32;
    public static final int ID_MAINE_COON = 33;
    public static final int ID_BENGALA = 34;
    public static final int ID_ANGORA_TURCO = 35;
    public static final int ID_RAGDOLL = 36;
    public static final int ID_SPHYNX = 37;
    public static final int ID_BRITISH_SHORTHAIR = 38;
    public static final int ID_AZUL_RUSO = 39;
    public static final int ID_OTRA_RAZA_FELINA = 40;

    //BREVO
    public static final String HEADER_API_KEY = "api-key";
    public static final String NOTIF_RECUPERACION_CONTRASENA = "RECUPERACION_CONTRASENA";
    public static final String ASUNTO_RECUPERACION_CONTRASENA = "PaseaPe - Recuperación de Contraseña";
    public static final String PURPOSE_CLAIM = "purpose";
    public static final String PURPOSE_PASSWORD_RESET = "PASSWORD_RESET";
    public static final long EXPIRATION_RESET_TOKEN_MS = 900000L; // 15 minutos en milisegundos

    //ESTADO LOGICO
    public static final int ESTADO_LOGICO_ACTIVO = 1;
    public static final int ESTADO_LOGICO_INACTIVO = 0;

    public static final String MENSAJE_RECUPERACION_GENERICO = "Si el correo se encuentra registrado en PaseaPe, recibirás un mensaje con las instrucciones.";

    // DISPONIBILIDAD PASEADOR (HU13)
    public static final String ACCION_BLOQUE_GUARDAR_CUPO = "GUARDAR_CUPO";
    public static final String ACCION_BLOQUE_REESTABLECER = "REESTABLECER_PREDETERMINADO";
    public static final String ACCION_BLOQUE_CANCELAR = "CANCELAR";
    public static final int MIN_MASCOTAS_PERMITIDAS = 1;
    public static final int MAX_MASCOTAS_PERMITIDAS = 6;
    public static final int CAPACIDAD_BASE_DEFAULT = 3;

    // TIPO MODALIDAD PASEO
    public static final int ID_MODALIDAD_PROGRAMADO = 1;
    public static final int ID_MODALIDAD_INMEDIATO = 2;
    public static final String MODALIDAD_PROGRAMADO = "PROGRAMADO";
    public static final String MODALIDAD_INMEDIATO = "INMEDIATO";

    // SOLICITUD PASEO ESTADO
    public static final int ID_ESTADO_SOLICITUD_PENDIENTE = 1;
    public static final int ID_ESTADO_SOLICITUD_ACEPTADA = 2;
    public static final int ID_ESTADO_SOLICITUD_RECHAZADA = 3;
    public static final int ID_ESTADO_SOLICITUD_CANCELADA = 4;
    public static final int ID_ESTADO_SOLICITUD_EN_CURSO = 5;
    public static final int ID_ESTADO_SOLICITUD_FINALIZADA = 6;
    public static final int ID_ESTADO_SOLICITUD_VENCIDA = 7;
    public static final int ID_ESTADO_SOLICITUD_BUSCANDO = 8;

    public static final String ESTADO_SOLICITUD_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_SOLICITUD_ACEPTADA = "ACEPTADA";
    public static final String ESTADO_SOLICITUD_RECHAZADA = "RECHAZADA";
    public static final String ESTADO_SOLICITUD_CANCELADA = "CANCELADA";
    public static final String ESTADO_SOLICITUD_EN_CURSO = "EN_CURSO";
    public static final String ESTADO_SOLICITUD_FINALIZADA = "FINALIZADA";
    public static final String ESTADO_SOLICITUD_VENCIDA = "VENCIDA";
    public static final String ESTADO_SOLICITUD_BUSCANDO = "SOLICITADA_BUSCANDO";

    // TIPO NOTIFICACION
    public static final int ID_TIPO_NOTIFICACION_SOLICITUD_RECIBIDA = 1;
    public static final int ID_TIPO_NOTIFICACION_SOLICITUD_ACEPTADA = 2;
    public static final int ID_TIPO_NOTIFICACION_SOLICITUD_RECHAZADA = 3;
    public static final int ID_TIPO_NOTIFICACION_PASEO_INICIADO = 4;
    public static final int ID_TIPO_NOTIFICACION_PASEO_FINALIZADO = 5;
    public static final int ID_TIPO_NOTIFICACION_SOLICITUD_CANCELADA = 6;

    public static final String TITULO_NOTIF_SOLICITUD_ACEPTADA = "¡Tu paseo ha sido confirmado!";
    public static final String TITULO_NOTIF_SOLICITUD_RECIBIDA = "¡Nueva solicitud de paseo recibida!";
    public static final String REFERENCIA_TIPO_SOLICITUD_PASEO = "SOLICITUD_PASEO";

    // TARIFA Y CONFIGURACION PASEO INMEDIATO (HU15)
    public static final BigDecimal TARIFA_BASE_INMEDIATO_HORA_PEN = new BigDecimal("25.00");
    public static final String PREFIX_CODIGO_RESERVA_INMEDIATO = "PAS-INM-";
    public static final String PREFIX_CODIGO_RESERVA_PROGRAMADO = "PAS-PROG-";
    public static final String REGEX_UUID = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";

    // MENSAJES FUNCIONALES HU15 Y HU16
    public static final String MSJ_SOLICITUD_CREADA_EXITO = "Solicitud de paseo inmediato creada exitosamente";
    public static final String MSJ_SOLICITUD_PROGRAMADA_CREADA_EXITO = "Solicitud de paseo programado creada exitosamente";
    public static final String MSJ_SOLICITUDES_DISPONIBLES_OBTENIDAS = "Solicitudes disponibles obtenidas exitosamente";
    public static final String MSJ_SOLICITUD_TOMADA_EXITO = "Solicitud de paseo aceptada y adjudicada exitosamente";
    public static final String MSJ_ERROR_SOLICITUD_NO_DISPONIBLE = "La solicitud ya fue tomada por otro paseador o no está disponible.";

    // ZONA HORARIA
    public static final String ZONE_ID_LIMA = "America/Lima";
    public static final int TOLERANCIA_INICIO_PASEO_MINUTOS = 10;

    // MOTIVOS NO DISPONIBLE
    public static final String MOTIVO_HORARIO_EXPIRADO = "HORARIO_EXPIRADO";
    public static final String MOTIVO_SIN_CUPOS = "SIN_CUPOS";

    // MENSAJES DISPONIBILIDAD FECHA
    public static final String MSJ_DISPONIBILIDAD_FECHA_OBTENIDA = "Disponibilidad del paseador por fecha obtenida exitosamente";
    public static final String MSJ_ERROR_PASEADOR_NO_DISPONIBLE = "El paseador no existe, se encuentra inactivo o no cuenta con verificación aprobada.";

    // BANDEJA PASEADOR (TABS Y PAGINACION)
    public static final String TAB_INMEDIATAS = "INMEDIATAS";
    public static final String TAB_MIS_PASEOS = "MIS_PASEOS";
    public static final String TAB_EN_CURSO = "EN_CURSO";
    public static final String TAB_HISTORIAL = "HISTORIAL";

    public static final int PAGE_DEFAULT = 0;
    public static final int SIZE_DEFAULT = 10;
    public static final int SIZE_MAXIMO = 50;

    public static final String MSJ_BANDEJA_PASEADOR_OBTENIDA = "Bandeja de solicitudes del paseador obtenida exitosamente";
    public static final String MSJ_SOLICITUD_DESCARTADA_EXITO = "Solicitud inmediata descartada exitosamente";
    public static final String MSJ_ERROR_TAB_INVALIDO = "El parámetro 'tab' no es válido. Valores permitidos: INMEDIATAS, MIS_PASEOS, EN_CURSO, HISTORIAL.";
    public static final String MSJ_ERROR_SOLICITUD_NO_DESCARTABLE = "Solo se pueden descartar solicitudes inmediatas en búsqueda activa.";

    // TRANSICIONES DE ESTADO (HU20 / HU21)
    public static final String MSJ_SOLICITUD_ACEPTADA_EXITO = "Solicitud de paseo aceptada exitosamente";
    public static final String MSJ_SOLICITUD_RECHAZADA_EXITO = "Solicitud de paseo rechazada exitosamente";
    public static final String MSJ_SOLICITUD_CANCELADA_EXITO = "Paseo cancelado exitosamente";
    public static final String MSJ_PASEO_INICIADO_EXITO = "Paseo iniciado exitosamente";
    public static final String MSJ_PASEO_FINALIZADO_EXITO = "Paseo finalizado exitosamente";
    public static final String MSJ_ERROR_SOLICITUD_NO_PENDIENTE = "La solicitud no se encuentra en estado pendiente de aprobación.";
    public static final String MSJ_ERROR_SOLICITUD_NO_CANCELABLE = "Solo se pueden cancelar paseos que se encuentren en estado aceptado y no hayan iniciado.";
    public static final String MSJ_ERROR_SOLICITUD_NO_INICIABLE = "Solo se puede iniciar un paseo que se encuentre en estado ACEPTADA.";
    public static final String MSJ_ERROR_SOLICITUD_NO_FINALIZABLE = "Solo se puede finalizar un paseo que se encuentre en curso.";
    public static final String MSJ_ERROR_PASEO_YA_EN_CURSO = "El paseo ya se encuentra en curso.";
    public static final String MSJ_ERROR_PASEO_YA_FINALIZADO = "El paseo ya se encuentra finalizado.";
    public static final String MSJ_ERROR_MOTIVO_CANCELACION_OBLIGATORIO = "El motivo de cancelación es obligatorio y debe tener al menos 10 caracteres.";

    public static final String TITULO_NOTIF_SOLICITUD_PROGRAMADA_ACEPTADA = "¡Tu paseo programado ha sido confirmado!";
    public static final String TITULO_NOTIF_SOLICITUD_PROGRAMADA_RECHAZADA = "Actualización de tu solicitud de paseo programado";
    public static final String TITULO_NOTIF_SOLICITUD_CANCELADA_PASEADOR = "Paseo cancelado por el paseador";
    public static final String TITULO_NOTIF_PASEO_INICIADO = "¡Tu paseo ha comenzado!";
    public static final String TITULO_NOTIF_PASEO_FINALIZADO = "¡Tu paseo ha finalizado!";
    public static final String MOTIVO_RECHAZO_DEFAULT = "Solicitud declinada por el paseador";

    // =========================================================================
    // BANDEJA CLIENTE (TABS HU21)
    // =========================================================================
    public static final String TAB_CLIENTE_ACTIVOS = "ACTIVOS";
    public static final String TAB_CLIENTE_PENDIENTES = "PENDIENTES";
    public static final String TAB_CLIENTE_HISTORIAL = "HISTORIAL";

    public static final String MSJ_BANDEJA_CLIENTE_OBTENIDA = "Bandeja de solicitudes del cliente obtenida exitosamente";
    public static final String MSJ_ERROR_TAB_CLIENTE_INVALIDO = "El parámetro 'tab' no es válido. Valores permitidos: ACTIVOS, PENDIENTES, HISTORIAL.";
    public static final String MSJ_SOLICITUD_CANCELADA_CLIENTE_EXITO = "Paseo cancelado exitosamente por el cliente";
    public static final String MSJ_ERROR_SOLICITUD_EN_CURSO_NO_CANCELABLE = "No se puede cancelar un paseo que ya se encuentra en curso.";
    public static final String TITULO_NOTIF_SOLICITUD_CANCELADA_CLIENTE = "Paseo cancelado por el cliente";

    // DIGITAL DOCUMENT TYPE
    public static final int ID_DOC_FOTO_PERFIL = 1;
    public static final int ID_DOC_FOTO_MASCOTA = 2;
    public static final int ID_DOC_ANTECEDENTE_POLICIAL = 3;
    public static final int ID_DOC_DOCUMENTO_IDENTIDAD = 4;

    public static final int STORAGE_PAR_EXPIRATION_MINUTES = 30;

    public static final String MSG_DESCARGA_FOTO_EXITOSA = "URL de documento generado exitosamente.";
    public static final String MSG_SUBIDA_ANTECEDENTES_EXITOSA = "Antecedentes policiales subidos exitosamente.";
    public static final String MSG_ELIMINAR_DOCUMENTO_EXITOSO = "Documento digital eliminado exitosamente.";

    // =========================================================================
    // TIPO ORIGEN TRAZA (SPRINT 3)
    // =========================================================================
    public static final int ID_ORIGEN_TRAZA_GPS_TIEMPO_REAL = 1;
    public static final int ID_ORIGEN_TRAZA_RUTA_INTERPOLADA = 2;
    public static final int ID_ORIGEN_TRAZA_CIERRE_ADMINISTRATIVO = 3;

    public static final String ORIGEN_TRAZA_GPS_TIEMPO_REAL = "GPS_TIEMPO_REAL";
    public static final String ORIGEN_TRAZA_RUTA_INTERPOLADA = "RUTA_INTERPOLADA";
    public static final String ORIGEN_TRAZA_CIERRE_ADMINISTRATIVO = "CIERRE_ADMINISTRATIVO";

    // =========================================================================
    // TELEMETRÍA Y SEGUIMIENTO GPS (SPRINT 3 - HU26, HU24)
    // =========================================================================
    public static final String MSJ_PUNTOS_TELEMETRIA_PROCESADOS = "Puntos de telemetría procesados y acumulados correctamente";
    public static final String MSJ_UBICACION_EN_VIVO_OBTENIDA = "Ubicación en tiempo real obtenida correctamente";
    public static final String MSJ_ESPERA_PRIMERA_SENAL_GPS = "A la espera de la primera señal GPS del paseador";
    public static final String MSJ_RECORRIDO_CONSOLIDADO_EXITO = "El paseo ha finalizado y el recorrido ha sido consolidado";
    public static final String MSJ_RECORRIDO_OBTENIDO_EXITO = "Recorrido histórico del paseo obtenido exitosamente";
    public static final String MSJ_SOLICITUD_DETALLE_OBTENIDO = "Detalle de la solicitud de paseo obtenido exitosamente";
    public static final String MSJ_ERROR_PASEO_NO_ACTIVO_GPS = "No se puede registrar telemetría porque el paseo no se encuentra en curso.";

    // =========================================================================
    // SPRINT 4: DOCUMENTOS, NOTIFICACIONES, REPORTES, PENALIDADES Y CALIFICACIONES
    // =========================================================================
    public static final int ID_DOC_EVIDENCIA_REPORTE = 5;

    public static final int ID_TIPO_NOTIFICACION_CALIFICACION_RECIBIDA = 7;
    public static final int ID_TIPO_NOTIFICACION_REPORTE_RECIBIDO = 8;
    public static final int ID_TIPO_NOTIFICACION_REPORTE_ACTUALIZADO = 9;
    public static final int ID_TIPO_NOTIFICACION_PENALIDAD_APLICADA = 10;
    public static final int ID_TIPO_NOTIFICACION_CUENTA_SANCIONADA = 11;

    // CATEGORIA REPORTE
    public static final int ID_CATEGORIA_REPORTE_MALTRATO = 1;
    public static final int ID_CATEGORIA_REPORTE_HORARIO = 2;
    public static final int ID_CATEGORIA_REPORTE_PASEO_INCOMPLETO = 3;
    public static final int ID_CATEGORIA_REPORTE_COMPORTAMIENTO = 4;
    public static final int ID_CATEGORIA_REPORTE_PAGO = 5;
    public static final int ID_CATEGORIA_REPORTE_OTRO = 6;

    // ESTADO REPORTE
    public static final int ID_ESTADO_REPORTE_PENDIENTE = 1;
    public static final int ID_ESTADO_REPORTE_EN_REVISION = 2;
    public static final int ID_ESTADO_REPORTE_RESUELTO = 3;
    public static final int ID_ESTADO_REPORTE_DESESTIMADO = 4;

    // CODIGOS TIPO PENALIDAD
    public static final String COD_PENALIDAD_CANCELACION_TARDIA_PASEADOR = "CANCELACION_TARDIA_PASEADOR";
    public static final String COD_PENALIDAD_CANCELACION_TARDIA_CLIENTE = "CANCELACION_TARDIA_CLIENTE";
    public static final String COD_PENALIDAD_NO_SHOW_PASEADOR = "NO_SHOW_PASEADOR";
    public static final String COD_PENALIDAD_NO_SHOW_CLIENTE = "NO_SHOW_CLIENTE";
    public static final String COD_PENALIDAD_FINALIZACION_ANTICIPADA = "FINALIZACION_ANTICIPADA";
    public static final String COD_PENALIDAD_TELEMETRIA_INSUFICIENTE = "TELEMETRIA_INSUFICIENTE";
    public static final String COD_PENALIDAD_REPORTE_GRAVE = "REPORTE_GRAVE_CONFIRMADO";

    // CALIFICACIONES Y OPINIONES (HU32, HU33, HU34)
    public static final int MIN_PUNTUACION_CALIFICACION = 1;
    public static final int MAX_PUNTUACION_CALIFICACION = 5;
    public static final int MIN_LONGITUD_OPINION = 5;
    public static final int MAX_LONGITUD_OPINION = 1000;

    public static final String TITULO_NOTIF_CALIFICACION_RECIBIDA = "¡Has recibido una nueva calificación!";
    public static final String MSJ_CALIFICACION_REGISTRADA_EXITO = "Calificación registrada exitosamente";
    public static final String MSJ_OPINION_REGISTRADA_EXITO = "Opinión registrada exitosamente";
    public static final String MSJ_CALIFICACIONES_PASEADOR_OBTENIDAS = "Calificaciones del paseador obtenidas exitosamente";
    public static final String MSJ_PASEADOR_SIN_CALIFICACIONES = "Aún no cuenta con calificaciones registradas.";
    public static final String MSJ_PASEADOR_CON_CALIFICACIONES = "Resumen de calificaciones obtenido exitosamente.";

    // SANCIONES Y PENALIDADES (HU40 + MOTOR DE PENALIDADES)
    public static final String TIPO_SANCION_TEMPORAL = "TEMPORAL";
    public static final String TIPO_SANCION_PERMANENTE = "PERMANENTE";

    public static final String ORIGEN_SANCION_MANUAL_ADMIN = "MANUAL_ADMIN";
    public static final String ORIGEN_SANCION_AUTOMATICO_PENALIDAD = "AUTOMATICO_PENALIDAD";

    public static final String ORIGEN_DETECCION_CANCELACION = "CANCELACION";
    public static final String ORIGEN_DETECCION_FINALIZACION = "FINALIZACION";
    public static final String ORIGEN_DETECCION_SCHEDULER = "SCHEDULER";
    public static final String ORIGEN_DETECCION_REPORTE = "REPORTE";

    public static final int UMBRAL_PUNTOS_SUSPENSION_24H = 4;
    public static final int HORAS_SUSPENSION_NIVEL_1 = 24;
    public static final int UMBRAL_PUNTOS_SUSPENSION_7D = 7;
    public static final int HORAS_SUSPENSION_NIVEL_2 = 168;
    public static final int UMBRAL_PUNTOS_SUSPENSION_30D = 10;
    public static final int HORAS_SUSPENSION_NIVEL_3 = 720;

    public static final String ROL_APLICABLE_AMBOS = "AMBOS";
    public static final String REFERENCIA_TIPO_USUARIO_SANCION = "USUARIO_SANCION";
    public static final String REFERENCIA_TIPO_USUARIO_PENALIDAD = "USUARIO_PENALIDAD";

    public static final String TITULO_NOTIF_PENALIDAD_APLICADA = "Has recibido una penalidad en tu cuenta";
    public static final String TITULO_NOTIF_CUENTA_SUSPENDIDA = "Tu cuenta ha sido suspendida temporalmente";
    public static final String TITULO_NOTIF_CUENTA_BLOQUEADA = "Tu cuenta ha sido bloqueada permanentemente";
    public static final String TITULO_NOTIF_SANCION_LEVANTADA = "Tu sanción ha sido levantada";
    public static final String TITULO_NOTIF_ALERTA_BLOQUEO_ADMIN = "Alerta de usuario con 10+ puntos de penalidad";

    public static final String MSJ_SANCION_REGISTRADA_EXITO = "Sanción aplicada exitosamente";
    public static final String MSJ_SANCION_LEVANTADA_EXITO = "Sanción levantada exitosamente";
    public static final String MSJ_SANCIONES_OBTENIDAS_EXITO = "Historial de sanciones obtenido exitosamente";
    public static final String MSJ_ESTADO_SANCIONES_OBTENIDO_EXITO = "Estado de sanciones y puntos obtenido exitosamente";

    // REPORTES E INCIDENCIAS (HU35/36, HU37)
    public static final int MAX_ARCHIVOS_EVIDENCIA_REPORTE = 5;
    public static final String REFERENCIA_TIPO_REPORTE_INCIDENCIA = "REPORTE_INCIDENCIA";

    public static final String TITULO_NOTIF_REPORTE_RECIBIDO_USUARIO = "Hemos recibido tu reporte";
    public static final String TITULO_NOTIF_REPORTE_RECIBIDO_ADMIN = "Nuevo reporte de incidencia registrado";
    public static final String TITULO_NOTIF_REPORTE_ACTUALIZADO = "Actualización sobre tu reporte";

    public static final String MSJ_REPORTE_REGISTRADO_EXITO = "Reporte registrado exitosamente";
    public static final String MSJ_REPORTES_OBTENIDOS_EXITO = "Reportes obtenidos exitosamente";
    public static final String MSJ_REPORTE_DETALLE_OBTENIDO_EXITO = "Detalle del reporte obtenido exitosamente";
    public static final String MSJ_REPORTE_GESTIONADO_EXITO = "Reporte gestionado exitosamente";

    // APPLICATION PARAMETER / CODIGO ADMINISTRADOR
    public static final String APP_PARAM_ADMIN_CODE = "admin_code";
    public static final int MIN_LONGITUD_CODIGO_ADMIN = 6;
    public static final int MAX_LONGITUD_CODIGO_ADMIN = 100;
    public static final String MSJ_CODIGO_ADMIN_VALIDO = "Código de administrador validado exitosamente";
    public static final String MSJ_CODIGO_ADMIN_OBTENIDO = "Código de administrador obtenido exitosamente";
    public static final String MSJ_CODIGO_ADMIN_ACTUALIZADO = "Código de administrador actualizado exitosamente";
}
