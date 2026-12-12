package com.wicketschool.service;

import com.wicketschool.domain.ContactMessage;
import com.wicketschool.repository.ContactMessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ContactService {

    private final ContactMessageRepository messages;

    public ContactService(ContactMessageRepository messages) {
        this.messages = messages;
    }

    public ContactMessage submit(ContactSubmission submission) {
        ContactMessage message = new ContactMessage(
                submission.name().trim(),
                submission.email().trim(),
                submission.topic(),
                submission.experience(),
                submission.age(),
                submission.message().trim(),
                submission.newsletter());
        return messages.save(message);
    }

    @Transactional(readOnly = true)
    public List<ContactMessage> findNewestFirst() {
        return messages.findNewestFirst();
    }

    @Transactional(readOnly = true)
    public Optional<ContactMessage> findById(Long id) {
        return messages.findById(id);
    }

    public void delete(Long id) {
        messages.findById(id).ifPresent(messages::delete);
    }

    @Transactional(readOnly = true)
    public long count() {
        return messages.count();
    }
}
