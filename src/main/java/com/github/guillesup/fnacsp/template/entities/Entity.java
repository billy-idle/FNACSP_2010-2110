package com.github.guillesup.fnacsp.template.entities;

import java.io.Serial;

/**
 * An input of the sun position algorithms that is validated when it is created, so an instance always holds an
 * accepted value. Instances are immutable and can be shared.
 *
 * @param <T> type of the value
 */
public abstract class Entity<T> {
    final T t;

    /**
     * Stores the value and validates it with {@link #assesInput()}.
     *
     * @param t value, not null
     * @throws RuntimeException if the value is not accepted
     */
    // All subclasses are final and only inspect this.t and constants in assesInput().
    @SuppressWarnings("PMD.ConstructorCallsOverridableMethod")
    public Entity(T t) {
        this.t = t;
        assesInput();
    }

    /**
     * Validates {@code t}. It is called by the constructor, so implementations may only rely on {@code t} and
     * constants.
     *
     * @throws RuntimeException if the value is outside the valid range
     */
    protected abstract void assesInput();

    /**
     * Returns the validated value held by this entity.
     *
     * @return the validated value
     */
    public final T getT() {
        return this.t;
    }
}

/**
 * Thrown when an entity rejects its value.
 */
// Package-private exception intentionally co-located with Entity.
@SuppressWarnings("PMD.TypeNameMismatch")
class EntityException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with the given detail message.
     *
     * @param message description of the accepted range
     */
    EntityException(String message) {
        super(message);
    }
}