package org.sg01.example.fs.fcs.helper;

import org.springframework.stereotype.Component;

@Component
public class StringService {

    public String truncate(String s, int max) {
        return s == null || s.length() <= max ? s : s.substring(0, max);
    }

}
