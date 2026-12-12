package com.wicketschool.domain;

/**
 * Application roles. The names intentionally match Wicket's
 * {@link org.apache.wicket.authroles.authorization.strategies.role.Roles#USER} and
 * {@link org.apache.wicket.authroles.authorization.strategies.role.Roles#ADMIN} constants, so they
 * can be used directly in {@code @AuthorizeInstantiation} annotations.
 */
public enum Role {
    USER,
    ADMIN
}
