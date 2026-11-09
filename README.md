# Air Freight Operations (AFO) – Backend



## Challenges & Accomplishments

### What was hard

The hardest part for me was event sourcing. At first I just saved the flight as a normal JPA entity, because that's what I was used to. Then I had to switch it to events, and I really had to change how I think about it. Now a flight isn't a row anymore, it's a list of things that happened to it, and you rebuild it by replaying them. It took me a while to get that only `apply(event)` is allowed to change the state. I rewrote it a few times before it felt right. Storing the events as jsonb also made me think about what happens when an event changes later, so I added a version to every event.

After that I needed the CQRS read model. Replaying every flight just to show a list didn't make sense, so the list now reads from a separate `flight_overview` table. The tricky part was making sure an event that comes in twice doesn't get counted twice. That's why there's a `projected_event` table. I also added a shell command to rebuild the overview from scratch in case it gets out of sync.

Messaging gave me some headaches too. At one point events were being delivered twice and it took me a long time to find out why. The requirement that messages must still go out when RabbitMQ is down was also new to me. In the end I used the Spring Modulith event publication registry with a small scheduler that retries the failed ones every 30 seconds. I tested it by stopping RabbitMQ, registering a delay and starting it again, and the message came through.

The offloading check was the most "puzzle" part of the project. I drew the floor plan on paper a lot to understand the routes to the door, the RR→RL crossing and the manoeuvring rules for the nose and the tail. I only trusted it once all six situations from the description passed as tests.

Smaller things that cost more time than expected:
- reading the day of the month from a telegram and picking the right date around the end of a month or year
- the security setup. I first had one config for everything, then moved it into each module, and found out the cargo chain has to come before the flights chain or the load URLs get the wrong rules
- exception handlers catching errors from the wrong controllers until I limited each one to its own package
- getting the lateral balance calculation exact (comparing without rounding, kg vs lb)

### What I'm proud of

- The modules really are separate. Flights and cargo only talk through events or one small published API, and the Modulith test checks this, so I can't accidentally break it.
- Every module follows the same hexagonal structure, so once you know one you can find your way in the other.
- Adding a new load check is just one new class and one line in a list. I think that shows the "design for change" part well.
- The admin can change the policy settings without restarting anything.
- The tests. I went back and redid them following the Prog 5 testing theory (Arrange/Act/Assert, one case per test, Mockito, MockMvc, 401/403 security tests). There's also an end-to-end test that pushes one flight through every partner message and checks they arrive in the right order. That one gave me a lot of confidence.

---

## ✅ Finished Features

**Flights**
- [x] Processing schedule messages: one flight per weekday in the period, a night flight lands the next day, no duplicate flights, and an FLM for every new flight
- [x] Flight states scheduled → departed → landed, and only the allowed actions per state
- [x] Registering, changing and removing departure and arrival delays
- [x] ETD and ETA calculated from the delays, with MVT-ED / MVT-EA when they change
- [x] Recording the actual departure (only after the load is final) and the actual arrival, with the tolerance rule, plus MVT-AD / MVT-AA
- [x] Loading window that opens from STD and closes from ETD
- [x] Old flights are removed automatically after the retention period, including their load
- [x] Flight history endpoint (event sourcing) and a fast flight list (read model)

**Cargo**
- [x] Booking ULDs from the cargo feed, ignoring a second booking of the same ULD
- [x] Floor plan of the 747-400 main deck and assigning ULDs to positions
- [x] Load checks: lateral balance, offloading (hard or soft), not all cargo loaded
- [x] Declaring the load final and sending the CPM, after which the load can't change anymore

**Messages & simulation**
- [x] Incoming queues with retries and a dead-letter queue for messages that keep failing
- [x] All partner messages (FLM, MVT-ED/EA/AD/AA, CPM) with an id, timestamp and version
- [x] Messages are not lost when RabbitMQ is down for a while
- [x] Simulation endpoints for schedules and ULD bookings (turned off in prod)

**Admin & security**
- [x] Policy settings for flights and cargo that only the admin can read and change
- [x] Login through Keycloak, with the flight planner, load planner and admin roles checked in the backend
- [x] Clear error responses (400 / 404 / 409) and logging of refused and duplicate messages

**Tests**
- [x] Unit tests for times and delays, IATA dates and the load checks
- [x] Unit and integration tests for processing schedule messages and sending FLMs
- [x] Controller and security tests with MockMvc

---

## ❌ Unfinished / Planned Features

- [ ] Controller and security tests for the cargo endpoints, so far I only did them for flights
- [ ] Importing the Keycloak realm automatically. Right now you have to set it up by hand
- [ ] The "later phases" from the assignment (autoload, day chart, more load checks, more aircraft types, ...), only if there's time and the coach agrees
