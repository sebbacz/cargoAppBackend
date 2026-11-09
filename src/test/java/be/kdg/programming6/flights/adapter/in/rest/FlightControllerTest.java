package be.kdg.programming6.flights.adapter.in.rest;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.DelayId;
import be.kdg.programming6.flights.domain.DelayType;
import be.kdg.programming6.flights.domain.Flight;
import be.kdg.programming6.flights.domain.exception.FlightNotFoundException;
import be.kdg.programming6.flights.domain.exception.LoadNotFinalisedException;
import be.kdg.programming6.flights.domain.readmodel.FlightOverview;
import be.kdg.programming6.flights.port.in.ChangeDelayUseCase;
import be.kdg.programming6.flights.port.in.FlightOverviewQuery;
import be.kdg.programming6.flights.port.in.FlightQuery;
import be.kdg.programming6.flights.port.in.RecordActualArrivalUseCase;
import be.kdg.programming6.flights.port.in.RecordActualDepartureCommand;
import be.kdg.programming6.flights.port.in.RecordActualDepartureUseCase;
import be.kdg.programming6.flights.port.in.RegisterDelayCommand;
import be.kdg.programming6.flights.port.in.RegisterDelayUseCase;
import be.kdg.programming6.flights.port.in.RemoveDelayUseCase;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(FlightController.class)
class FlightControllerTest {

    private static final LocalDate DAY = LocalDate.of(2026, 1, 9);
    private static final FlightId FLIGHT_ID = new FlightId("HJ221", DAY, new AirportCode("BRU"));
    private static final OffsetDateTime STD = OffsetDateTime.of(DAY, LocalTime.of(6, 45), ZoneOffset.UTC);
    private static final OffsetDateTime STA = STD.plusHours(3);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FlightQuery flightQuery;
    @MockitoBean
    private FlightOverviewQuery flightOverviewQuery;
    @MockitoBean
    private RegisterDelayUseCase registerDelayUseCase;
    @MockitoBean
    private ChangeDelayUseCase changeDelayUseCase;
    @MockitoBean
    private RemoveDelayUseCase removeDelayUseCase;
    @MockitoBean
    private RecordActualDepartureUseCase recordActualDepartureUseCase;
    @MockitoBean
    private RecordActualArrivalUseCase recordActualArrivalUseCase;

    @Test
    void listFlightsShouldReturnEveryFlightOfTheOverview() throws Exception {
        // Arrange
        given(flightOverviewQuery.listFlights()).willReturn(List.of(
                FlightOverview.scheduled(FLIGHT_ID, new AirportCode("ATH"), "SXBAA", STD, STA)));

        // Act & Assert
        mockMvc.perform(get("/api/flights")
                        .with(jwt())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].flightNumber").value("HJ221"))
                .andExpect(jsonPath("$[0].arrivalAirport").value("ATH"))
                .andExpect(jsonPath("$[0].state").value("SCHEDULED"));
    }

    @Test
    void getFlightShouldReturnTheFlightWithItsDelays() throws Exception {
        // Arrange
        given(flightQuery.getFlight(FLIGHT_ID))
                .willReturn(Flight.schedule(FLIGHT_ID, STD, STA, new AirportCode("ATH"), "SXBAA"));

        // Act & Assert
        mockMvc.perform(get("/api/flights/{flightNumber}/{date}/{airport}", "HJ221", DAY, "BRU")
                        .with(jwt())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.flightNumber").value("HJ221"))
                .andExpect(jsonPath("$.departureAirport").value("BRU"))
                .andExpect(jsonPath("$.aircraftRegistration").value("SXBAA"))
                .andExpect(jsonPath("$.delays", hasSize(0)));
    }

    @Test
    void nonExistentFlightShouldReturnNotFound() throws Exception {
        // Arrange
        given(flightQuery.getFlight(FLIGHT_ID)).willThrow(new FlightNotFoundException(FLIGHT_ID));

        // Act & Assert
        mockMvc.perform(get("/api/flights/{flightNumber}/{date}/{airport}", "HJ221", DAY, "BRU")
                        .with(jwt())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void invalidAirportCodeShouldReturnBadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/flights/{flightNumber}/{date}/{airport}", "HJ221", DAY, "bru")
                        .with(jwt())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerDelayShouldReturnCreatedWithTheDelayId() throws Exception {
        // Arrange
        DelayId delayId = new DelayId(UUID.randomUUID());
        given(registerDelayUseCase.register(any(RegisterDelayCommand.class))).willReturn(delayId);

        // Act
        mockMvc.perform(post("/api/flights/{flightNumber}/{date}/{airport}/delays", "HJ221", DAY, "BRU")
                        .with(jwt())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                { "type": "departure", "code": "93", "minutes": 15, "description": "late inbound aircraft" }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.delayId").value(delayId.value().toString()));

        // Assert
        ArgumentCaptor<RegisterDelayCommand> captor = ArgumentCaptor.forClass(RegisterDelayCommand.class);
        verify(registerDelayUseCase).register(captor.capture());
        assertEquals(FLIGHT_ID, captor.getValue().flightId());
        assertEquals(DelayType.DEPARTURE, captor.getValue().type());
        assertEquals(15, captor.getValue().minutes());
    }

    @Test
    void registerDelayWithoutDescriptionShouldReturnBadRequest() throws Exception {
        // Act
        mockMvc.perform(post("/api/flights/{flightNumber}/{date}/{airport}/delays", "HJ221", DAY, "BRU")
                        .with(jwt())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                { "type": "departure", "code": "93", "minutes": 15 }
                                """))
                .andExpect(status().isBadRequest());

        // Assert
        verify(registerDelayUseCase, never()).register(any(RegisterDelayCommand.class));
    }

    @Test
    void departureBeforeTheLoadIsFinalShouldReturnConflict() throws Exception {
        // Arrange
        doThrow(new LoadNotFinalisedException())
                .when(recordActualDepartureUseCase)
                .recordDeparture(any(RecordActualDepartureCommand.class));

        // Act & Assert
        mockMvc.perform(post("/api/flights/{flightNumber}/{date}/{airport}/actual-departure", "HJ221", DAY, "BRU")
                        .with(jwt())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                { "time": "2026-01-09T06:50:00Z" }
                                """))
                .andExpect(status().isConflict());
    }
}
