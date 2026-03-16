package com.shivam.flightreservationapp.repositories;

import com.shivam.flightreservationapp.entities.Route;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RouteRepository extends JpaRepository<Route, Long> {

    List<Route> findAll();

    boolean existsByOriginAndDestination(String origin, String destination);
}
