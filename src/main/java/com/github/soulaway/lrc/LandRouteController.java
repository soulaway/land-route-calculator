package com.github.soulaway.lrc;

import java.io.IOException;
import java.net.URISyntaxException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LandRouteController {

	@Autowired
	LandRouteCalculatorService service;

	@GetMapping("/routing/{origin}/{destination}")
	public ResponseEntity<LandRoute> routing(@PathVariable("origin") String origin,
			@PathVariable("destination") String destination) {
		try {
			return ResponseEntity.ok(service.calculate(origin, destination));
		} catch (NoSuchFieldException e) {
			return ResponseEntity.notFound().build();
		} catch (NoSuchMethodException e) {
			return ResponseEntity.badRequest().build();
		} catch (IOException | URISyntaxException e) {
			return ResponseEntity.internalServerError().build();
		}
	}
}
