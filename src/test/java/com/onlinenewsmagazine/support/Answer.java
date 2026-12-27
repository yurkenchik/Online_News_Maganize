package com.onlinenewsmagazine.support;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.stream.StreamSupport;

/** What the magazine answered to one request. */
public record Answer(int status, JsonNode body, List<String> setCookies) {

    public String text(String field) {
        return body.path(field).asText();
    }

    public List<String> texts(String field) {
        return StreamSupport.stream(body.path(field).spliterator(), false)
                .map(JsonNode::asText)
                .toList();
    }
}
