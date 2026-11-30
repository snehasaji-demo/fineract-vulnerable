/**
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership. The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.fineract.infrastructure.core.service.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;

class RoutingDataSourceTest {

    private RoutingDataSourceServiceFactory dataSourceServiceFactory;
    private RoutingDataSource routingDataSource;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        dataSourceServiceFactory = mock(RoutingDataSourceServiceFactory.class);
        routingDataSource = new RoutingDataSource();
        
        // Use reflection to inject the private field dataSourceServiceFactory
        try {
            java.lang.reflect.Field field = RoutingDataSource.class.getDeclaredField("dataSourceServiceFactory");
            field.setAccessible(true);
            field.set(routingDataSource, dataSourceServiceFactory);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testDetermineTargetDataSource() {
        RoutingDataSourceService mockService = mock(RoutingDataSourceService.class);
        DataSource mockDataSource = mock(DataSource.class);

        when(dataSourceServiceFactory.determineDataSourceService()).thenReturn(mockService);
        when(mockService.retrieveDataSource()).thenReturn(mockDataSource);

        DataSource result = routingDataSource.determineTargetDataSource();
        assertEquals(mockDataSource, result);
    }

    @Test
    void testGetConnection() throws SQLException {
        RoutingDataSourceService mockService = mock(RoutingDataSourceService.class);
        DataSource mockDataSource = mock(DataSource.class);
        Connection mockConnection = mock(Connection.class);

        when(dataSourceServiceFactory.determineDataSourceService()).thenReturn(mockService);
        when(mockService.retrieveDataSource()).thenReturn(mockDataSource);
        when(mockDataSource.getConnection()).thenReturn(mockConnection);

        Connection result = routingDataSource.getConnection();
        assertEquals(mockConnection, result);
    }

    @Test
    void testGetConnectionWithCredentials() throws SQLException {
        RoutingDataSourceService mockService = mock(RoutingDataSourceService.class);
        DataSource mockDataSource = mock(DataSource.class);
        Connection mockConnection = mock(Connection.class);

        when(dataSourceServiceFactory.determineDataSourceService()).thenReturn(mockService);
        when(mockService.retrieveDataSource()).thenReturn(mockDataSource);
        when(mockDataSource.getConnection("user", "pass")).thenReturn(mockConnection);

        Connection result = routingDataSource.getConnection("user", "pass");
        assertEquals(mockConnection, result);
    }
}
