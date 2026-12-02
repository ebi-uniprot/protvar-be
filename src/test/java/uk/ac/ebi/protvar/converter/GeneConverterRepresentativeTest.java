package uk.ac.ebi.protvar.converter;

import org.junit.jupiter.api.Test;
import uk.ac.ebi.protvar.model.data.GenomeToProteinMapping;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

public class GeneConverterRepresentativeTest {

    private static GenomeToProteinMapping row(String acc, String geneName, boolean canonical) {
        return GenomeToProteinMapping.builder().ensg("ENSG00000154642.12").accession(acc).geneName(geneName)
                .isCanonical(canonical).baseNucleotide("G").build();
    }

    /** Gene name comes from the canonical row, whatever order the DB returns the rows in. */
    @Test
    public void geneNameFromCanonicalRowInAnyOrder() {
        GeneConverter converter = new GeneConverter(mock(IsoformConverter.class));
        var nonCanonical = row("E7ETB0", "C21orf91", false);
        var canonical = row("Q9NYK6", "EURL", true);
        for (var rows : List.of(List.of(nonCanonical, canonical), List.of(canonical, nonCanonical))) {
            var genes = converter.createGenes(Set.of("A"), rows, null, null, null);
            assertEquals("EURL", genes.get(0).getGeneName());
        }
    }
}
