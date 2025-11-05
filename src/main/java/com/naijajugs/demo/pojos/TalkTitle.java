package com.naijajugs.demo.pojos;

/**
 * -- I am using record to avoid writing those boilerplate getters and setters
 * -- we are using this to define the shape of the Json we want the AI to give us
 */
public record TalkTitle(
        String title
) {
}
