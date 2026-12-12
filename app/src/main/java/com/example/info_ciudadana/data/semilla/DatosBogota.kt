package com.example.info_ciudadana.data.semilla

data class SemillaCategoria(
    val nombre: String,
    val descripcion: String,
    val preguntas: List<SemillaPregunta>
)

data class SemillaPregunta(
    val texto: String,
    val palabrasClave: String,
    val respuesta: String
)

object DatosBogota {

    private fun pregunta(texto: String, palabrasClave: String, respuesta: String) =
        SemillaPregunta(texto, palabrasClave, respuesta)

    val categorias = listOf(
        SemillaCategoria(
            nombre = "Trámites y documentos",
            descripcion = "Cédula, certificados y documentos oficiales",
            preguntas = listOf(
                pregunta(
                    texto = "¿Cómo saco la cédula por primera vez?",
                    palabrasClave = "cedula, documento, identidad, primera vez, registraduria",
                    respuesta = "La cédula se tramita en la Registraduría Nacional del Estado Civil. " +
                        "Agenda la cita en www.registraduria.gov.co o en la sede más cercana y lleva tu registro civil de nacimiento."
                ),
                pregunta(
                    texto = "¿Dónde pido un certificado de residencia?",
                    palabrasClave = "residencia, certificado, direccion, vivienda",
                    respuesta = "El certificado de residencia se solicita en la alcaldía local de tu localidad " +
                        "o en la Superintendencia de Notariado y Registro, según el tipo de certificado."
                ),
                pregunta(
                    texto = "¿Cómo actualizo mis datos personales?",
                    palabrasClave = "actualizar, datos, direccion, telefono, correo",
                    respuesta = "Actualiza tus datos de identificación en la Registraduría y los datos de contacto " +
                        "en la entidad que presta el servicio (EPS, banco o empresa de servicios públicos)."
                )
            )
        ),
        SemillaCategoria(
            nombre = "Transporte",
            descripcion = "TransMilenio, SITP, bicicletas y movilidad",
            preguntas = listOf(
                pregunta(
                    texto = "¿Cómo recargo mi tarjeta TuLlave?",
                    palabrasClave = "tullave, recargar, saldo, tarjeta, bus, transmilenio, sitp",
                    respuesta = "Puedes recargar la tarjeta TuLlave en taquillas y máquinas de las estaciones, " +
                        "en supermercados autorizados y por la aplicación TuLlave."
                ),
                pregunta(
                    texto = "¿Cómo registro mi bicicleta?",
                    palabrasClave = "bicicleta, bici, registro, robo, movilidad",
                    respuesta = "Registra tu bicicleta en el programa BiciRegistro de la Secretaría de Movilidad " +
                        "para reportar robos y facilitar su recuperación."
                ),
                pregunta(
                    texto = "¿Dónde reporto un accidente de tránsito?",
                    palabrasClave = "accidente, choque, transito, reportar, grua, herido",
                    respuesta = "Comunícate con la línea 123 y con la Secretaría de Movilidad. " +
                        "Si hay heridos, la línea 123 coordina la ambulancia."
                )
            )
        ),
        SemillaCategoria(
            nombre = "Salud",
            descripcion = "EPS, citas médicas y urgencias",
            preguntas = listOf(
                pregunta(
                    texto = "¿Cómo agendo una cita médica?",
                    palabrasClave = "cita, medico, salud, eps, agendar, doctor",
                    respuesta = "Agenda la cita con tu EPS por su línea de atención o su aplicación. " +
                        "Para una urgencia vital llama al 123."
                ),
                pregunta(
                    texto = "¿Qué hago si mi EPS niega un servicio?",
                    palabrasClave = "eps, niega, negar, servicio, queja, reclamo",
                    respuesta = "Presenta un derecho de petición ante la EPS. Si no responde, acude a la " +
                        "Superintendencia Nacional de Salud en www.supersalud.gov.co."
                ),
                pregunta(
                    texto = "¿Dónde pido ayuda en salud mental?",
                    palabrasClave = "salud mental, psicologia, emocional, crisis, tristeza, depresion, ansiedad, suicidio",
                    respuesta = "La línea 106 atiende crisis de salud mental en Bogotá las 24 horas."
                )
            )
        ),
        SemillaCategoria(
            nombre = "Impuestos y pagos",
            descripcion = "Predial, vehículos y obligaciones",
            preguntas = listOf(
                pregunta(
                    texto = "¿Cómo pago el impuesto predial?",
                    palabrasClave = "predial, impuesto, pago, vivienda, recibo, hacienda",
                    respuesta = "Consulta el recibo y paga en la Secretaría Distrital de Hacienda, " +
                        "en bancos autorizados o en su portal web con el número de predio."
                ),
                pregunta(
                    texto = "¿Dónde consulto mis deudas pendientes?",
                    palabrasClave = "deuda, deudas, mora, consultar, paz y salvo, hacienda",
                    respuesta = "Consulta tus obligaciones en el portal de la Secretaría Distrital de Hacienda " +
                        "con tu número de identificación."
                ),
                pregunta(
                    texto = "¿Cómo pago el impuesto de mi vehículo?",
                    palabrasClave = "vehiculo, carro, moto, impuesto, soat, pago",
                    respuesta = "El impuesto automotor se paga en la Secretaría Distrital de Hacienda o en bancos autorizados. " +
                        "El SOAT se compra con tu aseguradora."
                )
            )
        ),
        SemillaCategoria(
            nombre = "Servicios públicos",
            descripcion = "Agua, energía, gas e internet",
            preguntas = listOf(
                pregunta(
                    texto = "¿Cómo reporto una fuga de agua?",
                    palabrasClave = "fuga, agua, daño, reportar, acueducto, eaab",
                    respuesta = "Reporta la fuga a la línea 116 de la EAAB o por su aplicación. " +
                        "Indica la dirección exacta."
                ),
                pregunta(
                    texto = "¿Qué hago si no tengo luz?",
                    palabrasClave = "luz, energia, apagon, codensa, enel, electricidad",
                    respuesta = "Verifica si el corte es programado. Si no lo es, reporta la falla a Enel Colombia " +
                        "por su línea de atención o su aplicación."
                ),
                pregunta(
                    texto = "¿Qué hago si huelo gas?",
                    palabrasClave = "gas, olor, fuga, emergencia, revision",
                    respuesta = "Si hueles gas, cierra la llave, ventila el lugar y llama a la línea 123 " +
                        "y a tu empresa de gas. No enciendas interruptores."
                )
            )
        )
    )
}
