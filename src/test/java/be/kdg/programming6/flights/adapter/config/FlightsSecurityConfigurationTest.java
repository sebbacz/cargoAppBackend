package be.kdg.programming6.flights.adapter.config;

import be.kdg.programming6.flights.adapter.in.rest.FlightController;
import be.kdg.programming6.flights.adapter.in.rest.FlightPolicyController;
import be.kdg.programming6.flights.domain.DelayId;
import be.kdg.programming6.flights.domain.FlightPolicy;
import be.kdg.programming6.flights.port.in.ChangeDelayUseCase;
import be.kdg.programming6.flights.port.in.FlightOverviewQuery;
import be.kdg.programming6.flights.port.in.FlightPolicyQuery;
import be.kdg.programming6.flights.port.in.FlightQuery;
import be.kdg.programming6.flights.port.in.RecordActualArrivalUseCase;
import be.kdg.programming6.flights.port.in.RecordActualDepartureUseCase;
import be.kdg.programming6.flights.port.in.RegisterDelayCommand;
import be.kdg.programming6.flights.port.in.RegisterDelayUseCase;
import be.kdg.programming6.flights.port.in.RemoveDelayUseCase;
import be.kdg.programming6.flights.port.in.UpdateFlightPolicyUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(controllers = {FlightController.class, FlightPolicyController.class})
@Import(FlightsSecurityConfiguration.class)
class FlightsSecurityConfigurationTest {

    private static final SimpleGrantedAuthority FLIGHT_PLANNER = new SimpleGrantedAuthority("ROLE_flight_planner");
    private static final SimpleGrantedAuthority LOAD_PLANNER = new SimpleGrantedAuthority("ROLE_load_planner");
    private static final SimpleGrantedAuthority ADMIN = new SimpleGrantedAuthority("ROLE_admin");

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
    @MockitoBean
    private FlightPolicyQuery flightPolicyQuery;
    @MockitoBean
    private UpdateFlightPolicyUseCase updateFlightPolicyUseCase;

    @Test
    void listingFlightsWithoutATokenShouldBeUnauthorized() throws Exception {
        mockMvc.perform(get("/api/flights"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listingFlightsWithoutARoleShouldBeForbidden() throws Exception {
        mockMvc.perform(get("/api/flights").with(jwt()))
                .andExpect(status().isForbidden());
    }

    @Test
    void aLoadPlannerShouldListTheFlights() throws Exception {
        mockMvc.perform(get("/api/flights").with(jwt().authorities(LOAD_PLANNER)))
                .andExpect(status().isOk());
    }

    @Test
    void aFlightPlannerShouldRegisterADelay() throws Exception {
        // Arrange
        given(registerDelayUseCase.register(any(RegisterDelayCommand.class))).willReturn(DelayId.generate());

        // Act & Assert
        mockMvc.perform(registerDelay().with(jwt().authorities(FLIGHT_PLANNER)))
                .andExpect(status().isCreated());
    }

    @Test
    void aLoadPlannerShouldNotRegisterADelay() throws Exception {
        mockMvc.perform(registerDelay().with(jwt().authorities(LOAD_PLANNER)))
                .andExpect(status().isForbidden());
    }

    @Test
    void aFlightPlannerShouldNotReadTheFlightPolicy() throws Exception {
        mockMvc.perform(get("/api/admin/flight-policy").with(jwt().authorities(FLIGHT_PLANNER)))
                .andExpect(status().isForbidden());
    }

    @Test
    void anAdminShouldReadTheFlightPolicy() throws Exception {
        // Arrange
        given(flightPolicyQuery.flightPolicy()).willReturn(FlightPolicy.defaults());

        // Act & Assert
        mockMvc.perform(get("/api/admin/flight-policy").with(jwt().authorities(ADMIN)))
                .andExpect(status().isOk());
    }

    private MockHttpServletRequestBuilder registerDelay() {
        return post("/api/flights/{flightNumber}/{date}/{airport}/delays", "HJ221", "2026-01-09", "BRU")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "type": "departure", "code": "93", "minutes": 15, "description": "late inbound aircraft" }
                        """);
    }
}
