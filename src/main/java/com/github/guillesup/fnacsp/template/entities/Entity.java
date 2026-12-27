package com.github.guillesup.fnacsp.template.entities;

import java.io.Serial;

public abstract class Entity<T> {
    final T t;

    /**
     * @param t Magnitude notNull
     */
    // All subclasses are final and only inspect this.t and constants in assesInput().
    @SuppressWarnings("PMD.ConstructorCallsOverridableMethod")
    public Entity(T t) {
        this.t = t;
        assesInput();
    }

    /**
     * It throws a runtime exception if it doesn't belong to the valid interval or range.
     */
    protected abstract void assesInput();

    /**
     * Because of the dependency inversion principle
     *
     * @return Magnitude
     */
    public final T getT() {
        return this.t;
    }
}

// Package-private exception intentionally co-located with Entity.
@SuppressWarnings("PMD.TypeNameMismatch")
class EntityException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    EntityException(String message) {
        super(message);
    }
}