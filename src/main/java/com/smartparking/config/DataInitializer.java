package com.smartparking.config;

import com.smartparking.entity.ParkingSpot;
import com.smartparking.entity.User;
import com.smartparking.enums.Role;
import com.smartparking.enums.SpotStatus;
import com.smartparking.enums.SpotType;
import com.smartparking.repository.ParkingSpotRepository;
import com.smartparking.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Seeds the database on startup with:
 * <ol>
 *   <li>Default ADMIN user  (username: admin  / password: admin123)</li>
 *   <li>Default OPERATOR    (username: operator / password: op123)</li>
 *   <li>105 parking spots across 3 floors</li>
 * </ol>
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private static final int FLOORS            = 3;
    private static final int SMALL_PER_FLOOR   = 10;
    private static final int MEDIUM_PER_FLOOR  = 20;
    private static final int LARGE_PER_FLOOR   = 5;

    private final ParkingSpotRepository parkingSpotRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(ParkingSpotRepository parkingSpotRepository,
            UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.parkingSpotRepository = parkingSpotRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedUsers();
        seedParkingSpots();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) {
            log.info("Users already seeded. Skipping.");
            return;
        }
        userRepository.saveAll(List.of(
                User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .fullName("System Administrator")
                        .email("admin@smartparking.com")
                        .role(Role.ADMIN)
                        .build(),
                User.builder()
                        .username("operator")
                        .password(passwordEncoder.encode("op123"))
                        .fullName("Parking Operator")
                        .email("operator@smartparking.com")
                        .role(Role.OPERATOR)
                        .build()
        ));
        log.info("Seeded default users: admin / operator");
    }

    private void seedParkingSpots() {
        if (parkingSpotRepository.count() > 0) {
            log.info("Parking spots already seeded. Skipping.");
            return;
        }
        List<ParkingSpot> spots = new ArrayList<>();
        for (int floor = 1; floor <= FLOORS; floor++) {
            addSpots(spots, floor, SpotType.SMALL,  SMALL_PER_FLOOR,  "S");
            addSpots(spots, floor, SpotType.MEDIUM, MEDIUM_PER_FLOOR, "M");
            addSpots(spots, floor, SpotType.LARGE,  LARGE_PER_FLOOR,  "L");
        }
        parkingSpotRepository.saveAll(spots);
        log.info("Seeded {} parking spots across {} floors.", spots.size(), FLOORS);
    }

    private void addSpots(List<ParkingSpot> spots, int floor,
                          SpotType type, int count, String prefix) {
        for (int i = 1; i <= count; i++) {
            spots.add(ParkingSpot.builder()
                    .spotNumber(String.format("F%d-%s%02d", floor, prefix, i))
                    .floorNumber(floor)
                    .spotType(type)
                    .spotStatus(SpotStatus.AVAILABLE)
                    .build());
        }
    }
}
