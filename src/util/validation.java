package util;

import exceptions.validationException;

@FunctionalInterface
public interface validation <String> {
    void  validates (String value) throws validationException;
}
