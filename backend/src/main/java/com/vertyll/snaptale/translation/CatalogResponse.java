package com.vertyll.snaptale.translation;

import java.util.Map;

/** The texts of one language by their keys, in an object so that a field can be added without breaking a client. */
record CatalogResponse(String language, Map<String, String> entries) {
}
