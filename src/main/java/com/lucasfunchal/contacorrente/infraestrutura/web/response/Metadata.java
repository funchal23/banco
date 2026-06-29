package com.lucasfunchal.contacorrente.infraestrutura.web.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

public record Metadata(
        Map<String, Link> links,
        @JsonInclude(JsonInclude.Include.NON_NULL) Page page
) {
    public static Metadata from(Map<String, Link> links, Page page) {
        return new Metadata(links, page);
    }
    public static Metadata from(Map<String, Link> links) {
        return new Metadata(links, null);
    }
}
