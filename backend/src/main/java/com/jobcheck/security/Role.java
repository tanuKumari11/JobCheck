package com.jobcheck.security;

public enum Role {
    /** Can save checks and send reports. */
    USER,
    /** Can also approve or reject reports. */
    MODERATOR,
    /** Lets visitors try the moderation page. Sees and changes example reports only. */
    DEMO_MODERATOR
}
