package com.wicketschool.repository;

import com.wicketschool.domain.User;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public class UserRepository extends AbstractJpaRepository<User> {

    private static final Set<String> SORTABLE = Set.of("username", "displayName", "email", "createdAt");

    public UserRepository() {
        super(User.class);
    }

    /** Usernames are unique ignoring case: "Alice" and "alice" are the same account. */
    public Optional<User> findByUsername(String username) {
        return entityManager
                .createQuery("select u from User u where lower(u.username) = lower(:username)", User.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst();
    }

    public boolean existsByUsername(String username) {
        return entityManager
                .createQuery("select count(u) from User u where lower(u.username) = lower(:username)", Long.class)
                .setParameter("username", username)
                .getSingleResult() > 0;
    }

    public List<User> findPage(long first, long count, Sort sort) {
        return entityManager
                .createQuery("select u from User u" + Sort.toOrderBy(sort, "u", SORTABLE, "username"), User.class)
                .setFirstResult(Math.toIntExact(first))
                .setMaxResults(Math.toIntExact(count))
                .getResultList();
    }

    public List<User> findNewest(int max) {
        return entityManager
                .createQuery("select u from User u order by u.createdAt desc, u.id desc", User.class)
                .setMaxResults(max)
                .getResultList();
    }
}
