package com.flivo.core.data

import com.flivo.core.model.Faq

object FaqSamples {
    val samples: List<Faq> = listOf(
        Faq(
            question = "¿Dónde veo lo que debo?",
            answer = "En Inicio ves tu total pendiente. En Mis fiados ves el detalle de cada tienda: productos, monto, saldo, fecha de vencimiento y estado."
        ),
        Faq(
            question = "¿Puedo tener fiados en varias tiendas?",
            answer = "Sí. Con tu mismo número de celular, cada tienda que te registre aparece en tu cuenta."
        ),
        Faq(
            question = "¿Qué es mi límite de crédito?",
            answer = "Es el monto máximo que una tienda te permite deber. En cada tienda ves cuánto usaste y cuánto te queda disponible."
        ),
        Faq(
            question = "¿Cómo pago mi deuda?",
            answer = "Los pagos se hacen en la tienda, en efectivo, Yape, Plin u otro medio que acepte. La tienda lo registra y lo ves en Pagos con fecha, monto y método."
        ),
        Faq(
            question = "¿Qué es mi score de pagador?",
            answer = "Es un puntaje de 0 a 100 que refleja qué tan puntual pagas. Sube si pagas a tiempo y baja si te atrasas."
        ),
        Faq(
            question = "¿Qué hago si veo un error en mi fiado?",
            answer = "Habla con la tienda para que lo revise. Si no lo resuelven, toca \"Escríbenos\"."
        ),
        Faq(
            question = "¿Cómo recupero mi contraseña?",
            answer = "En el inicio de sesión toca \"¿Olvidaste tu contraseña?\" y sigue los pasos con tu número."
        )
    )
}
