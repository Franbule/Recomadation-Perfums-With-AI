# Back-Fragrance — Visión de Negocio

## ¿Qué es Back-Fragrance?

Back-Fragrance es el motor de inteligencia artificial que impulsa las recomendaciones personalizadas de perfume de la experiencia Fragrance. A partir de unos pocos datos sobre la persona —su actitud, su plan del día y su estilo— el sistema selecciona de forma automática los 6 perfumes del catálogo Zara que mejor encajan con ese perfil en ese momento concreto.

El resultado es una experiencia de asesoramiento de perfumería que antes requería la intervención de un experto, ahora disponible de forma instantánea y escalable a cualquier volumen de usuarios.

---

## Problema que resuelve

Elegir un perfume es una decisión compleja. Los usuarios se enfrentan a catálogos extensos sin saber por dónde empezar, y las recomendaciones genéricas ("los más vendidos") no conectan con las necesidades individuales de cada momento.

Back-Fragrance elimina esa fricción: en lugar de mostrar un catálogo, hace las preguntas correctas y entrega una selección de alta precisión.

---

## Propuesta de valor única

**Modelo de Recomendación Híbrido**

Back-Fragrance combina dos tipos de inteligencia:

- **Precisión matemática** — Algoritmo de distancia euclidiana que calcula objetivamente qué perfumes son más similares al perfil ideal del usuario
- **Inteligencia emocional** — Modelo de lenguaje (LLM) que refina la selección captando matices subjetivos que las matemáticas no pueden expresar

Esta combinación garantiza que las recomendaciones no solo sean técnicamente precisas, sino también emocionalmente coherentes con el estado de ánimo y contexto del usuario.

| Para el usuario final                                    | Para el negocio                                         |
|----------------------------------------------------------|---------------------------------------------------------|
| Recomendación personalizada en segundos                  | Aumento del ticket medio al guiar la compra             |
| Sin necesidad de conocer el mundo del perfume            | Reducción del tiempo de decisión en el punto de venta   |
| Experiencia adaptada a su estado de ánimo y contexto     | Datos de preferencias para análisis y segmentación      |
| También disponible para niños con un flujo propio        | Diferenciación competitiva frente a catálogos estáticos |
| Ajuste automático por estación del año                   | Recomendaciones siempre relevantes y contextualizadas   |

---

## Cómo funciona (sin tecnicismos)

### ¡Flujo de ejecución!
```mermaid
    flowchart TD
    Start([Usuario responde el cuestionario]) --> Decision{Adulto o niño}

    Decision -->|Adulto| FaseA[Fase A: Filtrado por género<br/>MAN - WOMAN]
    Decision -->|Niño| FaseAKids[Fase A: Filtrado por género<br/>BOY - GIRL]

    FaseA --> FaseB[Fase B: Perfil ideal<br/>Vector matemático del usuario]
    FaseAKids --> MapeoConceptual[Mapeo conceptual<br/>Color, superhéroe, animal favorito]

    FaseB --> Details1[Matrices: Actitud, Plan, Look,<br/>Estación detectada por servidor<br/>construyen el perfume ideal<br/>Promedio de acordes olfativos<br/>en base a fragrantica.es]

    Details1 --> FaseC[Fase C: Distancia euclidiana<br/>Top 15 perfumes más cercanos]

    FaseC --> Formula[d U P = raíz cuadrada suma ui - pi al cuadrado]

    Formula --> FaseD[Fase D: Refinamiento por IA<br/>LLM elige el Top 6 finalistas]

    MapeoConceptual --> AsociacionIA[Asociación creativa por IA<br/>Conexión gustos fragancia]

    AsociacionIA --> RecommendationKids[Recomendación infantil<br/>Sin cálculo de distancias]

    FaseD --> ResultadoFinal[Top 6 con score de afinidad<br/>JSON con puntuación hasta 100%]

    ResultadoFinal --> End([Recomendación mostrada<br/>al usuario en el frontend])
    RecommendationKids --> End

    style FaseA fill:#c8e6c9
    style FaseB fill:#c8e6c9
    style FaseC fill:#c8e6c9
    style FaseD fill:#ffccbc
    style Details1 fill:#c8e6c9
    style Formula fill:#c8e6c9
    style ResultadoFinal fill:#ffccbc

    style FaseAKids fill:#ffe0b2
    style MapeoConceptual fill:#ffe0b2
    style AsociacionIA fill:#ffe0b2
    style RecommendationKids fill:#ffe0b2

    style Decision fill:#e1bee7
    style Start fill:#e1bee7
    style End fill:#e1bee7
```

**Leyenda:**
- 🟢 Verde: Flujo adultos (matemático + IA)
- 🟠 Naranja: Flujo niños (cualitativo)
- 🟣 Morado: Entrada / Salida

### Recomendación para adultos — Proceso en 4 fases

El sistema ejecuta un proceso sofisticado, pero transparente al usuario:

#### 1. Filtrado inicial por género
A partir del género seleccionado (hombre/mujer), el sistema descarta automáticamente todos los perfumes no aplicables, optimizando la búsqueda desde el primer momento.

#### 2. Construcción del "Perfil Ideal"
El sistema combina tres señales del usuario:

- **Actitud** — cómo se siente en ese momento (seguridad, sofisticación, relajación, energía, coquetería, atrevimiento)
- **Plan** — qué va a hacer (trabajo, cita romántica, fiesta, gym, tarde en casa)
- **Look** — cómo va vestido, analizado a partir de una foto o descripción (casual, elegante, deportivo, urbano, hippie)

Con estas respuestas, el sistema calcula un "vector de perfume ideal" que representa matemáticamente las características olfativas perfectas para ese usuario en ese momento.

**Personalización estacional automática:** El sistema detecta automáticamente el mes actual del servidor y ajusta las recomendaciones para que sean apropiadas a la estación (invierno, primavera, verano u otoño), asegurando que los perfumes recomendados sean estacionalmente adecuados.

#### 3. Selección de los 15 candidatos más cercanos
Mediante un cálculo de similitud (distancia euclidiana), el sistema compara el perfil ideal con todos los perfumes del catálogo, identificando los 15 que tienen las características más próximas.

Las variables que se evalúan son:
- **Acordes olfativos** — Notas amaderadas, cítricas, florales, frutales, dulces
- **Momento del día** — Día o Noche
- **Estación** — Afinidad con la época del año
- **Proyección** — Intensidad de la estela del perfume
- **Longevidad** — Duración en la piel

Una distancia de 0 indicaría una coincidencia exacta con el perfil ideal.

#### 4. Refinamiento por Inteligencia Artificial
Los 15 mejores candidatos se envían a un modelo de lenguaje avanzado junto con el perfil cualitativo del usuario. La misión de la IA es actuar como un experto perfumista que evalúa matices subjetivos presentes en las descripciones que las matemáticas no pueden captar.

**Resultado final:** Los 6 perfumes finalistas, cada uno con una puntuación de afinidad que puede llegar hasta el 100%.

### Recomendación para niños — Proceso creativo

El flujo para niños es completamente diferente y no utiliza cálculos matemáticos, ya que las fragancias infantiles son más lineales y el contexto de uso es distinto.

**Mapeo conceptual:** La IA recibe directamente el catálogo infantil y los gustos del niño:
- Color favorito
- Superhéroe o personaje preferido
- Animal favorito

**Asociación creativa:** El sistema busca conexiones imaginativas entre estas preferencias y las fragancias disponibles.

*Ejemplo:* "Si le gusta Spider-Man y el color rojo, se recomienda una fragancia con notas energéticas y envase dinámico."

### Análisis inteligente del estilo

El sistema puede analizar una fotografía del atuendo del usuario y clasificar automáticamente su estilo. Esto permite ofrecer recomendaciones precisas aunque el usuario no sepa cómo describir cómo va vestido.

---

## Catálogo y datos

El motor trabaja exclusivamente con el catálogo de perfumes de **Zara**, organizado en cuatro líneas:

- Perfumes de hombre
- Perfumes de mujer
- Perfumes para niño
- Perfumes para niña

### Fuente de datos

Cada perfume en el catálogo está caracterizado utilizando información de **Fragrantica.es**, la referencia mundial en información olfativa. Las características incluyen:

- Notas olfativas principales (acordes)
- Intensidad de proyección
- Durabilidad
- Momento del día recomendado
- Estación apropiada

**Proceso de curación manual:** Dado que Fragrantica.es está protegida legalmente (Cloudflare, protección anti-scraping, rate limiting que bloquearía la IP), la extracción de datos fue realizada mediante un agente de IA y posteriormente revisada manualmente perfume por perfume para garantizar la precisión de la información.

Estas características meticulosamente curadas son las que permiten al sistema hacer una selección precisa en lugar de aleatoria.

---

## Seguridad y control de acceso

El servicio está protegido mediante clave de API, de forma que solo las aplicaciones autorizadas pueden realizar consultas. Adicionalmente, existe un sistema de control de tráfico que limita el número de peticiones por usuario para garantizar la disponibilidad del servicio.

---

## Trazabilidad y analítica

Cada recomendación generada queda registrada de forma asíncrona. Esto permite:

- Analizar qué perfiles de usuario se repiten más
- Identificar qué perfumes se recomiendan con mayor frecuencia
- Detectar patrones por estación, género o tipo de ocasión
- Evaluar la efectividad del modelo híbrido (matemáticas + IA)
- Alimentar futuras mejoras del algoritmo con datos reales de uso

---

## Escalabilidad

El servicio está diseñado para crecer. La arquitectura basada en eventos permite procesar miles de recomendaciones simultáneas sin degradar la experiencia. El despliegue en contenedores facilita escalar horizontalmente en función de la demanda, por ejemplo durante campañas o picos estacionales como Navidad o San Valentín.

---

## Estado actual

El servicio está desplegado en producción y en evolución activa. La rama de desarrollo actual incorpora mejoras en el sistema de mensajería asíncrona para garantizar que ningún dato de recomendación se pierda incluso ante fallos transitorios de infraestructura.

---

## Arquitectura tecnológica (vista ejecutiva)

- **Backend:** Spring Boot + Spring AI
- **Motor de IA:** OpenRouter (modelos LLM: Gemini/Llama)
- **Algoritmo matemático:** Distancia Euclidiana para cálculo de similitud
- **Deployment:** Railway
- **Almacenamiento:** JSON estructurado con transformación en tiempo de carga para legibilidad humana y procesamiento automático