package com.wicketschool.repository;

import com.wicketschool.domain.ContactMessage;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ContactMessageRepository extends AbstractJpaRepository<ContactMessage> {

    public ContactMessageRepository() {
        super(ContactMessage.class);
    }

    public List<ContactMessage> findNewestFirst() {
        return entityManager
                .createQuery("select m from ContactMessage m order by m.createdAt desc, m.id desc", ContactMessage.class)
                .getResultList();
    }
}
