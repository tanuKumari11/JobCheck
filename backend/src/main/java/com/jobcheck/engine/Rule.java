package com.jobcheck.engine;

import java.util.Optional;

/** Strategy pattern: each check is separate, so a new one can be added without changing the others. */
public interface Rule {

    Optional<Signal> check(String text);
}
