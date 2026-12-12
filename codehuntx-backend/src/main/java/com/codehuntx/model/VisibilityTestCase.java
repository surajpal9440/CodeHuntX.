package com.codehuntx.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisibilityTestCase {
    private String input;
    private String output;
    private String explaination;
    private String image;
    private String target;
}
