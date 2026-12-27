package com.aggarjan.patrika.parichay.modules.profile.dto;

import java.util.List;

/** List fields match any of their values; different fields must all match. */
public record BioDataSearchRequest(
        String name,
        List<String> gotra,
        List<String> gender,
        Integer minAge,
        Integer maxAge,
        List<String> education,
        List<String> city,
        List<String> isManglik) {
}
