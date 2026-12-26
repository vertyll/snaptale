package com.vertyll.snaptale.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.annotation.JsonFormat;

/** An identifier, a number in the database and a string in JSON: a client sends it back and never counts with it. */
@Target(
    {
        ElementType.FIELD,
        ElementType.METHOD,
        ElementType.PARAMETER
    }
)
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@JsonFormat(shape = JsonFormat.Shape.STRING)
public @interface Identifier {
}
