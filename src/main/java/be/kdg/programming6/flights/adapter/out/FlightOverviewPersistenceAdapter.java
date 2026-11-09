package be.kdg.programming6.flights.adapter.out;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.FlightState;
import be.kdg.programming6.flights.domain.readmodel.FlightOverview;
import be.kdg.programming6.flights.port.out.FlightOverviewPort;
import be.kdg.programming6.flights.port.out.ProjectedEventPort;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
class FlightOverviewPersistenceAdapter implements FlightOverviewPort, ProjectedEventPort {

    private final FlightOverviewJpaRepository flightOverviewRepository;
    private final ProjectedEventJpaRepository projectedEventRepository;

    FlightOverviewPersistenceAdapter(FlightOverviewJpaRepository flightOverviewRepository,
                                     ProjectedEventJpaRepository projectedEventRepository) {
        this.flightOverviewRepository = flightOverviewRepository;
        this.projectedEventRepository = projectedEventRepository;
    }

    @Override
    public Optional<FlightOverview> load(FlightId flightId) {
        return findEntity(flightId).map(this::toFlightOverview);
    }

    @Override
    public List<FlightOverview> loadAll() {
        return flightOverviewRepository.findAllByOrderByStdAsc().stream()
                .map(this::toFlightOverview)
                .toList();
    }

    // an existing row keeps its id, so saving it again updates it
    @Override
    public void save(FlightOverview overview) {
        FlightId flightId = overview.flightId();
        UUID id = findEntity(flightId).map(FlightOverviewJpaEntity::getId).orElseGet(UUID::randomUUID);
        flightOverviewRepository.save(new FlightOverviewJpaEntity(id, flightId.flightNumber(),
                flightId.scheduledDepartureDate(), flightId.departureAirport().code(),
                overview.arrivalAirport().code(), overview.aircraftRegistration(), overview.state().name(),
                overview.std(), overview.sta(), overview.etd(), overview.eta(), overview.atd(), overview.ata(),
                overview.loadFinalised()));
    }

    @Override
    public void delete(FlightId flightId) {
        flightOverviewRepository.deleteByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
                flightId.flightNumber(), flightId.scheduledDepartureDate(), flightId.departureAirport().code());
    }

    @Override
    public void deleteAllFlightOverviews() {
        flightOverviewRepository.deleteAllInBatch();
    }

    @Override
    public boolean isProjected(UUID eventId) {
        return projectedEventRepository.existsById(eventId);
    }

    @Override
    public void markProjected(UUID eventId) {
        projectedEventRepository.save(new ProjectedEventJpaEntity(eventId));
    }

    @Override
    public void forgetAllProjectedEvents() {
        projectedEventRepository.deleteAllInBatch();
    }

    private Optional<FlightOverviewJpaEntity> findEntity(FlightId flightId) {
        return flightOverviewRepository.findByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
                flightId.flightNumber(), flightId.scheduledDepartureDate(), flightId.departureAirport().code());
    }

    private FlightOverview toFlightOverview(FlightOverviewJpaEntity entity) {
        return new FlightOverview(
                new FlightId(entity.getFlightNumber(), entity.getScheduledDepartureDate(),
                        new AirportCode(entity.getDepartureAirport())),
                new AirportCode(entity.getArrivalAirport()),
                entity.getAircraftRegistration(),
                FlightState.valueOf(entity.getState()),
                utc(entity.getStd()), utc(entity.getSta()), utc(entity.getEtd()), utc(entity.getEta()),
                utc(entity.getAtd()), utc(entity.getAta()),
                entity.isLoadFinalised());
    }

    // postgres hands timestamps back in the sessions zone
    private static OffsetDateTime utc(OffsetDateTime time) {
        return time != null ? time.withOffsetSameInstant(ZoneOffset.UTC) : null;
    }
}
