package com.architect.service;

import com.architect.model.ApiEndpoint;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PathSegmentIndexTest {

    private static ApiEndpoint endpoint(String method, String path) {
        return ApiEndpoint.builder().httpMethod(method).path(path).build();
    }

    /**
     * Regression guard for the bug fixed here: colon-style path params (Express / Rails / Gin)
     * were left literal, so a concrete call never matched the parametrised endpoint.
     */
    @Test
    void matchesColonStylePathParam() {
        PathSegmentIndex index = new PathSegmentIndex(List.of(endpoint("GET", "/api/orders/:id")));

        List<ApiEndpoint> candidates = index.findCandidates("/api/orders/42");

        assertEquals(1, candidates.size(), "colon-style :id endpoint should match a concrete call");
        assertEquals("/api/orders/:id", candidates.get(0).getPath());
    }

    @Test
    void matchesColonStyleParamInMiddleSegment() {
        PathSegmentIndex index = new PathSegmentIndex(List.of(endpoint("GET", "/users/:userId/orders")));

        List<ApiEndpoint> candidates = index.findCandidates("/users/7/orders");

        assertEquals(1, candidates.size());
        assertEquals("/users/:userId/orders", candidates.get(0).getPath());
    }

    /** Brace-style params must keep working (Spring / Flask / FastAPI). */
    @Test
    void stillMatchesBraceStylePathParam() {
        PathSegmentIndex index = new PathSegmentIndex(List.of(endpoint("GET", "/api/users/{id}")));

        assertEquals(1, index.findCandidates("/api/users/99").size());
    }

    /** Exact (non-parametrised) paths must keep working. */
    @Test
    void stillMatchesExactPath() {
        PathSegmentIndex index = new PathSegmentIndex(List.of(endpoint("GET", "/api/health")));

        assertEquals(1, index.findCandidates("/api/health").size());
        assertTrue(index.findCandidates("/api/other").isEmpty());
    }
}
