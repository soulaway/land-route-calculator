package com.github.soulaway.rlc;

import static org.assertj.core.api.BDDAssertions.then;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.github.soulaway.lrc.Application;
import com.github.soulaway.lrc.LandRoute;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = Application.class)
public class LandRouteWebApplicationTest {

	@LocalServerPort
	private int port;

	@Autowired
	private TestRestTemplate testRestTemplate;

	@Test
	public void testInvalidCountry() throws Exception {
		ResponseEntity<LandRoute> responceEntity = this.testRestTemplate
				.getForEntity("http://localhost:" + this.port + "/routing/AAA/BBB", LandRoute.class);
		then(responceEntity.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
	}

	@Test
	public void testLandPathImpossible() throws Exception {
		ResponseEntity<LandRoute> responceEntity = this.testRestTemplate
				.getForEntity("http://localhost:" + this.port + "/routing/ITA/MEX", LandRoute.class);
		then(responceEntity.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
	}

	@Test
	public void testRoutingFromCZEToITA() throws Exception {
		ResponseEntity<LandRoute> responceEntity = this.testRestTemplate
				.getForEntity("http://localhost:" + this.port + "/routing/CZE/ITA", LandRoute.class);
		then(responceEntity.getStatusCode()).isEqualTo(HttpStatus.OK);
		then(responceEntity.hasBody()).isTrue();
		then(responceEntity.getBody().route().size() == 3);
		then("CZE".equals(responceEntity.getBody().route().get(0)));
		then("AUT".equals(responceEntity.getBody().route().get(1)));
		then("ITA".equals(responceEntity.getBody().route().get(2)));
	}
}
