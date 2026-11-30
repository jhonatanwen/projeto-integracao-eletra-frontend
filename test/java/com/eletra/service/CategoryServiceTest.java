package com.eletra.service;

import com.eletra.dto.CategoryDTO;
import org.junit.Before;
import org.junit.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

import java.net.URI;
import java.util.List;


public class CategoryServiceTest {
    private static final String API_URL = CategoryService.API_URL;
    private final Integer lineId = 1;

    private RestTemplate restTemplate;
    private CategoryService categoryService;

    @Before
    public void setUp() {
        restTemplate = mock(RestTemplate.class);
        categoryService = spy(CategoryService.class);
        categoryService.restTemplate = restTemplate;
    }

    @Test
    public void getCategoriesByLineIdShouldReturnListOfCategories() throws Exception {
        CategoryDTO cronosOld = new CategoryDTO(1, "Cronos Old", 1);
        CategoryDTO cronosL = new CategoryDTO(1, "Cronos L", 1);
        CategoryDTO[] body = {cronosOld, cronosL};

        URI expectedUri = new URI(API_URL + lineId);
        when(restTemplate.exchange(expectedUri, HttpMethod.GET, HttpEntity.EMPTY, CategoryDTO[].class))
                .thenReturn(ResponseEntity.ok(body));

        List<CategoryDTO> result = categoryService.getCategoriesByLineId(lineId);

        assertNotNull(result);

        assertEquals(2, result.size());

        assertEquals("Cronos Old", result.get(0).getName());
        assertEquals("Cronos L", result.get(1).getName());

        verify(restTemplate, times(1)).exchange(expectedUri, HttpMethod.GET, HttpEntity.EMPTY, CategoryDTO[].class);
    }

    @Test
    public void getCategoriesByLineIdWhenBodyIsNullShouldReturnEmptyList() throws Exception {
        URI expectedUri = new URI(API_URL + lineId);
        when(restTemplate.exchange(expectedUri, HttpMethod.GET, HttpEntity.EMPTY, CategoryDTO[].class))
                .thenReturn(ResponseEntity.ok(null));

        List<CategoryDTO> result = categoryService.getCategoriesByLineId(lineId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void getCategoriesByLineIdWhenApiThrowsExceptionShouldReturnEmptyList() throws Exception {
        URI expectedUri = new URI(API_URL + lineId);
        when(restTemplate.exchange(expectedUri, HttpMethod.GET, HttpEntity.EMPTY, CategoryDTO[].class))
                .thenThrow(new RestClientException("Connection refused"));

        List<CategoryDTO> result = categoryService.getCategoriesByLineId(lineId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}