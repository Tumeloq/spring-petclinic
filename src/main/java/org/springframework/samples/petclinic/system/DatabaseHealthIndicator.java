/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.system;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Custom Spring Boot Actuator {@link HealthIndicator} that verifies database connectivity
 * using the configured {@link DataSource}.
 */
@Component
public class DatabaseHealthIndicator implements HealthIndicator {

	private static final int VALIDATION_TIMEOUT_SECONDS = 2;

	private final DataSource dataSource;

	@Autowired
	public DatabaseHealthIndicator(ObjectProvider<DataSource> dataSourceProvider) {
		this(dataSourceProvider.getIfAvailable());
	}

	DatabaseHealthIndicator(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	@Override
	public Health health() {
		if (this.dataSource == null) {
			return Health.down().withDetail("error", "DataSource is not configured").build();
		}
		try (Connection connection = this.dataSource.getConnection()) {
			if (connection.isValid(VALIDATION_TIMEOUT_SECONDS)) {
				Health.Builder builder = Health.up().withDetail("validationQuery", "isValid");
				DatabaseMetaData metaData = connection.getMetaData();
				if (metaData != null) {
					builder.withDetail("database", metaData.getDatabaseProductName());
				}
				return builder.build();
			}
			return Health.down().withDetail("error", "Database connection is not valid").build();
		}
		catch (SQLException ex) {
			return Health.down(ex).build();
		}
	}

}
