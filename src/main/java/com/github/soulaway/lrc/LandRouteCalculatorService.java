package com.github.soulaway.lrc;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class LandRouteCalculatorService {

	@Value("${lrc.dataset.url}")
	private String datasetUrl;

	private final ObjectMapper objectMapper;

	public LandRouteCalculatorService(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	public LandRoute calculate(String origin, String destination)
			throws IOException, URISyntaxException, NoSuchFieldException, NoSuchMethodException {
		Map<String, List<String>> countries = fetchData();
		verifyMissingCountry(origin, countries);
		verifyMissingCountry(destination, countries);
		return new LandRoute(findLandRouteBFS(countries, origin, destination));
	}

	private Map<String, List<String>> fetchData() throws IOException, URISyntaxException {
		URL source = new URI(datasetUrl).toURL();
		JsonNode root = objectMapper.readTree(source.openStream());
		Map<String, List<String>> result = new HashMap<>(root.size());
		for (JsonNode country : root) {
			String cName = null;
			JsonNode cca3Node = country.get("cca3");
			if (!cca3Node.isMissingNode() && cca3Node.isTextual()) {
				cName = cca3Node.asText();
			}
			List<String> borders = null; // null treats as no borders
			JsonNode borderNode = country.get("borders");
			if (!borderNode.isMissingNode() && borderNode.isArray()) {
				borders = new ArrayList<String>(borderNode.size());
				for (JsonNode border : borderNode) {
					borders.add(border.asText());
				}
			}
			result.put(cName, borders);
		}
		return result;
	}

	private void verifyMissingCountry(String country, Map<String, List<String>> countries) throws NoSuchFieldException {
		if (!countries.containsKey(country)) {
			throw new NoSuchFieldException(country + " does not exists in dataset");
		}
	}

	private void verifyCountryMissingNeighbours(String country, Map<String, List<String>> countries)
			throws NoSuchMethodException {
		if (countries.get(country).size() == 0) {
			throw new NoSuchMethodException("No land route possible to " + country);
		}
	}

	private List<String> findLandRouteBFS(Map<String, List<String>> countries, String origin, String destination)
			throws NoSuchMethodException, NoSuchFieldException {

		if (origin.equals(destination)) {
			return List.of(origin);
		}
		verifyCountryMissingNeighbours(origin, countries);
		verifyCountryMissingNeighbours(destination, countries);

		Queue<List<String>> queue = new LinkedList<>();
		queue.offer(List.of(origin));
		Set<String> visited = new HashSet<>();
		visited.add(origin);

		while (!queue.isEmpty()) {
			List<String> path = queue.poll();
			String lastCountry = path.get(path.size() - 1);
			for (String neighbor : countries.get(lastCountry)) {
				if (!visited.contains(neighbor)) {
					List<String> newPath = new ArrayList<>(path);
					newPath.add(neighbor);
					if (neighbor.equals(destination)) {
						return newPath;
					}
					queue.offer(newPath);
					visited.add(neighbor);
				}
			}
		}
		throw new NoSuchMethodException("No land route found between " + origin + " and " + destination);
	}
}
