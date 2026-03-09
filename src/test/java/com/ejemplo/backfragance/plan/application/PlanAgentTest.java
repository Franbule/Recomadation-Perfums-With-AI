package com.ejemplo.backfragance.plan.application;

import com.ejemplo.backfragance.catalog.ports.LlmClient;
import com.ejemplo.backfragance.model.PlanResponse;
import com.ejemplo.backfragance.model.PlanResponse.PlanEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanAgentTest {

    @Mock
    private LlmClient llmClient;

    private PlanAgent planAgent;

    @BeforeEach
    void setUp() {
        planAgent = new PlanAgent(llmClient);
    }

    @Test
    void analyzePlan_shouldReturnTrabajo_whenLlmReturnsTrabajo() {
        when(llmClient.generate(anyString()))
                .thenReturn("{\"plan\": \"trabajo\", \"description\": \"Voy a la oficina\"}");

        PlanResponse result = planAgent.analyzePlan("Voy a trabajar");

        assertEquals(PlanEnum.TRABAJO, result.getPlan());
    }

    @Test
    void analyzePlan_shouldReturnCitaRomantica_whenLlmReturnsCitaRomantica() {
        when(llmClient.generate(anyString()))
                .thenReturn("{\"plan\": \"cita romantica\", \"description\": \"Cena con mi pareja\"}");

        PlanResponse result = planAgent.analyzePlan("Tengo una cita");

        assertEquals(PlanEnum.CITA_ROMANTICA, result.getPlan());
    }

    @Test
    void analyzePlan_shouldReturnEnCasita_whenLlmReturnsEnCasita() {
        when(llmClient.generate(anyString()))
                .thenReturn("{\"plan\": \"en casita\", \"description\": \"Ver películas en casa\"}");

        PlanResponse result = planAgent.analyzePlan("Me quedo en casa");

        assertEquals(PlanEnum.EN_CASITA, result.getPlan());
    }

    @Test
    void analyzePlan_shouldReturnGym_whenLlmReturnsGym() {
        when(llmClient.generate(anyString()))
                .thenReturn("{\"plan\": \"gym\", \"description\": \"Entrenamiento en el gimnasio\"}");

        PlanResponse result = planAgent.analyzePlan("Voy a hacer ejercicio");

        assertEquals(PlanEnum.GYM, result.getPlan());
    }

    @Test
    void analyzePlan_shouldReturnFiesta_whenLlmReturnsFiesta() {
        when(llmClient.generate(anyString()))
                .thenReturn("{\"plan\": \"fiesta\", \"description\": \"Fiesta en discoteca\"}");

        PlanResponse result = planAgent.analyzePlan("Salgo de fiesta");

        assertEquals(PlanEnum.FIESTA, result.getPlan());
    }

    @Test
    void analyzePlan_shouldReturnTrabajo_whenPlanIsUnknown() {
        when(llmClient.generate(anyString()))
                .thenReturn("{\"plan\": \"desconocido\", \"description\": \"Otra actividad\"}");

        PlanResponse result = planAgent.analyzePlan("Algo random");

        assertEquals(PlanEnum.TRABAJO, result.getPlan());
    }

    @Test
    void analyzePlan_shouldReturnTrabajo_whenJsonIsInvalid() {
        when(llmClient.generate(anyString()))
                .thenReturn("invalid json response");

        PlanResponse result = planAgent.analyzePlan("test");

        assertEquals(PlanEnum.TRABAJO, result.getPlan());
    }

    @Test
    void analyzePlan_shouldReturnTrabajo_whenJsonHasNoPlanField() {
        when(llmClient.generate(anyString()))
                .thenReturn("{\"description\": \"sin plan\"}");

        PlanResponse result = planAgent.analyzePlan("test");

        assertEquals(PlanEnum.TRABAJO, result.getPlan());
    }

    @Test
    void analyzePlan_shouldHandleJsonWithMarkdown() {
        when(llmClient.generate(anyString()))
                .thenReturn("```json\n{\"plan\": \"fiesta\", \"description\": \"Salida\"}\n```");

        PlanResponse result = planAgent.analyzePlan("test");

        assertEquals(PlanEnum.FIESTA, result.getPlan());
    }

    @Test
    void analyzePlan_shouldTrimWhitespace() {
        when(llmClient.generate(anyString()))
                .thenReturn("{\"plan\": \"  gym  \", \"description\": \"Entreno\"}");

        PlanResponse result = planAgent.analyzePlan("test");

        assertEquals(PlanEnum.GYM, result.getPlan());
    }

    @Test
    void analyzePlan_shouldReturnTrabajo_whenLlmThrowsException() {
        when(llmClient.generate(anyString()))
                .thenThrow(new RuntimeException("LLM error"));

        PlanResponse result = planAgent.analyzePlan("test");

        assertEquals(PlanEnum.TRABAJO, result.getPlan());
    }

}
