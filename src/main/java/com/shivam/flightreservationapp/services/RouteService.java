package com.shivam.flightreservationapp.services;

import com.shivam.flightreservationapp.entities.Route;
import com.shivam.flightreservationapp.repositories.RouteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RouteService {
    @Autowired
    private RouteRepository routeRepository;

    public List<Route> getAllRoutes() {
        return routeRepository.findAll();
    }

    public Route createRoute(Route route) {
        if (routeRepository.existsByOriginAndDestination(route.getOrigin(), route.getDestination())) {
            throw new RuntimeException("Route already exists");
        }
        return routeRepository.save(route);
    }

    public void deleteRoute(Long id) {
        routeRepository.deleteById(id);
    }
}
