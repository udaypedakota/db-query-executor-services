package com.intellect.dbqueryexecutor.web.rest;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.intellect.dbqueryexecutor.domain.DatabaseConfig;
import com.intellect.dbqueryexecutor.dto.QueryRequest;
import com.intellect.dbqueryexecutor.dto.QueryResponse;
import com.intellect.dbqueryexecutor.serviceimpl.DynamicDataSourceManager;
import com.intellect.dbqueryexecutor.serviceimpl.DynamicQueryService;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/dynamic_request")
public class DynamicQueryRest {

	@Autowired
	private DynamicQueryService dynamicQueryService;

	@Autowired
	private DynamicDataSourceManager dataSourceManager;
	
	@PostMapping("/execute")
	public ResponseEntity<QueryResponse> crudOperationsOnData(
			@RequestBody(required = true) QueryRequest queryRequest) {
		try {
			QueryResponse data = dynamicQueryService.execute(queryRequest);
			return ResponseEntity.ok(data);
		} catch (Exception e) {
			String errorMsg = e.getMessage() != null ? e.getMessage() : e.toString();
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
				new QueryResponse(
					false,
					Collections.emptyList(),
					-1,
					Collections.emptyList(),
					"Query Execution Error: " + errorMsg
				)
			);
		}
	}

	@GetMapping("/health")
	public ResponseEntity<Map<String, Object>> healthCheck() {
		Map<String, Object> health = new HashMap<>();
		health.put("status", "UP");
		health.put("service", "db-query-executor-services");
		health.put("port", 8066);
		health.put("databasesCount", dataSourceManager.getDatabaseNames().size());
		health.put("databases", dataSourceManager.getDatabaseNames());
		health.put("activeDatabases", dataSourceManager.getActiveDatabaseNames());
		return ResponseEntity.ok(health);
	}

	@GetMapping("/databases")
	public ResponseEntity<Set<String>> getDatabases() {
		return ResponseEntity.ok(dataSourceManager.getDatabaseNames());
	}

	@GetMapping("/database-configs")
	public ResponseEntity<Map<String, Map<String, Object>>> getDatabaseConfigs() {
		Map<String, Map<String, Object>> safeConfigs = new LinkedHashMap<>();
		Set<String> activeDbs = dataSourceManager.getActiveDatabaseNames();

		for (Map.Entry<String, DatabaseConfig> entry : dataSourceManager.getDatabaseConfigs().entrySet()) {
			DatabaseConfig cfg = entry.getValue();
			Map<String, Object> details = new HashMap<>();
			details.put("name", cfg.getName());
			details.put("url", cfg.getUrl());
			details.put("username", cfg.getUsername());
			details.put("driverClassName", cfg.getDriverClassName());
			details.put("maximumPoolSize", cfg.getMaximumPoolSize());
			details.put("minimumIdle", cfg.getMinimumIdle());
			
			boolean isOnline = activeDbs.contains(cfg.getName());
			details.put("status", isOnline ? "Active" : "Configured");

			safeConfigs.put(entry.getKey(), details);
		}
		return ResponseEntity.ok(safeConfigs);
	}
}
