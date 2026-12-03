
package com.example.logsanalyzer.service;

import java.util.Optional;

public interface LogParser {

    Optional<ParsedLine> parseaza(String linie);
}
