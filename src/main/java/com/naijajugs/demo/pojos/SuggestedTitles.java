package com.naijajugs.demo.pojos;

import java.util.List;

/**
 * -- we are using this to define the shape of the Json we want the AI to give us
 */
public record SuggestedTitles(
        List<TalkTitle> titles
) {
}
