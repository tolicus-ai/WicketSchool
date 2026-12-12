package com.wicketschool.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Aggregates counts from the other services - an example of services depending on services. */
@Service
@Transactional(readOnly = true)
public class StatisticsService {

    private final UserService userService;
    private final FileStorageService fileStorageService;
    private final ContactService contactService;
    private final GlossaryService glossaryService;

    public StatisticsService(UserService userService, FileStorageService fileStorageService,
                             ContactService contactService, GlossaryService glossaryService) {
        this.userService = userService;
        this.fileStorageService = fileStorageService;
        this.contactService = contactService;
        this.glossaryService = glossaryService;
    }

    public SiteStatistics current() {
        return new SiteStatistics(
                userService.count(),
                fileStorageService.count(),
                fileStorageService.totalBytes(),
                contactService.count(),
                glossaryService.count());
    }
}
