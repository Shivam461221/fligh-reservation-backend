package com.shivam.flightreservationapp.services;

import com.shivam.flightreservationapp.entities.Flight;
import com.shivam.flightreservationapp.entities.Route;
import com.shivam.flightreservationapp.repositories.FlightRepository;
import com.shivam.flightreservationapp.repositories.RouteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class FlightService {

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private RouteRepository routeRepository;

    // Create flight manually
    public Flight createFlight(Flight flight) {
        return flightRepository.save(flight);
    }

    // Get all flights
    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    // Search flights based on origin, destination, and optional date
//    public List<Flight> searchFlights(String origin, String destination, String departureDate) {
//        if (departureDate == null || departureDate.isEmpty()) {
//            return flightRepository.findByOriginAndDestination(origin, destination);
//        } else {
//            LocalDate date = LocalDate.parse(departureDate);
//            return flightRepository.findByOriginAndDestinationAndDepartureDate(origin, destination, date);
//        }
//    }

    public List<Flight> searchFlights(String origin, String destination, String departureDate) {
        if (departureDate == null || departureDate.isEmpty()) {
            return flightRepository.findByOriginAndDestination(origin, destination);
        } else {
            // Parse and filter by date if provided
            LocalDate date = LocalDate.parse(departureDate);
            return flightRepository.findByOriginAndDestinationAndDepartureDate(origin, destination, date);
        }
    }

    // Delete flight
    public void deleteFlight(Long id) {
        flightRepository.deleteById(id);
    }

    // Update flight
    public Flight updateFlight(Long id, Flight flightDetails) {
        Flight existingFlight = flightRepository.findById(id).orElse(null);
        if (existingFlight != null) {
            existingFlight.setOrigin(flightDetails.getOrigin());
            existingFlight.setDestination(flightDetails.getDestination());
            existingFlight.setDepartureDate(flightDetails.getDepartureDate());
            existingFlight.setDepartureTime(flightDetails.getDepartureTime());
            return flightRepository.save(existingFlight);
        }
        return null;
    }

    // Auto-generate flights for next 7 days based on routes in DB
    @Scheduled(cron = "0 0 0 * * ?") // runs every day at midnight
    public void autoGenerateFlights() {
        List<Route> routes = routeRepository.findAll();

        for (int i = 1; i <= 7; i++) {
            LocalDate date = LocalDate.now().plusDays(i);

            for (Route route : routes) {
                boolean exists = flightRepository.existsByOriginAndDestinationAndDepartureDate(
                        route.getOrigin(), route.getDestination(), date
                );

                if (!exists) {
                    Flight flight = new Flight();
                    flight.setOrigin(route.getOrigin());
                    flight.setDestination(route.getDestination());
                    flight.setDepartureDate(date);
                    flight.setFlightNumber(generateFlightNumber(route.getOrigin(), route.getDestination()));

                    if (route.getPreferredTime() != null) {
                        flight.setDepartureTime(LocalTime.parse(route.getPreferredTime()));
                    } else {
                        flight.setDepartureTime(generateRandomTime());
                    }

                    flightRepository.save(flight);
                    System.out.println("Added flight for " + date + ": " + flight.getFlightNumber());
                }
            }
        }
    }

    // Generate random flight number
    private String generateFlightNumber(String origin, String destination) {
        return origin.substring(0, 3).toUpperCase() +
                destination.substring(0, 3).toUpperCase() +
                (int) (Math.random() * 900 + 100); // 100–999
    }

    // Generate random time between 6:00 and 20:00
    private LocalTime generateRandomTime() {
        int hour = (int) (Math.random() * 15) + 6; // 6 to 20
        int minute = (int) (Math.random() * 60);
        return LocalTime.of(hour, minute);
    }

    @Scheduled(cron = "0 0 1 * * ?") // Every day at 1 AM
    public void deletePastFlights() {
        LocalDate today = LocalDate.now();
        List<Flight> oldFlights = flightRepository.findByDepartureDateBefore(today);
        flightRepository.deleteAll(oldFlights);
        System.out.println("Deleted " + oldFlights.size() + " past flights.");
    }
}
