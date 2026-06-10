package com.lukasgal.routing.loader;

import com.lukasgal.routing.model.Country;

import java.util.List;

/**
 * Interface for loading country data.
 */
public interface CountryDataLoader {

    List<Country> load();
}
