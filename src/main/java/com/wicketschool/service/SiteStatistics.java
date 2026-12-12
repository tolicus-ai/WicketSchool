package com.wicketschool.service;

import java.io.Serializable;

/** A snapshot of how much data the site holds - shown on the persistence lesson and admin page. */
public record SiteStatistics(long users, long uploadedFiles, long uploadedBytes, long contactMessages,
                             long glossaryEntries) implements Serializable {
}
