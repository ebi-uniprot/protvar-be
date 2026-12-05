package uk.ac.ebi.protvar.cache;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Renaming a key orphans what is already stored under it; change these only with a cache.version bump.
class CacheKeysTest {

    @Test
    void storedKeysUnchanged() {
        assertEquals("v1:download:status:abc", CacheKeys.key("v1", CacheKeys.Download.STATUS + "abc"));
        assertEquals("v1:download:counts:", CacheKeys.key("v1", CacheKeys.Download.COUNTS));
        assertEquals("uniprotEntryByAccession", CacheKeys.Cache.UNIPROT_ENTRY_BY_ACCESSION);
        assertEquals("structuresByAccession", CacheKeys.Cache.STRUCTURES_BY_ACCESSION);
        assertEquals("inputs", CacheKeys.Cache.INPUTS);
    }
}
